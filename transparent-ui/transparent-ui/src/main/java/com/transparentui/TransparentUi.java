package com.transparentui;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TransparentUi implements ClientModInitializer {
    public static final String MOD_ID = "transparent_ui";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        UiConfig.load();
    }

    public enum Category {
        MAIN_MENU, PAUSE, INVENTORY, OTHER;

        public static Category of(Screen s) {
            if (s instanceof TitleScreen) return MAIN_MENU;
            if (s instanceof GameMenuScreen) return PAUSE;
            if (s instanceof HandledScreen<?>) return INVENTORY;
            return OTHER;
        }

        public boolean enabled() {
            UiConfig c = UiConfig.get();
            return switch (this) {
                case MAIN_MENU -> c.mainMenu;
                case PAUSE -> c.pause;
                case INVENTORY -> c.inventory;
                case OTHER -> c.other;
            };
        }
    }

    /** Включён ли прозрачный режим для этого экрана. */
    public static boolean active(Screen s) {
        return s != null && Category.of(s).enabled();
    }

    public static boolean activeNow() {
        return active(MinecraftClient.getInstance().currentScreen);
    }
}
