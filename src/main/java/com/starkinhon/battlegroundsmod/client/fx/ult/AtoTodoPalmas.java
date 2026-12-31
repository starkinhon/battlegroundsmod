// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.TodoPecas.Vulto;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.TodoNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Todo's three claps (the page's z, z2 and c): the Boogie Woogie, the one held to swap two others, and the fake one.
final class AtoTodoPalmas {
    private AtoTodoPalmas() {
    }

    // Z. They are already in each other's place: nothing crosses the way between them, only a lit edge on who arrived.
    static final class Troca extends AtoTodo {
        private final Vector3f mao;

        Troca(int dono, Vec3 pos, Vec3 dir, int a, int b, double agora) {
            super(TodoNet.Z, dono, pos, dir, agora);
            mao = rel(pos);
            palma(mao, 1.7f, .38f);
            borda(a, .02f, .58f, .08f, .42f);
            borda(b, .02f, .58f, .08f, .42f);
            treme(mao, .045f, 8);
            acabaEm(.9f);
        }

        @Override
        void anda(float s) {
            brilha(mao, .75f * exp(-s * 9));
        }

        @Override
        void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        }
    }

    // Z held. A hand of energy over each one's head, the left and the right: let go, the two clap halfway.
    static final class Dois extends AtoTodo {
        private int a, b = -1;
        private float ta, tb = -1, solta = -1;
        private final Vector3f pa = new Vector3f(), pb = new Vector3f(), meio = new Vector3f(), mao = new Vector3f();

        Dois(int dono, Vec3 pos, int a, double agora) {
            super(TodoNet.Z_HELD, dono, pos, null, agora);
            this.a = a;
            pa.set(pe).add(0, 2.75f, 0);
        }

        @Override
        void fase(int fase, Vec3 pos, Vec3 dir, float quem, float c) {
            if (fase == 1) {
                b = (int) quem;
                tb = t - INI;
            } else if (fase == 2) {
                solta = t - INI;
                b = (int) quem;
                Entity x = coisa(a), y = coisa(b);
                pa.set(rel(pos)).add(0, altura(x), 0);
                pb.set(rel(pos.add(dir))).add(0, altura(y), 0);
                meio.set(pa).lerp(pb, .5f).add(0, .5f, 0);
                // alone with him: he is already where the other one was
                mao.set(b == dono ? rel(pos).add(0, 1.2f, 0) : palmas());
                Entity e = entidade();
                rumoDe(e);
                palma(mao, 2.5f, .44f);
                Vector3f eixo = new Vector3f(pb).sub(pa).mul(1, 0, 1);
                eixo = eixo.lengthSquared() < .01f ? vai(1, 0, 0) : eixo.normalize();
                estalo = eixo;
                borda(a, .02f, .58f, .08f, .42f);
                borda(b, .02f, .58f, .08f, .42f);
                treme(mao, .08f, 8);
                acabaEm(1.1f);
            }
        }

        private Vector3f estalo;

        private static float altura(Entity e) {
            return (e == null ? 1.8f : e.getBbHeight()) + .95f;
        }

        @Override
        void anda(float s) {
            if (solta < 0) {
                Entity x = coisa(a), y = coisa(b);
                if (x != null) {
                    pa.set(onde(x)).add(0, altura(x) + .06f * sin(s * 5), 0);
                    meio(pa);
                }
                if (y != null) {
                    pb.set(onde(y)).add(0, altura(y) + .06f * sin(s * 5 + 1), 0);
                }
                return;
            }
            float q = s - solta;
            if (q >= .1f && estalo != null) {
                palma(meio, estalo, new Vector3f(0, 1, 0), 1.25f, .3f);
                estalo = null;
            }
            brilha(mao, .85f * exp(-q * 8));
        }

        @Override
        void pecas(float s) {
            if (solta < 0) {
                contorno(a, .55f, 0, .45f);
                if (b >= 0) {
                    contorno(b, .55f, 0, .45f);
                }
            }
        }

        @Override
        void porCima(float s) {
            float q = solta < 0 ? -1 : s - solta;
            mao(s, q, pa, ta, 1);
            if (b >= 0) {
                mao(s, q, pb, q >= 0 && b == dono ? solta - .1f : tb, -1);
            }
        }

        private void mao(float s, float q, Vector3f base, float desde, float lado) {
            if (s < desde) {
                return;
            }
            float u = su(q / .10f), w = s - desde;
            Vector3f p = new Vector3f(base);
            if (q > 0) {
                Vector3f fora = new Vector3f(base).sub(meio).mul(1, 0, 1);
                p.lerp(new Vector3f(meio).add(fora.lengthSquared() < .01f ? fora : fora.normalize(.22f)), u);
            }
            sos.mao(this, p, .80f * eo(w / .16f, 3) * (1 + .35f * exp(-w * 9)) * (1 + .05f * sin(s * 9)), lado * (.10f * sin(s * 3.1) + .5f * u), lado, (1 - su((q - .10f) / .06f)) * corta);
        }
    }

    // C. The clap sounds the same but nobody swaps: the wave runs 10 blocks over the ground and whoever it takes sees a hollow Todo
    // behind them, hitting. The lit edge says the guard is open.
    static final class Falsa extends AtoTodo {
        private static final float ABERTO = 3;

        private static final class Caiu {
            int id;
            float t;
            Vector3f p;
            Vulto w;
        }

        private final List<Caiu> l = new ArrayList<>();
        private final Vector3f mao, pes;

        Falsa(int dono, Vec3 pos, Vec3 dir, double agora) {
            super(TodoNet.C, dono, pos, dir, agora);
            mao = rel(pos);
            pes = entidade() == null ? new Vector3f(mao).add(0, -1.2f, 0) : pes();
            v.set("uImp", pes.x, pes.y, pes.z).set("uOndaC", .10f, .62f, .85f);
            palma(mao, 1.9f, .38f);
            treme(mao, .05f, 8);
            acabaEm(1.2f);
        }

        @Override
        void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
            if (fase != 1) {
                return;
            }
            Caiu k = new Caiu();
            k.id = (int) b;
            Vector3f p = rel(pos), d = new Vector3f(p).sub(pes).mul(1, 0, 1);
            k.t = .03f + d.length() / 42;
            d = d.lengthSquared() < .01f ? vai(0, 0, 1) : d.normalize();
            k.p = new Vector3f(p).fma(1.55f, d);
            k.p.y = chao(k.p.x, k.p.z, p.y, 1.2f);
            // no room behind them (a wall): no figure, the edge says it by itself
            if (!solido(new Vector3f(k.p).add(0, 1, 0)) && l.size() < 6) {
                k.w = new Vulto(l.size() % 2 == 0 ? TodoPecas.SOCO : TodoPecas.GANCHO, Vulto.OCO, -d.x, -d.z, 1.05f, 3 + 5 * l.size());
            }
            l.add(k);
            acabaEm(ABERTO + .8f);
        }

        // after the wave there is no light of its own left, only the edge on them
        @Override
        boolean quieto() {
            return t - INI > 1.6f;
        }

        @Override
        void anda(float s) {
            if (s < .7f) {
                v.set("uImp", pes.x, pes.y, pes.z).set("uOnda", 10.5f * eo(s / .32f, 2)).set("uOndaF", .42f * su((s - .03f) / .06f) * (1 - su((s - .16f) / .26f))).set("uOndaC", .10f, .62f, .85f);
            }
            brilha(mao, .75f * exp(-s * 9));
        }

        @Override
        void pecas(float s) {
            for (Caiu k : l) {
                float q = s - k.t, pu = .45f + .55f * (float) Math.pow(.5 + .5 * Math.sin(q * 9), 2);
                if (q > 0 && q < ABERTO) {
                    contorno(k.id, mx(1, .35f + .45f * pu, su(q / .3f)) * su((ABERTO - q) / .3f), 0, .6f);
                }
                if (k.w != null && q > 0 && q < 1.05f) {
                    k.w.desenha(this, k.p, su(q / .05f), cl((q - .28f) / .75f, 0, 1), null);
                }
            }
        }

        @Override
        void livra() {
            super.livra();
            l.forEach(k -> {
                if (k.w != null) {
                    k.w.livra();
                }
            });
        }
    }
}
