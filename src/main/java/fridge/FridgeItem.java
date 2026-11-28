package fridge;

import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;

public class FridgeItem {
    private Integer item_id;
    private Integer food_id;
    private LocalDate expiry_date;
    private String unit;
    private Double quantity;

    public FridgeItem(Integer item_id, Integer food_id, LocalDate expiry_date, String unit, Double quantity) {
        this.item_id = item_id;
        this.food_id = food_id;
        this.expiry_date = expiry_date;
        this.unit = unit;
        this.quantity = quantity;
    }

    public Integer showItemId() {
        return item_id;
    }

    public Integer showFoodId() {
        return food_id;
    }

    public LocalDate showExpiry() {
        return expiry_date;
    }

    public String showUnit() {
        return unit;
    }

    public Double showQuantity() {
        return quantity;
    }
}
