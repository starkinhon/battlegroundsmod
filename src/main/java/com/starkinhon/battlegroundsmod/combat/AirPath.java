// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// The way a blow of the air fight travels (combat/AirDuel; the approved page forja/combate-aereo-v2, jogo.js "caminho"):
// one continuous curve from wherever the attacker is to the spot where the fist or the foot touches the other's body,
// measured from the target, so it stays right while the target moves. Nobody jumps from one place to another. The server
// walks it for the souls, each client walks it for everyone it sees (client/AirDuelClient), the same sums on both.
public final class AirPath {
    // The blows. clip: the animation (animations/ar.<clip>.json, tools/poses/aereo); hit / free / end: ticks from its start
    // to the contact, to where the next blow may start and to its end; dist: blocks between the two bodies at the contact
    // (measured by the exporter: "exportar.js medidas"); front / up: where it comes from, seen from the target (up NaN: from
    // wherever it is); damage: before the soul's own multiplier.
    public enum Move {
        JAB("jab", 2, 4, 8, 1.24, 1, Double.NaN, 6, false),
        DIRETO("direto", 2, 4, 9, 1.26, 1, Double.NaN, 6, false),
        CORPO("corpo", 3, 5, 10, 1.02, 1, Double.NaN, 7, false),
        GIRATORIO("giratorio", 4, 6, 12, 0.94, 1, Double.NaN, 9, false),
        CHUTAO("chutao", 4, 8, 13, 0.86, 1, Double.NaN, 16, true),
        GANCHO("gancho", 4, 8, 13, 0.80, 1, -0.35, 14, true),
        MARTELO("martelo", 5, 9, 14, 2.0, 0.75, 1.15, 12, true),
        EMPURRA("empurra", 2, 5, 10, 1.20, 1, Double.NaN, 12, true),
        AGARRA("agarra", 3, 8, 12, 0.74, 1, 0.12, 4, false);

        public final String clip;
        public final int hit, free, end;
        public final double dist, front, up;
        public final float damage;
        public final boolean strong;

        Move(String clip, int hit, int free, int end, double dist, double front, double up, float damage, boolean strong) {
            this.clip = clip;
            this.hit = hit;
            this.free = free;
            this.end = end;
            this.dist = dist;
            this.front = front;
            this.up = up;
            this.damage = damage;
            this.strong = strong;
        }

        public String pose() {
            return "ar." + clip;
        }

        // the body's lean towards a target above or below is already in these clips
        public boolean leans() {
            return !Double.isNaN(up);
        }
    }

    public static final int AROUND = 1, RUSH = 2, RIGHT = 4;
    // blocks per second at most
    private static final double TOP = 95;

    public final Move move;
    public final int ticks;
    private final boolean around, rush;
    private final double sign, from;
    private final Vec3 dirFrom, dirTo, speed;

    // at, target: the feet of the two now; speed: how fast the attacker is going (blocks per second, carried on at first)
    public AirPath(Move move, int ticks, int flags, Vec3 at, Vec3 speed, Vec3 target, Vec3 facing) {
        this.move = move;
        this.ticks = Math.max(1, ticks);
        this.around = (flags & AROUND) != 0;
        this.rush = (flags & RUSH) != 0;
        this.sign = (flags & RIGHT) != 0 ? 1 : -1;
        this.speed = speed;
        Vec3 rel = at.subtract(target);
        this.from = rel.length();
        Vec3 flat = new Vec3(rel.x, 0, rel.z);
        if (flat.lengthSqr() < 0.01) {
            flat = new Vec3(-facing.x, 0, -facing.z);
        }
        flat = flat.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : flat.normalize();
        this.dirFrom = from < 1.0E-3 ? flat : rel.scale(1 / from);
        if (around) {
            dirTo = new Vec3(-flat.x, 0.1, -flat.z).normalize();
        } else if (move.leans()) {
            dirTo = new Vec3(flat.x * move.front, move.up, flat.z * move.front).normalize();
        } else {
            dirTo = new Vec3(dirFrom.x, Mth.clamp(dirFrom.y, -0.45, 0.45), dirFrom.z).normalize();
        }
    }

    private static double smooth(double u) {
        u = Mth.clamp(u, 0, 1);
        return u * u * (3 - 2 * u);
    }

    // Where the attacker is `tick` ticks into it, with the target's feet at `target`.
    public Vec3 at(double tick, Vec3 target) {
        double u = Mth.clamp(tick / ticks, 0, 1);
        double e = rush ? u * u * (2.2 - 1.2 * u) : smooth(Math.min(1, u * 1.02));
        double l = from + (move.dist - from) * e;
        if (around) {
            l = Math.max(l, move.dist + 1.6 * Math.sin(Math.PI * u));
        }
        Vec3 dir = turn(around ? smooth(u) : e);
        return target.add(dir.scale(l)).add(speed.scale(tick * 0.05 * (1 - u) * (1 - u) * 0.6));
    }

    // The next step from `now`, never faster than TOP.
    public Vec3 step(double tick, Vec3 now, Vec3 target) {
        Vec3 d = at(tick, target).subtract(now);
        double l = d.length();
        return l > TOP * 0.05 ? d.scale(TOP * 0.05 / l) : d;
    }

    // The direction from the target swings round to the side the blow comes from.
    private Vec3 turn(double u) {
        double an = Math.acos(Mth.clamp(dirFrom.dot(dirTo), -1, 1));
        if (an < 0.01) {
            return dirTo;
        }
        Vec3 axis = dirFrom.cross(dirTo);
        boolean wide = an > 2.4;
        if (axis.lengthSqr() < 0.02 || wide) {
            axis = new Vec3(0, sign, 0).add(dirFrom.scale(-dirFrom.y * sign * 0.5));
        }
        if (axis.lengthSqr() < 1.0E-4) {
            axis = new Vec3(1, 0, 0);
        }
        Vec3 r = rotate(dirFrom, axis.normalize(), an * u);
        return wide ? r.lerp(dirTo, smooth((u - 0.6) / 0.4)).normalize() : r;
    }

    private static Vec3 rotate(Vec3 v, Vec3 k, double a) {
        double c = Math.cos(a), s = Math.sin(a);
        return v.scale(c).add(k.cross(v).scale(s)).add(k.scale(k.dot(v) * (1 - c)));
    }

    // ------------------------------------------------------------------ the grab's spin

    // How far (radians) the two have turned `seconds` after the hands closed: from 2 to 15 rad/s in half a second (the
    // clips ar.gira and ar.preso turn by this same sum, exportar.js "giro").
    public static double spin(double seconds) {
        double a = Math.min(seconds, 0.5);
        return 2 * a + 13 * a * a + 15 * Math.max(0, seconds - 0.5);
    }

    public static double angle(float yRot) {
        double y = Math.toRadians(yRot);
        return Math.atan2(-Math.sin(y), Math.cos(y));
    }

    public static Vec3 heading(double angle) {
        return new Vec3(Math.sin(angle), 0, Math.cos(angle));
    }

    // Where whoever is held is `age` ticks in: the ankles in the hands of `holder` (their feet), the body straight out.
    public static Vec3 held(Vec3 holder, double start, double age, Vec3 from) {
        Vec3 at = holder.add(heading(start + spin(age / 20)).scale(0.846)).add(0, 0.68, 0);
        double k = smooth(age / 4);
        return from.lerp(at, k);
    }
}
