package org.MontCarolPI.Config;

import org.MontCarolPI.Experiment.RunType;

import static org.MontCarolPI.Config.ExperimentConfigValidator.*;

public record ExperimentConfig(
        long totalPoints,
        RunType runType,
        int threads,
        int numTasks,
        double updateInterval,
        boolean recordOnly
) {
    public ExperimentConfig {
        validateFullConfig(this);
    }
}
