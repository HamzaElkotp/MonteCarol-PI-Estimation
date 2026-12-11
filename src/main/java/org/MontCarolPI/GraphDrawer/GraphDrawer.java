package org.MontCarolPI.GraphDrawer;

import java.util.concurrent.atomic.AtomicBoolean;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import org.MontCarolPI.Point;

/**
 * Draws the Monte Carlo unit-square graph: a black (n+3) x (n+3) window with an
 * n x n square, the inscribed circle, both axes, and one dot per plotted point.
 *
 * <p>There is only ever one window, so this is a singleton. {@link #initialize(int)}
 * is a one-time method: the second and every later call is a no-op that returns
 * {@code false} and draws nothing.</p>
 */
public enum GraphDrawer {

    INSTANCE;

    private static final double MARGIN = 1.5;
    private static final double FRAME_STROKE = 3.0;
    private static final double CIRCLE_STROKE = 3.0;
    private static final double AXIS_STROKE = 1.0;
    private static final double DOT_RADIUS = 1.0;

    private static final Color BACKGROUND_COLOUR = Color.WHITE;
    private static final Color FRAME_COLOUR = Color.BLACK;
    private static final Color CIRCLE_COLOUR = Color.BLACK;
    private static final Color AXIS_COLOUR = Color.web("#B4B4B4");
    private static final Color INSIDE_COLOUR = Color.web("#1F4FD8");
    private static final Color OUTSIDE_COLOUR = Color.web("#C0392B");

    private final AtomicBoolean initialized = new AtomicBoolean(false);

    private int gridSize;
    private GraphicsContext graphics;

    /**
     * Builds and shows the canvas. Only the first successful call has any effect.
     *
     * @param n the grid size in pixels, must be positive
     * @return true when this call drew the canvas, false when it was already drawn
     */
    public boolean initialize(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("grid size must be positive, got " + n);
        }
        if (!initialized.compareAndSet(false, true)) {
            return false;
        }
        try {
            this.gridSize = n;
            runOnFxThread(this::buildWindow);
            return true;
        } catch (RuntimeException failure) {
            initialized.set(false);
            this.gridSize = 0;
            this.graphics = null;
            throw failure;
        }
    }

    public boolean isInitialized() {
        return initialized.get();
    }

    /**
     * Plots one point of the [-1, 1] plane. Points outside the unit square are
     * ignored. Safe to call from any thread, including the worker threads that
     * generate the random points.
     */
    public void plot(Point<? extends Number> point) {
        if (point == null) {
            return;
        }
        if (!initialized.get()) {
            throw new IllegalStateException("initialize() must be called before plot()");
        }

        double x = point.x().doubleValue();
        double y = point.y().doubleValue();
        if (!PlotValidator.isInsideUnitSquare(x, y)) {
            return;
        }

        int column = CoordinateMapper.toGridCoordinate(x, gridSize);
        int row = CoordinateMapper.toGridCoordinate(y, gridSize);
        Color colour = PlotValidator.isInsideCircle(x, y) ? INSIDE_COLOUR : OUTSIDE_COLOUR;
        runOnFxThread(() -> drawDot(column, row, colour));
    }

    private void buildWindow() {
        int side = gridSize + 3;
        Canvas canvas = new Canvas(side, side);
        graphics = canvas.getGraphicsContext2D();

        drawBackground(canvas);
        drawSquare();
        drawCircle();
        drawAxes();

        Pane root = new Pane(canvas);
        Stage stage = new Stage();
        stage.setTitle("Monte Carlo - pi");
        stage.setScene(new Scene(root, side, side));
        stage.setResizable(false);
        stage.show();
    }

    private void drawBackground(Canvas canvas) {
        graphics.setFill(BACKGROUND_COLOUR);
        graphics.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    private void drawSquare() {
        graphics.setStroke(FRAME_COLOUR);
        graphics.setLineWidth(FRAME_STROKE);
        graphics.strokeRect(MARGIN, MARGIN, gridSize, gridSize);
    }

    private void drawCircle() {
        double radius = gridSize / 2.0;
        double centre = MARGIN + radius;
        graphics.setStroke(CIRCLE_COLOUR);
        graphics.setLineWidth(CIRCLE_STROKE);
        graphics.strokeOval(centre - radius, centre - radius, radius * 2, radius * 2);
    }

    private void drawAxes() {
        double centre = MARGIN + gridSize / 2.0;
        graphics.setStroke(AXIS_COLOUR);
        graphics.setLineWidth(AXIS_STROKE);
        graphics.strokeLine(MARGIN, centre, MARGIN + gridSize, centre);
        graphics.strokeLine(centre, MARGIN, centre, MARGIN + gridSize);
    }

    private void drawDot(int column, int row, Color colour) {
        double pixelX = MARGIN + column;
        double pixelY = MARGIN + (gridSize - row);
        graphics.setFill(colour);
        graphics.fillOval(pixelX - DOT_RADIUS, pixelY - DOT_RADIUS, DOT_RADIUS * 2, DOT_RADIUS * 2);
    }

    private static void runOnFxThread(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }
        try {
            Platform.runLater(action);
        } catch (IllegalStateException toolkitNotRunning) {
            Platform.startup(action);
        }
    }
}
