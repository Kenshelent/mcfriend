/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Ashore;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tell;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class TiredTalk {
    public static final double ЗЕВАЕТ = 5.0;
    static final double РЯДОМ = 16.0;
    static final int УТРОМ_ЧЕРЕЗ = 100;
    static final int УТРОМ_РАЗБРОС = 100;
    private Identifier утроВид;
    private long утроВ;

    public void утром(BoryaEntity who, Identifier вид) {
        long сейчас = who.getEntityWorld().getTime();
        this.утроВид = вид;
        this.утроВ = сейчас + 100L + (long)who.getEntityWorld().random.nextInt(101);
        if (Lines.НЕ_ВЫСПАЛСЯ.equals(вид)) {
            who.said().сказал(Lines.УСТАЛ, сейчас);
        }
    }

    private void утроСказать(BoryaEntity who) {
        Identifier вид = this.утроВид;
        this.утроВид = null;
        Task дело = who.tasks().current();
        if (!(who.isSleeping() || who.вОбмороке() || дело instanceof Boom || дело instanceof Fear || дело instanceof Foe || дело instanceof Fight || дело instanceof Fallen)) {
            Remark.сказать(who, вид, null);
        }
    }

    public void tick(BoryaEntity who) {
        ServerWorld мир2;
        ServerWorld мир;
        ServerWorld мирШ;
        ServerWorld мир0;
        World world;
        if (this.утроВид != null && who.getEntityWorld().getTime() >= this.утроВ) {
            this.утроСказать(who);
        }
        if (who.age % 20 != 0 || who.isSleeping() || who.вОбмороке() || who.meters().value("энергия") >= 5.0 || who.bubble().говорит()) {
            return;
        }
        Task дело = who.tasks().current();
        if (дело instanceof Boom || дело instanceof Fear || дело instanceof Tell || дело instanceof Ashore || дело instanceof Faint || дело instanceof Foe || дело instanceof Fallen) {
            return;
        }
        double сил = who.meters().value("энергия");
        if (who.isTouchingWater() && сил <= 1.0 && this.вместо(who, Lines.В_ВОДЕ_БЕЗ_СИЛ)) {
            return;
        }
        if (дело instanceof Sleep) {
            return;
        }
        if (!who.switched("ходить за мной") && (world = who.getEntityWorld()) instanceof ServerWorld && Sleep.ночь(мир0 = (ServerWorld)world) && Sleep.кудаЛечь(мир0, who) != null) {
            return;
        }
        if (Tiredness.безСил(who) && who.шахта().заперта() && (world = who.getEntityWorld()) instanceof ServerWorld && (мирШ = (ServerWorld)world).getClosestPlayer((Entity)who, 16.0) != null && Sleep.кроватьВШахте(мирШ, who) == null && this.вместо(who, Lines.ШАХТА_БЕЗ_СИЛ)) {
            return;
        }
        if (Tiredness.устал(who) && !who.шахта().заперта() && (world = who.getEntityWorld()) instanceof ServerWorld && (мир = (ServerWorld)world).getClosestPlayer((Entity)who, 16.0) != null && Sleep.кудаЛечь(мир, who) == null && this.вместо(who, who.дом().дом() == null ? Lines.НЕТ_ДОМА : Lines.НЕТ_КРОВАТИ, Sleep.домОченьДалеко(who) ? Set.of("дом далеко") : Set.of("кровати нет"))) {
            return;
        }
        if (Tiredness.устал(who) && who.switched("ходить за мной")) {
            ServerWorld мир3;
            world = who.getEntityWorld();
            if (world instanceof ServerWorld && (мир3 = (ServerWorld)world).getClosestPlayer((Entity)who, 16.0) != null) {
                this.вместо(who, Lines.УСТАЛ_ЗА_ТОБОЙ);
            }
            return;
        }
        if (who.ждётНочиУ() != null && (world = who.getEntityWorld()) instanceof ServerWorld && (мир2 = (ServerWorld)world).getClosestPlayer((Entity)who, 16.0) != null && this.вместо(who, Lines.ЖДУ_НОЧИ)) {
            return;
        }
        Remark.сказать(who, Lines.УСТАЛ, this);
    }

    private boolean вместо(BoryaEntity who, Identifier вид) {
        return this.вместо(who, вид, Set.of());
    }

    private boolean вместо(BoryaEntity who, Identifier вид, Set<String> есть) {
        if (!Remark.сказать(who, вид, this, есть)) {
            return false;
        }
        who.said().сказал(Lines.УСТАЛ, who.getEntityWorld().getTime());
        return true;
    }
}

