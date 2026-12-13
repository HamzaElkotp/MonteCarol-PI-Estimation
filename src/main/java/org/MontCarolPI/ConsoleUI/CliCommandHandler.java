package org.MontCarolPI.ConsoleUI;

import org.MontCarolPI.Config.ConfigReader;
import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Estimator.BenchmarkResult;
import org.MontCarolPI.Estimator.EstimationResult;
import org.MontCarolPI.Experiment.ExperimentController;
import org.MontCarolPI.Experiment.RunType;
import org.MontCarolPI.ui.SimulationListener;
import org.MontCarolPI.Utils.ExperimentStoreUtils;
import org.MontCarolPI.Utils.ExperimentStoreUtils.StoredExperiment;
import org.MontCarolPI.ui.PiExperimentGui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CliCommandHandler {

    private final ConsoleUI ui;

    public CliCommandHandler(ConsoleUI ui) {
        this.ui = ui;
    }

    public void start() throws InterruptedException {
        ui.printCommandMenu();

        while (true) {
            String rawInput = ui.promptCommand();
            if (rawInput == null) {
                ui.printInfo("Input stream closed. Exiting...");
                break;
            }
            if (rawInput.isEmpty()) {
                continue;
            }

            String[] parts = rawInput.split("\\s+");
            String command = parts[0].toLowerCase();

            boolean shouldContinue = switch (command) {
                case "list" -> {
                    handleList(parts);
                    yield true;
                }
                case "create" -> {
                    handleCreate(parts);
                    yield true;
                }
                case "run" -> {
                    handleRun(parts);
                    yield true;
                }
                case "gui" -> {
                    handleGui(parts);
                    yield true;
                }
                case "menu", "help" -> {
                    handleMenu(parts);
                    yield true;
                }
                case "exit", "quit" -> {
                    handleExit(parts);
                    yield false;
                }
                default -> {
                    ui.printError("Unknown command:", "'" + parts[0] + "'. Type 'menu' to view available commands.");
                    yield true;
                }
            };

            if (!shouldContinue) {
                break;
            }
        }
    }

    private void handleList(String[] parts) {
        if (parts.length > 1) {
            ui.printError("Invalid arguments:", "Usage: list");
            return;
        }

        List<StoredExperiment> experiments;
        try {
            experiments = ExperimentStoreUtils.listAll();
        } catch (RuntimeException ex) {
            ui.printError("Failed to read saved experiments:", ex.getMessage());
            return;
        }

        if (experiments.isEmpty()) {
            ui.printWarning("No saved experiments:", "The experiment store is empty. Use 'create' to configure and save one.");
            return;
        }

        List<String[]> rows = new ArrayList<>(experiments.size());
        for (StoredExperiment exp : experiments) {
            rows.add(new String[]{
                    String.valueOf(exp.id()),
                    exp.runType().name(),
                    String.format("%,d", exp.totalPoints()),
                    String.valueOf(exp.threads()),
                    String.valueOf(exp.numTasks())
            });
        }

        ui.printTable(
                "SAVED EXPERIMENTS (" + experiments.size() + ")",
                new String[]{"ID", "RUN TYPE", "TOTAL POINTS", "THREADS", "TASKS"},
                rows,
                new boolean[]{true, false, true, true, true}
        );
    }

    private void handleCreate(String[] parts) throws InterruptedException {
        if (parts.length > 1) {
            ui.printError("Invalid arguments:", "Usage: create");
            return;
        }

        ConfigReader reader = new ConfigReader(ui);
        ExperimentConfig config = reader.readConfig();
        executeExperiment("NEW EXPERIMENT", config);
    }

    private void handleRun(String[] parts) {
        if (parts.length != 2) {
            ui.printError("Invalid usage:", "Usage: run <id|all>");
            return;
        }

        String target = parts[1];
        List<StoredExperiment> all;
        try {
            all = ExperimentStoreUtils.listAll();
        } catch (RuntimeException ex) {
            ui.printError("Failed to read saved experiments:", ex.getMessage());
            return;
        }

        if (all.isEmpty()) {
            ui.printWarning("No saved experiments:", "The experiment store is empty. Use 'create' to save an experiment first.");
            return;
        }

        if (target.equalsIgnoreCase("all")) {
            ui.printInfo("Running " + all.size() + " saved experiment(s) one by one...");
            for (StoredExperiment exp : all) {
                System.out.println();
                ui.printInfo(String.format("Starting Experiment #%d (%s | %,d pts | %d threads | %d tasks)",
                        exp.id(), exp.runType(), exp.totalPoints(), exp.threads(), exp.numTasks()));
                try {
                    ExperimentConfig config = ExperimentStoreUtils.load(exp.id());
                    executeExperiment("EXPERIMENT #" + exp.id(), config);
                } catch (RuntimeException ex) {
                    ui.printError("Failed to load Experiment #" + exp.id() + ":", ex.getMessage());
                }
            }
            ui.printSuccess("Batch complete:", "Finished running all " + all.size() + " saved experiment(s).");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(target);
        } catch (NumberFormatException ex) {
            ui.printError("Invalid experiment ID:", "'" + target + "' is not a valid integer. Usage: run <id|all>");
            return;
        }

        if (id <= 0) {
            ui.printError("Invalid experiment ID:", "Experiment ID must be a positive integer.");
            return;
        }

        ExperimentConfig config;
        try {
            config = ExperimentStoreUtils.load(id);
        } catch (RuntimeException ex) {
            ui.printError("Cannot run Experiment #" + id + ":", ex.getMessage());
            return;
        }

        ui.printInfo(String.format("Running Experiment #%d (%s | %,d pts | %d threads | %d tasks)",
                id, config.runType(), config.totalPoints(), config.threads(), config.numTasks()));
        executeExperiment("EXPERIMENT #" + id, config);
    }

    private void handleGui(String[] parts) {
        if (parts.length > 1) {
            ui.printError("Invalid arguments:", "Usage: gui");
            return;
        }
        PiExperimentGui.open();
        ui.printSuccess("GUI launched:", "Visualization window opened. You can continue using the CLI.");
    }

    private void handleMenu(String[] parts) {
        if (parts.length > 1) {
            ui.printError("Invalid arguments:", "Usage: menu");
            return;
        }
        ui.printCommandMenu();
    }

    private void handleExit(String[] parts) {
        if (parts.length > 1) {
            ui.printWarning("Ignored extra arguments:", "Exiting application.");
        }
        ui.printSuccess("Goodbye!", "Exiting Monte Carlo Pi Command Center.");
    }

    private void executeExperiment(String label, ExperimentConfig config) {
        try {
            ExperimentController controller = new ExperimentController(config, false);
            EstimationResult result = controller.run(SimulationListener.NO_OP);

            if (config.recordOnly()) {
                ui.printSuccess("Experiment saved:", "Configuration has been stored in the experiment store.");
            }

            if (config.runType() == RunType.BENCHMARK && controller.getLastBenchmarkResult() != null) {
                BenchmarkResult benchResult = controller.getLastBenchmarkResult();
                Path csvPath = exportBenchmarkCsv(benchResult);
                ui.printBenchmarkResults(benchResult, csvPath);
                return;
            }

            Map<String, String> summary = new LinkedHashMap<>();
            summary.put("Run Type", config.runType().name());
            summary.put("Pi Estimate", String.format("%.8f", result.piEstimate()));
            summary.put("Actual Pi", String.format("%.8f", Math.PI));
            summary.put("Absolute Error", String.format("%.8f", result.absError()));
            summary.put("Hits / Total", String.format("%,d / %,d", result.hits(), result.totalPoints()));
            summary.put("Elapsed Time", String.format("%.3f ms", result.elapsedNanos() / 1_000_000.0));

            System.out.println();
            ui.printSummaryCard(label + " // RESULT", summary);
            System.out.println();
        } catch (UnsupportedOperationException ex) {
            ui.printError("Unsupported mode:", ex.getMessage());
        } catch (RuntimeException ex) {
            ui.printError("Execution failed:", ex.getMessage());
        }
    }

    private Path exportBenchmarkCsv(BenchmarkResult result) {
        try {
            Path dir = Path.of("experiments");
            Files.createDirectories(dir);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path csvPath = dir.resolve("benchmark_" + stamp + ".csv");

            StringBuilder sb = new StringBuilder();
            sb.append("samples,threads,numTasks,seqMs,parMs,speedup,seqPi,parPi,seqErr,parErr,agreed\n");
            for (BenchmarkResult.BenchmarkRow row : result.rows()) {
                sb.append(String.format(Locale.US,
                        "%d,%d,%d,%.4f,%.4f,%.4f,%.8f,%.8f,%.8f,%.8f,%b%n",
                        row.samples(),
                        row.threads(),
                        row.numTasks(),
                        row.seqMs(),
                        row.parMs(),
                        row.speedup(),
                        row.seqPi(),
                        row.parPi(),
                        row.seqErr(),
                        row.parErr(),
                        row.statisticallyAgreed()
                ));
            }
            Files.writeString(csvPath, sb.toString(), StandardCharsets.UTF_8);
            return csvPath;
        } catch (IOException ex) {
            ui.printWarning("CSV export failed:", ex.getMessage());
            return null;
        }
    }
}
