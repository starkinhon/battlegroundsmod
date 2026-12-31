// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.challenge;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.pain.PnNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.Meteoro;
import com.starkinhon.battlegroundsmod.skill.ChallengeSpec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The rules of one fight of the Gauntlet (Stark 2026-12-31): one villain against 3 to 5 SubAlmas of their own story, each fight
// made of what that villain did in it. It runs over an X1 (Match.luta): the X1 has the people, the bots, the arena and the lent
// souls, and this has the clock, the falls and the moves that belong to the fight and not to the soul.
//   Sukuna, in Shinjuku: no clock. With 3 of them near him he opens the Santuário. Who falls twice is out.
//   Bills: the sun over the Earth is the clock. When he raises his finger they have to hit him, or it grows.
//   Madara: a meteor from the start, held back by whoever stands under it; then the moon takes them into the dream one by one.
//   Pain, in the Leaf Village: he pushes everyone away and is without power for a moment after it; he pulls who runs.
public final class GauntletLuta {
    // vida: what the heroes' blows are worth on the villain; dano: what the villain's are worth on them (measured in fights of bots).
    public record Ev(String vilao, String arena, int segundos, float vida, float dano, List<String> herois) {
    }

    public static final Map<String, Ev> EV = new java.util.LinkedHashMap<>();
    static {
        ev(new Ev("sukuna", "gojo", 0, 1, 0.8f, List.of("itadori", "choso", "todo", "nanami", "inumaki", "nobara", "miwa")));
        ev(new Ev("bills", "kuririn", 170, 0.52f, 1.6f, List.of("goku", "vegeta", "piccolo", "kuririn", "kame", "freeza")));
        ev(new Ev("madara", "madara", 170, 0.72f, 1.35f, List.of("naruto", "sasuke", "kakashi", "gaara", "shikamaru", "ino")));
        ev(new Ev("pain", ChallengeSpec.VILA, 170, 0.75f, 1.25f, List.of("naruto", "kakashi", "shikamaru", "ino", "gaara", "sasuke")));
    }

    private static void ev(Ev e) {
        EV.put(e.vilao(), e);
    }

    // The band with what this fight is about, before it starts.
    static final int BAND = 78;
    // A fallen hero is back in this long, this many times faster with a friend at their side, with this much of a life.
    private static final int BACK = 15 * 20, HELPED = 4;
    private static final float BACK_LIFE = 0.6f;
    private static final double AT_SIDE = 5;
    private static final float LIFE_EACH = 0.7f, BIGGER = 0.25f, HEAL = 0.02f;

    // Santuário: how near counts, how far it cuts.
    public static final double NEAR = 13, SHRINE = 16;
    private static final int SHRINE_WAIT = 44, SHRINE_OPEN = 24;
    private static final int FINGER = 64;
    public static final double METEOR = 8;
    private static final int METEOR_TICKS = 26 * 20;
    private static final int DREAM = 6 * 20;
    public static final double PUSH = 15;
    private static final double PUSH_FAR = 44;
    private static final int PUSH_WAIT = 34, WEAK = 92, PULL = 9;

    // What a golpe is (the client draws it).
    public static final int NONE = 0, SANTUARIO = 1, DEDO = 2, SHINRA = 3;

    private static final ResourceLocation VIDA = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "gauntlet_vida");
    private static final ResourceLocation TAMANHO = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "gauntlet_tamanho");

    private final Random dice = new Random();
    final Ev ev;
    // one more spot than the heroes who fight: whoever is on the first one only watches (the balance's test fights)
    final boolean watched;
    X1.Match m;
    // ticks of the fight, and the ones left on its clock
    int age, left;
    int falls;

    // each hero: times down, where they lie, how far they are from coming back
    private int[] fell;
    private Vec3[] lies;
    private float[] back;
    // until when a bot is on an errand of this fight (its own head stays out of it)
    private int[] sent;
    private boolean[] clever;
    // in the dream: how far a friend got in waking them (-1 = not in it)
    private float[] dream;
    private Runnable[] dreamHold;

    private int golpe, golpeAt, golpeTicks, hits, need, lastHit;
    private Vec3 golpePos = Vec3.ZERO;
    private boolean landed;
    private Runnable hold;
    private int next, nextPull;
    private int near;

    // the meteor: how many came, where, since when, how much of it was held back, how many under it; 0 = falling, 1 = stopped, 2 = fell
    private int meteors, meteorAt, meteorEnd, under, meteorEndAt;
    private Vec3 meteor;
    private float held;
    private int weak;

    // the last thing said to everyone: which, about whom (a spot), bad for the heroes
    private String said = "";
    private int saidTo = -1, saidN;
    private boolean bad;
    // seconds without a blow before the bots are put back, and how it stands
    private static final int APART = 20, STILL = 7;
    private float lives;
    private int calm;
    // each bot: where it was, and for how many seconds it has not left there
    private final Vec3[] stood = new Vec3[8];
    private final int[] still = new int[8];
    private boolean changed;

    GauntletLuta(Ev ev, boolean watched) {
        this.ev = ev;
        this.watched = watched;
    }

    String arena() {
        return ev.arena();
    }

    int villain() {
        return m.size;
    }

    int heroes() {
        return m.size - (watched ? 1 : 0);
    }

    // How long the opening and the ending take (0 = this villain has none).
    int scene(boolean ending) {
        return Math.round(20 * switch (ev.vilao()) {
            case "sukuna" -> ending ? 32.6f : 23.6f;
            case "bills" -> ending ? 33.2f : 22.4f;
            case "madara" -> ending ? 28.4f : 25.4f;
            default -> ending ? 31 : 23.8f;
        });
    }

    // ---- the villain's body

    static void dress(LivingEntity f, GauntletLuta l) {
        AttributeInstance life = f.getAttribute(Attributes.MAX_HEALTH);
        boolean had = life != null && life.getModifier(VIDA) != null;
        if (l == null && !had) {
            return;
        }
        float part = f.getHealth() / f.getMaxHealth();
        set(f, Attributes.MAX_HEALTH, VIDA, l == null ? 0 : Math.max(1, LIFE_EACH * l.heroes()) - 1);
        set(f, Attributes.SCALE, TAMANHO, l == null ? 0 : BIGGER);
        f.setHealth(Math.max(1, part * f.getMaxHealth()));
    }

    private static void set(LivingEntity f, Holder<Attribute> what, ResourceLocation id, float more) {
        AttributeInstance a = f.getAttribute(what);
        if (a != null) {
            a.removeModifier(id);
            if (more > 0) {
                a.addTransientModifier(new AttributeModifier(id, more, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
    }

    // ---- asked by the X1

    // Everyone is on their spots.
    void begin() {
        int n = m.spots;
        fell = new int[n];
        lies = new Vec3[n];
        back = new float[n];
        sent = new int[n];
        clever = new boolean[n];
        dream = new float[n];
        java.util.Arrays.fill(dream, -1);
        dreamHold = new Runnable[n];
        age = falls = 0;
        left = ev.segundos() * 20;
        golpe = NONE;
        landed = false;
        hits = near = under = weak = 0;
        meteors = meteorEnd = 0;
        meteor = null;
        held = 0;
        said = "";
        saidN = 0;
        next = switch (ev.vilao()) {
            case "sukuna" -> 10 * 20;
            case "bills" -> 24 * 20;
            case "pain" -> 15 * 20;
            default -> 0;
        };
        nextPull = 9 * 20;
        if (watched) {
            m.down[0] = true;
            m.downAt[0] = 0;
            fell[0] = 99;
        }
        changed = true;
    }

    // A bot on an errand: the X1 leaves its target alone.
    boolean sent(int k) {
        return sent != null && sent[k] > age;
    }

    void fell(int k) {
        fell[k]++;
        falls++;
        back[k] = 0;
        lies[k] = null;
        wake(k);
        LivingEntity v = m.fighter(villain());
        if (v != null && v.isAlive()) {
            v.heal(v.getMaxHealth() * HEAL);
        }
        say("caiu", k, true);
    }

    void lies(int k, Vec3 at) {
        ServerLevel level = ChallengeArenas.x1Level(m);
        lies[k] = level != null && X1.groundBelow(level, BlockPos.containing(at)) ? at : ChallengeArenas.x1Spot(m, 0);
        changed = true;
    }

    // The round is over: nobody is held any more.
    void end() {
        for (int k = 0; k < m.spots; k++) {
            wake(k);
        }
        let();
        golpe = NONE;
        send();
    }

    // Before a blow lands on one of the fighters.
    void hurt(LivingIncomingDamageEvent event, int k) {
        if (k < 0 || sent == null) {
            return;
        }
        LivingEntity from = ArenaParty.controller(event.getSource().getEntity()) instanceof LivingEntity l ? l : null;
        int by = from == null ? -1 : m.spotOf(from);
        if (k == villain()) {
            if (by < 0 || by == k) {
                return;
            }
            event.setAmount(event.getAmount() * ev.vida() * late() * (weak > 0 ? 1.6f : 1));
            if (golpe == DEDO && age - lastHit >= 4) {
                lastHit = age;
                hits++;
                changed = true;
            }
        } else if (dream[k] >= 0) {
            event.setCanceled(true);
        } else if (by == villain()) {
            event.setAmount(event.getAmount() * ev.dano() * late());
        }
    }

    // With no clock, a fight past four minutes hurts more and more on both sides, so that healing never makes it endless.
    private float late() {
        return ev.segundos() > 0 ? 1 : 1 + Math.max(0, age - 240 * 20) / (30f * 20) * 0.25f;
    }

    // ---- each tick of the fight

    void tick() {
        age++;
        LivingEntity v = m.fighter(villain());
        ServerLevel level = ChallengeArenas.x1Level(m);
        if (v == null || level == null) {
            return;
        }
        fallen();
        if (m.phase != X1.FIGHT) {
            return;
        }
        if (golpe == NONE && !v.isAlive()) {
            return;
        }
        switch (ev.vilao()) {
            case "sukuna" -> sukuna(level, v);
            case "bills" -> bills(level, v);
            case "madara" -> madara(level, v);
            default -> pain(level, v);
        }
        if (m.phase != X1.FIGHT) {
            return;
        }
        if (age % 5 == 0) {
            heads(v);
        }
        if (age % 20 == 0) {
            apart(v);
            stuck(v);
        }
        if (age % 600 == 0) {
            StringBuilder b = new StringBuilder();
            for (int k = 0; k < m.spots; k++) {
                b.append(' ').append(m.fighter(k) == null ? "-" : Math.round(m.fighter(k).getHealth()) + "@" + m.fighter(k).blockPosition().toShortString());
            }
            BattlegroundsMod.LOGGER.debug("[gauntlet] {} s: vidas{}", age / 20, b);
        }
        if (ev.segundos() > 0 && --left <= 0) {
            left = 0;
            X1.over(m, 0, "tempo", -1);
            return;
        }
        if (changed || age % 10 == 0) {
            send();
        }
    }

    // Nobody has hit anybody for a while: a bot is somewhere the other one can't get to. The bots go back to their spots.
    private void apart(LivingEntity v) {
        float all = v.getHealth();
        for (int k = 0; k < m.size; k++) {
            all += free(k) ? m.fighter(k).getHealth() : 1000;
        }
        // healing is not fighting
        boolean hit = all < lives - 0.01f || golpe != NONE;
        lives = all;
        if (hit) {
            calm = 0;
        } else if (++calm >= APART) {
            calm = 0;
            for (int k = 0; k < m.spots; k++) {
                if (m.bots[k] && (k == villain() || free(k)) && !Freeze.isFrozen(m.fighter(k))) {
                    ChallengeArenas.x1Place(m, k, m.fighter(k));
                }
            }
            BattlegroundsMod.LOGGER.info("[gauntlet] {} s: parados, de volta aos lugares", age / 20);
        }
    }

    // One bot standing still, far from him, while the others fight: thrown into a building, or stuck behind something. Back to its spot.
    private void stuck(LivingEntity v) {
        for (int k = 0; k < m.size; k++) {
            if (!m.bots[k] || !free(k) || !(m.fighter(k) instanceof Mob bot) || stood[k] == null || meteor != null
                    || bot.position().distanceTo(stood[k]) > 1.5 || bot.distanceTo(v) < 14 || dream[k] >= 0) {
                still[k] = 0;
                stood[k] = m.fighter(k) == null ? null : m.fighter(k).position();
            } else if (!Freeze.isFrozen(bot) && (still[k] += bot.isInWall() ? 2 : 1) >= STILL) {
                BattlegroundsMod.LOGGER.info("[gauntlet] {} s: {} preso em {} (na parede {}), de volta ao lugar", age / 20, m.pick[k], bot.blockPosition().toShortString(), bot.isInWall());
                still[k] = 0;
                ChallengeArenas.x1Place(m, k, bot);
                bot.setTarget(v);
            }
        }
    }

    // Who is down gets closer to coming back, faster with a friend at their side.
    private void fallen() {
        for (int k = 0; k < m.size; k++) {
            if (!m.down[k] || lies[k] == null || out(k)) {
                continue;
            }
            boolean friend = false;
            for (int o = 0; o < m.size; o++) {
                friend |= free(o) && m.fighter(o).position().distanceTo(lies[k]) < AT_SIDE;
            }
            back[k] += (friend ? HELPED : 1) / (float) BACK;
            if (back[k] >= 1) {
                Vec3 at = lies[k];
                lies[k] = null;
                X1.comeBack(m, k, at, BACK_LIFE);
                say("voltou", k, false);
            }
        }
    }

    // Down for good: in Shinjuku nobody comes back twice.
    private boolean out(int k) {
        return fell[k] >= 99 || ev.vilao().equals("sukuna") && fell[k] > 1;
    }

    // Up, and master of themselves.
    private boolean free(int k) {
        LivingEntity f = m.down[k] ? null : m.fighter(k);
        return f != null && f.isAlive() && dream[k] < 0;
    }

    private boolean idle(LivingEntity v) {
        PowerData data = v.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        return data.busyTicks <= 0 && !Freeze.isFrozen(v) && !Intangible.is(v) && !Stun.real(v)
                && !com.starkinhon.battlegroundsmod.power.powers.DomainSpace.inside(v);
    }

    private void start(LivingEntity v, int what, int ticks, String pose, String words) {
        golpe = what;
        golpeAt = age;
        golpeTicks = ticks;
        golpePos = v.position();
        landed = false;
        hits = 0;
        need = 5 * heroes() / 2 + 1;
        for (int k = 0; k < m.size; k++) {
            clever[k] = dice.nextFloat() < 0.74f;
        }
        SubCommon.busy(v, ticks + 4);
        let();
        hold = Freeze.holdLookFree(v, ticks + 6);
        SubCommon.pose(v, pose);
        say(words, -1, true);
    }

    private void let() {
        if (hold != null) {
            hold.run();
            hold = null;
        }
    }

    // A blow of the fight itself: part of a life, whatever their guard or their tier.
    private void take(int k, float part, float floor) {
        LivingEntity f = m.fighter(k);
        if (m.down[k] || f == null || !f.isAlive() || dream[k] >= 0 || Intangible.is(f)) {
            return;
        }
        float all = f.getMaxHealth(), now = Math.max(all * floor, f.getHealth() - all * part);
        if (now >= f.getHealth()) {
            return;
        }
        m.damage[villain()] += f.getHealth() - Math.max(0, now);
        f.level().broadcastDamageEvent(f, f.damageSources().magic());
        if (now <= 0) {
            f.setHealth(1);
            X1.beaten(m, k, m.fighter(villain()));
        } else {
            f.setHealth(now);
        }
    }

    // Off the villain, never the last of it: only a blow ends the fight.
    private void sting(LivingEntity v, float part) {
        v.setHealth(Math.max(v.getMaxHealth() * 0.02f, v.getHealth() - v.getMaxHealth() * part));
        v.level().broadcastDamageEvent(v, v.damageSources().magic());
    }

    // ---- Sukuna

    private void sukuna(ServerLevel level, LivingEntity v) {
        int n = 0;
        for (int k = 0; k < m.size; k++) {
            n += free(k) && m.fighter(k).distanceTo(v) < NEAR ? 1 : 0;
        }
        changed |= n != near;
        near = n;
        next--;
        if (golpe == NONE && next < 0 && near >= 3 && idle(v)) {
            start(v, SANTUARIO, SHRINE_WAIT, "sukuna.dominio", "santuario");
            MoveSound.own(level, v.position(), ModSounds.SUKUNA_ABERTA_GESTO);
        }
        if (golpe != SANTUARIO) {
            return;
        }
        int t = age - golpeAt;
        if (!landed && t >= golpeTicks) {
            landed = true;
            next = 30 * 20;
            MoveSound.loose(level, golpePos, ModSounds.SUKUNA_ABERTA_CORTE);
            changed = true;
        }
        // cut a little at a time while it is open
        if (landed && t < golpeTicks + SHRINE_OPEN && (t - golpeTicks) % 6 == 0) {
            for (int k = 0; k < m.size; k++) {
                if (free(k) && flat(m.fighter(k).position(), golpePos) < SHRINE) {
                    take(k, 0.125f, 0);
                }
            }
        }
        if (landed && t >= golpeTicks + SHRINE_OPEN + 10) {
            let();
            golpe = NONE;
            changed = true;
        }
    }

    // ---- Bills

    private void bills(ServerLevel level, LivingEntity v) {
        next--;
        if (golpe == NONE && next < 0 && idle(v)) {
            next = 27 * 20;
            start(v, DEDO, FINGER, "bills.destruction_sphere", "dedo");
        }
        if (golpe != DEDO) {
            return;
        }
        if (hits >= need) {
            golpe = NONE;
            let();
            left = Math.min(ev.segundos() * 20, left + 3 * 20);
            SubCommon.cutPose(v, "bills.destruction_sphere");
            sting(v, 0.04f);
            Stun.apply(v, 30, true);
            say("encolheu", -1, false);
        } else if (age - golpeAt >= golpeTicks) {
            golpe = NONE;
            let();
            left = Math.max(1, left - 10 * 20);
            say("cresceu", -1, true);
        }
    }

    // ---- Madara

    private void madara(ServerLevel level, LivingEntity v) {
        if (meteors == 0 || meteors == 1 && meteor == null && left < 92 * 20) {
            meteors++;
            Vec3 mid = ChallengeArenas.x1Center(m);
            // on the side of the arena he is not on
            double turn = Math.atan2(v.getZ() - mid.z, v.getX() - mid.x) + (meteors == 1 ? Math.PI / 2 : Math.PI);
            double x = mid.x + Math.cos(turn) * 16, z = mid.z + Math.sin(turn) * 16;
            meteor = new Vec3(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)), z);
            meteorAt = age;
            meteorEnd = 0;
            held = 0;
            MoveSound.loose(level, v.position(), ModSounds.MADARA_METEORO_CHAMA);
            if (meteors == 2) {
                say("outro_meteoro", -1, true);
            }
            changed = true;
        }
        if (meteor != null) {
            fallingRock(level, v);
        }
        for (int k = 0; k < m.size; k++) {
            if (dream[k] < 0) {
                continue;
            }
            LivingEntity f = m.fighter(k);
            boolean friend = false;
            for (int o = 0; o < m.size; o++) {
                friend |= o != k && f != null && free(o) && m.fighter(o).distanceTo(f) < AT_SIDE;
            }
            dream[k] = friend ? dream[k] + 1f / DREAM : Math.max(0, dream[k] - 1f / 400);
            if (dream[k] >= 1) {
                wake(k);
                Intangible.hold(f, 12);
                say("acordou", k, false);
            }
        }
        next--;
        if (left < 66 * 20 && next < 0) {
            next = 15 * 20;
            List<Integer> l = new ArrayList<>();
            for (int k = 0; k < m.size; k++) {
                if (free(k) && !Freeze.isFrozen(m.fighter(k)) && !Intangible.is(m.fighter(k))
                        && !com.starkinhon.battlegroundsmod.power.powers.DomainSpace.inside(m.fighter(k))) {
                    l.add(k);
                }
            }
            if (!l.isEmpty()) {
                int k = l.get(dice.nextInt(l.size()));
                LivingEntity f = m.fighter(k);
                dream[k] = 0;
                PowerLogic.interrupt(f);
                dreamHold[k] = Freeze.holdLookFree(f, 1_000_000);
                Stun.apply(f, 40, true);
                say("sonho", k, true);
            }
            boolean anyone = false, asleep = false;
            for (int k = 0; k < m.size; k++) {
                anyone |= free(k);
                asleep |= dream[k] >= 0;
            }
            if (!anyone && asleep) {
                X1.over(m, 0, "sonho", -1);
            }
        }
    }

    private void wake(int k) {
        if (dream != null && dream[k] >= 0) {
            dream[k] = -1;
            changed = true;
            if (dreamHold[k] != null) {
                dreamHold[k].run();
                dreamHold[k] = null;
            }
            LivingEntity f = m.fighter(k);
            if (f != null) {
                f.removeEffect(com.starkinhon.battlegroundsmod.ModEffects.ATORDOADO);
            }
        }
    }

    private void fallingRock(ServerLevel level, LivingEntity v) {
        int t = age - meteorAt;
        if (meteorEnd != 0) {
            if (age - meteorEndAt > 50) {
                meteor = null;
                changed = true;
            }
            return;
        }
        int n = 0;
        for (int k = 0; k < m.size; k++) {
            LivingEntity f = free(k) ? m.fighter(k) : null;
            if (f != null && flat(f.position(), meteor) < METEOR && !Stun.real(f)) {
                n++;
            }
        }
        changed |= n != under;
        under = n;
        if (n > 1) {
            held += 1f / 20 / (22 - 2 * n);
        }
        if (t == METEOR_TICKS - 120) {
            MoveSound.loose(level, meteor, ModSounds.MADARA_METEORO_CAI);
        }
        if (held >= 1) {
            meteorEnd = 1;
            meteorEndAt = age;
            sting(v, 0.07f);
            Stun.apply(v, 30, true);
            MoveSound.loose(level, meteor.add(0, 20, 0), ModSounds.MADARA_METEORO_DUPLO_IMPACTO);
            say("meteoro_parado", -1, false);
        } else if (t >= METEOR_TICKS) {
            meteorEnd = 2;
            meteorEndAt = age;
            say("meteoro_caiu", -1, true);
            Meteoro.strike(level, v, meteor);
            for (int k = 0; k < m.size; k++) {
                if (free(k)) {
                    take(k, 0.36f, 0.06f);
                    if (free(k) && flat(m.fighter(k).position(), meteor) < 26) {
                        Combat.pushFrom(m.fighter(k), meteor, 1.8, 0.7);
                    }
                }
            }
        }
    }

    // ---- Pain

    private void pain(ServerLevel level, LivingEntity v) {
        next--;
        if (golpe == NONE && next < 0 && weak <= 0 && idle(v)) {
            next = 26 * 20;
            start(v, SHINRA, PUSH_WAIT, "pain.shinra", "shinra");
            SubNet.send(level, PnNet.RING, v.getId(), v.position(), Vec3.ZERO, (float) PUSH, PUSH_WAIT, 1);
            MoveSound.own(level, v.position(), ModSounds.PAIN_SHINRA_CARGA);
        }
        if (golpe == SHINRA && !landed && age - golpeAt >= golpeTicks) {
            landed = true;
            changed = true;
            let();
            Vec3 o = v.position().add(0, 1.4, 0);
            SubNet.send(level, PnNet.SHELL, v.getId(), o, Vec3.ZERO, (float) PUSH_FAR * 0.7f, 14, 0);
            MoveSound.loose(level, o, ModSounds.PAIN_SHINRA_SOLTA);
            for (int k = 0; k < m.size; k++) {
                LivingEntity f = free(k) ? m.fighter(k) : null;
                double d = f == null ? 99 : flat(f.position(), golpePos);
                if (d < PUSH_FAR) {
                    take(k, d < PUSH ? 0.2f : 0.07f, 0);
                    if (free(k)) {
                        Combat.pushFrom(f, golpePos, d < PUSH ? 2.6 : 1.3, d < PUSH ? 0.75 : 0.4);
                    }
                }
            }
            weak = WEAK;
            PowerLogic.seal(v, WEAK);
            Stun.apply(v, WEAK, true);
            say("sem_poder", -1, false);
        }
        if (golpe == SHINRA && landed && age - golpeAt > golpeTicks + 14) {
            golpe = NONE;
            changed = true;
        }
        if (weak > 0) {
            weak--;
            changed |= weak == 0;
            return;
        }
        if (--nextPull < 0 && golpe == NONE && idle(v)) {
            nextPull = 13 * 20;
            LivingEntity far = null;
            for (int k = 0; k < m.size; k++) {
                LivingEntity f = free(k) ? m.fighter(k) : null;
                if (f != null && !Freeze.isFrozen(f) && !Intangible.is(f) && f.distanceTo(v) > 12
                        && !com.starkinhon.battlegroundsmod.power.powers.DomainSpace.inside(f) && (far == null || f.distanceTo(v) > far.distanceTo(v))) {
                    far = f;
                }
            }
            if (far != null) {
                pull(level, v, far);
            }
        }
    }

    private void pull(ServerLevel level, LivingEntity v, LivingEntity f) {
        Vec3 from = f.position(), dir = from.subtract(v.position());
        Vec3 to = v.position().add(new Vec3(dir.x, 0, dir.z).normalize().scale(2.4));
        SubCommon.pose(v, "pain.bansho");
        SubCommon.busy(v, PULL + 4);
        SubNet.send(level, PnNet.PULL_ONE, v.getId(), Combat.handPos(v), Combat.center(f), 0, PULL, 0);
        MoveSound.own(level, v.position(), ModSounds.PAIN_BANSHO_PUXA);
        PowerLogic.interrupt(f);
        Freeze.holdLookFree(f, PULL, a -> from.lerp(to, Math.min(1, a / (double) PULL)).add(0, Math.sin(Math.PI * Math.min(1, a / (double) PULL)) * 1.5, 0));
        Stun.apply(f, PULL + 16, true);
        say("puxou", m.spotOf(f), true);
    }

    // ---- the bots' heads: what each fight asks of them, over their own way of fighting

    private void heads(LivingEntity v) {
        for (int k = 0; k < m.size; k++) {
            if (!m.bots[k] || !free(k) || !(m.fighter(k) instanceof Mob bot) || Freeze.isFrozen(bot) || Stun.real(bot)) {
                continue;
            }
            boolean area = !landed && (golpe == SANTUARIO || golpe == SHINRA);
            double r = golpe == SANTUARIO ? SHRINE : PUSH;
            if (area && clever[k] && flat(bot.position(), golpePos) < r + 3) {
                Vec3 away = bot.position().subtract(golpePos);
                away = away.horizontalDistanceSqr() < 0.1 ? new Vec3(1, 0, 0) : new Vec3(away.x, 0, away.z).normalize();
                go(bot, k, golpePos.add(away.scale(r + 5)), 1.7);
                continue;
            }
            int asleep = -1;
            for (int o = 0; o < m.size; o++) {
                if (dream[o] >= 0 && nearest(m.fighter(o).position()) == k) {
                    asleep = o;
                }
            }
            if (asleep >= 0) {
                go(bot, k, m.fighter(asleep).position(), 1.4);
                continue;
            }
            if (meteor != null && meteorEnd == 0 && rank(k, meteor) < (age - meteorAt > METEOR_TICKS / 2 ? 4 : 3)) {
                double a = k * 2.1;
                Vec3 to = meteor.add(Math.cos(a) * 4, 0, Math.sin(a) * 4);
                if (flat(bot.position(), meteor) > METEOR - 1.5) {
                    go(bot, k, to, 1.5);
                    continue;
                }
                if (bot.distanceTo(v) > 9) {
                    sent[k] = age + 6;      // waits there for him
                    bot.setTarget(null);
                    bot.getNavigation().stop();
                    bot.getLookControl().setLookAt(v);
                    continue;
                }
            }
            int lying = -1;
            for (int o = 0; o < m.size; o++) {
                if (m.down[o] && lies[o] != null && !out(o) && v.position().distanceTo(lies[o]) > 12 && nearest(lies[o]) == k) {
                    lying = o;
                }
            }
            if (lying >= 0 && bot.distanceTo(v) > 7) {
                go(bot, k, lies[lying], 1.4);
                continue;
            }
            if (sent[k] > 0) {
                sent[k] = 0;
                bot.setTarget(v);
            }
        }
    }

    private void go(Mob bot, int k, Vec3 to, double speed) {
        sent[k] = age + 6;
        bot.setTarget(null);
        if (flat(bot.position(), to) > 1.5) {
            bot.getNavigation().moveTo(to.x, to.y, to.z, speed);
        } else {
            bot.getNavigation().stop();
        }
    }

    private int nearest(Vec3 at) {
        int best = -1;
        for (int k = 0; k < m.size; k++) {
            if (free(k) && (best < 0 || m.fighter(k).position().distanceTo(at) < m.fighter(best).position().distanceTo(at))) {
                best = k;
            }
        }
        return best;
    }

    // How many of the others are nearer to that place.
    private int rank(int k, Vec3 at) {
        int n = 0;
        for (int o = 0; o < m.size; o++) {
            n += o != k && free(o) && m.fighter(o).position().distanceTo(at) < m.fighter(k).position().distanceTo(at) ? 1 : 0;
        }
        return n;
    }

    private static double flat(Vec3 a, Vec3 b) {
        return Math.hypot(a.x - b.x, a.z - b.z);
    }

    // ---- to the clients

    private void say(String what, int who, boolean bad) {
        said = what;
        saidTo = who;
        this.bad = bad;
        saidN++;
        changed = true;
        BattlegroundsMod.LOGGER.info("[gauntlet] {} s: {}{}", age / 20, what, who < 0 ? "" : " (" + m.pick[who] + ")");
        send();
    }

    private void send() {
        if (sent == null) {
            return;
        }
        changed = false;
        CompoundTag tag = new CompoundTag();
        tag.putString("vilao", ev.vilao());
        tag.putInt("idade", age);
        tag.putInt("resta", left);
        tag.putInt("total", ev.segundos() * 20);
        tag.putInt("perto", near);
        tag.putString("dito", said);
        tag.putInt("ditoN", saidN);
        tag.putInt("ditoQuem", saidTo);
        tag.putBoolean("ruim", bad);
        tag.putInt("fraco", weak);
        tag.putInt("golpe", golpe);
        if (golpe != NONE) {
            tag.putInt("golpeT", age - golpeAt);
            tag.putInt("golpeD", golpeTicks);
            tag.putInt("bateu", hits);
            tag.putInt("falta", need);
            tag.putBoolean("abriu", landed);
            place(tag, golpePos);
        }
        if (meteor != null) {
            CompoundTag t = new CompoundTag();
            place(t, meteor);
            t.putInt("n", meteors);
            t.putInt("t", age - meteorAt);
            t.putInt("d", METEOR_TICKS);
            t.putFloat("p", held);
            t.putInt("q", under);
            t.putInt("fim", meteorEnd);
            tag.put("meteoro", t);
        }
        CompoundTag mid = new CompoundTag();
        // Bills' sun: over the temple behind him, where everyone sees it
        Vec3 c = ChallengeArenas.x1Center(m), way = ChallengeArenas.x1Spot(m, villain()).subtract(c).multiply(1, 0, 1).normalize();
        place(mid, ev.vilao().equals("bills") ? c.add(way.scale(92)) : c);
        tag.put("meio", mid);
        ListTag heroes = new ListTag();
        for (int k = 0; k < m.size; k++) {
            CompoundTag t = new CompoundTag();
            t.putBoolean("fora", out(k) && m.down[k]);
            t.putFloat("volta", m.down[k] ? back[k] : fell[k] > 0 ? -2 : -1); // -2: up, on their second life
            t.putFloat("sonho", dream[k]);
            if (m.down[k] && lies[k] != null) {
                place(t, lies[k]);
            }
            heroes.add(t);
        }
        tag.put("herois", heroes);
        for (ServerPlayer p : m.players()) {
            PacketDistributor.sendToPlayer(p, new ModPayloads.GauntletFight(tag));
        }
    }

    private static void place(CompoundTag t, Vec3 at) {
        t.putDouble("x", at.x);
        t.putDouble("y", at.y);
        t.putDouble("z", at.z);
    }
}
