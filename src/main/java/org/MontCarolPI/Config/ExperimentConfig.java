package org.MontCarolPI.Config;

import org.MontCarolPI.Experiment.RunType;

import static org.MontCarolPI.Config.ExperimentConfigValidator.*;

public record ExperimentConfig(
        long totalPoints,
        RunType runType,
        int threads,
        int numTasks,
        double updateInterval,
        boolean recordOnly,
        BenchmarkConfig benchmarkConfig
) {
    public ExperimentConfig(
            long totalPoints,
            RunType runType,
            int threads,
            int numTasks,
            double updateInterval,
            boolean recordOnly
    ) {
        this(totalPoints, runType, threads, numTasks, updateInterval, recordOnly, null);
    }

    public ExperimentConfig {
        validateTotalPoints(totalPoints);
        validateThread(threads);
        validateNumTasks(numTasks);
        validateRunTypeAndThreads(runType, threads);
        validateUpdateInterval(updateInterval);
    }
}
