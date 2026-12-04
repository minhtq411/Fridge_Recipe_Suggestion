import fridge.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RecipeSuggestorTest {
    public RecipeSuggestor suggestor;
    public static final LocalDate testTime = LocalDate.of(2026,12,5);

    @Test
    public void emptyFridge() {
        List<RecipeIngredient> friedEggIngredient = new ArrayList<>();
        RecipeIngredient egg = new RecipeIngredient(4, 3.0, Unit.UNIT);
        RecipeIngredient fishSauce = new RecipeIngredient(5, 15.0, Unit.ML);
        friedEggIngredient.add(egg);
        friedEggIngredient.add(fishSauce);
        Recipe friedEgg = new Recipe("fried egg", 3, friedEggIngredient);
        List<Recipe> recipes = new ArrayList<>();
        recipes.add(friedEgg);
        List<FridgeItem> availableFood = new ArrayList<>();
        suggestor = new RecipeSuggestor(recipes, availableFood, LocalDate.now());
        assertEquals(0, suggestor.getAvailableFood().size());
        assertEquals(1, suggestor.getAvailableRecipes().size());
        assertEquals(1, suggestor.rankingRecipes().size());
    }

    @Test
    public void emptyRecipe() {
        List<Recipe> recipes = new ArrayList<>();
        List<FridgeItem> availableFood = new ArrayList<>();
        FridgeItem foodOne = new FridgeItem(1, 2, LocalDate.of(2027, 3, 12), Unit.ML, 15.0);
        FridgeItem foodTwo = new FridgeItem(2, 5, LocalDate.of(2027, 5, 6), Unit.UNIT, 5.0);
        availableFood.add(foodOne);
        availableFood.add(foodTwo);
        suggestor = new RecipeSuggestor(recipes, availableFood, testTime);
        assertEquals(2, suggestor.getAvailableFood().size());
        assertEquals(0, suggestor.getAvailableRecipes().size());
        assertEquals(0, suggestor.rankingRecipes().size());
    }

    @Test
    public void notAllAreEnough() {
        List<Recipe> recipes = new ArrayList<>();
        List<FridgeItem> availableFood = new ArrayList<>();

        FridgeItem wine = new FridgeItem(1, 1, LocalDate.of(2027, 5, 12), Unit.ML, 15.0);
        FridgeItem egg = new FridgeItem(2, 2, LocalDate.of(2027, 4, 10), Unit.DOZEN, 1.0);
        FridgeItem fishSauce = new FridgeItem(3, 3, LocalDate.of(2027, 10, 11), Unit.ML, 50.0);
        availableFood.add(wine);
        availableFood.add(egg);
        availableFood.add(fishSauce);

        List<RecipeIngredient> friedEggIngredient = new ArrayList<>();
        RecipeIngredient myEgg = new RecipeIngredient(2, 1.0, Unit.DOZEN);
        RecipeIngredient myFishSauce = new RecipeIngredient(3, 80.0, Unit.ML);
        friedEggIngredient.add(myEgg);
        friedEggIngredient.add(myFishSauce);


        List<RecipeIngredient> wineBottleIngredient = new ArrayList<>();
        RecipeIngredient myWine = new RecipeIngredient(1, 15.0, Unit.ML);
        wineBottleIngredient.add(myWine);

        Recipe wineBottle = new Recipe("wine bottle", 4, wineBottleIngredient);
        Recipe friedEgg = new Recipe("fried egg", 10, friedEggIngredient);

        recipes.add(wineBottle);
        recipes.add(friedEgg);

        suggestor = new RecipeSuggestor(recipes, availableFood, testTime);

        RecipeIngredient missingSauce = new RecipeIngredient(3, 30.0, Unit.ML);
        List<RecipeIngredient> noMissing = new ArrayList<>();

        assertEquals(noMissing, suggestor.rankingRecipes().getFirst().missingIngredients());
        assertEquals(2, suggestor.rankingRecipes().size());
        assertEquals(wineBottle, suggestor.rankingRecipes().getFirst().recipe());
        assertEquals(missingSauce.getFoodId(), suggestor.rankingRecipes().getLast().missingIngredients().getFirst().getFoodId());
        assertEquals(missingSauce.getQuantity(), suggestor.rankingRecipes().getLast().missingIngredients().getFirst().getQuantity());
        assertEquals(missingSauce.getUnit(), suggestor.rankingRecipes().getLast().missingIngredients().getFirst().getUnit());
    }

    @Test
    public void oneFoodAndEnoughIngredient() {
        FridgeItem egg = new FridgeItem(1, 1, LocalDate.of(2027, 12, 5), Unit.UNIT, 6.0);
        FridgeItem fishSauce = new FridgeItem(2, 2, LocalDate.of(2028, 5, 14), Unit.ML, 50.0);

        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(egg);
        fridge.add(fishSauce);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> eggIngredients = new ArrayList<>();
        RecipeIngredient mySauce = new RecipeIngredient(2, 25.0, Unit.ML);
        RecipeIngredient myEgg = new RecipeIngredient(1, 3.0, Unit.UNIT);
        eggIngredients.add(mySauce);
        eggIngredients.add(myEgg);

        Recipe friedEgg = new Recipe("fried egg", 6, eggIngredients);
        recipes.add(friedEgg);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(0, suggestor.evaluateAll().getFirst().missingIngredients().size());
    }

    @Test
    public void oneFoodAndNotEnoughIngredient() {
        FridgeItem egg = new FridgeItem(1, 1, LocalDate.of(2027, 12, 5), Unit.UNIT, 6.0);
        FridgeItem fishSauce = new FridgeItem(2, 2, LocalDate.of(2028, 5, 14), Unit.ML, 50.0);

        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(egg);
        fridge.add(fishSauce);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> eggIngredients = new ArrayList<>();
        RecipeIngredient mySauce = new RecipeIngredient(2, 60.0, Unit.ML);
        RecipeIngredient myEgg = new RecipeIngredient(1, 7.0, Unit.UNIT);
        eggIngredients.add(mySauce);
        eggIngredients.add(myEgg);

        Recipe friedEgg = new Recipe("fried egg", 6, eggIngredients);
        recipes.add(friedEgg);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        List<RecipeIngredient> missingIngredients = suggestor.evaluateAll().getFirst().missingIngredients();
        assertEquals(2, missingIngredients.size());
        assertEquals(10.0, missingIngredients.getFirst().getQuantity());
        assertEquals(1.0, missingIngredients.getLast().getQuantity());
        assertEquals(2, missingIngredients.getFirst().getFoodId());
        assertEquals(1, missingIngredients.getLast().getFoodId());
    }

    @Test
    public void oneFoodAndWrongUnit() {
        FridgeItem wine = new FridgeItem(1, 1, LocalDate.of(2030, 2, 4), Unit.ML, 500.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(wine);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> wineIngredient = new ArrayList<>();
        RecipeIngredient myWine = new RecipeIngredient(1, 0.5, Unit.L);
        wineIngredient.add(myWine);
        Recipe wineBottle = new Recipe("wine bottle", 3, wineIngredient);
        recipes.add(wineBottle);

        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);

        assertEquals(1, suggestor.evaluateAll().size());
        assertEquals(0.5, suggestor.evaluateAll().getFirst().missingIngredients().getFirst().getQuantity());
        assertEquals(Unit.L, suggestor.evaluateAll().getFirst().missingIngredients().getFirst().getUnit());
    }

    @Test
    public void enoughAndTakeByExpiryDate() {
        FridgeItem water = new FridgeItem(1, 1, LocalDate.of(2027, 5,2), Unit.ML, 50.0);
        FridgeItem wine = new FridgeItem(2,2, LocalDate.of(2030, 2,2), Unit.ML, 50.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(water);
        fridge.add(wine);

        List<RecipeIngredient> waterIngredient = new ArrayList<>();
        RecipeIngredient myWater = new RecipeIngredient(1, 20.0, Unit.ML);
        waterIngredient.add(myWater);
        Recipe waterBottle = new Recipe("water bottle", 5, waterIngredient);
        List<RecipeIngredient> wineIngredient = new ArrayList<>();
        RecipeIngredient myWine = new RecipeIngredient(2, 20.0, Unit.ML);
        wineIngredient.add(myWine);
        Recipe wineBottle = new Recipe("wine bottle", 9, wineIngredient);
        List<Recipe> recipes = new ArrayList<>();
        recipes.add(waterBottle);
        recipes.add(wineBottle);

        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(2, suggestor.evaluateAll().size());
        assertEquals(waterBottle.getRecipeId(), suggestor.evaluateAll().getFirst().recipe().getRecipeId());
        assertEquals(waterBottle.getRecipeName(), suggestor.evaluateAll().getFirst().recipe().getRecipeName());
        assertEquals(waterBottle.getIngredients(), suggestor.evaluateAll().getFirst().recipe().getIngredients());
    }

    @Test
    public void noMissingIngredients() {
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 30), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2028,3,3), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,25), Unit.UNIT, 6.0);
        FridgeItem sugar = new FridgeItem(4, 4, LocalDate.of(2027, 5,5), Unit.G, 500.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);
        fridge.add(sugar);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        RecipeIngredient myFlour = new RecipeIngredient(2, 100.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 5.0, Unit.UNIT);
        RecipeIngredient mySugar = new RecipeIngredient(4, 350.0, Unit.G);
        cakeIngredient.add(myEgg);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(mySugar);
        cakeIngredient.add(myMilk);
        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(0, suggestor.almostAvailableToCook().size());
    }

    @Test
    public void missExactlyOneThirdIngredients() {
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 30), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2028,3,3), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,25), Unit.UNIT, 6.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        // Missing flour
        RecipeIngredient myFlour = new RecipeIngredient(2, 200.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 5.0, Unit.UNIT);
        cakeIngredient.add(myEgg);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(myMilk);
        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(1, suggestor.almostAvailableToCook().size());
        assertEquals(cake.getRecipeName(), suggestor.almostAvailableToCook().getFirst().recipe().getRecipeName());
        assertEquals(cake.getRecipeId(), suggestor.almostAvailableToCook().getFirst().recipe().getRecipeId());
    }

    @Test
    public void missLessThanOneThird() {
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 30), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2028,3,3), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,25), Unit.UNIT, 6.0);
        FridgeItem sugar = new FridgeItem(4, 4, LocalDate.of(2027, 5,5), Unit.G, 500.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);
        fridge.add(sugar);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        // Missing flour
        RecipeIngredient myFlour = new RecipeIngredient(2, 200.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 5.0, Unit.UNIT);
        RecipeIngredient mySugar = new RecipeIngredient(4, 350.0, Unit.G);
        cakeIngredient.add(myEgg);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(mySugar);
        cakeIngredient.add(myMilk);
        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(1, suggestor.almostAvailableToCook().size());
        assertEquals(cake.getRecipeName(), suggestor.almostAvailableToCook().getFirst().recipe().getRecipeName());
        assertEquals(cake.getRecipeId(), suggestor.almostAvailableToCook().getFirst().recipe().getRecipeId());
    }

    @Test
    public void missMoreThanOneThird() {
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 30), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2028,3,3), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,25), Unit.UNIT, 6.0);
        FridgeItem sugar = new FridgeItem(4, 4, LocalDate.of(2027, 5,5), Unit.G, 500.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);
        fridge.add(sugar);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        // Missing flour
        RecipeIngredient myFlour = new RecipeIngredient(2, 200.0, Unit.G);
        // Missing eggs
        RecipeIngredient myEgg = new RecipeIngredient(3, 10.0, Unit.UNIT);
        RecipeIngredient mySugar = new RecipeIngredient(4, 350.0, Unit.G);
        cakeIngredient.add(myEgg);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(mySugar);
        cakeIngredient.add(myMilk);
        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(0, suggestor.almostAvailableToCook().size());
    }

    @Test
    public void basicScoreTestForEnoughIngredient() {
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 30), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2028,3,3), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,25), Unit.UNIT, 6.0);
        FridgeItem sugar = new FridgeItem(4, 4, LocalDate.of(2027, 5,5), Unit.G, 500.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);
        fridge.add(sugar);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        RecipeIngredient myFlour = new RecipeIngredient(2, 100.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 5.0, Unit.UNIT);
        RecipeIngredient mySugar = new RecipeIngredient(4, 350.0, Unit.G);
        cakeIngredient.add(myEgg);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(mySugar);
        cakeIngredient.add(myMilk);
        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(8.0, suggestor.evaluateAll().getFirst().score());
    }

    @Test
    public void basicScoreTestForMissingAtLeastOneIngredient() {
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 30), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2028,3,3), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,25), Unit.UNIT, 6.0);
        FridgeItem sugar = new FridgeItem(4, 4, LocalDate.of(2027, 5,5), Unit.G, 500.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);
        fridge.add(sugar);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        // Missing flour
        RecipeIngredient myFlour = new RecipeIngredient(2, 200.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 5.0, Unit.UNIT);
        RecipeIngredient mySugar = new RecipeIngredient(4, 350.0, Unit.G);
        cakeIngredient.add(myEgg);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(mySugar);
        cakeIngredient.add(myMilk);
        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(6.0, suggestor.evaluateAll().getFirst().score());
    }

    @Test
    public void noExpiryViolated() {
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 30), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2028,3,3), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,25), Unit.UNIT, 6.0);
        FridgeItem sugar = new FridgeItem(4, 4, LocalDate.of(2027, 5,5), Unit.G, 500.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);
        fridge.add(sugar);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        RecipeIngredient myFlour = new RecipeIngredient(2, 100.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 5.0, Unit.UNIT);
        RecipeIngredient mySugar = new RecipeIngredient(4, 350.0, Unit.G);
        cakeIngredient.add(myEgg);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(mySugar);
        cakeIngredient.add(myMilk);
        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(8.0, suggestor.evaluateAll().getFirst().score());
    }

    @Test
    public void oneExpiryViolated() {
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2024, 12, 30), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2028,3,3), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,25), Unit.UNIT, 6.0);
        FridgeItem sugar = new FridgeItem(4, 4, LocalDate.of(2027, 5,5), Unit.G, 500.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);
        fridge.add(sugar);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        RecipeIngredient myFlour = new RecipeIngredient(2, 100.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 5.0, Unit.UNIT);
        RecipeIngredient mySugar = new RecipeIngredient(4, 350.0, Unit.G);
        cakeIngredient.add(myEgg);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(mySugar);
        cakeIngredient.add(myMilk);
        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(6.0, suggestor.evaluateAll().getFirst().score());
    }

    @Test
    public void sameTypeOfIngredientButExpire() {
        FridgeItem egg1 = new FridgeItem(1, 1, LocalDate.of(2024, 12, 30), Unit.UNIT, 6.0);
        FridgeItem egg2 = new FridgeItem(2, 1, LocalDate.of(2028,3,3), Unit.UNIT, 6.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(egg1);
        fridge.add(egg2);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> eggIngredient = new ArrayList<>();
        RecipeIngredient myEgg1 = new RecipeIngredient(1, 8.0, Unit.UNIT);
        eggIngredient.add(myEgg1);
        Recipe friedEgg = new Recipe("fried egg", 4, eggIngredient);
        recipes.add(friedEgg);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(0, suggestor.almostAvailableToCook().size());
        assertEquals(2.0, suggestor.evaluateAll().getFirst().missingIngredients().getFirst().getQuantity());
    }

    @Test
    public void allAlmostExpire() {
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 7), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2026,12,6), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,6), Unit.UNIT, 6.0);
        FridgeItem sugar = new FridgeItem(4, 4, LocalDate.of(2026, 12,5), Unit.G, 500.0);
        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);
        fridge.add(sugar);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        RecipeIngredient myFlour = new RecipeIngredient(2, 100.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 5.0, Unit.UNIT);
        RecipeIngredient mySugar = new RecipeIngredient(4, 350.0, Unit.G);
        cakeIngredient.add(myEgg);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(mySugar);
        cakeIngredient.add(myMilk);
        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(0, suggestor.evaluateAll().getFirst().missingIngredients().size());
        assertEquals(9.35, suggestor.evaluateAll().getFirst().score());
    }

    @Test
    public void expiredItemBeforeNonExpired() {
        List<FridgeItem> fridge = new ArrayList<>();
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2025, 12, 7), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2026,12,6),  Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,6), Unit.UNIT, 6.0);
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        RecipeIngredient myFlour = new RecipeIngredient(2, 100.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 5.0, Unit.UNIT);
        cakeIngredient.add(myMilk);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(myEgg);

        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(1, suggestor.evaluateAll().getFirst().missingIngredients().size());
        assertEquals(6.333333333333333, suggestor.evaluateAll().getFirst().score());
    }

    @Test
    public void almostExpireButWrongUnit() {
        List<FridgeItem> fridge = new ArrayList<>();
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 7), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2026,12,6), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,6), Unit.UNIT, 6.0);
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        RecipeIngredient myFlour = new RecipeIngredient(2, 100.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 1.0, Unit.DOZEN);
        cakeIngredient.add(myMilk);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(myEgg);

        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(1, suggestor.evaluateAll().getFirst().missingIngredients().size());
        assertEquals(6.111111111111111, suggestor.evaluateAll().getFirst().score());
    }

    @Test
    public void nonIntegerRatioTestOne() {
        List<FridgeItem> fridge = new ArrayList<>();
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 16), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2025,12,6), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,6), Unit.UNIT, 6.0);
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 250.0, Unit.ML);
        // missing flour due to expiry date
        RecipeIngredient myFlour = new RecipeIngredient(2, 100.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 3.0, Unit.UNIT);
        cakeIngredient.add(myMilk);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(myEgg);

        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(1, suggestor.evaluateAll().getFirst().missingIngredients().size());
        assertEquals(5.666666666666666, suggestor.evaluateAll().getFirst().score());
    }

    @Test
    public void nonIntegerRatioTestTwo() {
        FridgeItem milk = new FridgeItem(1, 1, LocalDate.of(2026, 12, 6), Unit.ML, 500.0);
        FridgeItem flour = new FridgeItem(2, 2, LocalDate.of(2027,12,6), Unit.G, 150.0);
        FridgeItem egg = new FridgeItem(3,3,LocalDate.of(2026,12,6), Unit.UNIT, 6.0);
        FridgeItem sugar = new FridgeItem(4,4,LocalDate.of(2026,12,6), Unit.G, 350.0);

        List<FridgeItem> fridge = new ArrayList<>();
        fridge.add(milk);
        fridge.add(flour);
        fridge.add(egg);
        fridge.add(sugar);

        List<Recipe> recipes = new ArrayList<>();
        List<RecipeIngredient> cakeIngredient = new ArrayList<>();
        RecipeIngredient myMilk = new RecipeIngredient(1, 500.0, Unit.ML);
        RecipeIngredient myFlour = new RecipeIngredient(2, 100.0, Unit.G);
        RecipeIngredient myEgg = new RecipeIngredient(3, 3.0, Unit.UNIT);
        RecipeIngredient mySugar = new RecipeIngredient(4, 350.0, Unit.G);
        cakeIngredient.add(myEgg);
        cakeIngredient.add(myFlour);
        cakeIngredient.add(mySugar);
        cakeIngredient.add(myMilk);
        Recipe cake = new Recipe("cake", 10, cakeIngredient);
        recipes.add(cake);
        RecipeSuggestor suggestor = new RecipeSuggestor(recipes, fridge, testTime);
        assertEquals(9.25, suggestor.evaluateAll().getFirst().score());
    }
}
