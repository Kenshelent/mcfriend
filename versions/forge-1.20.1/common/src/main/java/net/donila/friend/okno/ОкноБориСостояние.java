package net.donila.friend.okno;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Meter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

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
) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("borya_window_state");
    public static ОкноБориСостояние из(BoryaEntity б) {
        Meter сыт = б.meters().get("сытость");
        Meter сил = б.meters().get("энергия");
        ДелоСтрокой.Дело дело = ДелоСтрокой.из(б);
        return new ОкноБориСостояние(
            б.getId(),
            б.getBlockX(),
            б.getBlockY(),
            б.getBlockZ(),
            б.getHealth(),
            б.getMaxHealth(),
            сыт == null ? 0.0F : (float)сыт.value(),
            сыт == null ? 0.0F : (float)сыт.max(),
            сил == null ? 0.0F : (float)сил.value(),
            сил == null ? 0.0F : (float)сил.max(),
            дело.строка(),
            дело.значок(),
            дело.особый(),
            б.getMainHandItem().copy(),
            б.getOffhandItem().copy(),
            б.level().dimensionType().timeOfDay(б.level().getDayTime()),
            б.level().getRainLevel(1.0F),
            б.level().getThunderLevel(1.0F),
            б.запасБлоков().доляВОкне(б),
            б.запасДерева().вещиВОкне() | б.запасЖелеза().вОкне()
        );
    }

    public static void записать(FriendlyByteBuf buf, ОкноБориСостояние с) {
        buf.writeVarInt(с.боря);
        buf.writeVarInt(с.x);
        buf.writeVarInt(с.y);
        buf.writeVarInt(с.z);
        buf.writeFloat(с.здоровье);
        buf.writeFloat(с.здоровьеИз);
        buf.writeFloat(с.сытость);
        buf.writeFloat(с.сытостьИз);
        buf.writeFloat(с.силы);
        buf.writeFloat(с.силыИз);
        buf.writeUtf(с.дело);
        buf.writeItem(с.значок);
        buf.writeByte(с.значокОсобый);
        buf.writeItem(с.вРуке);
        buf.writeItem(с.вЛевой);
        buf.writeFloat(с.солнце);
        buf.writeFloat(с.дождь);
        buf.writeFloat(с.гроза);
        buf.writeFloat(с.блоки);
        buf.writeVarInt(с.вещи);
    }

    public static ОкноБориСостояние прочитать(FriendlyByteBuf buf) {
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
            buf.readUtf(),
            buf.readItem(),
            buf.readByte(),
            buf.readItem(),
            buf.readItem(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readVarInt()
        );
    }

    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        записать(buf, this);
    }
}
