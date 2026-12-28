// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.fx.DomainScene;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.FxShaders;
import com.starkinhon.battlegroundsmod.client.fx.ItadoriDomainScene;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.SpaceScene;
import com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

// The big ults as in the approved previews (Stark 2026-12-28: "quero que você coloque todos no mod oficial, tá MUITO BOM"): the
// sky answers the attack, its light paints the houses and the plants round it, things throw shadows, and fire and dust are
// volumes. One pass repaints the finished picture of the world (cena_*), then the pieces, then the volume, then the glow.
// The light camera only opens for whoever used it; the enemy keeps theirs, only the world changes for them (it is a PvP mod).
//
// With the option off, a shader pack on or a card that refuses a shader, on() is false and every attack keeps the effects it
// had before.
public final class UltCena {
    private static final int MAX = 8, MAP = 256, NIVEIS = 6;
    private static final List<UltAto> ATOS = new ArrayList<>();
    private static UltAto palco;

    private static TextureTarget hdr, fumaca;
    private static final TextureTarget[] DESCE = new TextureTarget[NIVEIS], SOBE = new TextureTarget[NIVEIS];
    private static int alturas;
    private static UltAto alturasDe;
    private static final float[] ALTURA = new float[MAP * MAP];
    private static float topo;
    private static int linha;
    private static float parcial, aberto = 1;
    // nothing of it reached the last frame (too far, inside an expansion): the old effects are the ones that show
    private static boolean apagado;
    private static long ultimo;

    private UltCena() {
    }

    // ---------- whether it runs ----------

    // On low effects quality the attacks keep the old look, the light one.
    public static boolean on() {
        return FxConfig.attackLight() && FxConfig.effectQuality() > 0 && UltGl.ok() && !FxShaders.flat() && !com.starkinhon.battlegroundsmod.client.compat.IrisCompat.packOn();
    }

    public static boolean active() {
        return !ATOS.isEmpty() && on();
    }

    // Is the new scene showing this one now? (Then the old pieces it takes the place of stay out.)
    public static boolean cobre(String skill) {
        if (ATOS.isEmpty() || apagado || skill == null || !on()) {
            return false;
        }
        for (UltAto a : ATOS) {
            if (a.cobre(skill)) {
                return true;
            }
        }
        return false;
    }

    // The old pieces of a skill's vfx list (FxWorld) the new scene does instead. Screen things (shake, impact frame) stay.
    public static boolean esconde(String skill, String tipo) {
        return switch (tipo) {
            case "clarao", "estrela", "anelChao", "fogo", "faiscas", "fumaca", "bolinha", "rachaduras", "pilares", "plasma", "nuvem" -> cobre(skill);
            default -> false;
        };
    }

    public static void warm() {
        UltGl.warm();
    }

    public static void reload() {
        UltGl.reload();
    }

    public static void clear() {
        ATOS.forEach(UltAto::livra);
        ATOS.clear();
        palco = null;
        alturasDe = null;
        aberto = 1;
    }

    static float parcial() {
        return parcial;
    }

    private static double agora() {
        return (ScreenFx.now() + parcial) / 20.0;
    }

    // ---------- what the server tells ----------

    // Every pose the server asks for (SkillAnimations.play); "" = it stopped.
    public static void pose(int id, String skill) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        double now = agora();
        for (UltAto a : ATOS) {
            if (a.dono == id) {
                if (skill.isEmpty()) {
                    a.poseCortou(now);
                } else if (!a.minha(skill)) {
                    solta(a, now);
                }
            }
        }
        Entity e = level.getEntity(id);
        if (e == null) {
            return;
        }
        Vec3 p = e.position();
        UltAto novo = switch (skill) {
            case "madara.meteoro", "madara.meteoro_duplo" -> new AtoMeteoro(id, p, now, skill);
            case "bills.destruction_touch" -> new AtoBills(id, p, now);
            case "pain.vila" -> new AtoVila(id, embaixo(level, p), now);
            case "goku.genki" -> new AtoGenki(id, embaixo(level, p), now);
            case "shig.fim" -> new AtoFim(id, embaixo(level, p), now);
            default -> null;
        };
        if (novo != null) {
            poe(novo);
        }
    }

    // A meteor starts to fall (MeteorRenderer).
    public static void meteoro(Pedra pedra) {
        for (int i = ATOS.size() - 1; i >= 0; i--) {
            if (ATOS.get(i) instanceof AtoMeteoro m && m.recebe(pedra, agora())) {
                return;
            }
        }
        // thrown with no pose (a boss's own timing): it starts here
        AtoMeteoro m = new AtoMeteoro(-1, pedra.chao(), agora() - 1, pedra.skill());
        m.recebe(pedra, agora());
        poe(m);
    }

    // A piece of a skill's vfx list is born (FxWorld.spawn).
    public static void peca(String skill, String tipo, Vec3 pos, Vec3 dir, int life) {
        if (!skill.equals("bills.destruction_touch")) {
            return;
        }
        for (int i = ATOS.size() - 1; i >= 0; i--) {
            // the newest one that still waits for it, near enough to be this one's
            if (ATOS.get(i) instanceof AtoBills a && a.centro().distanceToSqr(pos) < 90 * 90) {
                a.peca(tipo, pos, dir, life, agora());
                return;
            }
        }
    }

    public static void apaga(String skill) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoBills b && b.minha(skill)) {
                b.apaga(agora());
            }
        }
    }

    // Pain's ring on the ground and his shell (PnFx.receive).
    public static void vila(int id, boolean solta, Vec3 pos, float raio, float ticks) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoVila v && v.espera() && (v.dono == id || v.ancora.distanceToSqr(pos) < 80 * 80)) {
                if (solta) {
                    v.solta(pos, raio, ticks, agora());
                } else {
                    v.para(agora());
                }
                return;
            }
        }
    }

    // Shigaraki's hand on the ground, or his move cut short (EndFx.receive).
    public static void fim(int id, boolean tocou, Vec3 pos, float vel, float alcance, boolean quebra) {
        for (UltAto a : ATOS) {
            if (a instanceof AtoFim f && f.dono == id && f.espera()) {
                if (tocou) {
                    f.toca(pos, vel, alcance, quebra, agora());
                } else {
                    f.corta(agora());
                }
                return;
            }
        }
    }

    // Goku's ball (GokuFx.genki) and where it blew up (DbFx.receive).
    public static void genki(int fluxo, Vec3 pos, Vec3 pes, float raio, boolean carrega, boolean acabou) {
        AtoGenki melhor = null;
        for (UltAto a : ATOS) {
            if (!(a instanceof AtoGenki g) || !g.espera()) {
                continue;
            }
            if (g.fluxo == fluxo) {
                melhor = g;
                break;
            }
            // its first word: the stream has a number of its own, so it goes to who is standing where it says
            if (g.fluxo < 0 && carrega && g.longe(pes) < 36 && (melhor == null || g.longe(pes) < melhor.longe(pes))) {
                melhor = g;
            }
        }
        if (melhor != null) {
            melhor.fluxo = fluxo;
            melhor.bola(pos, raio, carrega, acabou, agora());
        }
    }

    public static void genkiBoom(Vec3 pos, double chao, float raio) {
        AtoGenki melhor = null;
        for (UltAto a : ATOS) {
            // the ball nearest to it: this message does not say whose it was
            if (a instanceof AtoGenki g && g.espera() && g.ultima().distanceToSqr(pos) < 400
                    && (melhor == null || g.ultima().distanceToSqr(pos) < melhor.ultima().distanceToSqr(pos))) {
                melhor = g;
            }
        }
        if (melhor != null) {
            melhor.explode(pos, chao, raio, agora());
        }
    }

    // On the ground under who jumped or flies (their feet when they are under a roof).
    private static Vec3 embaixo(ClientLevel level, Vec3 p) {
        int y = com.starkinhon.battlegroundsmod.client.fx.ClientHeights.noLeaves(level, Mth.floor(p.x), Mth.floor(p.z));
        return new Vec3(p.x, Math.min(p.y, y), p.z);
    }

    static Vec3 embaixo(Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null || !level.isLoaded(BlockPos.containing(p)) ? p : embaixo(level, p);
    }

    static void refaz(UltAto a) {
        if (alturasDe == a) {
            alturasDe = null;
        }
    }

    // The top of the ground under a point round an attack, from its anchor (the given height when that chunk is not here).
    static float chao(Vec3 ancora, double x, double z, float senao) {
        ClientLevel level = Minecraft.getInstance().level;
        BlockPos p = BlockPos.containing(ancora.x + x, ancora.y, ancora.z + z);
        return level == null || !level.isLoaded(p) ? senao : (float) (com.starkinhon.battlegroundsmod.client.fx.ClientHeights.noLeaves(level, p.getX(), p.getZ()) - ancora.y);
    }

    // The two spheres of the Purple appear (RoxoRenderer.orb).
    public static void roxo(int id) {
        Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
        if (e != null) {
            poe(new AtoRoxo(id, e.position(), agora()));
        }
    }

    // One rock on its way, as MeteorRenderer keeps it.
    public interface Pedra {
        String skill();

        Vec3 inicio();

        Vec3 fim();

        // where it hits, on the ground
        Vec3 chao();

        // ticks falling so far (it stops while something holds it) and in all
        double idade(float partial);

        int ticks();

        // moved by a clash
        Vec3 empurrada(float partial);

        // still in the air or landed as it should: false when something erased it
        boolean viva();

        float raio();

        float cratera();

        float fundo();

        float onda();

        float dano();

        float acelera();
    }

    private static void poe(UltAto a) {
        ATOS.add(a);
        apagado = false;
        while (ATOS.size() > MAX) {
            UltAto velho = ATOS.remove(0);
            velho.livra();
            if (velho == palco) {
                palco = null;
            }
        }
    }

    private static void solta(UltAto a, double now) {
        if (a.cameraSolta < 0) {
            a.cameraSolta = now;
        }
    }

    // ---------- the light camera ----------

    private static UltAto meu(double now) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || ATOS.isEmpty() || !FxConfig.get(FxConfig.ULT_CAMERA) || CutsceneCamera.anyOpen()) {
            return null;
        }
        for (int i = ATOS.size() - 1; i >= 0; i--) {
            UltAto a = ATOS.get(i);
            if (a.dono == p.getId()) {
                a.tempo(now);
                if (p.hurtTime > 0 && a.t > UltAto.INI + .1f || a.cortado()) {
                    // hit: the camera comes back at once, the fight is theirs again
                    solta(a, now);
                }
                return a;
            }
        }
        return null;
    }

    private static Lente lente(float partial) {
        double now = (ScreenFx.now() + partial) / 20.0;
        UltAto a = meu(now);
        if (a == null) {
            return null;
        }
        float nivel = a.cameraSolta < 0 ? 1 : 1 - UltAto.lento((float) (now - a.cameraSolta) / .6f);
        if (nivel <= .001f || a.t > a.fim()) {
            return null;
        }
        Lente c = new Lente();
        a.camera(c, nivel);
        return c;
    }

    // What the combat camera adds to its place: behind, side, up (blocks), up-tilt (degrees) and how much of that tilt the
    // camera's place follows. Null = nothing going on.
    public static float[] ombro(float partial) {
        Lente c = lente(partial);
        return c == null ? null : new float[] {c.d - 4, c.lado - .95f, c.alto - .15f, c.sobe, c.orb};
    }

    public static void onFov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov() || Minecraft.getInstance().options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
            return;
        }
        Lente c = lente((float) event.getPartialTick());
        if (c != null && c.fov != 70) {
            event.setFOV(Math.min(120, event.getFOV() + c.fov - 70));
        }
    }

    // ---------- the frame ----------

    private static boolean escondido(Camera camera) {
        return camera.getFluidInCamera() != FogType.NONE || SpaceScene.active() || DomainScene.inVoid() || ItadoriDomainScene.inside() || SukunaDomainScene.active();
    }

    // Inside FxWorld's pass, over the finished world and under every other effect.
    public static void quadro(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        long nano = System.nanoTime();
        float dt = Mth.clamp((nano - ultimo) / 1.0e9f, 0, .1f);
        ultimo = nano;
        if (level == null || ATOS.isEmpty()) {
            return;
        }
        parcial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double now = agora();
        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        for (Iterator<UltAto> it = ATOS.iterator(); it.hasNext();) {
            UltAto a = it.next();
            a.tempo(now);
            if (a.acabou()) {
                a.livra();
                if (a == palco) {
                    palco = null;
                }
                it.remove();
            }
        }
        if (ATOS.isEmpty() || !on() || escondido(camera)) {
            apagado = true;
            return;
        }
        escolhe(cam, dt);
        apagado = palco == null;
        if (apagado) {
            return;
        }
        try {
            pinta(event, mc, level, camera, cam, now, dt);
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("The ults' scene failed to draw", e);
            clear();
            UltGl.falhou();
        } finally {
            UltGl.end();
        }
    }

    // Only one repaints the sky and the light: the strongest near, and it hands over with a fade.
    private static void escolhe(Vec3 cam, float dt) {
        UltAto melhor = null;
        double nota = 0;
        for (UltAto a : ATOS) {
            double d = a.centro().distanceTo(cam);
            double n = d > 320 ? 0 : a.peso() * (1 + (a == palco ? .4 : 0)) / (60 + d);
            if (n > nota) {
                nota = n;
                melhor = a;
            }
        }
        if (palco == null) {
            palco = melhor;
            if (palco != null) {
                palco.foco = 0;
            }
        }
        if (palco != null) {
            palco.foco = Mth.clamp(palco.foco + (palco == melhor ? dt : -dt) * 2.2f, 0, 1);
            if (palco != melhor && palco.foco <= 0) {
                palco = melhor;
            }
        }
    }

    // What the weight of the scene in front takes down.
    private static final String[] PESAM = {"uDark", "uLuz", "uLuz2", "uSombF", "uCinza", "uOndaF", "uRachaF", "uBrasa"};

    private static void pinta(RenderLevelStageEvent event, Minecraft mc, ClientLevel level, Camera camera, Vec3 cam, double now, float dt) {
        RenderTarget main = mc.getMainRenderTarget();
        int w = main.width, h = main.height;
        UltAto a = palco;
        float dia = dia(level);
        boolean teto = level.dimensionType().hasSkyLight();
        // from inside a cave the sky's dark doesn't reach
        float quer = teto ? UltAto.su(level.getBrightness(LightLayer.SKY, BlockPos.containing(cam)) / 6f) : 1;
        aberto += (quer - aberto) * (1 - (float) Math.exp(-dt * 4));
        float longe = 1 - UltAto.su(((float) a.centro().distanceTo(cam) - 230) / 80);
        for (UltAto x : ATOS) {
            x.noite = 1 - dia;
            x.quadro(now);
            comuns(x, event, level, camera, cam, now, dia, mc);
        }
        Vals v = a.v;
        float foco = UltAto.su(a.foco) * longe;
        for (String s : PESAM) {
            v.set(s, v.get(s) * foco * (s.equals("uDark") ? aberto : 1));
        }
        a.pesa(foco * aberto);
        mapa(level, a);
        v.set("uAltR", mapaX - (float) a.ancora.x, mapaZ - (float) a.ancora.z, MAP, topo);
        for (UltAto x : ATOS) {
            if (x != a) {
                x.v.set("uAltR", v.all("uAltR"));
            }
        }

        UltGl.begin();
        hdr = UltGl.fit(hdr, w, h, true);
        hdr.copyDepthFrom(main);
        hdr.bindWrite(true);
        UltGl.texture("uCena", FxPost.sceneColor());
        UltGl.texture("uProf", FxPost.sceneDepth());
        UltGl.texture("uAlt", alturas);
        UltGl.screen("cena_" + a.nome, v, null, false);
        boolean solidas = false;
        for (UltAto x : ATOS) {
            x.solidas = false;
            x.malhas();
            solidas |= x.solidas;
        }
        // the volume at half size (a third on big screens), stopped by whatever is in front of it
        boolean medio = FxConfig.effectQuality() < 2;
        int parte = (h > 1200 ? 3 : 2) + (medio ? 1 : 0);
        for (UltAto x : ATOS) {
            if (!x.volLiga || x.centro().distanceTo(cam) > 420) {
                continue;
            }
            fumaca = UltGl.fit(fumaca, w / parte, h / parte, false);
            fumaca.bindWrite(true);
            UltGl.texture("uProf", hdr.getDepthTextureId());
            UltGl.screen("vol_" + x.nome, x.v, new Vals().set("uPassos", medio ? x.passos * 2 / 3 : x.passos), false);
            hdr.bindWrite(true);
            UltGl.texture("uE", fumaca.getColorTextureId());
            UltGl.screen("mistura", x.v, new Vals().set("uGan", x.ganhoVol), true);
        }
        boolean brilha = FxConfig.get(FxConfig.BLOOM);
        if (brilha) {
            brilho(w, h, v, a.nome.equals("genki") ? .78f : .8f);
        }
        main.bindWrite(true);
        UltGl.texture("uA", hdr.getColorTextureId());
        UltGl.texture("uB", brilha ? SOBE[0].getColorTextureId() : hdr.getColorTextureId());
        UltGl.texture("uC", FxPost.sceneColor());
        float peso = 0;
        for (UltAto x : ATOS) {
            peso = Math.max(peso, x.peso());
        }
        UltGl.screen("sai", v, new Vals().set("uK", brilha ? a.bloom : 0).set("uForca", peso), false);
        if (solidas) {
            main.copyDepthFrom(hdr);
            FxPost.refreshDepth();
        }
    }

    private static void brilho(int w, int h, Vals v, float limite) {
        int de = hdr.getColorTextureId(), dw = w, dh = h;
        for (int i = 0; i < NIVEIS; i++) {
            DESCE[i] = UltGl.fit(DESCE[i], w >> i + 1, h >> i + 1, false);
            DESCE[i].bindWrite(true);
            UltGl.texture("uA", de);
            UltGl.screen("desce", v, new Vals().set("uPx", 1f / dw, 1f / dh).set("uLim", i == 0 ? limite : 0).set("uAz", 1), false);
            de = DESCE[i].getColorTextureId();
            dw = DESCE[i].width;
            dh = DESCE[i].height;
        }
        for (int i = NIVEIS - 2; i >= 0; i--) {
            SOBE[i] = UltGl.fit(SOBE[i], DESCE[i].width, DESCE[i].height, false);
            SOBE[i].bindWrite(true);
            UltGl.texture("uA", de);
            UltGl.texture("uB", DESCE[i].getColorTextureId());
            UltGl.screen("sobe", v, new Vals().set("uPx", 1f / DESCE[i + 1].width, 1f / DESCE[i + 1].height).set("uK", .82f), false);
            de = SOBE[i].getColorTextureId();
        }
    }

    // 1 = day, 0 = deep night (rain and storms in between)
    private static float dia(ClientLevel level) {
        return level.dimensionType().hasSkyLight() ? Mth.clamp((level.getSkyDarken(parcial) - .2f) / .8f, 0, 1) : 1;
    }

    private static void comuns(UltAto a, RenderLevelStageEvent event, ClientLevel level, Camera camera, Vec3 cam, double now, float dia, Minecraft mc) {
        Vals v = a.v;
        Vector3f c = a.rel(cam);
        Matrix4f view = new Matrix4f(event.getModelViewMatrix()).translate(-c.x, -c.y, -c.z), proj = event.getProjectionMatrix();
        v.set("uCam", c.x, c.y, c.z).mat("viewMatrix", view).mat("projectionMatrix", proj).mat("uIP", new Matrix4f(proj).invert())
                .mat("uIV", new Matrix4f(view).invert());
        if (!a.relogioProprio()) {
            // seconds of the world, wrapped long before a float loses the hundredths
            v.set("uT", a.t);
        }
        v.set("uDia", dia).set("uGanho", 1 + 1.5f * (1 - dia)).set("uCeuN", UltAto.mx(.34f, 1, dia));
        float r = mc.options.getEffectiveRenderDistance() * 16f;
        v.set("uLonge", r * .6f, r * .95f);
        float nuvem = level.effects().getCloudHeight();
        v.set("uNuvem", Float.isNaN(nuvem) ? 1.0e6f : (float) (nuvem + .33 - a.ancora.y));
        float ang = level.getSunAngle(parcial);
        boolean sol = Mth.cos(ang) > 0;
        v.set("uSol", (sol ? -1 : 1) * Mth.sin(ang), Math.abs(Mth.cos(ang)) + .15f, .05f);
        Entity dono = a.entidade();
        Vector3f g = dono == null ? new Vector3f(0, 1, 0) : a.rel(dono.getPosition(parcial)).add(0, 1, 0);
        v.set("uGoku", g.x, g.y, g.z);
        corpos(a, level, camera, cam);
    }

    // The people and beasts near the camera: their light is worked out as bodies, not as blocks.
    private static void corpos(UltAto a, ClientLevel level, Camera camera, Vec3 cam) {
        List<LivingEntity> perto = new ArrayList<>();
        for (Entity e : level.entitiesForRendering()) {
            if (e instanceof LivingEntity l && l.distanceToSqr(cam) < 48 * 48 && (l != camera.getEntity() || camera.isDetached())) {
                perto.add(l);
            }
        }
        perto.sort((x, y) -> Double.compare(x.distanceToSqr(cam), y.distanceToSqr(cam)));
        int n = Math.min(8, perto.size());
        float[] c = new float[32];
        for (int i = 0; i < n; i++) {
            LivingEntity e = perto.get(i);
            Vector3f p = a.rel(e.getPosition(parcial));
            c[i * 4] = p.x;
            c[i * 4 + 1] = p.y;
            c[i * 4 + 2] = p.z;
            c[i * 4 + 3] = e.getBbHeight();
        }
        a.v.set("uCorpo", c).set("uCorpos", n);
    }

    // ---------- the height map: what stands between a light and each block ----------

    private static int mapaX, mapaZ;

    private static void mapa(ClientLevel level, UltAto a) {
        if (alturas == 0) {
            alturas = UltGl.floats(MAP);
        }
        if (alturasDe != a) {
            alturasDe = a;
            mapaX = (int) a.ancora.x - MAP / 2;
            mapaZ = (int) a.ancora.z - MAP / 2;
            faixa(level, a, 0, MAP);
            UltGl.rows(alturas, MAP, 0, MAP, ALTURA);
            linha = 0;
        } else {
            // blocks break and grow: a few rows a frame keep it true
            faixa(level, a, linha, 16);
            UltGl.rows(alturas, MAP, linha, 16, ALTURA);
            linha = (linha + 16) % MAP;
        }
    }

    private static void faixa(ClientLevel level, UltAto a, int de, int quantas) {
        Map<Long, Heightmap> chunks = new HashMap<>();
        float alto = de == 0 ? -1000 : topo;
        for (int j = de; j < de + quantas; j++) {
            int z = mapaZ + j;
            for (int i = 0; i < MAP; i++) {
                int x = mapaX + i;
                Heightmap hm = chunks.computeIfAbsent(((long) (x >> 4) << 32) ^ (z >> 4 & 0xFFFFFFFFL), k -> {
                    ChunkAccess ch = level.getChunk(x >> 4, z >> 4, ChunkStatus.FULL, false);
                    return ch == null ? null : ch.getOrCreateHeightmapUnprimed(Heightmap.Types.MOTION_BLOCKING);
                });
                float y = hm == null ? -1000 : (float) (hm.getFirstAvailable(x & 15, z & 15) - a.ancora.y);
                ALTURA[j * MAP + i] = y;
                alto = Math.max(alto, y);
            }
        }
        topo = alto;
    }
}
