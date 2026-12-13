package org.MontCarolPI.Config;

import java.util.List;

public record BenchmarkConfig(
        List<Long> sampleSizes,
        List<Integer> threadCounts,
        int numTasks,
        int warmupIterations,
        int timedTrials
) {
    public BenchmarkConfig {
        if (sampleSizes == null || sampleSizes.isEmpty()) {
            throw new IllegalArgumentException("Sample sizes cannot be empty.");
        }
        for (Long n : sampleSizes) {
            if (n == null || n <= 0) {
                throw new IllegalArgumentException("Each sample size must be positive.");
            }
        }

        if (threadCounts == null || threadCounts.size() < 2) {
            throw new IllegalArgumentException("At least 2 distinct thread counts are required for benchmark.");
        }
        for (Integer t : threadCounts) {
            if (t == null || t < 2) {
                throw new IllegalArgumentException("Each benchmark thread count must be at least 2.");
            }
        }
        if (threadCounts.stream().distinct().count() < 2) {
            throw new IllegalArgumentException("Thread counts must contain at least 2 distinct values.");
        }

        if (numTasks < 1) {
            throw new IllegalArgumentException("numTasks must be at least 1.");
        }
        if (warmupIterations < 0) {
            throw new IllegalArgumentException("Warm-up iterations cannot be negative.");
        }
        if (timedTrials < 1) {
            throw new IllegalArgumentException("Timed trials must be at least 1.");
        }

        sampleSizes = sampleSizes.stream().distinct().sorted().toList();
        threadCounts = threadCounts.stream().distinct().sorted().toList();
    }

    public static BenchmarkConfig defaultFrom(ExperimentConfig config) {
        long maxN = Math.max(100_000L, config.totalPoints());
        long midN = Math.max(10_000L, maxN / 10L);
        long minN = Math.max(1_000L, maxN / 100L);

        List<Long> samples = List.of(minN, midN, maxN).stream().distinct().sorted().toList();
        int tMax = Math.max(4, config.threads());
        int tMin = 2;
        List<Integer> threads = (tMin == tMax) ? List.of(2, 4) : List.of(tMin, tMax);

        return new BenchmarkConfig(samples, threads, Math.max(1, config.numTasks()), 3, 3);
    }
}
