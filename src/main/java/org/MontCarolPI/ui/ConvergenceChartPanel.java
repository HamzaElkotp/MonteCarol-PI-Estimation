package org.MontCarolPI.ui;

import org.MontCarolPI.Estimator.ConvergencePoint;
import org.MontCarolPI.Estimator.EstimationResult;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.List;

public final class ConvergenceChartPanel extends JPanel {

    private static final double MIN_EXP = 1.0;
    private static final double MAX_EXP = 7.0;
    private static final double MIN_Y = 2.5;
    private static final double MAX_Y = 3.8;
    private static final Color GRID_COLOR = new Color(235, 235, 235);
    private static final Color LINE_COLOR = new Color(25, 45, 210);

    private EstimationResult result;

    public ConvergenceChartPanel() {
        setBackground(Color.WHITE);
    }

    public void setResult(EstimationResult result) {
        this.result = result;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);

        int left = 66;
        int right = w - 24;
        int top = 76;
        int bottom = h - 54;
        int plotW = Math.max(100, right - left);
        int plotH = Math.max(100, bottom - top);

        drawHeader(g2, w, left);
        drawAxes(g2, left, right, top, bottom, plotW, plotH);
        drawPiLine(g2, left, right, bottom, plotH);
        drawSeries(g2, left, bottom, plotW, plotH);
        drawLabels(g2, left, top, bottom, plotW, plotH);

        g2.dispose();
    }

    private void drawHeader(Graphics2D g2, int width, int left) {
        long displayN = result != null ? result.totalPoints() : 10_000_000L;
        double displayPi = result != null ? result.piEstimate() : Math.PI;
        String mode = "N/A"; // result != null ? (result.parallel() ? "Parallel" : "Sequential") : "Parallel";
        double err = result != null ? result.absError() : 0.0;
        long ms = result != null ? result.elapsedNanos() / 1_000_000L : 0L;

        g2.setColor(new Color(45, 45, 45));
        g2.setFont(new Font("Serif", Font.PLAIN, 22));
        String header = String.format("N = %d, π ≈ %.7f", displayN, displayPi);
        FontMetrics hm = g2.getFontMetrics();
        g2.drawString(header, width - hm.stringWidth(header) - 18, 30);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(new Color(90, 90, 90));
        g2.drawString(String.format("Mode: %s | Err: %.7f | Time: %d ms", mode, err, ms), left, 66);
    }

    private void drawAxes(Graphics2D g2, int left, int right, int top, int bottom, int plotW, int plotH) {
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (int exp = 1; exp <= 7; exp++) {
            int gx = left + (int) Math.round(((exp - MIN_EXP) / (MAX_EXP - MIN_EXP)) * plotW);
            g2.setColor(GRID_COLOR);
            g2.drawLine(gx, top, gx, bottom);

            g2.setColor(new Color(70, 70, 70));
            String tick = "10" + toSuperscript(exp);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(tick, gx - fm.stringWidth(tick) / 2, bottom + 16);
        }

        double minY = MIN_Y;
        double maxY = MAX_Y;
        for (int i = 0; i <= 10; i++) {
            double yVal = minY + (i / 10.0) * (maxY - minY);
            int gy = bottom - (int) Math.round(((yVal - minY) / (maxY - minY)) * plotH);
            g2.setColor(GRID_COLOR);
            g2.drawLine(left, gy, right, gy);

            g2.setColor(new Color(70, 70, 70));
            g2.drawString(String.format("%.1f", yVal), left - 32, gy + 4);
        }

        g2.setColor(new Color(180, 180, 180));
        g2.drawRect(left, top, plotW, plotH);
    }

    private void drawPiLine(Graphics2D g2, int left, int right, int bottom, int plotH) {
        double minY = MIN_Y;
        double maxY = MAX_Y;
        int piY = bottom - (int) Math.round(((Math.PI - minY) / (maxY - minY)) * plotH);

        Stroke prev = g2.getStroke();
        g2.setColor(new Color(60, 60, 60));
        g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
        g2.drawLine(left, piY, right, piY);
        g2.setStroke(prev);
    }

    private void drawSeries(Graphics2D g2, int left, int bottom, int plotW, int plotH) {
        /* Convergence series plotting is disabled until convergenceSeries() is implemented on EstimationResult.
        if (result == null || result.convergenceSeries().size() <= 1) {
            return;
        }
        double minY = MIN_Y;
        double maxY = MAX_Y;

        Stroke prev = g2.getStroke();
        g2.setColor(LINE_COLOR);
        g2.setStroke(new BasicStroke(2.0f));

        List<ConvergencePoint> series = result.convergenceSeries();
        int prevX = -1;
        int prevY = -1;
        for (ConvergencePoint pt : series) {
            double expX = Math.max(MIN_EXP, Math.min(MAX_EXP, Math.log10(Math.max(10.0, pt.n()))));
            int px = left + (int) Math.round(((expX - MIN_EXP) / (MAX_EXP - MIN_EXP)) * plotW);
            int py = bottom - (int) Math.round(((pt.piEstimate() - minY) / (maxY - minY)) * plotH);
            if (prevX >= 0) {
                g2.drawLine(prevX, prevY, px, py);
            }
            prevX = px;
            prevY = py;
        }
        g2.setStroke(prev);
        */
    }

    private void drawLabels(Graphics2D g2, int left, int top, int bottom, int plotW, int plotH) {
        g2.setColor(new Color(55, 55, 55));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String xLabel = "Number of Points, N";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(xLabel, left + (plotW - fm.stringWidth(xLabel)) / 2, bottom + 36);

        AffineTransform orig = g2.getTransform();
        g2.translate(18, top + plotH / 2.0 + 35);
        g2.rotate(-Math.PI / 2.0);
        g2.drawString("Estimate of π", 0, 0);
        g2.setTransform(orig);
    }

    private static String toSuperscript(int n) {
        return switch (n) {
            case 1 -> "¹";
            case 2 -> "²";
            case 3 -> "³";
            case 4 -> "⁴";
            case 5 -> "⁵";
            case 6 -> "⁶";
            case 7 -> "⁷";
            default -> Integer.toString(n);
        };
    }
}
