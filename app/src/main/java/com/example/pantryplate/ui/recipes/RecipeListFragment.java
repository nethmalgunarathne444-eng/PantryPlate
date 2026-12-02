package com.example.pantryplate.ui.recipes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pantryplate.R;
import com.example.pantryplate.domain.RecipeMatch;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

public class RecipeListFragment extends Fragment {

    private RecipeViewModel viewModel;
    private RecipeAdapter adapter;
    private RecyclerView rvRecipes;
    private View layoutEmpty;
    private TextView tvEmptyTitle;
    private TextView tvEmptySubtitle;
    private MaterialButton btnGoToPantry;
    private MaterialButton btnBrowseAll;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_recipe_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(RecipeViewModel.class);

        rvRecipes = view.findViewById(R.id.rvRecipes);
        layoutEmpty = view.findViewById(R.id.layoutEmptyRecipes);
        tvEmptyTitle = view.findViewById(R.id.tvEmptyRecipesTitle);
        tvEmptySubtitle = view.findViewById(R.id.tvEmptyRecipesSubtitle);
        btnGoToPantry = view.findViewById(R.id.btnGoToPantry);
        btnBrowseAll = view.findViewById(R.id.btnBrowseAllRecipes);

        rvRecipes.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecipeAdapter(new RecipeAdapter.OnRecipeActionListener() {
            @Override
            public void onRecipeClick(RecipeMatch match) {
                Bundle args = new Bundle();
                args.putLong("recipeId", match.getRecipe().getId());
                NavHostFragment.findNavController(RecipeListFragment.this)
                        .navigate(R.id.action_recipeList_to_recipeDetail, args);
            }

            @Override
            public void onFavouriteToggle(RecipeMatch match) {
                viewModel.toggleFavourite(
                        match.getRecipe().getId(),
                        match.getRecipe().isFavourite()
                );
            }
        });
        rvRecipes.setAdapter(adapter);

        ChipGroup chipGroupFilter = view.findViewById(R.id.chipGroupMissingFilter);
        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chipExact) {
                viewModel.setMaxMissingFilter(0);
            } else if (id == R.id.chipMax1) {
                viewModel.setMaxMissingFilter(1);
            } else if (id == R.id.chipMax2) {
                viewModel.setMaxMissingFilter(2);
            } else if (id == R.id.chipMax3) {
                viewModel.setMaxMissingFilter(3);
            } else {
                viewModel.setMaxMissingFilter(null);
            }
        });

        Chip chipFavourites = view.findViewById(R.id.chipFavourites);
        chipFavourites.setOnCheckedChangeListener((buttonView, isChecked) ->
                viewModel.setFavouritesOnly(isChecked));

        btnGoToPantry.setOnClickListener(v -> {
            BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_nav);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.pantryFragment);
            } else {
                NavHostFragment.findNavController(this).navigate(R.id.pantryFragment);
            }
        });

        btnBrowseAll.setOnClickListener(v -> viewModel.setBrowseAllOverride(true));

        viewModel.getUiState().observe(getViewLifecycleOwner(), this::renderState);
    }

    private void renderState(RecipeViewModel.RecipeUiState state) {
        if (state == null) {
            return;
        }
        adapter.submitList(state.matches);
        boolean isEmpty = state.matches.isEmpty();

        rvRecipes.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        if (isEmpty) {
            if (state.pantryEmpty && !state.browseAllOverride && !state.favouritesOnly) {
                tvEmptyTitle.setText(R.string.recipes_empty_pantry_title);
                tvEmptySubtitle.setText(R.string.recipes_empty_pantry_subtitle);
                btnGoToPantry.setVisibility(View.VISIBLE);
                btnBrowseAll.setVisibility(View.VISIBLE);
            } else {
                tvEmptyTitle.setText(R.string.recipes_empty_filtered_title);
                tvEmptySubtitle.setText(R.string.recipes_empty_filtered_subtitle);
                btnGoToPantry.setVisibility(View.GONE);
                btnBrowseAll.setVisibility(View.GONE);
            }
        }
    }
}
