package org.MontCarolPI.ui;

import org.MontCarolPI.Estimator.SamplePoint;

@FunctionalInterface
public interface SimulationListener {
    SimulationListener NO_OP = batch -> {};

    void onBatchReady(SamplePoint[] batch);
}