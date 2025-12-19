package com.example.runna;

import java.util.Date;
import java.util.List;

public class Workout {
    private String id;
    private String name;
    private String description;
    private String type;
    private int duration;
    private int difficulty;
    private List<Exercise> exercises;
    private String equipment;
    private String instructions;
    private Date createdAt;
    private Date lastModified;
    private Date lastCompleted;
    private Date scheduledDate;
    private boolean isActive;
    private int completedSessions;
    private int totalSessions;
    private String imageUrl;
    private String userId;
    private String localImagePath;

    public String getLocalImagePath() { return localImagePath; }
    public void setLocalImagePath(String localImagePath) { this.localImagePath = localImagePath; }

    // Required empty constructor for Firestore
    public Workout() {}

    public Workout(String id, String name, String description, String type, int duration) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.duration = duration;
        this.createdAt = new Date();
        this.lastModified = new Date();
        this.isActive = true;
        this.completedSessions = 0;
        this.totalSessions = 0;
        this.difficulty = 3; // Default intermediate
    }

    // Getters and Setters (add the new ones)
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public int getDifficulty() { return difficulty; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }

    public List<Exercise> getExercises() { return exercises; }
    public void setExercises(List<Exercise> exercises) { this.exercises = exercises; }

    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getLastModified() { return lastModified; }
    public void setLastModified(Date lastModified) { this.lastModified = lastModified; }

    public Date getLastCompleted() { return lastCompleted; }
    public void setLastCompleted(Date lastCompleted) { this.lastCompleted = lastCompleted; }

    public Date getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(Date scheduledDate) { this.scheduledDate = scheduledDate; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public int getCompletedSessions() { return completedSessions; }
    public void setCompletedSessions(int completedSessions) { this.completedSessions = completedSessions; }

    public int getTotalSessions() { return totalSessions; }
    public void setTotalSessions(int totalSessions) { this.totalSessions = totalSessions; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    // Helper methods
    public int getProgressPercentage() {
        if (totalSessions == 0) return 0;
        return (int) ((completedSessions / (float) totalSessions) * 100);
    }

    public String getFormattedDuration() {
        if (duration < 60) {
            return duration + " mins";
        } else {
            int hours = duration / 60;
            int mins = duration % 60;
            if (mins == 0) {
                return hours + " hour" + (hours > 1 ? "s" : "");
            }
            return hours + "h " + mins + "m";
        }
    }

    public String getDifficultyText() {
        switch (difficulty) {
            case 1: return "Beginner";
            case 2: return "Easy";
            case 3: return "Intermediate";
            case 4: return "Hard";
            case 5: return "Expert";
            default: return "Intermediate";
        }
    }

    public boolean isScheduled() {
        return scheduledDate != null && scheduledDate.after(new Date());
    }
}