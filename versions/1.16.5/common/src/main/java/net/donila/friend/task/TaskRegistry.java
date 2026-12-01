package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.nodes.built.Built;

/**
 * Единственное место, где собирается список задач Бори.
 * Планировщик {@link Tasks} больше не знает о конкретных задачах.
 */
public final class TaskRegistry {
    private static final Set<String> ВЫКЛЮЧЕНЫ = Set.of("Поесть");

    private TaskRegistry() {
    }

    public static List<Task> all() {
        ArrayList<Task> tasks = new ArrayList<Task>(List.of(
                new Fallen(), new Faint(), new Тушится(), new Fight(), new Foe(), new Замурован(),
                new Разгрузиться(), new ДомойПешком(), new УчитсяКопать(), new ГрустьОКирке(),
                new НоваяКирка(), new РудуТебе(), new ПослеСна(), new Уступает(), new Цветок(),
                new ПоказываетРуду(), new ПодбираетРуду(), new Добывает(), new Прислушивается(),
                new ОтдаётРуду(), new Разглядывает(), new ИграетСКристаллами(), new Ягоды(),
                new ДержитРыбу(), new ЗаПодарком(), new Получил(), new Вернуть(), new Инструмент(),
                new ДержитЦенное(), new Поесть(), new Земледелие(), new Животноводство(),
                new ПроситКусочек(), new ПроситсяВШахту(), new ПроситсяДнём(), new ПроситсяНочью(),
                new Follow(), new Boom(), new Ashore(), new Fear(), new Sleep(), new Pickup(),
                new BedCarry(), new Grumble(), new Tell(), new Hide(), new Wood(), new СамВШахту(),
                new Afar(), new Разобрать(), new Разгрузка(), new РудаВСундук(), new ЗаСаженцами(),
                new СажаетРощу(), new СаженцыВСундук(), new КопаетКамень(), new Блоки(),
                new ДелаетВещи(), new HomeIdle(), new УВхода(), new NothingToDo()));
        for (Task нарисованное : Built.all()) {
            if (ВЫКЛЮЧЕНЫ.contains(нарисованное.name())) {
                continue;
            }
            tasks.add(нарисованное);
        }
        return tasks;
    }
}
