package com.example.runna;

import java.util.Date;

public class User {
    private String userId;
    private String name;
    private String email;
    private String profileImageUrl;
    private Date joinDate;
    private int workoutsCompleted;
    private int currentStreak;
    private int totalHours;
    private String weightUnit; // "kg" or "lbs"
    private String distanceUnit; // "km" or "miles"

    // Preferences
    private boolean darkMode;
    private boolean notifications;
    private boolean soundEffects;
    private boolean hapticFeedback;
    private boolean autoPlay;
    private boolean countdownTimer;
    private boolean voiceGuidance;

    public User() {}

    public User(String userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.joinDate = new Date();
        this.workoutsCompleted = 0;
        this.currentStreak = 0;
        this.totalHours = 0;

        // Default preferences
        this.weightUnit = "kg";
        this.distanceUnit = "km";
        this.darkMode = false;
        this.notifications = true;
        this.soundEffects = true;
        this.hapticFeedback = true;
        this.autoPlay = true;
        this.countdownTimer = true;
        this.voiceGuidance = false;
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    public Date getJoinDate() { return joinDate; }
    public void setJoinDate(Date joinDate) { this.joinDate = joinDate; }

    public int getWorkoutsCompleted() { return workoutsCompleted; }
    public void setWorkoutsCompleted(int workoutsCompleted) { this.workoutsCompleted = workoutsCompleted; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

    public int getTotalHours() { return totalHours; }
    public void setTotalHours(int totalHours) { this.totalHours = totalHours; }

    public String getWeightUnit() { return weightUnit; }
    public void setWeightUnit(String weightUnit) { this.weightUnit = weightUnit; }

    public String getDistanceUnit() { return distanceUnit; }
    public void setDistanceUnit(String distanceUnit) { this.distanceUnit = distanceUnit; }

    public boolean isDarkMode() { return darkMode; }
    public void setDarkMode(boolean darkMode) { this.darkMode = darkMode; }

    public boolean isNotifications() { return notifications; }
    public void setNotifications(boolean notifications) { this.notifications = notifications; }

    public boolean isSoundEffects() { return soundEffects; }
    public void setSoundEffects(boolean soundEffects) { this.soundEffects = soundEffects; }

    public boolean isHapticFeedback() { return hapticFeedback; }
    public void setHapticFeedback(boolean hapticFeedback) { this.hapticFeedback = hapticFeedback; }

    public boolean isAutoPlay() { return autoPlay; }
    public void setAutoPlay(boolean autoPlay) { this.autoPlay = autoPlay; }

    public boolean isCountdownTimer() { return countdownTimer; }
    public void setCountdownTimer(boolean countdownTimer) { this.countdownTimer = countdownTimer; }

    public boolean isVoiceGuidance() { return voiceGuidance; }
    public void setVoiceGuidance(boolean voiceGuidance) { this.voiceGuidance = voiceGuidance; }

    // Helper methods
    public String getFormattedJoinDate() {
        // Format: "Member since Jan 2024"
        // In production, use SimpleDateFormat
        return "Member since Jan 2024";
    }

    public void incrementWorkoutsCompleted() {
        workoutsCompleted++;
    }

    public void addHours(int hours) {
        totalHours += hours;
    }

    public void resetStreak() {
        currentStreak = 0;
    }

    public void incrementStreak() {
        currentStreak++;
    }
}