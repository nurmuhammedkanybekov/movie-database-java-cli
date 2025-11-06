package com.nur.movie;

import com.nur.movie.db.DatabaseManager;
import com.nur.movie.exception.BadInputFormatException;
import com.nur.movie.exception.CannotDeleteDirectorException;
import com.nur.movie.exception.PersonNotFoundException;
import com.nur.movie.service.MovieService;
import com.nur.movie.service.PersonService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

// My main application class for the movie database task.
public class Main {

    // The main entry point for my app
    public static void main(String[] args) {
        DatabaseManager dbManager = new DatabaseManager();
        
        // Use try-with-resources to auto-close the connection
        try (Connection connection = dbManager.connect()) {
            System.out.println("Database connection successful.");
            // Make sure the tables exist
            dbManager.initializeDatabase(connection);

            // Create my services that hold all the logic
            PersonService personService = new PersonService(connection);
            MovieService movieService = new MovieService(connection, personService);

            // !!! Main application loop
            runMenu(personService, movieService);

        } catch (SQLException e) {
            // If the DB connection fails, the app can't run.
            System.err.println("Database connection failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1); // Terminate the program
        }
    }

    // This is my main interactive menu loop.
    private static void runMenu(PersonService personService, MovieService movieService) {
        // Use try-with-resources to auto-close the scanner
        try (Scanner scanner = new Scanner(System.in)) {
            
            // Loop forever until the user quits
            while (true) {
                System.out.println("\n--- Nur Movie DB Menu ---");
                System.out.println("  l [...]  : List movies (try 'l -v' or 'l -t \"Star.*\"')");
                System.out.println("  a -p     : Add a new person (actor/director)");
                System.out.println("  a -m     : Add a new movie");
                System.out.println("  d -p \"Name\": Delete a person");
                System.out.println("  q        : Quit");
                System.out.print("> ");

                // Get the user's command
                String input = scanner.nextLine().trim();

                // Check for the quit command
                if (input.equalsIgnoreCase("q")) {
                    System.out.println("Goodbye!");
                    break; // Exit the while loop
                }

                try {
                    // Send the command to my dispatcher to handle it
                    dispatchCommand(input, personService, movieService, scanner);
                } catch (BadInputFormatException | PersonNotFoundException | CannotDeleteDirectorException e) {
                    // Catch my custom, "safe" exceptions and just show the error message
                    System.err.println("Error: " + e.getMessage());
                } catch (Exception e) {
                    // Catch any other unexpected errors
                    System.err.println("An unexpected error occurred: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }

    // This method figures out what command the user ran and calls the right service.
    private static void dispatchCommand(String input, PersonService personService, MovieService movieService, Scanner scanner)
            throws BadInputFormatException, PersonNotFoundException, CannotDeleteDirectorException, SQLException {

        if (input.startsWith("l")) {
            // 'l' command (list)
            movieService.listMovies(input);

        } else if (input.equals("a -p")) {
            // 'a -p' (add person)
            personService.addPersonFlow(scanner);

        } else if (input.equals("a -m")) {
            // 'a -m' (add movie)
            movieService.addMovieFlow(scanner);

        } else if (input.startsWith("d -p")) {
            // 'd -p' (delete person)
            // Need to parse the name out of the quotes.
            // Using regex to find "anything inside quotes" after "d -p "
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("^d -p \"([^\"]+)\"$").matcher(input);
            if (matcher.find()) {
                String name = matcher.group(1); // Get the part inside the ( )
                personService.deletePerson(name);
                System.out.println("Person '" + name + "' deleted successfully.");
            } else {
                // The user typed 'd -p' but didn't format it right
                throw new BadInputFormatException("Usage: d -p \"Exact Name\"");
            }

        } else {
            // The command wasn't 'l', 'a', or 'd'
            System.err.println("Unrecognized command. Please try again.");
        }
    }
}