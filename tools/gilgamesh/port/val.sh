cd /home/user/battlegroundsmod/src/main/resources/assets/soulsbattlegrounds/shaders/core; mkdir -p /tmp/v
for n in ${@:-$(ls souls_gg_*.fsh | sed 's/.fsh//')}; do cp $n.fsh /tmp/v/$n.frag; a=/tmp/v/$n.frag; [ -f $n.vsh ] && cp $n.vsh /tmp/v/$n.vert && a="$a /tmp/v/$n.vert"; o=$(glslangValidator -l $a 2>&1 | grep ERROR | head -${L:-3}); [ -n "$o" ] && echo "== $n" && echo "$o"; done; echo ok
