package org.MontCarolPI.ExpermentEngines;

public record EstimationResult(
        double piEstimate,
        double absError,
        long hits,
        long totalPoints,
        long elapsedNanos
) {}
