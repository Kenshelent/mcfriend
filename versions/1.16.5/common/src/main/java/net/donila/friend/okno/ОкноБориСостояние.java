/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - CustomPacketPayload/StreamCodec -> CustomPayload/PacketCodec; RegistryFriendlyByteBuf -> PacketByteBuf.
 * - ItemStack.OPTIONAL_STREAM_CODEC -> PacketByteBuf.writeItemStack/readItemStack (та же форма: пустой флаг + ид + счёт + NBT).
 * - DimensionType.timeOfDay(long) (1.21) -> DimensionType.getSkyAngle(long) (формула сверена по байткоду, идентична).
 * - Level.getDayTime -> World.getTimeOfDay; getRainLevel/getThunderLevel -> getRainGradient/getThunderGradient.
 * - getBlockX/Y/Z (1.21) -> MathHelper.floor(getX/Y/Z); getId -> getEntityId.
 * - getMainHandItem/getOffhandItem -> getMainHandStack/getOffHandStack.
 */
package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Meter;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.MathHelper;

public record ОкноБориСостояние(
    int боря,
    int x,
    int y,
    int z,
    float здоровье,
    float здоровьеИз,
    float сытость,
    float сытостьИз,
    float силы,
    float силыИз,
    String дело,
    ItemStack значок,
    int значокОсобый,
    ItemStack вРуке,
    ItemStack вЛевой,
    float солнце,
    float дождь,
    float гроза,
    float блоки,
    int вещи
) implements CustomPayload {
    public static final CustomPayload.Id<ОкноБориСостояние> TYPE = new CustomPayload.Id<>(McFriend.id("borya_window_state"));
    public static final PacketCodec<PacketByteBuf, ОкноБориСостояние> CODEC = CustomPayload.codecOf(ОкноБориСостояние::записать, ОкноБориСостояние::прочитать);

    public static ОкноБориСостояние из(BoryaEntity б) {
        Meter сыт = б.meters().get("сытость");
        Meter сил = б.meters().get("энергия");
        ДелоСтрокой.Дело дело = ДелоСтрокой.из(б);
        return new ОкноБориСостояние(
            б.getEntityId(),
            MathHelper.floor(б.getX()),
            MathHelper.floor(б.getY()),
            MathHelper.floor(б.getZ()),
            б.getHealth(),
            б.getMaxHealth(),
            сыт == null ? 0.0F : (float)сыт.value(),
            сыт == null ? 0.0F : (float)сыт.max(),
            сил == null ? 0.0F : (float)сил.value(),
            сил == null ? 0.0F : (float)сил.max(),
            дело.строка(),
            дело.значок(),
            дело.особый(),
            б.getMainHandStack().copy(),
            б.getOffHandStack().copy(),
            б.getEntityWorld().getDimension().getSkyAngle(б.getEntityWorld().getTimeOfDay()),
            б.getEntityWorld().getRainGradient(1.0F),
            б.getEntityWorld().getThunderGradient(1.0F),
            б.запасБлоков().доляВОкне(б),
            б.запасДерева().вещиВОкне() | б.запасЖелеза().вОкне()
        );
    }

    private void записать(PacketByteBuf buf) {
        buf.writeVarInt(this.боря);
        buf.writeVarInt(this.x);
        buf.writeVarInt(this.y);
        buf.writeVarInt(this.z);
        buf.writeFloat(this.здоровье);
        buf.writeFloat(this.здоровьеИз);
        buf.writeFloat(this.сытость);
        buf.writeFloat(this.сытостьИз);
        buf.writeFloat(this.силы);
        buf.writeFloat(this.силыИз);
        buf.writeString(this.дело);
        buf.writeItemStack(this.значок);
        buf.writeByte(this.значокОсобый);
        buf.writeItemStack(this.вРуке);
        buf.writeItemStack(this.вЛевой);
        buf.writeFloat(this.солнце);
        buf.writeFloat(this.дождь);
        buf.writeFloat(this.гроза);
        buf.writeFloat(this.блоки);
        buf.writeVarInt(this.вещи);
    }

    private static ОкноБориСостояние прочитать(PacketByteBuf buf) {
        return new ОкноБориСостояние(
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readString(),
            buf.readItemStack(),
            buf.readByte(),
            buf.readItemStack(),
            buf.readItemStack(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readVarInt()
        );
    }

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }
}