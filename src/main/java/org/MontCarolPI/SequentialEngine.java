package org.MontCarolPI;

import static org.MontCarolPI.MC_Engine.*;
import static org.MontCarolPI.TimeUtils.sleepInterval_ThreadAlloc;

public class SequentialEngine {
    private int totalPoints;
    private double updateInterval;

    public SequentialEngine(int totalPoints, float updateInterval){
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
        double abdDiff = MC_Engine.calculateAccuracy(ePI);
        return new SeqEngineResult(ePI, abdDiff, inPoints);
    }

}
