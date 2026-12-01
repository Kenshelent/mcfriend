/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.ItemOwner;
import net.minecraft.item.ShovelItem;
import net.donila.friend.shim.Stacks;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Поесть;
import net.donila.friend.task.Ценности;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class Лишнее {
    public static final int РЯД = 9;
    static final double ЕДЫ_СЕБЕ = 10.0;
    static final int ПРОСТОЕ = 0;
    static final int С_ЗВЕРЯ = 1;
    static final int ЗАПАСНОЕ = 2;
    static final int ПРОЧЕЕ = 3;
    static final int НИКОГДА = -1;

    private Лишнее() {
    }

    public static int[] своё(BoryaEntity who) {
        Inventory мешок = who.bag();
        int[] своё = new int[27];
        ArrayList<Integer> еда = new ArrayList<Integer>();
        for (int i = 0; i < 27; ++i) {
            ItemStack s = мешок.getStack(i);
            if (s.isEmpty()) continue;
            if (Лишнее.твоёИлиНужное(who, s)) {
                своё[i] = s.getCount();
                continue;
            }
            if (!Поесть.можноСамому(s)) continue;
            еда.add(i);
        }
        еда.sort((a, b) -> Double.compare(Food.restores(мешок.getStack(a.intValue())), Food.restores(мешок.getStack(b.intValue()))));
        double набрано = 0.0;
        Iterator iterator = еда.iterator();
        while (iterator.hasNext()) {
            int надо;
            int i = (Integer)iterator.next();
            if (набрано >= 10.0) break;
            ItemStack s = мешок.getStack(i);
            double даёт = Math.max(0.1, Food.restores(s));
            своё[i] = надо = Math.min(s.getCount(), (int)Math.ceil((10.0 - набрано) / даёт));
            набрано += (double)надо * даёт;
        }
        return своё;
    }

    static boolean твоёИлиНужное(BoryaEntity who, ItemStack s) {
        if (s.getItem().isIn(ItemTags.BEDS)) {
            return true;
        }
        if (who.дрова() != null && s.getItem().isIn(ItemTags.LOGS)) {
            return true;
        }
        if (ДеревянныеВещи.добыча() && (ДеревянныеВещи.своёДерево(s) || ЖелезныеВещи.своё(who, s))) {
            return true;
        }
        return who.подЗемлёй().естьТвоя() && ПодЗемлёй.рудное(s);
    }

    public static int мест(BoryaEntity who) {
        int[] своё = Лишнее.своё(who);
        int n = 0;
        for (int i = 0; i < 27; ++i) {
            if (who.bag().getStack(i).getCount() <= своё[i]) continue;
            ++n;
        }
        return n;
    }

    public static boolean забит(BoryaEntity who) {
        for (int i = 0; i < 27; ++i) {
            if (!who.bag().getStack(i).isEmpty()) continue;
            return false;
        }
        return true;
    }

    static int ступень(ItemStack s) {
        if (s.getItem().isFood() || Ценности.метка(s) != null || s.getItem().isIn(ItemTags.BEDS)) {
            return -1;
        }
        if (s.getItem() == Items.GRAVEL || s.getItem() == Items.SAND || s.getItem() == Items.RED_SAND || s.getItem() == Items.FLINT || s.getItem().isIn(ItemTags.SAPLINGS) || s.getItem() == Items.STICK || (s.getItem() == Items.BEETROOT_SEEDS || s.getItem() == Items.PUMPKIN_SEEDS || s.getItem() == Items.MELON_SEEDS || s.getItem() == Items.POTATO || s.getItem() == Items.CARROT) || s.getItem() == Items.WHEAT_SEEDS || МешокБори.блок(s) || s.getItem() == Items.ANDESITE || s.getItem() == Items.DIORITE || s.getItem() == Items.GRANITE || s.getItem() == Items.NETHERRACK || s.getItem() == Items.DEAD_BUSH || s.getItem() == Items.GRASS || s.getItem() == Items.FERN || s.getItem() == Items.CLAY_BALL || s.getItem() == Items.STONE) {
            return 0;
        }
        if (s.getItem() == Items.LEATHER || s.getItem() == Items.FEATHER || s.getItem().isIn(ItemTags.WOOL)) {
            return 1;
        }
        if (s.getItem() instanceof ArmorItem || МешокБори.своя(s) >= 0 || s.getItem() instanceof ShovelItem) {
            return 2;
        }
        return 3;
    }

    public static ItemStack выкинуть(BoryaEntity who) {
        Inventory мешок = who.bag();
        int[] своё = Лишнее.своё(who);
        int лучшее = -1;
        int ступеньЛучшего = Integer.MAX_VALUE;
        for (int i = 0; i < 27; ++i) {
            int с;
            ItemStack s = мешок.getStack(i);
            if (s.isEmpty() || своё[i] > 0 || (с = Лишнее.ступень(s)) == -1 || с >= ступеньЛучшего && (с != ступеньЛучшего || s.getCount() >= мешок.getStack(лучшее).getCount())) continue;
            лучшее = i;
            ступеньЛучшего = с;
        }
        if (лучшее < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack что = мешок.getStack(лучшее).copy();
        мешок.setStack(лучшее, ItemStack.EMPTY);
        мешок.markDirty();
        Vec3d взгляд = who.getRotationVector();
        Vec3d вбок = new Vec3d(-взгляд.z, 0.0, взгляд.x);
        Vec3d куда = вбок.lengthSquared() < 1.0E-4 ? who.getPos().add(1.3, 0.0, 0.0) : who.getPos().add(вбок.normalize().multiply(1.3));
        Toss.подНоги((LivingEntity)who, что, куда);
        return что;
    }

    public static BlockPos сундук(BoryaEntity who, ServerWorld мир, double даль) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > даль + 24.0) {
            return null;
        }
        List<ItemStack> лишнее = Лишнее.лишнее(who);
        if (лишнее.isEmpty()) {
            return null;
        }
        int cx = MathHelper.floor((double)дом.x());
        int cz = MathHelper.floor((double)дом.z());
        BlockPos лучший = null;
        double ближе = даль * даль;
        for (BlockPos p : BlockPos.iterate((int)(cx - 24), (int)(дом.низ() - 1), (int)(cz - 24), (int)(cx + 24), (int)(дом.верх() + 1), (int)(cz + 24))) {
            Inventory ящик;
            double d;
            if (!мир.canSetBlock(p) || !(мир.getBlockState(p).getBlock() instanceof ChestBlock) || Box.trapped((World)мир, p) || !BoryaBed.вДоме(дом, p) || (d = who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)p))) > ближе || (ящик = Box.at((World)мир, p)) == null || !Лишнее.местоЕсть(ящик, лишнее)) continue;
            лучший = p.toImmutable();
            ближе = d;
        }
        return лучший;
    }

    static List<ItemStack> лишнее(BoryaEntity who) {
        Inventory мешок = who.bag();
        int[] своё = Лишнее.своё(who);
        ArrayList<ItemStack> всё = new ArrayList<ItemStack>();
        for (int i = 0; i < 27; ++i) {
            ItemStack s = мешок.getStack(i);
            if (s.getCount() <= своё[i]) continue;
            всё.add(net.donila.friend.shim.Stacks.copyWithCount(s, s.getCount() - своё[i]));
        }
        return всё;
    }

    static boolean местоЕсть(Inventory ящик, List<ItemStack> что) {
        for (int i = 0; i < ящик.size(); ++i) {
            ItemStack там = ящик.getStack(i);
            for (ItemStack s : что) {
                if (!(там.isEmpty() ? ящик.isValid(i, s) : ItemStack.areEqual((ItemStack)там, (ItemStack)s) && там.getCount() < там.getMaxCount() && ящик.isValid(i, s))) continue;
                return true;
            }
        }
        return false;
    }

    public static int положить(BoryaEntity who, Inventory ящик) {
        Inventory мешок = who.bag();
        int[] своё = Лишнее.своё(who);
        int положил = 0;
        for (int i = 0; i < 27; ++i) {
            ItemStack часть;
            int легло;
            ItemStack s = мешок.getStack(i);
            int лишнего = s.getCount() - своё[i];
            if (лишнего <= 0 || (легло = лишнего - Лишнее.вЯщик(ящик, часть = Stacks.copyWithCount(s, лишнего)).getCount()) <= 0) continue;
            s.decrement(легло);
            положил += легло;
            if (!s.isEmpty()) continue;
            мешок.setStack(i, ItemStack.EMPTY);
        }
        мешок.markDirty();
        ящик.markDirty();
        return положил;
    }

    static ItemStack вЯщик(Inventory ящик, ItemStack s) {
        int i;
        for (i = 0; i < ящик.size() && !s.isEmpty(); ++i) {
            ItemStack там = ящик.getStack(i);
            if (там.isEmpty() || !ItemStack.areEqual((ItemStack)там, (ItemStack)s) || там.getCount() >= там.getMaxCount() || !ящик.isValid(i, s)) continue;
            int n = Math.min(там.getMaxCount() - там.getCount(), s.getCount());
            там.increment(n);
            s.decrement(n);
        }
        for (i = 0; i < ящик.size() && !s.isEmpty(); ++i) {
            if (!ящик.getStack(i).isEmpty() || !ящик.isValid(i, s)) continue;
            int n = Math.min(s.getCount(), Math.min(s.getMaxCount(), ящик.getMaxCountPerStack()));
            ящик.setStack(i, Stacks.copyWithCount(s, n));
            s.decrement(n);
        }
        return s;
    }

    static boolean цел(ServerWorld мир, BlockPos p) {
        return p != null && мир.canSetBlock(p) && мир.getBlockState(p).getBlock() instanceof ChestBlock;
    }

    static boolean нужнаДелу(BoryaEntity who, ItemEntity e) {
        ItemStack s = e.getStack();
        return s.getItem().isFood() || s.getItem().isIn(ItemTags.LOGS) || ПодЗемлёй.рудное(s) || ItemOwner.of(e) == who;
    }
}

