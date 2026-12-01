/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.client.skills.SkillBranches;
import net.donila.friend.client.skills.SkillHover;
import net.donila.friend.client.skills.SkillSounds;
import net.minecraft.sound.SoundEvents;

@ClientOnly
final class SkillOpening {
    static final long БОРЯ_МС = 270L;
    static final long КРУЖКИ_ПОСЛЕ = 180L;
    static final long МЕЖДУ = 85L;
    static final long ПОЛЁТ = 940L;
    private static final double УПРУГОСТЬ = 1.25;
    private static final double ПЕРИОД = 0.8;
    private static final double ВИГЛ = 1.2;
    private static final double СКОРОСТЬ_ВИГЛА = 0.25;
    private static final double ГРОМКОСТЬ_БОРИ = 0.25;
    private static final double ГРОМКОСТЬ_КРУЖКОВ = 0.1;
    static final long ДЛИНА_МС = 1545L;
    private final List<String> поЧасовой = new ArrayList<String>();
    private long t0 = Long.MIN_VALUE;
    private boolean звукБори;
    private final boolean[] вылетел;

    private static double[] опора(String id) {
        double[] dArray;
        switch (id) {
            case "borya": {
                double[] dArray2 = new double[2];
                dArray2[0] = 0.0;
                dArray = dArray2;
                dArray2[1] = 30.0;
                break;
            }
            case "mine": {
                double[] dArray3 = new double[2];
                dArray3[0] = -5.5;
                dArray = dArray3;
                dArray3[1] = 22.0;
                break;
            }
            case "herd": {
                double[] dArray4 = new double[2];
                dArray4[0] = 5.5;
                dArray = dArray4;
                dArray4[1] = 22.0;
                break;
            }
            case "garden": {
                double[] dArray5 = new double[2];
                dArray5[0] = -2.0;
                dArray = dArray5;
                dArray5[1] = 5.0;
                break;
            }
            case "fight": {
                double[] dArray6 = new double[2];
                dArray6[0] = 2.0;
                dArray = dArray6;
                dArray6[1] = 5.0;
                break;
            }
            default: {
                double[] dArray7 = new double[2];
                dArray7[0] = 0.0;
                dArray = dArray7;
                dArray7[1] = 1.0;
            }
        }
        return dArray;
    }

    SkillOpening(List<SkillBranches.Ветка> ветки) {
        ArrayList<SkillBranches.Ветка> в = new ArrayList<SkillBranches.Ветка>(ветки);
        в.sort(Comparator.comparingInt(x -> Math.floorMod(x.угол(), 360)));
        for (SkillBranches.Ветка x2 : в) {
            this.поЧасовой.add(x2.id());
        }
        this.вылетел = new boolean[в.size()];
    }

    void кадр(long now) {
        if (this.t0 == Long.MIN_VALUE) {
            this.t0 = now;
        }
        if (!this.звукБори) {
            this.звукБори = true;
            SkillSounds.звук(SoundEvents.ENTITY_ITEM_PICKUP, 0.15, 0.8);
        }
        long t = now - this.t0;
        for (int i = 0; i < this.вылетел.length; ++i) {
            if (this.вылетел[i] || t < 180L + (long)i * 85L) continue;
            this.вылетел[i] = true;
            SkillSounds.звук(SoundEvents.ENTITY_ITEM_PICKUP, 0.05, 1.0 + 0.1 * (double)i);
        }
    }

    boolean встали(long now) {
        return this.t0 != Long.MIN_VALUE && now - this.t0 >= 1845L;
    }

    double боря(long now) {
        double p = this.t0 == Long.MIN_VALUE ? 0.0 : Math.max(0.0, Math.min(1.0, (double)(now - this.t0) / 270.0));
        return p < 1.0 ? Math.max(0.0, SkillHover.сПерелётом(p)) : 1.0;
    }

    double[] кружок(String id, long now, double x, double y, double cx, double footY, double KБори, double тело) {
        int i;
        long t = this.t0 == Long.MIN_VALUE ? 0L : now - this.t0;
        double q = (double)(t - 180L - (long)(i = Math.max(0, this.поЧасовой.indexOf(id))) * 85L) / 940.0;
        if (q < 0.0) {
            return new double[]{0.0, 0.0, 1.0};
        }
        double dx = 0.0;
        double dy = 0.0;
        if (q < 1.0) {
            double e = SkillOpening.упруго(q, 1.25, 0.8);
            double[] o = SkillOpening.опора(id);
            dx = (cx + KБори * o[0] * Math.cos(Math.toRadians(тело)) - x) * (1.0 - e);
            dy = (footY - KБори * o[1] - y) * (1.0 - e);
        }
        double сек = (double)now / 1000.0 * 0.25;
        double зерно = 11.0 + 7.3 * (double)i;
        return new double[]{dx + 1.2 * SkillHover.шум(сек, зерно), dy + 1.2 * SkillHover.шум(сек, зерно + 3.7), 0.0};
    }

    static double упруго(double t, double a, double п) {
        if (t <= 0.0) {
            return 0.0;
        }
        if (t >= 1.0) {
            return 1.0;
        }
        a = Math.max(1.0, a);
        double s = п / (Math.PI * 2) * Math.asin(1.0 / a);
        return a * Math.pow(2.0, -10.0 * t) * Math.sin((t - s) * 2.0 * Math.PI / п) + 1.0;
    }
}

