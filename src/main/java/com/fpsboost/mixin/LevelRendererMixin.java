package com.fpsboost.mixin;

import com.fpsboost.util.RenderOptimizations;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(method = "renderChunkLayer", at = @At("HEAD"), cancellable = true)
    private void onRenderChunkLayer(RenderChunk chunk, int layer, CallbackInfo ci) {
        if (!RenderOptimizations.isChunkVisible(chunk.getOrigin())) {
            ci.cancel();
        }
    }

    @Inject(method = "shouldRenderBlockEntity", at = @At("HEAD"), cancellable = true)
    private void onShouldRenderBlockEntity(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!RenderOptimizations.isBlockEntityVisible(pos)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "prepareChunk", at = @At("HEAD"), cancellable = true)
    private void onPrepareChunk(BlockPos pos, CallbackInfo ci) {
        if (!RenderOptimizations.isChunkVisible(pos)) {
            ci.cancel();
        }
    }
}