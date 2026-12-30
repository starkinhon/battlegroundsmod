// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.BRACO_D;
import static com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.CABECA;
import static com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.CIMA;
import static com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.TRONCO;
import static com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.cl;
import static com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.eo;
import static com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.ha;
import static com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.mx;
import static com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.su;
import static java.lang.Math.PI;
import static java.lang.Math.cos;
import static java.lang.Math.exp;
import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.lang.Math.sin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.Cabo;
import com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.Casca;
import com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.Gota;
import com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.Jorro;
import com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.Lamina;
import com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.Mao;
import com.starkinhon.battlegroundsmod.client.fx.ult.MakimaKit.Poca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.makima.MkNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Makima's twelve moves as in the approved page (forja/makima-remake): the server's messages (MkNet) start each one, and it plays on
// its own clock with the pieces of MakimaKit. Where this can't run (low quality, shader packs) MakimaFx draws the old look.
public final class MakimaPele {
    private static final int VERMELHO = 0xFF2924;
    private static final float[] LUZ_FERRO = {1, .42f, .36f}, LUZ_AZUL = {.50f, .72f, 1};
    private static final double VISTA = 48;

    private MakimaPele() {
    }

    // ---------- one move ----------

    private abstract static class Cena {
        final double t0 = MakimaKit.t;
        int dono = -1;
        private int feitos;

        // One frame of it, q seconds in. False = over.
        abstract boolean quadro(double q);

        void lente(Lente c, double q) {
        }

        // True once, when its clock goes past that moment.
        boolean passou(int qual, double q, double em) {
            if (q < em || (feitos & 1 << qual) != 0) {
                return false;
            }
            feitos |= 1 << qual;
            return true;
        }
    }

    // Her place and the way to somebody: x to her left, y up, z towards them (the page's axes).
    private record Eixo(Vec3 o, Vec3 f, Vec3 l) {
        static Eixo de(Vec3 a, Vec3 b, Vec3 seNada) {
            Vec3 f = new Vec3(b.x - a.x, 0, b.z - a.z);
            f = f.lengthSqr() < 1e-3 ? new Vec3(seNada.x, 0, seNada.z) : f;
            f = f.lengthSqr() < 1e-3 ? new Vec3(0, 0, 1) : f.normalize();
            return new Eixo(a, f, new Vec3(f.z, 0, -f.x));
        }

        Vec3 v(double x, double y, double z) {
            return new Vec3(l.x * x + f.x * z, y, l.z * x + f.z * z);
        }

        Vec3 em(double x, double y, double z) {
            return o.add(v(x, y, z));
        }

        Eixo ali(Vec3 p) {
            return new Eixo(p, f, l);
        }
    }

    private static final List<Cena> CENAS = new ArrayList<>();
    private static final Map<Integer, Trela> TRELAS = new HashMap<>();
    private static final Map<Integer, Preso> PRESOS = new HashMap<>();
    private static final Map<Integer, Fio> FIOS = new HashMap<>();
    private static final Map<Integer, Olhar> OLHARES = new HashMap<>();
    private static final Map<Integer, Sombra> SOMBRAS = new HashMap<>();
    private static final Map<Integer, Anel> ANEIS = new HashMap<>();
    private static final Map<Long, Rato> RATOS = new HashMap<>();
    // her rings in someone's eyes: {since, until}
    private static final Map<Integer, double[]> CARAS = new HashMap<>();
    // when a body began to rise, when it was crushed flat
    private static final Map<Integer, Double> SOBE = new HashMap<>(), ESMAGADO = new HashMap<>(), CORTADO = new HashMap<>();

    private record Cinza(double t0, double dura, double k, Vec3 onde) {
    }

    private record Onda(double t0, Vec3 p, double raio, double forca, double dura) {
    }

    // A splash some move already draws: what else the server says about it is not drawn twice.
    private record Coberto(Vec3 p, double raio, double ate) {
    }

    private static final List<Cinza> CINZAS = new ArrayList<>();
    private static final List<Onda> ONDAS = new ArrayList<>();
    private static final List<Coberto> COBERTOS = new ArrayList<>();
    private static double visao;
    private static double miraDe = -99, miraAte = -99, tiroEm = -99, visaoDe = -99, visaoAte = -99, escolhidoEm = -99, escuro, ultimo = -99, pancada = -99;
    private static int visaoDono = -1, escolhido = -1, semente = 7;
    private static Vec3 foco = Vec3.ZERO;

    // The light of this frame, kept for the pass that runs before the pieces of the next.
    private static LuaPele.Luz luz;

    public static boolean on() {
        return UltCena.on();
    }

    public static boolean active() {
        return !CENAS.isEmpty() || !TRELAS.isEmpty() || !PRESOS.isEmpty() || !FIOS.isEmpty() || !OLHARES.isEmpty() || !SOMBRAS.isEmpty() || !ANEIS.isEmpty() || !RATOS.isEmpty() || !CARAS.isEmpty()
                || !CINZAS.isEmpty() || !ONDAS.isEmpty() || visao > .01 || escuro > .01 || MakimaKit.vivo();
    }

    public static void clear() {
        CENAS.clear();
        TRELAS.clear();
        PRESOS.clear();
        FIOS.clear();
        OLHARES.clear();
        SOMBRAS.clear();
        ANEIS.clear();
        RATOS.clear();
        CARAS.clear();
        SOBE.clear();
        ESMAGADO.clear();
        CORTADO.clear();
        CINZAS.clear();
        ONDAS.clear();
        COBERTOS.clear();
        escuro = visao = 0;
        miraAte = visaoAte = -99;
        luz = null;
        MakimaKit.limpa();
    }

    // How far she is seeing through her rats, 0 to 1 (MakimaFx keeps the time).
    public static void visao(double k) {
        visao = k;
    }

    public static LuaPele.Luz luz() {
        return luz;
    }

    // Where the bodies' bones are read (BattlegroundsModClient.onAddLayers).
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void ossos(LivingEntityRenderer renderer) {
        MakimaKit.ossos(renderer);
    }

    // ---------- shared by the moves ----------

    private static boolean perto(Vec3 p) {
        return MakimaKit.cam.distanceToSqr(p) < VISTA * VISTA;
    }

    // The page's impact frames: b black and white, i the same turned over, c in red. One tick each.
    private static void quadros(String s, Vec3 p, double borra, int vida) {
        if (MakimaKit.t - ultimo < .12 || !perto(p)) {
            return;
        }
        ultimo = MakimaKit.t;
        int[] m = new int[s.length()];
        for (int i = 0; i < m.length; i++) {
            m[i] = s.charAt(i) == 'b' ? 23 : s.charAt(i) == 'i' ? 24 : 1;
        }
        ScreenFx.impactFrame(m, 1, VERMELHO, p, 0);
        if (borra > 0) {
            ScreenFx.radialBlur(p, (float) borra, vida);
        }
    }

    private static void onda(Vec3 p, double raio, double forca, double dura) {
        ONDAS.add(new Onda(MakimaKit.t, p, raio, forca, dura));
    }

    // Several bodies hit at once shake the camera once.
    private static void treme(Vec3 p, double k, double solta) {
        if (MakimaKit.t - pancada > .06) {
            pancada = MakimaKit.t;
            Tinta.treme(p, k, solta);
        }
    }

    private static void cobre(Vec3 p, double raio, double dura) {
        COBERTOS.add(new Coberto(p, raio, MakimaKit.t + dura));
    }

    private static boolean coberto(Vec3 p) {
        for (Coberto c : COBERTOS) {
            if (MakimaKit.t < c.ate && c.p.distanceToSqr(p) < c.raio * c.raio) {
                return true;
            }
        }
        return false;
    }

    private static void acende(Vec3 p, float[] cor, double k, double alc) {
        if (k > MakimaKit.luz) {
            MakimaKit.bola = p;
            MakimaKit.corL = cor;
            MakimaKit.luz = (float) k;
            MakimaKit.alc = (float) alc;
        }
    }

    private static Sorte dado() {
        return new Sorte(semente = semente * 31 + 17);
    }

    private static boolean morto(int id) {
        Entity e = MakimaKit.ente(id);
        return e == null || e instanceof LivingEntity l && l.isDeadOrDying();
    }

    private static Vec3 frente(int id) {
        Entity e = MakimaKit.ente(id);
        return e == null ? new Vec3(0, 0, 1) : Vec3.directionFromRotation(0, e.getViewYRot(MakimaKit.parcial));
    }

    // Her right hand: the fingers of the body as it is drawn, or where the first person shows it.
    private static Vector3f mao(Corpo d, double y) {
        Entity e = MakimaKit.ente(d.id);
        if (MakimaKit.euDeDentro(e)) {
            Vec3 olha = e.getViewVector(MakimaKit.parcial);
            Vec3 dir = Vec3.directionFromRotation(0, e.getViewYRot(MakimaKit.parcial) + 90);
            return MakimaKit.rel(e.getEyePosition(MakimaKit.parcial).add(0, -.32, 0).add(dir.scale(.34)).add(olha.scale(.75)));
        }
        return d.em(BRACO_D, -.5, y, 0);
    }

    // Enough links for a path that long, always from the same list so they don't change on the way.
    private static float[] elos(int sem, double comp, double esc) {
        return MakimaKit.elos(sem, Mth.clamp((int) Math.ceil((comp + 2) / 12) * 12, 12, 96), esc);
    }

    private static void corrente(int sem, double esc, List<Vector3f> pt, double vis, Jeito o) {
        MakimaKit.corrente(elos(sem, MakimaKit.comp(pt), esc), pt, vis, o);
    }

    // ---------- the messages ----------

    // True: this look takes care of it, and the old one doesn't need to know.
    public static boolean recebe(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        if (!on()) {
            return false;
        }
        MakimaKit.t = Tinta.agora();
        double t = MakimaKit.t;
        LocalPlayer eu = Minecraft.getInstance().player;
        switch (kind) {
            case MkNet.EYES -> {
                if (b == 1) {
                    if (a <= 0) {
                        CARAS.remove(id);
                    } else {
                        double[] e = CARAS.get(id);
                        CARAS.put(id, new double[] {e != null && e[1] > t ? e[0] : t, max(t + a / 20, e == null ? 0 : e[1])});
                    }
                    for (Cena x : CENAS) {
                        if (x instanceof Fala f && f.alvo == id) {
                            f.obedeceu = a > 0;
                        }
                    }
                } else if (eu != null && id == eu.getId() && a == 40) {
                    miraDe = miraAte > t ? miraDe : t;
                    miraAte = t + 1.2;
                }
            }
            case MkNet.BANG -> bang(id, pos, dir, a > 1, (int) b, (int) c);
            case MkNet.IMPACT -> {
                if (a == 1) {
                    quadros("bic", pos, .5, 6);
                } else if (a == 0) {
                    quadros(b == 1 ? "bi" : "b", pos, b == 1 ? .4 : 0, 5);
                } else if (!coberto(pos)) {
                    quadros(a == 2 ? "bic" : "b", pos, .3, 5);
                }
            }
            case MkNet.MARK -> {
                if (b == 1) {
                    if (!SOMBRAS.containsKey(id)) {
                        SOMBRAS.put(id, new Sombra(id, (int) c, a / 20));
                    }
                } else {
                    OLHARES.put(id, new Olhar(id, a / 20));
                }
            }
            case MkNet.X_CHAIN -> {
                Fio f = FIOS.get(id);
                if (c == 1) {
                    if (f != null && f.solta > t - f.t0) {
                        f.solta = t - f.t0;
                    }
                } else {
                    FIOS.put(id, new Fio(id, (int) dir.x, pos, a / 20));
                }
            }
            case MkNet.ORDER -> {
                Fala f = new Fala(id, (int) dir.x, (int) a, (b - 11) / 20);
                CENAS.add(f);
            }
            case MkNet.V_CHAINS -> {
                Preso p = PRESOS.get(id);
                if (c == 0) {
                    PRESOS.put(id, new Preso(id, (int) a, (int) b));
                } else if (p != null && c == 1) {
                    p.morram = t - p.t0;
                } else if (p != null) {
                    p.volta = min(p.volta, t - p.t0);
                }
            }
            case MkNet.LEASH -> {
                Trela l = TRELAS.get(id);
                if (l == null) {
                    TRELAS.put(id, l = new Trela(id, SOBE.getOrDefault(id, t - c / 20)));
                }
                l.dono = (int) a;
                l.alma = b == 1;
                l.visto = t;
                return false;
            }
            case MkNet.PULSE -> {
                Trela l = TRELAS.get(id);
                if (l != null) {
                    l.pulso = t;
                }
                if (b == 1) {
                    nomes(id, (int) a);
                }
            }
            case MkNet.SINK -> {
                if (a >= 1) {
                    SOBE.put(id, t);
                    if (b > 10) {
                        boolean alma = c == 1;
                        espirra(pos, alma ? 60 : 34, alma ? .10 : .085, alma ? 1.4 : .9, alma ? 5.5 : 4.2, alma ? .6 : .5);
                    }
                }
                return false;
            }
            case MkNet.CRUSH -> {
                Sombra s = SOMBRAS.get(id);
                if (s == null) {
                    SOMBRAS.put(id, s = new Sombra(id, -1, 4));
                }
                s.bate((int) a, pos);
                return false;
            }
            case MkNet.COLUMN -> {
                if (TRELAS.containsKey(id)) {
                    estrela(id, pos);
                }
            }
            case MkNet.GRAY -> CINZAS.add(new Cinza(t, a / 20, min(1, b * 1.07), pos));
            case MkNet.POOL -> poco(id, pos, a, b / 20, c == 1);
            case MkNet.DUST -> poeira(id, pos, a);
            case MkNet.MIST -> nevoa(pos, dir, (int) a);
            case MkNet.BITS -> {
                if (c >= 1 && !coberto(pos)) {
                    estouro(pos, dir, 120, 9, false);
                }
            }
            case MkNet.STORE -> CENAS.add(new Guarda(id, (int) a, pos));
            case MkNet.RATS_FLEE -> {
                CENAS.add(new Torre(id, pos, false));
                foge(id);
            }
            case MkNet.RAT -> rato(id, pos, b, (int) c);
            case MkNet.RAT_VISION -> {
                if (a <= 0) {
                    visaoAte = min(visaoAte, t);
                } else {
                    visaoDe = visaoAte < t ? t : visaoDe;
                    visaoAte = t + a / 20;
                    visaoDono = id;
                    escolhido = (int) b;
                    escolhidoEm = b >= 0 ? t : escolhidoEm;
                }
                return false;
            }
            case MkNet.DRIP -> CENAS.add(new Sangra(id, a / 20));
            case MkNet.SOUL_KILL -> CENAS.add(new Execucao(id, (int) dir.x));
            case MkNet.MEND -> {
                return false;
            }
            default -> {
                // the cracks, the shells and the voice of the old look
            }
        }
        return true;
    }

    // ---------- Bang ----------

    private static void bang(int dono, Vec3 ponta, Vec3 dir, boolean forte, int i, int alvo) {
        double L = dir.length();
        if (L < .5) {
            return;
        }
        Corpo d0 = MakimaKit.corpo(dono);
        Vec3 em = ponta.add(dir), de = d0 == null ? ponta : MakimaKit.abs(mao(d0, -11.5));
        if (de.distanceToSqr(ponta) > 2.5) {
            de = ponta;
        }
        Vec3 d = em.subtract(de).normalize(), atras = d.scale(-1);
        L = em.distanceTo(de);
        double f = forte ? 1.7 : 1;
        if (Minecraft.getInstance().player != null && dono == Minecraft.getInstance().player.getId()) {
            tiroEm = MakimaKit.t;
            miraAte = -99;
        }
        MakimaKit.ar(new Casca(de, d, .42, 20, 96, 0, .30).anda(.3, 1).op(.9));
        for (int k = 0; k < 4; k++) {
            MakimaKit.ar(new Casca(de.add(d.scale(L * (.16 + .20 * k))), d, .42 + .16 * k, 66, 100, .012 * (k + 1), .30 + .04 * k).anda(.5, 1).op(.62));
        }
        onda(de, 1.5, .8, .3);
        Eixo x = Eixo.de(de, em, d);
        // the one it hit: the message says who, or nobody when the shot went to the air
        if (alvo < 0) {
            Eixo no = x.ali(de.add(d.scale(min(L, 6))));
            MakimaKit.letra("BANG!", no.em(1.4, 1.3, 0), 1.2, 0, 1.0, -.12);
            Olhar.fecha(em);
            return;
        }
        Corpo b = MakimaKit.corpo(alvo);
        double alto = b == null ? 1.8 : b.alto;
        Vec3 pes = b == null ? em.add(0, -1.25, 0) : b.pes();
        cobre(em, 4, .3);
        MakimaKit.ar(new Casca(em.add(d.scale(-.1)), atras, 1.5 * f, 28, 112, 0, .42).anda(0, .75));
        MakimaKit.ar(new Casca(em.add(d.scale(.2)), d, 1.25 * f, 34, 82, .02, .5).anda(.8, 1.5).op(1.15).vermelha());
        Sorte r = dado();
        List<Gota> g = new Jorro(em.add(d.scale(.25)), d.add(0, .12, 0), .34, 3, 19).tam(.13, .3).gotas(r, forte ? 340 : 190);
        g.addAll(new Jorro(em.add(d.scale(-.2)), atras, .7, 1.5, 6).tam(.09, .3).gotas(r, forte ? 60 : 34));
        MakimaKit.jato(em.add(d.scale(.3)), d.add(0, .1, 0), forte ? 2.2 : 1.75, 0);
        boolean trava = Olhar.fecha(em);
        if (forte) {
            g.addAll(new Jorro(em, x.v(0, .35, .25), 1, 2, 15).tam(.17, .7).sobe(4).gotas(r, 620));
            List<Gota> pd = new Jorro(em, x.v(0, .7, .2), 1, 3, 12).tam(.30, .8).sobe(4).gotas(r, 70);
            for (int k = 0; k < pd.size(); k++) {
                pd.get(k).cor = CARNE[k % CARNE.length];
                pd.get(k).g = .10 + .20 * r.d();
            }
            g.addAll(pd);
            MakimaKit.ar(new Casca(em, CIMA, 3.3, 4, 176, 0, .5).op(.9));
            MakimaKit.ar(new Casca(em, CIMA, 2.1, 4, 176, .03, .62).op(1.2).vermelha());
            MakimaKit.jato(pes.add(0, .7, 0), CIMA, 1.7, .02);
            mancha(pes, 2.1, .15, 1.4, 6);
            Tinta.anel(pes, 1.1, 6, 1);
            MakimaKit.letra("BANG!", x.ali(pes).em(.2, alto + 2.5, -1.6), 2.3, 0, 1.3, .10);
            treme(em, .38, 5);
            onda(em, 8, .85, .28);
        } else {
            Tinta.anel(pes.add(x.f.scale(.4)), .95, 4.2, .8);
            if (trava) {
                MakimaKit.letra("BANG!", x.ali(pes).em(i % 2 == 0 ? -1.0 : 1.2, alto + 1.2, -1), 1.15, 0, .75, i % 2 == 0 ? -.14 : .10);
            } else {
                MakimaKit.letra("BANG!", x.ali(pes).em(1.7, alto + 1.2, -1), 1.5, 0, 1.15, -.12);
            }
            treme(em, trava ? .15 : .20, trava ? 9 : 7);
            onda(em, trava ? 3.4 : 4.6, .9, .3);
        }
        MakimaKit.sangue(g, em, forte ? 5 : 4, i * 3 + 3);
    }

    private static final float[][] CARNE = {{.55f, .40f, .32f}, {.26f, .23f, .25f}, {.16f, .17f, .24f}, {.96f, .74f, .55f}, {.07f, .06f, .07f}, {.62f, .025f, .035f}};

    // The ring eye over whoever she locked: it opens, tightens and shuts with the shot.
    private static final class Olhar extends Cena {
        final int alvo;
        final double dura;
        double tiro = -1;

        Olhar(int alvo, double dura) {
            this.alvo = alvo;
            this.dura = dura;
        }

        // Shuts the one over that place; was there one?
        static boolean fecha(Vec3 p) {
            Olhar melhor = null;
            double d = 9;
            for (Olhar o : OLHARES.values()) {
                Corpo b = MakimaKit.corpo(o.alvo);
                double e = b == null ? 99 : b.pes().add(0, b.alto * .6, 0).distanceToSqr(p);
                if (o.tiro < 0 && e < d) {
                    d = e;
                    melhor = o;
                }
            }
            if (melhor != null) {
                melhor.tiro = MakimaKit.t - melhor.t0;
            }
            // the ones she let go of without a shot shut soon after
            for (Olhar o : OLHARES.values()) {
                if (o.tiro < 0) {
                    o.espera = MakimaKit.t - o.t0 + .6;
                }
            }
            return melhor != null;
        }

        double espera = 99;

        @Override
        boolean quadro(double q) {
            Corpo b = MakimaKit.corpo(alvo);
            if (tiro < 0 && (q > dura || q > espera || morto(alvo))) {
                tiro = q;
            }
            if (b == null || tiro >= 0 && q > tiro + .1) {
                return false;
            }
            double ab = eo(q / .22) * (1 - (tiro < 0 ? 0 : su((q - tiro) / .09)));
            MakimaKit.olho(b.pes().add(0, b.alto + 1.15 + .05 * sin(MakimaKit.t * 2 + alvo), 0), .62 + .14 * exp(-q * 9), ab, .42 * su((q - .1) / .8), ha(alvo % 97 + .7), 1, false);
            return true;
        }
    }

    // ---------- Corrente ----------

    private static final class Fio extends Cena {
        static final double SAI = .28, CHEGA = .75, APERTA = 1.3, VOLTA = .95;
        final int alvo;
        final Vec3 fim;
        double solta;
        private final Sorte r = dado();
        private int puxadas;

        Fio(int dono, int alvo, Vec3 fim, double segura) {
            this.dono = dono;
            this.alvo = alvo;
            this.fim = fim;
            solta = segura;
        }

        @Override
        boolean quadro(double q) {
            Corpo d = MakimaKit.corpo(dono), a = alvo < 0 ? null : MakimaKit.corpo(alvo);
            double vv = q - solta, t = MakimaKit.t;
            if (d == null || vv > .12 + VOLTA) {
                return false;
            }
            if (alvo >= 0 && vv < 0 && q > CHEGA && morto(alvo)) {
                solta = q;
                vv = 0;
            }
            if (q < SAI) {
                return true;
            }
            boolean pegou = a != null && solta > APERTA - .05;
            double vai = cl((q - SAI) / (CHEGA - SAI)), cal = 1 - su((q - CHEGA + .05) / .35), ten = pegou ? su((q - APERTA + .12) / .14) * (1 - su(vv / .2)) : 0;
            List<Vector3f> wr = new ArrayList<>();
            if (a != null) {
                MakimaKit.enrola(wr, a.osso(TRONCO), 9.1, 4.1, PI / 2, 2.55, -2.6, -9.2);
            } else {
                wr.add(MakimaKit.rel(fim));
            }
            List<Vector3f> pt = new Cabo().n(34).bate(.75 * cal * (.35 + .65 * vai) + (vv > 0 ? .35 * su(vv / .3) : 0), 10, t * 17).cai(.55 * (1 - ten) * (1 - cal * .7) + .05).de(mao(d, -9.6), wr.get(0));
            double La = MakimaKit.comp(pt);
            pt.addAll(wr.subList(1, wr.size()));
            double Lt = MakimaKit.comp(pt), vis = q < CHEGA ? La * vai : mx(La, Lt, su((q - CHEGA) / (APERTA - CHEGA - .06)));
            if (vv > .12) {
                vis = min(vis, Lt * (1 - UltAto.lento((float) ((vv - .12) / VOLTA))));
            }
            double onda = Double.NaN;
            if (pegou && q > APERTA + .35 && q < solta - .1) {
                int n = (int) ((q - APERTA - .35) / .62);
                double k = q - APERTA - .35 - n * .62;
                if (k < .6) {
                    onda = mx(Lt * .98, 0, su(k / .58) * .5 + k / .58 * .5);
                }
                if (n >= puxadas) {
                    puxadas = n + 1;
                    MakimaKit.pinga(new Jorro(a.pes().add(0, 1, 0), new Vec3(0, -.4, 0), 1, .4, 1.4).quando(0, .3).tam(.07, .6).gotas(r, 5));
                }
            }
            corrente(4, 1.12, pt, vis, new Jeito().calor(.14 + .20 * ten + (pegou && q > APERTA ? .9 * exp(-(q - APERTA) * 5) : 0)).onda(onda, .42));
            if (a == null) {
                return true;
            }
            Vec3 peito = a.pes().add(0, a.alto * .67, 0);
            if (passou(0, q, CHEGA)) {
                treme(peito, .06, 10);
            }
            if (!pegou) {
                return true;
            }
            if (q > APERTA - .16 && vv < .3) {
                MakimaKit.pescoco(a, max(1 - su((q - APERTA + .14) / .13), su(vv / .14)) * .9, .35 + 1.1 * exp(-max(0, q - APERTA) * 4));
            }
            if (passou(1, q, APERTA)) {
                MakimaKit.ar(new Casca(peito, CIMA, 1.25, 62, 100, 0, .34).op(.8));
                MakimaKit.sangue(new Jorro(peito, new Vec3(0, .3, 0), 1, 1.4, 4.5).tam(.075, .3).gotas(r, 26), peito, 4.3, 1);
                Tinta.anel(a.pes(), .8, 2.3, .6);
                onda(peito, 2.6, .55, .25);
                quadros("b", peito, 0, 0);
                treme(peito, .13, 8);
            }
            acende(peito.add(0, .2, 0), LUZ_FERRO, .22 * su((q - APERTA) / .1) * (1 - su((vv + .3) / .3)), 2.6);
            return true;
        }

        @Override
        void lente(Lente c, double q) {
            if (alvo >= 0) {
                double k = su((q - APERTA) / .3) * (1 - su((q - solta) / .5));
                c.d -= (float) (.4 * k);
                c.fov -= (float) (5 * k);
            }
        }
    }

    // ---------- the four words ----------

    private static final class Fala extends Cena {
        static final double BATE = .2;
        final int alvo, tipo;
        final double fim;
        boolean obedeceu;
        private double morreu = -1;
        private Eixo x;
        private final Vec3[] furos = new Vec3[4];
        private Vec3 onde = Vec3.ZERO;

        Fala(int dono, int alvo, int tipo, double dura) {
            this.dono = dono;
            this.alvo = alvo;
            this.tipo = tipo;
            fim = dura + .3;
        }

        @Override
        boolean quadro(double q) {
            Corpo d = MakimaKit.corpo(dono), a = MakimaKit.corpo(alvo);
            double t = MakimaKit.t;
            if (d == null || a == null || q > fim + 1.5 || q > .5 && !obedeceu) {
                return false;
            }
            if (x == null || tipo == 0) {
                x = Eixo.de(d.pes(), a.pes(), frente(dono));
            }
            if (passou(0, q, 0)) {
                onde = a.pes();
                Entity eu = MakimaKit.ente(dono);
                Vec3 boca = MakimaKit.euDeDentro(eu) ? eu.getEyePosition().add(eu.getLookAngle().scale(.5)).add(0, -.2, 0) : MakimaKit.abs(d.em(CABECA, 0, 1, 6)),
                        v = a.pes().add(0, a.alto * .83, 0).subtract(boca).normalize();
                for (int i = 0; i < 3; i++) {
                    MakimaKit.ar(new Casca(boca.add(v.scale(.2 + .1 * i)), v, .5 + .42 * i, 56, 98, .055 * i, .34 + .05 * i).anda(4 + 2 * i, .5).op(.8 - .18 * i));
                }
                if (tipo == 1) {
                    double[][] b = {{-1.5, -.8}, {1.5, -.8}, {-1.3, 1.0}, {1.3, 1.0}};
                    for (int i = 0; i < 4; i++) {
                        Vec3 p = x.ali(onde).em(b[i][0], 0, b[i][1]);
                        float y = MakimaKit.chao(p.x, p.z, p.y + .4);
                        furos[i] = new Vec3(p.x, y < -900 || Math.abs(y - p.y) > 1.6 ? p.y : y, p.z);
                        Poca f = new Poca(furos[i], .42, true, .2 + i * .17, fim, k -> su((k + .02) / .12) * (1 - su((k - fim + .35) / .3)));
                        f.anda = -.5;
                        f.aceso = k -> .25;
                        MakimaKit.poca(f);
                    }
                }
            }
            if (passou(1, q, BATE)) {
                onda(a.pes().add(0, a.alto * .9, 0), 2, .5, .2);
                treme(a.pes(), .05, 9);
            }
            if (morreu < 0 && tipo != 3 && q > BATE && morto(alvo)) {
                morreu = q;
            }
            double sai = max(su((q - fim + .7) / .4), morreu < 0 ? 0 : su((q - morreu) / .35)), p = max(0, q - BATE);
            if (q < BATE - .1 && tipo != 0 || sai >= 1 && tipo != 3) {
                return sai < 1;
            }
            return switch (tipo) {
                case 0 -> venha(q, p, sai, d, a, t);
                case 1 -> ajoelhe(q, p, sai, a, t);
                case 2 -> au(q, p, sai, a);
                default -> morra(q, p, a, t);
            };
        }

        // The collar shuts and the chain, out of her back and past her side, pulls them in link by link.
        private boolean venha(double q, double p, double sai, Corpo d, Corpo a, double t) {
            double chega = BATE + 3.2, L;
            double px = d.alto / 1.8;
            List<Vector3f> pt = new Cabo().n(8).cai(.08).de(d.costas(), MakimaKit.rel(x.em(.62 * px, 1.15 * px, .1)));
            List<Vector3f> dois = new Cabo().n(26).cai(.10 + .22 * su((q - chega) / .3)).bate(.10 * exp(-p * 2), 8, t * 14).de(pt.getLast(), a.garganta());
            pt.addAll(dois.subList(1, dois.size()));
            L = MakimaKit.comp(pt);
            corrente(21, .92, pt, L * su(q / BATE) * (1 - sai), new Jeito().calor(.16 + .26 * exp(-p * 4)));
            if (q > BATE - .02) {
                MakimaKit.pescoco(a, max(1 - su((p + .02) / .12), sai) * .9, .22 + .45 * exp(-p * 5));
            }
            if (sai <= 0 && passou(2, q, chega)) {
                MakimaKit.ar(new Casca(a.pes().add(0, .3, 0), CIMA, .9, 62, 98, 0, .35).op(.7));
                Tinta.anel(a.pes(), .8, 1.8, .55);
                treme(a.pes(), .07, 9);
            }
            return true;
        }

        // Four wells open and their chains tear the body down by the neck and the wrists.
        private boolean ajoelhe(double q, double p, double sai, Corpo a, double t) {
            double cai = BATE + .1, vai = eo((p + .1) / .12, 2), hit = q > cai ? exp(-(q - cai) * 5) : 0, cal = .16 + .6 * hit;
            Vector3f n = new Vector3f(a.nuca()).lerp(a.garganta(), .5f), l = x.l.toVector3f(), e = a.pulso(1), r = a.pulso(-1);
            // each wrist by the chain on its own side, whichever way they look
            boolean troca = new Vector3f(e).sub(r).dot(l) > 0;
            Vector3f[] pe = {new Vector3f(n).fma(-.27f, l), new Vector3f(n).fma(.27f, l), troca ? r : e, troca ? e : r};
            for (int i = 0; i < 4 && furos[0] != null; i++) {
                Vec3 f = furos[i], fora = f.subtract(a.pes());
                List<Vector3f> pt = new Cabo().n(14).cai(.02).bate(.05 * hit, 12, t * 60).arco(fora.x * .25, q > cai ? 0 : .5, fora.z * .25).de(MakimaKit.rel(f.add(0, -.25, 0)), pe[i]);
                corrente(40 + i, .95, pt, MakimaKit.comp(pt) * vai * (1 - sai), new Jeito().calor(cal));
            }
            if (q > BATE - .02 && sai < .95) {
                double ab = max(1 - su((p + .02) / .08), sai * 1.2) * .9;
                MakimaKit.pescoco(a, ab, cal * 1.1);
                MakimaKit.punho(a, 1, ab, cal);
                MakimaKit.punho(a, -1, ab, cal);
            }
            if (passou(2, q, cai)) {
                MakimaKit.rente(a.pes(), 1.7, 0, .42, .9);
                Tinta.anel(a.pes(), 1, 3.2, .7);
                cobre(a.pes(), 3, .3);
                treme(a.pes(), .15, 7);
                quadros("b", a.pes().add(0, 1, 0), 0, 0);
            }
            return true;
        }

        // Only the collar, and what is left of the leash hanging from it.
        private boolean au(double q, double p, double sai, Corpo a) {
            double late = BATE + .55, pu = q > late ? exp(-(q - late) * 7) : 0;
            if (passou(3, q, BATE + .25)) {
                MakimaKit.rente(a.pes(), .9, 0, .32, .6);
                Tinta.anel(a.pes(), .7, 1.8, .5);
            }
            if (sai <= 0 && passou(2, q, late)) {
                MakimaKit.letra("AU!", x.ali(a.pes()).em(.75, 1.45, -.6), .62, 0, 1, .12);
                treme(a.pes(), .03, 9);
            }
            if (q < BATE) {
                return true;
            }
            MakimaKit.pescoco(a, max(1 - su(p / .14), sai) * .9, .12 + .4 * exp(-p * 5));
            Vector3f g = a.garganta();
            double b = .22 * exp(-p * 1.1) * sin(p * 9) + .22 * pu * sin((q - late) * 20);
            Vector3f f = new Vector3f(g).add(x.v(b, -.62, .10 - .3 * pu).toVector3f());
            f.y = max((float) (a.pes().y - MakimaKit.anc.y + .05), f.y);
            Vec3 arco = x.v(b * .5, 0, -.10);
            MakimaKit.corrente(MakimaKit.elos(61, 2, .85), new Cabo().n(10).arco(arco.x, arco.y, arco.z).de(g, f), 2 * (1 - sai), new Jeito().calor(.12).presa());
            return true;
        }

        // No chain and no force: the eye opens over them, its rings run in, the lid comes down, and they fall.
        private boolean morra(double q, double p, Corpo a, double t) {
            double apaga = BATE + .72, cai = BATE + 1.1, f = su((q - apaga + .10) / .10), ab = eo((p + .05) / .22) * (1 - f), tr = .012 * su(p / .5) * (1 - f);
            if (q < apaga + .05) {
                MakimaKit.olho(onde.add(tr * sin(t * 83), a.alto + 1.45 + tr * sin(t * 71), 0), 1.15 + .12 * exp(-p * 6), q > BATE - .05 ? ab : 0,
                        .05 + 2.2 * UltAto.lento((float) ((p - .1) / .62)) * .42, .31, 1, false);
            }
            if (f > .5) {
                CARAS.remove(alvo);
            }
            if (passou(2, q, apaga)) {
                quadros("b", onde.add(0, 1, 0), 0, 0);
                treme(onde, .05, 12);
            }
            if (passou(3, q, cai)) {
                Vec3 c = x.ali(onde).em(0, 0, -.6);
                MakimaKit.rente(c, 1.1, 0, .36, .7);
                Tinta.anel(c, .85, 2.1, .6);
                cobre(c, 3, .3);
                treme(c, .09, 9);
                mancha(c, 1.25, .15, 2.4, 6);
            }
            return q < fim;
        }

        @Override
        void lente(Lente c, double q) {
            double k = su(q / .3) * (1 - su((q - 1.6) / .8));
            c.d -= (float) (.5 * k);
            c.fov -= (float) (6 * k);
        }
    }

    // ---------- the V: chains out of the ground ----------

    private static final class Preso extends Cena {
        static final double ROMPE = .75;
        final int alvo, ordem, n;
        final double prende;
        double morram = 99, volta = 99;
        private final double[][] raiz;
        private Vec3 meio;

        Preso(int alvo, int dono, int ordem) {
            this.alvo = alvo;
            this.dono = dono;
            this.ordem = ordem;
            prende = 1.85 + ordem / 20.0;
            n = ordem == 0 ? 6 : 4;
            Sorte r = dado();
            raiz = new double[n][];
            Corpo b = MakimaKit.corpo(alvo);
            double largo = b == null ? 0 : max(0, b.larg - .6) / 2, alto = b == null ? 0 : max(0, b.alto - 1.8);
            for (int j = 0; j < n; j++) {
                raiz[j] = new double[] {(j + .5) / n * 2 * PI + ordem * .9, 1.75 + .5 * r.d() + largo, 3.6 + 1.9 * r.d() + alto, .14 * r.d(), r.d() * 9};
            }
        }

        @Override
        boolean quadro(double q) {
            Corpo b = MakimaKit.corpo(alvo);
            double t = MakimaKit.t, aperta = morram + .45, vo = min(volta, morram + .75);
            if (b == null || q > vo + 1.6 || q > 30) {
                return false;
            }
            if (meio == null) {
                meio = b.pes();
                float y = MakimaKit.chao(meio.x, meio.z, meio.y + .5);
                meio = y < -900 ? meio : new Vec3(meio.x, y, meio.z);
                Poca p = new Poca(meio, 1.95, true, .13 + .21 * (ordem % 4), 40, k -> eo((k - .25 - .1 * (ordem % 4)) / .5) * (1 - su((k - min(volta, morram + .75) - .8) / .6)));
                p.anda = -.8;
                p.aceso = k -> .22 + .30 * su((k - morram) / .3) * (1 - su((k - min(volta, morram + .75)) / .5));
                MakimaKit.poca(p);
            }
            double hit = q > aperta ? exp(-(q - aperta) * 5) : 0, sai = eo((q - vo) / .6, 2) * su((q - vo) / .1), cal = .14 + .42 * su((q - morram) / .4) * (1 - sai) + .5 * hit;
            if (passou(0, q, ROMPE)) {
                MakimaKit.rente(meio, 2.2, 0, .38, .8);
                espirra(meio, 30, .09, 1.6, 6, .2);
                treme(meio, .16, 4);
                if (ordem == 0) {
                    Tinta.anel(meio, 1.2, 4, .9);
                }
            }
            if (passou(1, q, prende) && ordem == 0) {
                treme(meio, .12, 7);
            }
            Vec3 peito = b.pes().add(0, b.alto * .6, 0);
            if (morram < 90 && passou(2, q, aperta)) {
                cobre(peito, 4, .4);
                Sorte r = dado();
                MakimaKit.sangue(new Jorro(peito, new Vec3(0, .3, 0), 1, 1.5, ordem == 0 ? 9 : 7).sobe(2).tam(.13, .5).gotas(r, ordem == 0 ? 130 : 70), peito, 4.5, ordem);
                MakimaKit.ar(new Casca(peito, CIMA, ordem == 0 ? 2 : 1.5, 50, 120, 0, .4).vermelha());
                MakimaKit.jato(peito, CIMA, ordem == 0 ? 1.6 : 1.2, 0);
                mancha(b.pes(), 1.3, .5, 1.4, 6);
                treme(peito, .32, 5);
                quadros("bic", peito, 0, 0);
                if (ordem == 0) {
                    Tinta.anel(meio, 1.1, 5, 1);
                    onda(peito, 6, .8, .28);
                }
            }
            for (int j = 0; j < n; j++) {
                double[] k = raiz[j];
                double q2 = q - ROMPE - k[3], bo = su((q - prende + .13) / .13);
                if (q2 < 0 || sai >= 1) {
                    continue;
                }
                double so = eo(q2 / .45, 2), cs = cos(k[0]), sn = sin(k[0]), ten = su((q - prende) / .1), solto = 1 - ten;
                Vec3 base = meio.add(cs * k[1], -.25, sn * k[1]);
                Vector3f raizF = MakimaKit.rel(base), topo = MakimaKit.rel(meio.add(cs * (k[1] + .7 * so) + .22 * sin(t * 3.2 + k[4]), k[2] * so - .25, sn * (k[1] + .7 * so) + .22 * sin(t * 3.2 + k[4] + 1.7))),
                        pe = j == 0 ? new Vector3f(b.nuca()).lerp(b.garganta(), .5f) : j == 1 ? b.pulso(1) : j == 2 ? b.pulso(-1) : j == 3 ? b.em(TRONCO, 0, -5, 0) : b.em(TRONCO, j == 4 ? 2.5 : -2.5, -10, 0);
                Vector3f f = topo.lerp(pe, (float) bo);
                List<Vector3f> pt = new ArrayList<>();
                for (int i = 0; i <= 18; i++) {
                    double s = i / 18.0, g = sin(s * PI);
                    Vector3f x = new Vector3f(raizF).lerp(f, (float) s);
                    x.x += (float) (solto * (cs * g * .9 + .20 * g * sin(s * 7 - t * 7 + k[4])));
                    x.z += (float) (solto * (sn * g * .9 + .20 * g * cos(s * 6 - t * 6 + k[4])));
                    x.y += (float) (solto * g * (1 - bo) * .6 + bo * solto * g * 1.4);
                    pt.add(x);
                }
                double L = MakimaKit.comp(pt) * so;
                if (j > 2 && bo >= 1) {
                    MakimaKit.enrola(pt, b.osso(TRONCO), j == 3 ? 5.4 : 5.7, j == 3 ? 3.3 : 3.6, k[0], j == 5 ? -1.3 : 1.6, j == 3 ? -2.5 : -4.5, j == 3 ? -9.5 : -8);
                    L = mx(L, MakimaKit.comp(pt), ten);
                }
                corrente(200 + (ordem * 6 + j) % 40, 1, pt, L * (1 - sai), new Jeito().calor(cal));
            }
            double ab = max(1 - su((q - prende) / .09), su((q - vo) / .12)) * .9;
            if (q > prende - .02 && q < vo + .2) {
                MakimaKit.pescoco(b, ab, cal);
                MakimaKit.punho(b, 1, ab, cal);
                MakimaKit.punho(b, -1, ab, cal);
            }
            if (q < vo + 1.2) {
                Anel.quer(dono);
            }
            escureceu = max(escureceu, .18 * su((q - ROMPE) / .4) * (1 - su((q - vo - 1) / .5)));
            if (ordem == 0) {
                acende(peito, LUZ_FERRO, (.8 * su((q - morram) / .35) * (1 - sai) + 1.2 * hit) * .8, 8);
            }
            return true;
        }

        double aperto(double q) {
            double aperta = morram + .45;
            return q > aperta && q < aperta + 1 ? exp(-(q - aperta) * 5) * .14 : 0;
        }

        @Override
        void lente(Lente c, double q) {
            double vo = min(volta, morram + .75), s = su((q - ROMPE + .3) / .7) * (1 - su((q - vo - .4) / 1)), z = su((q - morram) / .4) * (1 - su((q - morram - .55) / .6));
            c.d += (float) (1.6 * s);
            c.alto += (float) (.6 * s);
            c.fov += (float) (6 * s - 9 * z);
        }
    }

    private static double escureceu;

    // ---------- the puppets on their leash ----------

    private static final class Trela {
        final int id;
        final double sobe;
        int dono = -1;
        boolean alma;
        double visto, pulso = -99, some = -1, morram = -99;
        private boolean firme;
        private Poca poco;

        Trela(int id, double sobe) {
            this.id = id;
            this.sobe = sobe;
        }

        boolean quadro() {
            double t = MakimaKit.t, q = t - sobe + .35;
            Corpo b = MakimaKit.corpo(id), d = MakimaKit.corpo(dono);
            if (b == null || d == null) {
                some = some < 0 ? t : some;
                return false;
            }
            if (some < 0 && (t - visto > 1.3 || morto(id) || ESMAGADO.containsKey(id))) {
                some = t;
            }
            double sai = some < 0 ? 0 : su((t - some) / .4);
            if (sai >= 1) {
                return false;
            }
            Anel.quer(dono);
            Vector3f c = d.costas(), nu = b.nuca();
            if (alma) {
                return alma(q, t, sai, b, d, c, nu);
            }
            double fecha = su((q - .42) / .12), longe = c.distance(nu), cai = mx(-.35, .30 * Mth.clamp(longe / 2.6, .6, 7), su((q - .8) / .7));
            List<Vector3f> li = new Cabo().n(longe > 8 ? 34 : 24).cai(cai).bate(.16 * (1 - su((q - .3) / .6)), 8, t * 16).de(c, nu);
            double L = MakimaKit.comp(li), onda = q > 1.2 && q < 1.8 ? L * (q - 1.2) / .55 : t - pulso < .6 ? L * (t - pulso) / .55 : Double.NaN;
            corrente(80 + id % 7, .86, li, L * eo((q - .25) / .15, 2) * (1 - sai), new Jeito().calor(.16 + .5 * exp(-max(0, q - .4) * 2.5)).onda(onda, .35));
            MakimaKit.pescoco(b, max((1 - fecha) * .8, sai * .9), .1 + (q > 1.2 ? 1.2 * exp(-(q - 1.2) * 4) : 0) + (t - pulso < 1 ? .8 * exp(-(t - pulso) * 5) : 0));
            caraDe(id, su((q - 1.7) / .12) * (1 - sai));
            if (!firme && q > 1.2) {
                firme = true;
                if (q < 1.5) {
                    treme(b.pes(), .07, 10);
                }
            }
            return true;
        }

        // A soul: wound in chains that stay in the ground with it.
        private boolean alma(double q0, double t, double sai, Corpo b, Corpo d, Vector3f c, Vector3f nu) {
            if (poco == null) {
                // its well stays open for as long as it is out
                poco = new Poca(b.pes(), 2.2 * .65, true, ha(id % 31 + .3), 600, k -> su((MakimaKit.t - sobe) / .3) * (1 - (some < 0 ? 0 : su((MakimaKit.t - some) / .4))));
                poco.aceso = k -> .5;
                MakimaKit.poca(poco);
            }
            double q = t - sobe, de = 1.3, er = su((q - de - .05) / .25), mo = t - morram, ap = mo > 90 ? 0 : eo((mo - .15) / .30) * (1 - su((mo - 2.8) / .4)),
                    cal = .14 + (mo > 90 ? 0 : .30 * su(mo / .3) * (1 - su((mo - .95) / .8))) + (q > de ? .4 * exp(-(q - de) * 4) : 0);
            List<Vector3f> li = new Cabo().n(22).cai(mx(.05, .28, er) * (1 - .8 * ap)).bate(.10 * (1 - er), 7, t * 14).de(c, nu);
            corrente(300, .95, li, MakimaKit.comp(li) * su((q + .05) / .2) * (1 - sai), new Jeito().calor(cal));
            Eixo x = Eixo.de(d.pes(), d.pes().add(frente(dono)), new Vec3(0, 0, 1)).ali(b.pes());
            double g = b.pes().subtract(d.pes()).dot(x.l) < 0 ? -1 : 1;
            List<Vector3f> w = new ArrayList<>(), pt = new ArrayList<>();
            MakimaKit.enrola(w, b.osso(TRONCO), 5.4, 3.3, PI * .5 + (g > 0 ? 1 : 0), 2.2, -3.4, -10.2);
            Vector3f ch = MakimaKit.rel(x.em(g * .55, -.3, -.25)), ult = w.getLast();
            for (int j = 0; j < 6; j++) {
                pt.add(new Vector3f(ch).lerp(ult, j / 6f));
            }
            for (int j = w.size() - 1; j >= 0; j--) {
                pt.add(w.get(j));
            }
            corrente(301, .62, pt, MakimaKit.comp(pt) * (1 - sai), new Jeito().calor(cal * .45));
            // each wrist to the ground on its own side
            for (int s = -1; s < 2; s += 2) {
                Vector3f m = b.pulso(s);
                Vec3 fora = MakimaKit.abs(m).subtract(b.pes());
                fora = new Vec3(fora.x, 0, fora.z);
                Vec3 lado = fora.lengthSqr() < .01 ? x.v(s, 0, 0) : fora.normalize(), pe = b.pes().add(lado.scale(1.0)).add(0, -.3, 0);
                List<Vector3f> l2 = new Cabo().n(12).cai(.10 * (1 - ap)).arco(lado.x * .25, 0, lado.z * .25).de(MakimaKit.rel(pe), m);
                corrente(303 + s, .9, l2, MakimaKit.comp(l2) * (1 - sai), new Jeito().calor(cal));
                MakimaKit.punho(b, s, sai * .9, cal);
            }
            MakimaKit.pescoco(b, max((1 - su((q - de) / .1)) * .7, sai * .9), cal * 1.1);
            caraDe(id, su((q - de - .1) / .1) * (1 - sai));
            escureceu = max(escureceu, .30 * su(q / .5) * (1 - sai));
            return true;
        }
    }

    private static final Map<Integer, Double> CARA = new HashMap<>();

    private static void caraDe(int id, double abre) {
        CARA.merge(id, abre, Math::max);
    }

    // A dead body pulled to her and sunk into her shadow.
    private static final class Guarda extends Cena {
        final int morto;
        final Vec3 onde;

        Guarda(int morto, int dono, Vec3 onde) {
            this.morto = morto;
            this.dono = dono;
            this.onde = onde;
        }

        @Override
        boolean quadro(double q) {
            Corpo d = MakimaKit.corpo(dono);
            if (d == null || q > 1.9) {
                return false;
            }
            double k = su((q - .4) / .7), sai = su((q - 1.15) / .4);
            Vec3 b = onde.lerp(d.pes(), k * .85).add(0, .3, 0);
            List<Vector3f> pt = new Cabo().n(24).cai(.3 * (1 - k)).bate(.16 * (1 - su((q - .3) / .4)), 8, MakimaKit.t * 16).de(d.costas(), MakimaKit.rel(b));
            corrente(90, .86, pt, MakimaKit.comp(pt) * eo(q / .3, 2) * (1 - sai), new Jeito().calor(.16 + .5 * exp(-max(0, q - .3) * 3)));
            if (passou(0, q, .85)) {
                poco(morto, d.pes(), 1.6f, 1.5, false);
            }
            return true;
        }
    }

    // ---------- the ring of gut over her head ----------

    // It comes out while something of hers needs it and goes back in at the end.
    private static final class Anel {
        double sai, quando = -99, pinga;
        private boolean saiu;
        private final Sorte r = dado();

        static void quer(int dono) {
            if (dono >= 0) {
                ANEIS.computeIfAbsent(dono, k -> new Anel()).quando = MakimaKit.t;
            }
        }

        boolean quadro(int dono, double dt) {
            Corpo b = MakimaKit.corpo(dono);
            double t = MakimaKit.t;
            boolean quer = t - quando < .25 && !morto(dono);
            sai = cl(sai + (quer ? dt / .75 : -dt / .7));
            if (b == null || !quer && sai <= 0) {
                return false;
            }
            if (MakimaKit.euDeDentro(MakimaKit.ente(dono))) {
                return true;
            }
            Vec3 c = MakimaKit.aureola(b, su(sai));
            if (!saiu) {
                saiu = true;
                MakimaKit.pinga(new Jorro(c, CIMA, .8, .8, 2.6).quando(.05, .25).tam(.03, .16).gotas(r, 30));
            }
            if (sai >= 1 && t > pinga && MakimaKit.cam.distanceToSqr(c) < 400) {
                pinga = t + .16 + .22 * r.d();
                double a = r.d() * 6.28;
                MakimaKit.pinga(new Jorro(c.add(cos(a) * .34, .10, sin(a) * .34), new Vec3(0, -1, 0), .1, .05, .2).quando(0, .04).tam(.032, .02).gotas(r, 1));
            }
            return true;
        }
    }

    // ---------- the Ritual ----------

    // The shadow of her hand under the target: it shuts a little with each life paid.
    private static final class Sombra extends Cena {
        final int alvo;
        final double dura;
        private final List<double[]> batidas = new ArrayList<>();
        private Mao mao;
        private Eixo x;

        Sombra(int alvo, int dono, double dura) {
            this.alvo = alvo;
            this.dono = dono;
            this.dura = dura;
            Corpo b = MakimaKit.corpo(alvo), d = MakimaKit.corpo(dono);
            Vec3 c = b == null ? Vec3.ZERO : b.pes();
            x = Eixo.de(d == null ? c : d.pes(), c, frente(alvo).scale(-1)).ali(c);
        }

        @Override
        boolean quadro(double q) {
            if (mao == null) {
                Vec3 c = x.o;
                float y = MakimaKit.chao(c.x, c.z, c.y + .5);
                mao = new Mao(y < -900 ? c : new Vec3(c.x, y, c.z), x.f);
                MakimaKit.MAOS.add(mao);
            }
            double f = 0, pul = 0, ult = batidas.isEmpty() ? -9 : batidas.getLast()[0], fim = max(dura - .8, ult + 2.5);
            for (double[] b : batidas) {
                f += b[1] * eo((q - b[0] + .03) / .13);
                pul = max(pul, exp(-max(0, q - b[0]) * 4));
            }
            mao.k = eo(q / .7, 2) * (1 - su((q - fim) / .8));
            mao.fecha = f;
            mao.pulso = .25 + .75 * pul;
            escureceu = max(escureceu, .22 * su(q / .4) * (1 - su((q - fim + 1) / .8)));
            if (q < fim - 1.4) {
                Anel.quer(dono);
            }
            if (q > fim + .8) {
                MakimaKit.MAOS.remove(mao);
                mao.solta();
                return false;
            }
            return true;
        }

        void bate(int nivel, Vec3 pes) {
            int i = Mth.clamp(nivel, 1, 3) - 1;
            batidas.add(new double[] {MakimaKit.t - t0, new double[] {.30, .32, .38}[i]});
            Vec3 c = x.o.distanceToSqr(pes) > 9 ? pes : x.o;
            cobre(c, 3.5, .35);
            Sorte r = dado();
            MakimaKit.rente(c, 1.6 + .9 * i, 0, .4, .85);
            Tinta.anel(c, 1, new double[] {2.6, 3.4, 6}[i], new double[] {.6, .7, 1}[i]);
            onda(c.add(0, .8, 0), 3 + i, .6, .26);
            pancada = -99;
            treme(c, new double[] {.12, .17, .34}[i], 7 - i);
            quadros(i < 2 ? "b" : "bic", c.add(0, 1, 0), i < 2 ? 0 : .3, 5);
            if (i == 1) {
                MakimaKit.sangue(new Jorro(c.add(x.v(0, .7, -.4)), x.v(0, .3, -.3), 1, 1.5, 5).tam(.10, .3).gotas(r, 40), c, 5, 4);
            } else if (i == 2) {
                List<Gota> g = new ArrayList<>();
                for (int j = 0; j < 11; j++) {
                    double a = j / 11.0 * PI * 2;
                    g.addAll(new Jorro(c.add(0, .3, 0), new Vec3(cos(a), .25 + .2 * r.d(), sin(a)), .10, 2, 13).tam(.16, .4).gotas(r, 22));
                }
                MakimaKit.sangue(g, c, 6, 4);
                MakimaKit.ar(new Casca(c.add(0, .3, 0), CIMA, 2.4, 30, 98, .02, .55).vermelha());
                MakimaKit.jato(c.add(0, .4, 0), CIMA, 1.9, .01);
            }
        }

        @Override
        void lente(Lente c, double q) {
            double ult = batidas.isEmpty() ? 99 : batidas.getLast()[0], fim = max(dura - .8, ult > 90 ? 0 : ult + 1.5), a = su((q + .3) / .8) * (1 - su((q - fim) / .8));
            c.d += (float) a;
            c.alto += (float) (1.5 * a);
            c.fov -= (float) (batidas.size() > 2 ? 7 * (1 - su((q - ult - .15) / .7)) : 0);
        }
    }

    // It says the name: the weight comes down on the puppet and on the marked ones .3 s later (Ritual.java).
    private static void nomes(int boneco, int dono) {
        Corpo b = MakimaKit.corpo(boneco);
        if (b != null) {
            cai(b.pes(), 3.8, 1.35, 3.4);
        }
        for (Sombra s : SOMBRAS.values()) {
            if (s.dono == dono) {
                int i = min(2, s.batidas.size());
                cai(s.x.o, 4.6 + i, 1.7 + .5 * i, 4.2 + i);
            }
        }
    }

    private static void cai(Vec3 p, double y, double R, double anda) {
        for (int k = 0; k < 3; k++) {
            MakimaKit.ar(new Casca(p.add(0, y - .7 * k, 0), new Vec3(0, -1, 0), R - .2 * k, 34, 97, .06 + .05 * k, .34).anda(anda, .55).op(.85));
        }
    }

    // A puppet crushed by a hand nobody sees: low jets of blood all round, a star on the ground.
    private static void estrela(int id, Vec3 pes) {
        ESMAGADO.put(id, MakimaKit.t);
        cobre(pes, 3, .3);
        Sorte r = dado();
        List<Gota> g = new ArrayList<>();
        for (int j = 0; j < 9; j++) {
            double a = j / 9.0 * PI * 2 + id;
            g.addAll(new Jorro(pes.add(0, .28, 0), new Vec3(cos(a), .20 + .15 * r.d(), sin(a)), .10, 1.5, 9.5).tam(.13, .3).gotas(r, 20));
        }
        g.addAll(new Jorro(pes.add(0, .5, 0), CIMA, .5, 2, 8).tam(.11, .3).gotas(r, 50));
        MakimaKit.sangue(g, pes, 6, id % 5);
        MakimaKit.rente(pes, 1.7, 0, .38, .85);
        MakimaKit.jato(pes.add(0, .4, 0), CIMA, 1.1, 0);
    }

    // Paid with her own blood: it runs down her hand.
    private static final class Sangra extends Cena {
        final double dura;
        private double prox;
        private final Sorte r = dado();

        Sangra(int dono, double dura) {
            this.dono = dono;
            this.dura = dura;
        }

        @Override
        boolean quadro(double q) {
            Corpo d = MakimaKit.corpo(dono);
            if (d == null || q > dura) {
                return false;
            }
            Anel.quer(dono);
            if (q > prox) {
                prox = q + .06 + .08 * r.d();
                MakimaKit.pinga(new Jorro(MakimaKit.abs(mao(d, -9.6)), new Vec3(0, -1, 0), .3, .1, .5).quando(0, .03).tam(.055, .08).gotas(r, 1));
            }
            return true;
        }
    }

    // ---------- the rats ----------

    private static final class Rato {
        final int dono, i;
        final Vec3 p;
        final double t0 = MakimaKit.t, ate;
        int posto;
        double some = -1, corre = -1;
        Vec3 rumo = Vec3.ZERO;

        Rato(int dono, int i, Vec3 p, double dura) {
            this.dono = dono;
            this.i = i;
            this.p = p;
            ate = t0 + dura;
        }

        boolean quadro() {
            double t = MakimaKit.t, q = t - t0 - .15 - .16 * posto, h = ha(i % 40 + 40);
            if (t > ate + .5 || some >= 0 && t > some + .3 || corre >= 0 && t > corre + 1.1) {
                return false;
            }
            Vec3 x = p.add(.25 * sin(t * .7 + i * 2) * h, 0, 0), f = new Vec3(sin(h * 6 + .3 * sin(t + i)), 0, cos(h * 6 + .3 * sin(t + i)));
            double esc = 1.7 + .4 * h;
            if (corre >= 0) {
                double c = t - corre;
                x = x.add(rumo.scale(5.5 * c));
                float y = MakimaKit.chao(x.x, x.z, x.y + .4);
                x = new Vec3(x.x, y < -900 ? x.y : y, x.z);
                f = rumo;
                esc *= 1 - su((c - .7) / .4);
            }
            if (some < 0) {
                MakimaKit.rato(300 + i, x, f, CIMA, esc, t * (corre >= 0 ? 26 : 5) + i, corre >= 0 ? 1.3 : .25);
            }
            var eu = Minecraft.getInstance().player;
            if (eu != null && eu.getId() == dono && visaoDono == dono) {
                boolean este = i == escolhido;
                double fecha = min(visaoAte, corre < 0 ? 1e9 : corre), k = este ? su((t - escolhidoEm) / .2) : 0;
                MakimaKit.olho(x.add(0, .95, 0), mx(.42, .66, k), q > 0 ? eo(q / .2) * (1 - su((t - fecha) / .14)) : 0, .35 * k, ha(i % 40 + .7), 1, true);
            }
            return true;
        }
    }

    private static void rato(int dono, Vec3 pos, float b, int i) {
        long k = (long) dono << 8 | i & 0xFF;
        Rato r = RATOS.get(k);
        if (b > 0) {
            RATOS.put(k, new Rato(dono, i, pos, b / 20));
            // the eyes open from the nearest out
            Corpo d = MakimaKit.corpo(dono);
            Vec3 eu = d == null ? pos : d.pes();
            List<Rato> meus = new ArrayList<>(RATOS.values());
            meus.removeIf(x -> x.dono != dono);
            meus.sort((x, y) -> Double.compare(x.p.distanceToSqr(eu), y.p.distanceToSqr(eu)));
            for (int j = 0; j < meus.size(); j++) {
                meus.get(j).posto = j;
            }
        } else if (r != null && b < 0) {
            r.some = MakimaKit.t;
        } else if (r != null && r.corre < 0) {
            r.corre = MakimaKit.t;
            double a = ha(i + dono % 50) * 6.28;
            r.rumo = new Vec3(cos(a), 0, sin(a));
        }
    }

    // The tower is about to rise over there too.
    private static void foge(int dono) {
        saltos.put(dono, MakimaKit.t);
    }

    private static final Map<Integer, Double> saltos = new HashMap<>();

    // The living tower: each rat runs to its place in the pile, squirms, and in the end they all fall and scatter.
    private static final class Torre extends Cena {
        final Vec3 c;
        final boolean doChao;
        final double junta, cheia, solta;

        Torre(int dono, Vec3 c, boolean doChao) {
            this.dono = dono;
            float y = MakimaKit.chao(c.x, c.z, c.y + .5);
            this.c = y < -900 ? c : new Vec3(c.x, y, c.z);
            this.doChao = doChao;
            junta = -.02;
            cheia = doChao ? .22 : .35;
            solta = doChao ? .47 : .52;
        }

        @Override
        boolean quadro(double t) {
            if (t > solta + 2) {
                return false;
            }
            if (doChao && passou(0, t, .12)) {
                Tinta.anel(c, .9, 2.6, .7);
                treme(c, .10, 5);
            }
            int n = MakimaKit.media ? 80 : 150, i0 = doChao ? 150 : 0;
            double T = MakimaKit.t;
            for (int i = 0; i < n; i++) {
                double h = i * 3.7 + i0 * 1.3, y = (1 - Math.pow(1 - (i + .5) / n, .80)) * 2.35, a = i * 2.39996 + ha(h + 1) * .5, R = mx(.78, .20, Math.pow(y / 2.35, 1.5)) * (.86 + .22 * ha(h + 2)), gir = .06 * sin(T * 2.6 + i),
                        sx = cos(a + gir) * R, sy = y + .05 * sin(T * 9 + i * 2), sz = sin(a + gir) * R, es = 1.25 + .55 * ha(h + 3);
                double t0 = junta + (cheia - junta) * .55 * (y / 2.35) + .05 * ha(h + 4), k = cl((t - t0) / ((cheia - junta) * .45)), q = t - solta - .10 * (1 - y / 2.35) - .10 * ha(h + 5);
                if (k <= 0) {
                    continue;
                }
                Vec3 fora = new Vec3(cos(a), 0, sin(a)), p, f, u;
                double e = es, cr = 1;
                if (q < 0) {
                    if (doChao) {
                        p = new Vec3(sx, mx(-1.1 - .3 * ha(h + 6), sy, eo(k, 2)), sz);
                    } else if (k >= 1) {
                        p = new Vec3(sx, sy, sz);
                    } else {
                        double d = mx(1.4 + 1.9 * ha(h + 6), R, su(k * 1.5)), a2 = a + (1 - k) * .9;
                        p = new Vec3(cos(a2) * d, sy * eo((k - .35) / .65, 2), sin(a2) * d);
                        e = es * min(1, k * 6);
                    }
                    double g = (ha(h + 8) - .5) * 2.2;
                    f = new Vec3(-sin(a) * g, ha(h + 7) < .7 ? 1 : -1, cos(a) * g);
                    u = fora;
                    if (!doChao && k < .5) {
                        f = new Vec3(-cos(a), .3, -sin(a));
                        u = CIMA;
                    }
                } else {
                    double ve = 4.6 + 4.2 * ha(h + 9), vy = .5 + 1.3 * ha(h + 10), G = 24, tb = (vy + Math.sqrt(vy * vy + 2 * G * sy)) / G, a3 = a + (ha(h + 11) - .5) * .9, dura = .75 + .75 * ha(h + 12), an = min(q, dura),
                            so = su((q - dura) / .28), g = su((q - tb * .5) / .2), anda = ve * .85 * min(q, tb) + ve * max(0, an - tb);
                    if (so >= 1) {
                        continue;
                    }
                    Vec3 dr = new Vec3(cos(a3), 0, sin(a3));
                    double x = sx + dr.x * anda + .06 * sin(q * 14 + i) * g, z = sz + dr.z * anda, chao = 0;
                    if (q >= tb) {
                        float fy = MakimaKit.chao(c.x + x, c.z + z, c.y + .4);
                        chao = fy < -900 ? 0 : fy - c.y;
                    }
                    p = new Vec3(x, (q < tb ? sy + vy * q - .5 * G * q * q : chao) - .30 * so, z);
                    e = es * (1 - .5 * so);
                    f = CIMA.lerp(dr, g);
                    u = fora.lerp(CIMA, g);
                    cr = 1.3;
                }
                MakimaKit.rato(i0 + i, c.add(p), f, u, e, T * (22 + 9 * ha(h + 13)) + i, cr);
            }
            return true;
        }
    }

    // ---------- the souls' "Morram" ----------

    private static final class Execucao extends Cena {
        static final double MATA = .95;
        final int alma, alvo;
        final boolean azul;
        private Eixo x;
        private Vec3 c = Vec3.ZERO;
        private final double[][] pedras = new double[46][];
        private BlockState terra;

        Execucao(int alma, int alvo) {
            this.alma = alma;
            this.alvo = alvo;
            Entity e = MakimaKit.ente(alma);
            String nome = e == null ? "" : BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
            azul = nome.contains("gojo") || nome.contains("strongest");
            Trela l = TRELAS.get(alma);
            if (l != null) {
                l.morram = t0;
                dono = l.dono;
            }
            Sorte r = dado();
            for (int i = 0; i < 46; i++) {
                pedras[i] = new double[] {r.d() * 6.28, 2 + 2.6 * r.d(), .14 + .24 * r.d(), .35 * r.d(), r.d() * 6};
            }
        }

        @Override
        boolean quadro(double t) {
            Corpo b = MakimaKit.corpo(alvo);
            if (b == null || t > MATA + 1.5) {
                return false;
            }
            double q = t - MATA;
            if (q < 0 || x == null) {
                c = b.pes().add(0, b.alto * .69, 0);
                Corpo d = MakimaKit.corpo(dono);
                x = Eixo.de(d == null ? c : d.pes(), b.pes(), new Vec3(0, 0, 1));
            }
            if (azul) {
                azul(t, q, b);
            } else if (passou(1, t, MATA - .2)) {
                double[][] g = {{-.62, -1.15, 0}, {-.55, 0, .3}, {-.66, 1.1, -.2}, {.72, -1.0, .1}, {.64, .15, -.3}, {.70, 1.2, .2}, {.04, .1, .4}};
                Sorte r = dado();
                for (int i = 0; i < g.length; i++) {
                    double a = g[i][0], of = g[i][1], z = g[i][2], s = i % 2 == 0 ? -1 : 1;
                    MakimaKit.lamina(new Lamina(c.add(x.v(-sin(a) * of, cos(a) * of + .15, .5 - z)), x.v(cos(a), sin(a), z * .5), x.v(z * .5, .22 * s, 1).normalize(), 5.2 + 1.8 * r.d(), .36 + .10 * r.d(),
                            s * (.45 + .3 * r.d()), MakimaKit.t + .02 + .04 * i, .52 + .12 * r.d()));
                }
            }
            if (passou(0, t, MATA)) {
                Double antes = CORTADO.put(alvo, MakimaKit.t);
                if (antes == null || MakimaKit.t - antes > 1) {
                    estoura(b);
                }
            }
            acende(c, LUZ_FERRO, q > 0 ? .9 * exp(-q * 5) : 0, 7);
            return true;
        }

        private void estoura(Corpo b) {
            cobre(c, 4, .4);
            MakimaKit.sangue(new Jorro(c, x.v(0, .3, .2), 1, 2, 12).sobe(3).tam(.15, .5).gotas(dado(), 360), c, 5, 6);
            MakimaKit.ar(new Casca(c, CIMA, 2.7, 4, 176, 0, .5).op(.8));
            MakimaKit.ar(new Casca(c, CIMA, 1.8, 4, 176, .03, .6).op(1.1).vermelha());
            MakimaKit.jato(c, x.v(0, .3, 1), 2.0, 0);
            MakimaKit.jato(c, CIMA, 1.6, .02);
            mancha(b.pes(), 1.9, .2, 1.2, 6);
            Tinta.anel(b.pes(), 1.1, 6, 1);
            onda(c, 7, .85, .28);
            treme(c, .42, 4.5);
            quadros("bic", c, .5, 6);
        }

        // Gojo's Blue swallows the light and the ground's pieces, and closes on them.
        private void azul(double t, double q, Corpo b) {
            double cr = eo((t - .30) / .55, 2), im = su((q + .10) / .10), ro = cr * mx(1.25, .10, im) * (1 + .04 * sin(MakimaKit.t * 47));
            if (cr > .01 && q < 0) {
                MakimaKit.azul(c, max(.001, ro), cr);
                acende(c, LUZ_AZUL, .45 * cr, 7);
            }
            if (t < .3 || q > 1.4 || MakimaKit.media && q > .7) {
                return;
            }
            if (terra == null) {
                terra = MakimaKit.terra(b.pes().add(0, .3, 0));
            }
            for (double[] p : pedras) {
                double k = cl((t - .30 - p[3]) / .62), s = k * k, R = mx(p[1], .9, s), a = p[0] + 2.6 * s, es = p[2] * su(k * 5);
                Vec3 o = new Vec3(c.x + cos(a) * R, b.pes().y + mx(-.2, 1.25 + .9 * sin(p[4]), s), c.z + sin(a) * R);
                if (q > 0) {
                    o = o.add(cos(a) * 7 * q, (.55 + .4 * sin(p[4])) * 7 * q - 13 * q * q, sin(a) * 7 * q);
                    float y = MakimaKit.chao(o.x, o.z, b.pes().y + .5);
                    o = y > -900 && o.y < y + .05 ? new Vec3(o.x, y + .05, o.z) : o;
                    es *= 1 - su((q - .7) / .6);
                }
                MakimaKit.pedaco(o, p[4] + 4 * s, p[0] + 3 * s, es, terra);
            }
        }

        @Override
        void lente(Lente c, double t) {
            c.fov += (float) (-12 * su((t - .1) / .7) * (1 - su((t - MATA - .1) / .7)) + 4 * su((t - MATA) / .08) * (1 - su((t - MATA - .1) / .7)));
        }
    }

    // ---------- what the server says that belongs to no move above ----------

    // Dirty drops thrown up by something that comes out of an ink well.
    private static void espirra(Vec3 p, int n, double tam, double solta, double v, double dt) {
        List<Gota> g = new Jorro(p.add(0, .05, 0), new Vec3(0, 1.25, 0), .7, 1.5, v).quando(.02, dt).tam(tam, solta).gotas(dado(), n);
        for (int i = 0; i < g.size(); i++) {
            if (i % 3 != 0) {
                g.get(i).cor = MakimaKit.PRETO;
            }
        }
        MakimaKit.sangue(g, p, 3.5, 2);
    }

    // Blood that spreads slowly under a body.
    private static void mancha(Vec3 c, double R, double espera, double abre, double dura) {
        MakimaKit.poca(new Poca(c, R, false, ha(c.x + c.z * 3.3), dura + 1, k -> eo((k - espera) / abre) * (1 - su((k - dura) / .7))));
    }

    private static void poco(int id, Vec3 pos, float a, double dura, boolean sangue) {
        double t = MakimaKit.t;
        if (!sangue && a == 2.2f) {
            // a soul's: it comes with its chains (Trela)
            return;
        }
        if (sangue) {
            double R = a * .48;
            MakimaKit.poca(new Poca(pos, R, false, ha(pos.x + pos.z * 3.3), dura, k -> eo((k - .05) / (R > 1.3 ? .8 : .5)) * (1 - su((k - dura + .7) / .6))));
            return;
        }
        Double salto = saltos.get(id);
        boolean rato = salto != null && t - salto < 1.2 || a == 1.7f;
        if (rato && salto != null && t - salto > .2 && t - salto < 1.2) {
            saltos.remove(id);
            CENAS.add(new Torre(id, pos, true));
        }
        Poca p = new Poca(pos, a * .65, true, ha(pos.x * 1.7 + pos.z), dura, k -> su(k / (rato ? .14 : .2)) * (1 - su((k - dura + .6) / .6)));
        if (rato) {
            p.anda = -.9;
            p.aceso = k -> .4;
        } else {
            p.aceso = k -> su((k + .15) / .4) * (1 - su((k - 1.25) / .6)) * .8;
        }
        MakimaKit.poca(p);
    }

    private static void poeira(int id, Vec3 pos, float a) {
        if (coberto(pos)) {
            return;
        }
        boolean alma = a == 3;
        MakimaKit.rente(pos, a * (alma ? .63 : .5), 0, .37, .75);
        Tinta.anel(pos, alma ? .9 : .8, alma ? 2.6 : max(1.9, a * .8), alma ? .7 : .55);
        treme(pos, alma ? .10 : .05, 8);
    }

    private static void nevoa(Vec3 pos, Vec3 dir, int n) {
        if (coberto(pos)) {
            return;
        }
        if (n >= 40) {
            estouro(pos, dir, n, 7, true);
        } else {
            MakimaKit.pinga(new Jorro(pos, dir.lengthSqr() < .01 ? new Vec3(0, .3, 0) : dir.normalize(), 1, 1, 3.5).tam(.07, .25).gotas(dado(), n));
        }
    }

    private static void estouro(Vec3 pos, Vec3 dir, int n, double v, boolean jato) {
        cobre(pos, 1.5, .1);
        Vec3 d = dir.lengthSqr() < .01 ? new Vec3(0, .4, 0) : dir.normalize().add(0, .15, 0);
        MakimaKit.sangue(new Jorro(pos, d, 1, 1.5, v).sobe(2).tam(.12, .5).gotas(dado(), min(n, 150)), pos, 4.5, 3);
        MakimaKit.ar(new Casca(pos, CIMA, 1.5, 40, 130, 0, .4).vermelha());
        if (jato) {
            MakimaKit.jato(pos, d, 1.4, 0);
        }
    }

    // ---------- the bodies ----------

    // How this body is squeezed right now: {height, width}, or null. The old look keeps its own (MakimaFx).
    public static float[] amassa(int id, double desde, int nivel) {
        if (!on()) {
            return null;
        }
        double t = Tinta.agora();
        Double e = ESMAGADO.get(id);
        if (e != null) {
            double q = t - e;
            return q > .12 ? new float[] {0, 0} : new float[] {(float) mx(1, .10, cl(q / .07)), (float) mx(1, 1.7, cl(q / .07))};
        }
        Preso p = PRESOS.get(id);
        if (p != null) {
            double k = p.aperto(t - p.t0);
            return k < .005 ? null : new float[] {(float) (1 + k), (float) (1 - k)};
        }
        Double x = CORTADO.get(id);
        if (x != null && t - x < .06) {
            return new float[] {.7f, .6f};
        }
        if (nivel >= 3) {
            double q = desde / 20;
            return new float[] {(float) (mx(1, .42, cl(q / .06)) + .30 * su((q - .5) / 1.2) + .28 * su((q - 2.6) / .5)), (float) mx(1.12, 1, su((q - 2.6) / .5))};
        }
        return nivel > 0 ? new float[] {1, 1} : null;
    }

    // How far a rising body has come, 0 to 1: a soul smoothly, a dead one in jerks, as something pulled.
    public static float sobe(float q, boolean alma) {
        if (alma) {
            return (float) su(q);
        }
        double u = cl(q), i = Math.floor(u * 4), f = u * 4 - i;
        return (float) min(1, (i + eo(f * 1.6)) / 4);
    }

    // ---------- her camera ----------

    // For whoever is doing the move: the page's small moves of the camera, on top of the game's own.
    static Lente lente(LocalPlayer p) {
        if (p == null || p.hurtTime > 0 || !on() || !active() && Tinta.agora() > miraAte + 1) {
            return null;
        }
        double t = Tinta.agora();
        int eu = p.getId();
        Lente c = new Lente();
        if (t < miraAte + .4) {
            double k = su((t - miraDe) / .5) * (1 - su((t - miraAte) / .4));
            c.d -= (float) (.7 * k);
            c.fov -= (float) (6 * k);
        }
        double q = t - tiroEm;
        if (q < 1) {
            double k = 1 - su((q - .1) / .7);
            c.d -= (float) (.7 * k);
            c.fov += (float) (4 * exp(-q * 6) * su(q / .04));
        }
        for (Cena x : CENAS) {
            if (x.dono == eu) {
                x.lente(c, t - x.t0);
                if (x instanceof Execucao) {
                    break;
                }
            }
        }
        Fio f = FIOS.get(eu);
        if (f != null) {
            f.lente(c, t - f.t0);
        }
        for (Preso x : PRESOS.values()) {
            if (x.dono == eu && x.ordem == 0) {
                x.lente(c, t - x.t0);
            }
        }
        for (Sombra x : SOMBRAS.values()) {
            if (x.dono == eu) {
                x.lente(c, t - x.t0);
                break;
            }
        }
        double almas = 0;
        for (Trela x : TRELAS.values()) {
            if (x.dono == eu && x.alma) {
                almas = max(almas, su((t - x.sobe) / 1.2) * (x.some < 0 ? 1 - su((t - x.visto - .8) / .5) : 1 - su((t - x.some) / .4)));
            }
        }
        c.d += (float) (1.5 * almas);
        c.lado -= (float) (.7 * almas);
        c.alto += (float) (.75 * almas);
        c.soma = true;
        return Math.abs(c.d - 4) + Math.abs(c.fov - 70) + Math.abs(c.alto - .15f) < .002 ? null : c;
    }

    // ---------- the frame ----------

    // FxWorld, before Tinta (whose dust goes over it all), with the model view set to the camera's turn.
    public static void render(Vec3 cam) {
        if (!active()) {
            luz = null;
            Tinta.cinza = 0;
            return;
        }
        double t = Tinta.agora();
        if (!on() || t < MakimaKit.t - 60) {
            clear();
            return;
        }
        double dt = Mth.clamp(t - quadroAntes, 0, .1);
        quadroAntes = t;
        MakimaKit.comeca(t, cam);
        MakimaKit.breu = (float) visao;
        try {
            foco = cam;
            double melhor = 1e9;
            escureceu = 0;
            CARA.clear();
            for (Cena x : List.copyOf(CENAS)) {
                if (!x.quadro(t - x.t0)) {
                    CENAS.remove(x);
                }
            }
            TRELAS.values().removeIf(x -> !x.quadro());
            PRESOS.values().removeIf(x -> !x.quadro(t - x.t0));
            FIOS.values().removeIf(x -> !x.quadro(t - x.t0));
            OLHARES.values().removeIf(x -> !x.quadro(t - x.t0));
            SOMBRAS.values().removeIf(x -> !x.quadro(t - x.t0));
            RATOS.values().removeIf(x -> !x.quadro());
            CARAS.entrySet().removeIf(e -> {
                double[] k = e.getValue();
                double ab = su((t - k[0]) / .1) * (1 - su((t - k[1] + .15) / .15));
                Trela l = TRELAS.get(e.getKey());
                if (l == null && !morto(e.getKey())) {
                    caraDe(e.getKey(), ab);
                }
                return t > k[1];
            });
            for (Iterator<Map.Entry<Integer, Anel>> it = ANEIS.entrySet().iterator(); it.hasNext();) {
                Map.Entry<Integer, Anel> e = it.next();
                if (!e.getValue().quadro(e.getKey(), dt)) {
                    it.remove();
                }
                // the light of the moving pieces is read where she is
                Corpo b = MakimaKit.corpo(e.getKey());
                if (b != null && b.pes().distanceToSqr(cam) < melhor) {
                    melhor = b.pes().distanceToSqr(cam);
                    foco = b.pes().add(0, .5, 0);
                }
            }
            for (Cena x : CENAS) {
                Corpo b = x.dono < 0 ? null : MakimaKit.corpo(x.dono);
                if (b != null && b.pes().distanceToSqr(cam) < melhor) {
                    melhor = b.pes().distanceToSqr(cam);
                    foco = b.pes().add(0, .5, 0);
                }
            }
            for (Fio x : FIOS.values()) {
                Corpo b = MakimaKit.corpo(x.dono);
                if (b != null && melhor > 1e8) {
                    foco = b.pes().add(0, .5, 0);
                }
            }
            CARA.forEach((id, ab) -> MakimaKit.cara(MakimaKit.corpo(id), ab));
            ONDAS.removeIf(o -> t - o.t0 > o.dura);
            for (Onda o : ONDAS) {
                double q = t - o.t0;
                Tinta.dobra(o.p, o.raio, o.forca * .6 * (1 - q / o.dura), 2, q);
            }
            COBERTOS.removeIf(x -> t > x.ate);
            ESMAGADO.values().removeIf(x -> t - x > 3);
            CORTADO.values().removeIf(x -> t - x > 3);
            SOBE.values().removeIf(x -> t - x > 6);
            saltos.values().removeIf(x -> t - x > 3);
            double cinza = 0;
            CINZAS.removeIf(x -> t - x.t0 > x.dura);
            for (Cinza x : CINZAS) {
                if (x.onde.distanceToSqr(cam) < 80 * 80) {
                    double q = t - x.t0;
                    cinza = max(cinza, x.k * su(q / .12) * (1 - su((q - x.dura + .5) / .5)));
                }
            }
            escuro += (escureceu - escuro) * min(1, dt * 10);
            luz = MakimaKit.luz < .02 ? null : new LuaPele.Luz(MakimaKit.bola, MakimaKit.corL, MakimaKit.luz, MakimaKit.alc * 1.9f);
            MakimaKit.desenha(cinza, escuro, visao, foco);
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("Makima's moves failed to draw", e);
            clear();
            UltGl.falhou();
        }
    }

    private static double quadroAntes;
}
