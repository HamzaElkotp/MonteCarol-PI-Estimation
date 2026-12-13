package org.MontCarolPI.ConsoleUI;

import org.MontCarolPI.Estimator.BenchmarkResult;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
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

    public long promptLong(String label, String hint, long defaultVal, Consumer<Long> validator) {
        while (true) {
            printPromptHeader(label, hint, String.valueOf(defaultVal));
            String input = scanner.nextLine().trim();

            try {
                long val = input.isEmpty() ? defaultVal : Long.parseLong(input);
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

    public boolean promptBoolean(String label, String hint, boolean defaultVal) {
        String defText = defaultVal ? "y" : "n";
        while (true) {
            printPromptHeader(label, hint, defText);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.isEmpty()) {
                printInputAccepted(defaultVal ? "Yes" : "No");
                return defaultVal;
            }
            if (input.equals("y") || input.equals("yes") || input.equals("true") || input.equals("1")) {
                printInputAccepted("Yes");
                return true;
            }
            if (input.equals("n") || input.equals("no") || input.equals("false") || input.equals("0")) {
                printInputAccepted("No");
                return false;
            }
            printError("Invalid choice:", "Please enter 'y' (yes) or 'n' (no).");
        }
    }

    public String promptCommand() {
        System.out.printf("%s  ❯%s %scli%s %s>%s ", CYAN, RESET, PURPLE + BOLD, RESET, GRAY, RESET);
        try {
            return scanner.nextLine().trim();
        } catch (NoSuchElementException e) {
            return null;
        }
    }

    public void printCommandMenu() {
        System.out.println();
        printBanner("⚡ MONTE CARLO PI // COMMAND CENTER",
                "Enter a command below to manage, run, or visualize experiments.");

        String[][] commands = {
                {"list", "Show all saved experiments in a table"},
                {"create", "Configure and run a new experiment"},
                {"run <id|all>", "Run a saved experiment by ID, or all sequentially"},
                {"gui", "Open the real-time visualization GUI window"},
                {"menu", "Show this command page again"},
                {"exit", "Quit the application"}
        };

        int cmdColWidth = 18;
        int descColWidth = 52;
        String border = "─".repeat(cmdColWidth + descColWidth + 5);

        System.out.println(CYAN + "  ╭" + border + "╮" + RESET);
        System.out.printf(CYAN + "  │ " + BOLD + PURPLE + "%-" + cmdColWidth + "s" + RESET + CYAN + " │ "
                        + BOLD + WHITE_OR_RESET() + "%-" + descColWidth + "s" + CYAN + " │%n" + RESET,
                "COMMAND", "DESCRIPTION");
        System.out.println(CYAN + "  ├" + "─".repeat(cmdColWidth + 2) + "┼" + "─".repeat(descColWidth + 2) + "┤" + RESET);

        for (String[] entry : commands) {
            System.out.printf(CYAN + "  │ " + YELLOW + BOLD + "%-" + cmdColWidth + "s" + RESET + CYAN + " │ "
                            + GRAY + "%-" + descColWidth + "s" + CYAN + " │%n" + RESET,
                    entry[0], entry[1]);
        }

        System.out.println(CYAN + "  ╰" + border + "╯" + RESET);
        System.out.println();
    }

    private static String WHITE_OR_RESET() {
        return RESET + BOLD;
    }

    public void printTable(String title, String[] headers, List<String[]> rows, boolean[] rightAlign) {
        int cols = headers.length;
        int[] widths = new int[cols];
        for (int c = 0; c < cols; c++) {
            widths[c] = headers[c].length();
        }
        for (String[] row : rows) {
            for (int c = 0; c < cols && c < row.length; c++) {
                String cell = row[c] != null ? row[c] : "";
                if (cell.length() > widths[c]) {
                    widths[c] = cell.length();
                }
            }
        }

        if (title != null && !title.isEmpty()) {
            System.out.println("\n  " + PURPLE + BOLD + "◈ " + title + RESET);
        }

        StringBuilder top = new StringBuilder(CYAN + "  ┌");
        StringBuilder mid = new StringBuilder(CYAN + "  ├");
        StringBuilder bot = new StringBuilder(CYAN + "  └");
        for (int c = 0; c < cols; c++) {
            String seg = "─".repeat(widths[c] + 2);
            top.append(seg).append(c == cols - 1 ? "┐" : "┬");
            mid.append(seg).append(c == cols - 1 ? "┤" : "┼");
            bot.append(seg).append(c == cols - 1 ? "┘" : "┴");
        }
        top.append(RESET);
        mid.append(RESET);
        bot.append(RESET);

        System.out.println(top);
        StringBuilder headerLine = new StringBuilder(CYAN + "  │" + RESET);
        for (int c = 0; c < cols; c++) {
            headerLine.append(" ").append(PURPLE).append(BOLD)
                    .append(String.format("%-" + widths[c] + "s", headers[c]))
                    .append(RESET).append(" ").append(CYAN).append("│").append(RESET);
        }
        System.out.println(headerLine);
        System.out.println(mid);

        for (String[] row : rows) {
            StringBuilder rowLine = new StringBuilder(CYAN + "  │" + RESET);
            for (int c = 0; c < cols; c++) {
                String cell = (c < row.length && row[c] != null) ? row[c] : "";
                boolean alignRight = rightAlign != null && c < rightAlign.length && rightAlign[c];
                String fmt = alignRight ? "%" + widths[c] + "s" : "%-" + widths[c] + "s";
                String color = (c == 0) ? YELLOW + BOLD : RESET;
                rowLine.append(" ").append(color).append(String.format(fmt, cell))
                        .append(RESET).append(" ").append(CYAN).append("│").append(RESET);
            }
            System.out.println(rowLine);
        }
        System.out.println(bot + "\n");
    }

    // ==================== STATUS & FEEDBACK ====================

    public void printSuccess(String prefix, String detail) {
        System.out.println("  " + GREEN + "✔ " + BOLD + prefix + RESET + " " + detail);
    }

    public void printInfo(String message) {
        System.out.println("  " + CYAN + "ℹ " + RESET + message);
    }

    public void printWarning(String prefix, String detail) {
        System.out.println("  " + YELLOW + "⚠ " + BOLD + prefix + RESET + " " + detail);
    }

    public void printError(String prefix, String detail) {
        System.out.println("  " + RED + "✖ " + BOLD + prefix + RESET + " " + detail);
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

    public List<Long> promptLongList(String label, String hint, String defaultCsv, Consumer<List<Long>> validator) {
        while (true) {
            printPromptHeader(label, hint, defaultCsv);
            String input = scanner.nextLine().trim();
            String raw = input.isEmpty() ? defaultCsv : input;
            try {
                String[] tokens = raw.split("[,\\s]+");
                List<Long> values = new ArrayList<>();
                for (String token : tokens) {
                    if (!token.isEmpty()) {
                        values.add(Long.parseLong(token));
                    }
                }
                if (validator != null) validator.accept(values);
                printInputAccepted(values.toString());
                return values;
            } catch (NumberFormatException e) {
                printError("Invalid list:", "Enter comma-separated positive integers (e.g. 100000, 1000000, 10000000).");
            } catch (IllegalArgumentException e) {
                printError("Invalid input:", e.getMessage());
            }
        }
    }

    public List<Integer> promptIntList(String label, String hint, String defaultCsv, Consumer<List<Integer>> validator) {
        while (true) {
            printPromptHeader(label, hint, defaultCsv);
            String input = scanner.nextLine().trim();
            String raw = input.isEmpty() ? defaultCsv : input;
            try {
                String[] tokens = raw.split("[,\\s]+");
                List<Integer> values = new ArrayList<>();
                for (String token : tokens) {
                    if (!token.isEmpty()) {
                        values.add(Integer.parseInt(token));
                    }
                }
                if (validator != null) validator.accept(values);
                printInputAccepted(values.toString());
                return values;
            } catch (NumberFormatException e) {
                printError("Invalid list:", "Enter comma-separated integers (e.g. 2, 4, 8).");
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

    public void printBenchmarkResults(BenchmarkResult result, Path csvPath) {
        System.out.println();
        printBanner(
                "⚡ BENCHMARK RESULTS // SEQUENTIAL VS PARALLEL",
                String.format(Locale.US, "Warm-up: %d | Trials/Config: %d | Tasks: %d",
                        result.config().warmupIterations(),
                        result.config().timedTrials(),
                        result.config().numTasks())
        );

        List<String[]> tableRows = new ArrayList<>(result.rows().size());
        for (BenchmarkResult.BenchmarkRow row : result.rows()) {
            tableRows.add(new String[]{
                    String.format(Locale.US, "%,d", row.samples()),
                    String.valueOf(row.threads()),
                    String.format(Locale.US, "%.2f", row.seqMs()),
                    String.format(Locale.US, "%.2f", row.parMs()),
                    String.format(Locale.US, "%.2fx", row.speedup()),
                    String.format(Locale.US, "%.6f", row.seqPi()),
                    String.format(Locale.US, "%.6f", row.parPi()),
                    String.format(Locale.US, "%.6f", row.seqErr()),
                    String.format(Locale.US, "%.6f", row.parErr()),
                    row.statisticallyAgreed() ? "PASS" : "WARN"
            });
        }

        printTable(
                "BENCHMARK COMPARISON (" + result.rows().size() + " CONFIGURATIONS)",
                new String[]{"N", "THREADS", "SEQ (ms)", "PAR (ms)", "SPEEDUP", "SEQ PI", "PAR PI", "SEQ ERR", "PAR ERR", "AGREE"},
                tableRows,
                new boolean[]{true, true, true, true, true, true, true, true, true, false}
        );

        if (result.allAgreed()) {
            printSuccess("Statistical Agreement:", "All sequential and parallel π estimates agree within 4σ Monte Carlo error bounds.");
        } else {
            printWarning("Statistical Agreement:", "One or more configurations exceeded 4σ Monte Carlo error bounds.");
        }

        if (csvPath != null) {
            printInfo("CSV evidence exported to: " + csvPath.toAbsolutePath());
        }

        if (!result.sampleSummaries().isEmpty()) {
            BenchmarkResult.SampleSummary first = result.sampleSummaries().get(0);
            BenchmarkResult.SampleSummary last = result.sampleSummaries().get(result.sampleSummaries().size() - 1);
            int threadsA = result.threadsA();
            int threadsB = result.threadsB();
            System.out.printf(
                    Locale.US,
                    "%nSummary: error dropped from %.6f (N=%d) to %.6f (N=%d). At N=%d, %dT gave %.2fx (%d ms) vs %dT %.2fx (%d ms).%n%n",
                    first.seqErr(), first.samples(),
                    last.seqErr(), last.samples(),
                    last.samples(),
                    threadsA, last.speedupA(), last.parAMs(),
                    threadsB, last.speedupB(), last.parBMs()
            );
        }
    }

    // ==================== PRIVATE FEEDBACK HELPERS ====================

    private void printPromptHeader(String label, String hint, String defaultVal) {
        System.out.printf("  %s❯%s %s%s%s %s(%s)%s %s[%s]%s: ",
                CYAN, RESET, BOLD, label, RESET, DIM, hint, RESET, YELLOW, defaultVal, RESET);
    }

    private void printInputAccepted(String value) {
        System.out.println("    " + GREEN + "✔ Set to: " + BOLD + value + RESET + "\n");
    }
}

