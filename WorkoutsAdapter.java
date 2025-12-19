package com.example.runna;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WorkoutsAdapter extends RecyclerView.Adapter<WorkoutsAdapter.ViewHolder> {

    private List<Workout> workouts;
    private OnItemClickListener listener;
    private OnItemSwipeListener swipeListener;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onMoreClick(int position, View view);
    }

    public interface OnItemSwipeListener {
        void onSwipeRight(int position); // Mark as completed
        void onSwipeLeft(int position);  // Delete
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnItemSwipeListener(OnItemSwipeListener listener) {
        this.swipeListener = listener;
    }

    // ADD THIS METHOD - this fixes the error
    public OnItemSwipeListener getOnItemSwipeListener() {
        return swipeListener;
    }

    public WorkoutsAdapter(List<Workout> workouts) {
        this.workouts = workouts;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Workout workout = workouts.get(position);

        holder.tvWorkoutName.setText(workout.getName());
        holder.tvWorkoutType.setText(workout.getType());

        // Set type color based on workout type
        int typeColor = getTypeColor(workout.getType());
        holder.tvWorkoutType.setTextColor(typeColor);
        holder.tvWorkoutType.setBackgroundResource(R.drawable.bg_type_chip);

        // Set duration and exercises - FIXED
        TextView tvDuration = holder.itemView.findViewById(R.id.tvDuration);
        TextView tvExercises = holder.itemView.findViewById(R.id.tvExercises);

        if (tvDuration != null) {
            tvDuration.setText(workout.getFormattedDuration());
        }

        if (tvExercises != null && workout.getExercises() != null) {
            tvExercises.setText(workout.getExercises().size() + " exercises");
        }

        // Set progress
        int progress = workout.getProgressPercentage();
        holder.progressBar.setProgress(progress);

        // Set progress text
        holder.tvProgressText.setText(workout.getCompletedSessions() + "/" + workout.getTotalSessions() + " sessions");

        // Set last completed date
        if (workout.getLastCompleted() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.getDefault());
            holder.tvLastCompleted.setText(sdf.format(workout.getLastCompleted()));
        } else {
            holder.tvLastCompleted.setText("Not started");
            holder.tvLastCompleted.setTextColor(Color.parseColor("#666666"));
        }

        // Set click listeners
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });

        holder.ivMore.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMoreClick(position, v);
            }
        });

        // Add long press for swipe tutorial
        holder.cardView.setOnLongClickListener(v -> {
            Toast.makeText(v.getContext(), "Swipe right to mark complete, left to delete", Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return workouts.size();
    }

    public void updateWorkout(int position, Workout workout) {
        workouts.set(position, workout);
        notifyItemChanged(position);
    }

    public void removeWorkout(int position) {
        workouts.remove(position);
        notifyItemRemoved(position);
    }

    public void addWorkout(Workout workout) {
        workouts.add(workout);
        notifyItemInserted(workouts.size() - 1);
    }

    public Workout getWorkout(int position) {
        return workouts.get(position);
    }

    public void setWorkouts(List<Workout> workouts) {
        this.workouts = workouts;
        notifyDataSetChanged();
    }

    private int getTypeColor(String type) {
        switch (type.toLowerCase()) {
            case "strength":
                return Color.parseColor("#00A86B"); // Green
            case "cardio":
                return Color.parseColor("#FF6B35"); // Orange
            case "yoga":
                return Color.parseColor("#9C27B0"); // Purple
            case "custom":
                return Color.parseColor("#2196F3"); // Blue
            default:
                return Color.parseColor("#666666"); // Gray
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvWorkoutName;
        TextView tvWorkoutType;
        LinearProgressIndicator progressBar;
        TextView tvProgressText;
        TextView tvLastCompleted;
        ImageView ivMore;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvWorkoutName = itemView.findViewById(R.id.tvWorkoutName);
            tvWorkoutType = itemView.findViewById(R.id.tvWorkoutType);
            progressBar = itemView.findViewById(R.id.progressBar);
            tvProgressText = itemView.findViewById(R.id.tvProgressText);
            tvLastCompleted = itemView.findViewById(R.id.tvLastCompleted);
            ivMore = itemView.findViewById(R.id.ivMore);
        }
    }
}