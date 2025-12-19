package com.example.runna;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.runna.R;
import com.example.runna.WorkoutsActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    // UI Components
    private MaterialToolbar toolbar;
    private TextView tvGreeting;
    private TextView tvWorkoutName;
    private TextView tvWorkoutDetails;
    private TextView tvProgressValue;
    private Button btnStartWorkout;
    private LinearProgressIndicator progressBar;
    private TextView tvCompletedCount;
    private TextView tvPlannedCount;
    private RecyclerView recyclerViewRecent;
    private BottomNavigationView bottomNavigationView;

    // Adapter for recent workouts
    private RecentWorkoutsAdapter recentWorkoutsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize all views
        initViews();

        // Setup toolbar
        setupToolbar();

        // Setup greeting based on time of day
        setupGreeting();

        // Setup progress bar
        setupProgress();

        // Setup weekly stats
        setupWeeklyStats();

        // Setup recent workouts list
        setupRecentWorkouts();

        // Setup bottom navigation
        setupBottomNavigation();

        // Setup click listeners
        setupClickListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvWorkoutName = findViewById(R.id.tvWorkoutName);
        tvWorkoutDetails = findViewById(R.id.tvWorkoutDetails);
        tvProgressValue = findViewById(R.id.tvProgressValue);
        btnStartWorkout = findViewById(R.id.btnStartWorkout);
        progressBar = findViewById(R.id.progressBar);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        tvPlannedCount = findViewById(R.id.tvPlannedCount);
        recyclerViewRecent = findViewById(R.id.recyclerViewRecent);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Set selected item
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);

        // Optional: Add navigation drawer toggle
        // toolbar.setNavigationOnClickListener(v -> {
        //     // Open navigation drawer
        // });
    }

    private void setupGreeting() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        String greeting;
        if (hour < 12) {
            greeting = "Good Morning";
        } else if (hour < 17) {
            greeting = "Good Afternoon";
        } else {
            greeting = "Good Evening";
        }

        // In real app, get user name from SharedPreferences or Firebase
        String userName = "John";
        tvGreeting.setText(String.format("%s, %s!", greeting, userName));

        // Update motivation based on time
        String motivation = "";
        if (hour < 12) {
            motivation = "Start your day strong! ☀️";
        } else if (hour < 17) {
            motivation = "Stay energized! ⚡";
        } else {
            motivation = "Let's crush this workout! 💪";
        }

        TextView tvMotivation = findViewById(R.id.tvMotivation);
        tvMotivation.setText(motivation);
    }

    private void setupProgress() {
        // Example: 2 out of 6 exercises completed
        int completed = 2;
        int total = 6;
        int progress = (int) ((completed / (float) total) * 100);

        progressBar.setProgress(progress);
        tvProgressValue.setText(String.format("%d/%d exercises", completed, total));

    }

    private void setupWeeklyStats() {
        // These values would come from your database
        tvCompletedCount.setText("3");
        tvPlannedCount.setText("4");
    }

    private void setupRecentWorkouts() {
        // Setup RecyclerView
        recyclerViewRecent.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewRecent.setHasFixedSize(true);

        // Create sample data
        List<RecentWorkout> recentWorkouts = getSampleWorkouts();

        // Setup adapter
        recentWorkoutsAdapter = new RecentWorkoutsAdapter(recentWorkouts);
        recyclerViewRecent.setAdapter(recentWorkoutsAdapter);

        // Add item click listener
        recentWorkoutsAdapter.setOnItemClickListener(position -> {
            RecentWorkout workout = recentWorkouts.get(position);
            Toast.makeText(HomeActivity.this,
                    "Selected: " + workout.getName(),
                    Toast.LENGTH_SHORT).show();
            // Navigate to workout details
        });
    }

    private List<RecentWorkout> getSampleWorkouts() {
        List<RecentWorkout> workouts = new ArrayList<>();

        workouts.add(new RecentWorkout(
                "Upper Body Strength",
                "5 exercises • 40 mins",
                "Yesterday",
                "Strength",
                R.color.primary
        ));

        workouts.add(new RecentWorkout(
                "Morning Yoga",
                "30 mins • Flexibility",
                "2 days ago",
                "Yoga",
                R.color.success_green
        ));

        workouts.add(new RecentWorkout(
                "Cardio Blast",
                "45 mins • High Intensity",
                "3 days ago",
                "Cardio",
                R.color.secondary
        ));

        workouts.add(new RecentWorkout(
                "Leg Day",
                "6 exercises • 50 mins",
                "4 days ago",
                "Strength",
                R.color.info_blue
        ));

        return workouts;
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                // Already on home
                return true;
            } else if (itemId == R.id.nav_workouts) {
                startActivity(new Intent(HomeActivity.this, WorkoutsActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish(); // Optional: finish HomeActivity if you don't want back stack
                return true;
            } else if (itemId == R.id.nav_checklist) {
                // Navigate to checklist
                startActivity(new Intent(HomeActivity.this, ChecklistActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            } else if (itemId == R.id.nav_profile) {
                // Navigate to profile
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            }

            return false;
        });
    }

    private void setupClickListeners() {
        // Start Workout button
        btnStartWorkout.setOnClickListener(v -> {
            Toast.makeText(this, "Starting workout...", Toast.LENGTH_SHORT).show();
            // Start workout timer/activity
        });

        // Today's workout card
        MaterialCardView todayWorkoutCard = findViewById(R.id.todayWorkoutCard);
        todayWorkoutCard.setOnClickListener(v -> {
            Toast.makeText(this, "View workout details", Toast.LENGTH_SHORT).show();
            // Navigate to workout details
        });

        // Quick action cards
        View addWorkoutCard = findViewById(R.id.quickActionsGrid).findViewWithTag("add_workout");
        // Note: You'll need to set tags in XML or find by position

        // See All button
        TextView tvSeeAll = findViewById(R.id.tvSeeAll);
        tvSeeAll.setOnClickListener(v -> {
            Toast.makeText(this, "View all workouts", Toast.LENGTH_SHORT).show();
            // Navigate to all workouts
        });

        // Quick action: View Checklist
        View quickActionsGrid = findViewById(R.id.quickActionsGrid);
        View checklistCard = quickActionsGrid.findViewWithTag("checklist_card");
        if (checklistCard != null) {
            checklistCard.setOnClickListener(v -> {
                startActivity(new Intent(HomeActivity.this, ChecklistActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            });
        }
    }

    // Inner class for Recent Workouts display (different from main Workout model)
    public static class RecentWorkout {
        private String name;
        private String details;
        private String date;
        private String type;
        private int colorRes;

        public RecentWorkout(String name, String details, String date, String type, int colorRes) {
            this.name = name;
            this.details = details;
            this.date = date;
            this.type = type;
            this.colorRes = colorRes;
        }

        public String getName() { return name; }
        public String getDetails() { return details; }
        public String getDate() { return date; }
        public String getType() { return type; }
        public int getColorRes() { return colorRes; }
    }
}