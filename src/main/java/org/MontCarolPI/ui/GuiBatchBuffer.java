package org.MontCarolPI.ui;

import org.MontCarolPI.Estimator.SamplePoint;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class GuiBatchBuffer implements SimulationListener {

    private final BlockingQueue<SamplePoint[]> queue;
    private final boolean dropWhenFull;

    public GuiBatchBuffer(int maxQueuedBatches, boolean dropWhenFull) {
        this.queue = new ArrayBlockingQueue<>(maxQueuedBatches);
        this.dropWhenFull = dropWhenFull;
    }

    @Override
    public void onBatchReady(SamplePoint[] batch) {
        if (dropWhenFull) {
            // Non-blocking: drops excess visual batches if GUI is behind; math remains 100% accurate
            queue.offer(batch);
        } else {
            // Blocking backpressure: pauses worker thread until GUI drains space
            try {
                queue.put(batch);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public List<SamplePoint[]> drainAvailable(int maxBatchesPerFrame) {
        if (maxBatchesPerFrame <= 0) {
            return List.of();
        }
        List<SamplePoint[]> drained = new ArrayList<>(Math.min(maxBatchesPerFrame, queue.size()));
        queue.drainTo(drained, maxBatchesPerFrame);
        return drained;
    }
}