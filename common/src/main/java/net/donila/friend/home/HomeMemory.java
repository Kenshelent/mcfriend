package net.donila.friend.home;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ДругойМир;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class HomeMemory {
    public static final int КАЖДЫЕ = 200;
    private static final int РАДИУС = 48;
    private static final int ВИДНО = 44;
    private static final double ИГРОК_ДАЛЬШЕ = 128.0;
    private static final double ТОТ_ЖЕ = 3.0;
    public static final String НАШЁЛ = "дом нашёл";
    public static final String ПЕРЕЕЗД = "дом переезд";
    public static final String СТУПЕНЬ = "дом ступень";
    private HomeMemory.Дом дом;
    private HomeMemory.Дом ждёт;
    private HomeMemory.Дом времянка;
    private BlockPos ждётВремянку;
    private int времянкаПуста;
    private final List<HomeMemory.СтарыйДом> старые = new ArrayList<>();
    private boolean ручной;
    private int тиков;
    private double боряX;
    private double боряZ;
    private boolean естьПозиция;
    private HomeMemory.Вопрос вопрос = HomeMemory.Вопрос.НЕТ;
    private HomeMemory.Дом кандидат;
    private long вопросДо = -1L;
    private double спросилX = Double.NaN;
    private double спросилZ = Double.NaN;
    private long ностальгияДо = -1L;
    private List<HomeGuess.Оценка> последние = List.of();
    private ServerPlayer игрок;
    static final double ДРУГИЕ_ЗА = 0.5;
    static final int НОЧЕЙ_ПОДРЯД = 2;
    static final long НЕ_БЫЛ = 72000L;
    static final double БЫЛ_У = 16.0;
    private static final double ВРЕМЯНКА_РАДИУС = 96.0;
    private static final double ВРЕМЯНКА_ОТ_ДОМА = 80.0;
    private static final double СТАРЫЙ_РАДИУС = 20.0;
    private static final float ЛАГЕРЬ_ПОЛУШИРИНА = 14.0F;
    private static final int МАКС_СТАРЫХ = 8;
    private static final String[] ФРАЗЫ_СТАРЫЙ = new String[]{
        "О, наш старый дом…",
        "Помнишь, как мы тут жили?",
        "Зашли проведать старый дом?",
        "Старая база. Сколько тут всего было…"
    };
    private int ночей;
    private double другойX;
    private double другойZ;
    private long день = -1L;

    public HomeMemory.Дом дом() {
        if (this.времянка != null) {
            if (this.дом == null) {
                return this.времянка;
            }
            if (this.естьПозиция) {
                double дВр = Math.hypot(this.боряX - this.времянка.x(), this.боряZ - this.времянка.z());
                double дДом = Math.hypot(this.боряX - this.дом.x(), this.боряZ - this.дом.z());
                if (дВр <= ВРЕМЯНКА_РАДИУС && дВр < дДом) {
                    return this.времянка;
                }
            }
        }
        return this.дом;
    }

    public HomeMemory.Дом главныйДом() {
        return this.дом;
    }

    public HomeMemory.Дом времянка() {
        return this.времянка;
    }

    public List<HomeMemory.СтарыйДом> старые() {
        return this.старые;
    }

    public boolean ручной() {
        return this.ручной;
    }

    public HomeMemory.Вопрос вопрос(long сейчас) {
        if (this.вопрос != HomeMemory.Вопрос.НЕТ && сейчас >= this.вопросДо) {
            this.вопрос = HomeMemory.Вопрос.НЕТ;
            this.кандидат = null;
        }
        return this.вопрос;
    }

    public void ответитьНаВопрос(BoryaEntity who, boolean этоДом, long сейчас) {
        HomeMemory.Вопрос тип = this.вопрос(сейчас);
        HomeMemory.Дом место = this.кандидат;
        this.вопрос = HomeMemory.Вопрос.НЕТ;
        this.кандидат = null;
        this.вопросДо = -1L;
        if (тип == HomeMemory.Вопрос.НЕТ || место == null) {
            return;
        }

        if (этоДом) {
            HomeMemory.Дом какГлавный = new HomeMemory.Дом(
                место.x(),
                место.z(),
                место.низ(),
                место.верх(),
                место.углыX(),
                место.углыZ(),
                HomeGuess.Ступень.ДОМ,
                1.0,
                место.ночует(),
                место.с(),
                место.чей()
            );
            this.назначитьВручную(who, какГлавный, сейчас);
            if (тип == HomeMemory.Вопрос.ПЕРЕЕЗД) {
                who.bubble().сказать("Понял, переезжаем! Старый дом вычеркнул, теперь живём тут.");
            } else {
                who.bubble().сказать("Как так? Ни стен, ни крыши... Но раз насовсем — значит наш дом!");
            }
        } else {
            this.времянка = место;
            who.bubble().сказать(
                тип == HomeMemory.Вопрос.ПЕРЕЕЗД
                    ? "Ага, понял. Просто времянка, главный дом не трогаю."
                    : "Ладно, понял. Просто перекантуемся тут."
            );
        }
    }

    public void поставить(HomeMemory.Дом дом) {
        this.дом = дом;
        this.ждёт = null;
        this.ручной = false;
    }

    public void назначитьВручную(BoryaEntity who, HomeMemory.Дом дом, long сейчас) {
        HomeMemory.Дом было = this.дом;
        if (было != null && дом != null && Math.hypot(было.x() - дом.x(), было.z() - дом.z()) > 16.0) {
            this.архивировать(было, сейчас);
        }
        this.дом = дом;
        this.ждёт = null;
        this.ручной = true;
        this.ночей = 0;
        this.вопрос = HomeMemory.Вопрос.НЕТ;
        this.кандидат = null;
        if (this.времянка != null && дом != null && Math.hypot(this.времянка.x() - дом.x(), this.времянка.z() - дом.z()) <= 20.0) {
            this.времянка = null;
        }
        this.убратьИзСтарых(дом);
        this.записать(who, было, дом, сейчас);
    }

    public void забыть() {
        this.дом = null;
        this.ждёт = null;
        this.времянка = null;
        this.ждётВремянку = null;
        this.времянкаПуста = 0;
        this.старые.clear();
        this.ручной = false;
        this.ночей = 0;
        this.вопрос = HomeMemory.Вопрос.НЕТ;
        this.кандидат = null;
    }

    public List<HomeGuess.Оценка> последние() {
        return this.последние;
    }

    public ServerPlayer игрок() {
        return this.игрок;
    }

    public boolean tick(BoryaEntity who) {
        this.боряX = who.getX();
        this.боряZ = who.getZ();
        this.естьПозиция = true;
        if (who.level() instanceof ServerLevel мир) {
            this.вопрос(мир.getGameTime());
            if (++this.тиков >= 200) {
                this.тиков = 0;
                if (мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), 128.0, EntitySelector.NO_SPECTATORS) instanceof ServerPlayer игрок
                    && игрок.isAlive()) {
                    this.проверить(who, игрок);
                    return true;
                } else {
                    return false;
                }
            }
        }
        return false;
    }

    public void проверить(BoryaEntity who, ServerPlayer игрок) {
        ServerLevel мир = игрок.serverLevel();
        if (!ДругойМир.верхний(мир)) {
            return;
        }
        long сейчас = мир.getGameTime();
        List<HomeGuess.Оценка> рядомВсе = HomeGuess.оценить(мир, игрок.blockPosition(), 48, игрок);
        List<HomeGuess.Оценка> рядом = new ArrayList<>();
        for (HomeGuess.Оценка о : рядомВсе) {
            if (!this.вСтаромДоме(о)) {
                рядом.add(о);
            }
        }
        this.последние = рядомВсе;
        this.игрок = игрок;
        this.ночи(игрок, рядом);
        HomeMemory.Дом предложено = this.предложить(игрок, рядом, сейчас);
        if (одно(предложено, this.дом)) {
            this.дом = предложено;
            this.ждёт = null;
        } else if (this.ждёт != null && одно(предложено, this.ждёт)) {
            HomeMemory.Дом было = this.дом;
            this.записать(who, было, предложено, сейчас);
            if (было != null && предложено != null && !было.тамЖе(предложено)) {
                if (Math.hypot(было.x() - предложено.x(), было.z() - предложено.z()) > 16.0) {
                    this.архивировать(было, сейчас);
                }
                this.ночей = 0;
            }

            this.дом = предложено;
            this.ждёт = null;
            if (this.дом != null && this.времянка != null && Math.hypot(this.времянка.x() - this.дом.x(), this.времянка.z() - this.дом.z()) <= 20.0) {
                this.времянка = null;
                who.bubble().сказать("Ого, достроились! Ну всё, теперь это наш настоящий дом.");
            }
        } else {
            this.ждёт = предложено;
        }

        this.проверитьПереезд(who, игрок, рядом, сейчас);
        this.проверитьВремянку(who, игрок, рядом, сейчас);
        this.проверитьСтарыйДом(who, игрок, сейчас);
    }

    private HomeMemory.Дом предложить(ServerPlayer игрок, List<HomeGuess.Оценка> рядом, long сейчас) {
        if (this.ручной && this.дом != null) {
            if (this.видно(this.дом, игрок)) {
                for (HomeGuess.Оценка о : рядом) {
                    if (о.есть(HomeGuess.Улика.КОРОБКА)
                        && о.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal()
                        && this.тот(this.дом, о)) {
                        return new HomeMemory.Дом(
                            this.дом.x(),
                            this.дом.z(),
                            о.зона().низ(),
                            о.зона().верх(),
                            вФлоаты(о.зона().x()),
                            вФлоаты(о.зона().z()),
                            HomeGuess.Ступень.ДОМ,
                            1.0,
                            о.есть(HomeGuess.Улика.НОЧУЕТ) || this.дом.ночует(),
                            this.дом.с(),
                            this.дом.чей()
                        );
                    }
                }

                BlockPos центр = BlockPos.containing(this.дом.x(), this.дом.низ() + 2, this.дом.z());
                HomeMemory.Дом обновлён = зонаКластера(
                    игрок.serverLevel(), центр, this.дом.чей(), this.дом.с(), HomeGuess.Ступень.ДОМ, 1.0
                );
                return new HomeMemory.Дом(
                    this.дом.x(),
                    this.дом.z(),
                    Math.min(this.дом.низ(), обновлён.низ()),
                    Math.max(this.дом.верх(), обновлён.верх()),
                    обновлён.углыX(),
                    обновлён.углыZ(),
                    HomeGuess.Ступень.ДОМ,
                    1.0,
                    this.дом.ночует(),
                    this.дом.с(),
                    this.дом.чей()
                );
            }

            return this.дом;
        }

        if (this.дом != null && this.ночей >= 2 && this.неБыл(игрок, сейчас)) {
            HomeGuess.Оценка новый = рядом.isEmpty() ? null : рядом.get(0);
            if (новый != null && новый.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal() && !this.тот(this.дом, новый)) {
                return this.какДом(новый, игрок, сейчас);
            }
        }

        if (this.дом == null) {
            for (HomeGuess.Оценка о : рядом) {
                if (о.есть(HomeGuess.Улика.НОЧУЕТ) && о.есть(HomeGuess.Улика.КОРОБКА)) {
                    return this.какДом(о, игрок, сейчас);
                }
            }
        }

        boolean видно = this.дом != null && this.видно(this.дом, игрок);
        BlockPos кровать = игрок.getRespawnDimension() == игрок.serverLevel().dimension() ? игрок.getRespawnPosition() : null;
        if (this.дом != null && !видно && кровать != null && Math.hypot(кровать.getX() + 0.5 - this.дом.x(), кровать.getZ() + 0.5 - this.дом.z()) <= 9.0) {
            return this.дом;
        }

        HomeMemory.Дом нынешний = this.дом;
        if (видно) {
            HomeGuess.Оценка найден = null;

            for (HomeGuess.Оценка о : рядом) {
                if (this.тот(this.дом, о)) {
                    найден = о;
                    break;
                }
            }

            нынешний = найден != null
                ? this.какДом(найден, игрок, сейчас)
                : new HomeMemory.Дом(
                    this.дом.x(),
                    this.дом.z(),
                    this.дом.низ(),
                    this.дом.верх(),
                    this.дом.углыX(),
                    this.дом.углыZ(),
                    HomeGuess.Ступень.ПОСТРОЙКА,
                    0.0,
                    false,
                    this.дом.с(),
                    this.дом.чей()
                );
        }

        HomeGuess.Оценка лучший = рядом.isEmpty() ? null : рядом.get(0);
        return лучший == null
                || лучший.ступень().ordinal() < HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal()
                || нынешний != null && (this.тот(нынешний, лучший) || !(лучший.вероятность() * 0.5 > нынешний.вероятность() + 0.05))
            ? нынешний
            : this.какДом(лучший, игрок, сейчас);
    }

    private void ночи(ServerPlayer игрок, List<HomeGuess.Оценка> рядом) {
        long день = игрок.serverLevel().getDayTime() / 24000L;
        if (this.день < 0L || день < this.день) {
            this.день = день;
        } else if (день != this.день) {
            HomeGuess.Оценка там = null;
            if (this.дом != null && день - this.день == 1L) {
                for (HomeGuess.Оценка о : рядом) {
                    if (о.есть(HomeGuess.Улика.НОЧУЕТ) && о.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal() && !this.тот(this.дом, о)) {
                        там = о;
                        break;
                    }
                }
            }

            if (там == null) {
                this.ночей = 0;
            } else {
                double cx = 0.0;
                double cz = 0.0;
                int n = там.зона().x().length;

                for (int i = 0; i < n; i++) {
                    cx += там.зона().x()[i] / n;
                    cz += там.зона().z()[i] / n;
                }

                this.ночей = this.ночей > 0 && Math.hypot(cx - this.другойX, cz - this.другойZ) <= 9.0 ? this.ночей + 1 : 1;
                this.другойX = cx;
                this.другойZ = cz;
            }

            this.день = день;
        }
    }

    private boolean неБыл(ServerPlayer игрок, long сейчас) {
        long был = Presence.of(игрок.serverLevel()).последний(игрок.getUUID(), this.дом.x(), this.дом.z(), this.дом.низ(), this.дом.верх(), 16.0);
        return был == Long.MIN_VALUE || сейчас - был >= 72000L;
    }

    private HomeMemory.Дом какДом(HomeGuess.Оценка о, ServerPlayer игрок, long сейчас) {
        Zones.Зона з = о.зона();
        double cx = 0.0;
        double cz = 0.0;
        float[] ux = new float[з.x().length];
        float[] uz = new float[з.z().length];

        for (int i = 0; i < ux.length; i++) {
            cx += з.x()[i] / ux.length;
            cz += з.z()[i] / uz.length;
            ux[i] = (float)з.x()[i];
            uz[i] = (float)з.z()[i];
        }

        boolean тотЖе = this.дом != null && this.тот(this.дом, о);
        HomeGuess.Ступень ступень = тотЖе ? HomeGuess.ступень(о.вероятность(), this.дом.ступень()) : о.ступень();
        return new HomeMemory.Дом(
            тотЖе ? this.дом.x() : cx,
            тотЖе ? this.дом.z() : cz,
            з.низ(),
            з.верх(),
            ux,
            uz,
            ступень,
            о.вероятность(),
            о.есть(HomeGuess.Улика.НОЧУЕТ),
            тотЖе ? this.дом.с() : сейчас,
            игрок.getUUID()
        );
    }

    private boolean тот(HomeMemory.Дом дом, HomeGuess.Оценка о) {
        if (дом == null) {
            return false;
        }

        if (HomeGuess.внутри(о.зона(), дом.x(), дом.z())) {
            return true;
        }

        double cx = 0.0;
        double cz = 0.0;
        int n = о.зона().x().length;

        for (int i = 0; i < n; i++) {
            cx += о.зона().x()[i] / n;
            cz += о.зона().z()[i] / n;
        }

        return Math.hypot(cx - дом.x(), cz - дом.z()) <= 3.0;
    }

    private boolean видно(HomeMemory.Дом дом, ServerPlayer игрок) {
        return Math.abs(дом.x() - игрок.getX()) <= 44.0
            && Math.abs(дом.z() - игрок.getZ()) <= 44.0
            && Math.abs(дом.низ() - игрок.getY()) <= 44.0
            && игрок.serverLevel().getChunkSource().getChunkNow((int)Math.floor(дом.x()) >> 4, (int)Math.floor(дом.z()) >> 4) != null;
    }

    private static boolean одно(HomeMemory.Дом а, HomeMemory.Дом б) {
        return а != null && б != null ? а.тамЖе(б) && а.ступень() == б.ступень() : а == б;
    }

    private void записать(BoryaEntity who, HomeMemory.Дом было, HomeMemory.Дом стало, long сейчас) {
        if (стало != null) {
            String где = String.format(Locale.ROOT, "%.0f %.0f", стало.x(), стало.z());
            if (было == null) {
                who.diary()
                    .write(
                        сейчас,
                        "дом нашёл",
                        стало.ступень().слово,
                        "",
                        1,
                        "",
                        String.format(Locale.ROOT, "%.0f%%%s, у %s", стало.вероятность() * 100.0, стало.ночует() ? ", ты тут ночуешь" : "", где)
                    );
            } else if (!было.тамЖе(стало)) {
                who.diary()
                    .write(
                        сейчас,
                        "дом переезд",
                        стало.ступень().слово,
                        "",
                        1,
                        "",
                        String.format(Locale.ROOT, "%.0f%%%s, у %s", стало.вероятность() * 100.0, стало.ночует() ? ", ты тут ночуешь" : "", где)
                    );
            } else {
                who.diary()
                    .write(
                        сейчас,
                        "дом ступень",
                        было.ступень().слово + " → " + стало.ступень().слово,
                        "",
                        1,
                        "",
                        String.format(Locale.ROOT, "%.0f%%, у %s", стало.вероятность() * 100.0, где)
                    );
            }
        }
    }

    public void save(CompoundTag tag) {
        tag.putInt("ДомНочей", this.ночей);
        tag.putDouble("ДомДругойX", this.другойX);
        tag.putDouble("ДомДругойZ", this.другойZ);
        tag.putLong("ДомДень", this.день);
        tag.putBoolean("ДомРучной", this.ручной);
        if (!Double.isNaN(this.спросилX) && !Double.isNaN(this.спросилZ)) {
            tag.putDouble("ДомСпросилX", this.спросилX);
            tag.putDouble("ДомСпросилZ", this.спросилZ);
        }
        if (this.дом != null) {
            tag.put("Дом", сохранитьДом(this.дом));
        }
        if (this.времянка != null) {
            tag.put("Времянка", сохранитьДом(this.времянка));
        }
        if (!this.старые.isEmpty()) {
            ListTag список = new ListTag();
            for (HomeMemory.СтарыйДом ст : this.старые) {
                CompoundTag э = new CompoundTag();
                э.putDouble("x", ст.x());
                э.putDouble("z", ст.z());
                э.putLong("с", ст.с());
                список.add(э);
            }
            tag.put("СтарыеДома", список);
        }
    }

    private static CompoundTag сохранитьДом(HomeMemory.Дом дм) {
        CompoundTag д = new CompoundTag();
        д.putDouble("x", дм.x());
        д.putDouble("z", дм.z());
        д.putInt("низ", дм.низ());
        д.putInt("верх", дм.верх());
        д.put("углыX", new IntArrayTag(биты(дм.углыX())));
        д.put("углыZ", new IntArrayTag(биты(дм.углыZ())));
        д.putString("ступень", дм.ступень().name());
        д.putDouble("вероятность", дм.вероятность());
        д.putBoolean("ночует", дм.ночует());
        д.putLong("с", дм.с());
        if (дм.чей() != null) {
            д.putUUID("чей", дм.чей());
        }
        return д;
    }

    private static HomeMemory.Дом загрузитьДом(CompoundTag д) {
        HomeGuess.Ступень ступень;
        try {
            ступень = HomeGuess.Ступень.valueOf(д.getString("ступень"));
        } catch (IllegalArgumentException беда) {
            ступень = HomeGuess.Ступень.ПОСТРОЙКА;
        }
        return new HomeMemory.Дом(
            д.getDouble("x"),
            д.getDouble("z"),
            д.getInt("низ"),
            д.getInt("верх"),
            числа(д.getIntArray("углыX")),
            числа(д.getIntArray("углыZ")),
            ступень,
            д.getDouble("вероятность"),
            д.getBoolean("ночует"),
            д.getLong("с"),
            д.hasUUID("чей") ? д.getUUID("чей") : null
        );
    }

    public void load(CompoundTag tag) {
        this.дом = null;
        this.ждёт = null;
        this.времянка = null;
        this.старые.clear();
        this.вопрос = HomeMemory.Вопрос.НЕТ;
        this.кандидат = null;
        this.ночей = tag.getInt("ДомНочей");
        this.другойX = tag.getDouble("ДомДругойX");
        this.другойZ = tag.getDouble("ДомДругойZ");
        this.день = tag.contains("ДомДень") ? tag.getLong("ДомДень") : -1L;
        this.ручной = tag.getBoolean("ДомРучной");
        this.спросилX = tag.contains("ДомСпросилX") ? tag.getDouble("ДомСпросилX") : Double.NaN;
        this.спросилZ = tag.contains("ДомСпросилZ") ? tag.getDouble("ДомСпросилZ") : Double.NaN;
        if (tag.contains("Дом")) {
            this.дом = загрузитьДом(tag.getCompound("Дом"));
        }
        if (tag.contains("Времянка")) {
            this.времянка = загрузитьДом(tag.getCompound("Времянка"));
        }
        if (tag.contains("СтарыеДома", Tag.TAG_LIST)) {
            ListTag список = tag.getList("СтарыеДома", Tag.TAG_COMPOUND);
            for (int i = 0; i < список.size() && this.старые.size() < МАКС_СТАРЫХ; i++) {
                CompoundTag э = список.getCompound(i);
                this.старые.add(new HomeMemory.СтарыйДом(э.getDouble("x"), э.getDouble("z"), э.getLong("с")));
            }
        }
    }

    public static float[] вФлоаты(double[] a) {
        float[] b = new float[a.length];

        for (int i = 0; i < a.length; i++) {
            b[i] = (float)a[i];
        }

        return b;
    }

    private static int[] биты(float[] a) {
        int[] b = new int[a.length];

        for (int i = 0; i < a.length; i++) {
            b[i] = Float.floatToIntBits(a[i]);
        }

        return b;
    }

    private static float[] числа(int[] b) {
        float[] a = new float[b.length];

        for (int i = 0; i < b.length; i++) {
            a[i] = Float.intBitsToFloat(b[i]);
        }

        return a;
    }

    static {
        Diary.класс("дом нашёл", Diary.Класс.ВПЕЧАТЛЕНИЯ);
        Diary.класс("дом переезд", Diary.Класс.ВПЕЧАТЛЕНИЯ);
        Diary.класс("дом ступень", Diary.Класс.ВПЕЧАТЛЕНИЯ);
    }

    private void архивировать(HomeMemory.Дом бывший, long сейчас) {
        if (бывший == null) {
            return;
        }
        this.убратьИзСтарых(бывший);
        this.старые.add(new HomeMemory.СтарыйДом(бывший.x(), бывший.z(), сейчас));
        while (this.старые.size() > МАКС_СТАРЫХ) {
            this.старые.remove(0);
        }
    }

    private void убратьИзСтарых(HomeMemory.Дом место) {
        if (место != null) {
            this.старые.removeIf(ст -> Math.hypot(ст.x() - место.x(), ст.z() - место.z()) <= СТАРЫЙ_РАДИУС);
        }
    }

    private boolean вСтаромДоме(double x, double z) {
        for (HomeMemory.СтарыйДом ст : this.старые) {
            if (Math.hypot(ст.x() - x, ст.z() - z) <= СТАРЫЙ_РАДИУС) {
                return true;
            }
        }
        return false;
    }

    private boolean вСтаромДоме(HomeGuess.Оценка о) {
        double cx = 0.0;
        double cz = 0.0;
        int n = о.зона().x().length;
        if (n == 0) {
            return false;
        }
        for (int i = 0; i < n; i++) {
            cx += о.зона().x()[i] / n;
            cz += о.зона().z()[i] / n;
        }
        return this.вСтаромДоме(cx, cz);
    }

    private static boolean блокБазы(BlockState state) {
        Block b = state.getBlock();
        return b == Blocks.CRAFTING_TABLE
            || b instanceof ChestBlock
            || b instanceof BarrelBlock
            || b instanceof AbstractFurnaceBlock
            || b instanceof BedBlock;
    }

    private static boolean блокЯкорь(BlockState state) {
        Block b = state.getBlock();
        return b instanceof ChestBlock
            || b instanceof BarrelBlock
            || b instanceof BedBlock;
    }

    public static HomeMemory.Дом зонаКластера(
        ServerLevel мир, BlockPos центр, UUID чей, long сейчас, HomeGuess.Ступень ступень, double вероятность
    ) {
        int minX = центр.getX();
        int maxX = центр.getX();
        int minY = центр.getY();
        int maxY = центр.getY();
        int minZ = центр.getZ();
        int maxZ = центр.getZ();

        for (BlockPos p : BlockPos.betweenClosed(
            центр.getX() - 24, центр.getY() - 6, центр.getZ() - 24,
            центр.getX() + 24, центр.getY() + 8, центр.getZ() + 24
        )) {
            if (мир.isLoaded(p) && блокБазы(мир.getBlockState(p))) {
                if (p.getX() < minX) minX = p.getX();
                if (p.getX() > maxX) maxX = p.getX();
                if (p.getY() < minY) minY = p.getY();
                if (p.getY() > maxY) maxY = p.getY();
                if (p.getZ() < minZ) minZ = p.getZ();
                if (p.getZ() > maxZ) maxZ = p.getZ();
            }
        }

        double cx = (minX + maxX + 1) * 0.5;
        double cz = (minZ + maxZ + 1) * 0.5;
        float x0 = (float)Math.max(центр.getX() - 28, Math.min(центр.getX() - ЛАГЕРЬ_ПОЛУШИРИНА, minX - 6));
        float x1 = (float)Math.min(центр.getX() + 29, Math.max(центр.getX() + 1 + ЛАГЕРЬ_ПОЛУШИРИНА, maxX + 7));
        float z0 = (float)Math.max(центр.getZ() - 28, Math.min(центр.getZ() - ЛАГЕРЬ_ПОЛУШИРИНА, minZ - 6));
        float z1 = (float)Math.min(центр.getZ() + 29, Math.max(центр.getZ() + 1 + ЛАГЕРЬ_ПОЛУШИРИНА, maxZ + 7));
        return new HomeMemory.Дом(
            cx,
            cz,
            minY - 2,
            maxY + 6,
            new float[]{x0, x1, x1, x0},
            new float[]{z0, z0, z1, z1},
            ступень,
            вероятность,
            false,
            сейчас,
            чей
        );
    }

    private void проверитьПереезд(BoryaEntity who, ServerPlayer игрок, List<HomeGuess.Оценка> рядом, long сейчас) {
        if (this.дом == null || this.вопрос(сейчас) != HomeMemory.Вопрос.НЕТ) {
            return;
        }
        for (HomeGuess.Оценка о : рядом) {
            if (!о.есть(HomeGuess.Улика.КОРОБКА) || о.ступень().ordinal() < HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal()) {
                continue;
            }
            if (this.тот(this.дом, о)) {
                continue;
            }
            HomeMemory.Дом новый = this.какДом(о, игрок, сейчас);
            if (Math.hypot(новый.x() - this.дом.x(), новый.z() - this.дом.z()) <= 32.0) {
                continue;
            }
            boolean серьёзно = о.есть(HomeGuess.Улика.НОЧУЕТ) || this.ночей >= 2;
            if (!серьёзно) {
                continue;
            }
            if (!Double.isNaN(this.спросилX) && Math.hypot(новый.x() - this.спросилX, новый.z() - this.спросилZ) <= 20.0) {
                continue;
            }
            this.вопрос = HomeMemory.Вопрос.ПЕРЕЕЗД;
            this.кандидат = новый;
            this.вопросДо = сейчас + 1200L;
            this.спросилX = новый.x();
            this.спросилZ = новый.z();
            who.bubble().сказать("Ого, мы переезжаем? Или это просто времянка?");
            return;
        }
    }

    private void проверитьВремянку(BoryaEntity who, ServerPlayer игрок, List<HomeGuess.Оценка> рядом, long сейчас) {
        ServerLevel мир = игрок.serverLevel();
        if (!ДругойМир.верхний(мир)) {
            return;
        }
        if (this.времянка != null && this.дом != null
            && Math.hypot(this.времянка.x() - this.дом.x(), this.времянка.z() - this.дом.z()) <= 20.0) {
            this.времянка = null;
            this.времянкаПуста = 0;
        }

        if (this.времянка != null && this.видно(this.времянка, игрок)) {
            int cx = (int)Math.floor(this.времянка.x());
            int cz = (int)Math.floor(this.времянка.z());
            boolean живо = false;
            for (BlockPos p : BlockPos.betweenClosed(cx - 14, this.времянка.низ(), cz - 14, cx + 14, this.времянка.верх(), cz + 14)) {
                if (мир.isLoaded(p) && блокБазы(мир.getBlockState(p))) {
                    живо = true;
                    break;
                }
            }
            if (живо) {
                this.времянкаПуста = 0;
            } else if (++this.времянкаПуста >= 2) {
                this.времянка = null;
                this.времянкаПуста = 0;
                who.bubble().сказать("Сворачиваем лагерь? Понял.");
            }
        }

        Placed поставлено = Placed.of(мир);
        BlockPos центрИгрока = игрок.blockPosition();
        BlockPos верстак = null;
        double ближе = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(
            центрИгрока.getX() - 16, центрИгрока.getY() - 4, центрИгрока.getZ() - 16,
            центрИгрока.getX() + 16, центрИгрока.getY() + 6, центрИгрока.getZ() + 16
        )) {
            if (мир.isLoaded(p) && мир.getBlockState(p).is(Blocks.CRAFTING_TABLE) && поставлено.есть(p)) {
                double d = p.distSqr(центрИгрока);
                if (d < ближе) {
                    ближе = d;
                    верстак = p.immutable();
                }
            }
        }

        if (верстак == null) {
            this.ждётВремянку = null;
            return;
        }

        double vx = верстак.getX() + 0.5;
        double vz = верстак.getZ() + 0.5;
        if (this.вСтаромДоме(vx, vz)) {
            this.ждётВремянку = null;
            return;
        }
        if (this.дом != null && Math.hypot(vx - this.дом.x(), vz - this.дом.z()) <= ВРЕМЯНКА_ОТ_ДОМА) {
            this.ждётВремянку = null;
            return;
        }
        if (this.времянка != null && Math.hypot(vx - this.времянка.x(), vz - this.времянка.z()) <= 24.0) {
            this.времянка = зонаКластера(мир, верстак, игрок.getUUID(), this.времянка.с(), HomeGuess.Ступень.ВРЕМЯНКА, 0.5);
            this.ждётВремянку = null;
            return;
        }
        for (HomeGuess.Оценка о : рядом) {
            if (о.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal() && HomeGuess.внутри(о.зона(), vx, vz)) {
                this.ждётВремянку = null;
                return;
            }
        }

        boolean естьЯкорь = false;
        for (BlockPos p : BlockPos.betweenClosed(
            верстак.getX() - 10, верстак.getY() - 3, верстак.getZ() - 10,
            верстак.getX() + 10, верстак.getY() + 4, верстак.getZ() + 10
        )) {
            if (мир.isLoaded(p) && поставлено.есть(p) && блокЯкорь(мир.getBlockState(p))) {
                естьЯкорь = true;
                break;
            }
        }
        BlockPos кровать = игрок.getRespawnDimension() == мир.dimension() ? игрок.getRespawnPosition() : null;
        boolean спитРядом = кровать != null && кровать.distSqr(верстак) <= 100.0;
        if (!естьЯкорь && !спитРядом) {
            this.ждётВремянку = null;
            return;
        }

        if (this.ждётВремянку == null || this.ждётВремянку.distSqr(верстак) > 64.0) {
            this.ждётВремянку = верстак;
            return;
        }

        this.ждётВремянку = null;
        this.времянкаПуста = 0;
        HomeMemory.Дом былаВремянка = this.времянка;
        HomeMemory.Дом новаяВремянка = зонаКластера(мир, верстак, игрок.getUUID(), сейчас, HomeGuess.Ступень.ВРЕМЯНКА, 0.5);
        this.времянка = новаяВремянка;
        if (this.дом == null) {
            if (былаВремянка == null) {
                this.вопрос = HomeMemory.Вопрос.ЛАГЕРЬ;
                this.кандидат = новаяВремянка;
                this.вопросДо = сейчас + 900L;
                who.bubble().сказать("О, лагерь разбили? Мы тут надолго или так, перекантоваться?");
            } else {
                who.bubble().сказать("Ладно, перенесли лагерь сюда.");
            }
        } else if (былаВремянка != null) {
            who.bubble().сказать("Перебираемся? Старую времянку забыл, теперь лагерь тут.");
        } else {
            who.bubble().сказать("Ага, тут временный лагерь. А главный дом я помню.");
        }
    }

    private void проверитьСтарыйДом(BoryaEntity who, ServerPlayer игрок, long сейчас) {
        if (this.старые.isEmpty() || сейчас < this.ностальгияДо) {
            return;
        }
        for (HomeMemory.СтарыйДом ст : this.старые) {
            if (Math.hypot(игрок.getX() - ст.x(), игрок.getZ() - ст.z()) <= 16.0) {
                this.ностальгияДо = сейчас + 12000L;
                who.bubble().сказать(ФРАЗЫ_СТАРЫЙ[who.getRandom().nextInt(ФРАЗЫ_СТАРЫЙ.length)]);
                return;
            }
        }
    }

    public void включитьТочку(BlockPos p) {
        HomeMemory.Дом д = this.дом();
        if (д == null || BoryaBed.вДоме(д, p)) {
            return;
        }
        float minX = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float minZ = Float.POSITIVE_INFINITY;
        float maxZ = Float.NEGATIVE_INFINITY;
        for (float v : д.углыX()) {
            if (v < minX) minX = v;
            if (v > maxX) maxX = v;
        }
        for (float v : д.углыZ()) {
            if (v < minZ) minZ = v;
            if (v > maxZ) maxZ = v;
        }
        if (!Float.isFinite(minX) || !Float.isFinite(minZ)) {
            minX = (float)(д.x() - ЛАГЕРЬ_ПОЛУШИРИНА);
            maxX = (float)(д.x() + ЛАГЕРЬ_ПОЛУШИРИНА);
            minZ = (float)(д.z() - ЛАГЕРЬ_ПОЛУШИРИНА);
            maxZ = (float)(д.z() + ЛАГЕРЬ_ПОЛУШИРИНА);
        }
        float x0 = Math.min(minX, p.getX() - 4.0F);
        float x1 = Math.max(maxX, p.getX() + 5.0F);
        float z0 = Math.min(minZ, p.getZ() - 4.0F);
        float z1 = Math.max(maxZ, p.getZ() + 5.0F);
        HomeMemory.Дом расширен = new HomeMemory.Дом(
            д.x(),
            д.z(),
            Math.min(д.низ(), p.getY() - 2),
            Math.max(д.верх(), p.getY() + 4),
            new float[]{x0, x1, x1, x0},
            new float[]{z0, z0, z1, z1},
            д.ступень(),
            д.вероятность(),
            д.ночует(),
            д.с(),
            д.чей()
        );
        if (д == this.времянка) {
            this.времянка = расширен;
        } else {
            this.дом = расширен;
        }
    }

    public enum Вопрос {
        НЕТ,
        ЛАГЕРЬ,
        ПЕРЕЕЗД
    }

    public record СтарыйДом(double x, double z, long с) {
    }

    public record Дом(
        double x, double z, int низ, int верх, float[] углыX, float[] углыZ, HomeGuess.Ступень ступень, double вероятность, boolean ночует, long с, UUID чей
    ) {
        boolean тамЖе(HomeMemory.Дом другой) {
            return другой != null && Math.hypot(this.x - другой.x, this.z - другой.z) <= 3.0;
        }
    }
}
