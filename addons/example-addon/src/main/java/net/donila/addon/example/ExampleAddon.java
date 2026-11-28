package net.donila.addon.example;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Шаблон аддона к mcfriend.
 *
 * <p>Ни одного импорта из мода: связь только через id реестра {@code mcfriend:borya}. Так аддон
 * собирается без jar-а мода и не ломается, когда мод обновляется.
 *
 * <p>Что показывает: как добавить свои команды рядом с модом, как найти его сущность, как
 * позвать новую. Имена команд — ASCII: Brigadier читает литералы через
 * {@code readUnquotedString}, а он допускает только {@code 0-9 A-Z a-z _ - . + :}.
 */
public final class ExampleAddon implements ModInitializer {

    public static final String MOD_ID = "mcfriend_example_addon";

    private static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    /** Сущность мода. Строкой, а не классом — чтобы не тянуть мод на компиляцию. */
    private static final ResourceLocation BORYA = ResourceLocation.fromNamespaceAndPath("mcfriend", "borya");

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("borya-count")
                    .executes(ExampleAddon::count));
            dispatcher.register(Commands.literal("borya-summon")
                    .requires(source -> source.hasPermission(2))
                    .executes(ExampleAddon::summon));
        });

        LOG.info("mcfriend example addon loaded, borya registered: {}", boryaType() != null);
    }

    private static EntityType<?> boryaType() {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(BORYA).orElse(null);
    }

    /** /borya-count — сколько Борь в мире. */
    private static int count(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        EntityType<?> type = boryaType();
        if (type == null) {
            source.sendFailure(Component.literal("mcfriend не загружен: нет сущности " + BORYA));
            return 0;
        }

        ServerLevel level = source.getLevel();
        int found = 0;
        for (Entity entity : level.getAllEntities()) {
            if (entity.getType() == type) {
                found++;
            }
        }

        int total = found;
        source.sendSuccess(() -> Component.literal("Борь в мире: " + total), false);
        return found;
    }

    /** /borya-summon — позвать одного к себе. */
    private static int summon(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        EntityType<?> type = boryaType();
        if (type == null) {
            source.sendFailure(Component.literal("mcfriend не загружен: нет сущности " + BORYA));
            return 0;
        }

        ServerLevel level = source.getLevel();
        Entity spawned = type.create(level);
        if (spawned == null) {
            source.sendFailure(Component.literal("не удалось создать " + BORYA));
            return 0;
        }

        Vec3 position = source.getPosition();
        spawned.moveTo(position.x, position.y, position.z, source.getRotation().y, 0.0F);
        level.addFreshEntity(spawned);

        source.sendSuccess(() -> Component.literal("Позвал Борю"), true);
        return 1;
    }
}
