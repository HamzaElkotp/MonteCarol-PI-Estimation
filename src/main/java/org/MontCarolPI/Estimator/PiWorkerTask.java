package org.MontCarolPI.Estimator;

import org.MontCarolPI.Utils.MonteCarloMath;
import org.MontCarolPI.Utils.MonteCarloMath.Point;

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
        Point pt;
        for(long i=0; i<pointsToThrow; i++){
            pt = MonteCarloMath.generateDoublePoint();
            hitPoints += MonteCarloMath.isInsideCircle(pt) ? 1 : 0;
        }
        return hitPoints;
    }
}
