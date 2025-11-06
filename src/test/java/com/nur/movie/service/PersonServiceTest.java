package com.nur.movie.service;

import com.nur.movie.db.DatabaseManager;
import com.nur.movie.exception.CannotDeleteDirectorException;
import com.nur.movie.exception.PersonNotFoundException;
import com.nur.movie.model.Movie;
import com.nur.movie.model.Person;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class PersonServiceTest {

    private Connection connection;
    private PersonService personService;
    private MovieService movieService;

    @BeforeEach
    void setUp() throws SQLException {
        // Set up a clean in-memory database for each test
        DatabaseManager dbManager = new DatabaseManager();
        connection = dbManager.connect();

        // --- FIX: Wipe the DB before each test ---
        try (java.sql.Statement stmt = connection.createStatement()) {
            stmt.execute("DROP ALL OBJECTS;");
        }
        // --- END FIX ---

        dbManager.initializeDatabase(connection); // Recreate the tables

        personService = new PersonService(connection);
        movieService = new MovieService(connection, personService);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    void testFindPersonByName() throws SQLException, PersonNotFoundException {
        // We can't test addPersonFlow easily as it requires a Scanner
        // So we add a person directly via the repository
        new com.nur.movie.repository.PersonRepository(connection)
                .add(new Person("Test Person", "USA"));

        Person found = personService.findPersonByName("Test Person");
        assertEquals("Test Person", found.getName());
        assertEquals("USA", found.getNationality());
    }

    @Test
    void testFindPersonNotFound() {
        assertThrows(PersonNotFoundException.class, () -> personService.findPersonByName("Missing Person"));
    }

    @Test
    void testDeletePersonAsActor() throws SQLException, PersonNotFoundException, CannotDeleteDirectorException {
        // 1. Add people
        var repo = new com.nur.movie.repository.PersonRepository(connection);
        Person dir = new Person("Test Director", "UK");
        Person actor = new Person("Test Actor", "CAN");
        repo.add(dir);
        repo.add(actor);

        // 2. Add movie
        Movie movie = new Movie(0, "Test Movie", 3600, dir, Collections.singletonList(actor));
        new com.nur.movie.repository.MovieRepository(connection).add(movie);

        // 3. Delete the actor
        personService.deletePerson("Test Actor");

        // 4. Verify actor is gone
        assertThrows(PersonNotFoundException.class, () -> personService.findPersonByName("Test Actor"));
        // 5. Verify director still exists
        assertNotNull(personService.findPersonByName("Test Director"));
    }

    @Test
    void testDeletePersonAsDirector() throws SQLException {
        // 1. Add people
        var repo = new com.nur.movie.repository.PersonRepository(connection);
        Person dir = new Person("Test Director", "UK");
        repo.add(dir);

        // 2. Add movie
        Movie movie = new Movie(0, "Test Movie", 3600, dir, Collections.emptyList());
        new com.nur.movie.repository.MovieRepository(connection).add(movie);

        // 3. Attempt to delete the director
        assertThrows(CannotDeleteDirectorException.class, () -> personService.deletePerson("Test Director"));
    }

    @Test
    void testDeleteMissingPerson() {
        assertThrows(PersonNotFoundException.class, () -> personService.deletePerson("Missing Person"));
    }
}