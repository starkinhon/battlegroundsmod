// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.npc.UniverseNpc;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// B, the Arsenal: the shadows a Jinwoo has out, calling them and sending them back.
public final class Sombras {
    // the eight of the anime, by id, strongest last
    public static final List<String> NAMED = List.of("igris", "beru", "tank", "iron", "tusk", "kaisel", "greed", "bellion");
    // From which tier on each of the eight answers a player, in NAMED's order: one a tier, from 7 to 0, nobody before that
    // (Stark 2026-12-25). Mobs have them all.
    private static final int[] FROM = {7, 1, 5, 6, 4, 3, 2, 0};
    private static final String TAG = "jinwoo_sombra";
    // how long a beaten one rests before it can come out again: 300 s for the eight and the souls; of the soldiers (and of the
    // mages) one gets back up every 30 s (Stark 2026-12-25)
    private static final int REST = 6000, REFILL = 600;
    // what a mob has of each, without an arsenal of its own
    public static final int MOB_SOLDIERS = 24, MOB_MAGES = 8;
    private static final int COST_SUB = 4, COST_DIVINE = 8;
    // Of the souls he took, how much fits in the field at once: three SubAlmas, or one divine. Everything asks here.
    public static final int SOULS = 3;

    public static int room(boolean divine) {
        return divine ? SOULS : 1;
    }


    static final class Out {
        LivingEntity body, lord;
        // -1..-8 one of the eight, over 0 a soul of his, 0 the troop
        int uid, cost, age, slot;
        String type = "";
        // called by the V: it asks for no stamina and goes when it ends
        boolean free;
        // already out when the domain opened: free meanwhile
        boolean lent;
        // one of the soldiers that fill his domain: not from his arsenal, and gone with it
        boolean legion;
        // when the clients were last told its powers are being used
        long calm;
    }

    private record Plan(List<String> named, int soldiers, int mages) {
    }

    private record Foe(LivingEntity e, long time) {
    }

    private static final Map<UUID, Out> FIELD = new LinkedHashMap<>();
    private static final Map<UUID, Plan> PLANS = new HashMap<>();
    private static final Map<UUID, Foe> FOES = new HashMap<>();
    // the rests of a mob; a player's are saved with his arsenal
    private static final Map<UUID, CompoundTag> RESTS = new HashMap<>();
    private static final java.util.Set<UUID> TOLD = new java.util.HashSet<>();
    private static final Map<UUID, Long> STRUCK = new HashMap<>();

    // How a Jinwoo has been moving: which way, and how fast (blocks a tick). And who threatens him or his, looked up now and then.
    private static final class Gait {
        Vec3 last, dir;
        double speed;
        long seen = -99;
        List<LivingEntity> threats = List.of();
    }

    private static final Map<UUID, Gait> GAITS = new HashMap<>();

    private Sombras() {
    }

    static void register(IEventBus bus) {
        bus.addListener((LivingIncomingDamageEvent e) -> {
            if (!FIELD.isEmpty() && e.getSource().getEntity() instanceof LivingEntity by && by != e.getEntity() && ours(by, e.getEntity())) {
                e.setCanceled(true);
            } else if (!FIELD.isEmpty() && Jinwoo.is(e.getEntity()) && Cerco.guard(e.getEntity(), e.getSource(), e.getAmount())) {
                e.setCanceled(true);
            } else if (!FIELD.isEmpty() && e.getSource().getEntity() instanceof SoulBoss b && ownerOf(b) != null) {
                e.setAmount(e.getAmount() * Dominio.might(ownerOf(b)));
            }
        });
        bus.addListener((LivingDamageEvent.Post e) -> {
            if (e.getSource().getEntity() instanceof LivingEntity by && by != e.getEntity() && !ours(by, e.getEntity())) {
                if (!FIELD.isEmpty()) {
                    LivingEntity his = ownerOf(e.getEntity());
                    if (his != null || Jinwoo.is(e.getEntity())) {
                        Cerco.hit(his != null ? his : e.getEntity(), ownerOf(by) != null ? ownerOf(by) : by, his == null);
                    }
                }
                if (Jinwoo.is(by)) {
                    Cerco.landed(by);
                    FOES.put(by.getUUID(), new Foe(e.getEntity(), by.level().getGameTime()));
                } else if (Jinwoo.is(e.getEntity())) {
                    // whoever came at him first, until that one is gone or long quiet
                    long now = by.level().getGameTime();
                    FOES.compute(e.getEntity().getUUID(), (k, f) -> f == null || f.e == by || !f.e.isAlive() || f.e.level() != by.level() || now - f.time > 200 ? new Foe(by, now) : f);
                }
            }
        });
        bus.addListener((LivingChangeTargetEvent e) -> {
            if (!FIELD.isEmpty() && e.getNewAboutToBeSetTarget() != null && ours(e.getEntity(), e.getNewAboutToBeSetTarget())) {
                e.setCanceled(true);
            }
        });
        // a soul of his never dies: it goes back
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, (LivingDeathEvent e) -> {
            if (FIELD.containsKey(e.getEntity().getUUID())) {
                e.setCanceled(true);
                e.getEntity().setHealth(1);
                beaten(e.getEntity());
            } else if (!FIELD.isEmpty() && Jinwoo.is(e.getEntity())) {
                recall(e.getEntity());
            }
        });
        bus.addListener((EntityJoinLevelEvent e) -> {
            if (!e.getLevel().isClientSide() && e.getEntity().getPersistentData().getBoolean(TAG) && !FIELD.containsKey(e.getEntity().getUUID())) {
                e.setCanceled(true);
            }
        });
        bus.addListener((ServerTickEvent.Post e) -> tick());
        // off Kaisel's back, however high up
        bus.addListener((net.neoforged.neoforge.event.entity.living.LivingFallEvent e) -> {
            Long until = e.getEntity().level().isClientSide() ? null : LANDS.remove(e.getEntity().getUUID());
            if (until != null && e.getEntity().level().getGameTime() < until) {
                e.setCanceled(true);
            }
        });
    }

    // ---------- whose is it ----------

    public static LivingEntity ownerOf(Entity e) {
        Out o = e == null || FIELD.isEmpty() ? null : FIELD.get(e.getUUID());
        return o == null ? null : o.lord;
    }

    // Whether the code running now is a shadow's: what it does never shakes anybody's screen.
    public static boolean acting() {
        return !FIELD.isEmpty() && ownerOf(com.starkinhon.battlegroundsmod.combat.Tasks.owner()) != null;
    }

    // A soul he took is using its powers (called every tick while a move of its lasts): the effects of the other characters
    // shake the screen by themselves on the client, so the client is told to hold them.
    public static void calm(Entity e) {
        Out o = e == null || FIELD.isEmpty() ? null : FIELD.get(e.getUUID());
        if (o != null && o.body instanceof SoulBoss && e.level() instanceof ServerLevel level && level.getGameTime() - o.calm >= 10) {
            o.calm = level.getGameTime();
            JwNet.send(level, JwNet.CALM, e.getId(), e.position(), 60);
        }
    }

    // Both on the same Jinwoo's side: he and a shadow of his, or two of them.
    public static boolean ours(Entity a, Entity b) {
        if (FIELD.isEmpty() || a == null || b == null) {
            return false;
        }
        LivingEntity x = ownerOf(a), y = ownerOf(b);
        UUID p = x != null ? x.getUUID() : a.getUUID(), q = y != null ? y.getUUID() : b.getUUID();
        return (x != null || y != null) && p.equals(q);
    }

    // The shadows of this caster alive in the field.
    public static List<LivingEntity> of(LivingEntity caster) {
        List<LivingEntity> out = new ArrayList<>();
        for (Out o : FIELD.values()) {
            if (o.lord == caster && !o.legion && o.body.isAlive()) {
                out.add(o.body);
            }
        }
        return out;
    }

    // Those and the soldiers that fill his domain.
    static List<LivingEntity> all(LivingEntity caster) {
        List<LivingEntity> out = new ArrayList<>();
        for (Out o : FIELD.values()) {
            if (o.lord == caster && o.body.isAlive()) {
                out.add(o.body);
            }
        }
        return out;
    }

    // ---------- the fight ----------

    // How hard each one hits: the more of them there are, the less each blow is worth; the purple domain adds half.
    static float might(LivingEntity lord) {
        int c = 0;
        for (Out o : FIELD.values()) {
            c += o.lord == lord ? o.cost : 0;
        }
        return Dominio.might(lord) / (1 + c / 25f);
    }

    // The eight go in one at a time (Cerco): only the troop and the souls out make their blows worth less.
    static float alone(LivingEntity lord) {
        int c = 0;
        for (Out o : FIELD.values()) {
            c += o.lord == lord && (o.uid >= 0) ? o.cost : 0;
        }
        return Dominio.might(lord) / (1 + c / 25f);
    }

    // Their big moves come one at a time, not all at once.
    static boolean mayStrike(LivingEntity lord) {
        long now = lord.level().getGameTime();
        if (now - STRUCK.getOrDefault(lord.getUUID(), 0L) < 24) {
            return false;
        }
        STRUCK.put(lord.getUUID(), now);
        return true;
    }

    static List<LivingEntity> around(LivingEntity lord, ServerLevel level, LivingEntity t, double r, int most) {
        List<LivingEntity> out = new ArrayList<>(List.of(t));
        for (LivingEntity e : Combat.inRadius(level, t.position(), r, lord)) {
            if (out.size() < most && e != t && Cena.ok(lord).test(e) && worth(lord, e)) {
                out.add(e);
            }
        }
        return out;
    }

    // Somebody they go for on their own: who came at him, or a monster; never a passer-by.
    static boolean worth(LivingEntity lord, LivingEntity e) {
        Foe f = FOES.get(lord.getUUID());
        return f != null && f.e == e || e instanceof Mob m && (m.getTarget() == lord || ownerOf(m.getTarget()) == lord || m instanceof Enemy && !(m instanceof SoulBoss));
    }

    // Whoever isn't a peaceful passer-by: what goes for people by itself (the loose daggers, the legion of the domain) goes for these.
    static boolean enemy(LivingEntity lord, LivingEntity e) {
        return worth(lord, e) || !(e instanceof AgeableMob || e instanceof WaterAnimal || e instanceof AmbientCreature || e instanceof AbstractGolem || e instanceof NeutralMob
                || e instanceof UniverseNpc);
    }

    static boolean foe(LivingEntity lord, LivingEntity e, double reach) {
        return e != null && e.isAlive() && !e.isRemoved() && e.level() == lord.level() && e.distanceTo(lord) < reach && Cena.ok(lord).test(e)
                && !(e instanceof Player p && (p.isCreative() || p.isSpectator())) && !com.starkinhon.battlegroundsmod.challenge.ArenaParty.friendly(lord, e);
    }

    // Who he is fighting himself.
    static LivingEntity main(LivingEntity lord) {
        if (lord instanceof Mob m) {
            return foe(lord, m.getTarget(), 64) ? m.getTarget() : null;
        }
        Foe f = FOES.get(lord.getUUID());
        return f != null && lord.level().getGameTime() - f.time < 400 && foe(lord, f.e, 56) ? f.e : null;
    }

    // Who a shadow goes after now (null: nobody, it stays by him).
    static LivingEntity pick(LivingEntity lord, Mob shadow) {
        LivingEntity main = main(lord);
        if (lord instanceof Mob) {
            return main;
        }
        if (main != null && shadow.getId() % 3 != 0) {
            return main;
        }
        LivingEntity now = shadow.getTarget();
        if (now != null && foe(lord, now, 32) && worth(lord, now)) {
            return now;
        }
        LivingEntity best = main;
        double d = Double.MAX_VALUE;
        LivingEntity by = shadow.getLastHurtByMob();
        if (main == null && by != null && shadow.tickCount - shadow.getLastHurtByMobTimestamp() < 200 && foe(lord, by, 72)) {
            return by;
        }
        for (LivingEntity m : threats(lord)) {
            if (!m.isAlive()) {
                continue;
            }
            double q = m.distanceToSqr(shadow);
            if (q < d) {
                d = q;
                best = m;
            }
        }
        return best;
    }

    static List<LivingEntity> threats(LivingEntity lord) {
        Gait g = GAITS.computeIfAbsent(lord.getUUID(), k -> new Gait());
        long now = lord.level().getGameTime();
        if (Math.abs(now - g.seen) >= 5) {
            g.seen = now;
            g.threats = List.copyOf(lord.level().getEntitiesOfClass(Mob.class, lord.getBoundingBox().inflate(18), m -> !(m instanceof SombraEntity) && foe(lord, m, 24) && worth(lord, m)));
        }
        return g.threats;
    }

    private static final Map<UUID, Long> LANDS = new HashMap<>(), TRAMPLED = new HashMap<>();

    static void lands(Entity rider) {
        LANDS.put(rider.getUUID(), rider.level().getGameTime() + 400);
        rider.fallDistance = 0;
    }

    // Whether Tank's run may hit it now: once in so many ticks.
    static boolean trampled(LivingEntity e, int every) {
        long now = e.level().getGameTime();
        TRAMPLED.values().removeIf(t -> t < now);
        return TRAMPLED.putIfAbsent(e.getUUID(), now + every) == null;
    }

    // ---------- with nobody to fight ----------

    // Whether his shadows walk along with him, or stay where they are (the Arsenal's window; Stark 2026-12-25).
    static boolean follows(LivingEntity lord) {
        return !(lord instanceof Player) || Arsenal.of(lord).getBoolean("seguir");
    }

    private static void moved(LivingEntity lord) {
        Gait g = GAITS.computeIfAbsent(lord.getUUID(), k -> new Gait());
        Vec3 p = lord.position(), d = g.last == null ? Vec3.ZERO : p.subtract(g.last).multiply(1, 0, 1);
        double v = d.length();
        g.last = p;
        if (v > 4) {
            return;
        }
        g.speed += (v - g.speed) * .15;
        if (g.dir == null) {
            g.dir = Combat.flatLook(lord);
        }
        if (v > .06) {
            Vec3 q = g.dir.scale(.85).add(d.scale(.15 / v));
            g.dir = q.lengthSqr() < 1e-3 ? d.scale(1 / v) : q.normalize();
        }
    }

    // A calm step, never faster than he goes himself (blocks a tick).
    static double pace(LivingEntity lord) {
        Gait g = GAITS.get(lord.getUUID());
        return Mth.clamp(g == null ? 0 : g.speed * .95, .14, .6);
    }

    // What a mob's speed has to be for it to really go this fast.
    static double speedFor(double pace) {
        return Math.sqrt(pace * .454);
    }

    static boolean walking(LivingEntity lord) {
        Gait g = GAITS.get(lord.getUUID());
        return g != null && g.speed > .05;
    }

    // Its place behind him as he goes: it only turns with where he walks, not with where he looks.
    static Vec3 behind(LivingEntity lord, int slot, SombraEntity.Kind kind) {
        Gait g = GAITS.get(lord.getUUID());
        return place(lord, slot, kind, g == null || g.dir == null ? Combat.flatLook(lord) : g.dir);
    }

    // Whoever a shadow hits turns on it; a soul with a mind of its own, now and then.
    static void distract(LivingEntity shadow, LivingEntity hit) {
        if (hit instanceof Mob mob && mob.isAlive() && (!(mob instanceof SoulBoss) || SubCommon.RANDOM.nextInt(4) == 0)) {
            mob.setLastHurtByMob(shadow);
            mob.setTarget(shadow);
        }
    }

    // Where each one stands by him with nobody to fight.
    static Vec3 place(LivingEntity lord, int slot, SombraEntity.Kind kind) {
        return place(lord, slot, kind, Combat.flatLook(lord));
    }

    private static Vec3 place(LivingEntity lord, int slot, SombraEntity.Kind kind, Vec3 d) {
        double f, s;
        if (kind.named()) {
            double[][] at = {{-2.4, 2.6}, {-2.4, -2.6}, {-4.8, 5.4}, {-4.8, -5.4}, {-5.6, 1.9}, {-10, 0}, {-5.6, -1.9}, {-8, 3.6}};
            f = at[kind.ordinal()][0];
            s = at[kind.ordinal()][1];
        } else {
            int row = slot / 8, i = slot % 8;
            f = -(kind == SombraEntity.Kind.MAGO ? 9 : 7) - row * 1.9;
            s = (i / 2 * 1.7 + .85) * (i % 2 == 0 ? 1 : -1);
        }
        Vec3 p = lord.position().add(d.x * f - d.z * s, 0, d.z * f + d.x * s);
        double g = Terreno.floor(lord.level(), p.x, p.y, p.z);
        return Double.isNaN(g) || Math.abs(g - p.y) > 6 ? lord.position() : new Vec3(p.x, g, p.z);
    }

    // ---------- calling them ----------

    public static int from(int named) {
        return FROM[named];
    }

    // whether a kind of soul is a divine one
    private static final Map<String, Boolean> DIVINE = new HashMap<>();

    private static boolean divine(ServerLevel level, String type) {
        return DIVINE.computeIfAbsent(type, t -> {
            var e = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.tryParse(t)).orElse(null);
            return e != null && e.create(level) instanceof SoulBoss b && b.isBoss();
        });
    }

    // How much of the room for souls a player has left. Mobs: all of it, always.
    private static int room(LivingEntity lord) {
        int n = SOULS;
        for (Out o : FIELD.values()) {
            n -= lord instanceof Player && o.lord == lord && o.uid > 0 ? room(o.cost == COST_DIVINE) : 0;
        }
        return n;
    }

    // Of these souls of his, in this order, the ones that can come out now: not out, not resting, and fitting in the field.
    static List<Integer> fitting(LivingEntity lord, ServerLevel level, List<Integer> souls) {
        List<Integer> in = new ArrayList<>();
        int room = room(lord);
        for (int uid : souls) {
            CompoundTag a = Arsenal.soul(Arsenal.of(lord), uid);
            if (a == null || in.contains(uid) || out(lord, uid) != null || resting(lord, uid) > 0) {
                continue;
            }
            int n = room(divine(level, a.getString("t")));
            if (n <= room) {
                room -= n;
                in.add(uid);
            }
        }
        return in;
    }

    // Whether the field is what keeps any of these from coming.
    static boolean crowded(LivingEntity lord, ServerLevel level, List<Integer> souls) {
        List<Integer> in = fitting(lord, level, souls);
        return souls.stream().anyMatch(u -> Arsenal.soul(Arsenal.of(lord), u) != null && !in.contains(u) && out(lord, u) == null && resting(lord, u) <= 0);
    }

    // Of these (bits), the ones a player's tier already gives him.
    static int allowed(LivingEntity lord, int mask) {
        if (lord instanceof Player) {
            for (int i = 0; i < FROM.length; i++) {
                mask &= Tiers.of(lord) <= FROM[i] ? -1 : ~(1 << i);
            }
        }
        return mask;
    }

    // Who is beaten: {volta: {uid: the game time it is back}, cs, cm: soldiers and mages down, ps, pm: when the next one is up}.
    private static CompoundTag rests(LivingEntity lord) {
        return lord instanceof Player ? Arsenal.of(lord) : RESTS.computeIfAbsent(lord.getUUID(), k -> new CompoundTag());
    }

    // Ticks left.
    private static int resting(LivingEntity lord, int uid) {
        return (int) Math.clamp(rests(lord).getCompound("volta").getLong("" + uid) - lord.level().getGameTime(), 0, REST);
    }

    private static void rest(LivingEntity lord, int uid) {
        CompoundTag t = rests(lord), v = t.getCompound("volta");
        long now = lord.level().getGameTime();
        // the ones already back, and those he let go of, leave no trace
        for (String k : List.copyOf(v.getAllKeys())) {
            if (v.getLong(k) <= now) {
                v.remove(k);
            }
        }
        v.putLong("" + uid, now + REST);
        t.put("volta", v);
    }

    private static String letter(SombraEntity.Kind k) {
        return k == SombraEntity.Kind.MAGO ? "m" : "s";
    }

    // How many of the troop are down now, those whose turn came already up.
    private static int down(LivingEntity lord, SombraEntity.Kind k) {
        CompoundTag t = rests(lord);
        String l = letter(k);
        int n = Math.min(t.getInt("c" + l), has(lord, k));
        long now = lord.level().getGameTime(), next = Math.min(t.getLong("p" + l), now + REFILL);
        if (n > 0 && now >= next) {
            long up = 1 + (now - next) / REFILL;
            n = (int) Math.max(0, n - up);
            next += up * REFILL;
        }
        if (n != t.getInt("c" + l) || next != t.getLong("p" + l)) {
            t.putInt("c" + l, n);
            t.putLong("p" + l, next);
        }
        return n;
    }

    private static void fall(LivingEntity lord, SombraEntity.Kind k) {
        CompoundTag t = rests(lord);
        int n = down(lord, k);
        if (n == 0) {
            t.putLong("p" + letter(k), lord.level().getGameTime() + REFILL);
        }
        t.putInt("c" + letter(k), n + 1);
    }

    // Ticks until the next one of the troop is up. 0: none is down.
    private static int refill(LivingEntity lord, SombraEntity.Kind k) {
        return down(lord, k) == 0 ? 0 : (int) Math.max(1, rests(lord).getLong("p" + letter(k)) - lord.level().getGameTime());
    }

    private static int has(LivingEntity lord, SombraEntity.Kind k) {
        return lord instanceof Player ? Arsenal.of(lord).getInt(letter(k)) : k == SombraEntity.Kind.MAGO ? MOB_MAGES : MOB_SOLDIERS;
    }

    // Of the troop, how many he can call now.
    private static int ready(LivingEntity lord, SombraEntity.Kind k) {
        return Math.max(0, has(lord, k) - down(lord, k) - troop(lord, k));
    }

    // Of what he asked for, the ticks until the first one that rests can come. 0: nobody he asked for is resting.
    static int wait(LivingEntity lord, int mask, int soldiers, int mages, List<Integer> souls) {
        List<Integer> all = new ArrayList<>();
        for (SombraEntity.Kind k : SombraEntity.kinds(mask)) {
            all.add(resting(lord, -1 - k.ordinal()));
        }
        souls.forEach(u -> all.add(resting(lord, u)));
        all.add(soldiers > 0 ? refill(lord, SombraEntity.Kind.SOLDADO) : 0);
        all.add(mages > 0 ? refill(lord, SombraEntity.Kind.MAGO) : 0);
        return all.stream().mapToInt(i -> i).filter(i -> i > 0).min().orElse(0);
    }

    // How many of his are resting.
    static int tired(LivingEntity lord) {
        int n = down(lord, SombraEntity.Kind.SOLDADO) + down(lord, SombraEntity.Kind.MAGO);
        for (int i = 1; i <= NAMED.size(); i++) {
            n += resting(lord, -i) > 0 ? 1 : 0;
        }
        if (lord instanceof Player) {
            for (Object a : Arsenal.souls(Arsenal.of(lord))) {
                n += resting(lord, ((CompoundTag) a).getInt("u")) > 0 ? 1 : 0;
            }
        }
        return n;
    }

    // 4:59
    public static String clock(int ticks) {
        int s = (Math.max(0, ticks) + 19) / 20;
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    private static Out out(LivingEntity lord, int uid) {
        for (Out o : FIELD.values()) {
            if (o.lord == lord && o.uid == uid && uid != 0) {
                return o;
            }
        }
        return null;
    }

    private static int troop(LivingEntity lord, SombraEntity.Kind k) {
        int n = 0;
        for (Out o : FIELD.values()) {
            n += o.lord == lord && !o.legion && o.body instanceof SombraEntity s && s.kind() == k ? 1 : 0;
        }
        return n;
    }

    static Out add(LivingEntity lord, LivingEntity body, int uid, int cost, String type, boolean free) {
        Out o = new Out();
        o.body = body;
        o.lord = lord;
        o.uid = uid;
        o.cost = cost;
        o.type = type;
        o.free = free;
        FIELD.put(body.getUUID(), o);
        return o;
    }

    // One of the eight, a soldier or a mage comes out of the ground.
    static SombraEntity rise(LivingEntity lord, ServerLevel level, SombraEntity.Kind k, Vec3 at, float yRot, int slot, int uid, boolean free) {
        return rise(lord, level, k, at, yRot, slot, uid, free, k.named() ? UP[k.ordinal()] : 2.3);
    }

    private static SombraEntity rise(LivingEntity lord, ServerLevel level, SombraEntity.Kind k, Vec3 at, float yRot, int slot, int uid, boolean free, double up) {
        SombraEntity s = ModEntities.SOMBRA.get().create(level);
        if (s == null) {
            return null;
        }
        Roteiro surge = k.named() ? Roteiro.get(k.id() + "_surge") : null;
        s.moveTo(at.x, at.y, at.z, yRot, 0);
        s.yBodyRot = s.yHeadRot = yRot;
        s.be(k, lord, (int) (up * 20), slot);
        named(lord, s, uid);
        add(lord, s, uid, k.cost, k.id(), free);
        level.addFreshEntity(s);
        Freeze.hold(s, (int) (up * 20));
        if (surge != null) {
            Cena c = new Cena(lord, level, surge.name);
            c.body = s;
            Roteiro.Path a = surge.paths.get(k.name());
            float yaw = (float) Math.toRadians(-yRot);
            c.on(at, yaw);
            Vec3 d = a == null ? Vec3.ZERO : c.turn(a.get(0, 0), 0, a.get(2, 0));
            JwNet.play(level, s, surge.name, at.subtract(d.x, 0, d.z), yaw - (a == null ? 0 : a.get(3, 0)), 0, SKIP, JwNet.SHADOW, 0, up + SKIP, List.of());
        }
        return s;
    }

    // What is heard as it comes out, from the ground opening to it on its feet. The troop: one now and then, whoever they are.
    // Each of the eight has its own, made over UP. The more of them in one call, the lower each one is.
    private static void entrance(LivingEntity lord, ServerLevel level, SombraEntity.Kind k, SombraEntity s, int of) {
        if (s == null) {
            return;
        }
        if (k.named()) {
            MoveSound.loose(level, s.position(), SombraEntity.voice(k, "surge"), (float) Math.max(.4, 1 / Math.sqrt(of)), 1);
        } else if (MoveSound.paced(level, lord, "jwsurge", 9)) {
            MoveSound.loose(level, s.position(), ModSounds.JINWOO_SURGE, of > 30 ? .55f : .8f, MoveSound.vary());
        }
    }

    // seconds until each of the eight is up and its own
    private static final double[] UP = {4.9, 4.9, 5.3, 4.9, 5.4, 5.5, 5, 5.5};
    // the recording's first moments, when nothing is out yet
    private static final double SKIP = .9;

    private static void named(LivingEntity lord, LivingEntity body, int uid) {
        String n = "";
        if (lord instanceof Player && uid != 0) {
            CompoundTag t = Arsenal.of(lord);
            n = uid < 0 ? t.getCompound("nomes").getString(NAMED.get(-uid - 1)) : Arsenal.soul(t, uid) == null ? "" : Arsenal.soul(t, uid).getString("n");
        }
        body.setCustomName(!n.isEmpty() ? Component.literal(n) : uid < 0 ? Component.translatable("jinwoo.soulsbattlegrounds." + NAMED.get(-uid - 1)) : null);
        body.setCustomNameVisible(uid != 0);
    }

    static void renamed(LivingEntity lord) {
        for (Out o : FIELD.values()) {
            if (o.lord == lord && o.uid != 0) {
                named(lord, o.body, o.uid);
            }
        }
    }

    // One of the souls he took, as who it was, with its own powers. Null: no room left for it in the field.
    static LivingEntity soul(LivingEntity lord, ServerLevel level, CompoundTag a, Vec3 at, float yRot, boolean free) {
        var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.tryParse(a.getString("t"))).orElse(null);
        if (type == null || !(type.create(level) instanceof SoulBoss b) || room(b.isBoss()) > room(lord)) {
            return null;
        }
        b.moveTo(at.x, at.y, at.z, yRot, 0);
        b.finalizeSpawn(level, level.getCurrentDifficultyAt(b.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
        b.puppetOf(lord);
        b.getPersistentData().putBoolean(TAG, true);
        named(lord, b, a.getInt("u"));
        add(lord, b, a.getInt("u"), b.isBoss() ? COST_DIVINE : COST_SUB, a.getString("t"), free);
        level.addFreshEntity(b);
        Freeze.hold(b, 62);
        JwNet.send(level, JwNet.SHADE, b.getId(), at, lord.getId(), 1);
        return b;
    }

    // Everything asked for comes out: the eight (bits), so many of the troop, souls by number. How many came.
    static int summon(LivingEntity lord, ServerLevel level, int mask, int soldiers, int mages, List<Integer> souls, boolean free) {
        CompoundTag t = lord instanceof Player ? Arsenal.of(lord) : null;
        soldiers = Math.clamp(soldiers, 0, ready(lord, SombraEntity.Kind.SOLDADO));
        mages = Math.clamp(mages, 0, ready(lord, SombraEntity.Kind.MAGO));
        List<Runnable> all = new ArrayList<>();
        boolean many = Integer.bitCount(mask & 255) + soldiers + mages + souls.size() > 30;
        double L = Math.min(27, 10 + (soldiers + mages) * .22);
        List<Vec3> cape = many ? cape(lord, L, soldiers + mages) : List.of();
        float yRot = lord.getYRot();
        for (SombraEntity.Kind k : SombraEntity.kinds(mask)) {
            int uid = -1 - k.ordinal();
            if (out(lord, uid) == null && resting(lord, uid) <= 0) {
                Vec3 p = place(lord, 0, k);
                int named = Integer.bitCount(mask & 255);
                all.add(() -> entrance(lord, level, k, rise(lord, level, k, p, yRot, k.ordinal(), uid, free), named));
            }
        }
        if (t != null) {
            for (int uid : fitting(lord, level, souls)) {
                CompoundTag a = Arsenal.soul(t, uid);
                int i = all.size();
                Vec3 d = Combat.flatLook(lord), p = SubCommon.ground(level, lord.position().add(d.scale(-3.4)).add(-d.z * ((i % 5) - 2) * 2.4, .5, d.x * ((i % 5) - 2) * 2.4));
                all.add(() -> {
                    if (soul(lord, level, a, p, yRot, free) != null && MoveSound.paced(level, lord, "jwsurge", 9)) {
                        MoveSound.loose(level, p, ModSounds.JINWOO_EXTRAI_LEVANTA, .8f, MoveSound.vary());
                    }
                });
            }
        }
        int s0 = troop(lord, SombraEntity.Kind.SOLDADO), m0 = troop(lord, SombraEntity.Kind.MAGO);
        for (int i = 0; i < soldiers; i++) {
            int slot = s0 + i;
            Vec3 p = i < cape.size() ? cape.get(i) : place(lord, slot, SombraEntity.Kind.SOLDADO);
            all.add(() -> entrance(lord, level, SombraEntity.Kind.SOLDADO, rise(lord, level, SombraEntity.Kind.SOLDADO, p, yRot, slot, 0, free), many ? 31 : 1));
        }
        int rows = (s0 + soldiers + 7) / 8;
        for (int i = 0; i < mages; i++) {
            int slot = m0 + i + rows * 8;
            Vec3 p = soldiers + i < cape.size() ? cape.get(soldiers + i) : place(lord, slot, SombraEntity.Kind.MAGO);
            all.add(() -> entrance(lord, level, SombraEntity.Kind.MAGO, rise(lord, level, SombraEntity.Kind.MAGO, p, yRot, slot, 0, free), many ? 31 : 1));
        }
        boolean cloak = many && !free;
        if (cloak) {
            JwNet.send(level, JwNet.CLOAK, lord.getId(), lord.position(), JwNet.yaw(Combat.flatLook(lord).scale(-1)), L, 8.5);
        }
        if (cloak) {
            MoveSound.loose(level, lord.position(), ModSounds.JINWOO_CAPA);
        }
        for (int i = 0; i < all.size(); i++) {
            Tasks.later(cloak ? 44 + i * 74 / all.size() : 1 + (int) Math.min(i * (all.size() > 14 ? .8 : 3), 26), all.get(i));
        }
        return all.size();
    }

    // where the eight stand in his domain: ahead of him, to the side (client/fx/jw/JwDominio leaves them room)
    static final double[][] STAND = {{-1.5, 3.1}, {-1.5, -3.1}, {-4.8, 10.6}, {-3.2, 6.6}, {-4.8, -10.6}, {-12.2, 0}, {-3.2, -6.5}, {-6.6, 0}};

    // The Monarch's Domain: every shadow he has that is not resting, each one's head out as the ground turns to shadow under it, then all together
    // on their feet. None of them costs him anything while it stands.
    static void army(LivingEntity lord, ServerLevel level, Vec3 at, boolean legion) {
        CompoundTag t = lord instanceof Player ? Arsenal.of(lord) : null;
        Vec3 d = Combat.flatLook(lord);
        float yRot = lord.getYRot();
        for (Out o : FIELD.values()) {
            if (o.lord == lord && !o.free) {
                o.free = o.lent = true;
            }
        }
        for (SombraEntity.Kind k : SombraEntity.kinds(allowed(lord, 255))) {
            int uid = -1 - k.ordinal();
            if (out(lord, uid) == null && resting(lord, uid) <= 0) {
                double[] s = STAND[k.ordinal()];
                Vec3 p = stand(level, at, d, s[0], s[1]);
                double r = Math.hypot(s[0], s[1]), up = UP[k.ordinal()];
                // up when the troop is
                rising(lord, at, Math.max(Dominio.reaches(r) + .3, Dominio.STAND + 2.2 - up + k.ordinal() * .13), () -> rise(lord, level, k, p, yRot, k.ordinal(), uid, true));
            }
        }
        int i = 0;
        if (t != null) {
            // a divine one first, if he has one that can come
            List<CompoundTag> his = new ArrayList<>();
            Arsenal.souls(t).forEach(q -> his.add((CompoundTag) q));
            his.sort(java.util.Comparator.comparing(a -> !divine(level, a.getString("t"))));
            for (int uid : fitting(lord, level, his.stream().map(a -> a.getInt("u")).toList())) {
                CompoundTag a = Arsenal.soul(t, uid);
                double an = i * 2.4, r = 5.5 + 1.15 * Math.sqrt(i) * 1.6;
                Vec3 p = stand(level, at, d, Math.cos(an) * r + 2, Math.sin(an) * r);
                rising(lord, at, Dominio.STAND - .8 + (i % 9) * .1, () -> soul(lord, level, a, p, yRot, true));
                i++;
            }
        }
        int s0 = troop(lord, SombraEntity.Kind.SOLDADO), m0 = troop(lord, SombraEntity.Kind.MAGO);
        int men = ready(lord, SombraEntity.Kind.SOLDADO), mages = ready(lord, SombraEntity.Kind.MAGO), n = men + mages;
        List<Vec3> taken = new ArrayList<>();
        for (int j = 0; j < n; j++) {
            boolean mage = j >= men;
            // in front of him and around, near enough to count
            double an = j * 2.39996, r = 8 + 13 * Math.sqrt((j + .5) / Math.max(20, n));
            Vec3 p = stand(level, at, d, Math.cos(an) * r, Math.sin(an) * r);
            double from = Dominio.reaches(r) + .3 + SubCommon.RANDOM.nextDouble() * .75, up = Dominio.STAND + r * .022 + SubCommon.RANDOM.nextDouble() * .3 + 1.9;
            int slot = (mage ? m0 : s0) + j;
            taken.add(p);
            rising(lord, at, from, () -> rise(lord, level, mage ? SombraEntity.Kind.MAGO : SombraEntity.Kind.SOLDADO, p, yRot, slot, 0, true, up - from));
        }
        if (legion) {
            legion(lord, level, at, d, yRot, taken);
        }
    }

    // Everyone else in the circle: as many as fit, in ranks, leaving room for the ones he calls by name. Each one is really there:
    // it can be hit and beaten, and fights whoever comes near (Stark 2026-12-25).
    private static void legion(LivingEntity lord, ServerLevel level, Vec3 at, Vec3 d, float yRot, List<Vec3> taken) {
        int row = 0;
        for (double f = -36; f <= 36; f += 3) {
            row++;
            for (double q = -36; q <= 36; q += 3.3) {
                double a = f + Jinwoo.rr(-.45, .45), b = q + (row & 1) * 1.65 + Jinwoo.rr(-.45, .45), r = Math.hypot(a, b);
                if (r > Dominio.R - 3.2 || r < 5 || a > -1 && a < 15.5 && Math.abs(b) < 3.5) {
                    continue;
                }
                boolean room = true;
                for (int i = 0; i < STAND.length; i++) {
                    room &= Math.hypot(a - STAND[i][0], b - STAND[i][1]) > ROOM[i] * .62 + .6;
                }
                Vec3 p = at.add(d.x * a + d.z * b, 0, d.z * a - d.x * b);
                for (Vec3 t : taken) {
                    room &= !room || t.distanceToSqr(p) > 2.2;
                }
                double g = room ? Terreno.floor(level, p.x, p.y, p.z) : Double.NaN;
                if (Double.isNaN(g) || Math.abs(g - p.y) > 8) {
                    continue;
                }
                Vec3 spot = new Vec3(p.x, g, p.z);
                double from = Dominio.reaches(r) + .3 + SubCommon.RANDOM.nextDouble() * .75, up = Dominio.STAND + r * .022 + SubCommon.RANDOM.nextDouble() * .3 + 1.9;
                float yaw = yRot + (float) Jinwoo.rr(-6, 6);
                rising(lord, at, from, () -> {
                    if (Dominio.calls(lord, at)) {
                        SombraEntity s = rise(lord, level, SombraEntity.Kind.SOLDADO, spot, yaw, 0, 0, true, up - from);
                        if (s != null) {
                            s.guards(spot, spot.subtract(at), yaw);
                            Out o = FIELD.get(s.getUUID());
                            o.legion = true;
                            o.cost = 0;
                            o.type = "";
                        }
                    }
                });
            }
        }
    }

    // how much room each of the eight takes, in STAND's order
    private static final double[] ROOM = {2.6, 2.8, 4.4, 3.6, 4, 3.5, 3, 3};

    // The soldiers that fill his domain, alive and on their feet.
    static List<SombraEntity> legion(LivingEntity lord) {
        List<SombraEntity> out = new ArrayList<>();
        for (Out o : FIELD.values()) {
            if (o.legion && o.lord == lord && o.body instanceof SombraEntity s && s.isAlive() && !s.rising()) {
                out.add(s);
            }
        }
        return out;
    }

    private static void rising(LivingEntity lord, Vec3 at, double seconds, Runnable r) {
        Tasks.later((int) (seconds * 20), () -> {
            if (lord.isAlive() && Jinwoo.is(lord) && lord.position().distanceTo(at) < 200) {
                r.run();
            }
        });
    }

    private static Vec3 stand(ServerLevel level, Vec3 at, Vec3 d, double f, double s) {
        Vec3 p = at.add(d.x * f + d.z * s, 0, d.z * f - d.x * s);
        double g = Terreno.floor(level, p.x, p.y, p.z);
        return Double.isNaN(g) || Math.abs(g - p.y) > 8 ? at : new Vec3(p.x, g, p.z);
    }

    // The call is over: who came with it goes back; who was already out goes on costing.
    static void dismissed(LivingEntity lord) {
        for (Out o : FIELD.values()) {
            if (o.lord == lord && o.lent) {
                o.free = o.lent = false;
            }
        }
        back(lord, o -> o.free && !o.legion);
        legionBack(lord, lord.position());
    }

    // The soldiers that filled his domain, from the far ones in.
    static void legionBack(LivingEntity lord, Vec3 at) {
        for (Out o : FIELD.values()) {
            if (o.lord == lord && o.legion) {
                double r = Math.hypot(o.body.getX() - at.x, o.body.getZ() - at.z);
                Tasks.later(1 + (int) (Math.max(0, 1 - r / Dominio.R) * 26), () -> go(o));
            }
        }
    }

    // Places inside the cape, from its tip to its hem (client/fx/jw/JwCapa draws the same triangle).
    private static List<Vec3> cape(LivingEntity lord, double L, int n) {
        List<Vec3> out = new ArrayList<>();
        Vec3 d = Combat.flatLook(lord);
        double step = n > 40 ? 1.9 : 2.3;
        for (double a = 5; a < L * 1.5 && out.size() < n; a += step) {
            double h = L * .884 * Math.pow(Math.min(a, L) / L, 1.27) - .5;
            int m = (int) Math.max(1, h / step);
            for (int c = -m; c <= m && out.size() < n; c++) {
                double s = c * step + SubCommon.RANDOM.nextDouble() * .6 - .3;
                Vec3 p = lord.position().add(-d.x * a - d.z * s, 0, -d.z * a + d.x * s);
                double g = Terreno.floor(lord.level(), p.x, p.y, p.z);
                if (!Double.isNaN(g) && Math.abs(g - p.y) < 6) {
                    out.add(new Vec3(p.x, g, p.z));
                }
            }
        }
        return out;
    }

    // Calls exactly these: the eight by bits (NAMED's order), and the troop.
    public static int call(LivingEntity caster, ServerLevel level, int named, int soldiers, int mages) {
        return summon(caster, level, named, soldiers, mages, List.of(), false);
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        if (caster instanceof ServerPlayer p) {
            Arsenal.sync(p, true);
            return true;
        }
        if (!of(caster).isEmpty()) {
            return false;
        }
        Plan plan = PLANS.remove(caster.getUUID());
        int mask = 0, s = 6, m = 2;
        if (plan != null) {
            for (String n : plan.named) {
                mask |= NAMED.contains(n) ? 1 << NAMED.indexOf(n) : 0;
            }
            s = plan.soldiers;
            m = plan.mages;
        } else {
            for (int i = 0; i < 3; i++) {
                mask |= 1 << SubCommon.RANDOM.nextInt(8);
            }
        }
        // whoever rests gives the place to the next one standing
        for (SombraEntity.Kind k : SombraEntity.kinds(mask)) {
            if (resting(caster, -1 - k.ordinal()) > 0) {
                mask &= ~(1 << k.ordinal());
                for (int i = 0; i < NAMED.size(); i++) {
                    int at = (k.ordinal() + 1 + i) % NAMED.size();
                    if ((mask & 1 << at) == 0 && resting(caster, -1 - at) <= 0) {
                        mask |= 1 << at;
                        break;
                    }
                }
            }
        }
        if (mask == 0) {
            s = Math.max(s, 6);
            m = Math.max(m, 2);
        }
        Jinwoo.cooldown(caster, 7, 500);
        return summon(caster, level, mask, s, m, List.of(), false) > 0;
    }

    // Which ones the next B of a mob calls (ids of NAMED, and how many soldiers and mages). Without a plan: whatever
    // suits the fight. Mobs always have the whole arsenal, and their stamina is not drained.
    public static void plan(LivingEntity caster, List<String> named, int soldiers, int mages) {
        PLANS.put(caster.getUUID(), new Plan(List.copyOf(named), soldiers, mages));
    }

    // ---------- going back ----------

    private static void go(Out o) {
        go(o, 0);
    }

    // beaten: 2 when it fell in the fight, so that it goes down on its knees first (JwSombras.going); 0 when it is only sent back
    private static void go(Out o, int beaten) {
        if (FIELD.remove(o.body.getUUID()) == null) {
            return;
        }
        if (o.legion && o.body.level() instanceof ServerLevel level && !o.body.isRemoved()) {
            JwNet.send(level, JwNet.GOING, o.body.getId(), o.body.position(), o.lord.getId(), o.body.getBbHeight(), 1 + beaten);
            o.body.discard();
        } else if (o.body.level() instanceof ServerLevel level && !o.body.isRemoved()) {
            JwNet.send(level, JwNet.GOING, o.body.getId(), o.body.position(), o.lord.getId(), o.body.getBbHeight(), beaten);
            o.body.discard();
        }
    }

    public static String fight(LivingEntity lord) {
        return Cerco.report(lord);
    }

    // Sends them all back to him.
    public static void recall(LivingEntity caster) {
        back(caster, o -> true);
    }

    static void back(LivingEntity lord, Predicate<Out> which) {
        boolean any = false;
        for (Out o : List.copyOf(FIELD.values())) {
            if (o.lord == lord && which.test(o)) {
                go(o);
                any = true;
            }
        }
        if (any && lord.level() instanceof ServerLevel level) {
            MoveSound.loose(level, lord.position(), ModSounds.JINWOO_GUARDA);
        }
    }

    static void beaten(LivingEntity body) {
        Out o = FIELD.get(body.getUUID());
        if (o == null) {
            body.discard();
            return;
        }
        if (o.uid != 0) {
            rest(o.lord, o.uid);
            if (o.lord instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.jinwoo.voltou", body.getDisplayName(), REST / 1200), true);
            }
        } else if (!o.legion && body instanceof SombraEntity s) {
            fall(o.lord, s.kind());
        }
        if (!o.legion && o.lord instanceof ServerPlayer p && TOLD.add(p.getUUID())) {
            // his window, if it is open: once for all that fall together
            Tasks.later(3, () -> {
                TOLD.remove(p.getUUID());
                if (!p.hasDisconnected() && Jinwoo.is(p)) {
                    Arsenal.sync(p, false);
                }
            });
        }
        if (!o.legion || SubCommon.RANDOM.nextInt(4) == 0) {
            MoveSound.loose((ServerLevel) body.level(), body.position(), ModSounds.JINWOO_SOMBRA_CAI, o.legion ? .5f : 1, 1);
        }
        go(o, 2);
    }

    // ---------- each tick ----------

    private static void tick() {
        if (FIELD.isEmpty()) {
            return;
        }
        Map<LivingEntity, Integer> cost = new HashMap<>();
        java.util.Set<LivingEntity> lords = new java.util.HashSet<>();
        for (Out o : List.copyOf(FIELD.values())) {
            LivingEntity lord = o.lord, b = o.body;
            if (b.isRemoved() && b.getRemovalReason() != Entity.RemovalReason.UNLOADED_TO_CHUNK || !lord.isAlive() || lord.isRemoved() || !Jinwoo.is(lord) || b.level() != lord.level()) {
                go(o);
                continue;
            }
            if (lords.add(lord)) {
                moved(lord);
                Cerco.tick(lord);
            }
            if (!o.free) {
                cost.merge(lord, o.cost, Integer::sum);
            }
            o.age++;
            if (b instanceof SombraEntity s && (o.age + b.getId()) % 10 == 0 && !s.rising() && b.distanceTo(lord) > 72) {
                // asked from here: where nobody is near, it does not even tick
                s.home();
            }
            if (b instanceof SoulBoss boss) {
                if (o.age % 40 == 5) {
                    JwNet.send((ServerLevel) b.level(), JwNet.SHADE, b.getId(), b.position(), lord.getId(), 0);
                }
                if (o.age > 62 && o.age % 5 == 0) {
                    LivingEntity t = pick(lord, boss);
                    if (t != null && t != boss.getTarget()) {
                        boss.setTarget(t);
                    }
                    double d = b.distanceTo(lord);
                    boolean along = follows(lord);
                    if (t == null && d < (along ? 28 : 64)) {
                        // it walks with him, or stays: nothing of its own to do
                        if (along && d > (boss.getNavigation().isDone() ? 7 : 4)) {
                            boss.getNavigation().moveTo(lord, speedFor(pace(lord)) / Math.max(.05, boss.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)));
                        } else {
                            boss.getNavigation().stop();
                        }
                    } else if (d > (t == null && along ? 28 : 64)) {
                        Vec3 p = SubCommon.ground((ServerLevel) b.level(), lord.position().add(Combat.flatLook(lord).scale(-3)).add(0, .5, 0));
                        b.teleportTo(p.x, p.y, p.z);
                    }
                }
            }
        }
        cost.forEach((lord, c) -> {
            if (lord instanceof ServerPlayer p && Stamina.drains(p) && c > 0) {
                Stamina.tire(p, 5 * c / lasts(Tiers.of(p)), 0);
                if (Stamina.exhausted(p) || Stamina.get(p) <= Stamina.max(p) * .01) {
                    back(p, o -> !o.free);
                    p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.jinwoo.cansou"), true);
                }
            }
        });
    }

    // Seconds a full bar holds one soldier: 240 for a human, 33000 at Tier 0 (approved in the preview, Stark 2026-12-25).
    static double lasts(int tier) {
        return 240 * Math.pow(33000 / 240.0, (Tiers.HUMANO - tier) / (double) Tiers.HUMANO);
    }

    // Holding an army takes his breath: the bar does not fill by itself meanwhile (combat/Stamina.tick).
    public static boolean draining(LivingEntity e) {
        if (FIELD.isEmpty()) {
            return false;
        }
        for (Out o : FIELD.values()) {
            if (o.lord == e && !o.free) {
                return true;
            }
        }
        return false;
    }

    // What the window shows of the field.
    static void report(LivingEntity lord, CompoundTag t) {
        CompoundTag rest = new CompoundTag();
        List<Integer> out = new ArrayList<>();
        int cost = 0;
        for (Out o : FIELD.values()) {
            if (o.lord == lord) {
                cost += o.free ? 0 : o.cost;
                if (o.uid != 0) {
                    out.add(o.uid);
                }
            }
        }
        List<Integer> all = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            all.add(-i);
        }
        Arsenal.souls(t).forEach(a -> all.add(((CompoundTag) a).getInt("u")));
        for (int u : all) {
            if (resting(lord, u) > 0) {
                rest.putInt("" + u, resting(lord, u));
            }
        }
        t.putIntArray("fora", out);
        t.putInt("fs", troop(lord, SombraEntity.Kind.SOLDADO));
        t.putInt("fm", troop(lord, SombraEntity.Kind.MAGO));
        t.putInt("cs", down(lord, SombraEntity.Kind.SOLDADO));
        t.putInt("cm", down(lord, SombraEntity.Kind.MAGO));
        t.putInt("ps", refill(lord, SombraEntity.Kind.SOLDADO));
        t.putInt("pm", refill(lord, SombraEntity.Kind.MAGO));
        t.remove("volta");
        t.putInt("tier", Tiers.of(lord));
        t.putInt("custo", cost);
        t.putDouble("dura", lasts(Tiers.of(lord)));
        t.put("descansa", rest);
    }

    static void resetStatics() {
        FIELD.clear();
        PLANS.clear();
        FOES.clear();
        RESTS.clear();
        Cerco.clear();
        TOLD.clear();
        STRUCK.clear();
        GAITS.clear();
        LANDS.clear();
        TRAMPLED.clear();
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        PLANS.remove(caster.getUUID());
        FOES.remove(caster.getUUID());
        STRUCK.remove(caster.getUUID());
        GAITS.remove(caster.getUUID());
    }
}
