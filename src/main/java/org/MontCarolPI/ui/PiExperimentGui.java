package org.MontCarolPI.ui;

import org.MontCarolPI.Config.BenchmarkConfig;
import org.MontCarolPI.Config.ExperimentConfig;
import org.MontCarolPI.Config.ExperimentConfigValidator;
import org.MontCarolPI.Estimator.BenchmarkResult;
import org.MontCarolPI.Estimator.EstimationResult;
import org.MontCarolPI.Estimator.SamplePoint;
import org.MontCarolPI.Experiment.ExperimentController;
import org.MontCarolPI.Experiment.RunType;
import org.MontCarolPI.Utils.ExperimentStoreUtils;
import org.MontCarolPI.Utils.ExperimentStoreUtils.StoredExperiment;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class PiExperimentGui extends JFrame {

    private static final int BUFFER_MAX_BATCHES = 256;
    private static final int MAX_BATCHES_PER_TICK = 2;
    private static final String CARD_SIMULATION = "SIMULATION";
    private static final String CARD_BENCHMARK = "BENCHMARK";

    private static PiExperimentGui instance;

    private final JComboBox<RunType> runTypeCombo = new JComboBox<>(RunType.values());

    // Simulation controls
    private final JComboBox<StoredExperiment> storedExpCombo = new JComboBox<>();
    private final JTextField pointsField = new JTextField("1000000", 11);
    private final JTextField threadsField = new JTextField("4", 4);
    private final JTextField numTasksField = new JTextField("8", 4);
    private final JTextField updateIntervalField = new JTextField("16.0", 5);
    private final JButton storeBtn = new JButton("Store Experiment");
    private final JButton runBtn = new JButton("Run Experiment");
    private final JLabel statusLabel = new JLabel("Ready");
    private boolean updatingStoredCombo = false;
    private boolean suppressStoreEnable = false;

    // Benchmark controls
    private final JComboBox<StoredExperiment> storedBenchCombo = new JComboBox<>();
    private final JTextField sampleSizesField = new JTextField("100000, 1000000, 10000000", 18);
    private final JTextField threadCountsField = new JTextField(defaultThreadCountsCsv(), 10);
    private final JTextField benchTasksField = new JTextField("8", 4);
    private final JTextField warmupField = new JTextField("3", 3);
    private final JTextField trialsField = new JTextField("3", 3);
    private final JButton storeBenchBtn = new JButton("Store Benchmark");
    private final JButton runBenchBtn = new JButton("Run Benchmark");
    private final JLabel benchStatusLabel = new JLabel("Ready");
    private boolean updatingBenchCombo = false;
    private boolean suppressBenchStoreEnable = false;

    private final CardLayout controlsCardLayout = new CardLayout();
    private final JPanel controlsCardPanel = new JPanel(controlsCardLayout);
    private final CardLayout centerCardLayout = new CardLayout();
    private final JPanel centerCardPanel = new JPanel(centerCardLayout);

    private final ScatterPlotPanel scatterPanel = new ScatterPlotPanel();
    private final ConvergenceChartPanel chartPanel = new ConvergenceChartPanel();
    private final BenchmarkPanel benchmarkPanel = new BenchmarkPanel();

    private PiExperimentGui() {
        super("Monte Carlo Pi Experiment");
        setupLayout();
    }

    private static String defaultThreadCountsCsv() {
        int cores = Math.max(4, Runtime.getRuntime().availableProcessors());
        return cores >= 8 ? "2, 4, 8" : "2, " + cores;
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

        JPanel modeRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        modeRow.setOpaque(false);
        modeRow.add(new JLabel("Run Type:"));
        modeRow.add(runTypeCombo);

        // Simulation controls card
        JPanel simControlsPanel = new JPanel();
        simControlsPanel.setLayout(new BoxLayout(simControlsPanel, BoxLayout.Y_AXIS));
        simControlsPanel.setOpaque(false);

        JPanel configRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        configRow.setOpaque(false);
        configRow.add(new JLabel("Total Points:"));
        configRow.add(pointsField);
        configRow.add(new JLabel("Threads:"));
        configRow.add(threadsField);
        configRow.add(new JLabel("Tasks:"));
        configRow.add(numTasksField);
        configRow.add(new JLabel("Interval (ms):"));
        configRow.add(updateIntervalField);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        actionRow.setOpaque(false);
        actionRow.add(new JLabel("Stored Experiment:"));
        actionRow.add(storedExpCombo);
        actionRow.add(storeBtn);
        actionRow.add(runBtn);
        actionRow.add(statusLabel);

        simControlsPanel.add(configRow);
        simControlsPanel.add(actionRow);

        // Benchmark controls card
        JPanel benchControlsPanel = new JPanel();
        benchControlsPanel.setLayout(new BoxLayout(benchControlsPanel, BoxLayout.Y_AXIS));
        benchControlsPanel.setOpaque(false);

        JPanel benchConfigRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        benchConfigRow.setOpaque(false);
        benchConfigRow.add(new JLabel("Sample Sizes (N):"));
        benchConfigRow.add(sampleSizesField);
        benchConfigRow.add(new JLabel("Thread Counts (T):"));
        benchConfigRow.add(threadCountsField);
        benchConfigRow.add(new JLabel("Tasks (M):"));
        benchConfigRow.add(benchTasksField);
        benchConfigRow.add(new JLabel("Warm-Up:"));
        benchConfigRow.add(warmupField);
        benchConfigRow.add(new JLabel("Trials:"));
        benchConfigRow.add(trialsField);

        JPanel benchActionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        benchActionRow.setOpaque(false);
        benchActionRow.add(new JLabel("Stored Benchmark:"));
        benchActionRow.add(storedBenchCombo);
        benchActionRow.add(storeBenchBtn);
        benchActionRow.add(runBenchBtn);
        benchActionRow.add(benchStatusLabel);

        benchControlsPanel.add(benchConfigRow);
        benchControlsPanel.add(benchActionRow);

        controlsCardPanel.setOpaque(false);
        controlsCardPanel.add(simControlsPanel, CARD_SIMULATION);
        controlsCardPanel.add(benchControlsPanel, CARD_BENCHMARK);

        topBar.add(modeRow);
        topBar.add(controlsCardPanel);

        JPanel vizPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        vizPanel.setBackground(Color.WHITE);
        vizPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        vizPanel.add(scatterPanel);
        vizPanel.add(chartPanel);

        centerCardPanel.add(vizPanel, CARD_SIMULATION);
        centerCardPanel.add(benchmarkPanel, CARD_BENCHMARK);

        add(topBar, BorderLayout.NORTH);
        add(centerCardPanel, BorderLayout.CENTER);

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

        storedBenchCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof StoredExperiment exp) {
                    BenchmarkConfig bc = exp.benchmarkConfig();
                    if (bc != null) {
                        setText(String.format("#%d | N=%s | T=%s (%d tasks)",
                                exp.id(), bc.sampleSizes(), bc.threadCounts(), bc.numTasks()));
                    } else {
                        setText(String.format("#%d | BENCHMARK | %,d pts", exp.id(), exp.totalPoints()));
                    }
                } else {
                    setText("-- New Benchmark --");
                }
                return this;
            }
        });
        storedBenchCombo.addActionListener(e -> onStoredBenchmarkSelected());
        refreshStoredBenchmarks();

        runTypeCombo.setSelectedItem(RunType.PARALLEL);
        runTypeCombo.addActionListener(e -> {
            updateRunTypeFields();
            markConfigChanged();
        });
        updateRunTypeFields();

        DocumentListener changeListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                markConfigChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                markConfigChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                markConfigChanged();
            }
        };
        pointsField.getDocument().addDocumentListener(changeListener);
        threadsField.getDocument().addDocumentListener(changeListener);
        numTasksField.getDocument().addDocumentListener(changeListener);
        updateIntervalField.getDocument().addDocumentListener(changeListener);

        DocumentListener benchChangeListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                markBenchmarkConfigChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                markBenchmarkConfigChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                markBenchmarkConfigChanged();
            }
        };
        sampleSizesField.getDocument().addDocumentListener(benchChangeListener);
        threadCountsField.getDocument().addDocumentListener(benchChangeListener);
        benchTasksField.getDocument().addDocumentListener(benchChangeListener);
        warmupField.getDocument().addDocumentListener(benchChangeListener);
        trialsField.getDocument().addDocumentListener(benchChangeListener);

        storeBtn.addActionListener(e -> onStoreClicked());
        runBtn.addActionListener(e -> onRunClicked());
        storeBenchBtn.addActionListener(e -> onStoreBenchmarkClicked());
        runBenchBtn.addActionListener(e -> onRunBenchmarkClicked());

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
                if (exp.runType() == RunType.BENCHMARK) {
                    continue;
                }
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
            storeBtn.setEnabled(true);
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

        suppressStoreEnable = true;
        try {
            ExperimentConfig loaded = ExperimentStoreUtils.load(selected.id(), interval);
            pointsField.setText(String.valueOf(loaded.totalPoints()));
            runTypeCombo.setSelectedItem(loaded.runType());
            updateRunTypeFields();
            threadsField.setText(String.valueOf(loaded.threads()));
            numTasksField.setText(String.valueOf(loaded.numTasks()));
            updateIntervalField.setText(String.valueOf(loaded.updateInterval()));
            storeBtn.setEnabled(false);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Load Failed", JOptionPane.ERROR_MESSAGE);
            updatingStoredCombo = true;
            try {
                storedExpCombo.setSelectedItem(null);
            } finally {
                updatingStoredCombo = false;
            }
            storeBtn.setEnabled(true);
        } finally {
            suppressStoreEnable = false;
        }
    }

    private void markConfigChanged() {
        if (!suppressStoreEnable) {
            storeBtn.setEnabled(true);
        }
    }

    private ExperimentConfig parseAndValidateConfig(boolean recordOnly) {
        long totalPoints = Long.parseLong(pointsField.getText().trim());
        RunType runType = (RunType) runTypeCombo.getSelectedItem();
        int threads = runType == RunType.SEQUENTIAL ? 1 : Integer.parseInt(threadsField.getText().trim());
        int numTasks = runType == RunType.SEQUENTIAL ? 1 : Integer.parseInt(numTasksField.getText().trim());
        double updateInterval = Double.parseDouble(updateIntervalField.getText().trim());

        ExperimentConfigValidator.validateTotalPoints(totalPoints);
        ExperimentConfigValidator.validateThread(threads);
        ExperimentConfigValidator.validateNumTasks(numTasks);
        ExperimentConfigValidator.validateRunTypeAndThreads(runType, threads);
        ExperimentConfigValidator.validateUpdateInterval(updateInterval);

        return new ExperimentConfig(totalPoints, runType, threads, numTasks, updateInterval, recordOnly);
    }

    private void onStoreClicked() {
        ExperimentConfig config;
        try {
            config = parseAndValidateConfig(true);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int id = ExperimentStoreUtils.store(config);
            storeBtn.setEnabled(false);
            refreshStoredExperiments();
            statusLabel.setText("Stored #" + id);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Store Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRunTypeFields() {
        RunType selected = (RunType) runTypeCombo.getSelectedItem();
        if (selected == RunType.BENCHMARK) {
            controlsCardLayout.show(controlsCardPanel, CARD_BENCHMARK);
            centerCardLayout.show(centerCardPanel, CARD_BENCHMARK);
            return;
        }

        controlsCardLayout.show(controlsCardPanel, CARD_SIMULATION);
        centerCardLayout.show(centerCardPanel, CARD_SIMULATION);

        boolean isParallel = selected == RunType.PARALLEL;
        threadsField.setEnabled(isParallel);
        numTasksField.setEnabled(isParallel);
        if (!isParallel) {
            threadsField.setText("1");
            numTasksField.setText("1");
        }
    }

    private void refreshStoredBenchmarks() {
        StoredExperiment previous = (StoredExperiment) storedBenchCombo.getSelectedItem();
        Integer previousId = previous != null ? previous.id() : null;

        updatingBenchCombo = true;
        try {
            storedBenchCombo.removeAllItems();
            storedBenchCombo.addItem(null);
            StoredExperiment toSelect = null;
            for (StoredExperiment exp : ExperimentStoreUtils.listAll()) {
                if (exp.runType() != RunType.BENCHMARK) {
                    continue;
                }
                storedBenchCombo.addItem(exp);
                if (previousId != null && exp.id() == previousId) {
                    toSelect = exp;
                }
            }
            storedBenchCombo.setSelectedItem(toSelect);
        } catch (RuntimeException ex) {
            storedBenchCombo.removeAllItems();
            storedBenchCombo.addItem(null);
            storedBenchCombo.setSelectedItem(null);
        } finally {
            updatingBenchCombo = false;
        }
    }

    private void onStoredBenchmarkSelected() {
        if (updatingBenchCombo) {
            return;
        }
        StoredExperiment selected = (StoredExperiment) storedBenchCombo.getSelectedItem();
        if (selected == null) {
            storeBenchBtn.setEnabled(true);
            return;
        }

        suppressBenchStoreEnable = true;
        try {
            ExperimentConfig loaded = ExperimentStoreUtils.load(selected.id());
            BenchmarkConfig bc = loaded.benchmarkConfig() != null
                    ? loaded.benchmarkConfig()
                    : BenchmarkConfig.defaultFrom(loaded);
            sampleSizesField.setText(bc.sampleSizes().stream().map(String::valueOf).collect(Collectors.joining(", ")));
            threadCountsField.setText(bc.threadCounts().stream().map(String::valueOf).collect(Collectors.joining(", ")));
            benchTasksField.setText(String.valueOf(bc.numTasks()));
            warmupField.setText(String.valueOf(bc.warmupIterations()));
            trialsField.setText(String.valueOf(bc.timedTrials()));
            storeBenchBtn.setEnabled(false);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Load Failed", JOptionPane.ERROR_MESSAGE);
            updatingBenchCombo = true;
            try {
                storedBenchCombo.setSelectedItem(null);
            } finally {
                updatingBenchCombo = false;
            }
            storeBenchBtn.setEnabled(true);
        } finally {
            suppressBenchStoreEnable = false;
        }
    }

    private void markBenchmarkConfigChanged() {
        if (!suppressBenchStoreEnable) {
            storeBenchBtn.setEnabled(true);
        }
    }

    private ExperimentConfig parseAndValidateBenchmarkConfig(boolean recordOnly) {
        String[] sampleTokens = sampleSizesField.getText().trim().split("[,\\s]+");
        List<Long> sampleSizes = new ArrayList<>();
        for (String token : sampleTokens) {
            if (!token.isEmpty()) {
                long n = Long.parseLong(token);
                ExperimentConfigValidator.validateTotalPoints(n);
                sampleSizes.add(n);
            }
        }
        if (sampleSizes.isEmpty()) {
            throw new IllegalArgumentException("At least 1 sample size is required.");
        }

        String[] threadTokens = threadCountsField.getText().trim().split("[,\\s]+");
        List<Integer> threadCounts = new ArrayList<>();
        for (String token : threadTokens) {
            if (!token.isEmpty()) {
                threadCounts.add(Integer.parseInt(token));
            }
        }

        int numTasks = Integer.parseInt(benchTasksField.getText().trim());
        int warmupIterations = Integer.parseInt(warmupField.getText().trim());
        int timedTrials = Integer.parseInt(trialsField.getText().trim());

        BenchmarkConfig bc = new BenchmarkConfig(sampleSizes, threadCounts, numTasks, warmupIterations, timedTrials);
        ExperimentConfigValidator.validateBenchmarkConfig(bc);

        long maxN = bc.sampleSizes().get(bc.sampleSizes().size() - 1);
        int maxThreads = bc.threadCounts().get(bc.threadCounts().size() - 1);
        return new ExperimentConfig(maxN, RunType.BENCHMARK, maxThreads, numTasks, ExperimentStoreUtils.DEFAULT_UPDATE_INTERVAL, recordOnly, bc);
    }

    private void onStoreBenchmarkClicked() {
        ExperimentConfig config;
        try {
            config = parseAndValidateBenchmarkConfig(true);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int id = ExperimentStoreUtils.store(config);
            storeBenchBtn.setEnabled(false);
            refreshStoredBenchmarks();
            benchStatusLabel.setText("Stored #" + id);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Store Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onRunBenchmarkClicked() {
        ExperimentConfig config;
        try {
            config = parseAndValidateBenchmarkConfig(false);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        runBenchBtn.setEnabled(false);
        storedBenchCombo.setEnabled(false);
        runTypeCombo.setEnabled(false);
        benchStatusLabel.setText("Running...");
        benchmarkPanel.clearResults();
        benchmarkPanel.startFakeProgress();

        new SwingWorker<BenchmarkResult, Void>() {
            @Override
            protected BenchmarkResult doInBackground() {
                ExperimentController controller = new ExperimentController(config, false);
                controller.run(SimulationListener.NO_OP);
                return controller.getLastBenchmarkResult();
            }

            @Override
            protected void done() {
                try {
                    BenchmarkResult result = get();
                    benchmarkPanel.finishFakeProgress(true);
                    benchmarkPanel.setBenchmarkResult(result);
                    benchStatusLabel.setText(String.format("Done (%d configs)", result.rows().size()));
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    benchmarkPanel.finishFakeProgress(false);
                    benchStatusLabel.setText("Failed");
                    JOptionPane.showMessageDialog(PiExperimentGui.this, cause.getMessage(), "Benchmark Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    runBenchBtn.setEnabled(true);
                    storedBenchCombo.setEnabled(true);
                    runTypeCombo.setEnabled(true);
                }
            }
        }.execute();
    }

    private void onRunClicked() {
        ExperimentConfig config;
        try {
            config = parseAndValidateConfig(false);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        runBtn.setEnabled(false);
        storedExpCombo.setEnabled(false);
        runTypeCombo.setEnabled(false);
        statusLabel.setText("Running...");
        scatterPanel.clear();
        chartPanel.reset(config.runType());

        final GuiBatchBuffer buffer = new GuiBatchBuffer(BUFFER_MAX_BATCHES, true);
        final SimulationListener listener = buffer;
        int delayMs = Math.max(1, (int) Math.round(config.updateInterval()));
        final Timer drainTimer = new Timer(delayMs, e -> {
            List<SamplePoint[]> batches = buffer.drainAvailable(MAX_BATCHES_PER_TICK);
            if (!batches.isEmpty()) {
                scatterPanel.appendPoints(batches);
                chartPanel.appendBatches(batches);
            }
        });
        drainTimer.start();

        new SwingWorker<EstimationResult, Void>() {
            @Override
            protected EstimationResult doInBackground() {
                ExperimentController controller = new ExperimentController(config, false);
                return controller.run(listener);
            }

            @Override
            protected void done() {
                drainTimer.stop();
                List<SamplePoint[]> remaining = buffer.drainAvailable(Integer.MAX_VALUE);
                if (!remaining.isEmpty()) {
                    scatterPanel.appendPoints(remaining);
                    chartPanel.appendBatches(remaining);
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
                    storedExpCombo.setEnabled(true);
                    runTypeCombo.setEnabled(true);
                }
            }
        }.execute();
    }
}
