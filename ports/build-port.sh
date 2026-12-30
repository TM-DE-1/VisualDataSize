#!/usr/bin/env bash
# build-port.sh <mc-version> — build VisualDataSize port for one Minecraft version.
set -euo pipefail

ROOT=/home/tom/projekts/mcmods/VisualDataSize-1.3.2-updated
MC="$1"
TMPL="$ROOT/ports/templates"
WT="$ROOT/ports/wt-$MC"
LOGDIR="$ROOT/ports/logs"
OUT="$ROOT/ports/builds"
MOD_VERSION=1.4.0
mkdir -p "$LOGDIR" "$OUT"

JAVA17=/home/tom/.local/java/jdk-17.0.21.1+2
JAVA21=/home/tom/.local/java/jdk-21.0.13.1+2

# era loom gradle jdk loader fapi modmenu java_rel java_dep mc_range advcheck configscreen
case "$MC" in
  1.16.5)  ERA=A  LOOM=0.11.34 GRADLE=7.6.4  JDK=$JAVA17 LOADER=0.14.24 FAPI=0.42.0+1.16    MODMENU=1.16.23  JREL=8  JDEP=">=8"  R=">=1.16.2- <1.17-"   ADV="flag.isAdvanced()"          CS=eraA   ;;
  1.17.1)  ERA=A  LOOM=0.11.34 GRADLE=7.6.4  JDK=$JAVA17 LOADER=0.20.1  FAPI=0.46.1+1.17    MODMENU=2.0.17   JREL=16 JDEP=">=16"  R=">=1.17- <1.18-"     ADV="context.isAdvanced()"          CS=eraA   ;;
  1.18.2)  ERA=A  LOOM=0.12.36 GRADLE=7.6.4  JDK=$JAVA17 LOADER=0.20.1  FAPI=0.77.0+1.18.2  MODMENU=3.2.5    JREL=17 JDEP=">=17"  R=">=1.18- <1.19-"     ADV="context.isAdvanced()"          CS=eraA   ;;
  1.19.2)  ERA=A  LOOM=0.12.36 GRADLE=7.6.4  JDK=$JAVA17 LOADER=0.20.1  FAPI=0.77.0+1.19.2  MODMENU=4.1.2    JREL=17 JDEP=">=17"  R=">=1.19- <1.19.3-"   ADV="context.isAdvanced()"          CS=eraA   ;;
  1.19.4)  ERA=A  LOOM=1.2.5   GRADLE=8.5    JDK=$JAVA17 LOADER=0.20.1  FAPI=0.87.2+1.19.4  MODMENU=6.3.1    JREL=17 JDEP=">=17"  R=">=1.19.3- <1.20-"   ADV="context.isAdvanced()"      CS=eraBC   ;;
  1.20.1)  ERA=A  LOOM=1.2.5   GRADLE=8.5    JDK=$JAVA17 LOADER=0.20.1  FAPI=0.92.13+1.20.1 MODMENU=7.2.2    JREL=17 JDEP=">=17"  R=">=1.20- <1.20.2-"   ADV="context.isAdvanced()"      CS=eraBC   ;;
  1.20.4)  ERA=A  LOOM=1.6.9   GRADLE=8.7    JDK=$JAVA17 LOADER=0.20.1  FAPI=0.97.3+1.20.4  MODMENU=9.2.0    JREL=17 JDEP=">=17"  R=">=1.20.2- <1.20.5-" ADV="context.isAdvanced()"      CS=eraBC  ;;
  1.20.6)  ERA=B  LOOM=1.6.9   GRADLE=8.7    JDK=$JAVA21 LOADER=0.20.1  FAPI=0.100.8+1.20.6 MODMENU=10.0.0   JREL=21 JDEP=">=21"  R=">=1.20.5- <1.21-"   ADV="flag.isAdvanced()"          CS=eraBC  NEWTAG=Plain ;;
  1.21.1)  ERA=B  LOOM=1.7.1   GRADLE=8.8    JDK=$JAVA21 LOADER=0.20.1  FAPI=0.116.19+1.21.1 MODMENU=11.0.5  JREL=21 JDEP=">=21"  R=">=1.21- <1.21.2-"   ADV="flag.isAdvanced()"          CS=eraBC  NEWTAG=Plain ;;
  1.21.4)  ERA=B  LOOM=1.9.2   GRADLE=8.11.1 JDK=$JAVA21 LOADER=0.20.1  FAPI=0.119.4+1.21.4 MODMENU=13.0.4   JREL=21 JDEP=">=21"  R=">=1.21.2- <1.21.5-" ADV="flag.isAdvanced()"          CS=eraBC  NEWTAG=Plain   ;;
  1.21.5)  ERA=B  LOOM=1.10.2  GRADLE=8.12   JDK=$JAVA21 LOADER=0.20.1  FAPI=0.128.2+1.21.5 MODMENU=14.0.2   JREL=21 JDEP=">=21"  R=">=1.21.5- <1.21.6-" ADV="flag.isAdvanced()"          CS=eraBC  NEWTAG=Plain   ;;
  1.21.8)  ERA=B  LOOM=1.11.6  GRADLE=8.14.2 JDK=$JAVA21 LOADER=0.20.1  FAPI=0.136.1+1.21.8 MODMENU=15.0.2   JREL=21 JDEP=">=21"  R=">=1.21.6- <1.21.9-" ADV="flag.isAdvanced()"          CS=eraBC  NEWTAG=Plain   ;;
  1.21.11) ERA=B  LOOM=1.13.3  GRADLE=8.14.3 JDK=$JAVA21 LOADER=0.20.1  FAPI=0.141.7+1.21.11 MODMENU=17.0.1  JREL=21 JDEP=">=21"  R=">=1.21.9- <26-"     ADV="flag.isAdvanced()"          CS=eraBC  NEWTAG=Plain   ;;
  *) echo "unknown target: $MC" >&2; exit 1 ;;
esac

DESC="Client-side tool that shows the exact serialized data size of the current ItemStack."
LOOM_PLUGIN="fabric-loom"
 # legacy plugin id "fabric-loom" resolves on all Loom versions via Gradle Plugin Portal

# --- worktree/branch -------------------------------------------------------
cd "$ROOT/repo"
if [ ! -d "$WT" ]; then
  if git show-ref --verify --quiet "refs/heads/mc/$MC"; then
    git worktree add "$WT" "mc/$MC"
  else
    git worktree add "$WT" -b "mc/$MC" main
  fi
fi
cd "$WT"
git checkout -- . 2>/dev/null || true

# --- sources ---------------------------------------------------------------
SRC=src/main/java/de/visualdatasize
if [ "$ERA" = A ]; then
  CP=$TMPL/eraA/ItemSizeCalculator.java
  CV=$TMPL/eraA/VisualDataSizeClient.java
  CM=$TMPL/eraA/ModConfig.java
  case "$MC" in 1.16.5|1.17.1|1.18.2) CV=$TMPL/eraA116/VisualDataSizeClient.java ;; esac
else
  CP=$TMPL/eraB/ItemSizeCalculator.java
  CV=$TMPL/eraB/VisualDataSizeClient.java
  CM=$TMPL/eraB/ModConfig.java
fi
cp "$CP" "$SRC/ItemSizeCalculator.java"
cp "$CV" "$SRC/VisualDataSizeClient.java"
cp "$CM" "$SRC/ModConfig.java"
cp "$TMPL/$CS/ConfigScreen.java" "$SRC/client/ConfigScreen.java"
CSF="$SRC/client/ConfigScreen.java"
case "$MC" in
  1.16.5|1.17.1|1.18.2)  # Component.literal() only exists from 1.19.2
    sed -i 's/Component\.literal(/new TextComponent(/g; s#import net\.minecraft\.network\.chat\.Component;#import net.minecraft.network.chat.Component;\nimport net.minecraft.network.chat.TextComponent;#' "$CSF" ;;&
  1.17.1|1.18.2|1.19.2)  # Screen.addButton was addRenderableWidget from 1.17 on
    sed -i 's/addButton(/addRenderableWidget(/g' "$CSF" ;;
esac

# ItemStack codec name differs: FULL_CODEC existed 1.20.5-1.21.1, merged into CODEC in 1.21.2+
CODEC=CODEC

T3=""
case "$MC" in 1.17.1|1.18.2|1.19.2|1.19.4|1.20.1|1.20.4) T3=1 ;; esac
KEYS=getAllKeys
case "$MC" in 1.21.5|1.21.8|1.21.11) KEYS=keySet ;; esac
python3 - "$SRC" "$ADV" "${NEWTAG:-}" "$CODEC" "$T3" "$KEYS" <<'EOF'
import sys, pathlib
src, adv, newtag, codec, t3, keys = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4], sys.argv[5], sys.argv[6]
p = pathlib.Path(src, "ItemSizeCalculator.java")
t = p.read_text().replace("__COMPOUND_KEYS__", keys)
p.write_text(t)
p = pathlib.Path(src, "VisualDataSizeClient.java")
t = p.read_text().replace("__ADV_CHECK__", adv)
if t3:
    t = t.replace("(stack, context, flag, lines)", "(stack, context, lines)")
p.write_text(t)
p = pathlib.Path(src, "ItemSizeCalculator.java")
t = p.read_text().replace("__ITEM_CODEC__", codec)
if newtag == "Mutable":
    t = t.replace("__NEW_TAG_IMPORT__", "import net.minecraft.nbt.MutableCompoundTag;")
    t = t.replace("__NEW_TAG__", "new MutableCompoundTag()")
elif newtag == "Plain":
    t = t.replace("__NEW_TAG_IMPORT__", "")
    t = t.replace("__NEW_TAG__", "new CompoundTag()")
p.write_text(t)
EOF

# --- gradle ----------------------------------------------------------------
cp "$ROOT/repo/settings.gradle" settings.gradle
cp "$ROOT/repo/gradle/wrapper/gradle-wrapper.jar" gradle/wrapper/gradle-wrapper.jar
sed -E "s#distributionUrl=.*#distributionUrl=https\\\\://services.gradle.org/distributions/gradle-$GRADLE-bin.zip#" \
  "$ROOT/repo/gradle/wrapper/gradle-wrapper.properties" > gradle/wrapper/gradle-wrapper.properties

cat > gradle.properties <<EOF
org.gradle.jvmargs=-Xmx2G
org.gradle.parallel=true
org.gradle.configuration-cache=false

minecraft_version=$MC
loader_version=$LOADER
loom_version=$LOOM
fabric_api_version=$FAPI
modmenu_version=$MODMENU

mod_version=$MOD_VERSION
maven_group=de.visualdatasize
mod_id=visualdatasize
java_release=$JREL
EOF

cat > build.gradle <<EOF
plugins {
    id '$LOOM_PLUGIN' version "\${loom_version}"
}

group = project.maven_group
version = project.mod_version

base {
    archivesName = "visualdatasize-mc\${project.minecraft_version}".toString()
}

repositories {
    mavenCentral()
    maven {
        name = 'Fabric'
        url = 'https://maven.fabricmc.net/'
    }
    maven {
        name = 'TerraformersMC'
        url = 'https://maven.terraformersmc.com/releases/'
    }
    maven {
        name = 'Nucleoid'
        url = 'https://maven.nucleoid.xyz/'
    }
    exclusiveContent {
        forRepository { maven { name = 'Nucleoid'; url = 'https://maven.nucleoid.xyz/' } }
        filter { includeGroup 'eu.pb4' }
    }
}

dependencies {
    minecraft "com.mojang:minecraft:\${project.minecraft_version}"
    mappings loom.officialMojangMappings()
    modImplementation "net.fabricmc:fabric-loader:\${project.loader_version}"
    modImplementation "net.fabricmc.fabric-api:fabric-api:\${project.fabric_api_version}"
    modCompileOnly "com.terraformersmc:modmenu:\${project.modmenu_version}"
}

processResources {
    inputs.property 'version', project.version
    filesMatching('fabric.mod.json') {
        expand version: project.version
    }
}

tasks.withType(JavaCompile).configureEach {
    options.release = project.java_release as int
    options.encoding = 'UTF-8'
}

java {
    withSourcesJar()
}

jar {
    from('LICENSE') {
        rename { "\${it}_\${project.mod_id}" }
    }
}
EOF

# --- fabric.mod.json -------------------------------------------------------
FMJ=src/main/resources/fabric.mod.json
if [ "$ERA" = A ]; then SLOTDESC="Data"; else SLOTDESC="Data"; fi
cat > "$FMJ" <<EOF
{
  "schemaVersion": 1,
  "id": "visualdatasize",
  "version": "\${version}",
  "name": "VisualDataSize",
  "description": "$DESC",
  "authors": [
    "TM_DE"
  ],
  "license": "CC0-1.0",
  "icon": "assets/visualdatasize/icon.png",
  "environment": "client",
  "entrypoints": {
    "client": [
      "de.visualdatasize.VisualDataSizeClient"
    ],
    "modmenu": [
      "de.visualdatasize.ModMenuIntegration"
    ]
  },
  "depends": {
    "fabricloader": "$([ "$MC" = 1.16.5 ] && echo ">=0.14.0" || ([ "$ERA" = A ] && echo ">=0.12.0" || echo ">=0.15.0"))",
    "minecraft": "$R",
    "java": "$JDEP",
    "fabric-api": "*"
  },
  "suggests": {
    "modmenu": "*"
  }
}
EOF

# --- build -----------------------------------------------------------------
chmod +x gradlew
export JAVA_HOME=$JDK
export PATH=$JAVA_HOME/bin:$PATH
./gradlew --no-daemon build > "$LOGDIR/$MC.log" 2>&1 || {
  echo "BUILD FAILED for $MC — log: $LOGDIR/$MC.log" >&2
  tail -40 "$LOGDIR/$MC.log" >&2
  exit 1
}

JAR=$(ls build/libs/visualdatasize-mc"$MC"-*.jar 2>/dev/null | grep -v sources | head -1)
cp "$JAR" "$OUT/visualdatasize-$MOD_VERSION-mc$MC.jar"
python3 -c "import zipfile,sys; [print(n) for n in zipfile.ZipFile(sys.argv[1]).namelist()]" "$OUT/visualdatasize-$MOD_VERSION-mc$MC.jar" > "$LOGDIR/$MC.jarlist"

# --- commit ----------------------------------------------------------------
git add -A
git -c user.name=TM_DE -c user.email=tm-de-1@users.noreply.github.com \
  commit -q -m "Port to Minecraft $MC (Fabric API $FAPI, Loom $LOOM, Gradle $GRADLE, Java $JREL)" || true

echo "OK $MC -> $OUT/visualdatasize-$MOD_VERSION-mc$MC.jar ($(du -h "$OUT/visualdatasize-$MOD_VERSION-mc$MC.jar" | cut -f1))"
