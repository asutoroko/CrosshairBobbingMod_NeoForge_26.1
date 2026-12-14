package krash220.xbob.game.api;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import krash220.xbob.CrosshairBobbingMod;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public class Config {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Boolean> DEFAULT = new LinkedHashMap<>();
    private static final Map<String, Boolean> CONFIG = new HashMap<>();

    public static void load() {
        File config = new File(FMLPaths.CONFIGDIR.get().toFile(), CrosshairBobbingMod.MOD_ID + ".json");

        if (!config.exists()) {
            save();
        }

        try (FileInputStream fis = new FileInputStream(config);
             InputStreamReader reader = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            Map<?, ?> map = GSON.fromJson(reader, Map.class);
            if (map != null) {
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (entry.getKey() instanceof String key && entry.getValue() instanceof Boolean value) {
                        CONFIG.put(key, value);
                    }
                }
            }
        } catch (IOException e) {
            Logger.warn("Failed to load config file: {}", e.getMessage());
        }
    }

    public static void save() {
        File configFile = new File(FMLPaths.CONFIGDIR.get().toFile(), CrosshairBobbingMod.MOD_ID + ".json");
        File parent = configFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        String cfg = GSON.toJson(CONFIG);

        try (FileOutputStream fos = new FileOutputStream(configFile)) {
            fos.write(cfg.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            Logger.warn("Failed to save config file: {}", e.getMessage());
        }
    }

    public static void define(String key, Boolean defaultValue) {
        DEFAULT.put(key, defaultValue);
        CONFIG.put(key, defaultValue);
    }

    public static void set(String key, Boolean value) {
        CONFIG.put(key, value);
    }

    public static boolean check(String key) {
        Boolean val = CONFIG.get(key);
        if (val != null) {
            return val;
        }
        return Boolean.TRUE.equals(DEFAULT.get(key));
    }

    public static void registerGui(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (modContainer, previous) -> new ConfigScreen(previous)
        );
    }

    private static class ConfigScreen extends Screen {

        private static final Component VALUE_ENABLE = Component.translatable(CrosshairBobbingMod.MOD_ID + ".config.value.enable")
                .withStyle(ChatFormatting.GREEN);
        private static final Component VALUE_DISABLE = Component.translatable(CrosshairBobbingMod.MOD_ID + ".config.value.disable")
                .withStyle(ChatFormatting.DARK_RED);

        private final Screen previous;

        public ConfigScreen(Screen previous) {
            super(Component.translatable(CrosshairBobbingMod.MOD_ID + ".config.title"));
            this.previous = previous;
        }

        public static Component getValueText(String key) {
            boolean enabled = check(key);
            return Component.translatable(
                    "%s: %s",
                    Component.translatable(CrosshairBobbingMod.MOD_ID + ".config." + key),
                    enabled ? VALUE_ENABLE : VALUE_DISABLE
            );
        }

        @Override
        public void onClose() {
            save();
            this.minecraft.setScreen(this.previous);
        }

        @Override
        protected void init() {
            int y = this.height / 6 - 12;

            for (String key : DEFAULT.keySet()) {
                this.addRenderableWidget(
                        Button.builder(getValueText(key), btn -> {
                            set(key, !check(key));
                            btn.setMessage(getValueText(key));
                        }).pos(this.width / 2 - 150, y).size(300, 20).build()
                );
                y += 24;
            }

            this.addRenderableWidget(
                    Button.builder(CommonComponents.GUI_DONE, btn -> this.onClose())
                            .pos(this.width / 2 - 100, this.height - 27)
                            .size(200, 20)
                            .build()
            );
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
            super.extractRenderState(graphics, mouseX, mouseY, a);
            graphics.centeredText(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);
        }
    }
}
