package net.donila.friend.glow;

import net.donila.friend.McFriend;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record TrackPayload(int action) implements CustomPacketPayload {
    public static final int PASSIVE = 0;
    public static final int SEARCH_ON = 1;
    public static final int SEARCH_OFF = 2;
    public static final int SEARCH_FOUND = 3;

    public static final Type<TrackPayload> TYPE = new Type<>(McFriend.id("track"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TrackPayload> CODEC = StreamCodec.of(
        (buf, payload) -> buf.writeByte(payload.action),
        buf -> new TrackPayload(buf.readUnsignedByte())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
