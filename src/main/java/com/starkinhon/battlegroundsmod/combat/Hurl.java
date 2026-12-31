// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.boss.WorldBossCooldown;
import com.starkinhon.battlegroundsmod.fx.Smoke;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;
import com.starkinhon.battlegroundsmod.universe.Flight;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Arremesso destrutivo (Stark 2026-11-28, after Inumaki's V "Voe pra longe"): anyone a blow of the mod throws hard
// enough breaks the blocks in their way, for every move at once instead of each one by hand. Whoever threw them sets
// how big the hole is (the destruction scale): a SubAlma opens a tunnel the size of the body, a divine soul a much
// wider one, an end boss (Hashirama, Freeza Poder Total, Toji) wider still. Light blows and pushes break nothing.
//
// - Mobs fly by the server's own physics: just before each of their ticks the blocks along this tick's step are
//   broken, so vanilla's move goes on through them (every block slows the body a little).
// - Players are flown by their own clients, a ping behind: the server follows the throw with Minecraft's own player
//   physics, breaks the path a few ticks ahead of it and sends the speed again every tick, so the client never stops at
//   a wall the server already broke (mixin/ServerEntityMixin catches the speed the moment it is sent).
// - Bodies a move carries itself (Freeze holds, Inumaki's V) are left to that move.
// Off with /gamerule soulsArremessoDestrutivo false (Stark's test: on by default; it becomes standard if he approves),
// and never where the skills may not break blocks (BlockRules).
public final class Hurl {
    public static final GameRules.Key<GameRules.BooleanValue> RULE =
            GameRules.register("soulsArremessoDestrutivo", GameRules.Category.MISC, GameRules.BooleanValue.create(true));

    // r: the ball the body plows (blocks, at the middle of the body); perTick: most blocks it breaks a tick; slow: what
    // is left of the speed per block broken; budget: most blocks in one throw; stop: the hitstop when it first hits a
    // wall (ticks); shake: the screen preset (client/fx/DbFx.screen) of that crash; flying: falling blocks per tick.
    enum Tier {
        // 3x the first version (Stark 2026-11-29: "achei mt fraco, aumenta essa destruição numas 3x"): the hole's cross
        // section (radius x1.7), the blocks per tick and per throw, and each block slows the body a third as much.
        SUB(1.65, 54, 0.9977, 480, 1, 4, 1.0f, 2),
        DIVINE(3.0, 108, 0.9983, 1260, 2, 62, 1.5f, 3),
        BOSS(4.3, 192, 0.999, 2700, 3, 63, 2.1f, 4);

        final double r;
        final int perTick;
        final double slow;
        final int budget;
        final int stop;
        final int shake;
        final float size;
        final int flying;

        Tier(double r, int perTick, double slow, int budget, int stop, int shake, float size, int flying) {
            this.r = r;
            this.perTick = perTick;
            this.slow = slow;
            this.budget = budget;
            this.stop = stop;
            this.shake = shake;
            this.size = size;
            this.flying = flying;
        }
    }

    // A blow throws (blocks per tick): horizontally at least this fast, or straight down/up this fast.
    private static final double START = 1.0;
    private static final double START_VERTICAL = 1.2;
    // Below this (horizontal) the body no longer breaks anything.
    private static final double KEEP = 0.45;
    // Going down faster than this it digs into the ground under it (a slam); slower, the ground under the feet stays.
    private static final double DIG = 0.6;
    // A throw lasts at most this long.
    private static final int MAX_AGE = 80;
    // How long after a blow of the mod its target counts as thrown by it. The throw often comes after the blow's hitstop
    // (the combo's and the Forte's: up to 7 ticks), so 3 was too short and the Forte never broke anything (Stark's
    // video 2026-11-29: the dummy against the wall just went straight up).
    private static final int HIT_WINDOW = 12;
    // Most blocks all the throws together break in one server tick (Stark 2026-11-30, a LAN friend: "no meio da luta
    // começa a ter um atraso, aí o jogo volta do nada"). Each throw also keeps to its tier's perTick for the whole tick:
    // a player's path used to be plowed in up to 8 pieces a tick (behind the copy, its step and the ping ahead), each
    // with the full perTick, so a divine throw could take ~860 blocks out in a single tick.
    private static final int WORLD_PER_TICK = 240;
    private static int worldLeft = WORLD_PER_TICK;

    private static final class Hit {
        final LivingEntity attacker;
        final long time;

        Hit(LivingEntity attacker, long time) {
            this.attacker = attacker;
            this.time = time;
        }
    }

    private static final class Throw {
        Tier tier;
        // players: the server's copy of the flight (feet) and its speed (blocks per tick)
        Vec3 pos;
        Vec3 v;
        // what the server sent last (a new speed that is not this is someone else's blow)
        Vec3 sent;
        boolean flying;
        // fliers: how fast the throw dies out (per second, FlightClient's own sum) and the hardest block it goes through
        double keep = 0.896;
        float hardest = Float.MAX_VALUE;
        int age;
        int budget;
        // the hitstop: ticks left and the speed it gives back
        int stop;
        Vec3 held;
        // breaking a wall right now (the crash plays once per wall); ticks since the last block
        boolean touching;
        int clear;
        // players: ticks the real body has not moved
        int still;
        Vec3 last;
        // players: the level it started in (a portal ends it)
        net.minecraft.world.level.Level level;
        // blocks it may still break this tick (the tier's perTick, shared by every plow of the tick)
        int left;
        // the blood (Blood.DRAG / SPLAT): the age of the last splash, the way it was going last (never zero)
        int splashed = -100;
        Vec3 way = Vec3.ZERO;

        Throw(Tier tier, Vec3 pos, Vec3 v, boolean flying) {
            this.tier = tier;
            this.pos = pos;
            this.v = v;
            this.flying = flying;
            this.budget = tier.budget;
            this.last = pos;
        }
    }

    private static final Map<LivingEntity, Hit> HITS = new WeakHashMap<>();
    private static final Map<LivingEntity, Throw> ACTIVE = new HashMap<>();

    private Hurl() {
    }

    // Loads the class so the rule is registered at startup.
    public static void init() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(Hurl::onDamage);
        NeoForge.EVENT_BUS.addListener(Hurl::onEntityTick);
        NeoForge.EVENT_BUS.addListener(Hurl::onServerTick);
        NeoForge.EVENT_BUS.addListener(Hurl::onServerTickStart);
    }

    public static void clear() {
        HITS.clear();
        ACTIVE.clear();
        TUNNELS.clear();
        TUNNEL_AT.clear();
        worldLeft = WORLD_PER_TICK;
    }

    private static void onServerTickStart(ServerTickEvent.Pre event) {
        worldLeft = WORLD_PER_TICK;
    }

    private static boolean allowed(ServerLevel level) {
        return level.getGameRules().getBoolean(RULE) && BlockRules.canBreak(level);
    }

    // ---------- who threw them ----------

    private static void onDamage(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level) || event.getNewDamage() <= 0) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker != target) {
            HITS.put(target, new Hit(attacker, level.getGameTime()));
        }
    }

    // How big a hole the blows of this one open (null: they break nothing, vanilla mobs and soulless players).
    private static Tier tierOf(LivingEntity attacker) {
        if (attacker instanceof SoulBoss boss) {
            String id = boss.bossId();
            if (WorldBossCooldown.FREEZA.equals(id) || WorldBossCooldown.HASHIRAMA.equals(id) || WorldBossCooldown.TOJI.equals(id)) {
                return Tier.BOSS;
            }
        }
        String power = attacker.getData(ModAttachments.POWER).power;
        if (power != null) {
            if (Powers.isSub(power)) {
                return Tier.SUB;
            }
            Power p = Powers.get(power);
            if (p != null && Powers.divine().contains(p)) {
                return Tier.DIVINE;
            }
        }
        if (attacker instanceof Player) {
            return null;
        }
        // the mod's own fighters (SubAlma bosses, the universes' enemies)
        var key = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(attacker.getType());
        return key != null && com.starkinhon.battlegroundsmod.BattlegroundsMod.MODID.equals(key.getNamespace()) ? Tier.SUB : null;
    }

    // The tier of whoever just hit target, or null when nobody of the mod did in the last ticks.
    private static Tier thrower(LivingEntity target, ServerLevel level, Vec3 v) {
        Hit hit = HITS.get(target);
        if (hit == null || level.getGameTime() - hit.time > HIT_WINDOW || !hit.attacker.isAlive()) {
            return null;
        }
        // Thrown away from the blow (or straight up or down), not pulled to the attacker nor dashing on their own.
        Vec3 away = target.position().subtract(hit.attacker.position());
        double flat = v.x * away.x + v.z * away.z;
        if (flat < 0 && Math.abs(v.y) < START_VERTICAL) {
            return null;
        }
        return tierOf(hit.attacker);
    }

    // The entity launched itself (a dash, a jump of a skill: Combat.launchSelf): a blow it took a moment ago did not
    // throw it.
    public static void own(LivingEntity entity) {
        HITS.remove(entity);
        ACTIVE.remove(entity);
    }

    private static boolean strong(Vec3 v) {
        return v.horizontalDistance() >= START || Math.abs(v.y) >= START_VERTICAL;
    }

    // Still breaking things at this speed: going sideways fast enough, or up/down fast (a launch, a slam).
    private static boolean keeps(Vec3 v) {
        return v.horizontalDistance() >= KEEP || v.y >= DIG || v.y <= -START_VERTICAL;
    }

    // Left alone: carried by a move (a hold), or a player in the middle of a skill of their own (a dash after the blow).
    // The bosses are casting most of the time, so for them only the holds count.
    private static boolean busy(LivingEntity e) {
        return Freeze.isFrozen(e) || e.isSpectator()
                || e instanceof Player p && (p.isCreative() || e.getData(ModAttachments.POWER).busyTicks > 0);
    }

    // ---------- mobs ----------

    private static void onEntityTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LivingEntity e) || e instanceof Player || !(e.level() instanceof ServerLevel level)) {
            return;
        }
        Throw t = ACTIVE.get(e);
        if (t == null) {
            if (!HITS.containsKey(e)) {
                return;
            }
            Vec3 v = e.getDeltaMovement();
            if (!strong(v) || busy(e) || !allowed(level)) {
                return;
            }
            Tier tier = thrower(e, level, v);
            if (tier == null) {
                return;
            }
            LivingEntity by = HITS.remove(e).attacker;
            t = new Throw(tier, e.position(), v, false);
            if (com.starkinhon.battlegroundsmod.boss.AirCombat.flying(e)) {
                t.hardest = hardest(by);
            }
            ACTIVE.put(e, t);
        }
        if (!e.isAlive() || Freeze.isFrozen(e) || !allowed(level)) {
            ACTIVE.remove(e);
            return;
        }
        if (t.stop > 0) {
            // the crash's hitstop: held in the wall, then off again at the same speed
            if (--t.stop == 0) {
                e.setDeltaMovement(t.held);
            } else {
                e.setDeltaMovement(Vec3.ZERO);
            }
            e.hurtMarked = true;
            return;
        }
        Vec3 v = e.getDeltaMovement();
        if (++t.age > MAX_AGE || t.budget <= 0 || !keeps(v)) {
            ACTIVE.remove(e);
            landed(level, e, t, e.position().add(0, e.getBbHeight() * 0.5, 0));
            return;
        }
        way(t, v);
        t.left = t.tier.perTick;
        double r = radius(e, t.tier);
        double mid = e.getBbHeight() * 0.5;
        Vec3 a = e.position().add(0, mid, 0);
        // a tick and a half ahead: the step vanilla takes next, with room for its rounding
        int[] out = plow(level, a, a.add(v.scale(1.5)), r, e.getY(), v.y <= -DIG, t);
        if (out[0] > 0) {
            v = slowed(v, t.tier, out[0], out[2]);
            e.setDeltaMovement(v);
            e.hurtMarked = true;
        }
        contact(level, e, t, out[0], v, a, r);
        bleed(e, t, v, out[0] > 0 || e.onGround());
        if (t.stop > 0) {
            t.held = v;
            e.setDeltaMovement(Vec3.ZERO);
            e.hurtMarked = true;
        }
    }

    // ---------- players ----------

    // The server is sending entity's speed (Minecraft's motion packet): a blow of the mod throwing a player hard starts
    // their throw. Called by mixin/ServerEntityMixin before the packet goes.
    public static void onMotion(Entity entity) {
        if (!(entity instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 v = player.getDeltaMovement();
        Throw t = ACTIVE.get(player);
        if (t != null && t.sent != null && v.equals(t.sent)) {
            // our own resend
            return;
        }
        if (Flight.flying(player)) {
            // a flier's knock comes as AirCombat.knock (onFlightKnock); this is a skill driving them
            return;
        }
        start(player, level, v, false, t);
    }

    // A flying player thrown by AirCombat.knock (velocity in blocks per tick; drag: how fast it dies out, per second).
    public static void onFlightKnock(ServerPlayer player, Vec3 velocity, float drag) {
        if (player.level() instanceof ServerLevel level) {
            Hit hit = HITS.get(player);
            Throw before = ACTIVE.get(player);
            start(player, level, velocity, true, before);
            Throw now = ACTIVE.get(player);
            if (now != null && now != before) {
                now.keep = Math.exp(-drag * 0.05);
                now.hardest = hit == null ? SOFT : hardest(hit.attacker);
            }
        }
    }

    private static void start(ServerPlayer player, ServerLevel level, Vec3 v, boolean flying, Throw t) {
        if (!strong(v) || busy(player) || !allowed(level)) {
            if (t != null) {
                // someone else set their speed (a grab, a stop): the throw is over
                ACTIVE.remove(player);
            }
            return;
        }
        Tier tier = thrower(player, level, v);
        if (tier == null) {
            return;
        }
        HITS.remove(player);
        if (t != null && t.tier.ordinal() > tier.ordinal()) {
            tier = t.tier;
        }
        // Its path is broken at the end of this tick (onServerTick), never here: this runs inside Minecraft's loop over
        // the tracked entities, and a block thrown up (a new entity) would change that list under it. The block updates
        // go out on the next tick either way.
        Throw now = new Throw(tier, player.position(), v, flying);
        now.level = level;
        ACTIVE.put(player, now);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        for (LivingEntity e : new ArrayList<>(ACTIVE.keySet())) {
            if (e.isRemoved()) {
                ACTIVE.remove(e);
            } else if (e instanceof ServerPlayer player) {
                Throw t = ACTIVE.get(player);
                if (t != null) {
                    tickPlayer(player, t);
                }
            }
        }
    }

    private static void tickPlayer(ServerPlayer player, Throw t) {
        if (!(player.level() instanceof ServerLevel level) || !player.isAlive() || busy(player) || !allowed(level)
                || player.isInWater() || player.isFallFlying() || t.flying != Flight.flying(player) || level != t.level) {
            ACTIVE.remove(player);
            return;
        }
        if (t.stop > 0) {
            t.stop--;
            send(player, t, t.stop == 0 ? t.held : Vec3.ZERO);
            if (t.stop == 0) {
                t.v = t.held;
            }
            return;
        }
        Vec3 real = player.position();
        // stopped by something the throw can't break (or another move): its client is not going anywhere
        t.still = real.distanceToSqr(t.last) < 0.0025 ? t.still + 1 : 0;
        t.last = real;
        // (the first ticks it hasn't moved yet: its client gets the throw a ping later)
        boolean stopped = t.still >= 3 && t.age > lead(player) + 2;
        if (++t.age > MAX_AGE || t.budget <= 0 || !keeps(t.v) || stopped) {
            ACTIVE.remove(player);
            landed(level, player, t, real.add(0, player.getBbHeight() * 0.5, 0));
            return;
        }
        way(t, t.v);
        // the copy runs a ping ahead of the real body; pulled back only when it is off by more than that (a bump, a
        // teleport)
        double off = t.v.length() * (lead(player) + 2) + 3;
        if (t.pos.distanceToSqr(real) > off * off) {
            t.pos = real;
        }
        int[] hit = ahead(player, level, t);
        if (hit == null) {
            // a wall the throw can't break right in front: it stops there
            ACTIVE.remove(player);
            splash(player, t, t.v);
            return;
        }
        int n = hit[0];
        if (n > 0) {
            t.v = slowed(t.v, t.tier, n, hit[2]);
        }
        double r = radius(player, t.tier);
        Vec3 a = t.pos.add(0, player.getBbHeight() * 0.5, 0);
        contact(level, player, t, n, t.v, a, r);
        bleed(player, t, t.v, n > 0 || SubCommon.solid(level, t.pos.add(0, -0.3, 0)));
        if (t.stop > 0) {
            t.held = t.v;
            send(player, t, Vec3.ZERO);
            return;
        }
        // one tick of Minecraft's player physics (LivingEntity.travel), or the flight's knock (FlightClient)
        t.pos = t.pos.add(t.v);
        if (t.flying) {
            t.v = t.v.scale(t.keep);
        } else {
            t.v = new Vec3(t.v.x * 0.91, (t.v.y - 0.08) * 0.98, t.v.z * 0.91);
            if (t.v.y < 0 && SubCommon.solid(level, t.pos.add(0, -0.05, 0))) {
                t.pos = new Vec3(t.pos.x, Math.floor(t.pos.y - 0.05) + 1, t.pos.z);
                t.v = new Vec3(t.v.x * 0.6, 0, t.v.z * 0.6);
            }
        }
        send(player, t, t.v);
    }

    // Breaks the path from the real body to a few ticks past the server's copy (the client is a ping behind, and the
    // block updates go out a tick after). Returns what plow did on the copy's own step, or null when that step runs into
    // a block the throw can't break.
    private static int[] ahead(ServerPlayer player, ServerLevel level, Throw t) {
        double r = radius(player, t.tier);
        double mid = player.getBbHeight() * 0.5;
        boolean dig = t.v.y <= -DIG;
        Vec3 real = player.position().add(0, mid, 0);
        Vec3 here = t.pos.add(0, mid, 0);
        t.left = t.tier.perTick;
        // the copy's own step first (it decides the wall), then what the real body still has to pass, then ahead
        Vec3 step = here.add(t.v);
        int[] first = plow(level, here, step, r, t.pos.y, dig, t);
        if (first[1] > 0 && first[0] == 0 && t.left > 0 && worldLeft > 0) {
            return null;
        }
        plow(level, real, here, r, Math.min(player.getY(), t.pos.y), dig, t);
        int lead = lead(player);
        Vec3 p = step;
        Vec3 v = t.v;
        for (int i = 0; i < lead && t.budget > 0 && t.left > 0; i++) {
            v = t.flying ? v.scale(t.keep) : new Vec3(v.x * 0.91, (v.y - 0.08) * 0.98, v.z * 0.91);
            if (!keeps(v)) {
                break;
            }
            Vec3 next = p.add(v);
            plow(level, p, next, r, p.y - mid, v.y <= -DIG, t);
            p = next;
        }
        return first;
    }

    // How many ticks ahead of the server's copy the path is broken: the client's ping and the tick the blocks take.
    private static int lead(ServerPlayer player) {
        return Math.max(2, Math.min(6, 1 + Math.round(player.connection.latency() / 50f)));
    }

    private static void send(ServerPlayer player, Throw t, Vec3 v) {
        if (t.flying) {
            PacketDistributor.sendToPlayer(player, new ModPayloads.FlightKnock(v.scale(20), -4, false, (float) (-Math.log(t.keep) * 20)));
            return;
        }
        t.sent = v;
        player.setDeltaMovement(v);
        player.hurtMarked = true;
    }

    // ---------- the blocks ----------

    // The ball a body plows: the tier's, bigger for big bodies (the Tita card, the bosses' size).
    private static double radius(LivingEntity e, Tier tier) {
        return Math.min(7.5, tier.r * Math.max(1, e.getBbHeight() / 1.8));
    }

    // Breaks the blocks a ball of radius r touches going from a to b (the middle of the body), at most the tier's per tick
    // (shared by every plow of the tick: Throw.left; and by all throws: WORLD_PER_TICK) and within the throw's budget.
    // The ground under the feet (below feetY) is left unless dig. Returns {blocks broken (solid ones), solid blocks ahead
    // it could not break, blocks broken under the feet}.
    private static int[] plow(ServerLevel level, Vec3 a, Vec3 b, double r, double feetY, boolean dig, Throw t) {
        int n = 0, walls = 0, flown = 0, below = 0;
        // steps of half the radius (at least half a block): the balls still overlap, and a big ball isn't scanned for
        // every half block
        int steps = Math.max(1, (int) Math.ceil(a.distanceTo(b) / Math.max(0.5, r * 0.5)));
        int r1 = (int) Math.ceil(r);
        Set<BlockPos> done = new HashSet<>();
        Vec3 dir = b.subtract(a);
        Vec3 unit = dir.lengthSqr() < 1.0E-6 ? Vec3.ZERO : dir.normalize();
        if (t.left <= 0 || worldLeft <= 0) {
            return new int[] {0, 0, 0};
        }
        for (int s = 1; s <= steps && t.left > 0 && worldLeft > 0 && t.budget > 0; s++) {
            Vec3 p = a.lerp(b, s / (double) steps);
            for (int x = -r1; x <= r1; x++) {
                for (int y = -r1; y <= r1; y++) {
                    for (int z = -r1; z <= r1; z++) {
                        BlockPos bp = BlockPos.containing(p.x + x, p.y + y, p.z + z);
                        if (!done.add(bp)) {
                            continue;
                        }
                        Vec3 c = Vec3.atCenterOf(bp);
                        if (c.distanceToSqr(p) > r * r || (!dig && c.y < feetY)) {
                            continue;
                        }
                        // only what is ahead of the body or around it, never behind it
                        if (c.subtract(a).dot(unit) < -0.25) {
                            continue;
                        }
                        BlockState state = level.getBlockState(bp);
                        if (state.isAir() || !state.getFluidState().isEmpty()) {
                            continue;
                        }
                        boolean solid = !state.getCollisionShape(level, bp).isEmpty();
                        // a wall is what stands ahead of the body, not beside it
                        boolean front = c.subtract(p).dot(unit) > 0.3;
                        if (BlockRules.keeps(state) || state.getDestroySpeed(level, bp) < 0 || state.getDestroySpeed(level, bp) > t.hardest) {
                            if (solid && front) {
                                walls++;
                            }
                            continue;
                        }
                        boolean fly = flown < t.tier.flying && SubCommon.RANDOM.nextInt(4) == 0;
                        if (fly) {
                            JjCommon.breakAt(level, bp, p, true);
                        } else {
                            // no neighbour updates (like Ruin's craters): hundreds of blocks a tick stay light
                            BlockBreakFx.erase(level, bp, state, net.minecraft.world.level.block.Block.UPDATE_CLIENTS
                                    | net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE);
                        }
                        if (!level.getBlockState(bp).isAir()) {
                            // a protected block (an arena's wall): it holds
                            if (solid && front) {
                                walls++;
                            }
                            continue;
                        }
                        if (fly) {
                            flown++;
                        }
                        if (solid) {
                            n++;
                            t.budget--;
                            t.left--;
                            worldLeft--;
                            if (c.y < feetY) {
                                below++;
                            }
                            if (t.left <= 0 || worldLeft <= 0 || t.budget <= 0) {
                                return new int[] {n, walls, below};
                            }
                        }
                    }
                }
            }
        }
        return new int[] {n, walls, below};
    }

    // What is left of the speed after n blocks broken, below of them under the feet: the ground stops a fall much
    // harder than a wall stops a throw (a slam opens a crater, never a well).
    private static Vec3 slowed(Vec3 v, Tier tier, int n, int below) {
        Vec3 out = v.scale(Math.pow(tier.slow, n));
        return below > 0 && out.y < 0 ? new Vec3(out.x, out.y * Math.pow(0.75, below), out.z) : out;
    }

    // Hitting a wall: the crash (dust thrown back, the shake, the bang, a hitstop) once per wall; while it keeps going
    // through, a little dust behind every few ticks.
    private static void contact(ServerLevel level, LivingEntity e, Throw t, int n, Vec3 v, Vec3 mid, double r) {
        if (n <= 0) {
            if (++t.clear > 4) {
                t.touching = false;
            }
            return;
        }
        t.clear = 0;
        Vec3 dir = v.lengthSqr() < 1.0E-6 ? Vec3.ZERO : v.normalize();
        Vec3 at = mid.add(dir.scale(r * 0.8));
        if (!t.touching && n >= 2) {
            t.touching = true;
            int color = Smoke.groundColor(level, at.add(0, 0.5, 0));
            Smoke.crash(level, at, dir, color, t.tier.size);
            DbCommon.screen(level, at, t.tier.shake);
            SubCommon.sound(level, at, SoundEvents.GENERIC_EXPLODE.value(), 0.5f + 0.25f * t.tier.ordinal(), 1.35f - 0.2f * t.tier.ordinal());
            SubCommon.sound(level, at, SoundEvents.PLAYER_ATTACK_STRONG, 1f, 0.6f);
            t.stop = t.tier.stop;
            splash(e, t, v);
        } else if (t.age % 3 == 0) {
            Smoke.kick(level, mid.subtract(0, e.getBbHeight() * 0.5, 0), dir, Smoke.groundColor(level, at), 0.8 * t.tier.size, 0.8, 0.6, 3);
        }
    }

    // ---------- the blood (combat/Blood, client/fx/BloodFx) ----------

    private static void way(Throw t, Vec3 v) {
        if (v.lengthSqr() > 1.0E-4) {
            t.way = v;
        }
    }

    // How much it bleeds: the bigger the tier and the faster the body, the more (the client keeps it within its caps).
    private static float bloodPower(Throw t, Vec3 v) {
        double speed = Math.max(v.length(), t.way.length());
        return (float) ((0.8 + 0.3 * t.tier.ordinal()) * Math.max(0.6, Math.min(1.4, speed / 1.4)));
    }

    // Along the way: every other tick while it scrapes the blocks (a gush over the ground and a smear where it drags),
    // a drip every fourth while it only flies.
    private static void bleed(LivingEntity e, Throw t, Vec3 v, boolean contact) {
        if (t.stop > 0 || t.age % (contact ? 2 : 4) != 0) {
            return;
        }
        Blood.hurl(e, Blood.DRAG, contact ? Blood.FLAG_CONTACT : 0, bloodPower(t, v), v.lengthSqr() > 1.0E-4 ? v : t.way);
    }

    // The crash on a wall (or the ground of a slam): a splash on that face. Never twice within a few ticks (the first
    // crash and the stop right after it are one hit).
    private static void splash(LivingEntity e, Throw t, Vec3 v) {
        if (t.age - t.splashed < 6) {
            return;
        }
        t.splashed = t.age;
        Vec3 way = v.lengthSqr() > 1.0E-4 ? v : t.way;
        if (way.lengthSqr() > 1.0E-4) {
            Blood.hurl(e, Blood.SPLAT, 0, bloodPower(t, way) * 1.15f, way);
        }
    }

    // The throw ended: if it ended against a wall (the one in front, or the crater it was still digging), the last splash
    // goes there.
    private static void landed(ServerLevel level, LivingEntity e, Throw t, Vec3 mid) {
        if (!e.isAlive() || t.way.lengthSqr() < 1.0E-4) {
            return;
        }
        Vec3 dir = t.way.normalize();
        double reach = e.getBbWidth() * 0.5 + 1.5;
        boolean wall = level.clip(new net.minecraft.world.level.ClipContext(mid, mid.add(dir.scale(reach)),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, e))
                .getType() == net.minecraft.world.phys.HitResult.Type.BLOCK;
        if (wall || t.touching) {
            splash(e, t, t.way);
        }
    }

    // ---------- the tunnels of the air fight ----------

    // Stark 2026-12-31: whoever fights in the air goes through the terrain and the buildings breaking them open, a tunnel
    // behind them, and so do their ki balls. A hard block (obsidian and the like) stops them; from HIGH_TIER up they go
    // through those too, only what can't be broken at all (bedrock) holds.
    private static final float SOFT = 25;
    private static final int HIGH_TIER = 3;
    // a body's tunnel, and a ki ball's
    private static final double TUNNEL = 1.5;
    private static final double KI_TUNNEL = 1.0;
    private static final Map<LivingEntity, Throw> TUNNELS = new WeakHashMap<>();
    private static final Map<LivingEntity, Long> TUNNEL_AT = new WeakHashMap<>();

    private static float hardest(LivingEntity by) {
        return com.starkinhon.battlegroundsmod.power.Tiers.of(by) <= HIGH_TIER ? Float.MAX_VALUE : SOFT;
    }

    // e is flying at `v` (blocks per tick): what stands in the way of its next `lead` ticks is broken. dig: the ground under
    // the feet too (a dive), else it skims over it.
    public static void tunnel(ServerLevel level, LivingEntity e, Vec3 v, int lead, boolean dig) {
        double speed = v.length();
        if (speed < 0.05 || !Double.isFinite(speed) || !allowed(level)) {
            return;
        }
        Vec3 dir = v.scale(1 / speed);
        double mid = e.getBbHeight() * 0.5;
        Vec3 a = e.position().add(0, mid, 0);
        tunnel(level, e, a, a.add(dir.scale(Math.min(14, speed * lead + 1.2))), dir, dig);
    }

    // The same along a known way (the points a body is going to pass, its feet).
    public static void tunnel(ServerLevel level, LivingEntity e, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        if (d.lengthSqr() < 1.0E-4 || !allowed(level)) {
            return;
        }
        double mid = e.getBbHeight() * 0.5;
        tunnel(level, e, from.add(0, mid, 0), to.add(0, mid, 0), d.normalize(), true);
    }

    private static void tunnel(ServerLevel level, LivingEntity e, Vec3 a, Vec3 b, Vec3 dir, boolean dig) {
        long now = level.getGameTime();
        Throw t = TUNNELS.computeIfAbsent(e, k -> new Throw(Tier.SUB, e.position(), Vec3.ZERO, true));
        if (TUNNEL_AT.getOrDefault(e, -1L) != now) {
            TUNNEL_AT.put(e, now);
            t.left = 110;
            t.age++;
            if (now - t.splashed > 6) {
                t.touching = false;
            }
        }
        t.budget = 1000;
        t.hardest = hardest(e);
        double r = Math.min(4, TUNNEL * Math.max(1, e.getBbHeight() / 1.8));
        int n = plow(level, a, b, r, e.getY(), dig, t)[0];
        if (n < 2) {
            return;
        }
        t.splashed = (int) now;
        Vec3 at = a.add(dir.scale(Math.min(2, a.distanceTo(b))));
        int color = Smoke.groundColor(level, at.add(0, 0.5, 0));
        if (!t.touching) {
            // bursting into the wall
            t.touching = true;
            Smoke.crash(level, at, dir, color, 0.8);
            DbCommon.screen(level, at, 4);
            SubCommon.sound(level, at, SoundEvents.GENERIC_EXPLODE.value(), 0.6f, 1.4f);
        } else if (t.age % 3 == 0) {
            Smoke.kick(level, e.position(), dir, color, 0.8, 0.8, 0.6, 3);
            SubCommon.sound(level, at, SoundEvents.STONE_BREAK, 1f, 0.6f);
        }
    }

    // A ki ball of `owner` meets a block on its way from a to b: true when it bores through it.
    public static boolean bore(ServerLevel level, LivingEntity owner, Vec3 a, Vec3 b) {
        if (a.distanceToSqr(b) < 1.0E-4 || !allowed(level)) {
            return false;
        }
        Throw t = new Throw(Tier.SUB, a, Vec3.ZERO, true);
        t.left = 30;
        t.hardest = hardest(owner);
        int[] out = plow(level, a, b.add(b.subtract(a).normalize().scale(0.6)), KI_TUNNEL, 0, true, t);
        return out[0] > 0 && out[1] == 0;
    }
}
