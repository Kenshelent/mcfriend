/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.util.math.Vec3d;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.СамПросится;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

public final class ПроситсяДнём
implements Task {
    static final int RANK = 11;
    static final double ПОДОШЁЛ = 4.0;
    static final double УШЁЛ = 24.0;
    static final double НЕ_ДОГНАТЬ = 40.0;
    static final int НЕ_ДОЙТИ = 200;
    static final int СКАЗАТЬ_ПРОБУЕТ = 40;
    private PlayerEntity ты;
    private int trip = -1;
    private BlockPos куда;
    private int послалВ;
    private double ближе;
    private int ближеВ;
    private int сказатьДо = -1;
    private String делает = "";

    @Override
    public String name() {
        return "просится в шахту";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.делает;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!(who.getEntityWorld() instanceof ServerWorld) || who.isSleeping() || who.вОбмороке() || who.погиб()) {
            return false;
        }
        СамПросится сам = who.шахта().сам();
        return сам.проситсяВШахту() || сам.пораВШахту(who);
    }

    private static PlayerEntity ближний(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, кто -> EntityPredicates.EXCEPT_SPECTATOR.test(кто) && кто.isAlive());
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ты = ПроситсяДнём.ближний(who);
        this.trip = -1;
        this.куда = null;
        this.послалВ = 0;
        this.ближе = Double.MAX_VALUE;
        this.ближеВ = who.age;
        this.сказатьДо = -1;
        this.делает = "идёт к тебе";
        who.шахта().сам().начал();
        McFriend.LOGGER.info("Боря: день, мы наверху, я без дела — иду к тебе проситься в шахту");
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean недойти;
        СамПросится сам = who.шахта().сам();
        if (this.ты == null || !this.ты.isAlive() || this.ты.getEntityWorld() != who.getEntityWorld()) {
            this.ты = ПроситсяДнём.ближний(who);
        }
        if (this.ты == null) {
            сам.неОтветил(who, "тебя нет");
            return;
        }
        double до = who.distanceTo((Entity)this.ты);
        if (сам.ждётОтветаВШахту()) {
            this.делает = "ждёт ответа";
            if (до > 24.0) {
                сам.неОтветил(who, "не ответил и ушёл дальше 24 блоков");
                return;
            }
            if (сам.ждётДолго(who.getEntityWorld().getTime())) {
                сам.промолчал(who);
                return;
            }
            Gaze.at((MobEntity)who, new Vec3d(this.ты.getX(), this.ты.getEyeY(), this.ты.getZ()));
            this.стоять(who);
            return;
        }
        if (до > 40.0) {
            сам.неОтветил(who, "ты ушёл, пока я шёл к тебе");
            return;
        }
        if (до < this.ближе - 1.0) {
            this.ближе = до;
            this.ближеВ = who.age;
        }
        boolean bl = недойти = who.age - this.ближеВ > 200;
        if (до <= 4.0 || недойти || this.сказатьДо >= 0) {
            boolean сказал;
            this.стоять(who);
            Gaze.глазами(who, (Entity)this.ты);
            this.делает = "просится";
            if (this.сказатьДо < 0) {
                this.сказатьДо = who.age + 40;
            }
            if ((сказал = Remark.сказать(who, Lines.ШАХТА_ДНЁМ_ПРОСИТСЯ, this)) || who.age >= this.сказатьДо) {
                сам.попросился();
                сам.оповестить(who, this.ты, "mine");
                McFriend.LOGGER.info("Боря: {} — прошусь в шахту{}, жду ответа колесом", (недойти && до > 4.0 ? "не дойти до тебя, прошусь отсюда" : "подошёл"), (сказал ? "" : " (фразу сказать не вышло)"));
            }
            return;
        }
        this.делает = "идёт к тебе";
        this.идти(who);
    }

    private void идти(BoryaEntity who) {
        boolean идёт;
        BlockPos где = this.ты.getBlockPos();
        boolean bl = идёт = this.trip >= 0 && who.trip() == this.trip;
        if (!идёт || who.age - this.послалВ >= 20 && (this.куда == null || где.getSquaredDistance((Vec3i)this.куда) > 2.25)) {
            this.trip = who.WalkTo(где) ? who.trip() : -1;
            this.куда = где;
            this.послалВ = who.age;
        }
    }

    private void стоять(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        this.куда = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !who.шахта().сам().проситсяВШахту();
    }

    @Override
    public void end(BoryaEntity who) {
        this.стоять(who);
        Gaze.отпустить(who, this.ты);
        if (who.шахта().сам().проситсяВШахту() && who.tasks().вытесняет() != null) {
            who.шахта().сам().проситьСнова();
            McFriend.LOGGER.info("Боря: просился в шахту — перебили ({}), потом попрошусь снова", who.tasks().вытесняет().name());
        }
        this.ты = null;
    }
}

