import fridge.Food;
import fridge.FoodRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FridgeAndFoodTest {

    public final String url = "jdbc:postgresql://localhost:5432/fridge_test";
    public final String user = "postgres";
    public final String password = "randompassword";
    public FoodRepository repo;

    @BeforeEach
    public void setUp() throws SQLException {
        repo = new FoodRepository(url, password, user);
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            try (Statement st = conn.createStatement()) {
                st.execute("DROP TABLE IF EXISTS Food");
                st.execute("CREATE TABLE Food (id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY, name TEXT NOT NULL)");
            }
        }
    }

    @AfterEach
    public void clear() throws SQLException {
        try(Connection conn = DriverManager.getConnection(url, user, password)) {
            try (Statement st = conn.createStatement()) {
                st.execute("DROP TABLE IF EXISTS Food");
            }
        }
    }

    @Test
    public void insertedIngredientCanBeReadBack() throws SQLException {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Food(name) VALUES (?)")) {
                ps.setString(1, "egg");
                ps.executeUpdate();
            }

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT name FROM Food")) {
                assertTrue(rs.next());
                assertEquals("egg", rs.getString("name"));
                assertFalse(rs.next());
            }
        }
    }

    @Test
    public void emptyTable() throws SQLException {
        List<Food> list = new ArrayList<>();
        assertEquals(list, repo.showItem());
    }

    @Test
    public void testOneItemAdded() throws SQLException {
        Food myFood = new Food(null, "egg");
        repo.addItem(myFood);
        List<Food> lst = repo.showItem();
        assertEquals(1, lst.size());
        assertEquals("egg", lst.getFirst().getFoodName());
        assertNotNull(lst.getFirst().getFoodId());
    }

    @Test
    public void testDeleteOneItem() throws SQLException {
        Food myFood = new Food(null, "egg");
        repo.addItem(myFood);
        repo.deleteItem(1);
        assertEquals(0, repo.showItem().size());
    }

    @Test
    public void testNullIdItem() throws SQLException {
        Food nonExistFood = new Food(null, "doesn't exist food");
        assertThrows(IllegalArgumentException.class, () -> repo.deleteItem(null));
    }

    @Test
    public void deleteNonExistItem() throws SQLException {
        Food egg = new Food(null, "egg");
        Food milk = new Food(null, "milk");
        repo.addItem(egg);
        repo.addItem(milk);
        repo.deleteItem(3);
        assertThrows(IllegalArgumentException.class, () -> repo.deleteItem(null));
        repo.deleteItem(2);
        assertEquals(1, repo.showItem().size());
    }
}
