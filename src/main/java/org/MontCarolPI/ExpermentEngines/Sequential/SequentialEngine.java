package org.MontCarolPI.ExpermentEngines.Sequential;

import org.MontCarolPI.ExperimentConfig.ExperimentConfig;
import org.MontCarolPI.ExpermentEngines.EstimationResult;
import org.MontCarolPI.ExpermentEngines.MonteCarlo.MC_Engine;
import org.MontCarolPI.ExpermentEngines.MonteCarlo.Point;
import org.MontCarolPI.ExpermentEngines.PiEstimator;
import org.MontCarolPI.TimeUtils;

public class SequentialEngine implements PiEstimator {

    @Override
    public EstimationResult estimate(ExperimentConfig config){
        long hits = 0;
        long startTime = System.nanoTime();
        Point<Double> pt;
        for(long i=0; i<config.totalPoints(); i++){
            pt = MC_Engine.generateDoublePoint();
            hits += MC_Engine.isInsideCircle(pt) ? 1 : 0;
            // update the plot
//            try{
//                TimeUtils.sleepInterval_ThreadAlloc(updateInterval);
//            } catch (InterruptedException e){
//                System.out.println("Could not sleep the thread. Maybe it drank some coffee (≧▽≦)");
//            }
        }
        long elapsedNanos = System.nanoTime() - startTime;
        double ePI = MC_Engine.estimatePI(config.totalPoints(), hits);
        double absError = MC_Engine.calculateAccuracy(ePI);
        return new EstimationResult(ePI, absError, hits, config.totalPoints(), elapsedNanos);
    }
}
