package org.MontCarolPI.ui;

import org.MontCarolPI.config.SimulationConfig;
import org.MontCarolPI.experiment.ExperimentResult;
import org.MontCarolPI.experiment.PiExperimentRunner;
import org.MontCarolPI.experiment.VisualizationDataService;
import org.MontCarolPI.store.ExperimentStore;
import org.MontCarolPI.validation.InputValidator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;

public final class PiExperimentGui extends JFrame {

    private static PiExperimentGui instance;

    private final PiExperimentRunner runner;
    private final Map<Integer, SimulationConfig> activeConfigs;

    private final JTextField idField = new JTextField("1", 4);
    private final JTextField pointsField = new JTextField("600000000", 11);
    private final JTextField threadsField = new JTextField("1", 4);
    private final JCheckBox parallelCheck = new JCheckBox("Parallel", true);
    private final JCheckBox recordOnlyCheck = new JCheckBox("Record Only", false);
    private final JButton runBtn = new JButton("Run Experiment");
    private final JLabel statusLabel = new JLabel("Ready");

    private final ScatterPlotPanel scatterPanel = new ScatterPlotPanel();
    private final ConvergenceChartPanel chartPanel = new ConvergenceChartPanel();

    private PiExperimentGui(PiExperimentRunner runner, Map<Integer, SimulationConfig> activeConfigs) {
        super("Monte Carlo Pi Experiment");
        this.runner = runner;
        this.activeConfigs = activeConfigs;
        setupLayout();
        loadSelectedConfig();
    }

    public static void open(PiExperimentRunner runner, Map<Integer, SimulationConfig> activeConfigs) {
        SwingUtilities.invokeLater(() -> {
            if (instance == null || !instance.isDisplayable()) {
                instance = new PiExperimentGui(runner, activeConfigs);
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

        topBar.add(new JLabel("Exp ID:"));
        topBar.add(idField);
        topBar.add(new JLabel("Total Points:"));
        topBar.add(pointsField);
        topBar.add(new JLabel("Threads:"));
        topBar.add(threadsField);
        topBar.add(parallelCheck);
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

        runBtn.addActionListener(e -> onRunClicked());

        setMinimumSize(new Dimension(1120, 620));
        setPreferredSize(new Dimension(1280, 680));
        pack();
        setLocationRelativeTo(null);
    }

    private void onRunClicked() {
        SimulationConfig config;
        try {
            config = InputValidator.parseConfigForm(
                    idField.getText(),
                    pointsField.getText(),
                    threadsField.getText(),
                    parallelCheck.isSelected(),
                    recordOnlyCheck.isSelected()
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        runner.applyConfigs(List.of(config));
        activeConfigs.put(config.getExperimentId(), config);
        runBtn.setEnabled(false);
        statusLabel.setText("Running #" + config.getExperimentId() + "...");

        new SwingWorker<ExperimentResult, Void>() {
            @Override
            protected ExperimentResult doInBackground() {
                ExperimentStore.OutcomeRecord stored = runner.runExperiment(config.getExperimentId());
                return VisualizationDataService.buildResult(config, stored);
            }

            @Override
            protected void done() {
                try {
                    ExperimentResult res = get();
                    scatterPanel.setPoints(res.visualPoints());
                    chartPanel.setResult(res);
                    statusLabel.setText("Done (#" + res.experimentId() + ", " + res.runTimeMs() + " ms)");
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

    private void loadSelectedConfig() {
        try {
            int id = InputValidator.parsePositiveInt(idField.getText(), "Experiment ID");
            SimulationConfig existing = activeConfigs.get(id);
            if (existing != null) {
                pointsField.setText(Long.toString(existing.getTotalPoints()));
                threadsField.setText(Integer.toString(existing.getNumThreads()));
                parallelCheck.setSelected(existing.isParallel());
                recordOnlyCheck.setSelected(existing.isRecordOnly());
            }
        } catch (IllegalArgumentException ignored) {
        }
    }
}
