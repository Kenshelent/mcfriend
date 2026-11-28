package net.donila.friend.fabric.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.platform.Client;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public final class КамераПовтора {
    private static boolean вкл;
    private static double даль = 6.0;

    private КамераПовтора() {
    }

    public static void init(Client client) {
        ClientCommandRegistrationCallback.EVENT.register(
                (ClientCommandRegistrationCallback)(команды, среда) -> команды.register(
                    (LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("камера")
                            .executes(
                                с -> {
                                    вкл = !вкл;
                                    ((FabricClientCommandSource)с.getSource())
                                        .sendFeedback(
                                            Component.literal(
                                                вкл
                                                    ? "Камера за Ходоком: вкл, " + (int)даль + " бл. Режим наблюдателя: /gamemode spectator"
                                                    : "Камера за Ходоком: выкл"
                                            )
                                        );
                                    return 1;
                                }
                            ))
                        .then(ClientCommandManager.argument("даль", DoubleArgumentType.doubleArg(2.0, 40.0)).executes(с -> {
                            даль = DoubleArgumentType.getDouble(с, "даль");
                            вкл = true;
                            ((FabricClientCommandSource)с.getSource()).sendFeedback(Component.literal("Камера за Ходоком: вкл, " + (int)даль + " бл"));
                            return 1;
                        }))
                )
            );
        client.tickEnd(КамераПовтора::тик);
    }

    private static void тик(Minecraft mc) {
        if (вкл && mc.player != null && mc.level != null) {
            Entity актёр = null;
            double ближе = Double.MAX_VALUE;

            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof WalkerEntity && !(e instanceof BoryaEntity)) {
                    double д = e.distanceToSqr(mc.player);
                    if (д < ближе) {
                        ближе = д;
                        актёр = e;
                    }
                }
            }

            if (актёр != null) {
                Vec3 середина = актёр.position().add(0.0, актёр.getBbHeight() * 0.8, 0.0);
                Vec3 глаза = середина.subtract(mc.player.getLookAngle().scale(даль));
                mc.player.setPos(глаза.x, глаза.y - mc.player.getEyeHeight(), глаза.z);
                mc.player.setDeltaMovement(Vec3.ZERO);
            }
        }
    }
}
