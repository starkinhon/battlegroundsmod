// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// The inside of Gojo's domain (approved preview, forja/gojo-remake/site/golpes/vazio.js): one shader paints the whole of it, the
// tunnel and the void of episode 7 (the black disc, its white ring, the band of cloud, the water that mirrors them), and the
// Shift + V (relampago.js) shows that same void through its own shapes. DomainScene and VoidFlashScene keep the clock, the
// people and everything of the screen; with the new look off they paint what they always did.
//
// It has its own axes: the floor at 0, the black hole towards -z, Gojo near the origin and who he caught at +z.
public final class VazioCena {
    // how high the disc stands: its ring fits whole over the water
    public static final float ALTURA = 19;
    private static final float ALTO = (float) Math.toRadians(ALTURA);
    private static final Vector3f BURACO = new Vector3f(0, (float) Math.sin(ALTO), -(float) Math.cos(ALTO));
    private static final float LONGE = 1.0e6f;

    private static final Vals V = new Vals();
    private static final Vals CIMA = new Vals().set("uEsp", 1), AGUA = new Vals().set("uEsp", -1);
    private static Mesh pensa;
    private static TextureTarget hdr;
    // what still goes over the people this frame: how much of what moves in the void, how much glow
    private static float vivo, brilho;

    private VazioCena() {
    }

    public static boolean on() {
        return UltCena.on();
    }

    // The axes of a frame: where 0 is in the world, and which way +z goes there.
    private static void eixos(RenderLevelStageEvent event, Vec3 zero, Vec3 frente, double segundos) {
        Vec3 cam = event.getCamera().getPosition();
        float fx = (float) frente.x, fz = (float) frente.z;
        Matrix4f roda = new Matrix4f(fz, 0, -fx, 0, 0, 1, 0, 0, fx, 0, fz, 0, 0, 0, 0, 1), proj = event.getProjectionMatrix();
        Matrix4f view = new Matrix4f(event.getModelViewMatrix()).translate((float) (zero.x - cam.x), (float) (zero.y - cam.y), (float) (zero.z - cam.z)).mul(roda);
        Vector3f c = dentro(cam, zero, frente);
        V.set("uCam", c.x, c.y, c.z).mat("viewMatrix", view).mat("projectionMatrix", proj).mat("uIP", new Matrix4f(proj).invert())
                .mat("uIV", new Matrix4f(view).invert()).set("uT", (float) (segundos % 3600)).set("uDia", 1).set("uGanho", 1);
    }

    private static Vector3f dentro(Vec3 p, Vec3 zero, Vec3 frente) {
        double x = p.x - zero.x, z = p.z - zero.z;
        return new Vector3f((float) (x * frente.z - z * frente.x), (float) (p.y - zero.y), (float) (x * frente.x + z * frente.z));
    }

    // Whose feet move the water, four at most.
    private static void pessoas(List<Vec3> pes, Vec3 zero, Vec3 frente) {
        float[] p = new float[8];
        for (int i = 0; i < 4; i++) {
            Vector3f q = i < pes.size() ? dentro(pes.get(i), zero, frente) : null;
            p[i * 2] = q == null ? LONGE : q.x;
            p[i * 2 + 1] = q == null ? LONGE : q.z;
        }
        V.set("uPe", p);
    }

    private static void tela() {
        try {
            UltGl.begin();
            Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
            UltGl.screen("cena_vazio", V, null, false);
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("Gojo's void failed to draw", e);
            UltGl.falhou();
        } finally {
            UltGl.end();
        }
    }

    // Which way the tunnel runs for this camera: its far end is always right behind Gojo.
    public static Vec3 eixo(Vec3 cam, Vec3 gojo, Vec3 frente) {
        Vec3 reto = new Vec3(-frente.x, -.016, -frente.z).normalize(), ate = gojo.add(0, 1.25, 0).subtract(cam);
        double longe = ate.length();
        float k = ate.dot(frente) < 0 ? UltAto.su((float) (longe - 5) / 4) : 0;
        return k <= 0 ? reto : reto.lerp(ate.scale(1 / longe), k).normalize();
    }

    // corrida: blocks run so far. u: 0 at its start, 1 at its end. segundos: since it opened; falta: until the void.
    // vermelho: where the front of Sukuna's red is, in blocks down the tunnel, and how far it has come (0 = none).
    public static void tunel(RenderLevelStageEvent event, Vec3 chao, Vec3 gojo, Vec3 frente, double corrida, float u, float segundos, float falta, float frenteVermelha, float vermelho) {
        Vec3 e = eixo(event.getCamera().getPosition(), gojo, frente);
        eixos(event, chao, frente, segundos);
        float fim = UltAto.cl((1.9f - falta) / 1.6f, 0, 1);
        V.set("uTu", (float) corrida, u * u, segundos > 1.1f ? 9 : (float) Math.pow(UltAto.cl((segundos + .15f) / 1.1f, 0, 1), 1.7) * 5.2f - .55f, 1 - .35f * fim)
                .set("uVa", 1, 1.35f, .055f + .125f * fim * fim, -9).set("uH", BURACO.x, BURACO.y, BURACO.z).set("uTin", 0, .13f).set("uM", 0, 0, 0, 0)
                .set("uEixoT", (float) (e.x * frente.z - e.z * frente.x), (float) e.y, (float) (e.x * frente.x + e.z * frente.z)).set("uRub", vermelho > 0 ? frenteVermelha : LONGE, vermelho);
        vivo = 0;
        brilho = .27f;
        tela();
    }

    // segundos: since the void showed.
    public static void vazio(RenderLevelStageEvent event, Vec3 chao, Vec3 frente, List<Vec3> pes, float segundos, double relogio) {
        eixos(event, chao, frente, relogio);
        pessoas(pes, chao, frente);
        V.set("uTu", 0, 1, 9, 1).set("uVa", 1, UltAto.mx(1.35f, 1, UltAto.eo(segundos / 1.4f, 3)), .1f, 20).set("uH", BURACO.x, BURACO.y, BURACO.z)
                .set("uTin", .6f + .05f * (float) Math.sin(segundos * .5f), .13f + segundos * .0035f).set("uM", 0, 0, 0, 0).set("uRub", LONGE, 0);
        vivo = UltAto.su((segundos - .3f) / 1.4f);
        brilho = .27f;
        tela();
    }

    // The Shift + V. fase: 1 the black blot, 2 the whole screen, 3 the X. xis: its middle in pixels. acende: seconds-like run of
    // the light out of the ring (0 = still black).
    public static void relampago(RenderLevelStageEvent event, Vec3 chao, Vec3 buraco, List<Vec3> pes, int fase, float[] xis, float borrao, float braco, float a1, float a2,
            float idade, float acende, float cresce, float abre, float some) {
        Vec3 frente = new Vec3(0, 0, 1);
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        eixos(event, chao, frente, idade / 20);
        pessoas(pes, chao, frente);
        Vec3 h = buraco.subtract(event.getCamera().getPosition()).normalize();
        V.set("uTela", main.width, main.height).set("uCen", xis[0], xis[1]).set("uAng", a1, a2).set("uM", fase, borrao, braco, 0)
                .set("uL", acende <= 0 ? 0 : acende >= 1 ? 9 : .02f + 3.3f * (float) Math.pow(acende, 1.6), 1 - UltAto.cl(acende, 0, 1) * .6f, 0, 0)
                .set("uH", (float) h.x, (float) h.y, (float) h.z).set("uVa", 1, UltAto.mx(.62f, .86f, cresce), .1f, 20).set("uTin", .6f * abre + .001f, .13f + idade * .0009f)
                .set("uTu", 0, 1, 9, 1).set("uRub", LONGE, 0);
        vivo = 0;
        brilho = fase < 2 ? 0 : .3f * some;
        tela();
    }

    // Over the people: what moves in the air, then the glow of all of it.
    public static void depois() {
        if (vivo <= 0 && brilho <= 0 || !on()) {
            return;
        }
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        int w = main.width, h = main.height;
        boolean bloom = brilho > 0 && FxConfig.get(FxConfig.BLOOM);
        try {
            UltGl.begin();
            if (bloom) {
                hdr = UltGl.fit(hdr, w, h, true);
                hdr.copyDepthFrom(main);
                UltGl.copia(main, hdr);
                hdr.bindWrite(true);
            } else {
                main.bindWrite(true);
            }
            if (vivo > 0) {
                Mesh m = pensamentos();
                for (Vals x : new Vals[] {AGUA, CIMA}) {
                    x.set("uHb", BURACO.x, BURACO.y, BURACO.z).set("uOn", x == AGUA ? vivo * .34f : vivo);
                    UltGl.mesh("gojo_pensa", m, quantos, UltGl.ALFA, V, x);
                }
            }
            if (bloom) {
                int luz = UltCena.brilho(hdr.getColorTextureId(), w, h, V, .8f);
                main.bindWrite(true);
                UltGl.texture("uA", hdr.getColorTextureId());
                UltGl.texture("uB", luz);
                UltGl.texture("uC", hdr.getColorTextureId());
                UltGl.screen("sai", V, new Vals().set("uK", brilho).set("uForca", 1).set("uFica", 0), false);
            }
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("Gojo's void failed to draw", e);
            UltGl.falhou();
        } finally {
            UltGl.end();
            vivo = brilho = 0;
        }
    }

    private static int quantos;

    // Threads of thought (six trees of points near each other, each thread born after the one before it), then the mist standing
    // on the water, the light spiralling into the hole and a little wind. All of it moves in the shader.
    private static Mesh pensamentos() {
        if (pensa != null) {
            return pensa;
        }
        Sorte r = new Sorte(77);
        List<float[]> a = new ArrayList<>(), b = new ArrayList<>();
        float[][] grupos = {{-.52f, 24, 9}, {.62f, 27, 12}, {1.5f, 22, 8}, {2.5f, 26, 11}, {-1.5f, 25, 10}, {-2.5f, 21, 8}};
        int n = 10;
        for (int g = 0; g < grupos.length; g++) {
            Vector3f meio = new Vector3f((float) Math.sin(grupos[g][0]) * grupos[g][1], grupos[g][2], 10 - (float) Math.cos(grupos[g][0]) * grupos[g][1]);
            List<Vector3f> pontos = new ArrayList<>();
            for (int k = 0; k < n; k++) {
                Vector3f melhor = null;
                float longe = -1;
                for (int q = 0; q < 8; q++) {
                    Vector3f p = new Vector3f(r.f() - .5f, (r.f() - .5f) * .75f, r.f() - .5f).mul(13).add(meio);
                    if (p.y < 1.5f) {
                        p.y = 1.5f + r.f() * 2;
                    }
                    float d = 99;
                    for (Vector3f o : pontos) {
                        d = Math.min(d, o.distance(p));
                    }
                    if (d > longe) {
                        longe = d;
                        melhor = p;
                    }
                }
                pontos.add(melhor);
            }
            pontos.sort((p, q) -> Float.compare(p.x, q.x));
            for (int k = 0; k < n; k++) {
                Vector3f p = pontos.get(k);
                float vez = g + (k / (float) n * .9f + .02f) / 10;
                a.add(new float[] {p.x, p.y, p.z, 6});
                b.add(new float[] {r.f(), 0, 0, vez});
                if (k == 0) {
                    continue;
                }
                List<Vector3f> perto = new ArrayList<>(pontos.subList(0, k));
                perto.sort((o, q) -> Float.compare(o.distance(p), q.distance(p)));
                int liga = k > 3 && r.f() < .45f ? 2 : 1;
                for (Vector3f o : perto.subList(0, liga)) {
                    a.add(new float[] {o.x, o.y, o.z, 5});
                    b.add(new float[] {p.x, p.y, p.z, vez});
                }
            }
        }
        for (int[] tipo : new int[][] {{1, 9}, {2, 12}, {0, 6}}) {
            for (int i = 0; i < tipo[1]; i++) {
                a.add(new float[] {r.f(), r.f(), r.f(), tipo[0]});
                b.add(new float[] {r.f(), r.f(), r.f(), r.f()});
            }
        }
        quantos = a.size();
        pensa = AtoGojo.fita(22).each(3, 4, junta(a)).each(5, 4, junta(b));
        return pensa;
    }

    private static float[] junta(List<float[]> l) {
        float[] tudo = new float[l.size() * 4];
        for (int i = 0; i < l.size(); i++) {
            System.arraycopy(l.get(i), 0, tudo, i * 4, 4);
        }
        return tudo;
    }
}
