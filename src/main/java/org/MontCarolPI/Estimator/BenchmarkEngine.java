package org.MontCarolPI.Estimator;

import org.MontCarolPI.Config.BenchmarkConfig;
import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Experiment.RunType;
import org.MontCarolPI.ui.SimulationListener;
import org.MontCarolPI.Utils.WarmUpJit;

import java.util.ArrayList;
import java.util.List;

public final class BenchmarkEngine {

    private static final BenchmarkEngine INSTANCE = new BenchmarkEngine();
    private static final double MONTE_CARLO_SIGMA_CONST = Math.sqrt(Math.PI * (4.0 - Math.PI));

    private BenchmarkEngine() {}

    public static BenchmarkEngine getInstance() {
        return INSTANCE;
    }

    public BenchmarkResult runBenchmark(ExperimentConfig config) {
        BenchmarkConfig bc = config.benchmarkConfig() != null
                ? config.benchmarkConfig()
                : BenchmarkConfig.defaultFrom(config);

        if (bc.warmupIterations() > 0) {
            long warmUpPoints = Math.min(100_000L, bc.sampleSizes().get(0));
            WarmUpJit.warmUp(bc.warmupIterations(), warmUpPoints);
        }

        SequentialEngine seqEngine = SequentialEngine.getInstance();
        ParallelEngine parEngine = ParallelEngine.getInstance();

        List<BenchmarkResult.BenchmarkRow> rows = new ArrayList<>();
        List<BenchmarkResult.SampleSummary> summaries = new ArrayList<>();
        int threadsA = bc.threadCounts().get(0);
        int threadsB = bc.threadCounts().get(bc.threadCounts().size() - 1);
        EstimationResult representativeResult = null;

        for (long n : bc.sampleSizes()) {
            ExperimentConfig seqCfg = new ExperimentConfig(
                    n, RunType.SEQUENTIAL, 1, 1, config.updateInterval(), false
            );

            double seqNanosSum = 0.0;
            double seqPiSum = 0.0;
            for (int trial = 0; trial < bc.timedTrials(); trial++) {
                EstimationResult r = seqEngine.estimate(seqCfg, SimulationListener.NO_OP);
                seqNanosSum += r.elapsedNanos();
                seqPiSum += r.piEstimate();
            }
            double seqMs = (seqNanosSum / bc.timedTrials()) / 1_000_000.0;
            double seqPi = seqPiSum / bc.timedTrials();
            double seqErr = Math.abs(seqPi - Math.PI);

            double parAMs = 0.0;
            double speedupA = 0.0;
            double parBMs = 0.0;
            double speedupB = 0.0;

            for (int t : bc.threadCounts()) {
                ExperimentConfig parCfg = new ExperimentConfig(
                        n, RunType.PARALLEL, t, bc.numTasks(), config.updateInterval(), false
                );

                double parNanosSum = 0.0;
                double parPiSum = 0.0;
                for (int trial = 0; trial < bc.timedTrials(); trial++) {
                    EstimationResult r = parEngine.estimate(parCfg, SimulationListener.NO_OP);
                    parNanosSum += r.elapsedNanos();
                    parPiSum += r.piEstimate();
                    representativeResult = r;
                }

                double parMs = (parNanosSum / bc.timedTrials()) / 1_000_000.0;
                double parPi = parPiSum / bc.timedTrials();
                double parErr = Math.abs(parPi - Math.PI);
                double speedup = seqMs / Math.max(1e-6, parMs);

                double combinedSe = MONTE_CARLO_SIGMA_CONST * Math.sqrt(2.0 / ((double) n * bc.timedTrials()));
                double tolerance = Math.max(1e-5, 4.0 * combinedSe);
                boolean agreed = Math.abs(seqPi - parPi) <= tolerance;

                rows.add(new BenchmarkResult.BenchmarkRow(
                        n, t, bc.numTasks(),
                        seqPi, seqErr, seqMs,
                        parPi, parErr, parMs,
                        speedup, agreed
                ));

                if (t == threadsA) {
                    parAMs = parMs;
                    speedupA = speedup;
                }
                if (t == threadsB) {
                    parBMs = parMs;
                    speedupB = speedup;
                }
            }

            summaries.add(new BenchmarkResult.SampleSummary(
                    n,
                    seqErr,
                    seqMs,
                    Math.round(parAMs),
                    speedupA,
                    Math.round(parBMs),
                    speedupB
            ));
        }

        return new BenchmarkResult(bc, rows, summaries, threadsA, threadsB, representativeResult);
    }
}
