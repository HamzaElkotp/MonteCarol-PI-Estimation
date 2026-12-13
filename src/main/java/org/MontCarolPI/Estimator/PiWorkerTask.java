package org.MontCarolPI.Estimator;

import org.MontCarolPI.ui.SimulationListener;
import org.MontCarolPI.Utils.MonteCarloMath;
import org.MontCarolPI.Utils.MonteCarloMath.Point;

import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;

public class PiWorkerTask implements Callable<Long> {

    private final long pointsToThrow;
    private final int batchSize;
    private final SimulationListener listener;
    private final AtomicBoolean executed = new AtomicBoolean(false);

    public PiWorkerTask(long pointsToThrow, int batchSize, SimulationListener listener){
        if(pointsToThrow<1) {
            throw new IllegalArgumentException("Points to simulate must be positive");
        }
        this.pointsToThrow=pointsToThrow;
        this.batchSize = batchSize;
        this.listener = (listener != null) ? listener : SimulationListener.NO_OP;
    }

    @Override
    public Long call(){
        if(!executed.compareAndSet(false, true)){
            throw new IllegalStateException("PiWorkerTask can only be executed once");
        }

        final boolean streamSamples = (listener != SimulationListener.NO_OP && batchSize > 0);
        SamplePoint[] buffer = streamSamples ? new SamplePoint[batchSize] : null;
        int bufferIndex = 0;

        long hitPoints = 0;
        Point pt;
        for(long i=0; i<pointsToThrow; i++){
            pt = MonteCarloMath.generateDoublePoint();
            boolean inside = MonteCarloMath.isInsideCircle(pt);
            if (inside) hitPoints++;

            if(streamSamples) {
                buffer[bufferIndex++] = new SamplePoint(pt.x(), pt.y(), inside);
                if (bufferIndex == batchSize){
                    listener.onBatchReady(buffer);
                    buffer = new SamplePoint[batchSize];
                    bufferIndex = 0;
                }
            }
        }

        if (streamSamples && bufferIndex > 0) {
            listener.onBatchReady(Arrays.copyOf(buffer, bufferIndex));
        }

        return hitPoints;
    }
}
