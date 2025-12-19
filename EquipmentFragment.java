package com.example.runna;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class EquipmentFragment extends Fragment {

    // UI Components
    private ChipGroup chipGroupEquipment;
    private TextInputEditText etCustomEquipment;
    private TextInputLayout tilCustomEquipment;
    private TextInputEditText etInstructions;
    private Slider sliderRestTime;
    private MaterialCardView cardSchedule;
    private TextView tvScheduleDate;

    // Data
    private Set<String> selectedEquipment = new HashSet<>();
    private List<String> customEquipment = new ArrayList<>();
    private Date scheduledDate;
    private CreateWorkoutActivity activity;

    // Date formatter
    private SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault());
    private Calendar calendar = Calendar.getInstance();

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
        View view = inflater.inflate(R.layout.fragment_step_equipment, container, false);

        initViews(view);
        setupListeners();
        setupValidation();

        return view;
    }

    private void initViews(View view) {
        chipGroupEquipment = view.findViewById(R.id.chipGroupEquipment);
        etCustomEquipment = view.findViewById(R.id.etCustomEquipment);
        tilCustomEquipment = view.findViewById(R.id.tilCustomEquipment);
        etInstructions = view.findViewById(R.id.etInstructions);
        sliderRestTime = view.findViewById(R.id.sliderRestTime);
        cardSchedule = view.findViewById(R.id.cardSchedule);
        tvScheduleDate = view.findViewById(R.id.tvScheduleDate);

        // Set default values
        sliderRestTime.setValue(60); // Default 60 seconds

        // Set up equipment chips
        setupEquipmentChips();
    }

    private void setupEquipmentChips() {
        // Add chip listeners
        for (int i = 0; i < chipGroupEquipment.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupEquipment.getChildAt(i);
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedEquipment.add(chip.getText().toString());
                } else {
                    selectedEquipment.remove(chip.getText().toString());
                }
            });
        }
    }

    private void setupListeners() {
        // Custom equipment input
        etCustomEquipment.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String customEq = s.toString().trim();
                if (!customEq.isEmpty() && customEq.endsWith(",")) {
                    String equipment = customEq.substring(0, customEq.length() - 1).trim();
                    if (!equipment.isEmpty()) {
                        addCustomEquipment(equipment);
                        etCustomEquipment.setText("");
                    }
                }
            }
        });

        // Schedule card click
        cardSchedule.setOnClickListener(v -> {
            showDatePicker();
        });
    }

    private void setupValidation() {
        // No validation needed for this fragment
    }

    private void addCustomEquipment(String equipment) {
        if (!customEquipment.contains(equipment)) {
            customEquipment.add(equipment);

            // Create and add a new chip
            Chip chip = new Chip(requireContext());
            chip.setText(equipment);
            chip.setCloseIconVisible(true);
            chip.setCheckable(false);
            chip.setClickable(false);

            chip.setOnCloseIconClickListener(v -> {
                chipGroupEquipment.removeView(chip);
                customEquipment.remove(equipment);
            });

            chipGroupEquipment.addView(chip);
        }
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    scheduledDate = calendar.getTime();
                    tvScheduleDate.setText(dateFormat.format(scheduledDate));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);

        // Set maximum date to 1 year from now
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.YEAR, 1);
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());

        datePickerDialog.show();
    }

    // Getters for data
    public List<String> getEquipment() {
        List<String> allEquipment = new ArrayList<>(selectedEquipment);
        allEquipment.addAll(customEquipment);
        return allEquipment;
    }

    public String getInstructions() {
        return etInstructions.getText().toString().trim();
    }

    public int getRestTime() {
        return (int) sliderRestTime.getValue();
    }

    public Date getScheduledDate() {
        return scheduledDate;
    }

    public boolean isScheduled() {
        return scheduledDate != null;
    }

    public void loadEquipmentData(Workout workout) {
        if (workout != null) {
            // Load instructions
            // Note: You might want to add instructions field to Workout model
            // etInstructions.setText(workout.getInstructions());

            // Load scheduled date
            // scheduledDate = workout.getScheduledDate();
            // if (scheduledDate != null) {
            //     tvScheduleDate.setText(dateFormat.format(scheduledDate));
            // }
        }
    }
}