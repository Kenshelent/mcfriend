package net.donila.friend.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public final class Чары {
    private Чары() {
    }

    public static int уровень(ItemStack вещь, Enchantment чары) {
        return EnchantmentHelper.getItemEnchantmentLevel(чары, вещь);
    }

    public static double эффективность(ItemStack вещь) {
        int у = уровень(вещь, Enchantments.BLOCK_EFFICIENCY);
        return у > 0 ? у * у + 1.0 : 0.0;
    }
}
