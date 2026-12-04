package fridge;

import java.sql.*;

public class Database {
    public static void createTable(Connection connection) throws SQLException {
        try(Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS Food (
                        id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        name TEXT NOT NULL
                    )""");
        }

        try(Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS Recipe  (
                        recipe_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        name TEXT NOT NULL
                    )""");
        }

        try(Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS Fridge_item  (
                         item_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         food_id INTEGER NOT NULL,
                         expiry_date DATE NOT NULL,
                         quantity REAL NOT NULL,
                         unit TEXT NOT NULL,
                         FOREIGN KEY (food_id) REFERENCES Food(id)
                 )""");
        }

        try(Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS Recipe_Ingredient  (
                         recipe_id INTEGER,
                         ingredient_id INTEGER,
                         quantity REAL NOT NULL,
                         unit TEXT NOT NULL,
                         FOREIGN KEY (recipe_id) REFERENCES Recipe(recipe_id),
                         PRIMARY KEY (recipe_id, ingredient_id),
                         FOREIGN KEY (ingredient_id) REFERENCES Food(id)
                 )""");
        }
    }
}
