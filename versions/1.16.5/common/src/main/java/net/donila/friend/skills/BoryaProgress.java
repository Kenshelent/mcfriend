/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.WorldSkills;
import net.minecraft.server.world.ServerWorld;

public final class BoryaProgress {
    static final long ШАГ = 6000L;
    private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
    private static final String[] ЗА_ОЧКО = new String[]{"и1", "и2", "и3", "и4", "и5", "бой", "шахта", "добыча"};

    private BoryaProgress() {
    }

    static long нужно(int очков) {
        return 6000L * (long)очков * (long)(очков + 1) / 2L;
    }

    public static void боряЕсть(ServerWorld мир) {
        WorldSkills п = WorldSkills.get();
        if (СТЕНД || п.прожито >= 0L) {
            return;
        }
        п.прожито = 0L;
        п.часыБыли = мир.getTimeOfDay();
        п.изменено();
    }

    static void тик(ServerWorld мир) {
        WorldSkills п = WorldSkills.get();
        if (п.прожито < 0L) {
            return;
        }
        long часы = мир.getTimeOfDay();
        long прошло = часы - п.часыБыли;
        п.часыБыли = часы;
        if (прошло > 0L) {
            п.прожито += прошло;
            п.изменено();
        }
    }

    public static void часыСдвинули(ServerWorld мир) {
        WorldSkills п = WorldSkills.get();
        if (п.прожито >= 0L) {
            п.часыБыли = мир.getTimeOfDay();
            п.изменено();
        }
    }

    public static int заработано() {
        long прожито = WorldSkills.get().прожито;
        int очков = 0;
        while (прожито >= BoryaProgress.нужно(очков + 1)) {
            ++очков;
        }
        return очков;
    }

    public static float доля() {
        long прожито = WorldSkills.get().прожито;
        if (прожито <= 0L) {
            return 0.0f;
        }
        long было = BoryaProgress.нужно(BoryaProgress.заработано());
        return (float)(прожито - было) / (float)(BoryaProgress.нужно(BoryaProgress.заработано() + 1) - было);
    }

    public static int очки() {
        return Math.max(0, BoryaProgress.заработано() - WorldSkills.get().очкиБориВзято);
    }

    public static boolean естьЧтоВзять() {
        for (String id : ЗА_ОЧКО) {
            if (!BoryaProgress.доступен(id)) continue;
            return true;
        }
        return false;
    }

    public static boolean естьНаЧтоПотратить() {
        return BoryaProgress.очки() > 0 && BoryaProgress.естьЧтоВзять();
    }

    public static boolean доступен(String id) {
        if (OpenSkills.открыт("borya", id)) {
            return false;
        }
        if (id.length() == 2 && id.charAt(0) == 'и' && Character.isDigit(id.charAt(1))) {
            int ст = id.charAt(1) - 48;
            return ст == 1 || OpenSkills.открыт("borya", "и" + (ст - 1));
        }
        return true;
    }

    public static synchronized boolean взять(String id) {
        if (BoryaProgress.очки() <= 0 || !BoryaProgress.доступен(id)) {
            return false;
        }
        WorldSkills п = WorldSkills.get();
        ++п.очкиБориВзято;
        OpenSkills.открыть("borya", id);
        п.изменено();
        return true;
    }

    public static synchronized int новоеОчко() {
        WorldSkills п = WorldSkills.get();
        int заработано = BoryaProgress.заработано();
        if (заработано <= п.очкиБориПоказано) {
            return 0;
        }
        п.очкиБориПоказано = заработано;
        п.изменено();
        return заработано;
    }
}

