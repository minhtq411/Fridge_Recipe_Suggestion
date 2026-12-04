package fridge;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class RecipeRepository {
    private String url;
    private String username;
    private String password;

    public RecipeRepository(String url, String password, String username) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    // Delete recipe (both tables)
    public void deleteItem(Integer recipeId) throws SQLException, IllegalArgumentException {
        if(recipeId == null) {
            throw new IllegalArgumentException();
        }

        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            connection.setAutoCommit(false);
            // Delete item from recipe_ingredient first
            try {
                String statementOne = "DELETE FROM Recipe_ingredient WHERE recipe_id = ?";
                try(PreparedStatement ps = connection.prepareStatement(statementOne)) {
                    ps.setInt(1, recipeId);
                    ps.executeUpdate();
                }

                // Then delete item from recipe
                String statementTwo = "DELETE FROM Recipe WHERE recipe_id = ?";
                try(PreparedStatement pss = connection.prepareStatement(statementTwo)) {
                    pss.setInt(1, recipeId);
                    pss.executeUpdate();
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Add recipe to the table
    public void addItem(Recipe recipe) throws SQLException {
        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            connection.setAutoCommit(false);
            int id;
            // Add recipe first
            try {
                String statement = "INSERT INTO Recipe(name) VALUES (?)";
                try(PreparedStatement ps = connection.prepareStatement(statement, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, recipe.getRecipeName());
                    ps.executeUpdate();
                    // Keep the current generated recipe id
                    try(ResultSet ids = ps.getGeneratedKeys()) {
                        if(ids.next()) {
                            id = ids.getInt("recipe_id");
                        } else {
                            throw new SQLException();
                        }
                    }
                }

                // Then add each of its ingredient into the relation
                String otherStatement = "INSERT INTO Recipe_ingredient(recipe_id, ingredient_id, quantity, unit) VALUES (?, ?, ?, ?)";
                try(PreparedStatement pss = connection.prepareStatement(otherStatement)) {
                    List<RecipeIngredient> lst = recipe.getIngredients();
                    for(RecipeIngredient ingredient : lst) {
                        pss.setInt(1, id);
                        pss.setInt(2, ingredient.getFoodId());
                        pss.setDouble(3, ingredient.getQuantity());
                        pss.setString(4, ingredient.getUnit().name());
                        pss.executeUpdate();
                    }
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public List<Recipe> showItem() throws SQLException {
        LinkedHashMap<Integer, Recipe> recipes = new LinkedHashMap<>();
        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            try(Statement statement = connection.createStatement()) {
                try(ResultSet set = statement.executeQuery("""
                    SELECT r.recipe_id, r.name, ri.ingredient_id, ri.quantity, ri.unit
                    FROM Recipe r
                    LEFT JOIN Recipe_Ingredient ri ON r.recipe_id = ri.recipe_id
                    ORDER BY r.recipe_id""")) {
                    while(set.next()) {
                        Integer recipeId = set.getInt("recipe_id");
                        if(recipes.containsKey(recipeId)) {
                            if(set.getObject("ingredient_id", Integer.class) != null) {
                                Recipe recipe = recipes.get(recipeId);
                                Integer ingredientId = set.getInt("ingredient_id");
                                Double ingredientQuantity = set.getDouble("quantity");
                                String ingredientUnit = set.getString("unit");
                                Unit unit = (ingredientUnit != null)
                                        ? switch (ingredientUnit.toLowerCase().trim()) {
                                    case "ml" -> Unit.ML;
                                    case "l" -> Unit.L;
                                    case "kg" -> Unit.KG;
                                    case "g" -> Unit.G;
                                    case "mg" -> Unit.MG;
                                    case "unit" -> Unit.UNIT;
                                    default -> Unit.DOZEN;
                                }
                                        : null;
                                RecipeIngredient ingredient = new RecipeIngredient(ingredientId, ingredientQuantity, unit);
                                recipe.addIngredient(ingredient);
                                recipes.put(recipeId, recipe);
                            }
                        } else {
                            String recipeName = set.getString("name");
                            List<RecipeIngredient> ingredients = new ArrayList<>();
                            Integer ingredientId = set.getInt("ingredient_id");
                            String ingredientUnit = set.getString("unit");
                            Unit unit = (ingredientUnit != null)
                                    ? switch (ingredientUnit.toLowerCase().trim()) {
                                case "ml" -> Unit.ML;
                                case "l" -> Unit.L;
                                case "kg" -> Unit.KG;
                                case "g" -> Unit.G;
                                case "mg" -> Unit.MG;
                                case "unit" -> Unit.UNIT;
                                default -> Unit.DOZEN;
                            }
                                    : null;
                            Double ingredientQuantity = set.getDouble("quantity");
                            RecipeIngredient ingredient = new RecipeIngredient(ingredientId, ingredientQuantity, unit);
                            if(set.getObject("ingredient_id", Integer.class) != null) {
                                ingredients.add(ingredient);
                            }
                            Recipe myRecipe = new Recipe(recipeName, recipeId, ingredients);
                            recipes.put(recipeId, myRecipe);
                        }
                    }
                }
            }
        }
        return new ArrayList<>(recipes.values());
    }
}
