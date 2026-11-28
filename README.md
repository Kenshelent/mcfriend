# mcfriend

Исходный код мода **«Боря»** (mcfriend) и всех его портов — в одном репозитории, чтобы
мододелы работали вместе, а не тащили каждый свою копию `common/`.

Задача репозитория: **один общий игровой код, много обёрток под лоадеры, много аддонов вокруг.**
Логика мода (сознание, память, навыки, стройка, окно, камера) живёт в `common/` и не знает,
на каком лоадере её запустили. Лоадер знает только тонкий слой в `loaders/`, который реализует
шесть интерфейсов платформы.

---

## Цели сборки

| Цель | MC | Лоадер | Папка | Java |
|---|---|---|---|---|
| `common` | 1.21.1 | — (нейтральный код) | `common/` | 21 |
| Fabric 1.21.1 | 1.21.1 | Fabric Loader 0.16.14, API 0.116.15 | `loaders/fabric-1.21.1/` | 21 |
| Forge 1.21.1 | 1.21.1 | Forge 52.1.20 | `loaders/forge-1.21.1/` | 21 |
| NeoForge 1.21.1 | 1.21.1 | NeoForge 21.1.209 | `loaders/neoforge-1.21.1/` | 21 |
| Forge 1.20.1 | 1.20.1 | Forge 47.4.28 | `versions/forge-1.20.1/forge/` | 17 |

У 1.20.1 **своя копия** общего кода (`versions/forge-1.20.1/common/`), потому что API 1.20.1
и 1.21.1 расходятся слишком сильно для одной папки с `if`-ветками. Расхождение описано
в `versions/forge-1.20.1/DELTA.md` — это контракт ветки, а не пожелание.

---

## Структура

```
common/                        общий код мода для 1.21.1 (400 файлов java + ресурсы)
  src/main/java/net/donila/friend/
    platform/                  SPI: Platform, Registry, Network, Events, Client, ClientOnly
    entity/ mind/ skills/ task/ home/ place/ talk/ diary/ ...
    client/                    окно, камера, спрайты, миксины клиента
  src/main/resources/          ассеты, mcfriend.mixins.json, mcfriend.client.mixins.json

loaders/
  fabric-1.21.1/               вход, твики, сеть, события, реестр — 8 классов
  forge-1.21.1/                6 классов, официальные имена Mojang, без reobf
  neoforge-1.21.1/             6 классов, миксины объявляются в neoforge.mods.toml

versions/
  forge-1.20.1/
    common/                    общий код, разошедшийся с 1.21.1 (см. DELTA.md)
    forge/                     обёртка Forge 47 (SRG, reobfJar, refmap)
    probe/                     компилятор-пустышка: ищет несовместимости с API 1.20.1

addons/                        сторонние аддоны, по папке на аддон
  example-addon/               шаблон: как начать, ничего не копируя из common/

docs/                          архитектура, вклад, ревью, аддоны
tools/                         build-all.ps1, review.ps1
.github/                       CODEOWNERS, шаблон PR, CI
```

Правило одной строки: **в `common/` нет ни `net.fabricmc`, ни `net.minecraftforge`, ни
`net.neoforged`**. Проверяется задачей `checkCommonPurity` в каждой сборке — нарушение
валит сборку, а не всплывает через месяц.

---

## Сборка

Нужен JDK 21 в `JAVA_HOME` (для 1.20.1 Gradle сам подтянет 17 через toolchain):

```powershell
$env:JAVA_HOME = '<путь>\jdk-21'
cd loaders/neoforge-1.21.1
cmd /c "gradlew.bat build --console=plain"
```

Собрать сразу всё и получить таблицу с jar-ами и SHA-256:

```powershell
.\tools\build-all.ps1
```

Запуск в игре (dev):

```powershell
cd loaders/fabric-1.21.1 ;  cmd /c "gradlew.bat runClient"
cd loaders/forge-1.21.1 ;   cmd /c "gradlew.bat runClient"
cd loaders/neoforge-1.21.1; cmd /c "gradlew.bat runClient"
cd versions/forge-1.20.1/forge; cmd /c "gradlew.bat runServer"
```

Не собирайте проект, пока в нём открыт `runClient`: `build` чистит `build/classes`, и живой
клиент падает с `NoClassDefFoundError`. Это самая частая ложная «поломка» в этом репозитории.

---

## Ветки и слияния

`main` защищена. Порядок один для всех, включая владельца:

1. Ветка от `main`: `feature/<что>`, `port/<loader>-<mc>`, `fix/<что>`, `addon/<имя>`.
2. Коммиты атомарные: одна причина — один коммит.
3. Pull request по шаблону, CI собирает все цели.
4. Ревью владельца. **Без явного «одобрено» слияния нет** — ни своего, ни чужого.
5. Слияние squash-ом, ветка удаляется.

Подробно — `docs/REVIEW.md`. Быстрый отчёт для проверки одной командой:

```powershell
.\tools\review.ps1 -Branch feature/что-то
```

---

## Как присоединиться

- **Порт на новый лоадер/версию** — `docs/CONTRIBUTING.md`, раздел «Новый порт». Обёртка
  живёт в `loaders/` или `versions/`, общий код не трогается.
- **Аддон** — `docs/ADDONS.md`. Аддон не копирует `common/`, а зависит от собранного jar.
- **Правка самого мода** — только через `common/` (или `versions/.../common/` для 1.20.1),
  с проверкой `checkCommonPurity` и прогоном всех целей.

---

## Состояние

Проверено в игре: Fabric 1.21.1 (клиент + сервер), Forge 1.20.1 (dev + собранный reobf-jar
на установленном сервере), NeoForge 1.21.1 (dev-клиент и dev-сервер), Forge 1.21.1 (сборка).
Не проверено: CI-workflow (репозиторий ещё без remote), шаблон аддона не компилировался.

---

## Авторы и лицензия

Автор мода — Donila (`net.donila.friend`): `LICENSE` в корне фиксирует его права.

Отдельным публичным заявлением автор **разрешил сообществу дописывать и портировать мод** —
«делайте что хотите с борей» — с единственным условием: **не монетизировать**. Основание,
цитаты и границы — `docs/AUTHOR_PERMISSION.md`, скриншот — `docs/author-permission.png`.

Практически это значит: порты, аддоны и исходники здесь свободны для работы и публикации,
но платного доступа к сборкам, продажи мода и рекламы внутри сборок в этом репозитории не будет.

Вклад участников фиксируется историей git; порядок работы — `docs/CONTRIBUTING.md`.