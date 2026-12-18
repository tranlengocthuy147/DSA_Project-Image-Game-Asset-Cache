
package b05.gui;

import javax.swing.*;
import java.awt.*;

import b05.model.CacheEvent;

public class TimelinePanel extends JPanel {

    private DefaultListModel<String> eventModel;
    private JList<String> eventList;

    public TimelinePanel() {
        // 1. Set panel layout
        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createTitledBorder("Request Timeline"));

        setPreferredSize(new Dimension(0, 150));

        // 2. Create event list model
        eventModel = new DefaultListModel<>();

        // 3. Create event list
        eventList = new JList<>(eventModel);

        eventList.setFont(new Font("Arial", Font.PLAIN, 12));

        eventList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 4. Add colors for different event types
        eventList.setCellRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel)
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String event = value.toString();
                if (event.startsWith("[HIT]")) {
                    label.setForeground(new Color(0, 140, 0));
                } else if (event.startsWith("[MISS]")) {
                    label.setForeground(new Color(200, 130, 0));

                } else if (event.startsWith("[EVICTION]")) {
                    label.setForeground(Color.RED);
                }

                return label;
            }
        });

        // 5. Add scroll bar
        JScrollPane scrollPane = new JScrollPane(eventList);

        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        add(scrollPane, BorderLayout.CENTER);

        // 6. Add clear button
        JButton clearButton = new JButton("Clear Timeline");

        clearButton.addActionListener(e -> clearTimeline());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttonPanel.add(clearButton);

        add(buttonPanel, BorderLayout.SOUTH);

    }

    // Add one event to the timeline
    public void addEvent(String eventType, String assetId, String message) {

        String event = String.format("[%s] Asset ID: %s - %s", eventType.toUpperCase(), assetId, message);

        eventModel.addElement(event);

        // Automatically scroll to the newest event
        int lastIndex = eventModel.size() - 1;

        eventList.ensureIndexIsVisible(lastIndex);
    }

    // Receive an event from CacheEvent
    public void addEvent(CacheEvent event) {

        addEvent(event.getEventType(), event.getAssetId(), event.getMessage());
    }

    // Clear all events
    public void clearTimeline() {

        eventModel.clear();
    }
}
