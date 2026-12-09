#!/usr/bin/env bash
# Cliente Forge 1.20.1 (runClient, Xvfb + Mesa) entra no mundo que o teste do servidor criou, nasce cercado por uma
# entidade de cada tipo do mod e fica levando golpe por um tempo. Tira prints e falha em crash, erro de mixin,
# exceção de render/tick ou se não chegar a entrar no mundo.
set -uo pipefail
ROOT=$(pwd)
OUT="$ROOT/ci-out"
mkdir -p "$OUT/prints" run/saves
rm -rf run/saves/smoke
cp -r run-smoke/world run/saves/smoke
rm -f run/saves/smoke/session.lock
cp run-smoke/entidades.txt "$OUT/"

# datapack: na entrada do jogador invoca tudo em volta; resistência pra ele aguentar
DP=run/saves/smoke/datapacks/smoke
mkdir -p "$DP/data/smoke/functions" "$DP/data/minecraft/tags/functions"
echo '{"pack":{"pack_format":15,"description":"smoke"}}' > "$DP/pack.mcmeta"
echo '{"values":["smoke:tick"]}' > "$DP/data/minecraft/tags/functions/tick.json"
cat > "$DP/data/smoke/functions/tick.mcfunction" <<'MC'
execute as @a[tag=!smk] at @s run function smoke:spawn
tag @a add smk
effect give @a minecraft:resistance 10 4 true
effect give @a minecraft:regeneration 10 4 true
effect give @a minecraft:saturation 10 0 true
MC
{
  echo "gamemode survival @s"
  echo "time set day"
  echo "weather clear"
  n=0
  while read -r e; do
    a=$(( n * 360 / $(wc -l < run-smoke/entidades.txt) ))
    r=$(( 8 + (n % 4) * 8 ))
    x=$(python3 -c "import math;print(round($r*math.cos(math.radians($a)),1))")
    z=$(python3 -c "import math;print(round($r*math.sin(math.radians($a)),1))")
    echo "summon soulsbattlegrounds:$e ~$x ~1 ~$z"
    n=$((n + 1))
  done < run-smoke/entidades.txt
  echo "say smoke: mobs invocados"
} > "$DP/data/smoke/functions/spawn.mcfunction"

cat > run/options.txt <<'OPT'
onboardAccessibility:false
pauseOnLostFocus:false
renderDistance:6
simulationDistance:6
tutorialStep:none
narrator:0
soundCategory_master:0.0
joinedFirstServer:true
skipMultiplayerWarning:true
fullscreen:false
OPT

Xvfb :99 -screen 0 1280x720x24 > /dev/null 2>&1 &
XPID=$!
export DISPLAY=:99
sleep 2
timeout 1500 ./gradlew runClient -PquickPlay=smoke --no-daemon > "$OUT/gradle-client.log" 2>&1 &
GPID=$!
LOG=run/logs/latest.log
joined=0
stuck=0
for i in $(seq 1 1200); do
  if [ -f "$LOG" ] && grep -q 'smoke: mobs invocados' "$LOG"; then joined=1; break; fi
  if ! kill -0 $GPID 2>/dev/null; then break; fi
  # parado numa tela de confirmação antes do servidor integrado (ex.: aviso de configurações experimentais)
  if [ -f "$LOG" ] && grep -q 'Loaded [0-9]* advancements' "$LOG" && ! grep -q 'Starting integrated minecraft server' "$LOG"; then
    stuck=$((stuck + 1))
    if [ $stuck = 30 ] || [ $stuck = 60 ] || [ $stuck = 90 ]; then
      import -display :99 -window root "$OUT/prints/tela-parada-$stuck.png" 2>/dev/null || true
      xdotool key Tab key Return 2>/dev/null || true
    fi
  fi
  sleep 1
done
if [ $joined = 1 ]; then
  for k in 1 2 3 4 5 6 7 8; do
    sleep 12
    import -display :99 -window root "$OUT/prints/print-$k.png" 2>/dev/null || true
  done
fi
# fecha: mata só o que este script abriu
pkill -TERM -P $GPID 2>/dev/null; kill $GPID 2>/dev/null
pkill -f 'net.minecraftforge.bootstrap|forgeclientuserdev|cpw.mods.bootstraplauncher' 2>/dev/null
sleep 5
kill $XPID 2>/dev/null
cp -f run/logs/latest.log "$OUT/client.log" 2>/dev/null || true
mkdir -p "$OUT/crash" && cp -f run/crash-reports/* "$OUT/crash/" 2>/dev/null || true

echo "--- erros do cliente ---"
grep -nE 'Mixin apply|InvalidInjectionException|InvalidMixinException|NoClassDefFoundError|NoSuchMethodError|NoSuchFieldError|AbstractMethodError|IllegalAccessError|ClassCastException|Exception (in|while) (render|ticking)|Unreported exception|Encountered an unexpected exception|Shader .* error|Failed to (load|create|compile)|Couldn.t (load|compile)|ERROR\]' "$OUT/client.log" | head -120
for c in "$OUT"/crash/*; do [ -f "$c" ] && head -120 "$c"; done
if [ $joined != 1 ]; then echo "CLIENTE NAO ENTROU NO MUNDO"; tail -150 "$OUT/client.log" 2>/dev/null; tail -60 "$OUT/gradle-client.log"; exit 1; fi
if ls "$OUT"/crash/* >/dev/null 2>&1; then exit 1; fi
if grep -qE 'reflexao SRG FALHOU|Mixin apply failed|InvalidInjectionException|InvalidMixinException|NoSuchMethodError|NoSuchFieldError|AbstractMethodError|Unreported exception' "$OUT/client.log"; then exit 1; fi
echo "CLIENTE ENTROU, RODOU OS MOBS E NAO QUEBROU"
