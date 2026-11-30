// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

// Todo's own look, ported piece by piece from the approved preview (forja/todo-kit/todo-shinjuku.html, claps / afters /
// swapFx / makeMark / hitFx, and shinjuku-todo.js) after Stark's test on 2026-11-28: the swap effects were the old
// Todo's. SubNet kinds sent with SubNet.send, drawn by client/fx/TodoFx (the body copy by client/fx/TodoAfter). Range
// 660-679 (the second batch's 600-619 was full).
public final class TodoNet {
    public static final int FIRST = 660;
    // The clap (preview claps.add): a thin white ring in the world at pos (the palms), facing dir, tearing as it opens,
    // with white streaks out of its middle and the screen's shock ring. a 1 = big. b 1 = a fake clap (C): no ring, only a
    // small flash and a little shake.
    public static final int CLAP = 660;
    // A swap (preview swapFx.swap): a ring on the ground under pos and under pos + dir (the two places before the swap),
    // and a thin white line joining them 1.1 over them for 2 frames.
    public static final int SWAP = 661;
    // The body that left (preview afters.add): a copy of id's body in its pose at pos (where it stood), pale white and
    // blue, coming apart in slices of 1/14 of a block; dir is how it drifts (blocks a second).
    public static final int AFTER = 662;
    // The Hold Z's marker (preview makeMark): four white L brackets on the ground round id, a ticks (0 takes it off),
    // b its turn (1 or -1), c 1 = pulsing (the Shift+V's lock).
    public static final int MARK = 663;
    // A hit (preview hitFx): a flash at pos, the screen's shock ring, a shake. a 1 = big (one manga frame too). b more
    // shake (the preview's extra shake() calls). c: 1 speed lines, 2 red, 4 the flash's long version (the V: 0.3 s, 1.5).
    // 8 no flash, 16 no shock ring (the Shift+V's start).
    public static final int HIT = 664;
    // Only the screen's shock ring at pos (a its size, b the color 0xRRGGBB) and a shake (c).
    public static final int SHOCK = 665;
    // The V's contact in slow motion: id squashed (1 + 0.12 wide, 1 - 0.14 tall) over a ticks while the shake grows, then
    // let go at once.
    public static final int SQUASH = 666;
    public static final int LAST = 679;

    private TodoNet() {
    }

    public static boolean has(int kind) {
        return kind >= FIRST && kind <= LAST;
    }
}
