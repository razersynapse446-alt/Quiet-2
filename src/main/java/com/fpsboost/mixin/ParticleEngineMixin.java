package com.fpsboost.mixin;

import com.fpsboost.util.RenderOptimizations;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        ParticleEngine engine = (ParticleEngine) (Object) this;
        try {
            var levelField = ParticleEngine.class.getDeclaredField("level");
            levelField.setAccessible(true);
            var level = (net.minecraft.client.multiplayer.ClientLevel) levelField.get(engine);

            var cameraField = net.minecraft.client.Minecraft.class.getDeclaredField("gameRenderer");
            cameraField.setAccessible(true);
            var gameRenderer = cameraField.get(net.minecraft.client.Minecraft.getInstance());
            var mainCameraField = gameRenderer.getClass().getDeclaredField("mainCamera");
            mainCameraField.setAccessible(true);
            var camera = (net.minecraft.client.Camera) mainCameraField.get(gameRenderer);

            Vec3 cameraPos = camera.getPosition();
            double maxDistSq = RenderOptimizations.getParticleCullingDistance();
            maxDistSq = maxDistSq * maxDistSq;

            var particlesField = ParticleEngine.class.getDeclaredField("particles");
            particlesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Particle>[] particles = (List<Particle>[]) particlesField.get(engine);

            int maxParticles = RenderOptimizations.getMaxParticles();
            int totalParticles = 0;
            for (List<Particle> layer : particles) {
                totalParticles += layer.size();
            }

            // If over limit, cull furthest particles
            if (totalParticles > maxParticles) {
                for (List<Particle> layer : particles) {
                    layer.removeIf(p -> {
                        double distSq = p.distanceToSqr(cameraPos);
                        return distSq > maxDistSq;
                    });
                }
            }
        } catch (Exception e) {
            // Ignore reflection errors
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onRender(CallbackInfo ci) {
        if (!RenderOptimizations.getInstance().getConfig().enableParticleCulling) return;

        ParticleEngine engine = (ParticleEngine) (Object) this;
        try {
            var cameraField = net.minecraft.client.Minecraft.class.getDeclaredField("gameRenderer");
            cameraField.setAccessible(true);
            var gameRenderer = cameraField.get(net.minecraft.client.Minecraft.getInstance());
            var mainCameraField = gameRenderer.getClass().getDeclaredField("mainCamera");
            mainCameraField.setAccessible(true);
            var camera = (net.minecraft.client.Camera) mainCameraField.get(gameRenderer);

            Vec3 cameraPos = camera.getPosition();
            double maxDistSq = RenderOptimizations.getParticleCullingDistance();
            maxDistSq = maxDistSq * maxDistSq;

            var particlesField = ParticleEngine.class.getDeclaredField("particles");
            particlesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Particle>[] particles = (List<Particle>[]) particlesField.get(engine);

            for (List<Particle> layer : particles) {
                layer.removeIf(p -> p.distanceToSqr(cameraPos) > maxDistSq);
            }
        } catch (Exception e) {
            // Ignore reflection errors
        }
    }
}