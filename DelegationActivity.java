package com.example.runna;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.telephony.SmsManager;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.ArrayList;
import java.util.List;

public class DelegationActivity extends AppCompatActivity {

    // UI Components
    private MaterialToolbar toolbar;
    private ChipGroup chipGroupContacts;
    private MaterialButton btnAddContact;
    private MaterialCardView cardChecklist;
    private TextView tvSelectedChecklist;
    private TextView tvItemCount;
    private TextView tvMessagePreview;
    private SwitchMaterial switchLocation;
    private SwitchMaterial switchTime;
    private SwitchMaterial switchReminder;
    private MaterialButton btnPreview;
    private MaterialButton btnSend;

    // Data
    private List<Contact> selectedContacts = new ArrayList<>();
    private List<ChecklistItem> checklistItems = new ArrayList<>();
    private List<Workout> selectedWorkouts = new ArrayList<>();

    // Permissions
    private static final int PERMISSION_REQUEST_CONTACTS = 100;
    private static final int PERMISSION_REQUEST_SMS = 101;
    private static final int CONTACT_PICKER_REQUEST = 200;

    // Location (for demo purposes)
    private String currentLocation = "Main Gym - 123 Fitness St";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delegation);

        // Get data passed from ChecklistActivity
        getIntentData();

        // Initialize all views
        initViews();

        // Setup toolbar
        setupToolbar();

        // Setup listeners
        setupListeners();

        // Update UI
        updateMessagePreview();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        chipGroupContacts = findViewById(R.id.chipGroupContacts);
        btnAddContact = findViewById(R.id.btnAddContact);
        cardChecklist = findViewById(R.id.cardChecklist);
        tvSelectedChecklist = findViewById(R.id.tvSelectedChecklist);
        tvItemCount = findViewById(R.id.tvItemCount);
        tvMessagePreview = findViewById(R.id.tvMessagePreview);
        switchLocation = findViewById(R.id.switchLocation);
        switchTime = findViewById(R.id.switchTime);
        switchReminder = findViewById(R.id.switchReminder);
        btnPreview = findViewById(R.id.btnPreview);
        btnSend = findViewById(R.id.btnSend);
    }

    private void getIntentData() {
        // Check if coming from ChecklistActivity
        if (getIntent().hasExtra("checklist_items")) {
            // In real app, you would pass actual checklist data
            // For now, we'll use sample data
            loadSampleData();
        }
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

    private void setupListeners() {
        // Add contact button
        btnAddContact.setOnClickListener(v -> {
            requestContactsPermission();
        });

        // Checklist selection
        cardChecklist.setOnClickListener(v -> {
            showChecklistSelectionDialog();
        });

        // Preview button
        btnPreview.setOnClickListener(v -> {
            showFullPreviewDialog();
        });

        // Send button
        btnSend.setOnClickListener(v -> {
            sendSMS();
        });

        // Switch listeners to update preview
        switchLocation.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateMessagePreview();
        });

        switchTime.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateMessagePreview();
        });

        switchReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateMessagePreview();
        });
    }

    private void loadSampleData() {
        // Create sample workouts
        Workout workout1 = new Workout("1", "Full Body Strength", "Complete full body workout", "Strength", 45);
        Workout workout2 = new Workout("2", "Morning Cardio", "High intensity cardio session", "Cardio", 30);

        // Create sample exercises with equipment
        List<Exercise> exercises1 = new ArrayList<>();
        exercises1.add(new Exercise("e1", "Push-ups", 3, 15));
        exercises1.add(new Exercise("e2", "Dumbbell Rows", 3, 12));
        exercises1.get(1).setEquipment("Dumbbells");
        exercises1.add(new Exercise("e3", "Barbell Squats", 4, 10));
        exercises1.get(2).setEquipment("Barbell");
        workout1.setExercises(exercises1);

        List<Exercise> exercises2 = new ArrayList<>();
        exercises2.add(new Exercise("e4", "Running", 1, 20));
        exercises2.get(0).setEquipment("Treadmill");
        workout2.setExercises(exercises2);

        selectedWorkouts.clear();
        selectedWorkouts.add(workout1);
        selectedWorkouts.add(workout2);

        // Generate checklist items
        checklistItems = ChecklistGenerator.generateChecklist(selectedWorkouts);

        // Update UI
        updateChecklistDisplay();
    }

    private void updateChecklistDisplay() {
        if (!selectedWorkouts.isEmpty()) {
            StringBuilder workoutNames = new StringBuilder();
            for (int i = 0; i < selectedWorkouts.size(); i++) {
                workoutNames.append(selectedWorkouts.get(i).getName());
                if (i < selectedWorkouts.size() - 1) {
                    workoutNames.append(" + ");
                }
            }

            if (workoutNames.length() > 30) {
                tvSelectedChecklist.setText(workoutNames.substring(0, 27) + "...");
            } else {
                tvSelectedChecklist.setText(workoutNames.toString());
            }

            tvItemCount.setText(checklistItems.size() + " items");
        }
    }

    private void requestContactsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    PERMISSION_REQUEST_CONTACTS);
        } else {
            openContactPicker();
        }
    }

    private void openContactPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
        intent.setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
        startActivityForResult(intent, CONTACT_PICKER_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CONTACTS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openContactPicker();
            } else {
                Toast.makeText(this, "Contacts permission denied", Toast.LENGTH_SHORT).show();
                // Fallback: Allow manual phone number input
                showManualContactDialog();
            }
        } else if (requestCode == PERMISSION_REQUEST_SMS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendSMSMessages();
            } else {
                Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show();
                openSMSIntent();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CONTACT_PICKER_REQUEST && resultCode == RESULT_OK) {
            Uri contactUri = data.getData();
            if (contactUri != null) {
                addContactFromUri(contactUri);
            }
        }
    }

    private void addContactFromUri(Uri contactUri) {
        try {
            ContentResolver contentResolver = getContentResolver();
            Cursor cursor = contentResolver.query(contactUri, null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                String contactId = cursor.getString(cursor.getColumnIndexOrThrow(
                        ContactsContract.Contacts._ID));
                String displayName = cursor.getString(cursor.getColumnIndexOrThrow(
                        ContactsContract.Contacts.DISPLAY_NAME));

                // Get phone number
                Cursor phoneCursor = contentResolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        null,
                        ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                        new String[]{contactId},
                        null);

                if (phoneCursor != null && phoneCursor.moveToFirst()) {
                    String phoneNumber = phoneCursor.getString(phoneCursor.getColumnIndexOrThrow(
                            ContactsContract.CommonDataKinds.Phone.NUMBER));

                    phoneNumber = phoneNumber.replaceAll("[^0-9+]", "");

                    // Create and add contact
                    Contact contact = new Contact(contactId, displayName, phoneNumber);
                    addContactToSelection(contact);

                    phoneCursor.close();
                }
            }

            if (cursor != null) {
                cursor.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading contact", Toast.LENGTH_SHORT).show();
        }
    }

    private void addContactToSelection(Contact contact) {
        // Check if contact already selected
        for (Contact selected : selectedContacts) {
            if (selected.getId().equals(contact.getId())) {
                Toast.makeText(this, contact.getName() + " already added", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        selectedContacts.add(contact);
        addContactChip(contact);

        Toast.makeText(this, "Added: " + contact.getName(), Toast.LENGTH_SHORT).show();
    }

    private void addContactChip(Contact contact) {
        Chip chip = new Chip(this);
        chip.setText(contact.getName());
        chip.setCloseIconVisible(true);

        // Set chip style
        chip.setChipBackgroundColorResource(R.color.chip_colors);
        chip.setTextColor(getResources().getColor(R.color.text_primary_light));

        // Set close icon listener
        chip.setOnCloseIconClickListener(v -> {
            chipGroupContacts.removeView(chip);
            removeContactFromSelection(contact.getId());
        });

        chipGroupContacts.addView(chip);
    }

    private void removeContactFromSelection(String contactId) {
        for (int i = 0; i < selectedContacts.size(); i++) {
            if (selectedContacts.get(i).getId().equals(contactId)) {
                selectedContacts.remove(i);
                break;
            }
        }
    }

    private void showManualContactDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Contact Manually");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_contact, null);
        builder.setView(dialogView);

        androidx.appcompat.widget.AppCompatEditText etName = dialogView.findViewById(R.id.etName);
        androidx.appcompat.widget.AppCompatEditText etPhone = dialogView.findViewById(R.id.etPhone);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Please enter name and phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            phone = phone.replaceAll("[^0-9+]", "");

            if (phone.length() < 10) {
                Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            Contact contact = new Contact("manual_" + System.currentTimeMillis(), name, phone);
            addContactToSelection(contact);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showChecklistSelectionDialog() {
        // In production, you would fetch actual checklists from database
        // For now, show a simple dialog

        String[] checklistOptions = {
                "Today's Full Body Workout (8 items)",
                "Morning Cardio Session (5 items)",
                "Weekly Strength Plan (12 items)",
                "Yoga & Stretching (6 items)"
        };

        new AlertDialog.Builder(this)
                .setTitle("Select Checklist")
                .setItems(checklistOptions, (dialog, which) -> {
                    // For demo, just update the text
                    tvSelectedChecklist.setText(checklistOptions[which].split("\\(")[0].trim());
                    tvItemCount.setText(which * 2 + 8 + " items");

                    // In production, you would load the actual checklist
                    updateMessagePreview();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateMessagePreview() {
        if (checklistItems.isEmpty() || selectedWorkouts.isEmpty()) {
            tvMessagePreview.setText("No checklist selected. Please select a checklist first.");
            return;
        }

        // Generate message using ChecklistGenerator
        String message = ChecklistGenerator.generateDelegationSummary(selectedWorkouts, checklistItems);

        // Add additional information based on switches
        StringBuilder fullMessage = new StringBuilder(message);

        if (switchTime.isChecked()) {
            fullMessage.append("\n\n⏰ Suggested Time: ");
            fullMessage.append(getSuggestedTime());
        }

        if (switchLocation.isChecked() && currentLocation != null) {
            fullMessage.append("\n\n📍 Location: ");
            fullMessage.append(currentLocation);
        }

        if (switchReminder.isChecked()) {
            fullMessage.append("\n\n🔔 Reminder: Don't forget to bring everything!");
        }

        // Update preview (show first 300 characters)
        String preview = fullMessage.toString();
        if (preview.length() > 300) {
            preview = preview.substring(0, 300) + "...\n\n[Message continues]";
        }

        tvMessagePreview.setText(preview);
    }

    private String getSuggestedTime() {
        // Simple logic for demo - in production, use actual workout schedule
        return "Today, 6:00 PM - 7:00 PM";
    }

    private void showFullPreviewDialog() {
        if (selectedContacts.isEmpty()) {
            Toast.makeText(this, "Please add at least one contact", Toast.LENGTH_SHORT).show();
            return;
        }

        if (checklistItems.isEmpty()) {
            Toast.makeText(this, "No checklist selected", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate full message
        String fullMessage = generateFullMessage();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Message Preview");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_message_preview, null);
        builder.setView(dialogView);

        TextView tvRecipients = dialogView.findViewById(R.id.tvRecipients);
        TextView tvMessage = dialogView.findViewById(R.id.tvMessage);
        TextView tvCharCount = dialogView.findViewById(R.id.tvCharCount);

        // Show recipients
        StringBuilder recipientsText = new StringBuilder("To: ");
        for (int i = 0; i < selectedContacts.size(); i++) {
            recipientsText.append(selectedContacts.get(i).getName());
            if (i < selectedContacts.size() - 1) {
                recipientsText.append(", ");
            }
        }
        tvRecipients.setText(recipientsText.toString());

        // Show full message
        tvMessage.setText(fullMessage);

        // Show character count
        tvCharCount.setText("Characters: " + fullMessage.length());

        builder.setPositiveButton("Looks Good", (dialog, which) -> {
            // Proceed to send
        });

        builder.setNegativeButton("Edit", (dialog, which) -> {
            // Return to main screen
        });

        builder.setNeutralButton("Copy", (dialog, which) -> {
            copyToClipboard(fullMessage);
            Toast.makeText(this, "Message copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        builder.show();
    }

    private String generateFullMessage() {
        // Generate base message
        String message = ChecklistGenerator.generateDelegationSummary(selectedWorkouts, checklistItems);

        StringBuilder fullMessage = new StringBuilder(message);

        // Add additional information
        if (switchTime.isChecked()) {
            fullMessage.append("\n\n⏰ Suggested Time: ");
            fullMessage.append(getSuggestedTime());
        }

        if (switchLocation.isChecked() && currentLocation != null) {
            fullMessage.append("\n\n📍 Location: ");
            fullMessage.append(currentLocation);
        }

        if (switchReminder.isChecked()) {
            fullMessage.append("\n\n🔔 Reminder: Don't forget to bring everything!");
        }

        return fullMessage.toString();
    }

    private void copyToClipboard(String text) {
        android.content.ClipboardManager clipboard =
                (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        android.content.ClipData clip = android.content.ClipData.newPlainText("Workout Checklist", text);
        clipboard.setPrimaryClip(clip);
    }

    private void sendSMS() {
        if (selectedContacts.isEmpty()) {
            Toast.makeText(this, "Please add at least one contact", Toast.LENGTH_SHORT).show();
            return;
        }

        if (checklistItems.isEmpty()) {
            Toast.makeText(this, "No checklist selected", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check SMS permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    PERMISSION_REQUEST_SMS);
        } else {
            sendSMSMessages();
        }
    }

    private void sendSMSMessages() {
        String message = generateFullMessage();

        // Check message length (SMS has 160 character limit, but Android handles concatenation)
        if (message.length() > 1000) {
            new AlertDialog.Builder(this)
                    .setTitle("Long Message")
                    .setMessage("This message is quite long and may be sent as multiple SMS. Continue?")
                    .setPositiveButton("Send", (dialog, which) -> {
                        sendSMSViaManager(message);
                    })
                    .setNegativeButton("Edit", null)
                    .show();
        } else {
            sendSMSViaManager(message);
        }
    }

    private void sendSMSViaManager(String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();

            // For multiple contacts
            for (Contact contact : selectedContacts) {
                String phoneNumber = contact.getPhoneNumber();

                if (phoneNumber != null && !phoneNumber.isEmpty()) {
                    // Send the message
                    smsManager.sendTextMessage(phoneNumber, null, message, null, null);

                    // Log success (in production, you might want to save this to database)
                    Toast.makeText(this, "Sent to " + contact.getName(), Toast.LENGTH_SHORT).show();
                }
            }

            // Show success message
            showSuccessDialog();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            // Fallback to SMS intent
            openSMSIntent();
        }
    }

    private void openSMSIntent() {
        if (selectedContacts.isEmpty()) {
            Toast.makeText(this, "Please add at least one contact", Toast.LENGTH_SHORT).show();
            return;
        }

        String message = generateFullMessage();

        // Create SMS intent
        Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
        smsIntent.setData(Uri.parse("smsto:"));

        // Add recipients
        StringBuilder recipients = new StringBuilder();
        for (Contact contact : selectedContacts) {
            if (contact.getPhoneNumber() != null && !contact.getPhoneNumber().isEmpty()) {
                if (recipients.length() > 0) {
                    recipients.append(";");
                }
                recipients.append(contact.getPhoneNumber());
            }
        }

        if (recipients.length() > 0) {
            smsIntent.putExtra("address", recipients.toString());
        }

        // Add message
        smsIntent.putExtra("sms_body", message);

        // Start activity
        try {
            startActivity(Intent.createChooser(smsIntent, "Send checklist via"));
        } catch (Exception e) {
            Toast.makeText(this, "No messaging app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Checklist Sent!");
        builder.setMessage("Your workout checklist has been sent to " +
                selectedContacts.size() + " contact(s).");

        builder.setPositiveButton("Done", (dialog, which) -> {
            finish();
        });

        builder.setNegativeButton("Send Another", (dialog, which) -> {
            // Clear selections for new message
            selectedContacts.clear();
            chipGroupContacts.removeAllViews();
            updateMessagePreview();
        });

        builder.show();
    }

    private void checkAndRequestPermissions() {
        String[] requiredPermissions = {
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.SEND_SMS
        };

        String[] deniedPermissions = PermissionHelper.getDeniedPermissions(this, requiredPermissions);

        if (deniedPermissions.length > 0) {
            // Show explanation if needed
            if (PermissionHelper.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_CONTACTS)) {
                new AlertDialog.Builder(this)
                        .setTitle("Permissions Needed")
                        .setMessage("This app needs contact and SMS permissions to send workout checklists to your contacts.")
                        .setPositiveButton("OK", (dialog, which) -> {
                            PermissionHelper.requestPermissions(this, deniedPermissions, PERMISSION_REQUEST_CONTACTS);
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            } else {
                PermissionHelper.requestPermissions(this, deniedPermissions, PERMISSION_REQUEST_CONTACTS);
            }
        }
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