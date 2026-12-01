/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.minecraft.item.SwordItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.PickaxeItem;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.wood.Axes;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ToolItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.tag.ItemTags;
import net.minecraft.util.Identifier;

public final class МешокБори
extends SimpleInventory {
    public static final int ОБЫЧНЫХ = 27;
    public static final int КИРКА = 27;
    public static final int ТОПОР = 28;
    public static final int ЛОПАТА = 29;
    public static final int МОТЫГА = 30;
    public static final int МЕЧ = 31;
    public static final int ЛУК = 32;
    public static final int СТРЕЛЫ = 33;
    public static final int ЩИТ = 34;
    public static final int БЛОКИ_1 = 35;
    public static final int БЛОКИ_2 = 36;
    public static final int ЗАПАС_КИРКА = 37;
    public static final int ЗАПАС_ТОПОР = 38;
    public static final int ЗАПАС_ЛОПАТА = 39;
    public static final int ЗАПАС_МОТЫГА = 40;
    public static final int ЗАПАС_МЕЧ = 41;
    public static final int ЗАПАС_ЛУК = 42;
    public static final int ЗАПАС_ЩИТ = 43;
    public static final int ВСЕГО = 44;
    public static final int[] В_ОКНЕ = new int[]{27, 28, 29, 30, 31, 32, 33, 34};
    public static final int[] БЛОКИ = new int[]{35, 36};
    private static final int[] ОДНОЙ_ВЕЩИ = new int[]{27, 28, 29, 30, 31, 32, 34};
    public static final int[] ЗАПАСНЫЕ = new int[]{37, 38, 39, 40, 41, 42, 43};
    private static final int[] ОБЫЧНЫЕ = new int[27];

    public static int запасная(int ячейка) {
        for (int к = 0; к < ОДНОЙ_ВЕЩИ.length; ++к) {
            if (ОДНОЙ_ВЕЩИ[к] != ячейка) continue;
            return ЗАПАСНЫЕ[к];
        }
        return -1;
    }

    public static int главная(int место) {
        for (int к = 0; к < ЗАПАСНЫЕ.length; ++к) {
            if (ЗАПАСНЫЕ[к] != место) continue;
            return ОДНОЙ_ВЕЩИ[к];
        }
        return -1;
    }

    public МешокБори() {
        super(44);
    }

    public static Identifier контур(int место) {
        if (МешокБори.главная(место) >= 0) {
            return МешокБори.контур(МешокБори.главная(место));
        }
        return switch (место) {
            case 27 -> new Identifier((String)"item/empty_slot_pickaxe");
            case 28 -> new Identifier((String)"item/empty_slot_axe");
            case 29 -> new Identifier((String)"item/empty_slot_shovel");
            case 30 -> new Identifier((String)"item/empty_slot_hoe");
            case 31 -> new Identifier((String)"item/empty_slot_sword");
            case 32 -> new Identifier((String)"item/empty_slot_bow");
            case 33 -> new Identifier((String)"item/empty_slot_arrows");
            case 34 -> new Identifier((String)"item/empty_armor_slot_shield");
            case 35, 36 -> new Identifier((String)"item/empty_slot_blocks");
            default -> null;
        };
    }

    public static int своя(ItemStack s) {
        if (s.isEmpty()) {
            return -1;
        }
        if (s.getItem() instanceof PickaxeItem) {
            return 27;
        }
        if (s.getItem() instanceof AxeItem) {
            return 28;
        }
        if (s.getItem() instanceof ShovelItem) {
            return МешокБори.лопатаНеПоСилам(s) ? -1 : 29;
        }
        if (s.getItem() instanceof HoeItem) {
            return 30;
        }
        if (s.getItem() instanceof SwordItem) {
            return 31;
        }
        if (s.getItem() == Items.BOW) {
            return 32;
        }
        if (s.getItem().isIn(ItemTags.ARROWS)) {
            return 33;
        }
        if (s.getItem() == Items.SHIELD) {
            return 34;
        }
        return МешокБори.блок(s) ? 35 : -1;
    }

    public static boolean блок(ItemStack s) {
        return s.getItem() == Items.COBBLESTONE || s.getItem() == Items.DIRT;
    }

    public static boolean лопатаНеПоСилам(ItemStack s) {
        return s.getItem() instanceof ShovelItem && !МешокБори.поСилам(s);
    }

    public static boolean поСилам(ItemStack s) {
        if (s.getItem() instanceof AxeItem || s.getItem() instanceof ShovelItem || s.getItem() instanceof HoeItem) {
            return МешокБори.ступень(s) <= OpenSkills.инструменты();
        }
        if (s.getItem() instanceof PickaxeItem) {
            return МешокБори.ступень(s) <= Кирка.ступеньКирки();
        }
        return true;
    }

    public static int весИнструмента(ItemStack s) {
        if (s.getItem() instanceof ShovelItem) {
            int с = МешокБори.ступень(s);
            return (с > 0 && с <= OpenSkills.инструменты() ? 10000 : 1000) + МешокБори.ранг(s, 29);
        }
        int ячейка = МешокБори.своя(s);
        return ячейка == 27 || ячейка == 28 || ячейка == 30 ? МешокБори.вес(ячейка, s) : 0;
    }

    private static int[] места(int своя) {
        int[] nArray;
        if (своя == 35) {
            return БЛОКИ;
        }
        int запас = МешокБори.запасная(своя);
        if (запас >= 0) {
            int[] nArray2 = new int[2];
            nArray2[0] = своя;
            nArray = nArray2;
            nArray2[1] = запас;
        } else {
            int[] nArray3 = new int[1];
            nArray = nArray3;
            nArray3[0] = своя;
        }
        return nArray;
    }

    public static boolean годится(int место, ItemStack s) {
        if (место < 27 || s.isEmpty()) {
            return true;
        }
        int чья = МешокБори.своя(s);
        if (место == 35 || место == 36) {
            return чья == 35;
        }
        int род = МешокБори.главная(место);
        return чья == (род >= 0 ? род : место);
    }

    public boolean isValid(int slot, ItemStack stack) {
        return МешокБори.годится(slot, stack);
    }

    public void setStack(int slot, ItemStack stack) {
        if (slot < 0 || slot >= 44 || МешокБори.годится(slot, stack)) {
            super.setStack(slot, stack);
            return;
        }
        this.setStack(slot, ItemStack.EMPTY);
        ItemStack некуда = this.разложить(stack);
        if (!некуда.isEmpty()) {
            this.setStack(slot, некуда);
        }
        this.markDirty();
    }

    public ItemStack addStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack остаток = this.разложить(stack.copy());
        this.markDirty();
        return остаток;
    }

    public boolean canInsert(ItemStack stack) {
        for (int i = 0; i < 44; ++i) {
            ItemStack там = this.getStack(i);
            if (!(там.isEmpty() ? МешокБори.годится(i, stack) : ItemStack.areEqual((ItemStack)там, (ItemStack)stack) && там.getCount() < там.getMaxCount())) continue;
            return true;
        }
        return false;
    }

    private ItemStack разложить(ItemStack s) {
        int чья = МешокБори.своя(s);
        if (чья >= 0) {
            s = this.в(МешокБори.места(чья), s);
        }
        return s.isEmpty() ? ItemStack.EMPTY : this.в(ОБЫЧНЫЕ, s);
    }

    private ItemStack в(int[] места, ItemStack s) {
        for (int i : места) {
            int влезет;
            if (s.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack там = (ItemStack)this.getStack(i);
            if (там.isEmpty() || !ItemStack.areEqual((ItemStack)там, (ItemStack)s) || (влезет = Math.min(там.getMaxCount(), this.getMaxCountPerStack()) - там.getCount()) <= 0) continue;
            int n = Math.min(влезет, s.getCount());
            там.increment(n);
            s.decrement(n);
        }
        for (int i : места) {
            if (s.isEmpty()) {
                return ItemStack.EMPTY;
            }
            if (!((ItemStack)this.getStack(i)).isEmpty()) continue;
            int max = Math.min(s.getMaxCount(), this.getMaxCountPerStack());
            if (s.getCount() <= max) {
                this.setStack(i, s);
                return ItemStack.EMPTY;
            }
            this.setStack(i, s.split(max));
        }
        return s.isEmpty() ? ItemStack.EMPTY : s;
    }

    public boolean прибрать() {
        return this.прибрать(Set.of());
    }

    public boolean прибрать(Set<Integer> вРуках) {
        int i;
        boolean было = false;
        for (i = 27; i < 44; ++i) {
            ItemStack s = (ItemStack)this.getStack(i);
            if (s.isEmpty() || МешокБори.годится(i, s)) continue;
            this.setStack(i, ItemStack.EMPTY);
            ItemStack некуда = this.в(ОБЫЧНЫЕ, s);
            if (!некуда.isEmpty()) {
                this.setStack(i, некуда);
            }
            было = true;
        }
        for (int к = 0; к < ОДНОЙ_ВЕЩИ.length; ++к) {
            int ячейка = ОДНОЙ_ВЕЩИ[к];
            int запас = ЗАПАСНЫЕ[к];
            if (вРуках.contains(ячейка)) {
                ItemStack там = (ItemStack)this.getStack(ячейка);
                if (!там.isEmpty()) {
                    ItemStack некуда;
                    this.setStack(ячейка, ItemStack.EMPTY);
                    ItemStack itemStack = некуда = ((ItemStack)this.getStack(запас)).isEmpty() ? this.в(new int[]{запас}, там) : там;
                    if (!некуда.isEmpty()) {
                        некуда = this.в(ОБЫЧНЫЕ, некуда);
                    }
                    if (некуда.isEmpty()) {
                        было = true;
                    } else {
                        this.setStack(ячейка, некуда);
                    }
                }
                было |= this.лучшееВ(запас, ячейка, ОБЫЧНЫЕ);
                continue;
            }
            было |= this.лучшееВ(ячейка, ячейка, new int[]{запас});
            было |= this.лучшееВ(ячейка, ячейка, ОБЫЧНЫЕ);
            было |= this.лучшееВ(запас, ячейка, ОБЫЧНЫЕ);
        }
        for (i = 0; i < 27; ++i) {
            ItemStack s = (ItemStack)this.getStack(i);
            if (МешокБори.своя(s) != 33) continue;
            int было_ = s.getCount();
            ItemStack ост = this.в(new int[]{33}, s);
            this.setStack(i, ост);
            было |= ост.getCount() != было_ || ост.isEmpty();
        }
        if (было |= this.добратьБлоки()) {
            this.markDirty();
        }
        return было;
    }

    private boolean лучшееВ(int куда, int род, int[] откуда) {
        int лучшее = -1;
        int лучшийВес = МешокБори.вес(род, (ItemStack)this.getStack(куда));
        for (int i : откуда) {
            int в;
            ItemStack s;
            if (i == куда || МешокБори.своя(s = (ItemStack)this.getStack(i)) != род || (в = МешокБори.вес(род, s)) <= лучшийВес) continue;
            лучшее = i;
            лучшийВес = в;
        }
        if (лучшее < 0) {
            return false;
        }
        ItemStack было = (ItemStack)this.getStack(куда);
        this.setStack(куда, ((ItemStack)this.getStack(лучшее)));
        this.setStack(лучшее, было);
        return true;
    }

    public boolean дополнитьБлоки() {
        if (!((ItemStack)this.getStack(35)).isEmpty() || !((ItemStack)this.getStack(36)).isEmpty()) {
            return false;
        }
        boolean переложил = false;
        for (int i = 0; i < 27; ++i) {
            ItemStack s = (ItemStack)this.getStack(i);
            if (!МешокБори.блок(s)) continue;
            int было = s.getCount();
            ItemStack ост = this.в(БЛОКИ, s);
            this.setStack(i, ост);
            переложил |= ост.isEmpty() || ост.getCount() != было;
        }
        if (переложил) {
            this.markDirty();
        }
        return переложил;
    }

    public boolean добратьБлоки() {
        boolean переложил = false;
        for (Item что : new Item[]{Items.DIRT, Items.COBBLESTONE}) {
            block1: for (int я : БЛОКИ) {
                if (!((ItemStack)this.getStack(я)).isEmpty()) continue;
                for (int i = 0; i < 27; ++i) {
                    ItemStack s = (ItemStack)this.getStack(i);
                    if (!((s.getItem() == что))) continue;
                    this.setStack(я, s);
                    this.setStack(i, ItemStack.EMPTY);
                    переложил = true;
                    continue block1;
                }
            }
        }
        for (int я : БЛОКИ) {
            ItemStack там = (ItemStack)this.getStack(я);
            if (!МешокБори.блок(там)) continue;
            for (int i = 0; i < 27 && там.getCount() < там.getMaxCount(); ++i) {
                ItemStack s = (ItemStack)this.getStack(i);
                if (s.isEmpty() || !ItemStack.areEqual((ItemStack)там, (ItemStack)s)) continue;
                int n = Math.min(там.getMaxCount() - там.getCount(), s.getCount());
                там.increment(n);
                s.decrement(n);
                if (s.isEmpty()) {
                    this.setStack(i, ItemStack.EMPTY);
                }
                переложил = true;
            }
        }
        if (переложил) {
            this.markDirty();
        }
        return переложил;
    }

    public int блоковВЯчейке() {
        int n = 0;
        for (int я : БЛОКИ) {
            ItemStack s = (ItemStack)this.getStack(я);
            if (!МешокБори.блок(s)) continue;
            n += s.getCount();
        }
        return n;
    }

    public int блоковВМешке() {
        int n = 0;
        for (int i = 0; i < 27; ++i) {
            ItemStack s = (ItemStack)this.getStack(i);
            if (!МешокБори.блок(s)) continue;
            n += s.getCount();
        }
        return n;
    }

    static int вес(int ячейка, ItemStack s) {
        boolean умеет;
        if (s.isEmpty() || МешокБори.своя(s) != ячейка) {
            return 0;
        }
        if (ячейка == 31) {
            int с = Снаряжение.ступеньМеча(s);
            boolean умеет2 = с > 0 && (Снаряжение.умеетНаСтенде >= с || OpenSkills.открыт("fight", "м" + с));
            return (умеет2 ? 1000 : 100) + Math.round(Снаряжение.силаМеча(s) * 10.0f);
        }
        if (ячейка == 32) {
            return 100 + Чары.уровень(s, Enchantments.POWER);
        }
        if (ячейка == 34) {
            return 100 + Math.max(0, s.getMaxDamage() - s.getDamage()) / 1000;
        }
        int с = МешокБори.ступень(s);
        if (ячейка == 27) {
            if (Кирка.какВИгре()) {
                if (!МешокБори.поСилам(s)) {
                    return 10 + с;
                }
                if (КиркаХозяйки.она(s)) {
                    return 100000;
                }
            }
            return с < 3 ? 100 + с : 1000 + МешокБори.быстрота(s, Blocks.STONE.getDefaultState());
        }
        boolean bl = умеет = с > 0 && с <= OpenSkills.инструменты();
        if (ячейка == 28) {
            return (умеет ? 10000 : 1000) + Axes.ранг(s);
        }
        if (ячейка == 29 || ячейка == 30) {
            return (умеет ? 10000 : 1000) + МешокБори.ранг(s, ячейка);
        }
        return (умеет ? 100 : 10) + с;
    }

    static int ранг(ItemStack s, int ячейка) {
        ToolItem t;
        BlockState по = (ячейка == 29 ? Blocks.DIRT : Blocks.HAY_BLOCK).getDefaultState();
        Item item = s.getItem();
        boolean золотая = item instanceof ToolItem && (t = (ToolItem)item).getMaterial() == ToolMaterials.GOLD;
        return (золотая ? 1 : 500) + МешокБори.быстрота(s, по);
    }

    static int быстрота(ItemStack s, BlockState по) {
        double скорость = s.getMiningSpeedMultiplier(по);
        if (скорость > 1.0) {
            скорость += Чары.эффективность(s);
        }
        return (int)Math.min(499L, Math.round(скорость * 10.0));
    }

    static int ступень(ItemStack s) {
        Item item = s.getItem();
        if (!(item instanceof ToolItem)) {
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
        return t.getMaterial() == ToolMaterials.DIAMOND ? 4 : 5;
    }

    static {
        for (int i = 0; i < 27; ++i) {
            МешокБори.ОБЫЧНЫЕ[i] = i;
        }
    }
}

