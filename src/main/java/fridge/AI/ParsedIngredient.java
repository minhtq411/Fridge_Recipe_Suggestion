package fridge.AI;

import fridge.Unit;

public record ParsedIngredient(String ingredientName, double quantity, Unit unit) {
}
