package org.MontCarolPI.Config;

import org.MontCarolPI.Experiment.RunType;

import static org.MontCarolPI.Config.ExperimentConfigValidator.*;

public record ExperimentConfig(
        long totalPoints,
        RunType runType,
        int threads,
        double updateInterval
) {
    public ExperimentConfig {
        validateTotalPoints(totalPoints);
        validateRunTypeAndThreads(runType, threads);
        validateUpdateInterval(updateInterval);
    }
}
