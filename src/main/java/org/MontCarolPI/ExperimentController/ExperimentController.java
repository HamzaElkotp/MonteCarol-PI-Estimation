package org.MontCarolPI.ExperimentController;

import org.MontCarolPI.ExperimentConfig.ExperimentConfig;
import org.MontCarolPI.ExperimentConfig.ExperimentConfigValidator;
import org.MontCarolPI.ExpermentEngines.EstimationResult;
import org.MontCarolPI.ExpermentEngines.Parallel.ParallelEngine;
import org.MontCarolPI.ExpermentEngines.PiEstimator;
import org.MontCarolPI.ExpermentEngines.Sequential.SequentialEngine;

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
