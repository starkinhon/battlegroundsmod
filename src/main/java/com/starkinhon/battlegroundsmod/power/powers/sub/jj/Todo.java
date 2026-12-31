// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.jj;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Sight;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.fx.Smoke;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.network.PacketDistributor;

// Todo (SubAlma of Jujutsu, tier 6), kit remade with Stark (2026-11-27, preview forja/todo-kit/shinjuku-todo.js v9:
// "do lixo pro bglh foda"). Creative swaps and heavy punches: his X tears the ground into stones (TodoStone) that stay on
// the ground, and every skill of his can use any of them, big or small. His look (clap ring, swap rings, the body copy
// left behind, the marker, the hits) is the preview's own, through TodoNet (Stark's test, 2026-11-28).
// Passive: whoever he swaps with the Z is lost for a moment: the next hit on them is a critical.
// Z Boogie Woogie: tap = a clap and he swaps with whoever he aims at (25 blocks), a person or one of his stones. Hold =
//   marks what he aimed at (A); let go aiming at something else (B) and A and B swap (a stone with an enemy too). Let go
//   at nothing and he swaps with A. A stone in front, the enemy behind: swap and the punch meant for the stone lands on
//   them; they fly back and break the stone on the way.
// X Quebra-Chao: he jumps and punches the ground: a crater, and the earth flies out in stones of every size (4 big, 7
//   medium, 16 pebbles) that fall with real physics (bounce, roll, settle) round the crater, never behind him. The one
//   in front lands between him and the enemy. Whoever is close to the punch is hit and thrown up.
// C Fake Clap: he claps without the technique (stays as it was).
// V Black Flash (needs one of his stones within 2 blocks): 1st V throws it about 15 blocks up. 2nd V aiming at the target
//   before it falls (its flight, about 2 s): the clap swaps the target with the stone; the target drops right onto him,
//   he jumps and punches up. On the contact everything slows and the screen loses its color for 0.6 s, then the Black
//   Flash bursts: black lightning, red waves, the ground under him sinks (twice the X's crater) and the target goes up.
//   No 2nd V in time: the stone smashes and the ult ends without a Black Flash.
// B Bloco Bala (needs one of his stones within 2 blocks): he kicks it at the enemy (up to 30 blocks), straight like a
//   bullet; close to them he claps and swaps with it in the air, the stone drops where he was and he keeps flying with
//   the kick's speed, arriving with a punch.
// Shift+Z Soco Trocado (one of his stones in front, up to 12 blocks): he runs to the stone, claps, the enemy takes the
//   stone's place right in front of his fist and the stone goes where the enemy was; the punch throws them back into it.
// Shift+X Salto (Stark 2026-11-28, Saitama's C as the reference, less destructive): a long low leap to where he aims (4
//   to 22 blocks) and a punch on landing that tears out a smaller set of stones (2 big, 5 medium, 9 pebbles).
// Shift+V Black Flash Garantido (full ult bar): the 50-block dash steered by the aim (stays as it was).
public final class Todo {
    // A stone "glued" to him for the V and the B: within this many blocks of its edge (mobs look further, they don't
    // walk to their stones).
    private static final double REACH = 2;
    private static final double MOB_REACH = 7;
    // The V's throw: about 15 blocks up.
    private static final double THROW_HEIGHT = 15;
    // The most stones of one Todo on the ground at once: past it the oldest crumble (the X used to crumble every old
    // stone; with the Shift+X spreading stones too, Stark wants a field full of them).
    private static final int MAX_STONES = 40;
    // The preview's dust shock (0xd9cdb8) and its red (the Black Flash).
    private static final int DUST = 0xD9CDB8;
    private static final int RED = 0xFF2A3A;
    // Each Todo's V while its stone is up.
    private static final Map<UUID, Flash> FLASH = new HashMap<>();

    private Todo() {
    }

    public static Power create() {
        return new Power("todo", 0x6B4A2E, 1.1f, List.of(
                new Ability(60, 0, Todo::boogie),
                new Ability(300, 0, Todo::quebraChao),
                new Ability(200, 0, Todo::fakeClap),
                new Ability(900, 0, Todo::blackFlash),
                new Ability(360, 0, Todo::blocoBala)),
                Arrays.asList(new Ability(240, 0, Todo::stonePunch), new Ability(320, 0, Todo::leap), null,
                        new Ability(900, 0, Todo::guaranteed), null));
    }

    // ---------- the look (TodoNet) ----------

    // The flat length (SubCommon.flat gives back a unit vector, so its length() was always 1: the V picked the biggest
    // stone, not the nearest, and the stones landed on top of each other; Stark's test 2026-11-28).
    private static double flatLen(Vec3 v) {
        return Math.hypot(v.x, v.z);
    }

    // The flat direction of v, or `or` when v has no flat part.
    private static Vec3 flatDir(Vec3 v, Vec3 or) {
        double l = flatLen(v);
        return l < 1.0E-4 ? or : new Vec3(v.x / l, 0, v.z / l);
    }

    // The preview's hs(): the body's animation stops for that many ticks (the move holds the position itself).
    private static void hitstop(Entity e, int ticks) {
        if (e != null) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new ModPayloads.Hitstop(e.getId(), ticks));
        }
    }

    // The preview's hitFx: flash at pos, shock ring, shake (and the manga frame when big). flags: TodoNet.HIT.
    private static void hit(ServerLevel level, Vec3 pos, boolean big, float shake, int flags) {
        GokuNet.velho(() -> SubNet.send(level, TodoNet.HIT, 0, pos, Vec3.ZERO, big ? 1 : 0, shake, flags));
    }

    private static void shock(ServerLevel level, Vec3 pos, float pow, int color, float shake) {
        GokuNet.velho(() -> SubNet.send(level, TodoNet.SHOCK, 0, pos, Vec3.ZERO, pow, color, shake));
    }

    // The old look's dust (TodoNet.DUST).
    private static void dust(ServerLevel level, int which, Vec3 pos, Vec3 dir, int color, double k) {
        GokuNet.velho(() -> SubNet.send(level, TodoNet.DUST, 0, pos, dir, which, color, (float) k));
    }

    // A moment of the new look (TodoNet says which).
    private static void cena(ServerLevel level, LivingEntity caster, int move, int moment, Vec3 pos, Vec3 dir, float b, float c) {
        GokuNet.cena(level, caster, move, moment, pos, dir, b, c);
    }

    private static void cut(ServerLevel level, LivingEntity caster, int move) {
        cena(level, caster, move, GokuNet.CORTOU, caster.position(), Vec3.ZERO, 0, 0);
    }

    // The body copy left where a person stood before a swap (stones leave none), drifting off the way it came.
    private static void after(ServerLevel level, Entity e, Vec3 from, Vec3 to) {
        if (e instanceof LivingEntity) {
            Vec3 drift = flatDir(from.subtract(to), Vec3.ZERO).scale(0.6).add(0, 0.2, 0);
            SubNet.send(level, TodoNet.AFTER, e.getId(), from, drift, 0, 0, 0);
        }
    }

    // The L brackets on the ground round e for `ticks` (sent again to keep them), turn 1 or -1, pulse: the Shift+V's
    // lock.
    private static void mark(ServerLevel level, Entity e, int ticks, int turn, boolean pulse) {
        SubNet.send(level, TodoNet.MARK, e.getId(), e.position(), Vec3.ZERO, ticks, turn, pulse ? 1 : 0);
    }

    private static void unmark(ServerLevel level, Entity e) {
        if (e != null) {
            SubNet.send(level, TodoNet.MARK, e.getId(), e.position(), Vec3.ZERO, 0, 0, 0);
        }
    }

    // ---------- the swap ----------

    // Swaps two bodies (people or stones): each goes where the other stood, keeping where it looks. lost: the people
    // swapped are left open (the Z's passive).
    static void swap(ServerLevel level, Entity a, Entity b, boolean lost) {
        Vec3 pa = a.position();
        Vec3 pb = b.position();
        after(level, a, pa, pb);
        after(level, b, pb, pa);
        put(a, pb);
        put(b, pa);
        swapFx(level, pa, pb);
        hitstop(a, 1);
        hitstop(b, 1);
        if (lost) {
            lost(a);
            lost(b);
        }
    }

    private static void swapFx(ServerLevel level, Vec3 a, Vec3 b) {
        GokuNet.velho(() -> SubNet.send(level, TodoNet.SWAP, 0, a, b.subtract(a), 0, 0, 0));
    }

    // A body put somewhere by a swap: a person keeps where it looks, a stone falls from there if it has to.
    private static void put(Entity e, Vec3 pos) {
        if (e instanceof TodoStone stone) {
            stone.placeAt(pos);
        } else if (e instanceof LivingEntity living) {
            NrCommon.teleport(living, pos, living.getYRot());
        }
    }

    // The passive: a swapped enemy is lost for a moment and the next hit on them is a critical.
    private static void lost(Entity e) {
        if (e instanceof LivingEntity living && !"todo".equals(JjCommon.power(living))) {
            SubCommon.setState(living, JjCommon.OPEN, 40);
        }
    }

    // The clap: big = the preview's big ring (the held Z, the B, the V, the Shift+Z); fake = the C (no ring).
    private static void clap(LivingEntity caster, ServerLevel level, boolean big, boolean fake) {
        SubCommon.pose(caster, "todo.palma");
        clapFx(caster, level, big, fake);
    }

    // The same clap when the animation playing already has it (the stone move claps and punches in one).
    private static void clapFx(LivingEntity caster, ServerLevel level, boolean big, boolean fake) {
        GokuNet.velho(() -> SubNet.send(level, TodoNet.CLAP, 0, DbCommon.hands(caster), caster.getLookAngle(), big ? 1 : 0, fake ? 1 : 0, 0));
        MoveSound.loose(level, caster.position(), fake ? ModSounds.TODO_PALMA_FALSA : big ? ModSounds.TODO_PALMA_GRANDE : ModSounds.TODO_PALMA);
    }

    // ---------- his stones ----------

    static List<TodoStone> stones(ServerLevel level, LivingEntity caster, double range) {
        return level.getEntitiesOfClass(TodoStone.class, caster.getBoundingBox().inflate(range), s -> s.isAlive() && s.ownedBy(caster));
    }

    // His closest stone glued to him (its edge within REACH), or null.
    private static TodoStone nearStone(ServerLevel level, LivingEntity caster) {
        double reach = caster instanceof Player ? REACH : MOB_REACH;
        TodoStone best = null;
        double bestD = Double.MAX_VALUE;
        for (TodoStone s : stones(level, caster, reach + 2)) {
            double center = flatLen(s.position().subtract(caster.position()));
            double edge = center - s.size() * 0.45 - caster.getBbWidth() * 0.5;
            if (edge <= reach && center < bestD && Math.abs(s.getY() - caster.getY()) < 3) {
                bestD = center;
                best = s;
            }
        }
        return best;
    }

    // What the Z aims at: one of his stones under the crosshair (closer than the person aimed, nothing solid between),
    // else the person aimed, else the closest in front.
    private static Entity swapAim(ServerLevel level, LivingEntity caster, double range) {
        Vec3 eye = caster.getEyePosition();
        Vec3 end = eye.add(caster.getLookAngle().scale(range));
        BlockHitResult wall = Sight.clip(level, new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        double free = wall.getType() == HitResult.Type.MISS ? range : wall.getLocation().distanceTo(eye) + 0.6;
        TodoStone stone = null;
        double stoneD = free;
        for (TodoStone s : stones(level, caster, range)) {
            double d = TodoStone.hitDistance(s, eye, end);
            if (d < stoneD) {
                stoneD = d;
                stone = s;
            }
        }
        LivingEntity aimed = Combat.withAllies(() -> SubCommon.aimed(caster, range));
        if (stone != null && (aimed == null || stoneD < aimed.distanceTo(caster))) {
            return stone;
        }
        if (aimed != null) {
            return aimed;
        }
        return Combat.withAllies(() -> JjCommon.target(caster, range));
    }

    // A new set of n stones is coming: the oldest of his crumble so he never has more than MAX_STONES.
    private static void makeRoom(ServerLevel level, LivingEntity caster, int n) {
        List<TodoStone> mine = new ArrayList<>(stones(level, caster, 160));
        int over = mine.size() + n - MAX_STONES;
        if (over <= 0) {
            return;
        }
        mine.sort(Comparator.comparingInt((TodoStone s) -> s.tickCount).reversed());
        for (int i = 0; i < over && i < mine.size(); i++) {
            mine.get(i).crumble();
        }
    }

    // The top of the ground under `at`, however far down (up to 96 blocks; past that the world's surface there).
    private static double floorBelow(ServerLevel level, Vec3 at) {
        Vec3 from = at.add(0, 1.5, 0);
        HitResult hit = level.clip(new ClipContext(from, from.add(0, -96, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                CollisionContext.empty()));
        if (hit.getType() != HitResult.Type.MISS) {
            return hit.getLocation().y;
        }
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(at.x), Mth.floor(at.z));
    }

    // ---------- Z: Boogie Woogie ----------

    private static boolean boogie(LivingEntity caster, ServerLevel level) {
        // a mate of the group can be swapped too (Combat.withAllies), and one of his stones
        Entity a = swapAim(level, caster, 25);
        if (a == null) {
            SubCommon.warn(caster, "todo.no_target");
            return false;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.locked(caster, a.position())) {
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        int tap = 5;
        int max = 60;
        // what letting go swaps A with now (its marker turns the other way, the preview's B)
        Entity[] cand = {null};
        int[] voice = {0};
        Tasks.add(age -> {
            if (guard.broken()) {
                MoveSound.release(level, voice[0]);
                unmark(level, a);
                unmark(level, cand[0]);
                cut(level, caster, TodoNet.Z_HELD);
                return true;
            }
            boolean holding = SubCommon.held(caster, age, 0) && age < max && a.isAlive();
            if (holding) {
                if (age >= tap) {
                    if (age == tap) {
                        voice[0] = MoveSound.held(level, caster.position(), ModSounds.TODO_SEGURA, 1);
                        cena(level, caster, TodoNet.Z_HELD, 0, a.position(), Vec3.ZERO, a.getId(), 0);
                    }
                    mark(level, a, 4, 1, false);
                    if ((age - tap) % 4 == 0) {
                        // Says what letting go does now (test with friends, 2026-11-25: nobody knew the hold existed).
                        Entity b = swapAim(level, caster, 25);
                        if (b == a) {
                            b = null;
                        }
                        if (b != cand[0]) {
                            unmark(level, cand[0]);
                            cand[0] = b;
                            cena(level, caster, TodoNet.Z_HELD, 1, caster.position(), Vec3.ZERO, b == null ? -1 : b.getId(), 0);
                        }
                        if (b != null) {
                            SubCommon.warn(caster, "todo.hold_swap", a.getDisplayName(), b.getDisplayName());
                        } else {
                            SubCommon.warn(caster, "todo.hold_mark", a.getDisplayName());
                        }
                    }
                    if (cand[0] != null && cand[0].isAlive()) {
                        mark(level, cand[0], 4, -1, false);
                    }
                }
                return false;
            }
            MoveSound.release(level, voice[0]);
            unmark(level, a);
            unmark(level, cand[0]);
            if (!a.isAlive() || com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.locked(caster, a.position())) {
                cut(level, caster, TodoNet.Z_HELD);
                return true;
            }
            clap(caster, level, age >= tap, false);
            SubCommon.busy(caster, 4);
            Entity b = age >= tap ? swapAim(level, caster, 25) : null;
            Entity other = b != null && b != a ? b : caster;
            Vec3 was = a.position();
            Vec3 to = other.position().subtract(was);
            if (b != null && b != a) {
                swap(level, a, b, true);
            } else {
                swap(level, caster, a, true);
                // A mob that loses sight of him for a moment.
                if (a instanceof Mob mob && mob.getTarget() == caster) {
                    Stun.apply(mob, 6);
                }
            }
            if (age >= tap) {
                cena(level, caster, TodoNet.Z_HELD, 2, was, to, other.getId(), 0);
            } else {
                cena(level, caster, TodoNet.Z, 0, DbCommon.hands(caster), caster.getLookAngle(), a.getId(), caster.getId());
            }
            return true;
        });
        return true;
    }

    // ---------- X: Quebra-Chao ----------

    private static boolean quebraChao(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 fwd = flatDir(caster.getLookAngle(), Vec3.directionFromRotation(0, caster.getYRot()));
        Vec3 right = new Vec3(-fwd.z, 0, fwd.x);
        Vec3 start = caster.position();
        Vec3 hop = start.add(fwd.scale(0.9));
        Vec3 c0 = SubCommon.ground(level, start.add(fwd.scale(2)));
        int jump = 8;
        // the preview's hs(0.12) on the punch: he stays on the ground punch for 2 ticks
        int stop = 2;
        Vec3[] at = {start};
        SubCommon.pose(caster, "todo.salto");
        MoveSound.own(level, caster.position(), ModSounds.TODO_QC_SALTA);
        SubCommon.busy(caster, jump + stop + 8);
        JjCommon.carry(caster, jump + stop, at);
        Tasks.add(age -> {
            if (guard.broken()) {
                SubCommon.cutPose(caster, "todo.");
                Freeze.free(caster);
                return true;
            }
            if (age < jump) {
                float k = (age + 1) / (float) jump;
                at[0] = start.lerp(hop, SubCommon.smooth(k)).add(0, 1.3 * Math.sin(Math.PI * k), 0);
                if (age == jump - 3) {
                    SubCommon.pose(caster, "todo.soco_chao");
                }
                return false;
            }
            if (age == jump) {
                punchGround(caster, level, c0, fwd, right, new float[] {1.45f, 1.25f, 1.6f, 1.3f}, 7, 16, 3, 2, 2.3, 1.3);
                hitstop(caster, stop);
                return false;
            }
            if (age < jump + stop) {
                return false;
            }
            Freeze.free(caster);
            return true;
        });
        return true;
    }

    // The fist in the ground: crater (r, deep), hit round it, and the stones fly. big: the sizes of the big ones; then
    // med medium and small pebbles; front: the big one that lands in front; back: how far behind c0 he stands.
    private static void punchGround(LivingEntity caster, ServerLevel level, Vec3 c0, Vec3 fwd, Vec3 right, float[] big, int med, int small,
            int front, double back, double r, double deep) {
        punchGround(caster, level, c0, fwd, right, big, med, small, front, back, r, deep, 4);
    }

    // hitR: the hit round the crater (0: none here, the caller hits in its own way)
    private static void punchGround(LivingEntity caster, ServerLevel level, Vec3 c0, Vec3 fwd, Vec3 right, float[] big, int med, int small,
            int front, double back, double r, double deep, double hitR) {
        BlockState earth = earth(level, c0);
        // the preview: hitFx big, shake 1.2, the white manga frame and the speed lines; the dust rolling out on the ground
        hit(level, c0.add(0, 0.3, 0), true, 1.2f, 1);
        dust(level, TodoNet.WAVE, c0, Vec3.ZERO, Smoke.groundColor(level, c0), 0.45);
        cena(level, caster, hitR <= 0 ? TodoNet.SHIFT_X : TodoNet.X, hitR <= 0 ? 1 : 0, c0, fwd, 0, 0);
        // hitR 0: the leap's, with the ring breaking open after it.
        MoveSound.loose(level, c0, hitR <= 0 ? ModSounds.TODO_SALTO_CAI : ModSounds.TODO_QC_SOCO);
        JjCommon.crater(level, c0, r, deep, 0);
        for (LivingEntity e : hitR <= 0 ? List.<LivingEntity>of() : Combat.inRadius(level, c0.add(0, 0.5, 0), hitR, caster)) {
            double d = e.position().distanceTo(c0);
            float k = (float) (1 - 0.5 * Math.min(1, d / hitR));
            Combat.hurt(caster, e, 9 * k);
            Stun.apply(e, 25);
            Combat.pushFrom(e, c0.subtract(fwd.scale(0.5)), 0.7 * k, 0.55 * k + 0.2);
        }
        int n = big.length + med + small;
        makeRoom(level, caster, n);
        float[] sizes = new float[n];
        for (int i = 0; i < n; i++) {
            sizes[i] = i < big.length ? big[i] : i < big.length + med ? 0.7f + 0.3f * SubCommon.RANDOM.nextFloat()
                    : 0.28f + 0.24f * SubCommon.RANDOM.nextFloat();
        }
        List<Vec3> lands = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            lands.add(landing(level, c0, fwd, right, sizes, lands, i, front, back));
        }
        for (int i = 0; i < n; i++) {
            Vec3 from = c0.add((SubCommon.RANDOM.nextDouble() - 0.5) * 1.6, 0.15, (SubCommon.RANDOM.nextDouble() - 0.5) * 1.6);
            TodoStone s = TodoStone.create(level, caster, from, sizes[i], stoneState(earth, sizes[i]));
            double t = (0.75 + 0.35 * SubCommon.RANDOM.nextDouble()) * 20;
            Vec3 d = lands.get(i).subtract(from);
            double vy = (d.y + 0.6 + TodoStone.GRAVITY * t * (t + 1) * 0.5) / t;
            level.addFreshEntity(s);
            s.launch(new Vec3(d.x / t, vy, d.z / t), false);
        }
    }

    // Where stone i lands: round the crater, never behind him nor on him, not on the way of the big one in front, and
    // never on top of another stone.
    private static Vec3 landing(ServerLevel level, Vec3 c0, Vec3 fwd, Vec3 right, float[] sizes, List<Vec3> lands, int i, int front,
            double back) {
        Vec3 me = c0.subtract(fwd.scale(back));
        if (i == front) {
            return SubCommon.ground(level, me.add(fwd.scale(5.6)).add(right.scale(0.25)));
        }
        Vec3 best = null;
        for (int k = 0; k < 60; k++) {
            double a = -Math.PI / 2 + (SubCommon.RANDOM.nextDouble() - 0.5) * Math.PI * 1.5;
            boolean big = sizes[i] > 0.6f;
            double r = (big ? 3.2 : 2.6) + SubCommon.RANDOM.nextDouble() * (big ? 2.6 : 4.4);
            double side = Math.cos(a) * r * 1.15;
            double ahead = back - Math.sin(a) * r;
            if (ahead < 0.6 && Math.abs(side) < 1.6) {
                continue;
            }
            if (Math.abs(side) < 1.2 && ahead > 4 && ahead < 7.5) {
                continue;
            }
            Vec3 p = me.add(right.scale(side)).add(fwd.scale(ahead));
            best = p;
            boolean apart = true;
            for (int j = 0; j < lands.size(); j++) {
                if (flatLen(lands.get(j).subtract(p)) <= (sizes[i] + sizes[j]) * 0.62) {
                    apart = false;
                    break;
                }
            }
            if (apart) {
                break;
            }
        }
        if (best == null) {
            best = me.add(fwd.scale(4)).add(right.scale(i % 2 == 0 ? 3 : -3));
        }
        return SubCommon.ground(level, best);
    }

    // The earth torn out: the block under the punch, as loose earth (grass comes out as dirt), or dirt.
    private static BlockState earth(ServerLevel level, Vec3 c0) {
        BlockPos under = BlockPos.containing(c0).below();
        BlockState state = level.getBlockState(under);
        if (state.isAir() || BlockRules.keeps(state) || state.getDestroySpeed(level, under) < 0 || !state.getFluidState().isEmpty()
                || !state.isCollisionShapeFullBlock(level, under)) {
            return Blocks.DIRT.defaultBlockState();
        }
        if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM) || state.is(Blocks.DIRT_PATH)
                || state.is(Blocks.FARMLAND)) {
            return Blocks.DIRT.defaultBlockState();
        }
        return state.getBlock().defaultBlockState();
    }

    // The pebbles come out a little rougher than the big chunks.
    private static BlockState stoneState(BlockState earth, float size) {
        if (size < 0.6f && SubCommon.RANDOM.nextFloat() < 0.35f) {
            if (earth.is(Blocks.DIRT)) {
                return Blocks.COARSE_DIRT.defaultBlockState();
            }
            if (earth.is(Blocks.STONE) || earth.is(Blocks.DEEPSLATE)) {
                return Blocks.COBBLESTONE.defaultBlockState();
            }
        }
        return earth;
    }

    // ---------- Shift+X: Salto ----------

    // A long low leap to the ground he aims at and a punch there (Saitama's C as the reference, smaller crater): one more
    // way to spread stones over the field.
    private static boolean leap(LivingEntity caster, ServerLevel level) {
        Vec3 start = caster.position();
        Vec3 look = caster.getLookAngle();
        Vec3 fwd = flatDir(look, Vec3.directionFromRotation(0, caster.getYRot()));
        Vec3 aim;
        if (caster instanceof Player) {
            Vec3 eye = caster.getEyePosition();
            BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(28)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                    caster));
            aim = hit.getType() == HitResult.Type.MISS ? eye.add(look.scale(28)) : hit.getLocation();
        } else {
            LivingEntity t = JjCommon.target(caster, 30);
            aim = t != null ? t.position() : start.add(fwd.scale(10));
        }
        Vec3 dir = flatDir(aim.subtract(start), fwd);
        double d = Mth.clamp(flatLen(aim.subtract(start)), 4, 22);
        Vec3 goal = start.add(dir.scale(d));
        double top = Math.max(start.y, aim.y) + 3;
        Vec3 land0 = new Vec3(goal.x, floorBelow(level, new Vec3(goal.x, top, goal.z)), goal.z);
        if (land0.y < start.y - 24) {
            land0 = new Vec3(goal.x, start.y, goal.z);
        }
        Vec3 right = new Vec3(-dir.z, 0, dir.x);
        int time = (int) Math.round(Mth.clamp(6 + 0.5 * d, 8, 18));
        double h = Math.min(4.6, 1.2 + 0.16 * d);
        int stop = 2;
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3[] at = {start};
        Vec3[] land = {land0};
        int[] down = {-1};
        int color = Smoke.groundColor(level, start);
        NrCommon.teleport(caster, start, NrCommon.yawTo(start, goal));
        SubCommon.pose(caster, "todo.salto");
        SubCommon.busy(caster, time + stop + 6);
        Freeze.hold(caster, time + stop + 2, x -> at[0]);
        // the push off: dust kicked back and a small dust shock under him
        dust(level, TodoNet.KICK, start, dir.scale(-1), color, 1.3);
        cena(level, caster, TodoNet.SHIFT_X, 0, start, dir, 0, 0);
        shock(level, start, 0.3f, DUST, 0.3f);
        MoveSound.own(level, start, ModSounds.TODO_SALTO_VOA);
        Tasks.add(age -> {
            caster.fallDistance = 0;
            if (guard.broken()) {
                SubCommon.cutPose(caster, "todo.");
                Freeze.free(caster);
                if (down[0] < 0) {
                    cut(level, caster, TodoNet.SHIFT_X);
                }
                return true;
            }
            if (down[0] < 0) {
                float k = (age + 1) / (float) time;
                Vec3 next = start.lerp(land[0], k).add(0, h * Math.sin(Math.PI * k), 0);
                // a wall on the way: he comes down where he is
                boolean wall = SubCommon.solid(level, next.add(0, 0.4, 0)) || SubCommon.solid(level, next.add(0, caster.getBbHeight() - 0.2, 0));
                if (wall) {
                    land[0] = SubCommon.ground(level, at[0]);
                    next = land[0];
                }
                at[0] = next;
                dust(level, TodoNet.DASH, at[0], dir, color, 99);
                if (age == time - 3) {
                    SubCommon.pose(caster, "todo.soco_chao");
                }
                if (age < time - 1 && !wall) {
                    return false;
                }
                at[0] = land[0];
                down[0] = age;
                Vec3 c0 = SubCommon.ground(level, land[0].add(dir.scale(1.1)));
                // more than the X (Stark 2026-11-29: "tá destruindo menos que o X normal... sem profundidade"): a crater 3.6
                // wide and 2.4 deep, then a shock wave through the ground that breaks it open in a ring out to 7.5 blocks and
                // hits whoever it passes (area damage, no need to land on them)
                punchGround(caster, level, c0, dir, right, new float[] {1.5f, 1.6f, 1.35f, 1.45f}, 7, 14, 1, 1.1, 3.6, 2.4, 0);
                shockWave(caster, level, c0);
                hitstop(caster, stop);
                return false;
            }
            if (age - down[0] < stop) {
                return false;
            }
            Freeze.free(caster);
            return true;
        });
        return true;
    }

    // The Shift+X's shock wave: a ring running out through the ground from c0 (1 to WAVE_R blocks in WAVE_T ticks),
    // breaking it open as it goes (small pits all round the ring) and hitting everyone it passes once: damage, stun, thrown
    // out and up. Area damage: where the ground breaks, it hurts.
    private static final double WAVE_R = 7.5;
    private static final int WAVE_T = 7;

    private static void shockWave(LivingEntity caster, ServerLevel level, Vec3 c0) {
        java.util.Set<LivingEntity> hit = new java.util.HashSet<>();
        shock(level, c0.add(0, 0.3, 0), 1.0f, DUST, 1.3f);
        dust(level, TodoNet.WAVE, c0, Vec3.ZERO, Smoke.groundColor(level, c0), 0.8);
        Tasks.add(age -> {
            double r0 = 1 + (WAVE_R - 1) * age / (double) WAVE_T;
            double r1 = 1 + (WAVE_R - 1) * Math.min(1, (age + 1) / (double) WAVE_T);
            // the ground breaking open along the ring
            int pits = (int) Math.round(r1 * 2.4);
            double spin = SubCommon.RANDOM.nextDouble() * Math.PI * 2;
            for (int i = 0; i < pits; i++) {
                double a = spin + i * Math.PI * 2 / pits;
                Vec3 p = SubCommon.ground(level, c0.add(Math.cos(a) * r1, 1.5, Math.sin(a) * r1));
                JjCommon.crater(level, p, 1.0 + 0.4 * SubCommon.RANDOM.nextDouble(), 0.7 + 0.8 * (1 - r1 / WAVE_R), age % 2 == 0 ? 1 : 0);
            }
            for (LivingEntity e : Combat.inRadius(level, c0.add(0, 0.5, 0), r1 + 0.8, caster)) {
                double d = flatLen(e.position().subtract(c0));
                if (d < r0 - 1.2 || !hit.add(e) || Math.abs(e.getY() - c0.y) > 3.5) {
                    continue;
                }
                float k = (float) (1 - 0.45 * d / WAVE_R);
                Combat.hurt(caster, e, 11 * k);
                Stun.apply(e, 25);
                Combat.pushFrom(e, c0, 0.9 * k, 0.6 * k + 0.25);
                hitstop(e, 2);
                shock(level, Combat.center(e), 0.4f, DUST, 0.4f);
            }
            return age >= WAVE_T;
        });
    }

    // ---------- Shift+Z: Soco Trocado ----------

    // The stone for the Shift+Z: the one under the crosshair, else his stone closest to the aim in front of him (12
    // blocks).
    private static TodoStone frontStone(ServerLevel level, LivingEntity caster) {
        double range = 12;
        if (swapAim(level, caster, range) instanceof TodoStone s) {
            return s;
        }
        Vec3 fwd = flatDir(caster.getLookAngle(), Vec3.directionFromRotation(0, caster.getYRot()));
        TodoStone best = null;
        double bestDot = 0.7;
        for (TodoStone s : stones(level, caster, range)) {
            Vec3 off = s.position().subtract(caster.position());
            double l = flatLen(off);
            if (l > range || Math.abs(off.y) > 4) {
                continue;
            }
            double dot = l < 1.0E-3 ? 1 : (off.x * fwd.x + off.z * fwd.z) / l;
            if (dot > bestDot) {
                bestDot = dot;
                best = s;
            }
        }
        return best;
    }

    // He runs to a stone and claps: the enemy takes the stone's place right in front of his fist, the stone goes where
    // the enemy was, and the punch throws them back into it (the preview's Z on a stone, as one move).
    private static boolean stonePunch(LivingEntity caster, ServerLevel level) {
        TodoStone stone = frontStone(level, caster);
        if (stone == null) {
            SubCommon.warn(caster, "todo.sem_pedra_frente");
            return false;
        }
        LivingEntity t = SubCommon.aimed(caster, 30);
        if (t == null) {
            t = JjCommon.target(caster, 30);
        }
        if (t == null) {
            SubCommon.warn(caster, "todo.no_target");
            return false;
        }
        LivingEntity target = t;
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 start = caster.position();
        Vec3 fwd = flatDir(stone.position().subtract(start), flatDir(caster.getLookAngle(), new Vec3(0, 0, 1)));
        // he stops just short of the stone, facing it (a stone right at his feet: he stays where he is)
        Vec3 near = stone.position().subtract(fwd.scale(0.6 + 0.5 * stone.size()));
        Vec3 runTo = flatLen(stone.position().subtract(start)) < 0.6 + 0.5 * stone.size() ? start : SubCommon.ground(level, near);
        int run = 7;
        int swapAt = 9;
        int punchAt = 12;
        int stop = 3;
        Vec3[] at = {start};
        Vec3[] tAt = {null};
        int color = Smoke.groundColor(level, start);
        NrCommon.teleport(caster, start, NrCommon.yawTo(start, stone.position()));
        SubCommon.pose(caster, "todo.pedra_corre");
        MoveSound.own(level, caster.position(), ModSounds.TODO_PED_CORRE);
        SubCommon.busy(caster, punchAt + stop + 4);
        Freeze.hold(caster, punchAt + stop + 2, x -> at[0]);
        Vec3 from = runTo;
        Tasks.add(age -> {
            boolean gone = guard.broken() || !target.isAlive();
            if (gone || (age <= swapAt && !stone.isAlive())) {
                SubCommon.cutPose(caster, "todo.");
                Freeze.free(caster);
                if (tAt[0] != null) {
                    Freeze.free(target);
                    cut(level, caster, TodoNet.SHIFT_Z);
                }
                return true;
            }
            if (age < run) {
                at[0] = start.lerp(from, SubCommon.smooth((age + 1) / (float) run));
                dust(level, TodoNet.DASH, at[0], fwd, color, age);
                return false;
            }
            if (age == run) {
                SubCommon.pose(caster, "todo.pedra_bate");
                return false;
            }
            if (age == swapAt) {
                clapFx(caster, level, true, false);
                Vec3 tOld = target.position();
                Vec3 spot = stone.position();
                after(level, target, tOld, spot);
                swapFx(level, tOld, spot);
                stone.placeAt(tOld);
                tAt[0] = spot;
                cena(level, caster, TodoNet.SHIFT_Z, 0, DbCommon.hands(caster), fwd, target.getId(), 0);
                NrCommon.teleport(target, spot, NrCommon.yawTo(spot, at[0]));
                Freeze.hold(target, punchAt - swapAt + stop + 2, x -> tAt[0]);
                lost(target);
                hitstop(caster, 1);
                hitstop(target, 1);
                return false;
            }
            if (age < punchAt) {
                return false;
            }
            if (age == punchAt) {
                Vec3 c = JjCommon.contact(caster, target);
                Defense.breakGuard(target, caster);
                Combat.hurt(caster, target, 13);
                Stun.apply(target, 25);
                // the preview: hs 0.15, hitFx big, shake 1.4, the manga frame and the speed lines
                hit(level, c, true, 1.4f, 1);
                cena(level, caster, TodoNet.SHIFT_Z, 1, c, fwd, 0, 0);
                hitstop(caster, stop);
                hitstop(target, stop);
                MoveSound.loose(level, c, ModSounds.TODO_SOCO);
                return false;
            }
            if (age < punchAt + stop) {
                return false;
            }
            // thrown back along the run, into the stone (it breaks on the way: TodoStone.smashedThrough)
            Freeze.free(caster);
            Freeze.free(target);
            target.setDeltaMovement(fwd.scale(1.35).add(0, 0.25, 0));
            target.hurtMarked = true;
            return true;
        });
        return true;
    }

    // ---------- V: Black Flash ----------

    private static final class Flash {
        final TodoStone stone;
        final SubCommon.Guard guard;
        boolean swapped;

        Flash(TodoStone stone, SubCommon.Guard guard) {
            this.stone = stone;
            this.guard = guard;
        }
    }

    private static boolean blackFlash(LivingEntity caster, ServerLevel level) {
        if (FLASH.containsKey(caster.getUUID())) {
            return false;
        }
        TodoStone stone = nearStone(level, caster);
        if (stone == null) {
            SubCommon.warn(caster, "todo.sem_pedra");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        int toss = 6;
        SubCommon.pose(caster, "todo.arranca");
        SubCommon.busy(caster, toss + 4);
        Freeze.holdLookFree(caster, toss + 2);
        // (the throw at 6 is in it)
        MoveSound.own(level, caster.position(), ModSounds.TODO_BF_ARRANCA);
        Flash flash = new Flash(stone, guard);
        FLASH.put(caster.getUUID(), flash);
        boolean mob = !(caster instanceof Player);
        Tasks.add(age -> {
            if (FLASH.get(caster.getUUID()) != flash) {
                return true;
            }
            if (guard.broken() || !stone.isAlive()) {
                SubCommon.cutPose(caster, "todo.");
                FLASH.remove(caster.getUUID());
                Freeze.free(caster);
                cut(level, caster, TodoNet.V);
                return true;
            }
            if (age == toss) {
                // Straight up over his head: the stone comes down where he stands (the real offset: flat() is a unit
                // vector and sent it a block off to the side).
                double vy = Math.sqrt(2 * TodoStone.GRAVITY * THROW_HEIGHT);
                double flight = 2 * vy / TodoStone.GRAVITY;
                Vec3 off = caster.position().subtract(stone.position());
                stone.launch(new Vec3(off.x / flight, vy, off.z / flight), false);
                // the preview: shake 0.4, a dust shock 0.3
                shock(level, stone.position(), 0.3f, DUST, 0.4f);
                cena(level, caster, TodoNet.V, 0, stone.position(), Vec3.ZERO, stone.getId(), 0);
                return false;
            }
            if (age < toss + 2 || flash.swapped) {
                return flash.swapped;
            }
            if (stone.resting() || stone.onGround()) {
                // Too late: it smashes and the ult ends with no Black Flash.
                FLASH.remove(caster.getUUID());
                stone.crumble();
                cena(level, caster, TodoNet.V, 5, stone.position(), Vec3.ZERO, 0, 0);
                SubCommon.warn(caster, "todo.bf_perdeu");
                return true;
            }
            double vy = stone.getDeltaMovement().y;
            if (mob && vy < 0.1 && JjCommon.target(caster, 30) != null) {
                press(caster, level, flash);
                return true;
            }
            if (caster instanceof Player && age % 3 == 0) {
                double left = (vy + Math.sqrt(Math.max(0, vy * vy + 2 * TodoStone.GRAVITY * Math.max(0, stone.getY() - caster.getY())))) / TodoStone.GRAVITY;
                SubCommon.warn(caster, "todo.bf_espera", String.format(java.util.Locale.ROOT, "%.1f", left / 20));
            }
            return false;
        });
        return true;
    }

    // V again (players) while the stone is up: the swap. True when the press was taken.
    public static boolean flashPress(ServerPlayer player) {
        Flash flash = FLASH.get(player.getUUID());
        if (flash == null || !(player.level() instanceof ServerLevel level)) {
            return false;
        }
        if (!flash.swapped && flash.stone.isAlive() && !flash.stone.resting()) {
            press(player, level, flash);
        }
        return true;
    }

    // Where the target lands after the V's swap: right over his head at the stone's height (minus 1), under any ceiling.
    private static Vec3 overHead(ServerLevel level, LivingEntity caster, LivingEntity t, double y) {
        Vec3 from = caster.getEyePosition();
        Vec3 want = new Vec3(caster.getX(), y, caster.getZ());
        double floor = caster.getY() + caster.getBbHeight() + 0.3;
        HitResult up = level.clip(new ClipContext(from, want.add(0, t.getBbHeight(), 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                CollisionContext.empty()));
        if (up.getType() != HitResult.Type.MISS) {
            y = Math.min(y, up.getLocation().y - t.getBbHeight() - 0.1);
        }
        return new Vec3(want.x, Math.max(floor, y), want.z);
    }

    // The 2nd V: the target and the stone swap, the target drops onto him and he goes up to meet it.
    private static void press(LivingEntity caster, ServerLevel level, Flash flash) {
        LivingEntity t = JjCommon.target(caster, 30);
        if (t == null) {
            SubCommon.warn(caster, "todo.no_target");
            return;
        }
        flash.swapped = true;
        TodoStone stone = flash.stone;
        SubCommon.Guard guard = flash.guard;
        clap(caster, level, true, false);
        Vec3 a = t.position();
        Vec3 b = stone.position();
        // the target comes in right over him, keeping the stone's fall (Stark 2026-11-28: it used to land a block off)
        Vec3[] tVel = {new Vec3(0, stone.getDeltaMovement().y, 0)};
        Vec3[] tAt = {overHead(level, caster, t, b.y - 1)};
        after(level, t, a, tAt[0]);
        swapFx(level, a, b);
        stone.placeAt(a);
        NrCommon.teleport(t, tAt[0], t.getYRot());
        cena(level, caster, TodoNet.V, 1, tAt[0], Vec3.ZERO, t.getId(), 0);
        hitstop(caster, 1);
        hitstop(t, 1);
        int maxFall = 70;
        int slow = 12;
        int stop = 4;
        int total = maxFall + slow + stop + 4;
        Vec3[] cAt = {caster.position()};
        Vec3[] cVel = {Vec3.ZERO};
        int[] phase = {0};
        int[] mark = {0};
        Vec3[] hitP = {null};
        Freeze.hold(t, total, age -> tAt[0]);
        Freeze.holdLookFree(caster, total, age -> cAt[0]);
        SubCommon.busy(caster, total + 2);
        caster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, total + 6, 3, false, false));
        Tasks.add(age -> {
            boolean gone = guard.broken() || !t.isAlive();
            if (gone || age > total - 2) {
                SubCommon.cutPose(caster, "todo.");
                FLASH.remove(caster.getUUID());
                Freeze.free(t);
                Freeze.free(caster);
                SubNet.send(level, TodoNet.SQUASH, t.getId(), t.position(), Vec3.ZERO, 0, 0, 0);
                t.fallDistance = 0;
                cut(level, caster, TodoNet.V);
                return true;
            }
            t.fallDistance = 0;
            caster.fallDistance = 0;
            if (phase[0] == 0) {
                // The target drops, keeping the stone's fall.
                tVel[0] = tVel[0].add(0, -TodoStone.GRAVITY, 0);
                tAt[0] = tAt[0].add(tVel[0]);
                double h = tAt[0].y - cAt[0].y;
                if (age == 4) {
                    SubCommon.pose(caster, "todo.mola");
                }
                if (h < 4.2 && tVel[0].y < 0) {
                    // He jumps to meet it (straight under it: only the little it is off to the side).
                    Vec3 to = tAt[0].subtract(cAt[0]);
                    cVel[0] = new Vec3(Mth.clamp(to.x * 0.25, -0.2, 0.2), 0.55, Mth.clamp(to.z * 0.25, -0.2, 0.2));
                    SubCommon.pose(caster, "todo.gancho");
                    MoveSound.own(level, cAt[0], ModSounds.TODO_BF_PULA);
                    cena(level, caster, TodoNet.V, 2, cAt[0], Vec3.ZERO, 0, 0);
                    phase[0] = 1;
                    mark[0] = age;
                }
                if (h < 0.5) {
                    phase[0] = 1;
                    mark[0] = age;
                }
                return false;
            }
            if (phase[0] == 1) {
                cVel[0] = cVel[0].add(0, -TodoStone.GRAVITY, 0);
                cAt[0] = cAt[0].add(cVel[0]);
                tVel[0] = tVel[0].add(0, -TodoStone.GRAVITY, 0);
                tAt[0] = tAt[0].add(tVel[0]);
                Vec3 fist = cAt[0].add(0, caster.getBbHeight() + 0.8, 0);
                boolean touch = fist.distanceTo(tAt[0].add(0, 0.8, 0)) < 1.4 || tAt[0].y - cAt[0].y < caster.getBbHeight() + 0.4
                        || age - mark[0] > 10;
                if (!touch) {
                    return false;
                }
                // The contact: real slow motion for 0.6 s, the screen loses its color, the target squashed on the fist.
                tAt[0] = new Vec3(tAt[0].x, Math.max(tAt[0].y, cAt[0].y + caster.getBbHeight() + 0.3), tAt[0].z);
                hitP[0] = tAt[0].add(0, 0.6, 0);
                phase[0] = 2;
                mark[0] = age;
                SubNet.send(level, Jj2Net.TODO_GRAY, caster.getId(), hitP[0], new Vec3(0, 1, 0), slow, 0, 0);
                cena(level, caster, TodoNet.V, 3, hitP[0], Vec3.ZERO, slow, 0);
                SubNet.send(level, TodoNet.SQUASH, t.getId(), hitP[0], Vec3.ZERO, slow, 0, 0);
                hitstop(caster, slow);
                hitstop(t, slow);
                Defense.breakGuard(t, caster);
                Combat.hurt(caster, t, 10);
                MoveSound.own(level, hitP[0], ModSounds.TODO_BF_TOCA);
                return false;
            }
            int k = age - mark[0];
            if (k < slow) {
                // Slow motion: both drift up a hair.
                cAt[0] = cAt[0].add(0, 0.0024, 0);
                tAt[0] = tAt[0].add(0, 0.0024, 0);
                return false;
            }
            if (k == slow) {
                // The Black Flash: black lightning up and to the sides, the red flash and shocks, the crater twice the X's.
                Vec3 up = new Vec3(0, 1, 0);
                Vec3 side = flatDir(caster.getLookAngle(), new Vec3(0, 0, 1));
                Vec3 r = new Vec3(-side.z, 0.35, side.x).normalize();
                Vec3 l = new Vec3(side.z, 0.35, -side.x).normalize();
                Itadori.sendFlash(level, new ModPayloads.BlackFlash(21, caster.getId(), hitP[0], up, 1f, 6));
                Itadori.sendFlash(level, new ModPayloads.BlackFlash(22, caster.getId(), hitP[0], up, 1f, 0));
                Itadori.sendFlash(level, new ModPayloads.BlackFlash(22, caster.getId(), hitP[0], r, 1f, 0));
                Itadori.sendFlash(level, new ModPayloads.BlackFlash(22, caster.getId(), hitP[0], l, 1f, 0));
                // the Black Flash's own impact frame stays the one frame (no second red frame over it)
                hit(level, hitP[0], false, 2.2f, 1 | 2 | 4);
                shock(level, hitP[0], 1.6f, RED, 0);
                Vec3 g = SubCommon.ground(level, cAt[0]);
                shock(level, g, 1.2f, RED, 0);
                JjCommon.crater(level, g, 4.6, 2.6, 24);
                dust(level, TodoNet.WAVE, g, Vec3.ZERO, Smoke.groundColor(level, g), 0.6);
                cena(level, caster, TodoNet.V, 4, hitP[0], g.subtract(hitP[0]), 0, 0);
                hitstop(caster, stop);
                hitstop(t, stop);
                MoveSound.loose(level, hitP[0], ModSounds.TODO_BF_SOLTA);
                return false;
            }
            if (k < slow + stop) {
                return false;
            }
            FLASH.remove(caster.getUUID());
            Freeze.free(t);
            Freeze.free(caster);
            Combat.hurtMagic(caster, t, 18);
            Stun.apply(t, 40);
            t.setDeltaMovement(0, 1.5, 0);
            t.hurtMarked = true;
            caster.setDeltaMovement(0, 0.1, 0);
            caster.hurtMarked = true;
            return true;
        });
    }

    // ---------- B: Bloco Bala ----------

    private static boolean blocoBala(LivingEntity caster, ServerLevel level) {
        TodoStone stone = nearStone(level, caster);
        if (stone == null) {
            SubCommon.warn(caster, "todo.sem_pedra");
            return false;
        }
        LivingEntity t = JjCommon.target(caster, 30);
        if (t == null) {
            SubCommon.warn(caster, "todo.no_target");
            return false;
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        int kick = 3;
        int max = 50;
        int stop = 3;
        // Stark 29/11: "diminui 1.5x a velocidade dos blocos" (2.0 -> 1.33 a tick)
        double speed = 2.0 / 1.5;
        // and "aumentar o alcance de onde voce pode acertar o inimigo, 1.5x": the swap and the punch reach 1.5x
        double reachK = 1.5;
        Vec3 kickedFrom = stone.position();
        Vec3[] sAt = {stone.center()};
        int dust = Smoke.groundColor(level, kickedFrom);
        Vec3[] cAt = {caster.position()};
        Vec3[] cVel = {Vec3.ZERO};
        Vec3[] tAt = {null};
        Vec3[] knock = {null};
        int[] swapAt = {-1};
        int[] punchAt = {-1};
        int[] voice = {0};
        SubCommon.pose(caster, "todo.chute");
        SubCommon.busy(caster, 14);
        Freeze.holdLookFree(caster, kick + 2);
        Tasks.add(age -> {
            if (punchAt[0] >= 0) {
                // the preview's hs(0.15) on the punch: both stay on the fist, then the target flies
                if (age - punchAt[0] < stop && t.isAlive()) {
                    return false;
                }
                Freeze.free(caster);
                Freeze.free(t);
                if (t.isAlive()) {
                    t.setDeltaMovement(knock[0]);
                    t.hurtMarked = true;
                }
                caster.setDeltaMovement(SubCommon.flat(cVel[0]).scale(0.1).add(0, 0.1, 0));
                caster.hurtMarked = true;
                caster.fallDistance = 0;
                return true;
            }
            if (guard.broken() || !t.isAlive() || age > max) {
                MoveSound.release(level, voice[0]);
                Freeze.free(caster);
                cut(level, caster, TodoNet.B);
                return true;
            }
            if (age < kick) {
                return false;
            }
            if (age == kick) {
                if (!stone.isAlive()) {
                    return true;
                }
                Vec3 dir = Combat.center(t).subtract(stone.center()).normalize();
                stone.launch(dir.scale(speed).add(0, 0.11, 0), true);
                sAt[0] = stone.center();
                // the preview: hs 0.07, shake 0.6, a dust shock 0.35
                shock(level, stone.position(), 0.35f, DUST, 0.6f);
                cena(level, caster, TodoNet.B, 0, stone.center(), dir, stone.getId(), t.getId());
                hitstop(caster, 1);
                MoveSound.loose(level, stone.position(), ModSounds.TODO_BB_CHUTA);
                voice[0] = MoveSound.flying(level, stone.position().add(dir.scale(8)), ModSounds.TODO_BB_VOO, 1);
                return false;
            }
            if (swapAt[0] < 0) {
                if (!stone.isAlive()) {
                    MoveSound.release(level, voice[0]);
                    cut(level, caster, TodoNet.B);
                    return true;
                }
                // its trail while it flies, so it reads from far (Stark 29/11)
                Vec3 sNow = stone.center();
                dust(level, TodoNet.TRAIL, sAt[0], sNow.subtract(sAt[0]), dust, Math.max(0.8, stone.size()));
                sAt[0] = sNow;
                double d = sNow.distanceTo(Combat.center(t));
                boolean stopped = stone.resting() || stone.horizontalCollision || stone.position().distanceTo(kickedFrom) > 32;
                if (d > 6 * reachK && !stopped) {
                    return false;
                }
                // The clap in the air: he takes the stone's place and keeps its speed.
                clap(caster, level, true, false);
                Vec3 a = caster.position();
                Vec3 b = stone.position();
                cVel[0] = stopped ? Combat.center(t).subtract(b).normalize().scale(speed) : stone.getDeltaMovement();
                after(level, caster, a, b);
                swapFx(level, a, b);
                stone.placeAt(a.add(0, 0.6, 0));
                cAt[0] = b;
                NrCommon.teleport(caster, b, NrCommon.yawTo(b, t.position()));
                Freeze.holdLookFree(caster, 24 + stop, x -> cAt[0]);
                SubCommon.busy(caster, 26 + stop);
                hitstop(caster, 1);
                swapAt[0] = age;
                cena(level, caster, TodoNet.B, 1, b, cVel[0].normalize(), t.getId(), 0);
                return false;
            }
            // Flying on with the kick, a little drawn to the target; the punch on arrival.
            Vec3 to = Combat.center(t).subtract(cAt[0].add(0, caster.getBbHeight() * 0.5, 0));
            Vec3 v = cVel[0].add(0, -0.0075, 0);
            v = v.lerp(to.normalize().scale(v.length()), 0.25);
            cVel[0] = v;
            Vec3 next = cAt[0].add(v);
            Vec3 floor = SubCommon.ground(level, next);
            Vec3 was = cAt[0];
            cAt[0] = next.y < floor.y ? new Vec3(next.x, floor.y, next.z) : next;
            // he flies on with the stone's trail
            double mid = caster.getBbHeight() * 0.5;
            dust(level, TodoNet.TRAIL, was.add(0, mid, 0), cAt[0].subtract(was), dust, 1.0);
            if (age - swapAt[0] == 2) {
                SubCommon.pose(caster, "todo.voador");
            }
            double reach = (1.3 + t.getBbWidth() * 0.5) * reachK;
            if (to.length() > reach + 0.6 && age - swapAt[0] < 22) {
                return false;
            }
            if (to.length() > reach + 1.2) {
                cut(level, caster, TodoNet.B);
                MoveSound.release(level, voice[0]);
                SubCommon.cutPose(caster, "todo.");
                Freeze.free(caster);
                caster.setDeltaMovement(SubCommon.flat(cVel[0]).scale(0.1).add(0, 0.1, 0));
                caster.hurtMarked = true;
                caster.fallDistance = 0;
                return true;
            }
            Vec3 dir = flatDir(to, flatDir(cVel[0], new Vec3(0, 0, 1)));
            Vec3 c = Combat.center(t);
            Defense.breakGuard(t, caster);
            Combat.hurt(caster, t, 13);
            Stun.apply(t, 25);
            knock[0] = dir.scale(1.0).add(0, 0.3, 0);
            tAt[0] = t.position();
            Freeze.hold(t, stop + 2, x -> tAt[0]);
            // the preview: hs 0.15, hitFx big, shake 1.4, the manga frame and the speed lines; the dust under the target
            hit(level, c, true, 1.4f, 1);
            dust(level, TodoNet.KICK, t.position(), dir, Smoke.groundColor(level, t.position()), 1.2);
            cena(level, caster, TodoNet.B, 2, c, dir, t.getId(), 0);
            hitstop(caster, stop);
            hitstop(t, stop);
            MoveSound.release(level, voice[0]);
            MoveSound.loose(level, c, ModSounds.TODO_SOCO);
            punchAt[0] = age;
            return false;
        });
        return true;
    }

    public static void clear() {
        FLASH.clear();
    }

    // ---------- C: Fake Clap ----------

    private static boolean fakeClap(LivingEntity caster, ServerLevel level) {
        clap(caster, level, false, true);
        cena(level, caster, TodoNet.C, 0, DbCommon.hands(caster), caster.getLookAngle(), 0, 0);
        SubCommon.busy(caster, 6);
        int fooled = 0;
        for (LivingEntity e : Combat.inRadius(level, caster.position(), 10, caster)) {
            SubCommon.setState(e, JjCommon.OPEN, 60);
            cena(level, caster, TodoNet.C, 1, e.position(), Vec3.ZERO, e.getId(), 0);
            if (e instanceof Mob) {
                int hold = JjCommon.control(caster, e, 20);
                Freeze.hold(e, hold);
                Freeze.face(e, e.getYRot() + 180, 0);
                fooled++;
            } else {
                // A player flinches at the clap too (test with friends, 2026-11-25: on players it did nothing you could
                // see): the shortest real stun (Stark's floor, 25 ticks).
                Stun.apply(e, 25);
                fooled++;
            }
        }
        if (fooled == 0 && Combat.inRadius(level, caster.position(), 10, caster).isEmpty()) {
            SubCommon.warn(caster, "todo.nobody");
            return false;
        }
        return true;
    }

    // ---------- Shift+V: Black Flash Garantido ----------

    private static boolean guaranteed(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int windup = 8;
        double speed = 2.2;
        double maxDist = 50;
        int fit = 14;
        double[] went = {0};
        Vec3[] dir = {flatDir(caster.getLookAngle(), new Vec3(0, 0, 1))};
        LivingEntity[] hit = {null};
        LivingEntity[] locked = {null};
        Vec3[] contact = {null};
        int[] hitAt = {-1};
        int[] voice = {0};
        SubCommon.pose(caster, "todo.carga");
        SubCommon.busy(caster, windup + 40);
        Freeze.holdLookFree(caster, windup);
        caster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, windup + 30, 3, false, false));
        MoveSound.own(level, caster.position(), ModSounds.TODO_BFG_CARGA);
        cena(level, caster, TodoNet.SHIFT_V, 0, caster.position(), dir[0], 0, 0);
        Tasks.add(age -> {
            if (guard.broken()) {
                MoveSound.release(level, voice[0]);
                SubCommon.cutPose(caster, "todo.");
                SubNet.send(level, SubNet.TODO_FLAME, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
                unmark(level, locked[0]);
                cut(level, caster, TodoNet.SHIFT_V);
                return true;
            }
            if (age < windup) {
                SubNet.send(level, SubNet.TODO_FLAME, caster.getId(), caster.position(), Vec3.ZERO, Math.min(1, age / 5f), 0, 0);
                return false;
            }
            if (hit[0] == null) {
                if (age == windup) {
                    com.starkinhon.battlegroundsmod.combat.UltPrep.done(caster);
                    SubCommon.pose(caster, "todo.rush");
                    voice[0] = MoveSound.held(level, caster.position().add(dir[0].scale(12)), ModSounds.TODO_BFG_CORRE, 1);
                    // the push off: dust kicked back, the speed lines and a shake (no flash, no ring)
                    dust(level, TodoNet.KICK, caster.position(), dir[0].scale(-1), Smoke.groundColor(level, caster.position()), 1.4);
                    cena(level, caster, TodoNet.SHIFT_V, 1, caster.position(), dir[0], 0, 0);
                    hit(level, Combat.center(caster), false, 0.4f, 1 | 8 | 16);
                }
                // Steered by the aim, a little up or down too.
                Vec3 look = caster.getLookAngle();
                Vec3 want = new Vec3(look.x, Math.max(-0.35, Math.min(0.35, look.y)), look.z).normalize();
                dir[0] = dir[0].lerp(want, 0.35).normalize();
                caster.setDeltaMovement(dir[0].scale(speed));
                caster.hurtMarked = true;
                caster.fallDistance = 0;
                went[0] += speed;
                SubNet.send(level, SubNet.TODO_FLAME, caster.getId(), caster.position(), dir[0], 1, 1, 0);
                SubNet.send(level, SubNet.DASH_TRAIL, caster.getId(), caster.position(), dir[0], 1, 0, 0);
                if ((age - windup) % 2 == 0) {
                    // the preview: a body copy every 0.07 s along the dash, and the pulsing lock on whoever he aims at
                    SubNet.send(level, TodoNet.AFTER, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 0);
                    LivingEntity aim = SubCommon.aimed(caster, Math.max(4, maxDist - went[0]));
                    if (aim != locked[0]) {
                        unmark(level, locked[0]);
                        locked[0] = aim;
                        cena(level, caster, TodoNet.SHIFT_V, 2, caster.position(), dir[0], aim == null ? -1 : aim.getId(), 0);
                    }
                }
                if (locked[0] != null && locked[0].isAlive()) {
                    mark(level, locked[0], 4, 1, true);
                }
                for (LivingEntity e : Combat.inRadius(level, Combat.center(caster).add(dir[0].scale(0.8)), 1.9, caster)) {
                    hit[0] = e;
                    break;
                }
                if (hit[0] == null) {
                    if (went[0] >= maxDist || caster.horizontalCollision) {
                        caster.setDeltaMovement(dir[0].scale(0.2));
                        caster.hurtMarked = true;
                        SubNet.send(level, SubNet.TODO_FLAME, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
                        SubNet.send(level, SubNet.DASH_TRAIL, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
                        MoveSound.release(level, voice[0]);
                        unmark(level, locked[0]);
                        SubCommon.cutPose(caster, "todo.");
                        cena(level, caster, TodoNet.SHIFT_V, 5, caster.position(), dir[0], 0, 0);
                        SubCommon.warn(caster, "todo.dash_miss");
                        return true;
                    }
                    return false;
                }
                // He touched someone: he stops dead and the punch is a Black Flash.
                LivingEntity t = hit[0];
                MoveSound.release(level, voice[0]);
                unmark(level, locked[0]);
                hitAt[0] = age;
                caster.setDeltaMovement(Vec3.ZERO);
                caster.hurtMarked = true;
                SubNet.send(level, SubNet.DASH_TRAIL, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
                dir[0] = flatDir(t.position().subtract(caster.position()), flatDir(dir[0], new Vec3(0, 0, 1)));
                contact[0] = JjCommon.contact(caster, t);
                Vec3 holdC = caster.position();
                Vec3 holdT = t.position();
                SubCommon.pose(caster, "todo.black_flash");
                Freeze.hold(caster, fit, a -> holdC);
                Freeze.hold(t, fit + 2, a -> holdT);
                Itadori.sendFlash(level, new ModPayloads.BlackFlash(21, caster.getId(), contact[0], dir[0], 1f, fit));
                // the preview: hs 0.38, a red shock 1.1, shake 1.6, the speed lines
                shock(level, contact[0], 1.1f, RED, 1.6f);
                Vec3 at = contact[0];
                GokuNet.velho(() -> DbCommon.screen(level, at, 61));
                cena(level, caster, TodoNet.SHIFT_V, 3, at, dir[0], t.getId(), fit);
                hitstop(caster, 8);
                hitstop(t, 8);
                Defense.breakGuard(t, caster);
                Combat.hurt(caster, t, 12);
                MoveSound.own(level, contact[0], ModSounds.TODO_BFG_BATE);
                return false;
            }
            LivingEntity t = hit[0];
            int a = age - hitAt[0];
            if (a < fit) {
                SubNet.send(level, SubNet.TODO_FLAME, caster.getId(), caster.position(), dir[0], 1 - a / (float) fit, 0, 0);
            }
            if (a == 5 || a == 10) {
                Combat.hurtMagic(caster, t, 3);
                JjCommon.crater(level, SubCommon.ground(level, contact[0]), 1.4 + a * 0.1, 0.9, 8);
            }
            if (a >= fit || !t.isAlive()) {
                Freeze.free(t);
                Freeze.free(caster);
                SubNet.send(level, SubNet.TODO_FLAME, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 1);
                if (!t.isAlive()) {
                    cut(level, caster, TodoNet.SHIFT_V);
                    return true;
                }
                Itadori.sendFlash(level, new ModPayloads.BlackFlash(22, caster.getId(), contact[0], dir[0], 1f, 0));
                Combat.hurtMagic(caster, t, 14);
                Stun.apply(t, 50);
                t.setDeltaMovement(dir[0].scale(2.6).add(0, 0.6, 0));
                t.hurtMarked = true;
                JjCommon.crater(level, SubCommon.ground(level, contact[0]), 4.2, 2.4, 34);
                cena(level, caster, TodoNet.SHIFT_V, 4, contact[0], dir[0], 0, 0);
                MoveSound.loose(level, contact[0], ModSounds.TODO_BFG_SOLTA);
                return true;
            }
            return false;
        });
        return true;
    }

    // The Black Flash's stone is up and the 2nd V swaps the target with it (the HUD's "press again", power/PressAgain).
    public static boolean flashWaiting(LivingEntity caster) {
        Flash flash = FLASH.get(caster.getUUID());
        return flash != null && !flash.swapped && flash.stone.isAlive() && !flash.stone.resting();
    }

    // ---------- what the bot reads (boss/TodoTactics) ----------

    // One of his stones is glued to him: the V and the B can go.
    public static boolean botStoneNear(LivingEntity caster) {
        return caster.level() instanceof ServerLevel level && nearStone(level, caster) != null;
    }

    // How many of his stones lie within range of him.
    public static int botStoneCount(LivingEntity caster, double range) {
        return caster.level() instanceof ServerLevel level ? stones(level, caster, range).size() : 0;
    }

    // His closest stone lying on the ground within range (the bot walks to it for the V and the B), or null.
    public static Entity botNearestStone(LivingEntity caster, double range) {
        if (!(caster.level() instanceof ServerLevel level)) {
            return null;
        }
        TodoStone best = null;
        double bestD = range;
        for (TodoStone s : stones(level, caster, range)) {
            double d = flatLen(s.position().subtract(caster.position()));
            if (s.resting() && d < bestD && Math.abs(s.getY() - caster.getY()) < 4) {
                bestD = d;
                best = s;
            }
        }
        return best;
    }

    // A stone the Shift+Z would take with him facing `point` (frontStone's cone, a little narrower so the bot only
    // starts it when it will go).
    public static boolean botStoneTowards(LivingEntity caster, Vec3 point) {
        if (!(caster.level() instanceof ServerLevel level)) {
            return false;
        }
        Vec3 fwd = flatDir(point.subtract(caster.position()), Vec3.directionFromRotation(0, caster.getYRot()));
        for (TodoStone s : stones(level, caster, 12)) {
            Vec3 off = s.position().subtract(caster.position());
            double l = flatLen(off);
            if (l > 11.5 || l < 1.0E-3 || Math.abs(off.y) > 4) {
                continue;
            }
            if ((off.x * fwd.x + off.z * fwd.z) / l > 0.78) {
                return true;
            }
        }
        return false;
    }

    // A stone to swap with to get away from `from` (the Z on a stone): between min and max blocks off, in sight, not on
    // the side of `from`; the farthest from `from` wins. Null when there is none.
    public static Entity botEscapeStone(LivingEntity caster, LivingEntity from, double min, double max) {
        if (!(caster.level() instanceof ServerLevel level)) {
            return null;
        }
        Vec3 eye = caster.getEyePosition();
        Vec3 away = flatDir(caster.position().subtract(from.position()), Vec3.directionFromRotation(0, caster.getYRot()));
        TodoStone best = null;
        double bestD = 0;
        for (TodoStone s : stones(level, caster, max)) {
            Vec3 off = s.position().subtract(caster.position());
            double l = off.length();
            if (l < min || l > max || !s.resting() || (off.x * away.x + off.z * away.z) / Math.max(1.0E-3, flatLen(off)) < -0.3) {
                continue;
            }
            Vec3 c = s.center();
            if (level.clip(new ClipContext(eye, c, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getType() != HitResult.Type.MISS) {
                continue;
            }
            double d = s.position().distanceTo(from.position());
            if (d > bestD) {
                bestD = d;
                best = s;
            }
        }
        return best;
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        FLASH.remove(caster.getUUID());
    }
}
