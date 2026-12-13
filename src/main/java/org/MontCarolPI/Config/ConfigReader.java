package org.MontCarolPI.Config;

import org.MontCarolPI.ConsoleUI.ConsoleUI;
import org.MontCarolPI.Experiment.RunType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.MontCarolPI.Config.ExperimentConfigValidator.*;

public class ConfigReader {

    private final ConsoleUI ui;

    public ConfigReader(ConsoleUI ui) {
        this.ui = ui;
    }

    public ExperimentConfig readConfig() throws InterruptedException {
        ui.printBanner(
                "⚡ EXPERIMENT RUNNER // CLI CONFIGURATOR",
                "Configure your runtime parameters below. Press Enter for defaults."
        );

        RunType runType = ui.promptEnum("Execution Type", RunType.class);

        if (runType == RunType.BENCHMARK) {
            return readBenchmarkConfig();
        }

        long totalPoints = ui.promptLong(
                "Total Points",
                "Number of experiment points",
                1000L,
                ExperimentConfigValidator::validateTotalPoints
        );

        int defaultThreads = Math.max(2, Runtime.getRuntime().availableProcessors());
        int threads = (runType == RunType.SEQUENTIAL)
                ? 1
                : ui.promptInt(
                "Thread Count",
                "Worker threads to spawn",
                defaultThreads,
                t -> validateRunTypeAndThreads(runType, t)
        );

        int numTasks = (runType == RunType.SEQUENTIAL)
                ? 1
                : ui.promptInt(
                "Task Count",
                "Total tasks to split the experiment into",
                threads,
                ExperimentConfigValidator::validateNumTasks
        );

        double updateInterval = ui.promptFloat(
                "Update Interval",
                "Plot refresh interval in milliseconds (upon 5 digits after decimal point)",
                0.5f,
                ExperimentConfigValidator::validateUpdateInterval
        );

        boolean recordOnly = ui.promptBoolean(
                "Store Experiment",
                "Save this configuration to the experiment store? (y/n)",
                false
        );

        ExperimentConfig config = new ExperimentConfig(
                totalPoints,
                runType,
                threads,
                numTasks,
                updateInterval,
                recordOnly
        );

        System.out.println();
        ui.runSpinner("Compiling experiment configuration", 1200);
        ui.runProgressBar("Initializing worker environment", 25);
        printSummary(config);

        return config;
    }

    private ExperimentConfig readBenchmarkConfig() throws InterruptedException {
        List<Long> sampleSizes = ui.promptLongList(
                "Sample Sizes (N)",
                "Comma-separated totalPoints values",
                "100000, 1000000, 10000000",
                list -> {
                    if (list.isEmpty()) throw new IllegalArgumentException("At least 1 sample size is required.");
                    for (Long n : list) validateTotalPoints(n);
                }
        );

        int cores = Math.max(4, Runtime.getRuntime().availableProcessors());
        String defaultThreadsCsv = cores >= 8 ? "2, 4, 8" : "2, " + cores;
        List<Integer> threadCounts = ui.promptIntList(
                "Thread Counts (T)",
                "Comma-separated pool sizes (at least 2 distinct values >= 2)",
                defaultThreadsCsv,
                list -> {
                    if (list.stream().distinct().count() < 2) {
                        throw new IllegalArgumentException("Provide at least 2 distinct thread counts.");
                    }
                    for (Integer t : list) {
                        if (t < 2) throw new IllegalArgumentException("Each thread count must be at least 2.");
                    }
                }
        );

        int maxThreads = threadCounts.stream().mapToInt(Integer::intValue).max().orElse(4);
        int numTasks = ui.promptInt(
                "Task Granularity (M)",
                "Callable tasks per parallel run",
                maxThreads * 2,
                ExperimentConfigValidator::validateNumTasks
        );

        int warmupIterations = ui.promptInt(
                "Warm-Up Iterations",
                "Unmeasured JIT warm-up iterations before timing",
                3,
                w -> {
                    if (w < 0) throw new IllegalArgumentException("Warm-up iterations cannot be negative.");
                }
        );

        int timedTrials = ui.promptInt(
                "Timed Trials",
                "Repeated timed runs per configuration",
                3,
                t -> {
                    if (t < 1) throw new IllegalArgumentException("Timed trials must be at least 1.");
                }
        );

        boolean recordOnly = ui.promptBoolean(
                "Store Experiment",
                "Save this benchmark configuration to the experiment store? (y/n)",
                false
        );

        BenchmarkConfig bc = new BenchmarkConfig(sampleSizes, threadCounts, numTasks, warmupIterations, timedTrials);
        long maxN = bc.sampleSizes().get(bc.sampleSizes().size() - 1);
        ExperimentConfig config = new ExperimentConfig(
                maxN,
                RunType.BENCHMARK,
                maxThreads,
                numTasks,
                16.0,
                recordOnly,
                bc
        );

        System.out.println();
        ui.runSpinner("Compiling benchmark configuration", 900);
        ui.runProgressBar("Preparing benchmark harness", 25);
        printBenchmarkSummary(config, bc);

        return config;
    }

    private void printSummary(ExperimentConfig config) {
        Map<String, String> summary = new LinkedHashMap<>();
        summary.put("Total Points",    String.valueOf(config.totalPoints()));
        summary.put("Run Type",        config.runType().name());
        summary.put("Threads",         String.valueOf(config.threads()));
        summary.put("Tasks",           String.valueOf(config.numTasks()));
        summary.put("Update Interval", config.updateInterval() + " ms");
        summary.put("Store Config",    config.recordOnly() ? "Yes (save)" : "No");

        ui.printSummaryCard("CONFIGURATION SUMMARY", summary);
    }

    private void printBenchmarkSummary(ExperimentConfig config, BenchmarkConfig bc) {
        Map<String, String> summary = new LinkedHashMap<>();
        summary.put("Run Type",        config.runType().name());
        summary.put("Sample Sizes",    bc.sampleSizes().toString());
        summary.put("Thread Counts",   bc.threadCounts().toString());
        summary.put("Tasks (M)",       String.valueOf(bc.numTasks()));
        summary.put("Warm-Up / Trials", bc.warmupIterations() + " / " + bc.timedTrials());
        summary.put("Store Config",    config.recordOnly() ? "Yes (save)" : "No");

        ui.printSummaryCard("BENCHMARK CONFIGURATION SUMMARY", summary);
    }
}
