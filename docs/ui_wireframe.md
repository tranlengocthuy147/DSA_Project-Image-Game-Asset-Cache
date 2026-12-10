
# B05 – UI Wireframe

## 1. Project Information

Project: Image and Game-Asset Cache under a Memory Cap

GUI Framework: Java Swing

## 2. Main GUI Components

### 2.1 Control Panel
- Algorithm selector: LRU / LFU
- Workload selector:
  - Sequential Scrolling
  - Repeated Favorites
  - Sudden Scene Change
- Run button
- Pause button
- Reset button

### 2.2 Metrics Panel
- Total Requests
- Cache Hits
- Cache Misses
- Hit Rate
- Total Evictions
- P95 Request Delay

### 2.3 Cache Occupancy
- Current Used Bytes
- Maximum Capacity: 16 MB
- Memory Occupancy Bar

### 2.4 Asset Gallery
- Asset Thumbnail
- Asset Name
- Asset Size
- Cache Status

### 2.5 Request Timeline
- Request History
- HIT Events
- MISS Events
- EVICTION Events
- Evicted Asset Information

## 3. GUI Layout

- Top: Project title
- Upper section: Control Panel
- Middle section: Metrics and Cache Occupancy
- Lower section: Asset Gallery
- Bottom section: Request Timeline

## 4. Mock Data

The initial GUI uses mock data for development.
Real LRU/LFU results will replace mock data
after integration.
