package org.MontCarolPI.ExperimentConfig;

import org.MontCarolPI.ExperimentController.RunType;

public final class ExperimentConfigValidator {

    private ExperimentConfigValidator() {}

    public static void validateTotalPoints(long totalPoints) {
        if (totalPoints <= 0)
            throw new IllegalArgumentException("Total points must be positive");
    }

    public static void validateRunTimes(int runTimes) {
        if (runTimes <= 0)
            throw new IllegalArgumentException("Experiment run times must be positive");
    }

    public static void validatePath(String path) {
        if (path == null || path.isBlank()) throw new IllegalArgumentException("Path cannot be empty");
    }

    public static void validateRunTypeAndThreads(RunType runType, int threads) {
        if (runType == null)
            throw new IllegalArgumentException("Run type cannot be null");
        if (runType == RunType.SEQUENTIAL && threads != 1)
            throw new IllegalArgumentException("Sequential run must have a single thread");
        if ((runType == RunType.PARALLEL || runType == RunType.BENCHMARK) && threads < 2)
            throw new IllegalArgumentException("Parallel or Benchmark run must have at least 2 threads");
    }

    public static void validateUpdateInterval(double updateInterval) {
        if (Double.isNaN(updateInterval) || updateInterval <= 0f)
            throw new IllegalArgumentException("Update interval must be greater than 0");
    }

    public static void validatePlotWidth(int plotWidth) {
        if (plotWidth < 50)
            throw new IllegalArgumentException("Plot width must be at least 50 pixels");
    }
}
