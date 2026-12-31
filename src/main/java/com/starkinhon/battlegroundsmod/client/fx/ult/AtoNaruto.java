// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.NrFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Uzumaki;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Naruto (forja/naruto-remake/site/golpes, approved whole 2026-12-31). As the Dragon Ball souls': the sky is
// never touched, and the server says each moment (NarutoNet).
abstract class AtoNaruto extends AtoGoku {
    // a pixel of a player's model
    private static final float PX = .9375f / 16;
    static final float[] AZUL = {.24f, .62f, 1};
    private static final Vector3f FRENTE = new Vector3f(0, 0, 1);

    final UltGl.Sorte r;
    private final List<Fitas> fitas = new ArrayList<>();
    private final List<Uzumaki> giros = new ArrayList<>();
    private final List<Poeira> poeiras = new ArrayList<>();
    // through his own eyes
    boolean olhos;

    AtoNaruto(int golpe, int dono, Vec3 pos, Vec3 dir, int semente, double agora, float... cor) {
        super(golpe, dono, pos, dir, agora);
        r = new UltGl.Sorte(semente);
        bloom = .28f;
        brilhoSo = true;
        cor(cor);
    }

    Fitas fitas(int pal, int sem) {
        return fitas(pal, sem, false);
    }

    Fitas fitas(int pal, int sem, boolean laco) {
        Fitas f = new Fitas(pal, sem, laco);
        lote(f.l);
        fitas.add(f);
        return f;
    }

    Uzumaki giro(int pal, float bracos) {
        return giro(new Uzumaki(pal, bracos));
    }

    Uzumaki giro(Uzumaki u) {
        giros.add(u);
        return u;
    }

    Poeira poeira(int sem) {
        return poeira(new Poeira(sem));
    }

    Poeira poeira(Poeira p) {
        p.l.u.set("uCl", .93f, .86f, .76f).set("uEs", .56f, .47f, .39f);
        lote(p.l);
        poeiras.add(p);
        return p;
    }

    // The page's x (to the left), y, z (the way he faces).
    Vector3f gira(double x, double y, double z) {
        return GokuPecas.vira(x, y, z, rx, rz);
    }

    Vector3f perto(Vector3f p, double x, double y, double z) {
        return gira(x, y, z).add(p);
    }

    float angulo() {
        return (float) Math.atan2(rx, rz);
    }

    Vector3f noChao(Vector3f p) {
        return new Vector3f(p.x, chao(p.x, p.z, p.y, 2), p.z);
    }

    // His right palm where the model really has it, or what the server says when his body is not drawn.
    Vector3f palma() {
        Matrix4f m = entidade() instanceof LivingEntity e && !FxAnchor.firstPersonSelf(dono) ? HandTrack.held(e, true, UltCena.parcial()) : null;
        return m == null ? null : m.transformPosition(new Vector3f(0, -10.5f * PX, 0)).add(pes());
    }

    // A ball, disc or shuriken of the server's, between two of its ticks. null = there is none
    Vector3f fluxo(int kind, int id) {
        Vec3 p = NrFx.ponto(kind, id, UltCena.parcial());
        return p == null ? null : rel(p);
    }

    Entity quem(int id) {
        return Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
    }

    // How lit the world is there, for the solid things.
    float luzDo(Vector3f p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return 1;
        }
        BlockPos b = BlockPos.containing(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z);
        return .3f + .7f * Math.max(Math.max(0, level.getBrightness(LightLayer.SKY, b) - level.getSkyDarken()), level.getBrightness(LightLayer.BLOCK, b)) / 15f;
    }

    // Blocks of this act drawn with the world's own.
    void pedras(Vec3 cam) {
    }

    // q since the blow: the air ripples out of it.
    void dobra(Vector3f c, float raio, float forca, float q, float dura) {
        if (q > 0 && q < dura) {
            Tinta.dobra(mundo(c), raio, forca * (1 - q / dura), 2, eo(q / dura, 2));
        }
    }

    // How this body turns while one of his moves has it (NarutoCorpo): null = as it stands. meio: the point it turns round.
    Quaternionf corpo(Entity e, float parcial) {
        return null;
    }

    // How it shakes.
    Vector3f treme(Entity e) {
        return null;
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        olhos = FxAnchor.firstPersonSelf(dono);
        volLiga = false;
        solidas = true;
    }

    void po() {
        for (Poeira p : poeiras) {
            p.l.desenha(this, t);
        }
    }

    @Override
    void livra() {
        super.livra();
        giros.forEach(Uzumaki::livra);
    }

    // ---------- the blow of the Rasengan: it grinds and lets go ----------

    final class Pancada {
        final Uzumaki disco = giro(NarutoPecas.CHAKRA, 2.6f), onda = giro(NarutoPecas.VENTO, 1.7f), piso = giro(NarutoPecas.TERRA, 2.4f);
        private final Fitas sai = fitas(NarutoPecas.VENTO, 3), garra = fitas(NarutoPecas.CHAKRA, 7);
        private final Poeira po = poeira(4);
        private final float g, raio;
        final Vector3f c = new Vector3f(), d = new Vector3f(FRENTE), chao = new Vector3f();
        private boolean temChao;
        float bat = -1, sol = -1;
        int alvo = -1;

        // raio: the ball's; g: how much bigger than the Rasengan everything is
        Pancada(float raio, float g) {
            this.raio = raio;
            this.g = g;
        }

        private void onde(Vec3 pos, Vec3 dir, int quem) {
            c.set(rel(pos));
            alvo = quem;
            if (dir.lengthSqr() > 1.0e-6) {
                d.set((float) dir.x, (float) dir.y, (float) dir.z).normalize();
                rumo(dir.x, dir.z);
            }
            chao.set(noChao(new Vector3f(c).sub(0, 1.1f, 0)));
            temChao = temChao(chao, .6f);
        }

        void encosta(Vec3 pos, Vec3 dir, int quem) {
            onde(pos, dir, quem);
            bat = t;
            // the air goes out at his back while it grinds
            sai.joga(r, t, n(16), new NarutoPecas.Leva(t, .36f, .34f, .22f, 1.25f * g, .8f, .2f, 2.7f * g, 0, .085f * g, .7f));
            for (int i = temChao ? n(14) : 0; i > 0; i--) {
                double a = r.d() * 6.283, q = .4 + .5 * r.d(), s = Math.sin(a), k = Math.cos(a);
                po.um(t, NarutoPecas.v3(chao.x + s * q, chao.y + .1, chao.z + k * q), NarutoPecas.v3(k * 3, .5, -s * 3), t + .4f * r.f(), .5f + .3f * r.f(), .14f + .16f * r.f(), chao.y + .04f);
            }
            estala(c, 0xCCEDFF, .10f, 2, 0, 0);
        }

        void solta(Vec3 pos, Vec3 dir, int quem) {
            onde(pos, dir, quem);
            sol = t;
            bat = bat < 0 ? t - .5f : bat;
            garra.joga(r, t, n(15), new NarutoPecas.Leva(t, .03f, .42f, .3f, 2.7f * g, .42f, 0, 1.6f * g, .4f, .15f * g, .8f))
                    .joga(r, t, n(9), new NarutoPecas.Leva(t + .02f, .05f, .55f, .35f, 1.3f * g, 1.1f, .2f, 6.2f * g, 0, .13f * g, .6f));
            for (int i = 0, n = temChao ? n(26) : 0; i < n; i++) {
                double a = i * 2.39996 + r.d(), q = .5 + .5 * r.d(), f = (3 + 5 * r.d()) * g, s = Math.sin(a), k = Math.cos(a);
                po.um(t, NarutoPecas.v3(chao.x + s * q, chao.y + .12, chao.z + k * q), NarutoPecas.v3(s * f + k * f * .6, .5 + r.d(), k * f - s * f * .6), t + .05f * r.f(), .6f + .6f * r.f(), (.18f + .26f * r.f()) * g, chao.y + .04f);
            }
            estala(c, 0xCCEDFF, .16f, 3, .26f, 4);
        }

        // The light and what the air does this frame.
        void quadro() {
            float a = t - bat, w = sol < 0 ? -1 : t - sol;
            clareia(new Vector3f(d).mul(-.4f).add(c), .4f, 6 * g, w > 0 ? 1.5f * exp(-w * 5) : (1 + .18f * sin(t * 44)) * su(a / .06f));
            v.set("uVento", w > 0 ? 1.4f * exp(-w * 3) : .6f);
            if (w < 0) {
                Tinta.dobra(mundo(c), 1.5f * g, .14f, 1, 0);
            } else {
                dobra(c, 4.4f * g, .75f, w, .34f);
            }
        }

        // The ground's part, under everything else.
        void chao() {
            float a = t - bat, w = sol < 0 ? -1 : t - sol;
            if (bat < 0 || !temChao) {
                return;
            }
            Vector3f p = new Vector3f(chao).add(0, .07f, 0);
            if (w < 0) {
                piso.desenha(AtoNaruto.this, t, p, CIMA, (1 + 1.3f * a / .5f) * g, .02f, .15f, t * 7, .75f * su(a / .15f) * cc, .3f);
            } else {
                piso.desenha(AtoNaruto.this, t, p, CIMA, (2.3f + 2.6f * eo(w / .7f, 2)) * g, .03f, .15f + .85f * cl(w / .95f, 0, 1), t * 7 - w * 3, .8f, .3f + .5f * cl(w / .9f, 0, 1));
            }
        }


        void desenha(NarutoPecas.Bola bola) {
            if (bat < 0) {
                return;
            }
            AtoNaruto o = AtoNaruto.this;
            float a = t - bat, w = sol < 0 ? -1 : t - sol, gi = t * 9;
            Vector3f costas = new Vector3f(d).negate();
            if (w < 0) {
                float k = eo(a / .09f, 2) * corta;
                disco.desenha(o, t, new Vector3f(d).mul(-.12f).add(c), costas, (1.05f + .10f * sin(t * 37)) * g * k, .42f, 0, gi, .95f, .14f);
                sai.desenha(o, t, c, d, corta, 1);
                bola.desenha(o, t * 1.3f, new Vector3f(d).mul(-(raio + .06f)).add(c), raio + .12f * su(a / .2f) + .02f * sin(t * 60), 1, 1 - corta, 1.25f);
            } else {
                float k = eo(w / .26f, 3), q = w / .20f;
                disco.desenha(o, t, new Vector3f(d).mul(.1f).add(c), costas, (1.05f + 1.7f * k) * g, -.25f, cl(w / .42f, 0, 1), gi, .9f, .22f + .45f * cl(w / .3f, 0, 1));
                onda.desenha(o, t, new Vector3f(d).mul(.3f + 2.4f * k).add(c), costas, (.5f + 1.25f * k) * g, .8f, cl((w - .03f) / .40f, 0, 1), gi * .8f, .8f, .35f);
                bola.desenha(o, t * 1.6f, c, (raio + .12f) * (1 + 1.25f * eo(q, 2)), 1, su(q * 1.25f), 1.3f);
                sai.desenha(o, t, c, d);
                garra.desenha(o, t, c, d);
            }
        }
    }

    // ---------- whoever flew ---------- turns like a drill with the wind wound round them, and lifts dust where they land

    final class Broca {
        private final Fitas vento = fitas(NarutoPecas.VENTO, 9, true);
        private final Poeira po = poeira(6);
        private final Uzumaki piso = giro(NarutoPecas.TERRA, 2);
        private final Vector3f d = new Vector3f(FRENTE), onde = new Vector3f(), caiu = new Vector3f();
        private float sol = -1, toca = -1;
        private int alvo = -1;
        private boolean temChao;

        void solta(int quem, Vector3f rumo) {
            alvo = quem;
            sol = t;
            d.set(rumo);
            vento.joga(r, t, n(13), new NarutoPecas.Leva(0, .5f, .42f, .38f, .95f, 1, .7f, -2.5f, .3f, .10f, .7f));
        }

        private float quanto() {
            return sol < 0 ? 0 : toca < 0 ? su((t - sol) / .05f) : 1 - su((t - toca + .02f) / .14f);
        }

        void quadro() {
            Entity e = sol < 0 || toca >= 0 ? null : quem(alvo);
            if (sol < 0 || toca >= 0) {
                return;
            }
            float w = t - sol;
            if (e != null) {
                Vector3f p = rel(e.getPosition(UltCena.parcial()));
                Vector3f v = new Vector3f((float) (e.getX() - e.xo), (float) (e.getY() - e.yo), (float) (e.getZ() - e.zo));
                if (v.lengthSquared() > .0025f) {
                    d.lerp(v.normalize(), Math.min(1, dt * 14)).normalize();
                }
                onde.set(p);
            }
            boolean para = e == null || !e.isAlive() || w > .3f && (e.onGround() || Math.abs(UltCena.chao(ancora, onde.x, onde.z, -9000) - onde.y) < .12f);
            if (para || w > 1.6f) {
                toca = t;
                caiu.set(noChao(onde));
                temChao = temChao(caiu, .6f) && Math.abs(caiu.y - onde.y) < 1.2f;
                if (temChao) {
                    po.leva(r, t, n(24), caiu, t, .05f, .7f, true, 6, 1.4f, .95f, .36f, -1, 0, .05f);
                }
            }
        }

        void chao() {
            float q = toca < 0 || !temChao ? -1 : t - toca;
            if (q > 0) {
                piso.desenha(AtoNaruto.this, t, new Vector3f(caiu).add(0, .06f, 0), CIMA, .8f + 2.2f * eo(q / .5f, 2), .02f, cl(q / .7f, 0, 1), t * 6, .75f, .3f);
            }
        }

        void desenha() {
            float no = quanto();
            if (no > .01f && !FxAnchor.firstPersonSelf(alvo)) {
                vento.desenha(AtoNaruto.this, t, new Vector3f(onde).add(0, 1, 0), d, no, 1);
            }
        }

        Quaternionf corpo(Entity e) {
            float no = quanto();
            return e.getId() != alvo || no < .01f ? null : new Quaternionf().rotationAxis((t - sol) * 21 * no, d.x, d.y, d.z);
        }

        // when it is all over
        float fim() {
            return toca < 0 ? t + 1 : toca + 1.3f;
        }
    }

    // in the page's order: how big its source, how far, how strong
    void clareia(Vector3f p, float raio, float alcance, float forca) {
        luz(p, raio, alcance, forca);
    }

    static AtoNaruto novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case NarutoNet.RASENGAN -> new AtoRasengan(dono, pos, dir, (int) b, c > .5f, agora);
            case NarutoNet.CLONES -> new AtoClones(dono, pos, dir, agora);
            case NarutoNet.FUMO -> new AtoFumo(dono, pos, b, c, agora);
            case NarutoNet.TROCA -> new AtoTroca(dono, pos, dir, agora);
            case NarutoNet.RENDAN -> new AtoRendan(dono, pos, dir, (int) b, agora);
            case NarutoNet.SABIO -> new AtoSabio(dono, pos, dir, agora);
            case NarutoNet.EMBOSCA -> new AtoEmbosca(dono, pos, dir, (int) b, (int) c, agora);
            case NarutoNet.RASENSHURIKEN -> new AtoRasenshuriken(dono, pos, dir, (int) b, agora);
            case NarutoNet.FUUMA -> new AtoFuuma(dono, pos, dir, (int) b, agora);
            default -> null;
        };
    }
}
