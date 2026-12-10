package b05;

import b05.data.AssetCatalogLoader;
import b05.engine.LFUCacheEngine;
import b05.gui.MainFrame;
import b05.integration.CacheController;
import b05.model.Asset;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    private static final long CACHE_CAPACITY_BYTES = 16L * 1024 * 1024;

    public static void main(String[] args) {
        List<Asset> assets;

        try {
            assets = AssetCatalogLoader.load(
                    Path.of("data", "assets.csv"));
            System.out.println("Loaded assets: " + assets.size());
        } catch (IOException exception) {
            System.err.println("Could not load the asset catalog.");
            exception.printStackTrace();
            return;
        }

        Map<String, Asset> catalog = new HashMap<>();
        for (Asset asset : assets) {
            catalog.put(asset.getAssetId(), asset);
        }

        CacheController controller = new CacheController(
                new LFUCacheEngine(catalog, CACHE_CAPACITY_BYTES));
        Path imageDirectory = Path.of("data", "images");

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(
                    assets, controller, CACHE_CAPACITY_BYTES, imageDirectory);
            frame.setVisible(true);
        });
    }
}