package com.nur.movie.util;

import java.text.ParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// A helper utility class for handling my time conversions
public class TimeUtil {

    // Regex to make sure the format is exactly hh:mm:ss
    private static final Pattern DURATION_PATTERN = Pattern.compile("^(\\d{2}):(\\d{2}):(\\d{2})$");

    // Formats a total number of seconds into an hh:mm:ss string.
    public static String formatSeconds(int totalSeconds) {
        if (totalSeconds < 0) {
            totalSeconds = 0; // Just in case
        }
        // Basic time math
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        // String.format with "%02d" adds the leading zeros for me
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    // Parses an hh:mm:ss string into a total number of seconds
    public static int parseDuration(String hhmmss) throws ParseException {
        Matcher matcher = DURATION_PATTERN.matcher(hhmmss);
        if (matcher.find()) {
            // It matches the pattern, so I can safely parse the groups
            int hours = Integer.parseInt(matcher.group(1));
            int minutes = Integer.parseInt(matcher.group(2));
            int seconds = Integer.parseInt(matcher.group(3));

            // Sanity check, hh:mm:ss format shouldn't have 60+ mins/secs
            if (minutes >= 60 || seconds >= 60) {
                throw new ParseException("Invalid time value (minutes/seconds > 59).", 0);
            }
            // Basic time math
            return (hours * 3600) + (minutes * 60) + seconds;
        } else {
            // The regex didn't match, so the format is wrong
            throw new ParseException("Format must be hh:mm:ss.", 0);
        }
    }
}