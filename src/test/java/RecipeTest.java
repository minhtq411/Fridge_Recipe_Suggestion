import fridge.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeTest {
    public final String url = "jdbc:postgresql://localhost:5432/fridge_test";
    public final String user = "postgres";
    public final String password = "randompassword";
    public RecipeRepository repo;
    public FoodRepository foodRepo;


    @BeforeEach
    void setUp() throws SQLException {
        repo = new RecipeRepository(url, password, user);
        foodRepo = new FoodRepository(url, password, user);

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            try (Statement st = conn.createStatement()) {
                st.execute("DROP TABLE IF EXISTS Recipe_Ingredient");
                st.execute("DROP TABLE IF EXISTS Recipe");
                st.execute("DROP TABLE IF EXISTS Food");
                st.execute("""
                    CREATE TABLE IF NOT EXISTS Food (
                        id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        name TEXT NOT NULL
                    )""");
                st.execute("""
                    CREATE TABLE IF NOT EXISTS Recipe  (
                        recipe_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        name TEXT NOT NULL
                    )""");
                st.execute("""
                    CREATE TABLE IF NOT EXISTS Recipe_Ingredient  (
                         recipe_id INTEGER,
                         ingredient_id INTEGER,
                         quantity REAL NOT NULL,
                         unit TEXT NOT NULL,
                         FOREIGN KEY (recipe_id) REFERENCES Recipe(recipe_id),
                         PRIMARY KEY (recipe_id, ingredient_id),
                         FOREIGN KEY (ingredient_id) REFERENCES Food(id)
                 )""");
            }
        }
    }

    @AfterEach
    void clear() throws SQLException {
        try(Connection conn = DriverManager.getConnection(url, user, password)) {
            try (Statement st = conn.createStatement()) {
                st.execute("DROP TABLE IF EXISTS Recipe_Ingredient");
                st.execute("DROP TABLE IF EXISTS Recipe");
                st.execute("DROP TABLE IF EXISTS Food");
            }
        }
    }

    @Test
    public void emptyTable() throws SQLException {
        List<Recipe> list = new ArrayList<>();
        assertEquals(list, repo.showItem());
    }

    @Test
    public void twoRecipeDiffIngredients() throws SQLException {
        Food oneA = new Food(null, "milk");
        Food oneB = new Food(null, "egg");
        Food twoA = new Food(null, "wine");
        foodRepo.addItem(oneA);
        foodRepo.addItem(oneB);
        foodRepo.addItem(twoA);
        List<Food> foodList = foodRepo.showItem();
        RecipeIngredient ingredient1a = new RecipeIngredient(foodList.getFirst().getFoodId(), 55.0, Unit.ML);
        RecipeIngredient ingredient1b = new RecipeIngredient(foodList.get(1).getFoodId(), 1.0, Unit.DOZEN);
        RecipeIngredient ingredient2a = new RecipeIngredient(foodList.getLast().getFoodId(), 2.0, Unit.UNIT);
        List<RecipeIngredient> wineGlassList = new ArrayList<>();
        wineGlassList.add(ingredient2a);
        List<RecipeIngredient> milkBottleList = new ArrayList<>();
        milkBottleList.add(ingredient1a);
        milkBottleList.add(ingredient1b);
        Recipe wineGlass = new Recipe("wine glass", null, wineGlassList);
        Recipe milkBottle = new Recipe("milk bottle", null, milkBottleList);
        repo.addItem(wineGlass);
        repo.addItem(milkBottle);
        List<Recipe> lst = repo.showItem();
        assertEquals(2, lst.size());
        assertEquals("wine glass", lst.getFirst().getRecipeName());
        assertEquals("milk bottle", lst.getLast().getRecipeName());
        assertNotNull(lst.getFirst().getRecipeId());
        assertNotNull(lst.getLast().getRecipeId());
        List<RecipeIngredient> wineIngredient = lst.getFirst().getIngredients();
        List<RecipeIngredient> milkIngredient = lst.getLast().getIngredients();
        assertEquals(1, wineIngredient.size());
        assertEquals(2, milkIngredient.size());
        assertEquals(foodList.getLast().getFoodId(), wineIngredient.getFirst().getFoodId());
        assertEquals(foodList.getFirst().getFoodId(), milkIngredient.getFirst().getFoodId());
    }

    @Test
    public void recipeNoIngredients() throws SQLException {
        List<RecipeIngredient> emptyIngredient = new ArrayList<>();
        Recipe waterBottle = new Recipe("water bottle", null, emptyIngredient);
        repo.addItem(waterBottle);
        List<Recipe> recipes = repo.showItem();
        assertEquals(0, recipes.getFirst().getIngredients().size());
    }

    @Test
    public void ingredientInvalidId() throws SQLException {
        Food validFood1 = new Food(null, "banana");
        Food validFood2 = new Food(null, "apple");
        foodRepo.addItem(validFood1);
        foodRepo.addItem(validFood2);
        RecipeIngredient correct = new RecipeIngredient(foodRepo.showItem().getFirst().getFoodId(), 6.0, Unit.UNIT);
        RecipeIngredient fake = new RecipeIngredient(99, 4.0, Unit.UNIT);
        List<RecipeIngredient> ingredients = new ArrayList<>();
        ingredients.add(correct);
        ingredients.add(fake);
        Recipe myRecipe = new Recipe("fruit bowl", null, ingredients);
        assertThrows(SQLException.class, () -> repo.addItem(myRecipe));
        assertEquals(0, repo.showItem().size());
    }
}
