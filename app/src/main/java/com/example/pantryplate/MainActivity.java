package com.example.pantryplate;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.pantryplate.data.AppDatabase;
import com.example.pantryplate.data.entity.UserProfile;
import com.example.pantryplate.ui.profile.ProfileFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private AppBarConfiguration appBarConfiguration;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);

        bottomNav = findViewById(R.id.bottom_nav);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment == null) {
            return;
        }
        navController = navHostFragment.getNavController();

        Set<Integer> topLevelDestinations = new HashSet<>(Arrays.asList(
                R.id.pantryFragment,
                R.id.recipeListFragment,
                R.id.diaryFragment,
                R.id.profileFragment
        ));
        appBarConfiguration = new AppBarConfiguration.Builder(topLevelDestinations).build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(bottomNav, navController);

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            boolean isFirstRunProfile = id == R.id.profileFragment
                    && arguments != null
                    && arguments.getBoolean("isFirstRun", false);

            if (id == R.id.recipeDetailFragment || isFirstRunProfile) {
                bottomNav.setVisibility(View.GONE);
            } else {
                bottomNav.setVisibility(View.VISIBLE);
            }
        });

        if (savedInstanceState == null) {
            checkFirstRunProfile();
        }
    }

    private void checkFirstRunProfile() {
        SharedPreferences prefs = getSharedPreferences(ProfileFragment.PREFS_NAME, MODE_PRIVATE);
        if (prefs.getBoolean(ProfileFragment.KEY_ONBOARDING_DONE, false)) {
            return;
        }
        AppDatabase.databaseWriteExecutor.execute(() -> {
            UserProfile profile = AppDatabase.getInstance(this).profileDao().getProfileSync();
            if (profile == null) {
                runOnUiThread(() -> {
                    if (!isFinishing() && navController != null
                            && navController.getCurrentDestination() != null
                            && navController.getCurrentDestination().getId() == R.id.pantryFragment) {
                        Bundle args = new Bundle();
                        args.putBoolean("isFirstRun", true);
                        NavOptions options = new NavOptions.Builder()
                                .setPopUpTo(R.id.pantryFragment, true)
                                .build();
                        navController.navigate(R.id.profileFragment, args, options);
                    }
                });
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        return (navController != null && NavigationUI.navigateUp(navController, appBarConfiguration))
                || super.onSupportNavigateUp();
    }
}
