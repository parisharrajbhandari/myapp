package com.example.runna;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

public class SelectWorkoutAdapter extends RecyclerView.Adapter<SelectWorkoutAdapter.ViewHolder> implements Filterable {

    private List<Workout> allWorkouts;
    private List<Workout> filteredWorkouts;
    private List<Workout> selectedWorkouts;
    private List<Workout> originallySelected;

    public SelectWorkoutAdapter(List<Workout> allWorkouts, List<Workout> selectedWorkouts) {
        this.allWorkouts = new ArrayList<>(allWorkouts);
        this.filteredWorkouts = new ArrayList<>(allWorkouts);
        this.selectedWorkouts = new ArrayList<>(selectedWorkouts);
        this.originallySelected = new ArrayList<>(selectedWorkouts);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout_select, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Workout workout = filteredWorkouts.get(position);

        holder.tvWorkoutName.setText(workout.getName());
        holder.tvWorkoutType.setText(workout.getType());
        holder.tvWorkoutDetails.setText(workout.getFormattedDuration() + " • " +
                (workout.getExercises() != null ? workout.getExercises().size() : 0) + " exercises");

        // Check if this workout is already selected
        boolean isSelected = isWorkoutSelected(workout.getId());
        holder.checkboxWorkout.setChecked(isSelected);

        // Set checkbox listener
        holder.checkboxWorkout.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                addToSelected(workout);
            } else {
                removeFromSelected(workout.getId());
            }
        });

        // Whole item click also toggles checkbox
        holder.itemView.setOnClickListener(v -> {
            holder.checkboxWorkout.setChecked(!holder.checkboxWorkout.isChecked());
        });
    }

    @Override
    public int getItemCount() {
        return filteredWorkouts.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                List<Workout> filteredList = new ArrayList<>();

                if (constraint == null || constraint.length() == 0) {
                    filteredList.addAll(allWorkouts);
                } else {
                    String filterPattern = constraint.toString().toLowerCase().trim();

                    for (Workout workout : allWorkouts) {
                        if (workout.getName().toLowerCase().contains(filterPattern) ||
                                workout.getType().toLowerCase().contains(filterPattern) ||
                                workout.getDescription().toLowerCase().contains(filterPattern)) {
                            filteredList.add(workout);
                        }
                    }
                }

                FilterResults results = new FilterResults();
                results.values = filteredList;
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                filteredWorkouts.clear();
                filteredWorkouts.addAll((List<Workout>) results.values);
                notifyDataSetChanged();
            }
        };
    }

    private boolean isWorkoutSelected(String workoutId) {
        for (Workout workout : selectedWorkouts) {
            if (workout.getId().equals(workoutId)) {
                return true;
            }
        }
        return false;
    }

    private void addToSelected(Workout workout) {
        // Check if already selected
        for (Workout selected : selectedWorkouts) {
            if (selected.getId().equals(workout.getId())) {
                return;
            }
        }
        selectedWorkouts.add(workout);
    }

    private void removeFromSelected(String workoutId) {
        for (int i = 0; i < selectedWorkouts.size(); i++) {
            if (selectedWorkouts.get(i).getId().equals(workoutId)) {
                selectedWorkouts.remove(i);
                break;
            }
        }
    }

    public List<Workout> getSelectedWorkouts() {
        return selectedWorkouts;
    }

    public void filter(String text) {
        getFilter().filter(text);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCheckBox checkboxWorkout;
        TextView tvWorkoutName;
        TextView tvWorkoutType;
        TextView tvWorkoutDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkboxWorkout = itemView.findViewById(R.id.checkboxWorkout);
            tvWorkoutName = itemView.findViewById(R.id.tvWorkoutName);
            tvWorkoutType = itemView.findViewById(R.id.tvWorkoutType);
            tvWorkoutDetails = itemView.findViewById(R.id.tvWorkoutDetails);
        }
    }
}