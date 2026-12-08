package com.transparentui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Подменяет текстуры GUI на копии с вырезанной заливкой.
 * Рамки (белые блики, тёмные тени, чёрные контуры) остаются пикселями оригинала.
 */
public final class TextureSwapper {
    private static final Map<Identifier, Identifier> CACHE = new ConcurrentHashMap<>();
    private static final Identifier BLANK = Identifier.of(TransparentUi.MOD_ID, "blank");
    private static boolean blankReady = false;

    /** Фоновые тайлы списков/меню, которые просто скрываем. */
    private static final Set<String> HIDE = Set.of(
            "textures/gui/menu_list_background.png",
            "textures/gui/inworld_menu_list_background.png",
            "textures/gui/menu_background.png",
            "textures/gui/inworld_menu_background.png"
    );

    // Цвета заливки ванильных контейнеров: панель и внутренность слотов.
    private static final int PANEL = 0xC6C6C6;
    private static final int SLOT = 0x8B8B8B;

    private TextureSwapper() {}

    public static Identifier swap(Identifier id) {
        var screen = MinecraftClient.getInstance().currentScreen;
        if (screen == null || !TransparentUi.active(screen)) return id;
        if (!"minecraft".equals(id.getNamespace())) return id;

        String p = id.getPath();
        if (HIDE.contains(p)) return blank();
        if (TransparentUi.Category.of(screen) == TransparentUi.Category.INVENTORY
                && p.startsWith("textures/gui/container/")) {
            return CACHE.computeIfAbsent(id, TextureSwapper::process);
        }
        return id;
    }

    private static Identifier process(Identifier src) {
        try {
            Optional<Resource> res = MinecraftClient.getInstance().getResourceManager().getResource(src);
            if (res.isEmpty()) return src;
            try (InputStream in = res.get().getInputStream()) {
                NativeImage img = NativeImage.read(in);
                for (int y = 0; y < img.getHeight(); y++) {
                    for (int x = 0; x < img.getWidth(); x++) {
                        int argb = img.getColorArgb(x, y);
                        int a = argb >>> 24;
                        int rgb = argb & 0xFFFFFF;
                        if (a == 255 && (rgb == PANEL || rgb == SLOT)) {
                            img.setColorArgb(x, y, 0);
                        }
                    }
                }
                Identifier out = Identifier.of(TransparentUi.MOD_ID, "gen/" + src.getPath());
                // ВНИМАНИЕ: в разных сборках 1.21.x конструктор принимает Supplier<String> или String.
                MinecraftClient.getInstance().getTextureManager()
                        .registerTexture(out, new NativeImageBackedTexture(out::toString, img));
                return out;
            }
        } catch (Exception e) {
            TransparentUi.LOGGER.warn("Не удалось обработать текстуру {}", src, e);
            return src;
        }
    }

    private static Identifier blank() {
        if (!blankReady) {
            NativeImage img = new NativeImage(16, 16, true);
            MinecraftClient.getInstance().getTextureManager()
                    .registerTexture(BLANK, new NativeImageBackedTexture(BLANK::toString, img));
            blankReady = true;
        }
        return BLANK;
    }
}
