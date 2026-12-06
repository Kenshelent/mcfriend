package net.donila.friend.wheel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.entity.Появление;
import net.donila.friend.glow.ActiveSearch;
import net.donila.friend.glow.TrackPayload;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.okno.ОкноБориСервер;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Wood;
import net.donila.friend.task.ВестиДомой;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.РудуТебе;
import net.donila.friend.task.СвояШахта;
import net.donila.friend.wood.Axes;
import net.donila.friend.wood.Chops;
import net.donila.friend.wood.Request;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public final class Wheel {
    public static final String ИДИ = "иди";
    public static final String НЕ_ХОДИ = "не_ходи";
    public static final String ДОМОЙ = "домой";
    public static final String ВЕСТИ_ДОМОЙ = "вести_домой";
    public static final String ХВАТИТ_ВЕСТИ = "хватит_вести";
    public static final String НАШ_ДОМ = "наш_дом";
    public static final String КРОВАТЬ = "кровать";
    private static final int ВЕРСТАК_РАДИУС = 20;
    private static final float ДОМ_ПОЛУШИРИНА = 10.0F;
    private static final String[] ДОМ_ПОНЯЛ = new String[]{
        "Ага, понял. Значит, тут наш дом.",
        "Запомнил. Теперь буду знать, куда всё таскать.",
        "О, наконец-то. Тут наш дом, ясно.",
        "Хорошо, запомнил. Дом тут.",
        "Ладно, понял. Буду считать это нашим домом."
    };
    private static final String[] ДОМ_БЕЗ_СТЕН = new String[]{
        "Как так? Вообще что это значит? Тут же даже стен нет...",
        "Дом? А стены где? Ну... ладно, запомнил.",
        "Вообще что это значит... Верстак в поле — и это дом? Ладно, пусть будет.",
        "Как так-то, ни стен, ни крыши... Но раз ты сказал дом — значит дом.",
        "Серьёзно? Вот это — наш дом? Ну ок, буду носить сюда.",
        "Я стен не вижу, если честно. Но ладно, запомнил где верстак."
    };
    public static final String РАЗБУДИТЬ = "разбудить";
    public static final String ДЕРЕВО = "дерево";
    public static final String ЕДЫ = "еды";
    public static final String ПРОВОЖУ = "провожу";
    public static final String НЕ_ПРОВОЖУ = "не_провожу";
    public static final String ШАХТА_ПОШЛИ = "шахта_пошли";
    public static final String ШАХТА_НЕТ = "шахта_нет";
    public static final String ОТДАЙ_РУДУ = "отдай_руду";
    public static final String В_ШАХТУ = "в_шахту";
    public static final String ВЗАИМОДЕЙСТВИЕ = "Действие…";
    public static final String ПОПРОСИТЬ = "Поручения…";
    public static final String ДОМ_ПАПКА = "Дом…";
    public static final double РАЗБУДИТЬ_РЯДОМ = 4.0;
    public static final double БОРЯ_ДАЛЬШЕ = 128.0;
    public static final double РУКА = 6.0;
    static final String ПОКАЖИ_МЕСТО = "Сначала покажи место";
    public static final String ВЕРСТАК_ПОКАЖУ = "верстак_покажу";
    public static final String ВЕРСТАК_ГДЕ_ХОЧЕШЬ = "верстак_где_хочешь";
    public static final String ПОКА_ТАК = "снаряжение_пока";
    public static final String ЕДА_НЕТ = "еда_нет";
    public static final String ЭТО_ТЕБЕ = "это_тебе";
    public static final String ХВАТИТ = "дрова_хватит";
    public static final String РУКАМИ = "дрова_руками";
    public static final String МОЖНО = "дрова_можно";
    public static final String НЕЛЬЗЯ = "дрова_нельзя";
    public static final String ОТДАЙ = "дрова_отдай";
    public static final String ПУСТЬ = "дрова_пусть";
    public static final String НЕ_НАДО = "дрова_не_надо";
    static final String В_ШАХТУ_УЖЕ = "Боря и так уже это делает";
    static final String В_ШАХТУ_ПОСЛЕ_ДОЖДЯ = "Пойдёт после дождя";
    static final String В_ШАХТУ_РАНЕН = "Боря ранен";
    static final String ЕДЫ_УЖЕ = "Боря и так уже это делает";
    private static final String ПРОВОДЫ_ОТВЕТЬ = "Сначала ответь Боре";
    static final String ШАХТА_ЗАПЕРТА = "Сначала выйдите из шахты";
    static final String ДАЛЕКО_ОТ_ДОМА = "Сначала вернитесь к дому";
    static final long ПРОСЬБЫ_ПОСЛЕ = 3600L;
    static final String[] ПРОСЬБЫ_РАНО = new String[]{
        "Сначала сам хоть что-нибудь сделай",
        "Только пришёл, а уже просишь?",
        "Пару минут поиграй сам",
        "Начни сам, просьбы подождут",
        "Боря пока посмотрит, как ты сам",
        "Ты тут главный, вот и начни",
        "Руки есть? Вот и начни",
        "Сначала покажи, как ты умеешь",
        "Сначала докажи, что ты не лентяй",
        "Хоть пару минут без просьб",
        "Сначала ты, потом Боря"
    };
    public static boolean первыеМинутыНаСтенде;
    private static final boolean НА_СТЕНДЕ = System.getProperty("fabric-api.gametest") != null;
    static final String ГЛУБОКО_В_ШАХТЕ = "Мы глубоко в шахте";

    private Wheel() {
    }

    public static BoryaEntity ближний(ServerPlayer игрок) {
        return игрок.serverLevel()
            .getEntities(ModEntities.BORYA, б -> б.isAlive() && б.distanceToSqr(игрок) <= 16384.0)
            .stream()
            .min(Comparator.comparingDouble(игрок::distanceToSqr))
            .orElse(null);
    }

    public static BlockPos кровать(ServerPlayer игрок, long смотрю) {
        if (смотрю == Long.MIN_VALUE) {
            return null;
        }

        BlockPos где = BlockPos.of(смотрю);
        ServerLevel мир = игрок.serverLevel();
        if (мир.isLoaded(где) && !(игрок.getEyePosition().distanceTo(где.getCenter()) > 6.0)) {
            BlockState s = мир.getBlockState(где);
            if (!(s.getBlock() instanceof BedBlock)) {
                return null;
            } else {
                return s.getValue(BedBlock.PART) == BedPart.HEAD ? где : где.relative((Direction)s.getValue(BedBlock.FACING));
            }
        } else {
            return null;
        }
    }

    public static List<WheelShow.Ответ> ответы(ServerPlayer игрок, BoryaEntity боря, BlockPos кровать) {
        List<WheelShow.Ответ> ответы = new ArrayList<>();
        if (боря.погиб()) {
            String нельзя = игрок.distanceTo(боря) > 4.5
                ? "Подойди к нему"
                : (!игрок.getAbilities().instabuild && игрок.getHealth() <= 2.0F ? "Нужно больше 1 сердца" : "");
            ответы.add(new WheelShow.Ответ("оживить", "Воскресить", нельзя.isEmpty(), нельзя));
            return ответы;
        }
        String ждёшь = ждёшь(боря);
        if (боря.switched("ходить за мной")) {
            boolean заперта = боря.шахта().заперта();
            boolean далеко = боря.заМнойДалеко();
            if (далеко) {
                boolean спит = боря.isSleeping();
                boolean обморок = боря.вОбмороке();
                boolean замурован = боря.замуровал() != null;
                ответы.add(
                    new WheelShow.Ответ(
                        "домой",
                        "Иди домой",
                        !заперта && !спит && !обморок && !замурован && ждёшь.isEmpty(),
                        заперта ? "Сначала выйдите из шахты" : (замурован ? "Боря замурован" : (обморок ? "Боря в обмороке" : (спит ? "Боря спит" : ждёшь))),
                        ВЗАИМОДЕЙСТВИЕ
                    )
                );
            } else {
                ответы.add(
                    new WheelShow.Ответ("не_ходи", "Можешь не ходить за мной", !заперта && ждёшь.isEmpty(), заперта ? "Сначала выйдите из шахты" : ждёшь, ВЗАИМОДЕЙСТВИЕ)
                );
            }
        } else if (!Появление.первыеДни(боря.level())) {
            boolean спит = боря.isSleeping();
            boolean обморок = боря.вОбмороке();
            boolean отказал = Tiredness.отдыхает(боря) && боря.усталость().отказалЗаМной() && Sleep.естьГдеЛечь(боря);
            boolean злой = боря.злится() && боря.злойОтказал();
            boolean провожаешь = боря.проводить() == BoryaEntity.Проводить.ПРОВОЖАЮТ;
            boolean просит = !ждёшь.isEmpty();
            boolean замурован = боря.замуровал() != null;
            ответы.add(
                new WheelShow.Ответ(
                    "иди",
                    "Иди за мной",
                    !спит && !обморок && !отказал && !злой && !провожаешь && !просит && !замурован,
                    замурован
                        ? "Боря замурован"
                        : (
                            обморок
                                ? "Боря в обмороке"
                                : (спит ? "Боря спит" : (злой ? "Боря злится" : (отказал ? "Боря без сил" : (провожаешь ? "Боря и так рядом" : ждёшь))))
                        ),
                    ВЗАИМОДЕЙСТВИЕ
                )
            );
        }

        if (боря.ведётДомой()) {
            ответы.add(new WheelShow.Ответ(ХВАТИТ_ВЕСТИ, "Хватит вести", true, ""));
        } else {
            HomeMemory.Дом цельДома = ВестиДомой.цельДома(боря);
            if (цельДома != null) {
                boolean далекоОтДома = Math.hypot(игрок.getX() - цельДома.x(), игрок.getZ() - цельДома.z()) > 16.0
                    || !WalkerEntity.выбрался(игрок.level(), игрок.blockPosition());
                if (далекоОтДома) {
                    boolean спит = боря.isSleeping();
                    boolean обморок = боря.вОбмороке();
                    boolean замурован = боря.замуровал() != null;
                    ответы.add(
                        new WheelShow.Ответ(
                            ВЕСТИ_ДОМОЙ,
                            "Выведи нас домой",
                            !спит && !обморок && !замурован && ждёшь.isEmpty(),
                            замурован ? "Боря замурован" : (обморок ? "Боря в обмороке" : (спит ? "Боря спит" : ждёшь)),
                            ВЗАИМОДЕЙСТВИЕ
                        )
                    );
                }
            }
        }

        if (боря.свояШахта().вПоходе()) {
            СвояШахта.Поход поход = боря.свояШахта().поход();
            if (поход != null && поход.шаг != СвояШахта.Шаг.ОТДАТЬ && поход.шаг != СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ) {
                ответы.add(new WheelShow.Ответ("шахта_хватит", "Хватит копать", true, ""));
            }
        } else if (боря.свояШахта().ждётКирку()) {
            ответы.add(new WheelShow.Ответ("шахта_отмена_кирки", "Не надо за алмазами", true, ""));
        } else if (боря.свояШахта().ждётДождя()) {
            ответы.add(new WheelShow.Ответ("шахта_отмена_дождя", "Не надо в шахту", true, ""));
        } else if (боря.свояШахта().проситФакелы()) {
            boolean естьФакелы = игрок.getInventory().countItem(net.minecraft.world.item.Items.TORCH) > 0;
            ответы.add(new WheelShow.Ответ("шахта_факелы_дам", "Держи факелы", естьФакелы, естьФакелы ? "" : "У тебя нет факелов"));
            ответы.add(new WheelShow.Ответ("шахта_факелы_нет", "Нет факелов", true, ""));
        }

        if (Кирка.умеет() && боря.шахта().заперта()) {
            boolean есть = !боря.кирка().своя(боря).isEmpty();
            boolean спит = боря.isSleeping();
            boolean обморок = боря.вОбмороке();
            ответы.add(
                new WheelShow.Ответ(
                    "отдай_руду",
                    "Отдай мне руду",
                    есть && !спит && !обморок && ждёшь.isEmpty(),
                    обморок ? "Боря в обмороке" : (спит ? "Боря спит" : (!есть ? "У Бори нет руды" : ждёшь)),
                    ВЗАИМОДЕЙСТВИЕ
                )
            );
        }

        if (боря.isSleeping()) {
            String нельзя = игрок.distanceTo(боря) > 4.0 ? "Подойди к нему" : ждёшь;
            ответы.add(new WheelShow.Ответ("разбудить", "Разбудить Борю", нельзя.isEmpty(), нельзя, ВЗАИМОДЕЙСТВИЕ));
        }

        if (кровать != null) {
            HomeMemory.Дом дом = боря.дом().дом();
            String нельзя = "";
            boolean рядомСДомом = дом != null
                && Math.hypot(кровать.getX() + 0.5 - дом.x(), кровать.getZ() + 0.5 - дом.z()) <= 28.0;
            if (дом == null) {
                нельзя = "Дома нет";
            } else if (!BoryaBed.вДоме(дом, кровать) && !рядомСДомом) {
                нельзя = "Кровать не в доме";
            } else if (кровать.equals(боря.кровать().где())) {
                нельзя = "Она и так его";
            } else {
                нельзя = ждёшь;
            }

            ответы.add(new WheelShow.Ответ("кровать", "Это твоя кровать", нельзя.isEmpty(), нельзя, ДОМ_ПАПКА));
        }

        HomeMemory.Вопрос вопросДома = боря.дом().вопрос(игрок.serverLevel().getGameTime());
        if (вопросДома != HomeMemory.Вопрос.НЕТ) {
            boolean переезд = вопросДома == HomeMemory.Вопрос.ПЕРЕЕЗД;
            ответы.add(new WheelShow.Ответ("дом_да", переезд ? "Да, теперь живём тут" : "Насовсем, это наш дом", true, ""));
            ответы.add(new WheelShow.Ответ("дом_времянка", переезд ? "Нет, это времянка" : "Просто времянка", true, ""));
        } else {
            BlockPos верстак = верстакРядом(игрок);
            if (верстак != null) {
                HomeMemory.Дом текущийДом = боря.дом().главныйДом();
                boolean ужеВДоме = текущийДом != null
                    && BoryaBed.вДоме(текущийДом, верстак)
                    && BoryaBed.вДоме(текущийДом, игрок.blockPosition())
                    && (кровать == null || BoryaBed.вДоме(текущийДом, кровать));
                if (!ужеВДоме) {
                    ответы.add(new WheelShow.Ответ("наш_дом", "Это наш дом", ждёшь.isEmpty(), ждёшь, ДОМ_ПАПКА));
                }
            }
        }

        int очковНавыков = (BoryaProgress.естьНаЧтоПотратить() ? BoryaProgress.очки() : 0)
            + (FightProgress.естьНаЧтоПотратить() ? FightProgress.очки() : 0)
            + (MineProgress.естьНаЧтоПотратить() ? MineProgress.очки() : 0);
        ответы.add(new WheelShow.Ответ("навыки", очковНавыков > 0 ? "Навыки (+" + очковНавыков + ")" : "Навыки", true, ""));

        String пойти = боря.дом().дом() != null ? "Провожу" : "Пошли";
        if (боря.шахта().ждётОтвета()) {
            ответы.add(new WheelShow.Ответ("шахта_пошли", "Пошли", true, ""));
            ответы.add(new WheelShow.Ответ("шахта_нет", "Нет", true, ""));
        }

        if (боря.проводить() == BoryaEntity.Проводить.ПРОСИТ) {
            ответы.add(new WheelShow.Ответ("провожу", пойти, true, ""));
            ответы.add(new WheelShow.Ответ("не_провожу", "Нет", true, ""));
        } else if (Foe.вНоре(боря) && игрок.level().isNight() && игрок.distanceTo(боря) <= 6.0) {
            ответы.add(new WheelShow.Ответ("провожу", пойти, ждёшь.isEmpty(), ждёшь));
        }

        if (боря.снаряжение().ждёт()) {
            ответы.add(new WheelShow.Ответ("снаряжение_пока", боря.снаряжение().ждётБроню() ? "Пока так" : "Пока кулаками", true, ""));
        }

        if (боря.голод().ждётОтвета()) {
            ответы.add(new WheelShow.Ответ("еда_нет", "Нет", true, ""));
        }

        if (боря.запасДерева().ждётТвоегоОтвета()) {
            ответы.add(new WheelShow.Ответ("верстак_покажу", "Сейчас покажу", true, ""));
            ответы.add(new WheelShow.Ответ("верстак_где_хочешь", "Ставь где хочешь", true, ""));
        }

        if (боря.броски().мусорРядом(игрок, боря)) {
            ответы.add(new WheelShow.Ответ("это_тебе", "Это тебе", ждёшь.isEmpty(), ждёшь, ВЗАИМОДЕЙСТВИЕ));
        }

        дрова(боря, ответы, ждёшь);
        return ответы;
    }

    static String ждёшь(BoryaEntity боря) {
        return ждётОтвета(боря) ? "Сначала ответь Боре" : (боря.запасДерева().показЖдёт() ? "Сначала покажи место" : "");
    }

    public static boolean ждётОтвета(BoryaEntity боря) {
        Request р = боря.дрова();
        if (р != null && !р.вопрос.isEmpty() && р.ответ.isEmpty() && р.ждётДо > 0L && боря.level().getGameTime() >= р.ждётДо) {
            р.вопрос = "";
            р.ждётДо = -1L;
        }
        return боря.проводить() == BoryaEntity.Проводить.ПРОСИТ
            || р != null && !р.вопрос.isEmpty() && р.ответ.isEmpty()
            || боря.снаряжение().ждёт()
            || боря.голод().ждётОтвета()
            || боря.шахта().ждётОтвета()
            || боря.запасДерева().ждётТвоегоОтвета();
    }

    private static void дрова(BoryaEntity боря, List<WheelShow.Ответ> ответы, String ждёшь) {
        Request р = боря.дрова();
        if (р != null && р.идёт() && !р.себе) {
            ответы.add(
                new WheelShow.Ответ(
                    "дерево",
                    "Добудь дерева",
                    !р.ужеГоворил && ждёшь.isEmpty(),
                    р.ужеГоворил ? "Отстань от Бори, он и так уже это делает" : ждёшь,
                    "Поручения…"
                )
            );
            ответы.add(р.помощь ? new WheelShow.Ответ("дрова_не_надо", "Не надо", true, "") : new WheelShow.Ответ("дрова_хватит", "Хватит", true, ""));
            if ("топор".equals(р.вопрос)) {
                ответы.add(new WheelShow.Ответ("дрова_руками", "Руби руками", true, ""));
            }

            if ("твоё".equals(р.вопрос)) {
                ответы.add(new WheelShow.Ответ("дрова_можно", "Можно рубить", true, ""));
                ответы.add(new WheelShow.Ответ("дрова_нельзя", "Не трогай", true, ""));
            }

            вШахту(боря, ответы, проводы(боря), ждёшь);
        } else {
            String отказ = боря.дроваОтказ();
            String проводы = проводы(боря);
            String нельзя = !рано(боря, 0).isEmpty()
                ? рано(боря, 0)
                : (
                    !проводы.isEmpty()
                        ? проводы
                        : (
                            боря.шахта().глубоко(боря)
                                ? "Мы глубоко в шахте"
                                : (
                                    боря.шахта().заперта()
                                        ? "Сначала выйдите из шахты"
                                        : (
                                            боря.замуровал() != null
                                                ? "Боря замурован"
                                                : (
                                                    боря.вОбмороке()
                                                        ? "Боря в обмороке"
                                                        : (
                                                            боря.isSleeping()
                                                                ? "Боря спит"
                                                                : (
                                                                    боря.злится() && боря.злойОтказал()
                                                                        ? "Боря злится"
                                                                        : (
                                                                            "дождь".equals(отказ)
                                                                                ? "Идёт дождь"
                                                                                : ("устал".equals(отказ) ? "Боря устал" : ждёшь)
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                );
            int ступень = Axes.ступеньУ(боря);
            if (нельзя.isEmpty() && ступень >= 4) {
                for (int сколько : ступень >= 5 ? new int[]{16, 32, 64, 128} : new int[]{16, 32, 64}) {
                    ответы.add(new WheelShow.Ответ("дерево:" + сколько, String.valueOf(сколько), true, "", "Попросить…/Добудь дерева"));
                }

                ответы.add(еды(боря, проводы, ждёшь));
                вШахту(боря, ответы, проводы, ждёшь);
            } else {
                ответы.add(new WheelShow.Ответ("дерево", "Добудь дерева", нельзя.isEmpty(), нельзя, "Поручения…"));
                ответы.add(еды(боря, проводы, ждёшь));
                вШахту(боря, ответы, проводы, ждёшь);
            }
        }
    }

    private static void вШахту(BoryaEntity боря, List<WheelShow.Ответ> ответы, String проводы, String ждёшь) {
        if (MineProgress.взят("сам")) {
            String нельзя = !проводы.isEmpty() ? проводы : вШахтуНельзя(боря);
            if (нельзя.isEmpty()) {
                нельзя = боря.свояШахта().ждётДождя() ? "Пойдёт после дождя" : ждёшь;
            }

            if (нельзя.isEmpty()) {
                String папка = "Поручения…/Сходи в шахту";
                ответы.add(new WheelShow.Ответ("в_шахту:все", "За разной рудой", true, "", папка));
                ответы.add(new WheelShow.Ответ("в_шахту:верх", "За углём и железом", true, "", папка));
                String алмазыНельзя = "";
                if (Кирка.ступеньКирки() < 3) {
                    алмазыНельзя = "Нужен навык железной кирки";
                } else if (!СвояШахта.естьКиркаДляАлмазов(боря) && !СвояШахта.можетСкрафтитьЖелезнуюКирку(боря)) {
                    алмазыНельзя = "Нужна железная кирка или 3 слитка дома";
                }
                ответы.add(new WheelShow.Ответ("в_шахту:алмазы", "За алмазами", алмазыНельзя.isEmpty(), алмазыНельзя, папка));
            } else {
                ответы.add(new WheelShow.Ответ("в_шахту", "Сходи в шахту", false, нельзя, "Поручения…"));
            }
        }
    }

    public static String вШахтуНельзя(BoryaEntity боря) {
        String проводы = проводы(боря);
        return !проводы.isEmpty()
            ? проводы
            : (
                боря.шахта().заперта()
                    ? "Сначала выйдите из шахты"
                    : (
                        боря.замуровал() != null
                            ? "Боря замурован"
                            : (
                                боря.вОбмороке()
                                    ? "Боря в обмороке"
                                    : (
                                        боря.isSleeping()
                                            ? "Боря спит"
                                            : (
                                                боря.злится()
                                                    ? "Боря злится"
                                                    : (
                                                        боря.свояШахта().вПоходе()
                                                            ? "Боря и так уже это делает"
                                                            : (
                                                                !боря.естьКирка()
                                                                    ? "У Бори нет кирки"
                                                                    : (
                                                                        Tiredness.устал(боря)
                                                                            ? "Боря устал"
                                                                            : (боря.getHealth() <= боря.getMaxHealth() / 2.0F ? "Боря ранен" : "")
                                                                    )
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            );
    }

    private static boolean вШахтуНачать(ServerPlayer игрок, BoryaEntity боря, СвояШахта.Цель цель) {
        ServerLevel мир = игрок.serverLevel();
        if (цель == СвояШахта.Цель.АЛМАЗЫ && !СвояШахта.естьКиркаДляАлмазов(боря)) {
            if (СвояШахта.можетСкрафтитьЖелезнуюКирку(боря)) {
                боря.flip("ходить за мной", false);
                боря.свояШахта().ждатьКирку(игрок.getUUID(), мир.getGameTime(), цель);
                боря.bubble().сказать("Сейчас сделаю железную кирку и пойду за алмазами!");
                McFriend.LOGGER.info("Боря: колесо — «За алмазами» без железной кирки, но дома/в сумке есть слитки: скрафчу и пойду");
                return true;
            }
            боря.bubble().сказать("Для алмазов нужна железная кирка или хотя бы 3 слитка железа дома.");
            return true;
        }
        if (Wood.дождь(мир, боря)) {
            боря.свояШахта().послеДождя(игрок.getUUID(), мир.getGameTime());
            боря.ответить(Lines.САМ_В_ШАХТУ_ПОСЛЕ_ДОЖДЯ, игрок);
            McFriend.LOGGER.info("Боря: колесо — «Сходи в шахту» в дождь: подожду и пойду сам, когда кончится");
            return true;
        } else if (!СвояШахта.подготовитьФакелыИзСумки(боря)) {
            BlockPos сундук = СвояШахта.найтиСундукСФакелами(боря);
            if (сундук != null) {
                боря.свояШахта().идтиЗаФакелами(игрок.getUUID(), мир.getGameTime(), сундук, цель);
                боря.bubble().сказать("Сейчас возьму факелы из сундука и пойду в шахту!");
                McFriend.LOGGER.info("Боря: колесо — иду к сундуку {} за факелами перед шахтой", сундук.toShortString());
                return true;
            }
            if (игрок.distanceTo(боря) <= 24.0) {
                боря.свояШахта().попроситьФакелы(боря, игрок, цель);
                return true;
            }
            вШахтуПойти(боря, игрок.getUUID(), мир.getGameTime(), цель);
            боря.ответить(Lines.САМ_В_ШАХТУ_ИДУ, игрок);
            return true;
        } else {
            вШахтуПойти(боря, игрок.getUUID(), мир.getGameTime(), цель);
            боря.ответить(Lines.САМ_В_ШАХТУ_ИДУ, игрок);
            return true;
        }
    }

    public static void вШахтуПойти(BoryaEntity боря, UUID чей, long сейчас) {
        вШахтуПойти(боря, чей, сейчас, СвояШахта.Цель.ВСЁ);
    }

    public static void вШахтуПойти(BoryaEntity боря, UUID чей, long сейчас, СвояШахта.Цель цель) {
        boolean заМной = боря.switched("ходить за мной");
        if (заМной) {
            боря.flip("ходить за мной", false);
        }

        СвояШахта ш = боря.свояШахта();
        if (ш.есть()) {
            double до = Math.hypot(ш.вход().getX() + 0.5 - боря.getX(), ш.вход().getZ() + 0.5 - боря.getZ());
            if (до > 200.0) {
                McFriend.LOGGER.info("Боря: своя шахта осталась далеко ({} бл, вход {}): выкопаю новую", (int)до, ш.вход().toShortString());
                ш.забыть();
            }
        }

        int норма = СвояШахта.норма(MineProgress.уровень(), MineProgress.ПОСЛЕДНИЙ);
        ш.начать(чей, сейчас, норма, заМной, цель);
        McFriend.LOGGER.info("Боря: колесо — «Сходи в шахту» ({}): норма {} блоков руды, своя шахта {}", цель, норма, ш.есть() ? "есть" : "ещё не выкопана");
    }

    private static WheelShow.Ответ еды(BoryaEntity боря, String проводы, String ждёшь) {
        String нельзя = !рано(боря, 1).isEmpty()
            ? рано(боря, 1)
            : (
                !проводы.isEmpty()
                    ? проводы
                    : (
                        боря.шахта().глубоко(боря)
                            ? "Мы глубоко в шахте"
                            : (
                                боря.шахта().заперта()
                                    ? "Сначала выйдите из шахты"
                                    : (
                                        боря.замуровал() != null
                                            ? "Боря замурован"
                                            : (
                                                боря.вОбмороке()
                                                    ? "Боря в обмороке"
                                                    : (
                                                        боря.isSleeping()
                                                            ? "Боря спит"
                                                            : (
                                                                боря.злится() && боря.злойОтказал()
                                                                    ? "Боря злится"
                                                                    : (
                                                                        "дождь".equals(боря.едаОтказ())
                                                                            ? "Идёт дождь"
                                                                            : (
                                                                                "устал".equals(боря.едаОтказ())
                                                                                    ? "Боря устал"
                                                                                    : (боря.найдиЕды() != null ? "Боря и так уже это делает" : ждёшь)
                                                                            )
                                                                    )
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            );
        return new WheelShow.Ответ("еды", "Найди еды", нельзя.isEmpty(), нельзя, "Поручения…");
    }

    private static String проводы(BoryaEntity боря) {
        return боря.проводить() != BoryaEntity.Проводить.ПРОСИТ && !боря.шахта().ждётОтвета()
            ? (боря.проводить() == BoryaEntity.Проводить.ПРОВОЖАЮТ ? "Сначала проводи Борю" : "")
            : "Сначала ответь Боре";
    }

    static String рано(BoryaEntity боря, int какая) {
        return (!НА_СТЕНДЕ || первыеМинутыНаСтенде) && боря.level() instanceof ServerLevel мир && мир.getGameTime() < 3600L ? подпись(мир.getSeed(), какая) : "";
    }

    public static String подпись(long зерно, int какая) {
        return ПРОСЬБЫ_РАНО[Math.floorMod(Long.hashCode(зерно) + какая, ПРОСЬБЫ_РАНО.length)];
    }

    private static boolean дроваНачать(ServerPlayer игрок, BoryaEntity боря, int выбрано) {
        if (боря.замуровал() != null) {
            return true;
        }

        Request р = боря.дрова();
        if (р != null && р.идёт() && !р.себе) {
            р.ужеГоворил = true;
            боря.ответить(р.помощь ? Lines.ДРОВА_УЖЕ_ПОМОГАЮ : Lines.ДРОВА_УЖЕ, игрок);
            return true;
        }

        if (Foe.рядомОпасно(боря)) {
            боря.ответить(Lines.БОЙ_ОПАСНО, игрок, Foe.тонОтказа(боря));
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а рядом злой: сейчас опасно");
            return true;
        }

        if (боря.злится()) {
            боря.злойОтказал(боря.обиделсяДо());
            боря.ворчать(
                боря.злитсяЗаСтену()
                    ? Lines.ЗАМУРОВАН_ДРОВА_ЗЛЮСЬ
                    : (
                        боря.злитсяЗаДобычу()
                            ? Lines.ДОБЫЧА_ДРОВА_ЗЛЮСЬ
                            : (боря.злитсяЗаПечку() ? Lines.ПЕЧКА_ДРОВА_ЗЛЮСЬ : (боря.злитсяЗаВоду() ? Lines.ВОДА_ДРОВА_ЗЛЮСЬ : Lines.ДРОВА_ЗЛЮСЬ))
                    ),
                Set.of(),
                игрок
            );
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а он злится: не пойду");
            return true;
        }

        if (Tiredness.устал(боря)) {
            боря.ответить(Lines.ДРОВА_БЕЗ_СИЛ, игрок);
            боря.дроваОтказ("устал");
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а сил нет: пока не отдохнёт, кнопка серая");
            return true;
        }

        ServerLevel мир = игрок.serverLevel();
        if (Wood.дождь(мир, боря)) {
            боря.ответить(Lines.ДРОВА_ДОЖДЬ, игрок);
            боря.дроваОтказ("дождь");
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а на улице дождь: до конца дождя кнопка серая");
            return true;
        }

        boolean старыеВСундуке = р != null && р.шаг == Request.Шаг.ДОЛОЖИТЬ && р.вСундуке > 0;
        Request новая;
        if (р != null && р.себе) {
            новая = р;
            Wood.себеВТвою(боря, р, игрок, выбрано);
        } else {
            новая = new Request(игрок.getUUID(), игрок.blockPosition());
            новая.выбрано = выбрано;
        }

        новая.заМной = боря.switched("ходить за мной");
        if (новая.заМной) {
            боря.flip("ходить за мной", false);
        }

        боря.дрова(новая);
        if (старыеВСундуке) {
            боря.ответить(Lines.ДРОВА_ЕЩЁ_А_В_СУНДУКЕ, игрок);
        } else if (!Wood.будетПроситьТопор(боря) && (мир.isDay() || !боря.ответить(Lines.ДРОВА_НОЧЬЮ, игрок))) {
            боря.ответить(Lines.ДРОВА_ИДУ, игрок);
        }

        McFriend.LOGGER.info("Боря: колесо — «Добудь дерева»{}", выбрано > 0 ? " (" + выбрано + ")" : "");
        return true;
    }

    private static boolean едыНачать(ServerPlayer игрок, BoryaEntity боря) {
        if (боря.замуровал() != null) {
            return true;
        }

        if (боря.злится()) {
            боря.злойОтказал(боря.обиделсяДо());
            боря.ворчать(
                боря.злитсяЗаСтену()
                    ? Lines.НАЙДИ_ЗЛЮСЬ_СТЕНА
                    : (
                        боря.злитсяЗаДобычу()
                            ? Lines.НАЙДИ_ЗЛЮСЬ_ДОБЫЧА
                            : (боря.злитсяЗаПечку() ? Lines.НАЙДИ_ЗЛЮСЬ_ПЕЧКА : (боря.злитсяЗаВоду() ? Lines.НАЙДИ_ЗЛЮСЬ_ВОДА : Lines.НАЙДИ_ЗЛЮСЬ_УДАРЫ))
                    ),
                Set.of(),
                игрок
            );
            McFriend.LOGGER.info("Боря: колесо — «Найди еды», а он злится: не пойду");
            return true;
        }

        ServerLevel мир = игрок.serverLevel();
        if (Wood.дождь(мир, боря)) {
            боря.ответить(Lines.НАЙДИ_ДОЖДЬ, игрок, Set.of("охота"));
            боря.едаОтказ("дождь");
            McFriend.LOGGER.info("Боря: колесо — «Найди еды», а на улице дождь: не пойду, до конца дождя кнопка серая");
            return true;
        }

        if (Tiredness.устал(боря)) {
            боря.ответить(Lines.НАЙДИ_УСТАЛ, игрок, Set.of("охота"));
            боря.едаОтказ("устал");
            McFriend.LOGGER.info("Боря: колесо — «Найди еды», а сил нет: пока не отдохнёт, кнопка серая");
            return true;
        }

        boolean заМной = боря.switched("ходить за мной");
        if (заМной) {
            боря.flip("ходить за мной", false);
        }

        боря.найдиЕды(игрок.getUUID(), мир.getGameTime(), заМной);
        боря.ответить(Lines.НАЙДИ_ИДУ, игрок, Set.of("охота"));
        McFriend.LOGGER.info("Боря: колесо — «Найди еды»");
        return true;
    }

    public static void открыть(ServerPlayer игрок, WheelAsk просьба) {
        BoryaEntity боря = ближний(игрок);
        if (боря == null) {
            BoryaEntity далеко = ОкноБориСервер.чей(игрок);
            if (далеко == null) {
                игрок.displayClientMessage(Component.literal("Бори в этом мире нет"), true);
            } else {
                List<WheelShow.Ответ> ответы = new ArrayList<>();
                int очковНавыков = (BoryaProgress.естьНаЧтоПотратить() ? BoryaProgress.очки() : 0)
                    + (FightProgress.естьНаЧтоПотратить() ? FightProgress.очки() : 0)
                    + (MineProgress.естьНаЧтоПотратить() ? MineProgress.очки() : 0);
                ответы.add(new WheelShow.Ответ("навыки", очковНавыков > 0 ? "Навыки (+" + очковНавыков + ")" : "Навыки", true, ""));
                Platform.get().sendToPlayer(игрок, new WheelShow(далеко.getName().getString(), ответы, Long.MIN_VALUE));
            }
        } else {
            BlockPos кровать = кровать(игрок, просьба.смотрю());
            Platform.get().sendToPlayer(
                игрок, new WheelShow(боря.getName().getString(), ответы(игрок, боря, кровать), кровать == null ? Long.MIN_VALUE : кровать.asLong())
            );
        }
    }

    public static boolean выбрал(ServerPlayer игрок, WheelPick выбор) {
        String id = выбор.id();
        if ("пассив".equals(id)) {
            ActiveSearch.togglePassive(игрок);
            return true;
        }
        if ("актив".equals(id)) {
            ActiveSearch.toggle(игрок);
            return true;
        }

        BoryaEntity боря = ближний(игрок);
        if (боря == null) {
            return false;
        }

        BlockPos кровать = выбор.кровать() == Long.MIN_VALUE ? null : кровать(игрок, выбор.кровать());
        WheelShow.Ответ ответ = ответы(игрок, боря, кровать).stream().filter(о -> о.id().equals(выбор.id())).findFirst().orElse(null);
        if (ответ != null && ответ.можно()) {
            switch (ответ.id()) {
                case "иди":
                    if (боря.шахта().нельзяЗаТобой() && !OpenSkills.шахта()) {
                        боря.said().забыть(Lines.ШАХТА_НЕ_ПОЛЕЗУ);
                        боря.ворчать(Lines.ШАХТА_НЕ_ПОЛЕЗУ, Set.of(), игрок);
                        McFriend.LOGGER.info("Боря: колесо — «Иди за мной», а ты в шахте и навыка шахты нет: не полезу");
                        return true;
                    }

                    if (боря.злится()) {
                        боря.злойОтказал(боря.обиделсяДо());
                        ResourceLocation злюсь = боря.злитсяЗаСтену()
                            ? Lines.ЗАМУРОВАН_ЗЛЮСЬ
                            : (
                                боря.злитсяЗаДобычу()
                                    ? Lines.ДОБЫЧА_ЗЛЮСЬ
                                    : (боря.злитсяЗаПечку() ? Lines.ПЕЧКА_ЗЛЮСЬ : (боря.злитсяЗаВоду() ? Lines.ВОДА_ЗЛЮСЬ : Lines.ЗЛЮСЬ))
                            );
                        боря.said().забыть(злюсь);
                        боря.ворчать(злюсь, Set.of(), игрок);
                        McFriend.LOGGER.info("Боря: колесо — «Иди за мной», а он злится: не пойду");
                        return true;
                    }

                    if (Tiredness.отдыхает(боря) && Sleep.естьГдеЛечь(боря)) {
                        боря.усталость().отказалЗаМной(true);
                        боря.said().забыть(Lines.НЕ_ПОЙДУ);
                        Remark.сказать(боря, Lines.НЕ_ПОЙДУ, null);
                        McFriend.LOGGER.info("Боря: колесо — «Иди за мной», а сил нет: не пойду, пока не отдохну");
                        return true;
                    }

                    if (боря.свояШахта().вПоходе()) {
                        СвояШахта.Поход поход = боря.свояШахта().поход();
                        поход.заМной = true;
                        if (поход.бросил.isEmpty()) {
                            поход.бросил = "за мной";
                        }

                        боря.ответить(Lines.ИДУ_ЗА_ТОБОЙ, игрок);
                        McFriend.LOGGER
                            .info(
                                "Боря: колесо — «Иди за мной» посреди похода в шахту: поднимусь, отдам, что накопал, и пойду ({} из {})",
                                поход.всего(),
                                поход.норма
                            );
                        return true;
                    }

                    Request р = боря.дрова();
                    if (р != null && р.себе) {
                        Wood.себеБросить(боря);
                    } else if (р != null && (р.идёт() || р.шаг == Request.Шаг.ПРИ_ВСТРЕЧЕ)) {
                        р.заМной = true;
                        р.неРаньше = -1L;
                        if (р.шаг == Request.Шаг.ПРИ_ВСТРЕЧЕ) {
                            р.шаг = Request.Шаг.ОТДАТЬ;
                        }

                        if (р.бросил.isEmpty() || "топор".equals(р.бросил)) {
                            р.бросил = "за мной";
                        }

                        боря.шахта().позвал(боря);
                        боря.ответить(Lines.ИДУ_ЗА_ТОБОЙ, игрок);
                        McFriend.LOGGER.info("Боря: колесо — «Иди за мной» посреди дров: отдам, что успел, и пойду ({}/{})", р.нарублено, р.сколько);
                        return true;
                    }

                    if (боря.найдиЕды() != null) {
                        боря.найдиЕдыПозвать();
                        боря.шахта().позвал(боря);
                        боря.ответить(Lines.ИДУ_ЗА_ТОБОЙ, игрок);
                        McFriend.LOGGER.info("Боря: колесо — «Иди за мной» посреди «Найди еды»: отдам, что добыл, и пойду");
                        return true;
                    }

                    боря.отменитьВестиДомой();
                    боря.flip("ходить за мной", true);
                    боря.шахта().позвал(боря);
                    Remark.сказать(боря, боря.кровать().несёт() ? Lines.НЕСУ_А_ТЫ_ЗОВЁШЬ : Lines.ИДУ_ЗА_ТОБОЙ, null);
                    break;
                case "домой":
                    боря.отменитьВестиДомой();
                    боря.flip("ходить за мной", false);
                    боря.запасБлоков().отпустил();
                    боря.домой();
                    if (боря.злится()) {
                        боря.said().забыть(Lines.ДОМОЙ_ЗЛОЙ);
                        боря.ворчать(Lines.ДОМОЙ_ЗЛОЙ, Set.of(), игрок);
                    } else if (Tiredness.отдыхает(боря)) {
                        боря.ответить(Lines.ДОМОЙ_БЕЗ_СИЛ, игрок);
                    } else {
                        боря.ответить(Lines.ДОМОЙ_ИДУ, игрок);
                    }

                    McFriend.LOGGER.info("Боря: колесо — «Иди домой»");
                    break;
                case "не_ходи":
                    боря.отменитьВестиДомой();
                    боря.flip("ходить за мной", false);
                    боря.запасБлоков().отпустил();
                    break;
                case "вести_домой":
                    боря.flip("ходить за мной", false);
                    боря.вестиДомой(игрок);
                    McFriend.LOGGER.info("Боря: колесо — «Выведи нас домой»");
                    break;
                case "хватит_вести":
                    боря.отменитьВестиДомой();
                    боря.bubble().сказать("Ладно, дальше сам!");
                    McFriend.LOGGER.info("Боря: колесо — «Хватит вести»");
                    break;
                case "кровать":
                    боря.дом().включитьТочку(кровать);
                    boolean новая = !кровать.equals(боря.кровать().где());
                    боря.кровать().назначить(боря, кровать);
                    if (новая) {
                        Remark.сказать(боря, Lines.НОВАЯ_КРОВАТЬ, null, Set.of("колесом"));
                    }
                    break;
                case "наш_дом":
                    if (!назначитьДом(игрок, боря)) {
                        return false;
                    }
                    break;
                case "дом_да":
                    боря.дом().ответитьНаВопрос(боря, true, игрок.serverLevel().getGameTime());
                    break;
                case "дом_времянка":
                    боря.дом().ответитьНаВопрос(боря, false, игрок.serverLevel().getGameTime());
                    break;
                case "разбудить":
                    Sleep.разбудить(боря, игрок);
                    break;
                case "оживить":
                    боря.начатьОживление(игрок);
                    break;
                case "провожу":
                case "не_провожу":
                    боря.ответПроводить(ответ.id());
                    break;
                case "шахта_пошли":
                    боря.шахта().ответ(боря, true);
                    break;
                case "шахта_нет":
                    боря.шахта().ответ(боря, false);
                    break;
                case "отдай_руду":
                    РудуТебе.нажал(боря, игрок);
                    break;
                case "в_шахту":
                case "в_шахту:все":
                    return вШахтуНачать(игрок, боря, СвояШахта.Цель.ВСЁ);
                case "в_шахту:верх":
                    return вШахтуНачать(игрок, боря, СвояШахта.Цель.ВЕРХ);
                case "в_шахту:алмазы":
                    return вШахтуНачать(игрок, боря, СвояШахта.Цель.АЛМАЗЫ);
                case "шахта_хватит": {
                    СвояШахта ш = боря.свояШахта();
                    СвояШахта.Поход поход = ш.поход();
                    if (поход != null) {
                        поход.бросил = "хватит";
                        if (поход.шаг == СвояШахта.Шаг.МЕСТО || !ш.есть()) {
                            поход.шаг = СвояШахта.Шаг.ОТДАТЬ;
                        } else if (поход.шаг == СвояШахта.Шаг.ВНИЗ) {
                            поход.шаг = СвояШахта.Шаг.НАВЕРХ;
                        }
                        боря.bubble().сказать("Ладно, сворачиваюсь! Поднимаюсь наверх.");
                        McFriend.LOGGER.info("Боря: колесо — «Хватит копать»: возвращаюсь наверх ({} из {})", поход.всего(), поход.норма);
                    }
                    return true;
                }
                case "шахта_отмена_кирки":
                    боря.свояШахта().отменитьЖдатьКирку();
                    боря.bubble().сказать("Хорошо, тогда за алмазами не пойду.");
                    McFriend.LOGGER.info("Боря: колесо — отмена ожидания железной кирки для похода за алмазами");
                    return true;
                case "шахта_отмена_дождя":
                    боря.свояШахта().отменитьПослеДождя();
                    боря.bubble().сказать("Хорошо, тогда в шахту не пойду.");
                    McFriend.LOGGER.info("Боря: колесо — отмена ожидания дождя для похода в шахту");
                    return true;
                case "шахта_факелы_дам":
                    боря.свояШахта().ответитьНаФакелы(боря, игрок, true);
                    return true;
                case "шахта_факелы_нет":
                    боря.свояШахта().ответитьНаФакелы(боря, игрок, false);
                    return true;
                case "дерево":
                    return дроваНачать(игрок, боря, 0);
                case "еды":
                    return едыНачать(игрок, боря);
                case "дрова_хватит":
                    боря.дрова().бросил = "хватит";
                    break;
                case "дрова_не_надо":
                    боря.дрова().бросил = "не надо";
                    боря.помощьНеНадо(Chops.серия(игрок.getUUID()));
                    break;
                case "снаряжение_пока":
                    боря.снаряжение().покаТак(боря, игрок);
                    break;
                case "еда_нет":
                    боря.голод().ответНет(игрок);
                    break;
                case "верстак_покажу":
                    боря.запасДерева().ответил("покажу");
                    break;
                case "верстак_где_хочешь":
                    боря.запасДерева().ответил("где хочешь");
                    break;
                case "это_тебе":
                    боря.броски().этоТебе(игрок, боря);
                    break;
                case "дрова_руками":
                    боря.дрова().ответ = "руками";
                    break;
                case "дрова_можно":
                    боря.дрова().ответ = "можно";
                    break;
                case "дрова_нельзя":
                    боря.дрова().ответ = "нельзя";
                    break;
                case "дрова_отдай":
                    боря.дрова().ответ = "отдай";
                    break;
                case "дрова_пусть":
                    боря.дрова().ответ = "пусть";
                    break;
                default:
                    if (ответ.id().startsWith("дерево:")) {
                        return дроваНачать(игрок, боря, Integer.parseInt(ответ.id().substring("дерево".length() + 1)));
                    }

                    return false;
            }

            McFriend.LOGGER.info("Боря: колесо — «{}»", ответ.текст());
            return true;
        } else {
            McFriend.LOGGER.info("Боря: колесо — «{}» уже нельзя", выбор.id());
            return false;
        }
    }

    private static BlockPos верстакРядом(ServerPlayer игрок) {
        ServerLevel мир = игрок.serverLevel();
        BlockPos центр = игрок.blockPosition();
        BlockPos лучший = null;
        double ближе = Double.MAX_VALUE;

        for (BlockPos p : BlockPos.betweenClosed(
            центр.getX() - ВЕРСТАК_РАДИУС,
            центр.getY() - 4,
            центр.getZ() - ВЕРСТАК_РАДИУС,
            центр.getX() + ВЕРСТАК_РАДИУС,
            центр.getY() + 6,
            центр.getZ() + ВЕРСТАК_РАДИУС
        )) {
            if (мир.isLoaded(p) && мир.getBlockState(p).is(Blocks.CRAFTING_TABLE)) {
                double d = p.distSqr(центр);
                if (d < ближе) {
                    ближе = d;
                    лучший = p.immutable();
                }
            }
        }

        return лучший;
    }

    private static boolean назначитьДом(ServerPlayer игрок, BoryaEntity боря) {
        BlockPos верстак = верстакРядом(игрок);
        if (верстак == null) {
            return false;
        }

        ServerLevel мир = игрок.serverLevel();
        long сейчас = мир.getGameTime();
        double cx = верстак.getX() + 0.5;
        double cz = верстак.getZ() + 0.5;
        List<HomeGuess.Оценка> рядом = HomeGuess.оценить(мир, верстак, 16, игрок);
        HomeGuess.Оценка соСтенами = null;

        for (HomeGuess.Оценка о : рядом) {
            if (о.есть(HomeGuess.Улика.КОРОБКА)
                && о.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal()
                && (HomeGuess.внутри(о.зона(), cx, cz) || HomeGuess.внутри(о.зона(), игрок.getX(), игрок.getZ()))) {
                соСтенами = о;
                break;
            }
        }

        HomeMemory.Дом новыйДом;
        if (соСтенами != null) {
            новыйДом = new HomeMemory.Дом(
                cx,
                cz,
                соСтенами.зона().низ(),
                соСтенами.зона().верх(),
                HomeMemory.вФлоаты(соСтенами.зона().x()),
                HomeMemory.вФлоаты(соСтенами.зона().z()),
                HomeGuess.Ступень.ДОМ,
                1.0,
                соСтенами.есть(HomeGuess.Улика.НОЧУЕТ),
                сейчас,
                игрок.getUUID()
            );
        } else {
            новыйДом = HomeMemory.зонаКластера(мир, верстак, игрок.getUUID(), сейчас, HomeGuess.Ступень.ДОМ, 1.0);
        }

        боря.дом().назначитьВручную(боря, новыйДом, сейчас);
        String[] фразы = соСтенами != null ? ДОМ_ПОНЯЛ : ДОМ_БЕЗ_СТЕН;
        боря.bubble().сказать(фразы[боря.getRandom().nextInt(фразы.length)]);
        return true;
    }
}
