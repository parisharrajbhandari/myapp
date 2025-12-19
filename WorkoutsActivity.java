package com.example.runna;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class WorkoutsActivity extends AppCompatActivity {

    // UI Components
    private MaterialToolbar toolbar;
    private EditText etSearch;
    private ImageView ivFilter;
    private ChipGroup chipGroup;
    private RecyclerView recyclerViewWorkouts;
    private LinearLayout emptyState;
    private FloatingActionButton fabAddWorkout;
    private BottomNavigationView bottomNavigationView;
    private TextView tvTotalCount, tvActiveCount;

    // Adapter and Data
    private WorkoutsAdapter workoutsAdapter;
    private List<Workout> workouts = new ArrayList<>();
    private List<Workout> filteredWorkouts = new ArrayList<>();

    // Filter state
    private String currentFilter = "All";
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workouts);

        // Initialize all views
        initViews();

        // Setup toolbar
        setupToolbar();

        // Setup search
        setupSearch();

        // Setup filter chips
        setupFilterChips();

        // Setup workouts list
        setupWorkoutsList();

        // Setup bottom navigation
        setupBottomNavigation();

        // Setup click listeners
        setupClickListeners();

        // Load sample data
        loadSampleData();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etSearch = findViewById(R.id.etSearch);
        ivFilter = findViewById(R.id.ivFilter);
        chipGroup = findViewById(R.id.chipGroup);
        recyclerViewWorkouts = findViewById(R.id.recyclerViewWorkouts);
        emptyState = findViewById(R.id.emptyState);
        fabAddWorkout = findViewById(R.id.fabAddWorkout);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvActiveCount = findViewById(R.id.tvActiveCount);

        // Set selected item
        bottomNavigationView.setSelectedItemId(R.id.nav_workouts);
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

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                searchQuery = s.toString().toLowerCase().trim();
                filterWorkouts();
            }
        });
    }

    private void setupFilterChips() {
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                // Keep current selection
                Chip chipAll = findViewById(R.id.chipAll);
                chipAll.setChecked(true);
                currentFilter = "All";
            } else {
                int chipId = checkedIds.get(0);
                if (chipId == R.id.chipAll) {
                    currentFilter = "All";
                } else if (chipId == R.id.chipStrength) {
                    currentFilter = "Strength";
                } else if (chipId == R.id.chipCardio) {
                    currentFilter = "Cardio";
                } else if (chipId == R.id.chipYoga) {
                    currentFilter = "Yoga";
                } else if (chipId == R.id.chipCustom) {
                    currentFilter = "Custom";
                }
            }
            filterWorkouts();
        });
    }

    private void setupWorkoutsList() {
        // Setup RecyclerView
        recyclerViewWorkouts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewWorkouts.setHasFixedSize(true);

        // Setup adapter
        workoutsAdapter = new WorkoutsAdapter(filteredWorkouts);
        recyclerViewWorkouts.setAdapter(workoutsAdapter);

        // Setup item click listener
        workoutsAdapter.setOnItemClickListener(new WorkoutsAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                Workout workout = filteredWorkouts.get(position);
                showWorkoutDetails(workout);
            }

            @Override
            public void onMoreClick(int position, View view) {
                showMoreOptions(position, view);
            }
        });

        // Setup swipe listener
        workoutsAdapter.setOnItemSwipeListener(new WorkoutsAdapter.OnItemSwipeListener() {
            @Override
            public void onSwipeRight(int position) {
                markAsCompleted(position);
            }

            @Override
            public void onSwipeLeft(int position) {
                showDeleteDialog(position);
            }
        });

        // Setup swipe callback
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(
                new SwipeToDeleteCallback(workoutsAdapter, this)
        );
        itemTouchHelper.attachToRecyclerView(recyclerViewWorkouts);
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(WorkoutsActivity.this, HomeActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_workouts) {
                // Already on workouts
                return true;
            } else if (itemId == R.id.nav_checklist) {
                startActivity(new Intent(WorkoutsActivity.this, ChecklistActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(WorkoutsActivity.this, ProfileActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            }

            return false;
        });
    }

    private void setupClickListeners() {
        // Filter button
        ivFilter.setOnClickListener(v -> {
            showFilterDialog();
        });

        // Add workout FAB
        fabAddWorkout.setOnClickListener(v -> {
            startActivity(new Intent(WorkoutsActivity.this, CreateWorkoutActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Empty state create button - NOW THIS WILL WORK
        View emptyStateButton = emptyState.findViewById(R.id.emptyStateButton);
        if (emptyStateButton != null) {
            emptyStateButton.setOnClickListener(v -> {
                startActivity(new Intent(WorkoutsActivity.this, CreateWorkoutActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            });
        }
    }

    private void loadSampleData() {
        workouts.clear();

        // Create sample workouts
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -1);

        Workout workout1 = new Workout("1", "Full Body Strength", "Complete full body workout", "Strength", 45);
        workout1.setLastCompleted(calendar.getTime());
        workout1.setCompletedSessions(3);
        workout1.setTotalSessions(4);

        Workout workout2 = new Workout("2", "Morning Cardio", "High intensity cardio session", "Cardio", 30);
        workout2.setCompletedSessions(2);
        workout2.setTotalSessions(3);

        Workout workout3 = new Workout("3", "Yoga Flow", "Relaxing yoga routine", "Yoga", 60);
        workout3.setLastCompleted(calendar.getTime());
        workout3.setCompletedSessions(1);
        workout3.setTotalSessions(2);

        Workout workout4 = new Workout("4", "Upper Body", "Focus on arms, chest, and back", "Strength", 50);
        workout4.setCompletedSessions(0);
        workout4.setTotalSessions(1);

        Workout workout5 = new Workout("5", "Custom HIIT", "Custom high intensity interval training", "Custom", 40);
        workout5.setLastCompleted(calendar.getTime());
        workout5.setCompletedSessions(4);
        workout5.setTotalSessions(5);

        // Add sample exercises
        List<Exercise> exercises1 = new ArrayList<>();
        exercises1.add(new Exercise("e1", "Push-ups", 3, 15));
        exercises1.add(new Exercise("e2", "Squats", 3, 12));
        exercises1.add(new Exercise("e3", "Plank", 3, 60));
        workout1.setExercises(exercises1);

        workouts.add(workout1);
        workouts.add(workout2);
        workouts.add(workout3);
        workouts.add(workout4);
        workouts.add(workout5);

        // Update stats
        updateStats();

        // Apply initial filter
        filterWorkouts();
    }

    private void filterWorkouts() {
        filteredWorkouts.clear();

        for (Workout workout : workouts) {
            boolean matchesSearch = searchQuery.isEmpty() ||
                    workout.getName().toLowerCase().contains(searchQuery) ||
                    workout.getDescription().toLowerCase().contains(searchQuery);

            boolean matchesFilter = currentFilter.equals("All") ||
                    workout.getType().equalsIgnoreCase(currentFilter);

            if (matchesSearch && matchesFilter) {
                filteredWorkouts.add(workout);
            }
        }

        // Update adapter
        workoutsAdapter.setWorkouts(filteredWorkouts);

        // Show/hide empty state
        if (filteredWorkouts.isEmpty()) {
            recyclerViewWorkouts.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerViewWorkouts.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }

    private void updateStats() {
        int total = workouts.size();
        int active = 0;

        for (Workout workout : workouts) {
            if (workout.isActive()) {
                active++;
            }
        }

        tvTotalCount.setText(String.valueOf(total));
        tvActiveCount.setText(String.valueOf(active));
    }

    private void showWorkoutDetails(Workout workout) {
        // In real app, navigate to workout details activity
        Toast.makeText(this, "Opening: " + workout.getName(), Toast.LENGTH_SHORT).show();

        // For now, show a simple dialog
        new AlertDialog.Builder(this)
                .setTitle(workout.getName())
                .setMessage("Type: " + workout.getType() + "\n" +
                        "Duration: " + workout.getFormattedDuration() + "\n" +
                        "Progress: " + workout.getProgressPercentage() + "%")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showMoreOptions(int position, View view) {
        // In real app, show a popup menu
        Workout workout = filteredWorkouts.get(position);

        String[] options = {"Edit", "Duplicate", "Share", "View Exercises", "Set Reminder"};

        new AlertDialog.Builder(this)
                .setTitle(workout.getName())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Edit
                            Toast.makeText(this, "Edit: " + workout.getName(), Toast.LENGTH_SHORT).show();
                            break;
                        case 1: // Duplicate
                            Toast.makeText(this, "Duplicate: " + workout.getName(), Toast.LENGTH_SHORT).show();
                            break;
                        case 2: // Share
                            Toast.makeText(this, "Share: " + workout.getName(), Toast.LENGTH_SHORT).show();
                            break;
                        case 3: // View Exercises
                            Toast.makeText(this, "View Exercises: " + workout.getName(), Toast.LENGTH_SHORT).show();
                            break;
                        case 4: // Set Reminder
                            Toast.makeText(this, "Set Reminder: " + workout.getName(), Toast.LENGTH_SHORT).show();
                            break;
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void markAsCompleted(int position) {
        Workout workout = filteredWorkouts.get(position);
        workout.setLastCompleted(new Date());
        workout.setCompletedSessions(workout.getCompletedSessions() + 1);

        // Update in the main list
        for (int i = 0; i < workouts.size(); i++) {
            if (workouts.get(i).getId().equals(workout.getId())) {
                workouts.set(i, workout);
                break;
            }
        }

        // Update in filtered list
        workoutsAdapter.updateWorkout(position, workout);

        // Update stats
        updateStats();

        // Show confirmation
        Toast.makeText(this, "Marked as completed: " + workout.getName(), Toast.LENGTH_SHORT).show();
    }

    private void showDeleteDialog(int position) {
        Workout workout = filteredWorkouts.get(position);

        new AlertDialog.Builder(this)
                .setTitle("Delete Workout")
                .setMessage("Are you sure you want to delete \"" + workout.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteWorkout(position);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    // Restore item (adapter will handle this)
                    workoutsAdapter.notifyItemChanged(position);
                })
                .setOnCancelListener(dialog -> {
                    // Restore item
                    workoutsAdapter.notifyItemChanged(position);
                })
                .show();
    }

    private void deleteWorkout(int position) {
        Workout workout = filteredWorkouts.get(position);

        // Remove from main list
        for (int i = 0; i < workouts.size(); i++) {
            if (workouts.get(i).getId().equals(workout.getId())) {
                workouts.remove(i);
                break;
            }
        }

        // Remove from filtered list
        workoutsAdapter.removeWorkout(position);

        // Update stats
        updateStats();

        // Show message
        Toast.makeText(this, "Deleted: " + workout.getName(), Toast.LENGTH_SHORT).show();

        // Show empty state if needed
        if (filteredWorkouts.isEmpty()) {
            recyclerViewWorkouts.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        }
    }

    private void showFilterDialog() {
        // In real app, show more filter options
        String[] sortOptions = {"Newest First", "Oldest First", "Name A-Z", "Name Z-A", "Most Completed"};

        new AlertDialog.Builder(this)
                .setTitle("Sort & Filter")
                .setItems(sortOptions, (dialog, which) -> {
                    // Implement sorting logic
                    Toast.makeText(this, "Sorted by: " + sortOptions[which], Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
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