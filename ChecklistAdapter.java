package com.example.runna;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.List;

public class ChecklistAdapter extends RecyclerView.Adapter<ChecklistAdapter.ViewHolder> {

    private List<ChecklistItem> checklistItems;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onCheckboxClick(int position, boolean isChecked);
        void onMoreClick(int position, View view);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public ChecklistAdapter(List<ChecklistItem> checklistItems) {
        this.checklistItems = checklistItems;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checklist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChecklistItem item = checklistItems.get(position);

        holder.ivCategoryIcon.setImageResource(item.getIconResId());
        holder.tvItemName.setText(item.getName());
        holder.tvQuantity.setText(item.getFormattedQuantity());
        holder.tvCategory.setText(item.getCategory());
        holder.checkboxItem.setChecked(item.isCompleted());

        // Update text style based on completion
        if (item.isCompleted()) {
            holder.tvItemName.setAlpha(0.5f);
            holder.tvQuantity.setAlpha(0.5f);
            holder.tvCategory.setAlpha(0.5f);
        } else {
            holder.tvItemName.setAlpha(1.0f);
            holder.tvQuantity.setAlpha(1.0f);
            holder.tvCategory.setAlpha(1.0f);
        }

        // Set click listeners
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });

        holder.checkboxItem.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onCheckboxClick(position, isChecked);
            }
        });

        holder.ivMore.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMoreClick(position, v);
            }
        });
    }

    @Override
    public int getItemCount() {
        return checklistItems.size();
    }

    public void updateItem(int position, ChecklistItem item) {
        checklistItems.set(position, item);
        notifyItemChanged(position);
    }

    public void removeItem(int position) {
        checklistItems.remove(position);
        notifyItemRemoved(position);
    }

    public void addItem(ChecklistItem item) {
        checklistItems.add(item);
        notifyItemInserted(checklistItems.size() - 1);
    }

    public ChecklistItem getItem(int position) {
        return checklistItems.get(position);
    }

    public List<ChecklistItem> getItems() {
        return checklistItems;
    }

    public void setItems(List<ChecklistItem> items) {
        this.checklistItems = items;
        notifyDataSetChanged();
    }

    public int getCompletedCount() {
        int count = 0;
        for (ChecklistItem item : checklistItems) {
            if (item.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    public int getTotalCount() {
        return checklistItems.size();
    }

    public void toggleAllItems(boolean completed) {
        for (ChecklistItem item : checklistItems) {
            item.setCompleted(completed);
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        ImageView ivCategoryIcon;
        MaterialCheckBox checkboxItem;
        TextView tvItemName;
        TextView tvQuantity;
        TextView tvCategory;
        ImageView ivMore;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            checkboxItem = itemView.findViewById(R.id.checkboxItem);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            ivMore = itemView.findViewById(R.id.ivMore);
        }
    }
}