// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.pacote.Pacote;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// A body animation made by hand in an animation editor, keyframe by keyframe, for a skill:
// assets/soulsbattlegrounds/animations/<skill>.json, in the same shape as Minecraft's own animations:
// {"length": s, "animations": [{"bone": "Right Arm", "target": "rotation" | "position" | "scale",
//   "keyframes": [{"timestamp": s, "target": [x, y, z], "interpolation": "linear" | "catmullrom"}]}]}
// Rotations are degrees and positions pixels, as the editor shows them (x and y flipped into Minecraft's axes). Before the first keyframe a
// channel holds its first value, after the last its last, so the final pose stays as long as the skill wants it.
// Bones: Head, Body, Right Arm, Left Arm, Right Leg, Left Leg (spaces, underscores and case don't matter).
// One more bone, Corpo, turns and moves the WHOLE player around the hips (rotation and position, same axes as the
// others): leaning into a throw, back while charging. It is not a model part: CorpoPose turns the PoseStack with it.
// One more bone, Item, turns what the right hand holds about the wrist (the sword moves): its rotation is degrees in
// the hand's own frame, applied Z then Y then X, with nothing flipped (see SkillAnimations.wrist).
// Optional, for the skill poses made with tools/poses: "soltar": s, where a held skill waits (the time stops there until
// the server says the key was let go, then the rest plays: the throw); "segueMira": true, the head keeps following the
// aim and the body turns with it while the animation plays; "corpoReto": true, only the body turns (the head is the
// animation's own); "livre": s, from when walking off cuts the rest short (the player is free again by then);
// "pernasLivres": true, the legs walk under the move while he moves (a drunk stagger, a finger steering a disc).
public final class KeyframeAnimation {
    private record Keyframe(float time, float x, float y, float z, boolean smooth) {
    }

    // target: 0 rotation, 1 position, 2 scale.
    private record Channel(String bone, int target, Keyframe[] keys) {
    }

    private static final Map<String, Optional<KeyframeAnimation>> CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    private static final float DEG = (float) (Math.PI / 180);

    private final List<Channel> channels;
    private final Keyframe[] wrist;
    private final float length;
    private final float release;
    private final boolean followLook;
    private final boolean squareBody;
    private final float free;
    private final boolean freeLegs;

    private KeyframeAnimation(List<Channel> channels, Keyframe[] wrist, float length, float release, boolean followLook,
            boolean squareBody, float free, boolean freeLegs) {
        this.channels = channels;
        this.wrist = wrist;
        this.length = length;
        this.release = release;
        this.followLook = followLook;
        this.squareBody = squareBody;
        this.free = free;
        this.freeLegs = freeLegs;
    }

    // Seconds where the animation waits for the key to be let go, or -1 when it doesn't.
    public float release() {
        return release;
    }

    // True when the head follows the aim on top of the animation (and the body turns with it).
    public boolean followLook() {
        return followLook;
    }

    // True when the body is kept square with where the entity looks while it plays.
    public boolean squareBody() {
        return squareBody || followLook;
    }

    // Seconds from which walking cuts it short, or -1 when it never does.
    public float free() {
        return free;
    }

    // True when the legs walk under the move while he moves.
    public boolean freeLegs() {
        return freeLegs;
    }

    // Seconds, from the file's "length" (or the last keyframe).
    public float length() {
        return length;
    }

    private float hold = -1;

    // Seconds where the move's pose is last held before the arms come back down to standing: where a clash de poderes
    // holds the body (Stark 2026-12-01: they let go of the pose in a clash, since most moves end back at standing).
    // From the end, past the arms at rest, back up the last way down while it keeps going down. When that lands on
    // barely any pose: the last moment the arms are 85% as far from rest as they ever get. The whole length when no
    // arm moves at all.
    public float hold() {
        if (hold >= 0) {
            return hold;
        }
        float step = 0.025f;
        int n = Math.max(0, (int) Math.ceil(length / step));
        float[] amount = new float[n + 1];
        float most = 0;
        for (int i = 0; i <= n; i++) {
            float t = Math.min(length, i * step);
            for (Channel channel : channels) {
                if (channel.target() == 0 && ("rightarm".equals(channel.bone()) || "leftarm".equals(channel.bone()))) {
                    float[] v = turn(sample(channel.keys(), t), 0);
                    amount[i] += Math.abs(v[0]) + Math.abs(v[1]) + Math.abs(v[2]);
                }
            }
            most = Math.max(most, amount[i]);
        }
        float at = length;
        if (most >= 10) {
            float posed = Math.max(30, most * 0.35f);
            int i = n;
            while (i > 0 && amount[i] < posed) {
                i--;
            }
            while (i > 0 && amount[i - 1] > amount[i] + 1) {
                i--;
            }
            if (amount[i] < posed) {
                i = n;
                while (i > 0 && amount[i] < most * 0.85f) {
                    i--;
                }
            }
            at = Math.min(length, i * step);
        }
        hold = at;
        return at;
    }

    // The hand's turn at this time (radians x, y, z, scaled by weight), or null when the animation doesn't turn it.
    public float[] wrist(float seconds, float weight) {
        if (wrist == null) {
            return null;
        }
        float[] v = turn(sample(wrist, seconds), weight);
        return new float[] {v[0] * DEG * weight, v[1] * DEG * weight, v[2] * DEG * weight};
    }

    // The hand-made animation of this skill, if it has one.
    public static Optional<KeyframeAnimation> of(String skill) {
        return CACHE.computeIfAbsent(skill, KeyframeAnimation::load);
    }

    // All the hand-made animations there are.
    public static List<String> names() {
        List<String> out = new ArrayList<>();
        for (ResourceLocation id : Minecraft.getInstance().getResourceManager().listResources("animations", id -> id.getNamespace().equals(BattlegroundsMod.MODID)
                && id.getPath().endsWith(".json")).keySet()) {
            out.add(id.getPath().substring("animations/".length(), id.getPath().length() - ".json".length()));
        }
        return out;
    }

    private static Optional<KeyframeAnimation> load(String skill) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "animations/" + skill + ".json");
        var resource = Minecraft.getInstance().getResourceManager().getResource(id);
        if (resource.isEmpty()) {
            return Optional.empty();
        }
        try (Reader reader = Pacote.reader(resource.get().open())) {
            return Optional.of(fromJson(JsonParser.parseReader(reader).getAsJsonObject()));
        } catch (Exception e) {
            BattlegroundsMod.LOGGER.error("Bad animation {}", id, e);
            return Optional.empty();
        }
    }

    // Reads an animation in the file's shape (the editor of the Souls Dev builds them live, see override).
    public static KeyframeAnimation fromJson(JsonObject root) {
        List<Channel> channels = new ArrayList<>();
        Keyframe[] wrist = null;
        float end = 0;
        for (JsonElement element : root.getAsJsonArray("animations")) {
            JsonObject anim = element.getAsJsonObject();
            String bone = anim.get("bone").getAsString().toLowerCase().replace(" ", "").replace("_", "");
            String targetName = anim.get("target").getAsString();
            int target = "position".equals(targetName) ? 1 : "scale".equals(targetName) ? 2 : 0;
            List<Keyframe> keys = new ArrayList<>();
            for (JsonElement k : anim.getAsJsonArray("keyframes")) {
                JsonObject key = k.getAsJsonObject();
                JsonArray v = key.getAsJsonArray("target");
                String interpolation = key.has("interpolation") ? key.get("interpolation").getAsString() : "linear";
                keys.add(new Keyframe(key.get("timestamp").getAsFloat(), v.get(0).getAsFloat(), v.get(1).getAsFloat(), v.get(2).getAsFloat(),
                        "catmullrom".equals(interpolation)));
            }
            keys.sort((a, b) -> Float.compare(a.time(), b.time()));
            if (!keys.isEmpty()) {
                end = Math.max(end, keys.get(keys.size() - 1).time());
            }
            if (!keys.isEmpty() && "item".equals(bone)) {
                wrist = keys.toArray(new Keyframe[0]);
            } else if (!keys.isEmpty()) {
                channels.add(new Channel(bone, target, keys.toArray(new Keyframe[0])));
            }
        }
        float length = root.has("length") ? root.get("length").getAsFloat() : end;
        float release = root.has("soltar") ? root.get("soltar").getAsFloat() : -1;
        boolean followLook = root.has("segueMira") && root.get("segueMira").getAsBoolean();
        boolean squareBody = root.has("corpoReto") && root.get("corpoReto").getAsBoolean();
        float free = root.has("livre") ? root.get("livre").getAsFloat() : -1;
        boolean freeLegs = root.has("pernasLivres") && root.get("pernasLivres").getAsBoolean();
        return new KeyframeAnimation(channels, wrist, length, release, followLook, squareBody, free, freeLegs);
    }

    // Dev only (the animation editor of the Souls Dev, never in the released game): this skill plays this animation
    // from now on, in place of its file (null: back to the file). A skill with no file gets one this way too.
    public static void override(String skill, KeyframeAnimation animation) {
        if (animation == null) {
            CACHE.remove(skill);
        } else {
            CACHE.put(skill, Optional.of(animation));
        }
    }

    // The whole body's turn and shift at this time (the Corpo bone), scaled by weight, in the PoseStack's axes before
    // Minecraft flips the model (y up): {x, y, z radians, x, y, z pixels}. Null when the animation has no Corpo bone.
    // Flipping the model turns x and y round, the same as the editor's, so the file's numbers go in as they are.
    public float[] corpo(float seconds, float weight) {
        float[] out = null;
        for (Channel channel : channels) {
            if (!"corpo".equals(channel.bone()) || channel.target() == 2) {
                continue;
            }
            if (out == null) {
                out = new float[6];
            }
            float[] v = sample(channel.keys(), seconds);
            if (channel.target() == 0) {
                v = turn(v, weight);
            }
            int at = channel.target() == 1 ? 3 : 0;
            float k = channel.target() == 1 ? weight : DEG * weight;
            out[at] = v[0] * k;
            out[at + 1] = v[1] * k;
            out[at + 2] = v[2] * k;
        }
        return out;
    }

    // Poses the model at time seconds, weight 0-1 (to blend it out at the end).
    public void apply(HumanoidModel<?> model, float seconds, float weight) {
        for (Channel channel : channels) {
            ModelPart part = part(model, channel.bone());
            if (part == null) {
                continue;
            }
            float[] v = sample(channel.keys(), seconds);
            // The editor's axes are Minecraft's turned half round the forward axis (its x and y point the other way, as
            // in Blockbench), so x and y flip, for both turning and moving.
            if (channel.target() == 2) {
                // (scale is the same on every axis, so nothing flips; 1 is the normal size)
                part.xScale = 1 + (v[0] - 1) * weight;
                part.yScale = 1 + (v[1] - 1) * weight;
                part.zScale = 1 + (v[2] - 1) * weight;
            } else if (channel.target() == 1) {
                part.x -= v[0] * weight;
                part.y -= v[1] * weight;
                part.z += v[2] * weight;
            } else {
                v = turn(v, weight);
                part.xRot -= v[0] * DEG * weight;
                part.yRot -= v[1] * DEG * weight;
                part.zRot += v[2] * DEG * weight;
            }
        }
    }

    // While an animation blends out (weight below 1) its turn is scaled down towards none, so a part that ends turned
    // round a full circle (the 2nd Moon Form ends with the body at 360 degrees and the arms at 200/-187/171, the same
    // pose as 20/7/-9) would spin all the way back on the way out (Stark 2026-11-30: "da mais uma girada bizarra").
    // Every turn here is Z then Y then X, where x, y, z and x+180, 180-y, z+180 are the same pose: blend out from the
    // one of those, each angle taken within -180..180, that is closest to no turn at all. At weight 1 nothing changes.
    static float[] turn(float[] v, float weight) {
        if (weight >= 1) {
            return v;
        }
        float ax = wrap(v[0]), ay = wrap(v[1]), az = wrap(v[2]);
        float bx = wrap(v[0] + 180), by = wrap(180 - v[1]), bz = wrap(v[2] + 180);
        return ax * ax + ay * ay + az * az <= bx * bx + by * by + bz * bz
                ? new float[] {ax, ay, az} : new float[] {bx, by, bz};
    }

    private static float wrap(float degrees) {
        return Mth.wrapDegrees(degrees);
    }

    private static ModelPart part(HumanoidModel<?> model, String bone) {
        return switch (bone) {
            case "head" -> model.head;
            case "body" -> model.body;
            case "rightarm" -> model.rightArm;
            case "leftarm" -> model.leftArm;
            case "rightleg" -> model.rightLeg;
            case "leftleg" -> model.leftLeg;
            default -> null;
        };
    }

    // Like Minecraft's own: linear, or Catmull-Rom through the keyframes around (ends repeated).
    private static float[] sample(Keyframe[] keys, float t) {
        if (t <= keys[0].time()) {
            return values(keys[0]);
        }
        int last = keys.length - 1;
        if (t >= keys[last].time()) {
            return values(keys[last]);
        }
        int i = 0;
        while (i < last - 1 && keys[i + 1].time() <= t) {
            i++;
        }
        Keyframe a = keys[i];
        Keyframe b = keys[i + 1];
        float u = (t - a.time()) / Math.max(1.0E-4f, b.time() - a.time());
        float[] va = values(a);
        float[] vb = values(b);
        float[] out = new float[3];
        if (b.smooth()) {
            float[] v0 = values(keys[Math.max(0, i - 1)]);
            float[] v3 = values(keys[Math.min(last, i + 2)]);
            for (int c = 0; c < 3; c++) {
                out[c] = Mth.catmullrom(u, v0[c], va[c], vb[c], v3[c]);
            }
        } else {
            for (int c = 0; c < 3; c++) {
                out[c] = Mth.lerp(u, va[c], vb[c]);
            }
        }
        return out;
    }

    private static float[] values(Keyframe k) {
        return new float[] {k.x(), k.y(), k.z()};
    }
}
