package com.nur.movie.repository;

import com.nur.movie.model.ListCommandOptions;
import com.nur.movie.model.Movie;
import com.nur.movie.model.Person;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// This class handles all the SQL queries for Movies
public class MovieRepository {

    private final Connection connection;

    public MovieRepository(Connection connection) {
        this.connection = connection;
    }

    // Adds a new movie and its actor links
    // This *must* be a transaction, so if one part fails, it all rolls back.
    public void add(Movie movie) throws SQLException {
        boolean originalAutoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false); // Start transaction

            // 1. Insert the Movie record
            String movieSql = "INSERT INTO Movie (title, length_seconds, director_name) VALUES (?, ?, ?)";
            int movieId; // I need to get the auto-generated ID
            
            // Statement.RETURN_GENERATED_KEYS lets me get the ID back
            try (PreparedStatement ps = connection.prepareStatement(movieSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, movie.getTitle());
                ps.setInt(2, movie.getLengthSeconds());
                ps.setString(3, movie.getDirector().getName());
                ps.executeUpdate();

                // Get the new movie's ID
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        movieId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Creating movie failed, no ID obtained.");
                    }
                }
            }

            // 2. Now, insert all its actor links into the join table
            String actorSql = "INSERT INTO Movie_Actor (movie_id, actor_name) VALUES (?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(actorSql)) {
                // I use a "batch" here, which is way faster than running
                // multiple separate INSERT statements.
                for (Person actor : movie.getActors()) {
                    ps.setInt(1, movieId);
                    ps.setString(2, actor.getName());
                    ps.addBatch();
                }
                ps.executeBatch(); // Run all the inserts at once
            }

            connection.commit(); // Commit transaction!

        } catch (SQLException e) {
            connection.rollback(); // Error! Rollback all changes
            throw e; // Re-throw the exception so the service knows it failed
        } finally {
            connection.setAutoCommit(originalAutoCommit); // Always reset this
        }
    }

    // This is my most complex query.
    // It builds the SQL string dynamically based on the user's filters.
    public List<Movie> findMovies(ListCommandOptions options) throws SQLException {
        
        // Base query: get all movie details and join with Person to get director info
        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT m.id, m.title, m.length_seconds, m.director_name, " +
                        "p_dir.nationality AS director_nationality " +
                        "FROM Movie m " +
                        "JOIN Person p_dir ON m.director_name = p_dir.name "
        );

        // I *only* need to join with the actor tables IF the user is filtering by actor
        if (options.getActorRegex() != null) {
            sql.append("LEFT JOIN Movie_Actor ma ON m.id = ma.movie_id ");
            sql.append("LEFT JOIN Person p_act ON ma.actor_name = p_act.name ");
        }

        // Build the WHERE clause
        List<String> filters = new ArrayList<>();
        List<Object> params = new ArrayList<>(); // To store parameters for the PreparedStatement

        if (options.getTitleRegex() != null) {
            filters.add("m.title REGEXP ?"); // H2 uses REGEXP for regex
            params.add(options.getTitleRegex());
        }
        if (options.getDirectorRegex() != null) {
            filters.add("m.director_name REGEXP ?");
            params.add(options.getDirectorRegex());
        }
        if (options.getActorRegex() != null) {
            filters.add("p_act.name REGEXP ?");
            params.add(options.getActorRegex());
        }

        if (!filters.isEmpty()) {
            sql.append("WHERE ").append(String.join(" AND ", filters)).append(" ");
        }

        // Build the ORDER BY clause based on my enum
        switch (options.getSortOrder()) {
            case LENGTH_ASC:
                // This part fulfills the "same length movies should be ordered alphabetically" rule
                sql.append("ORDER BY m.length_seconds ASC, m.title ASC");
                break;
            case LENGTH_DESC:
                sql.append("ORDER BY m.length_seconds DESC, m.title ASC");
                break;
            case TITLE_ASC:
            default:
                sql.append("ORDER BY m.title ASC");
                break;
        }

        // Now execute the query I just built
        List<Movie> movies = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            
            // Set all the ? parameters I collected
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Person director = new Person(
                            rs.getString("director_name"),
                            rs.getString("director_nationality")
                    );
                    int movieId = rs.getInt("id");

                    // For each movie, I have to run a *second* query to get its actors.
                    // This is known as an "N+1 query". It's not the *most* efficient
                    // way, but it's the simplest to write and works fine here.
                    List<Person> actors = findActorsForMovie(movieId);

                    // Add the final movie object to my list
                    movies.add(new Movie(
                            movieId,
                            rs.getString("title"),
                            rs.getInt("length_seconds"),
                            director,
                            actors
                    ));
                }
            }
        }
        return movies; // Return the final list
    }

    // This is the helper method for the "N+1 query"
    // It finds all actors for a single movie ID.
    public List<Person> findActorsForMovie(int movieId) throws SQLException {
        List<Person> actors = new ArrayList<>();
        String sql = "SELECT p.name, p.nationality FROM Person p " +
                "JOIN Movie_Actor ma ON p.name = ma.actor_name " +
                "WHERE ma.movie_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    actors.add(new Person(
                            rs.getString("name"),
                            rs.getString("nationality")
                    ));
                }
            }
        }
        return actors;
    }
}