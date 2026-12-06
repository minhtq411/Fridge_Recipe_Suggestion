package fridge.AI;

import fridge.Unit;

public record ParsedIngredient(String ingredientName, Double quantity, Unit unit) {
}
