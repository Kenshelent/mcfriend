/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - ClientboundLevelParticlesPacket -> ParticleS2CPacket(ParticleEffect, boolean, double×3, float×4, int);
 *   ClientboundLevelEventPacket -> WorldEventS2CPacket(int, BlockPos, int, boolean).
 * - ParticleOptions -> ParticleEffect; ServerLevel.players() -> ServerWorld.getPlayers();
 *   connection.send -> networkHandler.sendPacket; containerMenu -> currentScreenHandler.
 * - distanceToSqr -> squaredDistanceTo; level() -> getEntityWorld().
 */
package net.donila.friend.okno;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class ЧастицыОкну {
    static final double У_БОРИ = 30.0;
    static final double ИГРА_ЧАСТИЦЫ = 32.0;
    static final double ИГРА_СОБЫТИЯ = 64.0;

    private ЧастицыОкну() {
    }

    public static <T extends ParticleEffect> void частицы(
        ServerWorld мир, T что, double x, double y, double z, int сколько, double dx, double dy, double dz, double скорость
    ) {
        for (ServerPlayerEntity игрок : мир.getPlayers()) {
            if (смотрит(игрок, мир, x, y, z, 32.0)) {
                игрок.networkHandler.sendPacket(new ParticleS2CPacket(что, true, x, y, z, (float)dx, (float)dy, (float)dz, (float)скорость, сколько));
            }
        }
    }

    public static void событие(ServerWorld мир, int вид, BlockPos где, int данные) {
        for (ServerPlayerEntity игрок : мир.getPlayers()) {
            if (смотрит(игрок, мир, где.getX() + 0.5, где.getY() + 0.5, где.getZ() + 0.5, 64.0)) {
                игрок.networkHandler.sendPacket(new WorldEventS2CPacket(вид, где, данные, false));
            }
        }
    }

    private static boolean смотрит(ServerPlayerEntity игрок, ServerWorld мир, double x, double y, double z, double играШлёт) {
        // 1.21: окно.чей() instanceof BoryaEntity боря — безусловный паттерн, в -source 16 запрещён;
        // чей() уже возвращает BoryaEntity, эквивалент — проверка на null.
        if (!(игрок.currentScreenHandler instanceof ОкноБори окно)) {
            return false;
        }
        BoryaEntity боря = окно.чей();
        return боря != null && боря.getEntityWorld() == мир
            ? боря.squaredDistanceTo(x, y, z) <= 900.0 && игрок.squaredDistanceTo(x, y, z) > играШлёт * играШлёт && МирВокругБори.видноБоре(боря, x, y, z)
            : false;
    }
}