package fridge;

public class RecipeIngredient {
    private Integer foodId;
    private Double quantity;
    private Unit unit;

    public RecipeIngredient(Integer foodId, Double quantity, Unit unit) {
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

    public Unit getUnit() {
        return unit;
    }
}
