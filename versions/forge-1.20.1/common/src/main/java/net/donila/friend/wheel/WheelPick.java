package net.donila.friend.wheel;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record WheelPick(String выбор, long кровать) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("wheel_pick");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.выбор);
        buf.writeLong(this.кровать);
    }

    public static WheelPick read(FriendlyByteBuf buf) {
        return new WheelPick(buf.readUtf(), buf.readLong());
    }
}
