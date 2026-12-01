package fridge;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FoodRepository {
    private final String url;
    private final String password;
    private final String username;

    public FoodRepository(String url, String password, String username) {
        this.username = username;
        this.password = password;
        this.url = url;
    }

    // Add item to the fridge
    public void addItem(Food food) throws SQLException {
        String foodName = food.getFoodName();
        String insert = "INSERT INTO Food(name) VALUES (?)";
        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            try(PreparedStatement ps = connection.prepareStatement(insert)) {
                ps.setString(1, foodName);
                ps.executeUpdate();
            }
        }
    }

    // Delete item from the fridge
    public void deleteItem(Integer foodId) throws SQLException, IllegalArgumentException {
        if(foodId == null) {
            throw new IllegalArgumentException();
        }
        String delete = "DELETE FROM Food WHERE id = ?";
        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            try(PreparedStatement ps = connection.prepareStatement(delete)) {
                ps.setInt(1, foodId);
                ps.executeUpdate();
            }
        }
    }

    // Return all the available items in the fridge
    public List<Food> showItem() throws SQLException {
        List<Food> list = new ArrayList<>();
        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            try(Statement statement = connection.createStatement()) {
                try(ResultSet set = statement.executeQuery("""
                    SELECT DISTINCT * FROM Food""")) {
                    while(set.next()) {
                        String foodName = set.getString("name");
                        Integer foodId = set.getInt("id");
                        Food newFood = new Food(foodId, foodName);
                        list.add(newFood);
                    }
                }
            }
        }

        return list;
    }
}
