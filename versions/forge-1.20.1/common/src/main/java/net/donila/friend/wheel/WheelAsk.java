package net.donila.friend.wheel;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record WheelAsk(long смотрю) implements Network.Payload {
    public static final long НИКУДА = Long.MIN_VALUE;
    public static final ResourceLocation ID = McFriend.id("wheel_ask");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeLong(this.смотрю);
    }

    public static WheelAsk read(FriendlyByteBuf buf) {
        return new WheelAsk(buf.readLong());
    }
}
