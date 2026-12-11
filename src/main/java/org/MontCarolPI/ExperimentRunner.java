package org.MontCarolPI;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import javafx.application.Platform;

import org.MontCarolPI.ExperimentConfig.ExperimentConfig;
import org.MontCarolPI.ExperimentConfig.ExperimentType;
import org.MontCarolPI.GraphDrawer.ConvergenceChart;
import org.MontCarolPI.GraphDrawer.GraphDrawer;

/**
 * Runs the Monte Carlo experiment described by an {@link ExperimentConfig}.
 *
 * <p>The engine produces the points and counts the hits, the drawer shows one
 * dot per point, and the chart shows how the estimate settles on pi as the
 * total grows. This class only wires the three of them together and prints the
 * numbers the report needs.</p>
 */
public final class ExperimentRunner {

    private static final AtomicBoolean FX_STARTED = new AtomicBoolean(false);

    /** How many dots the graph draws, however many points the run makes. */
    private static final int PLOT_BUDGET = 10_000;

    private final ExperimentConfig config;

    private final AtomicLong pointsSoFar = new AtomicLong();
    private final AtomicLong insideSoFar = new AtomicLong();

    private long nextSample = 1;
    private long sampleStep = 1;

    public ExperimentRunner(ExperimentConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config cannot be null");
        }
        this.config = config;
    }

    public void run() throws InterruptedException {
        startJavaFx();

        GraphDrawer drawer = GraphDrawer.INSTANCE;
        ConvergenceChart chart = ConvergenceChart.INSTANCE;

        drawer.initialize(config.plotWidth());

        long lastPoints = Math.max(2L, (long) config.totalPoints() * config.runTimes());
        if (!chart.initialize(1, lastPoints)) {
            chart.clearSamples();
        }

        System.out.println();
        System.out.printf(Locale.ROOT,
                "Running %d x %d points, %s with %d thread(s)%n",
                config.runTimes(), config.totalPoints(),
                config.runType(), config.threads());

        List<RunResult> results = new ArrayList<>();
        for (int run = 1; run <= config.runTimes(); run++) {
            results.add(runOnce(run));
        }

        printReport(results);
        drawSample();
    }

    private RunResult runOnce(int runNumber) throws InterruptedException {
        int total = config.totalPoints();
        long startedAt = System.nanoTime();

        long inside = (config.runType() == ExperimentType.SEQUENTIAL)
                ? generate(total)
                : generateInParallel(total);

        long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000L;
        double estimate = MC_Engine.estimatePI(total, inside);
        double error = MC_Engine.calculateAccuracy(estimate);

        System.out.printf(Locale.ROOT,
                "Run %d/%d   points=%d   inside=%d   pi=%.6f   error=%.6f   time=%d ms%n",
                runNumber, config.runTimes(), total, inside, estimate, error, elapsedMillis);

        return new RunResult(runNumber, total, inside, estimate, error, elapsedMillis);
    }

    private long generateInParallel(int total) throws InterruptedException {
        int threads = Math.max(2, config.threads());
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<Long>> workers = new ArrayList<>(threads);
        try {
            int perThread = total / threads;
            int remainder = total % threads;
            for (int i = 0; i < threads; i++) {
                int share = perThread + (i < remainder ? 1 : 0);
                workers.add(pool.submit(() -> generate(share)));
            }
            long inside = 0;
            for (Future<Long> worker : workers) {
                inside += worker.get();
            }
            return inside;
        } catch (ExecutionException failure) {
            throw new IllegalStateException("a worker thread failed", failure.getCause());
        } finally {
            pool.shutdownNow();
        }
    }

    private long generate(int count) {
        long inside = 0;
        for (int i = 0; i < count; i++) {
            Point<Double> point = MC_Engine.generateDoublePoint();
            boolean hit = MC_Engine.isInsideCircle(point);
            if (hit) {
                inside++;
            }
            record(hit);
        }
        return inside;
    }

    /** Counts one point and feeds the chart whenever a new sample is due. */
    private void record(boolean hit) {
        long total = pointsSoFar.incrementAndGet();
        long inside = hit ? insideSoFar.incrementAndGet() : insideSoFar.get();
        if (total < nextSample) {
            return;
        }
        synchronized (this) {
            if (total < nextSample) {
                return;
            }
            nextSample = advance(nextSample);
        }
        ConvergenceChart.INSTANCE.addSample(total, MC_Engine.estimatePI(total, inside));
    }

    /** Next total to sample at: every step inside a decade, then a wider step. */
    private long advance(long current) {
        long next = current + sampleStep;
        if (next >= sampleStep * 10) {
            sampleStep *= 10;
        }
        return next;
    }

    /**
     * Fills the graph with one fresh sample of the configured size. When the run
     * is larger than the plot budget only every stride-th point is drawn, so the
     * picture stays the same while the run stays fast.
     */
    private void drawSample() {
        int total = config.totalPoints();
        int stride = Math.max(1, total / PLOT_BUDGET);
        int drawn = 0;
        for (int i = 0; i < total; i++) {
            Point<Double> point = MC_Engine.generateDoublePoint();
            if (i % stride == 0) {
                GraphDrawer.INSTANCE.plot(point);
                drawn++;
            }
        }
        System.out.printf(Locale.ROOT, "Graph shows %d of %d points.%n", drawn, total);
    }

    private void printReport(List<RunResult> results) {
        double meanEstimate = results.stream().mapToDouble(RunResult::estimate).average().orElse(0);
        double meanError = results.stream().mapToDouble(RunResult::error).average().orElse(0);
        double meanMillis = results.stream().mapToLong(RunResult::elapsedMillis).average().orElse(0);

        System.out.println();
        System.out.println("---------------- RESULT ----------------");
        System.out.printf(Locale.ROOT, "Runs            : %d%n", results.size());
        System.out.printf(Locale.ROOT, "Points per run  : %d%n", config.totalPoints());
        System.out.printf(Locale.ROOT, "Mean estimate   : %.6f%n", meanEstimate);
        System.out.printf(Locale.ROOT, "Mean error      : %.6f%n", meanError);
        System.out.printf(Locale.ROOT, "Mean time       : %.1f ms%n", meanMillis);
        System.out.println("----------------------------------------");
        System.out.println();
    }

    private static void startJavaFx() {
        if (!FX_STARTED.compareAndSet(false, true)) {
            return;
        }
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException alreadyRunning) {
            // the toolkit was already started by an earlier experiment
        }
    }

    private record RunResult(int runNumber, int points, long inside,
                             double estimate, double error, long elapsedMillis) { }
}
