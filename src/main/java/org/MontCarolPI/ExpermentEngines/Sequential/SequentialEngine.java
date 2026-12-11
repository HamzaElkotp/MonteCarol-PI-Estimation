package org.MontCarolPI.ExpermentEngines.Sequential;

import org.MontCarolPI.ExpermentEngines.MonteCarlo.MC_Engine;
import org.MontCarolPI.ExpermentEngines.MonteCarlo.Point;
import org.MontCarolPI.TimeUtils;

public class SequentialEngine {
    private long totalPoints;
    private double updateInterval;

    public SequentialEngine(long totalPoints, double updateInterval){
        this.totalPoints = totalPoints;
        this.updateInterval = updateInterval;
    }

    public SeqEngineResult run() {
        int inPoints = 0;
        for(int i=0; i<totalPoints; i++){
            Point<Double> pt = MC_Engine.generateDoublePoint();
            inPoints += MC_Engine.isInsideCircle(pt) ? 1 : 0;
            // update the plot
            try{
                TimeUtils.sleepInterval_ThreadAlloc(updateInterval);
            } catch (InterruptedException e){
                System.out.println("Could not sleep the thread. Maybe it drank some coffee (≧▽≦)");
            }
        }
        double ePI = MC_Engine.estimatePI(totalPoints, inPoints);
        double absDiff = MC_Engine.calculateAccuracy(ePI);
        System.out.println(ePI + ""+absDiff);
        return new SeqEngineResult(ePI, absDiff, inPoints);
    }
}
