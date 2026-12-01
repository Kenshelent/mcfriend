/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.minecraft.nbt.NbtString;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.LiteralText;

import java.util.List;
import net.donila.friend.skills.MineProgress;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class КиркаХозяйки {
    private static final String МЕТКА = "mcfriend_kirka_hozyaiki";
    public static final int БЛОКОВ = 40;
    public static final int ТРЕЩИТ = 5;

    private КиркаХозяйки() {
    }

    public static ItemStack новая() {
        ItemStack s = new ItemStack((ItemConvertible)Items.WOODEN_PICKAXE);
        s.setCustomName(new LiteralText((String)"Кирка прежней хозяйки"));
        NbtList lore = new NbtList();
        lore.add(NbtString.of(Text.Serializer.toJson(new LiteralText((String)"Досталась Боре от прежней хозяйки. Совсем старая.").styled(стиль -> стиль.withColor(Formatting.GRAY).withItalic(Boolean.valueOf(false))))));
        NbtCompound display = s.getOrCreateTag().getCompound("display");
        display.put("Lore", lore);
        s.getOrCreateTag().put("display", display);
        s.getOrCreateTag().putBoolean(МЕТКА, true);
        s.setDamage(Math.max(0, s.getMaxDamage() - 40));
        return s;
    }

    public static boolean она(ItemStack s) {
        if (s.isEmpty() || !((s.getItem() == Items.WOODEN_PICKAXE))) {
            return false;
        }
        return s.getOrCreateTag().getBoolean(МЕТКА);
    }

    public static boolean спрятана(ItemStack s) {
        return КиркаХозяйки.она(s) && !MineProgress.взят("к1");
    }

    public static int осталось(ItemStack s) {
        return s.getMaxDamage() - s.getDamage();
    }
}

