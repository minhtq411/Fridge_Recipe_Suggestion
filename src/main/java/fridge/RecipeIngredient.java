package fridge;

public class RecipeIngredient {
    private Integer id;
    private Double quantity;
    private String unit;

    public RecipeIngredient(Integer id, Double quantity, String unit) {
        this.id = id;
        this.quantity = quantity;
        this.unit = unit;
    }

    public Integer getFoodId() {
        return id;
    }

    public Double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }
}
