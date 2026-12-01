/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Iterator;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Spots;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

final class Дорога {
    private static final int[] К_ТЕБЕ = new int[]{0, -1, 1, 2, 3};
    private static final int[] ОТ_НЕГО = new int[]{0, 1, -1, -2, -3};
    private static final int ПРОСТОР = 512;
    private static final int[][] СТОРОНЫ = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private Дорога() {
    }

    static Ответ спросить(BoryaEntity who, PlayerEntity ты) {
        World мир = who.getEntityWorld();
        double рост = who.getHeight();
        BlockPos твои = Terrain.footing((BlockView)мир, ты.getBlockPos(), рост);
        BlockPos его = Terrain.footing((BlockView)мир, who.getBlockPos(), рост);
        if (!Terrain.standable((BlockView)мир, твои, рост) || !Terrain.standable((BlockView)мир, его, рост)) {
            return Ответ.НЕ_ПОНЯТЬ;
        }
        Итог оттуда = Дорога.обойти(мир, твои, рост, К_ТЕБЕ, 512, true, клетка -> true, клетка -> Дорога.рядом(клетка, его));
        if (оттуда == Итог.ЗАКРЫТО) {
            return Ответ.НЕТ;
        }
        if (оттуда == Итог.ДОШЁЛ) {
            return Ответ.ЕСТЬ;
        }
        return Дорога.обойти(мир, его, рост, ОТ_НЕГО, 512, true, клетка -> true, клетка -> Дорога.рядом(клетка, твои)) == Итог.ЗАКРЫТО ? Ответ.НЕТ : Ответ.ЕСТЬ;
    }

    private static boolean рядом(BlockPos клетка, BlockPos цель) {
        return клетка.getX() == цель.getX() && клетка.getZ() == цель.getZ() && Math.abs(клетка.getY() - цель.getY()) <= 1;
    }

    static Итог обойти(World мир, BlockPos от, double рост, int[] шаги, int предел, boolean вода, Predicate<BlockPos> можно, Predicate<BlockPos> цель) {
        Spots.Columns колонны = Spots.of(мир);
        ArrayDeque<BlockPos> очередь = new ArrayDeque<BlockPos>(List.of(от));
        HashSet<BlockPos> были = new HashSet<BlockPos>(List.of(от));
        while (!очередь.isEmpty()) {
            BlockPos здесь = очередь.poll();
            for (int[] с : СТОРОНЫ) {
                int x = здесь.getX() + с[0];
                int z = здесь.getZ() + с[1];
                if (!можно.test(new BlockPos(x, здесь.getY(), z))) continue;
                if (!колонны.loaded(x, z)) {
                    return Итог.ОТКРЫТО;
                }
                for (int dy : шаги) {
                    BlockPos туда = new BlockPos(x, здесь.getY() + dy, z);
                    if (!Дорога.годится(мир, туда, рост, вода) || !были.add(туда)) continue;
                    if (цель.test(туда)) {
                        return Итог.ДОШЁЛ;
                    }
                    очередь.add(туда);
                }
            }
            Iterator<BlockPos> iterator = List.of(здесь.up(), здесь.down()).iterator();
            while (iterator.hasNext()) {
                BlockPos туда = iterator.next();
                if (!Terrain.climbable((BlockView)мир, здесь) && !Terrain.climbable((BlockView)мир, туда) || !Дорога.годится(мир, туда, рост, вода) || !были.add(туда)) continue;
                if (цель.test(туда)) {
                    return Итог.ДОШЁЛ;
                }
                очередь.add(туда);
            }
            if (были.size() < предел) continue;
            return Итог.ОТКРЫТО;
        }
        return Итог.ЗАКРЫТО;
    }

    private static boolean годится(World мир, BlockPos где, double рост, boolean вода) {
        BlockState там = мир.getBlockState(где);
        if (!вода && Terrain.wet(там)) {
            return false;
        }
        return Terrain.standable((BlockView)мир, где, рост, там) || Terrain.shutGate((BlockView)мир, где);
    }

    static enum Ответ {
        НЕТ,
        ЕСТЬ,
        НЕ_ПОНЯТЬ;

    }

    static enum Итог {
        ДОШЁЛ,
        ЗАКРЫТО,
        ОТКРЫТО;

    }
}

