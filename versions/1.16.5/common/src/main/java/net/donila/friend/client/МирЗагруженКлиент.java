/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;


import net.donila.friend.platform.Platform;
import net.donila.friend.entity.МирЗагружен;
import net.minecraft.client.MinecraftClient;

@ClientOnly
public final class МирЗагруженКлиент {
    private static Object сказано;

    private МирЗагруженКлиент() {
    }

    public static void тик(MinecraftClient игра) {
        if (игра.player == null || игра.world == null) {
            сказано = null;
            return;
        }
        if (сказано == игра.world || игра.currentScreen != null || !Platform.get().canSendToServer(МирЗагружен.TYPE)) {
            return;
        }
        сказано = игра.world;
        Platform.get().sendToServer(new МирЗагружен());
    }
}
