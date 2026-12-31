// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.TodoPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.TodoPecas.Vulto;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.TodoNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

// Todo's moves with the ground and his stones (the page's x, sx, b and sz). The stones themselves are drawn where they are
// (client/fx/TodoPedras); here is everything round them.
final class AtoTodoPedras {
    private AtoTodoPedras() {
    }

    // X. The fist goes into the ground and the earth comes out in his stones.
    static final class QuebraChao extends AtoTodo {
        private final Vector3f c;

        QuebraChao(int dono, Vec3 pos, Vec3 dir, double agora) {
            super(TodoNet.X, dono, pos, dir, agora);
            alcance = 9;
            c = rel(pos);
            soco(perto(c, 0, .12, -.25), vai(0, 1, .12), 1.15f, 24, .35f, .7f, true, 0);
            rolo(new Vector3f(c).add(0, .05f, 0), 1, 4.9f, .82f, 1.35f, 0);
            estampa(c, .8f, 5);
            treme(c, .26f, 6);
            acabaEm(1.7f);
        }

        @Override
        void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        }

        @Override
        void anda(float s) {
            brilha(perto(c, 0, .9, -.1), exp(-s * 7));
        }
    }

    // Shift+X. A shell of wind comes down with him; where he lands the ground itself rolls out in one hump, pushing two rolls of dust.
    static final class Salto extends AtoTodo {
        private final Vector3f antes = new Vector3f(), rumo = new Vector3f();
        private Vector3f c;
        private float caiu = -1;
        private Terra terra;

        Salto(int dono, Vec3 pos, Vec3 dir, double agora) {
            super(TodoNet.SHIFT_X, dono, pos, dir, agora);
            alcance = 11;
            rolo(perto(pe, 0, .02, -.2), .3f, 1.7f, .42f, .8f, .02f);
            treme(pe, .05f, 8);
            antes.set(pe);
            rumo.set(vai(0, .8, 1)).normalize();
            acabaEm(4);
        }

        @Override
        void fase(int fase, Vec3 pos, Vec3 dir, float b, float x) {
            if (fase != 1) {
                return;
            }
            caiu = t - INI;
            c = rel(pos);
            meio(c);
            v.set("uImp", c.x, c.y, c.z);
            soco(perto(c, 0, .2, -.3), vai(0, 1, .1), 1.6f, 30, .35f, .9f, true, 0);
            rolo(c, 1.6f, 6, 1.15f, 1.7f, 0);
            rolo(c, 1.2f, 9.2f, .50f, 1, .03f);
            estampa(c, 1, 6);
            treme(c, .34f, 5);
            terra = new Terra(ancora, c, 2, 12);
            acabaEm(2);
        }

        @Override
        void anda(float s) {
            if (caiu >= 0) {
                brilha(new Vector3f(c).add(0, 1.1f, 0), 1.1f * exp(-(s - caiu) * 6));
                return;
            }
            Entity e = entidade();
            if (e != null) {
                Vector3f p = onde(e), d = new Vector3f(p).sub(antes);
                if (d.length() > .04f && d.length() < 4) {
                    rumo.lerp(d.normalize(), Math.min(1, dt * 14)).normalize();
                }
                antes.set(p);
                meio(p);
            }
        }

        @Override
        void pecas(float s) {
            if (caiu < 0) {
                sos.vento(this, new Vector3f(antes).add(0, 1, 0).fma(1.3f, rumo), rumo, 1.2f, 4.6f, .85f * su((s - .1f) / .15f) * corta);
            }
        }

        @Override
        boolean quieto() {
            return terra == null && super.quieto();
        }

        @Override
        boolean terra() {
            float q = caiu < 0 ? -1 : t - INI - caiu;
            if (terra == null) {
                return false;
            }
            if (q > .62f || cortado()) {
                terra.livra();
                terra = null;
                return false;
            }
            float frente = 1 + 7.4f * eo(q / .42f, 2);
            terra.anda(frente);
            terra.desenha(v, frente, .95f * (1 - su((q - .2f) / .4f)) * su(q / .04f), 1.25f, false);
            return true;
        }

        @Override
        void livra() {
            super.livra();
            if (terra != null) {
                terra.livra();
                terra = null;
            }
        }
    }

    // A stone smashed by a body: it opens into the little blocks it was made of, his energy still in each one.
    static final class Quebra extends AtoTodo {
        private final Vector3f c;
        private final Cacos cacos;

        Quebra(int dono, Vec3 pos, Vec3 dir, float tam, int bloco, double agora) {
            super(TodoNet.STONE, dono, pos, dir, agora);
            c = rel(pos);
            float piso = chao(c.x, c.z, c.y - tam * .45f, 1.5f), escala = cl(tam / 1.45f, .4f, 1.2f), luz = 1;
            ClientLevel level = Minecraft.getInstance().level;
            if (level != null) {
                BlockPos b = BlockPos.containing(pos);
                luz = .3f + .7f * Math.max(Math.max(0, level.getBrightness(LightLayer.SKY, b) - level.getSkyDarken()), level.getBrightness(LightLayer.BLOCK, b)) / 15;
            }
            cacos = new Cacos(Block.stateById(bloco), tam, (int) (Math.random() * 1000), c, vai(0, .8, 5.5), piso, luz);
            rolo(new Vector3f(c.x, piso + .3f, c.z), .5f, 2.3f * escala, .62f * escala, 1, 0);
            for (int i = n(34); i > 0; i--) {
                Vector3f d = VegetaPecas.un(r);
                gota(new Vector3f(d).mul(.4f).add(c), d.mul(5 * r.f() + 2).add(vai(0, 2, 5)), .3f + .5f * r.f(), .016f + .02f * r.f());
            }
            treme(c, .16f, 8);
            acabaEm(2.4f);
        }

        @Override
        void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        }

        @Override
        void anda(float s) {
            brilha(new Vector3f(c).add(0, .5f, 0), .6f * exp(-s * 7));
        }

        @Override
        void pecas(float s) {
            cacos.desenha(this, s, .7f + .6f * exp(-s * 2));
        }

        @Override
        void livra() {
            super.livra();
            cacos.livra();
        }
    }

    // B. The kicked stone has a shell of wind in front and long tongues behind; he takes its place and keeps its way.
    static final class Bala extends AtoTodo {
        private final int pedra;
        private final Vector3f p = new Vector3f(), rumo = new Vector3f(), antes = new Vector3f(), alvo = new Vector3f();
        private float trocou = -1, bateu = -1;
        private Vulto rasto;

        Bala(int dono, Vec3 pos, Vec3 dir, int pedra, double agora) {
            super(TodoNet.B, dono, pos, dir, agora);
            this.pedra = pedra;
            p.set(rel(pos));
            rumo.set((float) dir.x, (float) dir.y, (float) dir.z).normalize();
            soco(new Vector3f(p).fma(-.45f, rumo), rumo, .62f, 13, .2f, .4f, false, 0);
            rolo(perto(new Vector3f(p.x, chao(p.x, p.z, p.y - .5f, 1.5f), p.z), 0, .02, -.25), .35f, 1.9f, .42f, .8f, 0);
            treme(p, .10f, 8);
            acabaEm(5);
        }

        @Override
        void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
            if (fase == 1) {
                trocou = t - INI;
                p.set(rel(pos));
                antes.set(p);
                rumo.set((float) dir.x, (float) dir.y, (float) dir.z).normalize();
                rumo(dir.x, dir.z);
                palma(perto(p, 0, 1.15, .52), 2.4f, .4f);
                borda(dono, .01f, .3f, .05f, .25f);
                rasto = new Vulto(TodoPecas.VOADOR, Vulto.BORRA, rx, rz, 1.02f, 4);
                treme(p, .05f, 8);
                acabaEm(3);
            } else if (fase == 2) {
                bateu = t - INI;
                rumo(dir.x, dir.z);
                alvo.set(perto(rel(pos), 0, .1, -.4));
                soco(alvo, vai(0, .12, 1), 1.2f, 22, .5f, .7f, false, 0);
                Entity e = coisa((int) b);
                Vector3f pes = e == null ? new Vector3f(alvo).add(0, -1, 0) : onde(e);
                rolo(new Vector3f(pes).add(0, .02f, 0), .4f, 2.6f, .45f, .9f, 0);
                estampa(alvo, .8f, 5);
                treme(alvo, .24f, 7);
                acabaEm(1.2f);
            }
        }

        @Override
        void anda(float s) {
            Entity e = trocou < 0 ? coisa(pedra) : entidade();
            if (bateu >= 0) {
                brilha(alvo, .95f * exp(-(s - bateu) * 8));
                return;
            }
            if (e != null && (trocou < 0 || s - trocou > .06f)) {
                p.set(onde(e));
                if (trocou < 0) {
                    p.add(0, e.getBbHeight() * .5f, 0);
                }
                Vector3f d = new Vector3f(p).sub(antes);
                if (antes.lengthSquared() > 0 && d.length() > .04f && d.length() < 3) {
                    rumo.lerp(d.normalize(), Math.min(1, dt * 12)).normalize();
                }
                antes.set(p);
            }
            meio(p);
            if (trocou < 0) {
                brilha(new Vector3f(p).add(0, .3f, 0).fma(.8f, rumo), .18f + .5f * exp(-s * 10));
            } else {
                brilha(new Vector3f(p).add(0, 1.3f, 0).fma(.5f, rumo), .6f * exp(-(s - trocou) * 7) + .12f);
            }
        }

        @Override
        void pecas(float s) {
            if (trocou < 0) {
                Entity e = coisa(pedra);
                if (e != null) {
                    float k = cl(e.getBbHeight() / 1.03f, .4f, 1.3f);
                    sos.vento(this, new Vector3f(p).fma(.95f * k, rumo), rumo, 1.05f * k, 4.6f, su((s - .015f) / .1f) * corta);
                }
            } else if (bateu < 0 || s - bateu < .06f) {
                float q = s - trocou;
                if (q > .02f && !olhos()) {
                    sos.vento(this, new Vector3f(p).add(0, 1.1f, 0).fma(1.5f, rumo), rumo, 1.15f, 5.2f, .9f * su(q / .06f) * corta);
                    if (q > .1f) {
                        rasto.desenha(this, p, .85f * corta, 1, new Vector3f(rumo).mul(2.6f));
                    }
                }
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

    // Shift+Z. The clap brings the target in front of the fist and the punch sends them back through the stone.
    static final class Trocado extends AtoTodo {
        private final int quem;
        private final Vector3f mao, alvo = new Vector3f(), antes = new Vector3f(), rumo = new Vector3f();
        private float bateu = -1, vel;

        Trocado(int dono, Vec3 pos, Vec3 dir, int quem, double agora) {
            super(TodoNet.SHIFT_Z, dono, pos, dir, agora);
            this.quem = quem;
            alcance = 9;
            mao = rel(pos);
            palma(mao, 2.2f, .38f);
            borda(quem, .02f, .35f, .05f, .3f);
            treme(mao, .05f, 8);
            acabaEm(1.4f);
        }

        @Override
        void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
            if (fase == 1) {
                bateu = t - INI;
                rumo(dir.x, dir.z);
                rumo.set(rx, 0, rz);
                alvo.set(rel(pos));
                soco(alvo, vai(0, .1, 1), 1.25f, 22, .5f, .7f, false, 0);
                Entity e = coisa(quem);
                Vector3f pes = e == null ? new Vector3f(alvo).add(0, -1.2f, 0) : onde(e);
                rolo(new Vector3f(pes).add(0, .02f, 0), .4f, 2.5f, .42f, .8f, 0);
                estampa(alvo, .8f, 5);
                treme(alvo, .24f, 7);
                antes.set(pes);
                acabaEm(1.4f);
            }
        }

        @Override
        void anda(float s) {
            if (bateu < 0) {
                brilha(mao, .7f * exp(-s * 8));
                return;
            }
            brilha(alvo, .95f * exp(-(s - bateu) * 8));
            Entity e = coisa(quem);
            if (e != null && dt > 0) {
                Vector3f p = onde(e), d = new Vector3f(p).sub(antes);
                float q = d.length() / dt;
                vel = mx(vel, q > 90 ? 0 : q, Math.min(1, dt * 20));
                if (q > 4 && q < 90) {
                    rumo.lerp(d.normalize(), Math.min(1, dt * 12)).normalize();
                }
                antes.set(p);
            }
        }

        // the wind of whoever was thrown, for as long as they fly
        @Override
        void pecas(float s) {
            if (bateu >= 0 && s - bateu > .15f && !com.starkinhon.battlegroundsmod.client.fx.FxAnchor.firstPersonSelf(quem)) {
                sos.vento(this, new Vector3f(antes).add(0, 1.2f, 0).fma(.7f, rumo), rumo, .95f, 3.6f, .75f * su((vel - 9) / 8) * (1 - su((s - bateu - .9f) / .3f)) * corta);
            }
        }
    }
}
