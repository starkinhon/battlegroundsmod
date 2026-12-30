// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of Freeza Poder Total, the final boss (forja/freeza-boss-remake/site/golpes, approved whole 2026-12-30): pink ki with a
// white heart, the sky that closes over the big ones, orange fire only when it comes out of the planet. The server says each
// moment (FzNet.cena); what happens between two of them runs by the page's formulas.
abstract class AtoFreeza extends UltAto {
    static final float TK = .05f;
    static final float[] ROSA = {1, .22f, .62f};
    // everybody's far enough: a move that lost its server never stays longer than this without a word
    private static final float MUDO = 12;

    final int golpe;
    float dt;
    private double antes = -1;
    private final List<Lote> soltos = new ArrayList<>();
    private Lascas pedras;
    // the balls, discs and beams of the server's stream this one draws itself
    private final int[] fluxos = {-1, -1};
    // the last time the server spoke
    float falou;

    AtoFreeza(String nome, int golpe, int dono, Vec3 onde, Vec3 dir, double agora, float quando) {
        super(nome, dono, onde, agora);
        this.golpe = golpe;
        cena = "freeza";
        bloom = .24f;
        acerta(agora, quando);
        t = falou = quando;
        if (dir != null && dir.horizontalDistanceSqr() > 1.0e-6) {
            rumo(dir.x, dir.z);
        } else {
            rumoDe(entidade());
        }
        pe = rel(onde);
        v.set("uAmb", .42f, .28f, .42f).set("uFogE", .36f, .10f, .22f).set("uRim", .5f).set("uEsc", .5f).set("uTinge", 1).set("uDes", .18f).set("uFogoC", 0).set("uEstr", 0).set("uRosa", 0)
                .set("uAro", 0, 0, 0, 0).set("uVa", 0, 0, 1, 1).set("uVb", 0, 0, 0, 1);
        luzes(1, .22f, .62f);
        ceu(.055f, .012f, .060f, .40f, .05f, .20f, .92f, .26f, .52f);
    }

    // ---------- the server ----------

    // One of the server's moments: this act's clock goes to where the page has it.
    abstract void fase(int fase, Vec3 pos, Vec3 dir, float b, float c, double agora);

    void marco(double agora, float quando) {
        acerta(agora, quando);
        tempo(agora);
        falou = t;
    }

    void ouve(double agora) {
        tempo(agora);
        falou = t;
    }

    void fluxo(int a, int b) {
        fluxos[0] = a;
        fluxos[1] = b;
    }

    // Is this stream's old look out while this act shows?
    boolean guarda(int kind, int id) {
        return (kind == SubNet.SAW || kind == SubNet.DEATH_BALL || kind == SubNet.KI_BEAM || kind == FzNet.ISLAND) && (id == fluxos[0] || id == fluxos[1]);
    }

    DbFx.Ponto ponto(int kind, int qual) {
        return DbFx.ponto(kind, fluxos[qual], UltCena.parcial());
    }

    @Override
    float fim() {
        return falou + MUDO;
    }

    // ---------- the sky and the lights ----------

    void luzes(float r, float g, float b) {
        v.set("uCorL", r, g, b).set("uQ1", .62f, .02f, .34f).set("uQ2", 1.1f, .62f, .92f).set("uOndaC", 1.05f, .38f, .78f);
    }

    void fogo() {
        v.set("uCorL", 1, .40f, .10f).set("uQ1", .82f, .12f, .02f).set("uQ2", 1.12f, .66f, .14f).set("uOndaC", 1.1f, .52f, .16f);
    }

    void ceu(float zr, float zg, float zb, float hr, float hg, float hb, float nr, float ng, float nb) {
        v.set("uZen", zr, zg, zb).set("uHor", hr, hg, hb).set("uNuv", nr, ng, nb);
    }

    void luz(Vector3f p, float raio, float alcance, float quanto) {
        v.set("uBola", p.x, p.y, p.z).set("uBr", raio).set("uAlc", alcance).set("uLuz", quanto * cc);
    }

    void luz2(Vector3f p, float alcance, float quanto) {
        v.set("uBola2", p.x, p.y, p.z).set("uCorL2", ROSA).set("uAlc2", alcance).set("uLuz2", quanto * cc);
    }

    // How dark it gets. Under Namek's red sky no move of his opens it back to the day.
    void escuro(float k) {
        float d = UltCena.namek(dono);
        v.set("uDark", Math.max(k * cc, .86f * d));
    }

    // Its sky is past its darkest: Namek's comes back in its place.
    private boolean descendo() {
        return pico > .3f && t > falou + 1 && v.get("uDark") <= .87f && UltCena.namek(dono) > 0;
    }

    @Override
    float vale() {
        return UltCena.namek(dono) <= .5f ? 1 : pequeno() || cortado() || descendo() ? 0 : 1;
    }

    // One of the light moves: while Namek falls apart it lends its light to that sky instead of taking it.
    boolean pequeno() {
        return true;
    }

    @Override
    boolean duasLuzes() {
        return true;
    }

    // ---------- the volumes ----------

    // The dust that opens in a ring.
    void anel(Vector3f c, float q, float dura, float abre, float e, int passos) {
        if (q <= 0 || q > dura) {
            return;
        }
        volLiga = true;
        this.passos = passos;
        float r = .3f + abre * (1 - exp(-q * 5 / (float) Math.sqrt(dura)));
        // at night it is only as light as the sky lets it be
        v.set("uPoN", 1 - v.get("uDia")).set("uPo", c.x, c.z, r, q).set("uPq", e, abre, dura, c.y).set("uVS", c.x, c.y + .6f, c.z, r + 3 * e).set("uPiso", c.y - 2);
    }

    private static final float[] SEM_COLUNA = {0, 0, 0, 0};
    float[] cupula = {1, .7f, 1, .1f}, coluna = SEM_COLUNA;

    void massa(float r, float g, float b, int pal, float[] cupula, float[] coluna) {
        this.cupula = cupula;
        this.coluna = coluna;
        // the fire is soft: worked out coarser than the rest
        parte = 3;
        v.set("uFum", r, g, b).set("uPal", pal);
    }

    // The explosion: a dome of fire whose smoke is born inside it.
    void explosao(Vector3f c, float r, float e, float ra, float calor, float fq, float piso) {
        volLiga = true;
        float[] d = cupula, m = coluna;
        float q = Math.max(0, e - m[3]), h = m[0] * (1 - exp(-q * .95f)), al = Math.max(d[1] * 1.2f, h + m[1] * .85f), la = Math.max(d[0] + d[3] * 1.4f, m[1] * 1.2f) * 1.08f, cy = al * .42f;
        v.set("uDo", d).set("uMo", m).set("uCe", c.x, c.y, c.z, r).set("uKe", e, ra, calor, fq)
                .set("uVS", c.x, c.y + r * cy, c.z, r * Math.max((float) Math.hypot(la, cy), al - cy + .15f)).set("uTeto", c.y + r * (al + .2f)).set("uPiso", piso);
    }

    // ---------- the pieces ----------

    <T extends Lote> T lote(T l) {
        soltos.add(l);
        return l;
    }

    Lote feito(Lote l) {
        // what was still to be born when it was cut never comes
        l.u.set("uLim", cortado() ? tc : 1.0e6f);
        l.desenha(this, t);
        return l;
    }

    // Sparks out of a burst.
    void faiscas(Brasas b, UltGl.Sorte r, Vector3f p, int quantas, float v0, float v1, float cima, float t, float solta, float d0, float d1, float g0, float g1, float vai) {
        for (int i = n(quantas); i > 0; i--) {
            Vector3f d = FreezaPecas.solto(r);
            if (cima >= 0) {
                d.y = Math.abs(d.y) + cima;
            }
            b.mais(this.t, p, d.mul(v0 + v1 * r.f()), t + solta * r.f(), d0 + d1 * r.f(), g0 + g1 * r.f(), vai);
        }
    }

    // Stones of the ground that come loose while he gathers.
    void pedras(Lascas l) {
        pedras = l;
    }

    // since the blow that throws them (-1 = none yet)
    float jogou() {
        return -1;
    }

    // how far out and how high the blow throws them
    float[] joga(float q) {
        return new float[] {0, 0};
    }

    @Override
    boolean blocos(Vec3 cam) {
        if (pedras == null || jogou() > 1.8f || th > 1.3f) {
            return false;
        }
        float q = jogou();
        if (q > 0) {
            float[] j = joga(q);
            pedras.joga(cam, t, t - q, j[0], j[1], 1 - su((q - .7f) / .6f));
        } else {
            pedras.desenha(cam, t, tc, th);
        }
        return true;
    }

    static int n(int cheio) {
        return FxConfig.effectQuality() < 2 ? cheio / 2 : cheio;
    }

    static float sin(double x) {
        return (float) Math.sin(x);
    }

    static float cos(double x) {
        return (float) Math.cos(x);
    }

    // a light or a jolt that starts at q = 0 and dies off
    static float bate(float q, float a, float k) {
        return q > 0 ? a * exp(-q * k) : 0;
    }

    // ---------- where he is ----------

    static final Vector3f LONGE = new Vector3f(0, -900, 0);

    // The hand the server throws from, where he is drawn now.
    Vector3f mao(float frente) {
        if (entidade() instanceof LivingEntity e) {
            Vec3 h = DbCommon.hand(e).subtract(e.position()).add(e.getPosition(UltCena.parcial()));
            return rel(h).add(rx * frente, 0, rz * frente);
        }
        return la(-.34f, 1.42f, .86f);
    }

    // The ground under a point of this act, or the height given when there is none near.
    float chao(float x, float z, float y, float folga) {
        float h = UltCena.chao(ancora, x, z, y);
        return Math.abs(h - y) > folga ? y : h;
    }

    // The page's turn, as an angle round +Y.
    float yaw() {
        return (float) Math.atan2(rx, rz);
    }

    // A direction of the page in this place.
    Vector3f para(float x, float y, float z) {
        return new Vector3f(x * rz + z * rx, y, -x * rx + z * rz);
    }

    @Override
    void passa(double agora) {
        dt = antes < 0 ? 0 : (float) Math.max(0, Math.min(.1, agora - antes));
        antes = agora;
    }

    // ---------- what the engine asks ----------

    @Override
    boolean bolaCerta() {
        return true;
    }

    // He is a boss: nobody's camera is his to move.
    @Override
    boolean semCamera() {
        return true;
    }

    @Override
    void camera(Lente c, float nivel) {
    }

    @Override
    boolean minha(String skill) {
        return false;
    }

    @Override
    boolean cobre(String skill) {
        return false;
    }

    // What the line between two skies looks like on his side.
    float[] cor() {
        return new float[] {1.1f, .28f, .72f};
    }

    @Override
    void livra() {
        soltos.forEach(Lote::livra);
    }

    static AtoFreeza novo(int golpe, int dono, int fase, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case FzNet.KIENZAN -> fase == 0 ? new AtoKienzan(dono, pos, dir, (int) b, (int) c, agora) : null;
            case FzNet.ILHA -> fase == 0 ? new AtoIlha(dono, pos, dir, (int) b, c, agora) : null;
            case FzNet.RAJADA -> fase == 0 ? new AtoRajada(dono, pos, dir, agora) : null;
            case FzNet.BLITZ -> fase == 0 ? new AtoBlitz(dono, pos, dir, agora) : null;
            case FzNet.ONDA -> fase == 0 ? new AtoOnda(dono, pos, dir, b, agora) : null;
            case FzNet.CHUVA -> fase == 0 ? new AtoChuvaKi(dono, pos, dir, agora) : null;
            // who gets here late still sees the big blasts
            case FzNet.BOLA -> fase == 0 || fase == 3 ? new AtoMorte(dono, pos, dir, fase == 0 ? (int) b : -1, agora) : null;
            case FzNet.CORTE -> fase == 0 ? new AtoCorte(dono, pos, dir, (int) b, agora) : null;
            case FzNet.DEDOS -> fase == 0 || fase == 2 ? new AtoDedos(dono, pos, dir, agora) : null;
            case FzNet.TOTAL -> fase == 0 || fase == 2 ? new AtoTotal(dono, pos, dir, fase == 0 ? (int) b : -1, agora) : null;
            default -> null;
        };
    }
}
