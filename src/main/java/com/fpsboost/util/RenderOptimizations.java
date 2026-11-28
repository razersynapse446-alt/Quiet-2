package com.fpsboost.util;

import com.fpsboost.config.FPSBoostConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RenderOptimizations {
    private static final Logger LOGGER = LoggerFactory.getLogger("FPSBoost/Optimizations");
    private static final FPSBoostConfig CONFIG = FPSBoostConfig.getInstance();

    // Frustum culling
    private static FrustumIntersection frustum = new FrustumIntersection();
    private static Matrix4f viewProjectionMatrix = new Matrix4f();
    private static Vec3 lastCameraPos = Vec3.ZERO;
    private static boolean frustumDirty = true;

    // Chunk cache for quick visibility checks
    private static final Map<Long, ChunkCacheEntry> chunkCache = new ConcurrentHashMap<>();
    private static final int MAX_CACHE_ENTRIES = 1024;

    // Particle culling
    private static final Set<Integer> culledParticles = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public static void initialize() {
        LOGGER.info("RenderOptimizations initialized");
    }

    public static void applyFrustumCulling(Vec3 cameraPos) {
        if (!CONFIG.enableFrustumCulling) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null || mc.level == null) return;

        // Update frustum if camera moved significantly
        double dx = cameraPos.x - lastCameraPos.x;
        double dy = cameraPos.y - lastCameraPos.y;
        double dz = cameraPos.z - lastCameraPos.z;
        if (dx * dx + dy * dy + dz * dz > 0.25) { // 0.5 block threshold
            lastCameraPos = cameraPos;
            frustumDirty = true;
        }

        if (frustumDirty) {
            updateFrustum(mc);
            frustumDirty = false;
        }
    }

    private static void updateFrustum(Minecraft mc) {
        Camera camera = mc.gameRenderer.getMainCamera();
        if (camera == null) return;

        // Get view-projection matrix
        viewProjectionMatrix.set(mc.gameRenderer.getProjectionMatrix());
        viewProjectionMatrix.mul(camera.getViewMatrix());
        frustum.set(viewProjectionMatrix);
    }

    public static boolean isChunkVisible(BlockPos chunkPos) {
        if (!CONFIG.enableFrustumCulling) return true;

        long key = chunkPos.asLong();
        ChunkCacheEntry cached = chunkCache.get(key);

        if (cached != null && !cached.isExpired()) {
            return cached.visible;
        }

        // Check frustum intersection with chunk bounds
        double x = chunkPos.getX() * 16.0;
        double y = chunkPos.getY() * 16.0; // chunks are 16x256x16
        double z = chunkPos.getZ() * 16.0;

        boolean visible = frustum.testAab(
            (float) x, (float) y, (float) z,
            (float) (x + 16), (float) (y + 256), (float) (z + 16)
        );

        // Cache result
        if (chunkCache.size() < MAX_CACHE_ENTRIES) {
            chunkCache.put(key, new ChunkCacheEntry(visible, System.currentTimeMillis()));
        }

        return visible;
    }

    public static boolean isEntityVisible(Vec3 entityPos, float entityRadius) {
        if (!CONFIG.enableEntityDistanceCulling) return true;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return true;

        double distSq = mc.player.distanceToSqr(entityPos);
        double maxDist = CONFIG.entityCullingDistance;
        if (distSq > maxDist * maxDist) return false;

        if (!CONFIG.enableFrustumCulling) return true;

        if (frustumDirty) {
            updateFrustum(mc);
            frustumDirty = false;
        }

        return frustum.testSphere(
            (float) entityPos.x, (float) entityPos.y, (float) entityPos.z,
            entityRadius
        );
    }

    public static boolean isBlockEntityVisible(BlockPos pos) {
        if (!CONFIG.enableBlockEntityOptimization) return true;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return true;

        double distSq = mc.player.distanceToSqr(
            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5
        );
        double maxDist = CONFIG.entityCullingDistance * 0.75; // Block entities closer
        return distSq <= maxDist * maxDist;
    }

    public static void cullParticles(ClientLevel level, Vec3 cameraPos) {
        if (!CONFIG.enableParticleCulling) return;

        // This is handled via mixin in ParticleEngineMixin
    }

    public static int getMaxParticles() {
        return CONFIG.maxParticles;
    }

    public static double getParticleCullingDistance() {
        return CONFIG.particleCullingDistance;
    }

    public static void cleanupChunkCache(ClientLevel level) {
        if (!CONFIG.enableChunkCache) return;

        long now = System.currentTimeMillis();
        chunkCache.entrySet().removeIf(entry ->
            entry.getValue().isExpired() || now - entry.getValue().timestamp > 5000
        );

        // Also limit cache size
        if (chunkCache.size() > MAX_CACHE_ENTRIES) {
            // Remove oldest entries
            chunkCache.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.comparingLong(e -> e.timestamp)))
                .limit(chunkCache.size() - MAX_CACHE_ENTRIES)
                .forEach(entry -> chunkCache.remove(entry.getKey()));
        }
    }

    public static void clearCaches() {
        chunkCache.clear();
        culledParticles.clear();
        frustumDirty = true;
    }

    // Called when settings change
    public static void onConfigChanged() {
        clearCaches();
    }

    private static class ChunkCacheEntry {
        final boolean visible;
        final long timestamp;

        ChunkCacheEntry(boolean visible, long timestamp) {
            this.visible = visible;
            this.timestamp = timestamp;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > 2000; // 2 second TTL
        }
    }
}