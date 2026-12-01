package net.donila.friend.okno;

import net.donila.friend.platform.Platform;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;

/**
 * Порт 1.21.1 -> 1.16.5 (yarn). Регистрация кодеков окна + открытие меню Бори.
 * Стриминг живого мира (тик/послатьМир) из репозитория требует поле окно.мир и будет добавлен
 * отдельным проходом; сейчас окно получает состояние/фигуру/существ при открытии.
 */
public final class ОкноБориСервер {
    private ОкноБориСервер() {
    }

    public static void register() {
        Platform.get().network().c2s(ОкноБориОткрыть.TYPE, ОкноБориОткрыть.CODEC);
        Platform.get().network().s2c(ОкноБориСостояние.TYPE, ОкноБориСостояние.CODEC);
        Platform.get().network().s2c(ОкноБориФигура.TYPE, ОкноБориФигура.CODEC);
        Platform.get().network().s2c(ОкноБориМир.TYPE, ОкноБориМир.CODEC);
        Platform.get().network().s2c(ОкноБориСущества.TYPE, ОкноБориСущества.CODEC);
        Platform.get().network().onServer(ОкноБориОткрыть.TYPE, (просьба, context) -> context.server().execute(() -> открыть(context.player())));
    }

    public static BoryaEntity чей(ServerPlayerEntity игрок) {
        ServerWorld мир = игрок.getServerWorld();
        BoryaEntity тут = null;
        double best = Double.MAX_VALUE;
        for (Entity е : мир.getEntitiesByType(ModEntities.BORYA, б -> б.isAlive())) {
            BoryaEntity б = (BoryaEntity) е;
            double d = игрок.squaredDistanceTo(б);
            if (d < best) {
                best = d;
                тут = б;
            }
        }
        return тут;
    }

    static void открыть(ServerPlayerEntity игрок) {
        BoryaEntity боря = чей(игрок);
        if (боря == null) {
            игрок.sendMessage(new LiteralText("Бори в этом мире нет"), true);
            return;
        }
        игрок.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, твой, кто) -> new ОкноБори(id, твой, боря), new LiteralText("Боря")));
        Platform.get().sendToPlayer(игрок, ОкноБориСостояние.из(боря));
        Platform.get().sendToPlayer(игрок, ОкноБориФигура.из(боря));
        Platform.get().sendToPlayer(игрок, ОкноБориСущества.из(боря));
    }
}