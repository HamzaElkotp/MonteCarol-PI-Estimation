package org.MontCarolPI.Estimator;

import org.MontCarolPI.Config.BenchmarkConfig;

import java.util.List;

public record BenchmarkResult(
        BenchmarkConfig config,
        List<BenchmarkRow> rows,
        List<SampleSummary> sampleSummaries,
        int threadsA,
        int threadsB,
        EstimationResult representativeResult
) {
    public record BenchmarkRow(
            long samples,
            int threads,
            int numTasks,
            double seqPi,
            double seqErr,
            double seqMs,
            double parPi,
            double parErr,
            double parMs,
            double speedup,
            boolean statisticallyAgreed
    ) {}

    public record SampleSummary(
            long samples,
            double seqErr,
            double seqMs,
            long parAMs,
            double speedupA,
            long parBMs,
            double speedupB
    ) {}

    public boolean allAgreed() {
        return rows.stream().allMatch(BenchmarkRow::statisticallyAgreed);
    }
}
