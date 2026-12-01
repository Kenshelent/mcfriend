#!/usr/bin/env python3
"""Deterministic post-fixes for the Java 8 copy of the shared sources.

After the generic record/switch passes a few constructs still need
site-specific rewriting:

  * Java 16 `instanceof` pattern variables (6 sites)
  * switch expressions used as a call argument / inside a parenthesised
    assignment (3 sites)

Each entry is an exact (old, new) pair so the fix is auditable and re-runs
produce the same file.  Nothing here touches the original sources.
"""

import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import transpile_switch as T

ROOT = Path(__file__).resolve().parent.parent / "forge" / "build" / "src8"

SITES = [
    (
        "net/donila/friend/okno/ЧастицыОкну.java",
        """        if (!(игрок.currentScreenHandler instanceof ОкноБори окно)) {
            return false;
        }
""",
        """        if (!(игрок.currentScreenHandler instanceof ОкноБори)) {
            return false;
        }
        ОкноБори окно = (ОкноБори) игрок.currentScreenHandler;
""",
    ),
    (
        "net/donila/friend/okno/КуклаБори.java",
        "        return было instanceof ItemStack а && пришло instanceof ItemStack б ? ItemStack.areEqual(а, б) : Objects.equals(было, пришло);",
        "        return было instanceof ItemStack && пришло instanceof ItemStack ? ItemStack.areEqual((ItemStack) было, (ItemStack) пришло) : Objects.equals(было, пришло);",
    ),
    (
        "net/donila/friend/okno/МирВокругБори.java",
        """        if (!(боря.getEntityWorld() instanceof ServerWorld мир)) {
            return null;
        } else {
""",
        """        if (!(боря.getEntityWorld() instanceof ServerWorld)) {
            return null;
        } else {
            ServerWorld мир = (ServerWorld) боря.getEntityWorld();
""",
    ),
    (
        "net/donila/friend/okno/ОкноБориСущества.java",
        """        if (e instanceof LivingEntity живое) {
            return снятьЖивое(живое);
""",
        """        if (e instanceof LivingEntity) {
            LivingEntity живое = (LivingEntity) e;
            return снятьЖивое(живое);
""",
    ),
    (
        "net/donila/friend/okno/ОкноБориСущества.java",
        """        if (e instanceof FallingBlockEntity падает) {
            return Block.getRawIdFromState(падает.getBlockState());
        } else if (e instanceof AbstractDecorationEntity висит) {
            return висит.getHorizontalFacing().getId();
        } else {
            return e instanceof ExperienceOrbEntity шарик ? шарик.getExperienceAmount() : 0;
        }
""",
        """        if (e instanceof FallingBlockEntity) {
            FallingBlockEntity падает = (FallingBlockEntity) e;
            return Block.getRawIdFromState(падает.getBlockState());
        } else if (e instanceof AbstractDecorationEntity) {
            AbstractDecorationEntity висит = (AbstractDecorationEntity) e;
            return висит.getHorizontalFacing().getId();
        } else {
            return e instanceof ExperienceOrbEntity ? ((ExperienceOrbEntity) e).getExperienceAmount() : 0;
        }
""",
    ),
    (
        "net/donila/friend/client/skills/SkillHover.java",
        """        SkillSounds.звук(switch (с.звукМеча() == null ? "weak" : с.звукМеча()) {
            case "strong" -> SoundEvents.ENTITY_PLAYER_ATTACK_STRONG;
            case "sweep" -> SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP;
            default -> SoundEvents.ENTITY_PLAYER_ATTACK_WEAK;
        }, this.н.громкостьЗначка(), 1.0);
""",
        """        String видЗвука = с.звукМеча() == null ? "weak" : с.звукМеча();
        SkillSounds.звук("strong".equals(видЗвука) ? SoundEvents.ENTITY_PLAYER_ATTACK_STRONG
                : "sweep".equals(видЗвука) ? SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP
                : SoundEvents.ENTITY_PLAYER_ATTACK_WEAK, this.н.громкостьЗначка(), 1.0);
""",
    ),
    (
        "net/donila/friend/place/Book.java",
        """        out.append(switch (note.whose.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> "твой";
            case 1 -> "чужой";
            case 2 -> "чей — не знаю";
        });
""",
        """        String чей;
        switch (note.whose.ordinal()) {
            case 0:
                чей = "твой";
                break;
            case 1:
                чей = "чужой";
                break;
            case 2:
                чей = "чей — не знаю";
                break;
            default:
                throw new IllegalStateException(null, null);
        }
        out.append(чей);
""",
    ),
    (
        "net/donila/friend/okno/ДелоСтрокой.java",
        "        ItemStack что = б.tasks().current() instanceof Мастерит м ? м.мастерит() : ItemStack.EMPTY;",
        "        ItemStack что = б.tasks().current() instanceof Мастерит ? ((Мастерит) б.tasks().current()).мастерит() : ItemStack.EMPTY;",
    ),
    (
        "net/donila/friend/okno/ОкноБориСущества.java",
        "e instanceof PlayerEntity игрок ? игрок.getGameProfile() : null,",
        "e instanceof PlayerEntity ? ((PlayerEntity) e).getGameProfile() : null,",
    ),
    (
        "net/donila/friend/task/Земледелие.java",
        """        String имя = switch (путь) {
            case "wheat_seeds" -> "wheat";
            case "carrot" -> "carrots";
            case "potato" -> "potatoes";
            case "beetroot_seeds" -> "beetroots";
            case "melon_seeds" -> "melon_stem";
            case "pumpkin_seeds" -> "pumpkin_stem";
            case "torchflower_seeds" -> "torchflower_crop";
            case "pitcher_pod" -> "pitcher_crop";
            default -> null;
        };
""",
        """        String имя;
        switch (путь) {
            case "wheat_seeds":
                имя = "wheat";
                break;
            case "carrot":
                имя = "carrots";
                break;
            case "potato":
                имя = "potatoes";
                break;
            case "beetroot_seeds":
                имя = "beetroots";
                break;
            case "melon_seeds":
                имя = "melon_stem";
                break;
            case "pumpkin_seeds":
                имя = "pumpkin_stem";
                break;
            case "torchflower_seeds":
                имя = "torchflower_crop";
                break;
            case "pitcher_pod":
                имя = "pitcher_crop";
                break;
            default:
                имя = null;
                break;
        }
""",
    ),
    (
        "net/donila/friend/face/FacePanel.java",
        "exchange.getRequestBody().readNBytes(0x100001)",
        "net.donila.friend.J8.readNBytes(exchange.getRequestBody(), 0x100001)",
    ),
    (
        "net/donila/friend/talk/Lines.java",
        'текст.append(текст.isEmpty() ? "" : " ")',
        'текст.append(текст.length() == 0 ? "" : " ")',
    ),
    (
        "net/donila/friend/entity/BoryaEntity.java",
        "this.getSleepingPosition().isEmpty()",
        "!this.getSleepingPosition().isPresent()",
    ),
]

# The one switch expression that lives inside a parenthesised assignment in an
# `if` condition: `if (да = (switch (условие = iterator.next()) { ... })) {`.
LINES_FILE = "net/donila/friend/talk/Lines.java"
LINES_PREFIX = "if (да = (switch (условие = iterator.next()) {"


def apply_sites():
    changed = 0
    missing = []
    for rel, old, new in SITES:
        path = ROOT / rel
        text = path.read_text(encoding="utf-8")
        if old not in text:
            missing.append(rel)
            continue
        text = text.replace(old, new, 1)
        path.write_text(text, encoding="utf-8")
        changed += 1
    return changed, missing


def fix_lines():
    path = ROOT / LINES_FILE
    text = path.read_text(encoding="utf-8")
    idx = text.find(LINES_PREFIX)
    if idx < 0:
        return 0
    # Locate the switch body and its terminator `)) {`.
    sw = text.index("switch (", idx)
    par = T.find_matching(text, sw + len("switch "))
    brace = text.index("{", par)
    end = T.find_matching(text, brace)
    body = text[brace + 1:end]
    tail = text[end + 1:]
    m = tail.lstrip()
    if not m.startswith("))"):
        return 0
    used = len(tail) - len(m)
    rest = m[2:].lstrip()

    segments = T.split_cases(body)
    out = []
    for seg in segments:
        ai = T.arrow_index(seg)
        if ai < 0 or not T.case_is_arrow(seg):
            # Already a classic `case X:` segment.
            out.append(seg.rstrip())
            continue
        lab = T.labels(seg[:ai])
        out.append(T.emit_case(lab, seg[ai + 2:], lambda e: "да = " + e + "; break;", "            "))

    selector = text[sw + len("switch ("):par]
    indent = "            "
    classic = ("switch (" + selector + ") {\n" + "\n".join(out) + "\n" + indent + "}")
    head = text[:idx]
    new = head + classic + "\n" + indent + "if (да) " + rest
    path.write_text(new, encoding="utf-8")
    return 1


def fix_stackwalker():
    """`Откуда` uses StackWalker (Java 9); Java 8 has Throwable#getStackTrace."""
    path = ROOT / "net/donila/friend/debug/Откуда.java"
    text = path.read_text(encoding="utf-8")
    field = "    private static final StackWalker ХОДОК = StackWalker.getInstance();\n"
    if field not in text:
        return 0
    text = text.replace(field, "", 1)
    m = re.search(r"return ХОДОК\.walk\((.*?)\);\n", text, re.DOTALL)
    if not m:
        return 0
    body = m.group(1)
    open_idx = body.index("->") + 2
    chain = body[open_idx:].strip()
    # The lambda parameter (`кадры.`) must go: we stream a StackTraceElement[].
    chain = re.sub(r'^[A-Za-zА-Яа-я_]\w*\.', '', chain, count=1)
    replacement = ("return java.util.Arrays.stream(new Throwable().getStackTrace())\n"
                   "                ." + chain + ";\n")
    text = text[:m.start()] + replacement + text[m.end():]
    path.write_text(text, encoding="utf-8")
    return 1


def main():
    changed, missing = apply_sites()
    lines_fixed = fix_lines()
    stackwalker = fix_stackwalker()
    print("post-fix sites applied: %d, missing: %d, Lines switch: %d, stackwalker: %d"
          % (changed, len(missing), lines_fixed, stackwalker))
    for m in missing:
        print("  MISSING:", m)


if __name__ == "__main__":
    main()
