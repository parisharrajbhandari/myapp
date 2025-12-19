package com.example.runna;

import android.app.Dialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

    public class AddExerciseDialog extends Dialog {

    private TextInputEditText etExerciseName;
    private TextInputEditText etSets;
    private TextInputEditText etReps;
    private TextInputEditText etWeight;
    private TextInputEditText etRestTime;
    private TextInputEditText etEquipment;
    private TextInputEditText etInstructions;

    private TextInputLayout tilExerciseName;
    private TextInputLayout tilSets;
    private TextInputLayout tilReps;

    private Button btnSave;
    private Button btnCancel;

    private Exercise exercise;
    private OnSaveListener saveListener;

    public interface OnSaveListener {
        void onSave(Exercise exercise);
    }

    public AddExerciseDialog(Context context, Exercise existingExercise) {
        super(context);
        this.exercise = existingExercise;
        init();
    }

    private void init() {
        setContentView(R.layout.dialog_add_exercise);
        setTitle(exercise == null ? "Add Exercise" : "Edit Exercise");

        initViews();
        setupListeners();
        populateFields();
        setupValidation();
    }

    private void initViews() {
        etExerciseName = findViewById(R.id.etExerciseName);
        etSets = findViewById(R.id.etSets);
        etReps = findViewById(R.id.etReps);
        etWeight = findViewById(R.id.etWeight);
        etRestTime = findViewById(R.id.etRestTime);
        etEquipment = findViewById(R.id.etEquipment);
        etInstructions = findViewById(R.id.etInstructions);

        tilExerciseName = findViewById(R.id.tilExerciseName);
        tilSets = findViewById(R.id.tilSets);
        tilReps = findViewById(R.id.tilReps);

        btnSave = findViewById(R.id.btnSaveExercise);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> {
            if (validateForm()) {
                saveExercise();
                dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dismiss());
    }

    private void populateFields() {
        if (exercise != null) {
            etExerciseName.setText(exercise.getName());
            etSets.setText(String.valueOf(exercise.getSets()));
            etReps.setText(String.valueOf(exercise.getReps()));
            etWeight.setText(exercise.getWeight() > 0 ? String.valueOf(exercise.getWeight()) : "");
            etRestTime.setText(exercise.getRestTime() > 0 ? String.valueOf(exercise.getRestTime()) : "60");
            etEquipment.setText(exercise.getEquipment());
            etInstructions.setText(exercise.getInstructions());
        }
    }

    private void setupValidation() {
        etExerciseName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                validateExerciseName();
            }
        });

        etSets.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                validateSets();
            }
        });

        etReps.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                validateReps();
            }
        });
    }

    private boolean validateForm() {
        boolean isValid = true;

        if (!validateExerciseName()) isValid = false;
        if (!validateSets()) isValid = false;
        if (!validateReps()) isValid = false;

        return isValid;
    }

    private boolean validateExerciseName() {
        String name = etExerciseName.getText().toString().trim();
        if (name.isEmpty()) {
            tilExerciseName.setError("Exercise name is required");
            return false;
        } else if (name.length() < 2) {
            tilExerciseName.setError("Name must be at least 2 characters");
            return false;
        } else {
            tilExerciseName.setError(null);
            return true;
        }
    }

    private boolean validateSets() {
        try {
            int sets = Integer.parseInt(etSets.getText().toString());
            if (sets <= 0) {
                tilSets.setError("Sets must be greater than 0");
                return false;
            } else if (sets > 20) {
                tilSets.setError("Maximum 20 sets");
                return false;
            } else {
                tilSets.setError(null);
                return true;
            }
        } catch (NumberFormatException e) {
            tilSets.setError("Enter a valid number");
            return false;
        }
    }

    private boolean validateReps() {
        try {
            int reps = Integer.parseInt(etReps.getText().toString());
            if (reps <= 0) {
                tilReps.setError("Reps must be greater than 0");
                return false;
            } else if (reps > 100) {
                tilReps.setError("Maximum 100 reps");
                return false;
            } else {
                tilReps.setError(null);
                return true;
            }
        } catch (NumberFormatException e) {
            tilReps.setError("Enter a valid number");
            return false;
        }
    }

    private void saveExercise() {
        Exercise newExercise;
        if (exercise == null) {
            newExercise = new Exercise();
            newExercise.setId(String.valueOf(System.currentTimeMillis()));
        } else {
            newExercise = exercise;
        }

        newExercise.setName(etExerciseName.getText().toString().trim());
        newExercise.setSets(Integer.parseInt(etSets.getText().toString()));
        newExercise.setReps(Integer.parseInt(etReps.getText().toString()));

        try {
            newExercise.setWeight(Integer.parseInt(etWeight.getText().toString()));
        } catch (NumberFormatException e) {
            newExercise.setWeight(0);
        }

        try {
            newExercise.setRestTime(Integer.parseInt(etRestTime.getText().toString()));
        } catch (NumberFormatException e) {
            newExercise.setRestTime(60); // Default 60 seconds
        }

        newExercise.setEquipment(etEquipment.getText().toString().trim());
        newExercise.setInstructions(etInstructions.getText().toString().trim());

        if (saveListener != null) {
            saveListener.onSave(newExercise);
        }
    }

    public void setOnSaveListener(OnSaveListener listener) {
        this.saveListener = listener;
    }
}