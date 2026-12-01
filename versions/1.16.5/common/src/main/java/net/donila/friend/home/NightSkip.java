/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;
import net.minecraft.text.TranslatableText;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Sleep;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public final class NightSkip {
    static final int НАДПИСЬ_КАЖДЫЕ = 20;
    public static final String ИДЁТ = "mcfriend.sleep.borya_going";
    public static final String ЗАСЫПАЕТ = "mcfriend.sleep.borya_falling_asleep";
    public static final String ЗЛИТСЯ = "mcfriend.sleep.borya_angry";
    public static final String НЕ_НАШЁЛ = "mcfriend.sleep.borya_no_bed";
    public static volatile String надпись;
    public static volatile long надписьКогда;

    private NightSkip() {
    }

    public static boolean можно(ServerWorld мир) {
        List<net.minecraft.entity.Entity> бори = мир.getEntitiesByType(net.donila.friend.entity.ModEntities.BORYA, net.minecraft.entity.Entity::isAlive);
        if (бори.isEmpty()) {
            return true;
        }
        boolean спятВсе = true;
        for (net.minecraft.entity.Entity боряЕ : бори) {
            BoryaEntity боря = (BoryaEntity) боряЕ;
            if (Sleep.спитДолго(боря) || боря.вОбмороке()) continue;
            спятВсе = false;
        }
        if (спятВсе) {
            return true;
        }
        if (мир.getTime() % 20L == 0L) {
            boolean ненашёл = false;
            boolean идёт = false;
            boolean злится = false;
            for (net.minecraft.entity.Entity боряЕ : бори) {
                BoryaEntity боря = (BoryaEntity) боряЕ;
                if (Sleep.спитДолго(боря) || боря.isSleeping() || боря.вОбмороке()) continue;
                if (мир.getTime() < боря.обиделсяДо()) {
                    злится = true;
                    continue;
                }
                боря.кровать().проверить(боря);
                if (Sleep.идётСпать(боря)) {
                    идёт = true;
                    continue;
                }
                ненашёл = true;
            }
            String ключ = злится ? ЗЛИТСЯ : (ненашёл ? НЕ_НАШЁЛ : (идёт ? ИДЁТ : ЗАСЫПАЕТ));
            MutableText текст = new TranslatableText((String)ключ);
            for (ServerPlayerEntity игрок : мир.getPlayers()) {
                if (!игрок.isSleeping()) continue;
                игрок.sendMessage((Text)текст, true);
            }
            надпись = ключ;
            надписьКогда = мир.getTime();
        }
        return false;
    }

    static {
        надписьКогда = -1L;
    }
}

