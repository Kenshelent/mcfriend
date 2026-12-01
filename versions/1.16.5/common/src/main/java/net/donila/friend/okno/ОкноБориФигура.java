/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - SynchedEntityData.DataValue<?> (1.21) -> DataTracker.Entry<?>; запись/чтение списка с терминатором 255
 *   = DataTracker.entriesToPacket / DataTracker.deserializePacket (байткод сверен, формат тот же).
 * - SynchedEntityDataAccess.mcfriend$все() в 1.16.5 = Map<Integer, DataTracker.Entry<?>> (не массив);
 *   обход по сортированным id сохраняет порядок исходного массива; снимок значения = Entry.copy().
 * - ItemStack.OPTIONAL_STREAM_CODEC -> writeItemStack/readItemStack.
 * - getSwimAmount (1.21) -> getLeaningPitch (1.16.5); isInWater -> isTouchingWater;
 *   getBedOrientation -> getSleepingDirection; Direction.get2DDataValue -> getHorizontal.
 * - attackAnim/swingingArm/useItemRemaining/tickCount -> handSwingProgress/preferredHand/itemUseTimeLeft/age.
 */
package net.donila.friend.okno;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;

public record ОкноБориФигура(
    int боря,
    double x,
    double y,
    double z,
    int тик,
    List<DataTracker.Entry<?>> числа,
    List<ItemStack> вещи,
    float замах,
    boolean правой,
    int боль,
    int смерть,
    float плавает,
    boolean вВоде,
    int тянет,
    int кровать,
    float поворот,
    float наклон,
    float тело,
    float голова
) implements CustomPayload {
    public static final CustomPayload.Id<ОкноБориФигура> TYPE = new CustomPayload.Id<>(McFriend.id("borya_window_figure"));
    public static final PacketCodec<PacketByteBuf, ОкноБориФигура> CODEC = CustomPayload.codecOf(ОкноБориФигура::записать, ОкноБориФигура::прочитать);
    public static final List<EquipmentSlot> МЕСТА = List.of(
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    );
    private static final int КОНЕЦ = 255;

    public static ОкноБориФигура из(BoryaEntity б) {
        List<DataTracker.Entry<?>> числа = числа(б.getDataTracker());

        List<ItemStack> вещи = new ArrayList<>(МЕСТА.size());

        for (EquipmentSlot место : МЕСТА) {
            вещи.add(б.getEquippedStack(место).copy());
        }

        Direction кровать = б.getSleepingDirection();
        return new ОкноБориФигура(
            б.getEntityId(),
            б.getX(),
            б.getY(),
            б.getZ(),
            б.age,
            числа,
            вещи,
            б.handSwingProgress,
            б.preferredHand != Hand.OFF_HAND,
            б.hurtTime,
            б.deathTime,
            б.getLeaningPitch(1.0F),
            б.isTouchingWater(),
            б.getItemUseTimeLeft(),
            кровать == null ? -1 : кровать.getHorizontal(),
            б.yaw,
            б.pitch,
            б.bodyYaw,
            б.headYaw
        );
    }

    /* Снимок всех записей трекера в порядке id (как массив DataItem[] в 1.21). */
    static List<DataTracker.Entry<?>> числа(DataTracker трекер) {
        Map<Integer, DataTracker.Entry<?>> все = ((SynchedEntityDataAccess)трекер).mcfriend$все();
        List<Integer> ids = new ArrayList<>(все.keySet());
        Collections.sort(ids);
        List<DataTracker.Entry<?>> числа = new ArrayList<>(ids.size());
        for (int id : ids) {
            DataTracker.Entry<?> ч = все.get(id);
            if (ч != null) {
                числа.add(ч.copy());
            }
        }
        return числа;
    }

    private void записать(PacketByteBuf buf) {
        buf.writeVarInt(this.боря);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
        buf.writeVarInt(this.тик);

        try {
            // пишет каждую запись (id, сериализатор, значение) и терминатор 255 — как цикл DataValue.write + writeByte(255)
            DataTracker.entriesToPacket(this.числа, buf);
        } catch (IOException e) {
            throw new UncheckedIOException("окно Бори: запись чисел фигуры", e);
        }

        for (ItemStack вещь : this.вещи) {
            buf.writeItemStack(вещь);
        }

        buf.writeFloat(this.замах);
        buf.writeBoolean(this.правой);
        buf.writeVarInt(this.боль);
        buf.writeVarInt(this.смерть);
        buf.writeFloat(this.плавает);
        buf.writeBoolean(this.вВоде);
        buf.writeVarInt(this.тянет);
        buf.writeByte(this.кровать + 1);
        buf.writeFloat(this.поворот);
        buf.writeFloat(this.наклон);
        buf.writeFloat(this.тело);
        buf.writeFloat(this.голова);
    }

    private static ОкноБориФигура прочитать(PacketByteBuf buf) {
        int боря = buf.readVarInt();
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        int тик = buf.readVarInt();
        List<DataTracker.Entry<?>> числа;
        try {
            // читает записи до терминатора 255 — как цикл DataValue.read; пустой список даёт null
            числа = DataTracker.deserializePacket(buf);
        } catch (IOException e) {
            throw new UncheckedIOException("окно Бори: чтение чисел фигуры", e);
        }
        if (числа == null) {
            числа = new ArrayList<>();
        }

        List<ItemStack> вещи = new ArrayList<>(МЕСТА.size());

        for (int i = 0; i < МЕСТА.size(); i++) {
            вещи.add(buf.readItemStack());
        }

        float замах = buf.readFloat();
        boolean правой = buf.readBoolean();
        int боль = buf.readVarInt();
        int смерть = buf.readVarInt();
        float плавает = buf.readFloat();
        boolean вВоде = buf.readBoolean();
        int тянет = buf.readVarInt();
        int кровать = buf.readByte() - 1;
        float поворот = buf.readFloat();
        float наклон = buf.readFloat();
        float тело = buf.readFloat();
        float голова = buf.readFloat();
        return new ОкноБориФигура(боря, x, y, z, тик, числа, вещи, замах, правой, боль, смерть, плавает, вВоде, тянет, кровать, поворот, наклон, тело, голова);
    }

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }
}