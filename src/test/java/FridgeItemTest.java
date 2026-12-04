import fridge.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FridgeItemTest {
    public final String url = "jdbc:postgresql://localhost:5432/fridge_test";
    public final String user = "postgres";
    public final String password = "randompassword";
    public FridgeItemRepository fridgeRepo;
    public FoodRepository foodRepo;


    @BeforeEach
    public void setUp() throws SQLException {
        fridgeRepo = new FridgeItemRepository(url, password, user);
        foodRepo = new FoodRepository(url, password, user);

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            try (Statement st = conn.createStatement()) {
                st.execute("DROP TABLE IF EXISTS Fridge_item");
                st.execute("DROP TABLE IF EXISTS Food");
                st.execute("CREATE TABLE Food (id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, name TEXT NOT NULL)");
                st.execute("""
                    CREATE TABLE IF NOT EXISTS Fridge_item  (
                         item_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         food_id INTEGER NOT NULL,
                         expiry_date DATE NOT NULL,
                         quantity REAL NOT NULL,
                         unit TEXT)""");
            }
        }
    }

    @AfterEach
    public void clear() throws SQLException {
        try(Connection conn = DriverManager.getConnection(url, user, password)) {
            try (Statement st = conn.createStatement()) {
                st.execute("DROP TABLE IF EXISTS Fridge_item");
                st.execute("DROP TABLE IF EXISTS Food");
            }
        }
    }

    @Test
    public void emptyTable() throws SQLException {
        List<FridgeItem> list = new ArrayList<>();
        assertEquals(list, fridgeRepo.showItems());
    }

    @Test
    public void checkOneItem() throws SQLException {
        LocalDate date = LocalDate.of(2026, 5, 4);
        FridgeItem item = new FridgeItem(null, 3, date, Unit.DOZEN, 1.0);
        fridgeRepo.addItem(item);
        List<FridgeItem> lst = fridgeRepo.showItems();
        assertEquals(1, lst.size());
        assertEquals(Unit.DOZEN, lst.getFirst().showUnit());
        assertEquals(1.0, lst.getFirst().showQuantity());
        assertEquals(date, lst.getFirst().showExpiry());
        assertNotNull(lst.getFirst().showItemId());
        assertEquals(3, lst.getFirst().showFoodId());
    }

    @Test
    public void deleteItemTest() throws SQLException {
        FridgeItem item1 = new FridgeItem(null, 1, LocalDate.of(2027,2,2), Unit.DOZEN, 1.0);
        FridgeItem item2 = new FridgeItem(null, 2, LocalDate.of(2027, 3, 4), Unit.ML, 200.0);
        fridgeRepo.addItem(item1);
        fridgeRepo.addItem(item2);
        assertThrows(IllegalArgumentException.class, () -> fridgeRepo.deleteItem(null));
        fridgeRepo.deleteItem(3);
        fridgeRepo.deleteItem(2);
        assertEquals(1, fridgeRepo.showItems().size());
    }

    @Test
    public void getFoodInformation() throws SQLException {
        FridgeItem item1 = new FridgeItem(null, 1, LocalDate.of(2027,2,2), Unit.DOZEN, 1.0);
        FridgeItem item2 = new FridgeItem(null, 2, LocalDate.of(2027, 3, 4), Unit.ML, 200.0);
        Food food1 = new Food(null, "egg");
        Food food2 = new Food(null, "milk");
        foodRepo.addItem(food1);
        foodRepo.addItem(food2);

        fridgeRepo.addItem(item1);
        fridgeRepo.addItem(item2);
        List<FoodInformation> lst = fridgeRepo.getFoodInformation();
        assertEquals(2, lst.size());
        assertEquals(1, lst.getFirst().foodId());
        assertEquals(Unit.DOZEN, lst.getFirst().unit());
        assertEquals(1.0, lst.getFirst().amount());
        assertEquals(2, lst.getLast().foodId());
        assertEquals(Unit.ML, lst.getLast().unit());
        assertEquals(200.0, lst.getLast().amount());
    }

    @Test
    public void updateItemInFridge() throws SQLException {
        FridgeItem item2 = new FridgeItem(null, 2, LocalDate.of(2027, 3, 4), Unit.ML, 200.0);
        fridgeRepo.addItem(item2);
        fridgeRepo.updateQuantity(1, 100.0);
        assertEquals(100.0, fridgeRepo.showItems().getFirst().showQuantity());
    }
}
