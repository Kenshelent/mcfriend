package net.donila.friend.okno;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record ОкноБориОткрыть() implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("borya_window_open");
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
    }

    public static ОкноБориОткрыть read(FriendlyByteBuf buf) {
        return new ОкноБориОткрыть();
    }
}
