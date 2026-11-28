package com.fpsboost.mixin;

import com.fpsboost.util.RenderOptimizations;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {

    @Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true)
    private void onRenderBlockEntity(BlockEntity entity, float partialTick, CallbackInfo ci) {
        if (!RenderOptimizations.isBlockEntityVisible(entity.getBlockPos())) {
            ci.cancel();
        }
    }

    @Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
    private void onRenderItem(BlockEntity entity, CallbackInfo ci) {
        if (!RenderOptimizations.isBlockEntityVisible(entity.getBlockPos())) {
            ci.cancel();
        }
    }
}