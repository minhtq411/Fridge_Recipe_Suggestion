package ui;

import fridge.*;
import fridge.AI.GeminiRecipeParser;
import fridge.AI.ParsedIngredient;
import fridge.AI.ParsedRecipe;
import fridge.AI.RecipeParser;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.concurrent.Task;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FridgeApplication extends Application {
    private static final double EPSILON = 0.00001;
    private FridgeItemRepository fridgeRepo;
    private FoodRepository foodRepo;
    private RecipeRepository recipeRepo;
    private TableView<FoodInformation> table;
    private final ComboBox<String> foodBox = new ComboBox<>();
    private final ObservableList<SavedRecipe> savedRecipes = FXCollections.observableArrayList();
    private String startupError;
    private RecipeParser aiParser;

    private record RecipeIngredientInput(double quantity, Unit unit, String name) {
        @Override
        public String toString() {
            return quantity + " " + unit + " " + name;
        }
    }

    private record SavedRecipe(Integer recipeId, String title, List<RecipeIngredientInput> ingredients) {
        @Override
        public String toString() {
            return title + " (" + ingredients.size() + " ingredients)";
        }
    }

    private void applyParsedRecipe(ParsedRecipe parsed, TextField recipeName,
                                   ObservableList<RecipeIngredientInput> ingredients) {
        List<RecipeIngredientInput> filled = new ArrayList<>();
        List<String> needManualInput = new ArrayList<>();
        for (ParsedIngredient ing : parsed.recipeIngredientList()) {
            if (ing.quantity() == null || ing.unit() == null) {
                needManualInput.add(ing.ingredientName());
            } else {
                filled.add(new RecipeIngredientInput(ing.quantity(), ing.unit(), ing.ingredientName()));
            }
        }
        recipeName.setText(parsed.recipeName());
        ingredients.setAll(filled);
        if (!needManualInput.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    "These need an amount or unit, please add them by hand: "
                            + String.join(", ", needManualInput)).showAndWait();
        }
    }

    @Override
    public void start(Stage stage) {

        table = new TableView<>();

        TableColumn<FoodInformation, String> nameCol = new TableColumn<>("Food");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().foodName()));

        TableColumn<FoodInformation, String> amountCol = new TableColumn<>("Quantity");
        amountCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().amount())));

        TableColumn<FoodInformation, String> unitCol = new TableColumn<>("Unit");
        unitCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().unit().toString()));

        TableColumn<FoodInformation, String> expiryCol = new TableColumn<>("Expiry date");
        expiryCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().expiryDate().toString()));

        table.getColumns().addAll(nameCol, amountCol, unitCol, expiryCol);

        // create database
        boolean loaded = loadData();

        TextField quantityField = new TextField();
        quantityField.setPromptText("Quantity");
        ComboBox<Unit> unitBox = new ComboBox<>();
        unitBox.getItems().setAll(Unit.values());
        DatePicker expiryPicker = new DatePicker();
        Button addButton = new Button("Add");

        foodBox.setEditable(true);
        foodBox.setPromptText("Food");
        unitBox.setPromptText("Unit");
        quantityField.setPromptText("Quantity");
        expiryPicker.setPromptText("Expiry date");

        HBox form = new HBox(8, foodBox, quantityField, unitBox, expiryPicker, addButton);
        form.setPadding(new Insets(8));

        BorderPane root = new BorderPane(table);
        root.setBottom(form);

        stage.setTitle("Fridge Management Application");
        SuggestionPane suggestionPane = new SuggestionPane(fridgeRepo, foodRepo, recipeRepo);

        Tab fridgeTab = new Tab("Fridge", root);
        Tab suggestionTab = new Tab("Suggestions", suggestionPane);
        suggestionTab.setOnSelectionChanged(e -> {
            if (suggestionTab.isSelected()) {
                suggestionPane.refresh();
            }
        });

        TabPane tabs = new TabPane(fridgeTab, suggestionTab);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);


        BorderPane window = new BorderPane(tabs);
        if (!loaded) {
            tabs.setDisable(true);

            Label errorLabel = new Label("Cannot connect to the database:\n" + startupError);
            errorLabel.setWrapText(true);
            errorLabel.setMaxWidth(Double.MAX_VALUE);   // để label giãn hết chiều ngang
            errorLabel.setPadding(new Insets(8));
            errorLabel.setStyle("-fx-background-color: #fdecea; -fx-text-fill: #b71c1c;");
            window.setTop(errorLabel);
        }

        stage.setScene(new Scene(window, 760, 620));
        stage.show();

        // add item to the fridge
        addButton.setOnAction(e -> {
            String name = foodBox.getEditor().getText().trim();
            Unit unit = unitBox.getValue();
            LocalDate expiry = expiryPicker.getValue();
            if (name.isEmpty() || unit == null || expiry == null) {
                showError("Please fill in every field");
                return;
            }
            try {
                double quantity = Double.parseDouble(quantityField.getText().trim());
                if (!Double.isFinite(quantity) || quantity <= 0) {
                    showError("Quantity must be a positive number");
                    return;
                }
                Food food = findFood(name);
                if (food == null) {
                    foodRepo.addItem(new Food(null, name));
                    food = findFood(name);
                }
                assert food != null;
                fridgeRepo.addItem(new FridgeItem(null, food.getFoodId(), expiry, unit, quantity));
                refreshTable();
                refreshFoods();
                foodBox.setValue(null);
                foodBox.getEditor().clear();
                quantityField.clear();
            } catch (NumberFormatException ex) {
                showError("Quantity must be a number");
            } catch (Exception ex) {
                showError(ex.toString());
            }
        });

        // Add food
        TextField foodNameField = new TextField();
        foodNameField.setPromptText("New food name");
        Button addFoodButton = new Button("Add food");
        addFoodButton.setOnAction(e -> {
            String name = foodNameField.getText().trim();
            if (name.isEmpty()) {
                showError("Food name can't be empty");
                return;
            }
            try {
                if (findFood(name) != null) {
                    showError("This food already exists");
                    return;
                }
                foodRepo.addItem(new Food(null, name));
                foodNameField.clear();
                refreshFoods();
            } catch (Exception ex) {
                showError(ex.toString());
            }
        });

        HBox foodForm = new HBox(8, foodNameField, addFoodButton);
        foodForm.setPadding(new Insets(8));

        // add / delete
        ToggleGroup modeGroup = new ToggleGroup();
        ToggleButton addModeBtn = new ToggleButton("Add");
        ToggleButton deleteModeBtn = new ToggleButton("Delete");
        addModeBtn.setToggleGroup(modeGroup);
        deleteModeBtn.setToggleGroup(modeGroup);
        addModeBtn.setSelected(true);

        HBox modeBar = new HBox(8, addModeBtn, deleteModeBtn);
        modeBar.setPadding(new Insets(8, 8, 0, 8));

        VBox addPanel = new VBox(foodForm, form);

        // delete picked item on tableview
        Label selectedLabel = new Label("Select a row in the table to delete");
        Button confirmDeleteBtn = new Button("Delete selected");
        confirmDeleteBtn.setOnAction(e -> {
            FoodInformation selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Please select an item to delete");
                return;
            }
            try {
                fridgeRepo.deleteItem(selected.itemId());
                refreshTable();
                selectedLabel.setText("Select a row in the table to delete");
            } catch (Exception ex) {
                showError(ex.toString());
            }
        });

        // Update description label when client pick another row on the table
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedLabel.setText("Selected: " + newVal.foodName() + " (" + newVal.amount() + " " + newVal.unit() + ")");
            } else {
                selectedLabel.setText("Select a row in the table to delete");
            }
        });

        // Remove partial part of each food
        TextField removeAmountField = new TextField();
        removeAmountField.setPromptText("Amount to remove");
        Button removeAmountBtn = new Button("Remove amount");
        removeAmountBtn.setOnAction(e -> {
            FoodInformation selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Please select an item first");
                return;
            }
            try {
                double removed = Double.parseDouble(removeAmountField.getText().trim());
                if (!Double.isFinite(removed) || removed <= 0) {
                    showError("Amount must be a positive number");
                    return;
                }
                double remaining = selected.amount() - removed;
                if (remaining < -EPSILON) {
                    showError("Only " + selected.amount() + " " + selected.unit() + " available");
                    return;
                }
                if (remaining <= EPSILON) {
                    fridgeRepo.deleteItem(selected.itemId());
                } else {
                    fridgeRepo.updateQuantity(selected.itemId(), remaining);
                }
                removeAmountField.clear();
                refreshTable();
            } catch (NumberFormatException ex) {
                showError("Amount must be a number");
            } catch (Exception ex) {
                showError(ex.toString());
            }
        });

        HBox removeAmountRow = new HBox(12, removeAmountField, removeAmountBtn);
        removeAmountRow.setPadding(new Insets(8));

        HBox deleteRow = new HBox(12, selectedLabel, confirmDeleteBtn);
        deleteRow.setPadding(new Insets(8));
        VBox deletePanel = new VBox(deleteRow, removeAmountRow);
        deletePanel.setPadding(new Insets(8));

        StackPane modeContent = new StackPane(addPanel);

        addModeBtn.setOnAction(e -> {
            addModeBtn.setSelected(true);
            modeContent.getChildren().setAll(addPanel);
        });

        deleteModeBtn.setOnAction(e -> {
            deleteModeBtn.setSelected(true);
            modeContent.getChildren().setAll(deletePanel);
        });

        // Add / remove recipes
        ToggleGroup recipeModeGroup = new ToggleGroup();
        ToggleButton addRecipeModeBtn = new ToggleButton("Add Recipe");
        ToggleButton removeRecipeModeBtn = new ToggleButton("Remove Recipe");
        addRecipeModeBtn.setToggleGroup(recipeModeGroup);
        removeRecipeModeBtn.setToggleGroup(recipeModeGroup);
        addRecipeModeBtn.setSelected(true);

        HBox recipeModeBar = new HBox(8, addRecipeModeBtn, removeRecipeModeBtn);
        recipeModeBar.setPadding(new Insets(8, 8, 0, 8));

        TextField recipeName = new TextField();
        recipeName.setPromptText("Recipe name");

        // Input ingredients for recipe
        TextField ingQtyField = new TextField();
        ingQtyField.setPromptText("Quantity");
        ingQtyField.setPrefWidth(80);

        ComboBox<Unit> ingUnitBox = new ComboBox<>();
        ingUnitBox.getItems().setAll(Unit.values());
        ingUnitBox.setPromptText("Unit");

        TextField ingNameField = new TextField();
        ingNameField.setPromptText("Ingredient name");

        Button addIngredientBtn = new Button("Add ingredient");
        HBox ingredientRow = new HBox(8, ingQtyField, ingUnitBox, ingNameField, addIngredientBtn);

        // Create temporary list to contain ingredients before adding recipe
        ObservableList<RecipeIngredientInput> ingredients = FXCollections.observableArrayList();
        ListView<RecipeIngredientInput> ingredientList = new ListView<>(ingredients);
        ingredientList.setPrefHeight(75);

        Button addButtonRecipe = new Button("Add");

        // Add ingredient to recipe list
        addIngredientBtn.setOnAction(e -> {
            String ingName = ingNameField.getText().trim();
            Unit ingUnit = ingUnitBox.getValue();
            if (ingName.isEmpty() || ingUnit == null) {
                showError("Please fill in ingredient quantity, unit, and name");
                return;
            }
            try {
                double qty = Double.parseDouble(ingQtyField.getText().trim());
                if (!Double.isFinite(qty) || qty <= 0) {
                    showError("Ingredient quantity must be a positive number");
                    return;
                }
                for (RecipeIngredientInput existing : ingredients) {
                    if (existing.name().equalsIgnoreCase(ingName)) {
                        showError("This ingredient is already in the recipe");
                        return;
                    }
                }

                ingredients.add(new RecipeIngredientInput(qty, ingUnit, ingName));
                ingQtyField.clear();
                ingUnitBox.setValue(null);
                ingNameField.clear();
            } catch (NumberFormatException ex) {
                showError("Ingredient quantity must be a number");
            }
        });

        ListView<SavedRecipe> recipeListView = new ListView<>(savedRecipes);
        recipeListView.setPrefHeight(75);

        // Double click to pop-up recipe ingredients
        recipeListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                SavedRecipe selected = recipeListView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showRecipeIngredientsPopup(selected);
                }
            }
        });

        // Create new recipe
        addButtonRecipe.setOnAction(e -> {
            String name = recipeName.getText().trim();
            if (name.isEmpty()) {
                showError("Recipe name can't be empty");
                return;
            }
            if (ingredients.isEmpty()) {
                showError("Please add at least one ingredient");
                return;
            }
            try {
                List<RecipeIngredient> list = new ArrayList<>();
                for (RecipeIngredientInput input : ingredients) {
                    Food food = getOrCreateFood(input.name());
                    list.add(new RecipeIngredient(food.getFoodId(), input.quantity(), input.unit()));
                }
                recipeRepo.addItem(new Recipe(name, null, list));
                refreshFoods();
                refreshRecipes();
                recipeName.clear();
                ingredients.clear();
            } catch (Exception ex) {
                showError(ex.toString());
            }
        });

        TextArea pasteArea = new TextArea();
        pasteArea.setPromptText("Paste a recipe here, then press 'Fill from text'");
        pasteArea.setPrefRowCount(3);
        pasteArea.setWrapText(true);

        Button fillButton = new Button("Fill from text");
        Label aiStatus = new Label();
        if (aiParser == null) {
            fillButton.setDisable(true);
            fillButton.setTooltip(new Tooltip("Add ai.apiKey to your config file to enable this"));
        }

        fillButton.setOnAction(e -> {
            String text = pasteArea.getText();
            if (text == null || text.isBlank()) {
                showError("Please paste some recipe text first");
                return;
            }
            fillButton.setDisable(true);
            aiStatus.setText("Asking the AI...");

            Task<ParsedRecipe> task = new Task<>() {
                @Override
                protected ParsedRecipe call() {
                    return aiParser.parse(text);
                }
            };
            task.setOnSucceeded(ev -> {
                fillButton.setDisable(false);
                aiStatus.setText("");
                applyParsedRecipe(task.getValue(), recipeName, ingredients);
            });
            task.setOnFailed(ev -> {
                fillButton.setDisable(false);
                aiStatus.setText("");
                Throwable error = task.getException();
                showError(error.getMessage() != null ? error.getMessage() : error.toString());
            });

            Thread thread = new Thread(task);
            thread.setDaemon(true);
            thread.start();
        });

        HBox aiRow = new HBox(8, fillButton, aiStatus);
        VBox addRecipePanel = new VBox(8, pasteArea, aiRow, recipeName, ingredientRow, ingredientList, addButtonRecipe);
        addRecipePanel.setPadding(new Insets(8));

        // Delete the chosen recipe
        Button removeRecipeBtn = new Button("Remove selected recipe");
        removeRecipeBtn.setOnAction(e -> {
            SavedRecipe selected = recipeListView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Please select a recipe to remove");
                return;
            }
            try {
                recipeRepo.deleteItem(selected.recipeId());
                refreshRecipes();
            } catch (Exception ex) {
                showError(ex.toString());
            }
        });

        // Show pop-up to show ingredient
        Button viewIngredientsBtn = new Button("View ingredients");
        viewIngredientsBtn.setOnAction(e -> {
            SavedRecipe selected = recipeListView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Please select a recipe first");
                return;
            }
            showRecipeIngredientsPopup(selected);
        });

        HBox removeRecipeActions = new HBox(8, removeRecipeBtn, viewIngredientsBtn);
        VBox removeRecipePanel = new VBox(8, recipeListView, removeRecipeActions);
        removeRecipePanel.setPadding(new Insets(8));

        // Delete partial ingredients

        // Use recipe and then make changes to the ingredients


        // change form between add recipe and remove recipe
        StackPane recipeModeContent = new StackPane(addRecipePanel);

        addRecipeModeBtn.setOnAction(e -> {
            addRecipeModeBtn.setSelected(true);
            recipeModeContent.getChildren().setAll(addRecipePanel);
        });

        removeRecipeModeBtn.setOnAction(e -> {
            removeRecipeModeBtn.setSelected(true);
            recipeModeContent.getChildren().setAll(removeRecipePanel);
        });

        ScrollPane recipeScroll = new ScrollPane(recipeModeContent);
        recipeScroll.setFitToWidth(true);

        VBox recipeSection = new VBox(4, recipeModeBar, recipeScroll);

        VBox.setVgrow(recipeScroll, Priority.ALWAYS);
        tabs.getTabs().add(1, new Tab("Recipes", recipeSection));
        root.setBottom(new VBox(8, modeBar, modeContent));
    }

    // Show pop-up alert table for listing ingredients
    private void showRecipeIngredientsPopup(SavedRecipe recipe) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Recipe Ingredients");
        alert.setHeaderText(recipe.title());

        ListView<String> popupList = new ListView<>();
        for (RecipeIngredientInput ing : recipe.ingredients()) {
            popupList.getItems().add("• " + ing.quantity() + " " + ing.unit() + " " + ing.name());
        }
        popupList.setPrefHeight(160);
        popupList.setPrefWidth(300);

        alert.getDialogPane().setContent(popupList);
        alert.showAndWait();
    }

    // Refresh all rows in tableview from database
    private void refreshTable() throws SQLException {
        table.getItems().setAll(fridgeRepo.getFoodInformation());
    }

    // Reload food suggestion list for combobox
    private void refreshFoods() throws SQLException {
        List<String> names = new ArrayList<>();
        for (Food f : foodRepo.showItem()) {
            names.add(f.getFoodName());
        }
        foodBox.getItems().setAll(names);
    }

    // Finding food
    private Food findFood(String name) throws SQLException {
        for (Food f : foodRepo.showItem()) {
            if (f.getFoodName().equalsIgnoreCase(name)) {
                return f;
            }
        }
        return null;
    }

    private Food getOrCreateFood(String name) throws SQLException {
        Food food = findFood(name);
        if (food == null) {
            foodRepo.addItem(new Food(null, name));
            food = findFood(name);
        }
        return food;
    }

    private void refreshRecipes() throws SQLException {
        Map<Integer, String> foodNames = new HashMap<>();
        for (Food f : foodRepo.showItem()) {
            foodNames.put(f.getFoodId(), f.getFoodName());
        }

        List<SavedRecipe> loaded = new ArrayList<>();
        for (Recipe recipe : recipeRepo.showItem()) {
            List<RecipeIngredientInput> inputs = new ArrayList<>();
            for (RecipeIngredient ing : recipe.getIngredients()) {
                String foodName = foodNames.getOrDefault(ing.getFoodId(), "?");
                inputs.add(new RecipeIngredientInput(ing.getQuantity(), ing.getUnit(), foodName));
            }
            loaded.add(new SavedRecipe(recipe.getRecipeId(), recipe.getRecipeName(), inputs));
        }
        savedRecipes.setAll(loaded);
    }

    // Read config and ensure schema exists, create repository and load input data
    private boolean loadData() {
        try {
            Config config = Config.load();

            if (config.aiEnabled()) {
                aiParser = new GeminiRecipeParser(config.aiApiKey(), config.aiModel());
            }

            try (Connection connection = DriverManager.getConnection(config.url(), config.user(), config.password())) {
                Database.createTable(connection);
            }
            foodRepo = new FoodRepository(config.url(), config.password(), config.user());
            fridgeRepo = new FridgeItemRepository(config.url(), config.password(), config.user());
            recipeRepo = new RecipeRepository(config.url(), config.password(), config.user());
            refreshFoods();
            refreshTable();
            refreshRecipes();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            startupError = e.toString();
            return false;
        }
    }

    // helper to show error
    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}