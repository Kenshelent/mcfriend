/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;


import net.donila.friend.platform.Platform;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public final class КамераПовтора {
    private static boolean вкл;
    private static double даль;

    private КамераПовтора() {
    }

    public static void init() {
        // FABRIC-ONLY: регистрация клиентской команды /камера вынесена в fabric-обёртку
        // net.donila.friend.fabric.КамераПовтораFabric (SPI Client не имеет хука
        // клиентских команд). Обёртка обязана вызвать КамераПовтораFabric.init()
        // из клиентского entrypoint'а fabric-модуля.
        Platform.get().client().tickEnd(КамераПовтора::тик);
    }

    /** Хук для fabric-обёртки: тело команды /камера без аргументов. */
    public static String переключить() {
        вкл = !вкл;
        return вкл ? "Камера за Ходоком: вкл, " + (int)даль + " бл. Режим наблюдателя: /gamemode spectator" : "Камера за Ходоком: выкл";
    }

    /** Хук для fabric-обёртки: тело команды /камера даль <2.0..40.0>. */
    public static String установитьДаль(double значение) {
        даль = значение;
        вкл = true;
        return "Камера за Ходоком: вкл, " + (int)даль + " бл";
    }

    private static void тик(MinecraftClient mc) {
        if (!вкл || mc.player == null || mc.world == null) {
            return;
        }
        Entity актёр = null;
        double ближе = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            double д;
            if (!(e instanceof WalkerEntity) || e instanceof BoryaEntity || !((д = e.squaredDistanceTo((Entity)mc.player)) < ближе)) continue;
            ближе = д;
            актёр = e;
        }
        if (актёр == null) {
            return;
        }
        Vec3d середина = актёр.getPos().add(0.0, (double)актёр.getHeight() * 0.8, 0.0);
        Vec3d глаза = середина.subtract(mc.player.getRotationVector().multiply(даль));
        mc.player.setPosition(глаза.x, глаза.y - (double)mc.player.getStandingEyeHeight(), глаза.z);
        mc.player.setVelocity(Vec3d.ZERO);
    }

    static {
        даль = 6.0;
    }
}
