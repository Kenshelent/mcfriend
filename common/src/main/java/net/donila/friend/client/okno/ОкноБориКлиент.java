package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.okno.ОкноБори;
import net.donila.friend.okno.ОкноБориМир;
import net.donila.friend.okno.ОкноБориОткрыть;
import net.donila.friend.okno.ОкноБориСостояние;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import org.lwjgl.glfw.GLFW;

@ClientOnly
public final class ОкноБориКлиент {
    static KeyMapping клавиша;
    static boolean зажатаБыла;

    private ОкноБориКлиент() {
    }

    static boolean зажата(Minecraft игра) {
        Key кнопка = Platform.get().client().boundKeyOf(клавиша);
        long окно = игра.getWindow().getWindow();
        return кнопка.getType() == Type.MOUSE
            ? GLFW.glfwGetMouseButton(окно, кнопка.getValue()) == 1
            : кнопка.getValue() != InputConstants.UNKNOWN.getValue() && InputConstants.isKeyDown(окно, кнопка.getValue());
    }

    public static void register() {
        Platform.get().client().registerMenuScreen(ОкноБори.ТИП, ОкноБориScreen::new);
        клавиша = Platform.get().client().registerKeyBinding(new KeyMapping("key.mcfriend.borya_window", Type.KEYSYM, 72, "category.mcfriend"));
        Platform.get().client().tickEnd(client -> {
            boolean было = зажатаБыла;
            зажатаБыла = зажата(client);
            boolean щёлкнули = false;

            while (клавиша.consumeClick()) {
                щёлкнули = true;
            }

            if (щёлкнули && !было && client.screen == null && client.player != null) {
                Platform.get().sendToServer(new ОкноБориОткрыть());
            }
        });
        Platform.get().network().onClient(
            ОкноБориСостояние.TYPE, (состояние, context) -> context.client().execute(() -> ОкноБориScreen.состояние = состояние)
        );
        Platform.get().network().onClient(ОкноБориФигура.TYPE, (фигура, context) -> context.client().execute(() -> ОкноБориScreen.фигура(фигура)));
        Platform.get().network().onClient(ОкноБориМир.TYPE, (мир, context) -> context.client().execute(() -> МирКопия.принять(мир)));
        Platform.get().network().onClient(ОкноБориСущества.TYPE, (кто, context) -> context.client().execute(() -> СуществаВОкне.принять(кто)));
        Platform.get().client().coreShader(
            McFriend.id("okno_mir"), DefaultVertexFormat.BLOCK, шейдер -> КамераБори.шейдер = шейдер
        );
    }
}
