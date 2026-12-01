#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Rebuilds build/common-mcp.jar: rewrite mixins to SRG, compile for Java 8, remap to MCP.

Usage: python tools/build-forge.py [--skip-mixin]
"""
import io
import os
import shutil
import subprocess
import sys

sys.stdout.reconfigure(encoding="utf-8")

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
BUILD = os.path.join(ROOT, "forge", "build")
SRC8 = os.path.join(BUILD, "src8")
CLASSES = os.path.join(BUILD, "common8", "classes")
MCP = os.path.join(BUILD, "common8-mcp")
COMMON_JAR = os.path.join(BUILD, "common-mcp.jar")
JDK = r"D:\need\projects\mods\_tools\jdk\jdk-21.0.13.1+2\bin"
JAVAC = os.path.join(JDK, "javac.exe")
JAVA = os.path.join(JDK, "java.exe")


def lib_jars():
    base = r"D:\need\projects\mods\_tools\mc\libraries"
    out = []
    for dirpath, _dirs, files in os.walk(base):
        for entry in files:
            if entry.endswith(".jar"):
                out.append(os.path.join(dirpath, entry))
    return out


def mc_jar():
    base = os.path.join(ROOT, "fabric", ".gradle", "loom-cache", "minecraftMaven")
    best = None
    for dirpath, _dirs, files in os.walk(base):
        for entry in files:
            if entry.endswith(".jar") and "yarn" in entry:
                best = os.path.join(dirpath, entry)
    return best


def dump_hierarchy():
    """class -> supertypes, so the remapper can resolve inherited member calls."""
    sys.path.insert(0, HERE)
    import mixin_srg
    supers = mixin_srg.load_supers(mixin_srg.find_mc_jar(ROOT))
    path = os.path.join(BUILD, "mc-hierarchy.tsv")
    with io.open(path, "w", encoding="utf-8", newline="\n") as fh:
        for name, parents in supers.items():
            clean = [p for p in (parents or []) if p]
            fh.write(name + "\t" + ",".join(clean) + "\n")
    print("hierarchy rows: %d" % len(supers))
    return path


def run(cmd, **kwargs):
    proc = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, **kwargs)
    text = None
    for enc in ("utf-8", "cp1251", "cp866"):
        try:
            text = proc.stdout.decode(enc)
            break
        except UnicodeDecodeError:
            continue
    if text is None:
        text = proc.stdout.decode("utf-8", "replace")
    return proc.returncode, text



def build_mapping_tables():
    """Runs MappingTool over an empty directory: only the yarn->SRG tables are written.

    tools/mixin_srg.py needs those tables before the sources can be compiled, and the
    regular pass needs compiled classes, so the tables are produced once up front.
    """
    asm = []
    for dirpath, _dirs, files in os.walk(os.path.expanduser(
            r"~/.gradle/caches/modules-2/files-2.1/org.ow2.asm")):
        for entry in files:
            if entry.startswith("asm") and entry.endswith("-9.9.1.jar"):
                asm.append(os.path.join(dirpath, entry))
    asm_cp = ";".join(asm)
    tool_classes = os.path.join(HERE, "classes")
    os.makedirs(tool_classes, exist_ok=True)
    code, out = run([JAVAC, "-nowarn", "-encoding", "UTF-8", "-cp", asm_cp,
                     "-d", tool_classes, os.path.join(HERE, "MappingTool.java")])
    if code != 0:
        print(out)
        sys.exit("MappingTool compile failed")
    empty = os.path.join(BUILD, "empty")
    os.makedirs(empty, exist_ok=True)
    code, out = run([JAVA, "-cp", tool_classes + ";" + asm_cp, "MappingTool",
                     os.path.join(BUILD, "mappings", "intermediary.tiny"),
                     os.path.join(BUILD, "mappings", "yarn.tiny"),
                     os.path.join(BUILD, "extractSrg", "output.srg"),
                     os.path.join(BUILD, "createMcpToSrg", "output.tsrg"),
                     empty, os.path.join(BUILD, "empty-out"),
                     os.path.join(BUILD, "mappings", "joined-mcp.tiny"),
                     os.path.join(BUILD, "mcfriend.refmap.json"),
                     os.path.join(BUILD, "named-to-srg.tsrg"),
                     os.path.join(BUILD, "named-members.tsv")])
    print(out.strip())
    if code != 0:
        sys.exit("mapping tables failed")


def main():
    skip_mixin = "--skip-mixin" in sys.argv
    if "--tables-only" in sys.argv:
        build_mapping_tables()
        return

    if not skip_mixin:
        code, out = run([sys.executable, os.path.join(HERE, "mixin_srg.py")])
        print(out.strip().splitlines()[-1] if out.strip() else "")
        if code != 0:
            print(out)
            sys.exit("mixin rewrite failed")

    sources = []
    for dirpath, _dirs, files in os.walk(SRC8):
        for entry in files:
            if entry.endswith(".java"):
                sources.append(os.path.join(dirpath, entry))
    if not sources:
        sys.exit("no sources in " + SRC8)

    if os.path.isdir(os.path.join(BUILD, "common8")):
        shutil.rmtree(os.path.join(BUILD, "common8"))
    os.makedirs(CLASSES, exist_ok=True)

    classpath = ";".join([mc_jar()] + lib_jars())
    argfile = os.path.join(BUILD, "javac-args8.txt")
    with io.open(argfile, "w", encoding="utf-8", newline="\n") as fh:
        fh.write("\n".join('"%s"' % s.replace("\\", "/") for s in sources))

    cmd = [JAVAC, "-J-Dstdout.encoding=UTF-8", "-J-Dstderr.encoding=UTF-8",
           "-encoding", "UTF-8", "--release", "8", "-proc:none", "-nowarn",
           "-Xmaxerrs", "10000", "-d", CLASSES, "-cp", classpath, "@" + argfile]
    code, out = run(cmd, cwd=ROOT)
    io.open(os.path.join(ROOT, "javac8.log"), "w", encoding="utf-8", newline="\n").write(out)
    errors = out.count(": error:")
    print("javac: exit %d, errors %d, sources %d" % (code, errors, len(sources)))
    if errors:
        for line in [l for l in out.splitlines() if ": error:" in l][:40]:
            print("  " + line)
        sys.exit("compile failed")

    asm = []
    for dirpath, _dirs, files in os.walk(os.path.expanduser(r"~/.gradle/caches/modules-2/files-2.1/org.ow2.asm")):
        for entry in files:
            if entry.startswith("asm") and entry.endswith("-9.9.1.jar"):
                asm.append(os.path.join(dirpath, entry))
    asm_cp = ";".join(asm)
    tool_classes = os.path.join(HERE, "classes")
    os.makedirs(tool_classes, exist_ok=True)
    code, out = run([JAVAC, "-nowarn", "-encoding", "UTF-8", "-cp", asm_cp,
                     "-d", tool_classes, os.path.join(HERE, "MappingTool.java")])
    if code != 0:
        print(out)
        sys.exit("MappingTool compile failed")

    code, out = run([JAVA, "-cp", tool_classes + ";" + asm_cp, "MappingTool",
                     os.path.join(BUILD, "mappings", "intermediary.tiny"),
                     os.path.join(BUILD, "mappings", "yarn.tiny"),
                     os.path.join(BUILD, "extractSrg", "output.srg"),
                     os.path.join(BUILD, "createMcpToSrg", "output.tsrg"),
                     CLASSES, MCP,
                     os.path.join(BUILD, "mappings", "joined-mcp.tiny"),
                     os.path.join(BUILD, "mcfriend.refmap.json"),
                     os.path.join(BUILD, "named-to-srg.tsrg"),
                     os.path.join(BUILD, "named-members.tsv"),
                     dump_hierarchy()])
    print(out.strip())
    if code != 0:
        sys.exit("remap failed")

    if os.path.exists(COMMON_JAR):
        os.remove(COMMON_JAR)
    code, out = run([os.path.join(JDK, "jar.exe"), "cf", COMMON_JAR, "-C", MCP, "."])
    if code != 0:
        print(out)
        sys.exit("jar failed")
    resources = os.path.join(ROOT, "common", "src", "main", "resources")
    code, out = run([os.path.join(JDK, "jar.exe"), "uf", COMMON_JAR, "-C", resources, "."])
    print("common-mcp.jar: %.2f MB" % (os.path.getsize(COMMON_JAR) / 1048576.0))


if __name__ == "__main__":
    main()
