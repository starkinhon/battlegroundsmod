// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// What the server tells every client about Jinwoo (client/fx/jw/JwFx reads it).
public final class JwNet {
    // The recordings, in the order they travel (fx/jw/clipes, fx/jw/roteiros.bin).
    public static final List<String> CLIPS;
    static {
        List<String> l = new ArrayList<>(List.of("lam_c1", "lam_c2", "lam_c3", "lam_c4", "lam_c5", "lam_dash", "lam_barragem", "lam_forte", "z_toque1", "z_toque2",
                "z_toque3", "z_toque5", "x_mao", "troca", "c_maos", "queima", "queima_grupo", "extr_alma", "extr_falha", "extr_comuns", "soltas", "roxo", "dominio", "z_freia", "z_final"));
        for (String s : Sombras.NAMED) {
            for (String m : new String[] {"parado", "corre", "b1", "b2", "b3", "a1", "a2", "surge"}) {
                l.add(s + "_" + m);
            }
        }
        CLIPS = List.copyOf(l);
    }

    // A recording starts: id = whose it is (Jinwoo, or the shadow that does it), pos = where its origin is in the world,
    // [clip, yaw (radians, the way the scene looks), how far the main target is (0: as recorded), when it started (seconds ago),
    // the scene's flags, how much higher than the scene he stands at first, when his body is free
    // again (0: as recorded), how far behind him the scene begins (Terreno.warp), the second his body stops at (0: none), how many heights
    // of his way follow the ids (0: each client finds them, Terreno.lifts), the opponents' ids..., those heights...].
    public static final int PLAY = 1, PLAY_HEAD = 10;
    // flags of a scene: his body follows the recording; the shadow that acts is the one that sent it; no light, no shake; up in the air: the ground below
    // doesn't lift anything; it goes along with him while he walks; only his body
    public static final int BODY = 1, SHADOW = 2, QUIET = 4, AIR = 8, FOLLOW = 16, POSE = 32;
    // over a hole the scene stays at the height it started at
    public static final int HOVER = 64;
    // What someone's body is doing is cut short: [seconds it takes to fade, which recording (-1: whichever)].
    public static final int STOP = 2;
    // The neon line of a cut on a body: id = who was cut, pos = where, [dx dy dz, length, width, red, delay] each.
    public static final int CUT = 3, CUTS = 7;
    // The daggers: [IN_HAND, SMOKE (put away) or LOOSE].
    public static final int DAGGERS = 4;
    public static final int IN_HAND = 0, SMOKE = 1, LOOSE = 2;
    // The Hand of the Ruler, every tick: id = Jinwoo, pos = the hand, [pitch, yaw, roll, stage (Mao), seconds in it, who it
    // holds (-1), how hot, how far under the ground].
    public static final int HAND = 5;
    // The run of the held Z: id = Jinwoo. [stage, yaw, more]; POINT brings the points of this tick: [stage, yaw, x y z yaw each, from pos];
    public static final int RUSH = 6;
    public static final int RUSH_CHARGE = 0, RUSH_GO = 1, RUSH_POINT = 2, RUSH_STOP = 3, RUSH_BURST = 4, RUSH_CUT = 5, RUSH_GHOST = 6;
    // The loose daggers, every tick: id = Jinwoo, pos = what they fly round, [stage (Soltas), seconds in it, how wide they swing, the phase of the
    // swing, how long the way back takes].
    public static final int BLADES = 7;
    // The territory: id = whose, pos = its centre, [radius now, purple, seconds it lasts, stage].
    public static final int DOMAIN = 8;
    // An afterimage of someone: [seconds, vx vy vz].
    public static final int GHOST = 9;
    // A burst of blue (or red) light in the air: id = whose shadow it comes from (0: no shadow's), [strength, seconds, red, camera shake, wisps].
    public static final int BOOM = 10;
    // Dust off the ground: [how many, radius, speed, size, (anything: without the little bits of ground)].
    public static final int DUST = 11;
    // Many cuts in the air round a place: [how many, radius, size, red share].
    public static final int SLASHES = 12;
    // A ring running on the ground: [radius, seconds, width, 0 blue / 1 red / 2 purple].
    public static final int RING = 13;
    // The cloak on the ground the big army comes out of: id = Jinwoo, [yaw, length, width, seconds].
    public static final int CLOAK = 14;
    // A shadow going back to him: id = the shadow, pos = where it was, [the owner's id, height, (anything: one of the legion)].
    public static final int GOING = 15;
    // The Arsenal: what he has. To him only (client/fx/jw/JwTela).
    public static final int ARSENAL = 16;
    // The soul over a body that can be taken: id = nobody's (a number of its own), pos = the body, [how it goes: 0 there, 1 he calls it,
    // 2 it resisted, 3 gone, 4 it is his; kind; height; whose]. 10: the word of the order itself (kind: how many; height: yaw).
    public static final int SOUL = 17;
    // The hands of the army: id = who they hold, pos = the ground under them, [seconds, height, 1 = ends now].
    public static final int HANDS = 18;
    // A mage's ball: id = the mage, pos = where it leaves, [its end x y z relative, seconds, big]; it bursts there.
    public static final int BALL = 19;
    // He and a shadow change places: id = Jinwoo, pos = where he was, [where it was, from there; its height; its id].
    public static final int SWAP = 20;
    // One of the souls he took walks as a shadow: id = it, [its lord's id, 1 = it is coming out right now].
    public static final int SHADE = 21;
    // One of those souls is using its powers: nothing it does shakes the screen for [ticks].
    public static final int CALM = 22;
    // all his shadows violet, wherever they are: x and z of where it began, how long ago, how long it lasts
    public static final int DECREE = 23;
    private static final double VIEW = 224;

    // Client to server: the wheel while the hand is out; what the Arsenal's window orders.
    public static final int ASK_SCROLL = 0, ASK_SUMMON = 1, ASK_RECALL = 2, ASK_RENAME = 3, ASK_DISCARD = 4, ASK_GROUP = 5, ASK_OPEN = 6, ASK_FOLLOW = 7,
            ASK_SKIP = 8;

    private JwNet() {
    }

    public static int clip(String name) {
        return CLIPS.indexOf(name);
    }

    // The yaw of the preview (0 looks at +z) out of a direction.
    public static float yaw(Vec3 d) {
        return (float) Math.atan2(d.x, d.z);
    }

    static float[] floats(double... f) {
        float[] v = new float[f.length];
        for (int i = 0; i < v.length; i++) {
            v[i] = (float) f[i];
        }
        return v;
    }

    public static void send(ServerLevel level, int kind, int id, Vec3 pos, double... f) {
        send(level, kind, id, pos, floats(f));
    }

    static void send(ServerLevel level, int kind, int id, Vec3 pos, float[] f) {
        ModPayloads.JwMsg msg = new ModPayloads.JwMsg(kind, id, pos, f);
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos) < VIEW * VIEW) {
                PacketDistributor.sendToPlayer(player, msg);
            }
        }
    }

    public static void one(ServerPlayer to, int kind, int id, Vec3 pos, double... f) {
        PacketDistributor.sendToPlayer(to, new ModPayloads.JwMsg(kind, id, pos, floats(f)));
    }

    static void play(ServerLevel level, Entity who, String clip, Vec3 origin, float yaw, double far, double skip, int flags, double rise, double body, List<? extends Entity> foes) {
        play(level, who, clip, origin, yaw, far, skip, flags, rise, body, foes, 0, 0, null);
    }

    static void play(ServerLevel level, Entity who, String clip, Vec3 origin, float yaw, double far, double skip, int flags, double rise, double body, List<? extends Entity> foes,
            double back, double halt, float[] way) {
        int n = way == null ? 0 : way.length;
        float[] f = new float[PLAY_HEAD + foes.size() + n];
        f[7] = (float) back;
        f[8] = (float) halt;
        f[9] = n;
        if (n > 0) {
            System.arraycopy(way, 0, f, PLAY_HEAD + foes.size(), n);
        }
        f[0] = clip(clip);
        f[1] = yaw;
        f[2] = (float) far;
        f[3] = (float) skip;
        f[4] = flags;
        f[5] = (float) rise;
        f[6] = (float) body;
        for (int i = 0; i < foes.size(); i++) {
            f[PLAY_HEAD + i] = foes.get(i) == null ? -1 : foes.get(i).getId();
        }
        send(level, PLAY, who.getId(), origin, f);
    }

    static void stop(ServerLevel level, Entity who, double fade) {
        send(level, STOP, who.getId(), who.position(), fade, -1);
    }

    static void stop(ServerLevel level, Entity who, double fade, String clip) {
        send(level, STOP, who.getId(), who.position(), fade, clip(clip));
    }

    public static void boom(ServerLevel level, Vec3 at, double strength, double seconds, boolean red, double shake, int wisps) {
        send(level, BOOM, 0, at, strength, seconds, red ? 1 : 0, shake, wisps);
    }

    // of a shadow: it has the colour of its lord's shadows
    static void boom(ServerLevel level, Entity lord, Vec3 at, double strength, double seconds, int wisps) {
        send(level, BOOM, lord.getId(), at, strength, seconds, 0, 0, wisps);
    }

    public static void dust(ServerLevel level, Vec3 at, int n, double radius, double speed, double size) {
        send(level, DUST, 0, at, n, radius, speed, size);
    }

    static void ghost(ServerLevel level, Entity who, double seconds, Vec3 v) {
        send(level, GHOST, who.getId(), who.position(), seconds, v.x, v.y, v.z);
    }
}
