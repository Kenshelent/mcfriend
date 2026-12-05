package net.donila.friend;

import java.util.Comparator;
import net.donila.friend.debug.BoryaCommand;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.ChiselMode;
import net.donila.friend.debug.ChiselTest;
import net.donila.friend.debug.HoldKeys;
import net.donila.friend.debug.HomePlots;
import net.donila.friend.debug.JumpTest;
import net.donila.friend.debug.Panel;
import net.donila.friend.debug.PathReport;
import net.donila.friend.debug.PlayerTrace;
import net.donila.friend.debug.Replay;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.SkillsCommand;
import net.donila.friend.debug.SkillsPanel;
import net.donila.friend.debug.SpeedTest;
import net.donila.friend.debug.TickMeter;
import net.donila.friend.debug.TraceMode;
import net.donila.friend.debug.VillagerInBed;
import net.donila.friend.debug.WeatherPanel;
import net.donila.friend.debug.ЛогБеты;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.OwnLoading;
import net.donila.friend.entity.ЗлыеВокругБори;
import net.donila.friend.entity.Появление;
import net.donila.friend.face.Peepers;
import net.donila.friend.glow.ActiveSearch;
import net.donila.friend.glow.TrackPayload;
import net.donila.friend.home.BoryaBedSync;
import net.donila.friend.home.BoryaBeds;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.Placed;
import net.donila.friend.home.PlacedAsk;
import net.donila.friend.home.PlacedMarks;
import net.donila.friend.home.Presence;
import net.donila.friend.item.ModItems;
import net.donila.friend.mind.Settings;
import net.donila.friend.mind.Transcript;
import net.donila.friend.okno.ОкноБориСервер;
import net.donila.friend.place.Watch;
import net.donila.friend.place.ЦелитсяВБорю;
import net.donila.friend.platform.Platform;
import net.donila.friend.skills.WorldSkills;
import net.donila.friend.skills.ОкноШахты;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Talk;
import net.donila.friend.talk.TalkCommand;
import net.donila.friend.talk.TalkPanel;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.ВерстакПоказ;
import net.donila.friend.task.ДелаетВещи;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Печка;
import net.donila.friend.task.ПодЗемлёй;
import net.donila.friend.task.Постройки;
import net.donila.friend.task.Уход;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.donila.friend.wood.Chops;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class McFriend {
    public static final String MOD_ID = "mcfriend";
    public static final Logger LOGGER = LoggerFactory.getLogger("mcfriend");

    public static void init() {
        ModEntities.register();
        BoryaBag.register();
        Peepers.register();
        Sounds.register();
        WeatherPanel.register();
        SkillsPanel.register();
        OwnLoading.register();
        PlayerTrace.register();
        ЛогБеты.подключить();
        Chops.register();
        VillagerInBed.register();
        SkillsCommand.register();
        BoryaCommand.register();
        TalkPanel.start();
        Lines.load();
        Platform.get().network().s2c(PathReport.TYPE, PathReport.CODEC);
        Platform.get().network().s2c(RouteReport.TYPE, RouteReport.CODEC);
        Platform.get().network().s2c(HoldKeys.TYPE, HoldKeys.CODEC);
        Platform.get().network().s2c(ChiselMode.TYPE, ChiselMode.CODEC);
        Platform.get().network().s2c(TraceMode.TYPE, TraceMode.CODEC);
        Platform.get().network().s2c(BoxReport.TYPE, BoxReport.CODEC);
        Platform.get().network().s2c(ВерстакПоказ.TYPE, ВерстакПоказ.CODEC);
        Platform.get().network().c2s(PlacedAsk.TYPE, PlacedAsk.CODEC);
        Platform.get().network().s2c(PlacedMarks.TYPE, PlacedMarks.CODEC);
        Platform.get().network().s2c(HomeZones.TYPE, HomeZones.CODEC);
        Platform.get().network().onServer(
            PlacedAsk.TYPE,
            (ask, context) -> context.server()
                .execute(
                    () -> {
                        ServerPlayer игрок = context.player();
                        int радиус = Math.max(8, Math.min(64, ask.radius()));
                        long[] клетки = Placed.of(игрок.serverLevel()).рядом(игрок.blockPosition(), радиус);
                        Platform.get().sendToPlayer(игрок, new PlacedMarks(клетки));
                        BoryaEntity боря = игрок.serverLevel()
                            .getEntitiesOfClass(BoryaEntity.class, игрок.getBoundingBox().inflate(64.0))
                            .stream()
                            .min(Comparator.comparingDouble(игрок::distanceToSqr))
                            .orElse(null);
                        Platform.get().sendToPlayer(
                            игрок,
                            HomeZones.из(HomeGuess.оценить(игрок.serverLevel(), игрок.blockPosition(), радиус, игрок), боря == null ? null : боря.дом().дом())
                        );
                    }
                )
        );
        Platform.get().events().serverTickStart(server -> Placed.сброс());
        Platform.get().network().c2s(WheelAsk.TYPE, WheelAsk.CODEC);
        Platform.get().network().c2s(WheelPick.TYPE, WheelPick.CODEC);
        Platform.get().network().s2c(WheelShow.TYPE, WheelShow.CODEC);
        Platform.get().network().onServer(
            WheelAsk.TYPE, (просьба, context) -> context.server().execute(() -> Wheel.открыть(context.player(), просьба))
        );
        Platform.get().network().onServer(WheelPick.TYPE, (выбор, context) -> context.server().execute(() -> Wheel.выбрал(context.player(), выбор)));
        ОкноБориСервер.register();
        Platform.get().network().s2c(BoryaBeds.TYPE, BoryaBeds.CODEC);
        Platform.get().network().s2c(TrackPayload.TYPE, TrackPayload.CODEC);
        Platform.get().events().serverTickEnd(BoryaBedSync::тик);
        Platform.get().events().serverTickEnd(ActiveSearch::tick);
        Platform.get().events().playerDisconnect((обработчик, сервер) -> {
            BoryaBedSync.забыть(обработчик);
            ActiveSearch.disconnect(обработчик);
        });
        Platform.get().events().useBlock((игрок, мир, рука, куда) -> {
            if (!мир.isClientSide && мир instanceof ServerLevel сервер) {
                BlockPos где = куда.getBlockPos();
                BlockState s = сервер.getBlockState(где);
                if (!(s.getBlock() instanceof BedBlock)) {
                    return InteractionResult.PASS;
                }

                BlockPos голова = s.getValue(BedBlock.PART) == BedPart.HEAD ? где : где.relative((Direction)s.getValue(BedBlock.FACING));

                for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, new AABB(голова).inflate(2.0))) {
                    if (Sleep.уступить(боря, голова, игрок)) {
                        return InteractionResult.SUCCESS;
                    }
                }

                return InteractionResult.PASS;
            } else {
                return InteractionResult.PASS;
            }
        });
        Platform.get().events().useBlock(ДелаетВещи::щелчок);
        Platform.get().events().serverTickEnd(Presence::тик);
        Platform.get().events().worldTickEnd(ЗлыеВокругБори::тик);
        Platform.get().events().serverTickStart(TickMeter::begin);
        TalkCommand.register();
        Fight.register();
        WorldSkills.register();
        Появление.register();
        Уход.register();
        Replay.register();
        HomePlots.register();
        Platform.get().events().serverTickEnd(server -> {
            Talk.tick(server);
            SpeedTest.tickAll();
            JumpTest.tickAll();
            ModItems.Wand.watchTools(server);
            TickMeter.end(server);
        });
        Platform.get().events().attackBlock((player, level, hand, pos, side) -> {
            ChiselTest.began(player, level, pos);
            return InteractionResult.PASS;
        });
        Platform.get().events().blockBroken((level, player, pos, state, entity) -> {
            ChiselTest.broke(player, level, pos, state);
            Печка.сломал(level, player, pos, state);
        });
        ModItems.register();
        Watch.register();
        ЦелитсяВБорю.register();
        ПодЗемлёй.подключить();
        Постройки.подключить();
        ДругойМир.подключить();
        Кирка.подключить();
        Platform.get().network().s2c(ОкноШахты.TYPE, ОкноШахты.CODEC);
        Transcript.init();
        LOGGER.info("Протокол разговоров: {}", Transcript.file());
        Panel.start(Settings.get().panelOpen);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("mcfriend", path);
    }
}
