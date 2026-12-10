import java.util.ArrayList;
import java.util.HashSet;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {

        // 1. Generate asset catalog
        ArrayList<Asset> assets = AssetGenerator.generateAssets();
        System.out.println("Total assets: " + assets.size());


        // 2. Display the first 5 assets
        for (int i = 0; i < 5; i++) {
            Asset asset = assets.get(i);

            System.out.println("Asset ID: " + asset.getAssetId());
            System.out.println("Size in bytes: " + asset.getSizeBytes());
            System.out.println("Fetch Cost: " + asset.getFetchCost());
            System.out.printf("Simulated Delay: %.2f ms%n", asset.getSimulatedDelayMs());
        }


        // 3. Calculate total asset size
        long totalBytes = 0;
        final long CACHE_CAPACITY = 16 * 1024 * 1024;

        for (Asset asset : assets) {
            totalBytes = totalBytes + asset.getSizeBytes();
        }


        // 4. Display catalog statistics
        System.out.println("----ASSET CATALOG SUMMARY----");

        System.out.println("Total assets: " + assets.size());
        System.out.println("Total asset bytes: " + totalBytes);
        System.out.printf("Total asset size: %.2f MiB%n", totalBytes / (1024.0 * 1024));
        System.out.println("Cache capacity: " + CACHE_CAPACITY);


        // 5. Validate total asset size
        if (totalBytes > CACHE_CAPACITY) {
            System.out.println("PASS: Total asset size exceeds cache capacity.");
        } else {
            System.out.println("FAIL: Total asset size does not exceed cache capacity.");
        }


        // 6. Validate unique asset IDs
        HashSet<String> assetIds = new HashSet<>();
        boolean hasDuplicate = false;

        for (Asset asset : assets) {
            String id = asset.getAssetId();
            boolean isAdded = assetIds.add(id);

            if (isAdded == false) {
                hasDuplicate = true;
                System.out.println("Duplicate ID: " + id);
            }
        }


        // 7. Display ID validation results
        System.out.println("Unique asset IDs: " + assetIds.size());

        if (hasDuplicate == false) {
            System.out.println("PASS: All asset IDs are unique.");
        } else {
            System.out.println("FAIL: Duplicate asset IDs detected.");
        }


        // 8. Initialize size statistics
        int minSize = Integer.MAX_VALUE;
        int maxSize = Integer.MIN_VALUE;
        boolean hasInvalidSize = false;
        HashSet<Integer> uniqueSizes = new HashSet<>();

        final int MIN_ALLOWED_SIZE = 64 * 1024;
        final int MAX_ALLOWED_SIZE = 1024 * 1024;


        // 9. Analyze all asset sizes
        for (Asset asset : assets) {
            int size = asset.getSizeBytes();

            // Find minimum size
            if (size < minSize) {
                minSize = size;
            }

            // Find maximum size
            if (size > maxSize) {
                maxSize = size;
            }

            // Validate asset size
            if (size < MIN_ALLOWED_SIZE || size > MAX_ALLOWED_SIZE) {
                hasInvalidSize = true;
                System.out.println("Invalid size: " + asset.getAssetId());
            }

            // Record unique sizes
            uniqueSizes.add(size);
        }


        // 10. Calculate average size
        double averageSize = (double) totalBytes / assets.size();


        // 11. Display size statistics
        System.out.println("ASSET SIZE STATISTICS");

        System.out.println("Minimum size: " + minSize + " bytes");
        System.out.println("Maximum size: " + maxSize + " bytes");
        System.out.printf("Average size: %.2f bytes%n", averageSize);
        System.out.printf("Minimum size: %.2f KiB%n", minSize / 1024.0);
        System.out.printf("Maximum size: %.2f KiB%n", maxSize / 1024.0);
        System.out.printf("Average size: %.2f KiB%n", averageSize / 1024.0);
        System.out.println("Unique sizes: " + uniqueSizes.size());


        // 12. Validate number of assets
        if (assets.size() >= 200) {
            System.out.println("PASS: At least 200 assets.");
        } else {
            System.out.println("FAIL: Not enough assets.");
        }


        // 13. Validate asset sizes
        if (hasInvalidSize == false) {
            System.out.println("PASS: All asset sizes are valid.");
        } else {
            System.out.println("FAIL: Invalid asset sizes detected.");
        }


        // 14. Validate size diversity
        if (uniqueSizes.size() > 1) {
            System.out.println("PASS: Assets have varying sizes.");
        } else {
            System.out.println("FAIL: All assets have the same size.");
        }


        // 15. Check overall catalog validity
        boolean isCatalogValid = true;

        if (assets.size() < 200) {
            isCatalogValid = false;
        }

        if (totalBytes <= CACHE_CAPACITY) {
            isCatalogValid = false;
        }

        if (hasDuplicate == true) {
            isCatalogValid = false;
        }

        if (hasInvalidSize == true) {
            isCatalogValid = false;
        }

        if (uniqueSizes.size() <= 1) {
            isCatalogValid = false;
        }


        // 16. Export asset catalog
        if (isCatalogValid == true) {
            try {
                Files.createDirectories(Paths.get("data"));

                AssetExporter.exportToCSV(assets, "data/assets.csv");
                AssetExporter.exportToJSON(assets, "data/assets.json");

                ImagePreparer.prepareImages(assets, "data/raw_images/roguelikeSheet_transparent.png", "data/images");

                System.out.println("Asset catalog export completed.");

            } catch (IOException e) {
                System.out.println("ERROR: Cannot export asset catalog.");
                System.out.println(e.getMessage());
            }

        } else {
            System.out.println("FAIL: Asset catalog is invalid.");
            System.out.println("Export cancelled.");
        }
    }
}
