/*
 * Decompiled with CFR 0.152, ported to 1.16.5 (StructureFeature API).
 * Логика поиска/классификации построек сохранена; ID структур — 1.16.5.
 */
package net.donila.friend.home;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.block.Blocks;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.feature.StructureFeature;

public final class Structures {
    public static final String ЧУЖАЯ = "чужая постройка";
    public static final String ПОДЗЕМЕЛЬЕ = "подземелье";
    private static final int РАССАДНИК = 8;
    // ID структур 1.16.5 (одна village вместо вариантов 1.21; ancient_city/trail_ruins/
    // trial_chambers вырезаны — их нет в 1.16.5). Метки/группы автора сохранены.
    private static final Map<String, String[]> ТАБЛИЦА = Map.ofEntries(
            Map.entry("village", new String[]{"деревня", "деревня"}),
            Map.entry("pillager_outpost", new String[]{"аванпост разбойников"}),
            Map.entry("mansion", new String[]{"лесной особняк"}),
            Map.entry("jungle_pyramid", new String[]{"храм в джунглях"}),
            Map.entry("desert_pyramid", new String[]{"пирамида в пустыне"}),
            Map.entry("igloo", new String[]{"иглу"}),
            Map.entry("swamp_hut", new String[]{"хижина ведьмы"}),
            Map.entry("shipwreck", new String[]{"затонувший корабль", "корабль"}),
            Map.entry("stronghold", new String[]{"крепость"}),
            Map.entry("monument", new String[]{"подводная крепость"}),
            Map.entry("ocean_ruin", new String[]{"подводные руины"}),
            Map.entry("fortress", new String[]{"крепость Нижнего мира"}),
            Map.entry("bastion_remnant", new String[]{"бастион"}),
            Map.entry("end_city", new String[]{"город Края"}),
            Map.entry("mineshaft", new String[]{"заброшенная шахта"}),
            Map.entry("ruined_portal", new String[]{"разрушенный портал"}),
            Map.entry("buried_treasure", new String[]{"сокровище"}),
            Map.entry("nether_fossil", new String[]{"окаменелость Нижнего мира"}));

    private Structures() {
    }

    public static Set<String> имена() {
        return new TreeSet<String>(ТАБЛИЦА.keySet());
    }

    public static boolean знаем(Identifier имя) {
        return "minecraft".equals(имя.getNamespace()) && ТАБЛИЦА.containsKey(имя.getPath());
    }

    // 1.16.5: программная постановка структуры не портирована (вызывающих нет).
    public static StructureStart<?> поставить(net.minecraft.server.world.ServerWorld мир, Identifier имя, BlockPos где) {
        return null;
    }

    public static Set<String> метки() {
        LinkedHashSet<String> все = new LinkedHashSet<String>();
        for (String[] м : ТАБЛИЦА.values()) {
            for (String одна : м) {
                все.add(одна);
            }
        }
        все.add(ЧУЖАЯ);
        все.add(ПОДЗЕМЕЛЬЕ);
        return все;
    }

    public static boolean естьЧасть(net.minecraft.server.world.ServerWorld мир, BlockPos где) {
        WorldChunk кусок = мир.getChunk(где.getX() >> 4, где.getZ() >> 4);
        for (StructureFeature<?> постройка : кусок.getStructureReferences().keySet()) {
            StructureStart<?> начало = мир.getStructureAccessor().getStructureAt(где, true, постройка);
            if (начало == null || !начало.hasChildren()) continue;
            return true;
        }
        return false;
    }

    public static Постройка какая(net.minecraft.server.world.ServerWorld мир, BlockPos где) {
        WorldChunk кусок = мир.getChunk(где.getX() >> 4, где.getZ() >> 4);
        for (StructureFeature<?> постройка : кусок.getStructureReferences().keySet()) {
            StructureStart<?> начало = мир.getStructureAccessor().getStructureAt(где, true, постройка);
            if (начало == null || !начало.hasChildren()) continue;
            Identifier имя = Registry.STRUCTURE_FEATURE.getId(постройка);
            String[] м = имя == null || !"minecraft".equals(имя.getNamespace()) ? null : ТАБЛИЦА.get(имя.getPath());
            String часть = Structures.часть(начало, где);
            if (м == null) {
                return new Постройка(ЧУЖАЯ, null, (имя == null ? "?" : имя.toString()) + " " + часть);
            }
            return new Постройка(м[0], м.length > 1 ? м[1] : null, часть);
        }
        return Structures.рассадник(мир, где) ? new Постройка(ПОДЗЕМЕЛЬЕ, null, "") : null;
    }

    public static boolean уДеревни(net.minecraft.server.world.ServerWorld мир, BlockPos где, int блоков) {
        int cx = где.getX() >> 4;
        int cz = где.getZ() >> 4;
        int вокруг = (блоков >> 4) + 1;
        double предел = (double) блоков * (double) блоков;
        for (int dx = -вокруг; dx <= вокруг; ++dx) {
            for (int dz = -вокруг; dz <= вокруг; ++dz) {
                if (!мир.isChunkLoaded(cx + dx, cz + dz)) continue;
                WorldChunk кусок = мир.getChunk(cx + dx, cz + dz);
                for (Map.Entry<StructureFeature<?>, StructureStart<?>> запись : кусок.getStructureStarts().entrySet()) {
                    if (!деревня(запись.getKey())) continue;
                    StructureStart<?> начало = запись.getValue();
                    if (!начало.hasChildren()) continue;
                    for (StructurePiece часть : начало.getChildren()) {
                        BlockBox р = часть.getBoundingBox();
                        double x = Math.max(Math.max(р.minX - где.getX(), 0), где.getX() - р.maxX);
                        double z = Math.max(Math.max(р.minZ - где.getZ(), 0), где.getZ() - р.maxZ);
                        if (x * x + z * z < предел) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static boolean деревня(StructureFeature<?> постройка) {
        return постройка == StructureFeature.VILLAGE;
    }

    private static String часть(StructureStart<?> начало, BlockPos где) {
        for (StructurePiece кусок : начало.getChildren()) {
            if (!кусок.getBoundingBox().contains((Vec3i) где)) continue;
            if (кусок instanceof PoolStructurePiece) {
                PoolStructurePiece из = (PoolStructurePiece) кусок;
                String s = из.getPoolElement().toString();
                int с = s.indexOf("Left[");
                int по = с < 0 ? -1 : s.indexOf(93, с);
                return с < 0 || по < 0 ? s : s.substring(с + 5, по).replace("minecraft:", "");
            }
            return кусок.getClass().getSimpleName();
        }
        return "";
    }

    private static boolean рассадник(net.minecraft.server.world.ServerWorld мир, BlockPos где) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int x = -РАССАДНИК; x <= РАССАДНИК; ++x) {
            for (int y = -РАССАДНИК; y <= РАССАДНИК; ++y) {
                for (int z = -РАССАДНИК; z <= РАССАДНИК; ++z) {
                    p.set(где.getX() + x, где.getY() + y, где.getZ() + z);
                    if (мир.getChunkManager().getWorldChunk(p.getX() >> 4, p.getZ() >> 4) == null || !мир.getBlockState((BlockPos) p).isOf(Blocks.SPAWNER)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public record Постройка(String метка, String группа, String часть) {
        public Set<String> метки() {
            LinkedHashSet<String> все = new LinkedHashSet<String>();
            все.add(this.метка);
            if (this.группа != null) {
                все.add(this.группа);
            }
            return все;
        }
    }
}