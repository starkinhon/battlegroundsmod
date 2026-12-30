// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.Pedra;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.MeteoroPedacos;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Madara's Meteoro and Meteoro Duplo as in the approved preview (forja/madara-remake/site/golpes/meteoro.js): a round burnt rock
// under a red sky that opens where it goes through, with a trail of light, smoke that stays up there and a few tongues of fire;
// it breaks into pieces that fly, stick in the ground and cool, and the blast is a column that darkens to smoke. The rocks are
// the server's (MeteorRenderer keeps when each one falls), so a clash or a shockwave holds these too.
final class AtoMeteoro extends AtoMadara {
    private static final float CHAMA = INI + 1;
    // seconds the broken pieces stand before they sink
    private static final float FICA = 4.9f;
    private static Mesh prato;

    private static final class Lasca {
        MeteoroPedacos.Pedaco p;
        // the time of its flight already looked at, when it landed (-1: still up), and where it is once it did
        float visto, pousou = -1, cai;
        Vector3f onde;
    }

    private static final class Bloco {
        Pedra p;
        Vector3f s, e;
        float cai, tb = -1, idade, passa, jogada;
        // when it landed and when something erased it, in this attack's time
        float caiu = -1, sumiu = -1;
        final List<Lasca> lascas = new ArrayList<>();
        final Fogo.Fios rasto = new Fogo.Fios(12, 0, false), estoura = new Fogo.Fios(13, 0, false);
        final Fogo.Brasas brasas = new Fogo.Brasas(4, .6f), voa = new Fogo.Brasas(6, .6f);
    }

    private final List<Bloco> pedras = new ArrayList<>();
    private final boolean duplo;
    private Vector3f alvo = new Vector3f();
    private Vector3f dir = new Vector3f(0, -1, 0);
    private final UltGl.Sorte dado = new UltGl.Sorte(44);
    // the low flames left in the crater, once it is open
    private Fogo.Fios resto;

    AtoMeteoro(int dono, Vec3 onde, double agora, String skill) {
        super("meteoro", dono, onde, agora);
        acerta(agora, INI);
        cena = "meteoro";
        duplo = skill.startsWith("madara.meteoro_duplo");
        bloom = .2f;
        Rocha.prepara();
        v.set("uAmb", .66f, .36f, .30f).set("uFogE", .72f, .28f, .12f).set("uDes", .22f).set("uOndaC", 1, .45f, .10f).set("uFog", 118, 176).set("uPiso", -20);
    }

    // False when this rock is of another throw.
    boolean recebe(Pedra p, double agora) {
        if (cortado() || pedras.size() >= (duplo ? 2 : 1)) {
            return false;
        }
        Vector3f c = rel(p.chao());
        if (pedras.isEmpty()) {
            Vector3f d = rel(p.inicio());
            if (d.distance(pes()) > 420) {
                return false;
            }
            alvo = c;
            dir = rel(p.fim()).sub(d).normalize();
            acerta(agora, CHAMA + (float) p.idade(UltCena.parcial()) / 20);
        } else if (c.distance(alvo) > 6) {
            return false;
        }
        Bloco b = new Bloco();
        b.p = p;
        b.s = rel(p.inicio());
        b.e = rel(p.fim());
        b.cai = p.ticks() / 20f;
        b.jogada = t - (float) p.idade(UltCena.parcial()) / 20;
        solta(b);
        pedras.add(b);
        return true;
    }

    // What it lets go of on its way down: locks of fire torn off its sides and embers.
    private void solta(Bloco b) {
        float r = b.p.raio();
        for (int i = 0; i < 34; i++) {
            float q = .5f + (b.cai - .55f) * (float) Math.sqrt((i + dado.d()) / 34);
            Vector3f d = solto(dado);
            d.sub(new Vector3f(dir).mul(d.dot(dir))).normalize();
            Vector3f p = onde(b, q).add(new Vector3f(d).mul(r * (.95f + .25f * dado.f()))).add(new Vector3f(dir).mul(r * (.3f - 1.2f * dado.f())));
            b.rasto.poe(p, new Vector3f(p).add(new Vector3f(d).mul(r * (.25f + .7f * dado.f()))).add(new Vector3f(dir).mul(r * .8f * dado.f())), (dado.f() - .5f) * 3, q, .35f + .5f * dado.f(),
                    .5f + .4f * dado.f(), r * (.035f + .055f * dado.f()));
        }
        for (int i = 0; i < 420; i++) {
            float q = .3f + (b.cai - .35f) * (float) Math.sqrt(dado.d());
            Vector3f d = solto(dado);
            d.sub(new Vector3f(dir).mul(d.dot(dir)));
            Vector3f p = onde(b, q).add(new Vector3f(d).mul(r)).sub(new Vector3f(dir).mul(r * 2 * dado.f()));
            b.brasas.poe(p, d.mul(4 + 9 * dado.f()).add(new Vector3f(dir).mul(12 * dado.f())), q, .9f + 2.2f * dado.f(), .09f + .40f * dado.f() * dado.f() * dado.f(), 2);
        }
    }

    // It hits: fire and embers thrown out, and the rock in pieces.
    private void parte(Bloco b) {
        float r = b.p.raio(), rb = b.p.cratera();
        for (MeteoroPedacos.Pedaco p : MeteoroPedacos.de(b.p.chao(), r)) {
            Lasca l = new Lasca();
            l.p = p;
            b.lascas.add(l);
        }
        for (int i = 0; i < 44; i++) {
            float a = dado.f() * 6.283f;
            Vector3f d = new Vector3f((float) Math.cos(a), .45f + 1.1f * dado.f(), (float) Math.sin(a)).normalize(), p = new Vector3f(alvo).add(d.x * r * .9f, 2 + 5 * dado.f(), d.z * r * .9f);
            b.estoura.poe(p, new Vector3f(p).add(new Vector3f(d).mul(rb * (.7f + dado.f()))), (dado.f() - .5f) * 1.6f, .02f + .10f * dado.f(), .45f + .5f * dado.f(), .7f + .3f * dado.f(),
                    r * (.05f + .10f * dado.f()));
        }
        for (int i = 0; i < 260; i++) {
            Vector3f d = solto(dado);
            d.y = Math.abs(d.y) * 1.2f + .1f;
            b.voa.poe(new Vector3f(d).mul(r * .7f * dado.f()).add(alvo), d.mul(26 + 55 * dado.f()), .1f * dado.f(), 1.2f + 2.2f * dado.f(), .12f + .42f * dado.f() * dado.f(), 3);
        }
    }

    // Low flames in the open crater, fewer and smaller with time.
    private void sobra(Bloco b) {
        resto = new Fogo.Fios(14, 0, false);
        for (int i = 0; i < 130; i++) {
            float k = i / 130f, a = dado.f() * 6.283f, r = b.p.cratera() * 1.25f * (float) Math.sqrt(dado.d()), x = alvo.x + (float) Math.cos(a) * r, z = alvo.z + (float) Math.sin(a) * r;
            Vector3f p = new Vector3f(x, UltCena.chao(ancora, x, z, alvo.y) - .1f, z);
            if (p.y < alvo.y - b.p.fundo() * 1.6f - 3 || p.y > alvo.y + 12) {
                continue;
            }
            resto.poe(p, new Vector3f(p).add((dado.f() - .5f) * 1.6f, (1.4f + 4.2f * dado.f() * dado.f()) * (1 - .6f * k), (dado.f() - .5f) * 1.6f), (dado.f() - .5f) * 2,
                    1.4f + 4.2f * (float) Math.pow(k, 1.2), .6f + .7f * dado.f(), .95f, (.24f + .5f * dado.f()) * (1 - .55f * k));
        }
    }

    // Where a piece is now. They fall by the same rule on the server (Meteoro.pieces), which looks at the ground every tick.
    private Vector3f onde(Lasca l, float q, float dt) {
        net.minecraft.client.multiplayer.ClientLevel level = Minecraft.getInstance().level;
        while (l.pousou < 0 && l.visto < q && level != null) {
            l.visto += .05f;
            Vec3 p = l.p.em(l.visto);
            if (l.p.desce(l.visto) && (MeteoroPedacos.chao(level, p, l.p.raio()) || UltCena.coberto() && p.y < l.p.de().y - 1 + l.p.raio() * .35)) {
                l.pousou = l.visto;
                l.onde = rel(p);
            }
        }
        if (l.pousou < 0) {
            return rel(l.p.em(q));
        }
        // the ground it stood on went away
        if (level != null && !UltCena.coberto() && q < MeteoroPedacos.VOO && !MeteoroPedacos.chao(level, mundo(l.onde), l.p.raio())) {
            l.cai += 19 * dt;
            l.onde.y -= l.cai * dt;
        } else {
            l.cai = 0;
        }
        return new Vector3f(l.onde);
    }

    private Vector3f onde(Bloco b, float idade) {
        float k = cl(idade / b.cai, 0, 1), ac = b.p.acelera();
        return new Vector3f(b.s).lerp(b.e, k * (1 - ac) + k * k * ac);
    }

    private Vector3f agora(Bloco b) {
        Vec3 m = b.p.empurrada(UltCena.parcial());
        return onde(b, b.idade).add((float) m.x, (float) m.y, (float) m.z);
    }

    private void conta() {
        for (Bloco b : pedras) {
            if (b.caiu >= 0) {
                b.tb = t - b.caiu;
                continue;
            }
            if (b.sumiu >= 0) {
                continue;
            }
            b.idade = (float) b.p.idade(UltCena.parcial()) / 20;
            b.tb = b.idade - b.cai;
            if (b.tb >= 0) {
                b.caiu = t - b.tb;
                parte(b);
            } else if (!b.p.viva()) {
                b.sumiu = t;
                b.tb = -1;
            }
        }
    }

    private boolean noAr(Bloco b) {
        return b.sumiu < 0 && b.idade > 0 && b.tb < .04f;
    }

    // The second one is still to be thrown.
    private boolean falta() {
        return duplo && pedras.size() == 1 && pedras.get(0).idade < 2.6f && pedras.get(0).sumiu < 0;
    }

    // Seconds since the last one landed (less than zero: still to come).
    private float ultimo() {
        if (pedras.isEmpty()) {
            return t - CHAMA - 3.5f;
        }
        Bloco b = pedras.get(pedras.size() - 1);
        return b.sumiu >= 0 ? pedras.get(0).tb : falta() ? b.tb - 2 : b.tb;
    }

    private float primeiro() {
        return pedras.isEmpty() ? t - CHAMA - 3.5f : pedras.get(0).tb;
    }

    @Override
    float fim() {
        return pedras.isEmpty() ? CHAMA + 20 : t - ultimo() + 7;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("madara.meteoro");
    }

    @Override
    boolean cobre(String skill) {
        return skill.startsWith("madara.meteoro");
    }

    @Override
    void poseCortou(double agora) {
        if (pedras.isEmpty()) {
            corta(agora);
        }
    }

    @Override
    Vec3 centro() {
        return ancora.add(alvo.x, alvo.y, alvo.z);
    }

    @Override
    void quadro(double agora) {
        conta();
        if (pedras.isEmpty() ? t > CHAMA + .8f : pedras.stream().allMatch(b -> b.sumiu >= 0) && !falta()) {
            corta(agora);
        }
        float bu = ultimo(), pul = 1 + .05f * (float) Math.sin(t * 23) + .04f * (float) Math.sin(t * 37.3), fim = su((bu - 1.6f) / 3.6f), a = su((tc - CHAMA + .5f) / 1.9f) * cc;
        v.set("uDark", .9f * a * (1 - fim)).set("uImp", alvo.x, alvo.y, alvo.z).set("uMd", dir.x, dir.y, dir.z).set("uSombD", dir.x, dir.y, dir.z);
        float[] m = {0, 0, 0, 1, 0, 0, 0, 1}, e = new float[8], ca = new float[2], tb = {-1, -1}, re = {20, 20}, fl = new float[2], fu = new float[2], di = new float[2];
        Bloco perto = null, mU = null;
        List<float[]> bolas = new ArrayList<>();
        for (int i = 0; i < pedras.size(); i++) {
            Bloco b = pedras.get(i);
            Vector3f p = agora(b);
            float r = b.p.raio(), k = cl(b.idade / b.cai, 0, 1), some = b.sumiu >= 0 ? t - b.sumiu : -1;
            put(m, i, p, r);
            ca[i] = b.idade > 0 ? su(b.idade / .5f) * (some >= 0 ? 1 - su(some / .4f) : 1 - su((b.tb + .02f) / .4f)) * (.62f + .38f * k) : 0;
            fu[i] = b.idade > 0 ? su(b.idade / .7f) * (some >= 0 ? 1 - su(some / 1.2f) : 1 - su((b.tb - .2f) / 3.2f)) : 0;
            di[i] = p.distance(b.s) / r;
            fl[i] = b.idade * 1.5f + 1.1f * b.cai * k * k;
            if (noAr(b) && perto == null) {
                perto = b;
            }
            if (b.caiu >= 0) {
                mU = b;
                tb[i] = b.tb;
            }
            float desce = b.p.fundo() * .35f * su(b.tb / .4f);
            put(e, i, new Vector3f(alvo).sub(0, desce, 0), desce);
            re[i] = b.p.cratera() * 1.18f;
            if (fu[i] > .01f) {
                // the ball round the rock, its trail and its smoke
                float l = Math.min(15, di[i] + 1.5f);
                Vector3f c = p.sub(new Vector3f(dir).mul(r * l * .5f));
                bolas.add(new float[] {c.x, c.y, c.z, r * (l * .5f + 2.6f)});
            }
        }
        v.set("uM", m).set("uE", e).set("uCa", ca).set("uTb", tb).set("uRE", re).set("uFl", fl).set("uFu", fu).set("uDi", di);

        // light: the rock's own, stronger as it nears, then the blast's
        float luz = 0, sombra = 0;
        Vector3f pp = perto == null ? null : agora(perto);
        float kp = perto == null ? 0 : cl(perto.idade / perto.cai, 0, 1);
        if (perto != null) {
            v.set("uBola", pp.x, pp.y, pp.z).set("uBr", perto.p.raio()).set("uAlc", 34 + perto.p.raio()).set("uSomb", pp.x, pp.y, pp.z, perto.p.raio() * 1.12f);
            luz = (.3f + 1.7f * kp * kp) * su(perto.idade / .6f);
            sombra = su((perto.idade - .2f) / 1) * (.35f + .65f * kp);
        }
        for (Bloco b : pedras) {
            if (b.tb > 0 && !(perto != null && b.tb > 1.2f)) {
                float f = 3.2f * exp(-b.tb * .6f) * (1 - su((b.tb - 3) / 2.4f));
                if (f > luz || perto == null) {
                    luz = Math.max(luz, f);
                    v.set("uBola", alvo.x, alvo.y + 5 + 15 * su(b.tb / .8f), alvo.z).set("uBr", b.p.raio() * .8f).set("uAlc", 34);
                }
                sombra *= 1 - exp(-b.tb * 2);
            }
        }
        v.set("uLuz", luz * cc * pul).set("uSombF", sombra);

        // the ground: embers in the hole, the wave running out
        float ub = mU == null ? -1 : mU.tb, onda = mU == null ? 1 : mU.p.onda();
        v.set("uR", mU == null ? 15 : mU.p.cratera()).set("uBrasa", ub > 0 ? exp(-Math.max(0, ub - 1) * .3f) * (1 - .4f * su((ub - 3) / 3)) : 0)
                .set("uOnda", ub > 0 ? 3 + 40 * ub : -1).set("uOndaF", ub > 0 ? 1.0f * (1 - su((3 + 40 * ub) / onda - .15f)) : 0)
                .set("uVento", ub > 0 ? 1.6f * exp(-ub) : .5f * kp * kp);

        // the ground it burns, wider with the second, and what still burns on it
        if (mU != null) {
            if (torra == null) {
                torra = new Torra(ancora, alvo, alvo.y);
            }
            float rq = mU.p.cratera() * 1.35f;
            if (ub < .7f) {
                torra.roda(alvo, Math.min(rq, 90 * ub));
            }
            torra.poe(this, alvo, .9f * (1 - .6f * su((ub - 1.4f) / 3)), 14 * su(ub / 1.4f), 1 - su((bu - 5.2f) / 1.6f));
            if (resto == null && bu > .7f && !falta()) {
                sobra(mU);
            }
        }

        // the hole it opens in the clouds
        float nuvem = 96;
        Bloco fura = null;
        for (Bloco b : pedras) {
            b.passa = passagem(b, nuvem);
            if (fura == null || b.idade > b.passa || b.tb > 0) {
                fura = b;
            }
        }
        if (fura != null) {
            float q = (fura.tb > 0 ? fura.cai + fura.tb : fura.idade) - fura.passa;
            Vector3f f = onde(fura, fura.passa);
            v.set("uFuro", f.x, f.z, q > -.15f ? fura.p.raio() * 1.1f + (q + .15f) * 11 : 0, q > 0 ? exp(-q * .7f) : 0);
        } else {
            v.set("uFuro", 0, 0, 0, 0);
        }
        v.set("uFogo", perto != null ? 1 : Math.max(0, 1 - Math.max(0, ub) * .3f));

        // the ball that holds all of it, so the rest of the screen costs nothing
        if (mU != null && bu < 6.25f) {
            bolas.add(new float[] {alvo.x, alvo.y + 14, alvo.z, mU.p.cratera() * 1.18f * 3.4f});
        }
        volLiga = !bolas.isEmpty();
        if (volLiga) {
            float[] c = bolas.get(0);
            for (float[] d : bolas.subList(1, bolas.size())) {
                float l = (float) Math.sqrt((c[0] - d[0]) * (c[0] - d[0]) + (c[1] - d[1]) * (c[1] - d[1]) + (c[2] - d[2]) * (c[2] - d[2]));
                if (l + d[3] <= c[3]) {
                    continue;
                }
                if (l + c[3] <= d[3]) {
                    c = d;
                    continue;
                }
                float n = (l + c[3] + d[3]) / 2, u = (n - c[3]) / l;
                c = new float[] {mx(c[0], d[0], u), mx(c[1], d[1], u), mx(c[2], d[2], u), n};
            }
            v.set("uVS", c).set("uPiso", alvo.y - 20);
        }
    }

    private static void put(float[] a, int i, Vector3f p, float w) {
        a[i * 4] = p.x;
        a[i * 4 + 1] = p.y;
        a[i * 4 + 2] = p.z;
        a[i * 4 + 3] = w;
    }

    private float passagem(Bloco b, float y) {
        float a = 0, z = b.cai;
        for (int i = 0; i < 14; i++) {
            float h = (a + z) / 2;
            if (onde(b, h).y > y) {
                a = h;
            } else {
                z = h;
            }
        }
        return a;
    }

    @Override
    void malhas() {
        if (prato == null) {
            prato = UltGl.disk(96);
        }
        solidas = true;
        Bloco cai = null;
        for (int i = 0; i < pedras.size(); i++) {
            Bloco b = pedras.get(i);
            float q = t - b.jogada;
            b.rasto.desenha(this, q, Fogo.MUNDO, null, b.idade);
            b.brasas.desenha(this, q, Fogo.MUNDO, b.idade);
            if (b.caiu >= 0) {
                b.estoura.desenha(this, b.tb, Fogo.MUNDO, null, -1);
                b.voa.desenha(this, b.tb, Fogo.MUNDO, -1);
                lascas(b, i * 3);
            }
            if (!noAr(b)) {
                continue;
            }
            if (cai == null) {
                cai = b;
            }
            Mesh rocha = Rocha.bola((duplo ? 5 : 2) + i);
            if (rocha != null) {
                Vector3f eixo = new Vector3f(dir).cross(0, 1, 0);
                pedra(rocha, agora(b), b.p.raio(), eixo.lengthSquared() < 1.0e-5f ? eixo.set(1, 0, 0) : eixo.normalize(), b.idade * .7f + i, dir, .52f + .18f * cl(b.idade / b.cai, 0, 1), 1, 1);
            }
        }
        if (resto != null) {
            resto.desenha(this, ultimo(), Fogo.MUNDO, null, -1);
        }
        if (cai != null && pedras.get(0).caiu < 0) {
            float k = cl(cai.idade / cai.cai, 0, 1), pisca = -cai.tb < 1 ? ((int) (t * 20 / 3) % 2 != 0 ? 1 : .4f) : 1;
            float forca = (.06f + .3f * k) * pisca * su(cai.idade / .4f);
            desenha("disco", prato, 0, UltGl.ALFA, new Vals().set("uAp", forca).mat("modelMatrix", lugar(new Vector3f(alvo).add(0, .08f, 0), cai.p.dano())));
        }
    }

    // frente, fenda, atras: how much its front glows, its cracks burn and the fire behind it lights it.
    private void pedra(Mesh m, Vector3f p, float r, Vector3f eixo, float vira, Vector3f vai, float frente, float fenda, float atras) {
        desenha("madara_rocha", m, 0, UltGl.SOLIDA, new Vals().set("uMd", vai.x, vai.y, vai.z).set("uP", p.x, p.y, p.z, r).set("uQ", frente, fenda, atras, 0)
                .mat("modelMatrix", new Matrix4f().translation(p).rotate(vira, eixo).scale(r)));
    }

    private void lascas(Bloco b, int salto) {
        for (int i = 0; i < b.lascas.size(); i++) {
            Lasca l = b.lascas.get(i);
            float q = b.tb - .02f, desce = su((q - FICA) / 1.5f), r = (float) l.p.raio();
            Mesh m = q <= 0 || desce >= 1 || l.pousou < 0 && q > MeteoroPedacos.VOO ? null : Rocha.lasca(21 + (i + salto) % 6);
            if (m == null) {
                continue;
            }
            Vector3f p = onde(l, q, dt).sub(0, desce * r * 1.6f, 0);
            float u = l.pousou < 0 ? q : l.pousou, fria = 1 - su((q - u * .5f) / 3.6f);
            pedra(m, p, r * su(q / .06f), l.p.eixo().toVector3f(), (float) (l.p.vira() + l.p.gira() * u), l.p.vai().normalize().toVector3f(), .95f * fria, 1.15f * fria + .02f, .5f * fria);
        }
    }

    @Override
    void livra() {
        super.livra();
        for (Bloco b : pedras) {
            b.rasto.livra();
            b.estoura.livra();
            b.brasas.livra();
            b.voa.livra();
        }
        if (resto != null) {
            resto.livra();
        }
    }

    // ---------- the light camera ----------

    // How far up the rock is over what the camera already sees.
    private float sobe(Bloco b) {
        Entity e = entidade();
        if (e == null) {
            return 0;
        }
        Vector3f p = agora(b).sub(pes());
        Vector3f fr = new Vector3f(alvo).sub(pes());
        fr.y = 0;
        if (fr.lengthSquared() < 1) {
            return 0;
        }
        fr.normalize();
        Vec3 olha = Vec3.directionFromRotation(0, e.getViewYRot(UltCena.parcial()));
        // only while they look that way: whoever turns round to fight keeps a level camera
        float vira = su(((float) (olha.x * fr.x + olha.z * fr.z) + .1f) / .8f);
        float d = (float) Math.hypot(p.x, p.z), at = p.x * fr.x + p.z * fr.z;
        return vira * (at < 4 ? 35 : cl((float) Math.toDegrees(Math.atan2(p.y - 4, d)) - 22, 0, 35));
    }

    @Override
    void camera(Lente c, float n) {
        conta();
        float b1 = primeiro(), bu = ultimo();
        float a = n * lento((t - CHAMA + .35f) / 1.5f), fim = n * lento((b1 - .05f) / 1.7f), volta = n * lento((bu - 3.9f) / 2.2f), s = 0, tranco = 0;
        if (!pedras.isEmpty()) {
            s = sobe(pedras.get(0)) * (1 - lento(b1 / .7f));
            if (pedras.size() > 1) {
                s = Math.max(s, sobe(pedras.get(1)) * lento((b1 + .1f) / 1.1f)) * (1 - lento(bu / .7f));
            }
        }
        for (Bloco b : pedras) {
            tranco += b.tb > 0 ? exp(-b.tb * 2.4f) * su(b.tb / .07f) : 0;
        }
        float fica = 1 - volta;
        c.d = 4 + a * 4.2f * fica + fim * 7.5f * fica;
        c.lado = .95f + a * .65f * fica;
        c.alto = .15f - a * .3f * (1 - fim) + 6 * fim * fica;
        c.sobe = s * a + 7 * fim * fica;
        c.orb = .04f;
        c.fov = 70 + 15 * a * fica + 9 * n * tranco;
    }
}
