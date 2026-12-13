package org.MontCarolPI.Experiment;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Config.ExperimentConfigValidator;
import org.MontCarolPI.Estimator.EstimationResult;
import org.MontCarolPI.Estimator.ParallelEngine;
import org.MontCarolPI.Estimator.PiEstimator;
import org.MontCarolPI.Estimator.SequentialEngine;
import org.MontCarolPI.SimulationListener;
import org.MontCarolPI.Utils.ExperimentStoreUtils;

public class ExperimentController {
    private final ExperimentConfig config;

    public ExperimentController(ExperimentConfig config) {
        this(config, true);
    }

    public ExperimentController(ExperimentConfig config, boolean autoRun) {
        this.config = config;
        if (autoRun) {
            this.run(SimulationListener.NO_OP);
        }
    }

    public EstimationResult run(SimulationListener listener) {
        ExperimentConfigValidator.validateFullConfig(config);

        if (config.recordOnly()) {
            ExperimentStoreUtils.store(config);
        }

        PiEstimator estimator = switch (config.runType()) {
            case SEQUENTIAL -> SequentialEngine.getInstance();
            case PARALLEL -> ParallelEngine.getInstance();
            case BENCHMARK -> throw new UnsupportedOperationException("Benchmark runner not wired yet.");
        };

        return estimator.estimate(config, listener != null ? listener : SimulationListener.NO_OP);
    }
}
