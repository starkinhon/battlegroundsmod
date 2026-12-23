// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

// What Pain's skills tell the clients (SubNet.send), drawn by client/fx/pain/PnFx as the approved preview draws them
// (forja/pain-kit, https://claude.ai/artifact/C2A8tcKC2xjrWUMifbtZcz). Range 760-779.
public final class PnNet {
    public static final int FIRST = 760;
    // A Shinra Tensei shell growing out of pos: a = its last radius, b = ticks it takes to get there, c = style
    // (0 Z, 1 the village's, 2 the moon's impact, 3 the Tempestade's release, 4 the dome's burst).
    public static final int SHELL = 760;
    // The Rinnegan's ring on the ground under pos: a = radius, b = ticks, c = 1 in (pulls), 0 out (pushes).
    public static final int RING = 761;
    // The dark core of the Chibaku. id = the core's own (the caster's id), pos = where it is now, a = size; b = phase
    // (0 in the hand, 1 flying, 2 the moon's heart in the sky, 3 on the trapped target); c = 1 gone. Every tick.
    public static final int CORE = 762;
    // The moon (or the dome) pulls the ground: id = the caster, pos = the middle on the ground, dir = the gathering point,
    // a = the radius pulled up to now, b = how deep, c = 0 moon (sky, slots up to radius 12), 1 dome (shell 2.6-4.3).
    // The clients copy the blocks they see in the ring before the server takes them (sent 2 ticks before).
    public static final int PULL = 763;
    // The gathering point moved: id = the caster, pos = where it is now, a = spin. Every tick while it moves.
    public static final int MOON_AT = 764;
    // The moon or dome bursts at pos: id = the caster, a = power (blocks a tick), every block of it flies out.
    public static final int BURST = 765;
    // A chakra rod: id = the rod's own, pos = where it is, dir = where it points; a = 0 flying, 1 stuck in b (an entity),
    // 2 stuck in the ground, 3 gone. Every tick while flying.
    public static final int ROD = 766;
    // Bansho Ten'in: id = the caster, pos = the hand, dir = the target's middle, a = 0 pulling, 1 held, 2 let go.
    public static final int PULL_ONE = 767;
    // A glow outline on id (Humano's warning, Preta's barrier): a = ticks (0 off), b = style (0 warning, 1 Preta,
    // 2 stone, the overload), c = how strong.
    public static final int HULL = 768;
    // Humano: the soul pulled out of b (an entity) into the caster's hand (id); a = ticks it stays out (0 back).
    public static final int SOUL = 769;
    // Asura: id = the caster, a = ticks the two mechanical arms stay out.
    public static final int ARMS = 770;
    // A missile: id = its own, a = 0 fired from pos to the spot dir, b = ticks of flight, c = how high it bends (once: the
    // clients fly it along the same curve as the server); a = 1 burst.
    public static final int MISSILE = 771;
    // The aim mark of a missile on the ground: pos, a = ticks.
    public static final int MARK = 772;
    // Tempestade: id = the caster, pos = the middle, a = 0 the orbit (b = radius, ticks), 1 the release.
    public static final int STORM = 773;
    // A hit: pos, a = 1 big, 2 a missile's fire, 3 the last missile's (the preview's boom). 0 and 1: the
    // impact frame, shake, ripple and flash of the preview's hitFx.
    public static final int HIT = 774;
    // The world going grey (Chibaku, the village's Shinra): a = how grey, b = ticks; around pos.
    public static final int GREY = 775;
    // Preta draining: id = the caster, b = the target, a = ticks.
    public static final int DRAIN = 776;
    // The Rinnegan glowing: id = the caster, a = how strong, b = ticks.
    public static final int EYES = 777;
    public static final int LAST = 779;

    private PnNet() {
    }

    public static boolean has(int kind) {
        return kind >= FIRST && kind <= LAST;
    }
}
