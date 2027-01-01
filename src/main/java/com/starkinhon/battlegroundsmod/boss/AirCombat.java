// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import java.util.Set;

import com.starkinhon.battlegroundsmod.combat.AirDuel;
import com.starkinhon.battlegroundsmod.combat.AirFight;
import com.starkinhon.battlegroundsmod.combat.AirPath;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Hurl;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;
import com.starkinhon.battlegroundsmod.universe.Flight;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The Dragon Ball souls fight in the air (forja db-voo-mobs, approved by Stark 2026-11-12: "a melhor coisa que eu já vi
// num mod de anime"), the page's AI line by line. Goku, Vegeta, Piccolo, Kuririn and Freeza fight on the ground as
// always (SoulBossAI); once their target has been flying for 0.35 s they charge up and take off after it, and once it
// has been back on the ground for 0.45 s they dive after it and land in a burst of dust. In the air they face the target
// circling it slowly, then pick a move:
// - Investida: the boost straight at where the target is going to be, then its combo (combat/AirDuel, the same blows the
//   players throw): the arm pulled back first, to be seen coming, 3 hits (5 the strong ones), the last one throws it;
// - Martelo: over the target, both fists down, it is slammed into the ground (crater, shake) and stops flying;
// - Agarra: in close, spins the target round by the ankles and throws it (whoever only guards gets it more);
// - Rajada: circling sideways while firing 5 ki balls aimed ahead of the target;
// - Sumico: round the target's back and the long kick, through the guard;
// - Perseguicao: too far (over 26 blocks), the boost after it, faster than anyone's boost;
// - Choque: the target comes at it on the boost: it goes the same way and the fists meet (a flash, an impact frame, both
//   thrown back, no damage).
// While it flies this owns the mob (SoulBossAI does not run), moves it itself every tick (a speed of its own, like the
// player's flight: Minecraft's friction and gravity don't apply) and tells the clients it flies (FlightState), so they
// draw the flight's pose, shell, trail and rings on it like on a player (client/FlightPose, FlightFx).
// It also flies the sky passers (universe/SkyPassers) while they pass: they only follow the speed it is given.
public final class AirCombat {
    // Bills too (Stark 2026-11-13: "o Bills também faz isso"), the only boss among them.
    public static final Set<String> FLIERS = Set.of("goku", "vegeta", "piccolo", "kuririn", "freeza", "bills");
    private static final double DT = 0.05;
    // how fast a throw dies out, per second (FlightClient's too)
    public static final float DRAG = 2.2f;

    // How it fights up there (the page's levels; Stark 2026-12-31: "só n deixa o mob mt dificil no ar"). warn: ticks with
    // the arm pulled back before the first blow; most: hits in a combo; rest: seconds between attacks.
    private record Skill(int warn, int most, float force, double rest, double guard, double dodge, double parry) {
    }

    private static final Skill NORMAL = new Skill(10, 3, 0.5f, 1.3, 0.16, 0.08, 0.04);
    private static final Skill HARD = new Skill(7, 5, 0.8f, 0.6, 0.34, 0.2, 0.2);

    // Bills and the top tiers
    public boolean hard() {
        return boss.isBoss() || com.starkinhon.battlegroundsmod.power.Tiers.of(boss) <= 3;
    }

    private Skill skill() {
        return hard() ? HARD : NORMAL;
    }

    enum St { CHAO, DECOLA, AR, MERGULHO }

    // RECUA: off to a distance, then the long-range beam (the combat flight's prévia v2: Vegeta backs off for the Final Flash)
    enum Act { NONE, INVESTIDA, MARTELO, RAJADA, SUMICO, PERSEGUE, CHOQUE, RECUA, AGARRA }

    private final SoulBoss boss;
    St st = St.CHAO;
    private Act act = Act.NONE;
    private int phase;
    private double t, at, cd = 1.2, airT, gndT, orbit;
    private int hits, shots, waited;
    // its own speed in blocks per second, and whether it is on the boost
    Vec3 vel = Vec3.ZERO;
    boolean boost;
    // the movement it set last tick (to tell a push from outside: a punch, an explosion)
    private Vec3 lastSet;
    // thrown by a hit: gliding without control
    private int knocked;
    // how fast that throw dies out (per second)
    private float drag = DRAG;
    // its answer to a blow coming (one roll per blow): what, with a parry or not, and when
    private int react;
    private boolean reactParry;
    private int reactAt;
    // the target's speed in blocks per second (from how it moved: the server doesn't move a flying player)
    private LivingEntity trackedTarget;
    private Vec3 tPrev;
    private Vec3 tVel = Vec3.ZERO;
    // whoever it fought last tick (see step)
    private LivingEntity chase;
    // flown by SkyPassers (not fighting): extra pose flags for the clients
    boolean passer;
    int flags;
    private int sent;

    // the beam: where it aims (locked 0.35 s before it fires), its stream ids, whether it hit already
    private Vec3 aim;
    private int ballId, beamId;
    private boolean beamHit;
    private double beamCd = 3;
    // the run's closest distance and its start (the page's AI.minD / AI.d0)
    private double minD, d0;
    // the guard held up against a dash coming, ticks left
    private int guardT;
    // thrown straight down by the Martelo (combat/AirFight.slam): no control until the ground
    private boolean falling;
    // whom it faces in the air (the stance looks at the target, not along the way it flies)
    private LivingEntity facing;

    // A skill has it right now (a real stun or a hold): the air AI waits until it ends.
    // Staged too: a boss's entrance, phase change or final ult holds it still for its cutscene.
    private boolean held() {
        return Stun.real(boss) || Freeze.isFrozen(boss) || boss.staged() || casting();
    }

    // ------------------------------------------------------------------ its own kit in the air

    // Stark 2026-11-13: "todos devem usar todos seus golpes". Flying, SoulBossAI is off (it walks), so the soul's own
    // techniques fire from here: every few seconds one that is off cooldown and fits the distance, aimed at the
    // target. While it plays the skill has the soul (held: the page on the client follows it, the air AI waits).
    private int kitWait = 60;

    private boolean casting() {
        var data = boss.powerData();
        return data.busyTicks > 0 || com.starkinhon.battlegroundsmod.combat.Stamina.holding(boss);
    }

    // Each tick it flies and fights: the countdown, and the cast when it runs out. True when a technique started.
    private boolean kit(LivingEntity target) {
        if (kitWait > 0) {
            kitWait--;
            return false;
        }
        if (target == null || !target.isAlive() || boss.staged() || !Stun.canAttack(boss) || Freeze.isFrozen(boss)
                || com.starkinhon.battlegroundsmod.power.PowerLogic.sealed(boss) || casting() || boss.introHold) {
            return false;
        }
        BossSpec spec = boss.spec();
        BossSpec.Fase fase = boss.fase();
        if (spec == null || fase == null) {
            return false;
        }
        double dist = boss.distanceTo(target);
        var data = boss.powerData();
        java.util.List<String> ok = new java.util.ArrayList<>();
        double total = 0;
        for (String name : fase.skills()) {
            BossSpec.Skill skill = spec.skills().get(name);
            if (skill == null || skill.slot() < 0 || skill.slot() >= data.cooldowns.length || data.cooldowns[skill.slot()] > 0
                    || skill.slot() == com.starkinhon.battlegroundsmod.power.PowerData.SLOT_STRONG
                    || skill.slot() == com.starkinhon.battlegroundsmod.power.PowerData.SLOT_BARRAGE
                    || "anti".equals(skill.tipo())
                    || skill.needsStun() && !Stun.is(target)) {
                continue;
            }
            // The introduction's free fight allows only what the script lists (SoulBoss.introMoves; empty = none of its
            // techniques): the air kit skipped it, and the Vegeta of Act 2 fired his Explosao Final mid-tutorial (Stark
            // 2026-12-02), stone, intangible and sealed for 20 s, a crater in the arena and the step stuck.
            if (boss.introMoves != null && !boss.introMoves.contains(name)) {
                continue;
            }
            // The kit's own rule, as on the ground (SubKits.Vegeta): the Explosao Final only as the last card
            if ("explosao_final".equals(name) && !SubKits.Vegeta.lastCard(boss, target)) {
                continue;
            }
            // the distance it was made for, a little looser in the air (the fight keeps 9-12 blocks off)
            double max = skill.distanciaMax() > 0 ? skill.distanciaMax() + 4 : 40;
            if (dist > max || dist < skill.distanciaMin() * 0.5) {
                continue;
            }
            ok.add(name);
            total += Math.max(0.05, skill.peso());
        }
        if (ok.isEmpty()) {
            kitWait = 10;
            return false;
        }
        double roll = boss.getRandom().nextDouble() * total;
        String pick = ok.get(ok.size() - 1);
        for (String name : ok) {
            roll -= Math.max(0.05, spec.skills().get(name).peso());
            if (roll <= 0) {
                pick = name;
                break;
            }
        }
        BossSpec.Skill skill = spec.skills().get(pick);
        aimAt(target);
        if (!com.starkinhon.battlegroundsmod.power.PowerLogic.cast(boss, skill.slot())) {
            kitWait = 10;
            return false;
        }
        int cooldown = skill.recargaTicks() + (skill.recargaMaxTicks() > skill.recargaTicks()
                ? boss.getRandom().nextInt(skill.recargaMaxTicks() - skill.recargaTicks() + 1) : 0);
        data.cooldowns[skill.slot()] = Math.max(20, (int) Math.round(cooldown * fase.multRecarga()) - fase.menosRecargaTicks());
        // bosses a bit more often than the wandering souls; the page's own blows fill the gaps
        int base = boss.isBoss() ? 70 : 110;
        kitWait = base + boss.getRandom().nextInt(base);
        return true;
    }

    // Looks straight at the target's middle (every technique aims through the look).
    private void aimAt(LivingEntity target) {
        Vec3 d = center(target).subtract(boss.getEyePosition());
        float yaw = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG);
        float pitch = (float) Mth.clamp(-Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z))), -89, 89);
        boss.setYRot(yaw);
        boss.yRotO = yaw;
        boss.setYHeadRot(yaw);
        boss.yHeadRotO = yaw;
        boss.yBodyRot = yaw;
        boss.setXRot(pitch);
        boss.xRotO = pitch;
    }

    // While its own technique plays in the air: it hovers there facing the target, the skill does the rest.
    private void hoverCasting(LivingEntity target) {
        st = St.AR;
        // Cut off in the middle of its Sumico or Martelo (gone, about to come back): act went to NONE without the appear,
        // so it stayed invisible and fought on like that, a power clash against "an invisible guy" (Stark 2026-12-02).
        if (act != Act.NONE && boss.isInvisible() && !AirFight.exchanging(boss)) {
            boss.setInvisible(false);
        }
        act = Act.NONE;
        phase = 0;
        boss.getNavigation().stop();
        if (!Freeze.isFrozen(boss)) {
            boss.setNoGravity(true);
            boss.setDeltaMovement(boss.getDeltaMovement().scale(0.8));
        }
        boss.fallDistance = 0;
        vel = Vec3.ZERO;
        lastSet = null;
        // Its beam out (Final Flash, Galick, Kamehameha, Makankosappo...): the aim stays where it was when it fired, the
        // beam goes straight and the dodge works (Stark 2026-12-02). It used to turn after the target every tick.
        boolean firing = boss.level().getGameTime() - beamAt <= 2 && target != null && AirFight.straightAt(target);
        if (target != null && target.isAlive() && !Stun.is(boss) && !Freeze.isFrozen(boss) && !firing) {
            aimAt(target);
        }
    }

    private long beamAt = -100;

    // A beam of its own technique is out this tick (DbCommon.beamEnd).
    public void beamFired() {
        beamAt = boss.level().getGameTime();
    }

    private AirCombat(SoulBoss boss) {
        this.boss = boss;
        this.orbit = boss.getRandom().nextDouble() * 6;
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AirCombat::onStartTracking);
        com.starkinhon.battlegroundsmod.command.SoulCommand.addSubcommand(AirCombat::command);
    }

    // /soul aereo <golpe>: the nearest flying soul (64 blocks) does that move next (tests and videos).
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> command() {
        return net.minecraft.commands.Commands.literal("aereo").requires(source -> source.hasPermission(2))
                .then(net.minecraft.commands.Commands.argument("golpe", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((context, builder) -> {
                            for (Act a : Act.values()) {
                                if (a != Act.NONE) {
                                    builder.suggest(a.name().toLowerCase(java.util.Locale.ROOT));
                                }
                            }
                            builder.suggest("parado");
                            builder.suggest("luta");
                            return builder.buildFuture();
                        }).executes(context -> {
                            String name = com.mojang.brigadier.arguments.StringArgumentType.getString(context, "golpe").toUpperCase(java.util.Locale.ROOT);
                            Act act;
                            if ("PARADO".equals(name) || "LUTA".equals(name)) {
                                // hangs in the air doing only what is asked for, or back to fighting by itself
                                boolean still = "PARADO".equals(name);
                                Vec3 near = context.getSource().getPosition();
                                for (SoulBoss b : context.getSource().getLevel().getEntitiesOfClass(SoulBoss.class, new net.minecraft.world.phys.AABB(near, near).inflate(64))) {
                                    if (flier(b)) {
                                        b.introHold = still;
                                    }
                                }
                                context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(still ? "Só faz o que você pedir." : "Voltou a lutar sozinho."), false);
                                return 1;
                            }
                            try {
                                act = Act.valueOf(name);
                            } catch (IllegalArgumentException e) {
                                act = Act.NONE;
                            }
                            if (act == Act.NONE) {
                                context.getSource().sendFailure(net.minecraft.network.chat.Component.literal("Golpes: investida, martelo, rajada, sumico, persegue, choque, recua, agarra, parado, luta"));
                                return 0;
                            }
                            Vec3 at = context.getSource().getPosition();
                            SoulBoss best = null;
                            for (SoulBoss b : context.getSource().getLevel().getEntitiesOfClass(SoulBoss.class, new net.minecraft.world.phys.AABB(at, at).inflate(64))) {
                                if (b.air != null && b.air.st == St.AR && !b.air.passer && (best == null || b.distanceToSqr(at) < best.distanceToSqr(at))) {
                                    best = b;
                                }
                            }
                            if (best == null) {
                                context.getSource().sendFailure(net.minecraft.network.chat.Component.literal("Nenhum mob de Dragon Ball lutando no ar por perto."));
                                return 0;
                            }
                            best.air.act = Act.NONE;
                            best.air.phase = 0;
                            best.air.forced = act;
                            String shown = act.name().toLowerCase(java.util.Locale.ROOT);
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("Próximo golpe aéreo: " + shown), false);
                            return 1;
                        }));
    }

    public static boolean flier(SoulBoss boss) {
        return FLIERS.contains(boss.bossId()) && (!boss.isBoss() || "bills".equals(boss.bossId()));
    }

    // The mob's own (made on its first tick), or null for anyone else.
    public static AirCombat of(SoulBoss boss) {
        if (boss.air == null && flier(boss)) {
            boss.air = new AirCombat(boss);
        }
        return boss.air;
    }

    // While it flies (or takes off, or dives) this moves it, not SoulBossAI.
    public static boolean owns(SoulBoss boss) {
        AirCombat air = boss.air;
        return air != null && (air.st != St.CHAO || air.passer);
    }

    public static boolean flying(LivingEntity entity) {
        return entity instanceof SoulBoss boss && boss.air != null && boss.air.st != St.CHAO && boss.air.st != St.DECOLA;
    }

    private static float damp(double k) {
        return (float) (1 - Math.exp(-k * DT));
    }

    // ------------------------------------------------------------------ every tick, before the mob moves

    public static void tick(SoulBoss boss) {
        AirCombat air = of(boss);
        if (air != null && boss.level() instanceof ServerLevel level) {
            air.run(level);
        }
    }

    private boolean controlled;

    private void run(ServerLevel level) {
        step(level);
        boolean owned = st != St.CHAO || passer;
        if (owned != controlled) {
            controlled = owned;
            boss.airControl(owned);
        }
    }

    private void step(ServerLevel level) {
        if (!boss.isAlive()) {
            if (boss.isInvisible()) {
                boss.setInvisible(false);
            }
            if (st != St.CHAO) {
                land(level, false);
            }
            send();
            return;
        }
        if (guided()) {
            send();
            return;
        }
        LivingEntity target = boss.getTarget();
        // In the air it keeps after whoever it fights even past its sight (the target goals let go at 32-48 blocks, and
        // it landed far off instead of catching a player fleeing on the boost, in the second test).
        if (target == null && st != St.CHAO && !passer && chase != null && chase.isAlive() && chase.level() == level
                && chase.distanceToSqr(boss) < 160 * 160 && !(chase instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            target = chase;
            boss.setTarget(chase);
        }
        if (target != null && (!target.isAlive() || target.level() != level || target.distanceToSqr(boss) > 160 * 160)) {
            target = null;
        }
        chase = target;
        trackTarget(target);
        boolean wasPushed = pushed();
        if (passer) {
            // SkyPassers set the speed; it only flies along it.
            st = St.AR;
            move();
            send();
            return;
        }
        if (target == null) {
            if (st != St.CHAO) {
                comeDown(level);
            }
            send();
            return;
        }
        // The air combat turned off in this world (BossFlightLock.AIR_COMBAT_OFF): the target counts as on the ground, so
        // it never takes off, and whoever was already up dives down like when the target lands. Not in the introduction.
        boolean grounded = BossFlightLock.airCombatOff(level) && !boss.introHold && boss.introMoves == null;
        boolean up = !grounded && airborne(target);
        airT = up ? airT + DT : 0;
        gndT = !up ? gndT + DT : 0;
        t += DT;
        if (st == St.CHAO) {
            if (airT > 0.35 && !Stun.is(boss) && !boss.staged()) {
                takeOffStart();
            }
            send();
            return;
        }
        // A skill has it (its own, or someone's stun or hold): it hangs there under it, the air AI waits.
        // Its own techniques only between its moves: a technique fired mid-run wiped the run (and the CHOQUE that
        // answers the player's dash), so the punch exchange in the sky almost never happened (Stark 2026-12-02).
        boolean free = act == Act.NONE && knocked <= 0 && !AirFight.exchanging(boss);
        if (!falling && !AirDuel.busy(boss) && (held() || st == St.AR && free && !grounded && kit(target))) {
            hoverCasting(target);
            send();
            return;
        }
        Vec3 toP = center(target).subtract(center(boss));
        double dist = toP.length();
        if (falling) {
            // slammed by the Martelo: straight into the ground, and there it stops flying
            double above = boss.getY() - DbCommon.groundY(level, boss.position());
            if (boss.onGround() || above < 0.6 || knocked <= 0) {
                falling = false;
                knocked = 0;
                land(level, false);
                send();
                return;
            }
            knocked--;
            vel = new Vec3(0, -42, 0);
            lastSet = vel.scale(DT);
            boss.setDeltaMovement(lastSet);
            send();
            return;
        }
        if (guardT > 0 && --guardT == 0) {
            Defense.stop(boss);
        }
        if (wasPushed || knocked > 0 || Stun.is(boss)) {
            // thrown or stunned: no control, the speed dies out
            knocked = Math.max(0, knocked - 1);
            if (st == St.AR || st == St.MERGULHO) {
                vel = vel.scale(1 - damp(knocked > 0 ? drag : DRAG));
                boost = false;
            }
            move();
            send();
            return;
        }
        boss.getLookControl().setLookAt(target, 30, 30);
        facing = target;
        switch (st) {
            case DECOLA -> {
                vel = vel.scale(0.8);
                if (t > 0.3) {
                    takeOff(level, toP);
                }
            }
            case AR -> {
                if (gndT > 0.45 && act == Act.NONE) {
                    st = St.MERGULHO;
                    t = 0;
                    boost = true;
                } else {
                    tactics(level, target, toP, dist);
                }
            }
            case MERGULHO -> {
                Vec3 away = flat(boss.position().subtract(target.position()));
                Vec3 spot = target.position().add(away.scale(2.2));
                spot = new Vec3(spot.x, DbCommon.groundY(level, spot), spot.z);
                steer(spot.subtract(boss.position()).normalize(), 48, 8);
                double above = boss.getY() - DbCommon.groundY(level, boss.position());
                if (boss.onGround() || above < 0.4 || t > 2.5) {
                    land(level, true);
                } else if (up) {
                    st = St.AR;
                    boost = false;
                }
            }
            default -> {
            }
        }
        if (st != St.CHAO) {
            move();
        }
        send();
    }

    // In the middle of a blow, a grab or the exchange (combat/AirDuel): it goes exactly where that says.
    private boolean guided() {
        Vec3 at = st == St.CHAO || st == St.DECOLA || falling ? null : AirDuel.guide(boss);
        if (at == null) {
            return false;
        }
        Vec3 d = at.subtract(boss.position());
        if (d.length() > 5) {
            d = d.normalize().scale(5);
        }
        trackTarget(boss.getTarget());
        boss.getNavigation().stop();
        boss.setNoGravity(true);
        boss.fallDistance = 0;
        boost = false;
        knocked = 0;
        t += DT;
        vel = d.scale(20);
        lastSet = d;
        boss.setDeltaMovement(d);
        LivingEntity who = boss.getTarget();
        if (who != null && !AirDuel.holding(boss) && !AirDuel.grabbed(boss)) {
            face(who);
        }
        return true;
    }

    private void face(LivingEntity who) {
        Vec3 to = who.position().subtract(boss.position());
        if (to.horizontalDistanceSqr() < 0.01) {
            return;
        }
        float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
        boss.setYRot(yaw);
        boss.yBodyRot = yaw;
        boss.setYHeadRot(yaw);
    }

    private void takeOffStart() {
        st = St.DECOLA;
        t = 0;
        boss.getNavigation().stop();
        if (boss.ai != null) {
            boss.ai.halt();
        }
        SubCommon.pose(boss, "soco.forte_carga");
        vel = boss.getDeltaMovement().scale(20);
    }

    private void takeOff(ServerLevel level, Vec3 toP) {
        st = St.AR;
        act = Act.NONE;
        Vec3 side = flat(toP);
        vel = new Vec3(0, 20, 0).add(side.scale(6));
        cd = 0.9;
        boss.setNoGravity(true);
        boss.setOnGround(false);
        SubCommon.pose(boss, "");
        DbCommon.screen(level, boss.position(), 4);
        SubCommon.sound(level, boss.position(), SoundEvents.FIREWORK_ROCKET_LAUNCH, 1f, 0.7f);
    }

    private void land(ServerLevel level, boolean show) {
        st = St.CHAO;
        act = Act.NONE;
        boost = false;
        vel = Vec3.ZERO;
        cd = 0.5;
        boss.setNoGravity(false);
        boss.setDeltaMovement(0, -0.1, 0);
        lastSet = null;
        if (show) {
            DbCommon.screen(level, boss.position(), 4);
            SubCommon.sound(level, boss.position(), SoundEvents.GENERIC_EXPLODE.value(), 0.5f, 1.5f);
        }
    }

    // No target anymore while in the air: back down to the ground.
    private void comeDown(ServerLevel level) {
        if (st == St.DECOLA) {
            land(level, false);
            return;
        }
        boost = false;
        steer(new Vec3(0, -1, 0), 14, 3);
        double above = boss.getY() - DbCommon.groundY(level, boss.position());
        if (boss.onGround() || above < 0.4) {
            land(level, true);
            return;
        }
        move();
    }

    // ------------------------------------------------------------------ the target

    private static Vec3 center(LivingEntity e) {
        return e.position().add(0, 0.9, 0);
    }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        return f.lengthSqr() < 1.0E-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    // In the air for the fight: flying with the technique (players), another soul flying, or well off the ground.
    static boolean airborne(LivingEntity target) {
        if (target instanceof Player player) {
            // A player without a Dragon Ball power is fought on the ground even while flying (Stark 2026-11-13): the soul
            // comes down to them, the air fight is Dragon Ball's.
            return Flight.flying(player) && Flight.dbPower(player);
        }
        if (target instanceof SoulBoss other && other.air != null) {
            return flying(other);
        }
        return false;
    }

    private void trackTarget(LivingEntity target) {
        if (target == null) {
            trackedTarget = null;
            tPrev = null;
            tVel = Vec3.ZERO;
            return;
        }
        if (target != trackedTarget) {
            trackedTarget = target;
            tPrev = target.position();
            tVel = Vec3.ZERO;
            return;
        }
        Vec3 now = target.position();
        if (tPrev != null) {
            Vec3 seen = now.subtract(tPrev).scale(20);
            if (seen.lengthSqr() < 150 * 150) {
                tVel = tVel.lerp(seen, 0.6);
            }
        }
        tPrev = now;
    }

    private static boolean boosting(LivingEntity target) {
        return target instanceof Player player && Flight.boosting(player)
                || target instanceof SoulBoss other && other.air != null && other.air.boost;
    }

    // ------------------------------------------------------------------ moving

    // Something else moved it (a punch, an explosion): the speed it was given wins, and it glides on it for a moment.
    private boolean pushed() {
        if (lastSet == null || st == St.CHAO) {
            return false;
        }
        Vec3 dm = boss.getDeltaMovement();
        Vec3 expected = new Vec3(lastSet.x * 0.91, lastSet.y * 0.98, lastSet.z * 0.91);
        if (dm.subtract(expected).length() > 0.15 && dm.length() > expected.length() + 0.1) {
            vel = dm.scale(20);
            if (knocked <= 0) {
                knocked = 10;
                drag = DRAG;
            }
            act = Act.NONE;
                boss.setInvisible(false);
            return true;
        }
        return false;
    }

    // The page's steer: arcs into the new direction, keeping the momentum; the speed eases to `top` at rate k.
    private void steer(Vec3 wish, double top, double k) {
        double cur = vel.length();
        double wl = wish.length();
        if (wl > 0.1 && cur > 3) {
            Vec3 vd = vel.scale(1 / cur);
            Vec3 td = wish.scale(1 / wl);
            double ang = Math.acos(Mth.clamp(vd.dot(td), -1, 1));
            if (ang < 2.4) {
                double turn = (boost ? 3 : 3.4) * DT;
                if (ang > 1.0E-4) {
                    vd = vd.lerp(td, Math.min(1, turn / ang)).normalize();
                }
                // A run turns first and shoots after: at 46 b/s the curve is 15 blocks wide, so from the side of its circle
                // it flew off and never reached the target.
                double aim = top > 30 && st == St.AR && !passer ? Mth.clamp(1.25 - ang, 0.2, 1) : 1;
                vel = vd.scale(Mth.lerp(damp(k), cur, top * aim * Math.min(1, wl)));
                return;
            }
        }
        vel = vel.lerp(wish.scale(top), damp(k));
    }

    private void move() {
        boss.getNavigation().stop();
        boss.setZza(0);
        boss.setXxa(0);
        boss.setJumping(false);
        boss.setNoGravity(true);
        boss.fallDistance = 0;
        if (!Double.isFinite(vel.x + vel.y + vel.z)) {
            vel = Vec3.ZERO;
        }
        // Blocked by the ground while flying: no pushing into it.
        if (vel.y < 0 && boss.onGround() && st == St.AR) {
            vel = new Vec3(vel.x, 0, vel.z);
        }
        lastSet = vel.scale(DT);
        boss.setDeltaMovement(lastSet);
        if (st == St.AR && !passer && knocked <= 0 && vel.lengthSqr() > 64 && boss.level() instanceof ServerLevel level) {
            // through whatever is in the way, breaking it (a thrown body is combat/Hurl's)
            Hurl.tunnel(level, boss, lastSet, 3, false);
        }
        double h = vel.horizontalDistance();
        boolean stance = facing != null && facing.isAlive() && st == St.AR && !passer && act != Act.PERSEGUE
                && !(act == Act.RECUA && phase == 0);
        if (stance) {
            // the fighting stance: always facing the target (it circles round it, it guards facing it)
            face(facing);
        } else if (h > 1.5) {
            float yaw = (float) Math.toDegrees(Math.atan2(-vel.x, vel.z));
            boss.setYRot(yaw);
            boss.yBodyRot = yaw;
        }
    }

    // ------------------------------------------------------------------ the moves

    // The next move asked for by /soul aereo (tests and videos), or null.
    private Act forced;

    // The playable introduction (intro/IntroScript): in the air, facing someone, and what it is doing.
    public boolean fightingInAir() {
        return st == St.AR && !passer;
    }

    public String currentMove() {
        return act.name();
    }

    public int shotsFired() {
        return shots;
    }

    // Its next move, now (like /soul aereo): investida, martelo, rajada, sumico, recua.
    public void force(String name) {
        act = Act.NONE;
        phase = 0;
        forced = Act.valueOf(name.toUpperCase(java.util.Locale.ROOT));
    }

    private void start(Act a) {
        act = a;
        at = 0;
        phase = 0;
        hits = 0;
        shots = 0;
        waited = 0;
    }

    private void endAct(double cooldown) {
        act = Act.NONE;
        phase = 0;
        cd = cooldown + boss.getRandom().nextDouble() * 0.8;
        boost = false;
        boss.setInvisible(false);
    }

    private boolean comingAtMe(LivingEntity target, Vec3 toP, double dist) {
        return (boosting(target) || AirFight.dashing(target)) && tVel.length() > 15 && tVel.normalize().dot(toP.scale(-1 / Math.max(1.0E-4, dist))) > 0.5 && dist < 18;
    }

    private void tactics(ServerLevel level, LivingEntity target, Vec3 toP, double dist) {
        at += DT;
        Vec3 pc = center(target), mc = center(boss);
        beamCd -= DT;
        answer(target);
        if (act == Act.NONE && guardT > 0) {
            vel = vel.scale(1 - damp(6));
            return;
        }
        if (act == Act.NONE) {
            boost = false;
            if (comingAtMe(target, toP, dist) && !AirFight.dashing(target)) {
                start(Act.CHOQUE);
            } else if (dist > 26) {
                start(Act.PERSEGUE);
            } else {
                // the page's combat scene (airTactics, sceneKey 'combate'): round the target at 9 +- 3.5 blocks,
                // 1.5 +- 2.5 over it, at 16 b/s; then 30% Investida, 20% Rajada, 14% Sumiço, 36% Recua (the beam)
                orbit += DT * 0.55;
                double rad = 9 + Math.sin(t * 0.7) * 3.5;
                Vec3 want = target.position().add(Math.cos(orbit) * rad, 1.5 + Math.sin(t * 0.9) * 2.5, Math.sin(orbit) * rad);
                Vec3 wish = want.subtract(boss.position()).scale(0.35);
                if (wish.length() > 1) {
                    wish = wish.normalize();
                }
                steer(wish, 16, 3);
                cd -= DT;
                if (forced != null) {
                    start(forced);
                    forced = null;
                } else if (boss.introHold) {
                    cd = Math.max(cd, 0.5);         // the introduction holds it: only what the script forces
                } else if (cd <= 0 && boss.introMoves != null) {
                    start(Act.INVESTIDA);           // the introduction's free fight: blows, no ki, no beam
                } else if (cd <= 0) {
                    double r = boss.getRandom().nextDouble();
                    // whoever only guards gets grabbed
                    boolean shut = Defense.heldTicks(target) > 20;
                    start(r < (shut ? 0.45 : 0.06) ? Act.AGARRA : r < 0.48 ? Act.INVESTIDA : r < 0.68 ? Act.RAJADA : r < 0.8 ? Act.SUMICO : Act.RECUA);
                }
            }
        }
        if (act == Act.NONE) {
            return;
        }
        if ((act == Act.INVESTIDA || act == Act.PERSEGUE) && phase == 0 && comingAtMe(target, toP, dist)) {
            start(Act.CHOQUE);
        }
        switch (act) {
            case INVESTIDA, PERSEGUE, CHOQUE -> rush(level, target, toP, dist, pc, mc);
            case MARTELO, SUMICO, AGARRA -> single(target, toP, dist, pc, mc);
            case RAJADA -> volley(level, target, toP, dist, pc, mc);
            case RECUA -> beam(level, target, toP, dist, pc, mc);
            default -> {
            }
        }
    }

    private void rush(ServerLevel level, LivingEntity target, Vec3 toP, double dist, Vec3 pc, Vec3 mc) {
        if (phase == 0) {
            // the boost, aimed where the target is going to be
            Vec3 lead = pc.add(tVel.scale(Mth.clamp(dist / 50, 0, 0.5)));
            boost = true;
            steer(lead.subtract(mc).normalize(), act == Act.PERSEGUE ? 62 : 46, 7);
            // Its run and the player's ki dash into each other: the exchange. Checked here, before its own hit range
            // (1.8 + the closing speed, about 7 blocks at 110 b/s), which used to turn the meeting into its plain combo
            // (Stark's first play: both dashed and no exchange).
            if (AirFight.dashing(target) && dist < 10 && !AirFight.exchanging(target)) {
                clash(level, target);
                return;
            }
            if (act == Act.CHOQUE && dist < 9) {
                // locks on at the end of the run
                vel = pc.subtract(mc).normalize().scale(46);
            }
            if (act == Act.PERSEGUE && dist < 9) {
                // only the strong ones hit as they arrive: the others let whoever was thrown get up first
                if (hard() && !boss.introHold) {
                    start(Act.INVESTIDA);
                } else {
                    vel = vel.scale(0.15);      // brakes: at 62 b/s it would fly past and chase again, for ever
                    endAct(skill().rest());
                }
                return;
            }
            if (act == Act.CHOQUE && dist < 2.6 + vel.subtract(tVel).length() * DT * 1.5) {
                clash(level, target);
                return;
            }
            if (act == Act.INVESTIDA && dist < 7.5) {
                // the rest of the way is the blow's own path, with the arm pulled back
                Skill k = skill();
                if (AirDuel.opener(boss, target, k.warn(), k.force())) {
                    phase = 1;
                    at = 0;
                    hits = 1;
                    waited = 0;
                } else {
                    endAct(0.5);
                }
                boost = false;
                return;
            }
            // the page: it went straight past (dodged): brakes and faces again, no flying on to the ground
            if (at < DT * 1.5) {
                minD = d0 = dist;
            } else {
                minD = Math.min(minD, dist);
            }
            if (at > 0.3 && minD < d0 - 2 && dist > minD + 3) {
                vel = vel.scale(0.35);
                endAct(0.6);
                return;
            }
            if (at > (act == Act.PERSEGUE ? 3.5 : 1.4)) {
                endAct(0.8);
            }
            return;
        }
        combo(level, target, dist);
    }

    // The combo after the run: one more hit while the last one connected, the last of them throws the target.
    private void combo(ServerLevel level, LivingEntity target, double dist) {
        vel = tVel.scale(0.9);
        if (!AirDuel.ready(boss)) {
            waited = 0;
            return;
        }
        Skill k = skill();
        boolean open = AirDuel.open(target) && !AirDuel.thrown(target) && dist < 6;
        if (!open || hits >= k.most()) {
            double above = target.getY() - DbCommon.groundY(level, target.position());
            if (hard() && !AirDuel.busy(boss) && above > 5 && AirDuel.thrown(target) && dist < 12 && boss.getRandom().nextDouble() < 0.3) {
                start(Act.MARTELO);
            } else {
                endAct(k.rest());
            }
            return;
        }
        // a breath between the blows
        if (++waited < (hard() ? 1 : 2)) {
            return;
        }
        waited = 0;
        hits++;
        AirPath.Move move = AirPath.Move.CORPO;
        if (hits >= k.most()) {
            double r = boss.getRandom().nextDouble();
            move = !hard() ? AirPath.Move.EMPURRA : r < 0.4 ? AirPath.Move.CHUTAO : r < 0.7 ? AirPath.Move.GANCHO : AirPath.Move.MARTELO;
        } else if (hits % 2 == 0) {
            move = AirPath.Move.JAB;
        }
        AirDuel.attack(boss, target, move, new AirDuel.How(true, false, false, false, 0, 0, k.force()));
    }

    // One blow by itself: the hammer from above, the kick from behind, the grab. In reach first, then AirDuel's path.
    private void single(LivingEntity target, Vec3 toP, double dist, Vec3 pc, Vec3 mc) {
        Skill k = skill();
        if (phase == 0) {
            double reach = act == Act.AGARRA ? 8 : 12;
            if (dist > reach && at < 1.5) {
                boost = true;
                steer(pc.subtract(mc).normalize(), 40, 7);
                return;
            }
            boost = false;
            boolean on = dist <= reach + 2 && !com.starkinhon.battlegroundsmod.combat.UltPrep.blocks(boss, target) && switch (act) {
                case MARTELO -> AirDuel.attack(boss, target, AirPath.Move.MARTELO, new AirDuel.How(true, false, false, false, 4, k.warn(), k.force() * 1.4f));
                case SUMICO -> AirDuel.around(boss, target, k.warn(), k.force());
                default -> AirDuel.grab(boss, target, k.warn(), k.force());
            };
            if (!on) {
                endAct(0.5);
                return;
            }
            phase = 1;
            at = 0;
            return;
        }
        vel = tVel.scale(0.5);
        if (!AirDuel.busy(boss)) {
            endAct(k.rest());
        }
    }

    // A blow of `from` lands on it in `ticks`: one roll for what it does about it, the guard (rarely the parry) or a step
    // aside. The first blow of a combo only; the introduction's never does.
    public void attacked(LivingEntity from, int ticks) {
        if (st != St.AR || falling || held() || AirDuel.open(boss) || AirDuel.busy(boss) || boss.introHold || boss.introMoves != null || reactAt > boss.tickCount) {
            return;
        }
        Skill k = skill();
        double r = boss.getRandom().nextDouble();
        react = r < k.guard() ? 1 : r < k.guard() + k.dodge() ? 2 : 0;
        reactParry = boss.getRandom().nextDouble() < k.parry() / Math.max(0.01, k.guard());
        reactAt = react == 0 ? 0 : boss.tickCount + Math.max(1, ticks - 3 - boss.getRandom().nextInt(2));
    }

    private void answer(LivingEntity target) {
        if (reactAt == 0 || boss.tickCount < reactAt) {
            return;
        }
        boolean late = boss.tickCount > reactAt + 3;
        reactAt = 0;
        if (late || AirDuel.busy(boss)) {
            return;
        }
        if (react == 2) {
            zanzoken(target);
            return;
        }
        endAct(0.4);
        boss.powerData().busyTicks = 0;
        Defense.brace(boss, reactParry);
        guardT = 9;
    }

    // Circling sideways, 5 ki balls aimed ahead of the target, hands taking turns.
    private void volley(ServerLevel level, LivingEntity target, Vec3 toP, double dist, Vec3 pc, Vec3 mc) {
        boost = false;
        orbit += DT * 1.25;
        Vec3 want = target.position().add(Math.cos(orbit) * 10, 2.5, Math.sin(orbit) * 10);
        Vec3 wish = want.subtract(boss.position()).scale(0.4);
        if (wish.length() > 1) {
            wish = wish.normalize();
        }
        steer(wish, 20, 4);
        if (at > 0.25 + shots * 0.2 && shots < 5) {
            boolean right = shots % 2 == 0;
            SubCommon.pose(boss, right ? "soco.combo1" : "db.palma_torta");
            Vec3 dir = toP.normalize();
            Vec3 side = dir.cross(new Vec3(0, 1, 0));
            side = side.lengthSqr() < 1.0E-4 ? Vec3.ZERO : side.normalize().scale(right ? 0.4 : -0.4);
            Vec3 from = mc.add(0, 0.45, 0).add(side).add(dir.scale(0.7));
            Vec3 aim = pc.add(tVel.scale(dist / 42));
            shoot(level, from, aim);
            shots++;
        }
        if (at > 1.6) {
            endAct(1.1);
        }
    }

    // Both on the boost into each other: the fists meet.
    private void clash(ServerLevel level, LivingEntity target) {
        if (target instanceof Player || target instanceof SoulBoss) {
            // the punch exchange across the sky (combat/AirFight)
            boost = false;
            endAct(1.2);
            AirFight.exchange(level, boss, target);
            return;
        }
        Vec3 mid = center(boss).add(center(target)).scale(0.5);
        SubCommon.pose(boss, "soco.forte_golpe");
        DbCommon.hit(level, mid, 1.5f, Db.WHITE);
        DbCommon.hit(level, mid, 0.9f, color());
        DbCommon.screen(level, mid, 1);
        DbCommon.screen(level, mid, 4);
        SubCommon.sound(level, mid, SoundEvents.GENERIC_EXPLODE.value(), 1.2f, 1.4f);
        SubCommon.sound(level, mid, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.2f, 0.6f);
        Vec3 away = target.position().subtract(boss.position());
        away = away.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : away.normalize();
        knock(target, away.scale(17), 7, false);
        vel = away.scale(-17);
        knocked = 7;
        boost = false;
        endAct(0.9);
    }

    // ------------------------------------------------------------------ hitting

    // Throws the target at `velocity` (blocks per second). A flying player's own client moves them (FlightClient), so
    // they are told to fly off at that speed without control for `ticks`; anyone else is pushed.
    public static void knock(LivingEntity target, Vec3 velocity, int ticks, boolean slam) {
        knock(target, velocity, ticks, slam, DRAG);
    }

    // drag: how fast it dies out (per second).
    public static void knock(LivingEntity target, Vec3 velocity, int ticks, boolean slam, float drag) {
        if (target instanceof ServerPlayer player && Flight.flying(player)) {
            PacketDistributor.sendToPlayer(player, new ModPayloads.FlightKnock(velocity, ticks, slam, drag));
            if (!slam) {
                // thrown hard, the flier breaks the blocks in the way too (the ground players do it through their speed)
                com.starkinhon.battlegroundsmod.combat.Hurl.onFlightKnock(player, velocity.scale(DT), drag);
            }
            return;
        }
        target.setDeltaMovement(velocity.scale(DT));
        target.hurtMarked = true;
    }

    // One ki ball, flown by the server tick by tick along the line the client draws (like Vegeta's Renzoku).
    private void shoot(ServerLevel level, Vec3 from, Vec3 to) {
        LivingEntity target = boss.getTarget();
        if (target != null) {
            // homing a little (dodgeable), and the guard sends it up, or back on a parry (AirFight.kiBall)
            AirFight.kiBall(level, boss, from, to.subtract(from), target, color(), 42, 0, hard() ? 7 : 5, false); // the page: straight, aimed ahead
            return;
        }
        Vec3 dir = to.subtract(from);
        if (dir.lengthSqr() < 1.0E-4) {
            dir = boss.getLookAngle();
        }
        Vec3 path = dir.normalize().scale(Math.max(8, dir.length() + 8));
        int flight = Math.max(2, (int) Math.round(path.length() / (42 * DT)));
        int id = SubNet.newId();
        int color = color();
        SubNet.send(level, SubNet.SHOT, id, from, path, flight, color, 0);
        SubCommon.sound(level, from, SoundEvents.FIRECHARGE_USE, 0.6f, 1.7f);
        SoulBoss owner = boss;
        Tasks.add(age -> {
            if (!owner.isAlive() || age >= flight) {
                return true;
            }
            Vec3 a = from.add(path.scale(age / (double) flight));
            Vec3 b = from.add(path.scale(Math.min(1, (age + 1) / (double) flight)));
            var block = level.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
            boolean wall = block.getType() != HitResult.Type.MISS;
            Vec3 end = wall ? block.getLocation() : b;
            for (LivingEntity e : Combat.alongLine(level, a, end, 0.5, owner)) {
                SubNet.send(level, SubNet.SHOT, id, Combat.center(e), Vec3.ZERO, 0, color, 1);
                Combat.hurtMagic(owner, e, 7);
                Vec3 away = e.position().subtract(owner.position());
                knock(e, (away.lengthSqr() < 1.0E-4 ? Vec3.ZERO : away.normalize()).scale(5), 4, false);
                Stun.apply(e, 4);
                return true;
            }
            if (wall) {
                SubNet.send(level, SubNet.SHOT, id, end, Vec3.ZERO, 0, color, 1);
                return true;
            }
            return false;
        });
    }

    public int kiColor() {
        return color();
    }

    private int color() {
        return switch (boss.bossId()) {
            case "bills" -> Db.PURPLE;
            case "goku" -> Db.BLUE;
            case "vegeta" -> Db.GOLD;
            // gold: the Makankosappo's fingertip and core, not a green beam
            case "piccolo" -> Db.GOLD;
            case "kuririn" -> Db.ORANGE;
            case "freeza" -> Db.PINK;
            default -> Db.WHITE;
        };
    }

    // ------------------------------------------------------------------ the clients

    int state() {
        boolean fly = st == St.AR || st == St.MERGULHO;
        boolean stance = st == St.AR && !passer && act != Act.PERSEGUE && !(act == Act.RECUA && phase == 0) && boss.getTarget() != null;
        return fly ? Flight.FLYING | (boost ? Flight.BOOST : 0) | (stance ? Flight.COMBAT : 0) | flags : 0;
    }

    private void send() {
        int state = boss.isAlive() ? state() : 0;
        if (state == sent) {
            return;
        }
        sent = state;
        PacketDistributor.sendToPlayersTrackingEntity(boss, new ModPayloads.FlightState(boss.getId(), state));
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof SoulBoss boss && boss.air != null && event.getEntity() instanceof ServerPlayer viewer) {
            PacketDistributor.sendToPlayer(viewer, new ModPayloads.FlightState(boss.getId(), boss.air.sent));
        }
    }

    // ------------------------------------------------------------------ the beam (RECUA)

    // Off to ~34 blocks and up, then the charge (1.05 s, the ball growing in the hands), the aim locks 0.35 s before it
    // fires (a white flash: the moment to dodge), and the beam: 80 blocks, one big hit; a dodge (iframes) goes through.
    private void beam(ServerLevel level, LivingEntity target, Vec3 toP, double dist, Vec3 pc, Vec3 mc) {
        int color = color();
        float width = beamWidth();
        if (phase == 0) {
            boost = true;
            Vec3 away = flat(toP.scale(-1));
            Vec3 spot = target.position().add(away.scale(34)).add(0, 8, 0);
            double ground = DbCommon.groundY(level, spot);
            spot = new Vec3(spot.x, Math.max(spot.y, ground + 6), spot.z);
            steer(spot.subtract(boss.position()).normalize(), 34, 6);
            if (dist > 27 || at > 2.4) {
                phase = 1;
                at = 0;
                boost = false;
                ballId = SubNet.newId();
                beamId = SubNet.newId();
                aim = null;
                beamHit = false;
                SubCommon.pose(boss, "voo.feixe");
                // the charge: the hero's own approved one (Stark 2026-11-29: Goku's rays, Vegeta's Final Flash lightning,
                // Piccolo's blue lightning, Freeza's red sun), the aura only for the others
                if (!heroCharge()) {
                    SubNet.send(level, SubNet.KI_AURA, boss.getId(), boss.position(), new Vec3(0.7, 0, 0), 46, auraColor(), 1.15f);
                }
                SubCommon.sound(level, boss.position(), SoundEvents.BEACON_ACTIVATE, 1.4f, 1.3f);
            }
            return;
        }
        Vec3 hands = beamHands(target);
        if (phase == 1) {
            vel = vel.scale(1 - damp(6));
            float k = (float) Math.min(1, at / 1.05);
            SubNet.send(level, SubNet.KI_BALL, ballId, hands, Vec3.ZERO, (0.12f + 1.1f * k * k) * width / 1.15f * 0.8f + 0.06f, color + 16, 0);
            heroCharge(level, hands, k, (0.12f + 1.1f * k * k) * width / 1.15f * 0.8f + 0.06f, 0);
            if (boss.tickCount % 6 == 0) {
                SubCommon.sound(level, hands, SoundEvents.BEACON_AMBIENT, 1.2f, 0.8f + k);
            }
            if (aim == null && at >= 0.7) {
                // the aim locks: from here it fires where the target WAS (a dodge now makes it miss)
                aim = pc;
                DbCommon.hit(level, hands, 0.9f, Db.WHITE);
                SubCommon.sound(level, hands, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6f, 1.8f);
                SubCommon.sound(level, hands, SoundEvents.EXPERIENCE_ORB_PICKUP, 1.2f, 0.5f);
            }
            if (at >= 1.05) {
                SubNet.send(level, SubNet.KI_BALL, ballId, hands, Vec3.ZERO, 0, color, 1);
                heroCharge(level, hands, 1, 0, 1);
                phase = 2;
                at = 0;
                SubCommon.pose(boss, "voo.feixe_solta");
                DbCommon.screen(level, hands, 45);
                SubCommon.sound(level, hands, SoundEvents.WARDEN_SONIC_BOOM, 1.4f, 1.2f);
                SubCommon.sound(level, hands, SoundEvents.BEACON_POWER_SELECT, 1.5f, 0.7f);
            }
            return;
        }
        // phase 2: the beam
        vel = vel.scale(1 - damp(8)).add(aimDir(hands).scale(-0.6));
        boolean end = at >= 1.05;
        Vec3 dir = aimDir(hands);
        Vec3 far = DbCommon.beamEnd(boss, level, hands, dir, 80, width, true);
        Vec3 to = hands.add(far.subtract(hands).scale(Math.min(1, at / 0.22)));
        if ("piccolo".equals(boss.bossId())) {
            // His is the Makankosappo (Stark 2026-12-02: a fat green beam in the air, "loucura"): the same remade one as on
            // the ground (Piccolo.sappo: the core and the coils by CargaPiccolo, the shock by DbFx), sent once as it fires.
            if (at < DT * 1.5) {
                double ground = DbCommon.groundY(level, far);
                int reach = Math.max(1, (int) Math.ceil(hands.distanceTo(far) / 4));
                SubNet.send(level, SubNet.MAKANKO, 0, hands, far.subtract(hands), reach, (float) ground, 1);
                SubNet.send(level, CargaNet.PICCOLO, boss.getId(), hands, far.subtract(hands), 1, 0, 1);
            }
        } else {
            SubNet.send(level, SubNet.KI_BEAM, beamId, hands, to.subtract(hands), width, color, end ? 1 : 0);
        }
        if ("vegeta".equals(boss.bossId())) {
            // the blue lightning runs round the beam while it lasts
            SubNet.send(level, CargaNet.FINAL_FLASH, boss.getId(), hands, to.subtract(hands), 1, 1, 1);
        }
        if (!beamHit) {
            for (LivingEntity e : Combat.alongLine(level, hands, to, width * 0.9, boss)) {
                if (Intangible.untouchableBy(e, boss) || AirFight.dodging(e)) {
                    continue;
                }
                beamHit = true;
                Vec3 c = Combat.center(e);
                if (Defense.check(e, boss) != Defense.Result.NONE) {
                    // guarded: chip damage, shoved far back
                    Combat.hurtMagic(boss, e, 4);
                    AirFight.throwAway(e, dir.scale(16), 8);
                    DbCommon.hit(level, c, 1.0f, color);
                } else {
                    Combat.hurtMagic(boss, e, hard() ? 24 : 16);
                    AirFight.throwAway(e, dir.scale(30).add(0, 3, 0), 14);
                    Stun.apply(e, 14);
                    DbCommon.hit(level, c, 1.6f, color);
                    DbCommon.screen(level, c, 1);
                }
                SubCommon.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), 1.3f, 0.9f);
                break;
            }
        }
        if (boss.tickCount % 6 == 0) {
            SubCommon.sound(level, to, SoundEvents.FIREWORK_ROCKET_BLAST, 1.2f, 0.6f);
        }
        if (end) {
            DbCommon.boom(level, to, 3.2f, color, 4);
            beamCd = 13 + boss.getRandom().nextDouble() * 6;
            endAct(1.2);
        }
    }

    private Vec3 aimDir(Vec3 hands) {
        Vec3 d = (aim == null ? hands.add(boss.getLookAngle()) : aim).subtract(hands);
        return d.lengthSqr() < 1.0E-4 ? boss.getLookAngle() : d.normalize();
    }

    private Vec3 beamHands(LivingEntity target) {
        Vec3 look = (aim != null ? aim : Combat.center(target)).subtract(center(boss));
        look = look.lengthSqr() < 1.0E-4 ? boss.getLookAngle() : look.normalize();
        return center(boss).add(0, 0.25, 0).add(look.scale(0.8));
    }

    // The bosses whose hero has an approved charge of its own (forja/cargas-db): they charge with it, not the aura.
    private boolean heroCharge() {
        return switch (boss.bossId()) {
            case "goku", "vegeta", "piccolo", "freeza" -> true;
            default -> false;
        };
    }

    // stage 0 charging, 1 fired. r: the ball's radius (Freeza's sun).
    private void heroCharge(ServerLevel level, Vec3 hands, float k, float r, int stage) {
        Vec3 aim = aimDir(hands);
        switch (boss.bossId()) {
            case "goku" -> SubNet.send(level, GokuNet.CHARGE, ballId, hands, aim, k, Db.KAME, stage);
            case "vegeta" -> {
                if (stage == 0) {
                    SubNet.send(level, CargaNet.FINAL_FLASH, boss.getId(), hands, Vec3.ZERO, k, 1, 0);
                }
            }
            // fired: beam() sends the Makankosappo itself (stage 1 with its line); here only the charge
            case "piccolo" -> {
                if (stage == 0) {
                    SubNet.send(level, CargaNet.PICCOLO, boss.getId(), hands, Vec3.ZERO, k, 0, 0);
                }
            }
            case "freeza" -> {
                Vec3 feet = boss.position();
                Vec3 under = new Vec3(feet.x, DbCommon.groundY(level, feet), feet.z);
                SubNet.send(level, CargaNet.SUPERNOVA, boss.getId(), hands, under, Math.max(0.05f, r), k, stage == 0 ? 0 : 2);
            }
            default -> {
            }
        }
    }

    // Each one's aura (Stark 2026-11-13): Goku light, Vegeta purple, Freeza pink, Piccolo and Kuririn white, Bills purple.
    private int auraColor() {
        return switch (boss.bossId()) {
            case "goku" -> Db.KAME;
            case "vegeta", "bills" -> Db.PURPLE;
            case "freeza" -> Db.PINK;
            default -> Db.WHITE;
        };
    }

    // Final Flash and Kamehameha wide, the Makankosappo and the Death Beam thin.
    private float beamWidth() {
        return switch (boss.bossId()) {
            case "vegeta" -> 1.25f;
            case "goku" -> 1.1f;
            case "piccolo" -> 0.45f;
            case "freeza" -> 0.32f;
            case "kuririn" -> 0.8f;
            default -> 0.95f;
        };
    }

    // ------------------------------------------------------------------ the player's combat flight (combat/AirFight)

    // The player started a ki dash at it: it answers with its own, they meet halfway (the exchange).
    public void answerDash(LivingEntity player) {
        // its own technique playing (a beam's charge) has it busy: no answer then
        if (st == St.AR && !Stun.is(boss) && !held() && !AirFight.exchanging(boss)
                && (act == Act.NONE || act == Act.RAJADA || act == Act.RECUA && phase == 0) && boss.getTarget() == player) {
            start(Act.CHOQUE);
        }
    }

    // On its own boost straight at `who` (the exchange starts when the player dashes into that).
    public boolean rushingAt(LivingEntity who) {
        return st == St.AR && boss.getTarget() == who && boost && phase == 0
                && (act == Act.INVESTIDA || act == Act.PERSEGUE || act == Act.CHOQUE);
    }

    // Aside from `from` in a dash (a blow about to land), nothing touching it meanwhile. False when it can't.
    public boolean zanzoken(LivingEntity from) {
        if (st != St.AR || Stun.is(boss) || AirDuel.busy(boss) || !(boss.level() instanceof ServerLevel level)) {
            return false;
        }
        Vec3 f = flat(boss.position().subtract(from.position()));
        Vec3 side = new Vec3(-f.z, 0, f.x).scale(boss.getRandom().nextBoolean() ? 1 : -1);
        thrown(side.add(f.scale(0.3)).add(0, 0.25, 0).normalize().scale(38), 6, 1.5f);
        Intangible.shield(boss, 7);
        SubCommon.sound(level, boss.position(), com.starkinhon.battlegroundsmod.ModSounds.VOO_ESQUIVA.get(), 1f, 1f);
        cd = 0.6;
        return true;
    }

    // Slammed down (the Martelo, a grab): straight into the ground, it lands there (AirFight.slam opens the crater).
    public void slammed() {
        falling = true;
        knocked = 60;
        act = Act.NONE;
        boost = false;
        boss.setInvisible(false);
    }

    // Held still for the exchange (AirFight moves it from clash to clash).
    public void hold(int ticks) {
        thrown(Vec3.ZERO, ticks);
    }

    // Thrown at `velocity` without control for `ticks`, the speed dying out at `drag` per second.
    public void thrown(Vec3 velocity, int ticks) {
        thrown(velocity, ticks, DRAG);
    }

    public void thrown(Vec3 velocity, int ticks, float drag) {
        if (falling) {
            return;
        }
        this.drag = drag;
        vel = velocity;
        knocked = ticks;
        act = Act.NONE;
        boost = false;
        lastSet = vel.scale(DT);
        boss.setDeltaMovement(lastSet);
        boss.setInvisible(false);
    }

    // ------------------------------------------------------------------ SkyPassers

    // Starts it passing by (SkyPassers), already in the air at `velocity`.
    public void pass(Vec3 velocity, boolean boost, int flags) {
        passer = true;
        st = St.AR;
        vel = velocity;
        this.boost = boost;
        this.flags = flags;
    }

    public boolean passing() {
        return passer;
    }

    public static boolean passing(SoulBoss boss) {
        return boss.air != null && boss.air.passer;
    }

    public void steerTo(Vec3 wish, double top, double k) {
        steer(wish, top, k);
    }

    public void boost(boolean on) {
        boost = on;
    }

    public void flags(int flags) {
        this.flags = flags;
    }

    public void velocity(Vec3 velocity) {
        vel = velocity;
    }

    public Vec3 velocity() {
        return vel;
    }

    // From passing by to the fight (Vegeta's challenge, or hit by the player): it is already in the air.
    public void fight(LivingEntity target) {
        // never into a fight hidden by a passing Zanzoken
        boss.setInvisible(false);
        passer = false;
        flags = 0;
        st = St.AR;
        act = Act.NONE;
        cd = 0.9;
        boost = false;
        boss.setTarget(target);
    }
}
