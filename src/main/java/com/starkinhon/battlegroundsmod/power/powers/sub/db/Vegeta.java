// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub.db;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.clash.Clash;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Charge;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// Vegeta (SubAlma of Dragon Ball, tier 6). Kit remade for the 1st update (Stark approved the preview 2026-11-27,
// forja/vegeta-kit/principe.js + galick.js, artifact 2mDGwhMXYRu5JgPduum8Eo: "É isso").
// Z Lucora Gun (the old Renzoku Energy Dan, only the name): held, he switches hands without stopping and fires dozens of
//   yellow ki shots; the target disappears into a cloud of blasts and smoke (it can't see).
// X Big Bang Attack: arm out, open palm: a big blue ball made of Zanka tongues of ki, with waves running over it; it
//   flies fast, homing on the target, and bursts into tongues that open and die torn (radius 6.4). Twice as fast as
//   before, charge and flight (Stark 2026-11-27).
// C Galick Gun: held, he turns sideways, the hands pulled back at the chest and the purple ki gathers between them; let
//   go and the purple beam leaves. Let go early (under 0.6 s) = a thin fast beam; charged (up to 2 s) = a thick one that
//   tears the ground, pushes the target and blows up at the end. It locks in the clash of powers.
// V Final Flash: arms open, the yellow ki gathers in both palms with the golden aura rising; hands together, a huge
//   yellow beam goes through everything and tears the ground up under it.
// B Galick Impact: the rush. Dash with afterimages, punch in the stomach, 4 quick punches, an uppercut that throws the
//   target ~10 blocks up, he vanishes and comes out above it, a two-handed hammer drives it FORWARD into the ground
//   (crater), and the palm aimed at the crater closes it with a point-blank ki ball. A guard up at the start parries the
//   first punch and breaks the rush.
// Shift+V Explosao Final (the strongest attack of the mod): he rises with the golden aura at its peak and blows up: a
//   golden dome of radius 35 with a white one inside that burns for 3 s, a deep crater, everyone round thrown at the end.
//   The price: a PLAYER dies in it, turned to stone that crumbles (Stark 2026-11-20: "pode matar o usuario", like
//   Vegeta's own in the manga); a boss is left with 1 heart and stone for 20 s (still, no skills, nothing gets through).
// Passive Zenkai: once he survives a blow that leaves him under 20% of his life, his blows deal 15% more until he dies.
public final class Vegeta {
    private Vegeta() {
    }

    // Who has the Zenkai, by entity id: a respawned player is a new entity (new id), so it ends with death on its own.
    private static final java.util.Set<Integer> ZENKAI = new java.util.HashSet<>();
    private static final float ZENKAI_BELOW = 0.2f;
    private static final float ZENKAI_BONUS = 1.15f;

    public static Power create() {
        return new Power("vegeta", 0xFFD84A, 1.1f, List.of(
                new Ability(140, 0, Vegeta::rajada),
                new Ability(200, 0, Vegeta::bigBang),
                new Ability(280, 0, Vegeta::galickGun),
                new Ability(1000, 0, Vegeta::finalFlash),
                new Ability(440, 0, Vegeta::galickImpact)),
                java.util.Arrays.asList(null, null, null, new Ability(2400, 0, Vegeta::explosaoFinal)));
    }

    // One moment of a move for its new look (VegetaNet), the way he is looking.
    private static void cena(ServerLevel level, LivingEntity caster, int move, int moment, Vec3 pos, float b, float c) {
        GokuNet.cena(level, caster, move, moment, pos, caster.getLookAngle(), b, c);
    }

    // ---------- Passive: Zenkai ----------

    // Every hit (DbCommon.onIncomingDamage): a Vegeta with the Zenkai hits 15% harder; a Vegeta hit down under 20% of his
    // life who is still standing a tick later wakes it.
    public static void onIncomingDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker != target && ZENKAI.contains(attacker.getId())
                && isVegeta(attacker)) {
            event.setAmount(event.getAmount() * ZENKAI_BONUS);
        }
        if (!isVegeta(target) || ZENKAI.contains(target.getId()) || !(target.level() instanceof ServerLevel level)) {
            return;
        }
        float after = target.getHealth() - event.getAmount();
        if (after > target.getMaxHealth() * ZENKAI_BELOW) {
            return;
        }
        Tasks.later(1, () -> {
            if (!target.isAlive() || !isVegeta(target) || target.getHealth() > target.getMaxHealth() * ZENKAI_BELOW
                    || ZENKAI.contains(target.getId())) {
                return;
            }
            ZENKAI.add(target.getId());
            // The Saiyan comes back stronger: a short golden flare and the word on the action bar.
            SubNet.send(level, SubNet.KI_AURA, target.getId(), target.position(), new Vec3(1, 0, 0), 30, Db.GOLD, 1.2f);
            DbCommon.hit(level, Combat.center(target), 1.2f, Db.GOLD);
            MoveSound.loose(level, target.position(), ModSounds.VEGETA_ZENKAI);
            SubCommon.warn(target, "vegeta.zenkai");
        });
    }

    // The world closed (ServerReset): entity ids start over.
    public static void resetStatics() {
        ZENKAI.clear();
    }

    private static boolean isVegeta(LivingEntity entity) {
        return "vegeta".equals(entity.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).power);
    }

    // ---------- Z: Lucora Gun (Renzoku Energy Dan) ----------

    private static boolean rajada(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int least = 20;
        int most = 82;
        int bossHold = 30 + SubCommon.RANDOM.nextInt(40);
        SubCommon.pose(caster, "vegeta.lucora");
        cena(level, caster, VegetaNet.LUCORA, 0, caster.position(), 0, 0);
        Map<Integer, Float> cover = new HashMap<>();
        Map<Integer, LivingEntity> covered = new HashMap<>();
        int[] stop = {-1};
        Tasks.add(age -> {
            boolean broken = guard.broken();
            if (stop[0] < 0) {
                boolean held = SubCommon.held(caster, age, bossHold);
                if (broken || age >= most || (age >= least && !held)) {
                    stop[0] = age;
                    cena(level, caster, VegetaNet.LUCORA, 3, caster.position(), 0, 0);
                    // The hands come down with the last shot (cut off: they stop where they are).
                    if (broken) {
                        SubCommon.cutPose(caster, "vegeta.lucora");
                    } else {
                        SubCommon.letGo(caster, "vegeta.lucora");
                    }
                } else {
                    if (held) {
                        Charge.report(caster, age / (double) most);
                    }
                    SubCommon.busy(caster, 3);
                    caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, 2, false, false));
                    LivingEntity target = SubCommon.aimed(caster, 32);
                    Vec3 aim = target != null ? Combat.center(target) : Combat.raycastPoint(caster, 32);
                    if (age % 2 == 0) {
                        // One ball every 2 ticks, the hands taking turns, each with its own aim and speed; some miss and
                        // hole the ground round the target.
                        Vec3 from = (age / 2) % 2 == 0 ? DbCommon.hand(caster) : DbCommon.handLeft(caster);
                        boolean miss = SubCommon.RANDOM.nextFloat() < 0.22f;
                        double speed = 1.6 + SubCommon.RANDOM.nextDouble() * 0.6;
                        Vec3 to;
                        if (miss) {
                            Vec3 near = aim.add((SubCommon.RANDOM.nextDouble() - 0.5) * 3, 0, (SubCommon.RANDOM.nextDouble() - 0.5) * 2);
                            to = new Vec3(near.x, DbCommon.groundY(level, near.add(0, 2, 0)), near.z);
                        } else {
                            // Aimed where the target will be when the ball gets there (someone running still gets hit).
                            Vec3 lead = target != null ? target.getDeltaMovement().multiply(1, 0, 1).scale(from.distanceTo(aim) / speed) : Vec3.ZERO;
                            to = aim.add(lead).add((SubCommon.RANDOM.nextDouble() - 0.5) * 0.6, (SubCommon.RANDOM.nextDouble() - 0.5) * 0.9,
                                    (SubCommon.RANDOM.nextDouble() - 0.5) * 0.6);
                        }
                        renzokuBall(caster, level, from, to, speed, cover, covered);
                    }
                    if (age % 2 == 0) {
                        MoveSound.loose(level, caster.position(), ModSounds.VEGETA_RAJ_TIRO, 0.6f, MoveSound.vary());
                    }
                    if (age % 10 == 0) {
                        GokuNet.velho(() -> DbCommon.screen(level, caster.position(), 4));
                    }
                }
            }
            // The smoke piles up round whoever is hit (blinding players) and slowly opens after it stops.
            boolean any = false;
            for (Map.Entry<Integer, LivingEntity> e : covered.entrySet()) {
                LivingEntity t = e.getValue();
                float k = Math.min(1, cover.getOrDefault(e.getKey(), 0f));
                if (stop[0] >= 0) {
                    k = Math.max(0, k - 1 / 40f);
                    cover.put(e.getKey(), k);
                }
                if (k > 0 && t.isAlive()) {
                    any = true;
                    if (k > 0.5f) {
                        t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 25, 0, false, false));
                    }
                }
                SubNet.send(level, SubNet.SMOKE_COVER, t.getId(), t.position(), Vec3.ZERO, k, 0, k <= 0 || !t.isAlive() ? 1 : 0);
            }
            return stop[0] >= 0 && (!any || age - stop[0] > 60);
        });
        return true;
    }

    // How far round a Renzoku ball it touches (the ball and its glow).
    private static final double BALL_RADIUS = 0.45;

    // One Renzoku ball, flown by the server tick by tick along the same line the client draws: whoever it passes
    // through is hit right there (not only whoever stands where it was aimed), and wherever it ends it chips the ground.
    private static void renzokuBall(LivingEntity caster, ServerLevel level, Vec3 from, Vec3 to, double speed, Map<Integer, Float> cover,
            Map<Integer, LivingEntity> covered) {
        // It flies on past the aim point until it meets the ground (a miss doesn't stop in mid air).
        Vec3 dir = to.subtract(from);
        if (dir.lengthSqr() < 1.0E-4) {
            dir = caster.getLookAngle();
        }
        Vec3 far = to.add(dir.normalize().scale(6));
        Vec3 path = far.subtract(from);
        int flight = Math.max(2, (int) Math.round(path.length() / speed));
        int id = SubNet.newId();
        GokuNet.cena(level, caster, VegetaNet.LUCORA, 1, from, path, flight, id);
        SubNet.send(level, SubNet.SHOT, id, from, path, flight, Db.GOLD, 0);
        Tasks.add(t -> {
            if (!caster.isAlive()) {
                return true;
            }
            Vec3 a = from.add(path.scale(t / (double) flight));
            Vec3 b = from.add(path.scale(Math.min(1, (t + 1) / (double) flight)));
            var block = level.clip(new net.minecraft.world.level.ClipContext(a, b, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, caster));
            boolean wall = block.getType() != net.minecraft.world.phys.HitResult.Type.MISS;
            Vec3 end = wall ? block.getLocation() : b;
            LivingEntity victim = null;
            double best = Double.MAX_VALUE;
            for (LivingEntity e : Combat.alongLine(level, a, end, BALL_RADIUS, caster)) {
                double d = Combat.center(e).distanceToSqr(a);
                if (d < best) {
                    best = d;
                    victim = e;
                }
            }
            if (victim != null) {
                // Bursts on the body, where the line passes closest to it.
                Vec3 seg = end.subtract(a);
                double len2 = Math.max(1.0E-6, seg.lengthSqr());
                double k = Math.max(0, Math.min(1, Combat.center(victim).subtract(a).dot(seg) / len2));
                Vec3 at = a.add(seg.scale(k));
                SubNet.send(level, SubNet.SHOT, id, at, Vec3.ZERO, 0, Db.GOLD, 1);
                burst(level, caster, at);
                cena(level, caster, VegetaNet.LUCORA, 2, at, victim.getId(), id);
                Combat.hurtMagic(caster, victim, 0.9f);
                cover.merge(victim.getId(), 0.08f, Float::sum);
                covered.put(victim.getId(), victim);
                // The ground round whoever is hit takes the blast too (spread round the feet, never one deep shaft).
                Vec3 near = victim.position().add((SubCommon.RANDOM.nextDouble() - 0.5) * 2.4, 0.5, (SubCommon.RANDOM.nextDouble() - 0.5) * 2.4);
                double g = DbCommon.groundY(level, near);
                if (victim.getY() - g < 2.5) {
                    chip(level, new Vec3(near.x, g, near.z), new Vec3(0, -1, 0), from);
                }
                return true;
            }
            if (wall) {
                SubNet.send(level, SubNet.SHOT, id, end, Vec3.ZERO, 0, Db.GOLD, 1);
                burst(level, caster, end);
                cena(level, caster, VegetaNet.LUCORA, 2, end, -1, id);
                chip(level, end, path, from);
                return true;
            }
            if (t + 1 >= flight) {
                double g = DbCommon.groundY(level, far);
                if (far.y - g < 1.5) {
                    burst(level, caster, far);
                    cena(level, caster, VegetaNet.LUCORA, 2, far, -1, id);
                    chip(level, new Vec3(far.x, g, far.z), new Vec3(0, -1, 0), from);
                }
                return true;
            }
            return false;
        });
    }

    // Each ball bursts where it lands; two at the same instant sound as one.
    private static void burst(ServerLevel level, LivingEntity caster, Vec3 at) {
        if (MoveSound.paced(level, caster, "vegeta_raj", 2)) {
            MoveSound.loose(level, at, ModSounds.VEGETA_RAJ_BATE, 0.6f, MoveSound.vary());
        }
    }

    // A ball landing breaks at least the block it hit, and sometimes one more beside it.
    private static void chip(ServerLevel level, Vec3 at, Vec3 dir, Vec3 from) {
        Vec3 into = at.add(dir.normalize().scale(0.3));
        net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(into);
        if (level.getBlockState(pos).isAir()) {
            pos = net.minecraft.core.BlockPos.containing(at.add(0, -0.3, 0));
        }
        JjCommon.breakAt(level, pos, from, SubCommon.RANDOM.nextInt(3) == 0);
        if (SubCommon.RANDOM.nextFloat() < 0.45f) {
            net.minecraft.core.Direction side = net.minecraft.core.Direction.Plane.HORIZONTAL.getRandomDirection(level.random);
            JjCommon.breakAt(level, pos.relative(side), from, false);
        }
    }

    // ---------- X: Big Bang Attack ----------

    private static final double BB_RANGE = 48;
    // Blocks per tick (it used to crawl: 18 ticks whatever the distance); twice the 2.4 since the 1st update (Stark
    // 2026-11-27, the preview's 32 blocks a second doubled).
    private static final double BB_SPEED = 4.8;
    private static final int BB_LIFE = 40;
    // The ball's own size (its hitbox) and the blast's radius (twice the old 3.2).
    private static final double BB_BALL = 0.9;
    private static final double BB_BOOM = 6.4;

    private static boolean bigBang(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int id = SubNet.newId();
        // The charge, twice as fast as the old 32 ticks (Stark 2026-11-27).
        int form = 16;
        SubCommon.pose(caster, "vegeta.bigbang");
        cena(level, caster, VegetaNet.BIG_BANG, 0, caster.position(), id, 0);
        SubCommon.busy(caster, form + 6);
        caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, form, 3, false, false));
        // No purple aura any more (Stark 2026-11-29, preview approved): the ball born tiny and growing, wisps of aura
        // circling it, rays in a crown near the end (CargaNet.BIG_BANG, drawn by CargaVegeta).
        MoveSound.own(level, caster.position(), ModSounds.VEGETA_BB_CARGA);
        Vec3[] from = {null};
        Vec3[] dir = {null};
        Vec3[] pos = {null};
        LivingEntity[] prey = {null};
        Destructible.Attack[] ball = {null};
        Tasks.add(age -> {
            if (age < form && guard.broken()) {
                SubCommon.cutPose(caster, "vegeta.bigbang");
                cena(level, caster, VegetaNet.BIG_BANG, GokuNet.CORTOU, caster.position(), 0, 0);
                SubNet.send(level, SubNet.BIG_BANG, id, DbCommon.hand(caster), Vec3.ZERO, 0, 0, 1);
                SubNet.send(level, CargaNet.BIG_BANG, caster.getId(), DbCommon.hand(caster), Vec3.ZERO, 0, 0, 2);
                return true;
            }
            if (age < form) {
                float k = SubCommon.smooth(age / (float) form);
                Vec3 p = DbCommon.hand(caster).add(caster.getLookAngle().scale(0.6 * k + 0.2));
                // born tiny (0.03) and growing to the same 0.7
                SubNet.send(level, SubNet.BIG_BANG, id, p, Vec3.ZERO, 0.03f + 0.67f * k, SubCommon.smooth(age / 2f), 0);
                SubNet.send(level, CargaNet.BIG_BANG, caster.getId(), p, DbCommon.aim(caster), k, 0, 0);
                return false;
            }
            if (age == form) {
                from[0] = DbCommon.hand(caster).add(caster.getLookAngle().scale(0.8));
                pos[0] = from[0];
                cena(level, caster, VegetaNet.BIG_BANG, 1, from[0], 0, 0);
                SubNet.send(level, CargaNet.BIG_BANG, caster.getId(), from[0], DbCommon.aim(caster), 1, 0, 1);
                LivingEntity target = SubCommon.aimed(caster, BB_RANGE);
                if (target == null) {
                    target = nearestInFront(caster, level, BB_RANGE);
                }
                prey[0] = target;
                Vec3 goal = target != null ? Combat.center(target) : SubCommon.aimPoint(caster, BB_RANGE);
                dir[0] = goal.subtract(from[0]).normalize();
                // Clash de poderes: thrown, it can lock with a beam or a ball coming the other way; a hakaizinho erases it.
                ball[0] = Destructible.trackClash(level, caster, from[0], BB_BALL,
                        () -> SubNet.send(level, SubNet.BIG_BANG, id, ball[0].pos(), Vec3.ZERO, 0.7f, 1, 1)).hakai().clash(Clash.RAPIDO, 0x6FA8FF, 14f)
                        .clashDraw(p -> SubNet.send(level, SubNet.BIG_BANG, id, p, Vec3.ZERO, 0.7f, 1, 0));
                MoveSound.loose(level, from[0], ModSounds.VEGETA_BB_SOLTA);
            }
            int t = age - form;
            if (ball[0] != null && ball[0].gone()) {
                // Taken by a clash (it made the blast): nothing more here.
                return true;
            }
            // Homing: it turns after the target every tick (a tight turn, it doesn't orbit) and flies fast.
            LivingEntity target = prey[0];
            // In the air fight it goes straight from the throw (AirFight.straightAt): the dodge has to work.
            if (target != null && target.isAlive() && !target.isRemoved() && !com.starkinhon.battlegroundsmod.combat.AirFight.straightAt(target)) {
                Vec3 want = Combat.center(target).subtract(pos[0]);
                if (want.lengthSqr() > 1.0E-4) {
                    dir[0] = dir[0].lerp(want.normalize(), 0.45).normalize();
                }
            }
            Vec3 prev = pos[0];
            Vec3 next = prev.add(dir[0].scale(BB_SPEED));
            var block = level.clip(new net.minecraft.world.level.ClipContext(prev, next, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, caster));
            boolean wall = block.getType() != net.minecraft.world.phys.HitResult.Type.MISS;
            Vec3 p = wall ? block.getLocation() : next;
            boolean touch = wall || !Combat.alongLine(level, prev, p, BB_BALL, caster).isEmpty();
            if (touch) {
                // Bursts where it met the body, not past it.
                for (LivingEntity e : Combat.alongLine(level, prev, p, BB_BALL, caster)) {
                    Vec3 seg = p.subtract(prev);
                    double k = Math.max(0, Math.min(1, Combat.center(e).subtract(prev).dot(seg) / Math.max(1.0E-6, seg.lengthSqr())));
                    p = prev.add(seg.scale(k));
                    break;
                }
            }
            pos[0] = p;
            if (ball[0] != null) {
                ball[0].move(p);
            }
            if (t < BB_LIFE && !touch) {
                // The comet's tail (the twisted beam leaving the hand behind it) is drawn by the client.
                SubNet.send(level, SubNet.BIG_BANG, id, p, Vec3.ZERO, 0.7f, 1, 0);
                return false;
            }
            if (ball[0] != null) {
                ball[0].end();
            }
            SubNet.send(level, SubNet.BIG_BANG, id, p, Vec3.ZERO, 0.7f, 1, 1);
            double ground = DbCommon.groundY(level, p);
            cena(level, caster, VegetaNet.BIG_BANG, 2, p, (float) ground, 0);
            Vec3 at = p;
            GokuNet.velho(() -> {
                SubNet.send(level, SubNet.BIG_BANG_BOOM, 0, at, new Vec3(ground, 0, 0), (float) BB_BOOM, 0, 0);
                DbCommon.screen(level, at, 6);
            });
            MoveSound.loose(level, p, ModSounds.VEGETA_BB_ESTOURA);
            DbCommon.hurtRadius(caster, level, p, BB_BOOM * 1.3, 24, 1.6, 0.55);
            if (p.y - ground < BB_BOOM) {
                JjCommon.crater(level, new Vec3(p.x, ground, p.z), BB_BOOM, BB_BOOM * 0.5, 40);
            }
            return true;
        });
        return true;
    }

    // The closest one in front within range (when the aim isn't on anyone, the Big Bang still finds someone).
    private static LivingEntity nearestInFront(LivingEntity caster, ServerLevel level, double range) {
        Vec3 eye = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : Combat.inRadius(level, eye, range, caster)) {
            Vec3 to = Combat.center(e).subtract(eye);
            double d = to.length();
            if (d < 1 || to.normalize().dot(look) < 0.85 || !caster.hasLineOfSight(e)) {
                continue;
            }
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    // ---------- Shift+V: Explosao Final ----------

    private static final int FINAL_CHARGE = 52;
    private static final int STONE_TICKS = 400;
    // A player's stone before it crumbles and he dies (the sacrifice). 10 s: at 2 s nobody saw it (Stark 2026-11-27).
    private static final int SACRIFICE_TICKS = 200;
    // Radius of the dome (12, then 20, 35 since the 1st update: Stark 2026-11-27), its big hit (95 before: a low-life
    // Madara walked away) and the burning after it.
    private static final double FINAL_RADIUS = 35;
    private static final float FINAL_DAMAGE = 170;
    private static final float FINAL_BURN = 9;
    private static final int FINAL_BURNS = 10;
    private static final int FINAL_BURN_EVERY = 6;

    // The bots' last card (SubKits.Vegeta): 2 once it is played, so a Vegeta mob fires it at most once in his life.
    public static final String BOT_CARD = "souls_vegeta_ultima_carta";

    private static boolean explosaoFinal(LivingEntity caster, ServerLevel level) {
        if (!(caster instanceof Player)) {
            caster.getPersistentData().putInt(BOT_CARD, 2);
        }
        SubCommon.Guard guard = SubCommon.guard(caster);
        Vec3 start = caster.position();
        SubCommon.pose(caster, "vegeta.explosao");
        cena(level, caster, VegetaNet.EXPLOSAO, 0, start, 0, 0);
        // No aura any more (Stark 2026-11-29, preview approved): the yellow liquid outline, stars rising off him, trails
        // circling him, beats getting closer and the world going dark (CargaNet.FINAL_EXPLOSION, drawn by CargaVegeta).
        int[] nextBeat = {4};
        MoveSound.own(level, start, ModSounds.VEGETA_EF_CARGA);
        Runnable[] lift = {Freeze.hold(caster, FINAL_CHARGE + 2, a -> start.add(0, 0.9 * SubCommon.smooth(a / 48f), 0))};
        Tasks.add(age -> {
            if (age < FINAL_CHARGE) {
                if (guard.broken()) {
                    lift[0].run();
                    SubCommon.cutPose(caster, "vegeta.explosao");
                    cena(level, caster, VegetaNet.EXPLOSAO, GokuNet.CORTOU, caster.position(), 0, 0);
                    SubNet.send(level, CargaNet.FINAL_EXPLOSION, caster.getId(), Combat.center(caster), Vec3.ZERO, 0, 0, 2);
                    return true;
                }
                SubCommon.busy(caster, 3);
                // each beat closer to the last: 16 ticks at first, 3 at the end
                float fk = age / (float) FINAL_CHARGE;
                boolean beat = age >= nextBeat[0];
                if (beat) {
                    nextBeat[0] = age + Math.max(3, Math.round(3 + 13 * (float) Math.pow(1 - fk, 1.3)));
                    DbCommon.screen(level, caster.position(), 4);
                    cena(level, caster, VegetaNet.EXPLOSAO, 1, caster.position(), 0, 0);
                }
                SubNet.send(level, CargaNet.FINAL_EXPLOSION, caster.getId(), Combat.center(caster), Vec3.ZERO, fk, beat ? 1 : 0, 0);
                if (age % 10 == 0) {
                    DbCommon.screen(level, caster.position(), 4);
                }
                return false;
            }
            lift[0].run();
            Vec3 c = Combat.center(caster);
            double ground = DbCommon.groundY(level, start.add(0, 1, 0));
            SubNet.send(level, CargaNet.FINAL_EXPLOSION, caster.getId(), c, Vec3.ZERO, 1, 0, 1);
            // The biggest blast of the mod (style 2000 in the client: golden dome with a white one inside).
            cena(level, caster, VegetaNet.EXPLOSAO, 2, c, (float) ground, 0);
            GokuNet.velho(() -> {
                SubNet.send(level, SubNet.KI_BOOM, 0, c, new Vec3(ground, 0, 0), (float) (FINAL_RADIUS / 1.4), Db.GOLD, 2000);
                DbCommon.screen(level, c, 49);
            });
            // One recording for all of it: the second blast 6 ticks later and the waves of the 3 s of fire are inside.
            MoveSound.loose(level, c, ModSounds.VEGETA_EF_ESTOURA);
            // The blast: everyone in the dome takes the big hit and is held in the fire (barely pushed) while it burns.
            for (LivingEntity e : Combat.inRadius(level, c, FINAL_RADIUS, caster)) {
                double k = 1 - 0.3 * Math.min(1, Combat.center(e).distanceTo(c) / FINAL_RADIUS);
                Combat.hurtMagic(caster, e, (float) (FINAL_DAMAGE * k));
                Combat.pushFrom(e, c, 0.4, 0.3);
            }
            // The dome keeps burning for 3 s (a repeated area hit: no knockback), then throws everyone still inside out.
            for (int i = 1; i <= FINAL_BURNS; i++) {
                int n = i;
                Tasks.later(i * FINAL_BURN_EVERY, () -> {
                    for (LivingEntity e : Combat.inRadius(level, c, FINAL_RADIUS, caster)) {
                        Combat.hurtMagic(caster, e, FINAL_BURN);
                        if (n == FINAL_BURNS) {
                            double k = 1 - 0.5 * Math.min(1, Combat.center(e).distanceTo(c) / FINAL_RADIUS);
                            Combat.pushFrom(e, c, 3.4 * k, 1.2);
                        }
                    }
                });
            }
            // The crater opens with the dome: the inner bowl now, the full one as it reaches its size.
            // At radius 35 the bowl is thousands of blocks: the inner one now, then the full one ring by ring (DbCommon.bigCrater
            // spreads it over ticks, so the server never breaks it all at once).
            Vec3 floor = new Vec3(start.x, ground, start.z);
            JjCommon.crater(level, floor, 8, 5, 60);
            Tasks.later(4, () -> DbCommon.bigCrater(level, floor, FINAL_RADIUS * 0.72, 8, 24));
            // The price: 1 heart and stone. Nothing gets through the stone, and he can't move or use anything. A player dies
            // when the stone crumbles (10 s); a boss stays 20 s in it, then the stone bursts.
            caster.setHealth(Math.min(caster.getHealth(), 1));
            boolean sacrifice = caster instanceof Player;
            int stoneTicks = sacrifice ? SACRIFICE_TICKS : STONE_TICKS;
            // He comes down into the bottom of his own crater and stays there.
            Vec3 top = caster.position();
            Vec3 rest = new Vec3(start.x, DbCommon.groundY(level, start.add(0, 1, 0)), start.z);
            Freeze.hold(caster, stoneTicks, a -> top.lerp(rest, SubCommon.smooth(a / 12f)));
            Intangible.hold(caster, stoneTicks);
            PowerLogic.seal(caster, stoneTicks);
            SubNet.send(level, SubNet.SCREEN, caster.getId(), caster.position(), Vec3.ZERO, 48, stoneTicks, 0);
            // Heard once the fire dies down.
            Tasks.later(72, () -> {
                if (caster.isAlive()) {
                    MoveSound.loose(level, caster.position(), ModSounds.VEGETA_EF_PEDRA);
                }
            });
            Tasks.later(stoneTicks, () -> {
                // the statue's pose goes with the stone
                SubCommon.cutPose(caster, "vegeta.explosao");
                if (caster.isAlive()) {
                    MoveSound.loose(level, caster.position(), ModSounds.VEGETA_EF_QUEBRA);
                }
            });
            if (sacrifice) {
                // One tick after the stone (and its intangibility) is gone, so nothing of the mod holds the blow back.
                Tasks.later(stoneTicks + 1, () -> {
                    if (caster.isAlive()) {
                        caster.invulnerableTime = 0;
                        caster.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
                    }
                });
            }
            return true;
        });
        return true;
    }

    // ---------- C: Galick Gun ----------

    // Let go before this (0.6 s) = the quick thin beam; held to GALICK_FULL (2 s) = fully charged.
    private static final int GALICK_QUICK = 12;
    private static final int GALICK_FULL = 40;

    private static boolean galickGun(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int ball = SubNet.newId();
        int beam = SubNet.newId();
        int bossCharge = 6 + SubCommon.RANDOM.nextInt(GALICK_FULL);
        // Sideways, the two hands pulled back at the chest (the cupped pose) while the purple ki gathers between them.
        SubCommon.pose(caster, "vegeta.galick_carga");
        cena(level, caster, VegetaNet.GALICK, 0, caster.position(), ball, beam);
        // No aura any more (Stark 2026-11-29, preview approved): purple lightning over him, the dome of energy round him
        // and a strong purple on the place (CargaNet.GALICK, drawn by CargaVegeta).
        int[] hum = {MoveSound.held(level, caster.position(), ModSounds.VEGETA_GG_CARGA, 1)};
        int[] fired = {-1};
        float[] charge = {0};
        boolean[] big = {false};
        Map<Integer, Integer> hitAt = new HashMap<>();
        // the one the beam caught first: the charged beam drags it back along itself and blows up on it (the preview)
        LivingEntity[] caught = {null};
        Tasks.add(age -> {
            if (guard.broken()) {
                MoveSound.release(level, hum[0]);
                SubCommon.cutPose(caster, "vegeta.galick");
                cena(level, caster, VegetaNet.GALICK, GokuNet.CORTOU, caster.position(), 0, 0);
                SubNet.send(level, SubNet.KI_BALL, ball, DbCommon.cupped(caster, age, true), Vec3.ZERO, 0, Db.PURPLE, 1);
                SubNet.send(level, SubNet.KI_BEAM, beam, DbCommon.hands(caster), Vec3.ZERO, 0, Db.PURPLE, 1);
                if (fired[0] < 0) {
                    SubNet.send(level, CargaNet.GALICK, caster.getId(), DbCommon.cupped(caster, age, true), DbCommon.aim(caster), charge[0], 0, 2);
                }
                return true;
            }
            SubCommon.busy(caster, 3);
            Vec3 hm = DbCommon.hands(caster);
            if (fired[0] < 0) {
                float k = Math.min(1, age / (float) GALICK_FULL);
                Vec3 cup = DbCommon.cupped(caster, age, true);
                charge[0] = k;
                boolean held = SubCommon.held(caster, age, bossCharge);
                if (held) {
                    Charge.report(caster, k);
                }
                // He walks slowly while it charges.
                caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, 2, false, false));
                // the purple ki between the palms: seen even on a quick one (the preview's 0.5 s quick charge)
                SubNet.send(level, SubNet.KI_BALL, ball, cup, Vec3.ZERO, 0.26f + 0.3f * SubCommon.smooth(k) + 0.03f * (float) Math.sin(age * 1.6), Db.PURPLE + 16 * 5, 0);
                SubNet.send(level, CargaNet.GALICK, caster.getId(), cup, DbCommon.aim(caster), k, 0, 0);
                if (age % 10 == 0 && k > 0.4f) {
                    DbCommon.screen(level, hm, 4);
                }
                if ((held || age < 9) && age < GALICK_FULL + 20) {
                    return false;
                }
                // GALICK... GUN! He turns back to the target pushing the hands forward.
                fired[0] = age;
                big[0] = age >= GALICK_QUICK + 12;
                SubNet.send(level, SubNet.KI_BALL, ball, cup, Vec3.ZERO, 0, Db.PURPLE, 1);
                SubNet.send(level, CargaNet.GALICK, caster.getId(), cup, DbCommon.aim(caster), charge[0], big[0] ? 1 : 0, 1);
                SubCommon.pose(caster, "vegeta.galick");
                cena(level, caster, VegetaNet.GALICK, 1, hm, big[0] ? 1 : 0, 0);
                GokuNet.velho(() -> DbCommon.screen(level, hm, big[0] ? 9 : 4));
                MoveSound.release(level, hum[0]);
                MoveSound.loose(level, hm, big[0] ? ModSounds.VEGETA_GG_SOLTA : ModSounds.VEGETA_GG_SOLTA_P);
                hum[0] = MoveSound.held(level, hm, ModSounds.VEGETA_GG_FEIXE, big[0] ? 1 : 1.25f);
            }
            int t = age - fired[0];
            // The quick one: thin and fast (0.7 s). The charged one: thick, longer (1.5 s), grows with the charge.
            float thick = big[0] ? 0.9f + 0.5f * charge[0] : 0.45f;
            int life = big[0] ? 30 : 14;
            boolean end = t >= life;
            Vec3 dir = DbCommon.aim(caster);
            double width = thick * 0.6 + 0.4;
            Vec3 reachEnd = DbCommon.beamEnd(caster, level, hm, dir, big[0] ? 40 : 34, width, false);
            if (caught[0] == null || !caught[0].isAlive() || caught[0].isRemoved()) {
                caught[0] = null;
                double best = Double.MAX_VALUE;
                for (LivingEntity e : Combat.alongLine(level, hm, reachEnd.add(dir.scale(1.5)), width, caster)) {
                    double d = Combat.center(e).distanceTo(hm);
                    if (d < best) {
                        best = d;
                        caught[0] = e;
                    }
                }
            }
            if (caught[0] != null && t >= (big[0] ? 4 : 2)) {
                // Held in the beam and pushed back along it (charged 3 blocks a second, quick 1.2), the beam ending on it.
                LivingEntity e = caught[0];
                Vec3 push = SubCommon.flat(dir).scale(big[0] ? 0.26 : 0.08);
                e.setDeltaMovement(push.x, Math.max(e.getDeltaMovement().y, big[0] ? 0.02 : -0.08), push.z);
                e.hurtMarked = true;
                reachEnd = hm.add(dir.scale(Math.max(1, Combat.center(e).distanceTo(hm))));
            }
            Vec3 to = hm.add(reachEnd.subtract(hm).scale(Math.min(1, t / (big[0] ? 4.0 : 2.0))));
            if (Clash.done(beam)) {
                MoveSound.release(level, hum[0]);
                SubCommon.letGo(caster, "vegeta.galick");
                cena(level, caster, VegetaNet.GALICK, 3, hm, 0, 0);
                SubNet.send(level, SubNet.KI_BEAM, beam, hm, Vec3.ZERO, 0, Db.PURPLE, 1);
                return true;
            }
            to = Clash.beam(caster, level, beam, hm, to, width, big[0] ? Clash.CARREGADO : Clash.RAPIDO, 0xB45CFF, big[0] ? 8 + 10 * charge[0] : 6);
            if (Clash.locked(beam)) {
                end = false;
            }
            SubNet.send(level, SubNet.KI_BEAM, beam, hm, to.subtract(hm), thick + (big[0] ? 0.05f * (float) Math.sin(age * 0.9) : 0), Db.PURPLE,
                    end ? 1 : 0);
            // The charged one pushes whoever it holds (it drags them back along the beam).
            float damage = big[0] ? 1.6f + 1.2f * charge[0] : 2f;
            DbCommon.hurtAlong(caster, level, hm, to, width, damage, age, 3, hitAt, dir.scale(big[0] ? 0.55 : 0.25));
            if (big[0] && t % 2 == 0 && t > 2) {
                // It tears the ground under it.
                Vec3 q = hm.add(to.subtract(hm).scale(0.3 + 0.7 * SubCommon.RANDOM.nextDouble()));
                double g = DbCommon.groundY(level, q);
                if (q.y - g < 3) {
                    JjCommon.crater(level, new Vec3(q.x, g, q.z), 1.1, 0.6, 2);
                }
            }
            hum[0] = MoveSound.renew(level, hm, ModSounds.VEGETA_GG_FEIXE, big[0] ? 1 : 1.25f, hum[0], t, 32);
            if (end) {
                MoveSound.release(level, hum[0]);
                Clash.forget(beam);
                SubCommon.letGo(caster, "vegeta.galick");
                // The end of the charged one blows up (radius 4.4) on the one it held; the quick one only pops.
                float blast = big[0] ? 4.4f : 1.8f;
                if (caught[0] != null && caught[0].isAlive()) {
                    to = Combat.center(caught[0]);
                }
                Vec3 at = to;
                double ground = DbCommon.groundY(level, to);
                cena(level, caster, VegetaNet.GALICK, 2, at, blast, (float) ground);
                GokuNet.velho(() -> DbCommon.boom(level, at, blast, Db.PURPLE, 5, null));
                MoveSound.loose(level, to, ModSounds.VEGETA_GG_FIM, big[0] ? 1 : 0.6f, big[0] ? 1 : 1.35f);
                if (to.y - ground < blast) {
                    JjCommon.crater(level, new Vec3(to.x, ground, to.z), big[0] ? 3.2 : 1.4, big[0] ? 1.6 : 0.6, big[0] ? 24 : 4);
                }
                DbCommon.hurtRadius(caster, level, to, blast, big[0] ? 6 + 6 * charge[0] : 2, big[0] ? 1.4 : 0.6, big[0] ? 0.55 : 0.25);
                if (big[0]) {
                    GokuNet.velho(() -> DbCommon.screen(level, at, 6));
                }
                return true;
            }
            return false;
        });
        return true;
    }

    // ---------- B: Galick Impact ----------

    private static final double IMPACT_RANGE = 12;

    // The rush, frame by frame as in the preview (forja/vegeta-kit/principe.js), in ticks of its own clock: 0-3 dash
    // (speed lines), 4 stomach, 10/12/14/16 the four punches, 19 uppercut, 29 he vanishes, 32 he is above it, 35 hammer
    // (speed lines), then it is driven down FORWARD on a diagonal at the preview's speed (down 30 and forward 24 blocks a
    // second) until it hits the ground, the palm aims at it for 9 ticks while the ball grows, 3 ticks of flight, the
    // blast. Every blow stops the rush's clock for a moment like the preview's hit stop (its world ran at 4% for
    // 0.05 + 0.06 x power seconds): the blows read one by one instead of all at once (Stark 2026-11-27).
    private static final int IP_STOMACH = 4;
    private static final int[] IP_PUNCHES = {10, 12, 14, 16};
    private static final int IP_UPPER = 19;
    private static final int IP_VANISH = 29;
    private static final int IP_ABOVE = 32;
    private static final int IP_HAMMER = 35;
    private static final int IP_AIM = 9;
    private static final int IP_FLIGHT = 3;
    private static final int IP_AFTER = 4;
    // The hammer's dive, per tick (the preview's tv = (0, -30, -24) blocks a second).
    private static final double IP_DIVE_DOWN = 1.5;
    private static final double IP_DIVE_FWD = 1.2;
    // Hit stops in ticks: stomach, each punch, uppercut, hammer, landing, blast.
    private static final int STOP_STOMACH = 2;
    private static final int STOP_PUNCH = 1;
    private static final int STOP_UPPER = 2;
    private static final int STOP_HAMMER = 2;
    private static final int STOP_LAND = 2;
    private static final int STOP_BOOM = 2;
    // Long enough for the whole rush with its stops; the holds are let go when it ends.
    private static final int IP_HOLD = 140;
    // Where his open palm is while it aims (from vegeta.rush_palma), in blocks from his feet: the ball grows there.
    private static final double PALM_FWD = 0.91;
    private static final double PALM_UP = 0.9;
    private static final double PALM_RIGHT = 0.1;

    private static boolean galickImpact(LivingEntity caster, ServerLevel level) {
        LivingEntity found = SubCommon.aimed(caster, IMPACT_RANGE);
        if (found == null) {
            found = nearestInFront(caster, level, IMPACT_RANGE);
        }
        if (found == null) {
            SubCommon.warn(caster, "vegeta.impact_no_target", (int) IMPACT_RANGE);
            return false;
        }
        LivingEntity target = found;
        SubCommon.Guard guard = SubCommon.guard(caster);
        int ballId = SubNet.newId();
        Vec3 start = caster.position();
        Vec3 t0 = target.position();
        Vec3 fwd0 = SubCommon.flat(t0.subtract(start));
        Vec3 fwd = fwd0.lengthSqr() < 1.0E-4 ? SubCommon.flat(caster.getLookAngle()) : fwd0.normalize();
        // Where everything happens, worked out as it goes: the target's spot (pushed back by the punches, thrown up by the
        // uppercut, driven into the ground by the hammer) and his own beside it.
        Vec3[] tp = {t0};
        Vec3[] cp = {start};
        Vec3[] apex = {null};
        Vec3[] land = {null};
        Vec3[] hammerFrom = {null};
        Vec3[] above = {null};
        Vec3[] ballFrom = {null};
        Runnable[] holds = new Runnable[2];
        boolean[] over = {false};
        // The rush's own clock (stands still during a hit stop) and the ticks of stop still to wait.
        int[] clock = {0};
        int[] stop = {0};
        // Where he left the ground, for the blue copy left there while he is gone.
        Vec3[] left = {null};
        // When the dive reaches the ground (worked out on the hammer), and from it the aim, the throw, the blast, the end.
        int[] landAt = {Integer.MAX_VALUE};
        int[] diveEnd = {Integer.MAX_VALUE};
        Vec3[] diveStep = {Vec3.ZERO};
        SubCommon.busy(caster, 3);
        // The whole rush is one animation of his and one of whoever takes it (tools/poses/rush, Stark's approved preview of
        // 2026-12-26), with this clock's hit stops inside; both have a second one from the landing on, since the fall lasts
        // as long as the ground is far.
        SubCommon.pose(caster, "vegeta.rush");
        GokuNet.cena(level, caster, VegetaNet.IMPACTO, 0, start, fwd, target.getId(), ballId);
        MoveSound.own(level, start, ModSounds.VEGETA_IP_AVANCA);
        int[] hum = {0};
        Vec3 front = t0.subtract(fwd.scale(1.1));
        // The dash: blue copies of him left on the way (the preview's afterimages) and the speed lines.
        SubNet.send(level, SubNet.AFTERIMAGE, caster.getId(), start, front.subtract(start), caster.getBbHeight(), 2, 0);
        GokuNet.velho(() -> DbCommon.screen(level, start, 61));
        holds[0] = Freeze.holdLookFree(caster, IP_HOLD, a -> cp[0]);
        Runnable release = () -> {
            for (Runnable r : holds) {
                if (r != null) {
                    r.run();
                }
            }
        };
        Tasks.add(real -> {
            if (over[0]) {
                return true;
            }
            if (guard.broken() || !caster.isAlive() || !target.isAlive() || target.isRemoved() || real > IP_HOLD - 2) {
                over[0] = true;
                MoveSound.release(level, hum[0]);
                release.run();
                cena(level, caster, VegetaNet.IMPACTO, GokuNet.CORTOU, cp[0], 0, 0);
                unstick(level, caster, tp[0], fwd, start);
                SubNet.send(level, SubNet.KI_BALL, ballId, cp[0], Vec3.ZERO, 0, Db.GOLD, 1);
                caster.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, false, false));
                SubCommon.pose(caster, "");
                if (holds[1] != null) {
                    SubCommon.pose(target, "");
                }
                return true;
            }
            SubCommon.busy(caster, 3);
            if (holds[1] != null && real % 10 == 0) {
                // held and stunned for as long as the rush goes on (topped up: its length depends on the stops and the fall)
                com.starkinhon.battlegroundsmod.combat.Stun.apply(target, 30);
            }
            if (stop[0] > 0) {
                // A hit stop: nothing moves, the clock waits.
                stop[0]--;
                return false;
            }
            int age = clock[0]++;
            if (age <= 3) {
                float k = SubCommon.smooth(age / 3f);
                cp[0] = start.lerp(front, k).add(0, 0.25 * Math.sin(k * Math.PI), 0);
                face(caster, target.position());
                return false;
            }
            if (age == IP_STOMACH) {
                // A guard up from the front parries the first punch: the rush breaks (blockGrab stuns him).
                if (com.starkinhon.battlegroundsmod.combat.Defense.blockGrab(target, caster)) {
                    over[0] = true;
                    release.run();
                    cena(level, caster, VegetaNet.IMPACTO, GokuNet.CORTOU, cp[0], 0, 0);
                    SubCommon.pose(caster, "");
                    return true;
                }
                holds[1] = Freeze.hold(target, IP_HOLD, a -> tp[0]);
                com.starkinhon.battlegroundsmod.combat.Stun.apply(target, 30);
                // Turned to him: its animation is made facing the blows.
                Freeze.face(target, (float) (Math.atan2(fwd.x, -fwd.z) * 180 / Math.PI), 0);
                SubCommon.pose(target, "vegeta.rush_alvo");
                blow(caster, level, target, tp[0], 0, 4, 0.9f, 12, ModSounds.VEGETA_IP_BARRIGA);
                stop[0] = STOP_STOMACH;
            }
            if (age > IP_STOMACH && age <= IP_STOMACH + 3) {
                // Doubled over by the punch, pushed back (it never topples onto him).
                tp[0] = t0.add(fwd.scale(0.6 * SubCommon.smooth((age - IP_STOMACH) / 3f)));
            }
            for (int i = 0; i < IP_PUNCHES.length; i++) {
                if (age == IP_PUNCHES[i]) {
                    blow(caster, level, target, tp[0], 1 + i, 2.5f, 0.55f, i % 2 == 0 ? 15 : 8, ModSounds.VEGETA_IP_SOCO);
                    stop[0] = STOP_PUNCH;
                }
                if (age > IP_PUNCHES[i] && age <= IP_PUNCHES[i] + 2) {
                    tp[0] = tp[0].add(fwd.scale(0.08));
                }
            }
            if (age >= IP_STOMACH && age < IP_UPPER + 2) {
                // He keeps right in front of it while the punches push it back.
                cp[0] = tp[0].subtract(fwd.scale(1.05));
                face(caster, tp[0]);
            }
            if (age == IP_UPPER) {
                blow(caster, level, target, tp[0], 5, 5, 1f, 14, ModSounds.VEGETA_IP_SOBE);
                apex[0] = tp[0].add(fwd.scale(1.2)).add(0, 10, 0);
                hammerFrom[0] = tp[0];
                stop[0] = STOP_UPPER;
            }
            if (age > IP_UPPER && age <= IP_HAMMER) {
                // Thrown ~10 blocks up, slowing near the top.
                float k = SubCommon.easeOutCubic(Math.min(1, (age - IP_UPPER) / 13f));
                Vec3 up = hammerFrom[0].lerp(apex[0], k);
                // Stops under a ceiling: the path of its head is checked, not only where it ends (a step of 2 blocks went
                // through a thin ceiling).
                double head = Math.max(0.5, target.getBbHeight());
                tp[0] = blocked(level, tp[0].add(0, head, 0), up.add(0, head + 0.1, 0)) ? tp[0] : up;
            }
            if (age == IP_VANISH) {
                cena(level, caster, VegetaNet.IMPACTO, 2, cp[0], 0, 0);
                GokuNet.velho(() -> SubNet.send(level, SubNet.VANISH, 0, cp[0].add(0, 1, 0), Vec3.ZERO, 0, 0, 0));
                MoveSound.loose(level, cp[0], ModSounds.VEGETA_IP_SOME);
            }
            if (age > IP_VANISH && age <= IP_ABOVE) {
                // Unseen (his animation hides him) he is already taken up there, so nobody sees the way up.
                if (left[0] == null) {
                    left[0] = cp[0];
                }
                cp[0] = overTarget(level, caster, tp[0], fwd);
                face(caster, tp[0]);
            }
            if (age == IP_ABOVE) {
                // Out of nowhere above it, a little behind (on his own side): the hammer goes FORWARD.
                above[0] = cp[0];
                SubNet.send(level, SubNet.AFTERIMAGE, caster.getId(), left[0], above[0].subtract(left[0]), caster.getBbHeight(), 2, 0);
                GokuNet.velho(() -> SubNet.send(level, SubNet.VANISH, 0, cp[0].add(0, 1, 0), Vec3.ZERO, 0, 0, 0));
            }
            if (age > IP_ABOVE && age <= IP_HAMMER) {
                // Down onto it with the hammer: on the blow his feet are level with it and both fists reach its belly.
                Vec3 up = overTarget(level, caster, tp[0], fwd);
                cp[0] = new Vec3(up.x, tp[0].y + (up.y - tp[0].y) * (IP_HAMMER - age) / (IP_HAMMER - IP_ABOVE), up.z);
                face(caster, tp[0]);
            }
            if (age == IP_HAMMER) {
                blow(caster, level, target, tp[0], 6, 6, 1.3f, 14, ModSounds.VEGETA_IP_MARTELO);
                hum[0] = MoveSound.held(level, tp[0], ModSounds.VEGETA_IP_CAI, 1);
                GokuNet.velho(() -> DbCommon.screen(level, tp[0], 61));
                // Driven down FORWARD on a diagonal at a steady speed (the preview: 30 down, 24 forward a second), far
                // from his feet: it lands where that line meets the ground.
                // The ground is looked for far down (floorBelow): DbCommon.groundY only looks 9.5 blocks down and gave back
                // the point in the air itself when the target was thrown higher, so it "landed" in mid-air and the Big Bang
                // came before it was driven into the ground (Stark 2026-11-28).
                double h = Math.max(1.5, tp[0].y - floorBelow(level, tp[0].add(fwd.scale(4))));
                int dive = Math.max(3, (int) Math.ceil(h / IP_DIVE_DOWN));
                diveStep[0] = fwd.scale(IP_DIVE_FWD).add(0, -IP_DIVE_DOWN, 0);
                Vec3 goal = tp[0].add(fwd.scale(IP_DIVE_FWD * dive));
                land[0] = new Vec3(goal.x, floorBelow(level, goal), goal.z);
                // it lands when the dive meets the ground (below); the count is only its upper bound
                diveEnd[0] = IP_HAMMER + dive + 20;
                hammerFrom[0] = tp[0];
                above[0] = cp[0];
                stop[0] = STOP_HAMMER;
            }
            if (age > IP_HAMMER && age < landAt[0]) {
                Vec3 next = tp[0].add(diveStep[0]);
                double floor = floorBelow(level, tp[0]);
                if (next.y <= floor + 0.05 || SubCommon.solid(level, next.add(0, 0.2, 0)) || age >= diveEnd[0]) {
                    // It meets the ground, wherever it is (a slope, a wall, a long way down): it lands HERE, in the ground,
                    // never in the air. Nothing comes before it lands.
                    land[0] = new Vec3(tp[0].x, floor, tp[0].z);
                    landAt[0] = age;
                } else {
                    tp[0] = next;
                }
                // He stays where he struck, coming down to 3.4 blocks over the ground.
                cp[0] = new Vec3(above[0].x, Math.max(land[0].y + 3.4, above[0].y - 0.4 * (age - IP_HAMMER)), above[0].z);
                face(caster, tp[0]);
            }
            if (age == landAt[0]) {
                tp[0] = land[0];
                JjCommon.crater(level, land[0], 2.4, 1.4, 14);
                MoveSound.release(level, hum[0]);
                cena(level, caster, VegetaNet.IMPACTO, 3, land[0], 0, 0);
                GokuNet.velho(() -> {
                    DbCommon.boom(level, land[0].add(0, 0.6, 0), 1.8f, Db.GOLD_W, 3, null);
                    DbCommon.screen(level, land[0], 10);
                });
                MoveSound.loose(level, land[0].add(0, 0.6, 0), ModSounds.VEGETA_IP_CHAO);
                SubCommon.pose(caster, "vegeta.rush_palma");
                SubCommon.pose(target, "vegeta.rush_alvo_chao");
                stop[0] = STOP_LAND;
            }
            // Not landed yet: none of it comes. Far off, but never near Integer.MAX_VALUE: boomAt + IP_AFTER overflowed to a
            // negative number and ended the rush on its first tick (Stark 2026-11-28: "para no primeiro golpe").
            int never = 1 << 20;
            int throwAt = landAt[0] == Integer.MAX_VALUE ? never : landAt[0] + 1 + IP_AIM;
            int boomAt = landAt[0] == Integer.MAX_VALUE ? never : throwAt + IP_FLIGHT;
            if (age > landAt[0]) {
                // Lying on the bottom of the crater the landing dug, not on the ground that was there.
                double bottom = Math.max(land[0].y - 3, Math.min(land[0].y, floorBelow(level, tp[0])));
                tp[0] = new Vec3(tp[0].x, Math.max(bottom, tp[0].y - 0.5), tp[0].z);
            }
            if (age > landAt[0] && age < throwAt) {
                // Lying in the crater, still; the palm aimed at it from where he struck, the yellow ball swells in it.
                cp[0] = new Vec3(above[0].x, Math.max(land[0].y + 3.2, cp[0].y - 0.35), above[0].z);
                face(caster, tp[0]);
                float k = SubCommon.smooth((age - landAt[0]) / (float) IP_AIM);
                Vec3 palm = cp[0].add(fwd.scale(PALM_FWD)).add(0, PALM_UP, 0).add(fwd.cross(new Vec3(0, 1, 0)).scale(PALM_RIGHT));
                ballFrom[0] = palm.add(tp[0].add(0, 0.4, 0).subtract(palm).normalize().scale(0.3));
                SubNet.send(level, SubNet.KI_BALL, ballId, ballFrom[0], Vec3.ZERO, 0.1f + 0.3f * k, Db.GOLD, 0);
                if (age == landAt[0] + 3) {
                    MoveSound.own(level, ballFrom[0], ModSounds.VEGETA_IP_BOLA);
                }
            }
            if (age >= throwAt && age < boomAt) {
                float k = (age - throwAt + 1) / (float) IP_FLIGHT;
                SubNet.send(level, SubNet.KI_BALL, ballId, ballFrom[0].lerp(tp[0].add(0, 0.4, 0), k), Vec3.ZERO, 0.4f, Db.GOLD, 0);
            }
            if (age == boomAt) {
                Vec3 at = tp[0].add(0, 0.4, 0);
                SubNet.send(level, SubNet.KI_BALL, ballId, at, Vec3.ZERO, 0, Db.GOLD, 1);
                cena(level, caster, VegetaNet.IMPACTO, 4, at, 0, 0);
                GokuNet.velho(() -> {
                    DbCommon.boom(level, at, 3.4f, Db.GOLD, 9, null);
                    DbCommon.screen(level, at, 14);
                });
                MoveSound.loose(level, at, ModSounds.VEGETA_IP_ESTOURA);
                Combat.hurtMagic(caster, target, 9);
                for (LivingEntity e : Combat.inRadius(level, at, 3.4, caster)) {
                    if (e != target) {
                        Combat.hurtMagic(caster, e, 5);
                        Combat.pushFrom(e, at, 1, 0.5);
                    }
                }
                JjCommon.crater(level, land[0], 3.4, 2.2, 24);
                stop[0] = STOP_BOOM;
            }
            if (age >= boomAt + IP_AFTER) {
                over[0] = true;
                release.run();
                unstick(level, caster, tp[0], fwd, start);
                com.starkinhon.battlegroundsmod.combat.Stun.apply(target, 25);
                // Down from the air without hurting himself.
                caster.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, false, false));
                // (their animations run on: he comes down, the target lies there and gets up as the stun ends)
                return true;
            }
            return false;
        });
        return true;
    }

    // One blow of the rush: damage, the stop-frame flash, its own little shockwave and the sound.
    private static void blow(LivingEntity caster, ServerLevel level, LivingEntity target, Vec3 feet, int which, float damage, float size,
            int preset, java.util.function.Supplier<net.minecraft.sounds.SoundEvent> sound) {
        Combat.hurt(caster, target, damage);
        Vec3 c = Combat.center(target);
        cena(level, caster, VegetaNet.IMPACTO, 1, feet.add(0, target.getBbHeight() * 0.5, 0), which, 0);
        GokuNet.velho(() -> {
            DbCommon.hit(level, c, size, Db.GOLD);
            DbCommon.screen(level, c, preset);
        });
        MoveSound.loose(level, c, sound, 1, MoveSound.vary());
    }

    // Where he comes out above the target (a little behind it, 2.7 blocks up), never through a ceiling: the hold carries
    // him without collisions, so in a low place (the metro platform, ceiling 8 blocks up) he was put on the other side of
    // it, over the arena's barrier ceiling, and stayed up there when the rush ended (Stark 2026-12-02, Dungeon Caos).
    // Under a roof he comes out as high as fits under it, never below the target.
    private static Vec3 overTarget(ServerLevel level, LivingEntity caster, Vec3 target, Vec3 fwd) {
        Vec3 want = target.subtract(fwd.scale(0.6)).add(0, 2.7, 0);
        double tall = caster.getBbHeight() + 0.1;
        var hit = level.clip(new net.minecraft.world.level.ClipContext(target.add(0, 0.9, 0), want.add(0, tall, 0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE,
                net.minecraft.world.phys.shapes.CollisionContext.empty()));
        if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
            return want;
        }
        return new Vec3(want.x, Math.max(target.y, Math.min(want.y, hit.getLocation().y - tall)), want.z);
    }

    // A block anywhere on the line between two points.
    private static boolean blocked(ServerLevel level, Vec3 from, Vec3 to) {
        return level.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()))
                .getType() != net.minecraft.world.phys.HitResult.Type.MISS;
    }

    // When the rush ends (or breaks): if the hold left him inside blocks, he is put where he fits: on the ground just
    // behind the target, else where he started the rush. Out in the air he just comes down (slow falling).
    private static void unstick(ServerLevel level, LivingEntity caster, Vec3 target, Vec3 fwd, Vec3 start) {
        if (level.noCollision(caster)) {
            return;
        }
        Vec3 behind = target.subtract(fwd.scale(1.2));
        Vec3[] spots = {new Vec3(behind.x, floorBelow(level, behind), behind.z), new Vec3(target.x, floorBelow(level, target), target.z), start};
        for (Vec3 at : spots) {
            if (level.noCollision(caster, caster.getBoundingBox().move(at.subtract(caster.position())))) {
                caster.teleportTo(at.x, at.y, at.z);
                caster.setDeltaMovement(Vec3.ZERO);
                caster.fallDistance = 0;
                return;
            }
        }
    }

    // The top of the ground under `at`, however far down (up to 96 blocks; past that the world's surface there).
    private static double floorBelow(ServerLevel level, Vec3 at) {
        Vec3 from = at.add(0, 1.5, 0);
        var hit = level.clip(new net.minecraft.world.level.ClipContext(from, from.add(0, -96, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
            return hit.getLocation().y;
        }
        return level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, net.minecraft.util.Mth.floor(at.x), net.minecraft.util.Mth.floor(at.z));
    }

    private static void face(LivingEntity caster, Vec3 at) {
        Vec3 d = at.subtract(caster.position());
        float yaw = (float) (Math.atan2(-d.x, d.z) * 180 / Math.PI);
        caster.setYRot(yaw);
        caster.setYHeadRot(yaw);
        caster.yBodyRot = yaw;
    }

    // ---------- V: Final Flash ----------

    private static final float FLASH_BOOM = 8.6f;

    private static boolean finalFlash(LivingEntity caster, ServerLevel level) {
        SubCommon.Guard guard = SubCommon.guard(caster);
        int join = 80;
        int fire = 90;
        int end = 150;
        int right = SubNet.newId();
        int left = SubNet.newId();
        int beam = SubNet.newId();
        SubCommon.pose(caster, "vegeta.flash");
        cena(level, caster, VegetaNet.FINAL_FLASH, 0, caster.position(), right, 0);
        // No aura any more (Stark 2026-11-29, preview approved): thick yellow lightning from the balls, rocks rising round
        // him; fired, a yellow flash and blue lightning round the beam (CargaNet.FINAL_FLASH, drawn by CargaVegeta).
        int me = caster.getId();
        MoveSound.own(level, caster.position(), ModSounds.VEGETA_FF_CARGA);
        int[] hum = {0};
        Map<Integer, Integer> hitAt = new HashMap<>();
        Vec3[] start = {null};
        Tasks.add(age -> {
            if (guard.broken()) {
                MoveSound.release(level, hum[0]);
                SubCommon.cutPose(caster, "vegeta.flash");
                cena(level, caster, VegetaNet.FINAL_FLASH, GokuNet.CORTOU, caster.position(), 0, 0);
                SubNet.send(level, SubNet.KI_BALL, right, caster.position(), Vec3.ZERO, 0, Db.GOLD, 1);
                SubNet.send(level, SubNet.KI_BALL, left, caster.position(), Vec3.ZERO, 0, Db.GOLD, 1);
                SubNet.send(level, SubNet.KI_BEAM, beam, caster.position(), Vec3.ZERO, 0, Db.GOLD, 1);
                SubNet.send(level, CargaNet.FINAL_FLASH, me, caster.position(), Vec3.ZERO, 0, 0, 2);
                return true;
            }
            SubCommon.busy(caster, 3);
            if (age < fire) {
                // Charged with the arms open: still and open to hits.
                Freeze.holdLookFree(caster, 2);
                float k = SubCommon.smooth((age - 6) / 60f);
                Vec3 look = caster.getLookAngle();
                Vec3 side = SubCommon.flat(look).cross(new Vec3(0, 1, 0));
                Vec3 chest = caster.position().add(0, caster.getBbHeight() * 0.72, 0);
                if (age < join + 4) {
                    Vec3 pr = chest.add(side.scale(0.95)), pl = chest.add(side.scale(-0.95));
                    SubNet.send(level, SubNet.KI_BALL, right, pr, Vec3.ZERO, 0.1f + 0.18f * k, Db.GOLD, 0);
                    SubNet.send(level, SubNet.KI_BALL, left, pl, Vec3.ZERO, 0.1f + 0.18f * k, Db.GOLD, 0);
                    SubNet.send(level, CargaNet.FINAL_FLASH, me, pr, pl.subtract(pr), k, 0, 0);
                } else {
                    Vec3 pr = DbCommon.hands(caster).add(look.scale(0.3));
                    SubNet.send(level, SubNet.KI_BALL, left, chest, Vec3.ZERO, 0, Db.GOLD, 1);
                    SubNet.send(level, SubNet.KI_BALL, right, pr, Vec3.ZERO, 0.6f, Db.GOLD, 0);
                    SubNet.send(level, CargaNet.FINAL_FLASH, me, pr, Vec3.ZERO, k, 1, 0);
                }
                if (age % 7 == 0) {
                    DbCommon.screen(level, caster.position(), 4);
                }
                return false;
            }
            if (age == fire) {
                com.starkinhon.battlegroundsmod.combat.UltPrep.done(caster);
                SubNet.send(level, SubNet.KI_BALL, right, caster.position(), Vec3.ZERO, 0, Db.GOLD, 1);
                cena(level, caster, VegetaNet.FINAL_FLASH, 1, caster.position(), 0, 0);
                GokuNet.velho(() -> DbCommon.screen(level, Combat.center(caster), 7));
                MoveSound.loose(level, caster.position(), ModSounds.VEGETA_FF_SOLTA);
                hum[0] = MoveSound.held(level, caster.position(), ModSounds.VEGETA_FF_FEIXE, 1);
                start[0] = caster.position();
            }
            int t = age - fire;
            Vec3 from = DbCommon.hands(caster).add(caster.getLookAngle().scale(0.3));
            Vec3 dir = caster.getLookAngle();
            Vec3 far = DbCommon.beamEnd(caster, level, from, dir, 40, 1.6, true);
            Vec3 to = from.add(far.subtract(from).scale(Math.min(1, t / 6.0)));
            boolean done = age >= end;
            // Clash de poderes: a beam coming the other way (or a ball) locks it into a clash point
            if (Clash.done(beam)) {
                MoveSound.release(level, hum[0]);
                cena(level, caster, VegetaNet.FINAL_FLASH, 3, from, 0, 0);
                SubNet.send(level, SubNet.KI_BEAM, beam, from, Vec3.ZERO, 0, Db.GOLD, 1);
                return true;
            }
            to = Clash.beam(caster, level, beam, from, to, 1.6, Clash.ULT, 0xFFE066, 14f);
            if (Clash.locked(beam)) {
                done = false;
            }
            SubNet.send(level, SubNet.KI_BEAM, beam, from, to.subtract(from), 2.6f + 0.2f * (float) Math.sin(age), Db.GOLD, done ? 1 : 0);
            SubNet.send(level, CargaNet.FINAL_FLASH, me, from, to.subtract(from), 1, 1, 1);
            // Goes through everything: everyone in the way, 3 blocks wide.
            DbCommon.hurtAlong(caster, level, from, to, 1.6, 2.2f, age, 4, hitAt, dir.scale(0.3));
            // The furrow only when fired from the ground (flying, it was drawn floating in the air: Stark 2026-11-21).
            if (t == 2 && SubCommon.aboveGround(level, start[0], 3) < 3) {
                Vec3 flat = SubCommon.flat(dir);
                double ground = DbCommon.groundY(level, start[0].add(flat.scale(1)));
                GokuNet.velho(() -> SubNet.send(level, SubNet.SCAR, 0, new Vec3(start[0].x, ground, start[0].z).add(flat), flat.scale(Math.min(40, far.distanceTo(from))), 3, 140, 0));
            }
            hum[0] = MoveSound.renew(level, from, ModSounds.VEGETA_FF_FEIXE, 1, hum[0], t, 62);
            if (t % 2 == 0 && t > 2) {
                // It tears the ground up under it as it passes.
                Vec3 q = from.add(to.subtract(from).scale(0.3 + 0.7 * SubCommon.RANDOM.nextDouble()));
                double g = DbCommon.groundY(level, q);
                if (q.y - g < 3.5) {
                    JjCommon.crater(level, new Vec3(q.x, g, q.z), 1.4, 0.8, 2);
                }
            }
            if (done) {
                MoveSound.release(level, hum[0]);
                // The blast where the beam ends (twice the old 4.3): it hurts round it too, not only along the beam.
                Clash.forget(beam);
                Vec3 at = to;
                cena(level, caster, VegetaNet.FINAL_FLASH, 2, at, (float) DbCommon.groundY(level, at), 0);
                GokuNet.velho(() -> DbCommon.boom(level, at, FLASH_BOOM, Db.GOLD, 8, null));
                MoveSound.loose(level, at, ModSounds.VEGETA_FF_FIM);
                DbCommon.hurtRadius(caster, level, to, FLASH_BOOM * 1.2, 14, 1.4, 0.5);
                double g = DbCommon.groundY(level, to);
                if (to.y - g < FLASH_BOOM) {
                    JjCommon.crater(level, new Vec3(to.x, g, to.z), FLASH_BOOM, FLASH_BOOM * 0.5, 50);
                }
            }
            return done;
        });
        return true;
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        ZENKAI.remove(caster.getId());
    }
}
