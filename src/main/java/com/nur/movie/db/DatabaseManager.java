package com.nur.movie.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// This class handles all the initial H2 database stuff
public class DatabaseManager {

    // I'm using an H2 in-memory database
    // DB_CLOSE_DELAY=-1 keeps the DB alive as long as the app is running,
    // which is important for my tests (and the main app)
    private static final String DB_URL = "jdbc:h2:mem:moviedb;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa"; // default user
    private static final String DB_PASSWORD = ""; // default password

    // This just gets a new connection to my in-memory DB
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // This method runs once at startup to create my tables
    // Using "IF NOT EXISTS" so it doesn't crash if I run it twice
    public void initializeDatabase(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            
            // Create Person table
            // 'name' is the Primary Key, as the task required.
            statement.execute(
                    "CREATE TABLE IF NOT EXISTS Person (" +
                            "  name VARCHAR(255) PRIMARY KEY," +
                            "  nationality VARCHAR(255)" +
                            ")"
            );

            // Create Movie table
            statement.execute(
                    "CREATE TABLE IF NOT EXISTS Movie (" +
                            "  id INT AUTO_INCREMENT PRIMARY KEY," +
                            "  title VARCHAR(255)," +
                            "  length_seconds INT," +
                            // Link to the Person table.
                            "  director_name VARCHAR(255) REFERENCES Person(name)," +
                            // This is the uniqueness rule from the task:
                            // "movies with same title and same director should be treated as the same"
                            "  UNIQUE (title, director_name)" +
                            ")"
            );

            // This is the "join table" for the many-to-many relationship between movies and actors.
            statement.execute(
                    "CREATE TABLE IF NOT EXISTS Movie_Actor (" +
                            // When a movie is deleted, its actor links should be deleted too (ON DELETE CASCADE)
                            "  movie_id INT REFERENCES Movie(id) ON DELETE CASCADE," +
                            "  actor_name VARCHAR(255) REFERENCES Person(name)," +
                            // The PK is the *combination* of both IDs
                            "  PRIMARY KEY (movie_id, actor_name)" +
                            ")"
            );
        }
    }
}