// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.client.EsferaCutscene;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;
import com.starkinhon.battlegroundsmod.client.BopCutscene;
import com.starkinhon.battlegroundsmod.client.GrabCutscene;
import com.starkinhon.battlegroundsmod.client.HakaiCutscene;
import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.ShoulderCutscene;
import com.starkinhon.battlegroundsmod.client.cutscene.CutscenePlayer;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

// Places the cutscene camera after vanilla (and camera mods like Shoulder Surfing) are done, so third-person pull-back can't move it again.
// Screen shake is added on top.
@Mixin(value = Camera.class, priority = 2000)
public abstract class CameraMixin implements com.starkinhon.battlegroundsmod.client.ShoulderSurfingUlt.Mover {
    @Shadow
    protected abstract void setPosition(Vec3 pos);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    private boolean detached;

    // Vanilla's smoothed eye height (it glides down when crouching instead of jumping): the combat camera follows it.
    @Shadow
    private float eyeHeight;

    @Shadow
    private float eyeHeightOld;

    @Override
    public void soulsbattlegrounds$place(Vec3 position, float yaw, float pitch) {
        setRotation(yaw, pitch);
        setPosition(position);
    }

    @Inject(method = "setup", at = @At("TAIL"))
    private void soulsbattlegrounds$cutscene(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse,
            float partialTick, CallbackInfo ci) {
        com.starkinhon.battlegroundsmod.client.ShoulderCam.beginFrame();
        boolean light = false;
        // A cutscene from the Editor de Cutscenes has the camera to itself (null between its stretches: the player's view).
        // Sukuna's Expansão de Domínio holds the camera of everyone caught in it while its cutscene plays.
        // The Duelo de Expansões holds the camera of the two (and of those watching inside) on their faces.
        // The Clash de poderes holds the camera of the two clashing (its cinematic shots) until the blast settles.
        FaceCutscene.Shot shot = com.starkinhon.battlegroundsmod.client.fx.DuelScene.cutscene() ? com.starkinhon.battlegroundsmod.client.fx.DuelScene.shot(partialTick)
                : com.starkinhon.battlegroundsmod.client.fx.ClashFx.cutscene() ? com.starkinhon.battlegroundsmod.client.fx.ClashFx.shot(partialTick)
                : com.starkinhon.battlegroundsmod.client.fx.nk.IncursaoScene.cutscene() ? com.starkinhon.battlegroundsmod.client.fx.nk.IncursaoScene.shot(partialTick)
                : com.starkinhon.battlegroundsmod.client.fx.ShenlongScene.cutscene() ? com.starkinhon.battlegroundsmod.client.fx.ShenlongScene.shot(partialTick)
                : com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene.cutscene() ? com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene.shot(partialTick)
                : com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.cutscene() ? com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.shot(partialTick)
                : CutscenePlayer.active() ? CutscenePlayer.shot(partialTick)
                : HakaiCutscene.active() ? HakaiCutscene.shot(partialTick)
                : EsferaCutscene.active() ? EsferaCutscene.shot(partialTick)
                : GrabCutscene.active() ? GrabCutscene.shot(partialTick)
                : BopCutscene.active() ? BopCutscene.shot(partialTick)
                : ShoulderCutscene.active() ? ShoulderCutscene.shot(partialTick)
                : com.starkinhon.battlegroundsmod.client.TalkScreen.active() ? com.starkinhon.battlegroundsmod.client.TalkScreen.shot(partialTick)
                : com.starkinhon.battlegroundsmod.client.fx.gg.GgCinema.active() ? com.starkinhon.battlegroundsmod.client.fx.gg.GgCinema.shot(partialTick)
                : com.starkinhon.battlegroundsmod.client.fx.SurraFx.cinema() ? com.starkinhon.battlegroundsmod.client.fx.SurraFx.shot(partialTick)
                : com.starkinhon.battlegroundsmod.client.fx.FugaCinema.active() ? com.starkinhon.battlegroundsmod.client.fx.FugaCinema.shot((Camera) (Object) this, partialTick)
                : com.starkinhon.battlegroundsmod.client.fx.ult.LuaCinema.active() ? com.starkinhon.battlegroundsmod.client.fx.ult.LuaCinema.shot(partialTick)
                : FaceCutscene.shot(partialTick);
        // The combat flight's locked camera (client/AirFightClient, the approved page's): seen from outside, always.
        if (shot == null && entity == net.minecraft.client.Minecraft.getInstance().player) {
            shot = com.starkinhon.battlegroundsmod.client.AirFightClient.shot();
            if (shot != null) {
                detached = true;
            }
        }
        // Flying the Vimana: behind and above the ship, looking where the mouse points (client/VimanaView).
        if (shot == null && entity == net.minecraft.client.Minecraft.getInstance().player) {
            shot = com.starkinhon.battlegroundsmod.client.VimanaView.shot(partialTick);
        }
        if (shot != null) {
            this.detached = true;
            setRotation(shot.yaw(), shot.pitch());
            setPosition(shot.position());
        } else if (detached && entity != null) {
            // Kakashi in third person inside his Perfect Susanoo: seen from outside.
            Camera camera = (Camera) (Object) this;
            Vec3 back = com.starkinhon.battlegroundsmod.client.fx.KakashiSusanoo.pullBack(entity.getId(), camera.getPosition(), camera.getLookVector(), partialTick);
            if (back != null) {
                setPosition(back);
            } else {
                // The mod's own combat camera, over the shoulder (client/ShoulderCam), in the F5 back view.
                com.starkinhon.battlegroundsmod.client.ShoulderCam.Pose pose = com.starkinhon.battlegroundsmod.client.ShoulderCam.apply(camera, entity,
                        partialTick, thirdPersonReverse, entity.getPosition(partialTick).add(0, net.minecraft.util.Mth.lerp(partialTick, eyeHeightOld, eyeHeight), 0));
                if (pose == null) {
                    // the big attacks' light camera over Shoulder Surfing's own
                    pose = com.starkinhon.battlegroundsmod.client.ShoulderSurfingUlt.apply(camera, entity, partialTick, thirdPersonReverse);
                    light = true;
                }
                if (pose != null) {
                    setRotation(pose.yaw(), pose.pitch());
                    setPosition(pose.position());
                }
            }
        }
        if (!light) {
            com.starkinhon.battlegroundsmod.client.ShoulderSurfingUlt.none();
        }
        float[] shake = ScreenShake.offsets();
        if (shake != null) {
            Camera camera = (Camera) (Object) this;
            setRotation(camera.getYRot() + shake[0], camera.getXRot() + shake[1]);
        }
        Vec3 openShake = com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.shake(partialTick);
        if (openShake != null) {
            setPosition(((Camera) (Object) this).getPosition().add(openShake));
        }
        float[] domainShake = com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene.shake();
        if (domainShake != null) {
            Camera camera = (Camera) (Object) this;
            setRotation(camera.getYRot() + domainShake[0], camera.getXRot() + domainShake[1]);
        }
    }
}
