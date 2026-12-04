package fridge;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class RecipeSuggestor {
    private final List<Recipe> availableRecipes;
    private final List<FridgeItem> availableFood;
    private final LocalDate today;
    private static final long NEAR_EXPIRY_DAYS = 2;
    private static final double MAX_BASE = 8.0;
    private static final double MAX_BONUS = 2.0;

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

    private record FoodKey(int foodId, Unit unit) {}

    public List<RecipeDetail> evaluateAll() {
        // Hash map to contain almost expire item and their amount
        HashMap<FoodKey, Double> nearExpiryMap = new HashMap<>();

        // Collect and combine similar ingredients into each line
        HashMap<Integer, HashMap<Unit, Double>> ingredients = new HashMap<>();
        for(FridgeItem food : availableFood) {
            int foodId = food.showFoodId();
            // Check if expiry date is before today to ignore
            if(food.showExpiry().isBefore(today)) {
                continue;
            }

            // Check if there is any ingredient nearly expire (at most 2 days)
            long daysUntilExpiry = ChronoUnit.DAYS.between(today, food.showExpiry());
            if (daysUntilExpiry >= 0 && daysUntilExpiry <= NEAR_EXPIRY_DAYS) {
                double quantity = food.showQuantity();
                FoodKey key = new FoodKey(food.showFoodId(), food.showUnit());
                if(nearExpiryMap.containsKey(key)) {
                    double myQuantity = nearExpiryMap.get(key);
                    myQuantity += quantity;
                    nearExpiryMap.put(key, myQuantity);
                } else {
                    nearExpiryMap.put(key, quantity);
                }
            }
            if(ingredients.containsKey(foodId)) {
                HashMap<Unit, Double> quantityUnit = ingredients.get(foodId);
                Unit unit = food.showUnit();
                if(!quantityUnit.containsKey(unit)) {
                    quantityUnit.put(unit, food.showQuantity());
                } else {
                    Double quantity = quantityUnit.get(unit) + food.showQuantity();
                    quantityUnit.remove(unit);
                    quantityUnit.put(unit, quantity);
                }
            } else {
                HashMap<Unit, Double> quantityUnit = new HashMap<>();
                quantityUnit.put(food.showUnit(), food.showQuantity());
                ingredients.put(foodId, quantityUnit);
            }
        }

        // Create recipe detail for all recipes, start point is 0.0
        // Iterate through recipe's ingredient and find all their missing ingredients
        List<RecipeDetail> recipeDetails = new ArrayList<>();
        for(Recipe recipe : availableRecipes) {
            double nearExpiryCount = 0.0;
            List<RecipeIngredient> neededIngredient = recipe.getIngredients();
            List<RecipeIngredient> missingIngredients = new ArrayList<>();
            for(RecipeIngredient ingredient : neededIngredient) {
                // Check if any of the ingredient in the recipe in those existed almost expire items
                FoodKey key = new FoodKey(ingredient.getFoodId(), ingredient.getUnit());
                if (nearExpiryMap.containsKey(key)) {
                    double almostExpireQuantity = nearExpiryMap.get(key);
                    double ratio;
                    if(almostExpireQuantity == 0) {
                        ratio = 0.0;
                    } else {
                        ratio = Math.min(almostExpireQuantity, ingredient.getQuantity()) / almostExpireQuantity;
                    }

                    nearExpiryCount += ratio;
                }
                int ingredientId = ingredient.getFoodId();
                if(ingredients.containsKey(ingredientId)) {
                    HashMap<Unit, Double> quantityUnit = ingredients.get(ingredientId);
                    if(quantityUnit.containsKey(ingredient.getUnit())) {
                        Double quantity = quantityUnit.get(ingredient.getUnit());
                        if(quantity - ingredient.getQuantity() < 0) {
                            Double missingQuantity = Math.abs(quantity - ingredient.getQuantity());
                            Unit unit = ingredient.getUnit();
                            RecipeIngredient missed = new RecipeIngredient(ingredientId, missingQuantity, unit);
                            missingIngredients.add(missed);
                        }
                    } else {
                        Double quantity = ingredient.getQuantity();
                        Unit unit = ingredient.getUnit();
                        RecipeIngredient missed = new RecipeIngredient(ingredientId, quantity, unit);
                        missingIngredients.add(missed);
                    }
                } else {
                    Double quantity = ingredient.getQuantity();
                    Unit unit = ingredient.getUnit();
                    RecipeIngredient missed = new RecipeIngredient(ingredientId, quantity, unit);
                    missingIngredients.add(missed);
                }
            }

            // Calculate score
            double score = calculateScore(neededIngredient.size(), missingIngredients.size(), nearExpiryCount);

            recipeDetails.add(new RecipeDetail(recipe, score, missingIngredients));
        }
        return recipeDetails;
    }

    // TODO: Calculate score
    public static double calculateScore(int totalIngredients, int missingCount, double nearExpiryCount) throws IllegalArgumentException {
        double bonus = 0.0;
        double base = 0.0;

        if(totalIngredients < 0 || missingCount < 0 || nearExpiryCount < 0) {
            throw new IllegalArgumentException("total ingredients or missing count or near expiry count less than 0");
        }

        if(nearExpiryCount > totalIngredients || missingCount > totalIngredients) {
            throw new IllegalArgumentException("near expiry items or missing items can't be more than total ingredients");
        }

        if(totalIngredients != 0) {
            base = (double) (totalIngredients - missingCount) / totalIngredients;
            base *= MAX_BASE;

            bonus = (double) nearExpiryCount / totalIngredients;
            bonus *= MAX_BONUS;
        } else {
            base = MAX_BASE;
        }

        return base + bonus;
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
