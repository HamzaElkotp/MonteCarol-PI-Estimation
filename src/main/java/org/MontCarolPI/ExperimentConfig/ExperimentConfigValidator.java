package org.MontCarolPI.ExperimentConfig;

import org.MontCarolPI.ExperimentController.RunType;

public final class ExperimentConfigValidator {

    private ExperimentConfigValidator() {}

    public static void validateTotalPoints(long totalPoints) {
        if (totalPoints <= 0)
            throw new IllegalArgumentException("Total points must be positive");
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

    public static void validateFullConfig(ExperimentConfig config){
        validateTotalPoints(config.totalPoints());
        validateRunTypeAndThreads(config.runType(), config.threads());
        validateUpdateInterval(config.updateInterval());
    }
}
