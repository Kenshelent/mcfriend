/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn): Fabric-ивенты/регистрации заменены на SPI Platform.get().
 * KeyBindingHelper.getBoundKeyOf -> InputUtil.fromTranslationKey(KeyBinding.getBoundKeyTranslationKey())
 * (в 1.16.5 у KeyBinding нет публичного геттера boundKey, javap).
 * CoreShaderRegistrationCallback (Fabric 1.21) в 1.16.5 нет — регистрация шейдера вынесена
 * в fabric-обёртку, см. комментарий в register() и КамераБори.поставитьШейдер.
 */
package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;

import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориМир;
import net.donila.friend.okno.ОкноБориОткрыть;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

@ClientOnly
public final class ОкноБориКлиент {
    static KeyBinding клавиша;
    static boolean зажатаБыла;

    private ОкноБориКлиент() {
    }

    static boolean зажата(MinecraftClient игра) {
        InputUtil.Key кнопка = InputUtil.fromTranslationKey(клавиша.getBoundKeyTranslationKey());
        long окно = игра.getWindow().getHandle();
        if (кнопка.getCategory() == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(окно, кнопка.getCode()) == 1;
        }
        return кнопка.getCode() != InputUtil.UNKNOWN_KEY.getCode() && InputUtil.isKeyPressed(окно, кнопка.getCode());
    }

    public static void register() {
        Platform.get().client().registerMenuScreen(ОкноБори.ТИП, ОкноБориScreen::new);
        клавиша = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.borya_window", InputUtil.Type.KEYSYM, 72, "category.mcfriend"));
        Platform.get().client().tickEnd(client -> {
            boolean было = зажатаБыла;
            зажатаБыла = ОкноБориКлиент.зажата(client);
            boolean щёлкнули = false;
            while (клавиша.wasPressed()) {
                щёлкнули = true;
            }
            if (щёлкнули && !было && client.currentScreen == null && client.player != null) {
                Platform.get().sendToServer(new ОкноБориОткрыть());
            }
        });
        Platform.get().network().onClient(ОкноБориСостояние.TYPE, (состояние, context) -> context.client().execute(() -> {
            ОкноБориScreen.состояние = состояние;
        }));
        Platform.get().network().onClient(ОкноБориФигура.TYPE, (фигура, context) -> context.client().execute(() -> ОкноБориScreen.фигура(фигура)));
        Platform.get().network().onClient(ОкноБориМир.TYPE, (мир, context) -> context.client().execute(() -> МирКопия.принять(мир)));
        Platform.get().network().onClient(ОкноБориСущества.TYPE, (кто, context) -> context.client().execute(() -> СуществаВОкне.принять(кто)));
        /*
         * ЗАГЛУШКА (вынесено в fabric-обёртку, координатор уведомлён):
         * 1.21: CoreShaderRegistrationCallback.EVENT.register(ctx -> ctx.register(McFriend.id("okno_mir"),
         *         VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, шейдер -> КамераБори.шейдер = шейдер)).
         * В 1.16.5 нет ни этого Fabric-ивента, ни SPI-хука шейдеров. Обёртка должна при инициализации клиента:
         *   JsonEffectGlShader sh = new JsonEffectGlShader(client.getResourceManager(), "okno_mir");
         *   КамераБори.поставитьШейдер(sh);
         * Ресурс: assets/mcfriend/shaders/program/okno_mir.json + okno_mir.vsh/.fsh (формат program 1.16.5).
         * Без шейдера КамераБори.можно() == false и окно рисует плоскую куклу через InventoryScreen.drawEntity.
         */
    }
}
