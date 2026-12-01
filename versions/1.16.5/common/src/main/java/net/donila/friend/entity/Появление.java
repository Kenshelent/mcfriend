/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.donila.friend.platform.Platform;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.МирЗагружен;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Уход;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.PersistentState;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

public final class Появление
extends PersistentState {
    public Появление() { super(ИМЯ); }
    private static final String ИМЯ = "mcfriend_borya_appeared";
    private static final long ПЕРВЫЕ_ДНИ = 1L;
    public static boolean первыеДниНаСтенде;
    private static final boolean СТЕНД;
    private static final long НОВЫЙ_МИР = 1200L;
    private boolean решено;
    private static final Set<UUID> ЗАГРУЖЕНЫ;

    public static boolean первыеДни(World мир) {
        return (!СТЕНД || первыеДниНаСтенде) && мир.getTimeOfDay() / 24000L < 1L;
    }

    public void fromTag(NbtCompound тег) {
        this.решено = тег.getBoolean("решено");
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putBoolean("решено", this.решено);
        return nbt;
    }

    public static void register() {
        Platform.get().events().playerJoin((игрок, сервер) -> Появление.вошёл(игрок, сервер));
        Platform.get().events().playerDisconnect((игрок, сервер) -> ЗАГРУЖЕНЫ.remove(игрок.getUuid()));
        Platform.get().network().c2s(МирЗагружен.TYPE, МирЗагружен.CODEC);
        Platform.get().network().onServer(МирЗагружен.TYPE, (знак, context) -> context.server().execute(() -> Появление.загрузился(context.player())));
    }

    public static void загрузился(ServerPlayerEntity игрок) {
        if (игрок != null) {
            ЗАГРУЖЕНЫ.add(игрок.getUuid());
        }
    }

    static boolean загружен(PlayerEntity игрок) {
        return ЗАГРУЖЕНЫ.contains(игрок.getUuid());
    }

    public static void поздороваться(BoryaEntity боря) {
        if (!Lines.знаем(Lines.ПЕРВАЯ_ФРАЗА)) {
            боря.поздороваться(false);
            return;
        }
        for (PlayerEntity игрок : боря.getEntityWorld().getPlayers()) {
            if (!игрок.isAlive() || игрок.isSpectator() || !Появление.загружен(игрок) || !Teleport.наЭкране(игрок, боря) || !Remark.сказать(боря, Lines.ПЕРВАЯ_ФРАЗА, null)) continue;
            боря.поздороваться(false);
            McFriend.LOGGER.info("Боря: новый мир — ты меня увидел, первая фраза");
            return;
        }
    }

    private static void вошёл(ServerPlayerEntity игрок, MinecraftServer сервер) {
        BoryaEntity боря;
        ЗАГРУЖЕНЫ.remove(игрок.getUuid());
        if (System.getProperty("fabric-api.gametest") != null) {
            return;
        }
        ServerWorld мир = сервер.getOverworld();
        Появление память = (Появление)мир.getPersistentStateManager().getOrCreate(Появление::new, ИМЯ);
        if (память.решено) {
            return;
        }
        память.решено = true;
        память.markDirty();
        if (мир.getTime() < 1200L && игрок.getServerWorld() == мир && (боря = Появление.появиться(игрок)) != null) {
            боря.поздороваться(true);
        }
    }

    public static BoryaEntity появиться(ServerPlayerEntity игрок) {
        ServerWorld мир = игрок.getServerWorld();
        if (Уход.ушёл((World)мир)) {
            McFriend.LOGGER.info("Боря: ушёл из этого мира навсегда — не появляюсь");
            return null;
        }
        BoryaEntity боря = (BoryaEntity)ModEntities.BORYA.create((World)мир);
        if (боря == null) {
            return null;
        }
        боря.bag().setStack(35, new ItemStack((ItemConvertible)Items.DIRT, 64));
        боря.bag().setStack(36, new ItemStack((ItemConvertible)Items.DIRT, 64));
        боря.bag().setStack(27, КиркаХозяйки.новая());
        BlockPos я = игрок.getBlockPos();
        BlockPos место = Spots.near((BlockView)мир, Spots.of((World)мир), я, 2, 4, 4, 3, я, боря.getHeight());
        Vec3d где = Vec3d.ofBottomCenter((Vec3i)(место != null ? место : я));
        float поворот = (float)(Math.atan2(игрок.getZ() - где.z, игрок.getX() - где.x) * 180.0 / Math.PI) - 90.0f;
        боря.refreshPositionAndAngles(где.x, где.y, где.z, поворот, 0.0f);
        боря.setHeadYaw(поворот);
        боря.initialize((ServerWorldAccess)мир, мир.getLocalDifficulty(боря.getBlockPos()), SpawnReason.COMMAND, null, null);
        мир.spawnEntity((Entity)боря);
        McFriend.LOGGER.info("Боря: новый мир — появился рядом с тобой, {}", боря.getBlockPos().toShortString());
        return боря;
    }

    static {
        СТЕНД = System.getProperty("fabric-api.gametest") != null;
        ЗАГРУЖЕНЫ = ConcurrentHashMap.newKeySet();
    }
}

