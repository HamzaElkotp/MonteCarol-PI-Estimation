package org.MontCarolPI.ExperimentConfig;

import static org.MontCarolPI.ExperimentConfig.ExperimentConfigValidator.*;

public record ExperimentConfig(
        long totalPoints,
        int runTimes,
        String path,
        ExperimentType runType,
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
