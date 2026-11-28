# FPSBoost - Minecraft FPS Optimization Mod

A Fabric mod for Minecraft 1.21.11 that improves FPS through various rendering optimizations.

## Features

### Rendering Optimizations
- **Frustum Culling** - Skips rendering chunks outside the camera's view frustum
- **Occlusion Culling** - Skips chunks hidden behind other solid chunks
- **Chunk Cache** - Caches visibility results to avoid repeated frustum checks
- **Reduced Overdraw** - Optimizes render state to minimize overdraw

### Entity Optimizations
- **Entity Distance Culling** - Doesn't render entities beyond configured distance (default 64 blocks)
- **Block Entity Optimization** - Optimizes block entity rendering and queries

### Particle Optimizations
- **Particle Limit** - Caps maximum particles (default 4000)
- **Particle Distance Culling** - Doesn't render particles beyond configured distance (default 32 blocks)

### Memory Optimizations
- **Chunk Cache Size** - Configurable cache size (default 256 entries)
- **Texture Atlas Optimization** - Optimizes texture atlas usage

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11
2. Install [Fabric API](https://modrinth.com/mod/fabric-api)
3. Download the latest FPSBoost release
4. Place the `.jar` file in your `mods` folder
5. Launch Minecraft with the Fabric profile

## Configuration

Config file location: `config/fpsboost.json`

All settings can be modified in the config file. Changes take effect immediately (some require chunk reload).

### Default Config
```json
{
  "enableFrustumCulling": true,
  "enableOcclusionCulling": true,
  "enableChunkCache": true,
  "enableReducedOverdraw": true,
  "enableEntityDistanceCulling": true,
  "enableBlockEntityOptimization": true,
  "maxParticles": 4000,
  "enableParticleCulling": true,
  "particleCullingDistance": 32.0,
  "entityCullingDistance": 64.0,
  "enableEntityRenderDistance": true,
  "chunkCacheSize": 256,
  "enableTextureAtlasOptimization": true,
  "enableDebugLogging": false
}
```

## Building from Source

```bash
./gradlew build
```

The output JAR will be in `build/libs/`.

## Compatibility

- Minecraft: 1.21.11
- Fabric Loader: 0.16.14+
- Fabric API: 0.116.0+
- Java: 21

Compatible with most other optimization mods (Sodium, Lithium, etc.) but may have overlapping functionality.

## License

MIT License - see LICENSE file for details.