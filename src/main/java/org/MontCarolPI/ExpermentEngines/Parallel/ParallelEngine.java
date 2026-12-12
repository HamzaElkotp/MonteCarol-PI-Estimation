package org.MontCarolPI.ExpermentEngines.Parallel;

import org.MontCarolPI.ExperimentConfig.ExperimentConfig;
import org.MontCarolPI.ExperimentConfig.ExperimentConfigValidator;
import org.MontCarolPI.ExpermentEngines.EstimationResult;
import org.MontCarolPI.ExpermentEngines.MonteCarlo.MC_Engine;
import org.MontCarolPI.ExpermentEngines.MonteCarlo.Point;
import org.MontCarolPI.ExpermentEngines.PiEstimator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelEngine implements PiEstimator {

    private static final ParallelEngine INSTANCE = new ParallelEngine();

    private ParallelEngine(){}

    public static ParallelEngine getInstance() {return INSTANCE;}

    @Override
    public EstimationResult estimate(ExperimentConfig config){
        ExperimentConfigValidator.validateFullConfig(config);

        final long startTime = System.nanoTime();

        final long totalPoints = config.totalPoints();
        final int workers = (int)Math.min(config.threads(), totalPoints);

        final long taskSize = totalPoints / workers;
        long rem = totalPoints % workers;

        ExecutorService pool = Executors.newFixedThreadPool(workers);
        List<PiWorkerTask> tasks = new ArrayList<>(workers);
        for(int i=0; i<workers; i++){
            long finalTaskSize = taskSize;
            if(rem>0){
                finalTaskSize++; rem--;
            }
            tasks.add(new PiWorkerTask(finalTaskSize));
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
            pool.shutdownNow();
        }
        long elapsedNanos = System.nanoTime() - startTime;
        double ePI = MC_Engine.estimatePI(config.totalPoints(), totalHitPoints);
        double absError = MC_Engine.calculateAccuracy(ePI);
        return new EstimationResult(ePI, absError, totalHitPoints, totalPoints, elapsedNanos);
    }
}
