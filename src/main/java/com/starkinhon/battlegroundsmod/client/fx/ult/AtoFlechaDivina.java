// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.AttackClock;
import com.starkinhon.battlegroundsmod.client.fx.FugaRenderer;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Sukuna's fire arrow inside his own expansion, as in the approved preview (forja/sukuna-remake/site/golpes/flecha_divina.js):
// a flame is born between his palms, the streets turn to fire running to it, it swells and opens into a head as big as a
// building; it hits, everything goes dark but one point, and the burst takes the whole expansion, twice. Seconds since he
// started, like AtoFlecha; everything after the shot is counted from the server's word. While it forms the pieces are placed
// in his own frame (feet at 0, front +z); the burst in the expansion's (its middle at 0, +z the way the arrow flew).
final class AtoFlechaDivina extends UltAto {
    private static final float ABR = 3.2f, RUA = 4.6f, JUN = 7.4f, TG = 9.9f, SAI = 13.8f, VOO = 1.6f, SEGURA = 4, YF = (float) Fuga.HIGH, G0 = 8.6f;
    private static final float DOM = (float) Fuga.DOM, SEG = (float) Fuga.SEG, BRA = (float) Fuga.BRA, ALT = .92f;
    // how long the wall of fire takes to die after the picture is handed back; it stays whole for TROCA, while the
    // expansion's own sky and cuts leave behind it
    private static final float MORRE = 2.8f, TROCA = .55f;
    private static final float MIRA = SAI - 1.25f, RAIO = 200, TRECHO = 12, MAX = 134;
    private static final float[] ALTO = {.8f, 2.2f, 3, 3.6f, 6, 4.6f};
    // Where each bubble breaks the shell: round, up, when, size, how far out.
    private static final float[][] BOLHAS = {{3.7f, .55f, .05f, .40f, .62f}, {4.5f, .30f, .62f, .36f, .74f}, {2.9f, .22f, .80f, .30f, .80f}, {3.95f, .95f, 1.05f, .42f, .66f},
            {.9f, .60f, 1.1f, .40f, .70f}, {5.2f, .55f, 1.35f, .30f, .84f}, {3.3f, .42f, 1.62f, .33f, .78f}, {4.15f, .18f, 1.95f, .29f, .86f}, {2.2f, .75f, 2.05f, .38f, .72f},
            {4.75f, .88f, 2.25f, .31f, .82f}, {3.6f, 1.15f, 2.42f, .34f, .74f}};
    private static final int PEDACOS = 150;

    private record No(float s, Vector3f p, Vector3f d) {
    }

    private static final class Pedaco {
        final Fogo.Fios rasto = new Fogo.Fios(13, 0, false), vala = new Fogo.Fios(14, .05f, false);

        void livra() {
            rasto.livra();
            vala.livra();
        }
    }

    // in the closed expansion's own space: no blocks, its floor is only painted
    private final boolean fechada;
    private final Fogo.Flecha flecha = new Fogo.Flecha(7.7f);
    private final Fogo.Fios junta = new Fogo.Fios(11, 0, true), sai = new Fogo.Fios(12, 0, false), restos = new Fogo.Fios(16, .06f, false);
    private boolean acesos;
    private final Fogo.Brasas brasas = new Fogo.Brasas(3, 1.2f), cinza = new Fogo.Brasas(4, -.8f);
    private final List<Pedaco> trechos = new ArrayList<>();
    private final List<No> caminho = new ArrayList<>();
    private final UltGl.Sorte dado = new UltGl.Sorte(909);
    private final AttackClock relogio = new AttackClock();
    private boolean montada;
    private Mesh entulho;
    private Matrix4f lugar = new Matrix4f(), primeiro, palco = new Matrix4f();
    private Vector3f mira = new Vector3f(0, 0, 1), onde = new Vector3f(), meio = new Vector3f(), alvo = new Vector3f(), empurra = new Vector3f(), lado = new Vector3f(1, 0, 0);
    private float tiro = -1, bateu = -1, voo, andou, feito, ax, az = 1;
    private double tiroTicks;
    private int onda, marco;
    private float pulso, gR, gF;

    AtoFlechaDivina(int dono, Vec3 pes, boolean fechada, double agora) {
        super("flecha_divina", dono, pes, agora);
        this.fechada = fechada;
        acerta(agora, 0);
        bloom = .24f;
        parte = 3;
        rumoDe(entidade());
        pe = rel(pes);
        ax = rx;
        az = rz;
        v.set("uOndaC", 1.1f, .42f, .08f).set("uCorL", 1, .46f, .14f).set("uDes", .2f);
    }

    // ---------- the server ----------

    void dispara(Vec3 pos, Vec3 dir, double agora) {
        if (tiro >= 0 || cortado()) {
            return;
        }
        tempo(agora);
        tiro = t;
        tiroTicks = agora * 20;
        Vector3f d = dir.normalize().toVector3f();
        caminho.add(new No(0, rel(pos), d));
        rumo(d.x, d.z);
        lado = new Vector3f(rz, 0, -rx);
        onde = rel(pos);
        Tinta.treme(pos, .3f, 5);
    }

    void vira(Vec3 pos, Vec3 dir, float s) {
        if (tiro < 0 || bateu >= 0) {
            return;
        }
        caminho.removeIf(n -> n.s >= s && n.s > 0);
        caminho.add(new No(s, rel(pos), dir.normalize().toVector3f()));
    }

    // centro: the middle of the expansion's floor.
    void explode(Vec3 pos, Vec3 centro, double agora) {
        if (bateu >= 0 || cortado()) {
            return;
        }
        if (tiro < 0) {
            Vec3 d = pos.subtract(centro);
            dispara(pos, d.lengthSqr() < .01 ? new Vec3(rx, 0, rz) : d, agora);
        }
        tempo(agora);
        bateu = t;
        meio = rel(centro);
        palco = new Matrix4f(rz, 0, -rx, 0, 0, 1, 0, 0, rx, 0, rz, 0, meio.x, meio.y, meio.z, 1);
        onde = rel(pos);
        alvo = new Matrix4f(palco).invert().transformPosition(new Vector3f(onde));
        monta();
    }

    // ---------- how it grows ----------

    private static float enche(float q) {
        return (float) Fuga.swell(q);
    }

    private static float tranca(float q, float t0, float d) {
        return (float) Fuga.jolt(q, t0, d);
    }

    private static float raio(float q) {
        return RAIO * 1.035f * enche(q);
    }

    // from where it hit to the middle, as it swells (the expansion's frame)
    private Vector3f centroDela(float q) {
        float k = 1 - Math.min(1, enche(q));
        return new Vector3f(alvo.x * k, -2, alvo.z * k);
    }

    private static float respira(float q) {
        return 1 - .07f * su((q - 2.75f) / .55f) * (1 - su((q - SEG) / .12f)) + .13f * tranca(q, SEG, 1.1f);
    }

    // Pieces of buildings, born in front of the fire and thrown out.
    private void monta() {
        float[] a = new float[PEDACOS * 4], b = new float[PEDACOS * 4], c = new float[PEDACOS * 4], d = new float[PEDACOS * 3];
        for (int i = 0; i < PEDACOS; i++) {
            float q = i < 26 ? SEG + .1f * dado.f() : .3f + 2.6f * i / PEDACOS + .2f * dado.f(), an = dado.f() * 6.283f, r = raio(q), f = 24 + 46 * dado.f();
            Vector3f o = centroDela(q);
            float cs = (float) Math.cos(an), sn = (float) Math.sin(an);
            put(a, i * 4, o.x + cs * r, 6 + 46 * dado.f() * dado.f(), o.z + sn * r, dado.f() * 6.283f);
            put(b, i * 4, cs * f + (dado.f() - .5f) * 14, 30 + 52 * dado.f(), sn * f + (dado.f() - .5f) * 14, q);
            put(c, i * 4, (dado.f() - .5f) * 3.4f, (dado.f() - .5f) * 3.4f, (dado.f() - .5f) * 3.4f, 1.7f + 1.5f * dado.f());
            float e = 1.2f + 5 * dado.f() * dado.f();
            put(d, i * 3, e * (.6f + dado.f()), e * (.5f + 1.5f * dado.f()), e * (.6f + dado.f()));
        }
        entulho = caixa().each(3, 4, a).each(5, 4, b).each(4, 4, c).each(7, 3, d);
        if (!fechada) {
            // the ash that comes down over what is left, round him
            for (int i = 0; i < 320; i++) {
                float an = dado.f() * 6.283f, r = 2 + 60 * (float) Math.pow(dado.f(), .7);
                cinza.poe(new Vector3f(pe.x + (float) Math.cos(an) * r, pe.y + 6 + 34 * dado.f(), pe.z + (float) Math.sin(an) * r),
                        new Vector3f((dado.f() - .5f) * 2, -3 - 3 * dado.f(), (dado.f() - .5f) * 2), BRA - .8f + 3 * dado.f(), 2.4f + 2.5f * dado.f(),
                        .05f + .12f * dado.f() * dado.f(), 1.6f);
            }
        }
    }

    private static void put(float[] a, int at, float... v) {
        System.arraycopy(v, 0, a, at, v.length);
    }

    // A box from -1 to 1 with a direction for each face.
    private static Mesh caixa() {
        float[] p = new float[72], n = new float[72];
        int[] ix = new int[36];
        for (int f = 0; f < 6; f++) {
            int e = f / 2, s = f % 2 * 2 - 1;
            for (int i = 0; i < 4; i++) {
                int at = (f * 4 + i) * 3;
                p[at + e] = s;
                p[at + (e + 1) % 3] = (i == 1 || i == 2 ? 1 : -1) * s;
                p[at + (e + 2) % 3] = i >= 2 ? 1 : -1;
                n[at + e] = s;
            }
            int[] q = {0, 1, 2, 0, 2, 3};
            for (int i = 0; i < 6; i++) {
                ix[f * 6 + i] = f * 4 + q[i];
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n);
    }

    // ---------- the pieces of the forming ----------

    private Vector3f solto() {
        double a = dado.d() * 6.283, y = dado.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return new Vector3f((float) (Math.cos(a) * q), (float) y, (float) (Math.sin(a) * q));
    }

    private static Vector3f palmas(float t) {
        float k = Math.min(t, SAI) * 20;
        return FugaRenderer.hand(k, 0, true).lerp(FugaRenderer.hand(k, 1, true), .5f);
    }

    // The ball that turns into the head: born between his palms, it goes up ahead of him.
    private static Vector3f bola(float t) {
        return palmas(t).lerp(new Vector3f(0, 5.2f, 10), su((t - JUN + .6f) / 1.9f));
    }

    private static Vector3f ponta0() {
        return new Vector3f(0, YF, (float) Fuga.AHEAD);
    }

    private void forma() {
        montada = true;
        for (int i = 0; i < 110; i++) {
            boolean e = dado.f() < .45f;
            float x = e ? (dado.f() - .5f) * 13 : (dado.f() < .5f || i > 34 ? -1 : 1) * (12 + 78 * dado.f());
            float z = (e ? 34 + 78 * dado.f() * (dado.f() < .8f ? 1 : -.7f) : 6 + (dado.f() - .5f) * 13) - 17.5f, r = (float) Math.hypot(x, z);
            junta.poe(new Vector3f(x, -.5f, z), solto().mul(1.4f), (dado.f() < .75f ? 1 : -1) * (1 + 2.4f * dado.f()), JUN - .3f + 3.3f * i / 110 + .25f * dado.f(),
                    1.15f + r * .009f + .5f * dado.f(), .4f + .35f * dado.f(), .16f + .62f * dado.f() * dado.f());
        }
        Vector3f c = palmas(ABR + 1);
        for (int i = 0; i < 34; i++) {
            float a = dado.f() * 6.283f, r = .5f + .9f * dado.f(), cs = (float) Math.cos(a), sn = (float) Math.sin(a);
            sai.poe(new Vector3f(c).add(cs * r, .2f + .8f * sn * r, .4f * (dado.f() - .3f)), new Vector3f(c).add(cs * .08f, sn * .08f, 0),
                    (dado.f() < .8f ? 1 : -1) * (2 + 3 * dado.f()), ABR + .1f + 1.5f * i / 34, .6f + .5f * dado.f(), .35f + .35f * dado.f(), .02f + .04f * dado.f() * dado.f());
        }
        Vector3f f = ponta0();
        for (int i = 0; i < 30; i++) {
            float a = dado.f() * 6.283f, w = 4 + 6 * dado.f(), cs = (float) Math.cos(a), sn = (float) Math.sin(a);
            sai.poe(new Vector3f(f).add(cs * w * .7f, Math.max(-1.5f, sn * w), -4 + 9 * dado.f()), new Vector3f(f).add(0, sn, 1 + 8 * dado.f()),
                    (dado.f() < .5f ? -1 : 1) * (1.5f + 2 * dado.f()), TG - .2f + 1.6f * i / 30, .8f + .5f * dado.f(), .45f + .3f * dado.f(), .2f + .35f * dado.f());
        }
        // it lets tongues go backwards for as long as he may hold it
        float ate = SAI + SEGURA + .3f - TG - 1.2f;
        int n = Math.round(ate * 36 / (SAI - TG - 1.7f));
        for (int i = 0; i < n; i++) {
            float a = dado.f() * 6.283f, k = 3 + 5 * dado.f();
            Vector3f u = new Vector3f((float) Math.cos(a) * .55f, (float) Math.sin(a), 0), p = new Vector3f(f).add(new Vector3f(u).mul(2 + 5 * dado.f())).add(0, 0, -1 + 5 * dado.f());
            sai.poe(p, new Vector3f(p).add(u.mul(k)).add(0, 2 * dado.f(), -4 - 8 * dado.f()), (dado.f() - .5f) * 3, TG + 1.2f + ate * (i + dado.f()) / n, .7f + .6f * dado.f(),
                    .5f + .3f * dado.f(), .2f + .45f * dado.f());
        }
        for (int i = 0; i < 300; i++) {
            float a = dado.f() * 6.283f, r = 8 + 58 * dado.f() * dado.f();
            brasas.poe(new Vector3f((float) Math.cos(a) * r, 18 * dado.f() * dado.f(), 8 + (float) Math.sin(a) * r),
                    new Vector3f((dado.f() - .5f) * 1.5f, .5f + 2.5f * dado.f(), (dado.f() - .5f) * 1.5f), ABR + .2f + (SAI + SEGURA - ABR) * dado.f(), 1 + 1.6f * dado.f(),
                    .03f + .09f * dado.f() * dado.f(), 1);
        }
    }

    // ---------- the flight ----------

    private Vector3f ponta(float s) {
        No n = no(s);
        return new Vector3f(n.d).mul(s - n.s).add(n.p);
    }

    private No no(float s) {
        No n = caminho.get(0);
        for (No o : caminho) {
            if (o.s <= s) {
                n = o;
            }
        }
        return n;
    }

    // How many seconds after the shot it is s blocks away.
    private static float quando(float s) {
        return VOO * (float) Math.pow(Math.max(0, s) / 76.5, 1 / 1.35);
    }

    private void trecho(float de) {
        Pedaco t = new Pedaco();
        for (int i = 0; i < 14; i++) {
            float s = de + TRECHO * (i + dado.f()) / 14, a = dado.f() * 6.283f;
            Vector3f d = no(s).d, up = new Vector3f(d).cross(lado).normalize(), o = new Vector3f(lado).mul((float) Math.cos(a) * .7f).add(up.mul((float) Math.sin(a)));
            Vector3f p = ponta(s).add(new Vector3f(o).mul(2 + 6 * dado.f())).add(new Vector3f(d).mul(-3));
            t.rasto.poe(p, new Vector3f(p).add(o.mul(2 + 4 * dado.f())).add(0, 1 + 3 * dado.f(), 0).add(new Vector3f(d).mul(4 + 12 * dado.f())), (dado.f() - .5f) * 3, quando(s) + .02f,
                    .35f + .5f * dado.f(), .6f + .3f * dado.f(), .3f + .75f * dado.f() * dado.f());
        }
        for (int i = 0; i < 12 && !fechada; i++) {
            // the trench it digs goes on burning behind it
            float s = de + TRECHO * (i + dado.f()) / 12, e = dado.f() < .5f ? -1 : 1, x = e * (1.5f + 1.7f * dado.f());
            Vector3f c = ponta(s), d = no(s).d;
            float chao = UltCena.chao(ancora, c.x, c.z, -1000);
            if (chao < -900 || c.y - chao > 9 || c.y < chao - 1) {
                continue;
            }
            Vector3f p = new Vector3f(c.x + lado.x * x, chao - 1.5f, c.z + lado.z * x);
            t.vala.poe(p, new Vector3f(p).add(lado.x * e, 3 + 4 * dado.f() * dado.f(), lado.z * e).add(new Vector3f(d).mul(1.5f * dado.f())), (dado.f() - .5f) * 2.4f,
                    quando(s) + .05f + .7f * dado.f() * dado.f(), .5f + .6f * dado.f(), .75f + .2f * dado.f(), .25f + .35f * dado.f());
        }
        trechos.add(t);
    }

    // ---------- the frame ----------

    // seconds after it hit, -1 before; and after the burst began
    private float q() {
        return bateu < 0 ? -1 : t - bateu;
    }

    private float qd() {
        return bateu < 0 ? -9 : t - bateu - DOM;
    }

    @Override
    float fim() {
        return bateu >= 0 ? bateu + DOM + BRA + (fechada ? .1f : 6) : tiro >= 0 ? t + 5 : Math.max(t + 5, SAI + SEGURA + 6);
    }

    @Override
    float peso() {
        return su(t / .5f) * (cortado() ? 1 - su((th - 1.1f) / .5f) : fechada ? 1 : 1 - su((t - fim() + .6f) / .6f));
    }

    @Override
    boolean manda() {
        return qd() < BRA + 1;
    }

    @Override
    boolean noVazio() {
        return fechada;
    }

    // The expansion's own cuts, dust and light are out, how much (0 to 1).
    float cala() {
        return cortado() ? 1 - su((th - .5f) / 1.1f) : su((t - .3f) / 1.2f);
    }

    // The Santuário in this scene's light; 0 = the fire has it.
    float santuario() {
        return qd() > 1.25f ? 0 : 1 - .985f * breu();
    }

    // Its red-black, for what of the expansion is still drawn.
    void luzPra(Vals o, Vector3f bolaLocal) {
        o.set("uDark", v.get("uDark")).set("uAmb", v.all("uAmb")).set("uFogE", v.all("uFogE")).set("uFog", 240, 470).set("uLuz", v.get("uLuz")).set("uAlc", v.get("uAlc")).set("uBr", v.get("uBr"))
                .set("uCorL", v.all("uCorL")).set("uLuz2", 0).set("uBola", bolaLocal.x, bolaLocal.y, bolaLocal.z);
    }

    Vec3 bolaNoMundo() {
        float[] b = v.all("uBola");
        return ancora.add(b[0], b[1], b[2]);
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("sukuna.fuga");
    }

    @Override
    boolean cobre(String skill) {
        return skill.startsWith("sukuna.fuga");
    }

    // It is the whole expansion: from anywhere in it, right here.
    @Override
    Vec3 centro() {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 c = ancora.add(bateu >= 0 ? meio.x : pe.x, bateu >= 0 ? meio.y : pe.y, bateu >= 0 ? meio.z : pe.z);
        double dx = cam.x - c.x, dz = cam.z - c.z, r = Math.hypot(dx, dz), ate = bateu >= 0 ? 400 : 240;
        return Math.abs(cam.y - c.y) > 330 ? c : r <= ate ? cam : new Vec3(c.x + dx / r * ate, cam.y, c.z + dz / r * ate);
    }

    @Override
    void quadro(double agora) {
        Entity e = entidade();
        boolean voa = tiro >= 0;
        if (!voa && e != null && !cortado()) {
            float p = UltCena.parcial(), yaw = (float) Math.toRadians(e.getViewYRot(p));
            pe = pes();
            rumo(-Math.sin(yaw), Math.cos(yaw));
            aponta(e, p);
        }
        lugar = new Matrix4f(rz, 0, -rx, 0, 0, 1, 0, 0, rx, 0, rz, 0, pe.x, pe.y, pe.z, 1);
        if (!voa) {
            primeiro = primeiro == null ? lugar : primeiro;
        }
        if (!montada && FugaRenderer.hand(0, 0, true) != null) {
            forma();
        }
        if (voa && bateu < 0 && !cortado()) {
            voo = (float) (relogio.age(agora * 20 - tiroTicks, a -> ancora.add(new Vec3(ponta((float) Fuga.flownGrande(a))))) / 20);
            empurra = relogio.moved(UltCena.parcial()).toVector3f();
            if (relogio.dead()) {
                corta(agora);
            }
        }
        if (!cortado() && (!voa && t > SAI + SEGURA + 3 || voa && bateu < 0 && !relogio.clashing() && voo > 5)) {
            corta(agora);
        }
        andou = voa ? (float) Fuga.flownGrande(voo * 20) : 0;
        if (voa && bateu < 0) {
            onde = ponta(andou).add(empurra);
        }
        while (voa && bateu < 0 && feito < andou + TRECHO && feito < MAX) {
            trecho(feito);
            feito += TRECHO;
        }
        ondas();
        luzes();
        marcos();
    }

    // Where the head has to point to go where he aims, in his own frame.
    private void aponta(Entity e, float p) {
        Vec3 o = e.getEyePosition(p), ate = o.add(e.getViewVector(p).scale(130));
        Vector3f tip = lugar.transformPosition(ponta0());
        if (t > MIRA - .2f && !fechada && e.level() != null) {
            HitResult r = e.level().clip(new ClipContext(o, ate, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
            ate = r.getType() == HitResult.Type.MISS ? ate : r.getLocation();
        }
        Vector3f d = rel(ate).sub(tip);
        Vec3 olha = e.getViewVector(p);
        if (d.lengthSquared() < 1 || d.dot(olha.toVector3f()) <= 0) {
            d = olha.toVector3f();
        }
        d.normalize();
        mira = new Vector3f(d.x * rz - d.z * rx, d.y, d.x * rx + d.z * rz);
    }

    private float breu() {
        float q = q();
        return q <= 0 || qd() > BRA ? 0 : su(q / .12f) * (1 - su((qd() + .02f) / .35f));
    }

    private void luzes() {
        float q = q(), qd = qd(), br = breu(), am = 1 - .985f * br, some = corta, c = super.cc;
        float nasce = nasce(), ar = t - TG, la = su((t - JUN + .4f) / 1.6f), pul = 1 + .07f * (float) (Math.sin(t * 31) * Math.sin(t * 17.3));
        v.set("uDark", .94f * su(t / 1.4f) * (1 - su((qd - BRA - 2.2f) / 2.6f)) * c).set("uAmb", .40f * am, .125f * am, .095f * am).set("uFogE", .20f * am, .032f * am, .02f * am)
                .set("uBreu", br).set("uChao", bateu >= 0 ? meio.y : pe.y).set("uChaoT", su(t / 1.2f) * (fechada ? c : 1));
        // the streets light from outside in, and die the same way as he pulls it all
        float su1 = su((t - JUN - .6f) / 3.2f);
        v.set("uRuas", mx(250, -30, (float) Math.pow(cl((t - RUA - .1f) / 2.9f, 0, 1), .8)), t > RUA && qd <= 0 ? (1 - .78f * su1) * (1 - br) * su((t - RUA) / .3f) * some : 0, pe.x, pe.z)
                .set("uRumoR", ax, az);
        v.set("uImp", pe.x, pe.y, pe.z).set("uOnda", gR).set("uOndaF", q < 0 ? gF * .16f * su((gR - .5f) / 4) : 0).set("uBrasa", 0).set("uFuro", 0, 0, 1, 0);
        volLiga = false;
        if (tiro < 0) {
            Vector3f b = montada ? bola(t).lerp(ponta0(), su(ar)) : new Vector3f(0, 1, .4f);
            poe("uBola", lugar.transformPosition(b));
            v.set("uBr", .25f + 1.6f * la + 2.15f * su(ar)).set("uLuz", (.35f * nasce + .35f * la + .30f * su(ar / 1.5f)) * pul * (1 + .3f * pulso) * some)
                    .set("uAlc", 5 + 17 * la + 14 * su(ar / 1.5f));
        } else if (q < 0) {
            poe("uBola", onde);
            v.set("uBr", 4).set("uLuz", 1.25f * pul * some).set("uAlc", 40);
        } else if (qd < 0) {
            v.set("uBola", onde.x, onde.y + 5, onde.z).set("uBr", 1).set("uLuz", .55f).set("uAlc", 5);
        } else {
            float r = raio(qd);
            Vector3f o = palco.transformPosition(centroDela(qd));
            v.set("uBola", o.x, meio.y + Math.max(8, r * .5f), o.z).set("uBr", r * .8f).set("uLuz", 1.7f * su(qd / .15f) * (qd > BRA ? exp(-(qd - BRA) * 1.6f) : 1) * pul).set("uAlc", 60 + r);
        }
        if (qd > BRA - .5f && !fechada) {
            v.set("uQ1", .30f, .045f, .02f).set("uQ2", .78f, .24f, .05f).set("uBrasa", .62f * exp(-Math.max(0, qd - BRA - .5f) * .75f)).set("uR", 190).set("uImp", meio.x, meio.y, meio.z);
        }
        if (qd > 0 && qd < BRA + (fechada ? .5f : MORRE)) {
            explosao(qd);
        }
        if (tiro >= 0 && q < 0 && voo < .35f) {
            Tinta.dobra(ancora.add(onde.x, onde.y, onde.z), 14, .5 * (1 - voo / .35), 2, eo(voo / .35f, 2) * .9);
        }
    }

    private float nasce() {
        return (float) Math.pow(su((t - ABR - .15f) / 1.6f), .75);
    }

    // The volume's numbers, in the expansion's frame.
    private void explosao(float qd) {
        volLiga = true;
        // everyone is back on the ground inside it: the wall of fire round them tears and cools until nothing is left
        v.set("uMorre", fechada ? 0 : cl((qd - BRA - TROCA) / (MORRE - TROCA), 0, 1));
        Vector3f c = centroDela(qd);
        float r = Math.max(.5f, raio(qd)) * respira(qd), ra = su((qd - BRA + .9f) / 1.3f), pr = su((qd - 2.7f) / .5f), s2 = qd - SEG, ab = s2 > 0 ? tranca(s2, 0, 1.25f) : 0;
        v.set("uCu", c.x, c.y, c.z, r).set("uCv", qd, ra, 1 - .8f * pr + (s2 > 0 ? .8f * ab : 0), su((qd - .7f) / .9f) * (1 - pr * (1 - ab)))
                .set("uCw", pr * (1 - .2f * ab), su((qd - 2.95f) / .4f), ab, s2 > -.35f ? su((s2 + .35f) / .35f) * (.35f + .65f * su(s2 / .1f)) * (1 - .5f * su((s2 - .6f) / .8f)) : 0);
        float[] bo = new float[BOLHAS.length * 4], bq = new float[BOLHAS.length];
        for (int i = 0; i < BOLHAS.length; i++) {
            float[] b = BOLHAS[i];
            float k = qd - b[2];
            if (k <= 0) {
                continue;
            }
            float e = tranca(k, 0, .75f), m = su((k - .7f) / 1.6f), d = b[4] * (.55f + .45f * e) * (1 - .14f * m), g = b[3] * (.35f + .65f * e) * (1 + .22f * m), a = b[0] + .10f * k;
            put(bo, i * 4, (float) (Math.cos(a) * Math.cos(b[1])) * d, (float) Math.sin(b[1]) * d, (float) (Math.sin(a) * Math.cos(b[1])) * d, g);
            bq[i] = exp(-k * 1.25f) * (1 - pr);
        }
        v.set("uBo", bo).set("uBq", bq);
        float p1 = tranca(qd, 0, .55f), p2 = s2 > 0 ? tranca(s2, 0, .7f) : 0;
        if (s2 > 0) {
            v.set("uPl", mx(260, 620, p2), mx(20, 46, p2), 1 - .35f * su((s2 - .7f) / .9f), .25f);
        } else {
            v.set("uPl", mx(20, 430, p1), 5 + 13 * su(qd / .9f), su(qd / .08f) * (1 - su((qd - 1.5f) / 1.1f)), su((qd - .35f) / 1.4f));
        }
        v.set("uSu", Math.max(4, raio(qd) * (1 + .20f * (float) Math.sin(3.1416 * cl(qd / 3, 0, 1))) + 8), 16 + 26 * (float) Math.sin(3.1416 * cl(qd / 3.1f, 0, 1)),
                su((qd - .2f) / .3f) * (1 - su((qd - 2.5f) / .6f)), 0);
        Vector3f o = palco.transformPosition(new Vector3f(c));
        v.set("uFuro", o.x, o.z, 30 + 330 * tranca(qd, .3f, 2.4f) + (s2 > 0 ? 260 * tranca(s2, .05f, 1.3f) : 0),
                su((qd - .3f) / .4f) * (1 - .45f * pr * (1 - ab)) * (1 - su((qd - BRA + .3f) / .6f)));
    }

    // The picture's frame turned into the expansion's.
    private Vals noPalco(Vals o) {
        Matrix4f volta = new Matrix4f(palco).invert();
        float[] c = v.all("uCam");
        Vector3f cam = volta.transformPosition(new Vector3f(c[0], c[1], c[2]));
        return o.mat("viewMatrix", new Matrix4f().set(v.all("viewMatrix")).mul(palco)).mat("uIV", volta.mul(new Matrix4f().set(v.all("uIV")), new Matrix4f())).set("uCam", cam.x, cam.y, cam.z);
    }

    @Override
    Vals doVolume(Vals own) {
        return noPalco(own).set("uChao", fechada ? 0 : -40);
    }

    @Override
    void depois(Vec3 cam) {
        // the floor goes on past the last chunk: nothing of it fades into the distance too soon
        float[] l = v.all("uLonge");
        if (bateu >= 0) {
            v.set("uLonge", 520, 900);
        } else if (fechada) {
            v.set("uLonge", 240, 470);
        } else {
            v.set("uLonge", Math.min(l[0], 240), Math.min(l[1], 470));
        }
    }

    // The flashes and the shakes of the burst, each once.
    private void marcos() {
        float qd = qd();
        if (bateu < 0) {
            return;
        }
        Vec3 olho = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        float[] horas = {0, ALT - .1f, SEG, BRA - .3f};
        while (marco < horas.length && qd >= horas[marco]) {
            switch (marco++) {
                case 0 -> {
                    ScreenFx.impactFrame(new int[] {0, 2}, 1, 0xFFFFFF, ancora.add(onde.x, onde.y, onde.z), 0);
                    Tinta.treme(olho, .28f, 3);
                }
                case 1 -> {
                    ScreenFx.flash(0xFFCC6B, .95f, 5);
                    Tinta.treme(olho, .4f, 1.6f);
                }
                case 2 -> {
                    ScreenFx.flash(0xFFE0A0, .35f, 4);
                    Tinta.treme(olho, .5f, 1.8f);
                }
                default -> {
                }
            }
        }
        // the white that hands the picture back
        float w = su((qd - BRA + .55f + (fechada ? .15f : 0)) / .5f) * (1 - su((qd - BRA - .1f) / .5f));
        if (w > .02f && qd < BRA) {
            // (the closed one goes back to the world under it, all at once: it takes longer to clear)
            ScreenFx.flash(0xFFF7E6, w, fechada ? 22 : 9);
        }
    }

    private void ondas() {
        pulso = gR = gF = 0;
        double[] w;
        for (int i = 0; (w = Fuga.wave(true, i)) != null; i++) {
            float a = t - (float) w[0];
            if (a <= 0 || tiro >= 0 && w[0] > tiro || cortado() && w[0] > tc) {
                break;
            }
            if (i >= onda) {
                onda = i + 1;
                Tinta.treme(ancora.add(pe.x, pe.y, pe.z), .05f * (float) w[1], 6);
            }
            float k = a / (float) Fuga.WAVE_LIFE_GRANDE;
            if (k >= 1) {
                continue;
            }
            if (1 - k > gF) {
                gF = 1 - k;
                gR = (float) Fuga.waveRadius(true, w[2], a);
            }
            pulso = Math.max(pulso, (float) w[1] * exp(-a * 4.5f) * su(a / .06f));
            if (i < 1) {
                Tinta.dobra(ancora.add(pe.x, pe.y + 1.2, pe.z), 1.9, .30 * w[1] * (1 - k), 2, eo(k, 2));
            }
        }
    }

    @Override
    void malhas() {
        solidas = true;
        float q = q(), qd = qd(), ate = tiro >= 0 ? tiro : cortado() ? tc : -1;
        if (montada && qd < 0) {
            Matrix4f fixo = primeiro == null ? lugar : primeiro;
            if (tiro < 0) {
                segura();
            }
            junta.desenha(this, t, fixo, bola(t).lerp(new Vector3f(0, YF + 1.5f, 12), su(t - TG)), ate);
            sai.desenha(this, t, lugar, null, ate);
            brasas.desenha(this, t, fixo, q < 0 ? ate : bateu - 3);
        }
        double[] w;
        for (int i = 0; q < .4f && (w = Fuga.wave(true, i)) != null && w[0] < t; i++) {
            if (tiro >= 0 && w[0] > tiro || cortado() && w[0] > tc) {
                break;
            }
            float a = t - (float) w[0];
            Fogo.onda(this, pe, (float) Fuga.waveRadius(true, w[2], a), a / (float) Fuga.WAVE_LIFE_GRANDE, (i < ALTO.length ? ALTO[i] : 3.6f) * corta, i * 5.1f + 3);
        }
        if (tiro < 0) {
            return;
        }
        flecha.zera();
        flecha.up.set(0, 1, 0);
        flecha.apaga = 1.4f * (1 - corta);
        if (q < 0) {
            Vector3f d = no(andou).d;
            flecha.rc = .34f + 1.0f * su((voo - .3f) / .8f);
            flecha.g = G0 * (1 + .10f * su(voo / .8f));
            flecha.ab = 1 - .06f * su(voo / .3f);
            flecha.sol = .3f;
            flecha.desenha(this, Fogo.MUNDO, new Vector3f(d).mul(-mx(8.5f, 24, su(voo / 1.05f))).add(onde), onde);
        } else if (qd < .06f) {
            // the one point of light left in the dark
            Vector3f f = new Vector3f(onde.x, onde.y + 5, onde.z);
            flecha.rb = mx(7, 1, eo(q / .22f, 2.5f)) * (1 + .12f * (float) Math.sin(t * 40));
            flecha.desenha(this, Fogo.MUNDO, new Vector3f(rx, 0, rz).mul(-.6f).add(f), f);
        }
        if (q < .05f) {
            for (Pedaco p : trechos) {
                float lim = cortado() ? tc - tiro : quando(andou);
                p.rasto.desenha(this, t - tiro, Fogo.MUNDO, null, lim);
                p.vala.desenha(this, t - tiro, Fogo.MUNDO, null, lim + 1);
            }
        }
        if (qd > .2f && qd < BRA && entulho != null) {
            Vector3f c = centroDela(qd);
            desenha("sukuna_entulho", entulho, PEDACOS, UltGl.SOLIDA, noPalco(new Vals()).set("uK", qd).set("uFoco", c.x, raio(qd) * respira(qd) * .3f, c.z));
        }
        if (qd > BRA - 1) {
            cinza.desenha(this, qd, Fogo.MUNDO, -1);
        }
        if (qd > BRA && !fechada) {
            if (!acesos) {
                acesos = true;
                // (round who watches, not the camera: that one may still be on its way down)
                Entity eu = Minecraft.getInstance().getCameraEntity();
                Vector3f o = eu == null ? new Vector3f(1e6f, 0, 0) : rel(eu.position());
                if (Math.hypot(o.x - meio.x, o.z - meio.z) < RAIO - 20) {
                    Fogo.restos(restos, dado, ancora, new Vector3f(o.x, meio.y, o.z), 80, 260, BRA, 3.8f, 5.5f);
                }
            }
            restos.desenha(this, qd, Fogo.MUNDO, null, -1);
        }
    }

    // A flame in his palms, a ball that swells and stretches, then the head comes out thin and opens its wings.
    private void segura() {
        float cr = su((t - JUN + .4f) / 2.4f), es = su((t - TG + .6f) / 1.3f), cb = nasce() * (1 - su((t - TG - .3f) / .9f)), cheio = su((t - TG + .1f) / 1.2f), ga = su((t - TG) / 1.4f);
        float ae = cl((t - TG - .55f) / 1.75f, 0, 1), resp = .018f * (float) Math.sin(t * 2.3) + .010f * (float) Math.sin(t * 5.9), u = su((t - TG + .7f) / 1.6f), m = mx(.2f, 1.6f, cr);
        flecha.zera();
        flecha.rb = cb * mx(.24f, 3.1f, cr) * mx(1, .55f, es) * (1 + .04f * (float) Math.sin(t * 9));
        flecha.es = 1 + 1.7f * es;
        flecha.rc = .34f * cheio;
        flecha.g = G0 * ga * (.93f + .07f * su(t - SAI + 1.2f));
        flecha.ab = .13f + .87f * (su(ae) + .10f * (float) Math.sin(ae * 3.1416) * ae) + resp * su(ae * 2);
        flecha.sol = 1.1f * (float) Math.sin(3.1416 * cl((t - TG - .25f) / 2.3f, 0, 1)) + .1f * ae;
        flecha.apaga = 1.4f * (1 - corta);
        Vector3f d = new Vector3f(0, 0, 1).lerp(mira, su(t - MIRA)).normalize(), b = bola(t);
        Vector3f frente = new Vector3f(b).add(0, 0, m).lerp(ponta0(), u), tras = new Vector3f(b).add(0, 0, -m).lerp(ponta0().add(new Vector3f(d).mul(-8.5f)), u);
        flecha.up.set(0, 1, 0);
        flecha.desenha(this, lugar, tras, frente);
    }

    @Override
    void livra() {
        junta.livra();
        sai.livra();
        restos.livra();
        brasas.livra();
        cinza.livra();
        trechos.forEach(Pedaco::livra);
        trechos.clear();
        if (entulho != null) {
            entulho.free();
            entulho = null;
        }
    }

    // FugaCinema has the camera until MIRA and again from up high while it bursts; between them, this one over his shoulder.
    @Override
    void camera(Lente c, float n) {
        float w = n * su((t - MIRA) / 1.25f) * (qd() > BRA ? 1 - su((qd() - BRA) / 2.5f) : 1);
        // (in the closed one the shrine's bones start right behind him)
        c.d = 4 + w * (fechada ? .5f : 2.6f);
        c.lado = .95f + w * .5f;
        c.alto = .15f + w * .9f;
        c.fov = 70 + 6 * w * (tiro < 0 ? 0 : su((t - tiro) / .25f));
    }
}
