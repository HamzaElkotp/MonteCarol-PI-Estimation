package org.MontCarolPI.Estimator;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Config.ExperimentConfigValidator;
import org.MontCarolPI.ui.SimulationListener;
import org.MontCarolPI.Utils.MonteCarloMath;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelEngine implements PiEstimator {

    private static final ParallelEngine INSTANCE = new ParallelEngine();
    private static final int BATCH_SIZE = 1024;

    private ParallelEngine(){}

    public static ParallelEngine getInstance() {return INSTANCE;}

    @Override
    public EstimationResult estimate(ExperimentConfig config) {
        return estimate(config, SimulationListener.NO_OP);
    }

    public EstimationResult estimate(ExperimentConfig config, SimulationListener listener){
        ExperimentConfigValidator.validateFullConfig(config);

        final long startTime = System.nanoTime();

        final long totalPoints = config.totalPoints();
        final int taskCount = (int)Math.min(config.numTasks(), totalPoints);
        final int poolSize = (int)Math.min(config.threads(), taskCount);

        final long baseTaskSize = totalPoints / taskCount;
        long rem = totalPoints % taskCount;

        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        List<PiWorkerTask> tasks = new ArrayList<>(taskCount);
        for(int i=0; i<taskCount; i++){
            long finalTaskSize = baseTaskSize;
            if(rem>0){
                finalTaskSize++; rem--;
            }
            tasks.add(new PiWorkerTask(finalTaskSize, BATCH_SIZE, listener));
        }

        long totalHitPoints=0;
        try {
            List<Future<Long>> futures = pool.invokeAll(tasks);
            for (Future<Long> future:futures) totalHitPoints += future.get();
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Parallel estimation interrupted", e);
        } catch (ExecutionException e){
            throw new IllegalStateException("Worker failed during estimation", e.getCause());
        } finally {
            pool.shutdown();
        }
        long elapsedNanos = System.nanoTime() - startTime;
        double ePI = MonteCarloMath.estimatePI(config.totalPoints(), totalHitPoints);
        double absError = MonteCarloMath.calculateAccuracy(ePI);
        return new EstimationResult(ePI, absError, totalHitPoints, totalPoints, elapsedNanos);
    }
}
