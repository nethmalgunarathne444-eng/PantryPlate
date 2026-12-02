package com.example.pantryplate.ui.diary;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.pantryplate.R;
import com.example.pantryplate.domain.MealType;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;
import java.util.Locale;

public class LogMealBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_RECIPE_ID = "recipe_id";
    private static final String ARG_RECIPE_NAME = "recipe_name";
    private static final String ARG_KCAL_PER_SERVING = "kcal_per_serving";

    private double servings = 1.0;
    private double kcalPerServing = 0.0;
    private long recipeId = -1L;

    public static LogMealBottomSheet newInstance(long recipeId, String recipeName, double kcalPerServing) {
        LogMealBottomSheet sheet = new LogMealBottomSheet();
        Bundle args = new Bundle();
        args.putLong(ARG_RECIPE_ID, recipeId);
        args.putString(ARG_RECIPE_NAME, recipeName);
        args.putDouble(ARG_KCAL_PER_SERVING, kcalPerServing);
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_log_meal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments();
        String recipeName = "";
        if (args != null) {
            recipeId = args.getLong(ARG_RECIPE_ID, -1L);
            recipeName = args.getString(ARG_RECIPE_NAME, "");
            kcalPerServing = args.getDouble(ARG_KCAL_PER_SERVING, 0.0);
        }

        DiaryViewModel diaryViewModel = new ViewModelProvider(requireActivity()).get(DiaryViewModel.class);

        TextView tvName = view.findViewById(R.id.tvSheetRecipeName);
        TextView tvServings = view.findViewById(R.id.tvServingsValue);
        TextView tvTotalKcal = view.findViewById(R.id.tvSheetTotalKcal);
        MaterialButton btnMinus = view.findViewById(R.id.btnServingsMinus);
        MaterialButton btnPlus = view.findViewById(R.id.btnServingsPlus);
        ChipGroup chipGroupMealTime = view.findViewById(R.id.chipGroupMealTime);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancelLog);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveLog);

        tvName.setText(recipeName);
        chipGroupMealTime.check(defaultMealChipId());
        updateServingsUi(tvServings, tvTotalKcal);

        btnMinus.setOnClickListener(v -> {
            if (servings > 0.5) {
                servings = Math.max(0.5, servings - 0.5);
                updateServingsUi(tvServings, tvTotalKcal);
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (servings < 10.0) {
                servings = Math.min(10.0, servings + 0.5);
                updateServingsUi(tvServings, tvTotalKcal);
            }
        });

        btnCancel.setOnClickListener(v -> dismiss());

        btnSave.setOnClickListener(v -> {
            MealType mealType = selectedMealType(chipGroupMealTime.getCheckedChipId());
            final View anchor = requireActivity().findViewById(R.id.main);
            diaryViewModel.logRecipeMeal(recipeId, mealType, servings, inserted -> {
                if (anchor != null) {
                    int kcal = (int) Math.round(inserted.kcalTotal);
                    Snackbar.make(anchor,
                                    anchor.getContext().getString(R.string.meal_logged_snackbar, kcal),
                                    Snackbar.LENGTH_LONG)
                            .setAction(R.string.action_undo, u -> diaryViewModel.deleteEntry(inserted))
                            .show();
                }
            });
            dismiss();
        });
    }

    private void updateServingsUi(TextView tvServings, TextView tvTotalKcal) {
        tvServings.setText(String.format(Locale.getDefault(), "%.1f", servings));
        int totalKcal = (int) Math.round(kcalPerServing * servings);
        tvTotalKcal.setText(getString(R.string.log_meal_total_kcal, totalKcal));
    }

    private int defaultMealChipId() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 11) {
            return R.id.chipBreakfast;
        } else if (hour < 15) {
            return R.id.chipLunch;
        } else if (hour < 21) {
            return R.id.chipDinner;
        } else {
            return R.id.chipSnack;
        }
    }

    private MealType selectedMealType(int chipId) {
        if (chipId == R.id.chipBreakfast) {
            return MealType.BREAKFAST;
        } else if (chipId == R.id.chipLunch) {
            return MealType.LUNCH;
        } else if (chipId == R.id.chipDinner) {
            return MealType.DINNER;
        } else {
            return MealType.SNACK;
        }
    }
}
