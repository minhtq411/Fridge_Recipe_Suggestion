package fridge;

public class RecipeIngredient {
    private Integer foodId;
    private Double quantity;
    private String unit;

    public RecipeIngredient(Integer foodId, Double quantity, String unit) {
        this.foodId = foodId;
        this.quantity = quantity;
        this.unit = unit;
    }

    public Integer getFoodId() {
        return foodId;
    }

    public Double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }
}
