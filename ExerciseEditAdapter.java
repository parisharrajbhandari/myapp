package com.example.runna;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.List;

public class ExerciseEditAdapter extends RecyclerView.Adapter<ExerciseEditAdapter.ViewHolder> {

    private List<Exercise> exercises;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onDeleteClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public ExerciseEditAdapter(List<Exercise> exercises) {
        this.exercises = exercises;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exercise_edit, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Exercise exercise = exercises.get(position);

        holder.tvExerciseName.setText(exercise.getName());
        holder.tvSetsReps.setText(exercise.getFormattedSetsReps());

        if (exercise.getRestTime() > 0) {
            holder.tvRestTime.setText(exercise.getFormattedRestTime());
        } else {
            holder.tvRestTime.setText("No rest");
        }

        if (exercise.getEquipment() != null && !exercise.getEquipment().isEmpty()) {
            holder.tvEquipment.setText(exercise.getEquipment());
        } else {
            holder.tvEquipment.setText("No equipment");
        }

        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(holder.getAdapterPosition());
            }
        });

        holder.ivDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    public void onItemMove(int fromPosition, int toPosition) {
        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                Collections.swap(exercises, i, i + 1);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                Collections.swap(exercises, i, i - 1);
            }
        }
        notifyItemMoved(fromPosition, toPosition);
    }

    public Exercise getExercise(int position) {
        return exercises.get(position);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvExerciseName;
        TextView tvSetsReps;
        TextView tvRestTime;
        TextView tvEquipment;
        ImageButton ivDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExerciseName = itemView.findViewById(R.id.tvExerciseName);
            tvSetsReps = itemView.findViewById(R.id.tvSetsReps);
            tvRestTime = itemView.findViewById(R.id.tvRestTime);
            tvEquipment = itemView.findViewById(R.id.tvEquipment);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }
    }
}