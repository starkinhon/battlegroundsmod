// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Agulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Bolas;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Broca;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Estrela;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Raios;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Rolha;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Roupa;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Makankosappo (V): the heavy clothes come off and sink into the ground, blue lightning runs over him, the drill is born turning on
// his fingertips and leaves as a yellow heart with a purple blade wound round it; where it ends the ground goes up in a twist.
final class AtoMakanko extends AtoPiccolo {
    private static final float PESO = .25f, DEDO = 1.4f, VEL = 80;
    // how each piece leaves: where from, how fast, how high over the ground it lies, how fast it falls
    private static final float[][] VOA = {{0, 1.47f, -.17f, .05f, 1.6f, -1.6f, .06f, 26}, {0, 1.50f, 0, 1.8f, 2.3f, -1.7f, .10f, 22}, {0, 1.90f, 0, -1.9f, 2.6f, -1.3f, .07f, 22}};

    private final int faiscas;
    private final Roupa roupa = new Roupa();
    private final Bolas bolas = new Bolas(PiccoloPecas.MIOLO, 2, 12, 3.2f, .8f);
    private final Broca nasce = new Broca(.05f, .17f, .055f, 17, 34, .3f, 60, 190);
    private final Rolha rolha = new Rolha();
    private final Estrela estrela;
    private final Agulhas ouro = agulhas(PiccoloPecas.MIOLO), roxo = agulhas(PiccoloPecas.ESPIRAL), clara = agulhas(PiccoloPecas.MASENKO);
    private final Raios raios = new Raios(PiccoloPecas.AZUL);
    private final Lascas pedras;
    private final Vector3f dedo = new Vector3f(), a = new Vector3f(), d = new Vector3f(0, 0, 1), f0 = new Vector3f(), de = new Vector3f();
    private final float[] pousa = new float[3];
    private Broca raio;
    private float solta = -1, est = -1, comp, viva, yaw;
    private boolean baixo, furou, peso1, peso2, preparou;

    AtoMakanko(int dono, Vec3 pos, Vec3 dir, int faiscas, double agora) {
        super(GokuNet.MAKANKO, dono, pos, dir, 67, agora, 1, .93f, .42f);
        this.faiscas = faiscas;
        lote(raios.l);
        estrela = new Estrela(r, PiccoloPecas.MIOLO, 18, .55f, .5f, .035f, .02f, .10f, 5, 5);
        pedras = new Lascas(67, pos, 9, 1.9f, INI + DEDO + .5f, 1.3f, .5f, .7f, .07f, .10f);
        dedo.set(pe).add(0, 1.7f, 0);
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.SPARKS && id == faiscas || kind == CargaNet.PICCOLO && id == dono;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        Vector3f p = rel(pos);
        if (fase == 2 && solta < 0) {
            solta = t;
            a.set(p);
            d.set((float) dir.x, (float) dir.y, (float) dir.z);
            comp = Math.max(.1f, d.length());
            d.div(comp);
            if (olhos) {
                a.y -= .16f;
            }
            rumo(d.x, d.z);
            sai();
        } else if (fase == 3) {
            clara.leva(r, t, n(30), p, null, 1, false, t, .02f, .34f, 2, .085f, .35f, 1.1f);
            funis.mais(PiccoloPecas.ESPIRAL, p, d, 2.2f, .2f, .8f, t, .38f, .3f + r.f() * .6f);
            if (!furou) {
                furou = true;
                impacto(p, 0xFFEB4D, 23, 24);
            }
        } else if (fase == 4 && est < 0) {
            est = t;
            if (solta < 0) {
                solta = t - 1;
            }
            float h = borda(p, 2.2f);
            baixo = p.y - h < 3 && h - p.y < 4;
            f0.set(p.x, baixo ? h : p.y, p.z);
            if (baixo) {
                saias.mais(f0, t + .02f, 4.8f, .85f, 1.2f, .44f);
                terraLeve.leva(r, t, n(20), f0, t + .03f, .05f, 1.4f, 6, 6, 1.3f, .6f, -1, 0);
            }
        }
    }

    private void sai() {
        raio = new Broca(.125f, .333f, .133f, 4, 30, 1.7f, (int) cl(comp * 20, 60, 1400), (int) cl(comp * 40, 120, 2800));
        Vector3f p = pesNoChao();
        if (temChao(p, .6f)) {
            saias.mais(new Vector3f(p).add(gira(0, 0, .3)), t, 4.4f, .5f, .95f, .6f);
            terra.leva(r, t, n(12), p, t, .05f, .5f, 3.4f, 1.6f, .7f, .22f, 2.6f, angulo() + 3.1416f);
        }
        ouro.leva(r, t, n(26), a, new Vector3f(d).mul(-.15f), 1, false, t, .02f, .26f, 1.5f, .055f, .2f, 1);
        // the lightning the ray leaves round its way
        Vector3f x = new Vector3f(CIMA).cross(d), y;
        x = x.lengthSquared() < .001f ? new Vector3f(1, 0, 0) : x.normalize();
        y = new Vector3f(d).cross(x);
        for (int i = n((int) Math.min(420, comp * 7)); i > 0; i--) {
            double z = comp * r.d(), an = r.d() * 6.283, q = .42 + .50 * r.d() * r.d(), z2 = Math.min(comp, z + 1.6 + 3 * r.d()), an2 = an + (r.d() - .5) * .5, q2 = q * (.85 + .3 * r.d());
            raios.um(t, em(x, y, z, an, q), em(x, y, z2, an2, q2), t + (float) z / VEL + .55f * r.f() * r.f(), .12f + .2f * r.f(), .016f + .018f * r.f(), .055f);
        }
        for (int i = n((int) Math.min(60, comp * 1.5f)); i > 0; i--) {
            float z = 3 + Math.min(comp - 3, 48) * r.f(), l = r.f() < .5f ? .8f : -.8f;
            Vector3f q = new Vector3f(d).mul(z).add(a).add(gira(l, 0, 0));
            float h = UltCena.chao(ancora, q.x, q.z, -9000);
            if (z < comp && q.y - h < 2.2f && h < q.y + .8f) {
                q.y = h + .05f;
                terra.um(t, q, gira(l * 3 * r.d(), 1.2 + 2 * r.d(), 1), t + z / VEL + .05f * r.f(), .5f + .5f * r.f(), .16f + .24f * r.f(), h);
            }
        }
        estala(a, 0xFFFAD1, .14f, 2, 0, 0);
    }

    private Vector3f em(Vector3f x, Vector3f y, double z, double an, double q) {
        return new Vector3f(d).mul((float) z).add(a).add(new Vector3f(x).mul((float) (Math.cos(an) * q))).add(new Vector3f(y).mul((float) (Math.sin(an) * q)));
    }

    @Override
    float fim() {
        return est < 0 ? falou + 1.4f : est + 2.4f;
    }

    @Override
    boolean blocos(Vec3 cam) {
        float q = solta < 0 ? cortado() ? th : -1 : t - solta;
        if (q > 1.3f) {
            return false;
        }
        pedras.desenha(cam, t, solta < 0 ? tc : solta, q);
        return true;
    }

    @Override
    void quadro(double agora) {
        float s = t - INI, tk = s * 20, q = solta < 0 ? -1 : t - solta, f = est < 0 ? -1 : t - est;
        bolas.some(0);
        bolas.some(1);
        viva = 0;
        v.set("uVento", 0);
        DbFx.Ponto p = DbFx.ponto(SubNet.SPARKS, faiscas, UltCena.parcial());
        if (solta < 0 && !cortado() && (s < DEDO + .3f || p != null && !p.fim())) {
            falou = t;
        }
        Entity e = entidade();
        if (q < 0 && e != null) {
            rumoDe(e);
            if (e instanceof net.minecraft.world.entity.LivingEntity l) {
                float g = (float) Math.toRadians(net.minecraft.util.Mth.rotLerp(UltCena.parcial(), l.yBodyRotO, l.yBodyRot));
                rumo(-Math.sin(g), Math.cos(g));
            }
        }
        if (!cortado()) {
            pesos(s);
        }
        float k = su((tk - 32) / 50), lv = s > DEDO ? cl((s - DEDO) / .3f, 0, 1) * corta : 0;
        luz(dedo, .3f, 3.6f, 0);
        if (lv > 0 && q < .05f) {
            Vector3f m = naMao(true, -1, -10.6f);
            if (m != null) {
                dedo.set(m);
            } else if (e != null && olhos) {
                // through his own eyes the point is lower and to the side: he has to see where he aims
                Vec3 olha = e.getViewVector(UltCena.parcial());
                dedo.set(rel(e.getEyePosition(UltCena.parcial()).add(olha.scale(.95)))).add(gira(-.42, -.30, 0));
            } else if (p != null) {
                dedo.set(rel(p.pos()));
            }
            float some = q > 0 ? 1 - q / .05f : 1, menor = olhos ? .32f : 1;
            bolas.em(0, dedo, (.05f + .11f * k + .012f * sin(s * 47)) * lv * some * menor, s * 4, .15f, .7f);
            viva = lv * (.35f + .75f * k) * some * menor;
            luz(dedo, .3f, 3.6f, lv * (.12f + .40f * k) * (1 + .15f * sin(s * 53)));
            if (q < 0 && !cortado()) {
                carrega(s);
            }
        }
        if (q > 0) {
            float so = some(q);
            if (so < 1) {
                luz(new Vector3f(d).mul(Math.min(Math.min(comp, q * VEL + .8f), 13)).add(a), .3f, 6, .55f * (1 - so));
                v.set("uVento", 1.1f * (1 - so));
            }
            dobra(a, 3, .5f, q, .25f);
        }
        if (f > 0) {
            Vector3f c = new Vector3f(f0).add(0, .5f, 0);
            bolas.em(1, c, f < .5f ? 1.5f * eo(f / .08f, 2) * (1 - su((f - .08f) / .4f)) : 0, f * 3, .35f - f, .3f);
            luz2(new Vector3f(f0).add(0, 1.6f, 0), 8, 1.6f * exp(-f * 4));
            dobra(c, 4, .5f, f, .3f);
        }
    }

    // From the finger forward it comes apart, once it got there.
    private float some(float q) {
        return su((q - Math.max(.66f, comp / VEL + .32f)) / .62f);
    }

    private void pesos(float s) {
        if (!peso1 && s >= .55f) {
            peso1 = true;
            cai(gira(0, 0, -1.2), 1);
        }
        if (!peso2 && s >= .7f) {
            peso2 = true;
            cai(gira(.8, 0, -.75), .7f);
        }
    }

    private void cai(Vector3f onde, float g) {
        Vector3f p = onde.add(pes());
        p.y = chao(p.x, p.z, p.y, 2);
        if (temChao(p, .6f)) {
            saias.mais(p, t, 2.3f * g, .36f * g, .8f, .55f + g * .1f);
            terra.leva(r, t, n(9), p, t, .05f, .5f, 3 * g, 1.6f, .7f, .24f, -1, 0);
        }
        Tinta.treme(mundo(p), .05 * g, 9);
    }

    private void carrega(float s) {
        float u = cl((s - DEDO - .1f) / 2.2f, 0, 1);
        if (!olhos) {
            for (int i = agora(r, 54 * u); i > 0; i--) {
                ouro.puxa(r, t, dedo, 2.1f, .03f);
            }
        }
        for (int i = agora(r, 36 * cl((s - DEDO - .4f) / 1.9f, 0, 1)); i > 0; i--) {
            roxo.puxa(r, t, dedo, olhos ? 1.1f : 2.3f, olhos ? .015f : .03f);
        }
        pe.set(pes());
        float w = cl((s - DEDO - .2f) / 2.38f, 0, 1);
        for (int i = agora(r, 97 * 1.82f * (float) Math.pow(w, .82)); i > 0; i--) {
            Vector3f p = PiccoloPecas.pele(r), b = PiccoloPecas.pele(r);
            b.sub(p).mul(Math.min(1, .75f / Math.max(.1f, b.length()))).add(p);
            if (r.f() < .16f * w) {
                b.add(FreezaPecas.solto(r).mul(.8f));
            }
            b.y = Math.max(b.y, .05f);
            if (!olhos || p.y < 1.1f && b.y < 1.1f) {
                raios.um(t, la(p.x, p.y, p.z), la(b.x, b.y, b.z), t, .10f + .12f * r.f(), (.012f + .016f * r.f()) * (.6f + .7f * w), .13f);
            }
        }
        if (!olhos) {
            float z = cl((s - DEDO - .7f) / 1.9f, 0, 1);
            for (int i = agora(r, 48 * z); i > 0; i--) {
                Vector3f g = FreezaPecas.solto(r);
                g.z = Math.abs(g.z);
                g.mul(.5f + 1.3f * r.f() * z);
                raios.um(t, new Vector3f(dedo), gira(g.x, g.y, g.z).add(dedo), t, .09f + .1f * r.f(), .018f + .014f * r.f(), .15f);
            }
        }
    }

    private void roupas(float s) {
        float veste = su(s / .12f) * (cortado() ? corta : 1 - su((t - fim() + .7f) / .5f)), w = s - PESO;
        if (veste < .01f) {
            return;
        }
        if (w < 0) {
            if (olhos) {
                return;
            }
            de.set(pes());
            yaw = angulo();
        } else if (!preparou) {
            // from here on they are on their own
            preparou = true;
            if (de.lengthSquared() == 0) {
                de.set(pes());
                yaw = angulo();
            }
            float sx = (float) Math.sin(yaw), sz = (float) Math.cos(yaw);
            for (int i = 0; i < 3; i++) {
                float[] o = VOA[i];
                Vector3f p = GokuPecas.vira(o[0] + o[3] * .45, 0, o[2] + o[5] * .45, sx, sz).add(de);
                pousa[i] = chao(p.x, p.z, de.y, 4) - de.y + o[6];
            }
        }
        float sx = (float) Math.sin(yaw), sz = (float) Math.cos(yaw);
        for (int i = 0; i < 3; i++) {
            float[] o = VOA[i];
            float vy = o[4], g = o[7], l = (vy + (float) Math.sqrt(vy * vy + 2 * g * Math.max(.05f, o[1] - pousa[i]))) / g, q = cl(w, 0, l), k = q / l, h = w - l;
            if (olhos && w < l) {
                // not across his own eyes
                continue;
            }
            float y = w > l ? pousa[i] + Math.max(0, .10f * sin(cl(h / .16f, 0, 1) * Math.PI)) : o[1] + (w > 0 ? vy * q - g * q * q / 2 : 0);
            Vector3f p = GokuPecas.vira(o[0] + o[3] * q, y, o[2] + o[5] * q, sx, sz).add(de);
            Matrix4f m = new Matrix4f().translation(p).rotateY(yaw);
            float dobra = 0;
            switch (i) {
                case Roupa.CAPA -> {
                    m.rotateXYZ(k * 1.5708f, 0, k * .12f);
                    dobra = w < 0 ? 1 : h < 0 ? 1.6f : Math.max(0, 1 - h * 9);
                }
                case Roupa.OMBREIRA -> m.rotateXYZ(-k * 6.283f, k * .5f, 0);
                default -> m.rotateXYZ(k * .1f, k * 1.2f, -k * 6.283f);
            }
            roupa.desenha(this, i, m.scale(veste), dobra, Tinta.luz(mundo(p)));
        }
    }

    @Override
    void malhas() {
        float s = t - INI, q = solta < 0 ? -1 : t - solta, f = est < 0 ? -1 : t - est;
        roupas(s);
        bolas.corpo(this);
        estrela.desenha(this, t, dedo, viva);
        float n = su((s * 20 - 40) / 30);
        if (n > .02f && q < 0) {
            Vector3f vai = gira(.10, .10, 1).normalize();
            float k = su((s * 20 - 32) / 50);
            nasce.desenha(this, new Vector3f(dedo).add(gira(0, 0, .02)), vai, (.25f + .75f * n * k) * corta * (olhos ? .6f : 1), s, 0);
        }
        if (q > 0 && raio != null) {
            raio.desenha(this, a, d, Math.min(comp, q * VEL + .8f), q, some(q));
        }
        if (f > 0 && baixo) {
            rolha.desenha(this, new Vector3f(f0).add(0, -.6f, 0), 6.4f, 2.7f, f / .95f, 2.3f, .8f);
        }
        funis.desenha(this, t);
        soltos(ouro.l, roxo.l, clara.l, raios.l);
    }

    @Override
    void frente() {
        poeiras();
        bolas.halo(this);
    }

    @Override
    void livra() {
        super.livra();
        roupa.livra();
        bolas.livra();
        nasce.livra();
        rolha.livra();
        estrela.livra();
        if (raio != null) {
            raio.livra();
        }
    }
}
