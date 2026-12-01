package net.donila.friend.forge;

import net.donila.friend.client.КамераПовтора;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Forge-часть КамераПовтора (1.16.5). Fabric регистрирует клиентскую команду через
 * ClientCommandManager; в Forge 1.16.5 такого API нет, поэтому перехватываем сообщение
 * "/камера ..." в клиентском чате и обрабатываем его локально.
 */
public final class КамераПовтораForge {

    private КамераПовтораForge() {
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.register(new КамераПовтораForge());
    }

    @SubscribeEvent
    public void onChat(ClientChatEvent event) {
        String message = event.getMessage();
        if (message == null || !message.startsWith("/камера")) {
            return;
        }
        event.setCanceled(true);
        String[] parts = message.trim().split("\\s+");
        String reply;
        if (parts.length >= 2) {
            try {
                reply = КамераПовтора.установитьДаль(Double.parseDouble(parts[1]));
            } catch (NumberFormatException e) {
                reply = "камера: даль должна быть числом";
            }
        } else {
            reply = КамераПовтора.переключить();
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.sendMessage(new StringTextComponent(reply), Util.NIL_UUID);
        }
    }
}
