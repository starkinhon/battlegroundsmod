package com.starkinhon.soulsdev;

import com.starkinhon.battlegroundsmod.universe.NarutoActivities;
import com.starkinhon.battlegroundsmod.world.NarutoSites;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.VoxelShape;

// Dá pra completar? Anda pelo mundo de verdade como um jogador sem poder nenhum (pula 1 bloco, cai até 3, escada de mão, cipó, água),
// partindo de fora da estrutura, e diz a distância a pé até cada marca da missão, o tempo dos desafios com relógio e se os
// inimigos nascem em lugar de onde dá pra chegar neles. "/dev missao <tipo> prova".
final class DevCaminho {
    private static final double CORRE = 5.6, ANDA = 4.3;
    private final ServerLevel level;
    private final NarutoSites.Site site;
    private final int raio;
    private final Map<Long, Double> chao = new HashMap<>();
    // o que a própria missão abre (a parede da Torre, a pedra do Esconderijo) conta como aberto
    private final java.util.Set<BlockPos> abre = new java.util.HashSet<>();
    private final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<double[]> formas = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();

    private DevCaminho(ServerLevel level, NarutoSites.Site site, int raio, boolean aberto) {
        this.level = level;
        this.site = site;
        this.raio = raio;
        for (String m : aberto ? new String[] {"wall", "glyph", "boulder", "boulder_seal"} : new String[0]) {
            abre.addAll(site.mark(m));
        }
    }

    // de onde até onde o bloco é sólido, se sobe como escada e se tem água
    private double[] forma(int x, int y, int z) {
        long k = BlockPos.asLong(x, y, z);
        double[] f = formas.get(k);
        if (f == null) {
            BlockPos p = new BlockPos(x, y, z);
            BlockState s = abre.contains(p) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : level.getBlockState(p);
            VoxelShape v = s.isAir() || s.getBlock() instanceof DoorBlock ? net.minecraft.world.phys.shapes.Shapes.empty() : s.getCollisionShape(level, p);
            f = new double[] {v.isEmpty() ? 9 : v.min(Direction.Axis.Y), v.isEmpty() ? 0 : v.max(Direction.Axis.Y), s.is(BlockTags.CLIMBABLE) ? 1 : 0, s.getFluidState().isEmpty() ? 0 : 1};
            formas.put(k, f);
        }
        return f;
    }

    private double topo(int x, int y, int z) {
        return forma(x, y, z)[1];
    }

    private double base(int x, int y, int z) {
        return forma(x, y, z)[0];
    }

    private boolean livre(int x, int z, double de, double ate) {
        for (int y = (int) Math.floor(de) - 1; y <= (int) Math.floor(ate - 1e-4); y++) {
            double t = topo(x, y, z);
            if (t > 0 && y + t > de + 1e-4 && y + base(x, y, z) < ate - 1e-4) {
                return false;
            }
        }
        return true;
    }

    private boolean sobe(int x, int y, int z) {
        return forma(x, y, z)[2] > 0;
    }

    private boolean agua(int x, int y, int z) {
        return forma(x, y, z)[3] > 0;
    }

    // a distância a pé de um ponto (ou de vários) até cada lugar onde dá pra pisar
    private Map<Long, Integer> anda(List<BlockPos> de, int cai) {
        Map<Long, Integer> d = new HashMap<>();
        ArrayDeque<BlockPos> q = new ArrayDeque<>();
        for (BlockPos p : de) {
            d.put(p.asLong(), 0);
            chao.putIfAbsent(p.asLong(), p.getY() + Math.min(topo(p.getX(), p.getY(), p.getZ()), 0.99));
            q.add(p);
        }
        while (!q.isEmpty()) {
            BlockPos a = q.poll();
            int n = d.get(a.asLong()) + 1;
            double f = chao.get(a.asLong());
            int x = a.getX(), y = a.getY(), z = a.getZ();
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                int X = x + dir.getStepX(), Z = z + dir.getStepZ();
                if (Math.hypot(X - site.x(), Z - site.z()) > raio) {
                    continue;
                }
                for (int Y = y + 1; Y >= y - cai - 1; Y--) {
                    double t = topo(X, Y, Z);
                    double g = t > 0 ? Y + t : Double.NaN;
                    if (Double.isNaN(g)) {
                        double u = topo(X, Y - 1, Z);
                        if (u >= 1) {
                            g = Y - 1 + u;
                        } else if (agua(X, Y, Z) || sobe(X, Y, Z)) {
                            g = Y;
                        } else {
                            continue;
                        }
                    }
                    if (g - f > 1.25) {
                        continue;
                    }
                    double alto = Math.max(f, g);
                    if (livre(X, Z, g, alto + 1.8) && livre(x, z, f, alto + 1.8) && (f - g <= cai + 0.01 || agua(X, Y, Z))) {
                        poe(new BlockPos(X, (int) Math.floor(g + 1e-6), Z), g, n, d, q);
                    }
                    if (!agua(X, Y, Z)) {
                        break;
                    }
                }
            }
            if (sobe(x, y, z) || agua(x, y, z)) {
                for (int s = -1; s <= 1; s += 2) {
                    if (livre(x, z, y + s, y + s + 1.8)) {
                        poe(new BlockPos(x, y + s, z), y + s, n, d, q);
                    }
                }
            }
        }
        return d;
    }

    private void poe(BlockPos p, double g, int n, Map<Long, Integer> d, ArrayDeque<BlockPos> q) {
        if (d.putIfAbsent(p.asLong(), n) == null) {
            chao.putIfAbsent(p.asLong(), g);
            q.add(p);
        }
    }

    // o lugar de onde a mão alcança a marca (4,5 blocos do olho), e quanto andou
    private BlockPos alcanca(Map<Long, Integer> d, BlockPos m, double mao) {
        BlockPos melhor = null;
        int menor = Integer.MAX_VALUE;
        int r = (int) mao + 1;
        for (BlockPos p : BlockPos.betweenClosed(m.offset(-r, -r - 2, -r), m.offset(r, r, r))) {
            Integer n = d.get(p.asLong());
            if (n != null && n < menor && Math.sqrt(Math.pow(p.getX() - m.getX(), 2) + Math.pow(p.getZ() - m.getZ(), 2) + Math.pow(p.getY() + 1.6 - m.getY() - 0.5, 2)) <= mao) {
                menor = n;
                melhor = p.immutable();
            }
        }
        return melhor;
    }

    private static String tempo(int n) {
        return String.format(Locale.ROOT, "%d blocos, %.0f s andando, %.0f s correndo", n, n / ANDA, n / CORRE);
    }

    static void prova(ServerLevel level, NarutoSites.Site site, boolean aberto, String... marcas) {
        DevCaminho c = new DevCaminho(level, site, site.kind().equals("vale") ? 150 : 105, aberto);
        List<BlockPos> fora = new ArrayList<>();
        int longe = site.kind().equals("vale") ? 75 : c.raio - 12;
        for (int i = 0; i < 16; i++) {
            int x = site.x() + (int) (Math.cos(i * Math.PI / 8) * longe), z = site.z() + (int) (Math.sin(i * Math.PI / 8) * longe);
            fora.add(new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z));
        }
        Map<Long, Integer> d = c.anda(fora, 3);
        StringBuilder t = new StringBuilder("prova " + site.kind() + ": anda por " + d.size() + " lugares\n");
        for (String m : marcas) {
            List<BlockPos> l = site.mark(m);
            for (int i = 0; i < Math.min(l.size(), 6); i++) {
                BlockPos p = c.alcanca(d, l.get(i), m.equals("stone") || m.equals("top") ? 2 : 4.5);
                t.append("  ").append(m).append(' ').append(i).append(": ").append(p == null ? "NAO CHEGA" : "chega, " + tempo(d.get(p.asLong()))).append('\n');
            }
        }
        // o relógio da flor: do alto até 26 blocos da torre, no pé dela
        if (site.kind().equals("chuva")) {
            BlockPos ini = c.alcanca(d, site.first("flower"), 4.5), torre = site.first("tower");
            Map<Long, Integer> desce = c.anda(List.of(ini), 3);
            int menor = desce.entrySet().stream().filter(e -> {
                BlockPos p = BlockPos.of(e.getKey());
                return Math.hypot(p.getX() + .5 - torre.getX() - .5, p.getZ() - torre.getZ()) > 26 && p.getY() <= torre.getY() + 6;
            }).mapToInt(Map.Entry::getValue).min().orElse(-1);
            t.append("  descer com a flor (90 s): ").append(menor < 0 ? "NAO DA" : tempo(menor)).append('\n');
        }
        // o relógio dos cinco selos: a melhor volta
        if (site.kind().equals("deserto")) {
            List<BlockPos> s = site.mark("seal");
            int n = s.size();
            int[][] m = new int[n][n];
            for (int i = 0; i < n; i++) {
                BlockPos ini = c.alcanca(d, s.get(i), 4.5);
                Map<Long, Integer> de = ini == null ? Map.of() : c.anda(List.of(ini), 3);
                for (int j = 0; j < n; j++) {
                    BlockPos p = c.alcanca(de, s.get(j), 4.5);
                    m[i][j] = p == null ? 9999 : de.get(p.asLong());
                }
            }
            t.append("  os cinco selos (60 s), melhor volta: ").append(tempo(volta(m, -1, 0, 0))).append('\n');
        }
        for (String[] k : new String[][] {{"folha", "center", "14", "24"}, {"morte", "center", "6", "10"}, {"deserto", "hall", "2", "6"}, {"deserto", "seal", "2", "5"},
                {"nevoa", "center", "6", "11"}, {"nevoa", "hunter", "1", "3"}, {"vale", "senju", "4", "8"}, {"vale", "uchiha", "3", "6"}, {"vale", "roots", "0", "1"}}) {
            if (k[0].equals(site.kind())) {
                for (BlockPos p : site.mark(k[1])) {
                    t.append("  inimigos em ").append(k[1]).append(' ').append(c.nasce(d, p, Double.parseDouble(k[2]), Double.parseDouble(k[3]))).append('\n');
                }
            }
        }
        SoulsDev.log(t.toString());
    }

    private static int volta(int[][] m, int em, int feitos, int soma) {
        if (feitos == (1 << m.length) - 1) {
            return soma;
        }
        int melhor = 99999;
        for (int i = 0; i < m.length; i++) {
            if ((feitos >> i & 1) == 0) {
                melhor = Math.min(melhor, volta(m, i, feitos | 1 << i, soma + (em < 0 ? 0 : m[em][i])));
            }
        }
        return melhor;
    }

    private String nasce(Map<Long, Integer> d, BlockPos centro, double min, double max) {
        try {
            Method m = NarutoActivities.class.getDeclaredMethod("spotNear", ServerLevel.class, BlockPos.class, double.class, double.class);
            m.setAccessible(true);
            int ruins = 0;
            BlockPos um = null;
            for (int i = 0; i < 400; i++) {
                BlockPos p = (BlockPos) m.invoke(null, level, centro, min, max);
                if (alcanca(d, p, 3.5) == null) {
                    ruins++;
                    um = p;
                }
            }
            return ruins == 0 ? "400 de 400 alcançáveis" : ruins + " de 400 FORA DE ALCANCE, um em " + um.toShortString() + " (" + level.getBlockState(um.below()) + ")";
        } catch (ReflectiveOperationException e) {
            return e.toString();
        }
    }
}
