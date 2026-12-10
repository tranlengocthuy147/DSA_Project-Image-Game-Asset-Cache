package b05.model;

public class CacheMetrics {
    private int totalRequests;
    private int hits;
    private int misses;
    private int evictions;

    private long usedBytes;
    private long peakCacheBytes;

    private double hitRate;
    private double totalFetchCost;
    private double p95RequestDelay;

    public CacheMetrics(
            int totalRequests,
            int hits,
            int misses,
            int evictions,
            long usedBytes,
            long peakCacheBytes,
            double hitRate,
            double totalFetchCost,
            double p95RequestDelay) {

        this.totalRequests = totalRequests;
        this.hits = hits;
        this.misses = misses;
        this.evictions = evictions;
        this.usedBytes = usedBytes;
        this.peakCacheBytes = peakCacheBytes;
        this.hitRate = hitRate;
        this.totalFetchCost = totalFetchCost;
        this.p95RequestDelay = p95RequestDelay;
    }

    public int getTotalRequests() {
        return totalRequests;
    }

    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return misses;
    }

    public int getEvictions() {
        return evictions;
    }

    public long getUsedBytes() {
        return usedBytes;
    }

    public long getPeakCacheBytes() {
        return peakCacheBytes;
    }

    public double getHitRate() {
        return hitRate;
    }

    public double getTotalFetchCost() {
        return totalFetchCost;
    }

    public double getP95RequestDelay() {
        return p95RequestDelay;
    }
    
}
