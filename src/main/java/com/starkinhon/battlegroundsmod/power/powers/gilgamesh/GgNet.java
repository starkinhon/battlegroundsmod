// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.List;

import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// What Gilgamesh's kit tells the clients to draw (client/fx/gg/GgFx), in the payload GgMsg. id is the caster's entity (the
// Vimana's for its portals), pos the origin every place in the list is measured from, times are seconds from the message.
public final class GgNet {
    // Portals: [id, x y z, dx dy dz, size, delay, open time] each.
    public static final int GATES = 1, GATE = 10;
    // Weapons coming out of a portal: [id, portal, x y z, dx dy dz, type, size, delay, emerge time, how much shows, glow] each.
    public static final int ARMS = 2, ARM = 14;
    // Weapons let go: [id, end x y z, speed, stay, big, how it ends, burst radius] each.
    public static final int FIRE = 3, SHOT = 9;
    public static final int END_STUCK = 0, END_AIR = 1, END_QUIET = 2;
    // Portals closing: [id, delay, close time] each.
    public static final int CLOSE = 4, SHUT = 3;
    // His own burst: [R, style, palette, 1 = in the air, seconds, delay].
    public static final int BLAST = 5;
    public static final int MIX = 0, LUZ = 1, LAMINAS = 2, SELO = 3;
    public static final int OURO = 0, EA = 1, AZUL = 2;
    // Dust and motes: [pattern, how many, color, speed, size, seconds, strength, radius, rise].
    public static final int DUST = 6;
    public static final int BALL = 0, RING = 1, SPRAY = 2;
    public static final int EARTH = 0, LIGHT = 1, DARK = 2, SMOKE = 3, GOLD = 4, GOLD_WHITE = 5, RED = 6, BLACK = 7, BLUE = 8, GREEN = 9, EMBER = 10,
            GOLDS = 11, RED_BLACK = 12, BLUE_GOLD = 13;
    // A flash on a hit: [size, r, g, b, seconds, camera shake].
    public static final int FLASH = 7;
    // Enkidu round a target: id = the target, [the ground's height, seconds held in the air]; and the chains going home.
    public static final int ENKIDU = 8, ENKIDU_BACK = 9;
    // Ea called: id = the caster, pos = the feet, [yaw]; the cut: pos = where the beam starts, [dx dy dz, length].
    public static final int EA_CALL = 10, EA_CUT = 11;
    // The torn space: pos = its middle, [dx, dz, half length].
    public static final int TEAR = 12;
    // The mirror: pos = where it stands, [dx, dz, seconds open]; the mirror hit: the same id, pos = where.
    public static final int MIRROR = 13, MIRROR_HIT = 14;
    // Shift+C, the shock wave: [R].
    public static final int WAVE = 15;
    // Shift+V, seen by the caster alone: [seconds].
    public static final int VISION = 16;
    // Everything of a caster's stops: the portals close, what was coming out goes to dust.
    public static final int CANCEL = 17;
    // One weapon going back in: [id, seconds].
    public static final int RETRACT = 18;
    // The ult's turning points: [1 = the whirl is born, 2 = the cut, 3 = the beam arrives, 4 = torn, 5 = closed].
    public static final int IMPACT = 19;
    // The ship: a feather lost [index, vx vy vz], broken in pieces [vx vy vz].
    public static final int FEATHER = 20, WRECK = 21;
    // The second ult: pos = the ground under him, [where he looks x z, the target from there x y z, how high he hangs, seed]:
    // the whole of it plays on the client from there (PortaPlan); and how deep the nine giants end: pos = the target's ground.
    public static final int PORTA = 22, PORTA_TIPS = 23, PORTA_WATCH = 24;
    private static final double VIEW = 256;

    private GgNet() {
    }

    public static void send(ServerLevel level, int kind, int id, Vec3 pos, double... f) {
        float[] v = new float[f.length];
        for (int i = 0; i < v.length; i++) {
            v[i] = (float) f[i];
        }
        ModPayloads.GgMsg msg = new ModPayloads.GgMsg(kind, id, pos, v);
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos) < VIEW * VIEW) {
                PacketDistributor.sendToPlayer(player, msg);
            }
        }
    }

    public static void send(ServerLevel level, int kind, int id, Vec3 pos, List<double[]> rows) {
        int n = 0;
        for (double[] r : rows) {
            n += r.length;
        }
        double[] all = new double[n];
        n = 0;
        for (double[] r : rows) {
            System.arraycopy(r, 0, all, n, r.length);
            n += r.length;
        }
        if (n > 0) {
            send(level, kind, id, pos, all);
        }
    }

    public static void one(ServerPlayer to, int kind, int id, Vec3 pos, double... f) {
        float[] v = new float[f.length];
        for (int i = 0; i < v.length; i++) {
            v[i] = (float) f[i];
        }
        PacketDistributor.sendToPlayer(to, new ModPayloads.GgMsg(kind, id, pos, v));
    }

    public static void blast(ServerLevel level, Vec3 at, double R, int style, int palette, boolean air, double seconds) {
        send(level, BLAST, 0, at, R, style, palette, air ? 1 : 0, seconds, 0);
    }

    public static void dust(ServerLevel level, Vec3 at, int pattern, int n, int color, double speed, double size, double seconds, double strength,
            double radius, double rise) {
        send(level, DUST, 0, at, pattern, n, color, speed, size, seconds, strength, radius, rise);
    }

    public static void flash(ServerLevel level, Vec3 at, double size, int color, double seconds, double shake) {
        send(level, FLASH, 0, at, size, (color >> 16 & 255) / 255.0, (color >> 8 & 255) / 255.0, (color & 255) / 255.0, seconds, shake);
    }
}
