// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.movement;

// Movement state for any fighter (players and bosses). Not saved. Times are level game times, so nothing has to
// count down each tick.
public class MovementData {
    public final long[] readyAt = new long[Movement.Kind.values().length];
    // The air jump was spent and comes back on landing.
    public boolean airJumpUsed = false;
    // When the last move started: landing checks wait a few ticks so the take-off tick doesn't count as landing.
    public long lastMoveAt = Long.MIN_VALUE / 2;
    // When the teleport to the target (double tap of the sprint key) is ready again.
    public long teleportReadyAt = 0;
    // When the "teleport locked" warning may show again (players before 5 challenges of the book).
    public long teleportLockedWarnAt = 0;
    // Flat direction of the last dash on the ground while its dust trail runs (server), else null.
    public net.minecraft.world.phys.Vec3 trailDir;
    // The charged super jump (SuperJump): when a new charge may start, when the last one went, whether it is still in
    // the air (no fall damage until it lands) and the highest Y it reached (the landing's impact). Server, and the
    // cooldown on the client too.
    public long superJumpReadyAt = 0;
    public long superJumpAt = Long.MIN_VALUE / 2;
    public boolean superJumpAirborne = false;
    public double superJumpPeak = 0;
    // Server: already landed, but the fall itself may still arrive until this game time (SuperJump.ignoresFall).
    public long superJumpFallUntil = -1;
    // The shaft the super jump tears through the ceiling (server): the Y it is aimed at and the next layer to carve.
    public double superJumpTop = 0;
    public int superJumpCarved = Integer.MAX_VALUE;
    // Where the jump left from and its launch speed: the server follows the body's flight from these, a little ahead of
    // the positions the client sends, so the shaft is open before the body gets there.
    public double superJumpBase = 0;
    public double superJumpV0 = 0;
}
