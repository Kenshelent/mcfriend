package net.donila.friend.fabric;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.donila.friend.client.КамераПовтора;
import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;
import net.minecraft.text.LiteralText;

/**
 * Fabric-часть КамераПовтора (1.16.5): регистрация клиентской команды /камера.
 * Логика переключения и тексты ответа живут в common (КамераПовтора.переключить/установитьДаль),
 * здесь только brigadier-обвязка Fabric API v1, которой нет в SPI Client.
 * ВАЖНО: вызвать из McFriendClientFabric.onInitializeClient: КамераПовтораFabric.init();
 */
public final class КамераПовтораFabric {

    private КамераПовтораFabric() {
    }

    public static void init() {
        ClientCommandManager.DISPATCHER.register(ClientCommandManager.literal("камера").executes(с -> {
            с.getSource().sendFeedback(new LiteralText(КамераПовтора.переключить()));
            return 1;
        }).then(ClientCommandManager.argument("даль", DoubleArgumentType.doubleArg(2.0, 40.0)).executes(с -> {
            с.getSource().sendFeedback(new LiteralText(КамераПовтора.установитьДаль(DoubleArgumentType.getDouble(с, "даль"))));
            return 1;
        })));
    }
}
