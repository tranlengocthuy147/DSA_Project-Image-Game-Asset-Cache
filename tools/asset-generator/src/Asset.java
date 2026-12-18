public class Asset {

    // Attributes
    private final String assetId;
    private final int sizeBytes;
    private final double fetchCost;
    private final double simulatedDelayMs;

    public Asset(String assetId, int sizeBytes) {

        this.assetId = assetId;
        this.sizeBytes = sizeBytes;
        this.fetchCost = sizeBytes / 1024.0;
        this.simulatedDelayMs = 5 + 0.05 * fetchCost;
    }

    public String getAssetId() {
        return assetId;
    }

    public int getSizeBytes() {
        return sizeBytes;
    }

    public double getFetchCost() {
        return fetchCost;
    }

    public double getSimulatedDelayMs() {
        return simulatedDelayMs;
    }
}
