package org.MontCarolPI.ExperimentConfig;

import org.MontCarolPI.ConsoleUI.ConsoleUI;
import org.MontCarolPI.ExperimentController.RunType;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.MontCarolPI.ExperimentConfig.ExperimentConfigValidator.*;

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

        long totalPoints = ui.promptInt(
                "Total Points",
                "Number of experiment points",
                1000,
                ExperimentConfigValidator::validateTotalPoints
        );

        int runTimes = ui.promptInt(
                "Run Times",
                "Iterations per experiment",
                5,
                ExperimentConfigValidator::validateRunTimes
        );

        String path = ui.promptString(
                "Output Path",
                "Where to save results JSON",
                "./results/",
                ExperimentConfigValidator::validatePath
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

        double updateInterval = ui.promptFloat(
                "Update Interval",
                "Plot refresh interval in milliseconds (upon 5 digits after decimal point)",
                0.5f,
                ExperimentConfigValidator::validateUpdateInterval
        );

        int plotWidth = ui.promptInt(
                "Plot Width",
                "Canvas width in pixels (min 50)",
                800,
                ExperimentConfigValidator::validatePlotWidth
        );

        ExperimentConfig config = new ExperimentConfig(
                totalPoints,
                runTimes,
                path,
                runType,
                threads,
                updateInterval,
                plotWidth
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
        summary.put("Run Times",       String.valueOf(config.runTimes()));
        summary.put("Output Path",     config.path());
        summary.put("Run Type",        config.runType().name());
        summary.put("Threads",         String.valueOf(config.threads()));
        summary.put("Update Interval", config.updateInterval() + "s");
        summary.put("Plot Width",      config.plotWidth() + "px");

        ui.printSummaryCard("CONFIGURATION SUMMARY", summary);
    }
}
