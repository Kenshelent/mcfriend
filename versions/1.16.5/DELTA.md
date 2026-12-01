# 1.16.5 — отличия от базовой линии

Ветка `versions/1.16.5` — порт мода на Minecraft 1.16.5 под два лоадера: **Fabric** и **Forge**.
Логика Бори не переписывалась: сознание, память, навыки, стройка, окно, камера, ходок, задачи —
тот же код автора. Ниже всё, что пришлось развести по версии и лоадеру.

## Почему своя копия общего кода

Так же, как в `versions/forge-1.20.1`: API 1.16.5 (yarn) слишком далеко от 1.21.1, чтобы
обходиться `if`-ветками в одной папке. Копия лежит в `versions/1.16.5/common/`, оригинал
`common/` не тронут.

## Java 16 → Java 8 (только ветка Forge)

Forge 1.16.5 работает на JDK 8, общий код написан под Java 16. Транспайл идёт в копию
`forge/build/src8` (исходники `common/` не меняются):

| Что | Как |
|---|---|
| `record` (165 шт.) | `final class` с теми же аксессорами, `equals/hashCode/toString` только если не заданы |
| switch-выражения и arrow-операторы (59 шт.) | классический `switch` |
| `List/Set/Map.of`, `copyOf`, `Stream.toList`, `strip`, `isBlank`, `Path.of`, `orElseThrow`, `readAllBytes`, `URLDecoder` | хелпер `net.donila.friend.J8` |

## Регистрация объектов

В исходнике код автора регистрирует напрямую: `Registry.register(Registry.ENTITY_TYPE, id, value)`.
Fabric это позволяет, Forge — нет: к моменту общего init реестры заморожены
(`Can not register to a locked registry`). Поэтому пять файлов переведены на SPI:

- `entity/ModEntities.java`, `face/Peepers.java`, `item/ModItems.java`, `talk/Sounds.java`, `Probe.java`
- вызов стал `Platform.get().registry().register(...)`; для Fabric это тот же самый
  `Registry.register`, поведение не меняется.

На Forge-стороне `ForgeRegistry` переводит это в `DeferredRegister`, а атрибуты мобов
строятся лениво в `EntityAttributeCreationEvent` (форджевые атрибуты вроде `forge:swim_speed`
появляются позже общего init).

## Миксины

- Общие конфиги в jar переписываются при упаковке: `compatibilityLevel` → `JAVA_8`,
  добавляется `minVersion` (иначе mixin ругается), `refmap` не используется вовсе.
- Селекторы `@Inject/@Redirect`, `@At(target=…)`, `@Accessor/@Invoker` и объявления `@Shadow`
  несут **SRG-имена**: на этом запуске mixin работает в `MixinEnvironment[DEFAULT]` без
  obf-контекста и refmap не читает (проверено подменой одной строки в собранном классе).
  Переписывание делает `tools/mixin_srg.py` по таблицам `yarn → SRG` с обходом иерархии классов.
- Forge объявляет конфиги манифестом `MixinConfigs`, Fabric — своими конфигами в jar.

## Данные и ресурсы

- `pack.mcmeta` (pack_format 6) добавлен: без него Forge не подхватывает ресурсы мода.
- `sounds.json`: `minecraft:block/amethyst_cluster/break*` появились только в 1.17, при упаковке
  Forge-сборки заменяются на `minecraft:block/glass/break*`. В `common/` данные не меняются.

## Что проверено в игре

- **Fabric 1.16.5** — клиент и сервер в игре: спавн Бори, меню, глаза, звуки, окно, навыки.
- **Forge 1.16.5** — клиент на JDK 8: 23 миксина применяются, Боря спавнится в новом мире,
  ходит своим ходоком, ест, говорит, выдаёт очки навыков; **H** открывает окно Бори,
  **R** — колесо, оба канала (`mcfriend:s2c` / `mcfriend:c2s`) доходят.

## Что не проверено

- Выделенный сервер Forge 1.16.5 и мультиплеер (2+ игрока).
- Окно Бори с шейдером: своего `okno_mir` в 1.16.5 нет, рисуется плоская кукла.
- `assets/mcfriend/faces.json` читается как 0 записей — портреты в окне не проверялись.
- Производительность: в логе встречаются тики 26–261 мс и кадры до 309 мс.

## Сборка

```
.\versions\1.16.5\build.ps1              # обе цели
.\versions\1.16.5\build.ps1 -Targets forge
```

Fabric — обычный `gradlew build` (JDK 21). Forge — конвейер: `gradlew extractSrg createMcpToSrg`
→ транспайл → `tools/mixin_srg.py` → `tools/build-forge.py` (javac --release 8 + ремап yarn→MCP)
→ `gradlew jar reobfJar` (JDK 8). Таблицы `intermediary.tiny` и `yarn.tiny` лежат в
`forge/mappings/`, чтобы сборка не зависела от кеша loom.
