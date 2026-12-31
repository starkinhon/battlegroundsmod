// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Beira;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Letra;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Palavra;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Pedrinhas;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.InumakiNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

// Get crushed (X): the first sign of the order is a huge stamp of stone and ink. It falls on somebody, flat, and stays printed at the
// bottom of the hole, an ember that takes its time to die.
final class AtoEsmague extends AtoInumaki {
    private static final class Peso {
        final int id;
        // since when it falls, when it met the body, when both met the ground
        final float t;
        float bateu = -1, chao = -1, alto;
        final Vector3f c = new Vector3f();
        float largo = 1, y, fundo;
        boolean pousou, naTerra;
        final Palavra ca = new Palavra("潰", InumakiPecas.ORDEM, 0);
        Poeira po;

        Peso(int id, float t) {
            this.id = id;
            this.t = t;
        }
    }

    private final List<Peso> pesos = new ArrayList<>();
    private final Pedrinhas pedras = new Pedrinhas(this, 24);

    AtoEsmague(int dono, Vec3 pos, Vec3 dir, boolean mega, double agora) {
        super(InumakiNet.ESMAGUE, dono, pos, dir, mega, InumakiPecas.ORDEM, new Palavra("潰れろ", InumakiPecas.ORDEM, 0), 52, agora);
        lote(pedras.l);
        if (mega) {
            berra(66, .85f, .03f);
        } else {
            on.fala(r, t, rel(pos), rumo.z(), (float) dir.length(), .10f, .85f, t, new Jeito(n(6), 60, .45f, .02f, .3f, .10f, .5f, 1, .05f, pal));
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            Peso p = new Peso((int) b, t);
            p.c.set(rel(pos));
            p.y = p.c.y + 6.6f;
            LivingEntity e = vivo(p.id);
            p.largo = e == null ? 1 : cl(e.getBbWidth() / .6f, 1, 3);
            pesos.add(p);
            on.fala(r, t, new Vector3f(p.c).add(0, 6.6f, 0), new Vector3f(0, -1, 0), 6.1f, .9f * p.largo, 1.75f * p.largo, t + .02f, new Jeito(n(4), 38, .34f, .035f, .55f, .08f, .25f, .8f, .05f, pal));
        } else if (fase == 2) {
            for (Peso p : pesos) {
                if (p.id == (int) b && p.bateu < 0) {
                    p.bateu = t;
                    p.chao = t + (float) dir.x / 20;
                    p.alto = (float) dir.y;
                    p.c.set(rel(pos));
                    p.fundo = p.c.y;
                }
            }
        }
    }

    // Body and stamp are on the ground.
    private void pousa(Peso p) {
        p.pousou = true;
        p.naTerra = temChao(p.c, 2.5f);
        if (!p.naTerra) {
            return;
        }
        on.uma(t, new Onda(new Vector3f(p.c).add(0, .25f, 0), new Vector3f(0, 1, 0), .5f, p.largo, 3.6f * p.largo, t, 5, .34f).jeito(7, 5, .035f, -.10f, .55f, pal));
        List<Beira> l = new ArrayList<>();
        for (int i = 0; i <= 72; i++) {
            float a = i / 72f * 6.2831855f, x = (float) Math.cos(a), z = (float) Math.sin(a), px = p.c.x + x * 1.9f * p.largo, pz = p.c.z + z * 1.9f * p.largo;
            l.add(new Beira(new Vector3f(px, chao(px, pz, p.c.y, 1.2f), pz), x, z, t + .015f + .02f * sin(a * 3)));
        }
        p.po = new Poeira(List.of(l), 1, 2.1f, .95f);
        for (int i = n(80); i > 0; i--) {
            double a = r.d() * 6.283, q = (1.5 + .6 * r.d()) * p.largo, s = 1.5 + 4.5 * r.d();
            Vector3f o = new Vector3f(p.c).add((float) (Math.cos(a) * q), .1f, (float) (Math.sin(a) * q));
            pedras.uma(t, o, new Vector3f((float) (Math.cos(a) * s), 2.5f + 5.5f * r.f(), (float) (Math.sin(a) * s)), t + .02f * r.f(), 1.1f + .9f * r.f(), .05f + .19f * r.f() * r.f(), p.c.y);
        }
    }

    // Where the stamp rests this very moment: the highest dug column under it, so that it lies over a deeper pit instead of falling in.
    // Read from the blocks: the heights every effect shares are kept for two seconds, and the hole opens now.
    private float fundo(Peso p) {
        float meio = coluna(p, 0, 0), alto = -9000;
        for (int i = 0; i < 9; i++) {
            float h = coluna(p, (i % 3 - 1) * .9f * p.largo, (i / 3 - 1) * .9f * p.largo);
            if (h < p.c.y - .4f) {
                alto = Math.max(alto, h);
            }
        }
        return meio < p.c.y - .4f ? alto : meio;
    }

    private float coluna(Peso p, float x, float z) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return p.c.y;
        }
        BlockPos.MutableBlockPos b = BlockPos.containing(ancora.x + p.c.x + x, ancora.y + p.c.y + .3, ancora.z + p.c.z + z).mutable();
        for (int i = 0; i < 4; i++, b.move(0, -1, 0)) {
            VoxelShape v = level.getBlockState(b).getCollisionShape(level, b);
            if (!v.isEmpty()) {
                return (float) (b.getY() + v.max(Direction.Axis.Y) - ancora.y);
            }
        }
        return p.c.y;
    }

    @Override
    float acaba() {
        float f = INI + 1.5f;
        for (Peso p : pesos) {
            f = Math.max(f, p.chao < 0 ? p.t + 1.2f : p.chao + 2.9f);
        }
        return f;
    }

    @Override
    void quadro(double agora) {
        super.quadro(agora);
        float q = t - INI;
        rosto(q < .95f, su(q / .05f) * (1 - su((q - .5f) / .15f)), su(q / .06f) * exp(-Math.max(0, q - .3f) * 3));
        for (Peso p : pesos) {
            if (p.bateu < 0) {
                LivingEntity e = vivo(p.id);
                if (e != null) {
                    p.c.set(onde(e));
                }
                float k = cl((t - p.t) / .2f, 0, 1);
                p.y = p.c.y + mx(6.6f, .1f, k * k * (.4f + .6f * k));
            } else if (t < p.chao) {
                p.y = p.c.y + p.alto * (1 - (t - p.bateu) / (p.chao - p.bateu)) + .1f;
            } else {
                if (!p.pousou) {
                    pousa(p);
                }
                // printed on whatever the bottom of the hole is
                p.fundo += (fundo(p) - p.fundo) * (1 - exp(-dt * 26));
                p.y = mx(p.y, p.fundo - .55f, su((t - p.chao) / .05f));
            }
        }
        Peso p = pesos.isEmpty() ? null : pesos.get(0);
        if (mega && q < .2f || p == null) {
            if (mega) {
                berrando(q);
            } else {
                ilumina(rumo.em(0, 1.5, .8), .28f * (1 - su((q - .5f) / .3f)), 3);
            }
        } else {
            float b = p.pousou ? t - p.chao : -1;
            ilumina(new Vector3f(p.c.x, b < 0 ? p.y : p.fundo + .5f, p.c.z), b < 0 ? .3f : .55f * exp(-b * 3.2f) + .12f * (1 - su(b - 1.1f)), 3.4f);
        }
        for (Peso x : pesos) {
            float b = t - x.chao;
            if (x.pousou && b < .3f) {
                dobra(new Vector3f(x.c).add(0, .5f, 0), 3.2f, .8f * (1 - b / .3f), 2, eo(b / .3f, 2) * .9f);
            }
        }
    }

    @Override
    void malhas() {
        super.malhas();
        soltos(pedras.l);
    }

    @Override
    void frente() {
        super.frente();
        Vector3f topo = new Vector3f(rx, 0, rz);
        for (Peso p : pesos) {
            if (p.po != null) {
                p.po.desenha(this, t);
            }
            float q = t - p.t, b = p.pousou ? t - p.chao : -1, k = cl(q / .2f, 0, 1);
            p.ca.desenha(this, t, i -> new Letra(new Vector3f(p.c.x, p.y, p.c.z), InumakiPecas.quat(CIMA, topo), mx(2.5f, 2.95f, k) * p.largo, p.bateu < 0 ? su((q - .5f) / .4f) : p.pousou && !p.naTerra ? su(b / .3f) : su((b - 1.1f) / 1.05f), su(q / .05f) * corta,
                    b < 0 ? .35f + .5f * k : .42f + .8f * exp(-b * 3.2f)));
        }
        on.l.desenha(this, t);
        paira(t - INI, mega ? 1.15f : .66f, mega ? 2.75f : 2.12f, mega ? .8f : .62f, .1f);
    }

    @Override
    void livra() {
        super.livra();
        for (Peso p : pesos) {
            p.ca.livra();
            if (p.po != null) {
                p.po.livra();
            }
        }
    }
}
