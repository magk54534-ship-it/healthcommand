#!/usr/bin/env python3
import pathlib, subprocess, shutil, zipfile, json, sys
ROOT = pathlib.Path(__file__).parent
HOME = pathlib.Path.home()
JDK = HOME / "workspace/titleblock-mod/jdk-25.0.5.1+2/bin"
MC = HOME / "workspace/titleblock-mod/build-all/26.3/client.jar"
LIBS = HOME / "workspace/titleblock-mod/build-all/26.3/libs"
DEPS = HOME / "workspace/titleblock-mod/build-all/deps"
OUT = ROOT / "healthcommand-1.0.0+26.3.jar"
CLASSES = ROOT / "build/classes"

cp = [str(MC),
      str(DEPS / "cloth-config-cloth-config-fabric-26.3.172.jar"),
      str(HOME / "workspace/titleblock-mod/libs/fabric-loader.jar"),
      str(HOME / "workspace/titleblock-mod/libs/modmenu.jar"),
      str(HOME / "workspace/titleblock-mod/libs/sponge-mixin.jar")]
cp += [str(p) for p in sorted(LIBS.glob("*.jar"))]
cp += [str(p) for p in sorted((HOME / "workspace/titleblock-mod/libs").glob("*.jar"))]

if CLASSES.exists(): shutil.rmtree(CLASSES)
CLASSES.mkdir(parents=True)
sources = [str(p) for p in (ROOT / "src/main/java").rglob("*.java")]
cmd = [str(JDK / "javac"), "-encoding", "UTF-8", "-cp", ":".join(cp), "-d", str(CLASSES)] + sources
print(" ".join(cmd))
subprocess.run(cmd, check=True)

res = ROOT / "src/main/resources"
with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as z:
    for p in sorted(CLASSES.rglob("*.class")):
        z.write(p, p.relative_to(CLASSES).as_posix())
    for p in sorted(res.rglob("*")):
        if p.is_file():
            z.write(p, p.relative_to(res).as_posix())

# verify
with zipfile.ZipFile(OUT) as z:
    names = z.namelist()
    mod = json.loads(z.read("fabric.mod.json"))
    assert mod["authors"] == ["?"], mod["authors"]
    assert mod["version"] == "1.0.0+26.3"
    for need in ["com/healthcommand/HealthCommandClient.class",
                 "com/healthcommand/HealthCommandConfig.class",
                 "com/healthcommand/ModMenuIntegration.class",
                 "com/healthcommand/mixin/MinecraftMixin.class",
                 "healthcommand.mixins.json",
                 "assets/healthcommand/lang/ko_kr.json",
                 "assets/healthcommand/lang/en_us.json",
                 "assets/healthcommand/icon.png"]:
        assert need in names, need
    print("\n".join(names))
print("OK", OUT, OUT.stat().st_size)
