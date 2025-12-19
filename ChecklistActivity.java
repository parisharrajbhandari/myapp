package com.example.runna;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ChecklistActivity extends AppCompatActivity {

    // UI Components
    private MaterialToolbar toolbar;
    private CircularProgressIndicator progressCircle;
    private TextView tvProgress;
    private TextView tvStatsSubtitle;
    private MaterialButton btnGenerate;
    private TextView tvClearAll;
    private TextView tvSelectAll;
    private RecyclerView recyclerViewWorkoutChips;
    private RecyclerView recyclerViewChecklist;
    private View emptyState;
    private MaterialButton btnDelegate;
    private MaterialButton btnSaveChecklist;
    private MaterialButton btnGenerateFromEmpty;
    private BottomNavigationView bottomNavigationView;

    // Adapters
    private WorkoutChipAdapter workoutChipAdapter;
    private ChecklistAdapter checklistAdapter;

    // Data
    private List<Workout> selectedWorkouts = new ArrayList<>();
    private List<ChecklistItem> checklistItems = new ArrayList<>();
    private List<Workout> allWorkouts = new ArrayList<>();

    // Firebase
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checklist);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Initialize all views
        initViews();

        // Setup toolbar
        setupToolbar();

        // Setup adapters
        setupAdapters();

        // Setup listeners
        setupListeners();

        // Setup bottom navigation
        setupBottomNavigation();

        // Load workouts from Firestore
        loadWorkouts();

        // Load saved checklist if exists
        loadSavedChecklist();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        progressCircle = findViewById(R.id.progressCircle);
        tvProgress = findViewById(R.id.tvProgress);
        tvStatsSubtitle = findViewById(R.id.tvStatsSubtitle);
        btnGenerate = findViewById(R.id.btnGenerate);
        tvClearAll = findViewById(R.id.tvClearAll);
        tvSelectAll = findViewById(R.id.tvSelectAll);
        recyclerViewWorkoutChips = findViewById(R.id.recyclerViewWorkoutChips);
        recyclerViewChecklist = findViewById(R.id.recyclerViewChecklist);
        emptyState = findViewById(R.id.emptyState);
        btnDelegate = findViewById(R.id.btnDelegate);
        btnSaveChecklist = findViewById(R.id.btnSaveChecklist);
        btnGenerateFromEmpty = findViewById(R.id.btnGenerateFromEmpty);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Set selected item
        bottomNavigationView.setSelectedItemId(R.id.nav_checklist);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> {
            onBackPressed();
        });
    }

    private void setupAdapters() {
        // Setup workout chips adapter
        workoutChipAdapter = new WorkoutChipAdapter(selectedWorkouts);
        recyclerViewWorkoutChips.setLayoutManager(new LinearLayoutManager(this,
                LinearLayoutManager.HORIZONTAL, false));
        recyclerViewWorkoutChips.setAdapter(workoutChipAdapter);

        // Setup checklist adapter
        checklistAdapter = new ChecklistAdapter(checklistItems);
        recyclerViewChecklist.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewChecklist.setAdapter(checklistAdapter);

        // Setup chip click listeners
        workoutChipAdapter.setOnChipClickListener(new WorkoutChipAdapter.OnChipClickListener() {
            @Override
            public void onChipClick(int position) {
                // Show workout details
                Workout workout = selectedWorkouts.get(position);
                showWorkoutDetails(workout);
            }

            @Override
            public void onCloseClick(int position) {
                removeWorkoutFromSelection(position);
            }
        });

        // Setup checklist click listeners
        checklistAdapter.setOnItemClickListener(new ChecklistAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                // Show item details/edit
                showChecklistItemDetails(position);
            }

            @Override
            public void onCheckboxClick(int position, boolean isChecked) {
                updateChecklistItemCompletion(position, isChecked);
            }

            @Override
            public void onMoreClick(int position, View view) {
                showChecklistItemOptions(position, view);
            }
        });
    }

    private void setupListeners() {
        // Generate button
        btnGenerate.setOnClickListener(v -> {
            showSelectWorkoutsDialog();
        });

        btnGenerateFromEmpty.setOnClickListener(v -> {
            showSelectWorkoutsDialog();
        });

        // Clear all workouts
        tvClearAll.setOnClickListener(v -> {
            clearAllWorkouts();
        });

        // Select all checklist items
        tvSelectAll.setOnClickListener(v -> {
            toggleSelectAllItems();
        });

        // Delegate button
        btnDelegate.setOnClickListener(v -> {
            delegateChecklist();
        });

        // Save checklist button
        btnSaveChecklist.setOnClickListener(v -> {
            saveChecklist();
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(ChecklistActivity.this, HomeActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_workouts) {
                startActivity(new Intent(ChecklistActivity.this, WorkoutsActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_checklist) {
                // Already on checklist
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(ChecklistActivity.this, ProfileActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            }

            return false;
        });
    }

    private void loadWorkouts() {
        // Load workouts from Firestore
        // In production, you would filter by current user
        db.collection("workouts")
                .whereEqualTo("isActive", true)
                .limit(20)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allWorkouts.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Workout workout = document.toObject(Workout.class);
                        allWorkouts.add(workout);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load workouts", Toast.LENGTH_SHORT).show();
                    // Load sample data if Firestore fails
                    loadSampleWorkouts();
                });
    }

    private void loadSampleWorkouts() {
        allWorkouts.clear();

        // Add sample workouts
        Workout workout1 = new Workout("1", "Full Body Strength", "Complete workout", "Strength", 45);
        Workout workout2 = new Workout("2", "Morning Cardio", "Cardio session", "Cardio", 30);
        Workout workout3 = new Workout("3", "Yoga Flow", "Relaxing yoga", "Yoga", 60);
        Workout workout4 = new Workout("4", "HIIT Blast", "High intensity", "HIIT", 40);

        // Add sample exercises with equipment
        List<Exercise> exercises1 = new ArrayList<>();
        exercises1.add(new Exercise("e1", "Push-ups", 3, 15));
        exercises1.add(new Exercise("e2", "Dumbbell Rows", 3, 12));
        exercises1.get(1).setEquipment("Dumbbells");
        workout1.setExercises(exercises1);

        List<Exercise> exercises2 = new ArrayList<>();
        exercises2.add(new Exercise("e3", "Running", 1, 20));
        exercises2.get(0).setEquipment("Treadmill");
        workout2.setExercises(exercises2);

        allWorkouts.add(workout1);
        allWorkouts.add(workout2);
        allWorkouts.add(workout3);
        allWorkouts.add(workout4);
    }

    private void loadSavedChecklist() {
        // Load saved checklist from SharedPreferences or Firestore
        // For now, start with empty checklist
        updateEmptyState();
    }

    private void showSelectWorkoutsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Workouts");

        // Inflate custom layout
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_select_workouts, null);
        builder.setView(dialogView);

        // Initialize dialog views
        EditText etSearch = dialogView.findViewById(R.id.etSearch);
        RecyclerView recyclerView = dialogView.findViewById(R.id.recyclerViewWorkouts);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSelect = dialogView.findViewById(R.id.btnSelect);

        // Setup adapter for workouts selection
        SelectWorkoutAdapter adapter = new SelectWorkoutAdapter(allWorkouts, selectedWorkouts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Setup search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                adapter.filter(s.toString());
            }
        });

        AlertDialog dialog = builder.create();

        // Setup button listeners
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSelect.setOnClickListener(v -> {
            List<Workout> newlySelected = adapter.getSelectedWorkouts();
            updateSelectedWorkouts(newlySelected);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void updateSelectedWorkouts(List<Workout> newlySelected) {
        // Clear existing selection
        selectedWorkouts.clear();
        selectedWorkouts.addAll(newlySelected);
        workoutChipAdapter.notifyDataSetChanged();

        // Generate checklist from selected workouts
        if (!selectedWorkouts.isEmpty()) {
            generateChecklist();
        } else {
            checklistItems.clear();
            checklistAdapter.notifyDataSetChanged();
            updateEmptyState();
        }
    }

    private void generateChecklist() {
        // Generate checklist items using ChecklistGenerator
        checklistItems = ChecklistGenerator.generateChecklist(selectedWorkouts);
        checklistAdapter.setItems(checklistItems);

        // Update progress
        updateProgress();

        // Update empty state
        updateEmptyState();

        // Show success message
        Toast.makeText(this,
                "Generated " + checklistItems.size() + " checklist items",
                Toast.LENGTH_SHORT).show();
    }

    private void removeWorkoutFromSelection(int position) {
        selectedWorkouts.remove(position);
        workoutChipAdapter.notifyItemRemoved(position);

        // Regenerate checklist
        if (!selectedWorkouts.isEmpty()) {
            generateChecklist();
        } else {
            checklistItems.clear();
            checklistAdapter.notifyDataSetChanged();
            updateEmptyState();
        }
    }

    private void clearAllWorkouts() {
        if (selectedWorkouts.isEmpty()) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Clear All Workouts")
                .setMessage("Are you sure you want to clear all selected workouts?")
                .setPositiveButton("Clear", (dialog, which) -> {
                    selectedWorkouts.clear();
                    workoutChipAdapter.notifyDataSetChanged();
                    checklistItems.clear();
                    checklistAdapter.notifyDataSetChanged();
                    updateEmptyState();
                    updateProgress();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void toggleSelectAllItems() {
        if (checklistItems.isEmpty()) {
            return;
        }

        boolean allCompleted = checklistAdapter.getCompletedCount() == checklistItems.size();
        checklistAdapter.toggleAllItems(!allCompleted);

        // Update button text
        tvSelectAll.setText(allCompleted ? "Select All" : "Deselect All");

        updateProgress();
    }

    private void updateChecklistItemCompletion(int position, boolean isChecked) {
        ChecklistItem item = checklistItems.get(position);
        item.setCompleted(isChecked);
        checklistAdapter.updateItem(position, item);

        updateProgress();
    }

    private void showChecklistItemDetails(int position) {
        ChecklistItem item = checklistItems.get(position);

        new AlertDialog.Builder(this)
                .setTitle(item.getName())
                .setMessage("Category: " + item.getCategory() +
                        "\nQuantity: " + item.getQuantity() +
                        "\nWorkout: " + (item.getWorkoutName() != null ? item.getWorkoutName() : "General") +
                        "\nStatus: " + (item.isCompleted() ? "Completed" : "Pending"))
                .setPositiveButton("OK", null)
                .show();
    }

    private void showChecklistItemOptions(int position, View view) {
        ChecklistItem item = checklistItems.get(position);

        String[] options = {"Edit", "Remove", "Add Note", "Mark as Urgent"};

        new AlertDialog.Builder(this)
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Edit
                            editChecklistItem(position);
                            break;
                        case 1: // Remove
                            removeChecklistItem(position);
                            break;
                        case 2: // Add Note
                            addNoteToItem(position);
                            break;
                        case 3: // Mark as Urgent
                            markItemAsUrgent(position);
                            break;
                    }
                })
                .show();
    }

    private void editChecklistItem(int position) {
        ChecklistItem item = checklistItems.get(position);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Checklist Item");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_checklist_item, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etQuantity = dialogView.findViewById(R.id.etQuantity);
        EditText etNotes = dialogView.findViewById(R.id.etNotes);

        etName.setText(item.getName());
        etQuantity.setText(String.valueOf(item.getQuantity()));
        if (item.getNotes() != null) {
            etNotes.setText(item.getNotes());
        }

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String quantityStr = etQuantity.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int quantity = Integer.parseInt(quantityStr);
                if (quantity <= 0) {
                    Toast.makeText(this, "Quantity must be greater than 0", Toast.LENGTH_SHORT).show();
                    return;
                }

                item.setName(name);
                item.setQuantity(quantity);
                item.setNotes(etNotes.getText().toString().trim());

                checklistAdapter.updateItem(position, item);
                Toast.makeText(this, "Item updated", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    } // <-- This closing brace was missing in your code

    private void removeChecklistItem(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Item")
                .setMessage("Are you sure you want to remove this item from the checklist?")
                .setPositiveButton("Remove", (dialog, which) -> {
                    checklistAdapter.removeItem(position);
                    updateProgress();
                    updateEmptyState();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addNoteToItem(int position) {
        ChecklistItem item = checklistItems.get(position);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Note to " + item.getName());

        final EditText input = new EditText(this);
        input.setHint("Enter notes...");
        if (item.getNotes() != null) {
            input.setText(item.getNotes());
        }
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String notes = input.getText().toString().trim();
            item.setNotes(notes);
            checklistAdapter.updateItem(position, item);
            Toast.makeText(this, "Note added", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void markItemAsUrgent(int position) {
        ChecklistItem item = checklistItems.get(position);
        // You could add an "urgent" field to ChecklistItem model
        Toast.makeText(this, "Marked as urgent: " + item.getName(), Toast.LENGTH_SHORT).show();
    }

    private void delegateChecklist() {
        if (checklistItems.isEmpty()) {
            Toast.makeText(this, "No checklist items to delegate", Toast.LENGTH_SHORT).show();
            return;
        }

        // Navigate to DelegationActivity
        Intent intent = new Intent(ChecklistActivity.this, DelegationActivity.class);

        // Pass checklist data (you'll need to serialize it)
        // For now, pass basic info
        intent.putExtra("workout_count", selectedWorkouts.size());
        intent.putExtra("item_count", checklistItems.size());

        // In production, you would pass the actual checklist data
        // This could be done by storing it in a database or using Parcelable

        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void saveChecklist() {
        if (checklistItems.isEmpty()) {
            Toast.makeText(this, "No checklist to save", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save to Firestore
        // In production, you would save to user's checklists collection
        String checklistId = "checklist_" + System.currentTimeMillis();

        // Prepare data
        List<Object> itemsData = new ArrayList<>();
        for (ChecklistItem item : checklistItems) {
            itemsData.add(item);
        }

        // Show loading
        btnSaveChecklist.setText("SAVING...");
        btnSaveChecklist.setEnabled(false);

        // Simulate save (in production, save to Firestore)
        new android.os.Handler().postDelayed(() -> {
            btnSaveChecklist.setText("SAVED!");
            btnSaveChecklist.setEnabled(true);

            Toast.makeText(this, "Checklist saved successfully", Toast.LENGTH_SHORT).show();

            // Reset button text after delay
            new android.os.Handler().postDelayed(() -> {
                btnSaveChecklist.setText("SAVE");
            }, 2000);
        }, 1000);
    }

    private void updateProgress() {
        if (checklistItems.isEmpty()) {
            progressCircle.setProgress(0);
            tvProgress.setText("0%");
            tvStatsSubtitle.setText("No items");
            return;
        }

        int completed = checklistAdapter.getCompletedCount();
        int total = checklistAdapter.getTotalCount();
        int progress = (int) ((completed / (float) total) * 100);

        progressCircle.setProgress(progress);
        tvProgress.setText(progress + "%");
        tvStatsSubtitle.setText(completed + "/" + total + " items completed");

        // Update select all button text
        tvSelectAll.setText(completed == total ? "Deselect All" : "Select All");
    }

    private void updateEmptyState() {
        if (checklistItems.isEmpty()) {
            recyclerViewChecklist.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
            tvSelectAll.setVisibility(View.GONE);
        } else {
            recyclerViewChecklist.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
            tvSelectAll.setVisibility(View.VISIBLE);
        }
    }

    private void showWorkoutDetails(Workout workout) {
        new AlertDialog.Builder(this)
                .setTitle(workout.getName())
                .setMessage("Type: " + workout.getType() +
                        "\nDuration: " + workout.getFormattedDuration() +
                        "\nExercises: " + (workout.getExercises() != null ? workout.getExercises().size() : 0))
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}