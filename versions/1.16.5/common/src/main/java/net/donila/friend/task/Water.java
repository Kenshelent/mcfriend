/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Move;
import net.donila.friend.move.Terrain;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.talk.Sounds;
import net.donila.friend.task.Afar;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Foe;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.donila.friend.task.Тушится;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import java.util.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class Water {
    static final int ГЛЯДИТ = 20;
    static final int ПАУЗА_МИН = 40;
    static final int ПАУЗА_МАКС = 60;
    static final int ЖДЁТ_ВОДЫ = 200;
    static final double ГЛУБЖЕ = 0.3;
    static final int ВЫДЕРЖКА = 5;
    static final int ВЫЛЕЗ = 20;
    static final float ЗЛИТСЯ = 2.0f;
    static final int НЕДОВОЛЕН = 200;
    static final int ОТПУСКАЕТ = 100;
    static final int ЗАПАС = 60;
    static final double РЯДОМ = 5.0;
    static final double ПОДОЙТИ = 10.0;
    static final int ПОГЛЯДЕТЬ = 10;
    static final int ЖДЁТ_ДЕЛА = 60;
    static final int ВСТАТЬ = 30;
    static final double У_СЕРЕДИНЫ = 0.5;
    static final double НА_КЛЕТКЕ = 0.9;
    static final int УРОВНЕЙ = 15;
    static final int МОКРОТА = 300;
    static final double КАПЕЛЬ_НА_1 = 2.0;
    static final double КАПЕЛЬ_НА_15 = 80.0;
    static final double РОСТ = 2.0;
    static final double РОСТ_ПРИСЕВ = 1.75;
    static final double ПОД_МАКУШКОЙ = 0.1;
    public static final String МЯЛСЯ = "мялся у воды";
    public static final String ПОЛЕЗ = "полез в воду";
    public static final String УПАЛ = "упал в воду";
    public static final String СПАСАЛСЯ = "прыгнул в воду от огня";
    public static final String ВЫЛЕЗ_ИЗ_ВОДЫ = "вылез из воды";
    private long мнётсяС = -1L;
    private Vec3d наВоду;
    private Lines.Фраза передВодой;
    private boolean сказал;
    private long ждётВодыДо = -1L;
    private boolean вВоде;
    private int мокроТиков;
    private int сухоТиков;
    private boolean спасался;
    private boolean бежал;
    private boolean отЖара;
    private long вылезС = -1L;
    private int мокрота;
    private boolean льёт;
    private boolean подДождём;
    private long лицоДо = -1L;
    private long тик;
    private boolean скажетВылез;
    private PlayerEntity столкнул;
    static final long СТОЛКНУЛ_ТИКОВ = 40L;
    static final long ДУЕТСЯ_ЗА_ВОДУ = 1200L;
    private Берег берег = Берег.НЕТ;
    private long берегС;
    private PlayerEntity ты;
    private Lines.Фраза вылезФраза;
    private String какНаБерегу = "";
    private int вылезСказал;
    private boolean держуНаБерегу;
    private double намокДо;
    private double капнуть;
    private int капель;
    private double каплиДо;
    private Lines.Фраза говорит;
    private int кусок = -1;
    private int взгляд = 0;
    private int заминок;
    private int плюхов;
    private int фраз;
    private String последний = "";

    public boolean постоять(BoryaEntity who, Move move) {
        long сейчас = who.getEntityWorld().getTime();
        if (this.берег == Берег.СМОТРИТ || this.берег == Берег.ГОВОРИТ) {
            if (!this.держуНаБерегу) {
                Vec3d середина = Vec3d.ofBottomCenter((Vec3i)move.from());
                double доСередины = Math.hypot(who.getX() - середина.x, who.getZ() - середина.z);
                boolean прыжок = move.kind() == Move.Kind.JUMP || move.kind() == Move.Kind.DROP;
                this.держуНаБерегу = доСередины <= 0.5 || прыжок && who.isOnGround() && доСередины <= 0.9;
            }
            return this.держуНаБерегу;
        }
        if (this.мнётсяС >= 0L) {
            if (Water.входит(who, move) && !this.пораИдти(who, сейчас)) {
                return true;
            }
            this.хватит(who, Water.входит(who, move) ? "пошёл в воду" : "дорога увела от воды");
            return false;
        }
        if (!Water.входит(who, move) || who.isTouchingWater()) {
            return false;
        }
        if (who.tasks().current() instanceof Foe) {
            return false;
        }
        if (who.tasks().current() instanceof Тушится) {
            return false;
        }
        if (!who.said().можно(Lines.ПЕРЕД_ВОДОЙ, сейчас)) {
            return false;
        }
        this.мяться(who, move, сейчас);
        return true;
    }

    static boolean входит(BoryaEntity who, Move move) {
        return !Terrain.wet((BlockView)who.getEntityWorld(), move.from()) && !Terrain.pocket((BlockView)who.getEntityWorld(), move.from()) && Terrain.wet((BlockView)who.getEntityWorld(), move.to());
    }

    private boolean пораИдти(BoryaEntity who, long сейчас) {
        long стоит = сейчас - this.мнётсяС;
        if (стоит < 40L) {
            return false;
        }
        return стоит >= 60L || this.сказал && !who.bubble().моя(this);
    }

    private void мяться(BoryaEntity who, Move move, long сейчас) {
        this.мнётсяС = сейчас;
        this.сказал = false;
        this.ждётВодыДо = сейчас + 60L + 200L;
        this.наВоду = Vec3d.ofCenter((Vec3i)move.to());
        ++this.заминок;
        who.said().было(Lines.ПЕРЕД_ВОДОЙ, сейчас);
        this.передВодой = Lines.про(Lines.ПЕРЕД_ВОДОЙ, (Entity)who, who.met(), who.getEntityWorld().random);
        who.eyes().смотреть(this.наВоду, false);
        int тиков = Math.max(40, 20 + Math.round(this.передВодой.держать(0) * 20.0f));
        this.лицо(who, this.передВодой.взглядНачала(), (float)тиков / 20.0f);
        McFriend.LOGGER.info("Боря: вода — мнусь у края {}, впереди вода {}", move.from().toShortString(), move.to().toShortString());
    }

    private void хватит(BoryaEntity who, String почему) {
        McFriend.LOGGER.info("Боря: вода — мялся {} тиков, {}", (who.getEntityWorld().getTime() - this.мнётсяС), почему);
        if (!this.сказал) {
            who.eyes().погасить(this.взгляд);
            this.записать(who, МЯЛСЯ, "молча — " + почему, "дорога легла через воду", who.getEntityWorld().getTime());
        }
        if (this.наВоду != null && this.наВоду.equals(who.eyes().точка())) {
            who.eyes().отпустить();
        }
        this.мнётсяС = -1L;
        this.наВоду = null;
    }

    public void tick(BoryaEntity who) {
        long сейчас;
        this.тик = сейчас = who.getEntityWorld().getTime();
        if (this.мнётсяС >= 0L) {
            if (!who.стоит() && !who.pondering()) {
                this.хватит(who, "дорогу бросили");
            } else if (!this.сказал && сейчас - this.мнётсяС >= 20L) {
                this.сказатьПередВодой(who, сейчас);
            }
        }
        if (who.погиб() || who.вОбмороке()) {
            if (this.вВоде || this.берег != Берег.НЕТ) {
                this.вВоде = false;
                this.мокроТиков = 0;
                this.сухоТиков = 0;
                this.скажетВылез = false;
                this.забытьБерег();
            }
            this.мокнуть(who);
            who.eyes().состояние(false);
            return;
        }
        this.лицоПоКуску(who);
        this.вода(who, сейчас);
        this.мокнуть(who);
        if (!who.isSleeping()) {
            this.капать(who, сейчас);
        }
        this.наБерегу(who, сейчас);
        who.eyes().состояние(this.мокрый());
        this.недоволен(who, сейчас);
    }

    private void сказатьПередВодой(BoryaEntity who, long сейчас) {
        this.сказал = true;
        if (this.передВодой.пусто()) {
            Sounds.голосом((Entity)who, this.передВодой.голос());
            this.записать(who, МЯЛСЯ, "молча — фраз нет", "дорога легла через воду", сейчас);
            return;
        }
        this.сказать(who, this.передВодой, Lines.ПЕРЕД_ВОДОЙ, МЯЛСЯ, "дорога легла через воду", сейчас);
    }

    private void вода(BoryaEntity who, long сейчас) {
        boolean мокро = who.getFluidHeight(FluidTags.WATER) > 0.3;
        boolean бежит = who.fleeing();
        if (бежит && !this.бежал) {
            this.отЖара = Heat.of((BlockView)who.getEntityWorld()).body(who.getBlockPos()) < 5;
        }
        this.бежал = бежит;
        if (this.вВоде) {
            int n = this.сухоТиков = мокро ? 0 : this.сухоТиков + 1;
            if (this.сухоТиков == 1) {
                this.вылезС = сейчас;
            }
            if (this.сухоТиков >= 20) {
                this.вВоде = false;
                this.мокроТиков = 0;
                this.вылез(who, сейчас);
            }
            return;
        }
        if (!мокро) {
            this.мокроТиков = 0;
            if (!who.isTouchingWater()) {
                this.спасался = бежит && this.отЖара || who.tasks().current() instanceof Тушится;
            }
            return;
        }
        if (++this.мокроТиков < 5 && сейчас > this.ждётВодыДо) {
            return;
        }
        this.вВоде = true;
        this.сухоТиков = 0;
        this.плюхнулся(who, сейчас);
    }

    private void плюхнулся(BoryaEntity who, long сейчас) {
        boolean айВРеплике;
        String почему;
        HomeIdle дома;
        ++this.плюхов;
        boolean послеЗаминки = сейчас <= this.ждётВодыДо;
        this.ждётВодыДо = -1L;
        Task дело = who.tasks().current();
        if (дело instanceof NothingToDo || дело instanceof Afar || дело instanceof HomeIdle && (дома = (HomeIdle)дело).живёт()) {
            who.tasks().прервать(who, "плюхнулся в воду");
        }
        this.скажетВылез = false;
        boolean сам = послеЗаминки || !who.getRoute().isEmpty() && !who.fleeing();
        String событие = сам ? ПОЛЕЗ : УПАЛ;
        String string = почему = сам ? "дорога легла через воду" : "не сам: провалился или столкнули";
        if (this.спасался) {
            Sounds.ай((Entity)who);
            this.последний = "спасался";
            this.записать(who, СПАСАЛСЯ, "одно «ай»", "огонь рядом", сейчас);
            McFriend.LOGGER.info("Боря: вода — плюхнулся, спасаясь от жара: одно «ай»");
            return;
        }
        if (Tiredness.безСил(who) && Remark.сказать(who, Lines.В_ВОДЕ_БЕЗ_СИЛ, null)) {
            this.последний = "без сил";
            this.записать(who, событие, "«сил плыть нет»", почему, сейчас);
            McFriend.LOGGER.info("Боря: вода — плюхнулся без сил: «сил плыть нет»");
            return;
        }
        PlayerEntity толкнул = who.толкнул(40L);
        if (толкнул != null) {
            Sounds.ай((Entity)who);
            this.лицо(who, 11, 2.0f);
            this.последний = "столкнул";
            this.скажетВылез = true;
            this.столкнул = толкнул;
            this.записать(who, УПАЛ, "«ай» и злость", "столкнул " + толкнул.getName().getString() + ": удар или толчок не раньше 2 с", сейчас);
            McFriend.LOGGER.info("Боря: вода — меня столкнул {}: «ай» и злость, вылезу — скажу", толкнул.getName().getString());
            return;
        }
        if (!послеЗаминки) {
            if (!who.said().можно(Lines.ПЕРЕД_ВОДОЙ, сейчас)) {
                Sounds.ай((Entity)who);
                this.последний = "перерыв";
                this.записать(who, событие, "молча, одно «ай» — пяти минут не прошло", почему, сейчас);
                McFriend.LOGGER.info("Боря: вода — плюхнулся, пяти минут не прошло: одно «ай»");
                return;
            }
            who.said().было(Lines.ПЕРЕД_ВОДОЙ, сейчас);
        }
        this.последний = "злится";
        this.скажетВылез = true;
        Lines.Фраза ф = Lines.про(Lines.ПЛЮХ, (Entity)who, who.met(), who.getEntityWorld().random, Set.of(послеЗаминки ? "нарочно" : "случайно"));
        boolean bl = айВРеплике = !ф.пусто() && ф.куски().get(0).пауза() == 0 && "урон".equals(ф.куски().get(0).голос());
        if (!айВРеплике) {
            Sounds.ай((Entity)who);
        }
        this.лицо(who, ф.взглядНачала(), ф.пусто() ? 2.0f : ф.держать(0));
        if (ф.пусто()) {
            this.записать(who, событие, "«ай» и обида, молча — фраз нет", почему, сейчас);
            McFriend.LOGGER.info("Боря: вода — плюхнулся: «ай» и злость, фраз в water_in.md нет");
            return;
        }
        this.сказать(who, ф, Lines.ПЛЮХ, событие, почему, сейчас);
    }

    private void вылез(BoryaEntity who, long сейчас) {
        double даль;
        if (!this.скажетВылез) {
            this.записать(who, ВЫЛЕЗ_ИЗ_ВОДЫ, "молча — заходил без слов", "вылез мокрым", сейчас);
            return;
        }
        this.скажетВылез = false;
        Lines.Фраза ф = Lines.про(this.столкнул != null ? Lines.ВОДА_СТОЛКНУЛ : Lines.ВЫЛЕЗ, (Entity)who, who.met(), who.getEntityWorld().random);
        if (ф.пусто()) {
            this.столкнул = null;
            this.записать(who, ВЫЛЕЗ_ИЗ_ВОДЫ, "молча — фраз нет", "вылез мокрым", сейчас);
            return;
        }
        PlayerEntity ты = this.столкнул != null && this.столкнул.isAlive() && this.столкнул.getEntityWorld() == who.getEntityWorld() ? this.столкнул : Boom.игрок(who);
        double d = даль = ты == null ? Double.MAX_VALUE : (double)who.distanceTo((Entity)ты);
        if (даль <= 5.0 || даль <= 10.0 && who.ordered()) {
            this.сказатьНаБерегу(who, ф, ты, "встал рядом с тобой");
            return;
        }
        if (даль <= 10.0) {
            this.берег = Берег.ЖДЁТ_ПОДОЙТИ;
            this.берегС = сейчас;
            this.ты = ты;
            this.вылезФраза = ф;
            return;
        }
        this.сказатьВылез(who, ф, "на ходу — тебя рядом нет", сейчас);
    }

    public void сказатьНаБерегу(BoryaEntity who, Lines.Фраза ф, PlayerEntity ты, String как) {
        if (ф == null || ф.пусто()) {
            return;
        }
        if (ты == null) {
            this.сказатьВылез(who, ф, "на ходу — тебя рядом нет", who.getEntityWorld().getTime());
            return;
        }
        this.берег = Берег.СМОТРИТ;
        this.берегС = who.getEntityWorld().getTime();
        this.ты = ты;
        this.вылезФраза = ф;
        this.какНаБерегу = как;
        who.eyes().смотреть((Entity)ты);
    }

    private void сказатьВылез(BoryaEntity who, Lines.Фраза ф, String как, long сейчас) {
        ++this.вылезСказал;
        PlayerEntity столкнул = this.столкнул;
        this.сказать(who, ф, столкнул != null ? Lines.ВОДА_СТОЛКНУЛ : Lines.ВЫЛЕЗ, ВЫЛЕЗ_ИЗ_ВОДЫ, "вылез из воды — " + как, сейчас);
        if (столкнул != null) {
            this.столкнул = null;
            who.обиделсяЗаВоду(сейчас + 1200L);
            who.дуться(столкнул, сейчас + 1200L);
            McFriend.LOGGER.info("Боря: вода — {} меня столкнул: минуту злюсь и дуюсь", столкнул.getName().getString());
        }
    }

    private void наБерегу(BoryaEntity who, long сейчас) {
        switch (this.берег.ordinal()) {
            case 1: {
                boolean встал;
                who.eyes().смотреть((Entity)this.ты);
                long прошло = сейчас - this.берегС;
                boolean bl = встал = who.стоит() || who.getRoute().isEmpty();
                if (!who.eyes().наЦели() && прошло < 10L || !встал && прошло < 30L) break;
                this.сказатьВылез(who, this.вылезФраза, this.какНаБерегу, сейчас);
                this.берег = Берег.ГОВОРИТ;
                break;
            }
            case 2: {
                if (who.bubble().моя(this)) {
                    who.eyes().смотреть((Entity)this.ты);
                    return;
                }
                if (this.ты != null && who.eyes().кто() == this.ты) {
                    who.eyes().отпустить();
                }
                this.забытьБерег();
                break;
            }
            case 3: {
                if (сейчас - this.берегС <= 60L) break;
                this.сказатьВылез(who, this.вылезФраза, "на ходу — подойти не вышло", сейчас);
                this.забытьБерег();
                break;
            }
        }
    }

    private void забытьБерег() {
        this.берег = Берег.НЕТ;
        this.ты = null;
        this.вылезФраза = null;
        this.держуНаБерегу = false;
    }

    public boolean ждётПодойти() {
        return this.берег == Берег.ЖДЁТ_ПОДОЙТИ;
    }

    public PlayerEntity кому() {
        return this.ты;
    }

    public Lines.Фраза взятьПодойти() {
        Lines.Фраза ф = this.вылезФраза;
        this.забытьБерег();
        return ф;
    }

    private void капать(BoryaEntity who, long сейчас) {
        World world;
        int уровень;
        double глубина = who.getFluidHeight(FluidTags.WATER);
        if (глубина > 0.3) {
            this.намокДо = Math.max(this.намокДо, who.isSwimming() ? 2.0 : Math.min(2.0, глубина));
            this.капнуть = 0.0;
            return;
        }
        if (this.подДождём) {
            this.намокДо = 2.0;
        }
        if ((уровень = this.уровень()) <= 0) {
            if (!this.мокрый()) {
                this.намокДо = 0.0;
            }
            return;
        }
        if (this.намокДо <= 0.0 || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld мир = (ServerWorld)world;
        double вСекунду = 2.0 * Math.pow(40.0, (double)(уровень - 1) / 14.0);
        this.капнуть += вСекунду / 20.0;
        while (this.капнуть >= 1.0) {
            this.капнуть -= 1.0;
            Vec3d где = Water.капля(who, this.намокДо);
            мир.spawnParticles((ParticleEffect)ParticleTypes.FALLING_WATER, где.x, где.y, где.z, 1, 0.0, 0.0, 0.0, 0.0);
            ++this.капель;
            this.каплиДо = Math.max(this.каплиДо, где.y - Math.min(who.prevY, who.getY()));
        }
    }

    private void мокнуть(BoryaEntity who) {
        boolean дождь;
        boolean вводе = who.getFluidHeight(FluidTags.WATER) > 0.3;
        Weather.Сводка погода = who.погода().сейчас();
        this.подДождём = дождь = погода.где() == Weather.Где.НА_НЁМ && погода.что() != Weather.Осадки.СНЕГ;
        boolean bl = this.льёт = this.вВоде || вводе || дождь;
        this.мокрота = вводе ? 300 : (дождь ? Math.min(300, this.мокрота + 1) : Math.max(0, this.мокрота - 1));
    }

    public int уровень() {
        return (this.мокрота + 19) / 20;
    }

    private static Vec3d капля(BoryaEntity who, double докуда) {
        double z;
        double x;
        double вглубь;
        double вбок;
        Random жребий = who.getEntityWorld().random;
        double доля = (who.isInSneakingPose() ? 1.75 : 2.0) / 2.0;
        double y = жребий.nextDouble() * Math.min(1.9 * доля, докуда * доля);
        if (y < 0.75 * доля) {
            вбок = 0.25;
            вглубь = 0.125;
        } else if (y < 1.5 * доля) {
            вбок = 0.4375;
            вглубь = 0.125;
        } else {
            вбок = 0.25;
            вглубь = 0.25;
        }
        double край = жребий.nextDouble() * 2.0 * ((вбок += 0.03) + (вглубь += 0.03));
        if (край < 2.0 * вбок) {
            x = край - вбок;
            z = жребий.nextBoolean() ? вглубь : -вглубь;
        } else {
            z = край - 2.0 * вбок - вглубь;
            x = жребий.nextBoolean() ? вбок : -вбок;
        }
        double поворот = Math.toRadians(who.bodyYaw);
        double впередX = -Math.sin(поворот);
        double впередZ = Math.cos(поворот);
        double вправоX = -Math.cos(поворот);
        double вправоZ = -Math.sin(поворот);
        return new Vec3d(who.prevX + вправоX * x + впередX * z, Math.min(who.prevY, who.getY()) + y, who.prevZ + вправоZ * x + впередZ * z);
    }

    public boolean занят(BoryaEntity who) {
        return this.мокрый() || this.мнётсяС >= 0L || this.берег != Берег.НЕТ || who.bubble().моя(this);
    }

    public boolean мокрый() {
        return this.вВоде || this.мокрота > 0;
    }

    private void недоволен(BoryaEntity who, long сейчас) {
        long держать;
        if (сейчас < who.обиделсяДо()) {
            return;
        }
        if (this.льёт) {
            держать = сейчас + 60L;
        } else if (this.мокрота > 100) {
            держать = сейчас + (long)this.мокрота - 100L;
        } else {
            return;
        }
        int идёт = who.eyes().выходкаСейчас();
        if (идёт == 0) {
            who.eyes().выходка(14, (float)(держать - сейчас) / 20.0f);
            this.лицоДо = держать;
            return;
        }
        if (идёт != 14) {
            return;
        }
        if (this.льёт ? this.лицоДо - сейчас < 20L : this.лицоДо < держать) {
            who.eyes().продлить(14, (float)(держать - сейчас) / 20.0f);
            this.лицоДо = держать;
        }
    }

    private void сказать(BoryaEntity who, Lines.Фраза ф, Identifier вид, String событие, String почему, long сейчас) {
        who.bubble().сказать(ф, this);
        who.met().встретил(вид);
        this.говорит = ф;
        this.кусок = -1;
        ++this.фраз;
        who.diary().write(сейчас, ф.тебе() ? "сказал игроку" : событие, "«" + ф.текст() + "»", "", 1, Water.дело(who), почему);
        McFriend.LOGGER.info("Боря: вода — «{}» ({})", ф.текст(), почему);
    }

    private void записать(BoryaEntity who, String событие, String что, String почему, long сейчас) {
        who.diary().write(сейчас, событие, что, "", 1, Water.дело(who), почему);
    }

    private static String дело(BoryaEntity who) {
        return who.ordered() ? "приказ человека" : who.tasks().now();
    }

    private void лицоПоКуску(BoryaEntity who) {
        int лицо;
        if (this.говорит == null) {
            return;
        }
        if (who.bubble().чья() != this) {
            this.говорит = null;
            return;
        }
        int сейчас = who.bubble().кусок();
        if (сейчас < 0 || сейчас == this.кусок) {
            return;
        }
        this.кусок = сейчас;
        if (сейчас < this.говорит.куски().size() && this.говорит.куски().get(сейчас).моргнуть()) {
            who.eyes().моргнутьСейчас();
        }
        if ((лицо = this.говорит.взглядКуска(сейчас)) != this.взгляд) {
            this.лицо(who, лицо, this.говорит.держать(сейчас));
        }
    }

    private void лицо(BoryaEntity who, int лицо, float секунд) {
        this.взгляд = лицо;
        if (лицо == 0) {
            return;
        }
        if (who.eyes().выходкаСейчас() == лицо) {
            who.eyes().продлить(лицо, секунд);
        } else {
            who.eyes().выходка(лицо, секунд);
        }
    }

    public boolean мнётся() {
        return this.мнётсяС >= 0L;
    }

    public boolean вВоде() {
        return this.вВоде;
    }

    public long вылез() {
        return this.вылезС;
    }

    public int вылезСказал() {
        return this.вылезСказал;
    }

    public int капель() {
        return this.капель;
    }

    public double каплиДо() {
        return this.каплиДо;
    }

    public double намокДо() {
        return this.намокДо;
    }

    public String наБерегу() {
        return this.берег.name();
    }

    public int заминок() {
        return this.заминок;
    }

    public int плюхов() {
        return this.плюхов;
    }

    public int фраз() {
        return this.фраз;
    }

    public String последний() {
        return this.последний;
    }

    static {
        Diary.класс(МЯЛСЯ, Diary.Класс.ВПЕЧАТЛЕНИЯ);
        Diary.класс(ПОЛЕЗ, Diary.Класс.ВПЕЧАТЛЕНИЯ);
        Diary.класс(УПАЛ, Diary.Класс.ОПАСНОСТЬ);
        Diary.класс(СПАСАЛСЯ, Diary.Класс.ОПАСНОСТЬ);
        Diary.класс(ВЫЛЕЗ_ИЗ_ВОДЫ, Diary.Класс.ВПЕЧАТЛЕНИЯ);
    }

    private static enum Берег {
        НЕТ,
        СМОТРИТ,
        ГОВОРИТ,
        ЖДЁТ_ПОДОЙТИ;

    }
}

