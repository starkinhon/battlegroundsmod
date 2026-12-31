// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.universe.namek.Ponto.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;
import com.starkinhon.battlegroundsmod.client.fx.FxShaders;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.universe.namek.Incursao;
import com.starkinhon.battlegroundsmod.universe.namek.Ponto;
import com.starkinhon.battlegroundsmod.universe.namek.Torre;
import com.starkinhon.battlegroundsmod.world.NamekGenerator;
import com.starkinhon.battlegroundsmod.world.NamekWorld;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.Input;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The incursion in Namek on the screen: the approved preview (forja/namek-ginyu, incursao.js) played in the real Namek, in front of
// Freeza's ship. The crack, the village behind it and the rain stay in the sky while the fight lasts and close with it.
// The clock is the world's (universe/namek/Incursao says when it began), so everyone of the group sees the same instant; each one sees
// his own character in front, hiding behind the rocks.
public final class IncursaoScene {
    private static final double Y = NamekGenerator.ZERO, SH = SHINRA, RA = RACHA, TO = TORRE_CAI;
    private static final double[] DE0 = {-222, 178, -44}, AL = {-114, 118, -52};

    private static ModPayloads.IncursaoState st = vazio();
    private static boolean camera, pediu, quebrou;
    private static double tocou = -1;
    // what the light of the sky was when the crack closed
    private static double some;

    private IncursaoScene() {
    }

    private static ModPayloads.IncursaoState vazio() {
        return new ModPayloads.IncursaoState(0, 0, 0, List.of(), -1, -1, 0, 0, false);
    }

    private static Incursao.Fase fase() {
        return Incursao.Fase.values()[Mth.clamp(st.fase(), 0, Incursao.Fase.values().length - 1)];
    }

    // ---------------------------------------------------------------- from the server

    public static void state(ModPayloads.IncursaoState s) {
        boolean nova = s.cena() != st.cena() && s.fase() != 0;
        Incursao.Fase antes = fase();
        st = s;
        Minecraft mc = Minecraft.getInstance();
        if (nova) {
            solta();
            tocou = -1;
            pediu = false;
            quebrou = false;
        }
        if (cutscene() && !camera) {
            camera = true;
            CutsceneCamera.begin("incursao");
            if (mc.screen != null) {
                mc.setScreen(null);
            }
        } else if (!cutscene() && camera) {
            fecha();
        }
        if (antes == Incursao.Fase.CENA && fase() != Incursao.Fase.CENA) {
            cala();
        }
        if (fase() == Incursao.Fase.NADA && antes != Incursao.Fase.NADA) {
            solta();
        }
    }

    public static void clear() {
        st = vazio();
        if (camera) {
            fecha();
        }
        cala();
        solta();
        tocou = -1;
    }

    private static void fecha() {
        camera = false;
        CutsceneCamera.end("incursao");
    }

    private static boolean aqui() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.player != null && mc.level.dimension() == NamekWorld.LEVEL;
    }

    // This player is in the cutscene now.
    public static boolean cutscene() {
        Minecraft mc = Minecraft.getInstance();
        return fase() == Incursao.Fase.CENA && mc.player != null && st.gente().contains(mc.player.getUUID()) && aqui();
    }

    // Seconds of the scene; past its end while the fight goes on (or when it was skipped).
    private static double tempo(float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return 0;
        }
        double t = Math.max(0, (mc.level.getGameTime() + partial - st.cena()) / 20.0);
        return fase() == Incursao.Fase.CENA ? Math.min(t, FIM - .001) : Math.max(t, FIM);
    }

    private static double naFase(float partial) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0 : Math.max(0, (mc.level.getGameTime() + partial - st.desde()) / 20.0);
    }

    // How open the crack is: whole in the scene, closing as they hold him, gone after he goes back.
    private static double aberto(double t, float partial) {
        return switch (fase()) {
            case CENA -> lento((t - RA - .7) / 2.6);
            case SEGURA -> 1 - .62 * st.racha();
            case TRAI -> .38 * (1 - lento((naFase(partial) - 3.7) / .8));
            default -> 0;
        };
    }

    // The storm over the light of the place.
    private static double escuro(double t, float partial) {
        return switch (fase()) {
            case CENA -> su((t - RA - .6) / 3);
            case SEGURA -> 1;
            case TRAI -> 1 - .75 * su((naFase(partial) - 3.7) / 2);
            case FREEZA -> .25;
            case FIM -> .25 * (1 - su(naFase(partial) / 4));
            default -> 0;
        };
    }

    public static boolean semNuvens() {
        return aqui() && fase() != Incursao.Fase.NADA && escuro(tempo(0), 0) > .1;
    }

    // ---------------------------------------------------------------- numbers

    private static double cl(double x) {
        return x < 0 ? 0 : Math.min(x, 1);
    }

    private static double su(double x) {
        x = cl(x);
        return x * x * (3 - 2 * x);
    }

    private static double lento(double x) {
        x = cl(x);
        return x * x * x * (x * (x * 6 - 15) + 10);
    }

    private static double eo(double x, double p) {
        return 1 - Math.pow(1 - cl(x), p);
    }

    private static double mx(double a, double b, double k) {
        return a + (b - a) * k;
    }

    private static Vec3 li(Vec3 a, Vec3 b, double k) {
        return a.lerp(b, k);
    }

    private static double dg(double a, double b) {
        return Math.atan2(Math.sin(a - b), Math.cos(a - b));
    }

    private static double ang(double a, double b, double k) {
        return a + dg(b, a) * k;
    }

    private static Vec3 passa(double t) {
        double u = cl((t - CEU) / (RA - CEU)), k = .55 * u + .45 * u * u;
        return new Vec3(mx(DE0[0], AL[0], k), Y + mx(DE0[1], AL[1], k), mx(DE0[2], AL[2], k));
    }

    private static Vec3 desce(double t) {
        double u = cl((t - 12.8) / (CARA - .3 - 12.8)), k = 1 - Math.pow(1 - u, 1.5);
        return new Vec3(mx(FUX, PX, k), mx(FUY + 26, chao(PX, PZ) + 1.5, k), mx(FUZ, PZ, k));
    }

    // ---------------------------------------------------------------- the bodies

    private static final NkPose PE = NkPose.de(0, 11.8, 0, -2.2, 0, .4, 2.2, 0, -.4, 10, -82, -10, -82, 0, 0, 4),
            VOO = NkPose.de(0, 12, 0, -1.3, .6, -1.2, 1.3, 0, .6, 16, -74, -16, -74, 1, 0, 14),
            MAO_ = NkPose.de(0, 11.5, 0, -2.8, 0, 1.6, 2.8, 0, -1.8, -20, 4, -14, -78, 3, -10, 0).com(0, 0, 1.08),
            ESC = NkPose.de(0, 7.4, -1, -3.2, .2, -7.6, 3.2, 0, 4.4, 22, -48, -26, -40, 17, 0, -6),
            ESPIA = NkPose.de(0, 9.6, -1, -3.2, .2, -7.6, 3.2, 0, 4.4, 22, -48, -26, -40, 6, 0, -6),
            COBRE = NkPose.de(0, 8.2, -1.6, -3.6, 0, -6.4, 3.4, 0, 3.8, -26, 18, 26, 14, 20, 0, 18),
            LUTA = NkPose.de(0, 10.6, 0, -3.8, 0, -3.6, 3.4, 0, 3.4, -6, -8, 10, -28, 9, 14, -6).com(.8, .6, 1),
            JOGA = NkPose.de(0, 12, 0, -3, 4, 5, 3, 2, 6.5, 30, 40, -30, 46, 22, 0, 10),
            DESLIZA = NkPose.de(0, 7.6, -.6, -4.4, 0, -5.6, 4.2, 0, 4.4, 34, -70, -60, -10, 30, 0, -20),
            IMPERA = NkPose.de(0, 11.6, 0, -2.6, 0, .8, 2.6, 0, -.8, 32, -62, -32, -62, 2, 0, -2);

    // the pose of the body being drawn right now, for posa()
    private static final class Corpo {
        NkPose pose;
        double x, y, z, yaw, pit;
        float hy, hp;
        boolean some;
    }

    private static Corpo agora;
    private static LivingEntity quem;

    // Called at the end of a player's pose (client/SkillAnimations): true when this body is one of the scene's.
    public static boolean posa(LivingEntity entity, HumanoidModel<?> model) {
        if (agora == null || entity != quem) {
            return false;
        }
        agora.pose.put(model, agora.hy, agora.hp);
        return true;
    }

    public static void onNameTag(net.neoforged.neoforge.client.event.RenderNameTagEvent event) {
        if (agora != null) {
            event.setCanRender(net.neoforged.neoforge.common.util.TriState.FALSE);
        }
    }

    // Nothing in the hands of who is in the scene (mixin/ItemInHandLayerMixin).
    public static boolean maosVazias(LivingEntity entity) {
        return agora != null && entity == quem;
    }

    private static final double FS = Math.atan2(HX - PX, HZ - PZ);

    private static Corpo corpo(NkPose p, double x, double y, double z, double yaw, double pit, double hy, double hp) {
        Corpo c = new Corpo();
        c.pose = p;
        c.x = x;
        c.y = y;
        c.z = z;
        c.yaw = yaw;
        c.pit = pit;
        c.hy = (float) hy;
        c.hp = (float) hp;
        return c;
    }

    private static double po(double t) {
        return su((t - CARA - .1) / .5);
    }

    private static double painY(double t) {
        return mx(desce(t).y, chao(PX, PZ), po(t)) + 4.6 * lento((t - JUNTO - 1) / 2.4);
    }

    private static Corpo freeza(double t) {
        double w = t - SH, fy = chao(FX, FZ);
        if (w < .1) {
            double an = lento((t - .1) / 3.9), x = mx(-79.4, FX, an), z = mx(-12.2, FZ, an), pouso = su((an - .86) / .14);
            double y = mx(Math.max(chao(PX, PZ), chao(x, z)) + .55 + .05 * Math.sin(t * 2.4), fy, pouso), ida = Math.atan2(FX + 79.4, FZ + 12.2);
            double od = su((t - ORDEM - .3) / .4) * (1 - su((t - CEU + .5) / .4)), vira = lento((t - CEU + .35) / .8);
            Vec3 cps = passa(t), alvo = t < RA + .5 ? cps : li(rasgo(), desce(t), su((t - 13.6) / 1.2));
            alvo = li(cps, alvo, su((t - RA - .3) / .6));
            double dx = alvo.x - x, dz = alvo.z - z, ya = Math.atan2(dx, dz), corpo = ang(ang(ida, ya, vira), FS + Math.PI, su((t - DOR) / 1.5));
            double sobe = Math.atan2(alvo.y - y - 1.5, Math.hypot(dx, dz)) * su((t - CEU + .1) / .5) * (1 - po(t)), gu = su((t - CARA - 1.7) / .5);
            NkPose fp = NkPose.mescla(IMPERA.braco(150, -70, -150, -70), VOO.braco(20, -72, -20, -72), (1 - pouso) * .7);
            NkPose ord = fp.copia();
            ord.ra[0] = -8;
            ord.ra[1] = 58;
            ord.xr = 1.05f;
            ord.hp = -4;
            fp = NkPose.mescla(fp, ord, od);
            fp = NkPose.mescla(NkPose.mescla(fp, IMPERA, su((t - RA - .2) / .4)), LUTA, gu);
            return corpo(fp, x, y, z, corpo, 0, Mth.clamp(dg(ya, corpo) * vira, -1.1, 1.1), -Mth.clamp(sobe * .9, -.2, 1.05));
        }
        double k = w - .1, tv = 1.05, a = cl(k / tv), d = cl((k - tv) / .95), e = 1 - Math.pow(1 - d, 2.2), q = mx(.845 * a, 1, e);
        double le = su((t - JUNTO - .5) / .7), vi = su((t - 28.0) / .35) * (1 - su((t - 30.6) / .4)), no = su((k - tv + .12) / .22);
        NkPose pp = NkPose.mescla(NkPose.mescla(NkPose.mescla(JOGA, DESLIZA, no), IMPERA, le), LUTA, su((t - FINAL - .3) / .5));
        double x = mx(FX, JX, q), z = mx(FZ, JZ, q), piso = a < 1 ? mx(fy, chao(JX, JZ), a) : chao(x, z);
        return corpo(pp, x, piso + 4.4 * Math.sin(Math.PI * a) * (1 - .25 * a), z, FS + Math.PI, -.55 * Math.sin(Math.PI * Math.min(1, a * 1.1)), 1.05 * vi,
                -.03 - .2 * su((t - FINAL) / .5));
    }

    private static Corpo jogador(double t, int i) {
        double w = t - SH, jj = su((t - SH - 1.7) / .7), ol = su((t - RA - .2 - i * .2) / .4) * (1 - su((t - CARA + .8) / .5)), co = su((w - .1) / .12);
        double es = .8 * su((t - RA - .5 - i * .2) / .8) * (1 - su((w + .4) / .3));
        NkPose p = NkPose.mescla(NkPose.mescla(NkPose.mescla(ESC, ESPIA, es), COBRE, co), LUTA, jj);
        if (w > 0 && w < 1.6) {
            p.lean += (float) (Math.sin(t * 50 + i) * 1.5);
        }
        Vec3 l = Ponto.lugar(i);
        double re = w > .1 ? .9 * eo((w - .1) / .8, 2) * .5 * (1 - jj) : 0, vf = i == 0 ? su((t - 28.3) / .3) * (1 - su((t - 30.7) / .4)) : 0;
        return corpo(p, l.x + re, chao(l.x + re, l.z + re), l.z + re, FS + Math.PI, 0, -.95 * vf, -.62 * ol - .2 * su((t - FINAL) / .5));
    }

    private static Corpo pain(double t) {
        double w = t - SH, so = lento((t - JUNTO - 1) / 2.4), ma = lento((t - Ponto.MAO - .15) / .7) * (1 - su((t - JUNTO - .5) / 1)), rec = w > 0 ? Math.exp(-w * 5) : 0;
        NkPose p = NkPose.mescla(NkPose.mescla(PE, VOO, Math.max(1 - po(t), so)), MAO_, ma);
        p.lean -= (float) (6 * rec);
        Vec3 de = desce(t);
        Corpo c = corpo(p, de.x, painY(t), de.z, FS, 0, 0, mx(.24, -.03, su((t - CARA - .4) / .5)) + .1 * so);
        c.some = t <= 12.8;
        return c;
    }

    private static LivingEntity bFreeza, bPain;

    private static void bonecos(ClientLevel level) {
        if (bFreeza == null || bFreeza.level() != level) {
            bFreeza = ModEntities.FREEZA.get().create(level);
            bPain = ModEntities.PAIN.get().create(level);
            bFreeza.setId(-7_310_001);
            bPain.setId(-7_310_002);
        }
    }

    private static void desenha(LivingEntity e, Corpo c, Vec3 cam, float partial, MultiBufferSource buffers) {
        if (c.some) {
            return;
        }
        EntityRenderDispatcher d = Minecraft.getInstance().getEntityRenderDispatcher();
        float b0 = e.yBodyRot, b1 = e.yBodyRotO, h0 = e.yHeadRot, h1 = e.yHeadRotO, x0 = e.getXRot(), x1 = e.xRotO;
        boolean meu = e instanceof Player;
        if (!meu) {
            e.setPos(c.x, c.y, c.z);
            e.xo = e.xOld = c.x;
            e.yo = e.yOld = c.y;
            e.zo = e.zOld = c.z;
        }
        e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = (float) -Math.toDegrees(c.yaw);
        e.setXRot(0);
        e.xRotO = 0;
        agora = c;
        quem = e;
        try {
            PoseStack pose = new PoseStack();
            pose.translate(c.x - cam.x, c.y - cam.y, c.z - cam.z);
            int light = LevelRenderer.getLightColor(e.level(), BlockPos.containing(c.x, Math.min(c.y + 1, 310), c.z));
            // (the player's shadow comes from his real body, which stands in the same place)
            d.setRenderShadow(!meu && Math.abs(c.pit) < .01);
            if (Math.abs(c.pit) >= .01) {
                pose.mulPose(com.mojang.math.Axis.YP.rotation((float) c.yaw));
                pose.mulPose(com.mojang.math.Axis.XP.rotation((float) c.pit));
                pose.mulPose(com.mojang.math.Axis.YP.rotation((float) -c.yaw));
            }
            d.render(e, 0, 0, 0, 0, partial, pose, buffers, light);
        } finally {
            d.setRenderShadow(true);
            agora = null;
            quem = null;
            e.yBodyRot = b0;
            e.yBodyRotO = b1;
            e.yHeadRot = h0;
            e.yHeadRotO = h1;
            e.setXRot(x0);
            e.xRotO = x1;
        }
    }

    // The real bodies hide while the scene draws its own.
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (agora == null && cutscene() && st.gente().contains(event.getEntity().getUUID())) {
            event.setCanceled(true);
        }
    }

    // ---------------------------------------------------------------- the camera

    private record Plano(Vec3 p, Vec3 q, double fov) {
    }

    private static Plano entre(Vec3 a, Vec3 b, Vec3 d, Vec3 e, double u, double f0, double f1) {
        return new Plano(li(a, b, u), li(d, e, u), mx(f0, f1, u));
    }

    private static Vec3 v(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    private static Vec3 at(double f, double l, double y) {
        double s = Math.sin(.93), k = Math.cos(.93);
        return v(PX + s * f + k * l, y, PZ + k * f - s * l);
    }

    private static Plano plano(double t) {
        double g = chao(PX, PZ), gh = chao(HX, HZ), fy = chao(FX, FZ), plx = HX - .2, plz = HZ - .75;
        if (t < ORDEM) {
            return entre(v(-76.4, g + .55, -1.6), v(-71, g + 1.3, 4.2), v(-79.4, g + .9, -8), v(-73.2, g + 1.1, -3.4), lento(t / 4), 54, 48);
        }
        if (t < CEU - .3) {
            return entre(v(FX + 1.9, fy + 1.45, FZ + 2.1), v(FX + 1.55, fy + 1.55, FZ + 1.75), v(FX, fy + 1.4, FZ), v(FX, fy + 1.5, FZ), lento((t - ORDEM) / 2), 46, 40);
        }
        if (t < CARA) {
            double a = lento((t - RA) / 2.6), k = lento((t - 13.6) / 1.5), ab = lento((t - 15.6) / 2.6);
            Vec3 h = li(v(-108, g + 62, -46), v(-112, g + 74, -51), a), q = li(h, desce(t).add(0, .4 + .8 * ab, 0), k * (1 - .02 * ab));
            return new Plano(v(-70.6 + .4 * ab, fy + .35 + .75 * ab, 1.8 + .9 * ab), q, mx(mx(mx(78, 88, a), 20, k), 56, ab));
        }
        if (t < 20.7) {
            return entre(at(8.4, 1.5, g + 2), at(7.7, 1.35, g + 1.9), v(PX, g + 1.35, PZ), v(PX, g + 1.4, PZ), lento((t - CARA) / 1.9), 42, 38);
        }
        if (t < Ponto.MAO) {
            return entre(at(3.4, .9, g + 1.5), at(2.3, .5, g + 1.6), v(PX, g + 1.45, PZ), v(PX, g + 1.6, PZ), lento((t - 20.7) / 1.9), 46, 40);
        }
        if (t < JUNTO) {
            return entre(v(plx + 3.6, gh + 3.1, plz + 4.6), v(plx + 5.2, gh + 2.9, plz + 5.6), v(PX, g + 3.8, PZ - 2), v(plx - 3, gh + 2.6, plz - 3.4),
                    lento((t - SH - .3) / 1.7), 58, 62);
        }
        if (t < FINAL) {
            return entre(v(HX - 3.9, gh + 1.75, HZ - 4.9), v(HX - 3.3, gh + 1.6, HZ - 4.5), v(HX + .5, gh + 1, HZ - 1.7), v(HX + .5, gh + 1.1, HZ - 1.75),
                    lento((t - JUNTO) / 2.4), 54, 48);
        }
        return entre(v(HX + 3.4, gh + 1.7, HZ + 2.6), v(HX + 6.4, gh + 3, HZ + 6.2), v(HX - 8, gh + 4.4, HZ - 8), v(HX - 23, gh + 17, HZ - 16),
                lento((t - FINAL) / 4.4), 58, 80);
    }

    private static double tremor(double t) {
        return .003 + (t > RA ? .16 * Math.exp(-(t - RA) * 2) : 0) + (t > TO ? .2 * Math.exp(-(t - TO) * 3) : 0)
                + (t > SH ? .34 * Math.exp(-(t - SH) * 1.8) : t > Ponto.MAO + .4 ? .02 * (t - Ponto.MAO - .4) : 0);
    }

    private static double treme(double t, double k, double f) {
        return Math.sin(t * f + k) * .6 + Math.sin(t * f * 1.73 + k * 2.1) * .4;
    }

    public static FaceCutscene.Shot shot(float partial) {
        double t = tempo(partial), a = tremor(t);
        Plano c = plano(t);
        Vec3 p = c.p.add(Math.sin(t * .9) * .01 + treme(t, 1, 47) * a, Math.sin(t * 1.27 + 1) * .008 + treme(t, 4, 53) * a, treme(t, 7, 41) * a), d = c.q.subtract(p).normalize();
        return new FaceCutscene.Shot(p, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.asin(Mth.clamp(d.y, -1, 1))));
    }

    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (cutscene()) {
            event.setFOV(plano(tempo((float) event.getPartialTick())).fov);
        }
    }

    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (!cutscene()) {
            return;
        }
        Input in = event.getInput();
        in.forwardImpulse = in.leftImpulse = 0;
        in.up = in.down = in.left = in.right = in.jumping = in.shiftKeyDown = false;
    }

    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (!aqui() || fase() == Incursao.Fase.NADA) {
            return;
        }
        float pt = (float) event.getPartialTick(), k = (float) escuro(tempo(pt), pt) * .8f;
        event.setRed(Mth.lerp(k, event.getRed(), .27f));
        event.setGreen(Mth.lerp(k, event.getGreen(), .36f));
        event.setBlue(Mth.lerp(k, event.getBlue(), .40f));
    }

    // ---------------------------------------------------------------- sound

    // name, second, volume, second it is cut (0: plays to its end)
    private static final Object[][] SONS = {{"n_vento", 0., .5, RA}, {"j_flutua", .05, .2, 0.}, {"j_pousa", 3.75, .3, 0.}, {"n_apito", 4.55, .5, 0.}, {"n_apito", 4.72, .5, 0.},
            {"j_capsula", CEU, .48, RA + .02}, {"j_explode", RA - .02, 1., 0.}, {"j_racha", RA + .52, .72, 0.}, {"j_buraco", RA + 1.2, .22, SH - .55},
            {"j_chuva", 11.2, .22, SH - .5}, {"j_trovao", 12.18, .38, 0.}, {"j_vila", 12., .36, 0.}, {"j_desce", 14.9, .5, 0.}, {"j_trovao", 15.68, .3, 0.},
            {"j_trovao2", 18.2, .28, 0.}, {"j_pousa", CARA + .3, .6, 0.}, {"j_esferas", CARA + .45, .42, SH - .6}, {"i_olho", 20.5, .34, 22.5}, {"j_mao", Ponto.MAO + .05, .7, SH - .5},
            {"j_shinra", SH - .02, 1., 0.}, {"j_nave", SH + .28, .72, 0.}, {"j_voa", SH + .1, .5, 0.}, {"j_arrasta", SH + 1.13, .8, 0.}, {"j_chuva", SH + 2., .24, FIM - .2},
            {"j_buraco", SH + 3.2, .2, FIM - .2}, {"j_trovao2", 27., .2, 0.}, {"j_trovao", 31.58, .3, 0.}, {"j_torre_cai", TO - 1.5, .6, 0.}, {"j_torre", TO - .02, .95, 0.},
            {"j_trovao2", 34.3, .3, 0.}};

    private static final List<Som> TOCANDO = new ArrayList<>();

    private static final class Som extends AbstractTickableSoundInstance {
        private final double corta;
        private final float cheio;

        Som(String nome, double volume, double corta) {
            super(SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "incursao_" + nome)), SoundSource.PLAYERS,
                    RandomSource.create());
            this.volume = this.cheio = (float) volume;
            this.corta = corta;
            this.attenuation = SoundInstance.Attenuation.NONE;
            this.relative = true;
        }

        private boolean cala;

        @Override
        public void tick() {
            if (cala || corta > 0 && tempo(0) >= corta) {
                volume -= cheio / 6;
                if (volume <= 0) {
                    stop();
                }
            }
        }
    }

    private static void cala() {
        TOCANDO.forEach(s -> s.cala = true);
        TOCANDO.clear();
    }

    private static void sons(double a, double b) {
        Minecraft mc = Minecraft.getInstance();
        for (Object[] s : SONS) {
            double at = (Double) s[1];
            if (a < at && b >= at) {
                Som som = new Som((String) s[0], (Double) s[2], (Double) s[3]);
                TOCANDO.add(som);
                mc.getSoundManager().play(som);
            }
        }
        TOCANDO.removeIf(AbstractTickableSoundInstance::isStopped);
    }

    // ---------------------------------------------------------------- tick

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (!aqui()) {
            if (camera) {
                fecha();
            }
            return;
        }
        if (fase() == Incursao.Fase.NADA) {
            if (st.torre()) {
                chuvaTorre(mc);
            }
            return;
        }
        double t = tempo(0);
        if (cutscene()) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            sons(tocou, t);
            tocou = t;
            if (!pediu && t > .6 && mc.screen == null && mc.options.keyJump.isDown()) {
                pediu = true;
                PacketDistributor.sendToServer(new ModPayloads.IncursaoPula());
            }
        } else if ((fase() == Incursao.Fase.SEGURA || fase() == Incursao.Fase.TRAI) && mc.level.getGameTime() % 34 == 0 && aberto(t, 0) > .05) {
            Vec3 p = mc.player.position();
            mc.level.playLocalSound(p.x, p.y + 12, p.z, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, .35f, .8f, false);
        }
        if (fase() == Incursao.Fase.TRAI) {
            double f = naFase(0);
            if (f >= 4.4 && f < 4.45) {
                mc.getSoundManager().play(new Som("j_racha", .8, 0));
            }
        }
    }

    // The rain that stayed: only over the tower.
    private static void chuvaTorre(Minecraft mc) {
        double d = mc.player.position().distanceTo(Vec3.atCenterOf(Torre.base()));
        if (d < 40 && mc.level.getGameTime() % 30 == 0) {
            BlockPos b = Torre.base();
            mc.level.playLocalSound(b.getX(), b.getY() + 3, b.getZ(), SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, .4f, .8f, false);
        }
    }

    // ---------------------------------------------------------------- what is made once

    private static final class Pedaco {
        NkMalha malha;
        double vx, vy, vz, wx, wy, wz, at;
    }

    private static Map<Integer, List<BlockPos>> cortes;
    private static final List<Pedaco> NAVE = new ArrayList<>();
    private static NkMalha torre;
    private static VertexBuffer vila, capsula;
    private static final Random R = new Random(29);

    private static void solta() {
        NAVE.forEach(p -> {
            if (p.malha != null) {
                p.malha.close();
            }
        });
        NAVE.clear();
        cortes = null;
        if (torre != null) {
            torre.close();
            torre = null;
        }
        if (vila != null) {
            vila.close();
            vila = null;
        }
        if (capsula != null) {
            capsula.close();
            capsula = null;
        }
        bFreeza = bPain = null;
        po = null;
    }

    // A little each frame, before each thing shows up.
    private static void monta(ClientLevel level, double t) {
        if (vila == null) {
            vila = faz(IncursaoScene::fazVila);
            return;
        }
        if (fase() != Incursao.Fase.CENA) {
            return;
        }
        if (capsula == null) {
            capsula = faz(IncursaoScene::fazCapsula);
            return;
        }
        if (torre == null && t > .3) {
            Map<BlockPos, BlockState> m = new HashMap<>();
            Torre.blocos().forEach(b -> m.put(b.pos(), b.state()));
            int light = net.minecraft.client.renderer.LightTexture.pack(3, 12);
            torre = NkMalha.faz(new ArrayList<>(m.keySet()), m::get, p -> light, false);
            return;
        }
        if (cortes == null && t > .6 && t < SH) {
            cortes = new HashMap<>();
            for (BlockPos p : Ponto.nave(level)) {
                double r = Math.hypot(p.getX() + 80, p.getZ() + 60);
                int k = (int) Math.floor((Math.atan2(p.getZ() + 60, p.getX() + 80) / 6.2832 + .5) * 10) % 10 + (r < 19 ? 10 : 0);
                cortes.computeIfAbsent(k, i -> new ArrayList<>()).add(p);
            }
            return;
        }
        if (cortes != null && !cortes.isEmpty() && t < SH) {
            Integer k = cortes.keySet().iterator().next();
            List<BlockPos> blocos = cortes.remove(k);
            java.util.Set<BlockPos> dele = new java.util.HashSet<>(blocos);
            Pedaco p = new Pedaco();
            p.malha = NkMalha.faz(blocos, b -> dele.contains(b) ? level.getBlockState(b) : null, b -> LevelRenderer.getLightColor(level, b), true);
            if (p.malha == null) {
                return;
            }
            double dx = p.malha.cx - PX, dz = p.malha.cz - PZ, l = Math.hypot(dx, dz), f = 26 + R.nextDouble() * 12;
            p.vx = dx / l * f + (R.nextDouble() - .5) * 8;
            p.vy = 15 + R.nextDouble() * 13;
            p.vz = dz / l * f;
            p.wx = (R.nextDouble() - .5) * 1.1 - .5;
            p.wy = (R.nextDouble() - .5) * .8;
            p.wz = (R.nextDouble() - .5) * 1.1;
            p.at = Math.max(0, (l - 20) / 150);
            NAVE.add(p);
        }
    }

    private static VertexBuffer faz(java.util.function.Consumer<BufferBuilder> o) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        o.accept(b);
        VertexBuffer vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
        vb.bind();
        vb.upload(b.buildOrThrow());
        VertexBuffer.unbind();
        return vb;
    }

    private static final float[] F1 = {.20f, .23f, .29f}, F2 = {.30f, .33f, .38f}, F3 = {.36f, .27f, .22f}, LZ = {1, .8f, .36f};
    private static final int[][][] CUBO = {{{-1, -1, 1}, {1, -1, 1}, {1, 1, 1}, {-1, 1, 1}}, {{1, -1, -1}, {-1, -1, -1}, {-1, 1, -1}, {1, 1, -1}}, {{1, -1, 1}, {1, -1, -1}, {1, 1, -1}, {1, 1, 1}},
            {{-1, -1, -1}, {-1, -1, 1}, {-1, 1, 1}, {-1, 1, -1}}, {{-1, 1, 1}, {1, 1, 1}, {1, 1, -1}, {-1, 1, -1}}, {{-1, -1, -1}, {1, -1, -1}, {1, -1, 1}, {-1, -1, 1}}};
    private static final int[][] NORMAL = {{0, 0, 1}, {0, 0, -1}, {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}};

    // A box turned by ry; the UVs are in blocks, so the painted pixels are the size of a block's.
    private static void caixa(BufferBuilder b, double x, double y, double z, double w, double h, double d, float[] c, double ry) {
        float cs = (float) Math.cos(ry), sn = (float) Math.sin(ry), brilha = c == LZ ? 1 : .5f;
        for (int f = 0; f < 6; f++) {
            float nx = NORMAL[f][0] * cs + NORMAL[f][2] * sn, nz = -NORMAL[f][0] * sn + NORMAL[f][2] * cs;
            for (int i = 0; i < 4; i++) {
                int[] k = CUBO[f][i];
                double lx = k[0] * w / 2, ly = k[1] * h / 2, lz = k[2] * d / 2;
                double u = f < 2 ? lx + w / 2 : f < 4 ? lz + d / 2 : lx + w / 2, vv = f < 4 ? ly + h / 2 : lz + d / 2;
                b.addVertex((float) (x + lx * cs + lz * sn), (float) (y + ly), (float) (z - lx * sn + lz * cs)).setUv((float) u, (float) vv).setColor(c[0], c[1], c[2], brilha)
                        .setNormal(nx, NORMAL[f][1], nz);
            }
        }
    }

    private static void fazVila(BufferBuilder b) {
        Random r = new Random(212);
        caixa(b, 0, 400, 0, 1, 1, 1, F1, 0);
        for (int k = 0; k < 90; k++) {
            double a = k * 2.4, raio = 7.2 * Math.sqrt(k) + r.nextDouble() * 3, x = Math.cos(a) * raio, z = Math.sin(a) * raio, af = -x * .63 - z * .77;
            if (af < 4 || Math.abs(x * .77 - z * .63) < 17 || raio > 63) {
                continue;
            }
            double alt = (92 - raio * .62) * (.6 + .5 * r.nextDouble()) + 8, w = 6 + r.nextDouble() * 6, ry = r.nextDouble() * 1.5, y = 0, ww = w;
            int n = alt > 45 ? 4 : 3;
            for (int i = 0; i < n; i++) {
                double h = alt / n * (1.15 - .1 * i);
                caixa(b, x, -y - h / 2, z, ww, h, ww, r.nextBoolean() ? F1 : F2, ry);
                caixa(b, x, -y - h + .5, z, ww + 1.6, 1.1, ww + 1.6, F3, ry);
                for (int q = 0; q < 3; q++) {
                    if (r.nextDouble() < .75) {
                        double s = r.nextBoolean() ? 1 : -1, e = (r.nextDouble() - .5) * ww * .7, yy = -y - 1.5 - r.nextDouble() * (h - 3), c = Math.cos(ry), sn = Math.sin(ry);
                        double lx = q % 2 == 1 ? s * (ww / 2 + .06) : e, lz = q % 2 == 1 ? e : s * (ww / 2 + .06);
                        caixa(b, x + lx * c + lz * sn, yy, z - lx * sn + lz * c, q % 2 == 1 ? .25 : 1.1, 1.5, q % 2 == 1 ? 1.1 : .25, LZ, ry);
                    }
                }
                y += h;
                ww *= .78;
            }
            caixa(b, x, -y - 5, z, .7, 10, .7, F3, ry);
            caixa(b, x + w * .62, -alt * .42, z, 1, alt * .8, 1, F3, 0);
            if (k % 3 == 0) {
                caixa(b, x, -alt * .35, z + 6, 1.1, 1.1, 14, F3, ry);
            }
            caixa(b, x, 1.4, z, w * 2.1, 3, w * 2.1, F1, ry);
        }
    }

    private static void fazCapsula(BufferBuilder b) {
        int n = 6;
        double q = .235;
        for (int i = -n; i <= n; i++) {
            for (int j = -n; j <= n; j++) {
                for (int k = -n; k <= n; k++) {
                    double d = Math.sqrt(i * i + j * j + k * k);
                    if (d > n + .3 || d < n - 1.05) {
                        continue;
                    }
                    boolean jan = k > 0 && Math.hypot(i, j - .5) < 1.8, por = k > 2.5 && Math.hypot(i, j) < 4.4;
                    float[] c = jan ? new float[] {.55f, .08f, .16f} : por && Math.hypot(i, j) > 3.5 ? new float[] {.42f, .43f, .50f}
                            : i == 0 && !por ? new float[] {.62f, .62f, .68f} : new float[] {.93f, .93f, .94f};
                    caixa(b, i * q, j * q, k * q, q * 1.01, q * 1.01, q * 1.01, c, 0);
                }
            }
        }
    }

    // ---- dust: x y z R, vx vy vz t0, life, seed, drag, kind (0 dust, 1 fire, 2 dark)
    private static List<double[]> po;

    private static double r(Random q) {
        return q.nextDouble();
    }

    private static List<double[]> po() {
        if (po != null) {
            return po;
        }
        po = new ArrayList<>();
        Random q = new Random(31);
        double g = chao(PX, PZ), tg = chao(TX, TZ);
        for (int i = 0; i < 70; i++) {
            double t = CEU + (RA - CEU) * (i + .5) / 70;
            Vec3 p = passa(t);
            po.add(new double[] {p.x + r(q) * 2 - 1, p.y + r(q) * 2 - 1, p.z + r(q) * 2 - 1, 2.4 + r(q) * 2.4, r(q) - .5, .5, r(q) - .5, t + .04, 1.6 + r(q) * 1.4, r(q), .7, i % 5 == 0 ? 1 : 0});
        }
        Vec3 p0 = passa(RA);
        for (int i = 0; i < 90; i++) {
            po.add(new double[] {p0.x + (r(q) - .5) * 4, p0.y + (r(q) - .5) * 4, p0.z + (r(q) - .5) * 4, 5 + r(q) * 7, (r(q) - .5) * 30, (r(q) - .4) * 26, (r(q) - .5) * 30,
                    RA + r(q) * .15, 1.6 + r(q) * 1.8, r(q), 1.6, i % 3 > 0 ? 1 : 2});
        }
        for (int i = 0; i < 80; i++) {
            double a = r(q) * 6.28, k = 5 + r(q) * 15;
            po.add(new double[] {TX + Math.cos(a) * 3, tg + r(q) * 3, TZ + Math.sin(a) * 3, 2 + r(q) * 3.4, Math.cos(a) * k, 1 + r(q) * 8, Math.sin(a) * k, TO + r(q) * .2,
                    2 + r(q) * 2.6, r(q), 1.3, 0});
        }
        for (int i = 0; i < 90; i++) {
            double a = i / 90. * 6.28;
            po.add(new double[] {PX + Math.cos(a) * 1.4, g + .1, PZ + Math.sin(a) * 1.4, .7 + r(q) * 1.5, Math.cos(a) * (22 + r(q) * 12), .6 + r(q) * 2,
                    Math.sin(a) * (22 + r(q) * 12), SH + r(q) * .08, 1.4 + r(q) * 1.6, r(q), 1.8, 0});
        }
        for (int i = 0; i < 150; i++) {
            double a = -Math.PI / 2 + (r(q) - .5) * 2.4, raio = 14 + r(q) * 60;
            po.add(new double[] {PX + Math.cos(a) * raio, g + r(q) * 16, PZ + Math.sin(a) * raio, 3 + r(q) * 6, Math.cos(a) * (8 + r(q) * 16), 1 + r(q) * 9,
                    Math.sin(a) * (8 + r(q) * 16), SH + .1 + raio / 110 + r(q) * .4, 2.4 + r(q) * 3, r(q), 1, 0});
        }
        for (int i = 0; i < 34; i++) {
            double k = .845 + .155 * (i / 34.), x = mx(FX, JX, k), z = mx(FZ, JZ, k);
            po.add(new double[] {x, chao(x, z) + .15, z, .4 + r(q) * .6, 1 + r(q) * 2.4, .5 + r(q) * 1.1, .6 + r(q) * 2, SH + 1.15 + i / 34. * .7, .8 + r(q) * .8, r(q), 1.7, 0});
        }
        return po;
    }

    // ---------------------------------------------------------------- drawing

    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (quebrou || !aqui() || fase() == Incursao.Fase.NADA && !st.torre()) {
            return;
        }
        boolean corpos = event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES, efeitos = event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL;
        if (!corpos && !efeitos) {
            return;
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double t = tempo(partial);
        Vec3 cam = event.getCamera().getPosition();
        Matrix4fStack mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        try {
            if (corpos) {
                solidos(t, cam, partial);
            } else {
                efeitos(t, cam, partial);
            }
        } catch (RuntimeException e) {
            quebrou = true;
            BattlegroundsMod.LOGGER.error("Drawing the incursion in Namek failed; it stops drawing", e);
        } finally {
            RenderSystem.restoreProjectionMatrix();
            mv.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(515);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            VertexBuffer.unbind();
        }
    }

    private static Matrix4f em(double x, double y, double z, Vec3 cam) {
        return new Matrix4f().translation((float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z));
    }

    private static void solidos(double t, Vec3 cam, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (fase() == Incursao.Fase.NADA) {
            return;
        }
        monta(mc.level, t);
        if (fase() != Incursao.Fase.CENA) {
            return;
        }
        bonecos(mc.level);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        desenha(bFreeza, freeza(t), cam, partial, buffers);
        desenha(bPain, pain(t), cam, partial, buffers);
        // everyone of the group; the one watching always in front
        UUID eu = mc.player.getUUID();
        int i = 1;
        for (UUID id : st.gente()) {
            Player p = mc.level.getPlayerByUUID(id);
            if (p != null && !p.isInvisible()) {
                desenha(p, jogador(t, id.equals(eu) || !st.gente().contains(eu) && i == 1 ? 0 : i++), cam, partial, buffers);
            }
        }
        buffers.endBatch();
        double w = t - SH;
        // the ship in pieces
        if (w > .05 && w < 5) {
            for (Pedaco p : NAVE) {
                double k = Math.max(0, w - .12 - p.at), y = p.malha.cy + p.vy * k - 8 * k * k, a = Math.min(k, 3.4);
                if (k < 4.2) {
                    p.malha.desenha(em(p.malha.cx + p.vx * k, Math.max(y, k > 1 ? Y + 12 : -999), p.malha.cz + p.vz * k, cam)
                            .rotateXYZ((float) (p.wx * a), (float) (p.wy * a), (float) (p.wz * a)));
                }
            }
        }
        // the tower that comes loose and sticks in Namek
        double q = cl((t - TO + 1.5) / 1.5), f = q * q;
        if (torre != null && q > 0 && t < TO + 1.2) {
            BlockPos b = Torre.base();
            torre.desenha(em(mx(FUX - 6, b.getX(), f), mx(FUY + 40, b.getY(), f), mx(FUZ - 6, b.getZ(), f), cam)
                    .rotateXYZ((float) mx(Math.PI + .3, 0, f), (float) mx(.5, 0, f), (float) mx(.2, 0, f)));
        }
        esferas(t, cam);
    }

    private static final double[][] ESF = {{2, -.75, .25}, {4, .05, .75}, {6, .15, -.15}, {1, -.5, -.65}, {3, .7, -.75}, {7, .95, .15}, {5, .1, -1.1}};
    private static final double BX = -78.6, BZ = -5.4;
    private static double[][] fila;

    private static void esferas(double t, Vec3 cam) {
        ShaderInstance sh = FxShaders.dball;
        if (sh == null) {
            return;
        }
        if (fila == null) {
            double[][] l = new double[7][];
            for (int i = 0; i < 7; i++) {
                double x = ESF[i][1] + BX, z = ESF[i][2] + BZ;
                l[i] = new double[] {ESF[i][0], x, chao(x, z) + .33, z};
            }
            java.util.Arrays.sort(l, java.util.Comparator.comparingDouble(m -> Math.atan2(m[3] - PZ, m[1] - PX)));
            fila = l;
        }
        double er = lento((t - CARA - .3) / 3);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        sh.safeGetUniform("Pulse").set((float) (er * (.3 + .2 * Math.sin(t * 5))));
        sh.safeGetUniform("Stone").set(0f);
        RenderSystem.setShader(() -> sh);
        Minecraft mc = Minecraft.getInstance();
        mc.gameRenderer.lightTexture().turnOnLightLayer();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
        for (int i = 0; i < 7; i++) {
            double[] m = fila[i];
            double dx = m[1] - PX, dz = m[3] - PZ, a0 = Math.atan2(dz, dx), r0 = Math.hypot(dx, dz), af = .38 - Math.PI + (i - 3) * 2 * Math.PI / 7 + .24 * (t - 21.7);
            double a = a0 + (af - a0) * er, raio = mx(r0, 2.05, er);
            double x = PX + Math.cos(a) * raio, y = mx(m[2], painY(t) + .95, er) + .5 * Math.sin(Math.PI * er), z = PZ + Math.sin(a) * raio;
            Matrix4f rot = new Matrix4f().rotateXYZ((float) (-.08 * (1 - er)), (float) mx(-2.2 + i * .1, Math.PI / 2 - a, er), (float) ((i - 3) * .08 * (1 - er)));
            bola(b, x - cam.x, y - cam.y, z - cam.z, .34, rot, (int) m[0]);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        mc.gameRenderer.lightTexture().turnOffLightLayer();
    }

    private static void bola(BufferBuilder b, double x, double y, double z, double raio, Matrix4f rot, int estrelas) {
        int la = 12, lo = 18;
        for (int a = 0; a < la; a++) {
            for (int c = 0; c < lo; c++) {
                for (int[] k : new int[][] {{a, c}, {a + 1, c}, {a + 1, c + 1}, {a, c + 1}}) {
                    double th = Math.PI * k[0] / la, ph = 2 * Math.PI * k[1] / lo;
                    float nx = (float) (Math.sin(th) * Math.sin(ph)), ny = (float) Math.cos(th), nz = (float) (Math.sin(th) * Math.cos(ph));
                    Vector3f n = rot.transformDirection(new Vector3f(nx, ny, nz));
                    b.addVertex((float) (x + n.x * raio), (float) (y + n.y * raio), (float) (z + n.z * raio)).setColor((nx + 1) * .5f, (ny + 1) * .5f, (nz + 1) * .5f, estrelas / 7f)
                            .setUv(0, 0).setUv1(0, 0).setUv2(240, 240).setNormal(n.x, n.y, n.z);
                }
            }
        }
    }

    private static final double[] RAIOS = {RA + .02, 12.2, 15.7, 15.95, 18.2, 31.6, 31.8, 34};

    private static void efeitos(double t, Vec3 cam, float partial) {
        if (FxShaders.nkCeu == null || FxShaders.nkBloco == null || FxShaders.nkPo == null) {
            return;
        }
        boolean cena = fase() == Incursao.Fase.CENA;
        double ab = aberto(t, partial), tem = escuro(t, partial), w = t - SH, raio = 0;
        if (cena) {
            for (double q : RAIOS) {
                raio = Math.max(raio, t > q ? Math.exp(-(t - q) * 9) : 0);
            }
        } else if (fase() == Incursao.Fase.SEGURA) {
            double q = naFase(partial) % 11.3;
            raio = Math.max(Math.exp(-q * 9), q > .22 ? .7 * Math.exp(-(q - .22) * 9) : 0);
        }
        if (tem > .001) {
            tinge(mx(1, .70, tem) + raio * .25, mx(1, .74, tem) + raio * .27, mx(1, .86, tem) + raio * .3);
        }
        if (fase() != Incursao.Fase.NADA && (tem > .001 || cena && t > RA + .3)) {
            double corre = cena ? .62 * su((t - RA - .35) / .9) + .38 * ab : fase() == Incursao.Fase.SEGURA || fase() == Incursao.Fase.TRAI ? Math.max(ab, ab > 0 ? .25 : 0) : 0;
            ceu(cam, t, ab, corre, raio, tem * .82, su((t - 12.4) / 1.8));
        }
        float luz = (float) (1 - .62 * tem);
        float[] amb = {(float) (mx(.56, .44, tem) + raio * .2), (float) (mx(.60, .50, tem) + raio * .22), (float) (mx(.58, .62, tem) + raio * .28)};
        if (vila != null && ab > .004) {
            double vk = cena ? lento((t - RA - 1.5) / 6.2) : 1;
            blocos(vila, em(FUX, FUY + 26 + 100 * (1 - vk), FUZ, cam), cam, ab, luz, amb);
        }
        if (cena) {
            double b = t - RA;
            if (capsula != null && t > CEU && t < RA) {
                Vec3 p = passa(t);
                blocos(capsula, em(p.x, p.y, p.z, cam).rotateXYZ((float) (t * 3), (float) (t * 2), 0), cam, -1, luz, amb);
                Vec3 d = v(AL[0] - DE0[0], AL[1] - DE0[1], AL[2] - DE0[2]).normalize();
                double fo = su((t - CEU) / .2);
                brilho(p, 4.4, cam, 1.0 * fo, .50 * fo, .16 * fo, 1.6);
                cauda(p, d, 30, 2.6, cam, fo);
            }
            if (b > 0 && b < .35) {
                double k = 1.2 * (1 - b / .35);
                brilho(passa(RA), 5 + 12 * eo(b / .3, 2), cam, k, .75 * k, .55 * k, .9);
            }
            if (b > 0 && b < 3.4) {
                destrocos(cam, b, luz, amb);
            }
            if (w > 0 && w < 4.4) {
                entulho(cam, w, luz, amb);
            }
            if (w > 0 && w < 1.2) {
                double k = 1.5 * (1 - w / 1.2);
                onda(v(PX, chao(PX, PZ) + 1.2, PZ), .5 + 62 * eo(w / 1.1, 2), cam, k);
            }
            poeira(cam, t, b > 0 && b < 2 ? 1.4 * Math.exp(-b * 4) : w > 0 ? 1.6 * Math.exp(-w * 3) : 0);
        }
        double ck = cena ? su((t - 11.2) / .4) : fase() == Incursao.Fase.SEGURA ? 1 : fase() == Incursao.Fase.TRAI ? 1 - su((naFase(partial) - 4.2) / 1.2) : 0;
        if (ck > 0) {
            chuva(cam, cena ? t : t % 600, ck, FUX, FUZ, 66, FUY, Y + 44, 2600, cena ? FUY - (t - 11.2) * 48 : -999);
        } else if (st.torre()) {
            double tt = (Minecraft.getInstance().level.getGameTime() % 12000 + partial) / 20;
            BlockPos b = Torre.base();
            if (cam.distanceToSqr(Vec3.atCenterOf(b)) < 140 * 140) {
                chuva(cam, tt, 1, b.getX() + 4, b.getZ() + 3, 11, b.getY() + 64, b.getY() - 2, 260, -999);
            }
        }
    }

    // Multiplies the whole picture (the light of the storm), before anything of ours is drawn over it.
    private static void tinge(double r, double g, double b) {
        Matrix4fStack mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.identity();
        RenderSystem.applyModelViewMatrix();
        Matrix4f proj = new Matrix4f(RenderSystem.getProjectionMatrix());
        RenderSystem.setProjectionMatrix(new Matrix4f(), VertexSorting.ORTHOGRAPHIC_Z);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ZERO);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int[] c : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) {
            buf.addVertex(c[0], c[1], 0).setColor((float) Math.min(1, r), (float) Math.min(1, g), (float) Math.min(1, b), 1f);
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
        RenderSystem.setProjectionMatrix(proj, VertexSorting.DISTANCE_TO_ORIGIN);
        mv.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.enableDepthTest();
    }

    private static void ceu(Vec3 cam, double t, double k, double k2, double raio, double escuro, double luz) {
        ShaderInstance sh = FxShaders.nkCeu;
        sh.safeGetUniform("uCam").set((float) cam.x, (float) cam.y, (float) cam.z);
        sh.safeGetUniform("uA").set((float) FUX, (float) FUY, (float) FUZ);
        sh.safeGetUniform("uB").set((float) raio, (float) escuro, (float) luz);
        sh.safeGetUniform("uK").set((float) k);
        sh.safeGetUniform("uK2").set((float) k2);
        sh.safeGetUniform("uT").set((float) (t % 4000));
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShader(() -> sh);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        float r = 100;
        for (int[][] f : CUBO) {
            for (int[] c : f) {
                b.addVertex(c[0] * r, c[1] * r, c[2] * r);
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    private static ShaderInstance pinta(Vec3 cam, double corte, float luz, float[] amb) {
        ShaderInstance sh = FxShaders.nkBloco;
        sh.safeGetUniform("uCam").set((float) cam.x, (float) cam.y, (float) cam.z);
        sh.safeGetUniform("uPA").set((float) FUX, (float) FUY, (float) FUZ);
        sh.safeGetUniform("uPK").set((float) corte);
        sh.safeGetUniform("uLuz").set(.9f * luz, .95f * luz, .85f * luz);
        sh.safeGetUniform("uAmb").set(amb[0], amb[1], amb[2]);
        sh.safeGetUniform("uFog").set(.27f, .36f, .40f);
        sh.safeGetUniform("uFogK").set(.0022f);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        return sh;
    }

    private static void blocos(VertexBuffer vb, Matrix4f m, Vec3 cam, double corte, float luz, float[] amb) {
        ShaderInstance sh = pinta(cam, corte, luz, amb);
        sh.safeGetUniform("ModelMat").set(m);
        vb.bind();
        vb.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), sh);
        VertexBuffer.unbind();
    }

    // One loose tumbling cube.
    private static void cubo(BufferBuilder b, double x, double y, double z, double s, double giro, float[] c) {
        Matrix4f m = new Matrix4f().rotateXYZ((float) giro, (float) (giro * .7), 0);
        for (int f = 0; f < 6; f++) {
            Vector3f n = m.transformDirection(new Vector3f(NORMAL[f][0], NORMAL[f][1], NORMAL[f][2]));
            for (int i = 0; i < 4; i++) {
                Vector3f p = m.transformPosition(new Vector3f(CUBO[f][i][0], CUBO[f][i][1], CUBO[f][i][2]).mul((float) s / 2));
                b.addVertex((float) x + p.x, (float) y + p.y, (float) z + p.z).setUv(i == 1 || i == 2 ? .99f : 0, i > 1 ? .99f : 0).setColor(c[0], c[1], c[2], .5f).setNormal(n.x, n.y, n.z);
            }
        }
    }

    private static final float[][] CASCO = {{.40f, .42f, .5f}, {.9f, .9f, .93f}, {.9f, .9f, .93f}, {.9f, .9f, .93f}};
    private static final float[][] CHAO = {{.27f, .56f, .62f}, {.62f, .55f, .50f}, {.56f, .46f, .44f}, {.62f, .55f, .50f}};

    private static void solta(BufferBuilder b, ShaderInstance sh) {
        MeshData mesh = b.build();
        if (mesh != null) {
            sh.safeGetUniform("ModelMat").set(new Matrix4f());
            RenderSystem.setShader(() -> sh);
            BufferUploader.drawWithShader(mesh);
        }
    }

    private static void destrocos(Vec3 cam, double b, float luz, float[] amb) {
        ShaderInstance sh = pinta(cam, -1, luz, amb);
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        Random q = new Random(7);
        Vec3 p = passa(RA);
        for (int i = 0; i < 90; i++) {
            double vx = (r(q) - .5) * 44, vy = (r(q) - .3) * 34, vz = (r(q) - .5) * 44, s = .4 + r(q) * 1.7, g = (r(q) - .5) * 12;
            cubo(buf, p.x + vx * b - cam.x, p.y + vy * b - 9 * b * b - cam.y, p.z + vz * b - cam.z, s, g * b, CASCO[i % 4]);
        }
        solta(buf, sh);
    }

    private static void entulho(Vec3 cam, double w, float luz, float[] amb) {
        ShaderInstance sh = pinta(cam, -1, luz, amb);
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        Random q = new Random(8);
        double g = chao(PX, PZ);
        for (int i = 0; i < 300; i++) {
            double a = r(q) * 6.28, raio = 2 + Math.sqrt(r(q)) * 9, k = 9 + r(q) * 20, vy = 5 + r(q) * 12, s = .18 + Math.pow(r(q), 2) * .6, gi = (r(q) - .5) * 14;
            double y0 = g - .3, yy = y0 + vy * w - 11 * w * w, cai = (vy + Math.sqrt(vy * vy + .01)) / 22, tq = yy < g + s * .4 && w > .1 ? Math.min(w, cai) : w;
            double x = PX + Math.cos(a) * (raio + k * tq), z = PZ + Math.sin(a) * (raio + k * tq), piso = chao(x, z), sz = s * (1 - su((w - 1.8 - i % 9 * .07) / .5));
            if (sz > .01) {
                cubo(buf, x - cam.x, Math.max(piso + s * .4, yy) - cam.y, z - cam.z, sz, gi * tq, CHAO[i % 4]);
            }
        }
        solta(buf, sh);
    }

    private static void soma() {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
    }

    // A ball of light, bright in the middle and gone at the edge.
    private static void brilho(Vec3 p, double raio, Vec3 cam, double r, double g, double b, double pot) {
        esferaDeLuz(p, raio, cam, r, g, b, f -> Math.pow(f, pot));
    }

    // The Shinra's front: only its rim shows.
    private static void onda(Vec3 p, double raio, Vec3 cam, double k) {
        esferaDeLuz(p, raio, cam, .92 * k, .94 * k, k, f -> Math.pow(1 - f, 3.5));
    }

    private static void esferaDeLuz(Vec3 p, double raio, Vec3 cam, double r, double g, double b, java.util.function.DoubleUnaryOperator forma) {
        soma();
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int la = 24, lo = 36;
        for (int a = 0; a < la; a++) {
            for (int c = 0; c < lo; c++) {
                for (int[] k : new int[][] {{a, c}, {a + 1, c}, {a + 1, c + 1}, {a, c + 1}}) {
                    double th = Math.PI * k[0] / la, ph = 2 * Math.PI * k[1] / lo;
                    Vec3 n = v(Math.sin(th) * Math.sin(ph), Math.cos(th), Math.sin(th) * Math.cos(ph)), q = p.add(n.scale(raio)).subtract(cam);
                    double f = forma.applyAsDouble(cl(Math.abs(n.dot(q.normalize()))));
                    buf.addVertex((float) q.x, (float) q.y, (float) q.z).setColor((float) cl(r * f), (float) cl(g * f), (float) cl(b * f), 1f);
                }
            }
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
    }

    // The burning tail of the capsule: a cone of light.
    private static void cauda(Vec3 p, Vec3 d, double longe, double raio, Vec3 cam, double k) {
        soma();
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Vec3 a = d.cross(v(0, 1, 0)).normalize(), b = d.cross(a);
        int n = 14, m = 20;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                for (int[] c : new int[][] {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}}) {
                    double u = c[0] / (double) n, ph = 2 * Math.PI * c[1] / m;
                    Vec3 no = a.scale(Math.cos(ph)).add(b.scale(Math.sin(ph))), q = p.add(d.scale(1.2 - longe * u)).add(no.scale(raio * (1 - .75 * u))).subtract(cam), vi = q.normalize();
                    vi = vi.subtract(d.scale(vi.dot(d))).normalize();
                    double f = Math.pow(cl(Math.abs(no.dot(vi))), 1.6) * Math.pow(1 - u, 1.4) * k;
                    buf.addVertex((float) q.x, (float) q.y, (float) q.z).setColor((float) cl(f), (float) cl(.5 * f), (float) cl(.14 * f), 1f);
                }
            }
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
    }

    private static void poeira(Vec3 cam, double t, double luz) {
        List<double[]> vivas = new ArrayList<>();
        for (double[] p : po()) {
            double q = t - p[7];
            if (q >= 0 && q <= p[8]) {
                double e = (1 - Math.exp(-q * p[10])) / p[10];
                Vec3 c = v(p[0] + p[4] * e, p[1] + p[5] * e + q * .35, p[2] + p[6] * e).subtract(cam);
                double u = q / p[8];
                vivas.add(new double[] {c.lengthSqr(), c.x, c.y, c.z, p[3] * (.35 + .65 * Math.sqrt(cl(u * 1.6)) + .35 * u), u, p[9], p[11]});
            }
        }
        if (vivas.isEmpty()) {
            return;
        }
        Collections.sort(vivas, (a, b) -> Double.compare(b[0], a[0]));
        ShaderInstance sh = FxShaders.nkPo;
        sh.safeGetUniform("uEsc").set(.40f, .39f, .42f);
        sh.safeGetUniform("uCla").set(.76f, .75f, .75f);
        sh.safeGetUniform("uLuz").set((float) luz, (float) (luz * .85), (float) (luz * .8));
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShader(() -> sh);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        for (double[] p : vivas) {
            double raio = p[4], dist = Math.sqrt(p[0]), perto = su((dist - raio * .25) / (raio * .85));
            if (perto <= 0) {
                continue;
            }
            Vec3 f = v(-p[1], -p[2], -p[3]).normalize(), x = v(0, 1, 0).cross(f).normalize(), y = f.cross(x);
            // a little towards the eye, so the ground does not cut it in a straight line
            double pra = Math.min(raio * .6, dist * .4);
            for (int[] c : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) {
                Vec3 q = v(p[1], p[2], p[3]).add(f.scale(pra)).add(x.scale(c[0] * raio)).add(y.scale(c[1] * raio));
                b.addVertex((float) q.x, (float) q.y, (float) q.z).setUv(c[0], c[1]).setColor((float) p[5], (float) p[6], (float) (p[7] / 2), 1f).setNormal((float) perto, 0, 0);
            }
        }
        MeshData mesh = b.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
    }

    // Thin streaks that belong to the world: only under the hole, never on the screen.
    private static void chuva(Vec3 cam, double t, double k, double cx, double cz, double raio, double alto, double baixo, int n, double frente) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Random q = new Random(5);
        float e = .035f, h = 1.6f, op = (float) (.42 * k);
        for (int i = 0; i < n; i++) {
            double a = r(q) * 6.2832, raioI = raio * Math.sqrt(r(q)), x = cx + Math.cos(a) * raioI, z = cz + Math.sin(a) * raioI, y0 = r(q) * 130, vel = 48 + r(q) * 14;
            double y = alto - (y0 + t * vel) % (alto - baixo), dx = x - cam.x, dz = z - cam.z;
            if (y < frente || dx * dx + dz * dz < (raio > 20 ? 100 : 4)) {
                continue;
            }
            float fx = (float) dx, fy = (float) (y - cam.y), fz = (float) dz;
            float[][] c = {{-e, 0}, {e, 0}, {0, -e}, {0, e}};
            for (int j = 0; j < 4; j += 2) {
                b.addVertex(fx + c[j][0], fy - h, fz + c[j][1]).setColor(.66f, .75f, .82f, op);
                b.addVertex(fx + c[j + 1][0], fy - h, fz + c[j + 1][1]).setColor(.66f, .75f, .82f, op);
                b.addVertex(fx + c[j + 1][0], fy + h, fz + c[j + 1][1]).setColor(.66f, .75f, .82f, op * .3f);
                b.addVertex(fx + c[j][0], fy + h, fz + c[j][1]).setColor(.66f, .75f, .82f, op * .3f);
            }
        }
        MeshData mesh = b.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
    }

    // ---------------------------------------------------------------- the screen: bars, flash and lines

    private static final double[][] FALAS = {{.8, 3.8}, {4.6, 6.4}, {19.5, 22.4}, {28.3, 30.8}, {32.0, 35.4}};

    public static void renderGui(GuiGraphics g, DeltaTracker delta) {
        if (!cutscene()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        double t = tempo(delta.getGameTimeDeltaPartialTick(false));
        int w = g.guiWidth(), h = g.guiHeight(), barra = Math.round(h * .095f);
        double u = t - SH, b = t - RA, branco = u > 0 ? .7 * Math.exp(-u * 9) : b > 0 ? .75 * Math.exp(-b * 9) : 0, preto = Math.max(1 - su(t / .8), su((t - FIM + .6) / .6));
        if (branco > .01) {
            g.fill(0, 0, w, h, (int) (branco * 255) << 24 | 0xF5F2FF);
        }
        if (preto > .01) {
            g.fill(0, 0, w, h, (int) (preto * 255) << 24);
        }
        g.fill(0, 0, w, barra, 0xFF000000);
        g.fill(0, h - barra, w, h, 0xFF000000);
        for (int i = 0; i < FALAS.length; i++) {
            if (t < FALAS[i][0] || t >= FALAS[i][1]) {
                continue;
            }
            double k = Math.min(cl((t - FALAS[i][0]) / .2), cl((FALAS[i][1] - t) / .25));
            int a = Math.max(8, (int) (k * 255));
            Component texto = Component.translatable("incursao.soulsbattlegrounds.fala" + (i + 1));
            boolean titulo = i == FALAS.length - 1;
            float s = titulo ? 2f : 1.5f;
            var linhas = mc.font.split(texto, (int) (w * .8 / s));
            g.pose().pushPose();
            g.pose().translate(w / 2f, h - barra - 12 - linhas.size() * 11 * s, 0);
            g.pose().scale(s, s, 1);
            int y = 0;
            for (var l : linhas) {
                int x = -mc.font.width(l) / 2;
                for (int[] o : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
                    g.drawString(mc.font, l, x + o[0], y + o[1], a << 24 | 0x0B0E14, false);
                }
                g.drawString(mc.font, l, x, y, a << 24 | (i == 2 ? 0xD9CCF5 : 0xFFFFFF), false);
                y += 11;
            }
            g.pose().popPose();
        }
        Component tecla = mc.options.keyJump.getTranslatedKeyMessage();
        Component pula = st.gente().size() > 1 ? Component.translatable("incursao.soulsbattlegrounds.pular_votos", tecla, st.votos(), st.gente().size())
                : Component.translatable("incursao.soulsbattlegrounds.pular", tecla);
        g.drawString(mc.font, pula, w - mc.font.width(pula) - 10, h - barra / 2 - 4, pediu ? 0xFF8A8F9C : 0xFFC9CEDA, false);
    }
}
