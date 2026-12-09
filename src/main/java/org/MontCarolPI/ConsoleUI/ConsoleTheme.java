package org.MontCarolPI.ConsoleUI;

public class ConsoleTheme {
    private ConsoleTheme() {}

    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String DIM    = "\u001B[2m";
    public static final String CYAN   = "\u001B[38;5;51m";
    public static final String PURPLE = "\u001B[38;5;141m";
    public static final String GREEN  = "\u001B[38;5;82m";
    public static final String YELLOW = "\u001B[38;5;220m";
    public static final String RED    = "\u001B[38;5;196m";
    public static final String GRAY   = "\u001B[38;5;244m";

    public static String style(String text, String... codes) {
        return String.join("", codes) + text + RESET;
    }
}
