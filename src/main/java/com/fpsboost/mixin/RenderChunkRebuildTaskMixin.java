package com.fpsboost.mixin;

import com.fpsboost.util.RenderOptimizations;
import net.minecraft.client.renderer.chunk.RenderChunkRebuildTask;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderChunkRebuildTask.class)
public abstract class RenderChunkRebuildTaskMixin {

    @Inject(method = "rebuildChunk", at = @At("HEAD"), cancellable = true)
    private void onRebuildChunk(CallbackInfo ci) {
        // Skip rebuild if chunk is not in view frustum
        RenderChunkRebuildTask task = (RenderChunkRebuildTask) (Object) this;
        try {
            var originField = RenderChunkRebuildTask.class.getDeclaredField("origin");
            originField.setAccessible(true);
            BlockPos origin = (BlockPos) originField.get(task);

            if (!RenderOptimizations.isChunkVisible(origin)) {
                ci.cancel();
            }
        } catch (Exception e) {
            // Ignore reflection errors
        }
    }
}