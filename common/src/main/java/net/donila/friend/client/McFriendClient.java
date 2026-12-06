package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.platform.InputConstants.Type;
import net.donila.friend.platform.Platform;
import net.donila.friend.client.glow.PointerHud;
import net.donila.friend.client.okno.ОкноБориКлиент;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.client.wheel.WheelScreen;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.ChiselMode;
import net.donila.friend.debug.HoldKeys;
import net.donila.friend.debug.PathReport;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.TraceMode;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.face.Peepers;
import net.donila.friend.glow.GlowSettings;
import net.donila.friend.glow.TrackPayload;
import net.donila.friend.home.BoryaBeds;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.PlacedMarks;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.ОкноШахты;
import net.donila.friend.task.ВерстакПоказ;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelShow;


import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;

@ClientOnly
public class McFriendClient {
    private static KeyMapping toggleEyes;
    private static KeyMapping togglePaths;
    private static KeyMapping toggleRoute;
    private static KeyMapping togglePlaced;
    private static KeyMapping openSkills;
    private static KeyMapping openWheel;
    private static KeyMapping openMark;

    public static void init() {
        Platform.get().client().registerEntityRenderer(ModEntities.FRIEND, FriendRenderer::new);
        Platform.get().client().registerEntityRenderer(ModEntities.WALKER, WalkerRenderer::new);
        Platform.get().client().registerEntityRenderer(ModEntities.BORYA, BoryaRenderer::new);
        Platform.get().client().registerMenuScreen(BoryaBag.ТИП, BoryaBagScreen::new);
        Platform.get().client().registerEntityRenderer(Peepers.PEEPER, PeeperRenderer::new);
        if (Platform.get().isDevelopment()) {
            toggleEyes = Platform.get().client().registerKeyBinding(new KeyMapping("key.mcfriend.toggle_eyes", Type.KEYSYM, 295, "category.mcfriend"));
            togglePaths = Platform.get().client().registerKeyBinding(new KeyMapping("key.mcfriend.toggle_paths", Type.KEYSYM, 296, "category.mcfriend"));
            toggleRoute = Platform.get().client().registerKeyBinding(new KeyMapping("key.mcfriend.toggle_route", Type.KEYSYM, 297, "category.mcfriend"));
        }
        togglePlaced = Platform.get().client().registerKeyBinding(new KeyMapping("key.mcfriend.toggle_placed", Type.KEYSYM, 298, "category.mcfriend"));

        openSkills = Platform.get().client().registerKeyBinding(new KeyMapping("key.mcfriend.skills", Type.KEYSYM, 75, "category.mcfriend"));
        SkillsScreen.клавиша = openSkills;
        openWheel = Platform.get().client().registerKeyBinding(new KeyMapping("key.mcfriend.wheel", Type.KEYSYM, 82, "category.mcfriend"));
        WheelScreen.клавиша = openWheel;
        ПроверкаКлиент.register();
        openMark = Platform.get().client().registerKeyBinding(new KeyMapping("key.mcfriend.mark", Type.KEYSYM, 66, "category.mcfriend"));
        ОкноБориКлиент.register();
        Platform.get().network().onClient(ОкноШахты.TYPE, (payload, context) -> context.client().execute(() -> SkillsScreen.шахтуСразу = true));
        Platform.get().network().onClient(WheelShow.TYPE, (payload, context) -> context.client().execute(() -> {
            if (context.client().screen == null) {
                context.client().setScreen(new WheelScreen(payload));
            }
        }));
        Platform.get().network().onClient(PathReport.TYPE, (payload, context) -> PathDebugRenderer.accept(payload));
        Platform.get().network().onClient(RouteReport.TYPE, (payload, context) -> RouteDebugRenderer.accept(payload));
        Platform.get().network().onClient(ChiselMode.TYPE, (payload, context) -> context.client().execute(() -> ChiselRenderer.showing(payload.on())));
        Platform.get().network().onClient(
            TraceMode.TYPE, (payload, context) -> context.client().execute(() -> Tracer.set(context.client(), payload.on()))
        );
        Platform.get().network().onClient(BoxReport.TYPE, (payload, context) -> context.client().execute(() -> BoxRenderer.accept(payload)));
        Platform.get().network().onClient(PlacedMarks.TYPE, (payload, context) -> context.client().execute(() -> PlacedRenderer.accept(payload)));
        Platform.get().network().onClient(BoryaBeds.TYPE, (payload, context) -> context.client().execute(() -> BedPawRenderer.accept(payload)));
        Platform.get().network().onClient(
            ВерстакПоказ.TYPE, (payload, context) -> context.client().execute(() -> ВерстакПризрак.показ(payload.on(), payload.печка()))
        );
        Platform.get().network().onClient(HomeZones.TYPE, (payload, context) -> context.client().execute(() -> PlacedRenderer.accept(payload)));
        GlowSettings.load();
        Platform.get().network().onClient(TrackPayload.TYPE, (payload, context) -> context.client().execute(() -> {
            switch (payload.action()) {
                case TrackPayload.PASSIVE -> PointerHud.toggle();
                case TrackPayload.SEARCH_ON -> PointerHud.onSearchStart();
                case TrackPayload.SEARCH_OFF, TrackPayload.SEARCH_FOUND -> PointerHud.onSearchStop();
                case TrackPayload.POS -> PointerHud.updateRemote(payload.valid(), payload.x(), payload.y(), payload.z());
                default -> {
                }
            }
        }));
        Platform.get().network().onClient(HoldKeys.TYPE, (payload, context) -> {
            Minecraft client = Minecraft.getInstance();
            client.options.keyUp.setDown(payload.forward());
            client.options.keySprint.setDown(payload.sprint());
            client.options.keyJump.setDown(payload.jump());
            if (client.player != null) {
                client.player.setSprinting(payload.sprint());
            }
        });
        Platform.get().client().playDisconnect((handler, client) -> {
            PathDebugRenderer.forget();
            RouteDebugRenderer.forget();
            BoxRenderer.forget();
            PlacedRenderer.forget();
            BedPawRenderer.forget();
            ВерстакПризрак.forget();
            PointerHud.reset();
            client.options.keyUp.setDown(false);
            client.options.keySprint.setDown(false);
            client.options.keyJump.setDown(false);
        });
        Platform.get().client().tickEnd(Bubbles::слушать);
        Platform.get().client().tickEnd(МирЗагруженКлиент::тик);
        Platform.get().client().hud((холст, доля) -> {
            BubbleHud.draw(холст);
            PointerHud.render(холст, доля.getGameTimeDeltaPartialTick(false));
        });
        Platform.get().client().tickEnd(
                client -> {
                    WalkerWatch.tick(client);
                    Tracer.tick(client);
                    boolean можно = SkillsScreen.можноОткрыть(client);

                    while (openSkills.consumeClick()) {
                        if (можно && client.screen == null) {
                            client.setScreen(new SkillsScreen());
                        }
                    }

                    if (client.screen == null && client.player != null) {
                        MineProgress.вИгре();
                    }

                    if (SkillsScreen.шахтуСразу && client.player != null) {
                        if (client.screen == null) {
                            client.setScreen(new SkillsScreen());
                        } else if (client.screen instanceof SkillsScreen главный) {
                            главный.шахтуЕслиМожно();
                        }
                    }

                    while (openMark.consumeClick()) {
                        if (client.screen == null && client.player != null) {
                            MarkScreen.открыть(client);
                        }
                    }

                    boolean колесоМожно = WheelScreen.можноОткрыть(client);

                    while (openWheel.consumeClick()) {
                        if (колесоМожно && client.screen == null && client.player != null) {
                            long смотрю = client.hitResult instanceof BlockHitResult блок
                                    && блок.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                                ? блок.getBlockPos().asLong()
                                : Long.MIN_VALUE;
                            Platform.get().sendToServer(new WheelAsk(смотрю));
                        }
                    }

                    while (togglePlaced != null && togglePlaced.consumeClick()) {
                        boolean вкл = PlacedRenderer.toggleZones();
                        if (client.player != null) {
                            client.player.displayClientMessage(Component.literal(
                                вкл ? "[дом] зоны ВКЛ (зелёный = дом, оранжевый = времянка, красный = старый)" : "[дом] зоны СКРЫТЫ"
                            ), true);
                        }
                    }

                    PlacedRenderer.tick(client);

                    while (toggleRoute != null && toggleRoute.consumeClick()) {
                        int mode = RouteDebugRenderer.cycle();
                        FaceLayer.lasers(mode != 0);
                        if (client.player != null) {
                            client.player.displayClientMessage(Component.literal(switch (mode) {
                                case 1 -> "[маршрут] плитки";
                                case 2 -> "[маршрут] плитки с номерами";
                                default -> "[маршрут] выключено";
                            }), true);
                        }
                    }

                    while (togglePaths != null && togglePaths.consumeClick()) {
                        PathDebugRenderer.toggle();
                        if (client.player != null) {
                            client.player
                                .displayClientMessage(Component.literal(PathDebugRenderer.isEnabled() ? "[маршруты] показ включён" : "[маршруты] показ выключен"), true);
                        }
                    }

                    while (toggleEyes != null && toggleEyes.consumeClick()) {
                        EyesDebugRenderer.toggle();
                        if (client.player != null) {
                            client.player
                                .displayClientMessage(
                                    Component.literal(EyesDebugRenderer.isEnabled() ? "[глаза] показ фильтров включён" : "[глаза] показ фильтров выключен"), true
                                );
                        }
                    }
                }
            );
        Platform.get().client().afterEntities(FrameMeter::frame);
        Platform.get().client().afterEntities(ChiselRenderer::render);
        Platform.get().client().afterEntities(EyesDebugRenderer::render);
        Platform.get().client().afterEntities(PathDebugRenderer::render);
        Platform.get().client().afterEntities(BoxRenderer::render);
        Platform.get().client().afterEntities(RouteDebugRenderer::render);
        Platform.get().client().afterEntities(PlacedRenderer::render);
        Platform.get().client().afterEntities(BedPawRenderer::render);
        Platform.get().client().afterEntities(ВерстакПризрак::render);
    }
}
