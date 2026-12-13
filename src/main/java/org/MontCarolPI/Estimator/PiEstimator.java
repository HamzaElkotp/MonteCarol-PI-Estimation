package org.MontCarolPI.Estimator;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.ui.SimulationListener;

public interface PiEstimator {
    EstimationResult estimate(ExperimentConfig config);
    EstimationResult estimate(ExperimentConfig config, SimulationListener listener);
}