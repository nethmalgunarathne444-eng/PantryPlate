package com.example.pantryplate.ui.diary;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.pantryplate.R;
import com.example.pantryplate.domain.MealType;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class CustomFoodDialogFragment extends BottomSheetDialogFragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_custom_food, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DiaryViewModel diaryViewModel = new ViewModelProvider(requireActivity()).get(DiaryViewModel.class);

        TextInputLayout tilName = view.findViewById(R.id.tilCustomName);
        TextInputEditText etName = view.findViewById(R.id.etCustomName);
        TextInputLayout tilKcal = view.findViewById(R.id.tilCustomKcal);
        TextInputEditText etKcal = view.findViewById(R.id.etCustomKcal);
        ChipGroup chipGroup = view.findViewById(R.id.chipGroupCustomMealTime);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancelCustom);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveCustom);

        btnCancel.setOnClickListener(v -> dismiss());

        btnSave.setOnClickListener(v -> {
            tilName.setError(null);
            tilKcal.setError(null);

            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            String kcalStr = etKcal.getText() == null ? "" : etKcal.getText().toString().trim();

            boolean valid = true;
            if (name.isEmpty()) {
                tilName.setError(getString(R.string.custom_food_name_error));
                valid = false;
            }

            double kcal = -1;
            try {
                kcal = Double.parseDouble(kcalStr);
            } catch (NumberFormatException ignored) {
            }
            if (kcal < 1 || kcal > 5000) {
                tilKcal.setError(getString(R.string.custom_food_kcal_error));
                valid = false;
            }

            if (!valid) {
                return;
            }

            MealType mealType = selectedMealType(chipGroup.getCheckedChipId());
            final View anchor = requireActivity().findViewById(R.id.main);
            diaryViewModel.logCustomFood(name, kcal, mealType, inserted -> {
                if (anchor != null) {
                    int rounded = (int) Math.round(inserted.kcalTotal);
                    Snackbar.make(anchor,
                                    anchor.getContext().getString(R.string.meal_logged_snackbar, rounded),
                                    Snackbar.LENGTH_LONG)
                            .setAction(R.string.action_undo, u -> diaryViewModel.deleteEntry(inserted))
                            .show();
                }
            });
            dismiss();
        });
    }

    private MealType selectedMealType(int chipId) {
        if (chipId == R.id.chipCustomBreakfast) {
            return MealType.BREAKFAST;
        } else if (chipId == R.id.chipCustomLunch) {
            return MealType.LUNCH;
        } else if (chipId == R.id.chipCustomDinner) {
            return MealType.DINNER;
        } else {
            return MealType.SNACK;
        }
    }
}
