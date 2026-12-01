/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import java.util.ArrayList;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.LookAtPlayerGoalAccess;
import net.donila.friend.talk.HearBorya;
import net.donila.friend.talk.Hears;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Threat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.EntityLookTarget;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MobEntity.class})
public abstract class MobHearsBorya
implements Hears {
    @Shadow
    @Final
    protected GoalSelector goalSelector;
    @Unique
    private BoryaEntity mcfriend$боря;
    @Unique
    private long mcfriend$до;

    @Inject(method={"<init>"}, at={@At(value="TAIL")})
    private void mcfriend$замечатьБорю(EntityType<? extends MobEntity> type, World level, CallbackInfo info) {
        MobEntity сам = (MobEntity)(Object)this;
        if (level == null || level.isClient || !Lines.знаем((Entity)сам)) {
            return;
        }
        ArrayList<PrioritizedGoal> наИгрока = new ArrayList<PrioritizedGoal>();
        for (PrioritizedGoal дело : ((GoalSelectorAccess)this.goalSelector).mcfriend$getGoals()) {
            if (дело.getGoal().getClass() != LookAtEntityGoal.class || ((LookAtPlayerGoalAccess)дело.getGoal()).mcfriend$наКого() != PlayerEntity.class) continue;
            наИгрока.add(дело);
        }
        for (PrioritizedGoal дело : наИгрока) {
            LookAtPlayerGoalAccess числа = (LookAtPlayerGoalAccess)дело.getGoal();
            this.goalSelector.add(дело.getPriority(), (Goal)new LookAtEntityGoal(сам, BoryaEntity.class, числа.mcfriend$докуда(), числа.mcfriend$часто()));
        }
        this.goalSelector.add(1, (Goal)new HearBorya(сам));
    }

    @Override
    public void mcfriend$слушать(BoryaEntity боря, long до) {
        this.mcfriend$боря = боря;
        this.mcfriend$до = до;
        Brain мозг = ((MobEntity)(Object)this).getBrain();
        if (мозг.isMemoryInState(MemoryModuleType.LOOK_TARGET, MemoryModuleState.REGISTERED) && !Threat.занят((MobEntity)(Object)this)) {
            мозг.remember(MemoryModuleType.LOOK_TARGET, new EntityLookTarget((Entity)боря, true));
        }
    }

    @Override
    public BoryaEntity mcfriend$кого() {
        MobEntity сам = (MobEntity)(Object)this;
        BoryaEntity боря = this.mcfriend$боря;
        if (боря == null || !боря.isAlive() || боря.getEntityWorld() != сам.getEntityWorld() || сам.getEntityWorld().getTime() > this.mcfriend$до) {
            this.mcfriend$боря = null;
            return null;
        }
        return боря;
    }
}

