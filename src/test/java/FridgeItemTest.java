import fridge.FridgeItem;
import fridge.FridgeItemRepository;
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


    @BeforeEach
    void setUp() throws SQLException {
        fridgeRepo = new FridgeItemRepository(url, password, user);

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
    void clear() throws SQLException {
        try(Connection conn = DriverManager.getConnection(url, user, password)) {
            try (Statement st = conn.createStatement()) {
                st.execute("DROP TABLE IF EXISTS Fridge_item");
                st.execute("DROP TABLE IF EXISTS Food");
            }
        }
    }

    @Test
    void emptyTable() throws SQLException {
        List<FridgeItem> list = new ArrayList<>();
        assertEquals(list, fridgeRepo.showItems());
    }

    @Test
    void checkOneItem() throws SQLException {
        LocalDate date = LocalDate.of(2026, 5, 4);
        FridgeItem item = new FridgeItem(null, 3, date, "dozen", 1.0);
        fridgeRepo.addItem(item);
        List<FridgeItem> lst = fridgeRepo.showItems();
        assertEquals(1, lst.size());
        assertEquals("dozen", lst.getFirst().showUnit());
        assertEquals(1.0, lst.getFirst().showQuantity());
        assertEquals(date, lst.getFirst().showExpiry());
        assertNotNull(lst.getFirst().showItemId());
        assertEquals(3, lst.getFirst().showFoodId());
    }
}
