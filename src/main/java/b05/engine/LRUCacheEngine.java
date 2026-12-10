package b05.engine;

import b05.model.Asset;
import b05.model.CacheMetrics;
import b05.model.CacheResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LRUCacheEngine implements CacheEngine {

    private final Map<String, Asset> catalog;
    private final List<Double> requestDelays = new ArrayList<>();
    private LinkedHashMap<String, Asset> cache;
    private long capacityBytes;
    private long usedBytes;
    private long peakCacheBytes;
    private int hits;
    private int misses;
    private int evictions;
    private double totalFetchCost;

    public LRUCacheEngine(Map<String, Asset> catalog, long capacityBytes) {
        if (catalog == null) {
            throw new IllegalArgumentException("Asset catalog cannot be null");
        }

        this.catalog = Map.copyOf(catalog);
        reset(capacityBytes);
    }

    @Override
    public void reset(long capacityBytes) {
        if (capacityBytes < 0) {
            throw new IllegalArgumentException("Capacity must be nonnegative");
        }

        this.capacityBytes = capacityBytes;
        this.usedBytes = 0;
        this.peakCacheBytes = 0;
        this.hits = 0;
        this.misses = 0;
        this.evictions = 0;
        this.totalFetchCost = 0.0;
        this.requestDelays.clear();
        this.cache = new LinkedHashMap<>(16, 0.75f, true);
    }

    @Override
    public CacheResult request(Asset asset) {
        if (asset == null) {
            throw new IllegalArgumentException("Asset cannot be null");
        }

        Asset knownAsset = catalog.get(asset.getAssetId());
        if (knownAsset == null) {
            throw new IllegalArgumentException(
                    "Unknown asset: " + asset.getAssetId());
        }

        List<String> evictedIds = new ArrayList<>();
        boolean hit = cache.get(knownAsset.getAssetId()) != null;
        double delayMs = 0.0;

        if (hit) {
            hits++;
        } else {
            misses++;
            totalFetchCost += knownAsset.getFetchCost();
            delayMs = knownAsset.getSimulatedDelayMs();

            if (knownAsset.getSizeBytes() <= capacityBytes) {
                while (knownAsset.getSizeBytes() > capacityBytes - usedBytes) {
                    evictedIds.add(evictLeastRecentlyUsed());
                }

                cache.put(knownAsset.getAssetId(), knownAsset);
                usedBytes += knownAsset.getSizeBytes();
                peakCacheBytes = Math.max(peakCacheBytes, usedBytes);
            }
        }

        requestDelays.add(delayMs);
        return new CacheResult(
                knownAsset.getAssetId(),
                hit,
                evictedIds,
                List.copyOf(cache.keySet()),
                usedBytes,
                capacityBytes);
    }

    private String evictLeastRecentlyUsed() {
        Iterator<Map.Entry<String, Asset>> iterator =
                cache.entrySet().iterator();
        if (!iterator.hasNext()) {
            throw new IllegalStateException(
                    "Cannot evict from an empty cache");
        }

        Map.Entry<String, Asset> leastRecentlyUsed = iterator.next();
        iterator.remove();
        usedBytes -= leastRecentlyUsed.getValue().getSizeBytes();
        evictions++;
        return leastRecentlyUsed.getKey();
    }

    @Override
    public CacheMetrics metrics() {
        int totalRequests = Math.addExact(hits, misses);
        double hitRate = totalRequests == 0
                ? 0.0
                : (double) hits / totalRequests;

        return new CacheMetrics(
                totalRequests,
                hits,
                misses,
                evictions,
                usedBytes,
                peakCacheBytes,
                hitRate,
                totalFetchCost,
                calculateP95RequestDelay());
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
