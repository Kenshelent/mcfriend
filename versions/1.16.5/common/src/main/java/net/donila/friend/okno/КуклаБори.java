/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - DataValue/DataItem (1.21) -> DataTracker.Entry<?>; assignValues -> writeUpdatedEntries(List<Entry<?>>);
 *   mcfriend$все() = Map<Integer, Entry<?>>; сравнение сериализатора = getData().getType().
 * - xo/yo/zo, yRotO/xRotO, yBodyRotO/yHeadRotO -> prevX/prevY/prevZ, prevYaw/prevPitch, prevBodyYaw/prevHeadYaw;
 *   setPos/setYRot/setXRot -> setPosition и публичные поля yaw/pitch (setYaw/setPitch в 1.16.5 нет).
 * - calculateEntityAnimation(false) (1.21) = LivingEntity.method_29242(this,false) (1.16.5, не маппится);
 *   формула воспроизведена inline по байткоду (lastLimbDistance/limbDistance/limbAngle, sqrt(dx²+dz²)*4, clamp 1, lerp 0.4).
 * - walkAnimation.setSpeed(1.5F): WalkAnimationState в 1.16.5 НЕТ (поля только limbDistance/limbAngle) —
 *   буст скорости анимации не выражается, ветка сохранена как комментарий (единственное неполное место, см. отчёт).
 * - oAttackAnim/attackAnim/swingingArm/useItemRemaining/tickCount ->
 *   lastHandSwingProgress/handSwingProgress/preferredHand/itemUseTimeLeft/age.
 * - getSwimAmount -> getLeaningPitch; isInWater -> isTouchingWater; getBedOrientation -> getSleepingDirection;
 *   Direction.from2DDataValue -> Direction.fromHorizontal; Mth.lerp -> MathHelper.lerp.
 * - level().isClientSide -> getEntityWorld().isClient; eyes() — модовый Eyes (net.donila.friend.face), tick() есть.
 */
package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class КуклаБори extends BoryaEntity {
    private float плавает;
    private float плавалО;
    private boolean вВоде;
    private Direction кровать;
    private boolean приняла;

    public КуклаБори(World мир) {
        super(ModEntities.BORYA, мир);
    }

    public void принять(ОкноБориФигура ф) {
        for (int i = 0; i < ОкноБориФигура.МЕСТА.size() && i < ф.вещи().size(); i++) {
            EquipmentSlot место = ОкноБориФигура.МЕСТА.get(i);
            ItemStack пришла = ф.вещи().get(i);
            if (!ItemStack.areEqual(this.getEquippedStack(место), пришла)) {
                this.equipStack(место, пришла.copy());
            }
        }

        Map<Integer, DataTracker.Entry<?>> мои = ((SynchedEntityDataAccess)this.getDataTracker()).mcfriend$все();
        List<DataTracker.Entry<?>> новые = new ArrayList<>();

        for (DataTracker.Entry<?> ч : ф.числа()) {
            int id = ч.getData().getId();
            DataTracker.Entry<?> моё = id >= 0 ? мои.get(id) : null;
            if (моё != null && моё.getData().getType() == ч.getData().getType() && !равны(моё.get(), ч.get())) {
                новые.add(ч);
            }
        }

        if (!новые.isEmpty()) {
            this.getDataTracker().writeUpdatedEntries(новые);
        }

        if (this.приняла) {
            this.prevX = this.getX();
            this.prevY = this.getY();
            this.prevZ = this.getZ();
        } else {
            this.prevX = ф.x();
            this.prevY = ф.y();
            this.prevZ = ф.z();
        }

        this.setPosition(ф.x(), ф.y(), ф.z());
        this.prevYaw = this.приняла ? this.yaw : ф.поворот();
        this.prevPitch = this.приняла ? this.pitch : ф.наклон();
        this.prevBodyYaw = this.приняла ? this.bodyYaw : ф.тело();
        this.prevHeadYaw = this.приняла ? this.headYaw : ф.голова();
        this.yaw = ф.поворот();
        this.pitch = ф.наклон();
        this.bodyYaw = ф.тело();
        this.headYaw = ф.голова();
        this.обновитьКонечности();
        if (this.приняла && ф.боль() > this.hurtTime) {
            // 1.21: this.walkAnimation.setSpeed(1.5F). В 1.16.5 WalkAnimationState нет:
            // фаза/амплитуда (limbAngle/limbDistance) задаются только движением, буст скорости не выражается.
        }

        this.lastHandSwingProgress = this.приняла ? this.handSwingProgress : ф.замах();
        this.handSwingProgress = ф.замах();
        this.preferredHand = ф.правой() ? Hand.MAIN_HAND : Hand.OFF_HAND;
        this.hurtTime = ф.боль();
        this.deathTime = ф.смерть();
        this.плавалО = this.приняла ? this.плавает : ф.плавает();
        this.плавает = ф.плавает();
        this.вВоде = ф.вВоде();
        this.itemUseTimeLeft = ф.тянет();
        this.кровать = ф.кровать() >= 0 ? Direction.fromHorizontal(ф.кровать()) : null;
        this.age = ф.тик();
        this.приняла = true;
        if (this.getEntityWorld().isClient) {
            this.eyes().tick();
        }
    }

    /* calculateEntityAnimation(false) 1.21 == LivingEntity.method_29242(this, false) 1.16.5 (байткод сверен). */
    private void обновитьКонечности() {
        this.lastLimbDistance = this.limbDistance;
        double dx = this.getX() - this.prevX;
        double dz = this.getZ() - this.prevZ;
        float g = MathHelper.sqrt(dx * dx + dz * dz) * 4.0F;
        if (g > 1.0F) {
            g = 1.0F;
        }
        this.limbDistance += (g - this.limbDistance) * 0.4F;
        this.limbAngle += this.limbDistance;
    }

    private static boolean равны(Object было, Object пришло) {
        return было instanceof ItemStack а && пришло instanceof ItemStack б ? ItemStack.areEqual(а, б) : Objects.equals(было, пришло);
    }

    /* 1.21 getSwimAmount(float); в 1.16.5 рендереры зовут getLeaningPitch. */
    @Override
    public float getLeaningPitch(float tickDelta) {
        return MathHelper.lerp(tickDelta, this.плавалО, this.плавает);
    }

    /* 1.21 isInWater(). */
    @Override
    public boolean isTouchingWater() {
        return this.вВоде;
    }

    /* 1.21 getBedOrientation(). */
    @Override
    public Direction getSleepingDirection() {
        return this.кровать;
    }
}