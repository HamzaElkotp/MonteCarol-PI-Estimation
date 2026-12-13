package org.MontCarolPI.ui;

import org.MontCarolPI.Estimator.SamplePoint;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public final class ScatterPlotPanel extends JPanel {

    private static final Color INSIDE_COLOR = new Color(25, 45, 210);
    private static final Color OUTSIDE_COLOR = new Color(220, 35, 35);
    private static final int MAX_VISUAL_POINTS = 60_000;

    private final List<SamplePoint> points = new ArrayList<>();

    public ScatterPlotPanel() {
        setBackground(Color.WHITE);
    }

    public void setPoints(List<SamplePoint> points) {
        this.points.clear();
        if (points != null) {
            int limit = Math.min(points.size(), MAX_VISUAL_POINTS);
            for (int i = 0; i < limit; i++) {
                this.points.add(points.get(i));
            }
        }
        repaint();
    }

    public void clear() {
        points.clear();
        repaint();
    }

    public void appendPoints(List<SamplePoint[]> batches) {
        if (batches == null || batches.isEmpty() || points.size() >= MAX_VISUAL_POINTS) {
            return;
        }
        boolean added = false;
        for (SamplePoint[] batch : batches) {
            if (batch == null) {
                continue;
            }
            for (SamplePoint p : batch) {
                if (p == null) {
                    continue;
                }
                if (points.size() >= MAX_VISUAL_POINTS) {
                    break;
                }
                points.add(p);
                added = true;
            }
            if (points.size() >= MAX_VISUAL_POINTS) {
                break;
            }
        }
        if (added) {
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int pad = 16;
        int side = Math.max(120, Math.min(getWidth() - 2 * pad, getHeight() - 2 * pad));
        int x0 = (getWidth() - side) / 2;
        int y0 = (getHeight() - side) / 2;

        g2.setColor(Color.WHITE);
        g2.fillRect(x0, y0, side, side);

        for (SamplePoint p : points) {
            int px = x0 + (int) Math.round(((p.x() + 1.0) / 2.0) * (side - 1));
            int py = y0 + (int) Math.round(((1.0 - p.y()) / 2.0) * (side - 1));
            g2.setColor(p.inside() ? INSIDE_COLOR : OUTSIDE_COLOR);
            g2.fillRect(px, py, 2, 2);
        }

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawOval(x0, y0, side, side);
        g2.setStroke(new BasicStroke(1.8f));
        g2.drawRect(x0, y0, side, side);
        g2.dispose();
    }
}
