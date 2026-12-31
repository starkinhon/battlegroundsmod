// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.InoFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Cabelo;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Espirito;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Losango;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Rastro;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Solto;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Vidro;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Z, Shintenshin: the diamond of her hands, her spirit (herself in light, with her own skin) that leaves the body, goes in by the
// forehead of whoever it reaches and comes back; when she lets go on purpose the mind she held breaks as glass.
final class AtoShintenshin extends AtoIno {
    private static final float SOBE = 9 * TK, VAI = 15 * TK;
    // how far back in time the veil goes
    private static final float VEU = .34f, VEU_VOLTA = .22f;
    private static final int GUARDA = 64;

    private final int fio;
    private final boolean polen;
    private final Losango losango = new Losango();
    private final Espirito espirito;
    private final Cabelo cabelo = new Cabelo();
    private final Rastro rastro = new Rastro();
    private final Vidro vidro = new Vidro();
    private final float[] veu = new float[InoPecas.NP * 3];
    // where its chest has been: the last GUARDA frames, time first
    private final float[][] passou = new float[GUARDA][4];
    private int quantos;
    private final Vector3f p = new Vector3f(), d = new Vector3f(0, 0, 1), de = new Vector3f(), alvo = new Vector3f();
    private int corpo = -1;
    private float pegou = -1, soltou = -1, volta = -1, dura, acordou = -1, antes;
    private boolean quebra, tem;
    private float al, deita, desfaz, esc = 1, rola, velo;

    AtoShintenshin(int dono, Vec3 pos, Vec3 dir, int fio, boolean polen, double agora) {
        super(com.starkinhon.battlegroundsmod.power.powers.sub.nr.InoNet.SHINTEN, dono, pos, dir, 11, agora);
        this.fio = fio;
        this.polen = polen;
        d.set(rx, 0, rz);
        p.set(la(0, .75f, .1f));
        Entity e = entidade();
        espirito = new Espirito(e == null ? 0 : Olhos.pele(e), e instanceof AbstractClientPlayer j && j.getSkin().model() != PlayerSkin.Model.SLIM ? 4 : 3);
        peca(losango, losango::livra);
        peca(espirito, espirito::livra);
        peca(cabelo, cabelo::livra);
        peca(rastro, rastro::livra);
        peca(vidro, vidro::livra);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        switch (fase) {
            case 1 -> {
                pegou = t;
                corpo = (int) b;
                de.set(p);
                Entity e = quem(corpo);
                alvo.set(e == null ? rel(pos).add(0, 1.6f, 0) : testa(e));
                caco(t + .02f, alvo, 26);
                AtoMentes.acorda();
                AtoMentes.varre(corpo, 1.5f, .55f);
            }
            case 3 -> {
                soltou = t;
                quebra = b > .5f;
                Entity e = quem(corpo);
                alvo.set(e == null ? rel(pos) : testa(e));
                caco(t, alvo, quebra ? 44 : 14);
                for (int i = 0, n = quebra ? n(16) : 0; i < n; i++) {
                    petalas.um(t, new Solto(new Vector3f(alvo), solto().mul(1.6f + 2.6f * r.f()).add(0, 1, 0), t, 1.1f + .9f * r.f(), .10f + .08f * r.f(), 2.2f, 1.4f, .5f, InoPecas.LIL[i % 4]));
                }
            }
            case 5 -> {
                volta = t;
                dura = Math.max(1, b) * TK;
                de.set(rel(pos).add(0, 1.03f, 0));
                quantos = 0;
            }
            case 6 -> acordou = t;
            default -> {
            }
        }
    }

    private void anda() {
        al = 0;
        esc = 1;
        desfaz = rola = 0;
        velo = 1;
        antes = antes == 0 ? t : antes;
        Vector3f era = new Vector3f(p);
        if (s < SOBE || acordou >= 0 && t > acordou + .1f || volta < 0 && pegou >= 0 && t - pegou > 5 * TK) {
            tem = false;
            quantos = 0;
            return;
        }
        Vector3f nasce = la(0, .75f + .85f * sin(su((s - SOBE) / (VAI - SOBE)) * 1.9f), .1f + .45f * su((s - SOBE) / (VAI - SOBE)));
        if (volta >= 0) {
            float j = su((t - volta) / dura), k = (t - volta) / dura;
            Vector3f casa = la(0, .28f, -.75f);
            float longe = Math.min(1, de.distance(casa) / 6);
            p.set(de).lerp(casa, j).add(gira(-.9f * sin(j * PI) * longe, 1.25f * sin(j * PI) * longe, 0));
            al = su(k * 6) * (1 - su((k - .86f) / .14f));
            deita = .9f;
            esc = (corpo >= 0 ? mx(.35f, 1, su(k * 5)) : 1) * mx(1, .4f, su((k - .8f) / .2f));
            desfaz = .5f * su((k - .82f) / .18f);
        } else if (pegou >= 0) {
            float en = su((t - pegou) / (5 * TK));
            Entity e = quem(corpo);
            if (e != null) {
                alvo.set(testa(e));
            }
            p.set(de).lerp(alvo, en);
            al = 1 - su((en - .8f) / .2f);
            esc = mx(1, .22f, en);
            desfaz = .55f * en * en;
        } else {
            float k = (s - SOBE) / (VAI - SOBE);
            al = su(k * 1.6f);
            deita = su(k * 1.05f - .1f);
            velo = s >= VAI ? 1 : k * .6f;
            if (s < VAI) {
                p.set(nasce);
            } else {
                Vec3 q = InoFx.ponto(com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.INO_SPIRIT, fio);
                float w = s - VAI;
                if (q != null) {
                    Vector3f lado = new Vector3f(d.z, 0, -d.x);
                    p.set(nasce).lerp(rel(q).add(0, 1.03f + .37f * (1 - su(w / .35f)) + .05f * sin(w * 14), 0).add(lado.mul(.10f * sin(w * 5.5) * su(w / .3f))), su(w / .12f));
                } else {
                    p.add(new Vector3f(d).mul(11 * dt));
                }
            }
            rola = .10f * sin(s * 5);
        }
        if (tem && dt > 1.0e-4f && (s >= VAI || volta >= 0)) {
            Vector3f vai = pegou >= 0 && volta < 0 ? new Vector3f(alvo).sub(de).add(new Vector3f(d).mul(.2f)) : new Vector3f(p).sub(era);
            if (vai.length() > .02f) {
                d.lerp(vai.normalize(), Math.min(1, dt * 16));
                d.normalize();
            }
        }
        if (!tem && volta >= 0) {
            d.set(la(0, .28f, -.75f).sub(de));
            d.normalize();
        }
        if (olhos) {
            // out of her own eyes: it only shows once it is far enough to be seen whole
            float longe = p.distance(rel(net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()));
            al *= su((longe - 1.1f) / 1.4f);
        }
        tem = true;
        System.arraycopy(new float[] {t, p.x, p.y, p.z}, 0, passou[quantos++ % GUARDA], 0, 4);
    }

    // Where its chest was then.
    private Vector3f estava(float quando) {
        float[] a = null;
        for (int i = quantos - 1; i >= Math.max(0, quantos - GUARDA); i--) {
            float[] b = passou[i % GUARDA];
            if (b[0] <= quando) {
                float k = a == null ? 0 : cl((quando - b[0]) / Math.max(1.0e-4f, a[0] - b[0]), 0, 1);
                return a == null ? new Vector3f(b[1], b[2], b[3]) : new Vector3f(b[1], b[2], b[3]).lerp(new Vector3f(a[1], a[2], a[3]), k);
            }
            a = b;
        }
        return a == null ? new Vector3f(p) : new Vector3f(a[1], a[2], a[3]);
    }

    @Override
    void quadro(double agora) {
        Entity e = quem(corpo);
        if (soltou < 0 && e != null) {
            alvo.set(testa(e));
        }
        anda();
        Vector3f selo = la(0, 1.32f, .62f);
        if (s > 0 && s < SOBE + .1f) {
            amassa(selo, .8f, .05f * su(s / SOBE * 2) * corta, 0, 0);
            acende(la(0, 1.35f, .9f), .35f * su(s / SOBE * 2) * (1 - su((s - SOBE) / .1f)), .3f);
        }
        if (tem) {
            acende(p, .34f * al, .6f);
            // the way it flies: specks of light, and the pollen it follows
            for (int i = cortado() || velo < .9f ? 0 : agora(r, polen && pegou < 0 && volta < 0 ? 170 : 76); i > 0; i--) {
                boolean ouro = polen && volta < 0 && i % 2 == 0;
                pontos.um(t, new Solto(new Vector3f(p).add((r.f() - .5f) * .7f, (r.f() - .5f) * .7f, (r.f() - .5f) * .7f), solto().mul(.6f).add(new Vector3f(d).mul(-.4f)), t + .02f * r.f(),
                        ouro ? .6f + 1.1f * r.f() : .4f + .7f * r.f(), (ouro ? .014f : .018f) + .026f * r.f() * r.f(), 1.5f, ouro ? .3f : -.3f, .5f, (ouro ? InoPecas.OURO : InoPecas.LUZ)[i % 3]));
            }
        }
        float q = pegou < 0 ? -1 : t - pegou, w = soltou < 0 ? -1 : t - soltou;
        if (q > 0 && q < .45f) {
            amassa(alvo, 1.5f, .22f * (1 - q / .45f), 1, 0);
            acende(alvo, .5f * (1 - q / .45f), .6f);
        }
        if (w > 0 && w < .4f) {
            float k = quebra ? 1 : .5f;
            amassa(alvo, 2.4f, .20f * k * (1 - w / .4f), 2, w / .4f);
            acende(alvo, .6f * k * (1 - w / .4f), .6f);
        }
    }

    @Override
    void frente() {
        float q = s / SOBE;
        Vector3f selo = la(0, 1.32f, .62f), olha = new Vector3f(rx, 0, rz);
        losango.desenha(this, t, s < SOBE ? maos(selo, .75f) : selo, olha, .275f * mx(1.5f, 1, sai(q * 2)) * (1 + 1.1f * sai((s - SOBE) / .22f)), eo(q * 1.4f, 2), su(q * 5) * (1 - su((s - SOBE) / (olhos ? .04f : .2f))) * corta);
        float forte = al * corta;
        if (tem && forte > .01f && esc > .03f) {
            espirito.desenha(this, s, p, d, deita, rola, forte, desfaz, esc);
            Vector3f lado = new Vector3f(d.z, 0, -d.x);
            if (lado.lengthSquared() < 1.0e-4f) {
                lado.set(1, 0, 0);
            }
            lado.normalize();
            Vector3f tras = new Vector3f(d).mul(-deita * .95f).add(0, mx(-.8f, .16f, deita), 0).normalize();
            cabelo.desenha(this, t, espirito.nuca, tras, lado, .155f * esc, 1.25f * esc, forte * (1 - desfaz));
            Vector3f alto = new Vector3f(espirito.topo).add(new Vector3f(d).mul(.3f * esc)), meio = new Vector3f(d).mul(-.55f * esc);
            float volta = this.volta >= 0 ? VEU_VOLTA : VEU;
            for (int i = 0; i < InoPecas.NP; i++) {
                float k = i / (InoPecas.NP - 1f);
                Vector3f o = k < .3f ? new Vector3f(alto).lerp(new Vector3f(p).add(meio), k / .3f) : estava(t - volta * (k - .3f) / .7f).add(meio);
                veu[i * 3] = o.x;
                veu[i * 3 + 1] = o.y;
                veu[i * 3 + 2] = o.z;
            }
            rastro.desenha(this, t, veu, .60f * esc * mx(.6f, 1, deita), forte * velo * .9f);
            clarao.desenha(this, p, 1.6f * esc, .15f * forte);
        }
        float b = pegou < 0 ? -1 : t - pegou, w = soltou < 0 ? -1 : t - soltou;
        if (!porDentro(corpo)) {
            if (b > 0 && b < .5f) {
                clarao.desenha(this, alvo, .5f + 1.1f * sai(b * 4), .6f * (1 - b / .5f) * corta);
            }
            if (w >= 0 && w < .4f) {
                clarao.desenha(this, alvo, .6f + .8f * sai(w * 5), (quebra ? .6f : .3f) * (1 - w / .4f));
            }
            Entity e = quem(corpo);
            if (quebra && w >= 0 && e != null) {
                vidro.desenha(this, meio(e), .58f, 1, w, 5, 0);
            }
        }
        super.frente();
    }

    @Override
    float fim() {
        return acordou >= 0 ? acordou + 1.35f : t - falou > 9 ? falou + 9 : t + 2;
    }
}
