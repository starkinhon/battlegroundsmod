// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// The look of the hand-to-hand moves (combo, Forte, Barragem, Dash Attack), drawn by the client in client/fx/PunchFxRenderer
// with shader shapes only, no vanilla particles: the air shock (the space bends, vapor rings go through the target, wind
// comes out of its back) tinted in the color of the puncher's soul (short flash at the contact, a few soul flames rising).
// The same look as scene "E · Alma + Choque de ar" of the Visualizador (chosen by Stark on 2026-11-07).
public final class PunchFx {
    // A combo jab.
    public static final int JAB = 0;
    // The last hit of the combo, or the end of the Barragem.
    public static final int FINAL = 1;
    // The Forte landing; a = how charged it was (0 to 1).
    public static final int FORTE = 2;
    // One hit of the Barragem.
    public static final int BARRAGEM = 3;
    // The Dash Attack landing.
    public static final int DASH = 4;
    // The Forte charging on the fist of entity (every tick); a = the charge.
    public static final int CHARGE = 5;
    // The Dash Attack sliding (every tick): vapor cone in front of entity, soul flames behind, dust at the feet.
    public static final int TRAIL = 6;
    // A punch thrown at the air at pos (Forte or Barragem without a target): only the vapor and the wind; a = its size.
    public static final int SWING = 7;

    private static final double VIEW_DISTANCE_SQR = 128 * 128;

    private PunchFx() {
    }

    // A punch landing at pos, the fist going along dir. ground: the height of the target's feet (for the dust).
    public static void hit(ServerLevel level, int kind, Vec3 pos, Vec3 dir, int color, float charge, double ground) {
        hit(level, kind, pos, dir, color, charge, ground, 1);
    }

    // Same, drawn size times bigger (the puncher's own scale: a Tita-size body hits with a bigger fist).
    public static void hit(ServerLevel level, int kind, Vec3 pos, Vec3 dir, int color, float charge, double ground, double size) {
        send(level, kind | sizeBits(size), -1, pos, dir, color, charge, (float) ground);
    }

    public static void follow(ServerLevel level, int kind, LivingEntity entity, Vec3 dir, int color, float a) {
        send(level, kind, entity.getId(), entity.position(), dir, color, a, (float) entity.getY());
    }

    public static void swing(ServerLevel level, Vec3 pos, Vec3 dir, int color, float size) {
        swing(level, pos, dir, color, size, 1);
    }

    public static void swing(ServerLevel level, Vec3 pos, Vec3 dir, int color, float size, double scale) {
        send(level, SWING | sizeBits(scale), -1, pos, dir, color, size, 0);
    }

    // The puncher's scale rides in the top 4 bits of the packed kind/color (1 to 16, whole steps).
    private static int sizeBits(double size) {
        return ((int) Math.max(1, Math.min(16, Math.round(size))) - 1) << 28;
    }

    private static void send(ServerLevel level, int kind, int entity, Vec3 pos, Vec3 dir, int color, float a, float b) {
        ModPayloads.PunchFx payload = new ModPayloads.PunchFx((kind & 0xF0000000) | kind & 0xF | (color & 0xFFFFFF) << 4, entity, pos, dir, a, b);
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos) < VIEW_DISTANCE_SQR * Math.max(1, (kind >>> 28) + 1)) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }
}
