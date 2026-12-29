// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.BlocosVoando;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Shift+C with the ult bar full, Porta dos Deuses (Bab-ili; preview SCENES.porta, v17), the second ult: with the bar not
// full the key is the Onda do Rei. He rises 25 blocks, the day turns to night, a seal the size of the sky is drawn over the
// target and 2000 portals open behind him; at 6 s the whole Treasury falls for 4 s on a radius of 46, he closes the hand and
// every weapon is torn out of the ground and swallowed by the seal, that shuts into one gate; out of it falls the King's
// sword, 100 blocks long, and eight more as big as towers make a crown round it. He ends standing on its pommel.
// The rain takes 28% of a life at most, the sword 26% in the middle, the crown about 8%. A stun before the first weapon
// falls breaks it; 6 s from the portals' night to the rain, to get out of the circle.
public final class Porta {
    public static final int SLOT = PowerData.SLOT_SHIFT + 2;
    public static final Ability ABILITY = new Ability(0, 0, Porta::use);
    private static final double FAR = 90, RADIUS = 46, LOW = 9;
    private static final int RAIN = ticks(PortaPlan.R0), CLOSE = ticks(PortaPlan.V0), GATE = ticks(PortaPlan.GATE), FALL = ticks(PortaPlan.SWORD_FALL);
    private static final int JUMP = 318, POMMEL = 362, FREE = 420, OVER = 450;
    public static final int TICKS = OVER;
    // The camera is his again (client/fx/gg/GgCinema): till then nothing touches him.
    private static final int SEEN = 388;
    // Who comes this near him is thrown back; how far around the target and around him nobody teleports.
    private static final double WALL = 24, WALL_AIR = 12, SCENE = RADIUS + 18, BESIDE = 48;

    // The mob's next Shift+C is this one (it has no bar: GilgameshTactics decides).
    private static final java.util.Set<Integer> PLAN = new java.util.HashSet<>();

    private Porta() {
    }

    // Who is in the middle of one, from the key to when he is let go: the boss's AI starts nothing else till then.
    private static final java.util.Set<Integer> RUNNING = new java.util.HashSet<>();

    public static boolean running(LivingEntity caster) {
        return RUNNING.contains(caster.getId());
    }

    static void resetStatics() {
        PLAN.clear();
        RUNNING.clear();
        OPEN.clear();
    }

    // The ones whose seal is in the sky: from it till his camera is back nobody caught under it teleports, nor does
    // anyone get to him that way (Stark 2026-12-24: whoever took it only had to teleport behind him).
    private static final List<Run> OPEN = new ArrayList<>();

    static void register() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderPearl e) -> {
            if (locked(e.getPlayer(), e.getTarget())) {
                e.setCanceled(true);
            }
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityTeleportEvent.ChorusFruit e) -> {
            if (locked(e.getEntityLiving(), e.getTarget())) {
                e.setCanceled(true);
            }
        });
    }

    // Whether who may not teleport now, saying why to a player. to: where, null when it is not known yet.
    public static boolean locked(LivingEntity who, Vec3 to) {
        for (Run r : OPEN) {
            if (who != r.caster && who.level() == r.level && (r.under(who.position()) || to != null && r.under(to))) {
                SubCommon.warn(who, "gilgamesh.porta_trava");
                return true;
            }
        }
        // (every teleport of the mod asks here: under the ring of Luffy's Kaminari it is the same)
        return com.starkinhon.battlegroundsmod.power.powers.luffy.Kaminari.locks(who, to);
    }

    // The same for the jumps inside a move already going: a step beside someone is not a way out.
    public static boolean lockedJump(LivingEntity who, Vec3 to) {
        return who.position().distanceToSqr(to) > 36 && locked(who, to);
    }

    public static void plan(LivingEntity caster) {
        PLAN.add(caster.getId());
    }

    static boolean planned(LivingEntity caster) {
        return PLAN.remove(caster.getId());
    }

    // Whether there is sky enough over him to rise.
    public static boolean fits(LivingEntity caster) {
        return room(Combat.level(caster), caster.position()) >= LOW;
    }

    private static int ticks(double seconds) {
        return (int) Math.round(seconds * 20);
    }

    // Whether Shift+C is the ult now: both sides ask it (the key and the name on the HUD).
    public static boolean ready(LivingEntity caster) {
        return Gilgamesh.is(caster) && caster.getData(ModAttachments.POWER).ult >= PowerData.MAX_ULT && !(caster.getVehicle() instanceof Vimana);
    }

    private static boolean use(LivingEntity caster, ServerLevel level) {
        Vec3 foot = SubCommon.ground(level, caster.position());
        double height = room(level, foot);
        if (height < LOW) {
            return Gilgamesh.no(caster, "porta_teto");
        }
        // over whoever he looks at or the ground there; looking at nothing, 50 blocks ahead
        Vec3 aim = SubCommon.aimPoint(caster, FAR), fw = Combat.flatLook(caster), flat = new Vec3(aim.x - foot.x, 0, aim.z - foot.z);
        double far = flat.length();
        if (far > 4) {
            fw = flat.scale(1 / far);
        }
        far = far > FAR - 3 ? 50 : Mth.clamp(far, 34, 70);
        double cx = foot.x + fw.x * far, cz = foot.z + fw.z * far;
        Vec3 c = new Vec3(cx, Mth.clamp(Ruin.ground(level, Mth.floor(cx), Mth.floor(cz)) + 1, foot.y - 30, foot.y + 30), cz);
        int seed = SubCommon.RANDOM.nextInt(1 << 20), me = caster.getId();
        PortaPlan plan = new PortaPlan(foot, fw, c, height, seed);
        SubCommon.busy(caster, FREE);
        SubCommon.pose(caster, "gilgamesh.porta");
        GgNet.send(level, GgNet.PORTA, me, foot, fw.x, fw.z, c.x - foot.x, c.y - foot.y, c.z - foot.z, height, seed);
        new Run(caster, level, plan).start();
        return true;
    }

    // How high he can rise there, at most 25.
    private static double room(ServerLevel level, Vec3 foot) {
        for (int y = 2; y <= 28; y++) {
            BlockPos p = BlockPos.containing(foot.x, foot.y + y, foot.z);
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                return Math.min(25, y - 3);
            }
        }
        return 25;
    }

    // One use of it, from the key to the dust.
    private static final class Run {
        final LivingEntity caster;
        final ServerLevel level;
        final PortaPlan plan;
        final int me;
        final Vec3 from;
        final SubCommon.Guard guard;
        final boolean breaks;
        // the weapons in the order they land
        final List<Landing> falling = new ArrayList<>();
        int landed;
        final Map<Integer, Float> took = new HashMap<>();
        final Map<Integer, Integer> last = new HashMap<>();
        final Dig dig;
        Runnable free;
        Vec3 pommel;
        // how deep each point goes, seen from the target's ground: the sword, then the crown
        final double[] tips = new double[1 + PortaPlan.CROWN.length];
        final int[] hits = new int[tips.length];
        boolean over;
        // who is held to watch, and what lets go of them
        final Map<LivingEntity, Runnable> watching = new HashMap<>();
        final Map<Integer, Integer> thrown = new HashMap<>();

        Run(LivingEntity caster, ServerLevel level, PortaPlan plan) {
            this.caster = caster;
            this.level = level;
            this.plan = plan;
            this.me = caster.getId();
            this.from = caster.position();
            this.guard = SubCommon.guard(caster);
            this.breaks = BlockRules.canBreak(level);
            this.dig = new Dig(level);
        }

        void start() {
            for (PortaPlan.Weapon w : plan.weapons) {
                if (w.f < 90) {
                    double x = plan.c.x + w.x, z = plan.c.z + w.z;
                    double y = level.hasChunk(Mth.floor(x) >> 4, Mth.floor(z) >> 4) ? Ruin.ground(level, Mth.floor(x), Mth.floor(z)) + 1 : plan.c.y;
                    falling.add(new Landing(w, new Vec3(x, y, z), ticks(w.lands(plan.c, y))));
                }
            }
            falling.sort((a, b) -> Integer.compare(a.at, b.at));
            RUNNING.add(me);
            free = Freeze.holdLookFree(caster, FREE, this::place);
            caster.getData(ModAttachments.POWER).noFallTicks = Math.max(caster.getData(ModAttachments.POWER).noFallTicks, FREE + 200);
            Gilgamesh.sound(level, from, ModSounds.GILGAMESH_PORTA_SOBE, 1);
            Tasks.add(this::tick, this::cut);
        }

        // Where he is: up, hanging in the air, and from there to the sword's pommel.
        Vec3 place(int age) {
            double t = age / 20.0, k = 1 - Math.pow(1 - Mth.clamp((t - PortaPlan.LIFT) / PortaPlan.LIFT_TIME, 0, 1), 2.6);
            Vec3 top = plan.foot.add(0, plan.height + (t > 1.8 ? .35 * Math.sin((t - 1.8) * 1.5) : 0), 0);
            Vec3 p = from.lerp(top, k);
            if (age < JUMP || pommel == null) {
                return p;
            }
            double j = SubCommon.smooth((age - JUMP) / (float) (POMMEL - JUMP));
            return p.lerp(pommel, j).add(0, 13 * Math.sin(j * Math.PI), 0);
        }

        // Under the seal: round the target or round him, at any height.
        boolean under(Vec3 p) {
            return p.subtract(plan.c).horizontalDistance() <= SCENE || p.subtract(plan.foot).horizontalDistance() <= BESIDE;
        }

        // Nobody walks past him out of the rain: a wall of gold throws back who comes near. In front of him (and at his
        // sides) that is into the circle, behind him it is away.
        void wall(int age) {
            Vec3 at = caster.position();
            boolean ground = age < JUMP;
            for (LivingEntity t : ground ? level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(plan.foot, at).inflate(WALL),
                    e -> Combat.isTarget(e, caster)) : Combat.inRadius(level, at, WALL_AIR, caster)) {
                Vec3 out = t.position().subtract(at);
                out = new Vec3(out.x, 0, out.z);
                double far = out.length();
                if (far > (ground ? WALL : WALL_AIR) || age - thrown.getOrDefault(t.getId(), -99) < 8 || Intangible.is(t)) {
                    continue;
                }
                boolean first = age - thrown.getOrDefault(t.getId(), -99) > 20;
                thrown.put(t.getId(), age);
                out = far < .1 ? plan.fw : out.scale(1 / far);
                if (out.dot(plan.fw) > -.25) {
                    out = out.add(plan.fw).normalize();
                }
                Combat.push(t, out, 1.5 + 1.1 * (1 - far / WALL), .4);
                Vec3 hit = Combat.center(t).subtract(out.scale(.9));
                GgNet.flash(level, hit, 1.6, 0xFFB648, .2, first ? .5 : 0);
                GgNet.dust(level, hit, GgNet.BALL, 10, GgNet.GOLD_WHITE, 7, .3, .5, .9, 0, .4);
                if (first) {
                    RuinNet.ring(level, hit, 5, .6, true, 10, 0xFFE2A0);
                    Gilgamesh.loose(level, hit, ModSounds.GILGAMESH_SZ_REFLETE, .8f, Gilgamesh.about(1));
                }
            }
        }

        void cut() {
            OPEN.remove(this);
            if (!over) {
                over = true;
                RUNNING.remove(me);
                GgNet.send(level, GgNet.CANCEL, me, plan.foot);
                free.run();
                Intangible.free(caster);
                for (Map.Entry<LivingEntity, Runnable> e : watching.entrySet()) {
                    e.getValue().run();
                    Intangible.free(e.getKey());
                }
            }
        }

        boolean tick(int age) {
            if (age < RAIN && guard.broken() || caster.isRemoved()) {
                cut();
                return true;
            }
            if (age == FREE) {
                RUNNING.remove(me);
            }
            rise(age);
            if (age == ticks(PortaPlan.SEAL)) {
                scene(age);
            }
            if (age >= RAIN) {
                rain(age);
                if (age < SEEN) {
                    wall(age);
                }
            }
            if (age == SEEN) {
                OPEN.remove(this);
            }
            dig.run();
            if (age == CLOSE - 3) {
                // it takes a breath before it pulls
                Gilgamesh.loose(level, near(plan.eye), ModSounds.GILGAMESH_PORTA_SUGA, 1);
            }
            if (age == CLOSE) {
                RuinNet.tremor(level, plan.c, .8, 24, 48);
            }
            if (age > CLOSE && age < GATE) {
                pull(age);
            }
            if (age == GATE) {
                Gilgamesh.loose(level, near(plan.eye), ModSounds.GILGAMESH_PORTA_ABRE, 1);
                RuinNet.ring(level, plan.eye, 150, 5, true, 30, 0xFFC060);
                RuinNet.ring(level, plan.eye, 90, 2, true, 22, 0xFF9020);
            }
            if (age == FALL - 2) {
                aim();
            }
            for (int i = 0; age >= FALL && i < hits.length; i++) {
                if (age == hits[i]) {
                    if (i == 0) {
                        sword();
                    } else {
                        pillar(i);
                    }
                }
            }
            if (age == POMMEL && pommel != null) {
                Gilgamesh.loose(level, pommel, ModSounds.GILGAMESH_PORTA_POUSA, 1);
                RuinNet.ring(level, pommel, 14, 1.2, true, 14, 0xFFE2A0);
            }
            if (age == SEEN && caster instanceof ServerPlayer player && !player.isCreative() && !player.getData(ModAttachments.POWER).noCooldown) {
                // its own hits do not fill the bar for the next one
                player.getData(ModAttachments.POWER).ult = 0;
            }
            if (age == ticks(PortaPlan.DUST)) {
                Gilgamesh.loose(level, plan.c.add(0, 20, 0), ModSounds.GILGAMESH_PORTA_PO, 1);
            }
            over |= age >= OVER;
            return over;
        }

        // From the seal on it is a cutscene (Stark 2026-12-24: nobody may break it by acting in the middle). Nothing touches
        // him till his camera is back. Whoever is in reach sees it with him, held and unhurt, only till the rain starts:
        // from there on they have to be able to run.
        void scene(int age) {
            Intangible.hold(caster, SEEN - age);
            OPEN.add(this);
            java.util.Set<LivingEntity> all = new java.util.LinkedHashSet<>(Combat.inRadius(level, plan.c.add(0, 10, 0), SCENE, caster));
            all.addAll(Combat.inRadius(level, caster.position(), BESIDE, caster));
            for (LivingEntity t : all) {
                watching.put(t, Freeze.hold(t, RAIN - age));
                Intangible.hold(t, RAIN - age);
                if (t instanceof ServerPlayer player) {
                    GgNet.one(player, GgNet.PORTA_WATCH, me, plan.foot);
                }
            }
        }

        // A sound of the sky is heard from the caster's side, or it would be too far for him.
        Vec3 near(Vec3 sky) {
            Vec3 d = sky.subtract(caster.position());
            return caster.position().add(d.scale(Math.min(1, 24 / Math.max(1, d.length()))));
        }

        void rise(int age) {
            if (age == ticks(PortaPlan.LIFT)) {
                RuinNet.ring(level, plan.foot, 16, 1.6, false, 18, 0xC9BBA5);
                GgNet.dust(level, plan.foot, GgNet.RING, 26, GgNet.LIGHT, 12, 2, 1.4, .5, 2, .4);
            } else if (age == ticks(PortaPlan.SEAL)) {
                Gilgamesh.sound(level, near(plan.eye), ModSounds.GILGAMESH_PORTA_SELO, 1);
                RuinNet.ring(level, Combat.center(caster), 46, 2, true, 18, 0xFFC060);
                RuinNet.tremor(level, plan.foot, .7, 24, 36);
            } else if (age == ticks(PortaPlan.PORTALS)) {
                Gilgamesh.sound(level, caster.position(), ModSounds.GILGAMESH_PORTA_PORTAIS, 1);
                RuinNet.tremor(level, plan.foot, .45, 20, 48);
            } else if (age == RAIN) {
                Gilgamesh.loose(level, near(plan.c), ModSounds.GILGAMESH_PORTA_CHUVA, 1);
                RuinNet.ring(level, caster.position(), 60, 2.4, true, 16, 0xFFC060);
                RuinNet.tremor(level, plan.c, 1, 24, 90);
            }
        }

        // Each weapon that reaches the ground this tick digs it and hits who is there, or in its way.
        void rain(int age) {
            List<LivingEntity> there = null;
            double k = Mth.clamp((age / 20.0 - PortaPlan.R0) / (PortaPlan.R1 + .5 - PortaPlan.R0), 0, 1), deep = 1.2 + 6.5 * k;
            for (; landed < falling.size() && falling.get(landed).at <= age; landed++) {
                Landing l = falling.get(landed);
                if (there == null) {
                    there = Combat.inRadius(level, plan.c.add(0, 10, 0), RADIUS + 18, caster);
                }
                double wide = l.w.big ? 4.5 : 2.3;
                for (LivingEntity t : there) {
                    if (age - last.getOrDefault(t.getId(), -99) < 7) {
                        continue;
                    }
                    Vec3 at = Combat.center(t), d = l.to.subtract(l.w.g.p).normalize();
                    double along = Math.max(0, l.to.subtract(at).dot(d));
                    // the way it came down, or the ground it broke (never through the earth to someone in a cave)
                    if (at.distanceTo(l.to.subtract(d.scale(along))) > wide + t.getBbWidth() / 2) {
                        continue;
                    }
                    float had = took.getOrDefault(t.getId(), 0f), hit = Math.min(Gilgamesh.frac(l.w.big ? .045 : .028), Gilgamesh.frac(.28) - had);
                    last.put(t.getId(), age);
                    Gilgamesh.hitFx(level, at, l.w.big);
                    Gilgamesh.hitstop(t, 1);
                    if (hit > 0) {
                        took.put(t.getId(), had + hit);
                        Combat.hurt(caster, t, hit);
                    }
                    throwIn(t, l.to, l.w.big ? 1.9 : 1.15, l.w.big ? .6 : .3);
                }
                if (breaks) {
                    if (l.w.big) {
                        dig.hit(l.to.x, l.to.z, 3 + l.w.L * .45, 2.5 + 6 * k);
                    } else if (l.w.q > .35) {
                        dig.hit(l.to.x, l.to.z, 1.6 + l.w.L * .35, deep * (.35 + .65 * l.w.q));
                    }
                    if (l.w.big || SubCommon.RANDOM.nextInt(9) == 0) {
                        fling(l.to.x, l.to.z, new Vec3(Gilgamesh.rr(-9, 9), Gilgamesh.rr(8, 18), Gilgamesh.rr(-9, 9)));
                    }
                }
            }
        }

        // A weapon throws who it hits away from where it struck, but never out of the rain: near the edge it is back in.
        void throwIn(LivingEntity t, Vec3 struck, double strength, double up) {
            Vec3 away = t.position().subtract(struck), in = plan.c.subtract(t.position());
            away = new Vec3(away.x, 0, away.z);
            if (away.lengthSqr() < .01) {
                double a = Gilgamesh.rr(0, Math.PI * 2);
                away = new Vec3(Math.cos(a), 0, Math.sin(a));
            }
            in = new Vec3(in.x, 0, in.z);
            double edge = Mth.clamp((in.length() / RADIUS - .35) / .35, 0, 1);
            Vec3 way = away.normalize().scale(1 - edge * .7).add(in.normalize().scale(edge * 1.3));
            Combat.push(t, way, strength, up);
        }

        void fling(double x, double z, Vec3 v) {
            int bx = Mth.floor(x), bz = Mth.floor(z);
            if (!level.hasChunk(bx >> 4, bz >> 4)) {
                return;
            }
            int y = Ruin.ground(level, bx, bz);
            BlockState s = level.getBlockState(new BlockPos(bx, y, bz));
            if (!s.isAir() && s.getFluidState().isEmpty()) {
                BlocosVoando.launch(level, bx + .5, y + 1.2, bz + .5, s, v.scale(.05));
            }
        }

        // What the seal swallows drags the ground's blocks up and whoever is there to the middle.
        void pull(int age) {
            if (breaks && age < 236) {
                double a = Gilgamesh.rr(0, Math.PI * 2), r = Gilgamesh.rr(6, 44), c = Math.cos(a), s = Math.sin(a), in = -Gilgamesh.rr(4, 9), round = Gilgamesh.rr(10, 18);
                fling(plan.c.x + c * r, plan.c.z + s * r, new Vec3(c * in - s * round, Gilgamesh.rr(24, 40), s * in + c * round));
            }
            if (age % 5 != 0) {
                return;
            }
            for (LivingEntity t : Combat.inRadius(level, plan.c.add(0, 8, 0), RADIUS + 6, caster)) {
                Vec3 to = plan.c.subtract(t.position());
                double far = to.horizontalDistance();
                Combat.push(t, to, far > 3 ? .42 : 0, .22);
            }
        }

        // Before the sword is let go: how deep each of the giants will be, told to the clients.
        void aim() {
            double[] row = new double[tips.length];
            for (int i = 0; i < tips.length; i++) {
                Vec3 p = i == 0 ? plan.c : plan.crown.get(i - 1).spot(plan.c);
                int x = Mth.floor(p.x), z = Mth.floor(p.z);
                double y = level.hasChunk(x >> 4, z >> 4) ? Ruin.ground(level, x, z) + 1 : p.y;
                double fall = i == 0 ? PortaPlan.EYE + plan.c.y - y - PortaPlan.SWORD_LONG * PortaPlan.SWORD_OUT
                        : PortaPlan.CROWN_FROM + plan.c.y - y - plan.crown.get(i - 1).length() * PortaPlan.CROWN_OUT;
                hits[i] = i == 0 ? FALL + Math.max(1, ticks(fall / PortaPlan.SWORD_SPEED)) : Mth.ceil((float) (plan.crown.get(i - 1).fire() * 20 + fall / PortaPlan.CROWN_SPEED * 20));
                // into the bottom of the crater it opens
                tips[i] = y - plan.c.y - (!breaks ? 8 : i == 0 ? 23 : 25);
                row[i] = tips[i];
            }
            GgNet.send(level, GgNet.PORTA_TIPS, me, plan.c, row);
            Vec3 top = plan.c.add(0, tips[0] + PortaPlan.SWORD_LONG, 0);
            boolean clear = top.y < level.getMaxBuildHeight() - 3;
            for (int i = 0; clear && i <= 12; i++) {
                Vec3 q = plan.foot.add(0, plan.height, 0).lerp(top, i / 12.0).add(0, 13 * Math.sin(i / 12.0 * Math.PI), 0);
                BlockPos b = BlockPos.containing(q);
                clear = level.getBlockState(b).getCollisionShape(level, b).isEmpty();
            }
            pommel = clear ? top : null;
        }

        void sword() {
            Vec3 c = new Vec3(plan.c.x, plan.c.y + tips[0] + (breaks ? 23 : 8), plan.c.z);
            Gilgamesh.loose(level, c, ModSounds.GILGAMESH_PORTA_ESPADA, 1);
            GgNet.blast(level, c, 22, GgNet.MIX, GgNet.OURO, false, 1.5);
            GgNet.dust(level, c, GgNet.RING, 110, GgNet.EARTH, 32, 7, 2.4, .5, 24, .4);
            RuinNet.ring(level, c, 130, 9, false, 52, 0xC9BBA5);
            RuinNet.ring(level, c.add(0, 30, 0), 95, 4, true, 30, 0xFFE2A0);
            RuinNet.quake(level, c, 1, false, 0);
            RuinNet.tremor(level, c, 1.3, 26, 80);
            if (breaks) {
                Ruin.bowl(level, c.x, c.z, 40, 15, 14, 0, Ruin.opts().base(c.y - 1));
                for (int i = 0; i < 90; i++) {
                    double a = Gilgamesh.rr(0, Math.PI * 2), r = Gilgamesh.rr(5, 38), p = Gilgamesh.rr(16, 40);
                    fling(c.x + Math.cos(a) * r, c.z + Math.sin(a) * r, new Vec3(Math.cos(a) * p, Gilgamesh.rr(12, 38), Math.sin(a) * p));
                }
            }
            for (LivingEntity t : Combat.inRadius(level, c.add(0, 2, 0), 42, caster)) {
                double u = Math.min(1, t.position().distanceTo(c) / 42);
                Gilgamesh.hitstop(t, 4);
                Combat.hurt(caster, t, Gilgamesh.frac(.26 - .17 * u));
                Combat.pushFrom(t, c, 4.4 - 1.8 * u, 1.35);
                Stun.apply(t, 28);
            }
        }

        void pillar(int i) {
            PortaPlan.Pillar p = plan.crown.get(i - 1);
            Vec3 s = p.spot(plan.c), c = new Vec3(s.x, plan.c.y + tips[i] + (breaks ? 25 : 8), s.z);
            if (i == 1) {
                Gilgamesh.loose(level, c, ModSounds.GILGAMESH_PORTA_COROA, 1);
            }
            boolean end = i == plan.crown.size();
            GgNet.blast(level, c, 13, GgNet.LUZ, GgNet.OURO, false, 1.8);
            GgNet.dust(level, c, GgNet.RING, 34, GgNet.EARTH, 18, 5, 2, .5, 8, .4);
            RuinNet.ring(level, c, 48, 4, false, 30, 0xC9BBA5);
            RuinNet.tremor(level, c, .8 + i * .06, 24, 24);
            if (breaks && level.hasChunk(Mth.floor(c.x) >> 4, Mth.floor(c.z) >> 4)) {
                Arsenal.crater(level, c.x, c.z, Ruin.ground(level, Mth.floor(c.x), Mth.floor(c.z)), 15, 13, 6, 26, .14, 26, 0);
            }
            if (end) {
                RuinNet.ring(level, plan.c, 150, 10, false, 56, 0xC9BBA5);
                RuinNet.ring(level, plan.c.add(0, 44, 0), 120, 4, true, 32, 0xFFC060);
                RuinNet.tremor(level, plan.c, 1.3, 26, 80);
            }
            for (LivingEntity t : Combat.inRadius(level, c.add(0, 2, 0), 15, caster)) {
                double u = Math.min(1, t.position().distanceTo(c) / 15);
                Gilgamesh.hitstop(t, 2);
                Combat.hurt(caster, t, Gilgamesh.frac(.04 - .02 * u));
                Combat.pushFrom(t, c, 2.6 - u, .9);
            }
        }
    }

    private record Landing(PortaPlan.Weapon w, Vec3 to, int at) {
    }

    // The ground under the rain, eaten hit by hit: each column keeps how high it was and how low it has to go, and the
    // digging runs under Ruin's shared budget of blocks a tick.
    private static final class Dig {
        private final ServerLevel level;
        // [the height it had, the lowest a hit asked]
        private final Map<Long, int[]> columns = new HashMap<>();
        private final java.util.LinkedHashSet<Long> waiting = new java.util.LinkedHashSet<>();

        Dig(ServerLevel level) {
            this.level = level;
        }

        void hit(double cx, double cz, double R, double depth) {
            int r = Mth.ceil(R), x0 = Mth.floor(cx), z0 = Mth.floor(cz);
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    int x = x0 + dx, z = z0 + dz;
                    double u = (dx * dx + dz * dz) / (R * R);
                    if (u >= 1 || !level.hasChunk(x >> 4, z >> 4)) {
                        continue;
                    }
                    long key = BlockPos.asLong(x, 0, z);
                    int[] col = columns.computeIfAbsent(key, k -> {
                        int h = Ruin.ground(level, x, z);
                        return new int[] {h, h};
                    });
                    int to = (int) Math.round(col[0] - depth * Math.sqrt(1 - u) * (.9 + .25 * (Ruin.noise(x * .25, 0, z * .25, 7) - .5)));
                    if (to < col[1]) {
                        col[1] = to;
                        waiting.add(key);
                    }
                }
            }
        }

        void run() {
            if (waiting.isEmpty() || !Ruin.pulse(level)) {
                return;
            }
            for (var it = waiting.iterator(); it.hasNext();) {
                long key = it.next();
                if (!Ruin.dig(level, BlockPos.getX(key), BlockPos.getZ(key), columns.get(key)[1])) {
                    return;
                }
                it.remove();
            }
        }
    }
}
