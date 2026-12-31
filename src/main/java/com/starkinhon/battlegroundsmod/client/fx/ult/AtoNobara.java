// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.NobaraPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.NobaraPecas.Cometas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NobaraPecas.Energia;
import com.starkinhon.battlegroundsmod.client.fx.ult.NobaraPecas.Fio;
import com.starkinhon.battlegroundsmod.client.fx.ult.NobaraPecas.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.NobaraPecas.Palha;
import com.starkinhon.battlegroundsmod.client.fx.ult.NobaraPecas.Pregos;
import com.starkinhon.battlegroundsmod.client.fx.ult.NobaraPecas.Veia;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.NobaraNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

// All of the SubAlma Nobara's moves (forja/nobara-remake/site/golpes, approved whole 2026-12-31: "ta perfeito"). They are one act, up
// while she has a nail out, because a nail goes from one move to the next: thrown by the Z, burst by the Grampo, torn by the X, called by
// the B, tied by the V. The page's formulas and numbers, each moment said by the server (NobaraNet). As every soul's, the sky is left alone.
// With only still nails about, it draws them straight on the game's picture and the whole-screen pass rests (quieto).
final class AtoNobara extends AtoGoku {
    private static final float[] CIANO = {.08f, .68f, 1.1f}, SANGUE = {1, .12f, .12f};
    // how big the approved nail is, and its little one on the doll
    private static final float FERRO = 1.05f;
    // a nail shown to the end of its flight before the hit shows (the server says both in the same tick)
    private static final float VOO = .045f;

    // which moment of hers a nail was thrown at: how it flies
    private enum Voo {
        RETO(2.7f, .4f, 1, .9f), ARCO(1.7f, .3f, .8f, .8f), VOLTA(2.4f, .5f, 1, 1);

        final float cauda, nasce, forca, quente;

        Voo(float cauda, float nasce, float forca, float quente) {
            this.cauda = cauda;
            this.nasce = nasce;
            this.forca = forca;
            this.quente = quente;
        }
    }

    private static final class Prego {
        final int id;
        final float sem, giro;
        Voo voo = Voo.RETO;
        // where it came from and where it is going, and since when
        Vec3 de, em, dir;
        double desde, visto, cravou = -1, some = -1;
        double andou;
        boolean preso, chao;
        // the body it is in: how far from its feet, with the way that body faced
        int corpo = -1;
        Vec3 longe = Vec3.ZERO;
        float yaw;
        // the Grampo: since when it swells, and when it bursts
        double grampo = -1, estoura;
        // called back: when it leaves the ground, and how it turns
        double chama = -1;
        float roda;
        Vector3f visao;

        Prego(int id, Vec3 em, Vec3 dir, double agora) {
            this.id = id;
            sem = id * 7.31f % 97;
            giro = id * 1.3f % 6.283f;
            de = this.em = em;
            this.dir = dir;
            desde = visto = agora;
        }
    }

    private static final class Laco {
        Vec3 ate;
        int golpes;
        final double desde;
        double visto, fim = -1;
        final double[] pulsos = {-9, -9, -9};

        Laco(double agora) {
            desde = visto = agora;
        }
    }

    // A light that dies off: where, whose colour, how strong, how fast it goes, how far it reaches.
    private record Luz(Vector3f p, int pal, float forca, float morre, float alcance, double desde) {
    }

    private record Baque(Vector3f p, float raio, float forca, float dura, double desde) {
    }

    private final Map<Integer, Prego> pregos = new HashMap<>();
    private final Deque<Integer> mortos = new ArrayDeque<>();
    private final Map<Integer, Laco> lacos = new HashMap<>();
    private final List<Luz> luzes = new ArrayList<>();
    private final List<Baque> baques = new ArrayList<>();
    private final Sorte r;
    private final Energia fixa = new Energia(), segue = new Energia();
    private final Cacos cacos = new Cacos();
    private final Cometas cometas = new Cometas();
    private final Pregos ferros = new Pregos();
    private final Palha palha = new Palha();
    private final Fio fio = new Fio();
    private final Clarao martelo = new Clarao(.06f, .50f, .85f);
    private double agora, ocupado = -1, parado;
    // since when each thing she does goes on (-1 = it doesn't)
    private double joga = -1, trilha = -1, arma = -1, boneco = -1, bonecoBate = -1, laco = -1, palma = -1, palmaFim = -1, fim = -1, fimBate = -1, bate = -1;
    private int nasceram, alvo = -1;
    private double bateu = -9;
    private boolean emFila;
    private Vector3f foco;
    // the Martelada's splash goes with whoever took it
    private int levou = -1;
    private Vec3 levouDe = Vec3.ZERO;
    // the ring of dust of the last blow
    private Vector3f po;
    private double poDesde;
    private float poDura, poAbre, poForca;
    private int poPassos;

    AtoNobara(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(NobaraNet.NOBARA, dono, pos, dir, agora);
        r = new Sorte((int) (agora * 20) * 31 + dono);
        bloom = .42f;
        brilhoSo = true;
        this.agora = parado = agora;
        foco = new Vector3f(pe);
        cor(CIANO);
    }

    // ---------- small tools ----------

    private static float ex(double q, double k) {
        return (float) Math.exp(-Math.max(0, q) * k);
    }

    private static Vector3f v3(double x, double y, double z) {
        return NobaraPecas.v3(x, y, z);
    }

    private static Vector3f mais(Vector3f p, Vector3f d, double k) {
        return NobaraPecas.mais(p, d, k);
    }

    // The page's x, y, z with z along d on the ground.
    private static Vector3f eixo(Vector3f d, double x, double y, double z) {
        double l = Math.hypot(d.x, d.z);
        return l < 1.0e-4 ? v3(x, y, z) : GokuPecas.vira(x, y, z, (float) (d.x / l), (float) (d.z / l));
    }

    private static Vector3f vec(Vec3 d) {
        return v3(d.x, d.y, d.z);
    }

    private static Vector3f norma(Vec3 d) {
        return d.lengthSqr() < 1.0e-8 ? v3(0, 0, 1) : vec(d.normalize());
    }

    private boolean olhos() {
        return FxAnchor.firstPersonSelf(dono);
    }

    private static float luzDo(Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return 1;
        }
        BlockPos b = BlockPos.containing(p);
        return .3f + .7f * Math.max(Math.max(0, level.getBrightness(LightLayer.SKY, b) - level.getSkyDarken()), level.getBrightness(LightLayer.BLOCK, b)) / 15f;
    }

    private static Entity ser(int id) {
        return id < 0 || Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
    }

    private static float yawDo(Entity e) {
        float p = UltCena.parcial();
        return e instanceof LivingEntity l ? Mth.rotLerp(p, l.yBodyRotO, l.yBodyRot) : e.getViewYRot(p);
    }

    // Something of hers shows for this long: the whole-screen pass is on.
    private void ocupa(double quanto) {
        ocupado = Math.max(ocupado, agora + quanto);
    }

    // The act's own clock at a moment of the world's.
    private float no(double quando) {
        return t + (float) (quando - agora);
    }

    private void clareia(Vector3f p, int pal, double forca, double morre, double alcance, double desde) {
        luzes.add(new Luz(new Vector3f(p), pal, (float) forca, (float) morre, (float) alcance, desde));
        ocupa(desde - agora + 3 / morre);
    }

    private void baque(Vector3f p, double raio, double forca, double dura, double desde) {
        baques.add(new Baque(new Vector3f(p), (float) raio, (float) forca, (float) dura, desde));
    }

    // The ring of dust round somebody's feet, when there is ground to raise it from.
    private void poeira(Vector3f p, double dura, double abre, double forca, int passos, double desde) {
        float h = chao(p.x, p.z, p.y, 3);
        if (Math.abs(h - p.y) > 2.6f || !temChao(new Vector3f(p.x, h, p.z), .5f)) {
            return;
        }
        po = new Vector3f(p.x, h, p.z);
        poDesde = desde;
        poDura = (float) dura;
        poAbre = (float) abre;
        poForca = (float) forca;
        poPassos = passos;
        ocupa(desde - agora + dura);
    }

    // Chips born in her own hands pass right by the lens in first person: smaller there.
    private double lente() {
        return olhos() ? .45 : 1;
    }

    private void sangue(Vector3f p, Vector3f d, float quando, int n, double forca, double gr) {
        if (FxConfig.blood() <= 0) {
            return;
        }
        for (int i = n(n); i > 0; i--) {
            double g = r.d();
            cacos.risco(r, t, p, NobaraPecas.cone(r, d, 1.1).mul((float) (forca * (.3 + r.d()))), quando + .04f * r.f(), .45 + .5 * r.d(), (.010 + .028 * g * r.d()) * gr, 3, 11);
        }
    }

    // In front of her as the page puts it: to her left, up from her feet, ahead the way she looks.
    private Vector3f frente(double x, double y, double z) {
        Entity e = entidade();
        if (e == null) {
            return new Vector3f(pe).add(v3(x, y, z));
        }
        float p = UltCena.parcial();
        Vec3 o = e.getViewVector(p), f = Vec3.directionFromRotation(0, e.getViewYRot(p));
        double s = e.getBbHeight() / 1.8;
        return rel(e.getPosition(p).add(new Vec3(f.z, 0, -f.x).scale(x * s)).add(0, y * s, 0).add(o.scale(z * s)));
    }

    private Vector3f olhar() {
        Entity e = entidade();
        return e == null ? v3(rx, 0, rz) : norma(e.getViewVector(UltCena.parcial()));
    }

    // A point of her left hand (pixels of the arm, y down from the shoulder).
    private Vector3f mao(double x, double y, double z) {
        Olhos.querCorpo(dono);
        Vector3f m = olhos() ? null : Olhos.membro(this, dono, Olhos.MAO_E, (float) x, (float) y, (float) z);
        return m != null ? m : olhos() ? frente(.30, 1.25, .55) : frente(.32, 1.05, .35);
    }

    // The middle of her left palm, and the way into it.
    private Vector3f palma(Vector3f d) {
        Vector3f p = mao(.6, 9.2, -1.2), c = olhos() ? mais(p, olhar(), .3) : mao(.6, 9.2, -6);
        d.set(p).sub(c);
        if (d.lengthSquared() < 1.0e-6f) {
            d.set(olhar()).negate();
        }
        d.normalize();
        if (olhos()) {
            d.set(frente(.1, 1, 0).sub(frente(0, 1.35, .6))).normalize().negate().add(0, -.8f, 0).normalize();
        }
        return p;
    }

    // Where a nail is this frame and the way it points.
    private Vector3f onde(Prego n, Vector3f d) {
        Entity e = ser(n.corpo);
        if (e != null && n.preso) {
            float gira = (float) Math.toRadians(n.yaw - yawDo(e));
            Vec3 q = e.getPosition(UltCena.parcial()).add(n.longe.yRot(gira));
            d.set(vec(n.dir.yRot(gira))).normalize();
            float k = (float) Mth.clamp((agora - n.desde) / VOO, 0, 1);
            return k >= 1 ? rel(q) : rel(n.de.lerp(q, k));
        }
        d.set(norma(n.dir));
        return rel(n.de.lerp(n.em, Mth.clamp((agora - n.desde) / (n.preso ? VOO : .05), 0, 1)));
    }

    private Vec3 onde(Prego n) {
        return mundo(onde(n, new Vector3f()));
    }

    // ---------- what the server tells ----------

    @Override
    void ouve(double agora) {
        super.ouve(agora);
        this.agora = agora;
    }

    // The place is measured from somewhere near: she walks a long way with her nails out.
    private void perto(Vec3 pos) {
        double longe = pos.distanceTo(ancora);
        if (longe > 200 || agora > ocupado && (longe > 32 || t > 1200)) {
            muda(pos);
            acerta(agora, INI + .5f);
            tempo(agora);
            fixa.zera();
            segue.zera();
            cacos.zera();
            luzes.clear();
            baques.clear();
            po = null;
            levou = -1;
            Entity e = entidade();
            pe = e == null ? rel(pos) : rel(e.getPosition(UltCena.parcial()));
            v.set("uImp", pe.x, pe.y, pe.z);
        }
    }

    private Prego prego(int id, Vec3 pos, Vec3 dir) {
        Prego n = pregos.get(id);
        if (n == null) {
            n = new Prego(id, pos, dir, agora);
            pregos.put(id, n);
        }
        n.visto = agora;
        n.some = -1;
        return n;
    }

    private void tira(int id) {
        pregos.remove(id);
        mortos.addLast(id);
        if (mortos.size() > 96) {
            mortos.removeFirst();
        }
    }

    private void crava(Prego n, Vec3 pos, Vec3 dir, int corpo, boolean chao, double fundo) {
        n.de = onde(n);
        n.desde = n.visto = agora;
        n.cravou = agora + VOO;
        n.preso = true;
        n.chao = chao;
        n.dir = dir.lengthSqr() < 1.0e-8 ? new Vec3(0, -1, 0) : dir.normalize();
        n.em = pos.add(n.dir.scale(fundo));
        n.chama = -1;
        Entity e = ser(corpo);
        n.corpo = e == null ? -1 : corpo;
        if (e != null) {
            n.longe = n.em.subtract(e.getPosition(UltCena.parcial()));
            n.yaw = yawDo(e);
        }
    }

    // How much further than where the server left it the point goes, to be under the skin.
    private static double pele(int corpo) {
        Entity e = ser(corpo);
        return e == null ? .1 : Math.min(.3, e.getBbWidth() * .19);
    }

    boolean recebe(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        if (kind == SubNet.NAIL) {
            Prego n = pregos.get(id);
            if (n == null) {
                return mortos.contains(id);
            }
            n.visto = agora;
            if (c >= 1) {
                if (n.grampo < 0) {
                    n.some = agora;
                }
            } else if (a < 1) {
                if (n.chama > 0 && n.andou == 0 && n.preso) {
                    n.preso = false;
                    n.corpo = -1;
                }
                if (!n.preso) {
                    n.de = onde(n);
                    n.andou += n.em.distanceTo(pos);
                    n.em = pos;
                    n.dir = dir;
                    n.desde = agora;
                    ocupa(.4);
                }
            } else if (!n.preso) {
                // somebody who has just come: it was in already
                crava(n, pos, dir, -1, b >= 1, .1);
            }
            return true;
        }
        if (kind == SubNet.DOLL) {
            if (id != dono) {
                return false;
            }
            if (c >= 1 && boneco >= 0 && bonecoBate < 0) {
                boneco = -1;
            }
            return true;
        }
        if (kind == SubNet.THORNS) {
            return true;
        }
        if (kind == SubNet.PALM_NAIL) {
            if (id != dono) {
                return false;
            }
            if (c >= 1) {
                palmaFim = agora;
            } else if (palma < 0) {
                laco = agora - .55;
                palma = agora - 1;
            }
            return true;
        }
        if (kind == SubNet.NB_LINK) {
            Entity e = entidade();
            if (palma < 0 || e == null || e.position().distanceToSqr(pos) > 36) {
                return false;
            }
            Laco l = lacos.computeIfAbsent(id, k -> new Laco(agora));
            l.visto = agora;
            if (c >= 1) {
                l.fim = agora;
                return true;
            }
            l.ate = pos.add(dir);
            if ((int) a > l.golpes) {
                l.pulsos[(int) a % 3] = agora;
                if (l == lacos.values().iterator().next()) {
                    levouGolpe();
                }
            }
            l.golpes = (int) a;
            return true;
        }
        return false;
    }

    // A blow she took runs along the thread: her own blood where it landed.
    private void levouGolpe() {
        Vector3f p = frente(.05, 1.15, .22);
        sangue(p, olhar().add(0, .3f, 0), t, 16, 3.5, lente());
        fixa.mancha(r, t, p, .16, t, .28, 1, olhar(), .3);
        ocupa(1);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        perto(pos);
        int id = (int) b, quem = (int) c;
        Vector3f p = rel(pos), d = norma(dir);
        float q = t + VOO;
        switch (fase) {
            case NobaraNet.NASCE -> nasce(id, pos, dir, quem);
            case NobaraNet.CRAVA -> {
                crava(prego(id, pos, dir), pos, dir, quem, false, pele(quem));
                impacto(p, d, q, .24, .26, .5, new Jeito(1, 8, 4, .035, 0), 16, 6, 5);
                clareia(p, 0, .36, 7, 2.4, agora + VOO);
            }
            case NobaraNet.CHAO -> chao(prego(id, pos, dir), pos, dir, c > .5f);
            case NobaraNet.PE -> pisou(prego(id, pos, dir), pos, dir, quem);
            case NobaraNet.VOLTA -> volta(prego(id, pos, dir), pos, dir, quem);
            case NobaraNet.SOLO -> {
                bate = agora;
                bateu = -9;
                fixa.mancha(r, t, p, .13, t, .16, 0, d, .8);
                cacos.espirro(r, t, p, new Vector3f(d).add(0, .25f, 0), t, 12, 4, 2, new Jeito(1.1, 7, 3.5, .025, 0));
                ocupa(.5);
            }
            case NobaraNet.CAIU -> {
                cacos.espirro(r, t, p, v3(0, 1, 0), t, 0, 4, 3, new Jeito(1, 3, 2.5, .03, 0));
                ocupa(.8);
            }
            case NobaraNet.JOGA -> joga = agora;
            case NobaraNet.TRILHA -> trilha = agora;
            case NobaraNet.BATE, NobaraNet.TRILHA_BATE -> martela(fase == NobaraNet.TRILHA_BATE);
            case NobaraNet.RECOLHE -> recolhe(id, quem, pos, dir.x / 20);
            case NobaraNet.GRAMPO -> {
                Prego n = prego(id, pos, dir);
                n.grampo = agora;
                n.estoura = agora + c / 20;
                ocupa(c / 20 + .3);
                if (luzes.isEmpty()) {
                    clareia(p, 0, .25, 2, 4.2, agora);
                }
            }
            case NobaraNet.ESTOURA -> grampo(id, pos, dir, quem);
            case NobaraNet.BONECO -> {
                boneco = agora;
                bonecoBate = -1;
                ocupa(1.3);
            }
            case NobaraNet.BONECO_BATE -> boneco();
            case NobaraNet.ESPINHOS -> ressonancia(p, d, b, quem);
            case NobaraNet.ARMA -> {
                arma = agora;
                alvo = quem;
                ocupa(.5);
            }
            case NobaraNet.MARTELADA -> martelada(id, pos, dir, quem);
            case NobaraNet.LACO -> {
                laco = agora;
                palma = palmaFim = fim = fimBate = -1;
                lacos.clear();
                ocupa(.8);
            }
            case NobaraNet.PALMA -> palmada();
            case NobaraNet.REFLETE -> reflete(p, d);
            case NobaraNet.FINAL -> {
                fim = agora;
                palmaFim = -1;
                lacos.values().forEach(l -> l.fim = agora - l.fim < .3 ? -1 : l.fim);
                ocupa(1);
            }
            case NobaraNet.FINAL_BATE -> finalBate();
            case NobaraNet.FINAL_ALVO -> finalAlvo(p, d, id);
            case NobaraNet.DESISTE -> {
                joga = trilha = arma = boneco = -1;
                if (palma < 0) {
                    laco = -1;
                }
                if (fim >= 0) {
                    palmaFim = agora;
                    fim = -1;
                }
            }
            default -> {
            }
        }
    }

    // ---------- the nails ----------

    private void nasce(int id, Vec3 pos, Vec3 dir, int corpo) {
        if (pregos.containsKey(id)) {
            Prego n = pregos.get(id);
            n.visto = agora;
            if (corpo >= 0 && n.preso && n.corpo < 0 && n.chama < 0) {
                crava(n, pos, dir, corpo, false, pele(corpo));
            }
            return;
        }
        Prego n = prego(id, pos, dir);
        if (corpo >= 0) {
            crava(n, pos, dir, corpo, false, pele(corpo));
            n.cravou = agora - 1;
        } else if (agora - bateu < .12) {
            // out of the ones that were in the air in front of her
            n.voo = emFila ? Voo.ARCO : Voo.RETO;
            n.de = n.em = mundo(emFila ? punhado(nasceram, 1) : solto(nasceram, 1));
            nasceram++;
        }
    }

    // Where one of the three is as she tosses them up (u: 0 her hand, 1 in front of the hammer).
    private Vector3f solto(int i, float u) {
        Vector3f ate = frente((i - 1) * -.24 + .02, 1.36 + .02 * (i - 1 & 1), olhos() ? 1.15 : .92);
        boolean o = olhos();
        return (o ? frente(.26, 1.0, 1.0) : mao(0, 10, -1.5)).lerp(ate, su(u)).add(0, (o ? .2f : .42f) * sin(Math.PI * u) * (1 + .15f * i), 0);
    }

    // And one of the ten of the trail.
    private Vector3f punhado(int i, float u) {
        return (olhos() ? frente(.24, 1.05, 1.1) : mao(0, 10.5, -1)).lerp(frente(.05, 1.25, olhos() ? 1.35 : .8), u).add(eixo(olhar(), (i - 4.5) * .035 * (.4 + u), (i % 3 - 1) * .05 * u, 0));
    }

    // The splash of a nail that goes in.
    private void impacto(Vector3f p, Vector3f d, float quando, double raio, double dura, double puxa, Jeito o, int ferro, int pingo, int caco) {
        Vector3f tr = new Vector3f(d).negate();
        fixa.mancha(r, t, mais(p, tr, .05), raio, quando, dura, 0, tr, puxa);
        cacos.espirro(r, t, p, tr, quando, ferro, pingo, caco, o);
        ocupa(1.1);
    }

    private void martela(boolean fila) {
        joga = trilha = -1;
        bate = bateu = agora;
        emFila = fila;
        nasceram = 0;
        // through her own eyes it is right at the lens: farther off and smaller, so it does not cover what she aims at
        boolean o = olhos();
        Vector3f p = fila ? frente(.05, 1.25, o ? 1.25 : .8) : frente(.02, 1.36, o ? 1.35 : .85), d = olhar(), s = new Vector3f(d).add(0, fila ? .2f : .25f, 0);
        cacos.espirro(r, t, p, s, t, fila ? 40 : 34, fila ? 10 : 8, fila ? 5 : 4, new Jeito(1.2, o ? 7 : 9, 4, .03 * lente(), 0));
        fixa.mancha(r, t, p, o ? .085 : .20, t, .2, 0, d, fila ? .9 : .8);
        clareia(p, 0, .36, 6, 2.6, agora);
    }

    private void chao(Prego n, Vec3 pos, Vec3 dir, boolean fila) {
        crava(n, pos, dir, -1, true, fila ? .15 : .09);
        Vector3f d = norma(dir), cima = Math.abs(d.y) > .6f || fila ? v3(0, d.y > 0 ? -1 : 1, 0) : new Vector3f(d).negate(), p = rel(n.em);
        float q = t + VOO;
        if (fila) {
            p.y = rel(pos).y - .10f;
        } else {
            p = rel(pos);
        }
        fixa.mancha(r, t, mais(p, cima, .06), .17, q, .3, 0, cima, .7);
        cacos.espirro(r, t, p, new Vector3f(cima).add(new Vector3f(d.x, 0, d.z).mul(-.3f)), q, 9, 4, 4, new Jeito(1, 6, 3.5, .028, 0));
        Vector3f x = v3(.13, 1, .21).cross(cima).normalize(), z = new Vector3f(cima).cross(x), base = mais(p, cima, .025);
        for (int k = 0; k < 2; k++) {
            double an = r.d() * 6.28;
            fixa.vei.uma(r, base, mais(mais(base, x, Math.cos(an) * .55), z, Math.sin(an) * .55), new Veia(8, .25, .006, q + .01f, .06f, .55f + .3f * r.f(), 0, 1));
        }
        clareia(p, 0, .34, 6, 2.6, agora + VOO);
    }

    private void pisou(Prego n, Vec3 pos, Vec3 dir, int quem) {
        Entity e = ser(quem);
        Vec3 f = new Vec3(dir.x, 0, dir.z).normalize(), pe = e == null ? pos : e.getPosition(UltCena.parcial()).add(f.scale(-.09 * e.getBbWidth() / .6)).add(0, .05, 0);
        crava(n, pe, new Vec3(f.x * .2, -1, f.z * .2), quem, false, 0);
        Vector3f p = rel(pe);
        float q = t + VOO;
        fixa.mancha(r, t, mais(p, CIMA, .05), .24, q, .34, 0, CIMA, .6);
        cacos.espirro(r, t, p, v3(-f.x * .2, 1, -f.z * .2), q, 10, 10, 8, new Jeito(1.1, 7, 5, .04, 0));
        if (FxConfig.blood() > 0) {
            for (int j = n(14); j > 0; j--) {
                cacos.risco(r, t, p, NobaraPecas.cone(r, CIMA, .9).mul(1.5f + 3 * r.f()), q + .02f * r.f(), .4 + .3 * r.d(), .012 + .02 * r.d(), 3, 12);
            }
        }
        clareia(p, 0, .4, 5, 2, agora + VOO);
        poeira(p, .5, 1.3, .4, 12, agora);
    }

    // One of the called back ones leaves the ground: the same nail to the eye, another to the server.
    private void recolhe(int velho, int novo, Vec3 pos, double espera) {
        Prego o = pregos.get(velho), n = new Prego(novo, pos, new Vec3(0, -1, 0), agora);
        if (o != null) {
            n.de = n.em = onde(o);
            n.dir = o.dir;
        }
        tira(velho);
        pregos.put(novo, n);
        n.voo = Voo.VOLTA;
        n.preso = n.chao = true;
        n.cravou = agora - 5;
        n.chama = agora + espera;
        n.roda = 9 * (r.f() - .5f) * 2;
        n.visao = norma(n.dir);
        Vector3f p = rel(n.em);
        float q = t + (float) espera;
        for (int k = 0; k < 1 + (novo % 4 == 1 ? 1 : 0); k++) {
            double an = r.d() * 6.28;
            fixa.vei.uma(r, v3(Math.cos(an) * .3, 0, Math.sin(an) * .3).add(p), v3((r.d() - .5) * .3, .7 + .75 * r.d(), (r.d() - .5) * .3).add(p), new Veia(16, .34, .008, q, .14f, .36f + .1f * r.f(), 0, 1));
        }
        cacos.espirro(r, t, p, CIMA, q, 4, 5, 3, new Jeito(.8, 5, 4, .03, 0));
        clareia(p, 0, .35, 3, 4.5, n.chama);
    }

    private void volta(Prego n, Vec3 pos, Vec3 dir, int quem) {
        crava(n, pos, dir, quem, false, pele(quem));
        Vector3f p = rel(pos), d = norma(dir), tr = new Vector3f(d).negate();
        float q = t + VOO;
        fixa.mancha(r, t, mais(p, tr, .07), .20 + .06 * r.d(), q, .3 + .1 * r.d(), 0, tr, .7);
        cacos.espirro(r, t, p, tr, q, 10, 9, 7, new Jeito(1, 9, 6, .045, 0));
        for (int j = 0; j < 3; j++) {
            fixa.espinho(r, t, p, NobaraPecas.cone(r, j > 0 ? tr : d, j > 0 ? .8 : .3), j > 0 ? .35 + .5 * r.d() : .9 + .5 * r.d(), .03 + .03 * r.d(), q, .26 + .2 * r.d(), (r.d() - .5) * .3, 0, 0, .04);
        }
        clareia(p, 0, .55, 4, 3.6, agora + VOO);
        Entity e = ser(quem);
        if (e != null && (po == null || agora - poDesde > .3)) {
            poeira(rel(e.position()), .5, 1.3, .4, 12, agora);
        }
    }

    // ---------- the Grampo ----------

    // What is kept in the nail opens in needles of light: two long ones, a side of the body each, and the short ones round them.
    private void grampo(int id, Vec3 pos, Vec3 dir, int i) {
        Prego n = pregos.get(id);
        Vector3f d = norma(dir), p = n == null ? rel(pos) : onde(n, d), tr = new Vector3f(d).negate(), c = mais(p, d, .04);
        tira(id);
        double a = new double[] {1, .833, .733}[i % 3];
        // a pile of them: the later ones are lighter, there are so many
        int mil = i < 3 ? 13 - 2 * i : 6;
        fixa.mancha(r, t, c, .40 * a, t, .46 + .06 * (i % 3), 0, tr, .35);
        for (int k = 0; k < 2; k++) {
            Vector3f q = v3(r.d() - .5, r.d() * .5 - .1, r.d() - .5).mul(.35f).add(k == 0 ? tr : d);
            fixa.espinho(r, t, c, q, (k == 0 ? 1.75 : 2.25) * a * (.9 + .25 * r.d()), (k == 0 ? .13 : .15) * a, t + .005f, .60 + .12 * r.d(), (r.d() - .5) * .12, 0, 0, .05);
        }
        for (int k = 0; k < mil; k++) {
            Vector3f q = NobaraPecas.cone(r, k % 2 == 1 ? tr : d, 1.35);
            double h = r.d();
            fixa.espinho(r, t, mais(c, q, .05), q, (.62 + 1.05 * h * h + .3 * r.d()) * a, (.045 + .055 * r.d()) * a, t + .03f * r.f(), .34 + .30 * r.d(), (r.d() - .5) * .4, 0, 0, .035 + .04 * r.d());
        }
        for (int k = 0; k < (i < 3 ? 3 : 1); k++) {
            fixa.vei.uma(r, c, mais(c, NobaraPecas.cone(r, k > 0 ? tr : d, 1.5), (1.35 + .8 * r.d()) * a), new Veia(16, .30, .008 + .005 * r.d(), t + .02f + .04f * r.f(), .07f + .05f * r.f(), .42f + .25f * r.f(), 0, 2));
        }
        cacos.espirro(r, t, c, tr, t, i < 3 ? 14 : 8, i < 3 ? 26 : 12, i < 3 ? 22 : 10, new Jeito(1.9, 13, 9, .085, 0));
        clareia(p, 0, .62, 5, 4.2, agora);
        baque(p, 1.7, .35, .2, agora);
        if (i == 0) {
            poeira(p, .7, 1.7, .45, 12, agora + .02);
        }
    }

    // ---------- the Ressonância ----------

    // The doll's place in the hand of hers that holds it, in blocks of its own.
    private Matrix4f lugar(float tam) {
        Olhos.querCorpo(dono);
        Matrix4f m = olhos() ? null : Olhos.membro(this, dono, Olhos.MAO_E);
        if (m != null) {
            // (the page's bones are the game's turned half a turn: y up, z ahead)
            return m.scale(1 / 16f, -1 / 16f, -1 / 16f).translate(.4f, -11.5f, 3.2f).rotateX(Mth.HALF_PI).rotateY(Mth.PI).scale(17.0667f * tam);
        }
        Vector3f p = olhos() ? frente(.27, 1.27, .72) : frente(.25, 1.15, .5), f = olhar().negate();
        return new Matrix4f().translation(p).rotateY((float) Math.atan2(f.x, f.z)).rotateX(-.25f).scale((olhos() ? .62f : 1) * tam);
    }

    private void boneco() {
        if (boneco < 0) {
            boneco = agora - .65;
        }
        bonecoBate = bate = agora;
        Matrix4f m = lugar(1);
        Vector3f b = m.transformPosition(v3(0, .07, .05)), f = m.transformDirection(v3(0, 0, 1)).normalize();
        fixa.mancha(r, t, b, olhos() ? .11 : .19, t, .34, 0, new Vector3f(f).add(0, .3f, 0), .6);
        cacos.espirro(r, t, b, new Vector3f(f).add(0, .5f, 0), t, 26, 12, 7, new Jeito(1.3, 7, 4, .03 * lente(), 0));
        clareia(b, 0, .46, 3, 1.8, agora);
        // the energy leaves the doll and finds every nail by a crooked way of its own
        int i = 0;
        for (Prego n : pregos.values()) {
            if (n.corpo < 0 || !n.preso || i >= 9) {
                continue;
            }
            Vector3f p = onde(n, new Vector3f());
            float longe = p.distance(b);
            double calma = Math.min(1, Math.pow(6 / Math.max(6, longe), .8));
            fixa.vei.uma(r, b, p, new Veia(longe > 14 ? 64 : 32, (.16 + .05 * (i % 3)) * calma, .013 - .002 * (i % 3), t + .01f + .012f * i, .085f, .50f + .1f * (i % 3), 0, 3));
            i++;
        }
        ocupa(1.2);
    }

    private void ressonancia(Vector3f p, Vector3f tz, float forca, int i) {
        Vector3f c = mais(p, tz, .1);
        double pw = Math.max(.5, forca);
        if (i == 0 && pregos.values().stream().noneMatch(n -> n.corpo >= 0 && onde(n, new Vector3f()).distance(p) < 1.5f)) {
            // only her blood was on them
            Vector3f b = lugar(1).transformPosition(v3(0, .07, .05));
            fixa.vei.uma(r, b, p, new Veia(32, .16 * Math.min(1, Math.pow(6 / Math.max(6, p.distance(b)), .8)), .013, t - .07f, .085f, .5f, 0, 3));
        }
        fixa.mancha(r, t, c, .30 + .05 * i, t, .45, 0, tz, .4);
        Vector3f m = eixo(tz, (r.d() - .5) * .25, .15 + .1 * (1 - i), 1);
        fixa.espinho(r, t, c, m, 2.6 + 1.6 * pw - .5 * i, .15 + .03 * r.d(), t, 1.15 + .3 * pw, .10 - .13 * i, 1, 0, .07);
        int n = 4 + i;
        for (int k = 0; k < n; k++) {
            double a = k / (double) n * 2 * Math.PI + r.d() * .9, g = r.d(), h = .8 + .5 * r.d();
            Vector3f e = new Vector3f(m).normalize().mul((float) (k % 2 == 1 ? .15 : .55 + .4 * r.d())).add(eixo(tz, Math.cos(a) * 1.15 * h, (Math.sin(a) * .8 + .25) * h, 0));
            fixa.espinho(r, t, c, e, 1.15 + 1.45 * g, .055 + .055 * r.d(), t + .02f + .05f * r.f(), .85 + .45 * r.d(), (r.d() - .5) * .7, 1, 0, .06 + .05 * r.d());
        }
        for (int k = 0; k < 3; k++) {
            fixa.vei.uma(r, c, mais(c, NobaraPecas.cone(r, tz, 1.7), 1.1 + .9 * r.d()), new Veia(16, .30, .007 + .005 * r.d(), t + .03f + .05f * r.f(), .09f, .5f + .35f * r.f(), 0, 2));
        }
        cacos.espirro(r, t, c, tz, t, 0, 26, 20, new Jeito(1.5, 12, 9, .075, 0));
        ocupa(1.9);
        if (i == 0) {
            clareia(mais(p, tz, .6), 0, .65, 2.2, 4.5, agora);
            baque(mais(p, tz, .2), 2.4, .4, .22, agora);
            poeira(p, .8, 2.2, .5, 12, agora + .02);
        }
    }

    // ---------- the Martelada ----------

    private void martelada(int id, Vec3 pos, Vec3 dir, int quem) {
        arma = -1;
        bate = agora;
        Prego n = prego(id, pos, dir);
        crava(n, pos, dir, quem, false, pele(quem));
        n.cravou = agora;
        n.desde = agora - 1;
        Entity e = ser(quem);
        segue.zera();
        levou = quem;
        levouDe = e == null ? pos : e.getPosition(UltCena.parcial());
        Vector3f d = norma(dir), p = rel(n.em), tr = new Vector3f(d).negate(), f = mais(p, tr, .34), c = mais(p, d, .12), leva = new Vector3f(d).mul(5);
        fixa.mancha(r, t, f, .20, t, .22, 0, tr, .3);
        segue.mancha(r, t, c, .34, t + .02f, .42, 0, d, .8);
        segue.espinho(r, t, mais(c, d, -.15), d, 3.1, .20, t + .01f, .62, .03, 0, 0, .045);
        for (int k = 0; k < 9; k++) {
            Vector3f q = NobaraPecas.cone(r, d, .30 + .65 * r.d());
            double g = r.d();
            segue.espinho(r, t, c, q, .7 + 1.3 * g * g, .035 + .05 * r.d(), t + .015f + .03f * r.f(), .32 + .3 * r.d(), (r.d() - .5) * .35, 0, 0, .04 + .03 * r.d());
        }
        for (int k = 0; k < 4; k++) {
            segue.vei.uma(r, c, mais(c, NobaraPecas.cone(r, d, .9), 1.3 + .9 * r.d()), new Veia(16, .28, .008 + .005 * r.d(), t + .03f + .04f * r.f(), .08f, .4f + .3f * r.f(), 0, 2));
        }
        cacos.espirro(r, t, f, new Vector3f(tr).add(0, .3f, 0), t, 70, 0, 4, new Jeito(1.35, 11, 5, .03, 0));
        // what comes out of the back goes with the push
        Vector3f s = mais(c, d, .2);
        for (int i = n(30); i > 0; i--) {
            double g = r.d();
            cacos.risco(r, t, s, NobaraPecas.cone(r, d, 1.26).mul(13 * (.25f + .8f * r.f())).add(leva), t + .02f + .03f * r.f(), .22 + .35 * r.d(), .008 + .02 * g * r.d(), 1, 4);
        }
        for (int i = n(20); i > 0; i--) {
            double g = r.d();
            cacos.lasca(r, t, mais(s, NobaraPecas.cone(r, d, 3), .08), NobaraPecas.cone(r, d, 1.44).mul(9 * (.2f + r.f())).add(leva), t + .02f + .02f * r.f(), .35 + .6 * r.d(), .07 * (.35 + 1.1 * g * r.d()), 0, 3);
        }
        if (FxConfig.blood() > 0) {
            for (int i = n(46); i > 0; i--) {
                double q = .16 * r.d() * r.d(), g = r.d();
                cacos.risco(r, t, mais(c, d, .3 + 2.1 * (1 - Math.exp(-5 * q))), NobaraPecas.cone(r, new Vector3f(d).add(0, .25f, 0), .75).mul(2 + 5 * r.f()).add(new Vector3f(d).mul(3)), t + .01f + (float) q, .5 + .5 * r.d(), .012 + .034 * g * r.d(), 3, 12);
            }
        }
        clareia(mais(p, d, .9), 0, .7, 4, 3.6, agora);
        baque(f, 1.6, .4, .18, agora);
        poeira(e == null ? p : mais(rel(levouDe), d, .3), .5, 1.5, .4, 12, agora + .01);
        ocupa(1.6);
    }

    // ---------- the ult ----------

    private void palmada() {
        palma = bate = agora;
        if (laco < 0) {
            laco = agora - .55;
        }
        Vector3f d = new Vector3f(), p = palma(d), s = new Vector3f(d).negate().add(0, .5f, 0);
        fixa.mancha(r, t, p, olhos() ? .12 : .20, t, .38, 1, s, .7);
        sangue(p, new Vector3f(d).negate().add(0, .7f, 0), t, 26, 4, lente());
        cacos.espirro(r, t, p, s, t, 22, 12, 7, new Jeito(1.2, 7, 4, .035 * lente(), 1));
        clareia(p, 1, .56, 5, 2.4, agora);
    }

    private void reflete(Vector3f p, Vector3f tz) {
        Vector3f c = mais(p, tz, .1);
        int l = r.d() < .5 ? 0 : 1;
        fixa.mancha(r, t, c, .28, t, .4, 1, tz, .6);
        fixa.espinho(r, t, c, eixo(tz, (l - .5) * .5, .2, 1), 1.7 + .3 * r.d(), .10, t, .7, .15 - .3 * l, 1, 1, .07);
        for (int k = 0; k < 4; k++) {
            fixa.espinho(r, t, c, NobaraPecas.cone(r, tz, 1.4), .6 + .6 * r.d(), .04 + .03 * r.d(), t + .03f * r.f(), .45 + .25 * r.d(), (r.d() - .5) * .6, 1, 1, .06);
        }
        cacos.espirro(r, t, c, tz, t, 0, 14, 12, new Jeito(1.4, 10, 7, .06, 1));
        clareia(p, 1, .5, 4, 2.4, agora);
        ocupa(1);
    }

    private void finalBate() {
        fimBate = bate = agora;
        Vector3f d = new Vector3f(), p = palma(d), s = new Vector3f(d).negate().add(0, .5f, 0);
        fixa.mancha(r, t, p, olhos() ? .16 : .30, t, .5, 1, s, .9);
        sangue(p, new Vector3f(d).negate().add(0, .8f, 0), t, 40, 6, lente());
        cacos.espirro(r, t, p, s, t, 36, 24, 14, new Jeito(1.4, 10, 6, .05 * lente(), 1));
        lacos.values().forEach(l -> l.pulsos[0] = agora - .18);
        ocupa(1.3);
    }

    // Red and black, far bigger than the Ressonância's, with three cyan needles in the middle. i: which of the tied ones this is.
    private void finalAlvo(Vector3f p, Vector3f tz, int i) {
        float q = t + .02f;
        // with several of them at once each has a little less round the big four
        double cheio = i == 0 ? 1 : .6;
        Vector3f g = mais(p, tz, .2).add(0, -.05f, 0);
        fixa.mancha(r, t, g, .62, q, .75, 1, tz, .5);
        double[][] grandes = {{.05, .22, 1, 5.2, .26, .10}, {-.62, .50, .8, 4.0, .20, -.16}, {.70, .30, .75, 4.3, .21, .18}, {-.25, -.02, 1, 3.4, .16, -.12}};
        for (int k = 0; k < 4; k++) {
            double[] o = grandes[k];
            fixa.espinho(r, t, g, eixo(tz, o[0] + (r.d() - .5) * .12, o[1] + (r.d() - .5) * .08, o[2]), o[3], o[4], q + .012f * k, 1.75 + .2 * r.d(), o[5], 1, 1, .08);
        }
        for (int k = 0; k < 15 * cheio; k++) {
            double a = k * 2.4 + r.d() * .8, h = r.d();
            Vector3f e = eixo(tz, Math.cos(a) * 1.1, Math.sin(a) * .85 + .25, .15 + .6 * r.d());
            fixa.espinho(r, t, mais(g, e, .06), e, 1.2 + 1.9 * h, .06 + .07 * r.d(), q + .01f + .06f * r.f(), 1.15 + .6 * r.d(), (r.d() - .5) * .7, 1, 1, .06 + .05 * r.d());
        }
        for (int k = 0; k < 17 * cheio; k++) {
            double h = r.d();
            fixa.espinho(r, t, g, NobaraPecas.cone(r, k % 4 > 0 ? tz : new Vector3f(tz).negate().add(0, .3f, 0), 1.6), 1.0 + 2.1 * h * h + .4 * r.d(), .07 + .08 * r.d(), q + .03f * r.f(), .42 + .35 * r.d(), (r.d() - .5) * .3, 0, 1, .045);
        }
        double[][] azuis = {{.55, .75, .5}, {-.95, .12, .35}, {.75, -.18, .6}};
        for (int k = 0; k < 3; k++) {
            fixa.espinho(r, t, g, eixo(tz, azuis[k][0], azuis[k][1], azuis[k][2]), 2.6 + .5 * k * r.d(), .12 + .02 * k, q + .03f + .02f * k, .75 + .1 * k, 0, 0, 0, .06);
        }
        for (int k = 0; k < 9 * cheio; k++) {
            fixa.vei.uma(r, g, mais(g, NobaraPecas.cone(r, tz, 1.8), 1.6 + 1.8 * r.d()), new Veia(16, .30, .009 + .007 * r.d(), q + .01f + .06f * r.f(), .1f, .7f + .5f * r.f(), 1, 3));
        }
        cacos.espirro(r, t, g, tz, q, 0, (int) (70 * cheio), (int) (64 * cheio), new Jeito(1.7, 16, 12, .11, 1, 4));
        sangue(g, new Vector3f(tz).add(0, .4f, 0), q + .01f, (int) (46 * cheio), 8, 1);
        baque(mais(p, tz, .2), 3.6, .5, .28, agora + .02);
        if (i == 0) {
            clareia(mais(p, tz, .4), 1, .85, 1.7, 6, agora);
            poeira(p, 1.1, 3.4, .7, 13, agora + .02);
        }
        ocupa(2.2);
    }

    // ---------- this frame ----------

    @Override
    boolean quieto() {
        return agora > ocupado;
    }

    private boolean nada() {
        return pregos.isEmpty() && agora > ocupado && boneco < 0 && laco < 0 && joga < 0 && trilha < 0 && arma < 0 && lacos.isEmpty();
    }

    @Override
    float fim() {
        return agora - parado > .4 ? t - 1 : 1.0e9f;
    }

    @Override
    float peso() {
        return 1;
    }

    @Override
    Vec3 centro() {
        return mundo(foco);
    }

    @Override
    void quadro(double agora) {
        this.agora = agora;
        // what she was about to do and never did
        joga = agora - joga > .8 ? -1 : joga;
        trilha = agora - trilha > .7 ? -1 : trilha;
        arma = agora - arma > .6 ? -1 : arma;
        boneco = agora - boneco > 1.4 ? -1 : boneco;
        if (!nada()) {
            parado = agora;
        }
        ferros.comeca();
        cometas.comeca();
        Entity e = entidade();
        float claro = luzDo(e == null ? ancora : e.position().add(0, 1, 0));
        luzAqui = claro;
        naMao(claro);
        cravados();
        ult(claro);
        Entity l = ser(levou);
        if (l != null) {
            segue.segue(rel(l.getPosition(UltCena.parcial())).sub(rel(levouDe)));
        }
        luz();
        baques.removeIf(b -> agora - b.desde > b.dura);
        for (Baque b : baques) {
            float q = (float) (agora - b.desde) / b.dura;
            if (q > 0) {
                Tinta.dobra(mundo(b.p), b.raio, b.forca * (1 - q), 2, eo(q, 2) * .95f);
            }
        }
        volLiga = false;
        if (po != null) {
            anel(po, (float) (agora - poDesde), poDura, poAbre, poForca, poPassos);
        }
    }

    private float luzAqui = 1;

    // The ones she still has in her hands or in the air in front of her.
    private void naMao(float claro) {
        if (joga >= 0) {
            for (int i = 0; i < 3; i++) {
                float u = cl((float) (agora - joga - .06) / .29f, 0, 1);
                if (agora - joga < .06) {
                    continue;
                }
                double g = (1 - u) * (5 + i * 1.7);
                Vector3f p = solto(i, u), d = eixo(olhar(), Math.sin(g * .8) * .8 * (1 - u), Math.sin(g) * (1 - u * u), Math.cos(g) * u + u * u * 1.5);
                d = d.lengthSquared() < 1.0e-6f ? olhar() : d;
                d.lerp(olhar(), u * u);
                ferros.um(p, d, i * 1.3f, FERRO, .35f * u, 0, i * 3.7f, claro);
                cometas.um(p, d, .5f, .25f * (u - .3f), i * 7.31f + 2);
            }
            ocupa(.1);
        }
        if (trilha >= 0 && agora - trilha > .02) {
            float u = su((float) (agora - trilha) / .17f);
            for (int i = 0; i < 10; i++) {
                ferros.um(punhado(i, u), eixo(olhar(), (i - 4.5) * .04, .2 * (1 - u), 1), i * 1.3f, FERRO, .5f * u, 0, i * 3.7f, claro);
            }
            ocupa(.1);
        }
        Entity a = ser(alvo);
        if (arma >= 0 && a != null && agora - arma > .04) {
            // from her hand to their chest
            float u = su((float) (agora - arma) / .2f);
            Vector3f d = norma(new Vec3(a.getX(), 0, a.getZ()).subtract(entidade() == null ? Vec3.ZERO : new Vec3(entidade().getX(), 0, entidade().getZ())));
            Vector3f p = rel(a.getPosition(UltCena.parcial()).add(0, a.getBbHeight() * .7, 0)).add(new Vector3f(d).mul(-a.getBbWidth() * .33f - .16f));
            p = mao(0, 10.5, -1.5).lerp(p, u);
            d.add(0, -.3f * (1 - u), 0);
            ferros.um(p, d, 1.3f, FERRO, .5f + .8f * u, 0, 3.7f, claro);
            cometas.um(p, d, .6f, .5f * u, 9.31f);
            ocupa(.1);
        }
    }

    private void cravados() {
        Vec3 olho = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        float puxa = bonecoBate < 0 ? 0 : su((float) (agora - bonecoBate) / .1f) * ex(agora - bonecoBate - .1, 3);
        boolean vermelho = palma >= 0 && agora - palma > .3, acabou = fimBate >= 0;
        for (Iterator<Prego> it = pregos.values().iterator(); it.hasNext();) {
            Prego n = it.next();
            if (agora - n.visto > 2.5 || n.some >= 0 && agora - n.some > .06 || n.corpo >= 0 && ser(n.corpo) == null || n.grampo >= 0 && agora - n.estoura > .5) {
                it.remove();
                mortos.addLast(n.id);
                continue;
            }
            Vector3f d = new Vector3f(), p = onde(n, d);
            float quente, i = n.sem, a = (float) (agora - n.cravou), pal = 0;
            double t = this.t;
            Vec3 m = mundo(p);
            if (m.distanceToSqr(olho) > 128 * 128) {
                continue;
            }
            float claro = luzDo(m.subtract(n.dir.scale(.3)));
            float giro = n.giro;
            if (!n.preso) {
                if (n.chama > 0 && agora - n.chama < .24) {
                    // off the ground, turning on itself till it points at them
                    float u = cl((float) (agora - n.chama) / .2f, 0, 1), h = eo(u, 3);
                    n.visao.lerp(d, 1 - ex(dt, 16)).normalize();
                    ferros.um(p, n.visao, giro + (1 - h) * n.roda, FERRO, .5f + .8f * u, 0, i, claro);
                    cometas.um(p, n.visao, .35f + .35f * u, .7f * u, i);
                } else {
                    ferros.um(p, d, giro + (float) (agora % 100) * 40, FERRO, n.voo.quente, 0, i, claro);
                    cometas.um(p, d, Math.min(n.voo.cauda, n.voo.nasce + (float) n.andou), n.voo.forca, i);
                }
                ocupa(.1);
                continue;
            }
            if (a < 0) {
                ferros.um(p, d, giro, FERRO, .9f, 0, i, claro);
                cometas.um(p, d, n.voo.cauda * .96f, n.voo.forca, i);
                ocupa(.1);
                continue;
            }
            if (n.chao) {
                float vem = n.chama > 0 ? su((float) (agora - n.chama + .1) / .1f) : 0;
                quente = .45f + .7f * ex(a, 5) + .12f * sin(t * 5 + i) + .5f * vem;
                cometas.um(mais(p, d, -.12), d, .42f + .08f * sin(t * 6 + i * 2.1), .34f + .25f * ex(a, 5) + .2f * vem, i);
            } else if (n.grampo >= 0) {
                float g = su((float) ((agora - n.grampo) / Math.max(.05, n.estoura - n.grampo))), tr = .012f * g * sin(t * 160 + i);
                p.add(tr, tr, 0);
                quente = .28f + 1.6f * g + .10f * sin(t * 7 + i);
                cometas.um(mais(p, d, -.05), d, .75f, .9f * g, i);
            } else {
                quente = .28f + .6f * ex(a, 6) + .10f * sin(t * 7 + i) + 1.5f * puxa;
                if (a < .13f && n.voo != null && n.andou > .5) {
                    cometas.um(p, d, n.voo.cauda * (1 - a / .13f) + .1f, 1 - a / .13f, i);
                } else if (puxa > .02f) {
                    cometas.um(mais(p, d, -.05), d, .7f, puxa, i);
                }
                if (vermelho && n.corpo >= 0) {
                    pal = 1;
                    quente = .3f + .12f * sin(t * 7 + i) + (acabou ? 1.3f * ex(agora - fimBate, 2) : 0);
                }
            }
            ferros.um(p, d, giro, FERRO, quente, pal, i, claro);
        }
        while (mortos.size() > 96) {
            mortos.removeFirst();
        }
    }

    // The nail in her palm and the threads.
    private void ult(float claro) {
        if (laco < 0) {
            return;
        }
        double q = agora - laco;
        if (palma < 0 && q > 1.2) {
            laco = -1;
            return;
        }
        float some = palmaFim >= 0 && fim < 0 ? su((float) (agora - palmaFim) / .3f) : fimBate >= 0 ? su((float) (agora - fimBate - 1) / .3f) : 0;
        if (some >= 1 || fim >= 0 && fimBate < 0 && agora - fim > 1.5) {
            laco = palma = palmaFim = fim = fimBate = -1;
            lacos.clear();
            return;
        }
        Vector3f d = new Vector3f(), p = palma(d);
        float f = fimBate >= 0 ? ex(agora - fimBate, 2) : 0, esc = (olhos() ? .55f : .9f) * (1 - some);
        if (q > .1) {
            float u = palma < 0 ? 1 - su((float) (q - .1) / .25f) : 0, s = palma < 0 ? .17f : fimBate < 0 ? .05f : 0;
            float quente = palma < 0 ? .2f : .3f + 1.2f * ex(agora - palma, 4) + 1.4f * f + .15f * sin(t * 6);
            if (esc > .02f) {
                ferros.um(mais(p, d, (-u * .3 - s + .10) * (olhos() ? .6 : 1)), d, 2.8f, esc, quente, palma < 0 ? 0 : 1, 25.9f, claro);
            }
        }
        if (palma >= 0) {
            ocupa(.12);
        }
    }

    // The strongest of what shines now lights the place; the next one after it, too.
    private void luz() {
        luzes.removeIf(l -> agora - l.desde > 4.5 / l.morre);
        Luz a = null;
        float fa = .004f;
        List<Luz> todas = new ArrayList<>(luzes);
        double t0 = agora;
        if (boneco >= 0 && bonecoBate < 0) {
            todas.add(new Luz(mao(0, 11, -3), 0, .16f * su((float) (agora - boneco) / .4f), 1, 1.8f, t0));
        }
        if (arma >= 0) {
            todas.add(new Luz(frente(0, 1.2, .8), 0, .15f * su((float) (agora - arma) / .2f), 1, 1.5f, t0));
        }
        if (palma >= 0 && palmaFim < 0) {
            todas.add(new Luz(mao(.6, 9.2, -2), 1, .16f * (fimBate < 0 ? 1 : ex(agora - fimBate, 3)), 1, 2.4f, t0));
        }
        for (Prego n : pregos.values()) {
            if (!n.preso && n.chama < 0 && todas.size() < 24) {
                todas.add(new Luz(onde(n, new Vector3f()), 0, .3f, 1, 2.4f, t0));
            }
        }
        for (Luz l : todas) {
            float f = agora < l.desde ? 0 : l.forca * ex(agora - l.desde, l.morre);
            if (f > fa) {
                fa = f;
                a = l;
            }
        }
        if (a == null) {
            luz(foco, .4f, 1, 0);
            Entity e = entidade();
            if (e != null && agora > ocupado) {
                foco = rel(e.getPosition(UltCena.parcial()));
            }
            return;
        }
        foco = new Vector3f(a.p);
        cor(a.pal == 1 ? SANGUE : CIANO);
        luz(a.p, .4f, a.alcance, fa * .6f);
    }

    // ---------- drawing ----------

    @Override
    void malhas() {
        solidas = true;
        cacos.desenha(this, t, luzAqui);
        ferros.desenha(this, t);
        double q = agora - boneco;
        if (boneco >= 0) {
            float tem = su((float) q / .12f) * (1 - su((float) (q - 1.05) / .15f));
            if (tem > .01f) {
                float bateu = bonecoBate < 0 ? -1 : (float) (agora - bonecoBate);
                Matrix4f m = lugar(tem);
                palha.desenha(this, m, bateu >= 0 ? ex(bateu, 3.5) + .1f : .12f * su((float) q / .5f), luzAqui);
                if (tem > .3f) {
                    // its own little nail, driven in by the hammer
                    float f = bateu >= 0 ? .015f : .10f + .05f * (1 - su((float) (q - .60) / .05f));
                    Vector3f p = m.transformPosition(v3(0, .07, .025 + f)), d = m.transformPosition(v3(0, .07, 0)).sub(p);
                    miudo.comeca();
                    miudo.um(p, d, 6.5f, .62f * (olhos() ? .62f : 1) * tem, bateu >= 0 ? 1.4f * ex(bateu, 4) : .3f, 0, 18.5f, luzAqui);
                    miudo.desenha(this, t);
                }
            }
        }
    }

    private final Pregos miudo = new Pregos();

    @Override
    void frente() {
        cometas.desenha(this, t);
        fios();
        fixa.desenha(this, t);
        segue.desenha(this, t);
        if (bate >= 0 && agora - bate < .5 && !olhos()) {
            // the iron of her hammer keeps a little of it
            Olhos.querCorpo(dono);
            Vector3f m = Olhos.membro(this, dono, Olhos.MAO, -1, 9.73f, -6.77f);
            if (m != null) {
                martelo.desenha(this, m, .34f, .5f * ex(agora - bate, 9));
            }
        }
    }

    private void fios() {
        if (palma < 0) {
            return;
        }
        Vector3f p = palma(new Vector3f());
        float tenso = fim < 0 ? 0 : su((float) (agora - fim) / .4f) * (fimBate < 0 ? 1 : ex(agora - fimBate, 4));
        for (Iterator<Map.Entry<Integer, Laco>> it = lacos.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Integer, Laco> par = it.next();
            Laco l = par.getValue();
            float vivo = fimBate >= 0 ? 1 - su((float) (agora - fimBate - .1) / .45f) : l.fim >= 0 ? 1 - su((float) (agora - l.fim) / .3f) : 1;
            if (l.ate == null || vivo <= 0 || fim < 0 && agora - l.visto > 1) {
                if (agora - l.visto > 1 || vivo <= 0) {
                    it.remove();
                }
                continue;
            }
            // to her nail in them, where it is drawn
            Vector3f ate = null;
            for (Prego n : pregos.values()) {
                if (n.corpo == par.getKey()) {
                    ate = onde(n, new Vector3f());
                    break;
                }
            }
            if (ate == null) {
                Entity e = ser(par.getKey());
                ate = e == null || fimBate >= 0 ? rel(l.ate) : rel(e.getPosition(UltCena.parcial()).add(0, e.getBbHeight() * .75, 0));
            } else {
                l.ate = mundo(ate);
            }
            float[] pu = {-9, 0, -9, 0, -9, 0};
            for (int i = 0; i < 3; i++) {
                float u = (float) (agora - l.pulsos[i]) / .2f;
                if (fimBate >= 0 && i == 0) {
                    u = (float) (agora - fimBate + .02) / .06f;
                    if (u > 0 && u < 4) {
                        pu[0] = Math.min(u, 1);
                        pu[1] = 1.6f * (1 - su((u - 1) / 3));
                    }
                } else if (u > 0 && u < 1.6f) {
                    pu[i * 2] = u;
                    pu[i * 2 + 1] = 1.1f * (1 - su((u - 1) / .6f));
                }
            }
            fio.desenha(this, t, p, ate, su((float) (agora - Math.max(palma + .03, l.desde)) / .3f), tenso, vivo, pu);
        }
    }

    @Override
    void livra() {
        super.livra();
        fixa.livra();
        segue.livra();
        cacos.livra();
        cometas.livra();
        ferros.livra();
        miudo.livra();
        palha.livra();
        fio.livra();
        martelo.livra();
    }
}
