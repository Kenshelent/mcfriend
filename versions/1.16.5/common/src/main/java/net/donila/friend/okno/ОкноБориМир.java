/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - CustomPacketPayload/StreamCodec/RegistryFriendlyByteBuf (1.21) -> модовые CustomPayload/PacketCodec
 *   и PacketByteBuf (транспорт через SPI Network, как в ОкноШахты).
 * - Кусок.блоки = байты ChunkSection.toPacket (1.16.5, без биомов); клиент читает ChunkSection.fromPacket.
 */
package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.network.PacketByteBuf;

public record ОкноБориМир(int боря, List<ОкноБориМир.Кусок> куски, long[] убрать) implements CustomPayload {
    public static final CustomPayload.Id<ОкноБориМир> TYPE = new CustomPayload.Id<>(McFriend.id("borya_window_world"));
    public static final PacketCodec<PacketByteBuf, ОкноБориМир> CODEC = CustomPayload.codecOf(ОкноБориМир::записать, ОкноБориМир::прочитать);

    private void записать(PacketByteBuf buf) {
        buf.writeVarInt(this.боря);
        buf.writeVarInt(this.куски.size());

        for (ОкноБориМир.Кусок к : this.куски) {
            buf.writeLong(к.где);
            buf.writeByteArray(к.блоки);
            buf.writeByteArray(к.небо);
            buf.writeByteArray(к.свет);
        }

        buf.writeVarInt(this.убрать.length);

        for (long где : this.убрать) {
            buf.writeLong(где);
        }
    }

    private static ОкноБориМир прочитать(PacketByteBuf buf) {
        int боря = buf.readVarInt();
        int сколько = buf.readVarInt();
        List<ОкноБориМир.Кусок> куски = new ArrayList<>(сколько);

        for (int i = 0; i < сколько; i++) {
            куски.add(new ОкноБориМир.Кусок(buf.readLong(), buf.readByteArray(), buf.readByteArray(), buf.readByteArray()));
        }

        long[] убрать = new long[buf.readVarInt()];

        for (int i = 0; i < убрать.length; i++) {
            убрать[i] = buf.readLong();
        }

        return new ОкноБориМир(боря, куски, убрать);
    }

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    public record Кусок(long где, byte[] блоки, byte[] небо, byte[] свет) {
    }
}