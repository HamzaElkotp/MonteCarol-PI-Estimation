package org.MontCarolPI.Experiment;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Config.ExperimentConfigValidator;
import org.MontCarolPI.Estimator.BenchmarkEngine;
import org.MontCarolPI.Estimator.BenchmarkResult;
import org.MontCarolPI.Estimator.EstimationResult;
import org.MontCarolPI.Estimator.ParallelEngine;
import org.MontCarolPI.Estimator.SequentialEngine;
import org.MontCarolPI.ui.SimulationListener;
import org.MontCarolPI.Utils.ExperimentStoreUtils;

public class ExperimentController {
    private final ExperimentConfig config;
    private BenchmarkResult lastBenchmarkResult;

    public ExperimentController(ExperimentConfig config) {
        this(config, true);
    }

    public ExperimentController(ExperimentConfig config, boolean autoRun) {
        this.config = config;
        if (autoRun) {
            this.run(SimulationListener.NO_OP);
        }
    }

    public BenchmarkResult getLastBenchmarkResult() {
        return lastBenchmarkResult;
    }

    public EstimationResult run(SimulationListener listener) {
        ExperimentConfigValidator.validateFullConfig(config);
        this.lastBenchmarkResult = null;

        if (config.recordOnly()) {
            ExperimentStoreUtils.store(config);
        }

        SimulationListener effectiveListener = listener != null ? listener : SimulationListener.NO_OP;
        return switch (config.runType()) {
            case SEQUENTIAL -> SequentialEngine.getInstance().estimate(config, effectiveListener);
            case PARALLEL -> ParallelEngine.getInstance().estimate(config, effectiveListener);
            case BENCHMARK -> {
                BenchmarkResult result = BenchmarkEngine.getInstance().runBenchmark(config);
                this.lastBenchmarkResult = result;
                yield result.representativeResult();
            }
        };
    }
}
