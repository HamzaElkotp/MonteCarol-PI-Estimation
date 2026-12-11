package org.MontCarolPI.ExpermentEngines.MonteCarlo;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.concurrent.ThreadLocalRandom;

public final class MC_Engine {
    private static final double minRange = -1;
    private static final double maxRange = 1;
    private static final BigDecimal PI = new BigDecimal("3.141592653589793238462643383279502884");
    private static final MathContext MC = MathContext.DECIMAL128;
    private static final Integer scale = 15;

    private static BigDecimal getNextBigDecima(){
        double randomDouble = ThreadLocalRandom.current().nextDouble(minRange, Math.nextUp(maxRange));
        return BigDecimal.valueOf(randomDouble).setScale(scale, RoundingMode.HALF_UP);
    }

    private MC_Engine() {}

    // Generate random Point using double
    public static Point<Double> generateDoublePoint() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return new Point<>(
                random.nextDouble(minRange, Math.nextUp(maxRange)),
                random.nextDouble(minRange, Math.nextUp(maxRange))
        );
    }

    // Generate random Point using BigDecimal
    public static Point<BigDecimal> generateBigDecimalPoint() {
        return new Point<>(getNextBigDecima(), getNextBigDecima());
    }

    // Validate Point
    public static boolean isInsideCircle(Point<? extends Number> point) {
        if (point == null || point.x() == null || point.y() == null) {
            throw new IllegalArgumentException("Point cannot be null");
        }
        if ((point.x() instanceof BigDecimal) != (point.y() instanceof BigDecimal)) {
            throw new IllegalArgumentException("Point coordinates must be of the same type");
        }
        if (point.x() instanceof BigDecimal x && point.y() instanceof BigDecimal y) {
            BigDecimal distance = x.multiply(x).add(y.multiply(y));
            return distance.compareTo(BigDecimal.ONE) <= 0;
        }
        double x = point.x().doubleValue();
        double y = point.y().doubleValue();
        return x * x + y * y <= 1.0;
    }

    // Estimate PI using long
    public static double estimatePI(long totalPoints, long insidePoints) {
        if (totalPoints <= 0 || insidePoints < 0 || insidePoints > totalPoints) {
            throw new IllegalArgumentException("Invalid point counts");
        }
        return 4.0 * insidePoints / totalPoints;
    }

    // Estimate PI using BigInteger
    public static BigDecimal estimatePI(BigInteger totalPoints, BigInteger insidePoints) {
        if (totalPoints == null || insidePoints == null
                || totalPoints.signum() <= 0
                || insidePoints.signum() < 0
                || insidePoints.compareTo(totalPoints) > 0) {
            throw new IllegalArgumentException("Invalid point counts");
        }

        return BigDecimal.valueOf(4)
                .multiply(new BigDecimal(insidePoints))
                .divide(new BigDecimal(totalPoints), MC);
    }

    // Calculate PI accuracy using double
    public static double calculateAccuracy(double estimatedPI) {
        return Math.abs(Math.PI - estimatedPI);
    }

    // Calculate PI accuracy using BigDecimal
    public static BigDecimal calculateAccuracy(BigDecimal estimatedPI) {
        if (estimatedPI == null) {
            throw new IllegalArgumentException("Estimated PI cannot be null");
        }
        return PI.subtract(estimatedPI).abs();
    }
}
