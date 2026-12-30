// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Estalos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Voam;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Rasgo;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Rastro;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Vento;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Vulto;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.toji.TjNet;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// A move of Toji, the final boss (forja/toji-remake/site/golpes, approved 2026-12-30: "Muito bom, perfeito, aprovado anjo"). He
// has no energy: steel, torn air, wind and buildings coming down, under the day's own sky, and nothing of his glows. The server
// says each moment (TjNet.CENA); between two of them everything runs by the page's formulas and the page's clock, where the
// first tick of the move is at ini.
abstract class AtoToji extends UltAto {
    static final float VOLTA = (float) (2 * Math.PI), PI = (float) Math.PI;
    // concrete
    private static final float[][] CIMENTO = {{.52f, .52f, .53f}, {.44f, .44f, .46f}, {.60f, .59f, .57f}, {.33f, .34f, .37f}, {.70f, .68f, .64f}};
    private static final Vector3f CIMA = new Vector3f(0, 1, 0);

    final int golpe;
    final float ini;
    final Sorte r;
    final Vento vento;
    final Sopros sopros;
    final Cacos cacos;
    final Estalos estalos;
    final List<Rasgo> rasgos = new ArrayList<>();
    final List<Vulto> vultos = new ArrayList<>();
    final List<Voam> voam = new ArrayList<>();
    final List<Peca> predios = new ArrayList<>();
    // where he has been drawn
    final Rastro corpo = new Rastro();
    // the buildings still to be read: one a frame
    private final ArrayDeque<int[]> fila = new ArrayDeque<>();
    // the clock never runs past the server's next moment
    float teto;
    private float resta, preso;
    private double antes = -1;

    AtoToji(int golpe, int dono, Vec3 onde, Vec3 dir, double agora, float ini, int sem) {
        super("toji" + golpe, dono, onde, agora);
        this.golpe = golpe;
        this.ini = ini;
        cena = "gojo";
        bloom = .12f;
        r = new Sorte(sem);
        vento = new Vento(this, 97);
        sopros = new Sopros(this, null, 6, .85f, TojiPecas.leve() ? 12 : 20);
        cacos = new Cacos(this, null, 9);
        estalos = new Estalos(this, null, 5);
        v.set("uAmb", .6f, .64f, .72f).set("uFogE", .55f, .6f, .7f).set("uDes", .1f).set("uCorL", 1, .95f, .85f).set("uTinge", 0).set("uFog", 170, 270).set("uLuz", 0)
                .set("uBola", 0, 2, 0);
        acerta(agora, ini);
        t = tc = ini;
        pe = rel(onde);
        if (dir != null && dir.horizontalDistanceSqr() > 1.0e-6) {
            rumo(dir.x, dir.z);
        } else {
            rumoDe(entidade());
        }
        TojiPecas.VIDRO.aquece();
    }

    static AtoToji novo(int golpe, int id, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case TjNet.SUMICO -> new AtoSumico(id, pos, dir, agora);
            case TjNet.NUVEM -> new AtoNuvem(id, pos, dir, agora);
            case TjNet.CORRENTE -> new AtoCorrente(id, pos, b, agora);
            case TjNet.LANCA -> new AtoLancaInvertida(id, pos, dir, b, agora);
            case TjNet.CACADOR -> new AtoCacador(id, pos, dir, agora);
            default -> null;
        };
    }

    // ---------- the server ----------

    void recebe(int fase, Vec3 pos, Vec3 dir, float b, double agora) {
        switch (fase) {
            case TjNet.CORTOU -> corta(agora);
            case TjNet.PREDIO -> fila.add(new int[] {Mth.floor(pos.x), Mth.floor(pos.y), Mth.floor(pos.z), Mth.floor(pos.x + dir.x - .5), Mth.floor(pos.y + dir.y - .5), Mth.floor(pos.z + dir.z - .5)});
            case TjNet.ACERTO -> {
                tempo(agora);
                acerto(rel(pos), b);
            }
            default -> fase(fase, pos, dir, b, agora);
        }
    }

    abstract void fase(int fase, Vec3 pos, Vec3 dir, float b, double agora);

    // The tick of the move, on the page's clock.
    float tk(float tick) {
        return ini + tick / 20;
    }

    // The server is there now: a small slip is made up little by little, a big one at once. ate: its next moment.
    void marco(double agora, float quando, float ate) {
        tempo(agora);
        resta = quando - t;
        if (Math.abs(resta) > .22f) {
            acerta(agora, quando);
            tempo(agora);
            resta = 0;
        }
        teto = ate;
        preso = 0;
    }

    @Override
    void passa(double agora) {
        float dt = antes < 0 ? 0 : (float) Math.min(.1, agora - antes);
        antes = agora;
        if (!cortado()) {
            if (t > teto) {
                acerta(agora, teto);
                preso += dt;
            } else if (resta != 0) {
                float d = resta * Math.min(1, dt * 9);
                resta -= d;
                acerta(agora, t + d);
            }
            tempo(agora);
            if (preso > 1.5f) {
                // the server went quiet
                corta(agora);
            }
        }
        float n = noite;
        v.set("uLum", mx(1, .16f, n), mx(1, .18f, n), mx(1, .28f, n));
        estalos.u.set("uQue", mx(.95f, .52f, n), mx(.93f, .54f, n), mx(.9f, .6f, n));
        for (Vulto q : vultos) {
            q.tira(this);
        }
        if (entidade() != null) {
            corpo.grava(t, pes());
        }
        int[] q = fila.poll();
        if (q != null) {
            Peca p = arranca(q);
            if (p != null) {
                predios.add(p);
            }
        }
    }

    // How this move cuts a building of the server's list: x0 y0 z0, x1 y1 z1.
    Peca arranca(int[] q) {
        return null;
    }

    @Override
    void corta(double agora) {
        if (cortado()) {
            return;
        }
        super.corta(agora);
        tempo(agora);
        fila.clear();
        vento.cala(t);
        vento.sopros.cala(t);
        sopros.cala(t);
        cacos.cala(t);
        estalos.cala(t);
        for (Rasgo q : rasgos) {
            q.ate = q.de > t ? q.de : Math.min(q.ate, t);
        }
        rasgos.removeIf(q -> q.de >= t);
        for (Peca q : predios) {
            q.solta |= q.t > t;
        }
        predios.removeIf(q -> {
            if (q.solta) {
                q.livra();
            }
            return q.solta;
        });
    }

    // ---------- what an attack says ----------

    @Override
    boolean acabou() {
        return cortado() ? th > 3 : t > fim();
    }

    @Override
    float peso() {
        return su((t - ini + .02f) / entra()) * (cortado() ? 1 - su((th - 2.4f) / .6f) : 1 - su((t - fim() + .6f) / .6f));
    }

    // How long its look of the day takes to come in.
    float entra() {
        return .08f;
    }

    @Override
    boolean camada() {
        return true;
    }

    @Override
    float vale() {
        return .4f;
    }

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

    // ---------- the pieces, the page's way ----------

    // Somebody was hit: the snap of the blow on them.
    void acerto(Vector3f p, float alto) {
        Vector3f m = new Vector3f(p.x, p.y + alto * .6f, p.z);
        estalo(m, t, .22f, 2.6f, 30, null, 0);
        vento.baque(p, 4, 2.6f, t + .01f);
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    static float sin(double x) {
        return (float) Math.sin(x);
    }

    static float cos(double x) {
        return (float) Math.cos(x);
    }

    static float raiz(double x) {
        return (float) Math.sqrt(x);
    }

    // On medium quality fewer of the small things.
    static int quantos(int n) {
        return TojiPecas.leve() ? n / 2 : n;
    }

    // Degrees, the game's way, of who looks along (x, z).
    static float yaw(float x, float z) {
        return (float) Math.toDegrees(Math.atan2(z, x)) - 90;
    }

    // The street there, from the anchor: what stands on it does not count.
    float rua(float x, float z) {
        float h = UltCena.chao(ancora, x, z, 0);
        return h > 4 || h < -24 ? 0 : h;
    }

    // A piece of concrete out of that point, down to piso.
    void caco(Vector3f p, float piso, Vector3f vel, float quando, float dura, float g) {
        cacos.solto(p.x, p.y, p.z, piso, CIMENTO[(int) (r.f() * 4.99f)], vel, quando, dura, g);
    }

    // Smaller to whoever has it in the face, so that it doesn't fill the screen.
    void estalo(Vector3f p, float quando, float dura, float R, int q, Vector3f eixo, float plano) {
        float d = rel(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()).distance(p);
        R = Math.min(R, Math.max(2.6f, d * .45f));
        estalos.mais(p, quando, dura, R, q, eixo, plano);
    }

    static Vector3f cima() {
        return new Vector3f(CIMA);
    }

    Voam blocos() {
        Voam q = new Voam(this);
        voam.add(q);
        return q;
    }

    // Where a line on the ground runs into buildings: how far along it, a dozen blocks apart at least.
    List<Float> cruza(Vector3f a, float dx, float dz, float L, int max) {
        List<Float> l = new ArrayList<>();
        float antes = rua(a.x, a.z), ultimo = -99;
        for (float s = 3; s < L && l.size() < max; s += 2) {
            float h = UltCena.chao(ancora, a.x + dx * s, a.z + dz * s, 0);
            if (h - antes > 5 && s - ultimo > 12) {
                l.add(s);
                ultimo = s;
            }
            antes = h;
        }
        return l;
    }

    // Blocks torn out along a line, to both sides and forward.
    void vala(Vector3f a, float dx, float dz, float L, float meia, float alto, int n, float quando, float vel, float lado, float frente, float cima) {
        Voam q = blocos();
        for (int i = 0; i < n; i++) {
            float s = L * r.f(), w = (r.f() * 2 - 1) * meia, x = a.x + dx * s - dz * w, z = a.z + dz * s + dx * w, sd = w > 0 ? 1 : -1;
            float topo = UltCena.chao(ancora, x, z, 0), y = topo > 3 ? a.y + (Math.min(topo, alto) - a.y) * r.f() : topo - .5f - 1.5f * r.f();
            float l = lado * (.3f + .7f * r.f()), f = frente * r.f();
            q.mais(x, y, z, v3(-dz * sd * l + dx * f, cima * (.35f + .65f * r.f()), dx * sd * l + dz * f), quando + s / vel + .02f * r.f(), r.f() < .55f ? 1 : .5f, rua(x, z) - .4f, r.f());
        }
        q.fecha();
    }

    // Blocks torn out of a bowl.
    void tigela(Vector3f c, float R, int n, float quando, float vel, float fora, float cima, float cimaMais) {
        Voam q = blocos();
        for (int i = 0; i < n; i++) {
            float an = VOLTA * r.f(), d = R * raiz(r.f()), x = c.x + cos(an) * d, z = c.z + sin(an) * d, l = fora * (.28f + .72f * r.f());
            q.mais(x, c.y - .5f - 3 * r.f() * r.f(), z, v3(cos(an) * l, cima + cimaMais * r.f(), sin(an) * l), quando + d / vel + .03f * r.f(), r.f() < .6f ? 1 : .5f, rua(x, z) - .4f, r.f());
        }
        q.fecha();
    }

    void dobra(Vector3f p, float raio, float forca, float q, float dura) {
        if (q > 0 && q < dura && !cortado()) {
            ScreenFx.holdWarp(new Vec3(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z), raio, forca * (1 - q / dura), 0, new Vec3(0, 1, 0), eo(q / dura, 2));
        }
    }

    void vento(float quanto) {
        v.set("uVento", quanto * corta);
    }

    // ---------- the drawing ----------

    @Override
    boolean terra() {
        boolean fez = false;
        for (Voam q : voam) {
            fez |= q.desenha(t);
        }
        return fez | pecas();
    }

    // The buildings, the slabs: true = something was drawn.
    boolean pecas() {
        return false;
    }

    @Override
    void malhas() {
        cacos.desenha(t);
    }

    @Override
    void frente() {
        for (Vulto q : vultos) {
            q.desenha(this, t);
        }
        vento.desenha(t);
        rasgos.removeIf(q -> q.morreu(t));
        for (Rasgo q : rasgos) {
            q.desenha(this, t);
        }
        sopros.desenha(t);
        estalos.desenha(t);
    }

    @Override
    void livra() {
        vento.livra();
        sopros.livra();
        cacos.livra();
        estalos.livra();
        vultos.forEach(Vulto::livra);
        voam.forEach(Voam::livra);
        predios.forEach(Peca::livra);
    }
}
