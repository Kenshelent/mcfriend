/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn): Fabric-ивенты заменены на SPI Platform.get().client();
 * создание мира: createIntegratedServerLoader/WorldPresets/DataConfiguration (1.21) ->
 * startIntegratedServer(String)/createWorld(String,LevelInfo,DynamicRegistryManager.Impl,GeneratorOptions)
 * + GeneratorOptions.getDefaultOptions(...).withHardcore(false, OptionalLong.of(ЗЕРНО)) (1.16.5).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;

import java.io.IOException;
import java.util.OptionalLong;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Проверка;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.DataPackSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.storage.LevelStorage;

@ClientOnly
public final class ПроверкаКлиент {
    private static KeyBinding клавиша;
    private static int вошёлТиков;
    private static final int ДАТЬ_ПРОГРУЗИТЬСЯ = 40;
    private static boolean удалитьУход;
    private static int удалитьЧерез;

    private ПроверкаКлиент() {
    }

    public static void register() {
        if (!Platform.get().isDevelopment()) {
            return;
        }
        клавиша = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.check", InputUtil.Type.KEYSYM, 79, "category.mcfriend"));
        Platform.get().client().tickEnd(ПроверкаКлиент::тик);
        Platform.get().client().screenInit((игра, экран, ширина, высота) -> {
            if (экран instanceof TitleScreen) {
                Platform.get().client().screenKeyPress(экран, (э, код, скан, моды) -> {
                    if (клавиша.matchesKey(код, скан) && игра.currentScreen == э) {
                        if (Screen.hasControlDown() && Screen.hasShiftDown()) {
                            ПроверкаКлиент.открытьУход(игра);
                        } else {
                            ПроверкаКлиент.открыть(игра);
                        }
                    }
                });
            }
        });
    }

    private static void тик(MinecraftClient игра) {
        IntegratedServer идёт = игра.getServer();
        if (идёт != null && Проверка.мусорный((MinecraftServer)идёт)) {
            удалитьУход = true;
        }
        if (удалитьУход && идёт == null && игра.currentScreen instanceof TitleScreen && --удалитьЧерез <= 0) {
            удалитьЧерез = 20;
            boolean bl = удалитьУход = !ПроверкаКлиент.удалитьМирУхода(игра);
        }
        while (клавиша.wasPressed()) {
            if (игра.currentScreen != null || игра.player == null) continue;
            ПроверкаКлиент.поставить(игра, Screen.hasShiftDown());
        }
        if (вошёлТиков >= 0 && игра.player != null && игра.currentScreen == null && ++вошёлТиков >= 40) {
            вошёлТиков = -1;
            ПроверкаКлиент.поставить(игра, false);
        }
    }

    private static void поставить(MinecraftClient игра, boolean дальше) {
        IntegratedServer сервер = игра.getServer();
        if (сервер != null) {
            сервер.execute(() -> Проверка.клавиша((MinecraftServer)сервер, дальше));
        }
    }

    private static void открытьУход(MinecraftClient игра) {
        if (!ПроверкаКлиент.удалитьМирУхода(игра)) {
            return;
        }
        вошёлТиков = 0;
        LevelInfo настройки = new LevelInfo("Боря: проверка ухода", GameMode.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(), DataPackSettings.SAFE_MODE);
        ПроверкаКлиент.создатьМир(игра, "borya-uhod-proverka", настройки);
    }

    private static boolean удалитьМирУхода(MinecraftClient игра) {
        if (!игра.getLevelStorage().levelExists("borya-uhod-proverka")) {
            return true;
        }
        try (LevelStorage.Session доступ = игра.getLevelStorage().createSession("borya-uhod-proverka")) {
            доступ.deleteSessionLock();
            McFriend.LOGGER.info("ПРОВЕРКА | мусорный мир «{}» удалён", "Боря: проверка ухода");
            return true;
        }
        catch (IOException | RuntimeException беда) {
            McFriend.LOGGER.warn("ПРОВЕРКА | мусорный мир «{}» не удалил: {}", "Боря: проверка ухода", беда.toString());
            return false;
        }
    }

    private static void открыть(MinecraftClient игра) {
        вошёлТиков = 0;
        if (игра.getLevelStorage().levelExists("Проверка")) {
            игра.startIntegratedServer("Проверка");
            return;
        }
        LevelInfo настройки = new LevelInfo("Проверка", GameMode.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(), DataPackSettings.SAFE_MODE);
        ПроверкаКлиент.создатьМир(игра, "Проверка", настройки);
    }

    /*
     * 1.16.5: демо-пресета WorldPresets.createDemoOptions нет; ближайший эквивалент —
     * дефолтные измерения с фиксированным зерном (structures=true, bonusChest=false, как в 1.21-вызове).
     * createWorld сам открывает TitleScreen при неудаче (колбэк 1.21 не нужен).
     */
    private static void создатьМир(MinecraftClient игра, String имя, LevelInfo настройки) {
        DynamicRegistryManager.Impl реестры = new DynamicRegistryManager.Impl();
        GeneratorOptions измерения = GeneratorOptions.getDefaultOptions(
                реестры.get(Registry.DIMENSION_TYPE_KEY),
                реестры.get(Registry.BIOME_KEY),
                реестры.get(Registry.NOISE_SETTINGS_WORLDGEN))
            .withHardcore(false, OptionalLong.of(20261031L));
        игра.createWorld(имя, настройки, реестры, измерения);
    }

    static {
        вошёлТиков = -1;
    }
}
