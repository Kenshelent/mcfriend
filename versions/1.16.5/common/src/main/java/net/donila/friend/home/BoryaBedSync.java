/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.platform.Platform;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.BoryaBeds;
import net.minecraft.entity.LivingEntity;
import net.donila.friend.net.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class BoryaBedSync {
    private static final int КАЖДЫЕ = 20;
    private static final Map<UUID, long[]> ПОСЛАНО = new HashMap<UUID, long[]>();

    private BoryaBedSync() {
    }

    public static void тик(MinecraftServer server) {
        if (server.getTicks() % 20 != 0) {
            return;
        }
        for (ServerWorld мир : server.getWorlds()) {
            List<ServerPlayerEntity> игроки = мир.getPlayers();
            if (игроки.isEmpty()) continue;
            long[] кровати = BoryaBedSync.кровати(мир);
            for (ServerPlayerEntity игрок : игроки) {
                if (Arrays.equals(ПОСЛАНО.get(игрок.getUuid()), кровати) || !Platform.get().canSend((ServerPlayerEntity)игрок, BoryaBeds.TYPE)) continue;
                Platform.get().sendToPlayer((ServerPlayerEntity)игрок, (CustomPayload)new BoryaBeds(кровати));
                ПОСЛАНО.put(игрок.getUuid(), кровати);
            }
        }
    }

    public static void забыть(ServerPlayerEntity игрок) {
        ПОСЛАНО.remove(игрок.getUuid());
    }

    public static long[] кровати(ServerWorld мир) {
        return мир.getEntitiesByType(ModEntities.BORYA, net.minecraft.entity.Entity::isAlive).stream().map(боря -> ((BoryaEntity)боря).кровать().где()).filter(где -> где != null && мир.canSetBlock(где) && BoryaBed.изголовье(мир, где)).mapToLong(BlockPos::asLong).sorted().distinct().toArray();
    }
}

