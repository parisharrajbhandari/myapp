package com.example.runna;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReviewFragment extends Fragment {

    // UI Components
    private ImageView ivReviewImage;
    private TextView tvReviewName;
    private TextView tvReviewType;
    private TextView tvReviewDuration;
    private TextView tvReviewDifficulty;
    private TextView tvReviewDescription;
    private TextView tvReviewExercises;
    private TextView tvReviewEquipment;
    private TextView tvReviewRestTime;
    private TextView tvReviewSchedule;
    private SwitchMaterial switchActive;
    private SwitchMaterial switchWeeklyPlan;

    // Data
    private CreateWorkoutActivity activity;
    private ExercisesFragment exercisesFragment;
    private EquipmentFragment equipmentFragment;

    // Formatters
    private SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault());

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activity = (CreateWorkoutActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_step_review, container, false);

        initViews(view);
        setupListeners();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Populate data when fragment becomes visible
        if (activity != null) {
            exercisesFragment = activity.getPagerAdapter().getExercisesFragment();
            equipmentFragment = activity.getPagerAdapter().getEquipmentFragment();
            populateReviewData();
        }
    }

    private void initViews(View view) {
        ivReviewImage = view.findViewById(R.id.ivReviewImage);
        tvReviewName = view.findViewById(R.id.tvReviewName);
        tvReviewType = view.findViewById(R.id.tvReviewType);
        tvReviewDuration = view.findViewById(R.id.tvReviewDuration);
        tvReviewDifficulty = view.findViewById(R.id.tvReviewDifficulty);
        tvReviewDescription = view.findViewById(R.id.tvReviewDescription);
        tvReviewExercises = view.findViewById(R.id.tvReviewExercises);
        tvReviewEquipment = view.findViewById(R.id.tvReviewEquipment);
        tvReviewRestTime = view.findViewById(R.id.tvReviewRestTime);
        tvReviewSchedule = view.findViewById(R.id.tvReviewSchedule);
        switchActive = view.findViewById(R.id.switchActive);
        switchWeeklyPlan = view.findViewById(R.id.switchWeeklyPlan); // FIXED THIS LINE

        // Set default values
        switchActive.setChecked(true);
        switchWeeklyPlan.setChecked(true);
    }

    private void setupListeners() {
        // Save button click handled by activity
    }

    private void populateReviewData() {
        if (activity == null) return;

        // Get data from other fragments
        BasicInfoFragment basicInfoFragment = activity.getPagerAdapter().getBasicInfoFragment();

        if (basicInfoFragment != null) {
            // Workout image - load from local URI
            Uri imageUri = basicInfoFragment.getImageUri();
            if (imageUri != null) {
                ivReviewImage.setVisibility(View.VISIBLE);
                Glide.with(this)
                        .load(imageUri)
                        .placeholder(R.drawable.ic_image_placeholder)
                        .into(ivReviewImage);
            }

            // Basic info
            tvReviewName.setText(basicInfoFragment.getWorkoutName());
            tvReviewType.setText(basicInfoFragment.getWorkoutType());
            tvReviewDuration.setText(basicInfoFragment.getDuration() + " mins");
            tvReviewDescription.setText(basicInfoFragment.getDescription());

            // Difficulty
            int difficulty = basicInfoFragment.getDifficulty();
            String difficultyText = getDifficultyText(difficulty);
            tvReviewDifficulty.setText(difficultyText);
        }

        if (exercisesFragment != null) {
            List<Exercise> exercises = exercisesFragment.getExercises();
            int exerciseCount = exercises.size();
            tvReviewExercises.setText(exerciseCount + " exercise" + (exerciseCount != 1 ? "s" : ""));
        }

        if (equipmentFragment != null) {
            List<String> equipment = equipmentFragment.getEquipment();
            if (equipment != null && !equipment.isEmpty()) {
                StringBuilder equipmentText = new StringBuilder();
                for (int i = 0; i < equipment.size(); i++) {
                    equipmentText.append(equipment.get(i));
                    if (i < equipment.size() - 1) {
                        equipmentText.append(", ");
                    }
                }
                tvReviewEquipment.setText(equipmentText.toString());
            } else {
                tvReviewEquipment.setText("No equipment required");
            }

            // Rest time
            int restTime = equipmentFragment.getRestTime();
            tvReviewRestTime.setText(restTime + " seconds");

            // Schedule
            Date scheduledDate = equipmentFragment.getScheduledDate();
            if (scheduledDate != null) {
                tvReviewSchedule.setText(dateFormat.format(scheduledDate));
            } else {
                tvReviewSchedule.setText("Not scheduled");
            }
        }
    }

    private String getDifficultyText(int difficulty) {
        switch (difficulty) {
            case 1:
                return "Beginner";
            case 2:
                return "Easy";
            case 3:
                return "Intermediate";
            case 4:
                return "Hard";
            case 5:
                return "Expert";
            default:
                return "Intermediate";
        }
    }

    // Getters for save options
    public boolean isActiveWorkout() {
        return switchActive.isChecked();
    }

    public boolean addToWeeklyPlan() {
        return switchWeeklyPlan.isChecked();
    }
}