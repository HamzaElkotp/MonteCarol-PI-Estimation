package org.MontCarolPI.Experiment;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Config.ExperimentConfigValidator;
import org.MontCarolPI.Estimator.EstimationResult;
import org.MontCarolPI.Estimator.ParallelEngine;
import org.MontCarolPI.Estimator.PiEstimator;
import org.MontCarolPI.Estimator.SequentialEngine;

public class ExperimentController {
    private ExperimentConfig config;

    public ExperimentController(ExperimentConfig config){
        this.config = config;
        this.run();
    }
    private void run(){
        ExperimentConfigValidator.validateFullConfig(config);

        PiEstimator estimator = switch (config.runType()){
            case SEQUENTIAL -> SequentialEngine.getInstance();
            case PARALLEL -> ParallelEngine.getInstance();
            case BENCHMARK -> none;
            default: throw new UnsupportedOperationException("Benchmark runner not wired yet.");
        };

        EstimationResult result = estimator.estimate(config);
    }
}
