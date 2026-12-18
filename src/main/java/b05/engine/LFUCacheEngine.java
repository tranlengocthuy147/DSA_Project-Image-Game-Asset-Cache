
package b05.engine;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.util.Collections;

import b05.model.Asset;
import b05.model.CacheResult;
import b05.model.CacheMetrics;

public class LFUCacheEngine implements CacheEngine {

    private final Map<String, Asset> catalog;

    private LFUCache lfuCache;

    private long capacityBytes;
    private long usedBytes;
    private final List<Double> requestDelays = new ArrayList<>();

    public LFUCacheEngine(Map<String, Asset> catalog, long capacityBytes) {

        this.catalog = new HashMap<>(catalog);

        reset(capacityBytes);
    }

    // Convert project Asset objects into LFU Asset records
    private Map<String, LFUCache.Asset> createLFUCatalog() {

        Map<String, LFUCache.Asset> lfuCatalog = new HashMap<>();

        for (Asset asset : catalog.values()) {

            LFUCache.Asset lfuAsset = new LFUCache.Asset(
                    asset.getSizeBytes(),
                    asset.getFetchCost(),
                    asset.getSimulatedDelayMs());

            lfuCatalog.put(asset.getAssetId(), lfuAsset);
        }

        return lfuCatalog;
    }

    @Override
    public void reset(long capacityBytes) {

        if (capacityBytes < 0) {
            throw new IllegalArgumentException("Capacity must be nonnegative");
        }

        this.capacityBytes = capacityBytes;
        this.usedBytes = 0;
        requestDelays.clear();

        lfuCache = new LFUCache(createLFUCatalog(), capacityBytes);
    }

    @Override
    public CacheResult request(Asset asset) {

        if (asset == null) {
            throw new IllegalArgumentException("Asset cannot be null");
        }

        Asset knownAsset = catalog.get(asset.getAssetId());

        if (knownAsset == null) {
            throw new IllegalArgumentException("Unknown asset: " + asset.getAssetId());
        }

        LFUCache.Event event = lfuCache.request(asset.getAssetId());
        requestDelays.add(event.simulatedDelayMs());

        usedBytes = event.usedBytes();

        List<String> residentIds = new ArrayList<>(event.residentIds());

        return new CacheResult(event.assetId(),event.hit(), event.evictedIds(),residentIds, event.usedBytes(), capacityBytes);
    }

    @Override
    public CacheMetrics metrics() {

        LFUCache.Metrics metrics = lfuCache.metrics();

        long totalRequests = metrics.hits() + metrics.misses();
        double p95RequestDelay = calculateP95RequestDelay();

        return new CacheMetrics(Math.toIntExact(totalRequests),Math.toIntExact(metrics.hits()),Math.toIntExact(metrics.misses()),
                Math.toIntExact(metrics.evictions()), usedBytes, metrics.peakCacheBytes(), metrics.hitRate(), metrics.totalFetchCost(), p95RequestDelay);
    }

    private double calculateP95RequestDelay() {
        if (requestDelays.isEmpty()) {
            return 0.0;
        }

        List<Double> sortedDelays = new ArrayList<>(requestDelays);
        Collections.sort(sortedDelays);
        int p95Index = (int) Math.ceil(0.95 * sortedDelays.size()) - 1;
        return sortedDelays.get(p95Index);
    }
}
