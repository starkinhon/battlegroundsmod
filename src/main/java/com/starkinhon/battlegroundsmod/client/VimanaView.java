// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import org.joml.Quaternionf;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.SombraEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

// Flying Gilgamesh's Vimana (or riding Jinwoo's Kaisel or Tank, power/powers/jinwoo/SombraEntity), seen by whoever flies it (power/powers/gilgamesh/Vimana): the camera behind and above the ship,
// 1.3x the field of view (Stark 2026-12-23), the crosshair, the held click that shoots, and the rider leaning with the ship.
public final class VimanaView {
    private static final float WIDER = 1.3f;
    private static final ResourceLocation CROSSHAIR = ResourceLocation.withDefaultNamespace("hud/crosshair");
    // 0 = his own eyes, 1 = the ship's camera: it glides from one to the other
    private static float k;
    // how much of the way back there is room for, and how much wider this ride sees
    private static double back = 1;
    private static float wider = WIDER;
    private static Vec3 last;
    private static long nanos;

    private VimanaView() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(VimanaView::tick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, VimanaView::fov);
        NeoForge.EVENT_BUS.addListener(VimanaView::crosshair);
        // seen from behind: no hands in front of the camera
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (net.neoforged.neoforge.client.event.RenderHandEvent e) -> {
            if (behind()) {
                e.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, VimanaView::lean);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, VimanaView::unlean);
    }

    // Seen from behind though he plays in first person: what he holds is in the hands of his body.
    public static boolean behind() {
        return k > .3f;
    }

    private static Entity ship() {
        LocalPlayer player = Minecraft.getInstance().player;
        Entity v = player == null ? null : player.getVehicle();
        return v instanceof Vimana || v instanceof SombraEntity ? v : null;
    }

    private static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Entity v = ship();
        if (v != null && mc.screen == null && mc.options.keyAttack.isDown() && !(v instanceof Vimana s && s.state() != Vimana.FLYING) && v.tickCount % 3 == 0) {
            PacketDistributor.sendToServer(new ModPayloads.Punch(false));
        }
    }

    // The camera, or null when there is no ship (and the glide back is over).
    public static FaceCutscene.Shot shot(float partial) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        float dt = (float) Mth.clamp((now - nanos) / 1e9, 0, .1);
        nanos = now;
        Entity v = ship();
        if (v == null && k <= 0 || mc.player == null || mc.level == null) {
            k = 0;
            last = null;
            return null;
        }
        LocalPlayer p = mc.player;
        k = Mth.clamp(k + (v != null ? dt / .5f : -dt / .4f), 0, 1);
        Vec3 look = p.getViewVector(partial), eye = p.getEyePosition(partial);
        if (v != null) {
            Vec3 base = v.getPosition(partial);
            SombraEntity.Kind mount = v instanceof SombraEntity s ? s.kind() : null;
            wider = mount == null ? WIDER : mount == SombraEntity.Kind.KAISEL ? 1.15f : 1.08f;
            Vec3 from = base.add(0, mount == null ? 2.2 : SombraEntity.height(mount), 0), to = mount == null ? Vimana.camera(base, look, Vimana.BACK) : SombraEntity.camera(base, look, mount);
            // the ground between the camera and the ship: it comes closer at once and goes back slowly
            HitResult hit = mc.level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p));
            double far = hit.getType() == HitResult.Type.MISS ? 1 : Math.max(.25, hit.getLocation().distanceTo(from) / to.distanceTo(from) - .05);
            double want = far;
            back += (want - back) * Math.min(1, dt * (want < back ? 14 : 2.5));
            last = from.add(to.subtract(from).scale(back));
        }
        if (last == null || k <= 0) {
            return null;
        }
        float s = k * k * (3 - 2 * k);
        Vec3 own = mc.options.getCameraType().isFirstPerson() ? eye : eye.subtract(look.scale(3));
        return new FaceCutscene.Shot(own.lerp(last, s), p.getViewYRot(partial), p.getViewXRot(partial));
    }

    private static void fov(ViewportEvent.ComputeFov event) {
        if (k > 0 && event.usedConfiguredFov()) {
            float s = k * k * (3 - 2 * k);
            event.setFOV(Math.min(130, event.getFOV() * (1 + (wider - 1) * s)));
        }
    }

    private static void crosshair(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (ship() == null || mc.options.hideGui || mc.screen != null || mc.options.getCameraType().isFirstPerson()) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        g.blitSprite(CROSSHAIR, (g.guiWidth() - 15) / 2, (g.guiHeight() - 15) / 2, 15, 15);
        RenderSystem.defaultBlendFunc();
    }

    // Whoever sits on it leans and climbs with it, round the seat.
    private static void lean(RenderLivingEvent.Pre<?, ?> event) {
        if (!event.isCanceled() && event.getEntity().getVehicle() instanceof SombraEntity) {
            event.getPoseStack().pushPose();
            com.starkinhon.battlegroundsmod.client.fx.jw.JwFx.seat(event.getEntity(), event.getPoseStack(), event.getPartialTick());
            return;
        }
        if (event.isCanceled() || !(event.getEntity().getVehicle() instanceof Vimana v)) {
            return;
        }
        var t = v.turn(event.getPartialTick());
        event.getPoseStack().pushPose();
        event.getPoseStack().mulPose(Vimana.rotation(t).mul(new Quaternionf().rotationY(-t.x)));
    }

    private static void unlean(RenderLivingEvent.Post<?, ?> event) {
        if (event.getEntity().getVehicle() instanceof Vimana || event.getEntity().getVehicle() instanceof SombraEntity) {
            event.getPoseStack().popPose();
        }
    }
}
