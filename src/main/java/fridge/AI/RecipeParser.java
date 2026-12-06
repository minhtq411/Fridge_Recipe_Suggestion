package fridge.AI;

import com.fasterxml.jackson.core.JsonProcessingException;
import fridge.Recipe;

import java.io.File;

public interface RecipeParser {
    ParsedRecipe parse(String recipeText);
}
