package b05.engine;
import java.util.*;

import java.util.*;

public class LFUCache {
    public record Asset (long sizeBytes, double fetchCost, double delayMs) {
        public Asset {
            if (sizeBytes <= 0) {
                throw new IllegalArgumentException("Size musst be positive");
            }
        }
    }

    public record Event(
        String assetId, boolean hit, List<String> evictedIds,
        Set<String> residentIds, long usedBytes,
        double fetchCost, double simulatedDelayMs
    ) {}

    public record Metrics(
        long hits, long misses, long evictions, 
        double totalFetchCost, long peakCacheBytes
    ) {
        public double hitRate() {
            long requests = hits + misses;
            return requests == 0 ? 0.0 : (double) hits / requests;
        }
    }

    private final Map<String, Asset> catalog;
    private final Map<String, Long> frequencies = new HashMap<>();
    private final TreeMap<Long, LinkedHashSet<String>> buckets = new TreeMap<>();

    private long capacityBytes, usedBytes, peakCacheBytes;
    private long hits, misses, evictions;
    private double totalFetchCost;

    public LFUCache(Map<String, Asset> catalog, long capacityBytes) {
        this.catalog = Map.copyOf(catalog);
        reset(capacityBytes);
    }

    public void reset(long capacityBytes) {
        if (capacityBytes < 0) {
            throw new IllegalArgumentException("Capacity must be nonnegative");
        }
        this.capacityBytes = capacityBytes;
        frequencies.clear();
        buckets.clear();
        usedBytes = peakCacheBytes = 0;
        hits = misses = evictions = 0;
        totalFetchCost = 0;
    }

    public Event request(String assetId) {
        Asset asset = catalog.get(assetId);
        if (asset == null) {
            throw new IllegalArgumentException("Unknown asset:" + assetId);
        }

        Long oldFrequency = frequencies.get(assetId);
        List<String> evictedIds = new ArrayList<>();
        double cost = 0;
        double delay = 0;

        if (oldFrequency != null) {
            hits ++;
            removeFromBucket(assetId, oldFrequency);
            addToBucket(assetId, oldFrequency + 1);
        } else {
            misses++;
            cost = asset.fetchCost();
            delay = asset.delayMs();
            totalFetchCost += cost;

            if (asset.sizeBytes() <= capacityBytes) {
                while (asset.sizeBytes() > capacityBytes - usedBytes) {
                    evictedIds.add(evictOne());
                }
                addToBucket(assetId,1);
                usedBytes += asset.sizeBytes();
                peakCacheBytes = Math.max(peakCacheBytes, usedBytes);
            }
        }
        return new Event(assetId, oldFrequency != null, List.copyOf(evictedIds), Set.copyOf(frequencies.keySet()), usedBytes, cost, delay);
    }

    public Metrics metrics() {
        return new Metrics(hits, misses, evictions, totalFetchCost, peakCacheBytes);
    }

    private void addToBucket(String assetId, long frequency) {
        buckets.computeIfAbsent(frequency, ignored -> new LinkedHashSet<>()).add(assetId);
        frequencies.put(assetId, frequency);
    }

    private void removeFromBucket(String assetId, long frequency) {
        LinkedHashSet<String> bucket = buckets.get(frequency);
        bucket.remove(assetId);
        if (bucket.isEmpty()) {
            buckets.remove(frequency);
        }
    }

    private String evictOne() {
        var lowest = buckets.firstEntry();
        String victim = lowest.getValue().iterator().next();

        removeFromBucket(victim, lowest.getKey());
        frequencies.remove(victim);
        usedBytes -= catalog.get(victim).sizeBytes();
        evictions ++;
        return victim;
    }
}