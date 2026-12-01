package net.donila.friend.debug;

import net.minecraft.server.MinecraftServer;

/**
 * ВРЕМЕННАЯ заглушка подсистемы тестовых сценариев, чтобы клиент компилировался и запускался.
 * Полная подсистема «Проверка» (26 файлов сценариев из репозитория) портируется отдельным проходом
 * и заменит этот файл. Сейчас клавиша проверки ничего не ставит.
 */
public final class Проверка {

    private Проверка() {
    }

    public static boolean мусорный(MinecraftServer сервер) {
        return false;
    }

    public static void клавиша(MinecraftServer сервер, boolean дальше) {
        // заглушка: сценарии будут после полного порта подсистемы Проверка
    }
}