import fridge.AI.ImplementedRecipeParser;
import fridge.AI.ParsedRecipe;
import fridge.Unit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RecipeParserTest {

    @Test
    void validJson() {
        String json = """
            {"name": "Omelette",
             "ingredients": [{"name": "egg", "quantity": 3, "unit": "UNIT"}]}
            """;
        ParsedRecipe recipe = ImplementedRecipeParser.fromJson(json);
        assertEquals("Omelette", recipe.recipeName());
        assertEquals(1, recipe.recipeIngredientList().size());
        assertEquals(3.0, recipe.recipeIngredientList().getFirst().quantity());
        assertEquals(Unit.UNIT, recipe.recipeIngredientList().getFirst().unit());
    }
}
