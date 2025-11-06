package com.nur.movie.service;

import com.nur.movie.db.DatabaseManager;
import com.nur.movie.exception.BadInputFormatException;
import com.nur.movie.model.Movie;
import com.nur.movie.model.Person;
import com.nur.movie.repository.MovieRepository;
import com.nur.movie.repository.PersonRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for MovieService. We use direct repository calls to set up
 * data, as testing Scanner-based flows is complex. We test the
 * 'listMovies' logic thoroughly.
 */
class MovieServiceTest {

    private Connection connection;
    private PersonService personService;
    private MovieService movieService;
    private MovieRepository movieRepository;
    private PersonRepository personRepository;

    @BeforeEach
    void setUp() throws SQLException {
        DatabaseManager dbManager = new DatabaseManager();
        connection = dbManager.connect();

        // --- FIX: Wipe the DB before each test ---
        try (java.sql.Statement stmt = connection.createStatement()) {
            stmt.execute("DROP ALL OBJECTS;");
        }
        // --- END FIX ---

        dbManager.initializeDatabase(connection); // Recreate tables

        personService = new PersonService(connection);
        movieService = new MovieService(connection, personService);
        movieRepository = new MovieRepository(connection);
        personRepository = new PersonRepository(connection);

        // --- Add Test Data (This part stays the same) ---
        Person nolan = new Person("Christopher Nolan", "UK");
        Person spielberg = new Person("Steven Spielberg", "USA");
        Person bale = new Person("Christian Bale", "UK");
        Person dicaprio = new Person("Leonardo DiCaprio", "USA");
        Person hanks = new Person("Tom Hanks", "USA");

        personRepository.add(nolan);
        personRepository.add(spielberg);
        personRepository.add(bale);
        personRepository.add(dicaprio);
        personRepository.add(hanks);

        Movie m1 = new Movie(0, "Inception", 8880, nolan, Arrays.asList(dicaprio, hanks)); // hanks is a lie, but good for test
        Movie m2 = new Movie(0, "The Dark Knight", 9120, nolan, Collections.singletonList(bale));
        Movie m3 = new Movie(0, "Saving Private Ryan", 10140, spielberg, Collections.singletonList(hanks));

        movieRepository.add(m1);
        movieRepository.add(m2);
        movieRepository.add(m3);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    void testListMoviesDefaultSort() throws BadInputFormatException, SQLException {
        // 'listMovies' internal logic just calls repository 'findMovies'
        List<Movie> movies = movieRepository.findMovies(new com.nur.movie.util.ListCommandParser().parse("l"));
        assertEquals(3, movies.size());
        assertEquals("Inception", movies.get(0).getTitle());
        assertEquals("Saving Private Ryan", movies.get(1).getTitle());
        assertEquals("The Dark Knight", movies.get(2).getTitle());
    }

    @Test
    void testListMoviesSortLengthAsc() throws BadInputFormatException, SQLException {
        List<Movie> movies = movieRepository.findMovies(new com.nur.movie.util.ListCommandParser().parse("l -la"));
        assertEquals(3, movies.size());
        assertEquals("Inception", movies.get(0).getTitle()); // 8880
        assertEquals("The Dark Knight", movies.get(1).getTitle()); // 9120
        assertEquals("Saving Private Ryan", movies.get(2).getTitle()); // 10140
    }

    @Test
    void testListMoviesSortLengthDesc() throws BadInputFormatException, SQLException {
        List<Movie> movies = movieRepository.findMovies(new com.nur.movie.util.ListCommandParser().parse("l -ld"));
        assertEquals(3, movies.size());
        assertEquals("Saving Private Ryan", movies.get(0).getTitle()); // 10140
        assertEquals("The Dark Knight", movies.get(1).getTitle()); // 9120
        assertEquals("Inception", movies.get(2).getTitle()); // 8880
    }

    @Test
    void testListMoviesFilterTitle() throws BadInputFormatException, SQLException {
        List<Movie> movies = movieRepository.findMovies(new com.nur.movie.util.ListCommandParser().parse("l -t \"Inception\""));
        assertEquals(1, movies.size());
        assertEquals("Inception", movies.get(0).getTitle());
    }

    @Test
    void testListMoviesFilterDirector() throws BadInputFormatException, SQLException {
        List<Movie> movies = movieRepository.findMovies(new com.nur.movie.util.ListCommandParser().parse("l -d \"Nolan\""));
        assertEquals(2, movies.size());
        assertEquals("Inception", movies.get(0).getTitle());
        assertEquals("The Dark Knight", movies.get(1).getTitle());
    }

    @Test
    void testListMoviesFilterActor() throws BadInputFormatException, SQLException {
        List<Movie> movies = movieRepository.findMovies(new com.nur.movie.util.ListCommandParser().parse("l -a \"Hanks\""));
        // Finds both Inception (test data) and Saving Private Ryan
        assertEquals(2, movies.size());
        assertEquals("Inception", movies.get(0).getTitle());
        assertEquals("Saving Private Ryan", movies.get(1).getTitle());
    }

    @Test
    void testListMoviesFilterActorAndDirector() throws BadInputFormatException, SQLException {
        List<Movie> movies = movieRepository.findMovies(new com.nur.movie.util.ListCommandParser().parse("l -d \"Nolan\" -a \"Bale\""));
        assertEquals(1, movies.size());
        assertEquals("The Dark Knight", movies.get(0).getTitle());
    }

    @Test
    void testListMoviesVerbose() throws BadInputFormatException, SQLException {
        // Test that actors are loaded correctly
        List<Movie> movies = movieRepository.findMovies(new com.nur.movie.util.ListCommandParser().parse("l -t \"The Dark Knight\""));
        assertEquals(1, movies.size());
        Movie movie = movies.get(0);
        assertEquals(1, movie.getActors().size());
        assertEquals("Christian Bale", movie.getActors().get(0).getName());
    }
}