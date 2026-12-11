package org.MontCarolPI.GraphDrawer;

/**
 * Decides whether a point can be plotted. Kept out of the drawer so the UI
 * never contains a rule.
 */
public final class PlotValidator {

    private PlotValidator() {
    }

    public static boolean isInsideUnitSquare(double x, double y) {
        return isInRange(x) && isInRange(y);
    }

    /** True when the point falls inside the unit circle, the Monte Carlo hit test. */
    public static boolean isInsideCircle(double x, double y) {
        return x * x + y * y <= 1.0;
    }

    public static boolean isInRange(double value) {
        return Double.isFinite(value)
                && value >= CoordinateMapper.MIN_VALUE
                && value <= CoordinateMapper.MAX_VALUE;
    }
}
