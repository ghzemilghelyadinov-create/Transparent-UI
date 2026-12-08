package com.transparentui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class UiConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("transparent_ui.json");
    private static UiConfig instance = new UiConfig();

    public boolean mainMenu = true;
    public boolean pause = true;
    public boolean inventory = true;
    public boolean other = true;

    public static UiConfig get() { return instance; }

    public static void load() {
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                UiConfig c = GSON.fromJson(r, UiConfig.class);
                if (c != null) instance = c;
            } catch (Exception e) {
                TransparentUi.LOGGER.warn("Не удалось прочитать конфиг", e);
            }
        }
        save();
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(instance, w);
        } catch (Exception e) {
            TransparentUi.LOGGER.warn("Не удалось сохранить конфиг", e);
        }
    }
}
