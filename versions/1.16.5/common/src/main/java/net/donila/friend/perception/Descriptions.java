/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.perception;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

public final class Descriptions {
    private static final Map<Block, String> BY_BLOCK = new HashMap<Block, String>();
    private static final String UNKNOWN = "какой-то незнакомый камень, внутри что-то есть";

    private Descriptions() {
    }

    private static void describe(String text, Block ... blocks) {
        for (Block block : blocks) {
            BY_BLOCK.put(block, text);
        }
    }

    public static String of(Block block) {
        return BY_BLOCK.getOrDefault(block, UNKNOWN);
    }

    static {
        Descriptions.describe("чёрные матовые пятна в сером камне", Blocks.COAL_ORE);
        Descriptions.describe("бледно-рыжие продолговатые потёки в сером камне", Blocks.IRON_ORE);
        Descriptions.describe("крупные жёлтые блестящие капли в сером камне", Blocks.GOLD_ORE);
        Descriptions.describe("ярко-красные округлые пятна в сером камне", Blocks.REDSTONE_ORE);
        Descriptions.describe("ярко-синие угловатые крапины в сером камне", Blocks.LAPIS_ORE);
        Descriptions.describe("ярко-зелёные кристаллики в сером камне", Blocks.EMERALD_ORE);
        Descriptions.describe("бирюзовые угловатые кристаллы, светлые на изломе, в сером камне", Blocks.DIAMOND_ORE);
        Descriptions.describe("мелкие жёлтые крапинки в тёмно-красной ноздреватой породе", Blocks.NETHER_GOLD_ORE);
        Descriptions.describe("белые изогнутые полосы в тёмно-красной ноздреватой породе", Blocks.NETHER_QUARTZ_ORE);
        Descriptions.describe("бурый металлический блок с тёмными разводами, без блеска", Blocks.ANCIENT_DEBRIS);
    }
}

