package org.MontCarolPI.ExperimentConfig;

import org.MontCarolPI.ExperimentController.RunType;

import static org.MontCarolPI.ExperimentConfig.ExperimentConfigValidator.*;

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
