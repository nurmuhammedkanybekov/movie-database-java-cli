package com.nur.movie.service;

import com.nur.movie.exception.BadInputFormatException;
import com.nur.movie.exception.CannotDeleteDirectorException;
import com.nur.movie.exception.PersonNotFoundException;
import com.nur.movie.model.Person;
import com.nur.movie.repository.PersonRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Scanner;

// This is my "business logic" class for People
public class PersonService {

    private final PersonRepository personRepository;
    private final Connection connection; // Needed for transactions

    public PersonService(Connection connection) {
        this.connection = connection;
        this.personRepository = new PersonRepository(connection);
    }

    // This is the interactive flow for adding a person
    public void addPersonFlow(Scanner scanner) throws SQLException {
        System.out.print("> Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("> Nationality: ");
        String nationality = scanner.nextLine().trim();

        if (name.isEmpty() || nationality.isEmpty()) {
            System.err.println("Name and nationality cannot be empty.");
            return;
        }

        try {
            personRepository.add(new Person(name, nationality));
            System.out.println("Person '" + name + "' added successfully.");
        } catch (SQLException e) {
            // H2 error code 23505 is "Duplicate key"
            if (e.getErrorCode() == 23505) {
                System.err.println("Error: A person with the name '" + name + "' already exists.");
            } else {
                throw e; // Some other unexpected SQL error
            }
        }
    }

    // A helper method that finds a person or throws my custom "PersonNotFoundException"
    // This makes my 'addMovieFlow' logic much cleaner
    public Person findPersonByName(String name) throws PersonNotFoundException, SQLException {
        return personRepository.findByName(name)
                // This is a cool Java 8+ way to handle the Optional
                .orElseThrow(() -> new PersonNotFoundException("We could not find \"" + name + "\", try again!"));
    }

    // This handles the 'd -p' logic
    public void deletePerson(String name) throws PersonNotFoundException, CannotDeleteDirectorException, SQLException {
        
        // 1. Check if person exists. Throws exception if not
        personRepository.findByName(name)
                .orElseThrow(() -> new PersonNotFoundException("Person \"" + name + "\" not found."));

        // 2. Check if they are a director. Throws exception if they are
        if (personRepository.isDirector(name)) {
            throw new CannotDeleteDirectorException("Cannot delete '" + name + "', they are a director of at least one movie.");
        }

        // 3. OK to delete. Proceed with deletion in a transaction
        boolean originalAutoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false); // Start transaction

            // First, delete them from all "starring" lists
            personRepository.deleteActorAssociations(name);
            // Second, delete the person themselves
            personRepository.delete(name);

            connection.commit(); // Commit transaction

        } catch (SQLException e) {
            connection.rollback(); // Error - Rollback
            throw e;
        } finally {
            connection.setAutoCommit(originalAutoCommit); // Always reset this
        }
    }
}