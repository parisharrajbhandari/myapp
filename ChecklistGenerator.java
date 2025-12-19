package com.example.runna;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChecklistGenerator {

    public static List<ChecklistItem> generateChecklist(List<Workout> workouts) {
        List<ChecklistItem> checklistItems = new ArrayList<>();
        Map<String, ChecklistItem> itemMap = new HashMap<>();

        for (Workout workout : workouts) {
            if (workout.getExercises() != null) {
                for (Exercise exercise : workout.getExercises()) {
                    String equipment = exercise.getEquipment();
                    if (equipment != null && !equipment.trim().isEmpty()) {
                        // Check if equipment already exists in checklist
                        String key = equipment.toLowerCase().trim();
                        if (itemMap.containsKey(key)) {
                            // Increment quantity
                            ChecklistItem existingItem = itemMap.get(key);
                            existingItem.setQuantity(existingItem.getQuantity() + 1);
                        } else {
                            // Create new checklist item
                            ChecklistItem newItem = new ChecklistItem(
                                    generateId(equipment),
                                    formatEquipmentName(equipment),
                                    determineCategory(equipment),
                                    1
                            );
                            newItem.setWorkoutId(workout.getId());
                            newItem.setWorkoutName(workout.getName());
                            itemMap.put(key, newItem);
                            checklistItems.add(newItem);
                        }
                    }
                }
            }

            // Add standard items based on workout type
            addStandardItems(checklistItems, workout, itemMap);
        }

        // Add generic workout items
        addGenericItems(checklistItems, itemMap);

        return checklistItems;
    }

    private static void addStandardItems(List<ChecklistItem> checklistItems,
                                         Workout workout,
                                         Map<String, ChecklistItem> itemMap) {
        String type = workout.getType().toLowerCase();

        switch (type) {
            case "strength":
                addIfNotExists(checklistItems, itemMap, "Workout Towel", "Accessories", 1);
                addIfNotExists(checklistItems, itemMap, "Water Bottle", "Nutrition", 1);
                addIfNotExists(checklistItems, itemMap, "Gym Gloves", "Accessories", 1);
                break;
            case "cardio":
                addIfNotExists(checklistItems, itemMap, "Running Shoes", "Accessories", 1);
                addIfNotExists(checklistItems, itemMap, "Water Bottle", "Nutrition", 1);
                addIfNotExists(checklistItems, itemMap, "Heart Rate Monitor", "Accessories", 1);
                break;
            case "yoga":
                addIfNotExists(checklistItems, itemMap, "Yoga Mat", "Mats", 1);
                addIfNotExists(checklistItems, itemMap, "Yoga Blocks", "Accessories", 2);
                addIfNotExists(checklistItems, itemMap, "Water Bottle", "Nutrition", 1);
                break;
            case "hiit":
                addIfNotExists(checklistItems, itemMap, "Interval Timer", "Accessories", 1);
                addIfNotExists(checklistItems, itemMap, "Workout Towel", "Accessories", 1);
                addIfNotExists(checklistItems, itemMap, "Water Bottle", "Nutrition", 1);
                break;
        }
    }

    private static void addGenericItems(List<ChecklistItem> checklistItems,
                                        Map<String, ChecklistItem> itemMap) {
        // Always add these generic items
        addIfNotExists(checklistItems, itemMap, "Workout Clothes", "Accessories", 1);
        addIfNotExists(checklistItems, itemMap, "Headphones", "Accessories", 1);
        addIfNotExists(checklistItems, itemMap, "Phone/Armband", "Accessories", 1);
    }

    private static void addIfNotExists(List<ChecklistItem> checklistItems,
                                       Map<String, ChecklistItem> itemMap,
                                       String name, String category, int quantity) {
        String key = name.toLowerCase().trim();
        if (!itemMap.containsKey(key)) {
            ChecklistItem item = new ChecklistItem(
                    generateId(name),
                    name,
                    category,
                    quantity
            );
            itemMap.put(key, item);
            checklistItems.add(item);
        }
    }

    private static String generateId(String name) {
        return "item_" + name.toLowerCase().replace(" ", "_") + "_" + System.currentTimeMillis();
    }

    private static String formatEquipmentName(String equipment) {
        // Capitalize first letter of each word
        String[] words = equipment.trim().split("\\s+");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }
        return result.toString().trim();
    }

    private static String determineCategory(String equipment) {
        String eq = equipment.toLowerCase().trim();

        if (eq.contains("dumbbell") || eq.contains("barbell") || eq.contains("kettlebell") ||
                eq.contains("plate") || eq.contains("rack") || eq.contains("bench")) {
            return "Strength";
        } else if (eq.contains("treadmill") || eq.contains("bike") || eq.contains("elliptical") ||
                eq.contains("rower") || eq.contains("stepper")) {
            return "Cardio";
        } else if (eq.contains("mat") || eq.contains("yoga") || eq.contains("pilates")) {
            return "Mats";
        } else if (eq.contains("band") || eq.contains("rope") || eq.contains("ball") ||
                eq.contains("glove") || eq.contains("strap")) {
            return "Accessories";
        } else if (eq.contains("water") || eq.contains("bottle") || eq.contains("shake") ||
                eq.contains("protein") || eq.contains("snack")) {
            return "Nutrition";
        } else {
            return "Accessories";
        }
    }

    // Group checklist items by category
    public static Map<String, List<ChecklistItem>> groupByCategory(List<ChecklistItem> items) {
        Map<String, List<ChecklistItem>> grouped = new HashMap<>();

        for (ChecklistItem item : items) {
            String category = item.getCategory();
            if (!grouped.containsKey(category)) {
                grouped.put(category, new ArrayList<>());
            }
            grouped.get(category).add(item);
        }

        return grouped;
    }

    // Calculate completion percentage
    public static int calculateCompletionPercentage(List<ChecklistItem> items) {
        if (items.isEmpty()) return 0;

        int completed = 0;
        for (ChecklistItem item : items) {
            if (item.isCompleted()) {
                completed++;
            }
        }

        return (int) ((completed / (float) items.size()) * 100);
    }

    // Generate summary text for delegation
    public static String generateDelegationSummary(List<Workout> workouts, List<ChecklistItem> items) {
        StringBuilder summary = new StringBuilder();

        summary.append("🏋️ Workout Checklist\n\n");

        // List selected workouts
        summary.append("Selected Workouts:\n");
        for (Workout workout : workouts) {
            summary.append("• ").append(workout.getName()).append(" (").append(workout.getType()).append(")\n");
        }

        summary.append("\nRequired Equipment:\n");

        // Group items by category
        Map<String, List<ChecklistItem>> grouped = groupByCategory(items);

        for (Map.Entry<String, List<ChecklistItem>> entry : grouped.entrySet()) {
            summary.append("\n").append(entry.getKey()).append(":\n");
            for (ChecklistItem item : entry.getValue()) {
                summary.append("• ").append(item.getName());
                if (item.getQuantity() > 1) {
                    summary.append(" (x").append(item.getQuantity()).append(")");
                }
                summary.append("\n");
            }
        }

        summary.append("\n---\n");
        summary.append("Generated by Runna App");

        return summary.toString();
    }
}