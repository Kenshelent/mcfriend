/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.minecraft.enchantment.EnchantmentHelper;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;

public final class Чары {
    private Чары() {
    }

    public static int уровень(ItemStack вещь, Enchantment чары) {
        return EnchantmentHelper.getLevel(чары, вещь);
    }

    public static double эффективность(ItemStack вещь) {
        int у = Чары.уровень(вещь, Enchantments.EFFICIENCY);
        return у > 0 ? (double)(у * у) + 1.0 : 0.0;
    }
}

