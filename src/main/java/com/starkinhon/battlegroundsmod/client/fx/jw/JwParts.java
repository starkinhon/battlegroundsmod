// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Quaternionf;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// The small things of Jinwoo's moves, in the world: curls of black smoke lit blue from inside, soft dust, chips of the
// ground and blood. Same motion as the preview's (45somb.js, 1base.js).
final class JwParts {
    static final Random RND = new Random();

    private static final class Wisp {
        double x, y, z;
        float vx, vy, vz, s, life, t, hot, seed;
        int lord;
        Vec3 to;
        float sp;
    }

    private static final class Dust {
        double x, y, z;
        float vx, vy, vz, s, life, t, r, g, b, a, grow, rise, attS, sw;
        Vec3 to;
    }

    private static final class Chunk {
        double x, y, z;
        float vx, vy, vz, s, life, t, rx, ry, rz, wx, wy, wz, u0, v0, u1, v1, r, g, b;
        boolean rest;
    }

    private static final int WISPS = 1500, DUSTS = 2600, CHUNKS = 900;
    private static final List<Wisp> W = new ArrayList<>();
    private static final List<Dust> D = new ArrayList<>();
    private static final List<Chunk> C = new ArrayList<>();
    private static int seeds;
    // whose shadow throws out what is made now (-1: nobody's): under the Decree it is violet
    static int lord = -1;

    private static final JwGl.Mat DUST = JwGl.make("""
            in vec4 aP, aV; out vec4 vC; out vec2 vU; out float vZ;
            void main(){ vU = position.xy * 2.; vC = aV; vec4 c = viewMatrix * vec4(aP.xyz, 1.); vZ = -c.z; c.xy += position.xy * aP.w; gl_Position = projectionMatrix * c; }
            """, """
            uniform sampler2D uDepth; uniform vec2 uRes; uniform float uNear, uFar; in vec4 vC; in vec2 vU; in float vZ;
            void main(){ float d = length(vU); if (d > 1.) discard; float zb = texture2D(uDepth, gl_FragCoord.xy / uRes).x, z = uNear * uFar / (uFar - zb * (uFar - uNear));
              float a = (1. - d * d) * vC.a * clamp((z - vZ) / .4, 0., 1.) * smoothstep(.3, 1.4, vZ); fragColor = vec4(vC.rgb * (.82 + .12 * vU.y), a); }
            """, 3, 2);
    private static final JwGl.Mat CHUNK = JwGl.make("""
            uniform sampler2D uLm; in vec4 aP, aQ, aU, aT, aL; out vec2 vU; out vec3 vT, vL; out float vS;
            vec3 rot(vec3 v){ return v + 2. * cross(aQ.xyz, cross(aQ.xyz, v) + aQ.w * v); }
            void main(){ vec3 n = rot(normal); vec3 q = n * n;
              // the game's own light for that place, and its own shading of a block's sides
              float f = q.x * .6 + q.z * .8 + q.y * (n.y > 0. ? 1. : .5); vL = textureLod(uLm, (vec2(aL.w, aT.w) + .5) / 16., 0.).rgb * f + aL.rgb * (.55 + .45 * f); vU = mix(aU.xy, aU.zw, uv); vS = aU.x; vT = aT.rgb; gl_Position = projectionMatrix * viewMatrix * vec4(rot(position) * aP.w + aP.xyz, 1.); }
            """, """
            uniform sampler2D uTex; in vec2 vU; in vec3 vT, vL; in float vS;
            void main(){ vec3 c = vS < 0. ? vec3(1.) : texture2D(uTex, vU).rgb; fragColor = vec4(c * vT * vL, 1.); }
            """, 0, 0, "uTex", -1, 1, "uLm", -1, 1);
    private static final JwGl.Mat SPOT = JwGl.make("""
            in vec4 aP, aV; out vec4 vC; out vec2 vU;
            void main(){ vU = position.xz * 2.; vC = aV; gl_Position = projectionMatrix * viewMatrix * vec4(position * aP.w + aP.xyz, 1.); }
            """, """
            in vec4 vC; in vec2 vU;
            void main(){ float d = 1. - dot(vU, vU); if (d <= 0.) discard; fragColor = vec4(vC.rgb, vC.a * d); }
            """, 3, 2);
    private static JwGl.Geo quad, box, spot;

    private JwParts() {
    }

    static float rr(double a, double b) {
        return (float) (a + RND.nextDouble() * (b - a));
    }

    static void wisp(Vec3 p, Vec3 v, float size, float life, float hot, Vec3 to, float speed) {
        if (W.size() >= WISPS) {
            W.remove(0);
        }
        Wisp w = new Wisp();
        w.x = p.x;
        w.y = p.y;
        w.z = p.z;
        w.vx = (float) v.x;
        w.vy = (float) v.y;
        w.vz = (float) v.z;
        w.s = size;
        w.life = life;
        w.hot = hot;
        w.seed = seeds++ * 7.31f % 60;
        w.to = to;
        w.sp = speed;
        w.lord = lord;
        W.add(w);
    }

    static void wisp(Vec3 p, Vec3 v, float size, float life, float hot) {
        wisp(p, v, size, life, hot, null, 0);
    }

    static void dust(Vec3 p, Vec3 v, float size, float life, float r, float g, float b, float a, float grow, float rise, Vec3 to, float attS, float sw) {
        if (D.size() >= DUSTS) {
            D.remove(0);
        }
        Dust d = new Dust();
        d.x = p.x;
        d.y = p.y;
        d.z = p.z;
        d.vx = (float) v.x;
        d.vy = (float) v.y;
        d.vz = (float) v.z;
        d.s = size;
        d.life = life;
        d.r = r;
        d.g = g;
        d.b = b;
        d.a = a;
        d.grow = grow;
        d.rise = rise;
        d.to = to;
        d.attS = attS;
        d.sw = sw;
        float glow = Math.max(r, b);
        if (lord >= 0 && glow > .5f && Math.abs(r - b) > glow * .4f && JwDominio.violet(lord)) {
            // a spark, blue or red, and not the ground's own dust
            d.r = glow * .62f;
            d.g = glow * .18f;
            d.b = glow;
        }
        D.add(d);
    }

    static void dust(Vec3 p, Vec3 v, float size, float life, int color, float a) {
        dust(p, v, size, life, (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, a, 1.8f, .4f, null, 0, 0);
    }

    // A chip of what the ground is made of right there, or a drop of blood.
    static void chunk(ClientLevel level, Vec3 p, Vec3 v, float size, float life, boolean blood) {
        if (C.size() >= CHUNKS) {
            return;
        }
        Chunk c = new Chunk();
        c.x = p.x;
        c.y = p.y;
        c.z = p.z;
        c.vx = (float) v.x;
        c.vy = (float) v.y;
        c.vz = (float) v.z;
        c.s = size;
        c.life = life;
        c.rx = rr(0, 6);
        c.ry = rr(0, 6);
        c.rz = rr(0, 6);
        c.wx = rr(-8, 8);
        c.wy = rr(-8, 8);
        c.wz = rr(-8, 8);
        float k = rr(.85, 1.1);
        if (blood) {
            c.u0 = -1;
            c.r = .557f * k;
            c.g = .043f * k;
            c.b = .078f * k;
        } else {
            int x = Mth.floor(p.x), z = Mth.floor(p.z);
            BlockPos at = new BlockPos(x, Mth.floor(p.y), z);
            BlockState s = level.getBlockState(at);
            for (int i = 0; i < 5 && s.getCollisionShape(level, at).isEmpty(); i++) {
                at = at.below();
                s = level.getBlockState(at);
            }
            if (s.isAir() || !s.getFluidState().isEmpty()) {
                return;
            }
            TextureAtlasSprite t = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(s);
            float q = rr(0, .75);
            c.u0 = Mth.lerp(q, t.getU0(), t.getU1());
            c.u1 = Mth.lerp(q + .25f, t.getU0(), t.getU1());
            c.v0 = Mth.lerp(q, t.getV0(), t.getV1());
            c.v1 = Mth.lerp(q + .25f, t.getV0(), t.getV1());
            c.r = c.g = c.b = k;
        }
        C.add(c);
    }

    static void blood(ClientLevel level, Vec3 p, Vec3 dir, int n) {
        for (int i = 0; i < n; i++) {
            chunk(level, p, new Vec3(dir.x * rr(2, 9) + rr(-3, 3), dir.y * rr(2, 7) + rr(1, 6), dir.z * rr(2, 9) + rr(-3, 3)), rr(.08, .16), rr(.9, 1.8), true);
        }
    }

    static boolean active() {
        return !W.isEmpty() || !D.isEmpty() || !C.isEmpty();
    }

    static void clear() {
        W.clear();
        D.clear();
        C.clear();
    }

    static float light(ClientLevel level, double x, double y, double z) {
        BlockPos p = BlockPos.containing(x, y + .3, z);
        float sky = level.getBrightness(LightLayer.SKY, p) * level.getSkyDarken(1), block = level.getBrightness(LightLayer.BLOCK, p);
        return .16f + .84f * (float) Math.pow(Math.max(sky, block) / 15f, 1.3);
    }

    static void step(ClientLevel level, float dt, float T) {
        W.removeIf(w -> (w.t += dt) >= w.life);
        for (Wisp w : W) {
            if (w.to != null) {
                float dx = (float) (w.to.x - w.x), dy = (float) (w.to.y - w.y), dz = (float) (w.to.z - w.z), L = Mth.sqrt(dx * dx + dy * dy + dz * dz) + .01f;
                float k = Math.min(1, dt * 5), q = w.sp / L;
                w.vx += (dx * q - w.vx) * k;
                w.vy += (dy * q - w.vy) * k;
                w.vz += (dz * q - w.vz) * k;
                if (L < .5f) {
                    w.t = Math.max(w.t, w.life * .8f);
                }
            } else {
                float f = .55f, x = (float) (w.x % 1024), y = (float) w.y, z = (float) (w.z % 1024), k = 1 - 1.3f * dt;
                w.vx = (w.vx + (Mth.sin(y * f * 1.7f + T * 1.3f) + Mth.cos(z * f * 1.3f + T)) * dt * 1.5f) * k;
                w.vy = (w.vy + .4f * Mth.sin(x * f * 1.5f + z * f + T * 1.1f) * dt * 1.5f) * k + .75f * dt;
                w.vz = (w.vz + (Mth.sin(x * f * 1.6f - T * 1.2f) + Mth.cos(y * f * 1.9f + T * .7f)) * dt * 1.5f) * k;
            }
            w.x += w.vx * dt;
            w.y += w.vy * dt;
            w.z += w.vz * dt;
        }
        D.removeIf(d -> (d.t += dt) >= d.life);
        for (Dust d : D) {
            if (d.to != null) {
                float dx = (float) (d.to.x - d.x), dy = (float) (d.to.y - d.y), dz = (float) (d.to.z - d.z), L = Mth.sqrt(dx * dx + dy * dy + dz * dz) + .01f;
                dx /= L;
                dy /= L;
                dz /= L;
                float sp = d.attS * Math.min(1, L / 2), k = Math.min(1, dt * 4);
                d.vx += (dx * sp - dz * d.sw - d.vx) * k;
                d.vy += (dy * sp - d.vy) * k;
                d.vz += (dz * sp + dx * d.sw - d.vz) * k;
                if (L < .4f) {
                    d.t = d.life;
                }
            }
            d.x += d.vx * dt;
            d.y += d.vy * dt;
            d.z += d.vz * dt;
            if (d.to == null) {
                float k = 1 - 1.6f * dt;
                d.vx *= k;
                d.vy = d.vy * k + d.rise * dt;
                d.vz *= k;
            }
        }
        C.removeIf(c -> (c.t += dt) >= c.life);
        for (Chunk c : C) {
            if (c.rest) {
                continue;
            }
            c.vy -= 30 * dt;
            float k = 1 - .15f * dt;
            c.vx *= k;
            c.vy *= k;
            c.vz *= k;
            c.x += c.vx * dt;
            c.y += c.vy * dt;
            c.z += c.vz * dt;
            c.rx += c.wx * dt;
            c.ry += c.wy * dt;
            c.rz += c.wz * dt;
            if (c.vy < 0) {
                double g = floor(level, c.x, c.y, c.z);
                if (c.y - c.s * .5 < g && g - c.y < 1.2) {
                    c.y = g + c.s * .5;
                    c.vy *= -.28f;
                    c.vx *= .55f;
                    c.vz *= .55f;
                    c.wx *= .5f;
                    c.wy *= .5f;
                    c.wz *= .5f;
                    if (Math.abs(c.vy) < 1.5f && c.vx * c.vx + c.vz * c.vz < 4) {
                        c.rest = true;
                        c.rx = Math.round(c.rx / 1.5708f) * 1.5708f;
                        c.rz = Math.round(c.rz / 1.5708f) * 1.5708f;
                    }
                }
            }
        }
    }

    // The top of whatever is at a place (or right under it); far below when there is nothing.
    static double floor(ClientLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y + .2), Mth.floor(z));
        for (int i = 0; i < 2; i++) {
            var shape = level.getBlockState(at).getCollisionShape(level, at);
            if (!shape.isEmpty()) {
                return at.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
            }
            at.move(0, -1, 0);
        }
        return -1e9;
    }

    static double groundY(ClientLevel level, double x, double z) {
        return BnFx.topY(level, Mth.floor(x), Mth.floor(z));
    }

    static void warm() {
        meshes();
    }

    private static void meshes() {
        if (quad != null) {
            return;
        }
        quad = JwGl.mesh(new int[] {0, 1, 2, 0, 2, 3}, JwGl.attr("position", 3, false, new float[] {-.5f, -.5f, 0, .5f, -.5f, 0, .5f, .5f, 0, -.5f, .5f, 0}),
                JwGl.attr("aP", 4, true, null), JwGl.attr("aV", 4, true, null));
        float[] p = new float[72], n = new float[72], u = new float[48];
        int[] ix = new int[36];
        for (int f = 0; f < 6; f++) {
            int ax = f >> 1, s = (f & 1) * 2 - 1, b = (ax + 1) % 3, c = (ax + 2) % 3;
            for (int i = 0; i < 4; i++) {
                int o = (f * 4 + i) * 3;
                float e = i == 0 || i == 3 ? -.5f : .5f, h = i < 2 ? -.5f : .5f;
                p[o + ax] = s * .5f;
                p[o + b] = e * s;
                p[o + c] = h;
                n[o + ax] = s;
                u[(f * 4 + i) * 2] = e + .5f;
                u[(f * 4 + i) * 2 + 1] = h + .5f;
            }
            int v = f * 4;
            System.arraycopy(new int[] {v, v + 1, v + 2, v, v + 2, v + 3}, 0, ix, f * 6, 6);
        }
        box = JwGl.mesh(ix, JwGl.attr("position", 3, false, p), JwGl.attr("normal", 3, false, n), JwGl.attr("uv", 2, false, u), JwGl.attr("aP", 4, true, null),
                JwGl.attr("aQ", 4, true, null), JwGl.attr("aU", 4, true, null), JwGl.attr("aT", 4, true, null), JwGl.attr("aL", 4, true, null));
        spot = JwGl.mesh(new int[] {0, 1, 2, 0, 2, 3}, JwGl.attr("position", 3, false, new float[] {-.5f, 0, .5f, .5f, 0, .5f, .5f, 0, -.5f, -.5f, 0, -.5f}),
                JwGl.attr("aP", 4, true, null), JwGl.attr("aV", 4, true, null));
    }

    static void draw(ClientLevel level) {
        meshes();
        JwGl.Scene o = JwGl.WORLD;
        java.util.Map<JwGl.Scene, List<Wisp>> by = new java.util.LinkedHashMap<>();
        for (Wisp w : W) {
            by.computeIfAbsent(JwDominio.scene(w.lord), k -> new ArrayList<>()).add(w);
        }
        for (var e : by.entrySet()) {
            List<Wisp> W = e.getValue();
            int n = W.size();
            float[] a = new float[n * 4], v = new float[n * 4], c = new float[n * 2];
            for (int i = 0; i < n; i++) {
                Wisp w = W.get(i);
                put(a, i * 4, (float) (w.x - o.x), (float) (w.y - o.y), (float) (w.z - o.z), w.s);
                put(v, i * 4, w.vx, w.vy, w.vz, w.t / w.life);
                c[i * 2] = w.hot;
                c[i * 2 + 1] = w.seed;
            }
            JwGl.Draw d = JwGl.add("fiapo", e.getKey());
            d.live = new float[][] {a, v, c};
            d.count = n;
        }
        if (!D.isEmpty()) {
            int n = D.size();
            float[] a = new float[n * 4], v = new float[n * 4];
            for (int i = 0; i < n; i++) {
                Dust d = D.get(i);
                float k = d.t / d.life, q = 1 - (1 - k) * (1 - k);
                put(a, i * 4, (float) (d.x - o.x), (float) (d.y - o.y), (float) (d.z - o.z), d.s * (1 + d.grow * q) * 1.15f);
                float l = d.b > .8f && d.b > d.r * 1.3f ? 1 : (i & 3) == 0 || n < 200 ? light(level, d.x, d.y, d.z) : v[Math.max(0, i - 1) * 4] / Math.max(.01f, D.get(Math.max(0, i - 1)).r);
                put(v, i * 4, d.r * l, d.g * l, d.b * l, d.a * Math.min(1, k * 10) * (1 - k) * (1 - k));
            }
            JwGl.Draw d = JwGl.add(DUST, quad, o, 30);
            d.live = new float[][] {a, v};
            d.count = n;
            d.glow = 0;
        }
        if (!C.isEmpty()) {
            int n = C.size();
            float[] a = new float[n * 4], q = new float[n * 4], u = new float[n * 4], t = new float[n * 4], l = new float[n * 4], sp = new float[n * 4], sv = new float[n * 4], glow = new float[3];
            float lamps = JwLamps.amount();
            int shadows = 0;
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
            Quaternionf r = new Quaternionf();
            for (int i = 0; i < n; i++) {
                Chunk c = C.get(i);
                put(a, i * 4, (float) (c.x - o.x), (float) (c.y - o.y), (float) (c.z - o.z), c.s * Mth.clamp((c.life - c.t) / .6f, 0, 1));
                r.rotationXYZ(c.rx, c.ry, c.rz);
                put(q, i * 4, r.x, r.y, r.z, r.w);
                put(u, i * 4, c.u0, c.v0, c.u1, c.v1);
                put(t, i * 4, c.r, c.g, c.b, level.getBrightness(LightLayer.SKY, at.set(Mth.floor(c.x), Mth.floor(c.y + .3), Mth.floor(c.z))));
                JwLamps.on(c.x, c.y, c.z, lamps, glow);
                put(l, i * 4, glow[0], glow[1], glow[2], level.getBrightness(LightLayer.BLOCK, at));
                // its shadow on the ground, softer the higher it is
                double g = c.u0 < 0 || c.s < .1f ? -1e9 : floor(level, c.x, c.y, c.z);
                float h = (float) (c.y - g);
                if (h < 2.2f) {
                    put(sp, shadows * 4, (float) (c.x - o.x), (float) (g + .015 - o.y), (float) (c.z - o.z), a[i * 4 + 3] * (2 + h * .5f));
                    put(sv, shadows++ * 4, 0, 0, 0, .5f * (1 - h / 2.2f));
                }
            }
            JwGl.Draw d = JwGl.add(CHUNK, box, o, 0);
            d.live = new float[][] {a, q, u, t, l};
            d.count = n;
            d.glow = 0;
            d.set("uTex", -Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getId());
            var lm = Minecraft.getInstance().gameRenderer.lightTexture();
            lm.turnOnLightLayer();
            d.set("uLm", -com.mojang.blaze3d.systems.RenderSystem.getShaderTexture(2));
            lm.turnOffLightLayer();
            if (shadows > 0) {
                JwGl.Draw e = JwGl.add(SPOT, spot, o, 1);
                e.live = new float[][] {sp, sv};
                e.count = shadows;
                e.glow = 0;
            }
        }
    }

    private static void put(float[] a, int i, float x, float y, float z, float w) {
        a[i] = x;
        a[i + 1] = y;
        a[i + 2] = z;
        a[i + 3] = w;
    }
}
