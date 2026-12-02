package com.example.pantryplate.ui.recipes;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.pantryplate.data.entity.RecipeWithIngredients;
import com.example.pantryplate.data.repository.RecipeRepository;
import com.example.pantryplate.domain.RecipeMatch;
import com.example.pantryplate.domain.RecipeMatcher;
import com.example.pantryplate.domain.RecipeSummary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RecipeViewModel extends AndroidViewModel {

    public static class RecipeUiState {
        public final List<RecipeMatch> matches;
        public final boolean pantryEmpty;
        public final boolean browseAllOverride;
        public final boolean favouritesOnly;

        public RecipeUiState(List<RecipeMatch> matches,
                             boolean pantryEmpty,
                             boolean browseAllOverride,
                             boolean favouritesOnly) {
            this.matches = matches;
            this.pantryEmpty = pantryEmpty;
            this.browseAllOverride = browseAllOverride;
            this.favouritesOnly = favouritesOnly;
        }
    }

    private final RecipeRepository repository;
    private final RecipeMatcher matcher = new RecipeMatcher();

    private final LiveData<List<RecipeWithIngredients>> allRecipes;
    private final LiveData<List<Long>> pantryIds;

    private final MutableLiveData<Integer> maxMissingFilter = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> favouritesOnly = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> browseAllOverride = new MutableLiveData<>(false);

    private final MediatorLiveData<RecipeUiState> uiState = new MediatorLiveData<>();

    public RecipeViewModel(@NonNull Application application) {
        super(application);
        repository = new RecipeRepository(application);
        allRecipes = repository.getAllRecipesWithIngredients();
        pantryIds = repository.getPantryIngredientIds();

        uiState.addSource(allRecipes, r -> recompute());
        uiState.addSource(pantryIds, ids -> recompute());
        uiState.addSource(maxMissingFilter, f -> recompute());
        uiState.addSource(favouritesOnly, fav -> recompute());
        uiState.addSource(browseAllOverride, b -> recompute());
    }

    public LiveData<RecipeUiState> getUiState() {
        return uiState;
    }

    public LiveData<RecipeWithIngredients> getRecipeById(long recipeId) {
        return repository.getRecipeById(recipeId);
    }

    public LiveData<List<Long>> getPantryIds() {
        return pantryIds;
    }

    public void setMaxMissingFilter(Integer maxMissing) {
        maxMissingFilter.setValue(maxMissing);
    }

    public void setFavouritesOnly(boolean favOnly) {
        favouritesOnly.setValue(favOnly);
    }

    public void setBrowseAllOverride(boolean override) {
        browseAllOverride.setValue(override);
    }

    public void toggleFavourite(long recipeId, boolean currentlyFavourite) {
        repository.setFavourite(recipeId, !currentlyFavourite);
    }

    private void recompute() {
        List<RecipeWithIngredients> rawRecipes = allRecipes.getValue();
        List<Long> idList = pantryIds.getValue();
        boolean isPantryEmpty = idList == null || idList.isEmpty();
        boolean isFavOnly = Boolean.TRUE.equals(favouritesOnly.getValue());
        boolean isBrowseAll = Boolean.TRUE.equals(browseAllOverride.getValue());

        if (rawRecipes == null) {
            uiState.setValue(new RecipeUiState(Collections.emptyList(), isPantryEmpty, isBrowseAll, isFavOnly));
            return;
        }

        if (isPantryEmpty && !isBrowseAll && !isFavOnly) {
            uiState.setValue(new RecipeUiState(Collections.emptyList(), true, false, false));
            return;
        }

        Set<Long> pantrySet = isPantryEmpty ? Collections.emptySet() : new HashSet<>(idList);
        List<RecipeSummary> summaries = new ArrayList<>(rawRecipes.size());
        for (RecipeWithIngredients r : rawRecipes) {
            RecipeSummary summary = r.toDomain();
            if (isFavOnly && !summary.isFavourite()) {
                continue;
            }
            summaries.add(summary);
        }

        List<RecipeMatch> matches = matcher.match(summaries, pantrySet, maxMissingFilter.getValue());
        uiState.setValue(new RecipeUiState(matches, isPantryEmpty, isBrowseAll, isFavOnly));
    }
}
