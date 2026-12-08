
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.concurrent.ThreadLocalRandom;

public final class MC_Engine {

    private static final BigDecimal PI =
            new BigDecimal("3.141592653589793238462643383279502884");

    private static final MathContext MC = MathContext.DECIMAL128;

    private MC_Engine() {
    }

    public record Point<T extends Number>(T x, T y) {
    }

    // Generate random Point using double
    public static Point<Double> generatePoint() {

        ThreadLocalRandom random = ThreadLocalRandom.current();

        double x = random.nextDouble(-1.0, 1.0);
        double y = random.nextDouble(-1.0, 1.0);

        return new Point<>(x, y);
    }

    // Generate random Point using BigDecimal
    public static Point<BigDecimal> generatePoint(int scale) {

        if (scale < 1 || scale > 15) {
            throw new IllegalArgumentException(
                    "Scale must be between 1 and 15"
            );
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();

        long factor = (long) Math.pow(10, scale);

        BigDecimal divisor = BigDecimal.valueOf(factor);

        BigDecimal x = BigDecimal.valueOf(
                random.nextLong(0, 2 * factor)
        ).divide(divisor).subtract(BigDecimal.ONE);

        BigDecimal y = BigDecimal.valueOf(
                random.nextLong(0, 2 * factor)
        ).divide(divisor).subtract(BigDecimal.ONE);

        return new Point<>(x, y);
    }

    // Validate Point
    public static boolean isInsideCircle(Point<? extends Number> point) {

        if (point == null || point.x() == null || point.y() == null) {
            throw new IllegalArgumentException("Point cannot be null");
        }

        if (point.x() instanceof BigDecimal
                && point.y() instanceof BigDecimal) {

            BigDecimal x = (BigDecimal) point.x();
            BigDecimal y = (BigDecimal) point.y();

            BigDecimal distance = x.multiply(x)
                    .add(y.multiply(y));

            return distance.compareTo(BigDecimal.ONE) <= 0;
        }

        double x = point.x().doubleValue();
        double y = point.y().doubleValue();

        return x * x + y * y <= 1.0;
    }

    // Estimate PI using long
    public static double estimatePI(long totalPoints, long insidePoints) {

        if (totalPoints <= 0 || insidePoints < 0
                || insidePoints > totalPoints) {
            throw new IllegalArgumentException("Invalid point counts");
        }

        return 4.0 * insidePoints / totalPoints;
    }

    // Estimate PI using BigInteger
    public static BigDecimal estimatePI(
            BigInteger totalPoints, BigInteger insidePoints) {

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
            throw new IllegalArgumentException(
                    "Estimated PI cannot be null"
            );
        }

        return PI.subtract(estimatedPI).abs();
    }
}
