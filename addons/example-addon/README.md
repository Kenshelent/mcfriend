# Шаблон аддона к моду «Боря»

Минимальный рабочий аддон: **ноль импортов из мода**, связь через id реестра.
Показывает, как добавить своё поведение, не копируя `common/` и не ломая мод.

```powershell
$env:JAVA_HOME = '<путь>\jdk-21'
cd addons/example-addon
cmd /c "gradlew.bat build --console=plain"
```

## Что делает

| Команда | Права | Поведение |
|---|---|---|
| `/borya-count` | все | считает Борь в текущем мире, печатает число |
| `/borya-summon` | оператор (2) | зовёт одного Борю к себе |

## Из чего состоит

| Файл | Зачем |
|---|---|
| `build.gradle` | Loom, MC 1.21.1, Fabric API; мод на компиляцию не нужен |
| `src/main/resources/fabric.mod.json` | `depends: mcfriend >=1.0.0` — без мода аддон не грузится |
| `.../ExampleAddon.java` | вход и две команды |

## Когда нужен доступ к классам мода

Шаблон говорит с модом только через `mcfriend:borya` в реестре. Если нужны поля Бори
(память, отношения, навыки) — раскомментируйте в `build.gradle`:

```groovy
modCompileOnly files("../../release/mcfriend-1.21.1-fabric/mcfriend-1.0.0.jar")
```

и зафиксируйте точную версию мода в `depends`. Подробнее — `docs/ADDONS.md`.

## Переименование под свой аддон

1. `modid` в `fabric.mod.json` → свой (`<ваш_ник>_что_то`), папка ассетов тоже своя.
2. `archives_base_name` и `maven_group` в `gradle.properties`.
3. Команды — ASCII-именами: Brigadier не парсит кириллицу в литералах.
