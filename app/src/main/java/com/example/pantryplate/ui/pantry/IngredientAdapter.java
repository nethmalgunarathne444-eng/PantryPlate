package com.example.pantryplate.ui.pantry;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pantryplate.R;
import com.example.pantryplate.data.entity.Ingredient;
import com.example.pantryplate.ui.pantry.PantryViewModel.PantryListItem;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class IngredientAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnIngredientToggleListener {
        void onToggle(Ingredient ingredient, boolean newSelected);
    }

    private final List<PantryListItem> items = new ArrayList<>();
    private final OnIngredientToggleListener listener;

    public IngredientAdapter(OnIngredientToggleListener listener) {
        this.listener = listener;
    }

    public void submitList(List<PantryListItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == PantryListItem.TYPE_HEADER) {
            View view = inflater.inflate(R.layout.item_pantry_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_pantry_ingredient, parent, false);
            return new IngredientViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        PantryListItem item = items.get(position);
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind(item.headerTitle);
        } else if (holder instanceof IngredientViewHolder) {
            ((IngredientViewHolder) holder).bind(item, listener);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvHeader;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHeader = itemView.findViewById(R.id.tvCategoryHeader);
        }

        void bind(String title) {
            tvHeader.setText(title);
        }
    }

    static class IngredientViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView card;
        private final MaterialCheckBox checkBox;
        private final TextView tvName;
        private final TextView tvSub;
        private final TextView tvStapleBadge;

        IngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardIngredient);
            checkBox = itemView.findViewById(R.id.cbIngredient);
            tvName = itemView.findViewById(R.id.tvIngredientName);
            tvSub = itemView.findViewById(R.id.tvIngredientSub);
            tvStapleBadge = itemView.findViewById(R.id.tvStapleBadge);
        }

        void bind(PantryListItem item, OnIngredientToggleListener listener) {
            Ingredient ing = item.ingredient;
            tvName.setText(ing.name);
            tvSub.setText(String.format(Locale.getDefault(), "%d kcal / 100g", Math.round(ing.kcalPer100g)));

            checkBox.setChecked(item.selected);
            if (ing.isStaple) {
                tvStapleBadge.setVisibility(View.VISIBLE);
                checkBox.setEnabled(false);
                card.setEnabled(false);
                card.setAlpha(0.75f);
                card.setOnClickListener(null);
            } else {
                tvStapleBadge.setVisibility(View.GONE);
                checkBox.setEnabled(true);
                card.setEnabled(true);
                card.setAlpha(1.0f);
                card.setOnClickListener(v -> listener.onToggle(ing, !item.selected));
            }
        }
    }
}
