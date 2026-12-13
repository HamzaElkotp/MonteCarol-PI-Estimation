package org.MontCarolPI.Estimator;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Config.ExperimentConfigValidator;
import org.MontCarolPI.ui.SimulationListener;
import org.MontCarolPI.Utils.MonteCarloMath;
import org.MontCarolPI.Utils.MonteCarloMath.Point;

import java.util.Arrays;

public class SequentialEngine implements PiEstimator {

    private static final SequentialEngine INSTANCE = new SequentialEngine();
    private static final int BATCH_SIZE = 1024;

    private SequentialEngine(){}

    public static SequentialEngine getInstance() {return INSTANCE;}

    @Override
    public EstimationResult estimate(ExperimentConfig config){ return estimate(config, SimulationListener.NO_OP); }

    public EstimationResult estimate(ExperimentConfig config, SimulationListener listener){
        ExperimentConfigValidator.validateFullConfig(config);

        final long startTime = System.nanoTime();

        final SimulationListener activeListener = (listener != null) ? listener : SimulationListener.NO_OP;
        final boolean streamSamples = (listener != SimulationListener.NO_OP && BATCH_SIZE > 0);

        SamplePoint[] buffer = streamSamples ? new SamplePoint[BATCH_SIZE] : null;
        int bufferIndex = 0;

        final long totalPoints = config.totalPoints();
        long hitPoints = 0;

        Point pt;
        for(long i=0; i<totalPoints; i++){
            pt = MonteCarloMath.generateDoublePoint();
            boolean inside = MonteCarloMath.isInsideCircle(pt);
            if (inside) hitPoints++;

            if(streamSamples) {
                buffer[bufferIndex++] = new SamplePoint(pt.x(), pt.y(), inside);
                if (bufferIndex == BATCH_SIZE){
                    listener.onBatchReady(buffer);
                    buffer = new SamplePoint[BATCH_SIZE];
                    bufferIndex = 0;
                }
            }
        }

        if (streamSamples && bufferIndex > 0) {
            assert listener != null;
            listener.onBatchReady(Arrays.copyOf(buffer, bufferIndex));
        }

        long elapsedNanos = System.nanoTime() - startTime;
        double ePI = MonteCarloMath.estimatePI(totalPoints, hitPoints);
        double absError = MonteCarloMath.calculateAccuracy(ePI);
        return new EstimationResult(ePI, absError, hitPoints, totalPoints, elapsedNanos);
    }
}
