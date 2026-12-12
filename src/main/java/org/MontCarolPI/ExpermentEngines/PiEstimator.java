package org.MontCarolPI.ExpermentEngines;

import org.MontCarolPI.ExperimentConfig.ExperimentConfig;

public interface PiEstimator {
    EstimationResult estimate(ExperimentConfig config);
}