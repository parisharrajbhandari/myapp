package com.example.runna;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class BasicInfoFragment extends Fragment {

    // UI Components
    private MaterialCardView cardImageUpload;
    private ImageView ivWorkoutImage;
    private LinearLayout layoutUploadOverlay;
    private ImageButton btnRemoveImage;
    private TextInputEditText etWorkoutName;
    private TextInputEditText etDescription;
    private TextInputEditText etDuration;
    private ChipGroup chipGroupType;
    private Slider sliderDifficulty;
    private TextInputLayout tilWorkoutName;

    // Data
    private Uri selectedImageUri;
    private CreateWorkoutActivity activity;

    // Image picker launcher
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        activity = (CreateWorkoutActivity) getActivity();

        // Initialize image picker launcher
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            ivWorkoutImage.setImageURI(selectedImageUri);
                            layoutUploadOverlay.setVisibility(View.GONE);
                            btnRemoveImage.setVisibility(View.VISIBLE);
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_step_basic_info, container, false);

        initViews(view);
        setupListeners();
        setupValidation();

        return view;
    }

    private void initViews(View view) {
        cardImageUpload = view.findViewById(R.id.cardImageUpload);
        ivWorkoutImage = view.findViewById(R.id.ivWorkoutImage);
        layoutUploadOverlay = view.findViewById(R.id.layoutUploadOverlay);
        btnRemoveImage = view.findViewById(R.id.btnRemoveImage);
        etWorkoutName = view.findViewById(R.id.etWorkoutName);
        etDescription = view.findViewById(R.id.etDescription);
        etDuration = view.findViewById(R.id.etDuration);
        chipGroupType = view.findViewById(R.id.chipGroupType);
        sliderDifficulty = view.findViewById(R.id.sliderDifficulty);
        tilWorkoutName = view.findViewById(R.id.tilWorkoutName);

        // Set default values
        sliderDifficulty.setValue(2);

        // Select first chip by default
        Chip firstChip = (Chip) chipGroupType.getChildAt(0);
        if (firstChip != null) {
            firstChip.setChecked(true);
        }
    }

    private void setupListeners() {
        // Image upload
        cardImageUpload.setOnClickListener(v -> {
            openImagePicker();
        });

        // Remove image
        btnRemoveImage.setOnClickListener(v -> {
            selectedImageUri = null;
            ivWorkoutImage.setImageResource(R.drawable.ic_image_placeholder);
            layoutUploadOverlay.setVisibility(View.VISIBLE);
            btnRemoveImage.setVisibility(View.GONE);
        });

        // Workout type selection
        chipGroupType.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                // Keep one selected
                Chip firstChip = (Chip) chipGroupType.getChildAt(0);
                if (firstChip != null) {
                    firstChip.setChecked(true);
                }
            }
        });
    }

    private void setupValidation() {
        etWorkoutName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                validateWorkoutName();
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void validateWorkoutName() {
        String name = etWorkoutName.getText().toString().trim();
        if (name.isEmpty()) {
            tilWorkoutName.setError("Workout name is required");
        } else if (name.length() < 3) {
            tilWorkoutName.setError("Name must be at least 3 characters");
        } else {
            tilWorkoutName.setError(null);
        }
    }

    // Getters for data
    public String getWorkoutName() {
        return etWorkoutName.getText().toString().trim();
    }

    public String getDescription() {
        return etDescription.getText().toString().trim();
    }

    public String getWorkoutType() {
        int checkedId = chipGroupType.getCheckedChipId();
        if (checkedId != View.NO_ID) {
            Chip chip = chipGroupType.findViewById(checkedId);
            return chip.getText().toString();
        }
        return "Strength";
    }

    public int getDuration() {
        try {
            return Integer.parseInt(etDuration.getText().toString());
        } catch (NumberFormatException e) {
            return 30; // Default 30 minutes
        }
    }

    public int getDifficulty() {
        return (int) sliderDifficulty.getValue();
    }

    public Uri getImageUri() {
        return selectedImageUri;
    }

    public boolean validateForm() {
        validateWorkoutName();

        String name = getWorkoutName();
        if (name.isEmpty()) {
            tilWorkoutName.setError("Workout name is required");
            return false;
        }

        if (name.length() < 3) {
            tilWorkoutName.setError("Name must be at least 3 characters");
            return false;
        }

        return true;
    }
}