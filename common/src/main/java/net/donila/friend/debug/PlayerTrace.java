package net.donila.friend.debug;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;







import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class PlayerTrace {
    private static final DateTimeFormatter ИМЯ = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final DateTimeFormatter ЧАСЫ = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Map<UUID, BufferedWriter> ПИШЕМ = new HashMap<>();

    private PlayerTrace() {
    }

    public static void register() {
        Platform.get().events().registerCommands(
                (dispatcher, registry, environment) -> dispatcher.register(
                    (LiteralArgumentBuilder)Commands.literal("запись").executes(c -> {
                        ServerPlayer кто = ((CommandSourceStack)c.getSource()).getPlayerOrException();
                        ((CommandSourceStack)c.getSource()).sendSuccess(() -> Component.literal(переключить(кто)), false);
                        return 1;
                    })
                )
            );
        Platform.get().events().serverTickEnd(PlayerTrace::тик);
        Platform.get().events().serverStopping(сервер -> закрытьВсё());
        Platform.get().events().playerJoin((связь, сервер) -> {
            if (!ПИШЕМ.containsKey(связь.getUUID())) {
                начать(связь);
            }
        });
        Platform.get().events().playerDisconnect((связь, сервер) -> {
            BufferedWriter был = ПИШЕМ.remove(связь.getUUID());
            if (был != null) {
                закрыть(был);
            }
        });
        Platform.get().events().blockBroken(
                (мир, игрок, где, что, блок) -> {
                    if (игрок instanceof ServerPlayer кто) {
                        строка(
                            кто,
                            String.format(
                                Locale.ROOT, "ломает %d %d %d %d %s", кто.serverLevel().getGameTime(), где.getX(), где.getY(), где.getZ(), имя(что.getBlock())
                            )
                        );
                    }
                }
            );
        Platform.get().events().useBlock(
                (игрок, мир, рука, удар) -> {
                    if (!мир.isClientSide && игрок instanceof ServerPlayer кто) {
                        BlockPos где = удар.getBlockPos();
                        строка(
                            кто,
                            String.format(
                                Locale.ROOT,
                                "ставит %d %s | нажал %d %d %d %s | там %s",
                                кто.serverLevel().getGameTime(),
                                предмет(игрок.getItemInHand(рука)),
                                где.getX(),
                                где.getY(),
                                где.getZ(),
                                удар.getDirection().getName(),
                                имя(мир.getBlockState(где).getBlock())
                            )
                        );
                    }

                    return InteractionResult.PASS;
                }
            );
        Platform.get().events().useItem((игрок, мир, рука) -> {
            if (!мир.isClientSide && игрок instanceof ServerPlayer кто) {
                строка(кто, String.format(Locale.ROOT, "жмёт %d %s", кто.serverLevel().getGameTime(), предмет(игрок.getItemInHand(рука))));
            }

            return InteractionResultHolder.pass(игрок.getItemInHand(рука));
        });
    }

    private static String переключить(ServerPlayer кто) {
        BufferedWriter был = ПИШЕМ.remove(кто.getUUID());
        if (был != null) {
            закрыть(был);
            return "Запись выключена.";
        } else {
            String файл = начать(кто);
            return файл.startsWith("Не вышло") ? файл : "Запись включена: " + файл + ". Выключить — /запись.";
        }
    }

    private static String начать(ServerPlayer кто) {
        try {
            Path папка = Platform.get().gameDir().resolve("mcfriend").resolve("игрок");
            Files.createDirectories(папка);
            Path файл = папка.resolve(LocalDateTime.now().format(ИМЯ) + ".txt");
            BufferedWriter в = Files.newBufferedWriter(файл, StandardCharsets.UTF_8);
            в.write(
                "# запись игрока "
                    + кто.getName().getString()
                    + ", мир "
                    + кто.serverLevel().dimension().location()
                    + ", начало "
                    + LocalDateTime.now()
                    + "\n"
            );
            ПИШЕМ.put(кто.getUUID(), в);
            McFriend.LOGGER.info("Запись игрока: {}", файл);
            return файл.getFileName().toString();
        } catch (IOException ошибка) {
            return "Не вышло завести файл записи: " + ошибка.getMessage();
        }
    }

    private static void тик(MinecraftServer сервер) {
        if (!ПИШЕМ.isEmpty() && сервер.getTickCount() % 2 == 0) {
            for (ServerPlayer кто : сервер.getPlayerList().getPlayers()) {
                if (ПИШЕМ.containsKey(кто.getUUID())) {
                    строка(
                        кто,
                        String.format(
                            Locale.ROOT,
                            "т %d %.2f %.2f %.2f %.0f %.0f | вода %s голова %s воздух %d земля %s крадётся %s бежит %s плывёт %s | хп %.1f | %s",
                            кто.serverLevel().getGameTime(),
                            кто.getX(),
                            кто.getY(),
                            кто.getZ(),
                            кто.getYRot(),
                            кто.getXRot(),
                            да(кто.isInWater()),
                            да(кто.isEyeInFluid(FluidTags.WATER)),
                            кто.getAirSupply(),
                            да(кто.onGround()),
                            да(кто.isShiftKeyDown()),
                            да(кто.isSprinting()),
                            да(кто.isSwimming()),
                            кто.getHealth(),
                            предмет(кто.getMainHandItem())
                        )
                    );
                }
            }
        }
    }

    private static void строка(ServerPlayer кто, String текст) {
        BufferedWriter в = ПИШЕМ.get(кто.getUUID());
        if (в != null) {
            try {
                в.write(LocalTime.now().format(ЧАСЫ));
                в.write(32);
                в.write(текст);
                в.write(10);
                в.flush();
            } catch (IOException ошибка) {
                ПИШЕМ.remove(кто.getUUID());
                закрыть(в);
            }
        }
    }

    private static void закрытьВсё() {
        for (BufferedWriter в : ПИШЕМ.values()) {
            закрыть(в);
        }

        ПИШЕМ.clear();
    }

    private static void закрыть(BufferedWriter в) {
        try {
            в.close();
        } catch (IOException var2) {
        }
    }

    private static String да(boolean б) {
        return б ? "да" : "нет";
    }

    private static String имя(Block блок) {
        return BuiltInRegistries.BLOCK.getKey(блок).getPath();
    }

    private static String предмет(ItemStack что) {
        return что.isEmpty() ? "пусто" : BuiltInRegistries.ITEM.getKey(что.getItem()).getPath() + "×" + что.getCount();
    }
}
