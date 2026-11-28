package com.fpsboost.mixin;

import com.fpsboost.util.RenderOptimizations;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void onRenderLevel(CallbackInfo ci) {
        // Apply render state optimizations before level render
        if (RenderOptimizations.getInstance().getConfig().enableReducedOverdraw) {
            RenderSystem.disableCull();
            RenderSystem.enableDepthTest();
        }
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void onRenderLevelEnd(CallbackInfo ci) {
        // Restore render state
        if (RenderOptimizations.getInstance().getConfig().enableReducedOverdraw) {
            RenderSystem.enableCull();
        }
    }
}