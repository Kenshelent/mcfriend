/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.donila.friend.shim.RemovalReason;
import net.donila.friend.platform.Platform;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;

public final class OwnLoading
extends PersistentState {
    public OwnLoading() { super(ИМЯ); }
    private static final String ИМЯ = "mcfriend_own_loading";
    public static final ChunkTicketType<ChunkPos> БИЛЕТ = ChunkTicketType.create((String)"mcfriend_borya", Comparator.comparingLong(ChunkPos::toLong));
    private static final int БУДИТЬ = 1200;
    public static final ChunkTicketType<ChunkPos> БУДИЛЬНИК = ChunkTicketType.create((String)"mcfriend_borya_wake", Comparator.comparingLong(ChunkPos::toLong), (int)1200);
    private final Map<UUID, Long> где = new HashMap<UUID, Long>();

    public static OwnLoading of(ServerWorld level) {
        return (OwnLoading)level.getPersistentStateManager().getOrCreate(OwnLoading::new, ИМЯ);
    }

    public static void register() {
        Platform.get().events().serverStarted(OwnLoading::разбудить);
    }

    private static void разбудить(MinecraftServer server) {
        int радиус = Settings.get().ownLoading();
        for (ServerWorld level : server.getWorlds()) {
            for (Map.Entry<UUID, Long> е : OwnLoading.of((ServerWorld)level).где.entrySet()) {
                ChunkPos кусок = new ChunkPos(е.getValue().longValue());
                level.getChunkManager().addTicket(БУДИЛЬНИК, кусок, радиус, кусок);
                McFriend.LOGGER.info("Своя прогрузка: бужу место Бори {} в {}, кусок {}", new Object[]{е.getKey(), level.getRegistryKey().getValue(), кусок});
            }
        }
    }

    static void держать(BoryaEntity боря) {
        ServerWorld level = (ServerWorld)боря.getEntityWorld();
        ChunkPos здесь = new ChunkPos(боря.getBlockPos());
        int радиус = Settings.get().ownLoading();
        if (здесь.equals(боря.билетГде) && радиус == боря.билетРадиус) {
            return;
        }
        ServerChunkManager куски = level.getChunkManager();
        куски.addTicket(БИЛЕТ, здесь, радиус, здесь);
        if (боря.билетГде != null) {
            куски.removeTicket(БИЛЕТ, боря.билетГде, боря.билетРадиус, боря.билетГде);
        }
        боря.билетГде = здесь;
        боря.билетРадиус = радиус;
        OwnLoading данные = OwnLoading.of(level);
        данные.где.put(боря.getUuid(), здесь.toLong());
        данные.markDirty();
    }

    static void отпустить(BoryaEntity боря, RemovalReason почему) {
        ServerWorld level = (ServerWorld)боря.getEntityWorld();
        if (боря.билетГде != null) {
            level.getChunkManager().removeTicket(БИЛЕТ, боря.билетГде, боря.билетРадиус, боря.билетГде);
            боря.билетГде = null;
        }
        if (почему == RemovalReason.UNLOADED_TO_CHUNK || почему == RemovalReason.UNLOADED_WITH_PLAYER) {
            return;
        }
        OwnLoading данные = OwnLoading.of(level);
        if (данные.где.remove(боря.getUuid()) != null) {
            данные.markDirty();
        }
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound все = new NbtCompound();
        for (Map.Entry<UUID, Long> е : this.где.entrySet()) {
            все.putLong(е.getKey().toString(), е.getValue().longValue());
        }
        nbt.put("borya", (NbtElement)все);
        return nbt;
    }

    public void fromTag(NbtCompound tag) {
                NbtCompound все = tag.getCompound("borya");
        for (String ключ : все.getKeys()) {
            try {
                this.где.put(UUID.fromString(ключ), все.getLong(ключ));
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
        }
}

