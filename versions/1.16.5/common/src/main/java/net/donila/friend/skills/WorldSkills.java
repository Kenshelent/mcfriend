/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;
import net.donila.friend.platform.Platform;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.skills.BoryaProgress;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

public final class WorldSkills
extends PersistentState {
    public WorldSkills() { super(ИМЯ); }
    private static final String ИМЯ = "mcfriend_skills";
    private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
    private static final List<String> ИНСТРУМЕНТЫ_НА_СТЕНДЕ = List.of("borya.и1", "borya.и2", "borya.и3", "borya.и4", "borya.и5");
    private static volatile WorldSkills сейчас = new WorldSkills();
    volatile List<String> открытые = List.of();
    volatile int очкиБоя;
    volatile int уровеньБоя;
    volatile int опытБоя;
    volatile List<Integer> стенкиПоказаны;
    volatile List<String> узлыПоказаны;
    volatile Integer ступеньБояПоказана;
    volatile boolean замокБояСломан;
    volatile long прожито = -1L;
    volatile long часыБыли = -1L;
    volatile int очкиБориВзято;
    volatile int очкиБориПоказано;
    volatile Integer ступеньБориПоказана;
    volatile int очкиШахты;
    volatile int уровеньШахты;
    volatile int опытШахты;
    volatile List<Integer> стенкиШахтыПоказаны;
    volatile List<String> узлыШахтыПоказаны;
    volatile Integer ступеньШахтыПоказана;
    volatile boolean киркаШахтыПоказана;
    volatile long вместеВШахте;
    volatile List<String> рудыУчёбы = List.of();
    volatile boolean первыйУголь;
    volatile boolean первоеЖелезо;
    volatile boolean первыйЛазурит;
    volatile List<String> первыеРуды = List.of();
    volatile boolean первоеКопаниеЖдёт;
    volatile long окноШахтыОткрылосьМс;
    volatile boolean вернулсяВИгру;
    volatile long первоеКопаниеЖдётСМс;

    private static WorldSkills новая() {
        WorldSkills п = new WorldSkills();
        if (СТЕНД) {
            п.открытые = ИНСТРУМЕНТЫ_НА_СТЕНДЕ;
        }
        return п;
    }

    public static WorldSkills get() {
        return сейчас;
    }

    public static void register() {
        Platform.get().events().worldLoad((сервер, мир) -> {
            if (мир.getRegistryKey() == World.OVERWORLD) {
                WorldSkills.открыт(мир);
            }
        });
        Platform.get().events().serverStopped(сервер -> {
            сейчас = new WorldSkills();
        });
        Platform.get().events().serverTickEnd(сервер -> BoryaProgress.тик(сервер.getOverworld()));
    }

    private static void открыт(ServerWorld мир) {
        сейчас = (WorldSkills)мир.getPersistentStateManager().getOrCreate(WorldSkills::новая, ИМЯ);
    }

    void изменено() {
        this.markDirty();
    }

    public void fromTag(NbtCompound тег) {
        this.открытые = WorldSkills.строки(тег, "открытые");
        this.очкиБоя = тег.getInt("очкиБоя");
        this.уровеньБоя = тег.getInt("уровеньБоя");
        this.опытБоя = тег.getInt("опытБоя");
        this.стенкиПоказаны = тег.contains("стенкиПоказаны") ? WorldSkills.числа(тег, "стенкиПоказаны") : null;
        this.узлыПоказаны = тег.contains("узлыПоказаны") ? WorldSkills.строки(тег, "узлыПоказаны") : null;
        this.ступеньБояПоказана = тег.contains("ступеньБояПоказана") ? Integer.valueOf(тег.getInt("ступеньБояПоказана")) : null;
        this.замокБояСломан = тег.getBoolean("замокБояСломан");
        this.прожито = тег.contains("прожито") ? тег.getLong("прожито") : -1L;
        this.часыБыли = тег.contains("часыБыли") ? тег.getLong("часыБыли") : -1L;
        this.очкиБориВзято = тег.getInt("очкиБориВзято");
        this.очкиБориПоказано = тег.getInt("очкиБориПоказано");
        this.ступеньБориПоказана = тег.contains("ступеньБориПоказана") ? Integer.valueOf(тег.getInt("ступеньБориПоказана")) : null;
        this.очкиШахты = тег.getInt("очкиШахты");
        this.уровеньШахты = тег.getInt("уровеньШахты");
        this.опытШахты = тег.getInt("опытШахты");
        this.стенкиШахтыПоказаны = тег.contains("стенкиШахтыПоказаны") ? WorldSkills.числа(тег, "стенкиШахтыПоказаны") : null;
        this.узлыШахтыПоказаны = тег.contains("узлыШахтыПоказаны") ? WorldSkills.строки(тег, "узлыШахтыПоказаны") : null;
        this.ступеньШахтыПоказана = тег.contains("ступеньШахтыПоказана") ? Integer.valueOf(тег.getInt("ступеньШахтыПоказана")) : null;
        this.киркаШахтыПоказана = тег.getBoolean("киркаШахтыПоказана");
        this.вместеВШахте = тег.getLong("вместеВШахте");
        this.рудыУчёбы = тег.contains("рудыУчёбы") ? WorldSkills.строки(тег, "рудыУчёбы") : List.of();
        this.первыйУголь = тег.getBoolean("первыйУголь");
        this.первоеЖелезо = тег.getBoolean("первоеЖелезо");
        this.первыйЛазурит = тег.getBoolean("первыйЛазурит");
        this.первыеРуды = тег.contains("первыеРуды") ? WorldSkills.строки(тег, "первыеРуды") : List.of();
        this.первоеКопаниеЖдёт = тег.getBoolean("первоеКопаниеЖдёт");
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList открытые = new NbtList();
        this.открытые.forEach(s -> открытые.add(NbtString.of((String)s)));
        nbt.put("открытые", (NbtElement)открытые);
        nbt.putInt("очкиБоя", this.очкиБоя);
        nbt.putInt("уровеньБоя", this.уровеньБоя);
        nbt.putInt("опытБоя", this.опытБоя);
        if (this.стенкиПоказаны != null) {
            final NbtList стенки = new NbtList();
            this.стенкиПоказаны.forEach(i -> стенки.add(NbtInt.of((int)i)));
            nbt.put("стенкиПоказаны", (NbtElement)стенки);
        }
        if (this.узлыПоказаны != null) {
            final NbtList узлы = new NbtList();
            this.узлыПоказаны.forEach(s -> узлы.add(NbtString.of((String)s)));
            nbt.put("узлыПоказаны", (NbtElement)узлы);
        }
        if (this.ступеньБояПоказана != null) {
            nbt.putInt("ступеньБояПоказана", this.ступеньБояПоказана.intValue());
        }
        nbt.putBoolean("замокБояСломан", this.замокБояСломан);
        nbt.putLong("прожито", this.прожито);
        nbt.putLong("часыБыли", this.часыБыли);
        nbt.putInt("очкиБориВзято", this.очкиБориВзято);
        nbt.putInt("очкиБориПоказано", this.очкиБориПоказано);
        if (this.ступеньБориПоказана != null) {
            nbt.putInt("ступеньБориПоказана", this.ступеньБориПоказана.intValue());
        }
        nbt.putInt("очкиШахты", this.очкиШахты);
        nbt.putInt("уровеньШахты", this.уровеньШахты);
        nbt.putInt("опытШахты", this.опытШахты);
        if (this.стенкиШахтыПоказаны != null) {
            final NbtList стенкиШахты = new NbtList();
            this.стенкиШахтыПоказаны.forEach(i -> стенкиШахты.add(NbtInt.of((int)i)));
            nbt.put("стенкиШахтыПоказаны", (NbtElement)стенкиШахты);
        }
        if (this.узлыШахтыПоказаны != null) {
            final NbtList узлыШахты = new NbtList();
            this.узлыШахтыПоказаны.forEach(s -> узлыШахты.add(NbtString.of((String)s)));
            nbt.put("узлыШахтыПоказаны", (NbtElement)узлыШахты);
        }
        if (this.ступеньШахтыПоказана != null) {
            nbt.putInt("ступеньШахтыПоказана", this.ступеньШахтыПоказана.intValue());
        }
        nbt.putBoolean("киркаШахтыПоказана", this.киркаШахтыПоказана);
        nbt.putLong("вместеВШахте", this.вместеВШахте);
        NbtList руды = new NbtList();
        this.рудыУчёбы.forEach(s -> руды.add(NbtString.of((String)s)));
        nbt.put("рудыУчёбы", (NbtElement)руды);
        nbt.putBoolean("первыйУголь", this.первыйУголь);
        nbt.putBoolean("первоеЖелезо", this.первоеЖелезо);
        nbt.putBoolean("первыйЛазурит", this.первыйЛазурит);
        NbtList первые = new NbtList();
        this.первыеРуды.forEach(s -> первые.add(NbtString.of((String)s)));
        nbt.put("первыеРуды", (NbtElement)первые);
        nbt.putBoolean("первоеКопаниеЖдёт", this.первоеКопаниеЖдёт);
        return nbt;
    }

    private static List<String> строки(NbtCompound тег, String ключ) {
        ArrayList<String> с = new ArrayList<String>();
        NbtList список = тег.getList(ключ, 8);
        for (int i = 0; i < список.size(); ++i) {
            с.add(список.getString(i));
        }
        return List.copyOf(с);
    }

    private static List<Integer> числа(NbtCompound тег, String ключ) {
        ArrayList<Integer> с = new ArrayList<Integer>();
        NbtList список = тег.getList(ключ, 3);
        for (int i = 0; i < список.size(); ++i) {
            с.add(список.getInt(i));
        }
        return List.copyOf(с);
    }
}

