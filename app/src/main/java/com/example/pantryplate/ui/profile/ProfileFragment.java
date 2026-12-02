package com.example.pantryplate.ui.profile;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.example.pantryplate.R;
import com.example.pantryplate.data.entity.UserProfile;
import com.example.pantryplate.domain.ActivityLevel;
import com.example.pantryplate.domain.CalorieCalculator;
import com.example.pantryplate.domain.Sex;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class ProfileFragment extends Fragment {

    public static final String PREFS_NAME = "pantryplate_prefs";
    public static final String KEY_ONBOARDING_DONE = "onboarding_done";

    private ProfileViewModel viewModel;

    private MaterialButtonToggleGroup toggleSex;
    private TextInputLayout tilAge;
    private TextInputEditText etAge;
    private TextInputLayout tilHeight;
    private TextInputEditText etHeight;
    private TextInputLayout tilWeight;
    private TextInputEditText etWeight;
    private AutoCompleteTextView dropdownActivity;
    private TextView tvTargetPreview;
    private TextView tvBmrPreview;

    private ActivityLevel selectedActivity = ActivityLevel.MODERATELY_ACTIVE;
    private boolean isFirstRun = false;
    private boolean populatedFromDb = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getArguments() != null) {
            isFirstRun = getArguments().getBoolean("isFirstRun", false);
        }

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        View onboardingHeader = view.findViewById(R.id.layoutOnboardingHeader);
        toggleSex = view.findViewById(R.id.toggleSex);
        tilAge = view.findViewById(R.id.tilAge);
        etAge = view.findViewById(R.id.etAge);
        tilHeight = view.findViewById(R.id.tilHeight);
        etHeight = view.findViewById(R.id.etHeight);
        tilWeight = view.findViewById(R.id.tilWeight);
        etWeight = view.findViewById(R.id.etWeight);
        dropdownActivity = view.findViewById(R.id.dropdownActivity);
        tvTargetPreview = view.findViewById(R.id.tvTargetPreview);
        tvBmrPreview = view.findViewById(R.id.tvBmrPreview);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveProfile);
        MaterialButton btnSkip = view.findViewById(R.id.btnSkipProfile);

        if (isFirstRun) {
            onboardingHeader.setVisibility(View.VISIBLE);
            btnSave.setText(R.string.profile_save_start);
            btnSkip.setVisibility(View.VISIBLE);
        }

        ActivityLevel[] levels = ActivityLevel.values();
        String[] labels = new String[levels.length];
        for (int i = 0; i < levels.length; i++) {
            labels[i] = levels[i].getLabel();
        }
        ArrayAdapter<String> activityAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                labels
        );
        dropdownActivity.setAdapter(activityAdapter);
        dropdownActivity.setText(selectedActivity.getLabel(), false);
        dropdownActivity.setOnItemClickListener((parent, itemView, position, id) -> {
            selectedActivity = levels[position];
            updateLivePreview();
        });

        toggleSex.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                updateLivePreview();
            }
        });

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateLivePreview();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        etAge.addTextChangedListener(watcher);
        etHeight.addTextChangedListener(watcher);
        etWeight.addTextChangedListener(watcher);

        btnSave.setOnClickListener(v -> onSaveClicked());
        btnSkip.setOnClickListener(v -> finishOnboarding());

        viewModel.getProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null && !populatedFromDb) {
                populatedFromDb = true;
                bindProfile(profile);
            }
        });
    }

    private void bindProfile(UserProfile profile) {
        Sex sex = Sex.fromString(profile.sex);
        toggleSex.check(sex == Sex.FEMALE ? R.id.btnFemale : R.id.btnMale);
        etAge.setText(String.valueOf(profile.age));
        etHeight.setText(formatNumber(profile.heightCm));
        etWeight.setText(formatNumber(profile.weightKg));
        selectedActivity = ActivityLevel.fromString(profile.activityLevel);
        dropdownActivity.setText(selectedActivity.getLabel(), false);
        updateLivePreview();
    }

    private void updateLivePreview() {
        Integer age = parseInt(etAge);
        Double height = parseDouble(etHeight);
        Double weight = parseDouble(etWeight);

        if (age == null || age < 10 || age > 120
                || height == null || height < 80 || height > 250
                || weight == null || weight < 25 || weight > 300) {
            tvTargetPreview.setText("—");
            tvBmrPreview.setText("");
            return;
        }

        Sex sex = getSelectedSex();
        double bmr = CalorieCalculator.bmr(sex, weight, height, age);
        double target = CalorieCalculator.dailyTarget(bmr, selectedActivity);

        tvTargetPreview.setText(getString(R.string.profile_target_value, (int) Math.round(target)));
        tvBmrPreview.setText(getString(R.string.profile_bmr_label, (int) Math.round(bmr)));
    }

    private void onSaveClicked() {
        tilAge.setError(null);
        tilHeight.setError(null);
        tilWeight.setError(null);

        Integer age = parseInt(etAge);
        Double height = parseDouble(etHeight);
        Double weight = parseDouble(etWeight);

        boolean valid = true;
        if (age == null || age < 10 || age > 120) {
            tilAge.setError(getString(R.string.profile_age_error));
            valid = false;
        }
        if (height == null || height < 80 || height > 250) {
            tilHeight.setError(getString(R.string.profile_height_error));
            valid = false;
        }
        if (weight == null || weight < 25 || weight > 300) {
            tilWeight.setError(getString(R.string.profile_weight_error));
            valid = false;
        }

        if (!valid) {
            return;
        }

        viewModel.saveProfile(getSelectedSex(), age, height, weight, selectedActivity);
        markOnboardingDone();

        View anchor = requireActivity().findViewById(R.id.main);
        if (anchor != null) {
            Snackbar.make(anchor, R.string.profile_saved, Snackbar.LENGTH_SHORT).show();
        }

        if (isFirstRun) {
            finishOnboarding();
        }
    }

    private void finishOnboarding() {
        markOnboardingDone();
        NavOptions options = new NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build();
        NavHostFragment.findNavController(this).navigate(R.id.pantryFragment, null, options);
    }

    private void markOnboardingDone() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply();
    }

    private Sex getSelectedSex() {
        return toggleSex.getCheckedButtonId() == R.id.btnFemale ? Sex.FEMALE : Sex.MALE;
    }

    @Nullable
    private Integer parseInt(TextInputEditText et) {
        if (et.getText() == null) {
            return null;
        }
        String text = et.getText().toString().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Nullable
    private Double parseDouble(TextInputEditText et) {
        if (et.getText() == null) {
            return null;
        }
        String text = et.getText().toString().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String formatNumber(double value) {
        if (Math.abs(value - Math.round(value)) < 0.05) {
            return String.valueOf(Math.round(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }
}
