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
}
