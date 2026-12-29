// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.SurraFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.gojo.SurraLugares;
import com.starkinhon.battlegroundsmod.power.powers.gojo.SurraRumo;

import net.minecraft.world.phys.Vec3;

// Gojo's B (forja/gojo-combo-b/fonte/site/golpes/combo.js, approved 2026-12-29): the splash of each blow, the black chips,
// the smear behind fist and foot, the Blue in the palm, on the uppercut's knuckles and on the kick's foot, the shell it tears
// into, the cloud the kick sweeps and the dust where the body lands. No sky (Stark: the Blue never touches it).
// Everything is drawn in the preview's own space (z the way he hits, y 0 the ground he stands on), so the numbers are its own.
final class AtoSurra extends UltAto {
    private static final int GOLPES = SurraLugares.HORA.length, UP = 10, CHUTE = 11, NB = 20, FIOS = 34, SUGA = 46, SOLTAS = 80;
    private static final float TC = SurraLugares.CHUTE, CAI = SurraLugares.CAI, SEG = 1 / 20f;

    private final SurraFx.Luta luta;
    // the preview's stage in this place, and the camera seen from it
    private final Matrix4f palco = new Matrix4f(), vista = new Matrix4f(), volta = new Matrix4f();
    private final Vector3f olho = new Vector3f();
    // the preview's tick, and the one of the way in with the Azul (-1 = not in it)
    private float a, longe;
    // the clock it was cut at: no blow after it leaves anything behind
    private float ate = 1000;
    private Vec3 posto;

    private Mesh cartao, lasca, fio, suga, solta;
    private final Mesh[] borrao = new Mesh[3];
    private final float[][] fita = new float[3][NB * 6];

    // what goes in the frame
    private final Vals[] estalos = {new Vals(), new Vals()}, borroes = {new Vals(), new Vals(), new Vals()};
    private int nEstalos, nBorroes;
    private final Vals vFio = new Vals(), vSuga = new Vals(), vSolta = new Vals(), vLasca = new Vals();
    private boolean temFio, temSuga, temSolta, temLasca;

    AtoSurra(SurraFx.Luta luta, double agora) {
        super("surra", luta.caster, luta.rumo.zero, agora);
        this.luta = luta;
        bloom = .3f;
        v.set("uTinge", .8f).set("uCorL", .13f, .42f, 1).set("uAmb", .4f, .45f, .62f).set("uFogE", .2f, .24f, .34f).set("uDes", .25f)
                .set("uFog", 100, 158).set("uMa", 0).set("uChY", 0);
        monta();
    }

    private void monta() {
        posto = luta.rumo.zero;
        ancora = new Vec3(Math.floor(posto.x), Math.floor(posto.y + .01), Math.floor(posto.z));
        pe = rel(posto);
        rumo(luta.rumo.frente.x, luta.rumo.frente.z);
        palco.identity().set(new float[] {rz, 0, -rx, 0, 0, 1, 0, 0, rx, 0, rz, 0, pe.x, pe.y, pe.z, 1});
    }

    // ---------- what UltCena asks ----------

    @Override
    float fim() {
        return 1.0e6f;
    }

    @Override
    boolean acabou() {
        return luta.acabou;
    }

    @Override
    float peso() {
        return 1;
    }

    @Override
    float vale() {
        // any big attack near keeps its sky and its light
        return .15f;
    }

    @Override
    boolean minha(String skill) {
        return true;
    }

    @Override
    boolean cobre(String skill) {
        return false;
    }

    @Override
    void camera(Lente c, float nivel) {
    }

    @Override
    Vec3 centro() {
        return luta.golpe < 0 ? posto : luta.rumo.em(luta.rumo.zApanha(a) / 2, 0);
    }

    // ---------- the frame ----------

    private Vec3 mundo(float x, float y, float z) {
        Vector3f p = la(x, y, z);
        return new Vec3(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z);
    }

    private void dobra(Vector3f p, float raio, float forca, int modo, float idade) {
        ScreenFx.holdWarp(mundo(p.x, p.y, p.z), raio, forca, modo, new Vec3(0, 1, 0), idade);
    }

    // The place in a table of x, y, z every half tick.
    private static Vector3f le(float[] v, float em) {
        float x = cl(em * 2, 0, v.length / 3f - 1);
        int i = Math.min((int) x, v.length / 3 - 2);
        float u = x - i;
        return new Vector3f(mx(v[i * 3], v[i * 3 + 3], u), mx(v[i * 3 + 1], v[i * 3 + 4], u), mx(v[i * 3 + 2], v[i * 3 + 5], u));
    }

    // His hand or foot where it really is here: a wall behind the target and a low ceiling move both.
    private Vector3f certo(Vector3f p) {
        SurraRumo r = luta.rumo;
        return p.add(0, r.desceBate(a), r.volta(a));
    }

    // Where blow i lands.
    private Vector3f onde(int i) {
        float[] p = SurraLugares.ONDE[i];
        float h = SurraLugares.HORA[i];
        return new Vector3f(p[0], p[1] + luta.rumo.desceBate(h), p[2] + luta.rumo.volta(h));
    }

    @Override
    void quadro(double agora) {
        if (posto != luta.rumo.zero) {
            monta();
        }
        double tick = agora * 20;
        boolean bateu = luta.golpe >= 0;
        // cut: what was already loose fades, nothing new comes
        float cort = luta.corte < 0 ? 1 : 1 - su((float) (tick - luta.corte) / 5);
        a = bateu ? luta.relogio(tick) : -100;
        ate = luta.corte < 0 ? 1000 : luta.relogio(luta.corte);
        longe = !bateu && luta.palma >= 0 ? (float) (tick - luta.palma) : -1;
        boolean parado = bateu && SurraRumo.parado((float) (tick - luta.golpe)) >= 0;
        v.set("uAceso", 1).set("uDark", 0).set("uLuz", 0).set("uVento", 0).set("uCinza", 0).set("uOndaF", 0).set("uBu", -1, 0, 1, 0).set("uJa", -1, 0, 1, 0)
                .set("uCh", -1, 0, 0, 0).set("uSo", 0).set("uO", 0, -50, 0, .01f).set("uBr", .3f).set("uAlc", 4);
        volLiga = temFio = temSuga = temSolta = temLasca = false;
        nEstalos = nBorroes = 0;
        passos = 44;
        if (bateu) {
            temLasca = a < Math.min(TC + 20, ate + 3.5f);
            vLasca.set("uTk", a);
            estala(parado, cort);
            borra(cort);
        }
        azul(cort);
        if (bateu) {
            rasga(cort);
            chuta(cort);
        }
    }

    // The two newest blows, as splashes of light ink.
    private void estala(boolean parado, float cort) {
        for (int i = GOLPES - 1; i >= 0 && nEstalos < 2; i--) {
            float h = SurraLugares.HORA[i], k = SurraLugares.FORCA[i], d = (a - h + (parado ? 0 : .35f)) / (i > 9 ? 1.9f : 1.6f + k * .5f);
            if (a < h - .001f || h > ate || d > 1 || cort <= 0) {
                continue;
            }
            Vector3f p = i == UP ? certo(le(SurraLugares.LEVE, a - SurraLugares.LEVE_DE)) : onde(i);
            estalos[nEstalos++].set("uO", p.x, p.y, p.z, .3f + .3f * k).set("uGr", i * 2.1f).set("uI", d).set("uS", i * 7.3f).set("uAz", i > 9 ? 1 : .25f);
        }
    }

    // The smear of the limb that is hitting.
    private void borra(float cort) {
        for (int i = 0; i < GOLPES && nBorroes < 3; i++) {
            float h = SurraLugares.HORA[i], w = SurraLugares.RASTRO_DE[i], de = h - w, some = h + (i > 9 ? 3 : 1.6f);
            if (a < de || h > ate || a > some) {
                continue;
            }
            float f = Math.min(a, h + .4f), larg = i == CHUTE ? .24f : .15f, dy = luta.rumo.desceBate(a), dz = luta.rumo.volta(a);
            float[] g = fita[nBorroes], r = SurraLugares.RASTRO[i];
            int n = SurraLugares.RASTRO_N;
            for (int j = 0; j < NB; j++) {
                float x = cl((Math.max(de, f - j / (NB - 1f) * w) - de) / (w + .4f) * (n - 1), 0, n - 1);
                int q = Math.min((int) x, n - 2) * 6;
                float u = x - q / 6;
                for (int c = 0; c < 3; c++) {
                    float p = mx(r[q + c], r[q + 6 + c], u) + (c == 1 ? dy : c == 2 ? dz : 0), d = mx(r[q + 3 + c], r[q + 9 + c], u);
                    g[j * 6 + c] = p - d * larg * .3f;
                    g[j * 6 + 3 + c] = p + d * larg * 2;
                }
            }
            borroes[nBorroes++].set("uA", (a > h ? 1 - (a - h) / (some - h) : su((a - de) / (w * .4f))) * cort).set("uS", i * 3.1f).set("uAz", i > 9 ? 1 : 0);
        }
    }

    // The Blue: in the palm (only when far), on the fist that lifts, on the foot of the kick.
    private void azul(float cort) {
        Vector3f p = null;
        float r = 0, f = 0, pu = 0, rel = a;
        if (longe >= 0) {
            float total = SurraLugares.LONGE, l = longe - SurraLugares.PUXA;
            rel = longe;
            f = su(longe / 6) * (1 - su((longe - total + 3) / 3)) * cort;
            pu = luta.puxa >= 0 ? su(l / 3) : 0;
            p = le(SurraLugares.PALMA, Math.min(longe, total));
            r = .15f * f * (1 + .25f * pu);
            if (luta.puxa >= 0 && f > 0) {
                Vector3f b = luta.alvo(this::noPalco);
                temFio = true;
                vFio.set("uDe", b.x, b.y, b.z).set("uPa", p.x, p.y, p.z).set("uK", l * .11f + 3)
                        .set("uQt", su((l + 1) / 3) * (1 - su((longe - total + 4) / 3)) * cort).set("uSolta", 0);
                dobra(new Vector3f(b).add(0, .6f, 0), 1.7f, .32f * pu * f, 2, rel * SEG);
                v.set("uVento", -1.1f * pu * f);
            }
        } else if (a > SurraLugares.LEVE_DE && a < SurraLugares.HORA[UP]) {
            f = su((a - SurraLugares.LEVE_DE) / 3 * 1.2f) * cort;
            r = .13f * f;
            p = certo(le(SurraLugares.LEVE, a - SurraLugares.LEVE_DE));
        } else if (a > SurraLugares.PE_DE && a < TC) {
            f = su((a - SurraLugares.PE_DE) / 7 * 1.2f) * cort;
            r = .2f * f;
            p = certo(le(SurraLugares.PE, a - SurraLugares.PE_DE));
        }
        if (p == null || f <= .02f) {
            return;
        }
        volLiga = true;
        passos = 8;
        v.set("uO", p.x, p.y, p.z, Math.max(r, .01f)).set("uSo", f).set("uGi", rel * .22f).set("uQu", rel * SEG * 1.5f).set("uNo", .3f, .9f, -.2f)
                .set("uVS", p.x, p.y, p.z, r * 2.35f + .05f).set("uBr", .3f).set("uAlc", 4).set("uLuz", .55f * f);
        poe("uBola", la(p.x, p.y, p.z));
        temSuga = true;
        vSuga.set("uModo", 1).set("uO", p.x, p.y, p.z, Math.max(r, .01f)).set("uQt", f).set("uAlcF", pu > 0 ? 9 : 5).set("uTamF", r * .09f).set("uNo", .2f, .5f, 1).set("uIda", 0);
        dobra(p, r * 4.5f, .35f * f, 2, rel * SEG);
    }

    // It tears on the uppercut and on the kick.
    private void rasga(float cort) {
        for (int i = UP; i <= CHUTE; i++) {
            boolean up = i == UP;
            float R = up ? .6f : 1.35f, dur = up ? .22f : .36f, q = (a - SurraLugares.HORA[i]) * SEG;
            if (q < 0 || q > dur || SurraLugares.HORA[i] > ate || cort <= 0) {
                continue;
            }
            float li = q / dur;
            Vector3f h = onde(i), bc = up ? certo(le(SurraLugares.LEVE, a - SurraLugares.LEVE_DE)).lerp(h, .35f) : new Vector3f(h).add(0, -.1f * li, 5.5f * eo(li, 2));
            volLiga = true;
            passos = 40;
            v.set("uBc", bc.x, bc.y, bc.z).set("uBu", li, R * eo(li, 2.6f) + .1f, R * .15f * (1 - .45f * li), up ? 8 : 3).set("uVS", bc.x, bc.y, bc.z, R * 1.6f)
                    .set("uBr", .6f).set("uAlc", up ? 7 : 14).set("uLuz", (up ? 1 : 1.9f) * exp(-q * 7) * cort);
            poe("uBola", la(h.x, h.y, h.z));
            Vector3f o = up ? bc : h;
            temSolta = true;
            vSolta.set("uModo", 2).set("uIda", q).set("uQt", 1).set("uO", o.x, o.y, o.z, .1f).set("uAlcF", R * 1.9f).set("uTamF", .045f).set("uNo", .2f, .5f, 1);
            dobra(h, R * 2, .7f * (1 - li), 0, q);
        }
    }

    // The cloud the kick sweeps and the dust of the furrow.
    private void chuta(float cort) {
        float q = (a - TC) * SEG, qc = (a - luta.cai()) * SEG;
        if (q < 0 || TC > ate) {
            return;
        }
        Vector3f j = onde(CHUTE);
        float z = luta.rumo.zApanha(a) - j.z;
        if (q < 1) {
            volLiga = true;
            passos = 56;
            float l = Math.min(z + 2, 18);
            v.set("uJc", j.x, j.y, j.z).set("uJa", q, Math.min(z + 1, 17), .75f + .35f * eo(q / .5f, 3), .9f * su(q / .05f) * cort).set("uVS", j.x, j.y, j.z + l / 2, l / 2 + 3.4f);
        }
        if (qc > 0 && qc < 1.7f && luta.levanta) {
            volLiga = true;
            passos = 60;
            float z0 = luta.z0, z1 = luta.z1, y = luta.chao0;
            v.set("uCh", qc, z1, 0, z0).set("uChY", y);
            if (q < 1) {
                float de = j.z - 2, fim = z1 + 4;
                v.set("uVS", 0, 1.5f + Math.min(0, y), (de + fim) / 2, (fim - de) / 2 + 1 + Math.abs(y) / 2);
            } else {
                v.set("uVS", 0, 1 + y, (z0 + z1) / 2, (z1 - z0) / 2 + 5);
            }
        }
        v.set("uVento", 2.2f * exp(-q * 3) * cort);
        if (q < .5f) {
            Vector3f b = new Vector3f(0, luta.rumo.yApanha(a) + .7f, luta.rumo.zApanha(a));
            dobra(b, 2.4f, .6f * (1 - q / .5f), 0, q);
        }
    }

    // A point of the world in the preview's stage.
    private Vector3f noPalco(Vec3 p) {
        double x = p.x - posto.x, z = p.z - posto.z;
        return new Vector3f((float) (x * rz - z * rx), (float) (p.y - posto.y), (float) (x * rx + z * rz));
    }

    // ---------- drawing ----------

    // The camera as the preview's stage sees it.
    private Vals daqui(Vals own) {
        return own.mat("viewMatrix", vista).set("uCam", olho.x, olho.y, olho.z);
    }

    private void vira() {
        vista.set(v.all("viewMatrix")).mul(palco);
        volta.set(vista).invert();
        olho.set(volta.m30(), volta.m31(), volta.m32());
    }

    @Override
    Vals doVolume(Vals own) {
        return daqui(own).mat("uIV", volta);
    }

    private static Mesh grade(int n, float[] extra, int local) {
        int[] ix = new int[(n - 1) * 6];
        for (int i = 0; i < n - 1; i++) {
            int o = i * 6, b = i * 2;
            ix[o] = b;
            ix[o + 1] = b + 1;
            ix[o + 2] = b + 2;
            ix[o + 3] = b + 2;
            ix[o + 4] = b + 1;
            ix[o + 5] = b + 3;
        }
        return new Mesh(ix).data(local, 3, extra);
    }

    private static Mesh fagulhas(int n, int semente) {
        Sorte r = new Sorte(semente);
        float[] p = new float[n * 4], q = new float[n * 4];
        for (int i = 0; i < n; i++) {
            for (int c = 0; c < 4; c++) {
                p[i * 4 + c] = r.f();
            }
            q[i * 4] = r.f();
            q[i * 4 + 1] = (i + .5f) / n;
            q[i * 4 + 2] = r.f();
            q[i * 4 + 3] = r.f();
        }
        return UltGl.quad().each(3, 4, p).each(5, 4, q);
    }

    private static float acaso(int i) {
        double x = Math.sin(i * 127.1 + 3.7) * 43758.5453;
        return (float) (x - Math.floor(x));
    }

    private void faz() {
        if (cartao != null) {
            return;
        }
        cartao = UltGl.quad();
        suga = fagulhas(SUGA, 5);
        solta = fagulhas(SOLTAS, 8);
        for (int i = 0; i < 3; i++) {
            float[] uv = new float[NB * 4];
            for (int j = 0; j < NB; j++) {
                uv[j * 4] = uv[j * 4 + 2] = j / (NB - 1f);
                uv[j * 4 + 1] = -1;
                uv[j * 4 + 3] = 1;
            }
            borrao[i] = grade(NB, fita[i], 0).data(3, 2, uv);
        }
        int s = 41;
        float[] p = new float[s * 6];
        for (int i = 0; i < s; i++) {
            p[i * 6] = p[i * 6 + 3] = i / (s - 1f);
            p[i * 6 + 1] = -1;
            p[i * 6 + 4] = 1;
        }
        Sorte r = new Sorte(57);
        float[] fa = new float[FIOS * 4], fb = new float[FIOS * 4];
        for (int i = 0; i < FIOS; i++) {
            fa[i * 4] = (i + r.f() * .8f) / FIOS;
            fa[i * 4 + 1] = r.f();
            fa[i * 4 + 2] = r.f();
            fa[i * 4 + 3] = r.f();
            fb[i * 4] = r.f();
            fb[i * 4 + 1] = r.f();
            fb[i * 4 + 2] = r.f();
            fb[i * 4 + 3] = (i + .5f) / FIOS;
        }
        fio = grade(s, p, 0).each(3, 4, fa).each(5, 4, fb);
    }

    private int lascas;

    // Every blow's chips: the graphics card moves them.
    private void fazLascas() {
        if (lasca != null) {
            return;
        }
        int n = 0;
        for (int i = 0; i < GOLPES; i++) {
            n += Math.round(12 + 15 * SurraLugares.FORCA[i]);
        }
        float[] p = new float[n * 4], q = new float[n * 4], c = new float[n * 4];
        int o = 0;
        for (int j = 0; j < GOLPES; j++) {
            float k = SurraLugares.FORCA[j];
            Vector3f h = onde(j);
            for (int i = 0; i < Math.round(12 + 15 * k); i++, o += 4) {
                int s = j * 61 + i;
                float an = acaso(s) * 6.283f, ve = (.03f + .15f * acaso(s + 9)) * (.7f + .5f * k), up = (acaso(s + 5) - .3f) * .16f * (.7f + .5f * k);
                p[o] = h.x;
                p[o + 1] = h.y;
                p[o + 2] = h.z;
                p[o + 3] = SurraLugares.HORA[j];
                q[o] = (float) Math.cos(an) * ve;
                q[o + 1] = up;
                q[o + 2] = (float) Math.sin(an) * ve * .7f + ve * .7f;
                q[o + 3] = .03f + .075f * acaso(s + 3) * (j == CHUTE ? 1.7f : 1);
                c[o] = acaso(s + 21);
                c[o + 1] = acaso(s + 22);
                c[o + 2] = acaso(s + 23);
                c[o + 3] = 5 + 9 * acaso(s + 24);
            }
        }
        lascas = n;
        lasca = UltGl.cube().each(3, 4, p).each(5, 4, q).each(4, 4, c);
    }

    @Override
    void malhas() {
        faz();
        vira();
        if (temLasca) {
            fazLascas();
            solidas = true;
            desenha("surra_lasca", lasca, lascas, UltGl.SOLIDA, daqui(vLasca));
        }
    }

    @Override
    void frente() {
        faz();
        for (int i = 0; i < nBorroes; i++) {
            borrao[i].change(0, NB * 6);
            desenha("surra_borrao", borrao[i], 0, UltGl.ALFA, daqui(borroes[i]));
        }
        if (temFio) {
            desenha("surra_vento", fio, FIOS, UltGl.ALFA, daqui(vFio));
        }
        if (temSuga) {
            desenha("surra_fagulha", suga, SUGA, UltGl.ALFA, daqui(vSuga).set("uC1", .38f, .88f, 1).set("uC2", .95f, 1.05f, 1.1f));
        }
        if (temSolta) {
            desenha("surra_fagulha", solta, SOLTAS, UltGl.ALFA, daqui(vSolta).set("uC1", .25f, .66f, 1).set("uC2", 1, 1.1f, 1.15f));
        }
        for (int i = 0; i < nEstalos; i++) {
            desenha("surra_estalo", cartao, 0, UltGl.FRENTE, daqui(estalos[i]));
        }
    }

    @Override
    void livra() {
        for (Mesh m : new Mesh[] {cartao, lasca, fio, suga, solta, borrao[0], borrao[1], borrao[2]}) {
            if (m != null) {
                m.free();
            }
        }
    }
}
