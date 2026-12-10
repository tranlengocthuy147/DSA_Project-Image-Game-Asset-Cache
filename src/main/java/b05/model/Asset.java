package b05.model;

public class Asset {

    private String assetId;
    private String name;
    private long sizeBytes;
    private double fetchCost;
    private double simulatedDelayMs;

    public Asset(String assetId, String name,
                 long sizeBytes, double fetchCost,double simulatedDelayMs) {

        if (assetId == null || assetId.isBlank()) {
            throw new IllegalArgumentException("Asset ID cannot be empty");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Asset name cannot be empty");
        }

        if (sizeBytes <= 0) {
            throw new IllegalArgumentException("Asset size must be positive");
        }

        this.assetId = assetId;
        this.name = name;
        this.sizeBytes = sizeBytes;
        this.fetchCost = fetchCost;
        this.simulatedDelayMs = simulatedDelayMs;
    }

    public String getAssetId() {
        return assetId;
    }
    public double getSimulatedDelayMs() {
        return simulatedDelayMs;
}

    public String getName() {
        return name;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public double getFetchCost() {
        return fetchCost;
    }
}