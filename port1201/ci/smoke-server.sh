#!/usr/bin/env bash
# Sobe um servidor dedicado Forge 1.20.1 de verdade com o jar final (reobf, AT em SRG, refmap) + TerraBlender,
# invoca uma entidade de cada tipo do mod perto do spawn, deixa rodar e para. Falha se o servidor não chegar no
# "Done", se travar, ou se aparecer erro de mixin / exceção no tick.
set -uo pipefail
JAR="$(realpath "$1")"
FORGE=1.20.1-47.4.10
DIR=run-smoke
rm -rf "$DIR" && mkdir -p "$DIR/mods" && cd "$DIR"
curl -sSfL -o installer.jar "https://maven.minecraftforge.net/net/minecraftforge/forge/$FORGE/forge-$FORGE-installer.jar"
java -jar installer.jar --installServer > install.log 2>&1 || { tail -50 install.log; exit 1; }
curl -sSfL -o mods/terrablender.jar "https://api.modrinth.com/maven/maven/modrinth/terrablender/IfcgopfA/terrablender-IfcgopfA.jar"
cp "$JAR" mods/
echo "eula=true" > eula.txt
printf 'online-mode=false\nspawn-protection=0\nmax-tick-time=-1\n' > server.properties
# entidades do mod (pelas chaves de nome no en_us.json do jar)
unzip -p "$JAR" assets/soulsbattlegrounds/lang/en_us.json \
  | grep -oE '"entity\.soulsbattlegrounds\.[a-z0-9_]+"' | sed -E 's/"entity\.soulsbattlegrounds\.([a-z0-9_]+)"/\1/' \
  | sort -u > entidades.txt
echo "entidades: $(wc -l < entidades.txt)"
mkfifo cmd
exec 3<>cmd
timeout 900 java -Xmx3G @user_jvm_args.txt @libraries/net/minecraftforge/forge/$FORGE/unix_args.txt nogui <&3 > server.log 2>&1 &
PID=$!
ok=0
for i in $(seq 1 600); do
  if grep -q 'Done (' server.log; then ok=1; break; fi
  if ! kill -0 $PID 2>/dev/null; then break; fi
  sleep 1
done
if [ $ok = 1 ]; then
  echo "gamerule doMobLoot false" >&3
  n=0
  while read -r e; do
    x=$(( (n % 8) * 12 )); z=$(( (n / 8) * 12 ))
    echo "execute in minecraft:overworld positioned 0 120 0 run summon soulsbattlegrounds:$e ~$x ~ ~$z" >&3
    n=$((n + 1))
  done < entidades.txt
  sleep 40
  echo "kill @e[type=!minecraft:player]" >&3
  sleep 3
  echo "stop" >&3
  for i in $(seq 1 120); do kill -0 $PID 2>/dev/null || break; sleep 1; done
  if kill -0 $PID 2>/dev/null; then echo "SERVIDOR NAO PAROU (travou?)"; ok=2; kill -9 $PID; fi
fi
echo "--- erros encontrados no log ---"
grep -nE 'Mixin apply|MixinApplyError|InvalidInjectionException|InvalidMixinException|InjectionError|NoClassDefFoundError|ClassNotFoundException|NoSuchMethodError|NoSuchFieldError|AbstractMethodError|IllegalAccessError|Exception in server tick|Encountered an unexpected exception|Unknown entity|Failed to|ERROR\]' server.log | head -80
grep -nE -A4 "Errors in element|Caused by" server.log | grep -v "^\S*-\s*at " | head -80
for c in crash-reports/*; do [ -f "$c" ] && head -100 "$c"; done
grep -c 'Summoned new' server.log | sed 's/^/invocados: /'
if [ $ok != 1 ]; then echo "SERVIDOR NAO SUBIU OU TRAVOU"; tail -150 server.log; exit 1; fi
if ls crash-reports/* >/dev/null 2>&1; then exit 1; fi
if grep -qE 'Mixin apply failed|InvalidInjectionException|InvalidMixinException|Exception in server tick|NoSuchMethodError|NoSuchFieldError|AbstractMethodError' server.log; then exit 1; fi
echo "SERVIDOR SUBIU, RODOU OS MOBS E PAROU LIMPO"
