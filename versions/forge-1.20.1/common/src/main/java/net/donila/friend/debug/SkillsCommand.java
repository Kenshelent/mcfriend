package net.donila.friend.debug;

import net.donila.friend.platform.Platform;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class SkillsCommand {
    private SkillsCommand() {
    }

    public static void register() {
        Platform.get().events().registerCommands(
                (dispatcher, registry, environment) -> dispatcher.register(
                    (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("навыки")
                                    .requires(кто -> кто.hasPermission(2)))
                                .then(
                                    ((LiteralArgumentBuilder)Commands.literal("уровень").executes(c -> уровни((CommandSourceStack)c.getSource(), 1)))
                                        .then(
                                            Commands.argument("сколько", IntegerArgumentType.integer(1, 100))
                                                .executes(c -> уровни((CommandSourceStack)c.getSource(), IntegerArgumentType.getInteger(c, "сколько")))
                                        )
                                ))
                            .then(Commands.literal("сброс").executes(c -> {
                                FightProgress.сброс();
                                return сказать((CommandSourceStack)c.getSource());
                            })))
                        .then(
                            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("шахта")
                                        .then(
                                            ((LiteralArgumentBuilder)Commands.literal("уровень")
                                                    .executes(c -> уровниШахты((CommandSourceStack)c.getSource(), 1)))
                                                .then(
                                                    Commands.argument("сколько", IntegerArgumentType.integer(1, 100))
                                                        .executes(
                                                            c -> уровниШахты((CommandSourceStack)c.getSource(), IntegerArgumentType.getInteger(c, "сколько"))
                                                        )
                                                )
                                        ))
                                    .then(
                                        Commands.literal("опыт")
                                            .then(Commands.argument("сколько", IntegerArgumentType.integer(1, 100000)).executes(c -> {
                                                MineProgress.добавитьОпыт(IntegerArgumentType.getInteger(c, "сколько"));
                                                return сказатьШахта((CommandSourceStack)c.getSource());
                                            }))
                                    ))
                                .then(Commands.literal("сброс").executes(c -> {
                                    MineProgress.сброс();
                                    return сказатьШахта((CommandSourceStack)c.getSource());
                                }))
                        )
                )
            );
    }

    private static int уровни(CommandSourceStack откуда, int сколько) {
        for (int i = 0; i < сколько; i++) {
            FightProgress.плюсУровень();
        }

        return сказать(откуда);
    }

    private static int сказать(CommandSourceStack откуда) {
        откуда.sendSuccess(() -> Component.literal("Бой: уровень " + FightProgress.уровень() + ", очков " + FightProgress.очки()), false);
        return 1;
    }

    private static int уровниШахты(CommandSourceStack откуда, int сколько) {
        for (int i = 0; i < сколько; i++) {
            MineProgress.плюсУровень();
        }

        return сказатьШахта(откуда);
    }

    private static int сказатьШахта(CommandSourceStack откуда) {
        откуда.sendSuccess(
            () -> Component.literal(
                "Шахта: уровень "
                    + MineProgress.уровень()
                    + ", очков "
                    + MineProgress.очки()
                    + ", опыт "
                    + MineProgress.опыт()
                    + " из "
                    + MineProgress.нужноОпыта()
            ),
            false
        );
        return 1;
    }
}
