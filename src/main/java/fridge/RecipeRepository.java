package fridge;

public class RecipeRepository {
    private String url;
    private String username;
    private String password;

    public RecipeRepository(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }
}
