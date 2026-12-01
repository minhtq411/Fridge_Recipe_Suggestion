package fridge;

import java.util.ArrayList;
import java.util.List;

public record RecipeDetail(Recipe recipe, double score, List<RecipeIngredient> missingIngredients) {
    public RecipeDetail(Recipe recipe, double score, List<RecipeIngredient> missingIngredients) {
        this.score = score;
        this.missingIngredients = new ArrayList<>(missingIngredients);
        this.recipe = recipe;
    }
}
