/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Роща;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

final class Сажалка {
    static final double РУКА = 4.0;
    static final int ПАУЗА = 12;
    static final int К_ЛУНКЕ = 400;
    private final List<Роща.Лунка> план = new ArrayList<Роща.Лунка>();
    private Роща.Лунка сейчас;
    private int пауза;
    private int начал;
    private int посадил;
    private final Посылка посылка = new Посылка();

    Сажалка() {
    }

    void начать(ServerWorld мир, BoryaEntity who, Роща роща) {
        this.сброс();
        this.план.addAll(роща.план(мир, who, who.getEntityWorld().random));
        McFriend.LOGGER.info("Боря: роща — сажать {} лунок, саженцев с собой {}", this.план.size(), Роща.вМешке(who));
    }

    boolean пусто() {
        return this.план.isEmpty() && this.сейчас == null;
    }

    int посадил() {
        return this.посадил;
    }

    void сброс() {
        this.план.clear();
        this.сейчас = null;
        this.пауза = 0;
        this.посадил = 0;
        this.посылка.сброс();
    }

    void стоп(BoryaEntity who) {
        if (this.посылка.идёт(who)) {
            who.stop();
        }
    }

    boolean тик(ServerWorld мир, BoryaEntity who, Роща роща) {
        Vec3d куда;
        if (this.пауза > 0) {
            --this.пауза;
            return false;
        }
        if (this.сейчас == null) {
            if (this.план.isEmpty()) {
                return true;
            }
            this.сейчас = this.план.remove(0);
            this.начал = who.age;
            this.посылка.сброс();
        }
        BlockPos ц = this.сейчас.где().get(0);
        Vec3d vec3d = куда = this.сейчас.где().size() > 1 ? Vec3d.of((Vec3i)ц).add(1.0, 0.5, 1.0) : Vec3d.ofCenter((Vec3i)ц);
        if (new Vec3d(who.getX(), who.getEyeY(), who.getZ()).distanceTo(куда) > 4.0) {
            if (who.age - this.начал > 400) {
                McFriend.LOGGER.info("Боря: роща — до лунки {} не дошёл, следующая", ц.toShortString());
                this.сейчас = null;
                return false;
            }
            this.посылка.к(who, ц, куда, 1.5);
            return false;
        }
        this.стоп(who);
        if (роща.посадить(мир, who, this.сейчас)) {
            ++this.посадил;
        }
        this.сейчас = null;
        this.пауза = 12;
        return false;
    }
}

