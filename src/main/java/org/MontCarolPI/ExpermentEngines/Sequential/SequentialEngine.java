package org.MontCarolPI.ExpermentEngines.Sequential;

import org.MontCarolPI.ExpermentEngines.EstimationResult;
import org.MontCarolPI.ExpermentEngines.MonteCarlo.MC_Engine;
import org.MontCarolPI.ExpermentEngines.MonteCarlo.Point;
import org.MontCarolPI.TimeUtils;

public class SequentialEngine {
    private long totalPoints;
    private double updateInterval;

    public SequentialEngine(long totalPoints){
        this.totalPoints = totalPoints;
        this.updateInterval = updateInterval;
    }

    public EstimationResult run() {
        long hits = 0;
        long startTime = System.nanoTime();
        for(int i=0; i<totalPoints; i++){
            Point<Double> pt = MC_Engine.generateDoublePoint();
            hits += MC_Engine.isInsideCircle(pt) ? 1 : 0;
            // update the plot
            try{
                TimeUtils.sleepInterval_ThreadAlloc(updateInterval);
            } catch (InterruptedException e){
                System.out.println("Could not sleep the thread. Maybe it drank some coffee (≧▽≦)");
            }
        }
        long elapsedNanos = System.nanoTime() - startTime;
        double ePI = MC_Engine.estimatePI(totalPoints, hits);
        double absError = MC_Engine.calculateAccuracy(ePI);
        return new EstimationResult(ePI, absError, hits, totalPoints, elapsedNanos);
    }
}
