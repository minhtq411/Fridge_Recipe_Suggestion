package fridge;

import java.io.IOException;
import java.sql.*;

public class Fridge {

    public static void main(String[] args) throws SQLException, IOException {
        Config config = Config.load();

        // Create relations
        try(Connection connection = DriverManager.getConnection(config.url(), config.user(), config.password())) {
            Database.createTable(connection);
        }
    }
}
