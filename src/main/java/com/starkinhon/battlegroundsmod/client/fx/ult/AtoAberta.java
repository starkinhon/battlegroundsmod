// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpenTimes.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// What is seen of Sukuna's open Domain (ShrineOpenScene has its clock, his place and his camera): the approved preview's
// quadro() (forja/sukuna-aberta-v2, golpes/aberta.js) as it is, in its own space: x to his left, y up from where he
// opened it, z ahead of him. The shaders are taken from the same page by mod/extrair-aberta.js.
public final class AtoAberta extends UltAto {
    private static final int PILARES = 13, LAMINAS = 480, MARCAS = 8;
    // the plane of the first cut (ShrineSlices.PLANE)
    private static final double[] PL = normal(Math.sin(.27), Math.cos(.27), .05);
    private static final double PL_D = PL[1] * 19 + PL[2] * 58;
    private static final double[][] PULSOS = {{BUM, 9, 46}, {QUEDA, 6.5, 38}};

    // ---------- the fixed things of the preview ----------

    // {x, z, width, height, lean x, lean z}: the pillars as they stand closed over him
    private static final double[][] FECHA = new double[PILARES][];

    // How each one gets there: from where it breaks the ground (S, upright D) to its place (B, leaning Y).
    private record Junta(Vector3f y, Vector3f b, Vector3f s, Vector3f d, double nasce, double espera, double anda) {
    }

    private static final Junta[] JUNTA = new Junta[PILARES];

    // A tear in the sky: when, the direction across it, its middle and half length, how wide.
    private record Fenda(double q, float[] n, float[] m, float w) {
    }

    private static final List<Fenda> FENDAS = new ArrayList<>();

    // A big blade: when, middle, way, length, width, kind, how long it lasts.
    private record Grande(double q, double[] c, double[] d, double l, double w, int tipo, double dura) {
    }

    private static final List<Grande> GRANDES = new ArrayList<>();
    private static final List<Double> VAGAS = new ArrayList<>();

    static {
        for (int i = 0; i < 11; i++) {
            double a = i / 11.0 * 6.2832 + .3 + (hh(i, 41) - .5) * .28, r = 3.3 + hh(i, 42), w = 1.6 + .8 * hh(i, 43), k = r / (6 + 2.2 * hh(i, 44)), to = (hh(i, 45) - .5) * .22;
            FECHA[i] = new double[] {Math.cos(a) * r, Math.sin(a) * r, w, r * (.78 + .3 * hh(i, 46)) / Math.sin(Math.atan(k)) - w * .5,
                    -Math.cos(a) * k - Math.sin(a) * to, -Math.sin(a) * k + Math.cos(a) * to};
        }
        FECHA[11] = new double[] {-.9, .5, 1.9, 6.6, .06, -.1};
        FECHA[12] = new double[] {1.0, .7, 1.7, 5.4, -.08, -.08};
        for (int i = 0; i < PILARES; i++) {
            double[] f = FECHA[i];
            int n = i;
            DoubleUnaryOperator h = j -> hh(n * 3 + 5, j);
            double x = f[0], z = f[1], r = Math.hypot(x, z), ab = i > 10 ? 1 : 1.3 + .16 * h.applyAsDouble(1);
            Vector3f y = new Vector3f((float) f[4], 1, (float) f[5]).normalize();
            boolean frente = z > .9 * Math.abs(x) && i < 11;
            JUNTA[i] = new Junta(y, vec(x, 0, z), vec(x * ab, 0, z * ab),
                    i > 10 ? y : vec(x / r * .05 + (h.applyAsDouble(2) - .5) * .12, 1, z / r * .05 + (h.applyAsDouble(3) - .5) * .12).normalize(),
                    i > 10 ? .47 + .04 * (i - 11) : frente ? .27 + .03 * h.applyAsDouble(4) : .13 * h.applyAsDouble(4), .33 + .07 * h.applyAsDouble(5), .2 + .03 * h.applyAsDouble(6));
        }
        fenda(CORTE + .1, .1, .42, 1, .3, .95, 1.0);
        fenda(CHUVA + .3, -.7, .5, 1, -.75, .8, .8);
        fenda(CHUVA + 1.15, .85, .6, .9, .95, .7, .7);
        fenda(PULO + 1.0, -.15, .75, 1, -.22, 1.0, 1.35);
        fenda(PULO + 1.95, .45, .38, 1, -1.15, .55, .7);
        fenda(PULO + 3.4, -1, .45, .7, .5, .8, 1.1);
        for (int i = 0; i < 8; i++) {
            int a = i * 5 + 211;
            double az = (i % 2 == 1 ? Math.PI : 0) + 1.7 * (hh(a, 1) - .5);
            fenda(BRANCO + 1.6 + i * 2.75 + .7 * hh(a, 2), Math.sin(az), .42 + .4 * hh(a, 3), Math.cos(az), (hh(a, 4) - .5) * 2.8, .65 + .4 * hh(a, 5), .7 + .7 * hh(a, 6));
        }
        grande(CHUVA, -22, 14, 46, -.8, .5, .35, 74, .34, 0, .62);
        grande(CHUVA + .14, 26, 20, 50, .75, .62, -.2, 70, .3, 5, .7);
        grande(CHUVA + .38, 0, 13, 52, .62, -.08, .8, 60, .5, 2, .6);
        grande(CHUVA + .67, -34, 22, 66, .9, -.42, .1, 66, .26, 0, .62);
        grande(CHUVA + .92, 12, 26, 76, -.9, .25, .3, 80, .34, 4, .7);
        grande(CHUVA + 1.22, 38, 10, 40, .5, .75, .4, 50, .3, 5, .62);
        // the giants: they open at once, hang in the air and close
        grande(CHUVA + .5, 30, 34, 98, .86, .5, 0, 82, 1.1, 6, 1.5);
        grande(PULO + .95, -26, 26, 84, .55, .83, .05, 70, 1.3, 6, 1.7);
        grande(PULO + 1.9, 34, 30, 92, .97, -.24, 0, 88, 1.5, 6, 1.7);
        grande(PULO + 2.75, -8, 34, 96, -.72, .69, 0, 84, 1.6, 6, 1.6);
        grande(PULO + 3.7, 16, 22, 88, .3, .95, 0, 60, 1.3, 6, 1.4);
        double q = BRANCO + .5;
        for (int i = 0; q < VAZIO - 1.2; i++) {
            int a = i * 7 + 301;
            double az = (i % 3 == 2 ? 3.6 : 1.5) * (hh(a, 1) - .5), r = 66 + 118 * hh(a, 2) * hh(a, 2), g = Math.sqrt(r / 78), inc = (hh(a, 3) - .5) * 2.7;
            VAGAS.add(q);
            grande(q, Math.sin(az) * r, (20 + 18 * hh(a, 4)) * g, 8 + Math.cos(az) * r, Math.cos(az) * Math.cos(inc), Math.sin(inc), -Math.sin(az) * Math.cos(inc),
                    (56 + 34 * hh(a, 5)) * g, (.9 + .8 * hh(a, 6)) * g, 6, 1.3 + .5 * hh(a, 7));
            q += i % 4 == 1 ? .42 : 1.7 + 1.3 * hh(a, 8);
        }
    }

    // When each giant of the red part opens, and each tear in its sky (the sounds follow them).
    public static List<Double> giants() {
        return List.copyOf(VAGAS);
    }

    public static List<Double> tears() {
        return FENDAS.stream().map(Fenda::q).filter(q -> q > BRANCO).toList();
    }

    private static void fenda(double q, double x, double y, double z, double a, double l, double w) {
        Vector3f c = vec(x, y, z).normalize(), ex = new Vector3f(0, 1, 0).cross(c).normalize(), ey = new Vector3f(c).cross(ex);
        Vector3f n = new Vector3f(ex).mul((float) -Math.sin(a)).add(ey.mul((float) Math.cos(a)));
        FENDAS.add(new Fenda(q, new float[] {n.x, n.y, n.z, 0}, new float[] {c.x, c.y, c.z, (float) l}, (float) w));
    }

    private static void grande(double q, double x, double y, double z, double dx, double dy, double dz, double l, double w, int tipo, double dura) {
        GRANDES.add(new Grande(q, new double[] {x, y, z}, new double[] {dx, dy, dz}, l, w, tipo, dura));
    }

    // ---------- meshes, made once ----------

    private static Mesh santuario, agua, coroa, domo, espinho, gota1, gota2, borda, cinza, pilar, lamina, tracos, respingo, bolha, halo;
    private static int riscadas;
    private static final Mesh[] LASCAS = new Mesh[6];
    private static final float[] AC = new float[LAMINAS * 3], AB = new float[LAMINAS * 4], AK = new float[LAMINAS * 4], AS = new float[LAMINAS * 2];

    private final ShrineOpenScene.Open o;
    private double s, x;
    private float vermelho, nanquim, maos, fe;
    // the camera in the preview's space
    private final Vector3f cp = new Vector3f();
    private final Vector3f lado = new Vector3f(1, 0, 0), alto = new Vector3f(0, 1, 0);
    private final List<double[]> alvos = new ArrayList<>();
    private int nc, nl;
    // his fire arrow eating all of it (AtoFlechaDivina), how quiet that makes this, and the moment it began
    private AtoFlechaDivina fogo;
    private float cala;
    private double calou = Double.MAX_VALUE;
    private final float[] ca = new float[48], cb = new float[48], cw = new float[12];

    AtoAberta(ShrineOpenScene.Open o, double agora) {
        super("aberta", o.caster, o.center, agora);
        this.o = o;
        bloom = .22f;
        parte = 3;
        passos = 30;
        pe = rel(o.center);
        tempo(agora);
        ShrineOpenScene.shrine();
    }

    @Override
    void tempo(double agora) {
        s = o.scene();
        x = o.end();
        t = tc = (float) s;
        th = -1;
        corta = cc = 1;
    }

    @Override
    boolean relogioProprio() {
        return true;
    }

    @Override
    boolean manda() {
        return true;
    }

    @Override
    boolean semAnel() {
        return true;
    }

    @Override
    boolean acabou() {
        return o.over();
    }

    @Override
    float fim() {
        return (float) FIM;
    }

    @Override
    float peso() {
        return o.weight(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
    }

    @Override
    boolean minha(String skill) {
        return true;
    }

    @Override
    boolean cobre(String skill) {
        return false;
    }

    // It is wherever its cuts reach: from inside it is right here.
    @Override
    Vec3 centro() {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dx = cam.x - o.center.x, dz = cam.z - o.center.z, r = Math.hypot(dx, dz);
        return r <= RADIUS ? cam : new Vec3(o.center.x + dx / r * RADIUS, cam.y, o.center.z + dz / r * RADIUS);
    }

    // It opens with the destruction and closes when that is done.
    @Override
    void camera(Lente c, float nivel) {
        float b = lento((float) ((s - 13.3 - DD - DP) / 2.4)) * (1 - lento((float) ((s - 19.3 - DD - DP) / 1.5))) * nivel;
        c.d += 5 * b;
        c.lado += .6f * b;
        c.alto += 3.3f * b;
        c.fov += 4 * b;
    }

    @Override
    boolean blocos(Vec3 cam) {
        return o.pieces(cam);
    }

    @Override
    void quadro(double agora) {
        // all of it needs the camera: depois()
    }

    // ---------- the frame ----------

    @Override
    void depois(Vec3 cam) {
        fogo = UltCena.divina(dono);
        cala = fogo == null ? 0 : fogo.cala();
        calou = fogo == null ? Double.MAX_VALUE : Math.min(calou, s);
        espaco();
        cor();
        if (fogo != null) {
            // what is left of it (the Santuário) in the fire's light
            Vec3 b = fogo.bolaNoMundo();
            float[] p = new float[4];
            poe(p, 0, b, 0);
            fogo.luzPra(v, new Vector3f(p[0], p[1], p[2]));
            v.set("uVerm", vermelho * (1 - cala)).set("uNanq", nanquim * (1 - cala));
        }
        pessoas(cam);
        marcas();
        po();
    }

    // Turns the frame's matrices into the preview's space.
    private void espaco() {
        float lx = (float) o.left.x, lz = (float) o.left.z, fx = (float) o.front.x, fz = (float) o.front.z;
        Matrix4f m = new Matrix4f(lx, 0, lz, 0, 0, 1, 0, 0, fx, 0, fz, 0, pe.x, pe.y, pe.z, 1), volta = new Matrix4f(m).invert();
        v.mat("viewMatrix", new Matrix4f().set(v.all("viewMatrix")).mul(m));
        Matrix4f iv = volta.mul(new Matrix4f().set(v.all("uIV")), new Matrix4f());
        v.mat("uIV", iv);
        float[] c = v.all("uCam");
        volta.transformPosition(cp.set(c[0], c[1], c[2]));
        iv.getColumn(0, lado);
        iv.getColumn(1, alto);
        v.set("uCam", cp.x, cp.y, cp.z).set("uNuvem", v.get("uNuvem") - pe.y).set("uGrade", lx, lz, fx, fz).set("uOrig", pe.x, pe.y, pe.z)
                .set("uT", (float) screen(s));
    }

    // --- cor da cena, mãos acesas no escuro, o preto que invade, o céu
    private void cor() {
        float verm1 = su((s - INI - .1) / .7) * (1 - su((s - MAOS) / .1)), verm2 = su((s - DENTRO + .3) / .3) * (1 - su((x - VAZIO - .3) / 2.2));
        float pb = pulso(s, POCA - .02, DENTRO + .25, .04) * (s < DENTRO ? 1 : 1 - su((s - DENTRO - .1) / .8)), pb2 = su((s - 14.6 - DD - DP) / .5) * (1 - su((s - 16.5 - DD - DP) / .7));
        float pre = su((s - PRETO - .55) / .35) * (s < POCA ? 1 : 0);
        vermelho = Math.max(verm1, verm2);
        nanquim = Math.max(s < DENTRO ? s >= POCA ? 1 : 0 : pb, pb2);
        maos = su((s - PRETO - .5) / .4) * (s < POCA ? 1 : 0);
        fe = su((s - PRETO + .2) / 1.0);
        double f = cl((s - PRETO + .2) / 1.0), r = raioPreto(f);
        boolean branco = s >= POCA && s < DENTRO;
        v.set("uVerm", vermelho).set("uNanq", nanquim).set("uPreto", pre).set("uDark", pre).set("uAmb", .03f, .025f, .05f).set("uFogE", 0, 0, 0).set("uRimD", .12f)
                .set("uBri", s < CORTE ? 1 : 0).set("uVaz", fe > .999f && s < POCA ? 1 : 0).set("uInv", f > .001 && fe <= .999f ? (float) r : 0)
                .set("uForma", 3).set("uImp", 0, 0, 0).set("uDes", 0).set("uR", (float) RADIUS).set("uSombF", 0).set("uCinza", 0).set("uTinge", 0);
        if (branco) {
            v.set("uFogD", 1, 1, 1).set("uFog", 24, 46);
        } else {
            v.set("uFogD", mx(.72f, .5f, vermelho), mx(.84f, .5f, vermelho), mx(.98f, .5f, vermelho)).set("uFog", 280, 480);
        }
        v.set("uFrente", o.early() && x > VAZIO + .5 ? -1 : (float) o.eaten());
        float clock = (float) s;
        v.set("uMaos", maos * (1 + .1f * (float) Math.sin(clock * 31))).set("uBola2", .12f, 1.52f, .8f).set("uCorL2", 1, .5f, .16f).set("uAlc2", .42f).set("uLuz2", 4 * maos)
                .set("uBola", 0, 1.42f, .42f).set("uBr", .1f).set("uCorL", 1, .42f, .1f).set("uLuz", 1.2f * maos * (1 + .08f * (float) Math.sin(clock * 31))).set("uAlc", .42f);
        Vector3f fo = new Vector3f(0, 6, -4).sub(cp).normalize(), ex = new Vector3f(fo).cross(0, 1, 0).normalize(), ey = new Vector3f(ex).cross(fo);
        v.set("uFoco", fo.x, fo.y, fo.z).set("uFx", ex.x, ex.y, ex.z).set("uFy", ey.x, ey.y, ey.z);
        float[] fn = new float[24], fm = new float[24], fk = new float[6], fl = new float[6];
        double ate = o.until();
        for (int i = 0; i < 6; i++) {
            int n = i;
            while (n + 6 < FENDAS.size() && s >= FENDAS.get(n + 6).q && FENDAS.get(n + 6).q < ate) {
                n += 6;
            }
            Fenda a = FENDAS.get(n);
            double k = a.q < ate ? s - a.q : 0;
            System.arraycopy(a.n, 0, fn, i * 4, 4);
            System.arraycopy(a.m, 0, fm, i * 4, 4);
            fl[i] = a.w;
            fk[i] = k <= 0 ? 0 : (freia(k / .16, 3) * .82f + .18f * su(k / 1.5)) * (1 - su((x - VAZIO - .1 - i * .07) / .8))
                    * (n + 6 < FENDAS.size() ? 1 - su((s - FENDAS.get(n + 6).q + 1) / .9) : 1);
        }
        v.set("uFn", fn).set("uFm", fm).set("uFk", fk).set("uFl", fl);
    }

    private static double raioPreto(double f) {
        return 5.2 * Math.pow(cl(f / .62), 1.7) + 345 * Math.pow(cl((f - .5) / .5), 3.5);
    }

    // Who is here, in the preview's space: Sukuna first (where he is drawn), then the nearest of the others.
    private void pessoas(Vec3 cam) {
        alvos.clear();
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        float[] c = new float[32];
        c[1] = -9999;
        List<LivingEntity> perto = new ArrayList<>();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity l) || !l.isAlive() && l.deathTime > 18) {
                continue;
            }
            if (l.getId() == dono) {
                if (l != camera.getEntity() || camera.isDetached()) {
                    Vec3 at = ShrineOpenScene.drawn(o, l, UltCena.parcial());
                    poe(c, 0, at == null ? l.getPosition(UltCena.parcial()) : at, l.getBbHeight());
                }
            } else if (!l.isSpectator() && l.distanceToSqr(cam) < 90 * 90) {
                perto.add(l);
            }
        }
        perto.sort((a, b) -> Double.compare(a.distanceToSqr(cam), b.distanceToSqr(cam)));
        int n = 1;
        for (LivingEntity l : perto) {
            Vec3 p = l.getPosition(UltCena.parcial());
            if (alvos.size() < 3 && Math.hypot(p.x - o.center.x, p.z - o.center.z) < RADIUS) {
                float[] a = new float[4];
                poe(a, 0, p, 0);
                alvos.add(new double[] {a[0], a[1], a[2]});
            }
            if (n < 8 && (l != camera.getEntity() || camera.isDetached())) {
                poe(c, n++, p, l.getBbHeight());
            }
        }
        v.set("uCorpo", c).set("uCorpos", n);
    }

    private void poe(float[] c, int i, Vec3 p, float altura) {
        double dx = p.x - o.center.x, dz = p.z - o.center.z;
        c[i * 4] = (float) (dx * o.left.x + dz * o.left.z);
        c[i * 4 + 1] = (float) (p.y - o.center.y);
        c[i * 4 + 2] = (float) (dx * o.front.x + dz * o.front.z);
        c[i * 4 + 3] = altura;
    }

    // --- linhas onde os cortes encostam nas coisas
    private void marcas() {
        nc = 0;
        double kc = (s - CORTE) / .5, zb = frenteCorte(kc);
        if (s >= CORTE && s < DESL + 1.5) {
            marca(PL[0], PL[1], PL[2], PL_D, 0, yb(-10), -10, (zb + 10) * 1.04 + 60 * su((kc - 1) / .4),
                    mx(.34f, .1f, su((s - CORTE - .3) / .5)) * (1 - su((s - DESL - .5) / 1)));
        }
        if (s >= CHUVA && s < CHUVA + 2.4) {
            for (float[] q : o.ownCuts()) {
                double k = s - DESL - q[10] + .3;
                if (k > 0) {
                    marca(q[0], q[1], q[2], q[3], q[4], q[5] - 6, q[6], 22, .14 * (1 - su((k - .12) / .5)) * su(k / .05));
                }
            }
        }
        double lu = luta();
        if (lu > .01) {
            double fr = Math.min(o.eaten(), RADIUS);
            for (int i = 0; nc < MARCAS && i < MARCAS; i++) {
                boolean perto = i < 2;
                if (perto && alvos.isEmpty()) {
                    continue;
                }
                double vi = .16 + .2 * hh(i, 1), ph = s / vi + hh(i, 2), cy = Math.floor(ph), u = ph - cy, a = i * 17 + cy * 3.1;
                double an = hh(a, 1) * 2.4 - 1.2, r = perto ? 0 : 14 + hh(a, 2) * Math.max(34, fr * .95);
                double[] alvo = perto ? alvos.get(0) : null;
                double cx = perto ? alvo[0] : Math.sin(an) * r, cyy = perto ? alvo[1] + .9 + hh(a, 3) : 1 + hh(a, 3) * 20, cz = perto ? alvo[2] : Math.cos(an) * r + 8;
                double[] n = normal(hh(a, 4) - .5, hh(a, 5) * .9 + .12, hh(a, 6) - .5);
                marca(n[0], n[1], n[2], n[0] * cx + n[1] * cyy + n[2] * cz, cx, cyy, cz, perto ? 2.4 : 9 + 22 * hh(a, 7),
                        (perto ? .03 : .06 + .14 * hh(a, 8)) * lu * su(u / .12) * (1 - su((u - .35) / .65)));
            }
        }
        v.set("uCa", ca).set("uCb", cb).set("uCw", cw).set("uNC", nc);
    }

    private void marca(double nx, double ny, double nz, double d, double x, double y, double z, double l, double w) {
        if (nc >= MARCAS || w < .002) {
            return;
        }
        int i = nc++;
        ca[i * 4] = (float) nx;
        ca[i * 4 + 1] = (float) ny;
        ca[i * 4 + 2] = (float) nz;
        ca[i * 4 + 3] = (float) d;
        cb[i * 4] = (float) x;
        cb[i * 4 + 1] = (float) y;
        cb[i * 4 + 2] = (float) z;
        cb[i * 4 + 3] = (float) l;
        cw[i] = (float) w;
    }

    private static double frenteCorte(double kc) {
        return 14 + 136 * Math.pow(cl(kc), 1.25);
    }

    private static double yb(double z) {
        return (PL_D - PL[2] * z) / PL[1];
    }

    private double luta() {
        return s > CHUVA ? su((s - CHUVA) / 1.1) * (1 - su((x - VAZIO + .4) / 1.1)) * (1 - cala) : 0;
    }

    // a chuva respira: afrouxa entre um gigante e outro e aperta quando ele abre
    public static double breath(double t) {
        if (t < BRANCO) {
            return 1;
        }
        double m = 0;
        for (double q : VAGAS) {
            double k = t - q + .25;
            if (k > 0) {
                m = Math.max(m, su(k / .25) * Math.exp(-Math.max(k - .7, 0) * 1.5));
            }
        }
        return 1 + (.42 + .58 * m - 1) * su((t - BRANCO) / .8);
    }

    // --- o pó
    private void po() {
        volLiga = s > COME - .2 && x < FIM - .2;
        if (!volLiga) {
            return;
        }
        double fv = o.eaten(), r = Math.min(fv > 900 ? RADIUS + 6 : fv - 6, RADIUS + 6);
        double w = (1 - cala) * su((s - COME) / 1) * (1 - .55 * su((s - BRANCO + .3) / 2.5)) * (1 - su((x - VAZIO - .4) / 2.4));
        v.set("uPo", (float) r, (float) ((11 + 6 * cl((r - 60) / 120)) * w), su((s - COME - .6) / 1.5) * (1 - su((x - VAZIO - .6) / 2.4)), (float) (.085 * Math.max(w, .001)))
                .set("uVS", 0, 0, 0, (float) RADIUS + 24).set("uPiso", -1);
        volLiga = w >= .01;
    }

    // ---------- the pieces ----------

    @Override
    void malhas() {
        solidas = true;
        santuario();
        if (s < ESPERA + .7) {
            poca();
            escuro();
        }
        double q = su((s - CHUVA - .2) / 1.8) * (1 - su((x - VAZIO + .1) / .9)) * (1 - cala), z = (1 - cala) * su((s - DENTRO + .2) / 1.2) * (1 - su((x - VAZIO - .5) / 1.5));
        double an = su((s - COME) / .8) * (1 - su((x - VAZIO) / .5)) * (1 - cala);
        if (an > .01) {
            tracos = tracos != null ? tracos : sorteio(fuso(2), 2800, 77);
            desenha("aberta_traco", tracos, 2800, UltGl.SOLIDA, new Vals().set("uModo", 0).set("uFr", (float) Math.min(o.eaten(), RADIUS + 4)).set("uQt", (float) an)
                    .set("uCorA", .015f, 0, .01f).set("uCorB", .02f, 0, .01f));
        }
        if (s > DESL && s < DESL + 1.4) {
            respingo = respingo != null ? respingo : sorteio(fuso(4), 420, 78);
            desenha("aberta_traco", respingo, 420, UltGl.SOLIDA, new Vals().set("uModo", 1).set("uIda", (float) (s - DESL - .02)).set("uOr", -3, 1.2f, 34)
                    .set("uCorA", .62f, 0, .03f).set("uCorB", .95f, .06f, .06f));
        }
        if (q > .01) {
            borda = borda != null ? borda : sorteio(fuso(2), 1150, 640);
            desenha("aberta_borda", borda, 1150, UltGl.SOLIDA, new Vals().set("uQt", (float) q).set("uRb", (float) RADIUS - 3));
        }
        laminas();
        if (z > .01) {
            cinza = cinza != null ? cinza : sorteio(new Mesh(new int[] {0, 1, 2, 0, 2, 3}).data(0, 3, -1, -.6f, 0, .8f, -1, 0, 1, .7f, 0, -.5f, 1, 0), 420, 641);
            desenha("aberta_cinza", cinza, 420, UltGl.SOLIDA, new Vals().set("uQt", (float) z));
        }
        if (s > CAVE + .3 && s < ESPERA) {
            bolha = bolha != null ? bolha : sorteio(UltGl.sphere(20, 12), 46, 79);
            desenha("aberta_bolha", bolha, 46, UltGl.ALFA, new Vals().set("uQt", su((s - CAVE - .3) / 1) * (1 - su((s - DENTRO - .5) / .7))).set("uOr", 0, 0, s < DENTRO ? 14 : 16));
        }
    }

    // luz do modelo em cada clima: nanquim, vermelho, dia
    private static final Object[][] CLIMA = {{"LuzDir", -.4, .75, .95, -.5, .72, .85, -.5, .85, .6}, {"Chave", 1.35, 1.35, 1.35, 1.22, 1.16, 1.12, 1.45, 1.36, 1.20},
            {"Cima", .42, .42, .42, .46, .20, .21, .52, .60, .70}, {"Baixo", .12, .12, .12, .36, .05, .055, .26, .24, .22}, {"Rim", .7, .7, .7, 1.5, .16, .10, .45, .45, .45},
            {"RimDir", .8, .2, -.7, .75, .25, -.75, .7, .4, -.7}, {"Lampada", 1.0, 1.15, .7}, {"Claro", 1.0, 1.12, 1.0}};

    private void santuario() {
        float luz = fogo == null ? 1 : fogo.santuario();
        if (s <= BUM || x > FIM || luz <= 0) {
            return;
        }
        if (santuario == null) {
            ShrineOpenScene.Shrine m = ShrineOpenScene.shrine();
            if (m == null) {
                return;
            }
            santuario = new Mesh(m.triangles()).data(0, 3, m.position()).data(1, 3, m.normal()).data(4, 4, m.color()).data(5, 4, m.group());
            riscadas = m.lined();
        }
        float sobe = (float) ShrineOpenScene.rise(s), sant = (1 - su((x - VAZIO - .6) / 2)) * (1 - cala), rubro = Math.max(vermelho, cala);
        Vals u = new Vals().set("uSob", sobe, sobe, su((s - CAVE + .1) / 1.3), 0).set("uAbre", 2.6f * (1 - freia((s - BUM - .12) / .42, 3))).set("uEsc2", (float) ShrineOpenScene.SCALE)
                .set("uPe", 0, -34 * (float) ShrineOpenScene.sink(x), (float) ShrineOpenScene.SHRINE_Z).set("uSant", sant).set("uMolha", .9f * (1 - su((s - CAVE - .8) / 2.2)))
                .set("uTampa", -20).set("uGorda", 0);
        for (Object[] c : CLIMA) {
            int n = (c.length - 1) / 3;
            float[] k = new float[n];
            for (int i = 0; i < n; i++) {
                double nanq = (Double) c[1 + i], verm = (Double) c[1 + n + i], dia = (Double) c[1 + 2 * n + i], fora = dia + (verm - dia) * rubro;
                k[i] = (float) (fora + (nanq - fora) * sant) * (luz < 1 && !((String) c[0]).endsWith("Dir") ? luz : 1);
            }
            u.set((String) c[0], k);
        }
        santuario.usa = -1;
        desenha("aberta_santuario", santuario, 0, UltGl.SOLIDA, u);
        santuario.usa = riscadas;
        desenha("aberta_risco", santuario, 0, UltGl.FUNDO, u.set("uGorda", .00085f));
    }

    private static double batida(double q, double h, double l, double t) {
        double k = (t - q) / l;
        return k > 0 && k < 1 ? h * Math.sin(Math.PI * Math.pow(k, .55)) : 0;
    }

    // --- a poça, a coroa de água e as gotas do estouro
    private void poca() {
        float some = 1 - su((s - ESPERA) / .6);
        if (s > POCA - .02 && some > .01f) {
            if (agua == null) {
                agua = grade(144, 64);
            }
            // a água segura, bate duas vezes como um coração e incha até estourar
            double inc = batida(INCHA, 2.6, .34, s) + batida(INCHA + .3, 4.2, .38, s) + (s < BUM - .15 ? 9.5 * Math.pow(cl((s - INCHA - .5) / (BUM - .15 - INCHA - .5)), 1.6)
                    : s < BUM - .03 ? 9.5 - 3.3 * su((s - BUM + .15) / .12) : s < BUM + .05 ? 6.2 + 8.8 * cl((s - BUM + .03) / .08) : 15 * (1 - su((s - BUM - .05) / .2)));
            float[] an = new float[16];
            double m = 0;
            int n = 0;
            for (int i = PULSOS.length - 1; i >= 0; i--) {
                double k = s - PULSOS[i][0];
                if (k <= 0) {
                    continue;
                }
                double r = 5 + PULSOS[i][2] * (1 - Math.exp(-k * 1.3)) / 1.3, h = PULSOS[i][1] * su(k / .06) * Math.exp(-k * 1.2) * (1 - su((k - .7) / .8)) * 18 / (14 + r);
                an[n * 4] = (float) r;
                an[n * 4 + 1] = (float) h;
                an[n++ * 4 + 2] = (float) (1.7 + k * 1.3);
                m = Math.max(m, h);
            }
            for (; n < 4; n++) {
                an[n * 4 + 2] = 1;
            }
            // batida da pirâmide, segunda onda menor, água na base, buraco que vai fechando
            double k = s - POCA, af = ShrineOpenScene.sunk(s), some2 = 1 - su((s - AFUNDA - .5) / .24), on = k > 0 && s < INCHA + .05 ? 1 : 0, k2 = Math.max(k - .16, 0);
            double bate = 0;
            for (double[] p : PULSOS) {
                bate += s > p[0] ? p[1] / 9 * Math.exp(-(s - p[0]) * 7) : 0;
            }
            Vals u = new Vals().set("uInc", (float) inc).set("uAn", an).set("uPul", (float) m)
                    .set("uPir", (float) (4.5 * (1 - cl(af * 1.55))), (float) (on * su(k / .07) * (.75 + .25 * su((s - AFUNDA) / .2)) * some2),
                            (float) (4.2 + 19 * (1 - Math.exp(-k * 1.5)) / 1.5), (float) (on * .8 * su(k / .05) * Math.exp(-k * 2.6) * some2))
                    .set("uPi2", (float) (3.6 + 15 * (1 - Math.exp(-k2 * 1.5)) / 1.5), (float) (on * .42 * su((k - .16) / .07) * Math.exp(-k2 * 2.8) * some2),
                            (float) (on * su((s - AFUNDA + .06) / .3) * some2), 0)
                    .set("uRa", mx(8, 25, freia(k / 1.1, 2)) + 13 * freia((s - BUM) / .5, 2.5) + (float) (s > QUEDA ? 2.2 * bate : 0))
                    .set("uGiro", (float) (k * 1.7 + (s < 5 ? .9 * k * k : .73 + (s - 5) * 1.6))).set("uOnd", 1 - .7f * su((s - 6 - DD) / 1.5)).set("uAlf", some);
            desenha("aberta_agua", agua, 0, some >= 1 ? UltGl.SOLIDA : UltGl.ALFA, u);
        }
        double[][] co = {{BUM, .8, 1, .72, 8.5, 21, 0}, {BUM + .05, 1.25, 1.05, 1.0, 14, 27, 1}, {QUEDA, 1.1, 1.1, 1.05, 21, 13, 1}};
        for (double[] c : co) {
            double k = (s - c[0]) / c[1];
            if (k > 0 && k < 1.1) {
                coroa = coroa != null ? coroa : cortina(220, 14);
                desenha("aberta_coroa", coroa, 0, UltGl.SOLIDA, new Vals().set("uK", (float) k).set("uCo", (float) c[2], (float) c[3], (float) c[4], (float) c[5]).set("uNeg", (float) c[6]));
            }
        }
        for (int i = 0; i < 2; i++) {
            double k = s - (i == 0 ? BUM : QUEDA);
            if (k > 0 && k < 1.9) {
                if (gota1 == null) {
                    gota1 = sorteio(UltGl.sphere(24, 12), 210, 501);
                    gota2 = sorteio(UltGl.sphere(24, 12), 110, 502);
                }
                desenha("aberta_gota", i == 0 ? gota1 : gota2, i == 0 ? 210 : 110, UltGl.SOLIDA, new Vals().set("uIda", (float) k).set("uForca", i == 0 ? 1 : .62f));
            }
        }
    }

    // --- espinhos fechando, pilares, a luz das mãos
    private void escuro() {
        double f = cl((s - PRETO + .2) / 1.0);
        if (f > .001 && fe <= .999f) {
            float r = (float) raioPreto(f);
            if (domo == null) {
                domo = UltGl.sphere(96, 48);
                espinho = sorteio(fuso(18), 130, 977);
            }
            desenha("aberta_domo", domo, 0, UltGl.FUNDO, new Vals().set("uR", r));
            Vals u = new Vals().set("uRr", r).set("uF2", (float) f).set("uCasca", 0);
            desenha("aberta_espinho", espinho, 130, UltGl.SOLIDA, u);
            desenha("aberta_espinho", espinho, 130, UltGl.FUNDO, u.set("uCasca", 1));
        }
        if (s > PILAR && s < AFUNDA + .8) {
            pilar = pilar != null ? pilar : colunas(977);
            // fecham em cima dele, seguram um instante e a poça engole tudo girando
            float[] so = new float[PILARES], to = new float[PILARES * 16];
            for (int i = 0; i < PILARES; i++) {
                Junta q = JUNTA[i];
                double k = s - PILAR - q.nasce;
                so[i] = k <= 0 ? 0 : s >= POCA ? 1 : .93f * freia(k / .13, 3) + .07f * cl(k / .3);
                double c = Math.pow(cl(((s >= POCA ? 9 : s - PILAR) - q.espera) / q.anda), 2.3);
                Vector3f at = new Vector3f(q.s).lerp(q.b, (float) c), d = new Vector3f(q.d).lerp(q.y, (float) c).normalize();
                new Matrix4f().translation(at).rotate(new Quaternionf().rotationTo(q.y, d)).translate(-q.b.x, 0, -q.b.z).get(to, i * 16);
            }
            double af = ShrineOpenScene.sunk(s), k = Math.max(s - POCA, 0);
            desenha("aberta_pilar", pilar, 0, UltGl.SOLIDA, new Vals().set("uSo", so).set("uTo", to).set("uAf", (float) (14 * af + .42 * Math.sin(k * 13) * Math.exp(-k * 7)))
                    .set("uGi", (float) (.75 * af)));
        }
        boolean dep = s >= POCA - .02;
        for (int i = 0; i < 6 && s < AFUNDA + .7; i++) {
            int n = i * 2;
            double k = s - (dep ? POCA - .02 : PILAR + JUNTA[n].nasce);
            if (k > 0) {
                LASCAS[i] = LASCAS[i] != null ? LASCAS[i] : sorteio(cubo(), 60, 90 + i);
                Vector3f at = dep ? JUNTA[n].b : JUNTA[n].s;
                desenha("aberta_lasca", LASCAS[i], 60, UltGl.SOLIDA, new Vals().set("uIda", (float) k).set("uOr", at.x, .05f, at.z).set("uLa", (float) FECHA[n][2]));
            }
        }
        if (maos > .01f && cp.length() > 12) {
            halo = halo != null ? halo : UltGl.quad();
            desenha("aberta_halo", halo, 0, UltGl.ALFA, new Vals().set("uK", maos * (1 + .12f * (float) (Math.sin(s * 23) * Math.sin(s * 7)))).set("uX", lado.x, lado.y, lado.z)
                    .set("uY", alto.x, alto.y, alto.z));
        }
    }

    // --- lâminas no ar
    private void laminas() {
        nl = 0;
        double kc = (s - CORTE) / .5, lu = luta(), ate = Math.min(o.until(), calou);
        if (kc > 0 && kc < 1) {
            double zb = frenteCorte(kc);
            lamina(0, yb(zb), zb, PL[1], -PL[0], 0, 120, .16 + .4 * cl(kc * 3), .5, 0, .2);
        }
        for (int i = 0; i < GRANDES.size(); i++) {
            Grande g = GRANDES.get(i);
            double u = (s - g.q) / g.dura;
            if (u <= 0 || u >= 1 || g.q > ate) {
                continue;
            }
            double[] n = normal(g.d[0], g.d[1], g.d[2]);
            if (longe(g.c[0], g.c[1], g.c[2], n, g.l) >= 12 + 16 * g.w) {
                lamina(g.c[0], g.c[1], g.c[2], g.d[0], g.d[1], g.d[2], g.l, g.w, u, g.tipo, .2 + (i + 1) * .037);
            }
        }
        if (lu > .01) {
            double fr = Math.min(o.eaten(), RADIUS);
            for (int p = 0; p < alvos.size(); p++) {
                for (int i = 0; i < 10; i++) {
                    chuva(i, i + 200 * p, alvos.get(p), fr, lu);
                }
            }
            for (int i = 10; i < 134; i++) {
                chuva(i, i, null, fr, lu);
            }
        }
        if (nl == 0) {
            return;
        }
        if (lamina == null) {
            lamina = fuso(20).each(4, 3, AC).each(5, 4, AB).each(6, 4, AK).each(3, 2, AS);
        }
        lamina.change(4, nl * 3);
        lamina.change(5, nl * 4);
        lamina.change(6, nl * 4);
        lamina.change(3, nl * 2);
        Vals u = new Vals().set("uCorC", 1, 1, 1).set("uCasca", 1);
        desenha("aberta_lamina", lamina, nl, UltGl.FUNDO, u);
        desenha("aberta_lamina", lamina, nl, UltGl.PUXA, u.set("uCasca", 0));
    }

    // One of the rain: born, open and gone in a moment, then again somewhere else. alvo: one of those round a person.
    private void chuva(int i, int sorte, double[] alvo, double fr, double lu) {
        boolean longe = i >= 74, perto = alvo != null;
        double gr = longe ? 2.1 : 1, vi = .26 + .32 * hh(sorte, 11), ph = s / vi + hh(sorte, 12), cy = Math.floor(ph), u = ph - cy, a = sorte * 13 + cy * 7.7;
        if (h(a, 9) > (.3 + .7 * lu) * breath(s - vi * u)) {
            return;
        }
        double an = h(a, 1) * 6.283, r = perto ? 1.2 + h(a, 2) * 2.6 : longe ? 80 + (RADIUS - 78) * Math.sqrt(h(a, 2)) : 13 + Math.pow(h(a, 2), .7) * Math.max(40, Math.min(fr, 104) * 1.02);
        boolean rs = h(a, 3) < .4;
        double k = h(a, 12);
        int tp = perto ? k < .5 ? 0 : k < .8 ? 1 : 5 : k < .3 ? 0 : k < .52 ? 1 : k < .72 ? 3 : k < .84 ? 2 : k < .93 ? 4 : 5;
        double cx = (perto ? alvo[0] : 0) + Math.sin(an) * r, cyy = perto ? alvo[1] + .5 + h(a, 4) * 2.4 : rs ? .4 + h(a, 4) * 2.2 : 3 + h(a, 4) * 28 * (longe ? 1.5 : 1),
                cz = (perto ? alvo[2] : 0) + Math.cos(an) * r;
        double dx = cp.x - cx, dy = cp.y - cyy, dz = cp.z - cz, ate = perto ? 1.5 : 9;
        if (dx * dx + dy * dy + dz * dz < ate * ate) {
            return;
        }
        // a cada salva quase todos seguem o mesmo rumo, os outros cruzam
        double sv = Math.floor((s - vi * u) / .58);
        boolean junto = h(a, 5) < .62 && !perto;
        double a2 = junto ? hh(sv, 61) * 6.283 + (h(a, 6) - .5) * .16 : h(a, 5) * 10, inc = junto ? (hh(sv, 62) - .5) * 1.7 + (h(a, 7) - .5) * .12 : (h(a, 6) - .5) * 1.8;
        double ex = Math.cos(a2), ey = rs ? (h(a, 6) - .5) * .1 : inc, ez = Math.sin(a2);
        double[] n = normal(ex, ey, ez);
        double h7 = h(a, 7), h8 = h(a, 8);
        double l = perto ? 1.3 + 2.6 * h7 : gr * (tp == 1 ? 14 + 30 * h7 : tp == 2 ? 5 + 9 * h7 : 4 + 18 * h7 * h7 + (rs ? 6 : 0));
        double w = perto ? (.018 + .03 * h8 * h8) * (tp == 1 ? .55 : 1) : gr * (tp == 1 ? .012 + .02 * h8 : tp == 2 ? .14 + .26 * h8 : .05 + .15 * h8 * h8 + (tp == 5 ? .05 : 0));
        double al = dx * n[0] + dy * n[1] + dz * n[2];
        if (!perto && Math.abs(al) < l + 3 && Math.sqrt(Math.max(0, dx * dx + dy * dy + dz * dz - al * al)) < 8 + 34 * w) {
            return;
        }
        if (tp != 3) {
            lamina(cx, cyy, cz, ex, ey, ez, l, w, u, tp, h(a, 11));
            return;
        }
        // um feixe: vários em paralelo
        double[] la = normal(n[1] * .47 - n[2] * .83, n[2] * .31 - n[0] * .47, n[0] * .83 - n[1] * .31);
        int quantas = 3 + (int) (h(a, 13) * 4);
        double of = 0;
        for (int j = 0; j < quantas; j++) {
            double q = (h(a, 14 + j) - .5) * l * .5;
            lamina(cx + la[0] * of + n[0] * q, cyy + la[1] * of + n[1] * q, cz + la[2] * of + n[2] * q, ex, ey, ez, l * (.45 + .6 * h(a, 20 + j)), w * (.4 + .9 * h(a, 26 + j)),
                    u * 1.12 - j * .035, 0, h(a, 11));
            of += .45 + 1.1 * h(a, 32 + j);
        }
    }

    private static double h(double a, double j) {
        return hh(a, j + 20);
    }

    // How far the camera is from a blade.
    private double longe(double x, double y, double z, double[] n, double l) {
        double dx = cp.x - x, dy = cp.y - y, dz = cp.z - z, al = Math.max(-l, Math.min(l, dx * n[0] + dy * n[1] + dz * n[2]));
        dx -= n[0] * al;
        dy -= n[1] * al;
        dz -= n[2] * al;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private void lamina(double x, double y, double z, double dx, double dy, double dz, double l, double w, double u, int tipo, double se) {
        if (nl >= LAMINAS || u <= 0 || u >= 1) {
            return;
        }
        int i = nl++;
        AC[i * 3] = (float) x;
        AC[i * 3 + 1] = (float) y;
        AC[i * 3 + 2] = (float) z;
        AB[i * 4] = (float) dx;
        AB[i * 4 + 1] = (float) dy;
        AB[i * 4 + 2] = (float) dz;
        AB[i * 4 + 3] = (float) l;
        AK[i * 4] = (float) w;
        AK[i * 4 + 1] = (float) u;
        AK[i * 4 + 3] = (float) se;
        AS[i * 2] = tipo;
        AS[i * 2 + 1] = (float) (se * 7.13 % 1);
    }

    // ---------- shapes ----------

    // A four-sided spindle along x; the shader gives it its width.
    private static Mesh fuso(int n) {
        float[] p = new float[(n + 1) * 12];
        int[] ix = new int[n * 24], k = {1, 0, 0, 1, -1, 0, 0, -1};
        int c = 0;
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j < 4; j++) {
                p[(i * 4 + j) * 3] = -1 + 2f * i / n;
                p[(i * 4 + j) * 3 + 1] = k[j * 2];
                p[(i * 4 + j) * 3 + 2] = k[j * 2 + 1];
                if (i < n) {
                    int a = i * 4 + j, b = i * 4 + (j + 1) % 4;
                    for (int q : new int[] {a, b, a + 4, b, b + 4, a + 4}) {
                        ix[c++] = q;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // Eight numbers of its own for each copy.
    private static Mesh sorteio(Mesh m, int n, int semente) {
        UltGl.Sorte r = new UltGl.Sorte(semente);
        for (int at : new int[] {3, 5}) {
            float[] a = new float[n * 4];
            for (int i = 0; i < a.length; i++) {
                a[i] = r.f();
            }
            m.each(at, 4, a);
        }
        return m;
    }

    private static Mesh grade(int a, int r) {
        float[] p = new float[(r + 1) * a * 3];
        int[] ix = new int[r * a * 6];
        int c = 0;
        for (int j = 0; j <= r; j++) {
            double raio = Math.pow(j / (double) r, 1.2);
            for (int i = 0; i < a; i++) {
                int at = j * a + i, b = j * a + (i + 1) % a;
                p[at * 3] = (float) (Math.cos(i / (double) a * 6.28318) * raio);
                p[at * 3 + 2] = (float) (Math.sin(i / (double) a * 6.28318) * raio);
                if (j < r) {
                    for (int q : new int[] {at, b, at + a, b, b + a, at + a}) {
                        ix[c++] = q;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    private static Mesh cortina(int a, int r) {
        float[] p = new float[(r + 1) * (a + 1) * 3];
        int[] ix = new int[r * a * 6];
        int c = 0;
        for (int j = 0; j <= r; j++) {
            for (int i = 0; i <= a; i++) {
                int at = j * (a + 1) + i;
                p[at * 3] = i / (float) a;
                p[at * 3 + 1] = j / (float) r;
                if (j < r && i < a) {
                    for (int q : new int[] {at, at + 1, at + a + 1, at + 1, at + a + 2, at + a + 1}) {
                        ix[c++] = q;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // A unit cube with a flat direction on each face.
    private static Mesh cubo() {
        float[] p = new float[72], n = new float[72];
        int[] ix = new int[36];
        int c = 0, q = 0;
        for (int e = 0; e < 3; e++) {
            for (int lado = -1; lado <= 1; lado += 2) {
                int base = c / 3;
                for (int k = 0; k < 4; k++) {
                    int i = k == 1 || k == 2 ? 1 : -1, j = k > 1 ? 1 : -1;
                    p[c + e] = lado * .5f;
                    p[c + (e + 1) % 3] = i * .5f;
                    p[c + (e + 2) % 3] = j * lado * .5f;
                    n[c + e] = lado;
                    c += 3;
                }
                for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                    ix[q++] = base + k;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n);
    }

    // The pillars of blocks (colunas(FECHA)), all in one mesh.
    private static Mesh colunas(int semente) {
        List<float[]> v = new ArrayList<>();
        UltGl.Sorte r = new UltGl.Sorte(semente);
        int[] cor = {0};
        for (int k = 0; k < PILARES; k++) {
            double w = FECHA[k][2], alto = FECHA[k][3], gi = (r.d() - .5) * .5;
            Vector3f y = new Vector3f((float) FECHA[k][4], 1, (float) FECHA[k][5]).normalize(), ex = vec(Math.cos(gi), 0, Math.sin(gi));
            ex.sub(new Vector3f(y).mul(ex.dot(y))).normalize();
            Vector3f[] e = {ex, y, new Vector3f(ex).cross(y)};
            double at = -1.2;
            while (at < alto) {
                double h = Math.min(w * (.35 + 1.15 * r.d()), alto - at + .05), f = .84 + .2 * r.d(), g = .84 + .2 * r.d();
                double a = (r.d() - .5) * .08 * w, b = (r.d() - .5) * .08 * w;
                caixa(v, cor, k, e, a, b, at, at + h, w * f, w * g, alto + 1.5 * w);
                if (r.d() < .6) {
                    double lado = r.d() < .5 ? -1 : 1, c = w * (.16 + .2 * r.d());
                    boolean l = r.d() < .5;
                    a = lado * w * .5;
                    b = (r.d() - .5) * w * .7;
                    double y0 = at + h * r.d() * .5, y1 = y0 + h * (.25 + .5 * r.d());
                    caixa(v, cor, k, e, l ? a : b, l ? b : a, y0, y1, c, c * (.7 + .7 * r.d()), alto + 1.5 * w);
                }
                at += h;
            }
            // topo quebrado: cada lasca com altura própria
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (r.d() < .78) {
                        double h = r.d();
                        caixa(v, cor, k, e, (i - 1) * w * .29, (j - 1) * w * .29, alto - .05, alto + w * (.12 + 1.1 * h * r.d()), w * .28, w * .28, alto + 1.5 * w);
                    }
                }
            }
        }
        int n = v.size();
        float[] p = new float[n * 3], no = new float[n * 3], q = new float[n * 3], ta = new float[n * 2], ei = new float[n * 4], id = new float[n];
        int[] ix = new int[n / 4 * 6];
        for (int i = 0; i < n; i++) {
            float[] a = v.get(i);
            System.arraycopy(a, 0, p, i * 3, 3);
            System.arraycopy(a, 3, no, i * 3, 3);
            System.arraycopy(a, 6, q, i * 3, 3);
            System.arraycopy(a, 9, ta, i * 2, 2);
            System.arraycopy(a, 11, ei, i * 4, 4);
            id[i] = a[15];
        }
        for (int i = 0; i < n / 4; i++) {
            int[] f = {0, 1, 2, 0, 2, 3};
            for (int j = 0; j < 6; j++) {
                ix[i * 6 + j] = i * 4 + f[j];
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, no).data(2, 2, ta).data(3, 4, ei).data(5, 3, q).data(6, 1, id);
    }

    // One block of a pillar k: five faces (nobody sees the bottom), four corners each of 16 numbers.
    private static void caixa(List<float[]> v, int[] cor, int k, Vector3f[] e, double a, double b, double h0, double h1, double wx, double wz, double total) {
        cor[0]++;
        double[] c = {a, (h0 + h1) / 2, b}, m = {wx / 2, (h1 - h0) / 2, wz / 2};
        for (int f = 0; f < 3; f++) {
            for (int s = f == 1 ? 1 : -1; s <= 1; s += 2) {
                // along the pillar goes last: the brush runs down it
                int u = f == 1 ? 0 : f == 0 ? 2 : 0, t = f == 1 ? 2 : 1;
                for (int n = 0; n < 4; n++) {
                    int i = n == 1 || n == 2 ? 1 : -1, j = n > 1 ? 1 : -1;
                    double[] of = new double[3];
                    of[f] = s * m[f];
                    of[u] = i * m[u];
                    of[t] = j * m[t];
                    Vector3f p = vec(FECHA[k][0], 0, FECHA[k][1]);
                    for (int g = 0; g < 3; g++) {
                        p.fma((float) (c[g] + of[g]), e[g]);
                    }
                    v.add(new float[] {p.x, p.y, p.z, e[f].x * s, e[f].y * s, e[f].z * s, (float) ((i + 1) * m[u]), (float) ((j + 1) * m[t]), cor[0], (float) (2 * m[u]), (float) (2 * m[t]),
                            e[1].x, e[1].y, e[1].z, (float) total, k});
                }
            }
        }
    }

    // ---------- small tools ----------

    // The preview's M.hash.
    private static double hh(double a, double b) {
        double q = Math.sin((a * 1.37 + 5) * 127.1 + (b * 2.11 + 3) * 311.7 + 7 * 74.7) * 43758.5453;
        return q - Math.floor(q);
    }

    private static double[] normal(double x, double y, double z) {
        double l = Math.max(1.0e-9, Math.sqrt(x * x + y * y + z * z));
        return new double[] {x / l, y / l, z / l};
    }

    private static Vector3f vec(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    private static float cl(double x) {
        return (float) Math.max(0, Math.min(1, x));
    }

    private static float su(double x) {
        return UltAto.su((float) x);
    }

    private static float freia(double u, double p) {
        return (float) (1 - Math.pow(1 - cl(u), p));
    }

    private static float pulso(double t, double a, double b, double s) {
        return su((t - a) / s) * (1 - su((t - b) / s));
    }
}
