package org.MontCarolPI;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.ConsoleUI.CliCommandHandler;
import org.MontCarolPI.ConsoleUI.ConsoleUI;
import org.MontCarolPI.Estimator.ParallelEngine;
import org.MontCarolPI.Estimator.SequentialEngine;
import org.MontCarolPI.Experiment.RunType;

import java.util.Scanner;

public class Main {
    private static volatile double jitSink;

    public static void main(String[] args) throws InterruptedException {
        warmUpJit();
        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleUI ui = new ConsoleUI(scanner);
            CliCommandHandler cli = new CliCommandHandler(ui);
            cli.start();
        }
    }

    private static void warmUpJit() {
        ExperimentConfig seqConfig = new ExperimentConfig(50_000L, RunType.SEQUENTIAL, 1, 1, 16.0, false);
        int parallelThreads = Math.max(2, Runtime.getRuntime().availableProcessors());
        ExperimentConfig parConfig = new ExperimentConfig(50_000L, RunType.PARALLEL, parallelThreads, parallelThreads * 2, 16.0, false);

        SimulationListener sinkListener = batch -> {
            if (batch != null && batch.length > 0) {
                jitSink += batch[0].x();
            }
        };

        double acc = 0.0;
        for (int i = 0; i < 5; i++) {
            acc += SequentialEngine.getInstance().estimate(seqConfig, SimulationListener.NO_OP).piEstimate();
            acc += SequentialEngine.getInstance().estimate(seqConfig, sinkListener).piEstimate();
            acc += ParallelEngine.getInstance().estimate(parConfig, SimulationListener.NO_OP).piEstimate();
            acc += ParallelEngine.getInstance().estimate(parConfig, sinkListener).piEstimate();
        }
        jitSink += acc;
    }
}
