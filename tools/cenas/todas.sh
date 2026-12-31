#!/bin/bash
# every cutscene again, four at a time: gera/todas.sh <folder of the Gojo page> <out folder>
cd "$(dirname "$0")/.."; mkdir -p "$2"
{ echo "$1 - sukuna_inicio"; for i in sukuna-final:sukuna_final bills-abertura:bills_inicio bills-final:bills_final madara-abertura:madara_inicio madara-final:madara_final pain-abertura:pain_inicio pain-final:pain_final; do echo "site ${i%%:*} ${i##*:}"; done; } | xargs -P 4 -L 1 bash -c 'timeout 200 node gera/exporta.js $0 $1 '"$2"'/$2.bin 2>&1 | tail -3 | sed "s/^/$2: /"'
