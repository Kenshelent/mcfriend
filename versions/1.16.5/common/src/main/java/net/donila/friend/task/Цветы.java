/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.ItemOwner;
import net.donila.friend.shim.Stacks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Afar;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Grumble;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tell;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.Замурован;
import net.donila.friend.task.УВхода;
import net.donila.friend.task.Уступает;
import net.donila.friend.task.Цветок;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.Identifier;

public final class Цветы {
    public static final int ОБЫЧНЫХ = 10;
    public static final int ОСОБЫХ = 3;
    public static final long ПАУЗА = 1200L;
    public static final int ВМЕСТЕ = 30;
    static final long ЖДЁТ = 300L;
    public static final float ЛИЦО_СЕКУНД = 1.5f;
    private static final double РЯДОМ = 10.0;
    static final long НА_ХОДУ_ЖДЁТ = 200L;
    private final List<Подарок> ждут = new ArrayList<Подарок>();
    private int сказано;
    private final Map<Identifier, Integer> особые = new HashMap<Identifier, Integer>();
    private long фразаВ = -4611686018427387904L;

    public int сказано() {
        return this.сказано;
    }

    public void сказано(int сколько) {
        this.сказано = сколько;
    }

    public int особых(String имя) {
        return this.особые.getOrDefault(Lines.цветок(имя), 0);
    }

    public void особых(String имя, int сколько) {
        this.особые.put(Lines.цветок(имя), сколько);
    }

    public void безПаузы() {
        this.фразаВ = -4611686018427387904L;
    }

    public static Identifier вид(ItemStack что) {
        Identifier имя = Registry.ITEM.getId(что.getItem());
        if (!"minecraft".equals(имя.getNamespace())) {
            return null;
        }
        String путь = имя.getPath();
        return Lines.ЦВЕТЫ_ОБЫЧНЫЕ.contains(путь) || Lines.ЦВЕТЫ_ОСОБЫЕ.contains(путь) ? Lines.цветок(путь) : null;
    }

    private static String имя(Identifier вид) {
        return вид.getPath().substring("flower_".length());
    }

    private static boolean особый(Identifier вид) {
        return Lines.ЦВЕТЫ_ОСОБЫЕ.contains(Цветы.имя(вид));
    }

    private boolean кончились(Identifier вид) {
        return Цветы.особый(вид) ? this.особые.getOrDefault(вид, 0) >= 3 : this.сказано >= 10;
    }

    public static int лицо(Identifier вид) {
        return switch (Цветы.имя(вид)) {
            case "wither_rose" -> 16;
            case "torchflower" -> 6;
            default -> 9;
        };
    }

    static boolean свободен(BoryaEntity who) {
        Task дело = who.tasks().current();
        return !who.isTouchingWater() && (дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof УВхода || дело instanceof Pickup || дело instanceof Tell || дело instanceof Afar || дело instanceof Цветок || дело instanceof Блоки || Follow.стоитСТобой(who));
    }

    static boolean беда(BoryaEntity who) {
        Task дело = who.tasks().current();
        return who.isSleeping() || who.злится() || дело instanceof Foe || дело instanceof Fight || дело instanceof Boom || дело instanceof Faint || дело instanceof Fallen || дело instanceof Fear || дело instanceof Замурован || дело instanceof Sleep;
    }

    public void подобрал(BoryaEntity who, Drops.Taken взято) {
        Identifier вид = Цветы.вид(взято.what());
        if (вид == null || взято.from() == null) {
            return;
        }
        Toss.take(who.bag(), взято.what(), взято.what().getCount());
        long сейчас = who.getEntityWorld().getTime();
        Task дело = who.tasks().current();
        if (Цветы.беда(who)) {
            who.met().встретил(вид);
            McFriend.LOGGER.info("Боря: цветок {} молча, беда: {}", Цветы.имя(вид), (дело == null ? "-" : дело.name()));
            return;
        }
        if (дело instanceof Follow && !Цветы.свободен(who) && сейчас - this.фразаВ >= 1200L && !this.кончились(вид)) {
            who.eyes().выходка(Цветы.лицо(вид), 1.5f);
            this.ждут.add(new Подарок(Stacks.copyWithCount(взято.what(), 1), вид, сейчас - (long)взято.возраст(), сейчас, взято.from(), сейчас + 200L));
            McFriend.LOGGER.info("Боря: цветок {} на ходу: улыбка, встанете за 10 с — фраза", Цветы.имя(вид));
            return;
        }
        if (сейчас - this.фразаВ < 1200L || this.кончились(вид) || !Цветы.свободен(who) && !(дело instanceof Grumble) && !(дело instanceof Уступает)) {
            who.met().встретил(вид);
            who.eyes().выходка(Цветы.лицо(вид), 1.5f);
            McFriend.LOGGER.info("Боря: цветок {} молча, лицом: {}", Цветы.имя(вид), (дело == null ? "-" : дело.name()));
            return;
        }
        this.ждут.add(new Подарок(Stacks.copyWithCount(взято.what(), 1), вид, сейчас - (long)взято.возраст(), сейчас, взято.from(), сейчас + 300L));
        McFriend.LOGGER.info("Боря: цветок {} ждёт фразы", Цветы.имя(вид));
    }

    boolean ждёт(long сейчас) {
        this.ждут.removeIf(п -> сейчас > п.до());
        return !this.ждут.isEmpty();
    }

    Подарок первый() {
        return this.ждут.get(0);
    }

    void забыть() {
        this.ждут.clear();
    }

    Выбор выбрать(BoryaEntity who) {
        long сейчас = who.getEntityWorld().getTime();
        Подарок первый = this.первый();
        LinkedHashSet<Identifier> виды = new LinkedHashSet<Identifier>();
        for (Подарок п : this.ждут) {
            if (Math.abs(п.брошен() - первый.брошен()) > 30L) continue;
            виды.add(п.вид());
        }
        for (ItemEntity лежит : who.getEntityWorld().getEntitiesByClass(ItemEntity.class, who.getBoundingBox().expand(10.0), e -> e.isAlive() && ItemOwner.of(e) instanceof PlayerEntity)) {
            Identifier вид = Цветы.вид(лежит.getStack());
            if (вид == null || Math.abs(сейчас - (long)лежит.getItemAge() - первый.брошен()) > 30L) continue;
            виды.add(вид);
        }
        for (Identifier вид : виды) {
            if (!Цветы.особый(вид) || this.кончились(вид)) continue;
            return new Выбор(вид, Set.of("раз " + (this.особые.getOrDefault(вид, 0) + 1)), new ItemStack((ItemConvertible)Registry.ITEM.get(new Identifier((String)Цветы.имя(вид)))));
        }
        if (this.сказано >= 10) {
            return null;
        }
        if (виды.size() > 1) {
            return new Выбор(Lines.ЦВЕТЫ_РАЗНЫЕ, Set.of(), первый.что());
        }
        Identifier вид = первый.вид();
        if (Цветы.особый(вид)) {
            return null;
        }
        return new Выбор(вид, who.met().встреч(вид) == 0 ? Set.of("первый такой") : Set.of(), первый.что());
    }

    void сказал(BoryaEntity who, Выбор выбор) {
        this.фразаВ = who.getEntityWorld().getTime();
        if (Цветы.особый(выбор.вид())) {
            this.особые.merge(выбор.вид(), 1, Integer::sum);
        } else {
            ++this.сказано;
        }
        for (Подарок п : this.ждут) {
            who.met().встретил(п.вид());
        }
        McFriend.LOGGER.info("Боря: цветок, фраза из {}: обычных {} из {}, особые {}", new Object[]{выбор.вид().getPath(), this.сказано, 10, this.особые});
        this.ждут.clear();
    }

    public void save(NbtCompound tag) {
        NbtCompound ц = new NbtCompound();
        NbtCompound о = new NbtCompound();
        ц.putInt("Сказано", this.сказано);
        ц.putLong("ФразаВ", this.фразаВ);
        for (Map.Entry<Identifier, Integer> одно : this.особые.entrySet()) {
            о.putInt(одно.getKey().toString(), одно.getValue().intValue());
        }
        ц.put("Особые", (NbtElement)о);
        tag.put("Цветы", (NbtElement)ц);
    }

    public void load(NbtCompound tag) {
        NbtCompound ц = tag.getCompound("Цветы");
        NbtCompound о = ц.getCompound("Особые");
        this.сказано = ц.getInt("Сказано");
        this.фразаВ = ц.contains("ФразаВ") ? ц.getLong("ФразаВ") : -4611686018427387904L;
        this.особые.clear();
        for (String ключ : о.getKeys()) {
            Identifier вид = Identifier.tryParse((String)ключ);
            if (вид == null) continue;
            this.особые.put(вид, о.getInt(ключ));
        }
    }

    record Подарок(ItemStack что, Identifier вид, long брошен, long взял, PlayerEntity от, long до) {
    }

    record Выбор(Identifier вид, Set<String> есть, ItemStack вРуке) {
    }
}

