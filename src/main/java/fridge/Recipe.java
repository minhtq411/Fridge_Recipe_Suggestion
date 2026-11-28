package fridge;

public class Recipe {
    private final String name;
    private final int id;

    public Recipe(String name, Integer id) {
        this.name = name;
        this.id = id;
    }

    public String getRecipeName() {
        return name;
    }

    public int getRecipeId() {
        return id;
    }
}
