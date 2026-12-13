package org.MontCarolPI.Config;

import org.MontCarolPI.Experiment.RunType;

public final class ExperimentConfigValidator {

    private ExperimentConfigValidator() {}

    public static void validateTotalPoints(long totalPoints) {
        if (totalPoints <= 0)
            throw new IllegalArgumentException("Total points must be positive");
    }

    public static void validateThread(int threads) {
        if (threads < 1)
            throw new IllegalArgumentException("threads must be at least 1.");
    }

    public static void validateNumTasks(int numTasks) {
        if (numTasks < 1)
            throw new IllegalArgumentException("numTasks must be at least 1.");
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
        validateThread(config.threads());
        validateNumTasks(config.numTasks());
        validateRunTypeAndThreads(config.runType(), config.threads());
        validateUpdateInterval(config.updateInterval());
        if (config.runType() == RunType.BENCHMARK && config.benchmarkConfig() != null) {
            validateBenchmarkConfig(config.benchmarkConfig());
        }
    }

    public static void validateBenchmarkConfig(BenchmarkConfig benchmarkConfig) {
        if (benchmarkConfig == null) {
            throw new IllegalArgumentException("BenchmarkConfig cannot be null");
        }
        if (benchmarkConfig.sampleSizes() == null || benchmarkConfig.sampleSizes().isEmpty()) {
            throw new IllegalArgumentException("Sample sizes cannot be empty");
        }
        if (benchmarkConfig.threadCounts() == null || benchmarkConfig.threadCounts().size() < 2) {
            throw new IllegalArgumentException("At least 2 distinct thread counts are required");
        }
        validateNumTasks(benchmarkConfig.numTasks());
        if (benchmarkConfig.warmupIterations() < 0) {
            throw new IllegalArgumentException("Warm-up iterations cannot be negative");
        }
        if (benchmarkConfig.timedTrials() < 1) {
            throw new IllegalArgumentException("Timed trials must be at least 1");
        }
    }
}
