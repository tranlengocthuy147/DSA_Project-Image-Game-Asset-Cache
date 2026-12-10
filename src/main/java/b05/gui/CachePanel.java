package b05.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class CachePanel extends JPanel {

    private final JComboBox<String> algorithmCombo;
    private final JComboBox<String> workloadCombo;
    private final JButton runButton;
    private final JButton pauseButton;
    private final JButton resetButton;
    private final JLabel statusLabel;
    private Runnable runAction;
    private Runnable pauseAction;
    private Runnable resetAction;

    public CachePanel() {
        setLayout(new GridLayout(4, 1, 5, 5));
        setBorder(BorderFactory.createTitledBorder("Control Panel"));

        JPanel algorithmPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        algorithmPanel.add(new JLabel("Algorithm:"));
        algorithmCombo = new JComboBox<>(new String[]{"LRU", "LFU"});
        algorithmPanel.add(algorithmCombo);

        JPanel workloadPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        workloadPanel.add(new JLabel("Workload:"));
        workloadCombo = new JComboBox<>(new String[]{
            "Sequential Scrolling",
            "Repeated Favorites",
            "Sudden Scene Change"
        });
        workloadPanel.add(workloadCombo);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        runButton = new JButton("Run");
        pauseButton = new JButton("Pause");
        resetButton = new JButton("Reset");
        pauseButton.setEnabled(false);

        buttonPanel.add(runButton);
        buttonPanel.add(pauseButton);
        buttonPanel.add(resetButton);

        statusLabel = new JLabel("Status: Ready", SwingConstants.CENTER);
        add(algorithmPanel);
        add(workloadPanel);
        add(buttonPanel);
        add(statusLabel);

        runButton.addActionListener(e -> requireAction(runAction, "Run"));
        pauseButton.addActionListener(e -> requireAction(pauseAction, "Pause"));
        resetButton.addActionListener(e -> requireAction(resetAction, "Reset"));
    }

    public void setRunAction(Runnable runAction) {
        this.runAction = Objects.requireNonNull(runAction, "Run action cannot be null");
    }

    public void setPauseAction(Runnable pauseAction) {
        this.pauseAction = Objects.requireNonNull(
                pauseAction, "Pause action cannot be null");
    }

    public void setResetAction(Runnable resetAction) {
        this.resetAction = Objects.requireNonNull(resetAction, "Reset action cannot be null");
    }

    public void setSimulationRunning(boolean running) {
        runButton.setEnabled(!running);
        pauseButton.setEnabled(running);
        resetButton.setEnabled(!running);
        algorithmCombo.setEnabled(!running);
        workloadCombo.setEnabled(!running);
        if (!running) {
            pauseButton.setText("Pause");
        }
    }

    public void setPaused(boolean paused) {
        pauseButton.setText(paused ? "Resume" : "Pause");
    }

    private void requireAction(Runnable action, String actionName) {
        if (action == null) {
            throw new IllegalStateException(actionName + " action has not been configured");
        }
        action.run();
    }

    public String getSelectedAlgorithm() {
        return (String) algorithmCombo.getSelectedItem();
    }

    public String getSelectedWorkload() {
        return (String) workloadCombo.getSelectedItem();
    }

    public void setStatus(String status) {
        statusLabel.setText("Status: " + status);
    }
}
