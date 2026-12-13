package org.MontCarolPI.Config;

import org.MontCarolPI.ConsoleUI.ConsoleUI;
import org.MontCarolPI.Experiment.RunType;

import java.util.LinkedHashMap;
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

        long totalPoints = ui.promptLong(
                "Total Points",
                "Number of experiment points",
                1000L,
                ExperimentConfigValidator::validateTotalPoints
        );

        RunType runType = ui.promptEnum("Execution Type", RunType.class);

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
}
