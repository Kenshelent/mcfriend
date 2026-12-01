/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import net.donila.friend.entity.Hop;
import net.minecraft.entity.ai.control.JumpControl;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;

final class Steering
extends MoveControl {
    private boolean свойХод;

    Steering(MobEntity mob) {
        super(mob);
    }

    void ходом(float вперёд, float вбок, double скорость) {
        this.forwardMovement = вперёд;
        this.sidewaysMovement = вбок;
        this.speed = скорость;
        this.state = MoveControl.State.STRAFE;
        this.свойХод = true;
    }

    public void moveTo(double x, double y, double z, double speed) {
        super.moveTo(x, y, z, speed);
        if (this.afloat()) {
            this.state = MoveControl.State.MOVE_TO;
        }
    }

    public void tick() {
        boolean вбок;
        Hop own;
        JumpControl jumpControl;
        if (this.state == MoveControl.State.JUMPING && this.afloat()) {
            this.state = MoveControl.State.WAIT;
        }
        Hop hop = (jumpControl = this.entity.getJumpControl()) instanceof Hop ? (own = (Hop)jumpControl) : null;
        boolean ours = hop != null && hop.pressed();
        boolean moving = this.state == MoveControl.State.MOVE_TO;
        boolean bl = вбок = this.state == MoveControl.State.STRAFE;
        if (вбок && this.свойХод) {
            this.entity.setMovementSpeed((float)(this.speed * this.entity.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)));
            this.entity.setForwardSpeed(this.forwardMovement);
            this.entity.setSidewaysSpeed(this.sidewaysMovement);
            this.state = MoveControl.State.WAIT;
        } else {
            super.tick();
        }
        this.свойХод = false;
        if (!вбок) {
            this.entity.setSidewaysSpeed(0.0f);
        }
        if (hop != null && moving && !ours && this.state == MoveControl.State.JUMPING && Hop.needless(this.entity, this.targetY)) {
            hop.release();
            this.state = MoveControl.State.MOVE_TO;
        }
    }

    private boolean afloat() {
        return this.entity.isTouchingWater() || this.entity.isInLava() || this.entity.isClimbing();
    }
}

