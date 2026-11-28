package com.fpsboost.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class FPSBoostConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("fpsboost.json");

    // Rendering optimizations
    public boolean enableFrustumCulling = true;
    public boolean enableOcclusionCulling = true;
    public boolean enableChunkCache = true;
    public boolean enableReducedOverdraw = true;
    public boolean enableEntityDistanceCulling = true;
    public boolean enableBlockEntityOptimization = true;

    // Particle optimizations
    public int maxParticles = 4000;
    public boolean enableParticleCulling = true;
    public double particleCullingDistance = 32.0;

    // Entity optimizations
    public double entityCullingDistance = 64.0;
    public boolean enableEntityRenderDistance = true;

    // Memory optimizations
    public int chunkCacheSize = 256;
    public boolean enableTextureAtlasOptimization = true;

    // Advanced
    public boolean enableDebugLogging = false;

    private static FPSBoostConfig instance;

    public static FPSBoostConfig getInstance() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                instance = GSON.fromJson(reader, FPSBoostConfig.class);
                if (instance == null) instance = new FPSBoostConfig();
            } catch (IOException e) {
                instance = new FPSBoostConfig();
            }
        } else {
            instance = new FPSBoostConfig();
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setFrustumCulling(boolean enabled) {
        this.enableFrustumCulling = enabled;
        save();
    }

    public void setChunkCache(boolean enabled) {
        this.enableChunkCache = enabled;
        save();
    }

    public void setMaxParticles(int max) {
        this.maxParticles = Math.max(100, Math.min(10000, max));
        save();
    }
}