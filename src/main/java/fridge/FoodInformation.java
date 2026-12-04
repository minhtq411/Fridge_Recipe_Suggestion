package fridge;

import java.time.LocalDate;

// Store information joined between food and fridge item
public record FoodInformation(int itemId, int foodId, String foodName, LocalDate expiryDate, double amount, Unit unit) {
}
