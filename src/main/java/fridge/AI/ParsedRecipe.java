package fridge.AI;

import fridge.RecipeIngredient;

import java.util.List;

public record ParsedRecipe(String recipeName, List<ParsedIngredient> recipeIngredientList) {
}
