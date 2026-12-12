package org.MontCarolPI.Estimator;

import org.MontCarolPI.Config.ExperimentConfig;

public interface PiEstimator {
    EstimationResult estimate(ExperimentConfig config);
}