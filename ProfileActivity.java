package com.example.runna;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity {

    // UI Components
    private MaterialToolbar toolbar;
    private CircleImageView ivProfile;
    private TextView tvUserName;
    private TextView tvUserEmail;
    private TextView tvMemberSince;
    private TextView tvWorkoutsCount;
    private TextView tvStreakCount;
    private TextView tvHoursCount;
    private MaterialButton btnEditProfile;

    // Settings switches
    private SwitchMaterial switchDarkMode;
    private SwitchMaterial switchNotifications;
    private SwitchMaterial switchSound;
    private SwitchMaterial switchHaptic;
    private SwitchMaterial switchAutoPlay;
    private SwitchMaterial switchCountdown;
    private SwitchMaterial switchVoice;

    // Unit buttons
    private MaterialButton btnWeightUnit;
    private MaterialButton btnDistanceUnit;

    // Action buttons
    private Button btnLogout;
    private BottomNavigationView bottomNavigationView;

    // Data
    private User currentUser;
    private SharedPreferencesHelper prefsHelper;

    // Constants
    private static final String[] WEIGHT_UNITS = {"kg", "lbs"};
    private static final String[] DISTANCE_UNITS = {"km", "miles"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply theme before setting content view
        ThemeManager.applyTheme(this);

        setContentView(R.layout.activity_profile);

        // Initialize SharedPreferences helper
        prefsHelper = new SharedPreferencesHelper(this);

        // Load current user
        currentUser = prefsHelper.getUser();
        if (currentUser == null) {
            // Create demo user for testing
            currentUser = createDemoUser();
            prefsHelper.saveUser(currentUser);
        }

        // Initialize all views
        initViews();

        // Setup toolbar
        setupToolbar();

        // Setup user data
        setupUserData();

        // Setup preferences
        setupPreferences();

        // Setup listeners
        setupListeners();

        // Setup bottom navigation
        setupBottomNavigation();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        ivProfile = findViewById(R.id.ivProfile);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvMemberSince = findViewById(R.id.tvMemberSince);
        tvWorkoutsCount = findViewById(R.id.tvWorkoutsCount);
        tvStreakCount = findViewById(R.id.tvStreakCount);
        tvHoursCount = findViewById(R.id.tvHoursCount);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        // Settings switches
        switchDarkMode = findViewById(R.id.switchDarkMode);
        switchNotifications = findViewById(R.id.switchNotifications);
        switchSound = findViewById(R.id.switchSound);
        switchHaptic = findViewById(R.id.switchHaptic);
        switchAutoPlay = findViewById(R.id.switchAutoPlay);
        switchCountdown = findViewById(R.id.switchCountdown);
        switchVoice = findViewById(R.id.switchVoice);

        // Unit buttons
        btnWeightUnit = findViewById(R.id.btnWeightUnit);
        btnDistanceUnit = findViewById(R.id.btnDistanceUnit);

        // Action buttons
        btnLogout = findViewById(R.id.btnLogout);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Set selected item
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> {
            onBackPressed();
        });
    }

    private User createDemoUser() {
        User demoUser = new User("demo_user_123", "John Doe", "john.doe@email.com");
        demoUser.setWorkoutsCompleted(42);
        demoUser.setCurrentStreak(7);
        demoUser.setTotalHours(156);
        return demoUser;
    }

    private void setupUserData() {
        if (currentUser != null) {
            tvUserName.setText(currentUser.getName());
            tvUserEmail.setText(currentUser.getEmail());
            tvMemberSince.setText(currentUser.getFormattedJoinDate());
            tvWorkoutsCount.setText(String.valueOf(currentUser.getWorkoutsCompleted()));
            tvStreakCount.setText(String.valueOf(currentUser.getCurrentStreak()));
            tvHoursCount.setText(String.valueOf(currentUser.getTotalHours()));

            // Load profile image if available
            // In production, you would use Glide to load from URL
            // For now, using default placeholder
        }
    }

    private void setupPreferences() {
        // Load preferences from SharedPreferences
        switchDarkMode.setChecked(prefsHelper.isDarkMode());
        switchNotifications.setChecked(prefsHelper.isNotificationsEnabled());
        switchSound.setChecked(prefsHelper.isSoundEnabled());
        switchHaptic.setChecked(prefsHelper.isHapticEnabled());
        switchAutoPlay.setChecked(prefsHelper.isAutoPlayEnabled());
        switchCountdown.setChecked(prefsHelper.isCountdownEnabled());
        switchVoice.setChecked(prefsHelper.isVoiceGuidanceEnabled());

        // Set unit buttons text
        btnWeightUnit.setText(prefsHelper.getWeightUnit());
        btnDistanceUnit.setText(prefsHelper.getDistanceUnit());

        // Also update user object
        if (currentUser != null) {
            currentUser.setDarkMode(prefsHelper.isDarkMode());
            currentUser.setNotifications(prefsHelper.isNotificationsEnabled());
            currentUser.setSoundEffects(prefsHelper.isSoundEnabled());
            currentUser.setHapticFeedback(prefsHelper.isHapticEnabled());
            currentUser.setAutoPlay(prefsHelper.isAutoPlayEnabled());
            currentUser.setCountdownTimer(prefsHelper.isCountdownEnabled());
            currentUser.setVoiceGuidance(prefsHelper.isVoiceGuidanceEnabled());
            currentUser.setWeightUnit(prefsHelper.getWeightUnit());
            currentUser.setDistanceUnit(prefsHelper.getDistanceUnit());
        }
    }

    private void setupListeners() {
        // Edit profile button
        btnEditProfile.setOnClickListener(v -> {
            showEditProfileDialog();
        });

        // Dark mode switch
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsHelper.setDarkMode(isChecked);
            if (currentUser != null) {
                currentUser.setDarkMode(isChecked);
                prefsHelper.saveUser(currentUser);
            }

            // Apply theme change immediately
            ThemeManager.applyTheme(this, isChecked);
            recreate();
        });

        // Notifications switch
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsHelper.setNotifications(isChecked);
            if (currentUser != null) {
                currentUser.setNotifications(isChecked);
                prefsHelper.saveUser(currentUser);
            }
            showToast("Notifications " + (isChecked ? "enabled" : "disabled"));
        });

        // Sound switch
        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsHelper.setSound(isChecked);
            if (currentUser != null) {
                currentUser.setSoundEffects(isChecked);
                prefsHelper.saveUser(currentUser);
            }
            showToast("Sound effects " + (isChecked ? "enabled" : "disabled"));
        });

        // Haptic feedback switch
        switchHaptic.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsHelper.setHaptic(isChecked);
            if (currentUser != null) {
                currentUser.setHapticFeedback(isChecked);
                prefsHelper.saveUser(currentUser);
            }
            showToast("Haptic feedback " + (isChecked ? "enabled" : "disabled"));
        });

        // Auto-play switch
        switchAutoPlay.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsHelper.setAutoPlay(isChecked);
            if (currentUser != null) {
                currentUser.setAutoPlay(isChecked);
                prefsHelper.saveUser(currentUser);
            }
            showToast("Auto-play " + (isChecked ? "enabled" : "disabled"));
        });

        // Countdown timer switch
        switchCountdown.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsHelper.setCountdown(isChecked);
            if (currentUser != null) {
                currentUser.setCountdownTimer(isChecked);
                prefsHelper.saveUser(currentUser);
            }
            showToast("Countdown timer " + (isChecked ? "enabled" : "disabled"));
        });

        // Voice guidance switch
        switchVoice.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsHelper.setVoiceGuidance(isChecked);
            if (currentUser != null) {
                currentUser.setVoiceGuidance(isChecked);
                prefsHelper.saveUser(currentUser);
            }
            showToast("Voice guidance " + (isChecked ? "enabled" : "disabled"));
        });

        // Weight unit button
        btnWeightUnit.setOnClickListener(v -> {
            showUnitSelectionDialog("Weight Unit", WEIGHT_UNITS, prefsHelper.getWeightUnit(),
                    selectedUnit -> {
                        prefsHelper.setWeightUnit(selectedUnit);
                        btnWeightUnit.setText(selectedUnit);
                        if (currentUser != null) {
                            currentUser.setWeightUnit(selectedUnit);
                            prefsHelper.saveUser(currentUser);
                        }
                        showToast("Weight unit changed to " + selectedUnit);
                    });
        });

        // Distance unit button
        btnDistanceUnit.setOnClickListener(v -> {
            showUnitSelectionDialog("Distance Unit", DISTANCE_UNITS, prefsHelper.getDistanceUnit(),
                    selectedUnit -> {
                        prefsHelper.setDistanceUnit(selectedUnit);
                        btnDistanceUnit.setText(selectedUnit);
                        if (currentUser != null) {
                            currentUser.setDistanceUnit(selectedUnit);
                            prefsHelper.saveUser(currentUser);
                        }
                        showToast("Distance unit changed to " + selectedUnit);
                    });
        });

        // Data & Privacy items
        setupDataPrivacyListeners();

        // Logout button
        btnLogout.setOnClickListener(v -> {
            showLogoutConfirmation();
        });
    }

    private void setupDataPrivacyListeners() {
        // Backup Data
        findViewById(R.id.backupDataItem).setOnClickListener(v -> {
            showBackupDialog();
        });

        // Export Data
        findViewById(R.id.exportDataItem).setOnClickListener(v -> {
            showExportDialog();
        });

        // Privacy Policy
        findViewById(R.id.privacyPolicyItem).setOnClickListener(v -> {
            showPrivacyPolicy();
        });

        // Terms of Service
        findViewById(R.id.termsItem).setOnClickListener(v -> {
            showTermsOfService();
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(ProfileActivity.this, HomeActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_workouts) {
                startActivity(new Intent(ProfileActivity.this, WorkoutsActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_checklist) {
                startActivity(new Intent(ProfileActivity.this, ChecklistActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                // Already on profile
                return true;
            }

            return false;
        });
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Profile");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        builder.setView(dialogView);

        androidx.appcompat.widget.AppCompatEditText etName = dialogView.findViewById(R.id.etName);
        androidx.appcompat.widget.AppCompatEditText etEmail = dialogView.findViewById(R.id.etEmail);

        // Pre-fill current values
        etName.setText(currentUser.getName());
        etEmail.setText(currentUser.getEmail());

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = etName.getText().toString().trim();
            String newEmail = etEmail.getText().toString().trim();

            if (newName.isEmpty()) {
                showToast("Name cannot be empty");
                return;
            }

            if (!isValidEmail(newEmail)) {
                showToast("Please enter a valid email");
                return;
            }

            // Update user
            currentUser.setName(newName);
            currentUser.setEmail(newEmail);

            // Save to SharedPreferences
            prefsHelper.saveUser(currentUser);

            // Update UI
            setupUserData();

            showToast("Profile updated successfully");
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private void showUnitSelectionDialog(String title, String[] units, String currentUnit,
                                         OnUnitSelectedListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);

        int checkedItem = 0;
        for (int i = 0; i < units.length; i++) {
            if (units[i].equals(currentUnit)) {
                checkedItem = i;
                break;
            }
        }

        builder.setSingleChoiceItems(units, checkedItem, (dialog, which) -> {
            String selectedUnit = units[which];
            listener.onUnitSelected(selectedUnit);
            dialog.dismiss();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    interface OnUnitSelectedListener {
        void onUnitSelected(String unit);
    }

    private void showBackupDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Backup Data")
                .setMessage("Your workout data will be backed up to the cloud. This may take a moment.")
                .setPositiveButton("Backup", (dialog, which) -> {
                    // In production, implement actual backup to Firebase
                    showToast("Backup started...");
                    simulateBackup();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void simulateBackup() {
        // Simulate backup process
        new android.os.Handler().postDelayed(() -> {
            showToast("Backup completed successfully!");
        }, 2000);
    }

    private void showExportDialog() {
        String[] exportOptions = {"CSV File", "JSON File", "PDF Report"};

        new AlertDialog.Builder(this)
                .setTitle("Export Data")
                .setItems(exportOptions, (dialog, which) -> {
                    String format = exportOptions[which];
                    showToast("Exporting data as " + format + "...");

                    // In production, implement actual export
                    simulateExport(format);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void simulateExport(String format) {
        new android.os.Handler().postDelayed(() -> {
            showToast("Data exported as " + format + " successfully!");
        }, 1500);
    }

    private void showPrivacyPolicy() {
        new AlertDialog.Builder(this)
                .setTitle("Privacy Policy")
                .setMessage("This is a placeholder for the Privacy Policy. In a production app, this would link to your actual privacy policy document.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showTermsOfService() {
        new AlertDialog.Builder(this)
                .setTitle("Terms of Service")
                .setMessage("This is a placeholder for the Terms of Service. In a production app, this would link to your actual terms document.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    performLogout();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        // Clear user data from SharedPreferences
        prefsHelper.clearAll();

        // Show logout message
        showToast("Logged out successfully");

        // Navigate to login screen
        // In production, you would navigate to your LoginActivity
        // For now, go back to HomeActivity (which should handle non-logged in state)
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();

        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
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