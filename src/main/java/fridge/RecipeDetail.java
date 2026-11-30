package fridge;

import java.util.ArrayList;
import java.util.List;

public class RecipeDetail {
    private final Recipe recipe;
    private final Double score;
    private final List<RecipeIngredient> missingIngredients;

    public RecipeDetail(Recipe recipe, Double score, List<RecipeIngredient> missingIngredients) {
        this.score = score;
        this.missingIngredients = new ArrayList<>(missingIngredients);
        this.recipe = recipe;
    }

    public Double getScore() {
        return score;
    }

    public List<RecipeIngredient> getMissingIngredients() {
        return missingIngredients;
    }

    public Recipe getRecipe() {
        return recipe;
    }
}
