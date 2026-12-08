package com.transparentui;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            UiConfig cfg = UiConfig.get();
            ConfigBuilder b = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.literal("Прозрачный интерфейс"))
                    .setSavingRunnable(UiConfig::save);
            ConfigEntryBuilder e = b.entryBuilder();

            tab(b, e, "Главное меню", "Кнопки главного меню", cfg.mainMenu, v -> cfg.mainMenu = v);
            tab(b, e, "Меню паузы", "Кнопки и фон меню паузы", cfg.pause, v -> cfg.pause = v);
            tab(b, e, "Инвентарь", "Инвентарь, сундуки, верстак, печь и т.д.", cfg.inventory, v -> cfg.inventory = v);
            tab(b, e, "Остальное", "Настройки, выбор мира, сервера и прочие экраны", cfg.other, v -> cfg.other = v);
            return b.build();
        };
    }

    private static void tab(ConfigBuilder b, ConfigEntryBuilder e, String name, String tip,
                            boolean value, Consumer<Boolean> setter) {
        ConfigCategory cat = b.getOrCreateCategory(Text.literal(name));
        cat.addEntry(e.startBooleanToggle(Text.literal("Прозрачный интерфейс"), value)
                .setDefaultValue(true)
                .setTooltip(Text.literal(tip))
                .setSaveConsumer(setter)
                .build());
    }
}
