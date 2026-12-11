package org.MontCarolPI.ExperimentConfig;

import org.MontCarolPI.ExperimentController.RunType;

import static org.MontCarolPI.ExperimentConfig.ExperimentConfigValidator.*;

public record ExperimentConfig(
        long totalPoints,
        int runTimes,
        String path,
        RunType runType,
        int threads,
        double updateInterval,
        int plotWidth
) {
    public ExperimentConfig {
        validateTotalPoints(totalPoints);
        validateRunTimes(runTimes);
        validatePath(path);
        validateRunTypeAndThreads(runType, threads);
        validateUpdateInterval(updateInterval);
        validatePlotWidth(plotWidth);
        path = path.trim();
    }
}
