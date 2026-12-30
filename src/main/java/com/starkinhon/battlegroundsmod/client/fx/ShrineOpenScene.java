// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpen;
import static com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpenTimes.*;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

// Sukuna's open Domain on this client (server: ShrineOpen): its clock, where he is drawn while the Santuário carries him
// up, his cutscene's camera, the sounds, the flashes and the shake, all from the preview Stark approved (2026-12-29,
// forja/sukuna-aberta-v2, golpes/aberta.js). What is seen of it is in ult/AtoAberta; with a shader pack or on low effects
// this class draws a plain version (the Santuário, the pieces of the first cut and a red tone). Only Sukuna has a
// cutscene: everybody else keeps their own camera, the scene goes on in the world round them.
public final class ShrineOpenScene {
    // The preview's units: the Santuário's scale, how far behind him it stands and the height of the mouth's floor.
    public static final double SCALE = 1.4, SHRINE_Z = -6.35 * SCALE, MOUTH = 4.0 * SCALE;
    // His camera is back on his shoulder this long after the jump.
    private static final double BACK = 1.1;
    private static final String CAMERA = "sukuna_open";
    private static final double SEEN_FROM = 320, SEEN_TO = 400;

    // One open Domain. Times in ticks of ScreenFx; scene seconds as in ShrineOpenTimes.
    public static final class Open {
        public final int caster;
        public final Vec3 center;
        public final float yaw;
        // his left and his front, on the ground
        public final Vec3 left, front;
        final double start;
        final ShrineSliceFx slices = new ShrineSliceFx(this);
        double closeAt = -1, goneAt = -1, closedAt;
        double before;
        boolean camera, hidden, raining;
        Vec3 fromPos;
        float fromYaw, fromPitch;

        Open(int caster, Vec3 center, float yaw, double start) {
            this.caster = caster;
            this.center = center;
            this.yaw = yaw;
            this.start = start;
            front = Vec3.directionFromRotation(0, yaw);
            left = new Vec3(front.z, 0, -front.x);
            before = at(now() - start);
        }

        // A point of the preview (x to his left, y up, z ahead) in the world.
        public Vec3 world(double x, double y, double z) {
            return new Vec3(center.x + left.x * x + front.x * z, center.y + y, center.z + left.z * x + front.z * z);
        }

        // The moment of the scene now. Closed before the rain of cuts began it stops where it was; after, it goes on and
        // only the end comes early (end()).
        public double scene() {
            double t = closeAt >= 0 && closedAt < CHUVA ? closedAt : at(now() - start);
            // his fire arrow is eating it: it stands until that is over (Fuga)
            return closeAt < 0 && t > VAZIO - .5 && FugaRenderer.divina(caster) ? VAZIO - .5 : t;
        }

        // The clock everything that ends reads.
        public double end() {
            return closeAt < 0 || closedAt >= VAZIO - .3 ? scene() : VAZIO + (now() - closeAt) / 20;
        }

        public boolean closing() {
            return closeAt >= 0;
        }

        // Nothing new starts after this moment of the scene.
        public double until() {
            return closeAt >= 0 ? closedAt : Double.MAX_VALUE;
        }

        // How far the cuts have eaten.
        public double eaten() {
            return front(closeAt >= 0 ? Math.min(closedAt, scene()) : scene());
        }

        // Closed before everything was eaten: what was still standing stays.
        public boolean early() {
            return closeAt >= 0 && closedAt < BRANCO;
        }

        // How much of it shows from here, 0 to 1.
        public float weight(Vec3 cam) {
            double k = sm((scene() - INI) / .15) * (1 - sm((Math.hypot(cam.x - center.x, cam.z - center.z) - SEEN_FROM) / (SEEN_TO - SEEN_FROM)));
            if (closeAt >= 0 && closedAt < CHUVA) {
                k *= 1 - sm((now() - closeAt) / 12);
            } else {
                k *= 1 - sm((end() - FIM + .3) / .3);
                if (goneAt >= 0 && end() < FIM - .3) {
                    k *= 1 - sm((now() - goneAt) / 12);
                }
            }
            return (float) k;
        }

        public boolean over() {
            return closeAt >= 0 && closedAt < CHUVA && now() - closeAt > 12 || end() > FIM || goneAt >= 0 && now() - goneAt > 12;
        }

        // The pieces of the first cut, in the world as it is being drawn. True = drew some.
        public boolean pieces(Vec3 cam) {
            return slices.draw(cam, scene());
        }

        // The cuts of their own the pieces got (each: normal, distance, middle, when), in his frame.
        public List<float[]> ownCuts() {
            return slices.ownCuts();
        }
    }

    private static final List<Open> OPEN = new ArrayList<>();

    private ShrineOpenScene() {
    }

    private static double now() {
        return ScreenFx.now() + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    // ---------- from the server ----------

    public static void event(ModPayloads.SukunaOpen p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Open o = find(p.casterId());
        switch (p.mode()) {
            case ShrineOpen.M_OPEN -> {
                if (o != null) {
                    drop(o);
                    OPEN.remove(o);
                }
                o = new Open(p.casterId(), p.center(), p.yaw10() / 10f, now() - p.age());
                Camera camera = mc.gameRenderer.getMainCamera();
                o.fromPos = camera.getPosition();
                o.fromYaw = camera.getYRot();
                o.fromPitch = camera.getXRot();
                OPEN.add(o);
                shrine();
                ShrineModel.warm();
                UltCena.aberta(o);
            }
            case ShrineOpen.M_CLOSE -> {
                if (o != null && o.closeAt < 0) {
                    o.closedAt = o.scene();
                    o.closeAt = now() - p.age();
                }
            }
            case ShrineOpen.M_GONE -> {
                if (o != null && o.goneAt < 0) {
                    if (o.closeAt < 0) {
                        o.closedAt = o.scene();
                        o.closeAt = now();
                    }
                    o.goneAt = now();
                }
            }
            default -> {
            }
        }
    }

    public static void slice(ModPayloads.SukunaSlice p) {
        Open o = find(p.casterId());
        if (o != null) {
            o.slices.add(p);
        }
    }

    private static Open find(int caster) {
        for (Open o : OPEN) {
            if (o.caster == caster) {
                return o;
            }
        }
        return null;
    }

    private static void drop(Open o) {
        SkillAudio.stop(rainKey(o));
        endCamera(o);
        shown(o);
        o.slices.close();
    }

    private static Object rainKey(Open o) {
        return "sukuna_open_rain:" + o.caster;
    }

    public static void clear() {
        OPEN.forEach(ShrineOpenScene::drop);
        OPEN.clear();
    }

    public static boolean active() {
        return !OPEN.isEmpty();
    }

    // ---------- every tick ----------

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (OPEN.isEmpty() || mc.level == null) {
            return;
        }
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        for (Iterator<Open> it = OPEN.iterator(); it.hasNext();) {
            Open o = it.next();
            if (o.over()) {
                drop(o);
                it.remove();
                continue;
            }
            double t = o.scene();
            boolean near = Math.hypot(cam.x - o.center.x, cam.z - o.center.z) < RADIUS + 40 && !elsewhere();
            if (near && t > o.before && o.closeAt < 0) {
                flashes(o, o.before, t);
                sounds(o, o.before, t);
            }
            o.before = t;
            if (near && t > CORTE && o.end() < VAZIO && !UltCena.on() && !FugaRenderer.divina(o.caster)) {
                plainCuts(mc.level.random, o, cam, t);
            }
            if (o.raining && (o.end() > VAZIO + .2 || !near || FugaRenderer.divina(o.caster))) {
                SkillAudio.stop(rainKey(o));
                o.raining = false;
            } else if (!o.raining && near && t > CHUVA + .8 && o.end() < VAZIO && !FugaRenderer.divina(o.caster)) {
                SkillAudio.screen(rainKey(o), sound("sukuna_dominio_cortes"), .75f, true);
                o.raining = true;
            }
            Entity e = mc.level.getEntity(o.caster);
            if (e != null && t < PULO + SALTO + .4 && o.closeAt < 0) {
                // he is drawn away from where he is: the game would think him out of sight
                e.noCulling = true;
                o.hidden = true;
            } else {
                shown(o);
            }
            boolean mine = mine(o, t);
            if (mine && !o.camera) {
                o.camera = true;
                CutsceneCamera.begin(CAMERA);
            } else if (!mine) {
                endCamera(o);
            }
            if (o.camera) {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
        }
    }

    private static void shown(Open o) {
        if (o.hidden && Minecraft.getInstance().level != null) {
            Entity e = Minecraft.getInstance().level.getEntity(o.caster);
            if (e != null) {
                e.noCulling = false;
            }
            o.hidden = false;
        }
    }

    private static void endCamera(Open o) {
        if (o.camera) {
            o.camera = false;
            CutsceneCamera.end(CAMERA);
        }
    }

    private static boolean passed(double a, double b, double when) {
        return a < when && b >= when;
    }

    // The flashes and the frames in ink of the preview (P.clarao, P.quadros, P.borra). Frame modes: 0 light, 2 inverted.
    private static void flashes(Open o, double a, double b) {
        Vec3 mouth = o.world(0, 8, 0);
        if (passed(a, b, POCA)) {
            ScreenFx.impactFrame(new int[] {2, 0}, 1, 0xFFFFFF, mouth, 0);
        }
        if (passed(a, b, BUM)) {
            ScreenFx.impactFrame(new int[] {2, 0, 2}, 1, 0xFFFFFF, mouth, 0);
        }
        if (passed(a, b, BUM + .06)) {
            ScreenFx.flash(0xFFFFFF, .9f, 4);
            ScreenFx.radialBlur(mouth, .9f, 9);
        }
        if (passed(a, b, QUEDA)) {
            ScreenFx.radialBlur(mouth, .45f, 6);
        }
        if (passed(a, b, CAVE)) {
            ScreenFx.flash(0xFFFFFF, .35f, 4);
        }
        if (passed(a, b, CORTE)) {
            ScreenFx.impactFrame(new int[] {0, 2}, 1, 0xFFFFFF, o.world(0, 19, 58), 0);
        }
        if (passed(a, b, CHUVA)) {
            ScreenFx.flash(0xFFFFFF, .5f, 3);
        }
    }

    // Stand-ins until this attack has sounds of its own (Stark 2026-12-29): the ones of his other cuts.
    private static void sounds(Open o, double a, double b) {
        if (passed(a, b, CORTE)) {
            play(o, "sukuna_mundo_corta", 1);
        }
        if (passed(a, b, CHUVA)) {
            play(o, "sukuna_desm_grande_1", .8f);
        }
        if (passed(a, b, CHUVA + .6)) {
            play(o, "sukuna_desm_grande_2", .8f);
        }
    }

    private static void play(Open o, String name, float volume) {
        SkillAudio.play(o.caster, sound(name), o.center, volume, 1, true, ScreenFx.now());
    }

    private static ResourceLocation sound(String name) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, name);
    }

    // Is this viewer in the space of a closed Domain, where nothing of the world is seen?
    private static boolean elsewhere() {
        return SukunaDomainScene.covers() || DomainScene.inVoid() || ItadoriDomainScene.inside();
    }

    // Somebody's cuts are landing on this player: the life goes down with no flinch.
    public static boolean cutting(LocalPlayer player) {
        for (Open o : OPEN) {
            if (o.caster != player.getId() && o.closeAt < 0 && o.scene() > PULO + SALTO - .1
                    && player.position().distanceToSqr(o.center) < (RADIUS + 2) * (RADIUS + 2)) {
                return true;
            }
        }
        return false;
    }

    // ---------- where he is ----------

    // How high the Santuário is, over where it ends up: it shoots out of the water, hangs and crashes back.
    public static double rise(double t) {
        double x = t - BUM;
        if (x <= 0) {
            return -34;
        }
        if (x < .3) {
            return -34 + 39.5 * (1 - Math.pow(1 - x / .3, 2.4));
        }
        if (x < .74) {
            return 5.5 * (1 - Math.pow((x - .3) / .44, 2));
        }
        double y = x - .74;
        return -1.5 * Math.exp(-5.5 * y) * Math.sin(12 * y);
    }

    // The pillars going down into the water.
    public static double sunk(double t) {
        double u = Mth.clamp((t - AFUNDA) / .75, 0, 1);
        return u * u * (1.6 - .6 * u);
    }

    // Sukuna's feet in the preview: down with the pillars, up with the mouth, then his jump to the ground.
    private static Vec3 feet(double t) {
        if (t < PULO) {
            return new Vec3(0, t < POCA + DD ? -3.4 * Mth.clamp(sunk(t) * 2.2, 0, 1) : MOUTH + rise(t), 0);
        }
        double u = Mth.clamp((t - PULO) / SALTO, 0, 1);
        return new Vec3(0, Mth.lerp(u, MOUTH, 0) + 5.2 * 4 * u * (1 - u) * .55, POUSO * u);
    }

    // Where to draw him: the scene's place, handed over to where he really is once he has landed.
    private static Vec3 drawn(Open o, double t, Vec3 real) {
        Vec3 f = feet(t), at = o.world(f.x, f.y, f.z);
        double k = sm((t - PULO - SALTO - .1) / .3);
        return k <= 0 ? at : at.lerp(real, k);
    }

    // The same from UltCena, for whoever is his: null = he is where the game has him.
    public static Vec3 drawn(Open o, Entity e, float partial) {
        double t = o.scene();
        return o.closeAt >= 0 || t > PULO + SALTO + .4 ? null : drawn(o, t, e.getPosition(partial));
    }

    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        if (OPEN.isEmpty()) {
            return;
        }
        Open o = find(event.getEntity().getId());
        Vec3 at = o == null ? null : drawn(o, event.getEntity(), event.getPartialTick());
        if (at != null) {
            Vec3 real = event.getEntity().getPosition(event.getPartialTick());
            event.getPoseStack().translate(at.x - real.x, at.y - real.y, at.z - real.z);
        }
    }

    // His sign follows the scene's clock and is held to the first cut (SkillAnimations).
    public static double pose(int entity, double raw, int length) {
        Open o = OPEN.isEmpty() ? null : find(entity);
        return o == null || o.closeAt >= 0 || o.scene() > DESL + .5 ? raw : Math.min(length - 2, (o.scene() - INI) * 20 + 9);
    }

    // ---------- his camera ----------

    private static boolean mine(Open o, double t) {
        LocalPlayer p = Minecraft.getInstance().player;
        return p != null && p.getId() == o.caster && p.isAlive() && o.closeAt < 0 && t < PULO + BACK;
    }

    private static Open mine() {
        for (Open o : OPEN) {
            if (o.camera && mine(o, o.scene())) {
                return o;
            }
        }
        return null;
    }

    public static boolean cutscene() {
        return !OPEN.isEmpty() && mine() != null;
    }

    public static void onMovementInput(MovementInputUpdateEvent event) {
        Open o = OPEN.isEmpty() ? null : mine();
        if (o == null || o.scene() > PULO + SALTO) {
            return;
        }
        Input input = event.getInput();
        input.forwardImpulse = 0;
        input.leftImpulse = 0;
        input.up = input.down = input.left = input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
    }

    // A shot of the preview: {eye x y z, looks at x y z, field of view} by moment; one curve through all of them, never
    // stopping at one, averaged round each moment so it has no corner.
    private static final class Take {
        private final double[][] k, slope;

        Take(double from, double[]... keys) {
            k = keys;
            slope = new double[keys.length][8];
            for (int i = 0; i < keys.length; i++) {
                int a = Math.max(0, i - 1), b = Math.min(keys.length - 1, i + 1);
                for (int j = 1; j < 8; j++) {
                    slope[i][j] = (keys[b][j] - keys[a][j]) / (keys[b][0] - keys[a][0]) * (i == 0 ? from : i == keys.length - 1 ? .55 : 1);
                }
            }
        }

        double[] at(double t) {
            double[] s = new double[8];
            double l = Math.max(0, Math.min(.22, Math.min(t - k[0][0], k[k.length - 1][0] - t))), sum = 0;
            for (int n = -4; n <= 4; n++) {
                double w = 1 - Math.abs(n) / 5.0, x = t + n / 4.0 * l;
                int i = 0;
                while (i < k.length - 2 && x > k[i + 1][0]) {
                    i++;
                }
                double h = k[i + 1][0] - k[i][0], u = Mth.clamp((x - k[i][0]) / h, 0, 1), u2 = u * u, u3 = u2 * u;
                for (int j = 1; j < 8; j++) {
                    s[j] += w * ((2 * u3 - 3 * u2 + 1) * k[i][j] + (u3 - 2 * u2 + u) * h * slope[i][j] + (3 * u2 - 2 * u3) * k[i + 1][j] + (u3 - u2) * h * slope[i + 1][j]);
                }
                sum += w;
            }
            for (int j = 1; j < 8; j++) {
                s[j] /= sum;
            }
            return s;
        }
    }

    // Round him to the hands, then back with the pillars going up.
    private static final Take FIRST = new Take(0, new double[][] {{INI, -.95, 1.77, -4, -.84, 1.75, 1, 70}, {1.15, -3.3, 1.75, -1.5, 0, 1.45, .4, 66},
            {1.75, -2.9, 1.45, 1.9, 0, 1.4, .1, 60}, {2.45, -.75, 1.32, 2.1, 0, 1.36, .2, 54}, {3.1, .1, 1.29, 2.15, 0, 1.31, .2, 50},
            {3.58, .05, 1.4, 3.0, 0, 1.4, .1, 52}, {3.72, .5, 2.7, 6.3, 0, 2.2, 0, 58}, {3.9, 3.8, 7.2, 8.6, 0, 2.3, 0, 62}, {POCA, 6.6, 10.6, 8.0, 0, 1.9, 0, 62}});
    private static final double ND = DD - 1.6;
    // From over the pool to the front of the Santuário and away, without a cut.
    private static final Take SECOND = new Take(.55, new double[][] {{POCA, 6.6, 10.6, 8.0, 0, 1.9, 0, 62}, {4.9, 5.4, 9.2, 10.6, 0, 2.5, 0, 63},
            {5.6, 3.6, 5.4, 14.0, 0, 1.6, 0, 61}, {6.2, 2.6, 3.4, 18.4, 0, 2.2, 0, 61}, {6.15 + ND, 2.0, 2.3, 20.5, 0, 4.4, 0, 63},
            {6.8 + ND, 1.0, 3.0, 19.6, 0, 7.4, 0, 63}, {7.5 + ND, .1, 5.6, 14.6, 0, 7.2, -1, 60}, {8.15 + ND, -2.6, 5.6, 14.0, 0, 6.8, -1, 60},
            {8.8 + ND, -7.0, 4.4, 19.2, 0, 7.4, -2, 61}, {9.4 + ND, -9.2, 3.6, 26, 0, 10.4, -4, 63}, {DENTRO, -8.8, 3.8, 32, 0, 13, -4, 64}});

    // {eye, looks at, field of view} up to the jump.
    private static double[] film(double t) {
        if (t < POCA) {
            return FIRST.at(t);
        }
        if (t < DENTRO) {
            double[] c = SECOND.at(t);
            double x = t - BUM;
            if (x > 0) {
                // thrown back by the burst
                double k = (1 - Math.pow(1 - Mth.clamp(x / .16, 0, 1), 2)) * (1 - sm((x - .3) / 1.5));
                c[1] += .8 * k;
                c[2] += .8 * k;
                c[3] += 10 * k;
                c[5] += 6.5 * sm(x / .22) * (1 - sm((x - .42) / .75));
                c[7] += 9 * k;
            }
            return c;
        }
        double y = feet(t).y;
        if (t < ESPERA) {
            double u = sm((t - DENTRO) / (ESPERA - DENTRO));
            return new double[] {0, Mth.lerp(u, .75, 1.1), y + Mth.lerp(u, 2.0, 1.95), Mth.lerp(u, -4.3, -3.1), .2, y + Mth.lerp(u, 1.2, 1.7), Mth.lerp(u, 12, 14), 78};
        }
        double u = .25 * Mth.clamp((t - ESPERA) / (PULO - ESPERA), 0, 1) + .75 * sm((t - DESL) / (PULO - DESL));
        return new double[] {0, Mth.lerp(u, -3, -9), Mth.lerp(u, 31, 38), Mth.lerp(u, 6, -4), 1, Mth.lerp(u, 15, 11), Mth.lerp(u, 62, 56), Mth.lerp(u, 62, 66)};
    }

    private static float yawOf(Vec3 d) {
        return (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG);
    }

    private static float pitchOf(Vec3 d) {
        return (float) (-Mth.atan2(d.y, Math.hypot(d.x, d.z)) * Mth.RAD_TO_DEG);
    }

    public static FaceCutscene.Shot shot(float partial) {
        Open o = mine();
        LocalPlayer p = Minecraft.getInstance().player;
        if (o == null || p == null) {
            return null;
        }
        double t = o.scene();
        if (t < PULO) {
            // he looks ahead through all of it
            p.setYRot(o.yaw);
            p.setXRot(0);
            p.yRotO = p.yBodyRot = p.yBodyRotO = p.yHeadRot = p.yHeadRotO = o.yaw;
            p.xRotO = 0;
            double[] c = film(t);
            Vec3 eye = o.world(c[1], c[2], c[3]), look = o.world(c[4], c[5], c[6]);
            if (t < PRETO + .8) {
                // before the black there still are walls
                eye = clear(p, o.world(0, 1.5, 0), eye);
            }
            Vec3 d = look.subtract(eye);
            float yaw = yawOf(d), pitch = pitchOf(d);
            float k = (float) sm((screen(t) - screen(INI)) / .3);
            if (k < 1) {
                return new FaceCutscene.Shot(o.fromPos.lerp(eye, k), Mth.rotLerp(k, o.fromYaw, yaw), Mth.lerp(k, o.fromPitch, pitch));
            }
            return new FaceCutscene.Shot(eye, yaw, pitch);
        }
        // the jump: over his shoulder, from the city ahead to wherever he looks
        double a = lento((t - PULO) / BACK);
        Vec3 eye = drawn(o, t, p.getPosition(partial)).add(0, p.getEyeHeight(), 0);
        Vec3 ahead = o.world(0, 12, 90).subtract(eye);
        float yaw = Mth.rotLerp((float) a, yawOf(ahead), p.getViewYRot(partial)), pitch = Mth.lerp((float) a, pitchOf(ahead), p.getViewXRot(partial));
        Vec3 d = Vec3.directionFromRotation(pitch, yaw), right = new Vec3(-d.z, 0, d.x).normalize();
        double in = CutsceneCamera.savedType() == CameraType.FIRST_PERSON ? 1 - sm((t - PULO - .5) / .6) : 1;
        Vec3 at = eye.add(d.scale(-Mth.lerp(a, 4.4, 4) * in)).add(right.scale(.95 * in)).add(0, (Mth.lerp(a, .1, .15) + .9 * a * (1 - a)) * in, 0);
        return new FaceCutscene.Shot(clear(p, eye, at), yaw, pitch);
    }

    // As far towards to as nothing stands in the way.
    private static Vec3 clear(Entity who, Vec3 from, Vec3 to) {
        HitResult hit = who.level().clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, who));
        return hit.getType() == HitResult.Type.MISS ? to : hit.getLocation().lerp(from, Math.min(1, .3 / Math.max(.3, hit.getLocation().distanceTo(from))));
    }

    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        Open o = OPEN.isEmpty() || !event.usedConfiguredFov() ? null : mine();
        if (o == null) {
            return;
        }
        double t = o.scene(), own = event.getFOV();
        if (t < PULO) {
            event.setFOV(Mth.lerp(sm((screen(t) - screen(INI)) / .3), own, film(t)[7]));
        } else {
            event.setFOV(Mth.lerp(lento((t - PULO) / BACK), 72, own));
        }
    }

    // ---------- the shake ----------

    private static double jolt(double t, double when, double force, double dies) {
        return t > when ? (when < DENTRO ? .45 : 1) * force * Math.exp(-(t - when) * dies) : 0;
    }

    private static double held(double t, double a, double b, double s) {
        return sm((t - a) / s) * (1 - sm((t - b) / s));
    }

    // How far the camera is knocked this frame, in blocks, or null.
    public static Vec3 shake(float partial) {
        if (OPEN.isEmpty() || elsewhere()) {
            return null;
        }
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double a = 0, clock = 0;
        for (Open o : OPEN) {
            double t = o.scene(), x = o.end();
            double q = .02 * held(t, AFUNDA, 6.2 + DD, .15) + jolt(t, INCHA + .05, .12, 7) + jolt(t, INCHA + .38, .2, 7)
                    + (t < BUM ? .05 * Math.pow(Mth.clamp((t - INCHA - .5) / .8, 0, 1), 2) : 0) + jolt(t, POCA - .02, .5, 7) + jolt(t, BUM, .95, 5)
                    + jolt(t, QUEDA, .75, 5.5) + jolt(t, PILAR + .05, .14, 9) + jolt(t, PILAR + .18, .14, 9) + jolt(t, PILAR + .5, .2, 9) + jolt(t, CORTE, .12, 9)
                    + .05 * held(t, DESL + .2, CHUVA + 1, .5) + jolt(t, CHUVA, .3, 5) + jolt(t, CHUVA + .6, .18, 6) + jolt(t, PULO + SALTO, .14, 9)
                    + .035 * sm((t - COME) / .6) * (FugaRenderer.divina(o.caster) ? 0 : 1 - sm((x - VAZIO) / .6));
            q *= o.weight(cam) * (1 - sm((Math.hypot(cam.x - o.center.x, cam.z - o.center.z) - RADIUS) / 60));
            if (q > a) {
                a = q;
                clock = screen(t);
            }
        }
        a *= FxConfig.shake();
        return a < .001 ? null : new Vec3(wave(clock, 1, 47) * a, wave(clock, 4, 53) * a, wave(clock, 7, 41) * a);
    }

    private static double wave(double t, double k, double f) {
        return Math.sin(t * f + k) * .6 + Math.sin(t * f * 1.73 + k * 2.1) * .4;
    }

    // ---------- the plain version ----------

    // The straight cuts of the plain version, round whoever looks but never on them: black with a white edge.
    private static void plainCuts(net.minecraft.util.RandomSource random, Open o, Vec3 cam, double t) {
        int count = t < CHUVA ? random.nextInt(3) == 0 ? 1 : 0 : 2;
        for (int i = 0; i < count; i++) {
            double far = 10 + 60 * Math.pow(random.nextDouble(), 1.4), a = random.nextDouble() * Math.PI * 2;
            Vec3 at = new Vec3(cam.x + Math.cos(a) * far, o.center.y + 1 + random.nextDouble() * far * .45, cam.z + Math.sin(a) * far);
            if (at.subtract(o.center).horizontalDistance() > RADIUS) {
                continue;
            }
            double turn = random.nextDouble() * Math.PI * 2, lean = (random.nextDouble() - .5) * 1.6;
            Vec3 dir = new Vec3(Math.cos(turn) * Math.cos(lean), Math.sin(lean), Math.sin(turn) * Math.cos(lean));
            float length = (float) (far * (.3 + .5 * random.nextDouble()));
            SukunaCutsRenderer.bar(at, dir, length, length * .02f, 0, .8f, .4f, 0, 1, random.nextInt(65536), false);
        }
    }

    // With a shader pack, or on low effects: no ink and no torn sky, but the Santuário, the pieces of the city and the red.
    static void render(Vec3 cam) {
        if (OPEN.isEmpty() || elsewhere()) {
            return;
        }
        for (Open o : OPEN) {
            float w = o.weight(cam);
            if (w <= 0 || UltCena.aberta(o.caster)) {
                continue;
            }
            double t = o.scene(), x = o.end();
            float red = (float) (sm((t - INI - .1) / .7) * (1 - sm((x - VAZIO - .3) / 2.2)));
            ScreenFx.sustainGrade(11, red * w, 0xFF2238, o.center);
            if (t > BUM) {
                Vec3 at = o.world(0, rise(t) - 34 * sink(x), SHRINE_Z).subtract(cam);
                ShrineModel.world(new Matrix4f().translation((float) at.x, (float) at.y, (float) at.z).rotateY(-o.yaw * Mth.DEG_TO_RAD).scale((float) SCALE), new Vector3f(), 1);
            }
            o.pieces(cam);
        }
    }

    // The end: the Santuário goes back into the ground (0 to 1).
    public static double sink(double end) {
        return lento((end - VAZIO - 1.5) / 1.8);
    }

    // ---------- the Santuário's mesh for ult/AtoAberta ----------

    // color: light, edge, ink and weight; group: which part it moves with (0 the building, 2 the upper jaw, 3 the bones),
    // its material, its own luck. The first lined of the triangles' corners get the ink line.
    public record Shrine(float[] position, float[] normal, float[] color, float[] group, int[] triangles, int lined) {
    }

    private static CompletableFuture<Shrine> shrine;

    // Read on another thread; null until it is there.
    public static Shrine shrine() {
        if (shrine == null) {
            shrine = CompletableFuture.supplyAsync(ShrineOpenScene::cook, net.minecraft.Util.backgroundExecutor()).exceptionally(e -> {
                BattlegroundsMod.LOGGER.error("The open Domain's Santuario could not be read", e);
                return null;
            });
        }
        return shrine.isDone() ? shrine.join() : null;
    }

    private static Shrine cook() {
        EscMesh mesh;
        try {
            mesh = EscModel.read("santuario");
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        int vertices = 0, all = 0, lined = 0;
        for (EscMesh.Part q : mesh.parts) {
            vertices += q.pos().length / 3;
            all += q.tris().length;
            lined += ink(q.mat()) ? q.tris().length : 0;
        }
        float[] p = new float[vertices * 3], n = new float[vertices * 3], c = new float[vertices * 4], g = new float[vertices * 4];
        int[] tris = new int[all];
        int b = 0, i = 0, r = lined;
        for (EscMesh.Part q : mesh.parts) {
            int count = q.pos().length / 3;
            boolean bones = q.mat() == 3 || q.mat() == 4 || q.mat() == 7;
            boolean[] jaw = q.mat() == 6 ? jaw(q) : null;
            System.arraycopy(q.pos(), 0, p, b * 3, count * 3);
            for (int v = 0; v < count; v++) {
                for (int k = 0; k < 3; k++) {
                    n[(b + v) * 3 + k] = q.normal()[v * 3 + k] / 127f;
                    c[(b + v) * 4 + 1 + k] = (q.masks()[v * 5 + 2 + k] & 255) / 255f;
                }
                c[(b + v) * 4] = (q.masks()[v * 5] & 255) / 255f;
                g[(b + v) * 4] = bones ? 3 : jaw != null && jaw[v] ? 2 : 0;
                g[(b + v) * 4 + 1] = q.mat();
                g[(b + v) * 4 + 2] = q.masks()[v * 5 + 1] & 255;
            }
            for (int v : q.tris()) {
                tris[ink(q.mat()) ? i++ : r++] = b + v;
            }
            b += count;
        }
        return new Shrine(p, n, c, g, tris, lined);
    }

    private static boolean ink(int mat) {
        return mat != 7 && mat != 9 && mat != 12;
    }

    // The teeth of the front mouth's upper jaw: whole teeth (what is joined by triangles) whose middle is up and in front.
    private static boolean[] jaw(EscMesh.Part q) {
        float[] p = q.pos();
        int count = p.length / 3;
        int[] of = new int[count];
        for (int i = 0; i < count; i++) {
            of[i] = i;
        }
        for (int i = 0; i < q.tris().length; i += 3) {
            int a = root(of, q.tris()[i]);
            of[root(of, q.tris()[i + 1])] = a;
            of[root(of, q.tris()[i + 2])] = a;
        }
        float[][] sum = new float[count][];
        for (int i = 0; i < count; i++) {
            int r = root(of, i);
            if (sum[r] == null) {
                sum[r] = new float[3];
            }
            sum[r][0] += p[i * 3 + 1];
            sum[r][1] += p[i * 3 + 2];
            sum[r][2]++;
        }
        boolean[] out = new boolean[count];
        for (int i = 0; i < count; i++) {
            float[] s = sum[root(of, i)];
            out[i] = s[0] / s[2] > 4.35f && s[0] / s[2] < 8.5f && s[1] / s[2] > 3.9f;
        }
        return out;
    }

    private static int root(int[] of, int i) {
        while (of[i] != i) {
            of[i] = of[of[i]];
            i = of[i];
        }
        return i;
    }

    // ---------- helpers ----------

    static double sm(double x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static double lento(double x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * x * (x * (x * 6 - 15) + 10);
    }
}
