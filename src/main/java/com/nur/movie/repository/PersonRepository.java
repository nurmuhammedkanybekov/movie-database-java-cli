package com.nur.movie.repository;

import com.nur.movie.model.Person;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

// This class handles *only* the SQL queries for the 'Person' table
// No logic here, just SQL
public class PersonRepository {
    private final Connection connection;
    public PersonRepository(Connection connection) {
        this.connection = connection;
    }

    // Finds a person by their exact name
    // I use Optional<> here, which is a modern Java way to
    // handle "found" or "not found" without returning null
    public Optional<Person> findByName(String name) throws SQLException {
        String sql = "SELECT * FROM Person WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Found them! Wrap the Person object in an Optional
                    return Optional.of(new Person(
                            rs.getString("name"),
                            rs.getString("nationality")
                    ));
                }
            }
        }
        // Didn't find them.
        return Optional.empty();
    }

    // Adds a new person to the database
    public void add(Person person) throws SQLException {
        String sql = "INSERT INTO Person (name, nationality) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, person.getName());
            ps.setString(2, person.getNationality());
            ps.executeUpdate();
        }
    }

    // Checks if a person is a director in *any* movie
    // This is for the delete check.
    public boolean isDirector(String name) throws SQLException {
        // "SELECT 1" is a fast way to just check if a row exists
        String sql = "SELECT 1 FROM Movie WHERE director_name = ? LIMIT 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if a record was found
            }
        }
    }

    // Deletes the person from the Person table
    // This has to be run in a transaction with deleteActorAssociations
    public void delete(String name) throws SQLException {
        String sql = "DELETE FROM Person WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
    }

    // Deletes all of a person's "starring" roles from the join table
    // This is part of the transaction when deleting a person.
    public void deleteActorAssociations(String name) throws SQLException {
        String sql = "DELETE FROM Movie_Actor WHERE actor_name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
    }
}