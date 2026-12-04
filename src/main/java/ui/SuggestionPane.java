package ui;

import fridge.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuggestionPane extends BorderPane {
    private static final String VIEW_RANKED = "All recipes (ranked)";
    private static final String VIEW_COOK_NOW = "Can cook now";
    private static final String VIEW_ALMOST = "Almost there";

    private final FridgeItemRepository fridgeRepo;
    private final FoodRepository foodRepo;
    private final RecipeRepository recipeRepo;

    private final TableView<RecipeDetail> table = new TableView<>();
    private final ComboBox<String> viewBox = new ComboBox<>();
    private final Map<Integer, String> foodNames = new HashMap<>();

    public SuggestionPane(FridgeItemRepository fridgeRepo, FoodRepository foodRepo, RecipeRepository recipeRepo) {
        this.fridgeRepo = fridgeRepo;
        this.foodRepo = foodRepo;
        this.recipeRepo = recipeRepo;

        TableColumn<RecipeDetail, String> recipeCol = new TableColumn<>("Recipe");
        recipeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().recipe().getRecipeName()));

        TableColumn<RecipeDetail, String> scoreCol = new TableColumn<>("Score");
        scoreCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f", c.getValue().score())));

        TableColumn<RecipeDetail, String> missingCol = new TableColumn<>("Missing");
        missingCol.setCellValueFactory(c -> new SimpleStringProperty(describeMissing(c.getValue())));
        missingCol.setPrefWidth(350);

        table.getColumns().addAll(recipeCol, scoreCol, missingCol);
        table.setPlaceholder(new Label("No recipes to show"));

        viewBox.getItems().setAll(VIEW_RANKED, VIEW_COOK_NOW, VIEW_ALMOST);
        viewBox.setValue(VIEW_RANKED);
        viewBox.setOnAction(e -> refresh());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refresh());

        HBox top = new HBox(8, viewBox, refreshButton);
        top.setPadding(new Insets(8));
        setTop(top);
        setCenter(table);
    }

    public void refresh() {
        try {
            foodNames.clear();
            for (Food f : foodRepo.showItem()) {
                foodNames.put(f.getFoodId(), f.getFoodName());
            }

            RecipeSuggestor suggestor = new RecipeSuggestor(
                    recipeRepo.showItem(), fridgeRepo.showItems(), LocalDate.now());

            List<RecipeDetail> shown;
            String view = viewBox.getValue();
            if (VIEW_COOK_NOW.equals(view)) {
                shown = suggestor.canCookNow();
            } else if (VIEW_ALMOST.equals(view)) {
                shown = suggestor.almostAvailableToCook();
            } else {
                shown = suggestor.rankingRecipes();
            }
            shown = new ArrayList<>(shown);
            shown.sort((a, b) -> Double.compare(b.score(), a.score()));
            table.getItems().setAll(shown);
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.toString()).showAndWait();
        }
    }

    private String describeMissing(RecipeDetail detail) {
        if (detail.missingIngredients().isEmpty()) {
            return "Nothing - ready to cook";
        }
        StringBuilder sb = new StringBuilder();
        for (RecipeIngredient ing : detail.missingIngredients()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(foodNames.getOrDefault(ing.getFoodId(), "?"))
                    .append(" ").append(ing.getQuantity())
                    .append(" ").append(ing.getUnit());
        }
        return sb.toString();
    }
}