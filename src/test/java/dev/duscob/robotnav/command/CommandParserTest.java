package dev.duscob.robotnav.command;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandParserTest {

    @Test
    void parsesValidSequence() {
        List<Command> commands = CommandParser.parse("FLRFFL");
        assertEquals(6, commands.size());
        assertInstanceOf(MoveForwardCommand.class, commands.get(0));
        assertInstanceOf(TurnLeftCommand.class, commands.get(1));
        assertInstanceOf(TurnRightCommand.class, commands.get(2));
        assertInstanceOf(MoveForwardCommand.class, commands.get(3));
        assertInstanceOf(MoveForwardCommand.class, commands.get(4));
        assertInstanceOf(TurnLeftCommand.class, commands.get(5));
    }

    @Test
    void parsesValidSequenceWithBackwardsCommand() {
        List<Command> commands = CommandParser.parse("FLRFFLB");
        assertEquals(7, commands.size());
        assertInstanceOf(MoveForwardCommand.class, commands.get(0));
        assertInstanceOf(TurnLeftCommand.class, commands.get(1));
        assertInstanceOf(TurnRightCommand.class, commands.get(2));
        assertInstanceOf(MoveForwardCommand.class, commands.get(3));
        assertInstanceOf(MoveForwardCommand.class, commands.get(4));
        assertInstanceOf(TurnLeftCommand.class, commands.get(5));
        assertInstanceOf(MoveBackwardCommand.class, commands.get(6));
    }

    @Test
    void parsesEmptyStringToEmptyList() {
        List<Command> commands = CommandParser.parse("");
        assertTrue(commands.isEmpty());
    }

    @Test
    void rejectsNullInput() {
        assertThrows(IllegalArgumentException.class, () -> CommandParser.parse(null));
    }

    @Test
    void rejectsUnknownCharacter() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> CommandParser.parse("FXR"));
        assertTrue(ex.getMessage().contains("index 1"));
        assertTrue(ex.getMessage().contains("'X'"));
    }

    @Test
    void parsesSinglePrefix() {
        List<Command> commands = CommandParser.parse("5F");
        assertEquals(5, commands.size());
        for (int i = 0; i < 5; i++) {
            assertInstanceOf(MoveForwardCommand.class, commands.get(i));
        }
    }

    @Test
    void parsesMultiDigitPrefix() {
        List<Command> commands = CommandParser.parse("12F");
        assertEquals(12, commands.size());
        for (int i = 0; i < 12; i++) {
            assertInstanceOf(MoveForwardCommand.class, commands.get(i));
        }
    }

    @Test
    void parsesMixedPrefixAndBareCommands() {
        List<Command> commands = CommandParser.parse("2F1L3F");
        assertEquals(6, commands.size());
        assertInstanceOf(MoveForwardCommand.class, commands.get(0));
        assertInstanceOf(MoveForwardCommand.class, commands.get(1));
        assertInstanceOf(TurnLeftCommand.class, commands.get(2));
        assertInstanceOf(MoveForwardCommand.class, commands.get(3));
        assertInstanceOf(MoveForwardCommand.class, commands.get(4));
        assertInstanceOf(MoveForwardCommand.class, commands.get(5));
    }

    @Test
    void parsesZeroPrefixAsNoOp() {
        List<Command> commands = CommandParser.parse("0F");
        assertTrue(commands.isEmpty());
    }

    @Test
    void rejectsPrefixWithoutCommand() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> CommandParser.parse("5"));
        assertTrue(ex.getMessage().toLowerCase().contains("not followed by a command"));
    }

    @Test
    void rejectsPrefixWithTooManyDigits() {
        String tooManyDigits = "9".repeat(CommandLimits.MAX_REPEAT_DIGITS + 1) + "F";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> CommandParser.parse(tooManyDigits));
        assertTrue(ex.getMessage().toLowerCase().contains("digits"));
    }
}
