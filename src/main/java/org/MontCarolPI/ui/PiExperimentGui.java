package org.MontCarolPI.ui;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Config.ExperimentConfigValidator;
import org.MontCarolPI.Estimator.EstimationResult;
import org.MontCarolPI.Estimator.SamplePoint;
import org.MontCarolPI.Experiment.ExperimentController;
import org.MontCarolPI.Experiment.RunType;
import org.MontCarolPI.GuiBatchBuffer;
import org.MontCarolPI.SimulationListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public final class PiExperimentGui extends JFrame {

    private static final int BUFFER_MAX_BATCHES = 256;
    private static final int MAX_BATCHES_PER_TICK = 2;

    private static PiExperimentGui instance;

    private final JTextField pointsField = new JTextField("1000000", 11);
    private final JComboBox<RunType> runTypeCombo = new JComboBox<>(new RunType[]{RunType.SEQUENTIAL, RunType.PARALLEL});
    private final JTextField threadsField = new JTextField("4", 4);
    private final JTextField numTasksField = new JTextField("8", 4);
    private final JTextField updateIntervalField = new JTextField("16.0", 5);
    private final JCheckBox recordOnlyCheck = new JCheckBox("Record Only", false);
    private final JButton runBtn = new JButton("Run Experiment");
    private final JLabel statusLabel = new JLabel("Ready");

    private final ScatterPlotPanel scatterPanel = new ScatterPlotPanel();
    private final ConvergenceChartPanel chartPanel = new ConvergenceChartPanel();

    private PiExperimentGui() {
        super("Monte Carlo Pi Experiment");
        setupLayout();
    }

    public static void open() {
        SwingUtilities.invokeLater(() -> {
            if (instance == null || !instance.isDisplayable()) {
                instance = new PiExperimentGui();
                instance.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        instance = null;
                    }
                });
                instance.setVisible(true);
            } else {
                instance.toFront();
                instance.requestFocus();
            }
        });
    }

    private void setupLayout() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        topBar.setBackground(new Color(242, 242, 242));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(215, 215, 215)));

        topBar.add(new JLabel("Total Points:"));
        topBar.add(pointsField);
        topBar.add(new JLabel("Run Type:"));
        topBar.add(runTypeCombo);
        topBar.add(new JLabel("Threads:"));
        topBar.add(threadsField);
        topBar.add(new JLabel("Tasks:"));
        topBar.add(numTasksField);
        topBar.add(new JLabel("Interval (ms):"));
        topBar.add(updateIntervalField);
        topBar.add(recordOnlyCheck);
        topBar.add(runBtn);
        topBar.add(statusLabel);

        JPanel vizPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        vizPanel.setBackground(Color.WHITE);
        vizPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        vizPanel.add(scatterPanel);
        vizPanel.add(chartPanel);

        add(topBar, BorderLayout.NORTH);
        add(vizPanel, BorderLayout.CENTER);

        runTypeCombo.setSelectedItem(RunType.PARALLEL);
        runTypeCombo.addActionListener(e -> updateRunTypeFields());
        updateRunTypeFields();
        runBtn.addActionListener(e -> onRunClicked());

        setMinimumSize(new Dimension(1120, 620));
        setPreferredSize(new Dimension(1280, 680));
        pack();
        setLocationRelativeTo(null);
    }

    private void updateRunTypeFields() {
        RunType selected = (RunType) runTypeCombo.getSelectedItem();
        boolean isParallel = selected == RunType.PARALLEL;
        threadsField.setEnabled(isParallel);
        numTasksField.setEnabled(isParallel);
        if (!isParallel) {
            threadsField.setText("1");
            numTasksField.setText("1");
        }
    }

    private void onRunClicked() {
        ExperimentConfig config;
        try {
            long totalPoints = Long.parseLong(pointsField.getText().trim());
            RunType runType = (RunType) runTypeCombo.getSelectedItem();
            int threads = runType == RunType.SEQUENTIAL ? 1 : Integer.parseInt(threadsField.getText().trim());
            int numTasks = runType == RunType.SEQUENTIAL ? 1 : Integer.parseInt(numTasksField.getText().trim());
            double updateInterval = Double.parseDouble(updateIntervalField.getText().trim());
            boolean recordOnly = recordOnlyCheck.isSelected();

            ExperimentConfigValidator.validateTotalPoints(totalPoints);
            ExperimentConfigValidator.validateThread(threads);
            ExperimentConfigValidator.validateNumTasks(numTasks);
            ExperimentConfigValidator.validateRunTypeAndThreads(runType, threads);
            ExperimentConfigValidator.validateUpdateInterval(updateInterval);

            config = new ExperimentConfig(totalPoints, runType, threads, numTasks, updateInterval, recordOnly);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        runBtn.setEnabled(false);
        statusLabel.setText("Running...");
        scatterPanel.clear();
        chartPanel.reset(config.runType());

        final GuiBatchBuffer buffer = config.recordOnly() ? null : new GuiBatchBuffer(BUFFER_MAX_BATCHES, true);
        final SimulationListener listener = config.recordOnly() ? SimulationListener.NO_OP : buffer;
        final Timer drainTimer;
        if (buffer != null) {
            int delayMs = Math.max(1, (int) Math.round(config.updateInterval()));
            drainTimer = new Timer(delayMs, e -> {
                List<SamplePoint[]> batches = buffer.drainAvailable(MAX_BATCHES_PER_TICK);
                if (!batches.isEmpty()) {
                    scatterPanel.appendPoints(batches);
                    chartPanel.appendBatches(batches);
                }
            });
            drainTimer.start();
        } else {
            drainTimer = null;
        }

        new SwingWorker<EstimationResult, Void>() {
            @Override
            protected EstimationResult doInBackground() {
                ExperimentController controller = new ExperimentController(config, false);
                return controller.run(listener);
            }

            @Override
            protected void done() {
                if (drainTimer != null) {
                    drainTimer.stop();
                }
                if (buffer != null) {
                    List<SamplePoint[]> remaining = buffer.drainAvailable(Integer.MAX_VALUE);
                    if (!remaining.isEmpty()) {
                        scatterPanel.appendPoints(remaining);
                        chartPanel.appendBatches(remaining);
                    }
                }
                try {
                    EstimationResult res = get();
                    chartPanel.setResult(res);
                    long ms = res.elapsedNanos() / 1_000_000L;
                    statusLabel.setText(String.format("Done (π ≈ %.6f, %d ms)", res.piEstimate(), ms));
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    statusLabel.setText("Failed");
                    JOptionPane.showMessageDialog(PiExperimentGui.this, cause.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    runBtn.setEnabled(true);
                }
            }
        }.execute();
    }
}
