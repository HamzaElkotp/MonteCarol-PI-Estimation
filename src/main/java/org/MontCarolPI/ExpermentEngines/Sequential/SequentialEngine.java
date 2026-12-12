package org.MontCarolPI.ExpermentEngines.Sequential;

import org.MontCarolPI.ExperimentConfig.ExperimentConfig;
import org.MontCarolPI.ExperimentConfig.ExperimentConfigValidator;
import org.MontCarolPI.ExpermentEngines.EstimationResult;
import org.MontCarolPI.ExpermentEngines.MonteCarlo.MC_Engine;
import org.MontCarolPI.ExpermentEngines.MonteCarlo.Point;
import org.MontCarolPI.ExpermentEngines.PiEstimator;
import org.MontCarolPI.TimeUtils;

public class SequentialEngine implements PiEstimator {

    private static final SequentialEngine INSTANCE = new SequentialEngine();

    public SequentialEngine(){}

    public static SequentialEngine getInstance() {return INSTANCE;}

    @Override
    public EstimationResult estimate(ExperimentConfig config){
        ExperimentConfigValidator.validateFullConfig(config);

        long hits = 0;
        final long startTime = System.nanoTime();
        Point<Double> pt;
        for(long i=0; i<config.totalPoints(); i++){
            pt = MC_Engine.generateDoublePoint();
            hits += MC_Engine.isInsideCircle(pt) ? 1 : 0;
        }
        long elapsedNanos = System.nanoTime() - startTime;
        double ePI = MC_Engine.estimatePI(config.totalPoints(), hits);
        double absError = MC_Engine.calculateAccuracy(ePI);
        return new EstimationResult(ePI, absError, hits, config.totalPoints(), elapsedNanos);
    }
}
