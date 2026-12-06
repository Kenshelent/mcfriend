package net.donila.friend.home;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record HomeZones(List<HomeZones.Зона> зоны) implements CustomPacketPayload {
    public static final Type<HomeZones> TYPE = new Type(McFriend.id("home_zones"));
    public static final StreamCodec<FriendlyByteBuf, HomeZones> CODEC = CustomPacketPayload.codec(HomeZones::write, HomeZones::read);

    public static final int РОЛЬ_ДОМ = 10;
    public static final int РОЛЬ_ВРЕМЯНКА = 11;
    public static final int РОЛЬ_СТАРЫЙ = 12;

    public static HomeZones из(List<HomeGuess.Оценка> оценки) {
        return из(оценки, (HomeMemory.Дом)null);
    }

    public static HomeZones из(List<HomeGuess.Оценка> оценки, HomeMemory память) {
        if (память == null) {
            return new HomeZones(List.of());
        }
        List<HomeZones.Зона> зоны = new ArrayList<>();
        float[] пустоДоли = new float[HomeGuess.Материал.values().length];
        HomeMemory.Дом главный = память.главныйДом();
        if (главный != null && главный.углыX().length >= 3) {
            зоны.add(new HomeZones.Зона(
                главный.углыX(), главный.углыZ(), главный.низ(), главный.верх(),
                1.0F, 0, пустоДоли, 0.0F, 0.0F, РОЛЬ_ДОМ
            ));
        }
        HomeMemory.Дом вр = память.времянка();
        if (вр != null && вр.углыX().length >= 3) {
            зоны.add(new HomeZones.Зона(
                вр.углыX(), вр.углыZ(), вр.низ(), вр.верх(),
                0.5F, 0, пустоДоли, 0.0F, 0.0F, РОЛЬ_ВРЕМЯНКА
            ));
        }
        for (HomeMemory.СтарыйДом ст : память.старые()) {
            float x0 = (float)(ст.x() - 10.0);
            float x1 = (float)(ст.x() + 10.0);
            float z0 = (float)(ст.z() - 10.0);
            float z1 = (float)(ст.z() + 10.0);
            int y = главный != null ? главный.низ() : 62;
            зоны.add(new HomeZones.Зона(
                new float[]{x0, x1, x1, x0}, new float[]{z0, z0, z1, z1}, y, y + 6,
                0.0F, 0, пустоДоли, 0.0F, 0.0F, РОЛЬ_СТАРЫЙ
            ));
        }
        return new HomeZones(зоны);
    }

    public static HomeZones из(List<HomeGuess.Оценка> оценки, HomeMemory.Дом дом) {
        List<HomeZones.Зона> зоны = new ArrayList<>();

        for (HomeGuess.Оценка о : оценки) {
            float[] x = new float[о.зона().x().length];
            float[] z = new float[x.length];

            for (int i = 0; i < x.length; i++) {
                x[i] = (float)о.зона().x()[i];
                z[i] = (float)о.зона().z()[i];
            }

            зоны.add(
                new HomeZones.Зона(
                    x,
                    z,
                    о.зона().низ(),
                    о.зона().верх(),
                    (float)о.вероятность(),
                    о.улики(),
                    (float[])о.признаки().доли().clone(),
                    о.признаки().природные(),
                    о.признаки().обжито(),
                    дом != null && HomeGuess.внутри(о.зона(), дом.x(), дом.z()) ? дом.ступень().ordinal() : -1
                )
            );
        }

        return new HomeZones(зоны);
    }

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.зоны.size());

        for (HomeZones.Зона з : this.зоны) {
            buf.writeVarInt(з.x().length);

            for (int i = 0; i < з.x().length; i++) {
                buf.writeFloat(з.x()[i]);
                buf.writeFloat(з.z()[i]);
            }

            buf.writeVarInt(з.низ());
            buf.writeVarInt(з.верх());
            buf.writeFloat(з.вероятность());
            buf.writeVarInt(з.улики());

            for (float доля : з.доли()) {
                buf.writeFloat(доля);
            }

            buf.writeFloat(з.природные());
            buf.writeFloat(з.обжито());
            buf.writeVarInt(з.боря() + 1);
        }
    }

    private static HomeZones read(FriendlyByteBuf buf) {
        int сколько = buf.readVarInt();
        List<HomeZones.Зона> зоны = new ArrayList<>(сколько);

        for (int k = 0; k < сколько; k++) {
            int n = buf.readVarInt();
            float[] x = new float[n];
            float[] z = new float[n];

            for (int i = 0; i < n; i++) {
                x[i] = buf.readFloat();
                z[i] = buf.readFloat();
            }

            int низ = buf.readVarInt();
            int верх = buf.readVarInt();
            float вероятность = buf.readFloat();
            int улики = buf.readVarInt();
            float[] доли = new float[HomeGuess.Материал.values().length];

            for (int i = 0; i < доли.length; i++) {
                доли[i] = buf.readFloat();
            }

            float природные = buf.readFloat();
            float обжито = buf.readFloat();
            зоны.add(new HomeZones.Зона(x, z, низ, верх, вероятность, улики, доли, природные, обжито, buf.readVarInt() - 1));
        }

        return new HomeZones(зоны);
    }

    public record Зона(float[] x, float[] z, int низ, int верх, float вероятность, int улики, float[] доли, float природные, float обжито, int боря) {
    }
}
