package org.MontCarolPI.GraphDrawer;

/**
 * Converts a coordinate in the unit square [-1, 1] into a grid cell in [0, gridSize].
 * Pure math, no state, no UI.
 */
public final class CoordinateMapper {

    public static final double MIN_VALUE = -1.0;
    public static final double MAX_VALUE = 1.0;

    private CoordinateMapper() {
    }

    public static int toGridCoordinate(double value, int gridSize) {
        if (gridSize <= 0) {
            throw new IllegalArgumentException("gridSize must be positive");
        }
        double normalised = (value - MIN_VALUE) / (MAX_VALUE - MIN_VALUE);
        int cell = (int) Math.round(normalised * gridSize);
        return Math.max(0, Math.min(gridSize, cell));
    }
}
