package org.MontCarolPI.ConsoleUI;

import java.util.Arrays;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Consumer;

import static org.MontCarolPI.ConsoleUI.ConsoleTheme.*;

public class ConsoleUI {

    private final Scanner scanner;

    public ConsoleUI(Scanner scanner) {
        this.scanner = scanner;
    }

    // ==================== BANNERS & HEADERS ====================

    public void printBanner(String title, String subtitle) {
        int width = 50;
        String border = "═".repeat(width);
        System.out.println(PURPLE + BOLD);
        System.out.println("  ╔" + border + "╗");
        System.out.printf("  ║   %-" + (width - 3) + "s║%n", title);
        System.out.println("  ╚" + border + "╝" + RESET);
        if (subtitle != null && !subtitle.isEmpty()) {
            System.out.println(GRAY + "  " + subtitle + "\n" + RESET);
        }
    }

    // ==================== INTERACTIVE PROMPTS ====================

    public int promptInt(String label, String hint, int defaultVal, Consumer<Integer> validator) {
        while (true) {
            printPromptHeader(label, hint, String.valueOf(defaultVal));
            String input = scanner.nextLine().trim();

            try {
                int val = input.isEmpty() ? defaultVal : Integer.parseInt(input);
                if (validator != null) validator.accept(val);
                printInputAccepted(String.valueOf(val));
                return val;
            } catch (NumberFormatException e) {
                printError("Invalid number:", "Please enter a valid integer.");
            } catch (IllegalArgumentException e) {
                printError("Invalid input:", e.getMessage());
            }
        }
    }

    public float promptFloat(String label, String hint, float defaultVal, Consumer<Float> validator) {
        while (true) {
            printPromptHeader(label, hint, String.valueOf(defaultVal));
            String input = scanner.nextLine().trim();

            try {
                float val = input.isEmpty() ? defaultVal : Float.parseFloat(input);
                if (validator != null) validator.accept(val);
                printInputAccepted(String.valueOf(val));
                return val;
            } catch (NumberFormatException e) {
                printError("Invalid number:", "Please enter a valid decimal number.");
            } catch (IllegalArgumentException e) {
                printError("Invalid input:", e.getMessage());
            }
        }
    }

    public String promptString(String label, String hint, String defaultVal, Consumer<String> validator) {
        while (true) {
            printPromptHeader(label, hint, defaultVal);
            String input = scanner.nextLine().trim();

            try {
                String val = input.isEmpty() ? defaultVal : input;
                if (validator != null) validator.accept(val);
                printInputAccepted(val);
                return val;
            } catch (IllegalArgumentException e) {
                printError("Invalid input:", e.getMessage());
            }
        }
    }

    public <E extends Enum<E>> E promptEnum(String label, Class<E> enumClass) {
        E[] constants = enumClass.getEnumConstants();
        String[] names = Arrays.stream(constants).map(Enum::name).toArray(String[]::new);
        String selected = promptChoice(label, names);
        return Enum.valueOf(enumClass, selected);
    }

    public String promptChoice(String label, String[] options) {
        System.out.printf("  %s❯%s %s%s%s %s(Select an option)%s:%n",
                CYAN, RESET, BOLD, label, RESET, DIM, RESET);

        for (int i = 0; i < options.length; i++) {
            System.out.printf("      %s[%d]%s %s%n", PURPLE, i + 1, RESET, options[i]);
        }

        while (true) {
            System.out.printf("    %s↳ Choice [1-%d]%s: ", GRAY, options.length, RESET);
            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= options.length) {
                    printInputAccepted(options[choice - 1]);
                    return options[choice - 1];
                }
            } catch (NumberFormatException ignored) {}
            printError("Invalid choice:", "Enter a number between 1 and " + options.length);
        }
    }

    // ==================== LOADERS & ANIMATIONS ====================

    public void runSpinner(String message, int durationMs) throws InterruptedException {
        String[] frames = {"⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏"};
        long end = System.currentTimeMillis() + durationMs;
        int i = 0;
        while (System.currentTimeMillis() < end) {
            System.out.print("\r  " + CYAN + frames[i++ % frames.length] + RESET + " " + message + "...");
            Thread.sleep(80);
        }
        System.out.println("\r  " + GREEN + "✔" + RESET + " " + message + " — " + GREEN + "Done!" + RESET);
    }

    public void runProgressBar(String task, int steps) throws InterruptedException {
        for (int i = 0; i <= steps; i++) {
            int percent = (i * 100) / steps;
            String filled = "█".repeat(i);
            String empty  = "░".repeat(steps - i);
            System.out.printf("\r  %s%s%s [%s%s%s%s%s] %s%3d%%%s",
                    BOLD, task, RESET, GREEN, filled, GRAY, empty, RESET, CYAN, percent, RESET);
            Thread.sleep(35);
        }
        System.out.println("\n");
    }

    // ==================== SUMMARY CARDS ====================

    public void printSummaryCard(String header, Map<String, String> rows) {
        String topBorder    = CYAN + "  ╭──────────────────────────────────────────────────╮" + RESET;
        String midDivider   = CYAN + "  ├──────────────────────────────────────────────────┤" + RESET;
        String bottomBorder = CYAN + "  ╰──────────────────────────────────────────────────╯" + RESET;

        System.out.println(topBorder);
        System.out.printf(CYAN + "  │ " + RESET + BOLD + "%-48s" + CYAN + " │%n" + RESET, header);
        System.out.println(midDivider);

        rows.forEach((key, value) ->
                System.out.printf(CYAN + "  │ " + GRAY + "%-16s" + RESET + " : " + YELLOW + BOLD + "%-29s" + CYAN + " │%n" + RESET,
                        key, value)
        );

        System.out.println(bottomBorder);
    }

    // ==================== PRIVATE FEEDBACK HELPERS ====================

    private void printPromptHeader(String label, String hint, String defaultVal) {
        System.out.printf("  %s❯%s %s%s%s %s(%s)%s %s[%s]%s: ",
                CYAN, RESET, BOLD, label, RESET, DIM, hint, RESET, YELLOW, defaultVal, RESET);
    }

    private void printInputAccepted(String value) {
        System.out.println("    " + GREEN + "✔ Set to: " + BOLD + value + RESET + "\n");
    }

    private void printError(String prefix, String detail) {
        System.out.println("    " + RED + "✖ " + prefix + RESET + " " + detail);
    }
}

