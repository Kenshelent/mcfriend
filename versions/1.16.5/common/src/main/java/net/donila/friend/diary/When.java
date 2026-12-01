/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.diary;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class When {
    private When() {
    }

    public static String словами(World мир, BlockPos где) {
        String пора = When.пора(мир.getTimeOfDay());
        String погода = When.погода(мир, где);
        return погода.isEmpty() ? пора : пора + ", " + погода;
    }

    public static String пора(long часы) {
        long т = Math.floorMod(часы, 24000L);
        if (т < 500L || т >= 23000L) {
            return "рассвет";
        }
        if (т < 4000L) {
            return "утро";
        }
        if (т < 5500L) {
            return "почти день";
        }
        if (т < 7500L) {
            return "день";
        }
        if (т < 10500L) {
            return "вторая половина дня";
        }
        if (т < 13000L) {
            return "вечер";
        }
        return т < 22000L ? "ночь" : "перед рассветом";
    }

    static String погода(World мир, BlockPos где) {
        if (!мир.getLevelProperties().isRaining()) {
            return "";
        }
        Biome.Precipitation осадки = ((Biome)мир.getBiome(где)).getPrecipitation();
        if (осадки == Biome.Precipitation.NONE) {
            return "";
        }
        if (осадки == Biome.Precipitation.SNOW) {
            return "снег";
        }
        return мир.getLevelProperties().isThundering() ? "гроза" : "дождь";
    }
}

