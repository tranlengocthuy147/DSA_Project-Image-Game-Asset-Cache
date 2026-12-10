package b05.integration;
import b05.engine.CacheEngine;
import b05.model.Asset;
import b05.model.CacheResult;
import b05.model.CacheMetrics;
public class CacheController {
    private CacheEngine engine;
    public CacheController(CacheEngine engine) {
        this.engine = engine;
    }
    public void setEngine(CacheEngine engine) {
        this.engine = engine;
    }
    public void reset(long capacityBytes) {
        engine.reset(capacityBytes);
    }
    public CacheResult requestAsset(Asset asset) {
        return engine.request(asset);
    }
    public CacheMetrics getMetrics() {
        return engine.metrics();
    }
    
}
