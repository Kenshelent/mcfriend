/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Снаряжение;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

final class Уверенность {
    static final double ЗАПАС = 10.0;
    static final double СЧИТАЕТ = 16.0;
    static final double НА_ТЕБЕ = 5.0;
    static final double НА_ТЕБЕ_НЕ_ИЗ_ТАБЛИЦЫ = 2.0;
    static final double НЕ_ИЗ_ТАБЛИЦЫ = 50.0;
    static final double НИКОГДА = 1000.0;
    private static final float ВЕСЬ_ЗАПАС_ОТ = 0.75f;
    private static final double СЛЕДУЮЩИЙ_ПРИ_РАЗМАХЕ = 0.6666666666666666;
    private static final double КРИПЕР_У_ДОМА = 12.0;
    static final double НЕЙТРАЛЬНЫЙ_ОТ = 5.0;
    static final double УВЕРЕННЫЙ_ОТ = 10.0;

    static double вес(MobEntity м, boolean незеритВесь) {
        EntityType т = м.getType();
        if (т == EntityType.BEE || false || т == EntityType.WITHER || т == EntityType.ENDER_DRAGON || т == EntityType.ELDER_GUARDIAN || т == EntityType.PHANTOM) {
            return 1000.0;
        }
        if (м instanceof SlimeEntity) {
            SlimeEntity слизень = (SlimeEntity)м;
            if (!(м instanceof MagmaCubeEntity)) {
                return слизень.getSize() >= 4 ? 8.0 : 2.0;
            }
        }
        if (т == EntityType.SILVERFISH || т == EntityType.ENDERMITE || false) {
            return 2.0;
        }
        if (т == EntityType.SPIDER || т == EntityType.WOLF) {
            return 4.0;
        }
        if (т == EntityType.SKELETON || т == EntityType.STRAY || false || т == EntityType.PILLAGER) {
            return Снаряжение.навыкСкелетов() ? 15.0 : 1000.0;
        }
        if (т == EntityType.DROWNED && м.getMainHandStack().getItem() == Items.TRIDENT) {
            return незеритВесь ? 15.0 : 1000.0;
        }
        if (т == EntityType.CREEPER) {
            return Снаряжение.навыкКрипера() ? 12.0 : 1000.0;
        }
        if (т == EntityType.ZOMBIE || т == EntityType.HUSK || т == EntityType.ZOMBIE_VILLAGER || т == EntityType.DROWNED) {
            ZombieEntity зомби;
            return м instanceof ZombieEntity && (зомби = (ZombieEntity)м).isBaby() ? 8.0 : 6.0;
        }
        if (т == EntityType.CAVE_SPIDER) {
            return 8.0;
        }
        if (т == EntityType.WITCH || т == EntityType.POLAR_BEAR || т == EntityType.GUARDIAN || т == EntityType.ZOMBIFIED_PIGLIN || т == EntityType.VEX) {
            return 16.0;
        }
        if (т == EntityType.VINDICATOR || т == EntityType.ENDERMAN || т == EntityType.EVOKER) {
            return 30.0;
        }
        return 50.0;
    }

    static boolean вплотную(MobEntity м) {
        EntityType т = м.getType();
        return !Enemies.стрелок(м) && т != EntityType.WITCH && т != EntityType.CREEPER && т != EntityType.GUARDIAN && т != EntityType.EVOKER && (т != EntityType.DROWNED || !(м.getMainHandStack().getItem() == Items.TRIDENT));
    }

    static double запас(BoryaEntity who) {
        return Уверенность.запас(who, false, null);
    }

    static double запас(BoryaEntity who, boolean стрелки, MobEntity цель) {
        float доля = who.getHealth() / who.getMaxHealth();
        return (10.0 + Снаряжение.бонус(who, стрелки, (Entity)цель)) * (double)(доля > 0.75f ? 1.0f : доля);
    }

    static boolean стрелкиВСчёте(BoryaEntity who, MobEntity цель) {
        if (цель != null && Enemies.стрелок(цель)) {
            return true;
        }
        Enemies враги = who.враги();
        for (MobEntity м : враги.злые()) {
            if (!м.isAlive() || !((double)м.distanceTo((Entity)who) <= 16.0) || !враги.знает(м) || !Enemies.стрелок(м)) continue;
            return true;
        }
        return false;
    }

    static double сумма(BoryaEntity who, MobEntity цель) {
        double сумма = 0.0;
        double самый = цель == null ? 0.0 : Уверенность.сколько(who, цель);
        Enemies враги = who.враги();
        for (MobEntity м : враги.злые()) {
            if (!м.isAlive() || м == цель || (double)м.distanceTo((Entity)who) > 16.0 || !враги.знает(м)) continue;
            сумма += Уверенность.сколько(who, м);
            самый = Math.max(самый, Уверенность.сколько(who, м));
        }
        сумма = цель == null ? сумма : сумма + Уверенность.сколько(who, цель);
        return Снаряжение.умеетРазмах(who) ? самый + (сумма - самый) * 0.6666666666666666 : сумма;
    }

    private static double сколько(BoryaEntity who, MobEntity м) {
        double вес = Уверенность.вес(м, Снаряжение.незеритВесь(who));
        return Threat.наКого(м) instanceof PlayerEntity && Уверенность.вплотную(м) ? вес / (вес == 50.0 ? 2.0 : 5.0) : вес;
    }

    static boolean осилит(BoryaEntity who, MobEntity цель) {
        return Уверенность.сумма(who, цель) <= Уверенность.запас(who, Уверенность.стрелкиВСчёте(who, цель), цель);
    }

    static Set<String> метки(BoryaEntity who, MobEntity цель) {
        ServerWorld мир;
        World world;
        HashSet<String> метки = new HashSet<String>(Enemies.про(цель));
        Enemies враги = who.враги();
        int ещё = 0;
        boolean разные = false;
        for (MobEntity м : враги.злые()) {
            if (!м.isAlive() || м == цель || !((double)м.distanceTo((Entity)who) <= 16.0) || !враги.знает(м)) continue;
            ++ещё;
            разные |= м.getType() != цель.getType();
        }
        if (ещё > 0) {
            метки.add("много");
        }
        if (разные) {
            метки.add("разные");
        }
        if (цель instanceof DrownedEntity) {
            метки.add(цель.isTouchingWater() ? "в воде" : "на суше");
        }
        if ((world = who.getEntityWorld()) instanceof ServerWorld && (мир = (ServerWorld)world).isNearOccupiedPointOfInterest(who.getBlockPos())) {
            метки.add("в деревне");
        }
        HomeMemory.Дом дом = who.дом().дом();
        if (цель instanceof CreeperEntity && дом != null && Math.hypot(цель.getX() - дом.x(), цель.getZ() - дом.z()) <= 12.0) {
            метки.add("у дома");
        }
        метки.add(Уверенность.тон(Уверенность.сильнее(who, цель)));
        if (who.getMainHandStack().isEmpty()) {
            метки.add("кулаки");
        }
        return метки;
    }

    static double сильнее(BoryaEntity who, MobEntity цель) {
        return Уверенность.запас(who, Уверенность.стрелкиВСчёте(who, цель), цель) - Уверенность.сумма(who, цель);
    }

    static String тон(double сильнее) {
        return сильнее >= 10.0 ? "уверенный" : (сильнее >= 5.0 ? "нейтральный" : "неуверенный");
    }

    static String тонДоДраки(BoryaEntity who, MobEntity цель) {
        boolean дерётся = (Fight.всегда || OpenSkills.бой()) && !who.getScoreboardTags().contains("mcfriend.без_драки");
        return дерётся ? Уверенность.тон(Уверенность.сильнее(who, цель)) : "неуверенный";
    }

    private Уверенность() {
    }
}

