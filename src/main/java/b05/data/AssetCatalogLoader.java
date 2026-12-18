package b05.data;

import b05.model.Asset;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class AssetCatalogLoader {

    private static final String EXPECTED_HEADER = "asset_id,size_bytes,fetch_cost,simulated_delay_ms";
    private static final int EXPECTED_ASSET_COUNT = 240;

    private AssetCatalogLoader() {
    }

    public static List<Asset> load(Path csvPath) throws IOException {
        if (csvPath == null) {
            throw new IllegalArgumentException("CSV path cannot be null");
        }

        List<Asset> assets = new ArrayList<>();
        Set<String> assetIds = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                throw new IOException("CSV file is empty: " + csvPath);
            }

            if (header.startsWith("\uFEFF")) {
                header = header.substring(1);
            }

            if (!EXPECTED_HEADER.equals(header.trim())) {
                throw new IOException("Unexpected CSV header in " + csvPath + ". Expected: " + EXPECTED_HEADER + ", found: " + header);          
            }
            String row;
            int lineNumber = 1;
            while ((row = reader.readLine()) != null) {
                lineNumber++;
                if (row.isBlank()) {
                    continue;
                }

                String[] columns = row.split(",", -1);
                if (columns.length != 4) {
                    throw new IOException("Expected 4 columns at CSV line " + lineNumber + ", found " + columns.length);          
                }

                String assetId = columns[0].trim();
                if (assetId.isEmpty()) {
                    throw new IOException("Asset ID is empty at CSV line " + lineNumber);
                            
                }
                if (!assetIds.add(assetId)) {
                    throw new IOException("Duplicate asset ID '" + assetId + "' at CSV line " + lineNumber);      
                }

                long sizeBytes;
                double fetchCost;
                double simulatedDelayMs;
                try {
                    sizeBytes = Long.parseLong(columns[1].trim());
                    fetchCost = Double.parseDouble(columns[2].trim());
                    simulatedDelayMs = Double.parseDouble(columns[3].trim());
                } catch (NumberFormatException exception) {
                    throw new IOException("Invalid number at CSV line " + lineNumber + ": " + row,exception);
                }

                if (sizeBytes <= 0) {
                    throw new IOException("Asset size must be positive at CSV line " + lineNumber);
                            
                }
                if (!Double.isFinite(fetchCost) || fetchCost < 0) {
                    throw new IOException("Fetch cost must be finite and nonnegative at CSV line " + lineNumber);
                }
                if (!Double.isFinite(simulatedDelayMs) || simulatedDelayMs < 0) {
                    throw new IOException("Simulated delay must be finite and nonnegative " + "at CSV line " + lineNumber);
                            
                }

                assets.add(new Asset(assetId,assetId + ".png",sizeBytes, fetchCost, simulatedDelayMs));                      
            }
        }

        if (assets.size() != EXPECTED_ASSET_COUNT) {
            throw new IOException("Expected " + EXPECTED_ASSET_COUNT + " assets, but loaded " + assets.size() + " from " + csvPath);           
                            
        }

        return List.copyOf(assets);
    }
}