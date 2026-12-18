
package b05.gui;

import b05.engine.LFUCacheEngine;
import b05.engine.LRUCacheEngine;
import b05.integration.CacheController;
import b05.model.Asset;
import b05.model.CacheMetrics;
import b05.model.CacheResult;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;

public class MainFrame extends JFrame {

    private final List<Asset> assets;
    private final Map<String, Asset> catalog;
    private final CacheController controller;
    private final long capacityBytes;

    private final CachePanel controlPanel;
    private final CacheMetricsPanel metricsPanel;
    private final CacheOccupancyPanel occupancyPanel;
    private final AssetGalleryPanel galleryPanel;
    private final TimelinePanel timelinePanel;
    private final Object pauseLock = new Object();
    private SwingWorker<Void, SimulationUpdate> simulationWorker;
    private boolean paused;

    private record SimulationUpdate(
            Asset asset,
            CacheResult result,
            CacheMetrics metrics) {
    }

    public MainFrame(
            List<Asset> assets,
            CacheController controller,
            long capacityBytes,
            Path imagesDirectory) {

        if (assets == null || assets.isEmpty()) {
            throw new IllegalArgumentException("Asset list cannot be empty");
        }
        if (controller == null) {
            throw new IllegalArgumentException("Cache controller cannot be null");
        }
        if (capacityBytes <= 0) {
            throw new IllegalArgumentException("Cache capacity must be positive");
        }

        this.assets = List.copyOf(assets);
        this.catalog = new HashMap<>();
        for (Asset asset : this.assets) {
            this.catalog.put(asset.getAssetId(), asset);
        }
        this.controller = controller;
        this.capacityBytes = capacityBytes;

        setTitle("B05 - Image and Game-Asset Cache");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        // 1. Title Panel
        JPanel titlePanel = new JPanel();

        JLabel titleLabel = new JLabel("Image and Game-Asset Cache Simulator");

        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        titlePanel.add(titleLabel);

        controlPanel = new CachePanel();
        metricsPanel = new CacheMetricsPanel();
        occupancyPanel = new CacheOccupancyPanel();
        galleryPanel = new AssetGalleryPanel(this.assets, imagesDirectory);
        timelinePanel = new TimelinePanel();

        JPanel topPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        topPanel.add(controlPanel);
        topPanel.add(metricsPanel);

        JPanel middlePanel = new JPanel(new GridLayout(1, 2, 10, 10));
        middlePanel.add(occupancyPanel);
        middlePanel.add(galleryPanel);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.add(topPanel, BorderLayout.NORTH);
        contentPanel.add(middlePanel, BorderLayout.CENTER);
        contentPanel.add(timelinePanel, BorderLayout.SOUTH);

        add(titlePanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        controlPanel.setRunAction(this::runSimulation);
        controlPanel.setPauseAction(this::togglePause);
        controlPanel.setResetAction(this::resetSimulation);
        occupancyPanel.updateOccupancy(0, capacityBytes);
        metricsPanel.updateMetrics(controller.getMetrics());
    }

    private void runSimulation() {
        if (simulationWorker != null && !simulationWorker.isDone()) {
            return;
        }

        configureSelectedEngine();
        controller.reset(capacityBytes);
        timelinePanel.clearTimeline();
        galleryPanel.setResidentIds(Set.of());

        List<Asset> requests = createWorkload(controlPanel.getSelectedWorkload());
        String algorithm = controlPanel.getSelectedAlgorithm();
        String workload = controlPanel.getSelectedWorkload();
        synchronized (pauseLock) {
            paused = false;
        }
        controlPanel.setSimulationRunning(true);
        controlPanel.setStatus("Running " + algorithm + " - " + workload);

        simulationWorker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws InterruptedException {
                for (Asset asset : requests) {
                    synchronized (pauseLock) {
                        while (paused && !isCancelled()) {
                            pauseLock.wait();
                        }
                    }
                    if (isCancelled()) {
                        break;
                    }

                    CacheResult result = controller.requestAsset(asset);
                    publish(new SimulationUpdate(
                            asset, result, controller.getMetrics()));
                    Thread.sleep(10);
                }
                return null;
            }

            @Override
            protected void process(List<SimulationUpdate> updates) {
                for (SimulationUpdate update : updates) {
                    CacheResult result = update.result();
                    String eventType = result.isHit() ? "HIT" : "MISS";
                    String message = result.isHit()
                            ? update.asset().getName() + " found in cache"
                            : update.asset().getName() + " loaded from storage";
                    timelinePanel.addEvent(
                            eventType, result.getAssetId(), message);

                    for (String evictedId : result.getEvictedIds()) {
                        timelinePanel.addEvent(
                                "EVICTION", evictedId, "removed from cache");
                    }

                    CacheMetrics metrics = update.metrics();
                    metricsPanel.updateMetrics(metrics);
                    occupancyPanel.updateOccupancy(
                            result.getUsedBytes(), capacityBytes);
                    galleryPanel.setResidentIds(
                            Set.copyOf(result.getResidentIds()));
                }
            }

            @Override
            protected void done() {
                try {
                    get();
                    CacheMetrics metrics = controller.getMetrics();
                    metricsPanel.updateMetrics(metrics);
                    occupancyPanel.updateOccupancy(
                            metrics.getUsedBytes(), capacityBytes);
                    controlPanel.setStatus(
                            "Completed " + requests.size()
                                    + " requests using " + algorithm);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    controlPanel.setStatus("Interrupted");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    controlPanel.setStatus("Failed");
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            cause == null ? exception.getMessage()
                                    : cause.getMessage(),
                            "Simulation failed",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    synchronized (pauseLock) {
                        paused = false;
                        pauseLock.notifyAll();
                    }
                    controlPanel.setPaused(false);
                    controlPanel.setSimulationRunning(false);
                    simulationWorker = null;
                }
            }
        };
        simulationWorker.execute();
    }

    private void togglePause() {
        synchronized (pauseLock) {
            if (simulationWorker == null || simulationWorker.isDone()) {
                return;
            }
            paused = !paused;
            controlPanel.setPaused(paused);
            controlPanel.setStatus(paused ? "Paused" : "Running");
            if (!paused) {
                pauseLock.notifyAll();
            }
        }
    }

    private List<Asset> createWorkload(String workloadName) {
        int assetCount = assets.size();
        List<Asset> requests = new ArrayList<>(assetCount);

        if ("Sequential Scrolling".equals(workloadName)) {
            requests.addAll(assets);
            return requests;
        }

        if ("Repeated Favorites".equals(workloadName)) {
            int favoriteCount = Math.min(20, assetCount);
            for (int i = 0; i < assetCount; i++) {
                requests.add(assets.get(i % favoriteCount));
            }
            return requests;
        }

        if ("Sudden Scene Change".equals(workloadName)) {
            int phaseBoundary = (assetCount + 1) / 2;
            int windowSize = Math.max(1, Math.min(30, phaseBoundary));
            int secondWindowStart = Math.min(windowSize, assetCount - 1);
            int secondWindowSize = Math.max(
                    1, Math.min(30, assetCount - secondWindowStart));

            for (int i = 0; i < assetCount; i++) {
                if (i < phaseBoundary) {
                    requests.add(assets.get(i % windowSize));
                } else {
                    int index = secondWindowStart
                            + ((i - phaseBoundary) % secondWindowSize);
                    requests.add(assets.get(index));
                }
            }
            return requests;
        }

        throw new IllegalArgumentException(
                "Unsupported workload: " + workloadName);
    }

    private void resetSimulation() {
        configureSelectedEngine();
        controller.reset(capacityBytes);
        timelinePanel.clearTimeline();
        metricsPanel.updateMetrics(controller.getMetrics());
        occupancyPanel.updateOccupancy(0, capacityBytes);
        galleryPanel.setResidentIds(Set.of());
        controlPanel.setStatus("Ready");
    }

    private void configureSelectedEngine() {
        String algorithm = controlPanel.getSelectedAlgorithm();
        if ("LRU".equals(algorithm)) {
            controller.setEngine(new LRUCacheEngine(catalog, capacityBytes));
        } else if ("LFU".equals(algorithm)) {
            controller.setEngine(new LFUCacheEngine(catalog, capacityBytes));
        } else {
            throw new IllegalArgumentException(
                    "Unsupported cache algorithm: " + algorithm);
        }
    }
}
