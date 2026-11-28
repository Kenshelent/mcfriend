package net.donila.friend.nodes;

import java.util.function.Predicate;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;

import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;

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
            case "лишнее" -> stack -> !mine(stack);
            case "еда" -> stack -> stack.getItem().getFoodProperties() != null;
            case "съедобная еда" -> stack -> stack.getItem().getFoodProperties() != null && !poisons(stack);
            case "отрава" -> Rules::poisons;
            case "инструмент" -> Rules::tool;
            case "что-нибудь" -> stack -> !stack.isEmpty();
            default -> throw new IllegalArgumentException("правила «" + name + "» мод не знает");
        };
    }

    private static boolean poisons(ItemStack stack) {
        FoodProperties food = stack.getItem().getFoodProperties();
        if (food == null) {
            return false;
        }

        for (Pair<MobEffectInstance, Float> chance : food.getEffects()) {
            if (!chance.getFirst().getEffect().isBeneficial()) {
                return true;
            }
        }

        return false;
    }

    private static boolean tool(ItemStack stack) {
        return stack.getItem() instanceof DiggerItem || stack.getItem() instanceof SwordItem || stack.getItem() instanceof ShearsItem;
    }

    private static boolean mine(ItemStack stack) {
        return tool(stack) || stack.getItem().getFoodProperties() != null;
    }
}
