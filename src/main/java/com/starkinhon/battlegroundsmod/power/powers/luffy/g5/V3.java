// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import org.joml.Quaterniond;
import org.joml.Vector3d;

import net.minecraft.world.phys.Vec3;

// A vector that changes in place, with the same calls as the preview's (three.js): the Gear 5 moves were approved on the
// page (forja/luffy-g5-kit) and their sums are carried over line by line.
public final class V3 {
    public double x, y, z;

    public V3() {
    }

    public V3(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static V3 v(double x, double y, double z) {
        return new V3(x, y, z);
    }

    public static V3 of(Vec3 p) {
        return new V3(p.x, p.y, p.z);
    }

    public Vec3 mc() {
        return new Vec3(x, y, z);
    }

    public V3 clone() {
        return new V3(x, y, z);
    }

    public V3 set(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public V3 copy(V3 o) {
        return set(o.x, o.y, o.z);
    }

    public V3 y(double y) {
        this.y = y;
        return this;
    }

    public V3 add(V3 o) {
        return set(x + o.x, y + o.y, z + o.z);
    }

    public V3 add(double a, double b, double c) {
        return set(x + a, y + b, z + c);
    }

    public V3 sub(V3 o) {
        return set(x - o.x, y - o.y, z - o.z);
    }

    // this + o * k
    public V3 mais(V3 o, double k) {
        return set(x + o.x * k, y + o.y * k, z + o.z * k);
    }

    public V3 vezes(double k) {
        return set(x * k, y * k, z * k);
    }

    public V3 vezes(V3 o) {
        return set(x * o.x, y * o.y, z * o.z);
    }

    public V3 lerp(V3 o, double k) {
        return set(x + (o.x - x) * k, y + (o.y - y) * k, z + (o.z - z) * k);
    }

    public double dot(V3 o) {
        return x * o.x + y * o.y + z * o.z;
    }

    public V3 cross(V3 o) {
        return set(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x);
    }

    public double len2() {
        return x * x + y * y + z * z;
    }

    public double len() {
        return Math.sqrt(len2());
    }

    public double dist(V3 o) {
        double a = x - o.x, b = y - o.y, c = z - o.z;
        return Math.sqrt(a * a + b * b + c * c);
    }

    public V3 norm() {
        double l = len();
        return l < 1e-12 ? this : vezes(1 / l);
    }

    public V3 gira(V3 eixo, double a) {
        return gira(new Quaterniond().setAngleAxis(a, eixo.x, eixo.y, eixo.z));
    }

    public V3 gira(Quaterniond q) {
        Vector3d r = q.transform(new Vector3d(x, y, z));
        return set(r.x, r.y, r.z);
    }

    // about the vertical: +z goes to (sin a, 0, cos a)
    public V3 giraY(double a) {
        double c = Math.cos(a), s = Math.sin(a);
        return set(x * c + z * s, y, z * c - x * s);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ")";
    }
}
