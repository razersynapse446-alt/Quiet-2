package com.fpsboost.client;

import com.fpsboost.config.FPSBoostConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FPSBoostClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("FPSBoostClient");

    @Override
    public void onInitializeClient() {
        FPSBoostConfig.load();

        WorldRenderEvents.BEFORE_ENTITIES.register(context -> {
            // Frustum culling hook - placeholder for rendering optimizations
        });

        LOGGER.info("FPSBoost client loaded");
    }
}