package com.example.runna;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CreateWorkoutActivity extends AppCompatActivity {

    // UI Components
    private MaterialToolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private Button btnPrevious;
    private Button btnNext;

    // Adapter
    private CreateWorkoutPagerAdapter pagerAdapter;

    // Data
    private Workout workout;
    private boolean isEditMode = false;

    // Firebase
    private FirebaseFirestore db;

    // Step titles
    private final String[] stepTitles = {"Basic Info", "Exercises", "Equipment", "Review"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_workout);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Check if editing existing workout
        if (getIntent().hasExtra("workout_id")) {
            isEditMode = true;
            String workoutId = getIntent().getStringExtra("workout_id");
            loadWorkout(workoutId);
        } else {
            workout = new Workout();
            workout.setId(String.valueOf(System.currentTimeMillis()));
        }

        // Initialize all views
        initViews();

        // Setup toolbar
        setupToolbar();

        // Setup view pager
        setupViewPager();

        // Setup tab layout
        setupTabLayout();

        // Setup button listeners
        setupButtonListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);

        if (isEditMode) {
            toolbar.setTitle("Edit Workout");
        }
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> {
            showExitConfirmation();
        });
    }

    private void setupViewPager() {
        pagerAdapter = new CreateWorkoutPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setUserInputEnabled(false); // Disable swipe

        // Handle page changes
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateNavigationButtons(position);
            }
        });
    }

    private void setupTabLayout() {
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(stepTitles[position])
        ).attach();
    }

    private void setupButtonListeners() {
        btnPrevious.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            if (currentItem > 0) {
                viewPager.setCurrentItem(currentItem - 1);
            }
        });

        btnNext.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();

            // Validate current step
            if (!validateCurrentStep(currentItem)) {
                return;
            }

            // Save step data
            saveCurrentStepData(currentItem);

            if (currentItem < pagerAdapter.getItemCount() - 1) {
                viewPager.setCurrentItem(currentItem + 1);
            } else {
                // Last step - save workout
                saveWorkout();
            }
        });
    }

    private void updateNavigationButtons(int position) {
        if (position == 0) {
            btnPrevious.setVisibility(View.GONE);
            btnNext.setText("NEXT");
        } else if (position == pagerAdapter.getItemCount() - 1) {
            btnPrevious.setVisibility(View.VISIBLE);
            btnNext.setText("SAVE");
        } else {
            btnPrevious.setVisibility(View.VISIBLE);
            btnNext.setText("NEXT");
        }
    }

    private boolean validateCurrentStep(int step) {
        switch (step) {
            case 0: // Basic Info
                return pagerAdapter.getBasicInfoFragment().validateForm();
            case 1: // Exercises
                return pagerAdapter.getExercisesFragment().validateForm();
            case 2: // Equipment
                return true; // No validation needed for equipment
            case 3: // Review
                return true;
            default:
                return true;
        }
    }

    private void saveCurrentStepData(int step) {
        switch (step) {
            case 0: // Basic Info
                BasicInfoFragment basicInfoFragment = pagerAdapter.getBasicInfoFragment();
                workout.setName(basicInfoFragment.getWorkoutName());
                workout.setDescription(basicInfoFragment.getDescription());
                workout.setType(basicInfoFragment.getWorkoutType());
                workout.setDuration(basicInfoFragment.getDuration());
                // Image URI will be handled separately
                break;

            case 1: // Exercises
                ExercisesFragment exercisesFragment = pagerAdapter.getExercisesFragment();
                workout.setExercises(exercisesFragment.getExercises());
                break;

            case 2: // Equipment
                // Equipment data will be saved from EquipmentFragment
                break;
        }
    }

    private void saveWorkout() {
        // Show loading
        btnNext.setEnabled(false);
        btnNext.setText("SAVING...");

        // Get remaining data from fragments
        EquipmentFragment equipmentFragment = pagerAdapter.getEquipmentFragment();
        ReviewFragment reviewFragment = pagerAdapter.getReviewFragment();

        // Set additional workout properties
        workout.setCreatedAt(new Date());
        workout.setActive(true);
        workout.setTotalSessions(0);
        workout.setCompletedSessions(0);

        // Calculate total duration if not set
        if (workout.getDuration() == 0 && workout.getExercises() != null) {
            int estimatedDuration = workout.getExercises().size() * 5; // 5 minutes per exercise
            workout.setDuration(estimatedDuration);
        }

        // Save to Firestore
        Map<String, Object> workoutData = new HashMap<>();
        workoutData.put("id", workout.getId());
        workoutData.put("name", workout.getName());
        workoutData.put("description", workout.getDescription());
        workoutData.put("type", workout.getType());
        workoutData.put("duration", workout.getDuration());
        workoutData.put("exercises", convertExercisesToMap(workout.getExercises()));
        workoutData.put("createdAt", workout.getCreatedAt());
        workoutData.put("isActive", workout.isActive());
        workoutData.put("totalSessions", workout.getTotalSessions());
        workoutData.put("completedSessions", workout.getCompletedSessions());

        // Get current user ID (you need to implement this)
        String userId = getCurrentUserId();
        workoutData.put("userId", userId);

        db.collection("workouts")
                .document(workout.getId())
                .set(workoutData)
                .addOnSuccessListener(aVoid -> {
                    // Success
                    Toast.makeText(CreateWorkoutActivity.this,
                            "Workout saved successfully!", Toast.LENGTH_SHORT).show();

                    // Navigate back to workouts
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("workout_id", workout.getId());
                    setResult(RESULT_OK, resultIntent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    // Error
                    Toast.makeText(CreateWorkoutActivity.this,
                            "Failed to save workout: " + e.getMessage(), Toast.LENGTH_SHORT).show();

                    // Re-enable button
                    btnNext.setEnabled(true);
                    btnNext.setText("SAVE");
                });
    }

    private List<Map<String, Object>> convertExercisesToMap(List<Exercise> exercises) {
        List<Map<String, Object>> exerciseMaps = new ArrayList<>();
        if (exercises != null) {
            for (Exercise exercise : exercises) {
                Map<String, Object> exerciseMap = new HashMap<>();
                exerciseMap.put("id", exercise.getId());
                exerciseMap.put("name", exercise.getName());
                exerciseMap.put("sets", exercise.getSets());
                exerciseMap.put("reps", exercise.getReps());
                exerciseMap.put("weight", exercise.getWeight());
                exerciseMap.put("restTime", exercise.getRestTime());
                exerciseMap.put("equipment", exercise.getEquipment());
                exerciseMap.put("instructions", exercise.getInstructions());
                exerciseMaps.add(exerciseMap);
            }
        }
        return exerciseMaps;
    }

    private String getCurrentUserId() {
        // Implement this to get current user ID from Firebase Auth
        // For now, return a placeholder
        return "user_" + System.currentTimeMillis();
    }

    private void loadWorkout(String workoutId) {
        // Load workout from Firestore
        db.collection("workouts")
                .document(workoutId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        workout = documentSnapshot.toObject(Workout.class);
                        if (workout != null) {
                            // Populate fragments with workout data
                            populateFragments();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load workout", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void populateFragments() {
        // This method would populate the fragments with existing workout data
        // Implementation depends on your fragment structure
    }

    private void showExitConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Discard Changes")
                .setMessage("Are you sure you want to discard this workout?")
                .setPositiveButton("DISCARD", (dialog, which) -> {
                    finish();
                })
                .setNegativeButton("KEEP EDITING", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            showExitConfirmation();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public CreateWorkoutPagerAdapter getPagerAdapter() {
        return pagerAdapter;
    }

    @Override
    public void onBackPressed() {
        showExitConfirmation();
    }
}