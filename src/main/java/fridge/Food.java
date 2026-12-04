package fridge;

public class Food {
    private final Integer id;
    private final String name;

    public Food(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public Integer getFoodId() {
        return id;
    }

    public String getFoodName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
