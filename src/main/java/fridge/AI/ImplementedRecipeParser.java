package fridge.AI;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fridge.Unit;

import java.util.ArrayList;
import java.util.List;

public class ImplementedRecipeParser implements RecipeParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public ParsedRecipe parsingDoc(String json) throws RecipeParserException {
        return fromJson(json);
    }

    public static ParsedRecipe fromJson(String json) throws RecipeParserException {
        if (json == null || json.isBlank()) {
            throw new RecipeParserException("JSON input is empty");
        }

        try {
            JsonNode root = MAPPER.readTree(json);
            if (!root.isObject()) {
                throw new RecipeParserException("Root JSON must be an object");
            }

            String name = root.path("name").asText("").trim();
            if (name.isEmpty()) {
                throw new RecipeParserException("Missing recipe name");
            }

            JsonNode ingredientsNode = root.path("ingredients");
            if (!ingredientsNode.isArray()) {
                throw new RecipeParserException("Missing or invalid 'ingredients' array");
            }

            List<ParsedIngredient> ingredientList = new ArrayList<>();
            for (JsonNode item : ingredientsNode) {
                String ingName = item.path("name").asText("").trim();
                if (ingName.isEmpty()) {
                    throw new RecipeParserException("Empty ingredient name.");
                }

                Double qty = null;
                if (item.path("quantity").isNumber()) {
                    double val = item.path("quantity").asDouble();
                    if (Double.isFinite(val) && val > 0) {
                        qty = val;
                    }
                }

                String unitText = item.path("unit").asText("").trim().toUpperCase();
                Unit unit = switch (unitText) {
                    case "ML" -> Unit.ML;
                    case "L" -> Unit.L;
                    case "KG" -> Unit.KG;
                    case "G" -> Unit.G;
                    case "UNIT" -> Unit.UNIT;
                    case "DOZEN" -> Unit.DOZEN;
                    default -> null;
                };

                ingredientList.add(new ParsedIngredient(ingName, qty, unit));
            }

            return new ParsedRecipe(name, ingredientList);
        } catch (JsonProcessingException e) {
            throw new RecipeParserException("Invalid JSON format: " + e.getMessage());
        }
    }
}