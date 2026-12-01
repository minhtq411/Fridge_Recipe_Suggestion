package fridge;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class RecipeSuggestor {
    private final List<Recipe> availableRecipes;
    private final List<FridgeItem> availableFood;
    private final LocalDate today;

    public RecipeSuggestor(List<Recipe> availableRecipes, List<FridgeItem> availableFood, LocalDate today) {
        this.availableRecipes = new ArrayList<>(availableRecipes);
        this.availableFood = new ArrayList<>(availableFood);
        this.today = today;
    }

    public List<Recipe> getAvailableRecipes() {
        return new ArrayList<>(availableRecipes);
    }

    public List<FridgeItem> getAvailableFood() {
        return new ArrayList<>(availableFood);
    }

    public List<RecipeDetail> evaluateAll() {
        // Collect and combine similar ingredients into each line
        HashMap<Integer, HashMap<String, Double>> ingredients = new HashMap<>();
        for(FridgeItem food : availableFood) {
            int foodId = food.showFoodId();
            // Check if expiry date is before today to ignore
            if(food.showExpiry().isBefore(today)) {
                continue;
            }
            if(ingredients.containsKey(foodId)) {
                HashMap<String, Double> quantityUnit = ingredients.get(foodId);
                String unit = food.showUnit();
                if(!quantityUnit.containsKey(unit)) {
                    quantityUnit.put(unit, food.showQuantity());
                } else {
                    Double quantity = quantityUnit.get(unit) + food.showQuantity();
                    quantityUnit.remove(unit);
                    quantityUnit.put(unit, quantity);
                }
            } else {
                HashMap<String, Double> quantityUnit = new HashMap<>();
                quantityUnit.put(food.showUnit(), food.showQuantity());
                ingredients.put(foodId, quantityUnit);
            }
        }

        // Create recipe detail for all recipes, start point is 0.0
        // Iterate through recipe's ingredient and find all their missing ingredients
        List<RecipeDetail> recipeDetails = new ArrayList<>();
        for(Recipe recipe : availableRecipes) {
            List<RecipeIngredient> neededIngredient = recipe.getIngredients();
            List<RecipeIngredient> missingIngredients = new ArrayList<>();
            for(RecipeIngredient ingredient : neededIngredient) {
                int ingredientId = ingredient.getFoodId();
                if(ingredients.containsKey(ingredientId)) {
                    HashMap<String, Double> quantityUnit = ingredients.get(ingredientId);
                    if(quantityUnit.containsKey(ingredient.getUnit())) {
                        Double quantity = quantityUnit.get(ingredient.getUnit());
                        if(quantity - ingredient.getQuantity() < 0) {
                            Double missingQuantity = Math.abs(quantity - ingredient.getQuantity());
                            String unit = ingredient.getUnit();
                            RecipeIngredient missed = new RecipeIngredient(ingredientId, missingQuantity, unit);
                            missingIngredients.add(missed);
                        }
                    } else {
                        Double quantity = ingredient.getQuantity();
                        String unit = ingredient.getUnit();
                        RecipeIngredient missed = new RecipeIngredient(ingredientId, quantity, unit);
                        missingIngredients.add(missed);
                    }
                } else {
                    Double quantity = ingredient.getQuantity();
                    String unit = ingredient.getUnit();
                    RecipeIngredient missed = new RecipeIngredient(ingredientId, quantity, unit);
                    missingIngredients.add(missed);
                }
            }

            // Calculate score
            double score = calculateScore(neededIngredient.size(), missingIngredients.size(), 0);

            recipeDetails.add(new RecipeDetail(recipe, score, missingIngredients));
        }
        return recipeDetails;
    }

    // TODO: Calculate score
    public static double calculateScore(int totalIngredients, int missingCount, int nearExpiryCount) {
        double score = 10.0;
        if(totalIngredients != 0) {
            score = (double) (totalIngredients - missingCount) / totalIngredients;
            score *= 10;
        }
        return score;
    }

    public List<RecipeDetail> rankingRecipes() {
        List<RecipeDetail> sortedDetails = new ArrayList<>(evaluateAll());
        sortedDetails.sort((x, y) -> Double.compare(y.score(), x.score()));
        return sortedDetails;
    }

    public List<RecipeDetail> canCookNow() {
        List<RecipeDetail> recipes = new ArrayList<>();
        List<RecipeDetail> allRecipes = evaluateAll();
        for(RecipeDetail detail : allRecipes) {
            if(detail.missingIngredients().isEmpty()) {
                recipes.add(detail);
            }
        }
        return recipes;
    }

    // Almost ready here is around 2/3 ingredients ready at least (1/3 ingredient items listed in the missing
    // ingredients) only
    public List<RecipeDetail> almostAvailableToCook() {
        List<RecipeDetail> lst = new ArrayList<>();
        List<RecipeDetail> allRecipes = evaluateAll();
        for(RecipeDetail recipe : allRecipes) {
            int totalIngredientNeed = recipe.recipe().getIngredients().size();
            int numMissing = recipe.missingIngredients().size();
            // != 0 since we need to remove case where missing 0 ingredients
            if(numMissing != 0 && (long) numMissing * 3 <= totalIngredientNeed) {
                lst.add(recipe);
            }
        }
        return lst;
    }
}
