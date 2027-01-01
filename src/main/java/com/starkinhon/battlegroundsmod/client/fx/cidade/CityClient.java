// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.cidade;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;

import com.google.gson.JsonArray;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.compat.IrisCompat;
import com.starkinhon.battlegroundsmod.npc.Pedestre;
import com.starkinhon.battlegroundsmod.world.CityLife;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

// What moves and shines in the new Shibuya (world/ShibuyaCity), as in the preview Stark approved on 2026-12-31 (tools/mundo/shibuya): the
// 8800 signs and screens, the wires, the cars, the trains, the traffic lights and the crowd of ~1800. Nothing of it is a block entity or an
// entity: the signs are one draw, each kind of car one, each look of the crowd one ("tem mt gente, isso n vai lagar?").
// - A sign shows only with its chunk here and its wall standing (seen again when a block changes); the same for wires, lights and parked cars.
// - Those of the crowd that the server made real (npc/CityCrowd) aren't drawn here; a fight makes the drawn ones run too.
// - On a slow computer the crowd thins out by itself, and comes back when there is room for it.
public final class CityClient {
    private static final int CHUNKS = 21, WIRE = 8;
    private static ShaderInstance signShader, boxShader, personShader, thingShader;
    private static boolean broken;

    // ---- the city here
    private static BlockPos at;
    private static String name = CityLife.SHIBUYA;
    private static CityLife life;
    private static ClientLevel lastLevel;
    private static double[][] panels, wires, signals;
    private static List<double[]> parked = List.of();
    private static final Map<Long, List<Integer>> PANELS_IN = new HashMap<>();
    private static CityMesh signs, lines;
    private static DynamicTexture posters;
    private static final Set<Long> LOADED = new HashSet<>();
    // the same by every chunk its wall may be in: a screen is wider than a chunk, and its wall can be in the next one
    private static final Map<Long, List<Integer>> WALLS_IN = new HashMap<>();
    private static final Set<Integer> LOOK_AGAIN = new HashSet<>();
    private static boolean[] signalOn, parkedOn;
    private static float[][] signalLight, parkedLight;
    private static long clock;

    // ---- the crowd here
    private static float[] block, sky;
    private static byte[] ground;
    private static long[] seen, missing;
    private static final Set<Integer> REAL = new HashSet<>();
    private static final Map<Integer, Runner> RUNNERS = new HashMap<>();
    // the part of the crowd drawn; SOULS_GENTE in the environment holds it at a number (the FPS tests)
    private static final String HELD = System.getenv("SOULS_GENTE");
    private static float share = HELD == null ? 1 : Float.parseFloat(HELD);
    private static int drawn;
    private static long trainBroken;

    // One of the drawn crowd running from a fight.
    private static final class Runner {
        double x, y, z, bx, by, bz, fx, fz;
        int left, stuck;
        double stride;
    }

    private CityClient() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CityClient::onTick);
        NeoForge.EVENT_BUS.addListener(CityClient::onRender);
    }

    public static void shaders(RegisterShadersEvent event) {
        try {
            for (int i = 0; i < 4; i++) {
                int k = i;
                String name = List.of("souls_city_sign", "souls_city_box", "souls_city_person", "souls_city_thing").get(i);
                event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, name),
                        DefaultVertexFormat.POSITION), s -> {
                            if (k == 0) {
                                signShader = s;
                            } else if (k == 1) {
                                boxShader = s;
                            } else if (k == 3) {
                                thingShader = s;
                            } else {
                                personShader = s;
                            }
                        });
            }
        } catch (IOException | RuntimeException e) {
            BattlegroundsMod.LOGGER.error("Could not load the new Shibuya's shaders", e);
        }
    }

    // ---------------------------------------------------------------- from the server
    public static void at(BlockPos pos, String place) {
        if (pos != null && pos.equals(at) && place.equals(name)) {
            return;
        }
        at = pos;
        if (pos != null) {
            name = place;
        }
        if (pos != null) {
            BattlegroundsMod.LOGGER.info("[lugar] {} em {} {} {}", place, pos.getX(), pos.getY(), pos.getZ());
        }
        forget();
    }

    public static void fright(BlockPos pos) {
        if (at == null || life == null || !life.name.equals(name)) {
            return;
        }
        double t = Minecraft.getInstance().level.getGameTime() / 20.0, x = pos.getX() + 0.5 - at.getX(), y = pos.getY() - at.getY(), z = pos.getZ() + 0.5 - at.getZ();
        CityLife.Spot s = new CityLife.Spot();
        for (int i = 0; i < life.count && RUNNERS.size() < 160; i++) {
            if (missing[i] > clock || REAL.contains(i) || RUNNERS.containsKey(i) || hiddenByShare(i)) {
                continue;
            }
            life.at(i, t, s);
            double dx = s.x - x, dz = s.z - z, d = Math.hypot(dx, dz);
            if (d > 34 || Math.abs(s.y - y) > 14) {
                continue;
            }
            Runner r = new Runner();
            r.x = r.bx = s.x;
            r.y = r.by = s.y;
            r.z = r.bz = s.z;
            double turn = (Math.random() - 0.5) * 0.9, nx = dx / Math.max(d, 0.1), nz = dz / Math.max(d, 0.1);
            r.fx = nx * Math.cos(turn) - nz * Math.sin(turn);
            r.fz = nx * Math.sin(turn) + nz * Math.cos(turn);
            r.left = 200 + (int) (Math.random() * 80);
            RUNNERS.put(i, r);
        }
    }

    // The new city is here: the older Shibuya's own air (ShibuyaAirFx) leaves the signs, the metro and the cars to this.
    public static boolean here() {
        return shibuya();
    }

    private static boolean shibuya() {
        return at != null && name.equals(CityLife.SHIBUYA);
    }

    // In the hall under the scramble or by the tracks below it: no sky, no smog.
    public static boolean below(Vec3 eye) {
        if (!shibuya() || eye.y > at.getY() - 2.5) {
            return false;
        }
        double x = Math.abs(eye.x - at.getX()), z = Math.abs(eye.z - at.getZ());
        return x < 38 && z < 38 && eye.y > at.getY() - 9 || x < 330 && z < 18 && eye.y > at.getY() - 23;
    }

    private static void forget() {
        LOADED.clear();
        LOOK_AGAIN.clear();
        REAL.clear();
        RUNNERS.clear();
        trainBroken = 0;
        if (signs != null) {
            java.util.Arrays.fill(signs.data, 0);
            signs.changed();
            java.util.Arrays.fill(lines.data, 0);
            lines.changed();
            java.util.Arrays.fill(signalOn, false);
            java.util.Arrays.fill(parkedOn, false);
        }
        if (missing != null) {
            java.util.Arrays.fill(missing, 0);
            java.util.Arrays.fill(seen, 0);
        }
    }

    // ---------------------------------------------------------------- the city's things, once
    private static void build() {
        if (signs != null) {
            signs.close();
            lines.close();
            CityClient.posters.close();
        }
        life = CityLife.of(name);
        CityFolk.use(life);
        CityThings.build(life);
        JsonArray p = list("paineis"), sheet = list("placas"), w = list("fios");
        int n = p.size();
        panels = numbers(p);
        double[][] posters = numbers(sheet);
        float[] v = new float[n * 12 * 9];
        int at = 0;
        for (int glow = 0; glow < 2; glow++) {
            for (double[] q : panels) {
                int d = (int) q[3], id = (int) q[6];
                double wide = id >= 0 ? posters[id][0] : q[4], high = id >= 0 ? posters[id][1] : q[5], ux = d == 0 ? -1 : d == 2 ? 1 : 0, uz = d == 1 ? -1 : d == 3 ? 1 : 0,
                        nx = d == 1 ? 1 : d == 3 ? -1 : 0, nz = d == 0 ? -1 : d == 2 ? 1 : 0, m = glow == 0 ? 0 : Math.min(3, 0.9 + Math.min(q[4], q[5]) * 0.22),
                        out = glow == 0 ? 0.015 : 0.1;
                for (int[] c : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}}) {
                    double a = c[0] == 1 ? q[4] + m : -m, b = c[1] == 1 ? q[5] + m : -m;
                    v[at++] = (float) (q[0] + ux * a + nx * out);
                    v[at++] = (float) (q[1] + b);
                    v[at++] = (float) (q[2] + uz * a + nz * out);
                    v[at++] = (float) a;
                    v[at++] = (float) b;
                    v[at++] = (float) q[4];
                    v[at++] = (float) q[5];
                    v[at++] = id >= 0 ? (float) posters[id][2] : -1;
                    v[at++] = id >= 0 ? (float) posters[id][3] : -id;
                }
            }
        }
        signs = new CityMesh(GL11.GL_TRIANGLES, v, new String[] {"Position", "iQ", "iA"}, new int[] {3, 2, 4}, new String[] {"iOn"}, new int[] {1}, false);
        signs.data = new float[n * 12];
        PANELS_IN.clear();
        WALLS_IN.clear();
        for (int i = 0; i < n; i++) {
            PANELS_IN.computeIfAbsent(chunk(panels[i][0], panels[i][2]), k -> new ArrayList<>()).add(i);
            double[] q = panels[i];
            int d = (int) q[3];
            double ux = d == 0 ? -1 : d == 2 ? 1 : 0, uz = d == 1 ? -1 : d == 3 ? 1 : 0;
            Set<Long> in = new HashSet<>();
            for (double a = 0; a < q[4] + 8; a += 8) {
                double x = q[0] + ux * Math.min(a, q[4]), z = q[2] + uz * Math.min(a, q[4]);
                in.add(chunk(x - 1, z - 1));
                in.add(chunk(x - 1, z + 1));
                in.add(chunk(x + 1, z - 1));
                in.add(chunk(x + 1, z + 1));
            }
            for (long k : in) {
                WALLS_IN.computeIfAbsent(k, c -> new ArrayList<>()).add(i);
            }
        }
        // the wires, sagging between their posts: lines of the boxes' shader, one copy
        wires = numbers(w);
        float[] l = new float[wires.length * WIRE * 2 * 10];
        at = 0;
        for (double[] q : wires) {
            for (int i = 0; i < WIRE; i++) {
                for (int k = i; k <= i + 1; k++) {
                    double t = k / (double) WIRE;
                    l[at++] = (float) (q[0] + (q[3] - q[0]) * t);
                    l[at++] = (float) (q[1] + (q[4] - q[1]) * t - q[6] * 4 * t * (1 - t));
                    l[at++] = (float) (q[2] + (q[5] - q[2]) * t);
                    at += 3;
                    l[at++] = 0.05f;
                    l[at++] = 0.05f;
                    l[at++] = 0.06f;
                    l[at++] = 1;
                }
            }
        }
        lines = new CityMesh(GL11.GL_LINES, l, CityVehicles.NAMES, CityVehicles.SIZES, new String[] {"iO", "iL"}, new int[] {4, 2}, false);
        lines.data = new float[wires.length * WIRE * 2 * 6];
        signals = numbers(list("sinais"));
        signalOn = new boolean[signals.length];
        signalLight = new float[signals.length][2];
        parked = CityTraffic.parked(life);
        parkedOn = new boolean[parked.size()];
        parkedLight = new float[parked.size()][2];
        CityTraffic.build(life);
        block = new float[life.count];
        sky = new float[life.count];
        ground = new byte[life.count];
        seen = new long[life.count];
        missing = new long[life.count];
        try (InputStream in = Minecraft.getInstance().getResourceManager()
                .open(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, life.place == null ? "textures/cidade/placas.png"
                        : n == 0 ? "textures/lugares/nada.png" : "textures/lugares/" + name + "_placas.png"))) {
            CityClient.posters = new DynamicTexture(NativeImage.read(in));
            RenderSystem.bindTexture(CityClient.posters.getId());
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 5);
            GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, 5);
            GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private static JsonArray list(String key) {
        return life.json.has(key) ? life.json.getAsJsonArray(key) : new JsonArray();
    }

    private static double[][] numbers(JsonArray a) {
        double[][] d = new double[a.size()][];
        for (int i = 0; i < d.length; i++) {
            JsonArray r = a.get(i).getAsJsonArray();
            d[i] = new double[r.size()];
            for (int k = 0; k < d[i].length; k++) {
                d[i][k] = r.get(k).getAsDouble();
            }
        }
        return d;
    }

    private static long chunk(double x, double z) {
        return (long) Math.floorDiv(Mth.floor(x), 16) << 32 | Math.floorDiv(Mth.floor(z), 16) & 0xFFFFFFFFL;
    }

    // ---------------------------------------------------------------- tick
    private static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) {
            if (at != null || lastLevel != null) {
                at = null;
                lastLevel = null;
                if (life != null) {
                    forget();
                }
            }
            return;
        }
        if (level != lastLevel) {
            if (lastLevel != null && level.dimension() != lastLevel.dimension()) {
                at = null;
            }
            lastLevel = level;
            if (life != null) {
                forget();
            }
        }
        if (at == null || broken || mc.isPaused()) {
            return;
        }
        try {
            if (life == null || !life.name.equals(name)) {
                build();
            }
            clock++;
            chunks(level);
            double t = level.getGameTime() / 20.0;
            if (Math.max(Math.abs(mc.player.getX() - at.getX()), Math.abs(mc.player.getZ() - at.getZ())) > 600) {
                return;
            }
            CityTraffic.tick(level, at, mc.player, t);
            CityFolk.ready(level);
            people(mc, level);
        } catch (RuntimeException e) {
            broken = true;
            BattlegroundsMod.LOGGER.error("The new Shibuya's signs and people stop here", e);
        }
    }

    // Which chunks of the city came or went, and the signs, wires and lights in them looked at (a few chunks a tick).
    private static void chunks(ClientLevel level) {
        int cx = at.getX() >> 4, cz = at.getZ() >> 4;
        if (clock % 5 == 0) {
            int budget = 24;
            for (int x = -CHUNKS; x < CHUNKS; x++) {
                for (int z = -CHUNKS; z < CHUNKS; z++) {
                    long k = (long) x << 32 | z & 0xFFFFFFFFL;
                    boolean is = level.getChunkSource().hasChunk(cx + x, cz + z), was = LOADED.contains(k);
                    if (is && !was && budget > 0) {
                        budget--;
                        LOADED.add(k);
                        LOOK_AGAIN.addAll(WALLS_IN.getOrDefault(k, List.of()));
                    } else if (!is && was) {
                        LOADED.remove(k);
                        for (int i : PANELS_IN.getOrDefault(k, List.of())) {
                            show(i, false);
                        }
                    }
                }
            }
        }
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int budget = 400;
        for (Iterator<Integer> it = LOOK_AGAIN.iterator(); it.hasNext() && budget-- > 0; ) {
            int i = it.next();
            it.remove();
            show(i, stands(level, panels[i], m));
        }
        if (clock % 20 == 0) {
            boolean change = false;
            for (int i = 0; i < wires.length; i++) {
                double[] q = wires[i];
                float on = LOADED.contains(chunk(q[0], q[2])) && LOADED.contains(chunk(q[3], q[5])) && holds(level, q[0], q[1], q[2], m)
                        && holds(level, q[3], q[4], q[5], m) ? 1 : 0;
                // one far away puts it out of the picture
                float out = on > 0 ? 0 : -1e6f;
                for (int k = i * WIRE * 2; k < (i + 1) * WIRE * 2; k++) {
                    if (lines.data[k * 6 + 1] != out) {
                        lines.data[k * 6 + 1] = out;
                        change = true;
                    }
                }
            }
            if (change) {
                lines.changed();
            }
            for (int i = 0; i < signals.length; i++) {
                double[] q = signals[i];
                signalOn[i] = LOADED.contains(chunk(q[0], q[2])) && holds(level, q[0], q[1], q[2], m);
                light(level, q[0], q[1] - 1, q[2], signalLight[i], m);
            }
            for (int i = 0; i < parked.size(); i++) {
                double[] q = parked.get(i);
                m.set(at.getX() + q[0], at.getY() + q[1] - 0.5, at.getZ() + q[2]);
                parkedOn[i] = LOADED.contains(chunk(q[0], q[2])) && !level.getBlockState(m).isAir() && level.getBlockState(m.above()).isAir();
                light(level, q[0], q[1] + 0.5, q[2], parkedLight[i], m);
            }
        }
    }

    private static void light(ClientLevel level, double x, double y, double z, float[] into, BlockPos.MutableBlockPos m) {
        m.set(at.getX() + x, at.getY() + y, at.getZ() + z);
        into[0] = level.getBrightness(LightLayer.BLOCK, m);
        into[1] = level.getBrightness(LightLayer.SKY, m);
    }

    // something solid at a wire's end or behind a light
    private static boolean holds(ClientLevel level, double x, double y, double z, BlockPos.MutableBlockPos m) {
        int bx = Mth.floor(at.getX() + x), by = Mth.floor(at.getY() + y), bz = Mth.floor(at.getZ() + z);
        for (int k = 0; k < 27; k++) {
            if (!level.getBlockState(m.set(bx + k % 3 - 1, by + k / 3 % 3 - 1, bz + k / 9 - 1)).isAir()) {
                return true;
            }
        }
        return false;
    }

    private static boolean stands(ClientLevel level, double[] q, BlockPos.MutableBlockPos m) {
        int d = (int) q[3], w = Math.max(1, (int) q[4]), h = Math.max(1, (int) q[5]), n = 0, all = 0;
        double ux = d == 0 ? -1 : d == 2 ? 1 : 0, uz = d == 1 ? -1 : d == 3 ? 1 : 0, nx = d == 1 ? 1 : d == 3 ? -1 : 0, nz = d == 0 ? -1 : d == 2 ? 1 : 0;
        int step = Math.max(1, Math.min(w, h) / 6);
        for (int i = 0; i < w; i += step) {
            for (int j = 0; j < h; j += step) {
                all++;
                m.set(at.getX() + Math.floor(q[0] + ux * (i + 0.5) - nx * 0.5), at.getY() + Math.floor(q[1] + j + 0.5),
                        at.getZ() + Math.floor(q[2] + uz * (i + 0.5) - nz * 0.5));
                n += level.getBlockState(m).isAir() ? 0 : 1;
            }
        }
        return n * 10 >= all * 7;
    }

    private static void show(int panel, boolean on) {
        float v = on ? 1 : 0;
        if (signs.data[panel * 6] != v) {
            java.util.Arrays.fill(signs.data, panel * 6, panel * 6 + 6, v);
            int g = (panels.length + panel) * 6;
            java.util.Arrays.fill(signs.data, g, g + 6, v);
            signs.changed();
        }
    }

    // A block changed (LevelRendererMixin): the signs of its chunk and the ones next to it are looked at again.
    public static void blockChanged(BlockPos pos) {
        if (at == null || signs == null) {
            return;
        }
        double x = pos.getX() - at.getX(), y = pos.getY() - at.getY(), z = pos.getZ() - at.getZ();
        for (int a = -16; a <= 16; a += 16) {
            for (int b = -16; b <= 16; b += 16) {
                for (int i : PANELS_IN.getOrDefault(chunk(x + a, z + b), List.of())) {
                    double[] q = panels[i];
                    if (y >= q[1] - 1 && y <= q[1] + q[5] + 1 && Math.abs(x - q[0]) <= q[4] + 2 && Math.abs(z - q[2]) <= q[4] + 2) {
                        LOOK_AGAIN.add(i);
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- the crowd
    private static boolean hiddenByShare(int person) {
        return share < 1 && person * 0.6180339887 % 1 > share;
    }

    private static void people(Minecraft mc, ClientLevel level) {
        REAL.clear();
        for (Entity e : level.entitiesForRendering()) {
            if (e instanceof Pedestre p && p.citizen() >= 0 && p.citizen() < missing.length) {
                REAL.add(p.citizen());
                RUNNERS.remove(p.citizen());
                if (p.fleeing() || !p.isAlive()) {
                    missing[p.citizen()] = clock + 1200;
                }
            }
        }
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        RUNNERS.entrySet().removeIf(e -> {
            Runner r = e.getValue();
            r.bx = r.x;
            r.by = r.y;
            r.bz = r.z;
            double v = 0.26, x = r.x + r.fx * v, z = r.z + r.fz * v;
            if (clear(level, x + r.fx * 0.35, r.y, z + r.fz * 0.35, m)) {
                r.x = x;
                r.z = z;
                r.stuck = 0;
                if (solid(level, r.x, r.y, r.z, m)) {
                    // up a step
                    r.y++;
                } else if (!solid(level, r.x, r.y - 1, r.z, m)) {
                    r.y -= 0.5;
                }
            } else {
                double a = (e.getKey() % 2 == 0 ? 1 : -1) * 0.7, k = r.fx * Math.cos(a) - r.fz * Math.sin(a);
                r.fz = r.fx * Math.sin(a) + r.fz * Math.cos(a);
                r.fx = k;
                r.stuck++;
            }
            r.stride += v * 3.4;
            if (--r.left <= 0 || r.stuck > 30 || r.y < -30) {
                missing[e.getKey()] = clock + 1200;
                return true;
            }
            return false;
        });
        // the crowd thins out when the game itself runs slow (and only then: a frame limit chosen by the player isn't slowness)
        if (HELD == null && clock % 20 == 0) {
            int cap = mc.getWindow().getFramerateLimit();
            if (mc.options.enableVsync().get()) {
                cap = Math.min(cap, Math.max(30, mc.getWindow().getRefreshRate()));
            }
            int fps = mc.getFps();
            if (fps < Math.min(60, cap * 0.85)) {
                share = Math.max(0.25f, share - 0.1f);
            } else if (fps > Math.min(80, cap * 0.95)) {
                share = Math.min(1, share + 0.03f);
            }
        }
    }

    private static boolean solid(ClientLevel level, double x, double y, double z, BlockPos.MutableBlockPos m) {
        m.set(at.getX() + x, at.getY() + y, at.getZ() + z);
        return !level.getBlockState(m).getCollisionShape(level, m).isEmpty();
    }

    // room for a body at the foot of a step at most
    private static boolean clear(ClientLevel level, double x, double y, double z, BlockPos.MutableBlockPos m) {
        return !solid(level, x, y + 1, z, m) && (!solid(level, x, y, z, m) || !solid(level, x, y + 2, z, m) && half(level, m, x, y, z));
    }

    private static boolean half(ClientLevel level, BlockPos.MutableBlockPos m, double x, double y, double z) {
        m.set(at.getX() + x, at.getY() + y, at.getZ() + z);
        return level.getBlockState(m).getCollisionShape(level, m).max(net.minecraft.core.Direction.Axis.Y) <= 1;
    }

    // ---------------------------------------------------------------- drawing
    private static void onRender(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (at == null || broken || life == null || !life.name.equals(name) || mc.level == null || signShader == null || boxShader == null || personShader == null || thingShader == null || !CityMesh.can()) {
            return;
        }
        // with a shader pack all of it goes over the finished picture (compat/IrisCompat)
        boolean pack = IrisCompat.packOn();
        RenderLevelStageEvent.Stage stage = event.getStage();
        boolean solid = stage == (pack ? RenderLevelStageEvent.Stage.AFTER_LEVEL : RenderLevelStageEvent.Stage.AFTER_ENTITIES);
        boolean glow = stage == (pack ? RenderLevelStageEvent.Stage.AFTER_LEVEL : RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS);
        if (!solid && !glow) {
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        double far = Math.max(Math.abs(cam.x - at.getX()), Math.abs(cam.z - at.getZ()));
        if (far > life.json.get("raio").getAsDouble() + mc.gameRenderer.getRenderDistance()) {
            return;
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        try {
            draw(mc, event, cam, partial, solid, glow);
        } catch (RuntimeException e) {
            broken = true;
            BattlegroundsMod.LOGGER.error("The new Shibuya's signs and people can't be drawn", e);
        } finally {
            GL30.glBindVertexArray(0);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
            BufferUploader.invalidate();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
        }
    }

    private static void start(ShaderInstance s, Matrix4f view, Matrix4f proj, Vec3 cam, double t, float night) {
        s.setDefaultUniforms(VertexFormat.Mode.TRIANGLES, view, proj, Minecraft.getInstance().getWindow());
        s.safeGetUniform("Origem").set(new Vector3f((float) (at.getX() - cam.x), (float) (at.getY() - cam.y), (float) (at.getZ() - cam.z)));
        s.safeGetUniform("Tempo").set((float) (t % 7000));
        s.safeGetUniform("Noite").set(night);
    }

    private static void draw(Minecraft mc, RenderLevelStageEvent event, Vec3 cam, float partial, boolean solid, boolean glow) {
        ClientLevel level = mc.level;
        double t = (level.getGameTime() + partial) / 20.0;
        float night = Mth.clamp((0.8f - level.getSkyDarken(1)) / 0.6f, 0, 1);
        Matrix4f view = event.getModelViewMatrix(), proj = event.getProjectionMatrix();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.disableCull();
        if (solid) {
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            Frustum frustum = event.getFrustum();
            int light = mc.getTextureManager().getTexture(ResourceLocation.withDefaultNamespace("dynamic/light_map_1")).getId();
            double reach = mc.gameRenderer.getRenderDistance();
            start(signShader, view, proj, cam, t, night);
            signShader.setSampler("Placas", posters.getId());
            signShader.safeGetUniform("Halo").set(0f);
            signShader.apply();
            signs.draw(signShader.getId(), 0, panels.length * 6);
            signShader.clear();

            if (life.place == null) {
                vehicles(level, frustum, cam, partial, t, reach);
            }
            start(boxShader, view, proj, cam, t, night);
            boxShader.setSampler("Sampler2", light);
            boxShader.apply();
            int prog = boxShader.getId();
            lines.draw(prog, 0, wires.length * WIRE * 2);
            for (CityMesh[] all : life.place != null ? new CityMesh[0][] : new CityMesh[][] {CityVehicles.CARS, CityVehicles.ABOVE, CityVehicles.BELOW, CityVehicles.ROAD, CityVehicles.FEET}) {
                for (CityMesh k : all) {
                    k.draw(prog, 0, 0);
                }
            }
            boxShader.clear();

            if (life.place != null) {
                seeing = frustum;
                CityThings.now(t, cam.x - at.getX(), cam.y - at.getY(), cam.z - at.getZ());
                start(thingShader, view, proj, cam, t, night);
                thingShader.setSampler("Sampler2", light);
                thingShader.apply();
                CityThings.boxes.draw(thingShader.getId(), 0, 0);
                thingShader.clear();
            }

            if (CityFolk.skins != null) {
                crowd(level, frustum, cam, partial, t, Math.min(reach, 192));
                start(personShader, view, proj, cam, t, night);
                personShader.setSampler("Pele", CityFolk.skins.getId());
                personShader.setSampler("Sampler2", light);
                personShader.apply();
                for (CityMesh k : CityFolk.MESH) {
                    k.draw(personShader.getId(), 0, 0);
                }
                personShader.clear();
            }
        }
        if (glow && night > 0.01f) {
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
            start(signShader, view, proj, cam, t, night);
            signShader.setSampler("Placas", posters.getId());
            signShader.safeGetUniform("Halo").set(1f);
            signShader.apply();
            signs.draw(signShader.getId(), panels.length * 6, panels.length * 6);
            signShader.clear();
        }
    }

    private static boolean sees(Frustum f, double x, double y, double z, double r, double h) {
        double a = at.getX() + x, b = at.getY() + y, c = at.getZ() + z;
        return f.isVisible(new AABB(a - r, b - 1, c - r, a + r, b + h, c + r));
    }

    // ---- for CityThings
    private static Frustum seeing;
    static final float[] lit = new float[2];

    static boolean seen(double x, double y, double z, double r) {
        return LOADED.contains(chunk(x, z)) && sees(seeing, x, y - r + 1, z, r, r * 2);
    }

    static void lightAt(double x, double y, double z) {
        light(Minecraft.getInstance().level, x, y, z, lit, M);
    }

    private static void put(CityMesh k, double x, double y, double z, double yaw, float block, float sky) {
        int i = k.next();
        float[] d = k.data;
        d[i] = (float) x;
        d[i + 1] = (float) y;
        d[i + 2] = (float) z;
        d[i + 3] = (float) yaw;
        d[i + 4] = block;
        d[i + 5] = sky;
    }

    private static final BlockPos.MutableBlockPos M = new BlockPos.MutableBlockPos();
    private static final float[] LIGHT = new float[2];

    private static void vehicles(ClientLevel level, Frustum f, Vec3 cam, float partial, double t, double reach) {
        for (CityMesh[] all : new CityMesh[][] {CityVehicles.CARS, CityVehicles.ABOVE, CityVehicles.BELOW, CityVehicles.ROAD, CityVehicles.FEET}) {
            for (CityMesh k : all) {
                k.begin();
            }
        }
        double cx = cam.x - at.getX(), cz = cam.z - at.getZ();
        for (CityTraffic.Way w : CityTraffic.WAYS) {
            for (CityTraffic.Car c : w.cars) {
                double s = Mth.clamp(Mth.lerp(partial, c.before, c.s), 0, w.p.length - 1.001);
                int i = (int) s;
                double[] a = w.p[i], b = w.p[i + 1];
                double k = s - i, x = a[0] + (b[0] - a[0]) * k, z = a[1] + (b[1] - a[1]) * k;
                if (!c.shown || Math.abs(x - cx) > reach || Math.abs(z - cz) > reach || !LOADED.contains(chunk(x, z)) || !sees(f, x, 1, z, 6, 4)) {
                    continue;
                }
                light(level, x, 2, z, LIGHT, M);
                c.block += (LIGHT[0] - c.block) * 0.1f;
                c.sky += (LIGHT[1] - c.sky) * 0.1f;
                put(CityVehicles.CARS[c.kind], x, 1, z, Math.atan2(b[0] - a[0], b[1] - a[1]), c.block, c.sky);
            }
        }
        for (int i = 0; i < parkedOn.length; i++) {
            double[] q = parked.get(i);
            if (parkedOn[i] && Math.abs(q[0] - cx) < reach && Math.abs(q[2] - cz) < reach && sees(f, q[0], q[1], q[2], 6, 4)) {
                put(CityVehicles.CARS[(int) q[4]], q[0], q[1], q[2], q[3], parkedLight[i][0], parkedLight[i][1]);
            }
        }
        int phase = CityLife.phase(t);
        boolean ending = CityLife.ending(t);
        for (int i = 0; i < signalOn.length; i++) {
            double[] q = signals[i];
            if (!signalOn[i] || !sees(f, q[0], q[1], q[2], 2, 2)) {
                continue;
            }
            CityMesh k;
            if (q[4] == 9) {
                k = phase != 2 ? CityVehicles.FEET[1] : ending && t % 0.8 < 0.4 ? CityVehicles.FEET[2] : CityVehicles.FEET[0];
            } else {
                boolean on = phase == (q[4] == 0 || q[4] == 4 ? 0 : 1);
                k = CityVehicles.ROAD[on ? ending ? 1 : 0 : 2];
            }
            put(k, q[0], q[1], q[2], Math.PI / 2 - q[3], signalLight[i][0], signalLight[i][1]);
        }
        trains(level, f, partial, t);
    }

    // how far along a train of its line is from its stop, or null between two of them
    private static double run(double t, double every, double half) {
        t %= every;
        double a = half * 2 + 70;
        return t < 14 ? -a * (1 - t / 14) * (1 - t / 14) : t < 24 ? 0 : t < 38 ? a * ((t - 24) / 14) * ((t - 24) / 14) : Double.NaN;
    }

    static double railX(double z) {
        return 46 + 5 * Math.sin(z * 0.013);
    }

    private static void trains(ClientLevel level, Frustum f, float partial, double t) {
        double half = life.json.get("raio").getAsDouble();
        for (int line = 0; line < 2 && trainBroken < clock; line++) {
            int dir = line == 0 ? 1 : -1;
            double s = run(t + line * 25, 52, half);
            for (int i = 0; i < 6 && !Double.isNaN(s); i++) {
                double z = 67 + dir * (s + 48 - i * 19), x = railX(z) + (line == 0 ? -3 : 3) + 0.5;
                if (Math.abs(z) > half - 10 || !LOADED.contains(chunk(x, z))) {
                    continue;
                }
                // the viaduct broken under it: no more trains for a while
                M.set(at.getX() + x, at.getY() + 9, at.getZ() + z);
                if (level.getBlockState(M).isAir()) {
                    trainBroken = clock + 600;
                }
                if (sees(f, x, 12, z, 11, 5)) {
                    light(level, x, 16.5, z, LIGHT, M);
                    put(CityVehicles.ABOVE[i == 0 ? 0 : i == 5 ? 2 : 1], x, 12, z + 0.5, Math.atan2((railX(z + 1) - railX(z - 1)) * dir, 2 * dir), LIGHT[0], LIGHT[1]);
                }
            }
        }
        double s = run(t + 9, 48, half);
        for (int i = 0; i < 6 && !Double.isNaN(s); i++) {
            double x = s + 48 - i * 19;
            if (Math.abs(x) < half - 10 && LOADED.contains(chunk(x, 10)) && sees(f, x, -16, 10.5, 11, 5)) {
                light(level, x, -15, 5.5, LIGHT, M);
                put(CityVehicles.BELOW[i == 0 ? 0 : i == 5 ? 2 : 1], x, -16, 10.5, Math.PI / 2, LIGHT[0], LIGHT[1]);
            }
        }
    }

    private static void crowd(ClientLevel level, Frustum f, Vec3 cam, float partial, double t, double reach) {
        for (CityMesh k : CityFolk.MESH) {
            k.begin();
        }
        drawn = 0;
        double cx = cam.x - at.getX(), cy = cam.y - at.getY(), cz = cam.z - at.getZ();
        // from the street nobody sees those below it, nor the other way round
        boolean under = cy < -1, one = life.place != null;
        CityLife.Spot s = new CityLife.Spot();
        for (CityLife.Loop l : life.loops) {
            if (!one && l.y < -1 != under && Math.abs(l.y - cy) > 9 || cx < l.x0 - reach || cx > l.x1 + reach || cz < l.z0 - reach || cz > l.z1 + reach
                    || !f.isVisible(new AABB(at.getX() + l.x0 - 1, at.getY() + l.y - 1, at.getZ() + l.z0 - 1, at.getX() + l.x1 + 1, at.getY() + l.y1 + 3, at.getZ() + l.z1 + 1))) {
                continue;
            }
            for (int i = l.first; i < l.first + l.n; i++) {
                if (!hidden(i)) {
                    life.walk(l, i, t, s);
                    person(level, f, i, s, cx, cz, reach);
                }
            }
        }
        for (int i = life.walkers; i < life.count; i++) {
            if (!hidden(i)) {
                life.at(i, t, s);
                if (one || s.y < -1 == under || Math.abs(s.y - cy) < 9) {
                    person(level, f, i, s, cx, cz, reach);
                }
            }
        }
        for (Map.Entry<Integer, Runner> e : RUNNERS.entrySet()) {
            Runner r = e.getValue();
            s.x = Mth.lerp(partial, r.bx, r.x);
            s.y = Mth.lerp(partial, r.by, r.y);
            s.z = Mth.lerp(partial, r.bz, r.z);
            s.yaw = Math.atan2(r.fx, r.fz);
            s.speed = 5.2;
            s.stride = r.stride + 0.26 * 3.4 * partial;
            person(level, f, e.getKey(), s, cx, cz, reach);
        }
    }

    private static boolean hidden(int i) {
        return missing[i] > clock || REAL.contains(i) || RUNNERS.containsKey(i) || hiddenByShare(i);
    }

    private static void person(ClientLevel level, Frustum f, int i, CityLife.Spot s, double cx, double cz, double reach) {
        if ((s.x - cx) * (s.x - cx) + (s.z - cz) * (s.z - cz) > reach * reach || !sees(f, s.x, s.y, s.z, 1, 2.2)
                || com.starkinhon.battlegroundsmod.client.fx.nk.IncursoesCena.vazio(at.getX() + s.x, at.getZ() + s.z)) {
            return;
        }
        // the ground and the light there, a few times a second for each
        if (seen[i] + 6 + i % 5 < clock) {
            boolean first = seen[i] == 0 || clock - seen[i] > 60;
            seen[i] = clock;
            if (!LOADED.contains(chunk(s.x, s.z))) {
                ground[i] = 0;
                return;
            }
            M.set(at.getX() + s.x, at.getY() + s.y - 0.5, at.getZ() + s.z);
            ground[i] = (byte) (level.getBlockState(M).getCollisionShape(level, M).isEmpty() ? 0 : 1);
            if (ground[i] == 0 && life.place != null) {
                // going down a step
                M.move(0, -1, 0);
                ground[i] = (byte) (level.getBlockState(M).getCollisionShape(level, M).isEmpty() ? 0 : 1);
            }
            light(level, s.x, s.y + 0.9, s.z, LIGHT, M);
            block[i] = first ? LIGHT[0] : (block[i] + LIGHT[0]) / 2;
            sky[i] = first ? LIGHT[1] : (sky[i] + LIGHT[1]) / 2;
        }
        if (ground[i] == 0) {
            return;
        }
        drawn++;
        CityMesh k = CityFolk.MESH[life.lookIndex(i)];
        int o = k.next();
        float[] d = k.data;
        d[o] = (float) s.x;
        d[o + 1] = (float) (s.y + Math.abs(Math.sin(s.stride)) * 0.03);
        d[o + 2] = (float) s.z;
        d[o + 3] = (float) s.yaw;
        d[o + 4] = (float) s.stride;
        d[o + 5] = s.speed == 0 ? 0 : s.speed > 5 ? 2 : (float) Math.min(1, 0.45 + s.speed * 0.13);
        d[o + 6] = block[i];
        d[o + 7] = sky[i];
    }

    // for the tests' log
    public static String report() {
        return at == null ? "sem cidade" : "cidade em " + at + ", gente na tela " + drawn + " de " + (life == null ? 0 : life.count) + ", reais " + REAL.size() + ", parte " + share;
    }
}
