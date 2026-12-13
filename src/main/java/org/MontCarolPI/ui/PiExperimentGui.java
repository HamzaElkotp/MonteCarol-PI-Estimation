package org.MontCarolPI.ui;

import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Config.ExperimentConfigValidator;
import org.MontCarolPI.Estimator.EstimationResult;
import org.MontCarolPI.Estimator.SamplePoint;
import org.MontCarolPI.Experiment.ExperimentController;
import org.MontCarolPI.Experiment.RunType;
import org.MontCarolPI.GuiBatchBuffer;
import org.MontCarolPI.SimulationListener;
import org.MontCarolPI.Utils.ExperimentStoreUtils;
import org.MontCarolPI.Utils.ExperimentStoreUtils.StoredExperiment;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public final class PiExperimentGui extends JFrame {

    private static final int BUFFER_MAX_BATCHES = 256;
    private static final int MAX_BATCHES_PER_TICK = 2;

    private static PiExperimentGui instance;

    private final JComboBox<StoredExperiment> storedExpCombo = new JComboBox<>();
    private final JTextField pointsField = new JTextField("1000000", 11);
    private final JComboBox<RunType> runTypeCombo = new JComboBox<>(new RunType[]{RunType.SEQUENTIAL, RunType.PARALLEL});
    private final JTextField threadsField = new JTextField("4", 4);
    private final JTextField numTasksField = new JTextField("8", 4);
    private final JTextField updateIntervalField = new JTextField("16.0", 5);
    private final JCheckBox recordOnlyCheck = new JCheckBox("Record Only", false);
    private final JButton runBtn = new JButton("Run Experiment");
    private final JLabel statusLabel = new JLabel("Ready");
    private boolean updatingStoredCombo = false;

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

        JPanel topBar = new JPanel();
        topBar.setLayout(new BoxLayout(topBar, BoxLayout.Y_AXIS));
        topBar.setBackground(new Color(242, 242, 242));
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(215, 215, 215)));

        JPanel configRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        configRow.setOpaque(false);
        configRow.add(new JLabel("Total Points:"));
        configRow.add(pointsField);
        configRow.add(new JLabel("Run Type:"));
        configRow.add(runTypeCombo);
        configRow.add(new JLabel("Threads:"));
        configRow.add(threadsField);
        configRow.add(new JLabel("Tasks:"));
        configRow.add(numTasksField);
        configRow.add(new JLabel("Interval (ms):"));
        configRow.add(updateIntervalField);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        actionRow.setOpaque(false);
        actionRow.add(new JLabel("Stored Experiment:"));
        actionRow.add(storedExpCombo);
        actionRow.add(recordOnlyCheck);
        actionRow.add(runBtn);
        actionRow.add(statusLabel);

        topBar.add(configRow);
        topBar.add(actionRow);

        JPanel vizPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        vizPanel.setBackground(Color.WHITE);
        vizPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        vizPanel.add(scatterPanel);
        vizPanel.add(chartPanel);

        add(topBar, BorderLayout.NORTH);
        add(vizPanel, BorderLayout.CENTER);

        storedExpCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof StoredExperiment exp) {
                    setText(String.format("#%d | %s | %,d pts (%dT, %d tasks)",
                            exp.id(), exp.runType(), exp.totalPoints(), exp.threads(), exp.numTasks()));
                } else {
                    setText("-- New Experiment --");
                }
                return this;
            }
        });
        storedExpCombo.addActionListener(e -> onStoredExperimentSelected());
        refreshStoredExperiments();

        runTypeCombo.setSelectedItem(RunType.PARALLEL);
        runTypeCombo.addActionListener(e -> updateRunTypeFields());
        updateRunTypeFields();
        runBtn.addActionListener(e -> onRunClicked());

        setMinimumSize(new Dimension(1120, 620));
        setPreferredSize(new Dimension(1280, 680));
        pack();
        setLocationRelativeTo(null);
    }

    private void refreshStoredExperiments() {
        StoredExperiment previous = (StoredExperiment) storedExpCombo.getSelectedItem();
        Integer previousId = previous != null ? previous.id() : null;

        updatingStoredCombo = true;
        try {
            storedExpCombo.removeAllItems();
            storedExpCombo.addItem(null);
            StoredExperiment toSelect = null;
            for (StoredExperiment exp : ExperimentStoreUtils.listAll()) {
                storedExpCombo.addItem(exp);
                if (previousId != null && exp.id() == previousId) {
                    toSelect = exp;
                }
            }
            storedExpCombo.setSelectedItem(toSelect);
        } catch (RuntimeException ex) {
            storedExpCombo.removeAllItems();
            storedExpCombo.addItem(null);
            storedExpCombo.setSelectedItem(null);
        } finally {
            updatingStoredCombo = false;
        }
    }

    private void onStoredExperimentSelected() {
        if (updatingStoredCombo) {
            return;
        }
        StoredExperiment selected = (StoredExperiment) storedExpCombo.getSelectedItem();
        if (selected == null) {
            recordOnlyCheck.setEnabled(true);
            return;
        }

        double interval = ExperimentStoreUtils.DEFAULT_UPDATE_INTERVAL;
        try {
            double parsed = Double.parseDouble(updateIntervalField.getText().trim());
            if (parsed > 0 && Double.isFinite(parsed)) {
                interval = parsed;
            }
        } catch (NumberFormatException ignored) {
        }

        try {
            ExperimentConfig loaded = ExperimentStoreUtils.load(selected.id(), interval);
            pointsField.setText(String.valueOf(loaded.totalPoints()));
            runTypeCombo.setSelectedItem(loaded.runType());
            updateRunTypeFields();
            threadsField.setText(String.valueOf(loaded.threads()));
            numTasksField.setText(String.valueOf(loaded.numTasks()));
            updateIntervalField.setText(String.valueOf(loaded.updateInterval()));
            recordOnlyCheck.setSelected(false);
            recordOnlyCheck.setEnabled(false);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Load Failed", JOptionPane.ERROR_MESSAGE);
            updatingStoredCombo = true;
            try {
                storedExpCombo.setSelectedItem(null);
            } finally {
                updatingStoredCombo = false;
            }
            recordOnlyCheck.setEnabled(true);
        }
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
        storedExpCombo.setEnabled(false);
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
                    if (config.recordOnly()) {
                        refreshStoredExperiments();
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    statusLabel.setText("Failed");
                    JOptionPane.showMessageDialog(PiExperimentGui.this, cause.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    runBtn.setEnabled(true);
                    storedExpCombo.setEnabled(true);
                }
            }
        }.execute();
    }
}
