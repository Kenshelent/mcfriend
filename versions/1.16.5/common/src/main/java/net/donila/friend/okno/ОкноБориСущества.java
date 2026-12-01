/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - SynchedEntityData.DataValue<?> (1.21) -> DataTracker.Entry<?>; контракт для клиента (СуществаВОкне):
 *   Существо.числа() = List<DataTracker.Entry<?>>, id/handler/value -> getData().getId()/getData().getType()/get().
 * - Запись/чтение списка с терминатором 255 = DataTracker.entriesToPacket / deserializePacket (байткод сверен).
 * - BuiltInRegistries.ENTITY_TYPE.getKey -> Registry.ENTITY_TYPE.getId; ResourceLocation -> Identifier.
 * - EntityType.MARKER / INTERACTION в 1.16.5 НЕ существуют (1.17+/1.19+) — проверки убраны, фильтровать нечего.
 * - ItemStack.OPTIONAL_STREAM_CODEC -> writeItemStack/readItemStack; ByteBufCodecs.GAME_PROFILE -> ручной кодек
 *   (uuid, имя, свойства: имя/значение/подпись) — формат 1.21 GAME_PROFILE, authlib 2.1.28 сверен javap.
 * - AABB.inflate -> Box.expand; Level.getEntities -> World.getOtherEntities; isRemoved -> поле removed.
 * - HangingEntity.getDirection().get3DDataValue -> AbstractDecorationEntity.getHorizontalFacing().getId()
 *   (байткод: getHorizontalFacing возвращает поле facing); ExperienceOrb.getValue -> getExperienceAmount.
 * - distanceToSqr -> squaredDistanceTo; getId -> getEntityId; tickCount -> age; getYRot/getXRot -> поля yaw/pitch.
 */
package net.donila.friend.okno;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.block.Block;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.registry.Registry;

public record ОкноБориСущества(List<ОкноБориСущества.Существо> кто) implements CustomPayload {
    public static final CustomPayload.Id<ОкноБориСущества> TYPE = new CustomPayload.Id<>(McFriend.id("borya_window_beings"));
    public static final PacketCodec<PacketByteBuf, ОкноБориСущества> CODEC = CustomPayload.codecOf(ОкноБориСущества::записать, ОкноБориСущества::прочитать);
    public static final double ВОКРУГ = 30.0;
    public static final int НЕ_БОЛЬШЕ = 48;
    private static final int КОНЕЦ = 255;

    public static ОкноБориСущества из(BoryaEntity боря) {
        Box где = боря.getBoundingBox().expand(30.0);
        List<Entity> рядом = боря.getEntityWorld()
            .getOtherEntities(
                боря,
                где,
                ex -> !ex.removed
                    && !ex.isSpectator()
                    // MARKER/INTERACTION в 1.16.5 нет; остаётся фильтр облаков эффектов
                    && ex.getType() != EntityType.AREA_EFFECT_CLOUD
                    && МирВокругБори.видноБоре(боря, ex.getX(), ex.getY() + 0.1, ex.getZ())
            );
        рядом.sort(Comparator.<Entity>comparingInt(ex -> ex instanceof LivingEntity ? 0 : 1).thenComparingDouble(боря::squaredDistanceTo));
        List<ОкноБориСущества.Существо> кто = new ArrayList<>();

        for (Entity e : рядом.subList(0, Math.min(48, рядом.size()))) {
            кто.add(снять(e));
        }

        return new ОкноБориСущества(кто);
    }

    static ОкноБориСущества.Существо снять(Entity e) {
        if (e instanceof LivingEntity живое) {
            return снятьЖивое(живое);
        } else {
            List<DataTracker.Entry<?>> числа = ОкноБориФигура.числа(e.getDataTracker());

            List<ItemStack> пусто = new ArrayList<>(ОкноБориФигура.МЕСТА.size());

            for (int i = 0; i < ОкноБориФигура.МЕСТА.size(); i++) {
                пусто.add(ItemStack.EMPTY);
            }

            return new ОкноБориСущества.Существо(
                e.getEntityId(),
                Registry.ENTITY_TYPE.getId(e.getType()),
                e.getX(),
                e.getY(),
                e.getZ(),
                e.yaw,
                e.pitch,
                e.yaw,
                e.yaw,
                e.age,
                числа,
                пусто,
                0.0F,
                true,
                0,
                0,
                null,
                особое(e)
            );
        }
    }

    static int особое(Entity e) {
        if (e instanceof FallingBlockEntity падает) {
            return Block.getRawIdFromState(падает.getBlockState());
        } else if (e instanceof AbstractDecorationEntity висит) {
            return висит.getHorizontalFacing().getId();
        } else {
            return e instanceof ExperienceOrbEntity шарик ? шарик.getExperienceAmount() : 0;
        }
    }

    static ОкноБориСущества.Существо снятьЖивое(LivingEntity e) {
        List<DataTracker.Entry<?>> числа = ОкноБориФигура.числа(e.getDataTracker());

        List<ItemStack> вещи = new ArrayList<>(ОкноБориФигура.МЕСТА.size());

        for (EquipmentSlot место : ОкноБориФигура.МЕСТА) {
            вещи.add(e.getEquippedStack(место).copy());
        }

        return new ОкноБориСущества.Существо(
            e.getEntityId(),
            Registry.ENTITY_TYPE.getId(e.getType()),
            e.getX(),
            e.getY(),
            e.getZ(),
            e.yaw,
            e.pitch,
            e.bodyYaw,
            e.headYaw,
            e.age,
            числа,
            вещи,
            e.handSwingProgress,
            e.preferredHand != Hand.OFF_HAND,
            e.hurtTime,
            e.deathTime,
            e instanceof PlayerEntity игрок ? игрок.getGameProfile() : null,
            0
        );
    }

    private void записать(PacketByteBuf buf) {
        buf.writeVarInt(this.кто.size());

        for (ОкноБориСущества.Существо к : this.кто) {
            buf.writeVarInt(к.номер);
            buf.writeIdentifier(к.вид);
            buf.writeDouble(к.x);
            buf.writeDouble(к.y);
            buf.writeDouble(к.z);
            buf.writeFloat(к.поворот);
            buf.writeFloat(к.наклон);
            buf.writeFloat(к.тело);
            buf.writeFloat(к.голова);
            buf.writeVarInt(к.тик);

            try {
                // записи + терминатор 255, как цикл DataValue.write + writeByte(255)
                DataTracker.entriesToPacket(к.числа, buf);
            } catch (IOException e) {
                throw new UncheckedIOException("окно Бори: запись чисел существа", e);
            }

            for (ItemStack вещь : к.вещи) {
                buf.writeItemStack(вещь);
            }

            buf.writeFloat(к.замах);
            buf.writeBoolean(к.правой);
            buf.writeVarInt(к.боль);
            buf.writeVarInt(к.смерть);
            buf.writeBoolean(к.профиль != null);
            if (к.профиль != null) {
                профильЗаписать(buf, к.профиль);
            }

            buf.writeVarInt(к.особое);
        }
    }

    private static ОкноБориСущества прочитать(PacketByteBuf buf) {
        int сколько = buf.readVarInt();
        List<ОкноБориСущества.Существо> кто = new ArrayList<>(сколько);

        for (int n = 0; n < сколько; n++) {
            int номер = buf.readVarInt();
            Identifier вид = buf.readIdentifier();
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float поворот = buf.readFloat();
            float наклон = buf.readFloat();
            float тело = buf.readFloat();
            float голова = buf.readFloat();
            int тик = buf.readVarInt();
            List<DataTracker.Entry<?>> числа;
            try {
                числа = DataTracker.deserializePacket(buf);
            } catch (IOException e) {
                throw new UncheckedIOException("окно Бори: чтение чисел существа", e);
            }
            if (числа == null) {
                числа = new ArrayList<>();
            }

            List<ItemStack> вещи = new ArrayList<>(ОкноБориФигура.МЕСТА.size());

            for (int i = 0; i < ОкноБориФигура.МЕСТА.size(); i++) {
                вещи.add(buf.readItemStack());
            }

            float замах = buf.readFloat();
            boolean правой = buf.readBoolean();
            int боль = buf.readVarInt();
            int смерть = buf.readVarInt();
            GameProfile профиль = buf.readBoolean() ? профильПрочитать(buf) : null;
            int особое = buf.readVarInt();
            кто.add(
                new ОкноБориСущества.Существо(
                    номер, вид, x, y, z, поворот, наклон, тело, голова, тик, числа, вещи, замах, правой, боль, смерть, профиль, особое
                )
            );
        }

        return new ОкноБориСущества(кто);
    }

    /* Кодек GameProfile формата 1.21 ByteBufCodecs.GAME_PROFILE: uuid, имя, свойства (имя/значение/подпись). */
    private static void профильЗаписать(PacketByteBuf buf, GameProfile профиль) {
        buf.writeUuid(профиль.getId());
        buf.writeString(профиль.getName());
        Collection<Property> свойства = профиль.getProperties().values();
        buf.writeVarInt(свойства.size());
        for (Property с : свойства) {
            buf.writeString(с.getName());
            buf.writeString(с.getValue());
            buf.writeBoolean(с.hasSignature());
            if (с.hasSignature()) {
                buf.writeString(с.getSignature());
            }
        }
    }

    private static GameProfile профильПрочитать(PacketByteBuf buf) {
        GameProfile профиль = new GameProfile(buf.readUuid(), buf.readString());
        int сколько = buf.readVarInt();
        for (int i = 0; i < сколько; i++) {
            String имя = buf.readString();
            String значение = buf.readString();
            String подпись = buf.readBoolean() ? buf.readString() : null;
            профиль.getProperties().put(имя, new Property(имя, значение, подпись));
        }
        return профиль;
    }

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    public record Существо(
        int номер,
        Identifier вид,
        double x,
        double y,
        double z,
        float поворот,
        float наклон,
        float тело,
        float голова,
        int тик,
        List<DataTracker.Entry<?>> числа,
        List<ItemStack> вещи,
        float замах,
        boolean правой,
        int боль,
        int смерть,
        GameProfile профиль,
        int особое
    ) {
    }
}