/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

@ClientOnly
final class Branches {
    static final Set<String> ЗАБАГОВАНЫ;
    static final String ЗАБАГОВАНО = "Пока очень забаговано";
    static final int ЗАБАГОВАНО_ЦВЕТ = 0xFF5555;
    private static final String[] МАТЕРИАЛ;
    private static final String[] ЧЕМ;
    private static final Item[][] ИНСТРУМЕНТЫ;
    static final Ветка БОРЯ;

    private Branches() {
    }

    static {
        int[][] пустые;
        ЗАБАГОВАНЫ = Set.of("шахта", "добыча");
        МАТЕРИАЛ = new String[]{"Деревянные", "Каменные и золотые", "Железные", "Алмазные", "Незеритовые"};
        ЧЕМ = new String[]{"деревянными", "каменными и золотыми", "железными", "алмазными", "незеритовыми"};
        ИНСТРУМЕНТЫ = new Item[][]{{Items.WOODEN_AXE, Items.WOODEN_SHOVEL, Items.WOODEN_HOE}, {Items.STONE_AXE, Items.STONE_SHOVEL, Items.STONE_HOE}, {Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE}, {Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE}, {Items.NETHERITE_AXE, Items.NETHERITE_SHOVEL, Items.NETHERITE_HOE}};
        ArrayList<Узел> узлы = new ArrayList<Узел>();
        for (int i = 0; i < 5; ++i) {
            Item[] и = ИНСТРУМЕНТЫ[i];
            узлы.add(new Узел("и" + (i + 1), 0, i + 1, Вид.МОЖНО, new ItemStack((ItemConvertible)и[0]), -1.0f, -2.0f, -11.0f, 13.0f, List.of(new Веер(new ItemStack((ItemConvertible)и[1]), -38.0f), new Веер(new ItemStack((ItemConvertible)и[2]), 38.0f)), true, Знак.НИЧЕГО, МАТЕРИАЛ[i] + " инструменты", "Работает " + ЧЕМ[i] + " инструментами."));
        }
        узлы.add(new Узел("бой", 1, 1, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.IRON_SWORD), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Бой", "Учится драться. Открывает ветку боя."));
        узлы.add(new Узел("шахта", 1, 2, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.LANTERN), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Шахта", "Ходит с тобой в шахту."));
        узлы.add(new Узел("добыча", 1, 4, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.CRAFTING_TABLE), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Добыча", "Сам делает себе вещи."));
        for (int[] п : пустые = new int[][]{{1, 5}, {2, 1}, {2, 3}, {2, 5}, {3, 2}, {3, 3}, {3, 5}}) {
            узлы.add(new Узел("?" + п[0] + п[1], п[0], п[1], Вид.ПУСТО, ItemStack.EMPTY, 0.0f, 0.0f, 0.0f, 0.0f, List.of(), true, Знак.НИЧЕГО, "", ""));
        }
        БОРЯ = new Ветка("borya", "Боря", McFriend.id("textures/gui/skills/branch_borya.png"), List.copyOf(узлы), List.of("Инструменты", "Ловкость", "Выносливость", "Мешок"), Set.of());
    }

    @ClientOnly
    record Узел(String id, int ряд, int ст, Вид вид, ItemStack значок, float sx, float sy, float рукX, float рукY, List<Веер> веер, boolean место, Знак знак, String имя, String что) {
    }

    @ClientOnly
    static enum Вид {
        ЕСТЬ,
        МОЖНО,
        ПУСТО;

    }

    @ClientOnly
    record Веер(ItemStack что, float угол) {
    }

    @ClientOnly
    static enum Знак {
        НИЧЕГО,
        КРИТ,
        ВЗМАХ;

    }

    @ClientOnly
    record Ветка(String id, String название, Identifier окно, List<Узел> узлы, List<String> ряды, Set<Integer> безСвязей) {
    }
}

