/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Task;
import net.donila.friend.task.ДоСундука;
import net.donila.friend.task.ИзРощиДомой;
import net.donila.friend.task.Посылка;
import net.donila.friend.task.Роща;
import net.donila.friend.task.Сажалка;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class СажаетРощу
implements Task {
    static final int RANK = 1;
    public static final String БЕРЁТ = "берёт саженцы из сундука";
    public static final String САЖАЕТ = "сажает рощу";
    public static final String ДОМОЙ = "идёт домой";
    static final int СМОТРЕТЬ_КАЖДЫЕ = 100;
    static final int ДОЙТИ = 2400;
    static final double ПРИШЁЛ = 8.0;
    private Шаг шаг = Шаг.ВЗЯТЬ;
    private BlockPos решено;
    private boolean кончил;
    private boolean назадНачат;
    private long смотрелВ = -4611686018427387904L;
    private int начал;
    private final ДоСундука сундук = new ДоСундука();
    private final Посылка посылка = new Посылка();
    private final Сажалка сажалка = new Сажалка();
    private final ИзРощиДомой домой = new ИзРощиДомой();
    private static final BlockPos СУНДУК_НЕ_НУЖЕН = new BlockPos(0, -10000, 0);

    @Override
    public String name() {
        return switch (this.шаг.ordinal()) {
            case 0 -> БЕРЁТ;
            case 3 -> "кладёт саженцы в сундук";
            case 4 -> ДОМОЙ;
            default -> САЖАЕТ;
        };
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld мир;
        block7: {
            block6: {
                if (who.tasks().current() == this) {
                    return !this.кончил;
                }
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block6;
                мир = (ServerWorld)world;
                if (Роща.свободен(who)) break block7;
            }
            return false;
        }
        long сейчас = мир.getTime();
        Роща роща = who.роща();
        if (сейчас - this.смотрелВ < 100L && !роща.держит(сейчас)) {
            return this.решено != null;
        }
        this.смотрелВ = сейчас;
        this.решено = null;
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || !роща.рядом(who) || !роща.пораСажать(мир, who)) {
            return false;
        }
        boolean изСундука = Роща.вСундуках(мир, дом) > 0 && роща.надо(мир) > Роща.клетокВМешке(who);
        this.решено = изСундука ? Роща.сундукССаженцами(мир, дом) : СУНДУК_НЕ_НУЖЕН;
        return this.решено != null;
    }

    private void пошёл(BoryaEntity who) {
        this.шаг = Шаг.ИДТИ;
        this.начал = who.age;
        this.посылка.сброс();
        Роща роща = who.роща();
        McFriend.LOGGER.info("Боря: роща — с собой {} саженцев, иду сажать в {}{}", new Object[]{Роща.вМешке(who), роща.середина().toShortString(), роща.досадить() ? " (досаживаю)" : ""});
        if (Роща.тыРядом(who) && who.запасБлоков().уСвоегоДома(who)) {
            Remark.сказать(who, Lines.РОЩА_ИДУ, this, роща.метки());
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.шаг = Шаг.ВЗЯТЬ;
        this.кончил = this.решено == null;
        this.назадНачат = false;
        this.начал = who.age;
        this.посылка.сброс();
        this.сажалка.сброс();
        who.роща().отпустить();
        if (!this.кончил) {
            if (this.решено == СУНДУК_НЕ_НУЖЕН) {
                this.пошёл(who);
            } else {
                this.сундук.начать(who, this.решено);
                McFriend.LOGGER.info("Боря: роща — беру саженцы из сундука {}, с собой {}", this.решено.toShortString(), Роща.вМешке(who));
            }
        }
        this.решено = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        World world;
        if (this.кончил || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld мир = (ServerWorld)world;
        Роща роща = who.роща();
        switch (this.шаг.ordinal()) {
            case 0: {
                ДоСундука.Итог итог = this.сундук.тик(мир, who, ящик -> Роща.взять(who, ящик, роща.надо(мир) - Роща.клетокВМешке(who)));
                if (итог == ДоСундука.Итог.ИДЁТ) {
                    return;
                }
                if (итог == ДоСундука.Итог.НЕ_ДОШЁЛ || Роща.вМешке(who) == 0) {
                    McFriend.LOGGER.info("Боря: роща — из сундука ничего не взял ({})", (итог == ДоСундука.Итог.ГОТОВО ? "пусто" : "не дошёл"));
                    this.кончил = true;
                    return;
                }
                this.пошёл(who);
                break;
            }
            case 1: {
                BlockPos ц = роща.середина();
                if (ц == null) {
                    this.назад();
                    return;
                }
                if (Math.hypot(who.getX() - ((double)ц.getX() + 0.5), who.getZ() - ((double)ц.getZ() + 0.5)) <= 8.0) {
                    if (this.посылка.идёт(who)) {
                        who.stop();
                    }
                    this.сажалка.начать(мир, who, роща);
                    this.шаг = Шаг.САЖАТЬ;
                    return;
                }
                if (who.age - this.начал > 2400) {
                    McFriend.LOGGER.info("Боря: роща — до рощи не дошёл, несу саженцы назад");
                    this.назад();
                    return;
                }
                this.посылка.к(who, ц, Vec3d.ofBottomCenter((Vec3i)ц), 2.0);
                break;
            }
            case 2: {
                if (!this.сажалка.тик(мир, who, роща)) {
                    return;
                }
                McFriend.LOGGER.info("Боря: роща — посадил {}, саженцев с собой {}", this.сажалка.посадил(), Роща.вМешке(who));
                роща.досадить(false);
                if (Роща.вМешке(who) > 0) {
                    this.назад();
                    break;
                }
                if (!who.запасБлоков().уСвоегоДома(who)) {
                    this.шаг = Шаг.ДОМОЙ;
                    this.домой.начать(who);
                    break;
                }
                this.кончил = true;
                break;
            }
            case 3: {
                if (!this.назадНачат) {
                    BlockPos с;
                    HomeMemory.Дом дом = who.дом().дом();
                    BlockPos blockPos = с = дом == null ? null : Роща.сундукСМестом(мир, who, дом);
                    if (с == null) {
                        this.кончил = true;
                        return;
                    }
                    this.сундук.начать(who, с);
                    this.назадНачат = true;
                }
                if (this.сундук.тик(мир, who, ящик -> Box.move(who.bag(), ящик, Роща::саженец, Integer.MAX_VALUE)) == ДоСундука.Итог.ИДЁТ) break;
                McFriend.LOGGER.info("Боря: роща — остаток в сундук, с собой {}", Роща.вМешке(who));
                this.кончил = true;
                break;
            }
            case 4: {
                if (!this.домой.тик(мир, who)) break;
                this.кончил = true;
            }
        }
    }

    private void назад() {
        this.шаг = Шаг.НАЗАД;
        this.назадНачат = false;
    }

    @Override
    public boolean done(BoryaEntity who) {
        World world;
        if (this.кончил || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return true;
        }
        ServerWorld мир = (ServerWorld)world;
        if (this.шаг == Шаг.ИДТИ || this.шаг == Шаг.САЖАТЬ) {
            return Роща.пораБросить(мир, who) || Роща.льёт(мир, who.роща().середина());
        }
        return false;
    }

    @Override
    public void end(BoryaEntity who) {
        World world;
        boolean перебили;
        Роща роща = who.роща();
        boolean bl = перебили = !this.кончил && (this.шаг == Шаг.ИДТИ || this.шаг == Шаг.САЖАТЬ) && Роща.вМешке(who) > 0;
        if (перебили) {
            роща.досадить(true);
            McFriend.LOGGER.info("Боря: роща — посадку перебили, с собой {} саженцев: досажу потом", Роща.вМешке(who));
        }
        if ((world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld мир = (ServerWorld)world;
            this.сундук.закрыть(мир);
            if (перебили && Роща.льёт(мир, роща.середина())) {
                роща.держать(мир.getTime());
            }
            this.смотрелВ = перебили ? -4611686018427387904L : мир.getTime();
        }
        this.сундук.стоп(who);
        if (this.посылка.идёт(who)) {
            who.stop();
        }
        this.сажалка.стоп(who);
        this.сажалка.сброс();
        this.домой.стоп(who);
        this.кончил = false;
        this.шаг = Шаг.ВЗЯТЬ;
    }

    @Override
    public String doing() {
        return this.шаг.name().toLowerCase(Locale.ROOT);
    }

    private static enum Шаг {
        ВЗЯТЬ,
        ИДТИ,
        САЖАТЬ,
        НАЗАД,
        ДОМОЙ;

    }
}

