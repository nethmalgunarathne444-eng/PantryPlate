package com.example.pantryplate.ui.diary;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pantryplate.R;
import com.example.pantryplate.data.entity.FoodLogEntry;
import com.example.pantryplate.domain.MealType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class DiaryAdapter extends RecyclerView.Adapter<DiaryAdapter.EntryViewHolder> {

    public interface OnDeleteEntryListener {
        void onDelete(FoodLogEntry entry);
    }

    private final List<FoodLogEntry> entries = new ArrayList<>();
    private final OnDeleteEntryListener listener;

    public DiaryAdapter(OnDeleteEntryListener listener) {
        this.listener = listener;
    }

    public void submitList(List<FoodLogEntry> newEntries) {
        entries.clear();
        if (newEntries != null) {
            entries.addAll(newEntries);
            entries.sort(Comparator
                    .comparingInt((FoodLogEntry e) -> MealType.fromString(e.mealType).getSortOrder())
                    .thenComparingLong(e -> e.createdAtMillis));
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_diary_entry, parent, false);
        return new EntryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        holder.bind(entries.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class EntryViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvMealType;
        private final TextView tvName;
        private final TextView tvMeta;
        private final TextView tvKcal;
        private final ImageButton btnDelete;

        EntryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMealType = itemView.findViewById(R.id.tvEntryMealType);
            tvName = itemView.findViewById(R.id.tvEntryName);
            tvMeta = itemView.findViewById(R.id.tvEntryMeta);
            tvKcal = itemView.findViewById(R.id.tvEntryKcal);
            btnDelete = itemView.findViewById(R.id.btnDeleteEntry);
        }

        void bind(FoodLogEntry entry, OnDeleteEntryListener listener) {
            Context ctx = itemView.getContext();
            MealType type = MealType.fromString(entry.mealType);
            tvMealType.setText(type.getLabel());
            tvName.setText(entry.displayName);

            if (entry.recipeId == null) {
                tvMeta.setText("Custom food entry");
            } else if (Math.abs(entry.servings - 1.0) < 0.01) {
                tvMeta.setText("1 serving");
            } else {
                tvMeta.setText(String.format(Locale.getDefault(), "%.1f servings", entry.servings));
            }

            tvKcal.setText(ctx.getString(R.string.diary_kcal_unit, (int) Math.round(entry.kcalTotal)));
            btnDelete.setOnClickListener(v -> listener.onDelete(entry));
        }
    }
}
