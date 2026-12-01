/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Heads;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Gaze {
    public static final float HEAD_SLACK = 10.0f;
    static final float BODY_STEP = 9.0f;
    public static boolean ТЕЛО_У_НОГ = true;
    static final double ТА_ЖЕ_ТОЧКА = 1.0E-4;

    private Gaze() {
    }

    public static double вбокДо(MobEntity who, Vec3d point) {
        double dz;
        double dx = point.x - who.getX();
        if (dx * dx + (dz = point.z - who.getZ()) * dz < 1.0E-6) {
            return 0.0;
        }
        float надо = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        return Math.abs(MathHelper.wrapDegrees((float)(надо - who.getHeadYaw())));
    }

    public static void глазами(BoryaEntity who, Vec3d point) {
        Vec3d было = who.eyes().точка();
        if (было == null || было.squaredDistanceTo(point) > 1.0E-4) {
            who.eyes().смотреть(point, false);
        }
    }

    public static Vec3d вПределахЗрачков(BoryaEntity who, Vec3d point) {
        Vec3d глаза = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        double dx = point.x - глаза.x;
        double dz = point.z - глаза.z;
        double даль = Math.hypot(dx, dz);
        if (даль < 0.001) {
            return point;
        }
        float надо = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float мимо = MathHelper.wrapDegrees((float)(надо - who.getHeadYaw()));
        float ход = who.eyes().ходЗрачков() * 0.9f;
        if (Math.abs(мимо) <= ход) {
            return point;
        }
        double поворот = Math.toRadians(who.getHeadYaw() + Math.copySign(ход, мимо));
        return new Vec3d(глаза.x - Math.sin(поворот) * даль, point.y, глаза.z + Math.cos(поворот) * даль);
    }

    public static void глазами(BoryaEntity who, Entity кто) {
        if (who.eyes().кто() != кто) {
            who.eyes().смотреть(кто);
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static void отпустить(BoryaEntity who, Object куда) {
        boolean bl;
        if (куда == null) {
            return;
        }
        Vec3d глаза = who.eyes().точка();
        if (куда instanceof Entity) {
            Entity кто = (Entity)куда;
            if (who.eyes().кто() != кто) return;
            bl = true;
        } else {
            if (!(куда instanceof Vec3d)) return;
            Vec3d точка = (Vec3d)куда;
            if (глаза == null) return;
            if (!(глаза.squaredDistanceTo(точка) <= 1.0E-4)) return;
            bl = true;
        }
        boolean наш = bl;
        if (!наш) return;
        who.eyes().отпустить();
    }

    public static void at(MobEntity who, Vec3d point) {
        BoryaEntity боря;
        WalkerEntity ходок;
        if (who.getPose() == EntityPose.SLEEPING) {
            return;
        }
        who.getLookControl().lookAt(point.x, point.y, point.z);
        double dx = point.x - who.getX();
        double dz = point.z - who.getZ();
        if (dx * dx + dz * dz < 1.0E-4) {
            return;
        }
        float want = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float off = MathHelper.wrapDegrees((float)(want - who.bodyYaw));
        float reach = (float)Heads.maxHeadRotation(who) - 10.0f;
        if (Math.abs(off) <= reach) {
            return;
        }
        if (ТЕЛО_У_НОГ && who instanceof WalkerEntity && (ходок = (WalkerEntity)who).ногиВедутТело()) {
            return;
        }
        if (who instanceof BoryaEntity && (боря = (BoryaEntity)who).бежитОтЗлого()) {
            return;
        }
        float turn = MathHelper.clamp((float)(off - Math.copySign(reach, off)), (float)-9.0f, (float)9.0f);
        float yaw = who.bodyYaw + turn;
        who.setBodyYaw(yaw);
        who.yaw = yaw;
    }
}

