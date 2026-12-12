package org.MontCarolPI.Utils;

import java.util.concurrent.ThreadLocalRandom;

public final class MonteCarloMath {
    public record Point(Double x, Double y) {}

    private static final double minRange = -1;
    private static final double maxRange = 1;

    private MonteCarloMath() {}

    // Generate random Point using double
    public static Point generateDoublePoint() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return new Point(
                random.nextDouble(minRange, Math.nextUp(maxRange)),
                random.nextDouble(minRange, Math.nextUp(maxRange))
        );
    }

    // Validate Point
    public static boolean isInsideCircle(Point point) {
        if (point == null || point.x() == null || point.y() == null) {
            throw new IllegalArgumentException("Point cannot be null");
        }
        double x = point.x();
        double y = point.y();
        return x * x + y * y <= 1.0;
    }

    // Estimate PI using long
    public static double estimatePI(long totalPoints, long insidePoints) {
        if (totalPoints <= 0 || insidePoints < 0 || insidePoints > totalPoints) {
            throw new IllegalArgumentException("Invalid point counts");
        }
        return 4.0 * insidePoints / totalPoints;
    }

    // Calculate PI accuracy using double
    public static double calculateAccuracy(double estimatedPI) {
        return Math.abs(Math.PI - estimatedPI);
    }
}
