package com.fpsboost.mixin;

import com.fpsboost.util.RenderOptimizations;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onRender(Entity entity, double x, double y, double z, float yaw, float partialTick, CallbackInfo ci) {
        if (!RenderOptimizations.isEntityVisible(entity.position(), entity.getBbWidth())) {
            ci.cancel();
        }
    }

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void onShouldRender(Entity entity, double camX, double camY, double camZ, CallbackInfoReturnable<Boolean> cir) {
        if (!RenderOptimizations.isEntityVisible(entity.position(), entity.getBbWidth())) {
            cir.setReturnValue(false);
        }
    }
}