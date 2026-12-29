// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.IN;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.INOUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.elas;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua.ELEV;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua.LUA0;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua.LUA1;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua.MERGE;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua.PISA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua.PULA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua.SPISA;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.SAI;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

import org.joml.Quaterniond;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.Chave;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.Parte;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.world.phys.Vec3;

// The Joy Boy boss's second fight begins (golpes/lua.js): beaten, he lies there; smoke, his hair melting into white; a slow
// drum, the night closes in and the full moon comes out over a sea of clouds. He goes by in front of it laughing, always a
// shape against the light, comes back with a jump, swells three times until he hides it, lifts a leg and dives: from there
// on it is the Giant's own stomp (G5Gigante), with another way down.
//
// Two clocks: t is the page's (lua.js); the Giant's own runs from inside it (gt) once he is about to dive.
final class G5Lua extends G5Gigante {
    private static final double DEITA = 1.75, FUMO = 4.3, RISO = 12.55, CORRE = 12.9, SOME = 17.85, CENTRO = 18.8, VIRA = 1.15, DIST = 150, RL = Math.toRadians(11.5), RAIO = DIST * Math.tan(RL),
            DEPOIS = PISA - SPISA, FIM = PISA + 8.2;
    private static final double[] TUM = {7.4, 9.4, 11.4}, INCHA = {19.15, 19.7, 20.25}, ERGUE = {0, .50}, JOGA = {.72, VIRA};
    private static final V3 OLHO = v(0, Lua.OLHO, Lua.LONGE), LUA = v(0, Math.sin(ELEV), -Math.cos(ELEV)), CIMA = v(0, Math.cos(ELEV), Math.sin(ELEV));
    private static final double K0 = 12.75;
    private static final float[] SOM = {.004f, .005f, .014f};

    // whose view goes up to the moon, and from where; until the server says, about where it will be
    private int paraQuem = -1;
    private Vec3 olho;
    private final Vec3 caiu, rumo;
    private Lua.Mergulho desce;
    // he is not coming down after all: since when
    private double ficou = -1;
    // where he fell, in the scene
    private V3 la = v(0, 0, 0);
    // the shape of him against the moon, and how dark
    private double somb;
    private final V3 meio = new V3();
    private double raio;

    private final Tinta tin = new Tinta(P, 2, SOM), fumB = new Tinta(P, 3, new float[] {.50f, .80f, .80f}), fumA = new Tinta(P, 4, new float[] {.96f, 1, 1}),
            nvB = new Tinta(P, 2.1, new float[] {.22f, .62f, .95f}), nvA = new Tinta(P, 2.2, new float[] {.02f, .19f, .56f});
    private final Onda onS = P.new Onda(.27, new float[] {1.2f, 1.2f, 1.2f}, new float[] {.9f, .8f, .6f});
    private final Onda[] onD = new Onda[3];
    private final Clarao golpe = P.new Clarao(77);
    private final G5Pecas.Peca[] cris = new G5Pecas.Peca[3];
    private final G5Pecas.Peca luar;

    // the banks of cloud: how far, seed, height, detail, speed, its three tones, its place in the drawing
    private static final double[][] CRISTAS = {{149, .13, -.62, 1.5, .010, 1}, {104, .47, -.76, 1.05, .018, 1.1}, {58, .81, -.92, .72, .040, 4.5}};
    private static final float[][][] TONS = {{{.02f, .30f, .80f}, {.05f, .44f, 1.02f}, {.62f, 1.0f, 1.2f}}, {{.01f, .17f, .55f}, {.02f, .27f, .76f}, {.34f, .82f, 1.15f}},
            {{.003f, .035f, .15f}, {.006f, .07f, .27f}, {.06f, .36f, .80f}}};

    G5Lua(int dono, int alvo, Vec3 pes, Vec3 dir, double now) {
        super(dono, alvo, pes, dir, com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida.ALTO, Lua.INI, now);
        caiu = pes;
        rumo = new Vec3(dir.x, 0, dir.z).normalize();
        olho = pes.add(rumo.scale(Lua.LONGE)).add(0, Lua.OLHO, 0);
        for (int i = 0; i < 3; i++) {
            onD[i] = P.new Onda(.31 + i * .17, new float[] {.55f, .9f, 1.2f}, new float[] {.1f, .35f, .8f});
            double[] c = CRISTAS[i];
            G5Pecas.Peca m = P.new Peca("g5_crista", chapa(4.5, 2.2), UltGl.ALFA, c[5], false);
            m.u.set("uCr", (float) c[1], (float) c[2], (float) c[3], (float) c[4]).set("uC1", TONS[i][0]).set("uC2", TONS[i][1]).set("uC3", TONS[i][2]);
            deFrente(m, c[0]);
            cris[i] = m;
        }
        luar = P.new Peca("g5_luar", chapa(4.5, 4.5), UltGl.SOMA, 5, false);
        deFrente(luar, 300);
    }

    private static Mesh chapa(double x, double y) {
        float a = (float) x, b = (float) y;
        return G5Pecas.forma("chapa" + a + "_" + b, () -> new Mesh(new int[] {0, 1, 2, 0, 2, 3}).data(0, 3, -a, -b, 0, a, -b, 0, a, b, 0, -a, b, 0));
    }

    // square to whoever looks at the moon, that far
    private static void deFrente(G5Pecas.Peca m, double d) {
        m.pos.copy(noCeu(0, 0, d));
        // (JOML's own Quaterniond.rotationX gives a wrong one)
        m.q.identity().rotateX(ELEV);
        double s = d * Math.tan(RL);
        m.scale.set(s, s, s);
    }

    // a place in the sky: in moons, from the middle of it
    private static V3 noCeu(double x, double y, double d) {
        return OLHO.clone().mais(LUA, d).mais(CIMA, y * RAIO).add(x * RAIO, 0, 0);
    }

    // ---------- the clocks ----------

    private static double gt(double t) {
        return t < MERGE - VIRA ? 0 : t < MERGE ? SAI : t < PISA ? SAI + (t - MERGE) * Lua.LENTO : t - DEPOIS;
    }

    // Runs something of the Giant's in its own time.
    private void noDele(Runnable faz) {
        double t0 = t, a0 = antes;
        t = gt(t0);
        antes = gt(a0);
        try {
            faz.run();
        } finally {
            t = t0;
            antes = a0;
        }
    }

    static double tq(double t) {
        return t * 20;
    }

    private static double fase(double t, double[] e) {
        return cl((t - MERGE + VIRA - e[0]) / (e[1] - e[0]));
    }

    @Override
    double fim() {
        return ficou >= 0 ? ficou + .9 : FIM;
    }

    @Override
    double fimCeu() {
        return ficou >= 0 ? ficou + .9 : PISA + 3.4;
    }

    @Override
    double livre() {
        return Lua.INI + Lua.ANDA / 20.0;
    }

    @Override
    V3 leva(double tk) {
        return null;
    }

    @Override
    boolean ativo() {
        return corta < 0 && t > PISA + 1 && t < livre() + .3;
    }

    @Override
    void camera(Lente c, double t) {
    }

    @Override
    void vista(net.minecraft.client.player.LocalPlayer p, double t, float partial) {
    }

    // ---------- what the server tells ----------

    @Override
    void marca(int qual, float n, double quando, V3 p, V3 dir) {
        if (qual == LuffyG5.LUA) {
            olho = fora(p);
            paraQuem = (int) n;
            LuaCinema.comeca(this);
        } else if (qual == LuffyG5.FICOU) {
            ficou = t;
            saiu = t;
        } else {
            super.marca(qual, n, quando, p, dir);
            if (qual == LuffyG5.LUGAR) {
                desce = new Lua.Mergulho(olho, rumo, sub.alvo, sub.solo);
            } else if (qual == LuffyG5.BATE) {
                LuaCinema.pisou(this, (int) n);
            }
        }
    }

    int paraQuem() {
        return paraQuem;
    }

    Vec3 olho() {
        return olho;
    }

    Vec3 pisada() {
        return sub.alvo;
    }

    Vec3 rumoDaPisada() {
        return sub.rumo;
    }

    double ficou() {
        return ficou;
    }

    Vec3 rumoLua() {
        return Lua.lua(rumo);
    }

    @Override
    Vec3 centro() {
        return t < MERGE || desce == null ? olho : sub.alvo.add(0, 20, 0);
    }

    // The view that was up there hides who it belongs to.
    private boolean some(int id) {
        return id == paraQuem && LuaCinema.dentro();
    }

    @Override
    int quanto(int id) {
        return some(id) ? SUMIU : t < PISA ? 0 : super.quanto(id);
    }

    @Override
    G5Boneco corpo(int id) {
        return some(id) ? inim : super.corpo(id);
    }

    @Override
    boolean persegue(int id) {
        return t > MERGE && (id == paraQuem || super.persegue(id));
    }

    // ---------- the way down ----------

    @Override
    boolean daLua() {
        return true;
    }

    @Override
    V3[] desce() {
        return desce == null ? super.desce() : new V3[] {dentro(desce.de), dentro(desce.meio)};
    }

    @Override
    double tam(double t) {
        return t >= SAI && t < SPISA ? mx(33, 13, Math.pow(cl((t - SAI) / (SPISA - SAI)), 1.4)) : super.tam(t);
    }

    // ---------- the night ----------

    // The night belongs to the scene while it goes on; then to whoever is fighting.
    boolean manda() {
        return corta < 0 && ficou < 0 && t < FIM - .1 && G5Cena.vive(this);
    }

    static double noite(double t) {
        return su((t - TUM[0] - .1) / 3.2);
    }

    private static double luaK(double t) {
        return su((t - LUA0) / (LUA1 - LUA0));
    }

    static double foco(double t) {
        return su((t - 9.1) / 2.1) * (1 - su((t - MERGE - .02) / .42));
    }

    private static double clarao(double t) {
        return su((t - MERGE + .45) / .4) * (1 - .55 * su((t - MERGE - .5) / .8)) * (1 - su((t - PISA - .8) / 2.5));
    }

    double quantaNoite() {
        return t < TUM[0] ? 0 : Math.min(1, .3 * noite(t) + .7 * luaK(t));
    }

    void noite(AtoLuaG5 a, Vec3 lua) {
        double no = noite(t), lu = luaK(t), d = su((t - PISA - .6) / 3);
        a.v.set("uLu", (float) lu, (float) no, AtoLuaG5.TAMANHO, (float) su((t - LUA0 + 1) / 1.4)).set("uClr", (float) clarao(t)).set("uCri", (float) d);
        a.v.set("uDark", (float) (mx(.80, .60, d) * no * (t > PISA ? 1 - .25 * Math.exp(-(t - PISA) * 1.6) * (1 - d) : 1))).set("uLuz", (float) (.75 * lu)).set("uSombF", 0).set("uOndaF", 0).set("uCinza", 0).set("uVento", 0).set("uLuz2", 0);
        a.v.set("uBola", (float) lua.x * 70, 1.6f + (float) lua.y * 70, (float) lua.z * 70);
        Vector3f c = a.rel(fora(meio));
        a.v.set("uVulto", c.x, c.y, c.z, somb > .004 ? (float) raio : 0).set("uVultoT", (float) somb);
    }

    @Override
    void ceu(AtoGigante a) {
        a.volLiga = a.vol2Liga = false;
        a.v.set("uVulto", 0, 0, 0, 0).set("uCorL", .30f, .68f, 1.1f);
        luzF = 0;
        if (t < MERGE || desce == null) {
            a.centra(olho);
            return;
        }
        a.centra(sub.alvo);
        double p = t - PISA, sm = su((t - MERGE + .1) / (PISA - MERGE));
        Vector3f i = a.rel(sub.alvo);
        a.v.set("uSomb", i.x, i.y + 90, i.z, (float) mx(4, 10, sm)).set("uSombF", p < .02 ? (float) (.9 * sm) : 0);
        a.v.set("uVento", (float) (p > 0 ? 3.6 * Math.exp(-p * 1.7) : 0));
        if (p <= 0) {
            return;
        }
        a.vol2 = "vol_gigante2";
        a.vol2Liga = p < 2.1;
        if (a.vol2Liga) {
            a.passos2 = 80;
            a.v2.set("uTb", (float) p).set("uVS", i.x, i.y + 12, i.z, 92).set("uPiso", i.y + (float) solo - 1).set("uImp0", i.x, i.y, i.z);
        }
        a.poe("uBola", v(0, 5, 12));
        a.v.set("uAlc", 58).set("uLuz", (float) (.9 * Math.exp(-p * 3.2)));
        luz.copy(v(0, 5, 12));
        luzF = a.v.get("uLuz");
        luzAlc = 58;
    }

    @Override
    Ola ola(double t) {
        if (t < PISA) {
            return null;
        }
        Ola o = super.ola(t - DEPOIS);
        return o == null || o.t() < SPISA - .01 ? null
                : new Ola(o.t() + DEPOIS, o.c(), o.alto(), o.largo(), o.raio(), o.vel(), o.morre(), o.balanca(), o.luz(), o.dura(), o.forca(), o.de(), o.ate());
    }

    // The things of the sky are too far for the world's fog, and he is only a shape until he is out of the moon.
    @Override
    void ajusta(UltGl.Vals u) {
        if (t < PISA) {
            u.set("uFog", 1.0e5f, 2.0e5f);
        }
    }

    // ---------- the frame ----------

    @Override
    void arruma(double t) {
        if (t < MERGE || desce == null) {
            ancora = paraQuem < 0 ? caiu : olho.add(0, -Lua.OLHO, 0).add(rumo.scale(-Lua.LONGE));
            yaw = Math.atan2(rumo.x, rumo.z);
        } else {
            ancora = sub.base();
            yaw = Math.atan2(sub.rumo.x, sub.rumo.z);
        }
        if (t > TUM[0] && ficou < 0) {
            UltCena.luaG5(this);
        }
    }

    @Override
    void quadro(double t) {
        la = dentro(caiu);
        tin.zera();
        fumA.zera();
        fumB.zera();
        nvA.zera();
        nvB.zera();
        somb = 0;
        float som = 0;
        if (ficou >= 0) {
            fi.zera();
            sumido = false;
        } else if (t < MERGE || desce == null) {
            // (waiting for the word on where: he stays as he was)
            double q = Math.min(t, MERGE - .001);
            if (q < CORRE) {
                caido(q);
            } else {
                noLuar(q);
                som = 1;
            }
        } else {
            double w = t - MERGE;
            noDele(() -> super.quadro(this.t));
            sombra = t < PISA && w < .45;
            som = t < PISA ? (float) (1 - su((w - .15) / .6)) : 0;
            somb = som;
            meio.copy(luffy.doCorpo(v(0, 14, 0)));
            raio = k * 2.6;
        }
        perna.u.set("uSom", som);
        pe.u.set("uSom", som);
        for (G5Pecas.Peca p : P.pecas) {
            if (p.pai == pe) {
                p.u.set("uSom", som);
            }
        }
        nuvens(t);
        pancada(t);
        if (t < MERGE || desce == null || ficou >= 0) {
            fi.manda();
        }
        tin.manda();
        fumB.manda();
        fumA.manda();
        nvB.manda();
        nvA.manda();
    }

    // ---------- beaten ----------

    private static final List<Chave> CAI = G5Boneco.fill(G5Boneco.parado(0).fr(-2.8, 0, -1.4).fl(2.8, 0, 1.6), K(tq(Lua.INI) - .4).hip(0, 10.6, 0).fr(-3, 0, -2).fl(3, 0, 2).lean(10).R(-.4, -.4, .8).L(.4, -.5, .8).hp(4),
            K(tq(Lua.INI) + 1.6).hip(0, 11, -1).fr(-2.4, 2, 6).fl(2.4, 3, 6).lean(-34).R(-.8, .2, .8).L(.8, .3, .8).hp(44).ease(OUT),
            K(tq(Lua.INI) + 9).hip(0, 7, -2).fr(-3, 7, 8).fl(3, 5, 9).lean(-66).R(-.9, .5, .4).L(.9, .6, .3).hp(20).ease(INOUT),
            new Tomba(tq(DEITA)).hip(0, 2.3, 0).lean(-86).ra(84, 6).la(-84, 6).hp(-10).fr(-3, 2, 11.6).fl(3, 2, 11.6).ease(IN), new Tomba(9999));

    private void caido(double t) {
        double q = cl((t - Lua.INI) / (DEITA - Lua.INI)), z = mx(1.4, 0, eo(q, 1.6)), y = 1.1 * 4 * q * (1 - q);
        fi.zera();
        luffy.pose(CAI, tq(t));
        luffy.poe(la.x, la.y + y, la.z + z, 0);
        sumido = t >= LUA1;
        if (t > FUMO && t < LUA1) {
            fumega(t);
            derrete(t);
        }
        // only for whoever stays down there: he leaves in one last puff
        double w = t - LUA1;
        if (w > -.25 && w < .7 && !LuaCinema.subiu()) {
            for (int i = 0; i < 9; i++) {
                Sorte r = new Sorte(i * 37 + 5);
                double a = r.d() * 6.283, l = (.4 + 1.5 * r.d()) * eo((w + .25) / .6), s = (.35 + .4 * r.d()) * su((w + .25) / .15) * (1 - su((w - .1) / .55));
                V3 p = la.clone().add(Math.cos(a) * l, .25 + (.5 + 1.4 * r.d()) * eo((w + .25) / .8), -.5 + Math.sin(a) * l);
                fumB.bola(p, s);
                fumA.bola(p.clone().add(-.08 * s, .10 * s, 0).mais(P.cam.clone().sub(p).norm(), .05), s * .84);
            }
        }
    }

    // the smoke doesn't vanish: it sinks and thins back into the body while the view goes up
    private static double baixa(double t) {
        return 1 - su((t - 8.95) / 1.15);
    }

    // where on the body (part, x, y, z), when, how high, how wide, and each one's own way of swaying
    private static final double[][] FUMOS = {{0, -1.5, -3, 2, 0, 5.8, .30, .3, .95, .16}, {1, 2.6, 4, 2, .7, 3.4, .20, 2.2, 1.5, -.42}, {0, 2.6, -9, 2, 1.3, 4.6, .24, 4.1, .72, .52}, {2, 0, -8, 0, 1.9, 2.6, .17, 1.2, 1.7, .30}, {3, 0, -7, 2, 2.4, 3.9, .22, 5.3, 1.15, -.34}};

    private void fumega(double t) {
        // (onlookers have no moon to go to: for them it keeps coming until he goes)
        double bx = LuaCinema.active() ? baixa(t) : 1 - su((t - LUA1 + .9) / .9), some = Math.pow(bx, .45);
        if (bx <= .002) {
            return;
        }
        Parte[] partes = {luffy.body, luffy.head, luffy.armL, luffy.legR};
        for (double[] m : FUMOS) {
            double w = t - FUMO - m[4], H = m[5], L = m[6], f = m[7], a = m[8], der = m[9];
            if (w <= 0) {
                continue;
            }
            V3 o = luffy.naMao(partes[(int) m[0]], m[1], m[2], m[3]).add(0, -.1, 0);
            double alt = H * bx * su(w / 4.2) * Math.min(1, w * .5 + .15);
            DoubleUnaryOperator lar = u -> L * some * (.45 + .75 * u) * (.72 + .28 * Math.sin(u * H * 2.1 - w * 1.9 * a + f)) * Math.pow(Math.max(0, 1 - u), .42) * su(w / .5);
            List<V3> p1 = new ArrayList<>(), p2 = new ArrayList<>();
            for (int i = 0; i <= 12; i++) {
                double u = i / 12.0, s = u * alt, k = .10 + .52 * Math.min(1, s / 2.4);
                V3 p = o.clone().add(der * s * (.4 + .12 * s) + k * Math.sin(s * 1.55 * a - w * 1.5 + f), s, k * .6 * Math.cos(s * 1.2 * a - w * 1.1 + f * 2));
                p1.add(p);
                p2.add(p.clone().add(-.32 * lar.applyAsDouble(u), .02, 0).mais(P.cam.clone().sub(p).norm(), .06));
            }
            fumB.traco(p1, lar, 34);
            fumA.traco(p2, u -> lar.applyAsDouble(u) * .64, 34);
            // bits that come off the tip
            for (int i = 0; i < 2 && w >= 1.6; i++) {
                double v0 = (w * .42 * a + i * .5 + f) % 1, r = L * .62 * some * Math.sin(Math.min(1, v0 * 1.15) * Math.PI) * (i == 1 ? .7 : 1);
                V3 p = o.clone().add(der * alt * (.4 + .12 * alt) + .62 * Math.sin(alt * 1.55 * a - w * 1.5 + f) + .3 * Math.sin(v0 * 5 + f + i), alt + .1 + v0 * 1.5, 0);
                fumB.bola(p, r);
                fumA.bola(p.clone().add(-.2 * r, .1 * r, 0).mais(P.cam.clone().sub(p).norm(), .06), r * .66);
            }
        }
    }

    // his hair melting into white: thick fingers with a black outline, each one rising in its own time
    private static final double[][] DEDOS = {{-3.6, 6.8, 1.6, .0, .40, .115}, {-1.9, 8, -.6, .5, .66, .13}, {.1, 8.1, 1.4, .2, .54, .12}, {1.8, 8, -1.2, .8, .80, .135}, {3.5, 7, .8, .35, .46, .11}, {-2.8, 7.2, -3.4, 1.0, .58, .12}, {.8, 7.6, -3.2, 1.25, .70, .13}, {3.1, 6.2, -3.2, .65, .42, .105}};

    private void derrete(double t) {
        double bx = LuaCinema.active() ? baixa(t) : 1 - su((t - LUA1 + .9) / .9), fino = Math.pow(bx, .5);
        if (bx <= .002) {
            return;
        }
        for (int i = 0; i < DEDOS.length; i++) {
            double[] m = DEDOS[i];
            double w = t - FUMO - 1.2 - m[3];
            if (w <= 0) {
                continue;
            }
            V3 o = luffy.naMao(luffy.head, m[0], m[1] - 1.6, m[2]), d = luffy.naMao(luffy.head, m[0] * 1.35, m[1] + 3, m[2]).sub(o).norm();
            double h = m[4] * bx * su(w / 1.8) * (1 + .10 * Math.sin(t * 3.1 + i * 2));
            List<V3> p1 = new ArrayList<>(), p2 = new ArrayList<>();
            for (int j = 0; j <= 4; j++) {
                double u = j / 4.0;
                V3 p = o.clone().mais(d, h * u * (1 - .45 * u)).add(.10 * u * Math.sin(t * 2.3 + i * 1.7), h * .95 * u * u, 0);
                p1.add(p);
                p2.add(p.clone().mais(P.cam.clone().sub(p).norm(), .05));
            }
            DoubleUnaryOperator la = u -> m[5] * fino * su(w / .5) * (.82 + .34 * Math.sin(u * 2.6));
            tin.traco(p1, u -> la.applyAsDouble(u) + .035 * fino, 14);
            fumA.traco(p2, la, 14);
        }
    }

    // ---------- in front of the moon ----------

    // the laugh as it sounds (when, how hard), as slow waves: from the belly, later in the shoulders and the head
    private static final double[][] HA = {{.32, .9}, {.96, 1}, {1.62, .75}, {2.75, .95}, {3.45, 1}, {4.12, .75}, {4.72, .45}};
    private static final double FOLEGO = 2.32;

    private static double ha(double t) {
        double s = 0;
        for (double[] h : HA) {
            s += h[1] * Math.exp(-Math.pow((t - RISO - h[0]) / .24, 2));
        }
        return s;
    }

    // one arc from the clouds on the right to the ones on the left, its top in the middle of the moon
    private static double[] arco(double t) {
        double s = 2 * (t - CORRE) / (SOME - CORRE) - 1;
        return new double[] {-1.72 * s, .10 - 1.85 * Math.pow(s * s, 1.35), s};
    }

    private void rindo(double t) {
        double w = t - CORRE, cai = su(cl((t - SOME + 1.9) / 1.9)), h = ha(t), hc = ha(t - .10), hb = ha(t - .17), pe = su((t - 13.95) / 2.75), x = (t - RISO - FOLEGO) / .30, f = Math.exp(-x * x), m = Math.sin(w * 1.5), n = Math.sin(w * 1.5 - .7);
        luffy.pose(K(0).hip(0, 12, 0).fr(-2, 0, 0).fl(2, 0, 0).lean(-13 + 9 * arco(t)[2] + 3 * m + 6 * h + 7 * f + 22 * cai).cy(5 * n).tilt(3 * m)
                .R(.10, -.52 + .06 * hb, .62).L(.74, .12 + .10 * n + .10 * hb - .5 * cai, -.50).hp(34 + 5 * n - 21 * hc - 16 * f - 30 * cai).sr(0, 1.3 * h, 0).sl(0, 1.3 * h, 0));
        // the raised leg comes down slowly while he crosses it, getting ready to step
        solta(luffy.legR, -1, mx(1.22, .16, pe) + .07 * n * (1 - .5 * pe) - .07 * hb, mx(3.2, -.2, pe));
        solta(luffy.legL, 1, mx(-.50, -.78, pe) - .10 * m + .06 * hb + .2 * cai, .6);
    }

    private void solta(Parte perna, int lado, double abre, double sobe) {
        Quaterniond c = luffy.body.q;
        perna.pos.copy(luffy.body.pos).add(v(1.95 * lado, -12 + sobe, .4).gira(c));
        perna.q.set(c).rotateX(-abre);
    }

    private static Chave fecha(double t) {
        return K(t).hip(0, 9.6, 0).fr(-3, 1.2, 1.4).fl(3, 1.2, 1.4).lean(16).R(-.72, -.35, .6).L(.72, -.35, .6).hp(-14);
    }

    private static Chave abre(double t) {
        return K(t).hip(0, 12, 0).fr(-8, 1.6, 0).fl(8, 1.6, 0).lean(-6).R(-.8, .62, .05).L(.8, .62, .05).hp(4);
    }

    private static Chave segura(double t) {
        return K(t).hip(0, 12, 0).fr(-6, .8, 0).fl(6, .8, 0).lean(-2).R(-.96, .24, .1).L(.96, .24, .1).hp(0);
    }

    // back: a somersault curled up, opens facing us, and at each beat shrinks for a moment before it bursts bigger
    private static final List<Chave> VOLTA = volta();

    private static List<Chave> volta() {
        List<Chave> k = new ArrayList<>(List.of(K(tq(PULA)).hip(0, 9, 0).fr(-3, 5, 4).fl(3, 5.6, 5).lean(44).ra(10, -20).la(-10, -20).hp(-20),
                K(tq(CENTRO) - 4).hip(0, 9, 0).fr(-3, 5, 4).fl(3, 5.6, 5).lean(40).R(-.4, -.3, .9).L(.4, -.3, .9).hp(-20), segura(tq(CENTRO) + 1).ease(OUT)));
        for (double q : INCHA) {
            k.add(fecha(tq(q) - 1));
            k.add(abre(tq(q) + 2.4).ease(OUT));
            k.add(segura(tq(q) + 6.6));
        }
        double m = MERGE - VIRA;
        k.add(segura(tq(m)));
        k.add(K(tq(m + .10)).hip(-.8, 11.4, 0).fr(-6, .4, 0).fl(5, 0, 0).tilt(5).lean(2).R(-.9, -.1, .2).L(.95, .3, .1).hp(-4));
        k.add(K(tq(m + ERGUE[1])).hip(2.2, 12, 0).fr(-3, 9, 5).fl(2.6, 0, 0).tilt(-24).lean(-4).R(-.62, .78, .1).L(.86, .5, .1).hp(8).ease(OUT));
        k.add(K(tq(m + JOGA[0])).hip(2.4, 12, 0).fr(-3, 9, 5).fl(2.6, 0, 0).tilt(-27).lean(-7).R(-.6, .8, 0).L(.84, .54, 0).hp(10));
        k.add(K(tq(MERGE)).hip(0, 12, 0).fr(-3.4, 9, 6).fl(3.4, 4, -6).lean(6).tilt(6).R(-.8, .7, -.2).L(.8, .4, .2).hp(-10));
        k.add(new Tomba(9999));
        return G5Boneco.fill(k);
    }

    private static double tamanho(double t) {
        if (t < SOME) {
            return mx(10.8, 17.25, (t - CORRE) / (SOME - CORRE));
        }
        double k = K0;
        double[] ate = {16.5, 21, 26};
        for (int i = 0; i < 3; i++) {
            double q = (t - INCHA[i]) / .42;
            if (q > 0) {
                k = mx(k, ate[i], elas(q, 1.3));
            }
        }
        return k;
    }

    private void noLuar(double t) {
        boolean vai = t < SOME, ergue = t >= MERGE - VIRA;
        V3 bp = new V3(), bs = new V3(), fp = new V3(), fs = new V3();
        Quaterniond bq = new Quaterniond(), fq = new Quaterniond();
        if (ergue) {
            // how he will be the moment he dives: this pose goes into that one with no cut
            double[] guarda = {solo};
            noDele(() -> mergulha(SAI));
            solo = guarda[0];
            bp.copy(luffy.pos);
            bq.set(luffy.q);
            bs.copy(luffy.scale);
            fp.copy(pe.pos);
            fq.set(pe.q);
            fs.copy(pe.scale);
        }
        fi.zera();
        sumido = !vai && t < PULA;
        sombra = true;
        somb = 1;
        double k = tamanho(t), x, y, yaw, vira = 0;
        if (vai) {
            double[] a = arco(t);
            x = a[0];
            y = a[1] + .018 * ha(t);
            yaw = -Math.PI / 2 + .50;
            rindo(t);
        } else {
            double q = cl((t - PULA) / (CENTRO - PULA));
            x = mx(-1.35, 0, q);
            y = mx(-1.5, -.27, q) + 2.0 * q * (1 - q);
            yaw = mx(Math.PI / 2 - .3, 0, su((q - .4) / .5));
            vira = t < CENTRO + .1 ? 6.283 * su(q) : 0;
            luffy.pose(VOLTA, tq(t));
        }
        boolean inc = t > INCHA[0];
        double est = 1;
        for (double i : INCHA) {
            est += t > i ? .16 * Math.exp(-(t - i) * 6) * Math.cos((t - i) * 20) : t > i - .2 ? -.16 * su((t - i + .18) / .16) : 0;
        }
        cresce(k, est);
        Quaterniond q = new Quaterniond().rotateX(ELEV * .9).rotateY(yaw).rotateX(vira);
        luffy.q.set(q);
        luffy.pos.copy(noCeu(x, y + (inc ? -.05 * su((t - INCHA[0]) / .8) : 0), DIST - 4)).mais(CIMA, vai ? 0 : k).sub(v(0, k, 0).gira(q)).mais(CIMA, inc ? K0 - k : 0);
        if (ergue) {
            traz(t, bp, bq, bs, fp, fq, fs);
        }
        meio.copy(luffy.doCorpo(v(0, 14, 0)));
        raio = k * 2.6;
        if (t > INCHA[2] + .1) {
            sorri(su((t - INCHA[2] - .1) / .08), k);
        }
    }

    private void mergulha(double g) {
        super.quadro(g);
    }

    // The normal leg turns into the big foot's with no cut: it goes up straight, to the side, holds, and sweeps to the front
    // while the foot grows coming at us.
    private void traz(double t, V3 bp, Quaterniond bq, V3 bs, V3 fp, Quaterniond fq, V3 fs) {
        double a = fase(t, ERGUE), j = fase(t, JOGA), w = su(j), w3 = Math.pow(j, 2.2);
        luffy.pos.lerp(bp, w);
        luffy.q.slerp(bq, w);
        luffy.scale.lerp(bs, w);
        double k = luffy.scale.y, u = eo(a, 2.6) - .10 * Math.sin(cl(a / .3) * Math.PI), treme = a >= 1 ? .02 * Math.sin((t - MERGE) * 34) * (1 - j) : 0;
        double re = mx(.42, 1.62, u) + treme - .25 * Math.sin(Math.PI * w), az = .12 + 1.25 * w;
        Quaterniond q0 = new Quaterniond(luffy.q);
        V3 d = v(-Math.sin(re) * Math.cos(az), -Math.cos(re), Math.sin(re) * Math.sin(az)).gira(q0), hip = luffy.naMao(luffy.body, -1.9, -11.6, 0).lerp(luffy.naMao(luffy.legR, 0, 0, 0), w), pf = hip.clone().mais(d, 11.4 * k * G5Boneco.S);
        V3 y = d.clone().vezes(-1), z = v(0, 1, 0).gira(q0).lerp(v(0, 0, 1).gira(q0), 1 - u);
        z.mais(y, -z.dot(y)).norm();
        Quaterniond qf = G5Pecas.base(y.clone().cross(z), y, z);
        double s = k * .25 * su(a / .2 + .3);
        pe.pos.copy(pf.clone().lerp(fp, w3));
        pe.q.set(qf.slerp(fq, w));
        pe.scale.set(s, s, s).lerp(fs, w3);
        double L = k * .88;
        V3 tn = pf.clone().lerp(fp.clone().add(v(0, fs.y * .72, -fs.z * .40).gira(fq)), w3), jo = hip.clone().lerp(tn, .5).add(-.05 * L * w3, .10 * L * w3, .16 * L * w3);
        perna.faz(List.of(hip, jo, tn), x -> k * mx(1, mx(1, 1.32, x), w3), 2);
        luffy.legR.visible = false;
        perna.visible = pe.visible = true;
        luffy.encara(OLHO.clone(), su(a) * .55 + .45 * w);
    }

    // the eyes and the grin that light up in the shadow
    private void sorri(double br, double k) {
        if (br <= 0) {
            return;
        }
        double s = k / 30;
        float[] cr = {1.5f, 1.35f, 1.05f};
        for (int l = -1; l <= 1; l += 2) {
            fi.trecho(cara(l * 2.7, 4.3), cara(l * 1.2, 3.7), .72 * s, .72 * s, br, br, cr, true);
        }
        V3 a = cara(-3, 2.6);
        for (int i = 1; i <= 14; i++) {
            double u = i / 7.0 - 1, q = u - 1 / 7.0;
            V3 b = cara(u * 3, 1.0 + 1.6 * u * u);
            fi.trecho(a, b, (.12 + 1.0 * (1 - q * q)) * s, (.12 + 1.0 * (1 - u * u)) * s, br, br, cr, true);
            a = b;
        }
    }

    private V3 cara(double x, double y) {
        return luffy.naMao(luffy.head, x, y, 5.3);
    }

    // the streaks of the dive, from the moon past whoever looks; and the grin until his colours come back
    @Override
    void riscos() {
        double g = t;
        if (g <= SAI || g >= SPISA || desce == null) {
            return;
        }
        sorri(1 - su(((g - SAI) / Lua.LENTO - .1) / .2), 33);
        double w = (g - SAI) / (SPISA - SAI);
        V3 onde = dentro(desce.pe(w));
        for (int i = 0; i < 16; i++) {
            Sorte r = new Sorte(i * 71 + 5);
            double a = r.d() * 6.283, l = 9 + r.d() * 16;
            V3 p = onde.clone().add(Math.cos(a) * l, 14 + r.d() * 18, Math.sin(a) * l * .8);
            fi.trecho(p.clone().mais(LUA, 26 + r.d() * 20), p, .02, .22 + .22 * r.d(), 0, .7 * su(w / .2), new float[] {.7f, .9f, 1.1f}, true);
        }
    }

    // ---------- the clouds of the moon ----------

    private static double abre(double t, int i) {
        double w = t - MERGE + .42 - .14 * i;
        return w <= 0 ? 0 : eo(w / .40, 2.2) + 3.8 * Math.pow(cl(w / 1.25), 2.1);
    }

    private static final double T1 = CORRE + .42, T2 = SOME - .46, T3 = PULA + .16;
    private static final double[][] PUFES = {{T1, 1.42, -.60, -.35, 11}, {T2, -1.42, -.62, .25, 47}, {T3, -1.08, -.66, .30, 83}};

    private static double empurra(double t, double q) {
        return t < q - .22 ? 0 : t < q ? su((t - q + .22) / .22) : Math.exp(-(t - q) * 3.2) * Math.cos((t - q) * 8);
    }

    private void nuvens(double t) {
        double lu = luaK(t), cr = clarao(t), vaza = (1 - su((t - MERGE - .45) / .5)) * (ficou < 0 ? 1 : 1 - su((t - ficou) / .7));
        // who stays down there sees them too, only fainter: they are up there, by the moon
        double la = paraQuem < 0 ? 0 : 1;
        luar.visible = lu > .5 && t < PISA + .1 && la > 0;
        luar.u.set("uRa", (float) ((.16 * su((lu - .5) / .5) + .55 * cr) * (ficou < 0 ? 1 : 1 - su((t - ficou) / .7)) * (1 - su((t - PISA + .25) / .3))), (float) (.30 + .70 * su((t - MERGE + .42) / .6)), 0);
        double px = t < T1 + 1.6 ? 1.62 : t < T3 - .22 ? -1.6 : -1.05, py = t < T1 + 1.6 ? .22 * empurra(t, T1) : t < T3 - .22 ? .20 * empurra(t, T2) : .24 * empurra(t, T3);
        for (int i = 0; i < 3; i++) {
            double ap = eo(cl((t - 9.75 - .30 * i) / 2.7), 2.0) * vaza * la;
            cris[i].visible = ap > .003;
            cris[i].u.set("uAp", (float) ap).set("uAb", (float) abre(t, i), (float) cr, 0).set("uPu", (float) px, i == 0 ? 0 : (float) py, 0);
        }
        if (foco(t) > .5 && la > 0 && ficou < 0) {
            espirra(t);
        }
    }

    // the cloud bursts where he comes out, where he goes in and where he comes back
    private void espirra(double t) {
        for (int n = 0; n < 3; n++) {
            double[] f = PUFES[n];
            double w = t - f[0];
            if (w < 0 || w > 1.5) {
                continue;
            }
            Sorte r = new Sorte((int) f[4]);
            int quantas = n == 1 ? 7 : 9;
            for (int i = 0; i < quantas; i++) {
                double a = (i / (quantas - 1.0) - .5) * 2.5 + f[3] + (r.d() - .5) * .35, vel = .20 + .34 * r.d(), dura = .75 + .7 * r.d(), u = w / dura, ra = .070 + .110 * r.d();
                if (u >= 1) {
                    continue;
                }
                double h = eo(u, 2.2), x = f[1] + Math.sin(a) * vel * h, y = f[2] + Math.cos(a) * vel * .85 * h - .30 * u * u, k = ra * su(u / .12) * Math.pow(1 - u, .55) * RAIO * 100 / DIST;
                V3 c = noCeu(x * 100 / DIST, y * 100 / DIST, 100);
                nvB.bola(c, k);
                nvA.bola(c.clone().add(-.10 * k, 0, 0).mais(CIMA, -.20 * k).mais(LUA, -.4), k * .86);
            }
        }
    }

    // the last blow of the first fight, and each beat of the drum pushing a ring of blue light out of him
    private void pancada(double t) {
        double w = t - Lua.INI;
        V3 c = la.clone().add(0, 1.4, 1.2);
        onS.poe(c, v(0, 0, -1), .5 + 3.2 * eo(w / .3), .7, w / .34);
        golpe.poe(c, 1.3, w / .2);
        treme(Lua.INI + .02, c, .5);
        for (int i = 0; i < 3; i++) {
            onD[i].poe(la.clone().add(0, .5, 0), v(0, 1, 0), 1 + (7.5 + .6 * i) * eo((t - TUM[i]) / .7), .8, (t - TUM[i]) / .75);
            treme(TUM[i], la, .25);
        }
    }

    // ---------- the ink ----------

    // Flat ribbons with round ends, one mesh, always facing whoever looks.
    private static final class Tinta extends G5Pecas.Peca {
        private static final int MAX = 5000;
        private final G5Pecas P;
        private final float[] p;
        private int n;

        Tinta(G5Pecas dona, double ordem, float[] cor) {
            this(dona, ordem, cor, new float[MAX * 9]);
        }

        private Tinta(G5Pecas dona, double ordem, float[] cor, float[] pts) {
            dona.super("g5_tinta", new Mesh(java.util.stream.IntStream.range(0, MAX * 3).toArray()).data(0, 3, pts), UltGl.SOLIDA, ordem, true);
            P = dona;
            p = pts;
            u.set("uC", cor);
        }

        void zera() {
            n = 0;
        }

        void manda() {
            visible = n > 0;
            mesh.usa = n * 3;
            mesh.change(0, n * 9);
        }

        private void tri(V3... q) {
            if (n >= MAX) {
                return;
            }
            for (int i = 0; i < 3; i++) {
                p[n * 9 + i * 3] = (float) q[i].x;
                p[n * 9 + i * 3 + 1] = (float) q[i].y;
                p[n * 9 + i * 3 + 2] = (float) q[i].z;
            }
            n++;
        }

        // pts = where it goes (a curve through them); w(u) = half its width
        void traco(List<V3> pts, DoubleUnaryOperator w, int q) {
            G5Pecas.Curva c = new G5Pecas.Curva(pts);
            V3 a0 = null, b0 = null, fim = null;
            for (int i = 0; i <= q; i++) {
                double u = i / (double) q, l = w.applyAsDouble(u);
                V3 o = c.em(u).clone(), s = c.vai(u).clone().cross(P.cam.clone().sub(o)).norm(), a = o.clone().mais(s, l), b = o.clone().mais(s, -l);
                if (i == 0) {
                    bola(o, l);
                } else {
                    tri(a0, b0, a);
                    tri(b0, b, a);
                }
                a0 = a;
                b0 = b;
                fim = o;
            }
            bola(fim, w.applyAsDouble(1));
        }

        void bola(V3 o, double r) {
            if (r < .01) {
                return;
            }
            V3 f = P.cam.clone().sub(o).norm(), x = v(0, 1, 0).cross(f).norm(), y = f.clone().cross(x), ant = null;
            for (int i = 0; i <= 18; i++) {
                double a = i / 9.0 * Math.PI;
                V3 b = o.clone().mais(x, Math.cos(a) * r).mais(y, Math.sin(a) * r);
                if (ant != null) {
                    tri(o, ant, b);
                }
                ant = b;
            }
        }
    }
}
