package com.example.pantryplate.ui.pantry;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class PantryFragment extends Fragment {

    private PantryViewModel viewModel;
    private IngredientAdapter adapter;
    private ChipGroup chipGroupCategories;
    private TextView tvEmptySearch;
    private TextView tvSelectedCount;
    private MaterialButton btnClearPantry;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pantry, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(PantryViewModel.class);

        TextInputEditText etSearch = view.findViewById(R.id.etSearch);
        chipGroupCategories = view.findViewById(R.id.chipGroupCategories);
        tvEmptySearch = view.findViewById(R.id.tvEmptySearch);
        tvSelectedCount = view.findViewById(R.id.tvSelectedCount);
        btnClearPantry = view.findViewById(R.id.btnClearPantry);
        MaterialButton btnFindRecipes = view.findViewById(R.id.btnFindRecipes);

        RecyclerView rvIngredients = view.findViewById(R.id.rvIngredients);
        rvIngredients.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new IngredientAdapter((ingredient, newSelected) ->
                viewModel.toggleIngredient(ingredient, newSelected));
        rvIngredients.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnClearPantry.setOnClickListener(v -> viewModel.clearPantry());
        btnFindRecipes.setOnClickListener(v -> {
            BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_nav);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.recipeListFragment);
            } else {
                NavHostFragment.findNavController(this).navigate(R.id.recipeListFragment);
            }
        });

        viewModel.getCategories().observe(getViewLifecycleOwner(), this::populateCategoryChips);

        viewModel.getDisplayItems().observe(getViewLifecycleOwner(), items -> {
            adapter.submitList(items);
            boolean isEmpty = items == null || items.isEmpty();
            tvEmptySearch.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        });

        viewModel.getSelectedCount().observe(getViewLifecycleOwner(), count -> {
            int safeCount = count == null ? 0 : count;
            tvSelectedCount.setText(getString(R.string.pantry_selected_count, safeCount));
            btnClearPantry.setEnabled(safeCount > 0);
        });
    }

    private void populateCategoryChips(List<String> categories) {
        if (categories == null || categories.isEmpty()) {
            return;
        }
        chipGroupCategories.setOnCheckedStateChangeListener(null);
        chipGroupCategories.removeAllViews();

        String activeCategory = viewModel.getSelectedCategoryValue();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (String category : categories) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_filter_chip, chipGroupCategories, false);
            chip.setId(View.generateViewId());
            chip.setText(category);
            chip.setChecked(category.equals(activeCategory));
            chip.setTag(category);
            chipGroupCategories.addView(chip);
        }

        chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                View checkedView = group.findViewById(checkedIds.get(0));
                if (checkedView != null && checkedView.getTag() instanceof String) {
                    viewModel.setSelectedCategory((String) checkedView.getTag());
                }
            }
        });
    }
}
