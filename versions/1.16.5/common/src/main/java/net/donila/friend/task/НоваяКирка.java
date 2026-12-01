/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.Мастерит;
import net.donila.friend.task.Мастерская;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

final class НоваяКирка
implements Task,
Мастерит {
    static final int RANK = 12;
    static final double ЗЛЫЕ_РЯДОМ = 10.0;
    private long пробовалЗа = Long.MIN_VALUE;
    private ДеревянныеВещи.Заказ какую;
    private BlockPos верстак;
    private Мастерская мастерская;
    private boolean кончил;

    НоваяКирка() {
    }

    @Override
    public String name() {
        return "делает кирку";
    }

    @Override
    public String doing() {
        return (this.какую == null ? "" : this.какую.имя()) + (String)(this.верстак == null ? "" : ", верстак " + this.верстак.toShortString());
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public ItemStack мастерит() {
        return this.мастерская != null ? this.мастерская.мастерит() : (this.какую == null ? ItemStack.EMPTY : new ItemStack((ItemConvertible)this.какую.предмет()));
    }

    static ДеревянныеВещи.Заказ какую(BoryaEntity who) {
        ДеревянныеВещи.Дерево д = ДеревянныеВещи.вМешке(who);
        for (ДеревянныеВещи.Ступень с : new ДеревянныеВещи.Ступень[]{ДеревянныеВещи.Ступень.КАМЕНЬ, ДеревянныеВещи.Ступень.ДЕРЕВО}) {
            ДеревянныеВещи.Заказ з = new ДеревянныеВещи.Заказ(ДеревянныеВещи.Вещь.КИРКА, с);
            if (!ДеревянныеВещи.умеет(з.вещь(), с) || !ДеревянныеВещи.хватит(д, List.of(з), false) || ДеревянныеВещи.камняУНего(who) < з.камня()) continue;
            return з;
        }
        return null;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!(who.getEntityWorld() instanceof ServerWorld) || !ДеревянныеВещи.наборНужен() || who.естьКирка() || who.isSleeping() || who.isTouchingWater() || who.вОбмороке() || who.ordered()) {
            return false;
        }
        long когда = who.кирка().сломаласьВ;
        if (когда < 0L || когда == this.пробовалЗа || who.tasks().current() instanceof Fear || who.враги().рядом(who, 10.0)) {
            return false;
        }
        if (!ДеревянныеВещи.верстакВМешке(who) || (this.какую = НоваяКирка.какую(who)) == null) {
            this.пробовалЗа = когда;
            McFriend.LOGGER.info("Боря: кирка сломалась — новую на месте сделать не из чего (верстак {}, палок {}, досок {}, камня {})", new Object[]{ДеревянныеВещи.верстакВМешке(who), ДеревянныеВещи.вМешке(who).палок(), ДеревянныеВещи.вМешке(who).вДосках(), ДеревянныеВещи.камняУНего(who)});
            return false;
        }
        return true;
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerWorld мир;
        block6: {
            block5: {
                this.кончил = false;
                this.мастерская = null;
                this.верстак = null;
                this.пробовалЗа = who.кирка().сломаласьВ;
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block5;
                мир = (ServerWorld)world;
                if (this.какую != null) break block6;
            }
            this.кончил = true;
            return;
        }
        who.stop();
        BlockPos где = ДеревянныеВещи.гдеПоставить(мир, who, who.getBlockPos());
        if (где == null || !ДеревянныеВещи.поставитьВерстак(who, мир, где)) {
            McFriend.LOGGER.info("Боря: кирка сломалась — верстак поставить негде, новую на месте не делаю");
            this.кончил = true;
            return;
        }
        this.верстак = где;
        this.мастерская = new Мастерская(где, List.of(this.какую));
        this.мастерская.безФразы = true;
        if (ДеревянныеВещи.тыРядом(who) != null) {
            Remark.сказать(who, Lines.КАМЕНЬ_КИРКА_ТУТ, this);
        }
        McFriend.LOGGER.info("Боря: кирка сломалась — ставлю верстак {} и делаю {} на месте", где.toShortString(), this.какую.имя());
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerWorld мир;
        block5: {
            block4: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block4;
                мир = (ServerWorld)world;
                if (!this.кончил && this.мастерская != null) break block5;
            }
            this.кончил = true;
            return;
        }
        if (!this.мастерская.тик(who, мир, this)) {
            return;
        }
        McFriend.LOGGER.info("Боря: кирка — на месте сделал {}{}", this.мастерская.сделал, this.мастерская.почему.isEmpty() ? "" : ", " + this.мастерская.почему);
        this.мастерская = null;
        this.забрать(who, мир);
        this.кончил = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        World world;
        if (this.мастерская != null) {
            this.мастерская.бросить(who);
            this.мастерская = null;
        }
        if ((world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld мир = (ServerWorld)world;
            this.забрать(who, мир);
        }
        this.какую = null;
    }

    private void забрать(BoryaEntity who, ServerWorld мир) {
        if (this.верстак == null || !мир.getBlockState(this.верстак).isOf(Blocks.CRAFTING_TABLE)) {
            this.верстак = null;
            return;
        }
        if (this.верстак.getSquaredDistance(who.getBlockPos()) <= 36.0) {
            Gaze.глазами(who, Vec3d.ofCenter((Vec3i)this.верстак));
            ДеревянныеВещи.забратьВерстак(who, мир, this.верстак);
        } else {
            who.запасДерева().уличныйВерстак(this.верстак);
        }
        this.верстак = null;
    }
}

