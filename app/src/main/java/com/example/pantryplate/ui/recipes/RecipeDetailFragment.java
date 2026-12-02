package com.example.pantryplate.ui.recipes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.pantryplate.R;
import com.example.pantryplate.data.entity.RecipeWithIngredients;
import com.example.pantryplate.domain.CalorieCalculator;
import com.example.pantryplate.domain.IngredientAmount;
import com.example.pantryplate.domain.RecipeSummary;
import com.example.pantryplate.ui.diary.LogMealBottomSheet;
import com.google.android.material.button.MaterialButton;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class RecipeDetailFragment extends Fragment {

    private RecipeViewModel viewModel;
    private long recipeId = -1L;

    private TextView tvTitle;
    private TextView tvDescription;
    private ImageButton btnFavourite;
    private TextView tvKcal;
    private TextView tvTime;
    private TextView tvServings;
    private LinearLayout layoutIngredients;
    private LinearLayout layoutSteps;
    private MaterialButton btnEatThis;

    private RecipeWithIngredients currentRecipe;
    private Set<Long> currentPantryIds = Collections.emptySet();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_recipe_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getArguments() != null) {
            recipeId = getArguments().getLong("recipeId", -1L);
        }

        viewModel = new ViewModelProvider(this).get(RecipeViewModel.class);

        tvTitle = view.findViewById(R.id.tvDetailTitle);
        tvDescription = view.findViewById(R.id.tvDetailDescription);
        btnFavourite = view.findViewById(R.id.btnDetailFavourite);
        tvKcal = view.findViewById(R.id.tvDetailKcal);
        tvTime = view.findViewById(R.id.tvDetailTime);
        tvServings = view.findViewById(R.id.tvDetailServings);
        layoutIngredients = view.findViewById(R.id.layoutIngredientsList);
        layoutSteps = view.findViewById(R.id.layoutStepsList);
        btnEatThis = view.findViewById(R.id.btnEatThis);

        btnFavourite.setOnClickListener(v -> {
            if (currentRecipe != null && currentRecipe.recipe != null) {
                viewModel.toggleFavourite(currentRecipe.recipe.id, currentRecipe.recipe.isFavourite);
            }
        });

        btnEatThis.setOnClickListener(v -> {
            if (currentRecipe == null) {
                return;
            }
            RecipeSummary summary = currentRecipe.toDomain();
            double kcalPerServing = CalorieCalculator.recipeKcalPerServing(
                    summary.getIngredients(), Math.max(1, summary.getServings()));
            LogMealBottomSheet sheet = LogMealBottomSheet.newInstance(
                    summary.getId(),
                    summary.getName(),
                    kcalPerServing
            );
            sheet.show(getParentFragmentManager(), "LogMealBottomSheet");
        });

        viewModel.getRecipeById(recipeId).observe(getViewLifecycleOwner(), recipe -> {
            currentRecipe = recipe;
            bindRecipe();
        });

        viewModel.getPantryIds().observe(getViewLifecycleOwner(), ids -> {
            currentPantryIds = ids == null ? Collections.emptySet() : new HashSet<>(ids);
            bindRecipe();
        });
    }

    private void bindRecipe() {
        if (currentRecipe == null || currentRecipe.recipe == null) {
            return;
        }
        RecipeSummary summary = currentRecipe.toDomain();
        tvTitle.setText(summary.getName());
        tvDescription.setText(summary.getDescription());

        btnFavourite.setImageResource(summary.isFavourite()
                ? R.drawable.ic_favorite_filled
                : R.drawable.ic_favorite_outline);

        int kcalPerServing = (int) Math.round(CalorieCalculator.recipeKcalPerServing(
                summary.getIngredients(), Math.max(1, summary.getServings())));
        tvKcal.setText(getString(R.string.recipes_kcal_per_serving, kcalPerServing));
        tvTime.setText(getString(R.string.recipes_prep_time, summary.getPrepMinutes()));
        tvServings.setText(summary.getServings() == 1
                ? getString(R.string.recipes_servings_single)
                : getString(R.string.recipes_servings_count, summary.getServings()));

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        layoutIngredients.removeAllViews();
        List<IngredientAmount> ingredients = summary.getIngredients();
        for (IngredientAmount item : ingredients) {
            View row = inflater.inflate(R.layout.item_recipe_ingredient_row, layoutIngredients, false);
            TextView tvName = row.findViewById(R.id.tvRowIngredientName);
            TextView tvStatus = row.findViewById(R.id.tvRowIngredientStatus);
            TextView tvGrams = row.findViewById(R.id.tvRowIngredientGrams);

            String label = item.getName();
            if (item.isOptional()) {
                label += " (" + getString(R.string.recipe_optional_tag) + ")";
            }
            tvName.setText(label);
            tvGrams.setText(formatGrams(item.getQuantityGrams()));

            if (item.isStaple()) {
                tvStatus.setText(R.string.recipe_staple_tag);
                tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.match_low_fg));
            } else if (currentPantryIds.contains(item.getIngredientId())) {
                tvStatus.setText(R.string.recipe_have_tag);
                tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.match_high_fg));
            } else if (item.isOptional()) {
                tvStatus.setText(R.string.recipe_optional_tag);
                tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.match_low_fg));
            } else {
                tvStatus.setText(R.string.recipe_missing_tag);
                tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.match_mid_fg));
            }
            layoutIngredients.addView(row);
        }

        layoutSteps.removeAllViews();
        String rawSteps = summary.getSteps();
        if (rawSteps != null && !rawSteps.isEmpty()) {
            String[] lines = rawSteps.split("\n");
            for (int i = 0; i < lines.length; i++) {
                String stepText = lines[i].trim();
                if (stepText.isEmpty()) {
                    continue;
                }
                TextView tvStep = (TextView) inflater.inflate(
                        R.layout.item_recipe_step, layoutSteps, false);
                tvStep.setText(String.format(Locale.getDefault(), "%d. %s", i + 1, stepText));
                layoutSteps.addView(tvStep);
            }
        }
    }

    private String formatGrams(double grams) {
        if (Math.abs(grams - Math.round(grams)) < 0.05) {
            return String.format(Locale.getDefault(), "%d g", Math.round(grams));
        }
        return String.format(Locale.getDefault(), "%.1f g", grams);
    }
}
