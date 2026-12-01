/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.util.math.Vec3d;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Посылка;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class РудуТебе
implements Task {
    static final int RANK = 12;
    static final double БЛИЖЕ = 2.5;
    static final int ДОЛЬШЕ = 300;
    static final long ПРОСЬБА_ЖИВЁТ = 600L;
    private PlayerEntity ты;
    private int с;
    private final Посылка посылка = new Посылка();
    private int trip = -1;
    private boolean кончил;

    @Override
    public String name() {
        return "отдаёт свою руду";
    }

    @Override
    public String doing() {
        return "несёт тебе свою руду";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        Кирка к = who.кирка();
        return к.рудуТебеВ >= 0L && who.getEntityWorld().getTime() - к.рудуТебеВ <= 600L && !who.isSleeping() && !who.вОбмороке() && к.рудуТебе(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ты = who.кирка().рудуТебе(who);
        this.с = who.age;
        this.посылка.сброс();
        this.trip = -1;
        this.кончил = this.ты == null || who.кирка().своя(who).isEmpty();
        who.кирка().рудуТебеВ = -1L;
        if (!this.кончил) {
            McFriend.LOGGER.info("Боря: «Отдай мне руду» — несу тебе свою руду: {}", who.кирка().своя(who));
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean долго;
        if (this.кончил || this.ты == null) {
            return;
        }
        boolean bl = долго = who.age - this.с > 300;
        if ((double)who.distanceTo((Entity)this.ты) <= 2.5 || долго && (double)who.distanceTo((Entity)this.ты) <= 5.0) {
            who.stop();
            Gaze.at((MobEntity)who, new Vec3d(this.ты.getX(), this.ты.getEyeY(), this.ты.getZ()));
            this.кинуть(who);
            this.кончил = true;
            return;
        }
        if (долго) {
            McFriend.LOGGER.info("Боря: «Отдай мне руду» — до тебя не дошёл, руда пока у меня");
            this.кончил = true;
            return;
        }
        if (this.посылка.пора(who, this.ты.getPos(), 2.0)) {
            BlockPos к = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), this.ты.getBlockPos(), 1, 2, 2, 2, who.getBlockPos(), who.getHeight());
            this.посылка.кТебе(who, к != null ? к : this.ты.getBlockPos(), this.ты.getPos(), 2.0);
            this.trip = who.trip();
        }
    }

    private void кинуть(BoryaEntity who) {
        Кирка к = who.кирка();
        int кинул = 0;
        LinkedHashMap<Item, Integer> отдаёт = new LinkedHashMap<Item, Integer>(к.своя(who));
        int себе = ЖелезныеВещи.оставитьСебе(who, отдаёт);
        for (Map.Entry е : отдаёт.entrySet()) {
            ItemStack взял;
            int осталось = (Integer)е.getValue();
            while (осталось > 0 && !(взял = Toss.take(who.bag(), new ItemStack((ItemConvertible)е.getKey()), Math.min(осталось, ((Item)е.getKey()).getMaxCount()))).isEmpty()) {
                осталось -= взял.getCount();
                кинул += взял.getCount();
                к.отдал((Item)е.getKey(), взял.getCount());
                Toss.подНоги((LivingEntity)who, взял, this.ты.getPos());
            }
        }
        if (кинул > 0) {
            Remark.сказать(who, Lines.ШАХТА_ОТДАЛ_РУДУ, null);
        }
        if (себе > 0) {
            Remark.сказать(who, Lines.ШАХТА_ОСТАВИЛ_СЕБЕ, null);
        }
        McFriend.LOGGER.info("Боря: «Отдай мне руду» — кинул тебе {} шт., себе оставил {}", кинул, себе);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.ты == null || !this.ты.isAlive();
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        Gaze.отпустить(who, this.ты != null ? new Vec3d(this.ты.getX(), this.ты.getEyeY(), this.ты.getZ()) : null);
        this.ты = null;
        this.trip = -1;
    }

    public static void нажал(BoryaEntity who, PlayerEntity ты) {
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld мир = (ServerWorld)world;
            who.кирка().рудуТебеВ = мир.getTime();
            who.кирка().рудуТебеКому = ты.getUuid();
        }
    }
}

