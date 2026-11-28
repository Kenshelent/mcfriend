package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.platform.Platform;
import net.donila.friend.entity.МирЗагружен;
import net.minecraft.client.Minecraft;

@ClientOnly
public final class МирЗагруженКлиент {
    private static Object сказано;

    private МирЗагруженКлиент() {
    }

    public static void тик(Minecraft игра) {
        if (игра.player == null || игра.level == null) {
            сказано = null;
        } else if (сказано != игра.level && игра.screen == null && Platform.get().canSendToServer(МирЗагружен.TYPE)) {
            сказано = игра.level;
            Platform.get().sendToServer(new МирЗагружен());
        }
    }
}
