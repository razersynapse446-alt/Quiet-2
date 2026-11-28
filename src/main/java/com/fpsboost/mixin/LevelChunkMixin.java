package com.fpsboost.mixin;

import com.fpsboost.util.RenderOptimizations;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {

    @Inject(method = "getBlockEntity", at = @At("HEAD"), cancellable = true)
    private void onGetBlockEntity(BlockPos pos, CallbackInfoReturnable<BlockEntity> cir) {
        if (!RenderOptimizations.isBlockEntityVisible(pos)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "getBlockEntities", at = @At("HEAD"), cancellable = true)
    private void onGetBlockEntities(CallbackInfoReturnable<Map<BlockPos, BlockEntity>> cir) {
        // Return filtered map - only visible block entities
        // This is a more aggressive optimization
        LevelChunk chunk = (LevelChunk) (Object) this;
        try {
            var blockEntitiesField = LevelChunk.class.getDeclaredField("blockEntities");
            blockEntitiesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<BlockPos, BlockEntity> blockEntities = (Map<BlockPos, BlockEntity>) blockEntitiesField.get(chunk);

            Map<BlockPos, BlockEntity> filtered = new java.util.HashMap<>();
            for (Map.Entry<BlockPos, BlockEntity> entry : blockEntities.entrySet()) {
                if (RenderOptimizations.isBlockEntityVisible(entry.getKey())) {
                    filtered.put(entry.getKey(), entry.getValue());
                }
            }
            cir.setReturnValue(filtered);
        } catch (Exception e) {
            // Ignore reflection errors
        }
    }
}