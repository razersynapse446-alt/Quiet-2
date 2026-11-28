package com.fpsboost.config;

import com.fpsboost.FPSBoost;
import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class FPSBoostModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return FPSBoostConfigScreen::new;
    }

    @OnlyIn(Dist.CLIENT)
    public static class FPSBoostConfigScreen extends Screen {
        private final Screen parent;

        public FPSBoostConfigScreen(Screen parent) {
            super(Component.translatable("fpsboost.config.title"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            // Config screen would be implemented here with widgets
            // For now, just show a message that config is file-based
        }

        @Override
        public void onClose() {
            this.minecraft.setScreen(parent);
        }
    }
}