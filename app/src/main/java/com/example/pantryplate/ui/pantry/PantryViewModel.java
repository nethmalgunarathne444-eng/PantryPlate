package com.example.pantryplate.ui.pantry;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.pantryplate.data.entity.Ingredient;
import com.example.pantryplate.data.repository.PantryRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class PantryViewModel extends AndroidViewModel {

    public static final String CATEGORY_ALL = "All";

    public static class PantryListItem {
        public static final int TYPE_HEADER = 0;
        public static final int TYPE_INGREDIENT = 1;

        public final int type;
        public final String headerTitle;
        public final Ingredient ingredient;
        public final boolean selected;

        private PantryListItem(int type, String headerTitle, Ingredient ingredient, boolean selected) {
            this.type = type;
            this.headerTitle = headerTitle;
            this.ingredient = ingredient;
            this.selected = selected;
        }

        public static PantryListItem header(String title) {
            return new PantryListItem(TYPE_HEADER, title, null, false);
        }

        public static PantryListItem item(Ingredient ingredient, boolean selected) {
            return new PantryListItem(TYPE_INGREDIENT, null, ingredient, selected);
        }
    }

    private final PantryRepository repository;
    private final LiveData<List<Ingredient>> allIngredients;
    private final LiveData<List<Long>> pantryIds;

    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>(CATEGORY_ALL);

    private final MediatorLiveData<List<PantryListItem>> displayItems = new MediatorLiveData<>();
    private final MediatorLiveData<List<String>> categories = new MediatorLiveData<>();
    private final MediatorLiveData<Integer> selectedCount = new MediatorLiveData<>();

    public PantryViewModel(@NonNull Application application) {
        super(application);
        repository = new PantryRepository(application);
        allIngredients = repository.getAllIngredients();
        pantryIds = repository.getPantryIngredientIds();

        displayItems.addSource(allIngredients, list -> rebuildList());
        displayItems.addSource(pantryIds, ids -> rebuildList());
        displayItems.addSource(searchQuery, q -> rebuildList());
        displayItems.addSource(selectedCategory, c -> rebuildList());

        categories.addSource(allIngredients, list -> {
            Set<String> cats = new LinkedHashSet<>();
            cats.add(CATEGORY_ALL);
            if (list != null) {
                for (Ingredient ing : list) {
                    cats.add(ing.category);
                }
            }
            categories.setValue(new ArrayList<>(cats));
        });

        selectedCount.addSource(pantryIds, ids ->
                selectedCount.setValue(ids == null ? 0 : ids.size()));
    }

    public LiveData<List<PantryListItem>> getDisplayItems() {
        return displayItems;
    }

    public LiveData<List<String>> getCategories() {
        return categories;
    }

    public LiveData<Integer> getSelectedCount() {
        return selectedCount;
    }

    public String getSelectedCategoryValue() {
        String val = selectedCategory.getValue();
        return val == null ? CATEGORY_ALL : val;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query == null ? "" : query.trim());
    }

    public void setSelectedCategory(String category) {
        selectedCategory.setValue(category == null ? CATEGORY_ALL : category);
    }

    public void toggleIngredient(Ingredient ingredient, boolean selected) {
        if (ingredient == null || ingredient.isStaple) {
            return;
        }
        repository.setIngredientSelected(ingredient.id, selected);
    }

    public void clearPantry() {
        repository.clearPantry();
    }

    private void rebuildList() {
        List<Ingredient> ingredients = allIngredients.getValue();
        if (ingredients == null) {
            displayItems.setValue(Collections.emptyList());
            return;
        }

        List<Long> idList = pantryIds.getValue();
        Set<Long> selectedSet = idList == null ? Collections.emptySet() : new HashSet<>(idList);

        String query = searchQuery.getValue();
        String lowerQuery = query == null ? "" : query.toLowerCase(Locale.getDefault());
        String categoryFilter = getSelectedCategoryValue();

        Map<String, List<Ingredient>> grouped = new LinkedHashMap<>();
        for (Ingredient ing : ingredients) {
            if (!CATEGORY_ALL.equals(categoryFilter) && !categoryFilter.equals(ing.category)) {
                continue;
            }
            if (!lowerQuery.isEmpty() && !ing.name.toLowerCase(Locale.getDefault()).contains(lowerQuery)) {
                continue;
            }
            grouped.computeIfAbsent(ing.category, k -> new ArrayList<>()).add(ing);
        }

        List<PantryListItem> result = new ArrayList<>();
        for (Map.Entry<String, List<Ingredient>> entry : grouped.entrySet()) {
            result.add(PantryListItem.header(entry.getKey()));
            for (Ingredient ing : entry.getValue()) {
                boolean isSelected = ing.isStaple || selectedSet.contains(ing.id);
                result.add(PantryListItem.item(ing, isSelected));
            }
        }
        displayItems.setValue(result);
    }
}
