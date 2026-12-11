package org.MontCarolPI.GraphDrawer;

import java.util.concurrent.atomic.AtomicBoolean;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
 * Convergence chart: the running estimate of pi against the number of points
 * already generated, on a logarithmic x axis, with the real value of pi drawn
 * as a dashed reference line.
 *
 * <p>One window only, so this is a singleton. {@link #initialize(long, long)}
 * is a one-time method; later calls do nothing and return {@code false}.</p>
 */
public enum ConvergenceChart {

    INSTANCE;

    private static final String ESTIMATE_STYLE = "-fx-stroke: #1F4FD8; -fx-stroke-width: 2px;";
    private static final String PI_LINE_STYLE =
            "-fx-stroke: #808080; -fx-stroke-dash-array: 12 8; -fx-stroke-width: 1.5px;";

    private final AtomicBoolean initialized = new AtomicBoolean(false);

    private LineChart<Number, Number> chart;
    private XYChart.Series<Number, Number> estimateSeries;
    private XYChart.Series<Number, Number> piSeries;
    private long firstPoints;
    private long lastPoints;

    /**
     * Builds and shows the chart.
     *
     * @param firstPoints smallest number of points that will be plotted, must be positive
     * @param lastPoints  largest number of points that will be plotted, must be greater than firstPoints
     * @return true when this call drew the chart, false when it was already drawn
     */
    public boolean initialize(long firstPoints, long lastPoints) {
        if (firstPoints <= 0 || lastPoints <= firstPoints) {
            throw new IllegalArgumentException(
                    "need 0 < firstPoints < lastPoints, got " + firstPoints + " and " + lastPoints);
        }
        if (!initialized.compareAndSet(false, true)) {
            return false;
        }
        try {
            this.firstPoints = firstPoints;
            this.lastPoints = lastPoints;
            runOnFxThread(this::buildWindow);
            return true;
        } catch (RuntimeException failure) {
            initialized.set(false);
            this.chart = null;
            this.estimateSeries = null;
            this.piSeries = null;
            throw failure;
        }
    }

    public boolean isInitialized() {
        return initialized.get();
    }

    /**
     * Adds one point to the curve. Safe to call from any thread, including the
     * worker threads that generate the random points.
     *
     * @param points   total points generated so far, must be positive
     * @param estimate the estimate of pi at that moment
     */
    public void addSample(long points, double estimate) {
        if (!initialized.get()) {
            throw new IllegalStateException("initialize() must be called before addSample()");
        }
        if (points <= 0 || !Double.isFinite(estimate)) {
            return;
        }
        runOnFxThread(() ->
                estimateSeries.getData().add(new XYChart.Data<>(log10(points), estimate)));
    }

    /** Removes every plotted sample, keeping the window and the pi line. */
    public void clearSamples() {
        if (!initialized.get()) {
            return;
        }
        runOnFxThread(() -> estimateSeries.getData().clear());
    }

    private void buildWindow() {
        NumberAxis xAxis = new NumberAxis(log10(firstPoints), log10(lastPoints), 1);
        xAxis.setLabel("Number of Points, N");
        xAxis.setTickLabelFormatter(new PowerOfTenLabels());
        xAxis.setMinorTickCount(0);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Estimate of \u03c0");
        yAxis.setForceZeroInRange(false);

        chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle("Convergence of the \u03c0 estimate");
        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        chart.setLegendVisible(false);
        chart.setHorizontalGridLinesVisible(true);
        chart.setVerticalGridLinesVisible(true);

        estimateSeries = new XYChart.Series<>();
        estimateSeries.setName("Estimated \u03c0");
        piSeries = new XYChart.Series<>();
        piSeries.setName("Real \u03c0");

        piSeries.getData().add(new XYChart.Data<>(log10(firstPoints), Math.PI));
        piSeries.getData().add(new XYChart.Data<>(log10(lastPoints), Math.PI));

        chart.getData().add(estimateSeries);
        chart.getData().add(piSeries);

        styleSeries();

        Stage stage = new Stage();
        stage.setTitle("Monte Carlo - convergence");
        stage.setScene(new Scene(chart, 820, 520));
        stage.show();
    }

    private void styleSeries() {
        applyStyle(estimateSeries, ESTIMATE_STYLE);
        applyStyle(piSeries, PI_LINE_STYLE);
    }

    private static void applyStyle(XYChart.Series<Number, Number> series, String style) {
        if (series.getNode() != null) {
            series.getNode().setStyle(style);
            return;
        }
        series.nodeProperty().addListener((observable, oldNode, newNode) -> {
            if (newNode != null) {
                newNode.setStyle(style);
            }
        });
    }

    private static double log10(long points) {
        return Math.log10(points);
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

    /** Shows 10, 100, 1000 as 10\u00b9, 10\u00b2, 10\u00b3 on the x axis. */
    private static final class PowerOfTenLabels extends StringConverter<Number> {

        private static final char[] SUPERSCRIPTS = {
            '\u2070', '\u00b9', '\u00b2', '\u00b3', '\u2074',
            '\u2075', '\u2076', '\u2077', '\u2078', '\u2079'
        };

        @Override
        public String toString(Number value) {
            if (value == null) {
                return "";
            }
            double exponent = value.doubleValue();
            if (Math.abs(exponent - Math.rint(exponent)) < 0.0001) {
                return "10" + superscript((int) Math.rint(exponent));
            }
            return String.valueOf(Math.round(Math.pow(10, exponent)));
        }

        @Override
        public Number fromString(String text) {
            return 0;
        }

        private static String superscript(int exponent) {
            String digits = String.valueOf(Math.abs(exponent));
            StringBuilder builder = new StringBuilder();
            if (exponent < 0) {
                builder.append('\u207b');
            }
            for (int i = 0; i < digits.length(); i++) {
                builder.append(SUPERSCRIPTS[digits.charAt(i) - '0']);
            }
            return builder.toString();
        }
    }
}
