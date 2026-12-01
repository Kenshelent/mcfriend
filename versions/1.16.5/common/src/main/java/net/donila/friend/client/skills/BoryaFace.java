/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;


@ClientOnly
final class BoryaFace {
    static final int W = 64;
    private static final int K = 5;
    private static final int OX = 12;
    private static final int OY = 9;
    private static final int[][] ОШЕЙНИК = new int[][]{{-2075574, -5231066, -8774633}, {-2419, -668633, -4954838}};
    private static final String[] КОЛОКОЛЬЧИК = new String[]{"..jfj..", ".fhkhf.", "fhkkihf", "fhkiihf", "fhiiihf", "jfhhhfj", "..jjj.."};
    private static final String[] БИРКА = new String[]{".hhh.", "hgigh", "hi.ih", "hiiih", "higih", "hiiih", ".hhh."};

    private BoryaFace() {
    }

    private static int цветКолокольчика(char c) {
        return switch (c) {
            case 'f' -> -2910670;
            case 'h' -> -76231;
            case 'i' -> -5041;
            case 'k' -> -2419;
            default -> -6533354;
        };
    }

    private static int цветБирки(char c) {
        return switch (c) {
            case 'h' -> -10730473;
            case 'i' -> -1652852;
            default -> -3232659;
        };
    }

    private static int окр(double v) {
        return (int)Math.floor(v + 0.5);
    }

    private static void прямо(int[] p, double x0, double y0, double x1, double y1, int цвет) {
        int a = BoryaFace.окр(x0);
        int b = BoryaFace.окр(y0);
        int c = BoryaFace.окр(x1);
        int d = BoryaFace.окр(y1);
        for (int y = Math.max(0, b); y < Math.min(64, d); ++y) {
            for (int x = Math.max(0, a); x < Math.min(64, c); ++x) {
                p[y * 64 + x] = цвет;
            }
        }
    }

    private static void узором(int[] p, String[] узор, boolean колокольчик, double x0, double y0, double s) {
        for (int j = 0; j < узор.length; ++j) {
            for (int i = 0; i < узор[j].length(); ++i) {
                char c = узор[j].charAt(i);
                if (c == '.') continue;
                BoryaFace.прямо(p, x0 + (double)i * s, y0 + (double)j * s, x0 + (double)(i + 1) * s, y0 + (double)(j + 1) * s, колокольчик ? BoryaFace.цветКолокольчика(c) : BoryaFace.цветБирки(c));
            }
        }
    }

    private static double между(double v, double a, double b) {
        return Math.max(a, Math.min(b, v));
    }

    static int[] нарисовать(int[] шкура, int шкураW, int ступень, double[][] зр, double веко, boolean толькоОшейник) {
        int[] p = new int[4096];
        if (!толькоОшейник) {
            BoryaFace.слой(p, шкура, шкураW, 8);
            for (int e = 0; e < 2; ++e) {
                boolean левый = e == 0;
                double ex0 = левый ? -0.05 : 5.2;
                double ex1 = левый ? 2.8 : 8.05;
                double wx0 = левый ? -0.69 : 8.05;
                double wx1 = левый ? -0.05 : 8.69;
                double px0 = левый ? 0.35 : 5.6;
                BoryaFace.прямо(p, BoryaFace.X(ex0), BoryaFace.Y(2.98), BoryaFace.X(ex1), BoryaFace.Y(7.01), -2714);
                BoryaFace.прямо(p, BoryaFace.X(wx0), BoryaFace.Y(3.72), BoryaFace.X(wx1), BoryaFace.Y(6.18), -2714);
                BoryaFace.прямо(p, BoryaFace.X(ex0), BoryaFace.Y(6.2), BoryaFace.X(ex1), BoryaFace.Y(7.01), -71401);
                double зx = левый ? BoryaFace.между(зр[e][0], -1.04, 0.4) : BoryaFace.между(зр[e][0], -0.4, 1.04);
                double зy = BoryaFace.между(зр[e][1], -0.85, 0.75);
                BoryaFace.прямо(p, BoryaFace.X(px0 + зx), BoryaFace.Y(3.85 + зy), BoryaFace.X(px0 + зx + 2.05), BoryaFace.Y(6.05 + зy), -15790321);
                if (!(веко > 0.0)) continue;
                double нв = 2.98 + веко * 4.029999999999999;
                BoryaFace.прямо(p, BoryaFace.X(ex0), BoryaFace.Y(2.98), BoryaFace.X(ex1), BoryaFace.Y(нв), -16119286);
                BoryaFace.прямо(p, BoryaFace.X(wx0), BoryaFace.Y(3.72), BoryaFace.X(wx1), BoryaFace.Y(Math.min(6.18, нв)), -16119286);
            }
            BoryaFace.слой(p, шкура, шкураW, 40);
        }
        if (ступень < 2) {
            return p;
        }
        int[] кр = ОШЕЙНИК[ступень == 5 ? 1 : 0];
        double x0 = 17.0;
        double x1 = 47.0;
        double y0 = 49.0;
        double h = 5.0;
        int т = Math.max(1, BoryaFace.окр(1.25));
        BoryaFace.прямо(p, x0, y0, x1, y0 + h, кр[1]);
        BoryaFace.прямо(p, x0, y0, x1, y0 + (double)т, кр[0]);
        BoryaFace.прямо(p, x0, y0 + h - (double)т, x1, y0 + h, кр[2]);
        if (ступень == 5) {
            for (double xi : new double[]{x0 + 6.0, x0 + 23.0}) {
                BoryaFace.прямо(p, xi, y0 + (double)т, xi + 2.5, y0 + h - (double)т, -544);
            }
        }
        double s = 1.4285714285714286;
        if (ступень >= 3) {
            BoryaFace.узором(p, КОЛОКОЛЬЧИК, true, 32.0 - 3.5 * s, y0 + h - s, s);
        }
        if (ступень == 4) {
            BoryaFace.узором(p, БИРКА, false, 32.0 - 3.5 * s - 8.928571428571429 - 1.0, y0 + h - s, 1.7857142857142858);
        }
        return p;
    }

    static String ключ(int ступень, double[][] зр, double веко) {
        StringBuilder к = new StringBuilder().append(ступень);
        for (int e = 0; e < 2; ++e) {
            boolean левый = e == 0;
            double px0 = левый ? 0.35 : 5.6;
            double зx = левый ? BoryaFace.между(зр[e][0], -1.04, 0.4) : BoryaFace.между(зр[e][0], -0.4, 1.04);
            double зy = BoryaFace.между(зр[e][1], -0.85, 0.75);
            к.append('|').append(BoryaFace.окр(BoryaFace.X(px0 + зx))).append(',').append(BoryaFace.окр(BoryaFace.X(px0 + зx + 2.05))).append(',').append(BoryaFace.окр(BoryaFace.Y(3.85 + зy))).append(',').append(BoryaFace.окр(BoryaFace.Y(6.05 + зy)));
        }
        if (веко > 0.0) {
            double нв = 2.98 + веко * 4.029999999999999;
            к.append("|в").append(BoryaFace.окр(BoryaFace.Y(нв))).append(',').append(BoryaFace.окр(BoryaFace.Y(Math.min(6.18, нв))));
        }
        return к.toString();
    }

    private static double X(double v) {
        return 12.0 + v * 5.0;
    }

    private static double Y(double v) {
        return 9.0 + v * 5.0;
    }

    private static void слой(int[] p, int[] шкура, int шкураW, int du) {
        for (int v = 0; v < 8; ++v) {
            for (int u = 0; u < 8; ++u) {
                int c = шкура[(8 + v) * шкураW + du + u];
                if (c >>> 24 <= 0) continue;
                BoryaFace.прямо(p, 12 + u * 5, 9 + v * 5, 12 + (u + 1) * 5, 9 + (v + 1) * 5, 0xFF000000 | c & 0xFFFFFF);
            }
        }
    }
}

