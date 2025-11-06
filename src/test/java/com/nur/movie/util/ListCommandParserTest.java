package com.nur.movie.util;

import com.nur.movie.exception.BadInputFormatException;
import com.nur.movie.model.ListCommandOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ListCommandParserTest {

    private ListCommandParser parser;

    @BeforeEach
    void setUp() {
        parser = new ListCommandParser();
    }

    @Test
    void testParseSimple() throws BadInputFormatException {
        ListCommandOptions options = parser.parse("l");
        assertFalse(options.isVerbose());
        assertNull(options.getTitleRegex());
        assertEquals(ListCommandOptions.SortOrder.TITLE_ASC, options.getSortOrder());
    }

    @Test
    void testParseVerbose() throws BadInputFormatException {
        ListCommandOptions options = parser.parse("l -v");
        assertTrue(options.isVerbose());
    }

    @Test
    void testParseSortSwitches() throws BadInputFormatException {
        ListCommandOptions optionsLa = parser.parse("l -la");
        assertEquals(ListCommandOptions.SortOrder.LENGTH_ASC, optionsLa.getSortOrder());

        ListCommandOptions optionsLd = parser.parse("l -ld");
        assertEquals(ListCommandOptions.SortOrder.LENGTH_DESC, optionsLd.getSortOrder());
    }

    @Test
    void testParseConflictingSortSwitches() {
        assertThrows(BadInputFormatException.class, () -> parser.parse("l -la -ld"));
    }

    @Test
    void testParseParamSwitches() throws BadInputFormatException {
        String cmd = "l -t \"Star.*\" -d \"George\" -a \"Ford\"";
        ListCommandOptions options = parser.parse(cmd);
        assertEquals("Star.*", options.getTitleRegex());
        assertEquals("George", options.getDirectorRegex());
        assertEquals("Ford", options.getActorRegex());
    }

    @Test
    void testParseAllSwitchesMixedOrder() throws BadInputFormatException {
        String cmd = "l -d \"Nolan\" -v -la -a \"Caine\"";
        ListCommandOptions options = parser.parse(cmd);
        assertTrue(options.isVerbose());
        assertEquals(ListCommandOptions.SortOrder.LENGTH_ASC, options.getSortOrder());
        assertNull(options.getTitleRegex());
        assertEquals("Nolan", options.getDirectorRegex());
        assertEquals("Caine", options.getActorRegex());
    }

    @Test
    void testParseDanglingSwitch() {
        assertThrows(BadInputFormatException.class, () -> parser.parse("l -t"));
        assertThrows(BadInputFormatException.class, () -> parser.parse("l -t -v"));
        assertThrows(BadInputFormatException.class, () -> parser.parse("l -d \"Nolan\" -a"));
    }

    @Test
    void testParseMissingQuotes() {
         assertThrows(BadInputFormatException.class, () -> parser.parse("l -t Nolan"));
    }
}