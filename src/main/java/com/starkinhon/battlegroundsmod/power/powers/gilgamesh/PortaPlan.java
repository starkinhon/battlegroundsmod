// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.world.phys.Vec3;

// Where every portal and weapon of the Porta dos Deuses is and when it moves (preview src/77porta.js, SCENES.porta), drawn
// from a seed: the server and each client build the same plan, so one message starts 2000 portals and 2900 weapons and
// what hits on the screen is what digs and hurts. Times are seconds from the key.
public final class PortaPlan {
    public static final int GATES = 2000;
    private static final int MOST = GATES + 1000;
    // the rain, the hand that closes
    public static final double R0 = 5.98, R1 = 10.1, V0 = 10.45;
    public static final double LIFT = .38, LIFT_TIME = 1.35, SEAL = 1.78, PORTALS = 3.15, SEAL_SHRINK = 11.3, GATE = 12.85, SWORD = 13, SWORD_FALL = 14.15;
    // how high the seal is over the target
    public static final double EYE = 165;
    public static final double SWORD_LONG = 100, SWORD_SPEED = 330, SWORD_OUT = .5;
    public static final int[] CROWN = {4, 2, 6, 3, 9, 5, 1, 11};
    public static final double CROWN_R = 31, CROWN_FROM = 175, CROWN_SPEED = 420, CROWN_OUT = .9;
    // how long the giant ones stay, and how long going to dust takes
    public static final double DUST = 21, DUST_TIME = 1.3;
    public static final double[] LIGHTNING = {10.9, 11.5, 11.95, 12.5};

    public static final class Gate {
        public Vec3 p, d;
        public float size, seed, q;
        public double born, close = 1e9;
        public int i;
    }

    public static final class Weapon {
        public Gate g;
        public int type;
        public float L, frac, roll, q, turn, speed, trail;
        // emerges, is let go (99: never), leaves for the seal and how long that takes
        public double e0, f, v0, vd;
        public boolean last, big;
        // where it falls, seen from the target (y: the ground there)
        public double x, z;

        // When its point reaches the ground at y.
        public double lands(Vec3 c, double y) {
            return f + (new Vec3(c.x + x, y, c.z + z).distanceTo(g.p) - L * frac) / speed;
        }
    }

    public record Pillar(int type, float length, double angle, double fire) {
        public Vec3 spot(Vec3 c) {
            return new Vec3(c.x + Math.cos(angle) * CROWN_R, c.y, c.z + Math.sin(angle) * CROWN_R);
        }

        // the way it falls: leaning out
        public Vec3 way() {
            return new Vec3(-Math.cos(angle) * .16, -1, -Math.sin(angle) * .16).normalize();
        }
    }

    public final Vec3 foot, fw, c, eye;
    public final double height;
    public final List<Gate> gates = new ArrayList<>();
    public final List<Weapon> weapons = new ArrayList<>();
    public final List<Pillar> crown = new ArrayList<>();
    private final Random rnd;

    // foot: the ground under him; fw: where he looks; c: the ground at the middle of the rain; height: how high he hangs.
    public PortaPlan(Vec3 foot, Vec3 fw, Vec3 c, double height, int seed) {
        this.foot = foot;
        this.fw = fw;
        this.c = c;
        this.height = height;
        this.eye = c.add(0, EYE, 0);
        this.rnd = new Random(seed * 7919L + 11);
        gates();
        rain();
        big();
        for (int i = 0; i < CROWN.length; i++) {
            crown.add(new Pillar(CROWN[i], (float) rr(44, 56), (i * 3 % 8) / 8.0 * Math.PI * 2 + .2, 14.75 + 1.25 * Math.pow(i / 7.0, .72)));
        }
    }

    private double rr(double a, double b) {
        return a + rnd.nextDouble() * (b - a);
    }

    public Vec3 w(double f, double s, double h) {
        return new Vec3(foot.x + fw.x * f - fw.z * s, foot.y + h, foot.z + fw.z * f + fw.x * s);
    }

    // They sprout from the King outward, in a shell behind him.
    private void gates() {
        for (int j = 1; gates.size() < GATES && j < GATES * 3; j++) {
            double q = Math.sqrt((j + 6) / (GATES * 1.62)), a = j * 2.39996 + rr(-.08, .08), s = Math.cos(a) * q * 104, h = height + 2 + Math.sin(a) * q * 82;
            double f = -13 - 10 * q + Math.pow(Math.abs(s) / 104, 2) * 44 + Math.pow(Math.max(0, h - height) / 82, 2) * 26 + rr(-3, 3);
            double size = (1.15 + 1.1 * q) * (rnd.nextDouble() < .12 ? rr(1.5, 2.1) : rr(.65, 1.25)), late = rr(0, .22), seed = rnd.nextDouble(), shut = rnd.nextDouble();
            if (h < 3 || Math.hypot(s, h - height - 1) < 4.5) {
                continue;
            }
            Gate g = new Gate();
            g.p = w(f, s, h);
            g.d = c.add(0, 4, 0).subtract(g.p).normalize();
            g.size = (float) size;
            g.q = (float) q;
            g.born = PORTALS + 1.75 * Math.pow(q, .9) + late;
            g.close = V0 + .2 + shut * .7;
            g.seed = (float) seed;
            g.i = gates.size();
            gates.add(g);
        }
    }

    private Weapon weapon(Gate g, double e0, double f, boolean last) {
        Weapon w = new Weapon();
        double a = rr(0, Math.PI * 2), r = 46 * Math.pow(rnd.nextDouble(), .62);
        w.g = g;
        w.type = rnd.nextInt(20);
        w.L = (float) (rr(2.6, 4.6) * (.75 + g.size * .22));
        w.e0 = e0;
        w.f = f;
        w.last = last;
        w.speed = (float) rr(95, 150);
        w.trail = (float) rr(6, 20);
        w.x = Math.cos(a) * r;
        w.z = Math.sin(a) * r;
        w.roll = (float) rr(0, 6.28);
        w.frac = (float) rr(.4, .75);
        w.q = rnd.nextFloat();
        w.turn = (float) rr(7.2, 9.4);
        w.v0 = V0 + .9 * rnd.nextDouble() * rnd.nextDouble() + .25 * rnd.nextDouble();
        w.vd = rr(1.25, 1.9);
        weapons.add(w);
        return w;
    }

    private void rain() {
        for (int i = 0; i < gates.size(); i++) {
            Gate g = gates.get(i);
            double k = rnd.nextDouble(), f = k < .72 ? R0 + g.q * .55 + rnd.nextDouble() * .5 + (R1 - R0 - 1) * Math.pow(rnd.nextDouble(), 1.1) * (k < .1 ? 0 : 1) : 99;
            double e0 = g.born + rr(.35, .9);
            boolean two = f < R1 - 1.3 && weapons.size() < MOST - GATES + i - 2 && rnd.nextDouble() < .85;
            weapon(g, e0, f, !two && rnd.nextDouble() < .4);
            if (two) {
                weapon(g, f + rr(.25, .5), Math.min(R1, f + rr(.9, 1.8)), false);
            }
        }
    }

    // The ones as big as a man or a tree, one every 87 ms.
    private void big() {
        for (int i = 0; i < 44; i++) {
            Gate g = gates.get((int) (rnd.nextDouble() * gates.size() * .5));
            double f = R0 + .3 + i * .087, a = rr(0, 6.28), r = 40 * Math.sqrt(rnd.nextDouble()), size = rr(1.6, 3.4);
            Weapon w = weapon(g, f - .02, f, false);
            w.big = true;
            w.type = i % 20;
            w.L = (float) (Arsenal.LENGTH[w.type] * size);
            w.frac = .9f;
            w.speed = (float) rr(95, 125);
            w.x = Math.cos(a) * r;
            w.z = Math.sin(a) * r;
            w.turn = 8;
            w.v0 = V0 + rnd.nextDouble() * .7;
            w.vd = 1.75;
        }
    }
}
