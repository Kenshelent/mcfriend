/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.УчитсяКопать;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class ГрустьОКирке
implements Task {
    static final int RANK = 12;
    static final long НЕ_МЕНЬШЕ = 60L;
    static final long НЕ_ДОЛЬШЕ = 120L;
    private long с;
    private boolean кончил;
    private Vec3d рука;

    @Override
    public String name() {
        return "грустит о кирке хозяйки";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld мир;
        if (who.tasks().current() == this) {
            return !this.кончил;
        }
        World world = who.getEntityWorld();
        return world instanceof ServerWorld && who.кирка().грустьДо > (мир = (ServerWorld)world).getTime() && !who.isTouchingWater();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.с = who.getEntityWorld().getTime();
        this.кончил = false;
        who.stop();
        this.рука = УчитсяКопать.гдеРука(who);
        who.eyes().смотреть(this.рука, false);
        McFriend.LOGGER.info("Боря: кирка хозяйки сломалась — стою, грущу");
    }

    @Override
    public void tick(BoryaEntity who) {
        long сейчас = who.getEntityWorld().getTime();
        who.stop();
        who.eyes().смотреть(this.рука, false);
        if (!(сейчас < who.кирка().грустьДо || who.bubble().говорит() && сейчас - this.с < 120L)) {
            this.кончил = true;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    @Override
    public void end(BoryaEntity who) {
        who.кирка().грустьДо = -1L;
        if (this.рука != null) {
            Gaze.отпустить(who, this.рука);
        }
        this.рука = null;
        McFriend.LOGGER.info("Боря: погрустил о кирке хозяйки {} с", ((who.getEntityWorld().getTime() - this.с) / 20L));
    }
}

