// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Copa;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galhos;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// A move of Hashirama, the final boss (forja/hashirama-remake/site/golpes, approved whole 2026-12-30). Everything is worked out in
// the page's own space (pal: its zero where the page has it, its z the way of the move) and by the page's clock; the server's own
// events (HsNet) say when each moment comes.
abstract class AtoHashirama extends UltAto {
    static final float TK = .05f, INICIO = .5f, VOLTA = (float) (2 * Math.PI);
    // a move that lost its server never stays longer than this without a word
    private static final float MUDO = 14;

    final int golpe;
    Palco pal;
    float falou;
    final List<Peca> pecas = new ArrayList<>();
    final List<Galhos> galhos = new ArrayList<>();
    private final List<Peca> breves = new ArrayList<>();
    final List<Copa> copas = new ArrayList<>();
    // how much of the living wood is gone
    float some;

    AtoHashirama(int golpe, int dono, Vec3 onde, Vec3 dir, double agora, float quando) {
        super("hs_terra", dono, onde, agora);
        this.golpe = golpe;
        cena = "hashirama";
        bloom = .14f;
        acerta(agora, quando);
        t = falou = quando;
        if (dir != null && dir.horizontalDistanceSqr() > 1.0e-6) {
            rumo(dir.x, dir.z);
        } else {
            rumoDe(entidade());
        }
        pe = rel(onde);
        pal = new Palco(this, onde, rx, rz);
        v.set("uAmb", .76f, .80f, .80f).set("uFogE", .55f, .6f, .62f).set("uRim", .2f).set("uEsc", .8f).set("uTinge", 0).set("uDes", .4f).set("uFog", 150, 280)
                .set("uCorL", .95f, 1, .62f).set("uMo", 0, 0, 0, 1).set("uHa", 0).set("uAlc", 4).set("uBr", .4f);
    }

    // ---------- the server ----------

    // One of the server's events for this move.
    abstract void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora);

    void marco(double agora, float quando) {
        acerta(agora, quando);
        tempo(agora);
        falou = t;
    }

    // Which move an event is about (-1 = none of the new ones).
    static int golpe(int kind, float a) {
        return switch (kind) {
            case HsNet.SCENE -> (int) a / 10;
            case HsNet.LANCE, HsNet.DOME, HsNet.FLOWERS -> kind;
            case HsNet.SAGE, HsNet.BUDDHA, HsNet.SLAM -> HsNet.S_BUDDHA;
            default -> -1;
        };
    }

    // Does this event start a new one? null = it says nothing to somebody who didn't see the start.
    static AtoHashirama novo(int kind, int dono, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        return switch (kind) {
            case HsNet.SCENE -> a % 10 != 0 ? null : switch ((int) a / 10) {
                case HsNet.S_FOREST -> new AtoFloresta(dono, pos, dir, agora);
                case HsNet.S_STAKES -> new AtoEstacas(dono, pos, dir, agora);
                case HsNet.S_PRISON -> new AtoPrisao(dono, pos, dir, agora);
                case HsNet.S_SWAP -> new AtoSubstituicao(dono, pos, dir, agora);
                case HsNet.S_DRAGONS -> new AtoDragoes(dono, pos, dir, agora);
                case HsNet.S_GOLEM -> new AtoGolem(dono, pos, dir, agora);
                default -> null;
            };
            case HsNet.SAGE -> a == 1 ? new AtoBuda(dono, pos, dir, agora) : null;
            case HsNet.LANCE -> a == 0 && b == 0 ? new AtoLanca(dono, pos, dir, agora) : null;
            case HsNet.DOME -> a == 0 ? new AtoCupula(dono, pos, dir, agora) : null;
            case HsNet.FLOWERS -> c == 0 ? new AtoFlores(dono, pos, dir, agora) : null;
            default -> null;
        };
    }

    // An event that always starts the move over, even with another still showing.
    static boolean comeca(int kind, float a, float b, float c) {
        return switch (kind) {
            case HsNet.SCENE -> a % 10 == 0;
            case HsNet.SAGE -> a == 1;
            case HsNet.LANCE -> a == 0 && b == 0;
            case HsNet.DOME -> a == 0;
            case HsNet.FLOWERS -> c == 0;
            default -> false;
        };
    }

    // Does the old look have to hear of this event too (the parts that stay)?
    static boolean fica(int kind, float a, float b) {
        return kind == HsNet.LANCE && a == 0 && b == 0 || kind == HsNet.BUDDHA || kind == HsNet.SLAM;
    }

    @Override
    float fim() {
        return falou + MUDO;
    }

    // ---------- the page ----------

    void ceu(float[] k1, float[] k2, float[] k3, float[] k4, float largo) {
        v.set("uK1", k1).set("uK2", k2).set("uK3", k3).set("uK4", k4).set("uMo", 0, 0, 0, largo);
    }

    // How closed the painted sky is, and how far it opened again from the middle (0 = it hasn't).
    void fecha(float quanto, float tempo, float abriu, float largo) {
        v.set("uMo", quanto * cc, tempo, abriu, largo);
    }

    void escuro(float k) {
        v.set("uDark", k * cc);
    }

    void luz(float x, float y, float z, float raio, float alcance, float quanto) {
        Vector3f p = pal.no(x, y, z);
        v.set("uBola", p.x, p.y, p.z).set("uBr", raio).set("uAlc", alcance).set("uLuz", quanto * cc);
    }

    void luz(Vector3f p, float raio, float alcance, float quanto) {
        luz(p.x, p.y, p.z, raio, alcance, quanto);
    }

    void poeira(int passos, Nuvem... l) {
        HashiramaPecas.poeira(this, List.of(l), passos);
    }

    <T extends Peca> T peca(T p) {
        pecas.add(p);
        return p;
    }

    // One that is freed as soon as its last bit is gone: the long moves keep making more.
    <T extends Peca> T temporaria(T p) {
        breves.add(p);
        return peca(p);
    }

    Galhos madeira(List<HashiramaPecas.Galho> l, float sem) {
        Galhos g = new Galhos(pal, l, sem);
        galhos.add(g);
        return g;
    }

    // What was cut short dries up and falls apart.
    float some() {
        return cortado() ? Math.max(some, Math.min(1, th * 1.3f)) : some;
    }

    // The page's clock at this very moment; the act stays alive for the next word of the server.
    float agora(double agora) {
        tempo(agora);
        falou = t;
        return t;
    }

    Copa copa() {
        Copa c = new Copa(pal);
        copas.add(c);
        return c;
    }

    @Override
    boolean blocos(Vec3 cam) {
        boolean sim = false;
        for (Copa c : copas) {
            sim |= c.desenha(cam, t, tc, some());
        }
        return sim;
    }

    boolean cortado() {
        return th >= 0;
    }

    @Override
    Vals doVolume(Vals own) {
        return pal.volume(own);
    }

    @Override
    void malhas() {
        breves.removeIf(p -> {
            if (t < p.fim) {
                return false;
            }
            p.livra();
            pecas.remove(p);
            return true;
        });
        for (Galhos g : galhos) {
            g.desenha(this, tc, some());
        }
        for (Peca q : pecas) {
            if (q instanceof Lascas l) {
                l.desenha(t);
            } else if (q instanceof Folhas f) {
                f.desenha(t);
            }
        }
    }

    @Override
    void frente() {
        for (Peca q : pecas) {
            if (q instanceof Sopros s) {
                s.desenha(t);
            }
        }
    }

    // ---------- short ----------

    static int n(int cheio) {
        return FxConfig.effectQuality() < 2 ? cheio / 2 : cheio;
    }

    static float sin(double x) {
        return (float) Math.sin(x);
    }

    static float cos(double x) {
        return (float) Math.cos(x);
    }

    static float pow(double a, double b) {
        return (float) Math.pow(a, b);
    }

    static Vector3f v3(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    // a + d * k, in a new vector
    static Vector3f mais(Vector3f a, Vector3f d, float k) {
        return new Vector3f(a).fma(k, d);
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

    // One of the six that take the sky.
    boolean grande() {
        return false;
    }

    @Override
    float vale() {
        return grande() ? 1 : .4f;
    }

    // What the line between two skies looks like on his side.
    float[] cor() {
        return new float[] {.62f, .82f, .36f};
    }

    @Override
    void livra() {
        pecas.forEach(Peca::livra);
        galhos.forEach(Galhos::livra);
    }
}
