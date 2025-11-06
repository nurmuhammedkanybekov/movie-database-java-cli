package com.nur.movie.util;

import com.nur.movie.exception.BadInputFormatException;
import com.nur.movie.model.ListCommandOptions;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// This is my parser for the complex 'l' command
public class ListCommandParser {
    // This regex finds a switch (-t, -d, or -a) followed by
    // a space, and then captures "anything in quotes"
    private static final Pattern PARAM_PATTERN = Pattern.compile("-(t|d|a)\\s+\"([^\"]*)\"");

    // Parses the full 'l ...' command
    public ListCommandOptions parse(String command) throws BadInputFormatException {
        ListCommandOptions options = new ListCommandOptions();

        // 1. Check for simple switches
        if (command.contains(" -v")) {
            options.setVerbose(true);
        }

        // 2. Check for sorting switches
        boolean hasLa = command.contains(" -la");
        boolean hasLd = command.contains(" -ld");
        // Check for the error case
        if (hasLa && hasLd) {
            throw new BadInputFormatException("Cannot use both -la (ascending) and -ld (descending) switches.");
        }
        if (hasLa) {
            options.setSortOrder(ListCommandOptions.SortOrder.LENGTH_ASC);
        }
        if (hasLd) {
            options.setSortOrder(ListCommandOptions.SortOrder.LENGTH_DESC);
        }

        // 3. Check for parametrized switches using my regex
        Matcher matcher = PARAM_PATTERN.matcher(command);
        while (matcher.find()) { // Find all matches
            String switchType = matcher.group(1); 
            String regex = matcher.group(2);      
            switch (switchType) {
                case "t":
                    options.setTitleRegex(regex);
                    break;
                case "d":
                    options.setDirectorRegex(regex);
                    break;
                case "a":
                    options.setActorRegex(regex);
                    break;
            }
        }

        // 4. Final sanity check
        // This regex looks for a ' -t', ' -d', or ' -a' that is *not*
        // followed by a space and a quote. This catches "l -t" or "l -t badformat".
        if (command.matches(".* -(t|d|a)(?!\\s+\").*")) {
             throw new BadInputFormatException("Filter switches (-t, -d, -a) must be followed by a regex in quotes.");
        }
        return options;
    }
}