package b05.engine;
import b05.model.Asset;
import b05.model.CacheResult;
import b05.model.CacheMetrics;
public interface CacheEngine {
    void reset(long capacityBytes);

    CacheResult request(Asset asset);

    CacheMetrics metrics();
}



