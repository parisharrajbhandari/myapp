package com.example.runna;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class RecentWorkoutsAdapter extends RecyclerView.Adapter<RecentWorkoutsAdapter.ViewHolder> {

    private List<HomeActivity.RecentWorkout> recentWorkouts;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public RecentWorkoutsAdapter(List<HomeActivity.RecentWorkout> recentWorkouts) {
        this.recentWorkouts = recentWorkouts;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_workout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HomeActivity.RecentWorkout workout = recentWorkouts.get(position);

        holder.tvWorkoutName.setText(workout.getName());
        holder.tvWorkoutDetails.setText(workout.getDetails());
        holder.tvDate.setText(workout.getDate());
        holder.tvType.setText(workout.getType());

        // Set background color based on workout type
        int colorRes = getColorForWorkoutType(holder.itemView.getContext(), workout.getType());
        holder.cardView.setStrokeColor(colorRes);

        // Set click listener
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return recentWorkouts.size();
    }

    private int getColorForWorkoutType(Context context, String type) {
        switch (type.toLowerCase()) {
            case "strength":
                return ContextCompat.getColor(context, R.color.primary);
            case "cardio":
                return ContextCompat.getColor(context, R.color.secondary);
            case "yoga":
                return ContextCompat.getColor(context, R.color.success_green);
            case "hiit":
                return ContextCompat.getColor(context, R.color.error_red);
            default:
                return ContextCompat.getColor(context, R.color.info_blue);
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvWorkoutName;
        TextView tvWorkoutDetails;
        TextView tvDate;
        TextView tvType;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardRecentWorkout);
            tvWorkoutName = itemView.findViewById(R.id.tvWorkoutName);
            tvWorkoutDetails = itemView.findViewById(R.id.tvWorkoutDetails);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvType = itemView.findViewById(R.id.tvType);
        }
    }
}