package net.donila.friend.task;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.home.HomeMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public final class ВестиДомой implements Task {
    public static final int RANK = 14;
    private static final double ДОШЛИ_ДАЛЬ = 8.0;
    private static final double ДОШЛИ_Y = 8.0;
    private static final double ЖДАТЬ_НАВЕРХУ = 10.5;
    private static final double ЖДАТЬ_ПОД_ЗЕМЛЁЙ = 7.5;
    private static final double ДОГНАЛ_НАВЕРХУ = 6.5;
    private static final double ДОГНАЛ_ПОД_ЗЕМЛЁЙ = 5.0;
    private static final double ПОТЕРЯЛ_ДАЛЬ = 48.0;
    private static final int ПОТЕРЯЛ_ТИКОВ = 200;
    private static final int ЗАСТРЯЛ_ТИКОВ = 80;
    private static final int ЗВАТЬ_РАЗ_В = 180;

    private static final String[] СТАРТ_НАВЕРХУ = new String[]{
        "Пошли, я знаю дорогу к дому! Держись за мной.",
        "За мной, выведу нас домой!",
        "Погнали домой, я поведу."
    };
    private static final String[] СТАРТ_ПОД_ЗЕМЛЁЙ = new String[]{
        "Так, надо выбраться наверх, а там к дому. Иди за мной!",
        "Держись рядом, сейчас выведу нас из пещеры домой.",
        "Пошли наверх, я попробую вывести нас домой!"
    };
    private static final String[] ЗОВЁТ = new String[]{
        "Эй, не отставай! Я тут.",
        "Подожду тебя, давай сюда!",
        "Не теряйся, иди за мной!",
        "Я тут, идём дальше!"
    };
    private static final String[] НАЧАЛ_КОПАТЬ = new String[]{
        "Тут тупик… Сейчас прокопаю нам выход наверх, держись за мной!",
        "Прохода нет, но кирка есть — прокопаю нам лестницу наверх!",
        "Закопались знатно… Ладно, сейчас пробью нам выход наверх!"
    };
    private static final String[] ВЫБРАЛИСЬ = new String[]{
        "Фух, выбрались наверх! Теперь идём к дому.",
        "Вот и небо! Пошли дальше к дому.",
        "Выбрались! Дальше уже просто — к дому."
    };
    private static final String[] ПРИШЛИ = new String[]{
        "Пришли! Вот и дом.",
        "Довёл! Дома всё-таки лучше.",
        "Всё, мы дома!"
    };

    private int trip = -1;
    private boolean ждёт;
    private boolean копаетВыход;
    private boolean былПодЗемлёй;
    private int стоитТиков;
    private int далекоТиков;
    private int прогрессТиков;
    private int звалВ = -1000;
    private Vec3 прогрессТочка;
    private BlockPos текущаяКрошка;
    private final Set<BlockPos> пройденныеКрошки = new HashSet<>();

    @Override
    public String name() {
        return "ведёт домой";
    }

    @Override
    public String doing() {
        if (this.ждёт) {
            return "ждёт тебя по пути домой";
        } else if (this.копаетВыход) {
            return "прокапывает выход наверх";
        } else {
            return this.былПодЗемлёй ? "ищет выход наверх" : "ведёт тебя домой";
        }
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.ведётДомой()
            && !who.isSleeping()
            && !who.вОбмороке()
            && !who.погиб()
            && !who.ordered();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.trip = -1;
        this.ждёт = false;
        this.копаетВыход = false;
        this.стоитТиков = 0;
        this.далекоТиков = 0;
        this.прогрессТиков = 0;
        this.звалВ = who.tickCount - 80;
        this.прогрессТочка = who.position();
        this.текущаяКрошка = null;
        this.пройденныеКрошки.clear();
        this.былПодЗемлёй = !WalkerEntity.выбрался(who.level(), who.blockPosition());

        if (who.level() instanceof ServerLevel мир) {
            ServerPlayer игрок = this.игрок(who, мир);
            if (игрок != null) {
                who.getLookControl().setLookAt(игрок, 30.0F, 30.0F);
            }
        }

        if (who.ведётДомойПервыйРаз()) {
            String[] фразы = this.былПодЗемлёй ? СТАРТ_ПОД_ЗЕМЛЁЙ : СТАРТ_НАВЕРХУ;
            who.bubble().сказать(фразы[who.getRandom().nextInt(фразы.length)]);
        }

        this.двигаться(who);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel мир)) {
            return;
        }

        HomeMemory.Дом дом = цельДома(who);
        if (дом == null) {
            who.bubble().сказать("Ой, а я не помню, где наш дом… Покажи мне его сначала.");
            who.отменитьВестиДомой();
            return;
        }

        ServerPlayer игрок = this.игрок(who, мир);
        if (игрок == null || !игрок.isAlive() || игрок.isSpectator()) {
            who.отменитьВестиДомой();
            return;
        }

        // Проверка прихода домой
        double доДомаXZ = Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z());
        double доДомаY = Math.abs(who.getY() - дом.низ());
        if (доДомаXZ <= ДОШЛИ_ДАЛЬ && доДомаY <= ДОШЛИ_Y && who.distanceTo(игрок) <= 18.0) {
            who.stop();
            who.getLookControl().setLookAt(игрок, 30.0F, 30.0F);
            who.bubble().сказать(ПРИШЛИ[who.getRandom().nextInt(ПРИШЛИ.length)]);
            McFriend.LOGGER.info("Боря: довёл игрока до дома ({}, {})", (int)дом.x(), (int)дом.z());
            who.отменитьВестиДомой();
            return;
        }

        double доИгрока = who.distanceTo(игрок);
        if (доИгрока > ПОТЕРЯЛ_ДАЛЬ) {
            if (++this.далекоТиков >= ПОТЕРЯЛ_ТИКОВ) {
                who.bubble().сказать("Ты где-то далеко отстал… Позовёшь, когда будешь готов.");
                McFriend.LOGGER.info("Боря: отменил «Выведи нас домой» — игрок отстал дальше {} бл", (int)ПОТЕРЯЛ_ДАЛЬ);
                who.отменитьВестиДомой();
                return;
            }
        } else {
            this.далекоТиков = 0;
        }

        boolean подЗемлёй = !WalkerEntity.выбрался(мир, who.blockPosition());

        // Если были под землёй и выбрались на поверхность!
        if (this.былПодЗемлёй && !подЗемлёй) {
            this.былПодЗемлёй = false;
            boolean копал = this.копаетВыход;
            this.копаетВыход = false;
            this.текущаяКрошка = null;
            this.стоитТиков = 0;
            this.прогрессТиков = 0;
            this.прогрессТочка = who.position();
            if (копал) {
                who.bubble().сказать(ВЫБРАЛИСЬ[who.getRandom().nextInt(ВЫБРАЛИСЬ.length)]);
            }
            if (!this.ждёт) {
                this.двигаться(who);
            }
        } else if (подЗемлёй) {
            this.былПодЗемлёй = true;
        }

        // Ждать игрока, если он отстал
        double порогЖдать = (подЗемлёй || this.копаетВыход) ? ЖДАТЬ_ПОД_ЗЕМЛЁЙ : ЖДАТЬ_НАВЕРХУ;
        double порогДогнал = (подЗемлёй || this.копаетВыход) ? ДОГНАЛ_ПОД_ЗЕМЛЁЙ : ДОГНАЛ_НАВЕРХУ;

        if (!this.ждёт && доИгрока > порогЖдать) {
            this.ждёт = true;
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            who.getLookControl().setLookAt(игрок, 30.0F, 30.0F);
            if (who.tickCount - this.звалВ >= ЗВАТЬ_РАЗ_В && !who.bubble().говорит()) {
                this.звалВ = who.tickCount;
                who.bubble().сказать(ЗОВЁТ[who.getRandom().nextInt(ЗОВЁТ.length)]);
            }
            return;
        }

        if (this.ждёт) {
            who.getLookControl().setLookAt(игрок, 30.0F, 30.0F);
            if (доИгрока <= порогДогнал) {
                this.ждёт = false;
                this.стоитТиков = 0;
                this.прогрессТиков = 0;
                this.прогрессТочка = who.position();
                this.двигаться(who);
            } else if (who.tickCount - this.звалВ >= ЗВАТЬ_РАЗ_В * 2 && !who.bubble().говорит()) {
                this.звалВ = who.tickCount;
                who.bubble().сказать(ЗОВЁТ[who.getRandom().nextInt(ЗОВЁТ.length)]);
            }
            return;
        }

        // Дошли до текущей крошки — отмечаем пройденной и берём следующую
        if (this.текущаяКрошка != null && who.blockPosition().distSqr(this.текущаяКрошка) <= 9.0) {
            this.пройденныеКрошки.add(this.текущаяКрошка);
            this.текущаяКрошка = null;
            this.стоитТиков = 0;
            this.прогрессТиков = 0;
            this.прогрессТочка = who.position();
            this.двигаться(who);
            return;
        }

        // Отслеживаем прогресс движения
        if (this.прогрессТочка == null || who.position().distanceToSqr(this.прогрессТочка) >= 4.0) {
            this.прогрессТочка = who.position();
            this.прогрессТиков = 0;
        } else {
            this.прогрессТиков++;
        }

        boolean идёт = who.trip() == this.trip && who.цельХода() != null;
        if (идёт) {
            this.стоитТиков = 0;
        } else {
            this.стоитТиков++;
        }

        // Под землёй без копания: если застряли или нет пути — пробуем копать выход наверх!
        if (подЗемлёй && !this.копаетВыход && (this.стоитТиков >= 35 || this.прогрессТиков >= ЗАСТРЯЛ_ТИКОВ)) {
            if (this.текущаяКрошка != null) {
                this.пройденныеКрошки.add(this.текущаяКрошка);
                this.текущаяКрошка = null;
            }

            if (Кирка.умеет() && who.естьКирка()) {
                this.копаетВыход = true;
                this.стоитТиков = 0;
                this.прогрессТиков = 0;
                this.прогрессТочка = who.position();
                who.bubble().сказать(НАЧАЛ_КОПАТЬ[who.getRandom().nextInt(НАЧАЛ_КОПАТЬ.length)]);
                McFriend.LOGGER.info("Боря: ведёт домой — под землёй тупик, начинаю копать выход наверх из {}", who.blockPosition().toShortString());
                this.двигаться(who);
            } else {
                who.stop();
                who.getLookControl().setLookAt(игрок, 30.0F, 30.0F);
                if (!Кирка.умеет()) {
                    who.bubble().сказать("Тут не пройти, а копать выход я ещё не умею… Прокачай мне навык кирки, тогда смогу пробить дорогу наверх.");
                } else {
                    who.bubble().сказать("Дальше тупик, а кирки у меня нет… Дай мне кирку — тогда прокопаю нам выход наверх!");
                }
                McFriend.LOGGER.info(
                    "Боря: ведёт домой — под землёй тупик, а копать нельзя (умеет={}, кирка={})",
                    Кирка.умеет(),
                    who.естьКирка()
                );
                who.отменитьВестиДомой();
            }
            return;
        }

        // Если копали выход, но кирка сломалась/пропала
        if (this.копаетВыход && (!Кирка.умеет() || !who.естьКирка())) {
            this.копаетВыход = false;
            who.stop();
            who.getLookControl().setLookAt(игрок, 30.0F, 30.0F);
            who.bubble().сказать("Ой, кирка кончилась… Дальше прокопаться не смогу, дай другую кирку!");
            who.отменитьВестиДомой();
            return;
        }

        // Перепланировка, если остановился
        if (this.стоитТиков >= 40) {
            this.стоитТиков = 0;
            this.двигаться(who);
        }
    }

    private void двигаться(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel мир)) {
            return;
        }

        HomeMemory.Дом дом = цельДома(who);
        if (дом == null) {
            return;
        }

        boolean подЗемлёй = !WalkerEntity.выбрался(мир, who.blockPosition());
        if (подЗемлёй) {
            if (this.копаетВыход) {
                who.пешком(false);
                who.hurry(false);
                who.вплавь(true);
                who.строить(true);
                who.выбратьсяНаверх();
                this.trip = who.trip();
                return;
            }

            // Сначала пробуем идти по крошкам вверх без копания
            BlockPos крошка = this.выбратьКрошкуВверх(who);
            if (крошка != null) {
                this.текущаяКрошка = крошка;
                who.пешком(true);
                who.hurry(false);
                who.вплавь(true);
                who.строить(true);
                who.sendTo(крошка);
                this.trip = who.trip();
                return;
            }

            // Иначе идём к дому пешком (WalkerEntity сам поищет открытый выход наверх через Surface)
            who.пешком(true);
            who.hurry(false);
            who.вплавь(true);
            who.строить(true);
            who.sendTo(точкаДома(мир, дом));
            this.trip = who.trip();
            return;
        }

        // На поверхности ведём прямо к дому
        who.пешком(false);
        who.hurry(true);
        who.вплавь(true);
        who.строить(true);
        who.sendTo(точкаДома(мир, дом));
        this.trip = who.trip();
    }

    private BlockPos выбратьКрошкуВверх(BoryaEntity who) {
        List<BlockPos> крошки = who.крошкиПути();
        if (крошки.isEmpty()) {
            return null;
        }

        BlockPos я = who.blockPosition();
        BlockPos лучшая = null;
        double лучшийСчёт = Double.NEGATIVE_INFINITY;

        for (BlockPos к : крошки) {
            if (this.пройденныеКрошки.contains(к)) {
                continue;
            }
            double д = Math.sqrt(я.distSqr(к));
            if (д < 3.5 || д > 24.0) {
                continue;
            }
            int dy = к.getY() - я.getY();
            if (dy < 1) {
                continue;
            }
            double счёт = dy * 3.0 - д * 0.5;
            if (счёт > лучшийСчёт) {
                лучшийСчёт = счёт;
                лучшая = к;
            }
        }

        return лучшая;
    }

    private ServerPlayer игрок(BoryaEntity who, ServerLevel мир) {
        UUID кого = who.когоВедётДомой();
        if (кого == null) {
            return null;
        }
        return мир.getPlayerByUUID(кого) instanceof ServerPlayer sp ? sp : null;
    }

    public static HomeMemory.Дом цельДома(BoryaEntity who) {
        HomeMemory.Дом главный = who.дом().главныйДом();
        return главный != null ? главный : who.дом().времянка();
    }

    private static BlockPos точкаДома(ServerLevel мир, HomeMemory.Дом дом) {
        int x = (int)Math.floor(дом.x());
        int z = (int)Math.floor(дом.z());
        int y = дом.низ();
        if (y <= мир.getMinBuildHeight() + 1) {
            y = мир.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        }
        return new BlockPos(x, y, z);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.пешком(false);
        this.trip = -1;
        this.ждёт = false;
        this.копаетВыход = false;
        this.текущаяКрошка = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !who.ведётДомой();
    }
}
