package b05.gui;
import javax.swing.*;
import java.awt.*;

public class CacheOccupancyPanel extends JPanel {
    private JLabel usedMemoryValue;
    private JLabel capacityValue;
    private JLabel usagePercentValue;
    private JProgressBar occupancyBar;
    private static final long DEFAULT_CAPACITY = 16L * 1024 * 1024;
    public CacheOccupancyPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("Cache Occupancy"));
         // 1. Create labels
        usedMemoryValue = new JLabel("0 MB");
        capacityValue = new JLabel("16 MB");
        usagePercentValue = new JLabel("0%");

        // 2. Create progress bar
        occupancyBar = new JProgressBar(0, 100);
        occupancyBar.setValue(0);
        occupancyBar.setStringPainted(true);
        occupancyBar.setString("0%");

        // 3. Create information panel
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        infoPanel.add(new JLabel("Used Memory:"));
        infoPanel.add(usedMemoryValue);

        infoPanel.add(new JLabel("Maximum Capacity:"));
        infoPanel.add(capacityValue);

        // 4. Add components
        add(infoPanel, BorderLayout.NORTH);
        add(occupancyBar, BorderLayout.CENTER);
        add(usagePercentValue, BorderLayout.SOUTH);
        
        // Initialize display
        updateOccupancy(0, DEFAULT_CAPACITY);
    }

    // Update cache occupancy
    public void updateOccupancy(long usedBytes, long capacityBytes) {

        if (capacityBytes <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }

        if (usedBytes < 0) {
            throw new IllegalArgumentException("Used memory cannot be negative.");
        }

        double percentage = (double) usedBytes / capacityBytes * 100;

        int progress = (int) Math.round(percentage);

        // Progress bar cannot exceed 100%
        occupancyBar.setValue(Math.min(progress, 100));

        occupancyBar.setString(String.format("%.1f%%", percentage));

        usedMemoryValue.setText(formatMB(usedBytes));
        capacityValue.setText(formatMB(capacityBytes));

        usagePercentValue.setText(String.format("Memory Usage: %.1f%%", percentage));
    }
    // Convert bytes to MB
    private String formatMB(long bytes) {
        double mb = bytes / (1024.0 * 1024.0);
        return String.format("%.2f MB", mb);
    }

    // Reset occupancy
    public void resetOccupancy() {
        updateOccupancy(0, DEFAULT_CAPACITY);
    }
}
