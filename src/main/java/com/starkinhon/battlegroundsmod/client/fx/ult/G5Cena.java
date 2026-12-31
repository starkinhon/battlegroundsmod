// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.joml.Matrix4f;
import org.joml.Quaterniond;
import org.joml.Quaternionf;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.FxShaders;
import com.starkinhon.battlegroundsmod.client.fx.OpmFx;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// Gear 5's own moves in the world (Stark 2026-12-29, forja/luffy-g5-kit): each one is a G5Golpe. Here: who has one going on,
// their body and the target's in the game's own renderer, the pieces drawn over the finished world, and the camera.
public final class G5Cena {
    private static final ResourceLocation JOY_BOY = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/joy_boy.png");
    private static final int MAX = 10;
    private static final List<G5Golpe> CENAS = new ArrayList<>();
    static float parcial;
    private static double feito = -1;

    private G5Cena() {
    }

    // Can the pieces be drawn? On a card that refuses a shader the scene still runs without them: his poses, his flight, the
    // camera, and everybody's own arms and bodies in sight.
    public static boolean on() {
        return UltGl.ok();
    }

    public static boolean active() {
        return !CENAS.isEmpty();
    }

    public static void clear() {
        CENAS.forEach(g -> g.P.livra());
        CENAS.clear();
        EMPURRADOS.clear();
    }

    static boolean vive(G5Golpe g) {
        return CENAS.contains(g);
    }

    // The move going on in this one's body, or null.
    static G5Golpe de(int id) {
        for (int i = CENAS.size() - 1; i >= 0; i--) {
            G5Golpe g = CENAS.get(i);
            if (g.dono == id && peso(g) > 0) {
                return g;
            }
        }
        return null;
    }

    public static boolean usa(int id) {
        return !CENAS.isEmpty() && de(id) != null;
    }

    // His haki shows while he is in the middle of a move (deflating is not one).
    public static boolean golpeando(int id) {
        G5Golpe g = CENAS.isEmpty() ? null : de(id);
        return g != null && g.ativo() && g.haki();
    }

    // Only his shadow shows now (the Giant inside the storm).
    public static boolean escuro(int id) {
        G5Golpe g = CENAS.isEmpty() ? null : de(id);
        return g != null && g.sombra && g.corta < 0;
    }

    // Is this one the player, looking through his own eyes?
    static boolean nosOlhos(int id) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.player.getId() == id && mc.options.getCameraType().isFirstPerson();
    }

    // How big he is drawn.
    public static float tamanho(LivingEntity e) {
        G5Golpe g = CENAS.isEmpty() ? null : de(e.getId());
        return g == null ? e.getScale() : Mth.lerp(peso(g), e.getScale(), (float) g.luffy.scale.y);
    }

    // Somebody a Gear 5 move is after right now.
    public static boolean alvo(int id) {
        for (G5Golpe g : CENAS) {
            if (g.persegue(id) && g.corta < 0) {
                return true;
            }
        }
        return false;
    }

    // ---------- what the server tells ----------

    public static void receive(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        double now = ScreenFx.now();
        if (kind == SubNet.LUFFY_G5_VAI) {
            for (G5Golpe g : CENAS) {
                if (g.dono == id && g.saiu < 0) {
                    g.saiu = g.t;
                }
            }
            G5Golpe g = switch ((int) a) {
                case LuffyG5.Z -> new G5Pistol(id, (int) b, pos, dir, now);
                case LuffyG5.X -> new G5Kraken(id, (int) b, pos, dir, now);
                case LuffyG5.C -> new G5Cymbal(id, (int) b, pos, dir, now);
                case LuffyG5.SZ -> new G5Rocket(id, (int) b, pos, dir, c, now);
                case LuffyG5.SX -> new G5Star(id, (int) b, pos, dir, c, now);
                case LuffyG5.SC -> new G5Okaeshi(id, (int) b, pos, dir, now);
                case LuffyG5.GB -> new G5Gigante(id, (int) b, pos, dir, c, now);
                case LuffyG5.GFIM -> new G5Murcha(id, pos, dir, c, now);
                case LuffyG5.GZ -> new G5Freedom(id, (int) b, pos, dir, now);
                case LuffyG5.GC -> new G5Nawatobi(id, (int) b, pos, dir, c, now);
                case LuffyG5.GV -> new G5Rifle(id, (int) b, pos, dir, now);
                case LuffyG5.GSV -> new G5Bajrang(id, (int) b, pos, dir, c, now);
                case LuffyG5.GLUA -> new G5Lua(id, (int) b, pos, dir, now);
                default -> null;
            };
            if (g != null) {
                CENAS.add(g);
                if (g instanceof G5Ceu ceu) {
                    UltCena.gigante(ceu);
                }
                if (CENAS.size() > MAX) {
                    CENAS.remove(0).P.livra();
                }
            }
            return;
        }
        for (int i = CENAS.size() - 1; i >= 0; i--) {
            G5Golpe g = CENAS.get(i);
            if (g.dono != id || g.corta >= 0) {
                continue;
            }
            switch (kind) {
                case SubNet.LUFFY_G5_RASTRO -> g.rastro((int) a, g.dentro(pos), g.vira(dir));
                case SubNet.LUFFY_G5_MARCA -> g.marca((int) a, b, g.em(c), g.dentro(pos), g.vira(dir));
                default -> g.corta = g.ini + (now - g.nasc) / 20;
            }
            return;
        }
    }

    // His skin, for the rubber. (Customizable Player Models: the Joy Boy's, as in LuffyFx.)
    static G5Pecas.Pele pele(int id) {
        if (G5Golpe.entidade(id) instanceof AbstractClientPlayer p && com.starkinhon.battlegroundsmod.client.compat.CpmCompat.skin(p) == null) {
            return new G5Pecas.Pele(p.getSkin().texture(), p.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM);
        }
        return new G5Pecas.Pele(JOY_BOY, true);
    }

    // The skin of who is made into rubber by him, or null when theirs can't be stretched (its body is another shape).
    static G5Pecas.Pele peleDe(Entity e) {
        if (e instanceof AbstractClientPlayer) {
            return pele(e.getId());
        }
        if (e instanceof LivingEntity l && Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e) instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?> r
                && (r.getModel() instanceof PlayerModel<?> || r.getModel() instanceof net.minecraft.client.model.AbstractZombieModel<?>)) {
            return new G5Pecas.Pele(textura(r, l), false);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T extends LivingEntity> net.minecraft.resources.ResourceLocation textura(net.minecraft.client.renderer.entity.LivingEntityRenderer<T, ?> r, LivingEntity e) {
        return r.getTextureLocation((T) e);
    }

    static void treme(Vec3 p, double forca) {
        OpmFx.treme(p, forca);
    }

    // ---------- once a frame ----------

    // Whoever needs it first: the first body drawn or the pieces.
    static void atualiza(float partial) {
        double now = ScreenFx.now() + partial;
        if (now == feito) {
            return;
        }
        feito = now;
        parcial = partial;
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        CENAS.removeIf(g -> {
            double t = g.ini + (now - g.nasc) / 20;
            boolean fim = t > g.fim() || t < g.ini - 1 || g.corta >= 0 && t > g.corta + .5;
            if (fim) {
                g.P.livra();
            }
            return fim;
        });
        for (G5Golpe g : CENAS) {
            g.antes = g.t;
            g.t = g.ini + (now - g.nasc) / 20;
            g.pintado = 0;
            g.P.mundoFeito = false;
            g.sumido = g.deitado = g.sombra = false;
            if (g.corta < 0) {
                g.arruma(g.t);
            }
            g.P.cam.copy(g.dentro(camera.getPosition()));
            Quaternionf q = camera.rotation();
            g.P.camQ.rotationY(-g.yaw).mul(new Quaterniond(q.x, q.y, q.z, q.w));
            g.inimQuanto = 0;
            g.luffy.scale.set(1, 1, 1);
            g.inim.scale.set(1, 1, 1);
            for (G5Boneco.Parte p : new G5Boneco.Parte[] {g.luffy.armR, g.luffy.armL, g.luffy.legR, g.luffy.legL, g.inim.armR, g.inim.armL, g.inim.legR, g.inim.legL}) {
                p.visible = true;
            }
            g.P.apaga();
            if (g.corta >= 0) {
                continue;
            }
            try {
                g.quadro(g.t);
            } catch (RuntimeException e) {
                BattlegroundsMod.LOGGER.error("A Gear 5 move failed", e);
                g.corta = g.t - 1;
            }
            Entity e = G5Golpe.entidade(g.dono);
            if (g.saiu < 0 && e != null && g.t > g.livre() + .1 && g.dentro(e.getPosition(partial)).dist(g.luffy.pos) > .3) {
                g.saiu = g.t;
            }
        }
    }

    // How much of him is the puppet: comes in and goes out in a moment.
    private static float peso(G5Golpe g) {
        double t = g.t, w = Mth.clamp((t - g.ini) / .06 + .2, 0, 1);
        if (g.saiu >= 0) {
            w = Math.min(w, 1 - (t - g.saiu) / .22);
        }
        if (g.corta >= 0) {
            w = Math.min(w, 1 - (t - g.corta) / .1);
        }
        return (float) Math.max(0, Math.min(w, (g.fim() - t) / .15));
    }

    // ---------- the bodies ----------

    private static final Set<Integer> EMPURRADOS = new HashSet<>();
    private static final Map<ModelPart, Boolean> ESCONDIDOS = new IdentityHashMap<>();

    private static boolean escuro;

    // Its body has the shape of the puppet.
    static boolean gente(Entity e) {
        return e instanceof LivingEntity && Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e) instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?> r
                && r.getModel() instanceof HumanoidModel<?>;
    }

    private static boolean menu() {
        return RenderSystem.getVertexSorting() == VertexSorting.ORTHOGRAPHIC_Z;
    }

    // the move that has this one as its target
    private static G5Golpe leva(int id) {
        for (int i = CENAS.size() - 1; i >= 0; i--) {
            G5Golpe g = CENAS.get(i);
            if (g.corta < 0 && g.quanto(id) > 0) {
                return g;
            }
        }
        return null;
    }

    // Whoever the scene hides, before any listener has pushed the pose: a render cancelled after that never gets its Post,
    // so nobody would pop it back.
    public static void some(RenderLivingEvent.Pre<?, ?> event) {
        if (CENAS.isEmpty() || menu() || !on()) {
            return;
        }
        atualiza(event.getPartialTick());
        int id = event.getEntity().getId();
        G5Golpe g = de(id), h = g == null ? leva(id) : null;
        if (g != null && g.sumido && g.corta < 0 || h != null && h.quanto(id) == G5Golpe.SUMIU) {
            event.setCanceled(true);
        }
    }

    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        if (CENAS.isEmpty() || event.isCanceled() || menu()) {
            return;
        }
        atualiza(event.getPartialTick());
        LivingEntity e = event.getEntity();
        G5Golpe g = de(e.getId()), h = g == null ? leva(e.getId()) : null;
        if (g == null && h == null) {
            return;
        }
        boolean gente = event.getRenderer().getModel() instanceof PlayerModel<?>;
        if (g != null && !gente) {
            return;
        }
        float w = g != null ? peso(g) : 1;
        G5Boneco b = g != null ? g.luffy : h.corpo(e.getId());
        G5Golpe c = g != null ? g : h;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        EMPURRADOS.add(e.getId());
        float cor = h != null ? h.queimado(e.getId()) : 1;
        if (cor < 1 && event.getMultiBufferSource() instanceof MultiBufferSource.BufferSource buffer) {
            // the whole body in another colour: on its own, between two flushes
            buffer.endBatch();
            RenderSystem.setShaderColor(cor, cor, cor, 1);
            escuro = true;
        }
        float corpo = Mth.rotLerp(event.getPartialTick(), e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD;
        Vec3 aqui = e.getPosition(event.getPartialTick()), la = c.fora(b.pos);
        if (g != null && e.isCrouching()) {
            // the game lowers who is crouching; the puppet is not
            pose.translate(0, .125 * w * e.getScale(), 0);
        }
        pose.translate((la.x - aqui.x) * w, (la.y - aqui.y) * w, (la.z - aqui.z) * w);
        float l = (float) (1 + (b.scale.x - 1) * w), a = (float) (1 + (b.scale.y - 1) * w), f = (float) (1 + (b.scale.z - 1) * w);
        if (g != null) {
            // the puppet says how big he is; the game multiplies by his own size after this
            float tem = e.getScale();
            l = Mth.lerp(w, tem, (float) b.scale.x) / tem;
            a = Mth.lerp(w, tem, (float) b.scale.y) / tem;
            f = Mth.lerp(w, tem, (float) b.scale.z) / tem;
        }
        if (h != null && h.quanto(e.getId()) == 1) {
            // the game's own body, only squashed
            pose.scale(l, a, f);
            return;
        }
        if (h != null && !gente && h.deitado) {
            // a beast can't be laid down: it is flat where it stands
            pose.scale(l, f, l);
            return;
        }
        Quaterniond q = new Quaterniond().rotateY(c.yaw).mul(b.q);
        if (h != null && !gente) {
            // a beast has no pose of ours: it leans as a whole
            q.mul(b.body.q);
        }
        Quaterniond de = new Quaterniond().rotateY(-corpo);
        de.slerp(q, w);
        double meio = h != null && !gente && !(h instanceof G5Ceu) ? e.getBbHeight() * .5 : 0;
        pose.translate(0, meio, 0);
        pose.mulPose(new Quaternionf((float) de.x, (float) de.y, (float) de.z, (float) de.w));
        pose.scale(l, a, f);
        pose.translate(0, -meio, 0);
        pose.mulPose(Axis.YP.rotation(corpo));
        if (event.getRenderer().getModel() instanceof PlayerModel<?> m) {
            esconde(b.armR, m.rightArm, m.rightSleeve);
            esconde(b.armL, m.leftArm, m.leftSleeve);
            esconde(b.legR, m.rightLeg, m.rightPants);
            esconde(b.legL, m.leftLeg, m.leftPants);
        } else if (event.getRenderer().getModel() instanceof HumanoidModel<?> m) {
            esconde(b.armR, m.rightArm);
            esconde(b.armL, m.leftArm);
            esconde(b.legR, m.rightLeg);
            esconde(b.legL, m.leftLeg);
        }
    }

    private static void esconde(G5Boneco.Parte p, ModelPart... ms) {
        if (!p.visible) {
            for (ModelPart m : ms) {
                ESCONDIDOS.putIfAbsent(m, m.visible);
                m.visible = false;
            }
        }
    }

    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        if (EMPURRADOS.remove(event.getEntity().getId())) {
            if (escuro) {
                escuro = false;
                if (event.getMultiBufferSource() instanceof MultiBufferSource.BufferSource buffer) {
                    buffer.endBatch();
                }
                RenderSystem.setShaderColor(1, 1, 1, 1);
            }
            event.getPoseStack().popPose();
            ESCONDIDOS.forEach((m, era) -> m.visible = era);
            ESCONDIDOS.clear();
        }
    }

    // SkillAnimations.apply, for the player models: the pose itself. True = it is ours.
    public static boolean posa(LivingEntity e, HumanoidModel<?> m, Runnable zera) {
        if (CENAS.isEmpty() || menu()) {
            return false;
        }
        G5Golpe g = de(e.getId());
        if (g != null) {
            float w = peso(g);
            if (w >= 1) {
                zera.run();
            }
            g.luffy.aplica(m, w);
            return true;
        }
        g = leva(e.getId());
        if (g == null || g.quanto(e.getId()) < 2) {
            return false;
        }
        zera.run();
        g.corpo(e.getId()).aplica(m, 1);
        return true;
    }

    // Is his real arm hidden, with the rubber one in its place?
    public static boolean semBraco(int id, boolean esquerdo) {
        G5Golpe g = CENAS.isEmpty() ? null : de(id);
        return g != null && on() && !(esquerdo ? g.luffy.armL : g.luffy.armR).visible;
    }

    // ---------- the pieces ----------

    // The blocks of the world the moves pull and lift, before the moon and the ults repaint it (UltCena). True = drew.
    static boolean blocosCedo(Matrix4f olho, Matrix4f lente) {
        if (CENAS.isEmpty()) {
            return false;
        }
        atualiza(UltCena.parcial());
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        boolean tem = false;
        for (G5Golpe g : CENAS) {
            if (g.corta < 0 && g.ancora.distanceToSqr(cam) < g.longe() * g.longe()) {
                tem |= g.P.mundo(comuns(g, olho, lente));
            }
        }
        return tem;
    }

    // Inside FxWorld's pass, over the finished world.
    public static void quadro(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || CENAS.isEmpty()) {
            return;
        }
        atualiza(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        if (!on() || UltCena.escondido(event.getCamera())) {
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        try {
            mc.getMainRenderTarget().bindWrite(true);
            UltGl.begin();
            for (G5Golpe g : CENAS) {
                if (g.corta < 0 && g.pintado < 2 && g.ancora.distanceToSqr(cam) < g.longe() * g.longe()) {
                    UltCena.afunda(g.dono);
                    g.P.desenha(comuns(g, event.getModelViewMatrix(), event.getProjectionMatrix()), FxShaders.flat(), g.pintado == 1 ? G5Pecas.LEVES : G5Pecas.TODAS);
                }
                // the same frame again (the game is paused): everything goes in again
                g.pintado = 0;
                g.P.mundoFeito = false;
            }
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("The Gear 5 pieces failed to draw", e);
            clear();
            UltGl.falhou();
        } finally {
            UltGl.end();
        }
    }

    private static final float[] SEM = {0, 0, 0};

    // (the game's matrices of this frame: the pass itself, or the big scene that draws the pieces inside it)
    static Vals comuns(G5Golpe g, Matrix4f olho, Matrix4f lente) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        Vals u = new Vals();
        Matrix4f vista = new Matrix4f(olho)
                .translate((float) (g.ancora.x - cam.x), (float) (g.ancora.y - cam.y), (float) (g.ancora.z - cam.z)).rotateY((float) g.yaw);
        V3 c = g.dentro(cam);
        BlockPos p = BlockPos.containing(g.ancora.add(0, 1, 0));
        float claro = Math.max(level.getBrightness(LightLayer.SKY, p) * UltCena.dia(level), level.getBrightness(LightLayer.BLOCK, p)) / 15f;
        float r = mc.options.getEffectiveRenderDistance() * 16f;
        mc.gameRenderer.lightTexture().turnOnLightLayer();
        UltGl.texture("uLuzes", RenderSystem.getShaderTexture(2));
        float[] nevoa = RenderSystem.getShaderFogColor();
        u.mat("viewMatrix", vista).mat("projectionMatrix", lente).set("uCam", (float) c.x, (float) c.y, (float) c.z)
                .set("uT", (float) g.t).set("uDark", UltCena.coberto() ? 0 : 1 - claro).set("uAmb", .25f, .27f, .4f).set("uDes", .15f).set("uFog", r * .6f, r * .95f).set("uNevoa", r - Mth.clamp(r / 10, 4, 64), r).set("uGira", (float) g.yaw)
                .set("uFogD", nevoa[0], nevoa[1], nevoa[2]).set("uFogE", nevoa[0], nevoa[1], nevoa[2])
                .set("uBola", (float) g.luz.x, (float) g.luz.y, (float) g.luz.z).set("uBr", g.luzBr).set("uAlc", g.luzAlc).set("uLuz", g.luzF).set("uCorL", g.luzCor)
                .set("uLuz2", 0).set("uAlc2", 1).set("uBola2", SEM).set("uCorL2", SEM).set("uSombF", 0).set("uCinza", 0)
                // in first person, what is stuck to the caster's own eyes thins out
                .set("uPerto", nosOlhos(g.dono) ? g.perto() : 0);
        g.ajusta(u);
        return u;
    }

    // ---------- his own client flies him ----------

    private static G5Golpe leva(LocalPlayer p) {
        G5Golpe g = p == null || CENAS.isEmpty() ? null : de(p.getId());
        return g != null && g.corta < 0 && g.saiu < 0 && p.isAlive() && !p.isPassenger() && idade(g) < g.tk(g.livre()) && g.leva(0) != null ? g : null;
    }

    private static double idade(G5Golpe g) {
        return ScreenFx.now() - g.nasc;
    }

    // Before he moves this tick, as the server's own anchor (LuffyG5): without it every step was a teleport.
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (CENAS.isEmpty() || !(event.getEntity() instanceof LocalPlayer p)) {
            return;
        }
        G5Golpe g = leva(p);
        if (g == null) {
            return;
        }
        Vec3 at = g.fora(g.leva(Math.max(0, idade(g))));
        p.setPos(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
    }

    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (CENAS.isEmpty() || leva(Minecraft.getInstance().player) == null) {
            return;
        }
        var input = event.getInput();
        input.leftImpulse = 0;
        input.forwardImpulse = 0;
        input.up = input.down = input.left = input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
    }

    // Every frame, before the camera is placed: a move that turns his own view.
    public static void onFrame(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event) {
        LocalPlayer p = Minecraft.getInstance().player;
        G5Golpe g = p == null || CENAS.isEmpty() || Minecraft.getInstance().isPaused() ? null : de(p.getId());
        if (g != null && g.corta < 0 && p.isAlive()) {
            float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            g.vista(p, g.ini + (ScreenFx.now() + partial - g.nasc) / 20, partial);
        }
    }

    // His view goes this much of the way to a pitch by itself, on top of whatever the mouse is doing.
    static void inclina(LocalPlayer p, float quer, float quanto) {
        float[] ombro = com.starkinhon.battlegroundsmod.client.ShoulderSurfingUlt.view();
        float vira = (quer - (ombro == null ? p.getXRot() : ombro[0])) * Mth.clamp(quanto, 0, 1);
        p.setXRot(p.getXRot() + vira);
        p.xRotO += vira;
        if (ombro != null) {
            com.starkinhon.battlegroundsmod.client.ShoulderSurfingUlt.pitch(ombro[0] + vira);
        }
    }

    // With Shoulder Surfing he looks where its camera does, even with that camera let loose from him.
    static void olhaComACamera(LocalPlayer p) {
        float[] ombro = com.starkinhon.battlegroundsmod.client.ShoulderSurfingUlt.view();
        if (ombro != null) {
            float x = Mth.clamp(ombro[0], -90, 90) - p.getXRot(), y = Mth.wrapDegrees(ombro[1] - p.getYRot());
            p.setXRot(p.getXRot() + x);
            p.xRotO += x;
            p.setYRot(p.getYRot() + y);
            p.yRotO += y;
        }
    }

    // ---------- the camera ----------

    // The light camera of the page, for whoever used it (UltCena.lente).
    static Lente lente(LocalPlayer p, float partial) {
        G5Golpe g = p == null || CENAS.isEmpty() ? null : de(p.getId());
        if (g == null || g.corta >= 0 || g.saiu >= 0) {
            return null;
        }
        double t = g.ini + (ScreenFx.now() + partial - g.nasc) / 20;
        double k = Math.min(G5Golpe.entre(0, 1, t, g.ini, g.ini + .25), 1 - G5Golpe.entre(0, 1, t, g.livre(), g.livre() + .6));
        if (k <= 0) {
            return null;
        }
        Lente c = new Lente(), z = new Lente();
        g.camera(c, t);
        k = UltAto.lento((float) k);
        z.d += (float) ((c.d - z.d) * k);
        z.lado += (float) ((c.lado - z.lado) * k);
        z.alto += (float) ((c.alto - z.alto) * k);
        z.sobe = (float) (c.sobe * k);
        z.orb = c.orb;
        z.fov += (float) ((c.fov - z.fov) * k);
        z.soma = true;
        return z;
    }
}
