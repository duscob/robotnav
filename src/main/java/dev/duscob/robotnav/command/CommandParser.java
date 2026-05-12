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
            int prefix = 1;
            if (Character.isDigit(c)) {
                int start = i;
                while (i < input.length() && Character.isDigit(input.charAt(i))) {
                    i++;
                }
                int digitCount = i - start;
                if (digitCount > CommandLimits.MAX_REPEAT_DIGITS) {
                    throw new IllegalArgumentException(
                        "Prefix at index " + start + " has more than "
                            + CommandLimits.MAX_REPEAT_DIGITS + " digits");
                }
                if (i >= input.length()) {
                    throw new IllegalArgumentException(
                        "Digit prefix at index " + start
                            + " is not followed by a command character");
                }
                prefix = Integer.parseInt(input, start, i, 10);
                if (prefix > CommandLimits.MAX_REPEAT) {
                    throw new IllegalArgumentException(
                        "Prefix " + prefix + " at index " + start
                            + " exceeds maximum " + CommandLimits.MAX_REPEAT);
                }
                c = input.charAt(i);
            }

            Command cmd = switch (c) {
                case 'F' -> MoveForwardCommand.INSTANCE;
                case 'B' -> MoveBackwardCommand.INSTANCE;
                case 'L' -> TurnLeftCommand.INSTANCE;
                case 'R' -> TurnRightCommand.INSTANCE;
                default -> throw new IllegalArgumentException(
                    "Unknown command character at index " + i + ": '" + c + "'");
            };
            for (int j = 0; j < prefix; j++) {
                commands.add(cmd);
            }
        }
        return commands;
    }
}
