package b05.model;

public class CacheEvent {
     private String eventType;
    private String assetId;
    private String message;

    public CacheEvent(String eventType, String assetId, String message) {
        this.eventType = eventType;
        this.assetId = assetId;
        this.message = message;
    }

    public String getEventType() {
        return eventType;
    }

    public String getAssetId() {
        return assetId;
    }

    public String getMessage() {
        return message;
    }
}
