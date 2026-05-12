package dev.duscob.robotnav.command;

import java.util.ArrayList;
import java.util.List;

public final class CommandParser {

    private CommandParser() {}

    public static List<Command> parse(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Command string must not be null");
        }
        List<Command> commands = new ArrayList<>(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            commands.add(switch (c) {
                case 'F' -> MoveForwardCommand.INSTANCE;
                case 'B' -> MoveBackwardCommand.INSTANCE;
                case 'L' -> TurnLeftCommand.INSTANCE;
                case 'R' -> TurnRightCommand.INSTANCE;
                default -> throw new IllegalArgumentException(
                    "Unknown command character at index " + i + ": '" + c + "'");
            });
        }
        return commands;
    }
}
