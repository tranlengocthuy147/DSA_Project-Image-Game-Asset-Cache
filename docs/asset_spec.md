# Asset Catalog Specification

## 1. Overview

This dataset is designed for Topic B05: Image and Game-Asset Cache under a Memory Cap.

The catalog provides a shared dataset for the LRU and LFU cache algorithms, workload generation, benchmarking, and GUI integration.

## 2. Dataset Configuration

| Parameter | Value |
|---|---|
| Total assets | 240 |
| Asset IDs | A001–A240 |
| Random seed | 42 |
| Minimum allowed asset size | 64 KiB |
| Maximum allowed asset size | 1024 KiB |
| Cache capacity | 16 MiB (16,777,216 bytes) |
| Size distribution | Discrete uniform distribution |
| Image format | PNG |
| Image dimensions | 16 × 16 pixels |

## 3. Data Schema

| Field | Data Type | Description |
|---|---|---|
| asset_id | String | Unique identifier of an asset |
| size_bytes | Integer | Simulated asset size in bytes |
| fetch_cost | Double | Simulated cost of fetching an asset from slow storage |
| simulated_delay_ms | Double | Simulated delay of fetching an asset from slow storage |

## 4. Simulation Formulas

Asset size:

`size_bytes = size_kib × 1024`

Fetch cost:

`fetch_cost = size_bytes / 1024.0`

Simulated fetch delay:

`simulated_delay_ms = 5 + 0.05 × fetch_cost`

Fetch cost is expressed in simulated cost units. Delay is expressed in milliseconds.

These formulas represent a simplified simulation model rather than measurements of physical storage performance.

## 5. Image Mapping

Each asset is associated with a PNG image using its asset ID.

Image path convention:

`data/images/{asset_id}.png`

Examples:

- A001 → data/images/A001.png
- A002 → data/images/A002.png
- A240 → data/images/A240.png

Images are extracted from the Kenney Roguelike/RPG Pack.

The images are visual representations of simulated assets. Their physical file sizes are independent of the simulated sizes defined in the asset catalog.

Cache algorithms must use the size_bytes field for memory accounting, not the actual PNG file size.

## 6. Data Files

- assets.csv: Asset catalog in CSV format.
- assets.json: Equivalent asset catalog in JSON format.
- images/: PNG images associated with asset IDs.
- raw_images/: Original spritesheet and license.
- asset_spec.md: Dataset documentation.

## 7. Validation Criteria

- At least 200 assets.
- Unique asset IDs.
- Positive asset sizes within the configured range.
- Multiple distinct asset sizes.
- Total simulated catalog size greater than the cache capacity.
- One corresponding image for every asset ID.
- Consistent data between CSV and JSON.

## 8. Reproducibility

The asset catalog is generated using Java Random with a fixed seed of 42.

The image extraction process follows a deterministic row-by-row traversal of the original spritesheet and excludes empty and duplicate tiles.

The same configuration and source spritesheet are intended to produce the same dataset.

## 9. Fair Comparison Requirements

Both LRU and LFU must use:

- The same asset catalog.
- The same cache capacity.
- The same request trace.
- The same simulation cost and delay model.
- An empty initial cache before each benchmark run.

## 10. Image Source and License

Source: Kenney – Roguelike/RPG Pack

https://kenney.nl/assets/roguelike-rpg-pack

License: Creative Commons Zero (CC0), as provided in the original asset pack.

The original license file is retained in the raw_images directory.
