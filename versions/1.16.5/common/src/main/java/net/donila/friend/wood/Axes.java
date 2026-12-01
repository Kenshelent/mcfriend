/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wood;

import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.block.Blocks;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolItem;
import net.minecraft.item.ToolMaterials;

public final class Axes {
    private Axes() {
    }

    public static int ступень(ItemStack чем) {
        Item item;
        if (чем.isEmpty() || !(чем.getItem() instanceof AxeItem) || !((item = чем.getItem()) instanceof ToolItem)) {
            return 0;
        }
        ToolItem t = (ToolItem)item;
        if (t.getMaterial() == ToolMaterials.WOOD) {
            return 1;
        }
        if (t.getMaterial() == ToolMaterials.STONE || t.getMaterial() == ToolMaterials.GOLD) {
            return 2;
        }
        if (t.getMaterial() == ToolMaterials.IRON) {
            return 3;
        }
        if (t.getMaterial() == ToolMaterials.DIAMOND) {
            return 4;
        }
        return 5;
    }

    public static int умеет() {
        return OpenSkills.инструменты();
    }

    public static boolean годится(ItemStack чем) {
        int с = Axes.ступень(чем);
        return с > 0 && с <= Axes.умеет();
    }

    public static double скорость(ItemStack топор) {
        double с = топор.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
        return с > 1.0 ? с + Чары.эффективность(топор) : с;
    }

    public static int ранг(ItemStack топор) {
        if (Axes.ступень(топор) == 0) {
            return 0;
        }
        int быстрота = (int)Math.min(499L, Math.round(Axes.скорость(топор) * 10.0));
        return (Axes.золотой(топор) ? 1 : 500) + быстрота;
    }

    private static boolean золотой(ItemStack топор) {
        ToolItem t;
        Item item = топор.getItem();
        return item instanceof ToolItem && (t = (ToolItem)item).getMaterial() == ToolMaterials.GOLD;
    }

    public static ItemStack лучший(WalkerEntity who) {
        ItemStack лучший = Axes.годится(who.getMainHandStack()) ? who.getMainHandStack() : ItemStack.EMPTY;
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!Axes.годится(s) || Axes.ранг(s) <= Axes.ранг(лучший)) continue;
            лучший = s;
        }
        return лучший;
    }

    public static int ступеньУ(WalkerEntity who) {
        int с = Axes.годится(who.getMainHandStack()) ? Axes.ступень(who.getMainHandStack()) : 0;
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!Axes.годится(s)) continue;
            с = Math.max(с, Axes.ступень(s));
        }
        return с;
    }

    public static int сколько(int ступень, int выбрано) {
        if (ступень >= 4) {
            boolean можно = выбрано == 16 || выбрано == 32 || выбрано == 64 || ступень >= 5 && выбрано == 128;
            return можно ? выбрано : 32;
        }
        return ступень >= 2 ? 32 : 16;
    }
}

