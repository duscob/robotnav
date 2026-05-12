package dev.duscob.robotnav.command;

public final class CommandLimits {

    public static final int MAX_REPEAT_DIGITS = 4;
    public static final int MAX_REPEAT = 9999;

    public static final String COMMANDS_REGEX =
        "([FBLR]|([0-9]{1," + MAX_REPEAT_DIGITS + "}[FBLR]))*";

    static {
        int requiredDigits = Integer.toString(MAX_REPEAT).length();
        if (requiredDigits != MAX_REPEAT_DIGITS) {
            throw new AssertionError(
                "MAX_REPEAT_DIGITS (" + MAX_REPEAT_DIGITS
                    + ") does not match the digit count of MAX_REPEAT ("
                    + MAX_REPEAT + ", needs " + requiredDigits + ")");
        }
    }

    private CommandLimits() {}
}
