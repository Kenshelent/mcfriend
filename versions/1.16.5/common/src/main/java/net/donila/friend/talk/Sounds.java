/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;
import net.donila.friend.platform.Platform;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.task.Постройки;
import net.minecraft.entity.Entity;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class Sounds {
    private static final Map<String, List<SoundEvent>> ГОЛОСА = new LinkedHashMap<String, List<SoundEvent>>();
    private static final Map<String, Integer> ПРОШЛЫЙ = new LinkedHashMap<String, Integer>();
    private static final Map<String, String> ПОКА = Map.of("злой", "ворчит");
    public static final String УРОН = "урон";
    public static final String МУРЧИТ = "мурчит";

    private Sounds() {
    }

    public static void register() {
        Sounds.завести("спокойно", "calm", 6);
        Sounds.завести("радость", "joy", 0);
        Sounds.завести("испуг", "fear", 0);
        Sounds.завести("вопрос", "ask", 0);
        Sounds.завести("ворчит", "mad", 5);
        Sounds.завести("злой", "angry", 0);
    }

    private static String какое(String настроение) {
        if (Sounds.есть(настроение)) {
            return настроение;
        }
        String замена = ПОКА.get(настроение);
        return замена != null && Sounds.есть(замена) ? замена : "спокойно";
    }

    private static boolean есть(String настроение) {
        return ГОЛОСА.containsKey(настроение) && !ГОЛОСА.get(настроение).isEmpty();
    }

    public static void ай(Entity who) {
        who.getEntityWorld().playSoundFromEntity(null, who, SoundEvents.ENTITY_CAT_HURT, SoundCategory.NEUTRAL, Постройки.тише(who), 1.0f);
    }

    public static void голосом(Entity who, String настроение) {
        if (УРОН.equals(настроение)) {
            Sounds.ай(who);
            return;
        }
        List<SoundEvent> голоса = ГОЛОСА.get(Sounds.какое(настроение));
        if (голоса == null || голоса.isEmpty()) {
            return;
        }
        who.getEntityWorld().playSoundFromEntity(null, who, голоса.get(who.getEntityWorld().random.nextInt(голоса.size())), SoundCategory.NEUTRAL, Постройки.тише(who), 1.0f);
    }

    public static boolean знаю(String настроение) {
        return УРОН.equals(настроение) || ГОЛОСА.containsKey(настроение);
    }

    private static void завести(String настроение, String файл, int сколько) {
        ArrayList<SoundEvent> голоса = new ArrayList<SoundEvent>();
        for (int номер = 1; номер <= сколько; ++номер) {
            Identifier имя = McFriend.id(файл + номер);
            голоса.add((SoundEvent)Platform.get().registry().register((Registry)Registry.SOUND_EVENT, (Identifier)имя, new SoundEvent((Identifier)имя)));
        }
        ГОЛОСА.put(настроение, голоса);
    }

    public static void мяу(Entity who, String настроение) {
        float громкость = Постройки.тише(who);
        if (УРОН.equals(настроение)) {
            who.getEntityWorld().playSoundFromEntity(null, who, SoundEvents.ENTITY_CAT_HURT, SoundCategory.NEUTRAL, громкость, 1.0f);
            return;
        }
        if (МУРЧИТ.equals(настроение)) {
            who.getEntityWorld().playSoundFromEntity(null, who, SoundEvents.ENTITY_CAT_PURR, SoundCategory.NEUTRAL, громкость, 1.0f);
            return;
        }
        String какое = Sounds.какое(настроение);
        List<SoundEvent> голоса = ГОЛОСА.get(какое);
        if (голоса == null || голоса.isEmpty()) {
            return;
        }
        who.getEntityWorld().playSoundFromEntity(null, who, Sounds.выбрать(какое, голоса), SoundCategory.NEUTRAL, громкость, 1.0f);
    }

    private static SoundEvent выбрать(String настроение, List<SoundEvent> голоса) {
        if (голоса.size() == 1) {
            return голоса.get(0);
        }
        Integer прошлый = ПРОШЛЫЙ.get(настроение);
        int взят = (int)(Math.random() * (double)(голоса.size() - (прошлый == null ? 0 : 1)));
        if (прошлый != null && взят >= прошлый) {
            ++взят;
        }
        ПРОШЛЫЙ.put(настроение, взят);
        return голоса.get(взят);
    }
}

