// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy;

import java.util.Map;
import java.util.WeakHashMap;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Charge;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.BossOrder;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;


import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

// Luffy (Garoto Borracha, Stark 2026-11-11, the approved page forja/luffy-gears): holding a key climbs the Gears and
// letting go fires that key's move in the Gear he reached. 0.25 s = G2, 0.5 s = G3, 0.9 s = G4 (the page's TH). The body
// shows the Gear at once (LuffyFx), so whoever watches can read it. Holding stops at G4: the G5 comes only from the
// Tambores da Libertacao (the ult bar, filled fighting): B with it full turns him into the total Gear 5 for 2 minutes,
// every key in its G5 version at once, no holding. When it ends he is starving and spent: no stamina, slow, weak and
// without Gears for a while (as in the anime). (The Gomu Gomu no Giant, B again inside the G5, was taken out of the game
// on Stark 2026-11-30: too unbalanced.)
// Stark 2026-11-26: players no longer hold. The Gear is on the H key (H one up, Shift+H one down, see gearKey) and every
// key goes off at once in the Gear that is on; bots climb by themselves before a move. Holding is the Joy Boy boss's only.
public final class Luffy {
    public static final String ID = "rubber_boy";
    public static final String G5 = "luffy_g5", FOME = "luffy_fome", TINY = "luffy_tiny", TIRED = "luffy_tired", FUSEN = "luffy_fusen";
    // The page's TH in ticks: toque, G2, G3, G4, G5.
    static final int[] TH = {0, 5, 10, 18, 28};
    // Stark 2026-11-26 (test with friends): "very hard to control the Gears". Players and bots get wider windows (G2 at
    // 0.25 s, G3 at 0.65 s, G4 at 1.1 s) and their screen shows the Gear being reached while they hold (LuffyFx), so it
    // reads in first person too. The Joy Boy boss keeps TH (its fight is tuned on it).
    static final int[] TH_ON = {0, 5, 13, 22, 28};
    // The Gear 5: 2 minutes (Stark 2026-12-29, was 1). The Joy Boy boss keeps its minute, its last phase is tuned on it.
    public static final int G5_TICKS = 2400, G5_BOSS_TICKS = 1200, FOME_TICKS = 400;
    private static final int G5_SEM_FIM = 720_000;
    // What each Gear costs (percent of the stamina) when it turns on. Stark 2026-11-26 (test with friends): the Luffy spent
    // too much stamina and fell behind (5/8/14 = 27% of the bar to reach the G4, every 50 s). Then 3/5/8 = 16%.
    // Stark 2026-12-29: the divine part of his soul is the Gear 5, so the G2-G4 weigh less: the G2 and the G3
    // are basic to him now and cost next to nothing, the G4 comes close to the divines and still has a price. 1/2/7 = 10%.
    private static final double[] COST = {0, 1, 2, 7, 0};
    // How much faster the Luffy's stamina comes back, from his blows and out of combat (see Stamina). The exhaustion does
    // not change, so the Gear 5's end keeps its full price.
    public static final double STAMINA_BACK = 1.5;
    // What his moves spend inside the Gear 5, the Giant's too (Stark 2026-12-29: "um pouco menos"): 30% less than anyone's.
    public static final double G5_SPEND = 0.7;
    // A Gear he let go of stays on a moment: the next key starts there (combos without holding again). Only the Joy Boy
    // boss still plays like this; players and bots turn the Gear on for a while (GEAR_TICKS).
    private static final int KEEP_TICKS = 80;
    // Stark 2026-11-25: paying the Gear on every blow (hold, stamina, shrinking) made him a pain to play. Now a Gear reached
    // by holding stays ON for 30 s (G2, G3, G4): every key goes off in it at once, no holding, stamina paid once. Holding
    // again climbs higher. The price comes when it ends: G3 shrinks him, G4 tires him.
    // Stark 2026-11-26: climbing started the 30 s over and the G2 had no price, so a Luffy stayed in Gear for 3+ minutes.
    // Now the 30 s are ONE time shared by all the Gears (climbing keeps the end it had), and when they end the Gears
    // recharge for GEAR_RECHARGE: holding only fires the plain moves until then.
    public static final int[] GEAR_TICKS = {0, 600, 600, 600};
    // Stark 2026-12-29: 20 s bare against a Gojo or a Sukuna was death. By the highest Gear of the run: 2 s, 3 s, 8 s.
    private static final int[] GEAR_RECHARGE = {0, 40, 60, 160};
    private static final int TIRED_TICKS = 60;
    // Held more than this past G4, it goes off by itself.
    private static final int MAX_HOLD = 60;

    private record Keep(int gear, long until) {
    }

    private static final Map<LivingEntity, Keep> KEEP = new WeakHashMap<>();

    // The Gear that is ON (players and bots): which one and the game tick it ends. A new one replaces the object, so the
    // old timer knows it was replaced (climbed) and leaves without the end's price.
    private static final class On {
        final int gear;
        final long until;
        // the highest Gear of this run (its price is paid at the end) and the tick the run started
        final int peak;
        final long start;

        On(int gear, long until, int peak, long start) {
            this.gear = gear;
            this.until = until;
            this.peak = peak;
            this.start = start;
        }
    }

    private static final Map<LivingEntity, On> ON = new WeakHashMap<>();
    // The game tick the Gears are back after the 30 s ended (players and bots).
    private static final Map<LivingEntity, Long> RECHARGE = new WeakHashMap<>();
    // Who is holding a key right now (one charge at a time).
    private static final Map<LivingEntity, Integer> HOLDING = new WeakHashMap<>();

    private Luffy() {
    }

    public static boolean is(Entity entity) {
        return entity instanceof LivingEntity living && living.hasData(ModAttachments.POWER) && ID.equals(living.getData(ModAttachments.POWER).power);
    }

    public static boolean g5(LivingEntity caster) {
        return SubCommon.hasState(caster, G5);
    }

    // Holding a key right now (the Gear climbing): nothing else starts until it is let go.
    public static boolean holding(LivingEntity caster) {
        return HOLDING.containsKey(caster);
    }

    // Starving after the Gear 5 (no Gears, slow and weak).
    public static boolean starving(LivingEntity caster) {
        return SubCommon.hasState(caster, FOME);
    }

    // Players and bots keep the Gear on (GEAR_TICKS); the Joy Boy boss keeps its own pacing (KEEP, tuned for its fight).
    static boolean usesGearOn(LivingEntity caster) {
        return !(caster instanceof com.starkinhon.battlegroundsmod.boss.SoulBoss boss && boss.isBoss());
    }

    // The Joy Boy boss's second fight: his Gear 5 only ends with him.
    static boolean semFim(LivingEntity caster) {
        return caster instanceof com.starkinhon.battlegroundsmod.boss.JoyBoyEntity boss && boss.segunda();
    }

    // The Gear on right now (0 = none).
    public static int gearOn(LivingEntity caster) {
        On on = ON.get(caster);
        return on != null && on.until > caster.level().getGameTime() ? on.gear : 0;
    }

    // The Gears are recharging (the shared 30 s ended a moment ago).
    public static boolean recharging(LivingEntity caster) {
        Long until = RECHARGE.get(caster);
        return until != null && until > caster.level().getGameTime();
    }

    // Turns the Gear on for its 30 s, or moves to another one keeping the time that was left (one time for all Gears).
    private static void turnOn(LivingEntity caster, ServerLevel level, int gear) {
        On old = ON.get(caster);
        long now = level.getGameTime();
        boolean running = old != null && old.until > now;
        long until = running ? old.until : now + GEAR_TICKS[gear];
        On on = new On(gear, until, running ? Math.max(old.peak, gear) : gear, running ? old.start : now);
        ON.put(caster, on);
        SubNet.send(level, SubNet.LUFFY_CHARGE, caster.getId(), caster.position(), Vec3.ZERO, (float) (until - now), gear, 3);
        Tasks.add(age -> {
            if (ON.get(caster) != on) {
                // climbed to another Gear, or the G5 took over: this one is gone without its price
                return true;
            }
            if (!caster.isAlive() || caster.isRemoved() || !is(caster)) {
                ON.remove(caster);
                SubNet.send(level, SubNet.LUFFY_CHARGE, caster.getId(), caster.position(), Vec3.ZERO, 0, gear, 4);
                return true;
            }
            if (level.getGameTime() < on.until) {
                return false;
            }
            endRun(caster, level, on, GEAR_RECHARGE[on.peak]);
            return true;
        });
    }

    // The Gear run is over (its 30 s ended, or Shift+H brought him down to the base): the price of the highest Gear he
    // reached in it, then the Gears recharge.
    private static void endRun(LivingEntity caster, ServerLevel level, On on, int recharge) {
        ON.remove(caster);
        SubNet.send(level, SubNet.LUFFY_CHARGE, caster.getId(), caster.position(), Vec3.ZERO, 0, on.gear, 4);
        gearOver(caster, level, on.peak);
        RECHARGE.put(caster, level.getGameTime() + recharge);
        SubNet.send(level, SubNet.LUFFY_CHARGE, caster.getId(), caster.position(), Vec3.ZERO, recharge, on.gear, 5);
    }

    // ---------- H: the Gear key (Stark 2026-11-26) ----------

    // Players: H climbs one Gear (base, G2, G3, G4), Shift+H (crouched) goes one down; Z/X/C/V always go off in the Gear
    // that is on, no holding. Climbing pays that Gear's stamina and keeps the run's 30 s (one time for all Gears).
    // Down to the base ends the run early: the price of the highest Gear reached, and the Gears recharge as long as the
    // run lasted (up to that Gear's GEAR_RECHARGE), so turning it off and on again never gives more Gear time than letting it run out.
    public static void gearKey(LivingEntity caster, ServerLevel level, boolean down) {
        if (!is(caster) || !usesGearOn(caster) || g5(caster)) {
            return;
        }
        if (starving(caster)) {
            SubCommon.warn(caster, "luffy.fome");
            return;
        }
        if (Stun.is(caster) || Stamina.exhausted(caster)) {
            return;
        }
        On on = ON.get(caster);
        long now = level.getGameTime();
        int cur = gearOn(caster);
        if (down) {
            if (cur <= 0) {
                return;
            }
            if (cur == 1) {
                endRun(caster, level, on, (int) Math.max(40, Math.min(GEAR_RECHARGE[on.peak], now - on.start)));
            } else {
                turnOn(caster, level, cur - 1);
                SubCommon.pose(caster, "luffy.carga" + cur);
                MoveSound.loose(level, body(caster), ModSounds.LUFFY_GEAR_DESCE);
            }
            return;
        }
        if (cur >= 3) {
            return;
        }
        if (cur == 0 && recharging(caster)) {
            SubCommon.warn(caster, "luffy.recarga", (int) Math.ceil((RECHARGE.get(caster) - now) / 20.0));
            return;
        }
        climb(caster, level, cur + 1);
    }

    // One Gear up: its stamina, the burst on the body, the sound, and it turns on.
    private static void climb(LivingEntity caster, ServerLevel level, int gear) {
        if (Stamina.drains(caster)) {
            Stamina.drain(caster, COST[gear]);
        }
        SubNet.send(level, SubNet.LUFFY_CHARGE, caster.getId(), caster.position(), caster.getLookAngle(), 0, gear, 1);
        SubCommon.pose(caster, "luffy.carga" + (gear + 1));
        gearSound(level, caster, gear);
        turnOn(caster, level, gear);
    }

    // Off without the price (the G5 starts, he starves).
    static void turnOff(LivingEntity caster, ServerLevel level) {
        if (ON.remove(caster) != null) {
            SubNet.send(level, SubNet.LUFFY_CHARGE, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 4);
        }
    }

    // The 30 s are over: the G3 only shrinks him for a second (the anime's tiny Luffy, no weakness), the G4's is a tired body.
    private static void gearOver(LivingEntity caster, ServerLevel level, int gear) {
        if (gear == 2) {
            SubCommon.setState(caster, TINY, 22);
            SubNet.send(level, SubNet.LUFFY_AFTER, caster.getId(), caster.position(), Vec3.ZERO, 1, 22, 0);
        } else if (gear == 3) {
            SubCommon.setState(caster, TIRED, TIRED_TICKS);
            caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, TIRED_TICKS, 1, false, false));
            SubNet.send(level, SubNet.LUFFY_AFTER, caster.getId(), caster.position(), Vec3.ZERO, 2, TIRED_TICKS, 0);
        }
        MoveSound.loose(level, body(caster), ModSounds.LUFFY_GEAR_ACABA);
    }

    // V is each Gear's own big move, not the bar's: it never waits for the Tambores.
    public static boolean freeUlt(LivingEntity caster) {
        return is(caster);
    }

    static int[] th(LivingEntity caster) {
        return usesGearOn(caster) ? TH_ON : TH;
    }

    static int gearAt(int[] th, int ticks) {
        int g = 0;
        for (int i = 1; i < th.length; i++) {
            if (ticks >= th[i]) {
                g = i;
            }
        }
        return g;
    }

    // ---------- holding a key ----------

    static boolean press(LivingEntity caster, ServerLevel level, int key) {
        if (HOLDING.containsKey(caster)) {
            return false;
        }
        if (g5(caster)) {
            // Gear 5: every key is already its G5 version.
            if (key == 3) {
                return Gigante.is(caster) ? Gigante.usa(caster, level, LuffyG5.V) : LuffyMoves.fire(caster, level, key, 4);
            }
            return LuffyG5.usa(caster, level, key);
        }
        boolean starving = SubCommon.hasState(caster, FOME);
        boolean gearOn = usesGearOn(caster);
        if (gearOn) {
            // Stark 2026-11-26: the Gear is on the H key now, every key goes off at once in the Gear that is on. A bot
            // has no H: it climbs by itself to the Gear it wants (a random one, or its BossOrder) before the move.
            if (caster instanceof Mob && !starving) {
                BossOrder.Order order = BossOrder.take(caster);
                int want = order == null ? SubCommon.RANDOM.nextInt(4) : !order.hold() ? 0 : (int) Math.round(order.charge() * 3);
                int cur = gearOn(caster);
                if (want > cur && (cur > 0 || !recharging(caster))) {
                    for (int g = cur + 1; g <= want; g++) {
                        climb(caster, level, g);
                    }
                }
            }
            return LuffyMoves.fire(caster, level, key, starving ? 0 : gearOn(caster));
        }
        // the Gears recharging after their 30 s: only the plain moves (the Gear that is on still works)
        int top = starving || gearOn && gearOn(caster) == 0 && recharging(caster) ? 0 : 3;
        int[] th = th(caster);
        Keep keep = KEEP.get(caster);
        int startGear = gearOn ? Math.min(top, gearOn(caster)) : keep != null && keep.until() > level.getGameTime() ? Math.min(top, keep.gear()) : 0;
        int start = th[startGear];
        // Bots pick how long they hold (a Gear that fits the fight, not always the top). A boss with tactics (the Joy Boy
        // boss) says which Gear it wants through BossOrder: charge 0 = the tap, 1/3 = G2, 2/3 = G3, 1 = G4.
        BossOrder.Order order = BossOrder.take(caster);
        int wanted = order == null ? SubCommon.RANDOM.nextInt(4) : !order.hold() ? 0 : (int) Math.round(order.charge() * 3);
        int botHold = th[Math.max(0, Math.min(top, wanted))] + 1;
        SubCommon.Guard guard = SubCommon.guard(caster);
        HOLDING.put(caster, key);
        PowerData data = caster.getData(ModAttachments.POWER);
        int stunAt = data.interrupts;
        SubNet.send(level, SubNet.LUFFY_CHARGE, caster.getId(), caster.position(), caster.getLookAngle(), key, startGear, 0);
        SubCommon.pose(caster, "luffy.carga" + (startGear + 1));
        // a kept Gear still costs its step (it chained G4 into G4 for free, forever); a Gear that is ON was paid when it
        // turned on
        if (startGear > 0 && !gearOn && Stamina.drains(caster)) {
            Stamina.drain(caster, COST[startGear]);
        }
        int[] shown = {startGear};
        Tasks.add(age -> {
            // A boss holds through a plain stun (armor while charging: the Madara stunned the Joy Boy out of 20 Pistols and
            // 11 Bazookas a fight); a real interrupt still cuts it.
            boolean armored = caster instanceof com.starkinhon.battlegroundsmod.boss.SoulBoss;
            if (guard.broken() || data.interrupts != stunAt || !armored && Stun.is(caster)) {
                HOLDING.remove(caster);
                SubNet.send(level, SubNet.LUFFY_CHARGE, caster.getId(), caster.position(), Vec3.ZERO, key, shown[0], 2);
                return true;
            }
            int t = start + age;
            int gear = Math.min(top, gearAt(th, t));
            if (gear > shown[0]) {
                shown[0] = gear;
                if (Stamina.drains(caster)) {
                    Stamina.drain(caster, COST[gear]);
                }
                SubNet.send(level, SubNet.LUFFY_CHARGE, caster.getId(), caster.position(), caster.getLookAngle(), key, gear, 1);
                SubCommon.pose(caster, "luffy.carga" + (gear + 1));
                gearSound(level, caster, gear);
            }
            Charge.report(caster, Math.min(1, t / (double) th[Math.max(1, top)]));
            caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 1, false, false));
            boolean held = caster instanceof Mob ? age < botHold : data.abilityHeld;
            boolean exhausted = Stamina.exhausted(caster);
            if (!held || exhausted || t >= th[top] + MAX_HOLD) {
                HOLDING.remove(caster);
                SubNet.send(level, SubNet.LUFFY_CHARGE, caster.getId(), caster.position(), Vec3.ZERO, key, gear, 2);
                if (gearOn) {
                    // a Gear reached by holding turns on (a higher one replaces the one on, with its 30 s)
                    if (gear >= 1 && gear > startGear) {
                        turnOn(caster, level, gear);
                    }
                } else if (gear >= 1 && gear != 2 && gear > startGear) {
                    // only a Gear reached by holding is kept: a move fired from a kept Gear doesn't keep it again
                    KEEP.put(caster, new Keep(gear, level.getGameTime() + KEEP_TICKS));
                } else {
                    KEEP.remove(caster);
                }
                LuffyMoves.fire(caster, level, key, gear);
                return true;
            }
            return false;
        });
        return true;
    }

    private static void gearSound(ServerLevel level, LivingEntity caster, int gear) {
        switch (gear) {
            case 1 -> MoveSound.loose(level, body(caster), ModSounds.LUFFY_GEAR_2);
            case 2 -> MoveSound.loose(level, body(caster), ModSounds.LUFFY_GEAR_3);
            case 3 -> MoveSound.loose(level, body(caster), ModSounds.LUFFY_GEAR_4);
            default -> {
            }
        }
    }

    static Vec3 body(LivingEntity caster) {
        return caster.position().add(0, caster.getBbHeight() * 0.5, 0);
    }

    // The slot a key press of his really uses (server and client: it goes by his size). The Giant has only Z, C, V and
    // Shift+V: the other Shifts are the plain key. Out of the Giant Shift+V is plain V.
    public static int key(LivingEntity who, com.starkinhon.battlegroundsmod.power.Power power, int slot) {
        if (power == null || slot < PowerData.SLOT_SHIFT || slot > PowerData.SLOT_SHIFT_ULT || !ID.equals(power.id())) {
            return slot;
        }
        return slot == PowerData.SLOT_SHIFT_ULT != giant(who) ? PowerData.baseSlot(slot) : slot;
    }

    // The Gear 5's Giant, by his size: the client knows it too.
    public static boolean giant(LivingEntity who) {
        return who != null && who.getScale() > 3;
    }

    // ---------- B: Gear 5 (the Tambores da Libertacao) ----------

    public static boolean gear5(LivingEntity caster, ServerLevel level) {
        if (g5(caster)) {
            // already in the G5: the Giant (Stark 2026-12-29, "sim, com limite novo")
            return Gigante.use(caster, level);
        }
        PowerData data = caster.getData(ModAttachments.POWER);
        boolean free = caster instanceof ServerPlayer p && (p.isCreative() || data.noCooldown);
        if (caster instanceof ServerPlayer && !free && data.ult < PowerData.MAX_ULT) {
            SubCommon.warn(caster, "luffy.tambores", (int) (data.ult / PowerData.MAX_ULT * 100));
            return false;
        }
        if (SubCommon.hasState(caster, FOME)) {
            SubCommon.warn(caster, "luffy.fome");
            return false;
        }
        if (!free) {
            data.ult = 0;
        }
        nasce(caster, level, false);
        return true;
    }

    // The Gear 5 comes on. quieto: with nothing to see or hear of it (the boss already comes out of the moon with it).
    static void nasce(LivingEntity caster, ServerLevel level, boolean quieto) {
        PowerData data = caster.getData(ModAttachments.POWER);
        int dura = semFim(caster) ? G5_SEM_FIM : usesGearOn(caster) ? G5_TICKS : G5_BOSS_TICKS;
        SubCommon.setState(caster, G5, dura);
        SubCommon.clearState(caster, TINY);
        SubCommon.clearState(caster, TIRED);
        KEEP.remove(caster);
        turnOff(caster, level);
        RECHARGE.remove(caster);
        for (int i = 0; i < 4; i++) {
            data.cooldowns[i] = 0;
        }
        SubNet.send(level, SubNet.LUFFY_G5, caster.getId(), caster.position(), Vec3.ZERO, 1, dura, quieto ? 1 : 0);
        if (!quieto) {
            SubCommon.pose(caster, "luffy.carga5");
            // dum, do-dum, do: the four beats of the start are in it
            MoveSound.loose(level, body(caster), ModSounds.LUFFY_GEAR_5);
        }
        // The drums wake him up (a quarter of his life; a boss less, or its last phase would last as long as the rest).
        caster.heal(caster.getMaxHealth() * (caster instanceof com.starkinhon.battlegroundsmod.boss.SoulBoss ? 0.12f : 0.25f));
        Stamina.refill(caster);
        SubCommon.Guard guard = SubCommon.guard(caster);
        long until = level.getGameTime() + dura;
        Tasks.add(age -> {
            // Stark 2026-11-25: a strong blow or a stun turned the G5 off, so it almost never lasted its time. Only death or
            // changing power ends it now (not an interrupt).
            if (!caster.isAlive() || caster.isRemoved() || !guard.power().equals(caster.getData(ModAttachments.POWER).power)) {
                SubCommon.clearState(caster, G5);
                SubNet.send(level, SubNet.LUFFY_G5, caster.getId(), caster.position(), Vec3.ZERO, 0, 0, 0);
                return true;
            }
            if (!g5(caster)) {
                // the Giant spent what was left of it
                if (!SubCommon.hasState(caster, FOME)) {
                    starve(caster, level);
                }
                return !g5(caster);
            }
            // the Conqueror's haki leaks out of him: whoever is weaker (a lower tier) close by is crushed by it
            if (age % 10 == 0) {
                haki(caster, level);
            }
            // the drums keep beating (two beats, 8 ticks apart)
            if (age > 0 && age % 40 == 0) {
                MoveSound.loose(level, body(caster), ModSounds.LUFFY_GEAR_5_BATE);
            }
            if (level.getGameTime() < until || Gigante.is(caster)) {
                // (the Giant has a clock of his own, and ends the G5 himself)
                return false;
            }
            starve(caster, level);
            return true;
        });
        if (caster instanceof ServerPlayer player) {
            PowerLogic.sync(player);
        }
    }

    // Gear 5's Conqueror's haki: the weaker ones near him (a higher tier number than his) are slowed and weakened, and
    // drawn bent over and shaking (LuffyFx/HakiFx). Refreshed every 10 ticks while the G5 lasts.
    private static void haki(LivingEntity caster, ServerLevel level) {
        int mine = tier(caster);
        double r = 4.5;
        for (LivingEntity e : com.starkinhon.battlegroundsmod.combat.Combat.inRadius(level, caster.position(), r, caster)) {
            if (tier(e) <= mine) {
                continue;
            }
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1, false, false));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 25, 0, false, false));
            SubNet.send(level, SubNet.LUFFY_HAKI, e.getId(), e.position(), Vec3.ZERO, 3, 25, 0);
        }
    }

    private static int tier(LivingEntity e) {
        return e.hasData(ModAttachments.POWER) ? com.starkinhon.battlegroundsmod.power.Tiers.of(e) : com.starkinhon.battlegroundsmod.power.Tiers.HUMANO;
    }

    // The G5 is over: starving, no stamina, slow and weak, no Gears until it passes.
    static void starve(LivingEntity caster, ServerLevel level) {
        if (semFim(caster)) {
            // the Giant is over, not the Gear 5
            g5Ate(caster, level, G5_SEM_FIM, 0);
            return;
        }
        SubCommon.clearState(caster, G5);
        turnOff(caster, level);
        SubCommon.setState(caster, FOME, FOME_TICKS);
        SubNet.send(level, SubNet.LUFFY_G5, caster.getId(), caster.position(), Vec3.ZERO, 2, FOME_TICKS, 0);
        Stamina.exhaust(caster);
        caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, FOME_TICKS, 2, false, true));
        caster.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, FOME_TICKS, 1, false, true));
        caster.addEffect(new MobEffectInstance(MobEffects.HUNGER, FOME_TICKS, 2, false, true));
        caster.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, FOME_TICKS, 1, false, true));
        if (caster instanceof ServerPlayer player) {
            player.getFoodData().setFoodLevel(Math.min(player.getFoodData().getFoodLevel(), 4));
            player.getFoodData().setSaturation(0);
        }
        SubCommon.warn(caster, "luffy.fome_on");
        MoveSound.loose(level, body(caster), ModSounds.LUFFY_GEAR_5_ACABA);
    }

    // ---------- after a move: G3 shrinks him, G4 tires him ----------

    // (the Joy Boy boss only: players and bots pay it once, when the Gear's 30 s end, see gearOver)
    static void after(LivingEntity caster, ServerLevel level, int gear) {
        if (g5(caster) || usesGearOn(caster)) {
            return;
        }
        if (gear == 2) {
            SubCommon.setState(caster, TINY, 44);
            caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 44, 2, false, false));
            caster.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 44, 1, false, false));
            SubNet.send(level, SubNet.LUFFY_AFTER, caster.getId(), caster.position(), Vec3.ZERO, 1, 44, 0);
        } else if (gear == 3) {
            SubCommon.setState(caster, TIRED, 40);
            caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false));
            SubNet.send(level, SubNet.LUFFY_AFTER, caster.getId(), caster.position(), Vec3.ZERO, 2, 40, 0);
        }
    }

    // The Gear 5 lasts this many ticks more (the Giant's own clock); folga = and this if nobody ends it.
    static void g5Ate(LivingEntity caster, ServerLevel level, int ticks, int folga) {
        SubCommon.setState(caster, G5, ticks + folga);
        SubNet.send(level, SubNet.LUFFY_G5, caster.getId(), caster.position(), Vec3.ZERO, 1, ticks, 1);
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        if (caster instanceof com.starkinhon.battlegroundsmod.boss.JoyBoyEntity boss) {
            boss.esquece();
        }
        KEEP.remove(caster);
        ON.remove(caster);
        RECHARGE.remove(caster);
        HOLDING.remove(caster);
        LuffyMoves.forget(caster);
    }
}
