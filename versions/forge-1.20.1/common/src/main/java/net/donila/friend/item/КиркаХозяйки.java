package net.donila.friend.item;

import net.donila.friend.skills.MineProgress;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class КиркаХозяйки {
    private static final String МЕТКА = "mcfriend_kirka_hozyaiki";
    public static final int БЛОКОВ = 40;
    public static final int ТРЕЩИТ = 5;

    private КиркаХозяйки() {
    }

    public static ItemStack новая() {
        ItemStack s = new ItemStack(Items.WOODEN_PICKAXE);
        s.setHoverName(Component.literal("Кирка прежней хозяйки"));
        ListTag lore = new ListTag();
        lore.add(StringTag.valueOf(Component.Serializer.toJson(
            Component.literal("Досталась Боре от прежней хозяйки. Совсем старая.")
                .withStyle(стиль -> стиль.withColor(ChatFormatting.GRAY).withItalic(false))
        )));
        s.getOrCreateTagElement("display").put("Lore", lore);
        s.getOrCreateTag().putBoolean(МЕТКА, true);
        s.setDamageValue(Math.max(0, s.getMaxDamage() - 40));
        return s;
    }

    public static boolean она(ItemStack s) {
        if (!s.isEmpty() && s.is(Items.WOODEN_PICKAXE)) {
            CompoundTag д = s.getTag();
            return д != null && д.getBoolean(МЕТКА);
        } else {
            return false;
        }
    }

    public static boolean спрятана(ItemStack s) {
        return она(s) && !MineProgress.взят("к1");
    }

    public static int осталось(ItemStack s) {
        return s.getMaxDamage() - s.getDamageValue();
    }
}
