// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.TodoPecas.Vulto;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.TodoNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Todo's two Black Flashes (the page's v and sv): a black hole with a red edge on the fist, a strong red light all round it (Stark
// 2026-12-31: "botar uma luz vermelho forte ao redor"), black lightning up and to the sides, the ground cracked and without its
// color. The sky stays as it is.
abstract class AtoTodoNegro extends AtoTodo {
    final Vector3f p = new Vector3f();
    // the contact and the burst
    float tocou = -1, estourou = -1;
    private Vector3f racha;
    private final float semente = r.f() * 9;

    AtoTodoNegro(int golpe, int dono, Vec3 pos, Vec3 dir, double agora) {
        super(golpe, dono, pos, dir, agora);
        alcance = 13;
    }

    // The burst at p: rumo the way of the punch, piso the ground under it.
    void estoura(Vector3f rumo, Vector3f piso, float puxa, float sobe, float k, int laminas, float puxaL, float anel) {
        estourou = t - INI;
        negro(p, rumo, 1.35f, 14, puxa, sobe, 6);
        soco(p, rumo, k, laminas, puxaL, 1, false, TodoPecas.NEGRO);
        rolo(piso, anel, anel + 4.8f, .95f, 1.8f, 0);
        racha = new Vector3f(piso);
        estampa(p, 1, 7);
        treme(p, .42f, 4.5f);
        acabaEm(2.6f);
    }

    // b since the burst.
    void escuro(float b) {
        if (racha != null && b > .06f) {
            // the hole is dug by now: the cracks go over what is left round it
            racha(racha, 4.6f);
            racha = null;
        }
        brilhaVermelho(p, 2.6f * exp(-b * 2.1f));
        vinheta(p, 0x1A0003, .5f * exp(-b * 4));
    }

    @Override
    boolean quieto() {
        return estourou >= 0 && t - INI - estourou > 2.1f;
    }

    void bola(float b) {
        sos.miolo(this, p, 1.27f * eo(b / .12f, 3) + .3f, 1 - cl((b - .12f) / .42f, 0, 1), semente);
    }

    void clarao(float b, float ate) {
        sos.clarao(this, p, mx(3, ate, eo(b / .1f, 3)), 1.2f * exp(-b * 7), semente + 3, TodoPecas.NEGRO);
    }

    // V. The stone goes up lit; the target takes its place up there and comes down on his fist.
    static final class Jogado extends AtoTodoNegro {
        private final int pedra;
        private int quem = -1;
        private float trocou = -1;
        private final Vector3f mao = new Vector3f();

        Jogado(int dono, Vec3 pos, int pedra, double agora) {
            super(TodoNet.V, dono, pos, null, agora);
            this.pedra = pedra;
            rolo(new Vector3f(pe).add(0, .02f, 0), .3f, 2, .45f, .9f, 0);
            treme(pe, .06f, 8);
        }

        @Override
        void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
            switch (fase) {
                case 1 -> {
                    trocou = t - INI;
                    quem = (int) b;
                    mao.set(palmas());
                    palma(mao, 2.4f, .42f);
                    borda(quem, .1f, .7f, .2f, .5f);
                    treme(mao, .06f, 8);
                }
                case 2 -> rolo(rel(pos).add(0, .02f, 0), .3f, 1.8f, .4f, .8f, 0);
                case 3 -> {
                    tocou = t - INI;
                    p.set(rel(pos));
                    meio(p);
                    negro(p, CIMA, .42f, 6, .3f, .1f, 7);
                    treme(p, .05f, 8);
                }
                case 4 -> {
                    p.set(rel(pos));
                    Vector3f piso = rel(pos.add(dir));
                    estoura(CIMA, piso, .3f, .5f, 1.7f, 20, .7f, 2);
                    arPraFora(new Vector3f(piso).add(0, .35f, 0), CIMA, new Vector3f(0, 0, 1), 7, .5f, .10f, .03f, TodoPecas.NEGRO);
                }
                default -> acabaEm(.5f);
            }
        }

        @Override
        void anda(float s) {
            if (estourou >= 0) {
                float b = s - estourou;
                v.set("uCinza", Math.max(0, 1 - b / .12f));
                escuro(b);
            } else if (tocou >= 0) {
                float q = s - tocou;
                v.set("uCinza", su(q / .03f) * corta);
                brilhaVermelho(p, 1.5f * su(q / .12f) * (1 + .22f * sin(s * 47)));
                vinheta(p, 0x0D0003, .55f * su(q / .2f));
                Tinta.dobra(mundo(p), 4.2, 1.1 * su(q / .4f), 0, 0);
            } else if (trocou >= 0) {
                brilha(mao, .8f * exp(-(s - trocou) * 8));
            } else {
                Entity e = coisa(pedra);
                if (e != null) {
                    brilha(onde(e).add(0, .6f, 0), .18f);
                }
            }
        }

        @Override
        void pecas(float s) {
            Entity e = coisa(trocou < 0 ? pedra : quem);
            if (e == null || tocou >= 0) {
                if (tocou >= 0) {
                    vermelho(s);
                }
                return;
            }
            if (trocou < 0) {
                sos.vento(this, onde(e).add(0, e.getBbHeight() * .5f + .9f, 0), CIMA, .95f, 3.4f, .8f * (1 - s / .7f) * corta);
            } else if (!com.starkinhon.battlegroundsmod.client.fx.FxAnchor.firstPersonSelf(quem)) {
                sos.vento(this, onde(e).add(0, -.35f, 0), new Vector3f(0, -1, 0), .95f, 3.4f, .7f * su((s - trocou - .35f) / .3f) * corta);
            }
        }

        private void vermelho(float s) {
            float b = s - estourou;
            if (estourou < 0) {
                sos.clarao(this, p, 2, .55f * corta, 4.4f, TodoPecas.NEGRO);
            } else {
                clarao(b, 6.4f);
            }
        }

        @Override
        void porCima(float s) {
            if (estourou >= 0) {
                bola(s - estourou);
            } else if (tocou >= 0) {
                float q = s - tocou;
                sos.miolo(this, p, mx(.12f, .62f, eo(q / .5f, 2)) * (1 - .55f * su((q - .5f) / .1f)) + sin(s * 90) * .03f, corta, 2.3f);
            }
        }
    }

    // Shift+V. His whole body smears behind him in one stain of light; the fist sticks, the lightning gets out three times, and bursts.
    static final class Garantido extends AtoTodoNegro {
        private final Vector3f antes = new Vector3f(), rumo = new Vector3f(), piso = new Vector3f();
        private float saiu = -1, parou = -1, mirou = -1;
        private int mira = -1, vezes;
        private Vulto rasto;

        Garantido(int dono, Vec3 pos, Vec3 dir, double agora) {
            super(TodoNet.SHIFT_V, dono, pos, dir, agora);
            antes.set(pe);
            rumo.set(rx, 0, rz);
        }

        @Override
        void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
            switch (fase) {
                case 1 -> {
                    saiu = t - INI;
                    rumo(dir.x, dir.z);
                    rumo.set(rx, 0, rz);
                    Vector3f q = rel(pos);
                    rolo(perto(q, 0, .02, -.3), .4f, 2.6f, .55f, 1, 0);
                    treme(q, .08f, 8);
                    rasto = new Vulto(TodoPecas.RUSH, Vulto.BORRA, 0, 1, 1.02f, 6);
                }
                case 2 -> {
                    mira = (int) b;
                    mirou = t - INI;
                }
                case 3 -> {
                    tocou = parou = t - INI;
                    p.set(rel(pos));
                    meio(p);
                    rumo(dir.x, dir.z);
                    piso.set(p.x, borda(p, 2.2f), p.z);
                    soco(p, vai(0, .12, 1), 1, 14, .5f, .7f, false, TodoPecas.NEGRO);
                    escapa();
                }
                case 4 -> estoura(vai(0, .12, 1), piso, .75f, .3f, 1.8f, 22, .8f, 1.8f);
                default -> {
                    parou = t - INI;
                    acabaEm(.5f);
                }
            }
        }

        // the lightning gets out: each time bigger
        private void escapa() {
            negro(p, vai(0, .12, 1), vezes == 0 ? .50f : vezes == 1 ? .64f : .80f, vezes == 2 ? 8 : 7, .3f, .35f, vezes == 2 ? 3 : 4);
            treme(p, vezes == 0 ? .16f : vezes == 1 ? .12f : .14f, 8);
            if (vezes == 1) {
                rolo(piso, .8f, 3, .4f, .8f, 0);
            }
            vezes++;
        }

        // the wind of today's dash: this one has its own
        @Override
        boolean guarda(int kind, int id) {
            return id == dono && kind == SubNet.DASH_TRAIL && !cortado() && estourou < 0;
        }

        @Override
        void anda(float s) {
            if (estourou >= 0) {
                float b = s - estourou;
                v.set("uCinza", .55f * Math.max(0, 1 - b / .12f));
                escuro(b);
                return;
            }
            if (tocou >= 0) {
                float q = s - tocou;
                if (vezes < 3 && q >= vezes * .25f) {
                    escapa();
                }
                float pu = pulso(q);
                brilhaVermelho(p, 1.1f + .9f * pu);
                vinheta(p, 0x0F0003, .45f * su(q / .1f));
                v.set("uCinza", .55f * su(q / .05f) * corta);
                Tinta.dobra(mundo(p), 3.6, .9, 0, 0);
                return;
            }
            Entity e = entidade();
            if (e != null) {
                Vector3f a = onde(e), d = new Vector3f(a).sub(antes);
                if (saiu >= 0 && d.length() > .04f && d.length() < 5) {
                    rumo.lerp(d.normalize(), Math.min(1, dt * 14)).normalize();
                }
                antes.set(a);
                meio(a);
            }
            boolean corre = saiu >= 0 && parou < 0;
            brilha(new Vector3f(antes).add(0, 1.4f, 0).fma(corre ? 1 : -.4f, rumo), (.25f * su(s / .2f) + (corre ? .12f : 0)) * (parou >= 0 ? 1 - su((s - parou) / .4f) : 1));
        }

        private static float pulso(float q) {
            return exp(-(q % .25f) * 9);
        }

        @Override
        void pecas(float s) {
            if (saiu >= 0 && (parou < 0 || s - parou < .12f) && !olhos()) {
                float some = parou < 0 ? 1 : 1 - (s - parou) / .12f;
                float w = 4.2f * su((s - saiu) / .12f);
                gira();
                rasto.desenha(this, antes, .95f * some * corta, 1, new Vector3f(rumo).mul(w));
                if (parou < 0) {
                    sos.vento(this, new Vector3f(antes).add(0, 1.15f, 0).fma(1.7f, rumo), rumo, 1.35f, 7.5f, su((s - saiu) / .1f) * corta);
                }
            }
            if (estourou >= 0) {
                clarao(s - estourou, 6.6f);
            } else if (tocou >= 0) {
                float pu = pulso(s - tocou);
                sos.clarao(this, p, 2.2f + 1.2f * pu, (.35f + .5f * pu) * corta, 2.7f, TodoPecas.NEGRO);
            }
        }

        // the stain turns with him: made again when he has steered far enough
        private float gx, gz;

        private void gira() {
            Vector3f d = new Vector3f(rumo.x, 0, rumo.z);
            if (d.lengthSquared() < 1.0e-4f) {
                return;
            }
            d.normalize();
            if (gx * d.x + gz * d.z < .999f) {
                rasto.livra();
                rasto = new Vulto(TodoPecas.RUSH, Vulto.BORRA, d.x, d.z, 1.02f, 6);
                gx = d.x;
                gz = d.z;
            }
        }

        @Override
        void porCima(float s) {
            if (estourou >= 0) {
                bola(s - estourou);
                return;
            }
            if (tocou >= 0) {
                float q = s - tocou, pu = pulso(q);
                sos.miolo(this, p, .34f + .16f * (q / .7f) + .16f * pu, corta, 5.1f);
                return;
            }
            Entity e = coisa(mira);
            if (e != null && parou < 0) {
                sos.mao(this, onde(e).add(0, e.getBbHeight() + 1.05f, 0), .62f * eo((s - mirou) / .15f, 3) * (1 + .10f * sin(s * 22)), .1f * sin(s * 5), 1, corta);
            }
        }

        @Override
        void livra() {
            super.livra();
            if (rasto != null) {
                rasto.livra();
            }
        }
    }
}
