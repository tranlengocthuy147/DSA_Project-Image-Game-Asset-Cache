package b05.model;
import java.util.List;
public class CacheResult {
    private String assetId;
    private boolean hit;

    private List<String> evictedIds;
    private List<String> residentIds;

    private long usedBytes;
    private long capacityBytes;

    public CacheResult(
            String assetId,
            boolean hit,
            List<String> evictedIds,
            List<String> residentIds,
            long usedBytes,
            long capacityBytes) {

        this.assetId = assetId;
        this.hit = hit;
        this.evictedIds = List.copyOf(evictedIds);
        this.residentIds = List.copyOf(residentIds);
        this.usedBytes = usedBytes;
        this.capacityBytes = capacityBytes;
    }

    public String getAssetId() {
        return assetId;
    }

    public boolean isHit() {
        return hit;
    }

    public List<String> getEvictedIds() {
        return evictedIds;
    }

    public List<String> getResidentIds() {
        return residentIds;
    }

    public long getUsedBytes() {
        return usedBytes;
    }

    public long getCapacityBytes() {
        return capacityBytes;
    }
    
}
