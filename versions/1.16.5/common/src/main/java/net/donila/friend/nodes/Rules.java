/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes;
import net.minecraft.entity.effect.StatusEffectInstance;
import com.mojang.datafixers.util.Pair;

import java.util.function.Predicate;
import net.minecraft.item.FoodComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.SwordItem;

final class Rules {
    static final String ЛИШНЕЕ = "лишнее";
    static final String ЕДА = "еда";
    static final String СЪЕДОБНАЯ_ЕДА = "съедобная еда";
    static final String ОТРАВА = "отрава";
    static final String ИНСТРУМЕНТ = "инструмент";
    static final String ЧТО_НИБУДЬ = "что-нибудь";

    private Rules() {
    }

    static Predicate<ItemStack> of(String name) {
        return switch (name) {
            case ЛИШНЕЕ -> stack -> !mine(stack);
            case ЕДА -> stack -> stack.getItem().isFood();
            case СЪЕДОБНАЯ_ЕДА -> stack -> stack.getItem().isFood() && !poisons(stack);
            case ОТРАВА -> Rules::poisons;
            case ИНСТРУМЕНТ -> Rules::tool;
            case ЧТО_НИБУДЬ -> stack -> !stack.isEmpty();
            default -> throw new IllegalArgumentException("правила «" + name + "» мод не знает");
        };
    }

    private static boolean poisons(ItemStack stack) {
        FoodComponent food = stack.getItem().getFoodComponent();
        if (food == null) {
            return false;
        }
        for (Pair<StatusEffectInstance, Float> chance : food.getStatusEffects()) {
            if (chance.getFirst().getEffectType().isBeneficial()) continue;
            return true;
        }
        return false;
    }

    private static boolean tool(ItemStack stack) {
        return stack.getItem() instanceof MiningToolItem || stack.getItem() instanceof SwordItem || stack.getItem() instanceof ShearsItem;
    }

    private static boolean mine(ItemStack stack) {
        return Rules.tool(stack) || stack.getItem().isFood();
    }
}

