package org.MontCarolPI.Utils;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Estimator.ParallelEngine;
import org.MontCarolPI.Estimator.SequentialEngine;
import org.MontCarolPI.Experiment.RunType;
import org.MontCarolPI.ui.SimulationListener;

public final class WarmUpJit {
    private static final int DEFAULT_ITERATIONS = 5;
    private static final long DEFAULT_POINTS = 50_000L;

    private static volatile double jitSink;

    private WarmUpJit() {}

    public static void warmUp() {
        warmUp(DEFAULT_ITERATIONS, DEFAULT_POINTS);
    }

    public static void warmUp(int iterations, long pointsPerIteration) {
        if (iterations <= 0 || pointsPerIteration <= 0) {
            return;
        }

        ExperimentConfig seqConfig = new ExperimentConfig(pointsPerIteration, RunType.SEQUENTIAL, 1, 1, 16.0, false);
        int parallelThreads = Math.max(2, Runtime.getRuntime().availableProcessors());
        ExperimentConfig parConfig = new ExperimentConfig(pointsPerIteration, RunType.PARALLEL, parallelThreads, parallelThreads * 2, 16.0, false);

        SimulationListener sinkListener = batch -> {
            if (batch != null && batch.length > 0) {
                jitSink += batch[0].x();
            }
        };

        double acc = 0.0;
        for (int i = 0; i < iterations; i++) {
            acc += SequentialEngine.getInstance().estimate(seqConfig, SimulationListener.NO_OP).piEstimate();
            acc += SequentialEngine.getInstance().estimate(seqConfig, sinkListener).piEstimate();
            acc += ParallelEngine.getInstance().estimate(parConfig, SimulationListener.NO_OP).piEstimate();
            acc += ParallelEngine.getInstance().estimate(parConfig, sinkListener).piEstimate();
        }
        jitSink += acc;
    }
}
