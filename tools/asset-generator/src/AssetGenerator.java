import java.util.ArrayList;
import java.util.Random;

public class AssetGenerator {

    private static final int ASSET_COUNT = 240;
    private static final int MIN_SIZE_KIB = 64;
    private static final int MAX_SIZE_KIB = 1024;
    private static final int SEED = 42;

    public static ArrayList<Asset> generateAssets() {

        ArrayList<Asset> assets = new ArrayList<>();

        Random random = new Random(SEED);

        for (int i = 1; i <= ASSET_COUNT; i++) {

            // Generate asset ID
            String assetId = String.format("A%03d", i);

            // Generate random asset size
            int sizeKiB = MIN_SIZE_KIB + random.nextInt( MAX_SIZE_KIB - MIN_SIZE_KIB + 1);

            // Convert KiB to bytes
            int sizeBytes = sizeKiB * 1024;

            // Create an Asset object
            Asset asset = new Asset(assetId, sizeBytes);

            // Add asset to the list
            assets.add(asset);
        }

        return assets;
    }
}
