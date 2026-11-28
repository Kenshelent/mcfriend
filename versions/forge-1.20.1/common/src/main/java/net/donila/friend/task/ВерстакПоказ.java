package net.donila.friend.task;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record ВерстакПоказ(boolean on, boolean печка) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("table_show");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.on);
        buf.writeBoolean(this.печка);
    }

    public static ВерстакПоказ read(FriendlyByteBuf buf) {
        return new ВерстакПоказ(buf.readBoolean(), buf.readBoolean());
    }
}
