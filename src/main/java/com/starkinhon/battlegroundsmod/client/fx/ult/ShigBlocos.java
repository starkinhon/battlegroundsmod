// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShigPecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The Decadência in the blocks (forja/shigaraki-remake: uForma 4 of the page's fx.js). A copy of the real faces is laid over each
// block it will reach: it dries, cracks in plates with the light leaking out, and the plates go one by one, while loose ones and
// dust leave it. What is reached in the same moment is one mesh, sent once; the card does the rest by the clock. Which block
// goes when is the server's own walk (Decay.walk), as before.
final class ShigBlocos {
    // the page's plates are half gone when the server takes the block (0.5 s): this much later, and the copy stays over the hole
    private static final double SEGURA = .24;
    private static final int POR_QUADRO = 1600, MAX = 60_000;
    private static final double LONGE = 110;

    private static final class B {
        final BlockPos pos;
        final BlockState st;
        final boolean quebra;
        double t;
        Lote lote;
        int de, ate;

        B(BlockPos pos, BlockState st, double t, boolean quebra) {
            this.pos = pos;
            this.st = st;
            this.t = t;
            this.quebra = quebra;
        }
    }

    // What was made in one frame.
    private static final class Lote {
        final BlockPos o;
        final double t0;
        final List<B> blocos = new ArrayList<>();
        final List<Peca> pecas = new ArrayList<>();
        final Vals v = new Vals();
        double ini = 1e9, fim, solta;
        Mesh malha;
        float[] hora;
        boolean mudou;
        Vec3 meio;

        Lote(BlockPos o, double t0) {
            this.o = o;
            this.t0 = t0;
        }
    }

    private static final Map<Long, B> BLOCOS = new HashMap<>();
    private static final ArrayDeque<B> FILA = new ArrayDeque<>();
    private static final List<Lote> LOTES = new ArrayList<>();
    private static final RandomSource SORTE = RandomSource.createThreadSafe();
    private static final Sorte DADO = new Sorte(97);
    private static int vez;
    // the one still being put together, and where its blocks are
    private static Lote aberto;
    private static double somaX, somaY, somaZ, cedo;
    // what one frame may spend on blocks it only reaches later, and how much later (s)
    private static final long FOLGA = 3_000_000;
    private static final double PRESSA = .35;

    private ShigBlocos() {
    }

    static boolean active() {
        return !BLOCOS.isEmpty() || !LOTES.isEmpty();
    }

    static void clear() {
        LOTES.forEach(ShigBlocos::solta);
        LOTES.clear();
        aberto = null;
        BLOCOS.clear();
        FILA.clear();
    }

    private static void solta(Lote l) {
        if (l.malha != null) {
            l.malha.free();
        }
        l.pecas.forEach(Peca::solta);
        l.pecas.clear();
    }

    // One block it will reach at t (Tinta.agora).
    static void poe(BlockPos pos, BlockState st, double t, boolean quebra) {
        B b = BLOCOS.get(pos.asLong());
        if (b != null) {
            if (t < b.t - .01) {
                b.t = t;
                if (b.lote != null && b.lote.hora != null && b.ate > b.de) {
                    hora(b.lote, b);
                    b.lote.mudou = true;
                }
            }
            return;
        }
        if (BLOCOS.size() < MAX) {
            b = new B(pos.immutable(), st, t, quebra);
            BLOCOS.put(pos.asLong(), b);
            FILA.add(b);
        }
    }

    private static void hora(Lote l, B b) {
        float h = (float) (b.t - l.t0 + (b.quebra ? SEGURA : 0));
        for (int i = b.de; i < b.ate; i++) {
            l.hora[i * 4 + 3] = h;
        }
        l.ini = Math.min(l.ini, h - .5);
        l.fim = Math.max(l.fim, h + (b.quebra ? 1.05 : 6));
    }

    // Blocks another move changed meanwhile lose their copy (a few hundred looked at per tick).
    static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            clear();
            return;
        }
        double t = Tinta.agora();
        BLOCOS.values().removeIf(b -> t - b.t > (b.quebra ? 1.4 : 6.4) || t < b.t - 60);
        int n = LOTES.size();
        for (int k = 0; k < Math.min(n, 24); k++) {
            Lote l = LOTES.get(Math.floorMod(vez++, n));
            for (B b : l.blocos) {
                double q = t - b.t;
                if (b.ate > b.de && l.hora[b.de * 4 + 3] < 1e8 && (b.quebra ? q < .40 : q < 6) && level.getBlockState(b.pos) != b.st) {
                    for (int i = b.de; i < b.ate; i++) {
                        l.hora[i * 4 + 3] = 1e9f;
                    }
                    l.mudou = true;
                }
            }
        }
    }

    // ---------- the mesh ----------

    private static float[] pos = new float[1 << 15], nor = new float[1 << 15], uv = new float[1 << 14], cor = new float[1 << 15], luz = new float[1 << 15];
    private static int vert, lidos;

    private static void faz(ClientLevel level, double t, Vec3 cam) {
        if (FILA.isEmpty()) {
            return;
        }
        Lote l = aberto;
        if (l == null) {
            vert = lidos = 0;
            somaX = somaY = somaZ = 0;
            cedo = 1e9;
        }
        long ate = System.nanoTime() + FOLGA;
        boolean dentro = FxConfig.effectQuality() > 1;
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        while (lidos < POR_QUADRO && !FILA.isEmpty()) {
            B b = FILA.peek();
            cedo = Math.min(cedo, b.t);
            // the same mesh, put together over a few frames while nothing in it is due yet
            if ((lidos & 31) == 0 && l != null && cedo > t + PRESSA && System.nanoTime() > ate) {
                aberto = l;
                return;
            }
            FILA.poll();
            lidos++;
            if (cam.distanceToSqr(b.pos.getX(), b.pos.getY(), b.pos.getZ()) > LONGE * LONGE || level.getBlockState(b.pos) != b.st || b.st.getRenderShape() != RenderShape.MODEL) {
                continue;
            }
            if (l == null) {
                l = new Lote(b.pos, t);
            }
            b.lote = l;
            b.de = vert;
            BakedModel modelo = Minecraft.getInstance().getBlockRenderer().getBlockModel(b.st);
            Vec3 desvio = b.st.getOffset(level, b.pos);
            long seed = b.st.getSeed(b.pos);
            int clara = LevelRenderer.getLightColor(level, b.st, b.pos);
            for (Direction d : Direction.values()) {
                q.setWithOffset(b.pos, d);
                clara = maior(clara, LevelRenderer.getLightColor(level, q));
            }
            for (Direction d : Direction.values()) {
                q.setWithOffset(b.pos, d);
                boolean ve = Block.shouldRenderFace(b.st, level, b.pos, d, q);
                // a face now covered by a block that goes too will be seen when that one is gone
                if (!ve && !(dentro && BLOCOS.containsKey(q.asLong()))) {
                    continue;
                }
                SORTE.setSeed(seed);
                faces(level, l, b, ve ? LevelRenderer.getLightColor(level, level.getBlockState(q), q) : clara, desvio, modelo.getQuads(b.st, d, SORTE));
            }
            SORTE.setSeed(seed);
            faces(level, l, b, clara, desvio, modelo.getQuads(b.st, null, SORTE));
            b.ate = vert;
            l.blocos.add(b);
            somaX += b.pos.getX() + .5;
            somaY += b.pos.getY() + .5;
            somaZ += b.pos.getZ() + .5;
        }
        aberto = null;
        if (l == null) {
            return;
        }
        int n = l.blocos.size();
        l.meio = new Vec3(somaX / n, somaY / n, somaZ / n);
        l.hora = Arrays.copyOf(cor, vert * 4);
        for (B b : l.blocos) {
            hora(l, b);
        }
        if (vert > 0) {
            int[] ix = new int[vert / 4 * 6];
            for (int i = 0, o = 0; i < vert; i += 4) {
                ix[o++] = i;
                ix[o++] = i + 1;
                ix[o++] = i + 2;
                ix[o++] = i;
                ix[o++] = i + 2;
                ix[o++] = i + 3;
            }
            l.malha = new Mesh(ix).data(0, 3, Arrays.copyOf(pos, vert * 3)).data(1, 3, Arrays.copyOf(nor, vert * 3)).data(2, 2, Arrays.copyOf(uv, vert * 2)).data(3, 4, l.hora)
                    .data(5, 3, Arrays.copyOf(luz, vert * 3));
        }
        // the pattern of the plates goes on from one mesh to the next
        l.v.set("uFase", l.o.getX() % 512, l.o.getY() % 512, l.o.getZ() % 512);
        soltas(l, cam);
        l.solta = l.fim;
        for (Peca p : l.pecas) {
            l.solta = Math.max(l.solta, p.fim);
        }
        LOTES.add(l);
    }

    private static int maior(int a, int b) {
        return Math.max(a & 0xFFFF, b & 0xFFFF) | Math.max(a >> 16, b >> 16) << 16;
    }

    private static void faces(ClientLevel level, Lote l, B b, int packed, Vec3 desvio, List<BakedQuad> quads) {
        for (BakedQuad quad : quads) {
            int[] d = quad.getVertices();
            float r = 1, g = 1, a = 1;
            if (quad.isTinted()) {
                int c = Minecraft.getInstance().getBlockColors().getColor(b.st, level, b.pos, quad.getTintIndex());
                r = (c >> 16 & 255) / 255f;
                g = (c >> 8 & 255) / 255f;
                a = (c & 255) / 255f;
            }
            float sombra = level.getShade(quad.getDirection(), quad.isShade());
            if ((vert + 4) * 4 > cor.length) {
                pos = Arrays.copyOf(pos, pos.length * 2);
                nor = Arrays.copyOf(nor, nor.length * 2);
                uv = Arrays.copyOf(uv, uv.length * 2);
                cor = Arrays.copyOf(cor, cor.length * 2);
                luz = Arrays.copyOf(luz, luz.length * 2);
            }
            int passo = d.length / 4;
            for (int i = 0; i < 4; i++, vert++) {
                int o = i * passo;
                pos[vert * 3] = (float) (b.pos.getX() - l.o.getX() + desvio.x) + Float.intBitsToFloat(d[o]);
                pos[vert * 3 + 1] = (float) (b.pos.getY() - l.o.getY() + desvio.y) + Float.intBitsToFloat(d[o + 1]);
                pos[vert * 3 + 2] = (float) (b.pos.getZ() - l.o.getZ() + desvio.z) + Float.intBitsToFloat(d[o + 2]);
                nor[vert * 3] = quad.getDirection().getStepX();
                nor[vert * 3 + 1] = quad.getDirection().getStepY();
                nor[vert * 3 + 2] = quad.getDirection().getStepZ();
                uv[vert * 2] = Float.intBitsToFloat(d[o + 4]);
                uv[vert * 2 + 1] = Float.intBitsToFloat(d[o + 5]);
                cor[vert * 4] = r * sombra;
                cor[vert * 4 + 1] = g * sombra;
                cor[vert * 4 + 2] = a * sombra;
                luz[vert * 3] = ((packed & 0xFFFF) + 8) / 256f;
                luz[vert * 3 + 1] = ((packed >> 16 & 0xFFFF) + 8) / 256f;
                luz[vert * 3 + 2] = b.quebra ? 1 : 0;
            }
        }
    }

    // The plates and the dust that leave the blocks as they go (the page's placasDe and nuvens).
    private static void soltas(Lote l, Vec3 cam) {
        List<B> tir = new ArrayList<>();
        for (B b : l.blocos) {
            if (b.quebra) {
                tir.add(b);
            }
        }
        if (tir.isEmpty()) {
            return;
        }
        boolean media = FxConfig.effectQuality() < 2, longe = l.meio.distanceToSqr(cam) > 60 * 60;
        // many at once are a building going: bigger pieces, and fewer for each block
        double muito = Tinta.cl((tir.size() - 150) / 500.0);
        int n = (int) Math.min(media || longe ? 260 : 800, 20 + tir.size() * (3.2 - 1.6 * muito)), nf = (int) Math.min(media ? 14 : 60, 1 + tir.size() * (.26 - .12 * muito));
        double sobe = 2.0 + .4 * muito, G = .34 + .08 * muito, dura = 1.3 + .3 * muito, R = .62 + .43 * muito;
        List<float[]> p = new ArrayList<>(), f = new ArrayList<>();
        Sorte r = DADO;
        for (int i = 0; i < n; i++) {
            B b = tir.get((int) (r.d() * tir.size()));
            double a = r.d() * ShigPecas.PI2, v = .9 * r.d();
            p.add(ShigPecas.placa(em(l, b, r.d(), .3 + .7 * r.d(), r.d()), Math.cos(a) * v, sobe * (.35 + r.d()), Math.sin(a) * v, b.t - l.t0 + .30 + .6 * r.d(), dura * (.55 + .8 * r.d()),
                    G * (.35 + .8 * r.d() * r.d()), 1.1));
        }
        for (int i = 0; i < nf; i++) {
            B b = tir.get((int) (r.d() * tir.size()));
            f.add(ShigPecas.fumo(em(l, b, r.d(), .3, r.d()), (r.d() - .5) * 1.2, .5 + .9 * r.d(), (r.d() - .5) * 1.2, b.t - l.t0 + .42 + .4 * r.d(), dura * (.7 + .6 * r.d()), R * (.5 + .8 * r.d())));
        }
        l.pecas.add(ShigPecas.placas(p, vez, 1, ShigPecas.SECO1, ShigPecas.SECO2));
        l.pecas.add(ShigPecas.fumos(f, vez + 5, ShigPecas.POEIRA1, ShigPecas.POEIRA2));
    }

    private static Vec3 em(Lote l, B b, double x, double y, double z) {
        return new Vec3(b.pos.getX() - l.o.getX() + x, b.pos.getY() - l.o.getY() + y, b.pos.getZ() - l.o.getZ() + z);
    }

    // ---------- drawing ----------

    static void desenha(double t, Vec3 cam) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        faz(level, t, cam);
        for (Iterator<Lote> it = LOTES.iterator(); it.hasNext();) {
            Lote l = it.next();
            double k = t - l.t0;
            if (k > l.solta || k < -60) {
                solta(l);
                it.remove();
                continue;
            }
            ShigPele.olho(l.v, Vec3.atLowerCornerOf(l.o), null, cam);
            ShigPele.lugar(l.v, l.meio);
            ShigPele.claridade(l.v, Vec3.atLowerCornerOf(l.o), l.meio);
            if (l.malha != null && k > l.ini && k < l.fim) {
                if (l.mudou) {
                    l.malha.change(3, l.hora.length);
                    l.mudou = false;
                }
                l.v.set("uK", (float) k);
                UltGl.mesh("shig_bloco", l.malha, 0, UltGl.COLA, l.v, null);
            }
            for (Peca p : l.pecas) {
                p.desenha(k, l.v);
            }
        }
    }
}
