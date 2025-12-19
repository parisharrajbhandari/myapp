package com.example.runna;

public class Contact {
    private String id;
    private String name;
    private String phoneNumber;
    private String photoUri;
    private boolean isSelected;

    public Contact() {}

    public Contact(String id, String name, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.isSelected = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getPhotoUri() { return photoUri; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }

    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }

    // Helper methods
    public String getInitials() {
        if (name == null || name.isEmpty()) {
            return "?";
        }

        String[] parts = name.split(" ");
        if (parts.length >= 2) {
            return String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0);
        } else {
            return name.substring(0, Math.min(2, name.length()));
        }
    }

    public String getFormattedPhoneNumber() {
        if (phoneNumber == null) return "";

        // Simple formatting for display
        if (phoneNumber.length() == 10) {
            return "(" + phoneNumber.substring(0, 3) + ") " +
                    phoneNumber.substring(3, 6) + "-" +
                    phoneNumber.substring(6);
        }
        return phoneNumber;
    }
}