package com.example.pantryplate.ui.diary;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pantryplate.R;
import com.example.pantryplate.data.entity.DailyCalorieTotal;
import com.example.pantryplate.data.entity.UserProfile;
import com.example.pantryplate.domain.ActivityLevel;
import com.example.pantryplate.domain.CalorieCalculator;
import com.example.pantryplate.domain.Sex;
import com.example.pantryplate.util.DateUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DiaryFragment extends Fragment {

    private DiaryViewModel viewModel;
    private DiaryAdapter adapter;

    private TextView tvSelectedDate;
    private TextView tvEatenKcal;
    private TextView tvTargetKcal;
    private TextView tvRemainingLabel;
    private TextView tvRemainingKcal;
    private LinearProgressIndicator progressCalories;
    private View layoutNoProfilePrompt;
    private RecyclerView rvDiaryEntries;
    private View layoutEmptyDiary;
    private LinearLayout layoutSevenDays;

    private double currentEaten = 0.0;
    private Double currentTarget = null;
    private List<DailyCalorieTotal> currentSevenDays = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_diary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(DiaryViewModel.class);

        ImageButton btnPrevDay = view.findViewById(R.id.btnPrevDay);
        ImageButton btnNextDay = view.findViewById(R.id.btnNextDay);
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);
        tvEatenKcal = view.findViewById(R.id.tvEatenKcal);
        tvTargetKcal = view.findViewById(R.id.tvTargetKcal);
        tvRemainingLabel = view.findViewById(R.id.tvRemainingLabel);
        tvRemainingKcal = view.findViewById(R.id.tvRemainingKcal);
        progressCalories = view.findViewById(R.id.progressCalories);
        layoutNoProfilePrompt = view.findViewById(R.id.layoutNoProfilePrompt);
        MaterialButton btnSetupProfile = view.findViewById(R.id.btnSetupProfileFromDiary);
        rvDiaryEntries = view.findViewById(R.id.rvDiaryEntries);
        layoutEmptyDiary = view.findViewById(R.id.layoutEmptyDiary);
        layoutSevenDays = view.findViewById(R.id.layoutSevenDays);
        ExtendedFloatingActionButton fabCustom = view.findViewById(R.id.fabAddCustomFood);

        rvDiaryEntries.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DiaryAdapter(entry -> {
            viewModel.deleteEntry(entry);
            View anchor = requireActivity().findViewById(R.id.main);
            if (anchor != null) {
                Snackbar.make(anchor, R.string.diary_entry_deleted, Snackbar.LENGTH_LONG)
                        .setAction(R.string.action_undo, u -> viewModel.restoreEntry(entry))
                        .show();
            }
        });
        rvDiaryEntries.setAdapter(adapter);

        btnPrevDay.setOnClickListener(v -> viewModel.previousDay());
        btnNextDay.setOnClickListener(v -> viewModel.nextDay());
        tvSelectedDate.setOnClickListener(v -> showDatePicker());

        btnSetupProfile.setOnClickListener(v -> {
            BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_nav);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.profileFragment);
            }
        });

        fabCustom.setOnClickListener(v -> {
            CustomFoodDialogFragment dialog = new CustomFoodDialogFragment();
            dialog.show(getParentFragmentManager(), "CustomFoodDialog");
        });

        viewModel.getSelectedDate().observe(getViewLifecycleOwner(), iso -> {
            if (iso != null) {
                tvSelectedDate.setText(DateUtils.formatDisplay(iso));
            }
        });

        viewModel.getEntriesForDate().observe(getViewLifecycleOwner(), entries -> {
            adapter.submitList(entries);
            boolean isEmpty = entries == null || entries.isEmpty();
            rvDiaryEntries.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            layoutEmptyDiary.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        });

        viewModel.getTotalKcalForDate().observe(getViewLifecycleOwner(), total -> {
            currentEaten = total == null ? 0.0 : total;
            renderSummary();
        });

        viewModel.getUserProfile().observe(getViewLifecycleOwner(), profile -> {
            currentTarget = computeTarget(profile);
            renderSummary();
            renderSevenDays();
        });

        viewModel.getLastSevenDaysTotals().observe(getViewLifecycleOwner(), totals -> {
            currentSevenDays = totals;
            renderSevenDays();
        });
    }

    private void showDatePicker() {
        Date current = DateUtils.parseIso(viewModel.getSelectedDateValue());
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.diary_title)
                .setSelection(current.getTime())
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection != null) {
                viewModel.setDate(DateUtils.formatIso(new Date(selection)));
            }
        });
        picker.show(getParentFragmentManager(), "DiaryDatePicker");
    }

    @Nullable
    private Double computeTarget(@Nullable UserProfile profile) {
        if (profile == null || profile.age <= 0 || profile.heightCm <= 0 || profile.weightKg <= 0) {
            return null;
        }
        return CalorieCalculator.dailyTarget(
                Sex.fromString(profile.sex),
                profile.weightKg,
                profile.heightCm,
                profile.age,
                ActivityLevel.fromString(profile.activityLevel)
        );
    }

    private void renderSummary() {
        int eatenRounded = (int) Math.round(currentEaten);
        tvEatenKcal.setText(getString(R.string.diary_kcal_unit, eatenRounded));

        if (currentTarget == null) {
            tvTargetKcal.setText("—");
            tvRemainingLabel.setText(R.string.diary_remaining);
            tvRemainingKcal.setText("—");
            tvRemainingKcal.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
            progressCalories.setProgress(0);
            layoutNoProfilePrompt.setVisibility(View.VISIBLE);
            return;
        }

        layoutNoProfilePrompt.setVisibility(View.GONE);
        int targetRounded = (int) Math.round(currentTarget);
        tvTargetKcal.setText(getString(R.string.diary_kcal_unit, targetRounded));

        int diff = targetRounded - eatenRounded;
        if (diff >= 0) {
            tvRemainingLabel.setText(R.string.diary_remaining);
            tvRemainingKcal.setText(getString(R.string.diary_kcal_unit, diff));
            tvRemainingKcal.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
        } else {
            tvRemainingLabel.setText(R.string.diary_over);
            tvRemainingKcal.setText(getString(R.string.diary_kcal_unit, Math.abs(diff)));
            tvRemainingKcal.setTextColor(ContextCompat.getColor(requireContext(), R.color.over_target));
        }

        int pct = targetRounded > 0 ? Math.min(100, (int) Math.round((currentEaten / targetRounded) * 100.0)) : 0;
        progressCalories.setProgress(pct);
    }

    private void renderSevenDays() {
        if (layoutSevenDays == null) {
            return;
        }
        layoutSevenDays.removeAllViews();

        Map<String, Double> totalsMap = new HashMap<>();
        if (currentSevenDays != null) {
            for (DailyCalorieTotal row : currentSevenDays) {
                totalsMap.put(row.date, row.totalKcal);
            }
        }

        double maxScale = currentTarget != null && currentTarget > 0 ? currentTarget : 2000.0;
        for (Double val : totalsMap.values()) {
            if (val != null && val > maxScale) {
                maxScale = val;
            }
        }

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        String today = DateUtils.todayIso();
        for (int offset = -6; offset <= 0; offset++) {
            String date = DateUtils.shiftDays(today, offset);
            Double val = totalsMap.get(date);
            double kcal = val == null ? 0.0 : val;

            View row = inflater.inflate(R.layout.item_seven_day_row, layoutSevenDays, false);
            TextView tvDay = row.findViewById(R.id.tvSevenDayLabel);
            LinearProgressIndicator bar = row.findViewById(R.id.progressSevenDay);
            TextView tvKcal = row.findViewById(R.id.tvSevenDayKcal);

            tvDay.setText(offset == 0 ? "Today" : DateUtils.formatShortDay(date));
            int progress = maxScale > 0 ? Math.min(100, (int) Math.round((kcal / maxScale) * 100.0)) : 0;
            bar.setProgress(progress);
            tvKcal.setText(getString(R.string.diary_kcal_unit, (int) Math.round(kcal)));
            layoutSevenDays.addView(row);
        }
    }
}
