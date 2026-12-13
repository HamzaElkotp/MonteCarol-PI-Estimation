package org.MontCarolPI.ui;

import org.MontCarolPI.Estimator.BenchmarkResult;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Locale;

public class BenchmarkPanel extends JPanel {

    private static final String[] COLUMNS = {
            "N", "THREADS", "SEQ (ms)", "PAR (ms)", "SPEEDUP",
            "SEQ PI", "PAR PI", "SEQ ERR", "PAR ERR", "AGREE"
    };

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JProgressBar progressBar;
    private final JLabel headerSubtitleLabel;
    private final JLabel agreementLabel;
    private final JTextArea summaryArea;

    private Timer fakeProgressTimer;
    private int fakeProgress = 0;

    public BenchmarkPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // Top header + fake loading progress bar
        JPanel headerPanel = new JPanel(new BorderLayout(12, 6));
        headerPanel.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        JLabel titleLabel = new JLabel("Benchmark Comparison (Sequential vs Parallel)");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setForeground(new Color(30, 41, 59));

        headerSubtitleLabel = new JLabel("Configure sample sizes, thread counts, warm-up, and timed trials above, then click Run Benchmark.");
        headerSubtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        headerSubtitleLabel.setForeground(new Color(100, 116, 139));

        titleBox.add(titleLabel);
        titleBox.add(headerSubtitleLabel);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("Idle");
        progressBar.setPreferredSize(new Dimension(280, 24));
        progressBar.setVisible(false);

        headerPanel.add(titleBox, BorderLayout.CENTER);
        headerPanel.add(progressBar, BorderLayout.EAST);

        // Results table
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFont(new Font("Monospaced", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(new Color(30, 41, 59));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setGridColor(new Color(226, 232, 240));

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 0; i < COLUMNS.length - 1; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
        }

        table.getColumnModel().getColumn(COLUMNS.length - 1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(getFont().deriveFont(Font.BOLD));
                if (!isSelected) {
                    if ("PASS".equals(value)) {
                        c.setForeground(new Color(21, 128, 61));
                    } else {
                        c.setForeground(new Color(185, 28, 28));
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));

        // Bottom summary card
        JPanel summaryPanel = new JPanel(new BorderLayout(0, 6));
        summaryPanel.setBackground(new Color(248, 250, 252));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        agreementLabel = new JLabel("No benchmark results yet.");
        agreementLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        agreementLabel.setForeground(new Color(71, 85, 105));

        summaryArea = new JTextArea(2, 60);
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setOpaque(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        summaryArea.setForeground(new Color(30, 41, 59));
        summaryArea.setText("Summary will appear here once the benchmark completes.");

        summaryPanel.add(agreementLabel, BorderLayout.NORTH);
        summaryPanel.add(summaryArea, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(summaryPanel, BorderLayout.SOUTH);
    }

    public void startFakeProgress() {
        stopFakeProgress();
        fakeProgress = 0;
        progressBar.setValue(0);
        progressBar.setString("Warming up JIT (0%)");
        progressBar.setVisible(true);

        fakeProgressTimer = new Timer(70, e -> {
            if (fakeProgress < 92) {
                int step = fakeProgress < 40 ? 4 : (fakeProgress < 75 ? 2 : 1);
                fakeProgress = Math.min(92, fakeProgress + step);
                progressBar.setValue(fakeProgress);
                if (fakeProgress < 25) {
                    progressBar.setString("Warming up JIT (" + fakeProgress + "%)");
                } else if (fakeProgress < 70) {
                    progressBar.setString("Sweeping configurations (" + fakeProgress + "%)");
                } else {
                    progressBar.setString("Computing speedup & stats (" + fakeProgress + "%)");
                }
            }
        });
        fakeProgressTimer.start();
    }

    public void finishFakeProgress(boolean success) {
        stopFakeProgress();
        progressBar.setValue(success ? 100 : fakeProgress);
        progressBar.setString(success ? "Benchmark Complete (100%)" : "Benchmark Failed");
    }

    private void stopFakeProgress() {
        if (fakeProgressTimer != null) {
            fakeProgressTimer.stop();
            fakeProgressTimer = null;
        }
    }

    public void clearResults() {
        tableModel.setRowCount(0);
        agreementLabel.setForeground(new Color(71, 85, 105));
        agreementLabel.setText("Running benchmark...");
        summaryArea.setText("Executing warm-up and timed trials across sample sizes and thread counts...");
    }

    public void setBenchmarkResult(BenchmarkResult result) {
        tableModel.setRowCount(0);
        if (result == null) {
            return;
        }

        headerSubtitleLabel.setText(String.format(
                Locale.US,
                "Warm-up: %d | Trials/Config: %d | Tasks (M): %d | Configurations: %d",
                result.config().warmupIterations(),
                result.config().timedTrials(),
                result.config().numTasks(),
                result.rows().size()
        ));

        for (BenchmarkResult.BenchmarkRow row : result.rows()) {
            tableModel.addRow(new Object[]{
                    String.format(Locale.US, "%,d", row.samples()),
                    row.threads(),
                    String.format(Locale.US, "%.2f", row.seqMs()),
                    String.format(Locale.US, "%.2f", row.parMs()),
                    String.format(Locale.US, "%.2fx", row.speedup()),
                    String.format(Locale.US, "%.6f", row.seqPi()),
                    String.format(Locale.US, "%.6f", row.parPi()),
                    String.format(Locale.US, "%.6f", row.seqErr()),
                    String.format(Locale.US, "%.6f", row.parErr()),
                    row.statisticallyAgreed() ? "PASS" : "WARN"
            });
        }

        if (result.allAgreed()) {
            agreementLabel.setForeground(new Color(21, 128, 61));
            agreementLabel.setText("Statistical Agreement: PASS — All sequential and parallel π estimates agree within 4σ Monte Carlo error bounds.");
        } else {
            agreementLabel.setForeground(new Color(180, 83, 9));
            agreementLabel.setText("Statistical Agreement: WARN — One or more configurations exceeded 4σ Monte Carlo error bounds.");
        }

        if (!result.sampleSummaries().isEmpty()) {
            BenchmarkResult.SampleSummary first = result.sampleSummaries().get(0);
            BenchmarkResult.SampleSummary last = result.sampleSummaries().get(result.sampleSummaries().size() - 1);
            int threadsA = result.threadsA();
            int threadsB = result.threadsB();
            summaryArea.setText(String.format(
                    Locale.US,
                    "Summary: error dropped from %.6f (N=%d) to %.6f (N=%d). At N=%d, %dT gave %.2fx (%d ms) vs %dT %.2fx (%d ms).",
                    first.seqErr(), first.samples(),
                    last.seqErr(), last.samples(),
                    last.samples(),
                    threadsA, last.speedupA(), last.parAMs(),
                    threadsB, last.speedupB(), last.parBMs()
            ));
        } else {
            summaryArea.setText("No sample summaries available.");
        }
    }
}
