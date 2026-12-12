package org.MontCarolPI.ExpermentEngines.Parallel;

import org.MontCarolPI.ExpermentEngines.MonteCarlo.MC_Engine;
import org.MontCarolPI.ExpermentEngines.MonteCarlo.Point;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;

public class PiWorkerTask implements Callable<Long> {

    private final long pointsToThrow;
    private final AtomicBoolean executed = new AtomicBoolean(false);

    public PiWorkerTask(long pointsToThrow){
        if(pointsToThrow<1) {
            throw new IllegalArgumentException("Points to simulate must be positive");
        }
        this.pointsToThrow=pointsToThrow;
    }

    @Override
    public Long call(){
        if(!executed.compareAndSet(false, true)){
            throw new IllegalStateException("PiWorkerTask can only be executed once");
        }

        long hitPoints = 0;
        Point<Double> pt;
        for(long i=0; i<pointsToThrow; i++){
            pt = MC_Engine.generateDoublePoint();
            hitPoints += MC_Engine.isInsideCircle(pt) ? 1 : 0;
        }
        return hitPoints;
    }
}
