import messenger.exception.InvalidCommandException;
import messenger.model.Command;
import messenger.model.CommandParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {
    private CommandParser parser;

    @BeforeEach
    void setUp() {
        parser = new CommandParser();
    }

    @Test
    void parsesCommandsAndCaseInsensitiveNames() throws InvalidCommandException {
        Command login = parser.parse("login luka");
        assertEquals("LOGIN", login.getName());
        assertEquals("luka", login.getArg(0));

        Command join = parser.parse("join general");
        assertEquals("JOIN", join.getName());
        assertEquals("general", join.getArg(0));
    }

    @Test
    void keepsSpacesInMsgAndWhisper() throws InvalidCommandException {
        Command msg = parser.parse("msg hello world from java");
        assertEquals("MSG", msg.getName());
        assertTrue(String.join(" ", msg.getArgs()).contains("hello world from java"));

        Command whisper = parser.parse("w nino hey there how are you");
        assertEquals("WHISPER", whisper.getName());
        assertEquals("nino", whisper.getArg(0));
        assertTrue(String.join(" ", whisper.getArgs()).contains("hey there how are you"));
    }

    @Test
    void throwsOnInvalidInput() {
        assertThrows(InvalidCommandException.class, () -> parser.parse(""));
        assertThrows(InvalidCommandException.class, () -> parser.parse("   "));
        assertThrows(InvalidCommandException.class, () -> parser.parse("unknown arg"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("login"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("join general extra"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("msg"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("whisper onlyonearg"));
    }
}