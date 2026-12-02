package com.example.pantryplate.ui.recipes;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pantryplate.R;
import com.example.pantryplate.domain.RecipeMatch;
import com.example.pantryplate.domain.RecipeSummary;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    public interface OnRecipeActionListener {
        void onRecipeClick(RecipeMatch match);
        void onFavouriteToggle(RecipeMatch match);
    }

    private final List<RecipeMatch> items = new ArrayList<>();
    private final OnRecipeActionListener listener;

    public RecipeAdapter(OnRecipeActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<RecipeMatch> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvMatchBadge;
        private final TextView tvKcal;
        private final ImageButton btnFavourite;
        private final TextView tvName;
        private final TextView tvDescription;
        private final TextView tvMissing;
        private final TextView tvPrepMinutes;
        private final TextView tvServings;

        RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMatchBadge = itemView.findViewById(R.id.tvMatchBadge);
            tvKcal = itemView.findViewById(R.id.tvRecipeKcal);
            btnFavourite = itemView.findViewById(R.id.btnFavourite);
            tvName = itemView.findViewById(R.id.tvRecipeName);
            tvDescription = itemView.findViewById(R.id.tvRecipeDescription);
            tvMissing = itemView.findViewById(R.id.tvMissingIngredients);
            tvPrepMinutes = itemView.findViewById(R.id.tvPrepMinutes);
            tvServings = itemView.findViewById(R.id.tvServings);
        }

        void bind(RecipeMatch match, OnRecipeActionListener listener) {
            Context ctx = itemView.getContext();
            RecipeSummary recipe = match.getRecipe();

            tvName.setText(recipe.getName());
            tvDescription.setText(recipe.getDescription());

            int pct = match.getMatchPercent();
            tvMatchBadge.setText(ctx.getString(R.string.recipes_match_percent, pct));
            if (pct >= 75) {
                tvMatchBadge.setBackgroundResource(R.drawable.bg_pill_high);
                tvMatchBadge.setTextColor(ContextCompat.getColor(ctx, R.color.match_high_fg));
            } else if (pct >= 40) {
                tvMatchBadge.setBackgroundResource(R.drawable.bg_pill_mid);
                tvMatchBadge.setTextColor(ContextCompat.getColor(ctx, R.color.match_mid_fg));
            } else {
                tvMatchBadge.setBackgroundResource(R.drawable.bg_pill_neutral);
                tvMatchBadge.setTextColor(ContextCompat.getColor(ctx, R.color.match_low_fg));
            }

            int kcal = (int) Math.round(match.getKcalPerServing());
            tvKcal.setText(ctx.getString(R.string.recipes_kcal_per_serving, kcal));

            if (match.getMissingCount() == 0) {
                tvMissing.setText(ctx.getString(R.string.recipes_all_ready));
                tvMissing.setTextColor(ContextCompat.getColor(ctx, R.color.match_high_fg));
            } else {
                String missingJoined = TextUtils.join(", ", match.getMissingIngredients());
                tvMissing.setText(ctx.getString(R.string.recipes_missing_prefix, missingJoined));
                tvMissing.setTextColor(ContextCompat.getColor(ctx, R.color.match_mid_fg));
            }

            tvPrepMinutes.setText(ctx.getString(R.string.recipes_prep_time, recipe.getPrepMinutes()));
            tvServings.setText(recipe.getServings() == 1
                    ? ctx.getString(R.string.recipes_servings_single)
                    : ctx.getString(R.string.recipes_servings_count, recipe.getServings()));

            btnFavourite.setImageResource(recipe.isFavourite()
                    ? R.drawable.ic_favorite_filled
                    : R.drawable.ic_favorite_outline);
            btnFavourite.setOnClickListener(v -> listener.onFavouriteToggle(match));

            itemView.setOnClickListener(v -> listener.onRecipeClick(match));
        }
    }
}
