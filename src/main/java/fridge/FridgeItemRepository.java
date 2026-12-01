package fridge;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FridgeItemRepository {
    private final String url;
    private final String password;
    private final String username;

    public FridgeItemRepository(String url, String password, String username) {
        this.username = username;
        this.password = password;
        this.url = url;
    }

    // Add fridge item to the fridge
    public void addItem(FridgeItem item) throws SQLException {
        String statement = "INSERT INTO Fridge_item(food_id, expiry_date, quantity, unit) VALUES (?, ?, ?, ?)";
        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            try(PreparedStatement ps = connection.prepareStatement(statement)) {
                ps.setInt(1, item.showFoodId());
                ps.setDate(2, Date.valueOf(item.showExpiry()));
                ps.setDouble(3, item.showQuantity());
                ps.setString(4, item.showUnit());
                ps.executeUpdate();
            }
        }
    }

    // Delete item that has been appointed
    public void deleteItem(Integer itemId) throws SQLException, IllegalArgumentException {
        if(itemId == null) {
            throw new IllegalArgumentException();
        }

        String delete = "DELETE FROM Fridge_item WHERE item_id = ?";
        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            try(PreparedStatement ps = connection.prepareStatement(delete)) {
                ps.setInt(1, itemId);
                ps.executeUpdate();
            }
        }
    }

    // Show all items in the fridge
    public List<FridgeItem> showItems() throws SQLException {
        List<FridgeItem> list = new ArrayList<>();
        try(Connection connection = DriverManager.getConnection(url, username, password)) {
            try(Statement statement = connection.createStatement()) {
                try(ResultSet set = statement.executeQuery("""
                    SELECT * FROM Fridge_item""")) {
                    while(set.next()) {
                        Integer food_id = set.getInt("food_id");
                        Integer item_id = set.getInt("item_id");
                        LocalDate date = set.getDate("expiry_date").toLocalDate();
                        Double quantity = set.getDouble("quantity");
                        String unit = set.getString("unit");
                        FridgeItem item = new FridgeItem(item_id, food_id, date, unit, quantity);
                        list.add(item);
                    }
                }
            }
        }
        return list;
    }
}
