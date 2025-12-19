package com.example.runna;

public class Exercise {
    private String id;
    private String name;
    private String description;
    private int sets;
    private int reps;
    private int weight; // in kg/lbs
    private String weightUnit;
    private int restTime; // in seconds
    private String equipment;
    private String instructions;
    private String videoUrl;
    private boolean isCompleted;

    public Exercise() {}

    public Exercise(String id, String name, int sets, int reps) {
        this.id = id;
        this.name = name;
        this.sets = sets;
        this.reps = reps;
        this.isCompleted = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getSets() { return sets; }
    public void setSets(int sets) { this.sets = sets; }

    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }

    public int getWeight() { return weight; }
    public void setWeight(int weight) { this.weight = weight; }

    public String getWeightUnit() { return weightUnit; }
    public void setWeightUnit(String weightUnit) { this.weightUnit = weightUnit; }

    public int getRestTime() { return restTime; }
    public void setRestTime(int restTime) { this.restTime = restTime; }

    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    // Helper methods
    public String getFormattedSetsReps() {
        return sets + "x" + reps;
    }

    public String getFormattedRestTime() {
        if (restTime < 60) {
            return restTime + "s";
        } else {
            return (restTime / 60) + "m " + (restTime % 60) + "s";
        }
    }
}