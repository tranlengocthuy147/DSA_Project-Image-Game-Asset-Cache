package b05.gui;
import javax.swing.*;

import b05.model.CacheMetrics;

import java.awt.*;
public class CacheMetricsPanel extends JPanel {
    private JLabel requestsValue;
    private JLabel hitsValue;
    private JLabel missesValue;
    private JLabel hitRateValue;
    private JLabel evictionsValue;
    private JLabel fetchCostValue;
    private JLabel p95Value;
    
    public CacheMetricsPanel() {
    setLayout(new GridLayout(4, 2, 10, 10));
    setBorder(BorderFactory.createTitledBorder("Cache Metrics"));
    // Initialize ALL labels first
    requestsValue = new JLabel("-");
    hitsValue = new JLabel("-");
    missesValue = new JLabel("-");
    hitRateValue = new JLabel("-");
    evictionsValue = new JLabel("-");
    fetchCostValue = new JLabel("-");
    p95Value = new JLabel("-");

    // Add metric components
    add(createMetricItem("Total Requests:", requestsValue));
    add(createMetricItem("Cache Hits:", hitsValue));

    add(createMetricItem("Cache Misses:", missesValue));
    add(createMetricItem("Hit Rate:", hitRateValue));

    add(createMetricItem("Total Evictions:", evictionsValue));
    add(createMetricItem("Total Fetch Cost:", fetchCostValue));
    add(createMetricItem("P95 Request Delay:", p95Value));
}

    // Create one metric display item
    private JPanel createMetricItem(
            String title,
            JLabel valueLabel) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));

        valueLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(titleLabel);
        panel.add(valueLabel);

        return panel;
    }

    // Update GUI using actual CacheMetrics data
    public void updateMetrics(CacheMetrics metrics) {
        requestsValue.setText(String.valueOf(metrics.getTotalRequests()));
        hitsValue.setText(String.valueOf(metrics.getHits()));
        missesValue.setText(String.valueOf(metrics.getMisses()));
        hitRateValue.setText(String.format("%.2f%%", metrics.getHitRate() * 100.0));
        evictionsValue.setText(String.valueOf(metrics.getEvictions()));
        fetchCostValue.setText(String.format("%.2f", metrics.getTotalFetchCost()));
        p95Value.setText(String.format("%.2f ms", metrics.getP95RequestDelay()));
    }

    // Reset displayed values
    public void resetMetrics() {
        requestsValue.setText("-");
        hitsValue.setText("-");
        missesValue.setText("-");
        hitRateValue.setText("-");
        evictionsValue.setText("-");
        fetchCostValue.setText("-");
        p95Value.setText("-");
    }

    }



    
