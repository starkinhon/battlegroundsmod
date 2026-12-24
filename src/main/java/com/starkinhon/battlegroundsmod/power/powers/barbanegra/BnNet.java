// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.barbanegra;

// What Barba Negra's skills tell the clients (SubNet.send), drawn by client/fx/BnFx as the approved preview draws them
// (forja/barba-negra-kit, https://claude.ai/artifact/JST2CNPcFcW45GD38pJDHk, v4.1). Range 800-839.
// The look (Stark 2026-12-05): the darkness is the "Reticula" (black smoke inside, a big halftone dot spread outside,
// shrinking away smoothly), the ground it takes is a smoky near-black pool; the tremor (Gura Gura) is a milky white-blue
// light bubble, a halo, glass shards flying and a cracked-glass plate (white lines, a thin light-blue glow). Only an
// impact frame, a flash and a shake on the screen: no distortion (Stark's rule for this villain).
public final class BnNet {
    public static final int FIRST = 800;
    // Darkness smoke (the Reticula): pos = where, dir = velocity (blocks a second), a = count, b = spread, c = size.
    public static final int INK = 800;
    // Darkness streaming from pos to the hand of id (or to dir when id = 0): a = count, b = spread, c = speed.
    public static final int INK_STREAM = 801;
    // A block eaten: the clients copy the block at pos now (the server takes it 2 ticks later) and draw it flying.
    // a = mode (0 sucked to the hand of id / to dir, 1 sinking into the pool down to dir.y, 2 slid: thrown with dir as
    // velocity), b = swirl, c = how long (s).
    public static final int EAT = 802;
    // The dark drain in the hand (Kurouzu's "ralo", the belly's core, the ult's black hole): id = the caster, pos = where it
    // is, a = size (0 = gone), b = style (0 hand, 1 belly, 2 the black hole over the head). Every tick while it moves.
    public static final int CORE = 803;
    // The light bubble of the tremor: id = its own (or the caster's, the fist's), pos, a = radius, b = alpha, c = squash y.
    // Every tick while it changes (a = 0: gone).
    public static final int BUBBLE = 804;
    // A cracked-glass plate in the air: pos, dir = its normal (zero: faces the camera), a = size, b = ticks.
    public static final int CRACK = 805;
    // The tremor's hit: pos, dir = the punch's way (zero: all round, flat on the ground), a = 1 big, b = shards count,
    // c = halo size. Halo, shards, (big) the light disk on the ground.
    public static final int QUAKE = 806;
    // The darkness's hit (no tremor): pos, a = 1 big. Ink burst, a short shake.
    public static final int DARK_HIT = 807;
    // The smoky pool on the ground: id = the caster, pos = the middle, a = radius now (0 = gone), b = 1 night (the world
    // around darkens and loses its color while it is open).
    public static final int POOL = 808;
    // The light disk running on the ground: pos, a = radius it reaches, b = ticks.
    public static final int DISK = 809;
    // A screen moment: a = impact frames (0-3), b = shake, c = flash.
    public static final int SCREEN = 810;
    // The world's grade: a = grey, b = night, c = ticks to ease to it (Black Hole, the ult).
    public static final int GRADE = 811;
    // The ult's earth wave: pos = the middle, a = the radius now, b = height; every tick while it rolls (a < 0: over).
    public static final int WAVE = 812;
    // A spat block (Liberacao): id = its own, pos, dir = velocity (blocks a second), a = Block.getId of its state;
    // b = 1 when it stops at pos (burst).
    public static final int SPIT = 813;
    // The passive: id = the caster, pos = where the technique met him, a = 1 swallowed (half), 0 missed.
    public static final int SWALLOW = 814;
    // The beam of Kurouzu: id = the caster, pos = the hand, dir = the beam's end, a = 1 on (0 off).
    public static final int BEAM = 815;
    // A glass shard burst on its own: pos, dir, a = count, b = speed.
    public static final int SHARDS = 816;
    // A halo pop: pos, a = from, b = to, c = ticks.
    public static final int HALO = 817;
    // The ground trembling round id (the fist charging): a = radius, b = strength. Little chips of the ground hop.
    // c = 1: an aftershock of the punch to the ground, bigger chunks and a ring of dust running out.
    public static final int TREMOR = 818;
    // Kaishin's shock fan: pos = the origin, dir = the way, a = length, b = ticks, c = width0 * 10 + spread (the wall of
    // light running out and the furrow's dust).
    public static final int FAN = 819;
    // A darkness stain on the ground (the ult's black fissures): pos, a = radius, b = ticks it lasts.
    public static final int STAIN = 820;
    // The ground tilting (Kaikyo): id = the caster, pos = the middle, dir = the low side, a = the angle now (radians),
    // b = the radius. Every tick while it moves (the clients tilt the dust, the server moves the blocks).
    public static final int TILT = 821;
    public static final int LAST = 839;

    private BnNet() {
    }

    public static boolean has(int kind) {
        return kind >= FIRST && kind <= LAST;
    }
}
