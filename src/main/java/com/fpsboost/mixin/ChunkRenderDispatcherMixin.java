package com.fpsboost.mixin;

import com.fpsboost.util.RenderOptimizations;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkRenderDispatcher.class)
public abstract class ChunkRenderDispatcherMixin {

    @Inject(method = "rebuildChunk", at = @At("HEAD"), cancellable = true)
    private void onRebuildChunk(RenderChunk chunk, CallbackInfo ci) {
        if (!RenderOptimizations.isChunkVisible(chunk.getOrigin())) {
            ci.cancel();
        }
    }

    @Inject(method = "dropChunk", at = @At("HEAD"), cancellable = true)
    private void onDropChunk(BlockPos pos, CallbackInfo ci) {
        // Don't drop chunks that might be needed soon - let the cache handle it
    }

    @Inject(method = "getChunk", at = @At("HEAD"), cancellable = true)
    private void onGetChunk(BlockPos pos, CallbackInfoReturnable<RenderChunk> cir) {
        if (!RenderOptimizations.isChunkVisible(pos)) {
            cir.setReturnValue(null);
        }
    }
}