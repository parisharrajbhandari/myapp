package com.example.runna;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class ExercisesFragment extends Fragment {

    // UI Components
    private RecyclerView recyclerViewExercises;
    private ExtendedFloatingActionButton fabAddExercise;
    private TextView tvExerciseCount;
    private View emptyStateExercises;

    // Adapter and Data
    private ExerciseEditAdapter exerciseAdapter;
    private List<Exercise> exercises = new ArrayList<>();

    // Callback to activity
    private CreateWorkoutActivity activity;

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
        View view = inflater.inflate(R.layout.fragment_step_exercises, container, false);

        initViews(view);
        setupExercisesList();
        setupListeners();

        return view;
    }

    private void initViews(View view) {
        recyclerViewExercises = view.findViewById(R.id.recyclerViewExercises);
        fabAddExercise = view.findViewById(R.id.fabAddExercise);
        tvExerciseCount = view.findViewById(R.id.tvExerciseCount);
        emptyStateExercises = view.findViewById(R.id.emptyStateExercises);
    }

    private void setupExercisesList() {
        // Setup RecyclerView
        recyclerViewExercises.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewExercises.setHasFixedSize(true);

        // Setup adapter
        exerciseAdapter = new ExerciseEditAdapter(exercises);
        recyclerViewExercises.setAdapter(exerciseAdapter);

        // Setup drag and drop
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(
                new ExerciseDragCallback(exerciseAdapter)
        );
        itemTouchHelper.attachToRecyclerView(recyclerViewExercises);

        // Setup item click listeners
        exerciseAdapter.setOnItemClickListener(new ExerciseEditAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                editExercise(position);
            }

            @Override
            public void onDeleteClick(int position) {
                deleteExercise(position);
            }
        });

        updateEmptyState();
    }

    private void setupListeners() {
        fabAddExercise.setOnClickListener(v -> {
            showAddExerciseDialog();
        });
    }

    private void showAddExerciseDialog() {
        AddExerciseDialog dialog = new AddExerciseDialog(getContext(), null);
        dialog.setOnSaveListener(exercise -> {
            exercises.add(exercise);
            exerciseAdapter.notifyItemInserted(exercises.size() - 1);
            updateExerciseCount();
            updateEmptyState();
        });
        dialog.show();
    }

    private void editExercise(int position) {
        Exercise exercise = exercises.get(position);
        AddExerciseDialog dialog = new AddExerciseDialog(getContext(), exercise);
        dialog.setOnSaveListener(updatedExercise -> {
            exercises.set(position, updatedExercise);
            exerciseAdapter.notifyItemChanged(position);
        });
        dialog.show();
    }

    private void deleteExercise(int position) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Exercise")
                .setMessage("Are you sure you want to delete this exercise?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    exercises.remove(position);
                    exerciseAdapter.notifyItemRemoved(position);
                    updateExerciseCount();
                    updateEmptyState();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateExerciseCount() {
        int count = exercises.size();
        tvExerciseCount.setText(count + " exercise" + (count != 1 ? "s" : ""));
    }

    private void updateEmptyState() {
        if (exercises.isEmpty()) {
            recyclerViewExercises.setVisibility(View.GONE);
            emptyStateExercises.setVisibility(View.VISIBLE);
        } else {
            recyclerViewExercises.setVisibility(View.VISIBLE);
            emptyStateExercises.setVisibility(View.GONE);
        }
        updateExerciseCount();
    }

    // Getter for exercises
    public List<Exercise> getExercises() {
        return exercises;
    }

    public boolean validateForm() {
        if (exercises.isEmpty()) {
            // Show error message
            new AlertDialog.Builder(getContext())
                    .setTitle("Missing Exercises")
                    .setMessage("Please add at least one exercise to the workout")
                    .setPositiveButton("OK", null)
                    .show();
            return false;
        }
        return true;
    }
}