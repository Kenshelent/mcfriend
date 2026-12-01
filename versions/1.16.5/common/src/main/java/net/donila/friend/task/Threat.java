/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Optional;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class Threat {
    private static final double ТАРАН = 2.0;

    private Threat() {
    }

    public static boolean угроза(Entity кто) {
        Optional куда;
        Angerable нейтральный;
        MobEntity моб;
        if (!(кто instanceof MobEntity) || !(моб = (MobEntity)кто).isAlive()) {
            return false;
        }
        if (Threat.наНас((Entity)Threat.цель(моб))) {
            return true;
        }
        if (моб instanceof Angerable && (нейтральный = (Angerable)моб).hasAngerTime()) {
            ServerWorld мир;
            World world;
            if (нейтральный.isUniversallyAngry(моб.getEntityWorld())) {
                return true;
            }
            UUID на = нейтральный.getAngryAt();
            if (на != null && (world = моб.getEntityWorld()) instanceof ServerWorld && Threat.наНас((мир = (ServerWorld)world).getEntity(на))) {
                return true;
            }
        }
        // 1.16.5: RAM_TARGET (козлы, 1.17+) нет — память тарана всегда пуста.
        return (куда = Optional.<Vec3d>empty()).isPresent() && !моб.getEntityWorld().getOtherEntities((Entity)моб, new Box((Vec3d)куда.get(), (Vec3d)куда.get()).expand(2.0), Threat::наНас).isEmpty();
    }

    public static boolean занят(MobEntity кто) {
        return Threat.цель(кто) != null || Optional.<Vec3d>empty().isPresent();
    }

    public static LivingEntity наКого(MobEntity кто) {
        return Threat.цель(кто);
    }

    private static LivingEntity цель(MobEntity кто) {
        LivingEntity цель = кто.getTarget();
        if (цель != null && цель.isAlive()) {
            return цель;
        }
        return Threat.память(кто.getBrain(), MemoryModuleType.ATTACK_TARGET).filter(LivingEntity::isAlive).orElse(null);
    }

    private static <U> Optional<U> память(Brain<?> мозг, MemoryModuleType<U> какая) {
        return мозг.hasMemoryModule(какая) ? мозг.getOptionalMemory(какая) : Optional.empty();
    }

    private static boolean наНас(Entity кто) {
        return кто instanceof PlayerEntity || кто instanceof BoryaEntity;
    }
}

