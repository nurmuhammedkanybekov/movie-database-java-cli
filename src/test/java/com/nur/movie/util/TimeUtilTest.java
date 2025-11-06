package com.nur.movie.util;

import org.junit.jupiter.api.Test;
import java.text.ParseException;
import static org.junit.jupiter.api.Assertions.*;

class TimeUtilTest {

    @Test
    void testFormatSeconds() {
        assertEquals("00:00:00", TimeUtil.formatSeconds(0));
        assertEquals("00:00:30", TimeUtil.formatSeconds(30));
        assertEquals("00:01:00", TimeUtil.formatSeconds(60));
        assertEquals("00:01:01", TimeUtil.formatSeconds(61));
        assertEquals("01:00:00", TimeUtil.formatSeconds(3600));
        assertEquals("02:30:10", TimeUtil.formatSeconds(9010)); // 2*3600 + 30*60 + 10
    }

    @Test
    void testParseDuration() throws ParseException {
        assertEquals(0, TimeUtil.parseDuration("00:00:00"));
        assertEquals(61, TimeUtil.parseDuration("00:01:01"));
        assertEquals(3600, TimeUtil.parseDuration("01:00:00"));
        assertEquals(9010, TimeUtil.parseDuration("02:30:10"));
    }

    @Test
    void testParseDurationInvalidFormat() {
        assertThrows(ParseException.class, () -> TimeUtil.parseDuration("1:2:3"));
        assertThrows(ParseException.class, () -> TimeUtil.parseDuration("01:02"));
        assertThrows(ParseException.class, () -> TimeUtil.parseDuration("hello"));
    }

    @Test
    void testParseDurationInvalidValues() {
        assertThrows(ParseException.class, () -> TimeUtil.parseDuration("00:60:00"));
        assertThrows(ParseException.class, () -> TimeUtil.parseDuration("00:00:60"));
    }
}