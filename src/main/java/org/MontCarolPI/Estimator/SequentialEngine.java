package org.MontCarolPI.Estimator;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Config.ExperimentConfigValidator;
import org.MontCarolPI.Utils.MonteCarloMath;
import org.MontCarolPI.Utils.MonteCarloMath.Point;

public class SequentialEngine implements PiEstimator {

    private static final SequentialEngine INSTANCE = new SequentialEngine();

    public SequentialEngine(){}

    public static SequentialEngine getInstance() {return INSTANCE;}

    @Override
    public EstimationResult estimate(ExperimentConfig config){
        ExperimentConfigValidator.validateFullConfig(config);

        long hits = 0;
        final long startTime = System.nanoTime();
        Point pt;
        for(long i=0; i<config.totalPoints(); i++){
            pt = MonteCarloMath.generateDoublePoint();
            hits += MonteCarloMath.isInsideCircle(pt) ? 1 : 0;
        }
        long elapsedNanos = System.nanoTime() - startTime;
        double ePI = MonteCarloMath.estimatePI(config.totalPoints(), hits);
        double absError = MonteCarloMath.calculateAccuracy(ePI);
        return new EstimationResult(ePI, absError, hits, config.totalPoints(), elapsedNanos);
    }
}
