// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.hashirama;

import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

// Hashirama's effects (client/fx/hs/HsFx), sent through SubNet in their own range 420-459 (faixas memory). Every event
// carries the page's frame: pos = where the page's origin sits on the ground, dir = where the page's -z points (flat),
// so the client draws the approved preview's wood in the same place and timing.
public final class HsNet {
    public static final int FIRST = 420;
    // Nascimento da Floresta: pos = his feet, dir = aim. The forest grows in its wave and stands a while.
    public static final int FOREST = 420;
    // Prisão dos Quatro Pilares: pos = center. a = 0 cracks and closes (b = 1 if it closes empty), 1 = breaks, 2 = gone.
    public static final int PRISON = 421;
    // A stake cluster: pos, dir = way it runs, a = size, b = seed, c = 0 cluster, 1 finale (11 thick), 2 the sleeper's stake.
    public static final int STAKES = 422;
    // Where the stake front bumps the ground (the warning 0.32 s before a cluster): pos.
    public static final int BUMP = 423;
    // Mundo das Árvores Floridas: pos = center of the field. c = 1 ends it early.
    public static final int FLOWERS = 424;
    // The sleep veil on one player's screen: a = sleep 0..1.
    public static final int SLEEP = 425;
    // Cúpula de Madeira: pos = his feet. a = 0 rises, 1 creaks (dir = where it was hit), 2 counter stakes (dir), 3 opens.
    public static final int DOME = 426;
    // Lança Ramificada: id = Hashirama. a = 0 the arm turns to wood (pos = hand, dir = aim); a = 1 fires from pos to
    // dir (the point the branches close on), b = 1 caught someone.
    public static final int LANCE = 427;
    // Dragão de Madeira: id = Hashirama. a = 0 warning (pos = the hole on the ground, dir = flat way to the target; the
    // client plays the crack, the burst and the spiral rise on its own clock, 1.05 s + 1.67 s), a = 2 hunting, every tick
    // (pos = head, dir = heading), a = 3 missed and stuck (pos = head), a = 4 caught (pos = target's feet), a = 5 lifts
    // and slams, a = 7 goes away early.
    public static final int DRAGON = 428;
    // The Buddha: id = Hashirama. pos = where he clapped (page origin), dir = his target. a = 0 rises (2.4 s), 2 dissolves.
    // The Buddha stands BUDDHA_Z behind the origin; its head top is TOP high (page units, 0.9 blocks).
    public static final int BUDDHA = 429;
    // A slap of the Buddha: id = Hashirama, pos = ground target, a = 1 the Top Strike (giant), b = running count (the
    // client picks a free arm of the fan).
    public static final int SLAM = 430;
    // Wood splinters: pos, dir = strength (blocks/s), a = how many.
    public static final int SPLINTERS = 431;
    // Sage Mode marks / shimmer at pos (a = 1 on).
    public static final int SAGE = 432;
    // Golem de Madeira (HsNew.golem): id = the golem. a = 0 rises (pos = base on the ground, dir = facing), 1 punch (pos =
    // where the fist lands), 2 grab sweep (pos = start, dir = end), 3 caught (pos = the target), 4 blocked (pos = hand),
    // 5 slam (pos), 6 goes back into the ground.
    public static final int GOLEM = 433;
    // The new look (forja/hashirama-remake). SCENE: a moment of a move the other events don't tell, id = Hashirama, a = which (the
    // constants S_ below). The wood that stays in the world, sent right before its blocks, id = ticks until it starts: TREE pos = foot,
    // a = seed, b = height asked, c = ticks it stays; STAKE pos = foot, dir = (way x, lean, way z), a = length, b = radius,
    // c = blocks/s + 1000 * ticks it stays; TOWER pos = middle of the floor, a = 0 rises, 1 comes down; STUMP pos = foot, c = ticks.
    public static final int SCENE = 434, TREE = 435, STAKE = 436, TOWER = 437, STUMP = 438;
    // SCENE's a = 10 * move + moment. S_FOREST 0 seal, 1 palm. S_STAKES 0 seal, 1 palm, 2 a row (b = how wide, c = which), 3 the flower.
    // S_PRISON 0 the ground cracks (pos = middle, dir = from him to it), 1 rises, 2 the stakes inside, 3 comes down.
    // S_SWAP 0 he is wood, 1 it bursts (dir = the place he comes out at), 2 the stake (pos = under the target, dir = its way).
    // S_DRAGONS 0 seal, then for each of the three (b) 1 it digs (dir = where it comes out), 2 bursts out, 3 strikes the ground.
    // S_GOLEM (pos of 0 and 1 = its feet) 0 seal, 1 rises, 2 punches (pos), 3 sweeps (dir = where to), 4 caught, 5 slams (pos), 6 goes back, 7 blocked.
    // The Buda's moments are SAGE, BUDDHA and SLAM themselves.
    public static final int S_FOREST = 1, S_STAKES = 2, S_PRISON = 3, S_SWAP = 4, S_DRAGONS = 5, S_GOLEM = 6, S_BUDDHA = 7;
    // What goes in the id of the effects the new look takes the place of (see FzNet.SELO).
    public static final int SELO = -7434;
    public static final int LAST = 459;
    public static final double PU = 0.9, BUDDHA_Z = 6.5, TOP = 17.2, HEAD_Z = -0.65;

    private HsNet() {
    }

    static void scene(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.LivingEntity who, int move, int moment, net.minecraft.world.phys.Vec3 pos, net.minecraft.world.phys.Vec3 dir, double b, double c) {
        SubNet.send(level, SCENE, who.getId(), pos, dir, move * 10 + moment, (float) b, (float) c);
    }

    // Everything sent inside is left out by whoever has the new look on.
    static void old(Runnable sends) {
        SubNet.selo = SELO;
        try {
            sends.run();
        } finally {
            SubNet.selo = 0;
        }
    }
}
