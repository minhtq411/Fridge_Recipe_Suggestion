package fridge;

import java.util.ArrayList;
import java.util.List;

public class Recipe {
    private final String name;
    private final Integer id;
    private final List<RecipeIngredient> ingredients;

    public Recipe(String name, Integer id, List<RecipeIngredient> ingredients) {
        this.name = name;
        this.id = id;
        this.ingredients = new ArrayList<RecipeIngredient>(ingredients);
    }

    public String getRecipeName() {
        return name;
    }

    public Integer getRecipeId() {
        return id;
    }

    public void addIngredient(RecipeIngredient ingredient) {
        ingredients.add(ingredient);
    }

    public List<RecipeIngredient> getIngredients() {
        return new ArrayList<RecipeIngredient>(ingredients);
    }
}
