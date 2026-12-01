/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - ChunkSection(Registry<Biome>) (1.21) -> ChunkSection(int yOffset); readDataPacket -> fromPacket.
 *   В 1.16.5 секции НЕ хранят биомы (биомы на уровне чанка, BiomeArray); пакет секции = только блоки.
 *   место(): биом берётся из клиентского мира (getBiomeAccess) — отклонение, помечено в отчёте.
 * - ChunkNibbleArray(int) в 1.16.5 protected и принимает РАЗМЕР, не значение заполнения;
 *   заполнение нибблом делается вручную byte[2048].
 * - BlockView 1.16.5 без getBottomY; ColorResolver = net.minecraft.world.level.ColorResolver.
 * - blocksMovement() в 1.16.5 на Material, не на BlockState.
 * - MatchException (Java 21) не компилируется под release 16 -> обычный switch.
 * - RegistryKeys.BIOME (1.21) -> Registry.BIOME_KEY.
 */
package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;

import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.donila.friend.okno.ОкноБориМир;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.fluid.FluidState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.light.LightingProvider;
import net.minecraft.world.level.ColorResolver;

@ClientOnly
public final class МирКопия
implements BlockRenderView {
    public static final МирКопия ОН = new МирКопия();
    private final Long2ObjectOpenHashMap<Кусок> куски = new Long2ObjectOpenHashMap();
    final LongOpenHashSet грязные = new LongOpenHashSet();
    final LongArrayList убранные = new LongArrayList();
    private final Long2IntOpenHashMap верхи = new Long2IntOpenHashMap();
    private int боря = -1;
    private long последнийГде = Long.MIN_VALUE;
    private Кусок последний;

    private МирКопия() {
    }

    static void принять(ОкноБориМир м) {
        MinecraftClient игра = MinecraftClient.getInstance();
        if (игра.world == null || !(игра.currentScreen instanceof ОкноБориScreen)) {
            return;
        }
        ОН.взять(м, (Registry<Biome>)игра.world.getRegistryManager().get(Registry.BIOME_KEY));
    }

    /*
     * Параметр места сохранён для совместимости формы; в 1.16.5 ChunkSection биомов не содержит,
     * биом для место() читается из клиентского мира (та же карта вокруг Бори).
     */
    void взять(ОкноБориМир м, Registry<Biome> места) {
        if (м.боря() != this.боря) {
            this.очистить();
            this.боря = м.боря();
        }
        for (long где : м.убрать()) {
            if (this.куски.remove(где) == null) continue;
            this.убранные.add(где);
            this.грязные.remove(где);
            this.соседи(где);
        }
        Iterator<ОкноБориМир.Кусок> iterator = м.куски().iterator();
        while (iterator.hasNext()) {
            ОкноБориМир.Кусок к = iterator.next();
            ChunkSection секция = new ChunkSection(ChunkSectionPos.unpackY(к.где()));
            try {
                секция.fromPacket(new PacketByteBuf(Unpooled.wrappedBuffer((byte[])к.блоки())));
            }
            catch (RuntimeException e) {
                continue;
            }
            this.куски.put(к.где(), new Кусок(секция, МирКопия.слой(к.небо()), МирКопия.слой(к.свет())));
            this.грязные.add(к.где());
            this.соседи(к.где());
        }
        this.последнийГде = Long.MIN_VALUE;
        this.последний = null;
        this.верхи.clear();
    }

    private void соседи(long где) {
        for (Direction d : Direction.values()) {
            long сосед = ChunkSectionPos.offset(где, d);
            if (!this.куски.containsKey(сосед)) continue;
            this.грязные.add(сосед);
        }
    }

    /*
     * 1.16.5: ChunkNibbleArray(byte[2048]) публичный; заполняющий конструктор protected и про размер.
     * Семантика 1.21 (заполнить нибблом значения) воспроизводится вручную.
     */
    private static ChunkNibbleArray слой(byte[] б) {
        if (б.length == 2048) {
            return new ChunkNibbleArray(б);
        }
        int v = б.length > 0 ? б[0] & 0xF : 0;
        byte[] полные = new byte[2048];
        Arrays.fill(полные, (byte)((v << 4) | v));
        return new ChunkNibbleArray(полные);
    }

    void очистить() {
        this.убранные.addAll((LongCollection)this.куски.keySet());
        this.куски.clear();
        this.грязные.clear();
        this.боря = -1;
        this.верхи.clear();
        this.последнийГде = Long.MIN_VALUE;
        this.последний = null;
    }

    boolean есть(long где) {
        return this.куски.containsKey(где);
    }

    ChunkSection секция(long где) {
        Кусок к = (Кусок)this.куски.get(где);
        return к == null ? null : к.блоки;
    }

    private Кусок кусок(int x, int y, int z) {
        long где = ChunkSectionPos.asLong(x >> 4, y >> 4, z >> 4);
        if (где != this.последнийГде) {
            this.последний = (Кусок)this.куски.get(где);
            this.последнийГде = где;
        }
        return this.последний;
    }

    int верх(int x, int z) {
        long ключ = (long)x << 32 ^ (long)z & 0xFFFFFFFFL;
        if (this.верхи.containsKey(ключ)) {
            return this.верхи.get(ключ);
        }
        int sx = x >> 4;
        int sz = z >> 4;
        int низ = Integer.MAX_VALUE;
        int верх = Integer.MIN_VALUE;
        LongIterator longIterator = this.куски.keySet().iterator();
        while (longIterator.hasNext()) {
            long где = (Long)longIterator.next();
            if (ChunkSectionPos.unpackX(где) != sx || ChunkSectionPos.unpackZ(где) != sz) continue;
            низ = Math.min(низ, ChunkSectionPos.unpackY(где));
            верх = Math.max(верх, ChunkSectionPos.unpackY(где));
        }
        int ответ = низ == Integer.MAX_VALUE ? Integer.MIN_VALUE : низ << 4;
        block1: for (int sy = верх; sy >= низ && низ != Integer.MAX_VALUE; --sy) {
            Кусок к = (Кусок)this.куски.get(ChunkSectionPos.asLong(sx, sy, sz));
            if (к == null) continue;
            for (int ly = 15; ly >= 0; --ly) {
                BlockState блок = к.блоки.getBlockState(x & 0xF, ly, z & 0xF);
                if (!блок.getMaterial().blocksMovement() && блок.getFluidState().isEmpty()) continue;
                ответ = (sy << 4) + ly + 1;
                break block1;
            }
        }
        this.верхи.put(ключ, ответ);
        return ответ;
    }

    /*
     * Отклонение 1.16.5: биомов в пакете секций нет (секции 1.16.5 хранят только блоки);
     * биом читается из клиентского мира в той же точке. Для другого измерения Бори биом
     * может не совпасть с серверным (влияет только на цвет неба/воды/осадки в окне).
     */
    Biome место(int x, int y, int z) {
        Кусок к = this.кусок(x, y, z);
        if (к == null) {
            return null;
        }
        MinecraftClient игра = MinecraftClient.getInstance();
        if (игра.world == null) {
            return null;
        }
        return игра.world.getBiomeAccess().getBiome(new BlockPos(x, y, z));
    }

    public boolean есть(BlockPos p) {
        return this.кусок(p.getX(), p.getY(), p.getZ()) != null;
    }

    public BlockState getBlockState(BlockPos pos) {
        Кусок к = this.кусок(pos.getX(), pos.getY(), pos.getZ());
        return к == null ? Blocks.AIR.getDefaultState() : к.блоки.getBlockState(pos.getX() & 0xF, pos.getY() & 0xF, pos.getZ() & 0xF);
    }

    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    public int getHeight() {
        return 4096;
    }

    public float getBrightness(Direction direction, boolean shaded) {
        if (!shaded) {
            return 1.0f;
        }
        switch (direction) {
            case DOWN: return 0.5f;
            case UP: return 1.0f;
            case NORTH:
            case SOUTH: return 0.8f;
            case WEST:
            case EAST: return 0.6f;
            default: throw new IllegalStateException("неизвестное направление: " + direction);
        }
    }

    public LightingProvider getLightingProvider() {
        MinecraftClient игра = MinecraftClient.getInstance();
        return игра.world != null ? игра.world.getLightingProvider() : null;
    }

    public int getLightLevel(LightType type, BlockPos pos) {
        Кусок к = this.кусок(pos.getX(), pos.getY(), pos.getZ());
        if (к == null) {
            return type == LightType.SKY ? 15 : 0;
        }
        return (type == LightType.SKY ? к.небо : к.свет).get(pos.getX() & 0xF, pos.getY() & 0xF, pos.getZ() & 0xF);
    }

    public int getBaseLightLevel(BlockPos pos, int ambientDarkness) {
        return Math.max(this.getLightLevel(LightType.BLOCK, pos), this.getLightLevel(LightType.SKY, pos) - ambientDarkness);
    }

    public int getColor(BlockPos pos, ColorResolver colorResolver) {
        int r = 0;
        int g = 0;
        int b = 0;
        int n = 0;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                Biome место = this.место(pos.getX() + dx, pos.getY(), pos.getZ() + dz);
                if (место == null) continue;
                int c = colorResolver.getColor(место, (double)(pos.getX() + dx), (double)(pos.getZ() + dz));
                r += c >> 16 & 0xFF;
                g += c >> 8 & 0xFF;
                b += c & 0xFF;
                ++n;
            }
        }
        if (n == 0) {
            return 0xFFFFFF;
        }
        return r / n << 16 | g / n << 8 | b / n;
    }

    @ClientOnly
    private record Кусок(ChunkSection блоки, ChunkNibbleArray небо, ChunkNibbleArray свет) {
    }
}
