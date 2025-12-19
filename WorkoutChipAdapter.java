package com.example.runna;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;

import java.util.List;

public class WorkoutChipAdapter extends RecyclerView.Adapter<WorkoutChipAdapter.ViewHolder> {

    private List<Workout> selectedWorkouts;
    private OnChipClickListener listener;

    public interface OnChipClickListener {
        void onChipClick(int position);
        void onCloseClick(int position);
    }

    public void setOnChipClickListener(OnChipClickListener listener) {
        this.listener = listener;
    }

    public WorkoutChipAdapter(List<Workout> selectedWorkouts) {
        this.selectedWorkouts = selectedWorkouts;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout_chip, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Workout workout = selectedWorkouts.get(position);

        holder.chip.setText(workout.getName());
        holder.chip.setChipBackgroundColorResource(getColorForType(workout.getType()));

        // Set click listeners
        holder.chip.setOnClickListener(v -> {
            if (listener != null) {
                listener.onChipClick(position);
            }
        });

        holder.chip.setOnCloseIconClickListener(v -> {
            if (listener != null) {
                listener.onCloseClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return selectedWorkouts.size();
    }

    public void addWorkout(Workout workout) {
        selectedWorkouts.add(workout);
        notifyItemInserted(selectedWorkouts.size() - 1);
    }

    public void removeWorkout(int position) {
        selectedWorkouts.remove(position);
        notifyItemRemoved(position);
    }

    public void clearAll() {
        int size = selectedWorkouts.size();
        selectedWorkouts.clear();
        notifyItemRangeRemoved(0, size);
    }

    public List<Workout> getSelectedWorkouts() {
        return selectedWorkouts;
    }

    private int getColorForType(String type) {
        switch (type.toLowerCase()) {
            case "strength":
                return R.color.primary;
            case "cardio":
                return R.color.secondary;
            case "yoga":
                return R.color.success_green;
            case "hiit":
                return R.color.error_red;
            case "custom":
                return R.color.info_blue;
            default:
                return R.color.primary;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        Chip chip;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            chip = (Chip) itemView;
        }
    }
}