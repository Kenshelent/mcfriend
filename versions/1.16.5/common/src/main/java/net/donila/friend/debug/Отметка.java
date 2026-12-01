package net.donila.friend.debug;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/**
 * Клавиша «отметка»: снимок состояния в лог. Полная детализация (дом/мешок/фразы/злые/ОтметкаМир)
 * из репозитория будет добавлена отдельным проходом; сейчас снимок пишет базовое состояние.
 */
public final class Отметка {
    private static final AtomicInteger НОМЕР = new AtomicInteger();

    private Отметка() {
    }

    public static int следующая() {
        return НОМЕР.incrementAndGet();
    }

    public static void снимок(MinecraftServer сервер, int номер) {
        for (ServerPlayerEntity игрок : сервер.getPlayerManager().getPlayerList()) {
            ServerWorld мир = игрок.getServerWorld();
            строка(номер, String.format(Locale.ROOT, "ты: %.1f %.1f %.1f, здоровье %.1f, день %d, время %d, %s",
                    игрок.getX(), игрок.getY(), игрок.getZ(), игрок.getHealth(),
                    мир.getTimeOfDay() / 24000L, мир.getTimeOfDay() % 24000L,
                    мир.isThundering() ? "гроза" : (мир.isRaining() ? "дождь" : "ясно")));
        }
        int борь = 0;
        for (ServerWorld мир : сервер.getWorlds()) {
            for (net.minecraft.entity.Entity боряЕ : мир.getEntitiesByType(ModEntities.BORYA, кто -> true)) {
                BoryaEntity боря = (BoryaEntity) боряЕ;
                борь++;
                строка(номер, String.format(Locale.ROOT, "Боря: %.1f %.1f %.1f, здоровье %.1f",
                        боря.getX(), боря.getY(), боря.getZ(), боря.getHealth()));
            }
        }
        if (борь == 0) {
            строка(номер, "Боря: рядом с тобой его нет, мир вокруг него не загружен");
        }
    }

    public static void текст(int номер, String текст) {
        String слова = текст.strip().replaceAll("\\s*\\R\\s*", " / ");
        строка(номер, слова.isEmpty() ? "окно закрыто без слов" : "написал: " + слова);
    }

    private static void строка(int номер, String что) {
        McFriend.LOGGER.info("ОТМЕТКА {} | {}", номер, что);
    }
}