// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.animal.luta;

import java.util.HashMap;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.animal.luta.Fichas.Ficha;
import com.starkinhon.battlegroundsmod.animal.luta.Fichas.Modelo;

import net.minecraft.util.Mth;

// A remade mob's skeleton and the pose it is in: the preview's Mob3D and Ator (previa/motor.js, anim.js) in Java. The client
// runs all of it every frame; the server only asks where a bone is (a shot leaves from the hand, a beam from the mouth).
// Model space is the preview's: y up, z ahead, in blocks, before the creature's own scale.
public final class Corpo {
    public static final float G = Mth.DEG_TO_RAD;
    private static final String[] CANAIS = {"raiz", "quadril", "tronco", "pescoco", "cabeca", "mandibula", "bracoE", "bracoD", "anteE", "anteD",
            "maoE", "maoD", "cauda1", "cauda2", "cauda3", "cauda4"};
    private static final int R = 0, Q = 6, T = 12, P = 18, C = 24, M = 30, BE = 36, BD = 42, AE = 48, AD = 54, C1 = 72, PE = 96, PD = 102, GG = 108, HH = 114,
            FE = 120, FD = 126;

    public static final class Osso {
        final String nome;
        final int pai;
        final float px, py, pz;
        public final float[] r = new float[3];
        public final float[] t = new float[3];
        public float s = 1;
        public final Matrix4f m = new Matrix4f();
        final boolean perna;

        Osso(String nome, int pai, float[] p) {
            this.nome = nome;
            this.pai = pai;
            px = p[0];
            py = p[1];
            pz = p[2];
            perna = nome.matches("f?(coxa|canela|pe)[ED]");
        }

        Vector3f p() {
            return new Vector3f(px, py, pz);
        }

        float ate(Osso o) {
            return p().distance(o.px, o.py, o.pz);
        }
    }

    public final Ficha f;
    public final Osso[] ossos;
    private final Map<String, Osso> o = new HashMap<>();
    private final Osso[] canal = new Osso[16];
    private final Osso[][] pernas = new Osso[4][];
    private final Osso[][] bracos = new Osso[2][];
    private final Osso[] patas;
    private final Osso arma, tronco, quadril, cabeca, pescoco, raiz;
    private final Osso[] cauda = new Osso[4];
    private final float u;

    // what it is doing
    public int clip = -1;
    public float ct;
    public float vel, movX, movZ, olha, yaw, coice, chifre;
    public boolean semArma, morto;
    // clip blend and the rest of the preview's state
    private final float[] v = new float[Fichas.NP], de = new float[Fichas.NP], tmp = new float[Fichas.NP];
    private float mix = 1, mt = 0.12f, fase = (float) Math.random(), tempo = (float) Math.random() * 9;
    private float fp = (float) Math.random() * 6, fa = (float) Math.random() * 6, chf, yawAntes;
    private final float[] rab = new float[4], tr = new float[2], tv = new float[2];
    public float corre;
    // the bones the fight itself turns or grows: index, scale, x, y, z
    public float[] extra = new float[0];
    // called when a foot lands
    public Runnable pisou;

    public Corpo(Ficha f, int modelo) {
        this.f = f;
        Modelo mo = f.modelo(modelo);
        ossos = new Osso[mo.ossos().length];
        java.util.List<Osso> pt = new java.util.ArrayList<>();
        for (int i = 0; i < ossos.length; i++) {
            ossos[i] = new Osso(mo.ossos()[i], mo.pai()[i], mo.p()[i]);
            o.put(ossos[i].nome, ossos[i]);
            if (ossos[i].nome.startsWith("pata")) {
                pt.add(ossos[i]);
            }
        }
        patas = pt.toArray(new Osso[0]);
        for (int i = 0; i < 16; i++) {
            canal[i] = o.get(CANAIS[i]);
        }
        String[] l = {"E", "D", "E", "D"};
        for (int i = 0; i < 4; i++) {
            String k = i > 1 ? "f" : "";
            if (o.containsKey(k + "coxa" + l[i])) {
                pernas[i] = new Osso[] {o.get(k + "coxa" + l[i]), o.get(k + "canela" + l[i]), o.get(k + "pe" + l[i])};
            }
        }
        for (int i = 0; i < 2; i++) {
            bracos[i] = new Osso[] {o.get("braco" + l[i]), o.get("ante" + l[i]), o.get("mao" + l[i])};
        }
        for (int i = 0; i < 4; i++) {
            cauda[i] = o.get("cauda" + (i + 1));
        }
        arma = o.get("arma");
        tronco = o.get("tronco");
        quadril = o.get("quadril");
        cabeca = o.get("cabeca");
        pescoco = o.get("pescoco");
        raiz = o.get("raiz");
        u = f.u > 0 ? f.u : quadril.py / f.divisor;
        System.arraycopy(f.base, 0, v, 0, Fichas.NP);
    }

    private boolean quatro() {
        return f.corpo == Fichas.QUAD;
    }

    public void toca(int clip, float mistura) {
        System.arraycopy(v, 0, de, 0, Fichas.NP);
        mix = 0;
        mt = Math.max(mistura, 1.0E-3f);
        this.clip = clip;
        ct = 0;
    }

    public void tranco(float x, float z) {
        tv[0] += x;
        tv[1] += z;
    }

    private static float sst(float a, float b, float x) {
        x = Mth.clamp((x - a) / (b - a), 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static float sin(double a) {
        return (float) Math.sin(a);
    }

    private static float cos(double a) {
        return (float) Math.cos(a);
    }

    private void anda(float[] o, float dt) {
        float vel = this.vel;
        float k = sst(0.15f, 2.4f * u, vel);
        float run = corre = sst(3.2f * (float) Math.sqrt(u), 7.5f * (float) Math.sqrt(u), vel);
        System.arraycopy(f.base, 0, o, 0, Fichas.NP);
        if (k <= 0.001f) {
            return;
        }
        float l = Mth.lerp(run, f.passoL, f.passoLa) * u, d = Mth.lerp(run, 0.62f, 0.40f), f0 = fase;
        fase = (fase + vel * dt / l) % 1;
        float mx = vel > 0.01f ? movX / vel : 0, mz = vel > 0.01f ? movZ / vel : 1, half = l * d / 2 / u;
        boolean q4 = quatro();
        for (int n = 0; n < (q4 ? 4 : 2); n++) {
            int i = n == 0 ? PE : n == 1 ? PD : n == 2 ? FE : FD;
            float off = n == 0 ? 0 : n == 1 ? 0.5f : n == 2 ? Mth.lerp(run, 0.75f, 0.5f) : Mth.lerp(run, 0.25f, 0);
            float ff = (fase + off) % 1, fant = (f0 + off) % 1, al, y = 0, ro;
            if (ff < d) {
                float q = ff / d;
                al = half * (1 - 2 * q);
                ro = 48 * sst(0.62f, 1, q) * Mth.lerp(run, 0.6f, 1);
            } else {
                float q = (ff - d) / (1 - d), e = q * q * (3 - 2 * q);
                al = half * (2 * e - 1);
                y = sin(Math.PI * Math.pow(q, 0.8)) * f.passoAlt * Mth.lerp(run, 0.55f, 1.15f);
                ro = Mth.lerp(sst(0, 0.85f, q), 48 + run * 25, -14);
            }
            if (fant > ff && pisou != null) {
                pisou.run();
            }
            o[i] = Mth.lerp(k, f.base[i], f.base[i] * 0.4f + al * mx);
            o[i + 1] = y * k;
            o[i + 2] = Mth.lerp(k, f.base[i + 2], al * mz + 0.05f);
            o[i + 3] = ro * k * (mz >= -0.2f ? 1 : 0.3f) * (q4 ? 0.6f : 1);
        }
        double w = fase * Math.PI * 2;
        float s = sin(w), c2 = cos(w * 2), qt = q4 ? 0.35f : 1;
        o[Q + 4] += k * (-f.passoBob * (1 + c2) * (1 + run) * 0.8f - run * 0.22f);
        o[Q + 2] += k * f.passoRol * cos(w - 0.4);
        o[Q + 3] += k * 0.10f * cos(w - 0.4) * (1 - run);
        o[Q + 1] += k * -8 * qt * s * (1 - 0.3f * run);
        o[Q] += k * f.passoLean * run * mz;
        o[T + 1] += k * 12 * qt * s;
        o[T + 2] += k * -f.passoRol * 0.8f * cos(w - 0.6);
        o[C + 1] += k * -6 * s;
        o[C] += k * (-f.passoLean * run * 0.9f * mz + 2.5f * cos(w * 2 - 1));
        o[P] += k * 2 * cos(w * 2 - 0.6);
        if (!f.nome.equals("soldado")) {
            o[BE] += k * f.passoAm * s * (0.5f + run * 0.5f);
            o[BD] += k * -f.passoAm * s * (0.5f + run * 0.5f);
            o[M] += k * (4 + 5 * run);
        } else {
            o[GG + 1] += k * 0.02f * c2;
            o[GG + 3] += k * 3 * c2;
        }
        for (int i = 1; i < 5; i++) {
            o[C1 + (i - 1) * 6 + 1] += k * 5 * sin(w - i * 0.7);
        }
    }

    // One step of dt seconds and the pose it leaves.
    public void passa(float dt) {
        tempo += dt;
        if (clip >= 0 && clip < f.clips.length) {
            ct += dt;
            f.clips[clip].em(ct, tmp);
        } else {
            anda(tmp, dt);
        }
        mix = Math.min(1, mix + dt / mt);
        float e = mix * mix * (3 - 2 * mix);
        for (int i = 0; i < Fichas.NP; i++) {
            v[i] = de[i] + (tmp[i] - de[i]) * e;
        }
        pose(dt);
    }

    // The server's: straight into the clip (or the standing pose) at that instant.
    public void direto(int clip, float t) {
        if (clip >= 0 && clip < f.clips.length) {
            f.clips[clip].em(t, v);
        } else {
            System.arraycopy(f.base, 0, v, 0, Fichas.NP);
        }
        this.clip = clip;
        pose(0);
    }

    private void pose(float dt) {
        float[] v = this.v;
        for (Osso b : ossos) {
            b.r[0] = b.r[1] = b.r[2] = b.t[0] = b.t[1] = b.t[2] = 0;
            b.s = 1;
        }
        fp += (vel * 2.2f / u + 1.2f) * dt;
        if (f.corpo == Fichas.ASA) {
            float w = 1 - Mth.clamp(v[GG], 0, 1);
            fa += dt * f.bate * (1 + 0.25f * Mth.clamp(vel / 8, 0, 1));
            float s = sin(fa), s2 = sin(fa - 0.9);
            v[BE + 2] += s * f.abre * w;
            v[BD + 2] -= s * f.abre * w;
            v[AE + 2] += s2 * f.abre * 0.7f * w;
            v[AD + 2] -= s2 * f.abre * 0.7f * w;
            v[Q + 4] -= s * 0.10f * w;
        }
        if (f.pula > 0 && clip < 0) {
            float k = sst(0.2f, 1.2f, vel), ff = Math.abs(sin(fp * 0.5));
            v[Q + 4] += ff * k * f.pula / u;
            v[Q] += (ff - 0.5f) * -14 * k;
        }
        for (int c = 0; c < 16; c++) {
            Osso b = canal[c];
            if (b == null) {
                continue;
            }
            int i = c * 6;
            for (int j = 0; j < 3; j++) {
                b.r[j] = v[i + j] * G;
                b.t[j] = v[i + 3 + j] * u;
            }
        }
        float viv = morto ? 0 : 1, resp = sin(tempo * (f.nome.equals("tiranossauro") ? 1.9 : 2.9)) * viv;
        quadril.t[1] += resp * 0.02f * u;
        tronco.r[0] += resp * 0.018f;
        cabeca.r[0] -= resp * 0.022f;
        for (Osso[] b : bracos) {
            if (b[0] != null) {
                b[0].r[0] += resp * 0.03f;
            }
        }
        // the jolt of a hit: a spring on the trunk and the head
        for (int j = 0; j < 2; j++) {
            tv[j] += (-tr[j] * 190 - tv[j] * 15) * dt;
            tr[j] += tv[j] * dt;
        }
        tronco.r[0] += tr[1] * 0.6f;
        tronco.r[2] -= tr[0] * 0.6f;
        cabeca.r[0] += tr[1] * 0.9f;
        cabeca.r[2] -= tr[0] * 0.9f;
        quadril.r[0] += tr[1] * 0.25f;
        chf += (chifre - chf) * Math.min(1, dt * 9);
        if (quatro() && clip < 0) {
            if (pescoco != null) {
                pescoco.r[0] += chf * 0.24f;
            }
            cabeca.r[0] += chf * 0.30f;
        }
        if (clip < 0) {
            float ol = Mth.clamp(olha, -0.9f, 0.9f);
            cabeca.r[1] += ol * 0.55f;
            if (pescoco != null) {
                pescoco.r[1] += ol * 0.35f;
            }
        }
        // the tail lags behind the body's turn
        if (cauda[0] != null) {
            float d = yaw - yawAntes;
            d = (float) Math.atan2(Math.sin(d), Math.cos(d));
            yawAntes = yaw;
            float puxa = -d * 1.6f;
            for (int i = 0; i < 4 && cauda[i] != null; i++) {
                rab[i] = Mth.clamp((rab[i] + puxa) * (float) Math.exp(-dt * (7 - i)), -0.6f, 0.6f);
                cauda[i].r[1] += rab[i] + sin(tempo * 1.4 - i * 0.8) * 0.045f * viv;
                cauda[i].r[0] += sin(tempo * 1.1 - i * 0.7) * 0.02f * viv;
                puxa = -d * (1.2f - i * 0.2f);
            }
        }
        for (Osso b : patas) {
            int i = b.nome.charAt(4) - '0';
            float lado = b.nome.endsWith("E") ? 1 : -1;
            double w = fp + i * 2.1 + (lado > 0 ? 0 : 3.14);
            b.r[1] += sin(w) * 0.34f;
            b.r[2] += lado * Math.max(0, cos(w)) * 0.30f;
        }
        for (int i = 0; i + 4 < extra.length; i += 5) {
            int k = (int) extra[i];
            if (k < ossos.length) {
                ossos[k].s = extra[i + 1];
                ossos[k].r[0] += extra[i + 2];
                ossos[k].r[1] += extra[i + 3];
                ossos[k].r[2] += extra[i + 4];
            }
        }
        if (arma != null) {
            float k = coice;
            coice *= (float) Math.exp(-dt * 18);
            arma.t[0] = v[GG];
            arma.t[1] = v[GG + 1] + k * 0.02f;
            arma.t[2] = v[GG + 2] - k * 0.07f;
            arma.r[0] = v[GG + 3] * G - k * 0.10f;
            arma.r[1] = v[GG + 4] * G;
            arma.r[2] = v[GG + 5] * G;
            arma.s = semArma ? 0.001f : 1;
        }
        for (Osso b : ossos) {
            if (!b.perna) {
                calc(b);
            }
        }
        for (int i = 0; i < 4; i++) {
            if (pernas[i] != null) {
                int c = i == 0 ? PE : i == 1 ? PD : i == 2 ? FE : FD;
                perna(pernas[i], i > 1, i % 2 == 0, v[c] * u, v[c + 1] * u, v[c + 2] * u, v[c + 3] * G, v[c + 4] * G);
            }
        }
        if (arma != null && bracos[0][0] != null) {
            Vector3f hd, he;
            if (semArma) {
                float s = sin(tempo * 16) * 0.07f;
                hd = tronco.m.transformPosition(new Vector3f(-0.36f, 1.76f + s, 0.06f));
                he = tronco.m.transformPosition(new Vector3f(0.36f, 1.76f - s, 0.06f));
            } else {
                hd = arma.m.transformPosition(new Vector3f(-0.445f, 0.755f, 0.065f));
                he = arma.m.transformPosition(new Vector3f(-0.385f, 0.79f, 0.385f));
                float w = v[HH + 3];
                if (w > 0) {
                    he.lerp(tronco.m.transformPosition(new Vector3f(v[HH], v[HH + 1], v[HH + 2])), Mth.clamp(w, 0, 1));
                }
            }
            braco(1, hd);
            braco(0, he);
        }
    }

    private void calc(Osso b) {
        if (b.pai >= 0) {
            b.m.set(ossos[b.pai].m);
        } else {
            b.m.identity();
        }
        // the preview's order: turn, then lean, then roll
        b.m.translate(b.px + b.t[0], b.py + b.t[1], b.pz + b.t[2]).rotateY(b.r[1]).rotateX(b.r[0]).rotateZ(b.r[2]);
        if (b.s != 1) {
            b.m.scale(b.s);
        }
        b.m.translate(-b.px, -b.py, -b.pz);
    }

    // Three joints to a target: fr is where the knee or the elbow points.
    private static void ik(Osso o1, Osso o2, Osso o3, Vector3f h, Vector3f a, Vector3f fr) {
        float l1 = o1.ate(o2), l2 = o2.ate(o3);
        Vector3f d = new Vector3f(a).sub(h);
        float l = d.length(), mx = (l1 + l2) * 0.998f;
        if (l > mx) {
            a.set(h).add(d.mul(mx / l));
            d.set(a).sub(h);
            l = mx;
        }
        l = Math.max(l, Math.abs(l1 - l2) * 1.05f + 1.0E-3f);
        Vector3f dn = d.lengthSquared() > 1.0E-10f ? new Vector3f(d).normalize() : new Vector3f(0, -1, 0);
        float k = (l1 * l1 - l2 * l2 + l * l) / (2 * l), alt = (float) Math.sqrt(Math.max(l1 * l1 - k * k, 0));
        fr.sub(new Vector3f(dn).mul(fr.dot(dn)));
        if (fr.lengthSquared() < 1.0E-8f) {
            fr.set(0, 0, 1);
        }
        fr.normalize();
        Vector3f j = new Vector3f(h).add(new Vector3f(dn).mul(k)).add(new Vector3f(fr).mul(alt));
        poe(o1, o2, h, j);
        poe(o2, o3, j, a);
    }

    private static void poe(Osso o, Osso prox, Vector3f w0, Vector3f w1) {
        Quaternionf q = new Quaternionf().rotationTo(prox.p().sub(o.px, o.py, o.pz).normalize(), new Vector3f(w1).sub(w0).normalize());
        o.m.identity().translate(w0).rotate(q).translate(-o.px, -o.py, -o.pz);
    }

    private void braco(int lado, Vector3f alvo) {
        Osso[] b = bracos[lado];
        Vector3f h = tronco.m.transformPosition(b[0].p());
        Vector3f fr = tronco.m.transformDirection(new Vector3f(lado == 0 ? 0.75f : -0.75f, -0.8f, -0.35f)).normalize();
        ik(b[0], b[1], b[2], h, alvo, fr);
        b[2].m.set(b[1].m);
    }

    // The foot stays where it is told (x, y, z, tilt, turn); the knee ahead, and behind on the front paws.
    private void perna(Osso[] b, boolean frente, boolean esq, float x, float y, float z, float inc, float vira) {
        Osso pe = b[2];
        Matrix4f q = (frente ? tronco : quadril).m, r = raiz.m;
        Vector3f h = q.transformPosition(b[0].p());
        Vector3f a = new Vector3f(pe.px + x, pe.py + y, pe.pz + z);
        if (inc > 0) {
            float k = pe.py * 1.6f;
            a.y += sin(inc) * k;
            a.z += (1 - cos(inc)) * k;
        }
        r.transformPosition(a);
        Vector3f fr = q.transformDirection(new Vector3f(sin(vira) + (esq ? 0.18f : -0.18f), 0, cos(vira) * (frente ? -1 : 1))).normalize();
        ik(b[0], b[1], pe, h, a, fr);
        pe.m.set(r).setTranslation(a).rotateY(vira).rotateX(inc).translate(-pe.px, -pe.py, -pe.pz);
    }

    // A point of a bone in model space.
    public Vector3f ponto(String nome, float x, float y, float z) {
        Osso b = o.get(nome);
        return (b == null ? tronco : b).m.transformPosition(new Vector3f(x, y, z));
    }
}
