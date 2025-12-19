package com.example.runna;

public class ChecklistItem {
    private String id;
    private String name;
    private String category; // Strength, Cardio, Accessories, Mats, Nutrition
    private int quantity;
    private String workoutId;
    private String workoutName;
    private boolean isCompleted;
    private boolean isSelected;
    private String notes;

    // Icon resources based on category
    private int iconResId;

    public ChecklistItem() {}

    public ChecklistItem(String id, String name, String category, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.isCompleted = false;
        this.isSelected = true;
        this.iconResId = getIconForCategory(category);
    }

    private int getIconForCategory(String category) {
        switch (category.toLowerCase()) {
            case "strength":
                return R.drawable.ic_exercise;
            case "cardio":
                return R.drawable.ic_running;
            case "accessories":
                return R.drawable.ic_accessories;
            case "mats":
                return R.drawable.ic_yoga_mat;
            case "nutrition":
                return R.drawable.ic_water_bottle;
            default:
                return R.drawable.ic_checklist;
        }
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        this.category = category;
        this.iconResId = getIconForCategory(category);
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getWorkoutId() { return workoutId; }
    public void setWorkoutId(String workoutId) { this.workoutId = workoutId; }

    public String getWorkoutName() { return workoutName; }
    public void setWorkoutName(String workoutName) { this.workoutName = workoutName; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public int getIconResId() { return iconResId; }

    // Helper methods
    public String getFormattedQuantity() {
        return "Qty: " + quantity;
    }

    public void toggleCompleted() {
        isCompleted = !isCompleted;
    }

    public void toggleSelected() {
        isSelected = !isSelected;
    }
}