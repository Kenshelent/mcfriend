/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.PersistentState;

public final class Placed
extends PersistentState {
    public Placed() { super(ИМЯ); }
    private static final String ИМЯ = "mcfriend_placed";
    private static final int ПРЕДЕЛ = 16384;
    private final Long2ObjectOpenHashMap<LongOpenHashSet> куски = new Long2ObjectOpenHashMap();
    private static int ставит;
    private final LongOpenHashSet выросло = new LongOpenHashSet();
    private long саженецУбран = Long.MIN_VALUE;
    private long саженецКогда = -1L;
    private final LongArrayList свежиеГде = new LongArrayList();
    private final LongArrayList свежиеКогда = new LongArrayList();
    public static final long ПОМНИТ_СВЕЖЕЕ = 6000L;

    public static void ставитНачал() {
        ++ставит;
    }

    public static void ставитКончил() {
        if (ставит > 0) {
            --ставит;
        }
    }

    public static void сброс() {
        ставит = 0;
    }

    public static Placed of(ServerWorld level) {
        return (Placed)level.getPersistentStateManager().getOrCreate(Placed::new, ИМЯ);
    }

    public static void сменился(ServerWorld level, BlockPos pos, BlockState было, BlockState стало) {
        if (было.getBlock() == стало.getBlock()) {
            return;
        }
        Placed отметки = Placed.of(level);
        if (ставит > 0 && !стало.isAir() && !(стало.getBlock() instanceof FluidBlock)) {
            отметки.отметить(pos);
            отметки.запомнить(pos, level.getTime());
            return;
        }
        if (стало.getBlock().isIn(BlockTags.LOGS) && отметки.саженецУбран == pos.asLong() && отметки.саженецКогда == level.getTime() && отметки.выросло.add(pos.asLong())) {
            отметки.markDirty();
        }
        if (!отметки.выросло.isEmpty() && !стало.getBlock().isIn(BlockTags.LOGS) && отметки.выросло.remove(pos.asLong())) {
            отметки.markDirty();
        }
        if (!отметки.есть(pos)) {
            return;
        }
        if (было.getBlock().isIn(BlockTags.SAPLINGS) && стало.isAir()) {
            отметки.саженецУбран = pos.asLong();
            отметки.саженецКогда = level.getTime();
        }
        if (было.getBlock().isIn(BlockTags.SAPLINGS) && стало.getBlock().isIn(BlockTags.LOGS) && отметки.выросло.add(pos.asLong())) {
            отметки.markDirty();
        }
        if (!(стало.isAir() || стало.getBlock() instanceof FluidBlock || было.getCollisionShape((BlockView)level, pos).isEmpty() || стало.getCollisionShape((BlockView)level, pos).isEmpty())) {
            return;
        }
        отметки.снять(pos);
    }

    public boolean есть(BlockPos pos) {
        LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(ChunkPos.toLong((int)(pos.getX() >> 4), (int)(pos.getZ() >> 4)));
        return клетки != null && клетки.contains(pos.asLong());
    }

    public boolean выросло(BlockPos pos) {
        return this.выросло.contains(pos.asLong());
    }

    void запомнить(BlockPos pos, long когда) {
        int старых;
        this.свежиеГде.add(pos.asLong());
        this.свежиеКогда.add(когда);
        for (старых = 0; старых < this.свежиеКогда.size() && когда - this.свежиеКогда.getLong(старых) > 6000L; ++старых) {
        }
        if (старых > 0) {
            this.свежиеГде.removeElements(0, старых);
            this.свежиеКогда.removeElements(0, старых);
        }
    }

    public List<BlockPos> свежие(BlockPos центр, int радиус, long сЧего) {
        ArrayList<BlockPos> найдено = new ArrayList<BlockPos>();
        for (int i = 0; i < this.свежиеГде.size(); ++i) {
            BlockPos p;
            if (this.свежиеКогда.getLong(i) < сЧего || Math.abs((p = BlockPos.fromLong((long)this.свежиеГде.getLong(i))).getX() - центр.getX()) > радиус || Math.abs(p.getY() - центр.getY()) > радиус || Math.abs(p.getZ() - центр.getZ()) > радиус) continue;
            найдено.add(p);
        }
        return найдено;
    }

    public boolean естьРядом(BlockPos центр, int радиус) {
        for (int dx = -радиус; dx <= радиус; ++dx) {
            for (int dz = -радиус; dz <= радиус; ++dz) {
                int z;
                int x = центр.getX() + dx;
                LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(ChunkPos.toLong((int)(x >> 4), (int)((z = центр.getZ() + dz) >> 4)));
                if (клетки == null) continue;
                for (int dy = -радиус; dy <= радиус; ++dy) {
                    if (!клетки.contains(BlockPos.asLong((int)x, (int)(центр.getY() + dy), (int)z))) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public void отметить(BlockPos pos) {
        long кусок = ChunkPos.toLong((int)(pos.getX() >> 4), (int)(pos.getZ() >> 4));
        if (((LongOpenHashSet)this.куски.computeIfAbsent(кусок, к -> new LongOpenHashSet())).add(pos.asLong())) {
            this.markDirty();
        }
    }

    public void снять(BlockPos pos) {
        long кусок = ChunkPos.toLong((int)(pos.getX() >> 4), (int)(pos.getZ() >> 4));
        LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(кусок);
        if (клетки != null && клетки.remove(pos.asLong())) {
            if (клетки.isEmpty()) {
                this.куски.remove(кусок);
            }
            this.markDirty();
        }
    }

    public long[] рядом(BlockPos центр, int радиус) {
        LongArrayList найдено = new LongArrayList();
        int кx0 = центр.getX() - радиус >> 4;
        int кx1 = центр.getX() + радиус >> 4;
        int кz0 = центр.getZ() - радиус >> 4;
        int кz1 = центр.getZ() + радиус >> 4;
        for (int кx = кx0; кx <= кx1; ++кx) {
            for (int кz = кz0; кz <= кz1; ++кz) {
                LongOpenHashSet клетки = (LongOpenHashSet)this.куски.get(ChunkPos.toLong((int)кx, (int)кz));
                if (клетки == null) continue;
                LongIterator longIterator = клетки.iterator();
                while (longIterator.hasNext()) {
                    long к = (Long)longIterator.next();
                    if (Math.abs(BlockPos.unpackLongX((long)к) - центр.getX()) > радиус || Math.abs(BlockPos.unpackLongY((long)к) - центр.getY()) > радиус || Math.abs(BlockPos.unpackLongZ((long)к) - центр.getZ()) > радиус) continue;
                    найдено.add(к);
                    if (найдено.size() < 16384) continue;
                    return найдено.toLongArray();
                }
            }
        }
        return найдено.toLongArray();
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList список = new NbtList();
        for (LongOpenHashSet клетки : this.куски.values()) {
            список.add(new NbtLongArray(клетки.toLongArray()));
        }
        nbt.put("cells", (NbtElement)список);
        nbt.put("grown", (NbtElement)new NbtLongArray(this.выросло.toLongArray()));
        return nbt;
    }

    public void fromTag(NbtCompound tag) {
                NbtList список = tag.getList("cells", 12);
        for (int i = 0; i < список.size(); ++i) {
            long[] lArray = ((NbtLongArray)список.get(i)).getLongArray();
            int n = lArray.length;
            for (int j = 0; j < n; ++j) {
                long к = lArray[j];
                this.отметить(BlockPos.fromLong((long)к));
            }
        }
        for (long к : tag.getLongArray("grown")) {
            this.выросло.add(к);
        }
        }
}

