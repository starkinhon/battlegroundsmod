// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// Night vision by itself in the dark (Stark 2026-12-03): a fight that digs deep ends up in a pitch black cave, and the
// bot keeps seeing you while you see nothing. When the light at your eyes is zero or nearly (sky and block light,
// raw), the world lights up like Night Vision; back in the light it fades out. Only on this client: no effect on the
// player, no icon, no blinking, nothing sent to the server, and a real Night Vision (potion, Kokushibo) is left alone.
// Never in a world without a sky (Nether, End: dark on purpose), nor under Blindness or Darkness (skills that blind on
// purpose). Off in the Experiência do jogador menu (FxConfig.AUTO_NIGHT_VISION).
// Drawn by LightTextureMixin (the lightmap reads it as Night Vision) and GameRendererMixin (getNightVisionScale).
public final class NightSight {
    // Turns on at light <= ON_AT, held for ON_DELAY ticks; turns off at light >= OFF_AT. The gap keeps it from blinking
    // on the edge of a torch's light or a hole's opening.
    private static final int ON_AT = 3, OFF_AT = 6, ON_DELAY = 10;
    private static final float FADE_IN = 1f / 30f, FADE_OUT = 1f / 20f;

    private static boolean on;
    private static int dark;
    private static float scale, prevScale;

    private NightSight() {
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        prevScale = scale;
        if (player == null || level == null) {
            on = false;
            dark = 0;
            scale = prevScale = 0f;
            return;
        }
        boolean allowed = FxConfig.autoNightVision() && level.dimensionType().hasSkyLight()
                && !player.hasEffect(MobEffects.BLINDNESS) && !player.hasEffect(MobEffects.DARKNESS);
        if (!allowed) {
            on = false;
            dark = 0;
        } else {
            BlockPos eyes = BlockPos.containing(player.getEyePosition());
            int light = Math.max(level.getBrightness(LightLayer.SKY, eyes), level.getBrightness(LightLayer.BLOCK, eyes));
            if (on) {
                on = light < OFF_AT;
                dark = 0;
            } else if (light <= ON_AT) {
                on = ++dark >= ON_DELAY;
            } else {
                dark = 0;
            }
        }
        scale = on ? Math.min(1f, scale + FADE_IN) : Math.max(0f, scale - FADE_OUT);
    }

    // How strong it is this frame, 0 to 1 (eased, so the fade has no hard start or stop).
    public static float scale(float partialTick) {
        float s = Mth.lerp(partialTick, prevScale, scale);
        return s * s * (3f - 2f * s);
    }

    // The lightmap should treat the player as having Night Vision this frame.
    public static boolean active() {
        return scale > 0f || prevScale > 0f;
    }

    // Our getNightVisionScale for this entity, or -1 when it isn't ours to answer (not the local player, or dark sight
    // off). With a real Night Vision on too the brighter of the two counts, so a potion running out doesn't blink here.
    public static float scaleFor(LivingEntity entity, float partialTick) {
        if (entity != Minecraft.getInstance().player || !active()) {
            return -1f;
        }
        return scale(partialTick);
    }
}
