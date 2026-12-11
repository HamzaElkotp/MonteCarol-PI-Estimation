package org.MontCarolPI;

import org.MontCarolPI.MC_Engine.*;

public class Sequential_Engine {
    private int totalPoints;
    private float updateInterval;

    public Sequential_Engine(int totalPoints, float updateInterval){
        this.totalPoints = totalPoints;
        this.updateInterval = updateInterval;
    }

    public SeqEngineResult run(){
        int inPoints = 0;
        for(int i=0; i<totalPoints; i++){
            Point<Double> pt = MC_Engine.generateDoublePoint();
            inPoints += MC_Engine.isInsideCircle(pt) ? 1 : 0;
            // update the plot
            // Sleep
        }
        double ePI = MC_Engine.estimatePI(totalPoints, inPoints);
        double abdDiff = MC_Engine.calculateAccuracy(ePI);
        return new SeqEngineResult(ePI, abdDiff, inPoints);
    }

}
