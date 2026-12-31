// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sukuna;

import java.util.HashSet;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.clash.Clash;
import java.util.Set;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModEffects;
import com.starkinhon.battlegroundsmod.combat.AshKill;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Sight;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Sukuna's Fuga (■開, key C), as in the preview Stark approved on 2026-12-29 (forja/sukuna-remake/site/golpes/flecha.js): fire
// runs down between his fingers, becomes a ball between his palms, stretches into a column, lies down with his body and
// opens into the wide spear head. C starts it (the formation with the cinema camera, client/fx/FugaCinema), then the camera
// comes back to his shoulder and he aims; C again lets it go (HOLD_MAX at most, then it goes by itself). Stark, same day:
// rings of heat leave him while it forms and push away whoever comes near ("ela impede q vc chegue perto"), so only a strong
// hit or a stun cuts it off (part of the cooldown is spent).
// The arrow flies where he aims, faster and faster, bending a little to who was in his aim ("levemente teleguiada"), tearing a
// burning furrow in the ground under it, and bursts once: an egg of fire that opens a crater.
// While it forms, everything within DARK_RADIUS blocks goes dark. Visuals are all client side (client/fx/ult/AtoFlecha, or
// client/fx/FugaRenderer on low quality and with a shader pack); this class only times it, flies the arrow and does the
// damage and the blocks.
public final class Fuga {
    public static final String SKILL = "sukuna.fuga";
    // The preview's timeline in game ticks (poses and track: tools/poses/divinas/sukuna_flecha.js). The arrow is
    // drawn and ready at FIRE_TICK: from there it waits for the second press, HOLD_MAX at most.
    public static final int FIRE_TICK = 186;
    public static final int HOLD_MAX = 80;
    public static final int LENGTH = 220;
    // The flight (v27): the preview's arrow covers 44 blocks in 28 game ticks along u^1.25; the same curve goes on to RANGE.
    private static final double FLY_BLOCKS = 44, FLY_TICKS = 28, FLY_POW = 1.25;
    private static final double RANGE = 96;
    // Whoever is in the crosshair when he starts answers his "Arme-se" with a shocked "!?".
    private static final double TARGET_RANGE = 64;
    private static final int ANSWER_TICK = 26;
    // The fire lights between his fingers, and becomes the ball.
    private static final int SOUND_FINGERS = 16, SOUND_BALL = 46;
    // A cut-off charge keeps this share of the cooldown it had (Stark: "gasta parte da recarga").
    private static final double CUT_COOLDOWN = 0.4;
    // Where his front fist is at the release, in his own frame (facing +z, feet at 0), and how far past it the tip sits.
    private static final Vec3 FIST_LOCAL = new Vec3(-0.06, 1.263, 0.367);
    public static final double TIP_AHEAD = 1.43;
    // The rings of heat (the page's ONDAS): seconds since the start, how strong, how far they get. While he holds the arrow
    // another one leaves every WAVE_HOLD seconds, so nobody walks up to him then either.
    private static final double[][] WAVES = {{2.55, 0.45, 5}, {3.65, 0.6, 6.5}, {4.75, 0.75, 8}, {6.05, 0.8, 9}, {7.4, 1, 12}, {8.5, 0.8, 10}};
    private static final double WAVE_HOLD = 1.5, WAVE_HOLD_FORCE = 0.8, WAVE_HOLD_REACH = 10;
    public static final double WAVE_LIFE = 1.25;
    // Inside his expansion (V or Shift+V) the same key is the arrow that ends it (Stark 2026-12-29: "a destruidora de universos
    // divina"), as in the approved preview (site/golpes/flecha_divina.js): it takes longer to form, its head is as big as a
    // building, AHEAD blocks in front of him, and the burst takes the whole expansion with it.
    public static final String SKILL_GRANDE = "sukuna.fuga_expansao";
    public static final int FIRE_TICK_GRANDE = 276;
    // what START tells the clients: the normal one, in the open expansion, in the closed one's own space
    public static final int NORMAL = 0, ABERTA = 1, FECHADA = 2;
    public static final double AHEAD = 18, HIGH = 2.3;
    private static final double[][] WAVES_GRANDE = {{3.95, 0.5, 9}, {4.95, 0.8, 24}, {8.75, 0.9, 30}, {9.8, 1, 36}, {11.2, 1.4, 60}, {12.6, 1.1, 50}};
    private static final double WAVE_HOLD_GRANDE = 1.9;
    public static final double WAVE_LIFE_GRANDE = 2.1;
    // Seconds after it hits: the dark with one point of light, then the burst; it holds its breath and bursts again; over.
    public static final double DOM = 0.7, SEG = 3.35, BRA = 5;
    private static final double FLY_GRANDE = 76.5, FLY_TICKS_GRANDE = 32, FLY_POW_GRANDE = 1.35, RANGE_GRANDE = 130, BODY_GRANDE = 2.5;
    // The same damage as the normal arrow, in the two bursts: this share in the first.
    private static final double FIRST_SHARE = 0.4;
    // The light homing: only who was within HOME_CONE degrees of the aim when it went, HOME_STEP degrees a tick, HOME_MAX in
    // all, and it goes straight for the last HOME_STOP blocks.
    private static final double HOME_CONE = 10, HOME_STEP = 1.2, HOME_MAX = 15, HOME_STOP = 8;
    // The burst: full damage at the middle, EDGE at RADIUS (the v27 crater, 22 blocks); everyone within FIRE_RADIUS (the
    // dome, 26, and its tongues) catches fire, and whoever dies burning from it is charred like the Katon's.
    private static final double RADIUS = 22, FIRE_RADIUS = 30;
    private static final float DAMAGE_CENTER = 150, DAMAGE_EDGE = 45;
    private static final int BURN_SECONDS = 8;
    // The v27 crater (blocks, Ruin.bowl) and the furrow under the arrow (only where it flies this close to the ground).
    public static final double CRATER_R = 22, CRATER_DEPTH = 9;
    public static final double TRENCH_ABOVE = 3.5, TRENCH_FROM = 3;
    // The crater glows for a while: whoever stands in it keeps catching fire.
    private static final int GLOW_TICKS = 100;
    private static final double GLOW_R = 15;
    // Who is burning from a Fuga, until when (game time): a death by fire then turns them to ash.
    private static final java.util.Map<LivingEntity, Long> BURNING = new java.util.WeakHashMap<>();
    public static final double DARK_RADIUS = 70;

    // Phases sent to the clients (ModPayloads.FugaFx).
    // ERASED: the arrow was pulverized in flight (the hakaizinho): it is gone, wherever it was.
    // TURN: the arrow bends: from pos, amount blocks into its flight, it goes along dir.
    public static final int START = 0, SHOT = 1, HIT = 2, STOP = 3, ERASED = 4, TURN = 5;

    // A charge waiting for its second press: which key started it (a stolen Fuga can sit on another key) and whether it
    // was pressed again (a press before the bow is ready lets it go the moment it is).
    private static final class Hold {
        int slot = -1;
        boolean released;
    }

    private static final java.util.Map<LivingEntity, Hold> HOLDS = new java.util.WeakHashMap<>();
    // His arrow still in the air: {the key it came from, the game time this stops counting}.
    private static final java.util.Map<LivingEntity, long[]> FLYING = new java.util.WeakHashMap<>();

    // The expansion a big arrow is burning: the middle of its floor, how far it goes, V's own space or the world.
    private static final class Palco {
        final Vec3 center;
        final double radius;
        final boolean closed;
        // game time until which the arrow is certainly still at it: each of its ticks pushes it on, so a move cut off in
        // any way at all lets the expansion go
        long alive;

        Palco(Vec3 center, double radius, boolean closed) {
            this.center = center;
            this.radius = radius;
            this.closed = closed;
        }

        void lives(ServerLevel level, int ticks) {
            alive = level.getGameTime() + ticks;
        }
    }

    private static final java.util.Map<LivingEntity, Palco> GRANDES = new java.util.WeakHashMap<>();

    private Fuga() {
    }

    // Whether this one is charging a Fuga (from the start until the arrow goes): nobody teleports to it meanwhile
    // (combat/UltPrep, Stark 2026-12-06).
    public static boolean charging(LivingEntity who) {
        return HOLDS.containsKey(who);
    }

    // His arrow is eating his own expansion, from the press to the end of the burst: its cuts stop and it does not close by
    // itself meanwhile (ShrineDomain, ShrineOpen).
    public static boolean burning(LivingEntity who) {
        Palco p = GRANDES.get(who);
        return p != null && who.level().getGameTime() <= p.alive;
    }

    // The expansion this one has open, or null.
    private static Palco palco(LivingEntity caster) {
        Vec3 closed = ShrineDomain.stage(caster);
        if (closed != null) {
            return new Palco(closed, ShrineDomain.RADIUS, true);
        }
        Vec3 open = ShrineOpen.stage(caster);
        return open == null ? null : new Palco(open, ShrineOpen.RADIUS, false);
    }

    public static int fireTick(boolean grande) {
        return grande ? FIRE_TICK_GRANDE : FIRE_TICK;
    }

    // PowerLogic.tryUse, right after the move started: the key it was started with is the one that lets it go.
    public static void bind(LivingEntity caster, int slot) {
        Hold h = HOLDS.get(caster);
        if (h != null && h.slot < 0) {
            h.slot = slot;
        }
    }

    // PowerLogic.tryUse, before anything else: the same key again while the arrow is forming lets it go. True when the
    // press was taken (no new move, no cooldown message).
    public static boolean press(LivingEntity caster, int slot) {
        long[] fly = FLYING.get(caster);
        if (fly != null && fly[0] == slot && caster.level().getGameTime() < fly[1]) {
            // (only without a cooldown: a new one would take over the arrow still in the air)
            return true;
        }
        Hold h = HOLDS.get(caster);
        if (h == null || (h.slot >= 0 && h.slot != slot)) {
            return false;
        }
        h.released = true;
        return true;
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        PowerData data = caster.getData(ModAttachments.POWER);
        // A bot or boss shoots at its own target (it has no second press): the one it fights, else what it looks at.
        LivingEntity seen = Combat.raycastTarget(caster, TARGET_RANGE);
        if (caster instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() != null && Combat.isTarget(mob.getTarget(), caster)
                && mob.getTarget().distanceTo(caster) <= RANGE) {
            seen = mob.getTarget();
        }
        LivingEntity answer = seen;
        boolean bot = !(caster instanceof net.minecraft.server.level.ServerPlayer);
        com.starkinhon.battlegroundsmod.boss.BossFalas.line(caster, "fala.soulsbattlegrounds.sukuna.fuga", com.starkinhon.battlegroundsmod.boss.BossFalas.colors(com.starkinhon.battlegroundsmod.power.powers.Sukuna.ID));
        String power = data.power;
        int interrupts = data.interrupts;
        Palco palco = palco(caster);
        boolean grande = palco != null;
        int fire = fireTick(grande), longest = fire + HOLD_MAX;
        int fingers = grande ? 64 : SOUND_FINGERS, ball = grande ? 76 : SOUND_BALL;
        data.busyTicks = longest + 6;
        // Rooted while the arrow forms (he can still turn to aim), free again right after the release.
        caster.addEffect(new MobEffectInstance(ModEffects.ENRAIZADO, longest + 4, 0, false, false, false));
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster, new ModPayloads.PlaySkillAnimation(caster.getId(), grande ? SKILL_GRANDE : SKILL, false));
        if (grande) {
            palco.lives(level, 10);
            GRANDES.put(caster, palco);
        } else {
            GRANDES.remove(caster);
        }
        send(caster, START, caster.position(), caster.getLookAngle(), !grande ? NORMAL : palco.closed ? FECHADA : ABERTA);
        // The fire's voice from the moment it turns into a ball: it dies away with the release or the cut.
        int[] voice = {0};
        Hold hold = new Hold();
        HOLDS.put(caster, hold);
        java.util.ArrayDeque<Vec3> track = new java.util.ArrayDeque<>();
        Tasks.add(tick -> {
            PowerData now = caster.getData(ModAttachments.POWER);
            boolean apagou = grande && palco(caster) == null;
            if (grande) {
                palco.lives(level, 10);
            }
            if (!caster.isAlive() || caster.isRemoved() || !power.equals(now.power) || now.interrupts != interrupts || apagou) {
                HOLDS.remove(caster);
                MoveSound.release(level, voice[0]);
                caster.removeEffect(ModEffects.ENRAIZADO);
                send(caster, STOP, caster.position(), Vec3.ZERO);
                GRANDES.remove(caster);
                if (caster.isAlive() && power.equals(now.power) && (now.interrupts != interrupts || apagou)) {
                    cutCooldown(caster, now, hold.slot);
                }
                return true;
            }
            if (tick == fingers) {
                MoveSound.own(level, Combat.center(caster), ModSounds.SUKUNA_FUGA_ABRE);
            } else if (tick == ball) {
                voice[0] = MoveSound.held(level, Combat.center(caster), ModSounds.SUKUNA_FUGA_CARGA, 1);
            }
            if (tick == ANSWER_TICK && answer != null && answer.isAlive() && !answer.isRemoved() && Combat.isTarget(answer, caster)) {
                com.starkinhon.battlegroundsmod.boss.BossFalas.line(answer, "fala.soulsbattlegrounds.sukuna.fuga_resposta",
                        com.starkinhon.battlegroundsmod.boss.BossFalas.colors(answer.getData(ModAttachments.POWER).power));
            }
            if (bot && answer != null && answer.isAlive() && !answer.isRemoved()) {
                // a bot keeps turned to its target while it charges (the arrow is drawn the way it faces) and keeps
                // track of how it moves, to shoot where it will be
                face(caster, answer);
                track.addLast(answer.position());
                if (track.size() > 6) {
                    track.removeFirst();
                }
            }
            heat(caster, level, tick, grande);
            if (tick < fire) {
                return false;
            }
            if (!bot && !hold.released && tick < longest) {
                // Drawn and waiting: the prompt and how long it still holds.
                if ((tick - fire) % 4 == 0) {
                    prompt((net.minecraft.server.level.ServerPlayer) caster, longest - tick, hold.slot);
                }
                return false;
            }
            HOLDS.remove(caster);
            MoveSound.release(level, voice[0]);
            caster.removeEffect(ModEffects.ENRAIZADO);
            now.busyTicks = Math.min(now.busyTicks, 6);
            if (!bot) {
                ((net.minecraft.server.level.ServerPlayer) caster).displayClientMessage(net.minecraft.network.chat.Component.empty(), true);
            }
            // the bow pose waiting at its "soltar" mark plays the loose
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(caster,
                    new ModPayloads.PlaySkillAnimation(caster.getId(), ModPayloads.PlaySkillAnimation.RELEASE, false));
            Vec3 aimAt = bot && answer != null && answer.isAlive() && !answer.isRemoved() ? lead(caster, answer, track) : null;
            FLYING.put(caster, new long[] {hold.slot, level.getGameTime() + 80});
            if (grande) {
                shootGrande(caster, level, aimAt, palco);
            } else {
                shoot(caster, level, aimAt);
            }
            return true;
        });
        return true;
    }

    // The ring of heat number i, or null when there is none: {seconds since the start, strength, reach}.
    public static double[] wave(boolean grande, int i) {
        double[][] all = grande ? WAVES_GRANDE : WAVES;
        if (i < all.length) {
            return all[i];
        }
        double at = all[all.length - 1][0] + (i - all.length + 1) * (grande ? WAVE_HOLD_GRANDE : WAVE_HOLD);
        return at * 20 > fireTick(grande) + HOLD_MAX ? null : new double[] {at, WAVE_HOLD_FORCE, grande ? 40 : WAVE_HOLD_REACH};
    }

    // How far from him a ring with this reach is, this many seconds after it left.
    public static double waveRadius(boolean grande, double reach, double age) {
        return 0.55 + reach * (1 - Math.exp(-age * (grande ? 1.5 : 3.1)));
    }

    // Each ring shoves whoever it goes over, away from him: no damage and no stun.
    private static void heat(LivingEntity caster, ServerLevel level, int tick, boolean grande) {
        double now = tick / 20.0;
        for (int i = 0; wave(grande, i) != null; i++) {
            double[] w = wave(grande, i);
            double age = now - w[0];
            if (age <= 0 || age > (grande ? WAVE_LIFE_GRANDE : WAVE_LIFE)) {
                continue;
            }
            double from = age <= 0.05 ? 0 : waveRadius(grande, w[2], age - 0.05) - 0.3, to = waveRadius(grande, w[2], age) + 0.3;
            double left = w[2] + 0.55 - to;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(to, grande ? 6 : 3, to), e -> Combat.isTarget(e, caster))) {
                double d = Math.sqrt(e.distanceToSqr(caster.getX(), e.getY(), caster.getZ()));
                if (d >= from && d <= to) {
                    // enough to carry them to about where the ring dies
                    Combat.pushFrom(e, caster.position(), Math.min(2.6, 0.3 + 0.35 * w[1] + 0.09 * Math.max(0, left)), 0.22 + 0.16 * w[1]);
                }
            }
        }
    }

    // Turns a bot to its target, a few degrees a tick (it does not snap round).
    private static void face(LivingEntity caster, LivingEntity target) {
        Vec3 to = target.position().subtract(caster.position());
        float want = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90;
        float yaw = caster.getYHeadRot() + Mth.clamp(Mth.wrapDegrees(want - caster.getYHeadRot()), -12, 12);
        caster.setYRot(yaw);
        caster.setYHeadRot(yaw);
        caster.setYBodyRot(yaw);
    }

    // Where a bot shoots: the target's middle plus how it has been moving (the last ticks) times the arrow's time to get there.
    private static Vec3 lead(LivingEntity caster, LivingEntity target, java.util.ArrayDeque<Vec3> track) {
        Vec3 at = Combat.center(target);
        if (track.size() < 2) {
            return at;
        }
        Vec3 v = track.peekLast().subtract(track.peekFirst()).scale(1.0 / (track.size() - 1));
        double d = at.distanceTo(caster.getEyePosition());
        double ticks = FLY_TICKS * Math.pow(Math.min(d, RANGE) / FLY_BLOCKS, 1 / FLY_POW);
        return at.add(v.x * ticks, 0, v.z * ticks);
    }

    // "Aperte C pra soltar" with what is left of the hold as a bar (the preview's prompt).
    private static void prompt(net.minecraft.server.level.ServerPlayer player, int left, int slot) {
        int bars = Mth.clamp(Math.round(10f * left / HOLD_MAX), 0, 10);
        net.minecraft.network.chat.MutableComponent bar = net.minecraft.network.chat.Component.literal("▮".repeat(bars)).withStyle(st -> st.withColor(0xFF8A30))
                .append(net.minecraft.network.chat.Component.literal("▮".repeat(10 - bars)).withStyle(st -> st.withColor(0x3A1510)));
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.soulsbattlegrounds.fuga_soltar",
                net.minecraft.network.chat.Component.keybind(key(player, slot)).withStyle(st -> st.withColor(0xFFB347)), bar), true);
    }

    // The key name of a skill slot (the HUD's): C unless the Fuga sits on another key.
    private static String key(LivingEntity caster, int slot) {
        com.starkinhon.battlegroundsmod.power.Power power = com.starkinhon.battlegroundsmod.power.Powers.get(caster.getData(ModAttachments.POWER).power);
        int k = power == null || slot < 0 ? 2 : power.slotKey(slot);
        String[] names = {"ability_1", "ability_2", "ability_3", "ultimate", "ability_4"};
        return "key.soulsbattlegrounds." + names[Mth.clamp(k, 0, 4)];
    }

    // Cut off by a strong hit or a stun: the cooldown it set is only partly spent.
    private static void cutCooldown(LivingEntity caster, PowerData data, int slot) {
        int s = slot < 0 ? 2 : slot;
        if (s >= data.cooldowns.length) {
            return;
        }
        data.cooldowns[s] = (int) Math.round(data.cooldowns[s] * CUT_COOLDOWN);
        if (caster instanceof net.minecraft.server.level.ServerPlayer player) {
            com.starkinhon.battlegroundsmod.power.PowerLogic.sync(player);
        }
    }

    // The arrow in the air.
    private static final class Flight {
        Vec3 at, way;
        // blocks flown, degrees turned so far
        double flown, turned;
        LivingEntity prey;
        // the furrow is cut from here on (null: nothing waits)
        Vec3 cut;
    }

    // The release: the arrow flies where he aims (a bot: at its target), stopped by the first body or block on its way.
    // Where it flies close to the ground it tears a furrow under it (real blocks, opened with its tip).
    private static void shoot(LivingEntity caster, ServerLevel level, Vec3 botAim) {
        float yaw = caster.getYHeadRot();
        Vec3 tip = caster.position().add(FIST_LOCAL.yRot(-yaw * Mth.DEG_TO_RAD)).add(caster.getLookAngle().scale(TIP_AHEAD));
        Vec3 eye = caster.getEyePosition();
        Vec3 aimEnd = eye.add(caster.getLookAngle().scale(RANGE));
        var sight = Sight.clip(level, new ClipContext(eye, aimEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        Vec3 aim = botAim != null ? botAim : sight.getType() == HitResult.Type.MISS ? aimEnd : sight.getLocation();
        Vec3 dir = aim.subtract(tip);
        // pressed against a wall the tip is already past the point he aims at: it goes where he looks
        dir = dir.lengthSqr() < 1.0E-4 || dir.dot(caster.getLookAngle()) <= 0 ? caster.getLookAngle() : dir.normalize();
        Flight f = new Flight();
        f.at = tip;
        f.way = dir;
        f.prey = prey(caster, level, tip, dir);
        send(caster, SHOT, tip, dir);
        MoveSound.loose(level, tip, ModSounds.SUKUNA_FUGA_SOLTA);
        // Clash de poderes (Stark 2026-11-21): the clients fly the arrow, so they also stop it and move it with the
        // clash (client/fx/ClashFx); erased by the clash, it ends with no burst of its own. Pulverized by a hakaizinho
        // (Stark 2026-12-03), the clients drop the arrow and its darkness fades.
        Destructible.Attack arrow = Destructible.trackClash(level, caster, tip, 0.9, () -> send(caster, ERASED, f.at, Vec3.ZERO))
                .hakai().clash(Clash.DIVINA_TECNICA, 0xFF5A1E, 18f);
        java.util.Set<Long> dug = new HashSet<>();
        Tasks.add(tick -> {
            if (arrow.gone()) {
                return true;
            }
            if (home(f)) {
                send(caster, TURN, f.at, f.way, (float) f.flown);
            }
            double b = Math.min(flown(tick), RANGE);
            boolean last = b >= RANGE;
            Vec3 from = f.at, to = from.add(f.way.scale(b - f.flown));
            f.flown = b;
            var wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
            Vec3 end = wall.getType() == HitResult.Type.MISS ? to : wall.getLocation();
            LivingEntity body = Combat.alongLine(level, from, end, 0.7, caster).stream()
                    .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(from))).orElse(null);
            // Gilgamesh's ship is a body in the way too (Stark 2026-12-28: the arrow went through it): it goes down with it.
            Vimana ship = Vimana.onLine(level, from, body != null ? Combat.center(body) : end, 0.7, caster);
            if (ship != null) {
                Vec3 at = ship.crossed(from, body != null ? Combat.center(body) : end, 0.7);
                arrow.move(at);
                arrow.end();
                explode(caster, level, at, f.way);
                ship.bringDown();
                return true;
            }
            arrow.move(end);
            f.at = end;
            if (f.cut == null && b > TRENCH_FROM) {
                f.cut = from;
            }
            if (f.cut != null && furrow(level, f.cut, body != null ? Combat.center(body) : end, dug)) {
                f.cut = end;
            }
            if (body != null) {
                arrow.end();
                explode(caster, level, Combat.center(body).add(0, -0.4, 0), f.way);
                return true;
            }
            if (wall.getType() != HitResult.Type.MISS || last) {
                arrow.end();
                explode(caster, level, end.subtract(f.way.scale(0.3)), f.way);
                return true;
            }
            return false;
        });
    }

    // Blocks flown by the big one after this many ticks.
    public static double flownGrande(double ticks) {
        return ticks <= 0 ? 0 : FLY_GRANDE * Math.pow(ticks / FLY_TICKS_GRANDE, FLY_POW_GRANDE);
    }

    // The burst grows in jolts (0 to 1), this many seconds after it opened: it cracks, swells, tears again.
    public static double swell(double q) {
        return 0.13 * jolt(q, 0, 0.5) + 0.05 * Mth.clamp(q / 2.5, 0, 1) + 0.27 * jolt(q, 0.62, 0.95) + 0.24 * jolt(q, 1.3, 1.1) + 0.31 * jolt(q, 1.95, 1);
    }

    public static double jolt(double q, double from, double lasts) {
        return q > from ? 1 - Math.pow(1 - Mth.clamp((q - from) / lasts, 0, 1), 2.6) : 0;
    }

    // The big one: its head hangs AHEAD of him at his own height and goes where he aims, through everybody, until it meets a
    // body, a wall or the end of the expansion.
    private static void shootGrande(LivingEntity caster, ServerLevel level, Vec3 botAim, Palco palco) {
        Vec3 look = caster.getLookAngle(), tip = caster.position().add(Vec3.directionFromRotation(0, caster.getYHeadRot()).scale(AHEAD)).add(0, HIGH, 0);
        Vec3 eye = caster.getEyePosition(), aimEnd = eye.add(look.scale(RANGE_GRANDE));
        var sight = Sight.clip(level, new ClipContext(eye, aimEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        Vec3 aim = botAim != null ? botAim : sight.getType() == HitResult.Type.MISS ? aimEnd : sight.getLocation(), dir = aim.subtract(tip);
        dir = dir.lengthSqr() < 1 || dir.dot(look) <= 0 ? look : dir.normalize();
        Flight f = new Flight();
        f.at = tip;
        f.way = dir;
        f.prey = prey(caster, level, tip, dir);
        send(caster, SHOT, tip, dir);
        MoveSound.loose(level, tip, ModSounds.SUKUNA_FUGA_SOLTA);
        Destructible.Attack arrow = Destructible.trackClash(level, caster, tip, 3, () -> {
            send(caster, ERASED, f.at, Vec3.ZERO);
            GRANDES.remove(caster, palco);
        }).hakai().clash(Clash.DIVINA_TECNICA, 0xFF5A1E, 18f);
        double end = palco.radius - (palco.closed ? 2 : 6);
        java.util.Set<Long> dug = new HashSet<>();
        Tasks.add(tick -> {
            if (arrow.gone()) {
                GRANDES.remove(caster, palco);
                return true;
            }
            // (long: a clash may hold it in the air for a while)
            palco.lives(level, 100);
            if (home(f)) {
                send(caster, TURN, f.at, f.way, (float) f.flown);
            }
            double b = Math.min(flownGrande(tick), RANGE_GRANDE);
            Vec3 from = f.at, to = from.add(f.way.scale(b - f.flown));
            f.flown = b;
            var wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
            Vec3 at = wall.getType() == HitResult.Type.MISS ? to : wall.getLocation();
            LivingEntity body = Combat.alongLine(level, from, at, BODY_GRANDE, caster).stream()
                    .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(from))).orElse(null);
            Vimana ship = Vimana.onLine(level, from, body != null ? Combat.center(body) : at, BODY_GRANDE, caster);
            if (body != null || ship != null) {
                at = ship != null ? ship.crossed(from, body != null ? Combat.center(body) : at, BODY_GRANDE) : Combat.center(body);
            }
            arrow.move(at);
            f.at = at;
            if (f.cut == null) {
                f.cut = from;
            }
            if (!palco.closed && furrowGrande(level, f.cut, at, palco.center.y, dug)) {
                f.cut = at;
            }
            boolean out = at.subtract(palco.center).horizontalDistance() > end && at.subtract(palco.center).dot(f.way) > 0;
            if (body != null || ship != null || wall.getType() != HitResult.Type.MISS || out || b >= RANGE_GRANDE || at.y < palco.center.y - 4) {
                arrow.end();
                burst(caster, level, at, f.way, palco);
                if (ship != null) {
                    ship.bringDown();
                }
                return true;
            }
            return false;
        });
    }

    // The trench of the big one: as wide as its head, down to where its lower edge passes.
    private static boolean furrowGrande(ServerLevel level, Vec3 from, Vec3 to, double floor, java.util.Set<Long> dug) {
        if (from.distanceToSqr(to) < 4) {
            return false;
        }
        double low = (from.y + to.y) / 2 - HIGH - floor;
        if (low < 5 && low > -6) {
            com.starkinhon.battlegroundsmod.combat.Ruin.trench(level, from, to, 6.5, 5.5 - low, 1, 0, com.starkinhon.battlegroundsmod.combat.Ruin.opts().scorch(1).lip(1).done(dug));
        }
        return true;
    }

    // It hits: everything goes dark but one point, everyone in the expansion is held, and it bursts twice, over all of it.
    // When it is over the expansion is gone too; in the open one the ground is left as a shallow bowl of glass.
    private static void burst(LivingEntity caster, ServerLevel level, Vec3 at, Vec3 way, Palco palco) {
        Vec3 mid = palco.center, hit = new Vec3(at.x, mid.y, at.z);
        send(caster, HIT, hit, mid);
        int open = (int) Math.round(DOM * 20), again = (int) Math.round((DOM + SEG) * 20), over = (int) Math.round((DOM + BRA) * 20);
        Set<LivingEntity> held = new HashSet<>(), burnt = new HashSet<>();
        java.util.List<Runnable> holds = new java.util.ArrayList<>();
        for (LivingEntity v : inside(caster, level, palco)) {
            held.add(v);
            Vimana.bringDown(v);
            holds.add(com.starkinhon.battlegroundsmod.combat.Freeze.holdLoose(v, over, spot -> spot));
        }
        if (caster.isAlive()) {
            caster.getData(ModAttachments.POWER).busyTicks = over;
            holds.add(com.starkinhon.battlegroundsmod.combat.Freeze.holdLookFree(caster, over));
        }
        Vec3 feet = caster.position();
        long burnUntil = level.getGameTime() + over + BURN_SECONDS * 20L;
        Tasks.addLasting(tick -> {
            double q = tick / 20.0 - DOM;
            palco.lives(level, 10);
            if (tick == open || tick == again) {
                MoveSound.loose(level, tick == open ? hit : mid, ModSounds.SUKUNA_FUGA_EXPLODE);
            }
            if (tick == open && !palco.closed) {
                com.starkinhon.battlegroundsmod.combat.Ruin.glass(level, mid, palco.radius, feet, age -> palco.radius * 1.035 * swell(age / 20.0), hit);
            }
            if (q > 0 && tick < again) {
                double k = swell(q), r = palco.radius * 1.035 * k;
                Vec3 c = hit.lerp(mid, Math.min(1, k));
                for (LivingEntity v : inside(caster, level, palco)) {
                    if (v.position().subtract(c).horizontalDistance() <= r && burnt.add(v)) {
                        burn(caster, v, hit, FIRST_SHARE, burnUntil);
                    }
                }
            }
            if (tick == again) {
                for (LivingEntity v : inside(caster, level, palco)) {
                    burn(caster, v, hit, burnt.contains(v) ? 1 - FIRST_SHARE : 1, burnUntil);
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, over - again + 40, 1));
                }
            }
            if (tick < over) {
                return false;
            }
            holds.forEach(Runnable::run);
            for (LivingEntity v : held) {
                if (v.isAlive()) {
                    v.resetFallDistance();
                    Combat.push(v, v.position().subtract(hit).lengthSqr() < 0.01 ? way : v.position().subtract(hit), 0.9, 0.5);
                }
            }
            GRANDES.remove(caster, palco);
            if (palco.closed) {
                ShrineDomain.consume(caster);
            } else {
                ShrineOpen.consume(caster);
            }
            return true;
        }, () -> {
            holds.forEach(Runnable::run);
            GRANDES.remove(caster, palco);
        });
    }

    // Everyone the expansion holds: in the same space as him, over its floor.
    private static java.util.List<LivingEntity> inside(LivingEntity caster, ServerLevel level, Palco palco) {
        java.util.List<LivingEntity> out = new java.util.ArrayList<>();
        for (LivingEntity v : Combat.inRadius(level, palco.center, palco.radius + (palco.closed ? 4 : 0), caster)) {
            boolean away = palco.closed ? ShrineDomain.apart(caster, v) : ShrineOpen.elsewhere(v);
            if (!away && Combat.isTarget(v, caster)) {
                out.add(v);
            }
        }
        return out;
    }

    private static void burn(LivingEntity caster, LivingEntity v, Vec3 hit, double share, long until) {
        double d = Math.min(1, v.position().subtract(hit).horizontalDistance() / RADIUS);
        v.igniteForSeconds(BURN_SECONDS);
        BURNING.put(v, until);
        AshKill.hurt(caster, v, (float) (share * Mth.lerp(d, DAMAGE_CENTER, DAMAGE_EDGE)));
    }

    // Who the arrow bends to: the one closest to the line he aimed, within HOME_CONE degrees of it and in sight.
    private static LivingEntity prey(LivingEntity caster, ServerLevel level, Vec3 tip, Vec3 dir) {
        LivingEntity best = null;
        double near = Math.cos(Math.toRadians(HOME_CONE));
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(tip, tip.add(dir.scale(RANGE))).inflate(18),
                e -> Combat.isTarget(e, caster))) {
            Vec3 to = Combat.center(e).subtract(tip);
            double far = to.length();
            if (far < HOME_STOP || far > RANGE) {
                continue;
            }
            double dot = to.dot(dir) / far;
            if (dot > near && level.clip(new ClipContext(tip, tip.add(to), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getType() == HitResult.Type.MISS) {
                near = dot;
                best = e;
            }
        }
        return best;
    }

    // One tick of the light homing. True when the way changed.
    private static boolean home(Flight f) {
        if (f.prey == null) {
            return false;
        }
        Vec3 to = f.prey.isAlive() && !f.prey.isRemoved() ? Combat.center(f.prey).subtract(f.at) : Vec3.ZERO;
        double far = to.length();
        if (far < HOME_STOP || f.turned >= HOME_MAX || to.dot(f.way) < 0.7 * far) {
            f.prey = null;
            return false;
        }
        Vec3 want = to.scale(1 / far);
        double off = Math.toDegrees(Math.acos(Mth.clamp(want.dot(f.way), -1, 1)));
        if (off < 0.05) {
            return false;
        }
        double step = Math.min(off, Math.min(HOME_STEP, HOME_MAX - f.turned));
        Vec3 side = want.subtract(f.way.scale(want.dot(f.way))).normalize();
        f.way = f.way.scale(Math.cos(Math.toRadians(step))).add(side.scale(Math.sin(Math.toRadians(step)))).normalize();
        f.turned += step;
        return true;
    }

    // The furrow under a stretch of the flight, where the arrow is within TRENCH_ABOVE blocks of the ground
    // (the preview's sulco: about two blocks deep, scorched, its lips torn up). dug keeps the columns already cut.
    // False while the stretch is still too short to cut.
    private static boolean furrow(ServerLevel level, Vec3 from, Vec3 to, java.util.Set<Long> dug) {
        if (from.distanceToSqr(to) < 0.25) {
            return false;
        }
        if (!com.starkinhon.battlegroundsmod.combat.BlockRules.canBreak(level)) {
            return true;
        }
        // the stretch is cut where its middle flies low enough (the arrow's height over the column under it)
        Vec3 mid = from.add(to).scale(0.5);
        int x = Mth.floor(mid.x), z = Mth.floor(mid.z);
        if (!level.hasChunk(x >> 4, z >> 4)) {
            return true;
        }
        double above = mid.y - (com.starkinhon.battlegroundsmod.combat.Ruin.ground(level, x, z) + 1);
        if (above >= -1 && above <= TRENCH_ABOVE) {
            com.starkinhon.battlegroundsmod.combat.Ruin.trench(level, from, to, 1.6, 2.4, 1, 0,
                    com.starkinhon.battlegroundsmod.combat.Ruin.opts().scorch(1).lip(1).done(dug));
        }
        return true;
    }

    // Blocks flown after this many ticks of flight.
    public static double flown(double ticks) {
        return ticks <= 0 ? 0 : FLY_BLOCKS * Math.pow(ticks / FLY_TICKS, FLY_POW);
    }

    private static void explode(LivingEntity caster, ServerLevel level, Vec3 at, Vec3 way) {
        // The burst sits on the ground under where it hit when the ground is close (the dome grows out of the floor).
        var floor = level.clip(new ClipContext(at, at.add(0, -3, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        boolean grounded = floor.getType() != HitResult.Type.MISS;
        Vec3 center = grounded ? floor.getLocation().add(0, 0.2, 0) : at;
        send(caster, HIT, center, way);
        MoveSound.loose(level, center, ModSounds.SUKUNA_FUGA_EXPLODE);
        Set<LivingEntity> hit = new HashSet<>(Combat.inRadius(level, center, RADIUS, caster));
        // Everyone near enough catches fire, inside the blast or not.
        long burnUntil = level.getGameTime() + BURN_SECONDS * 20L + 40;
        for (LivingEntity near : Combat.inRadius(level, center, FIRE_RADIUS, caster)) {
            near.igniteForSeconds(BURN_SECONDS);
            BURNING.put(near, burnUntil);
        }
        for (LivingEntity target : hit) {
            double d = Math.min(1, Combat.center(target).distanceTo(center) / RADIUS);
            float damage = (float) Mth.lerp(d, DAMAGE_CENTER, DAMAGE_EDGE);
            AshKill.hurt(caster, target, damage);
            target.igniteForSeconds(BURN_SECONDS);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            Vec3 out = target.position().subtract(center);
            out = new Vec3(out.x, 0, out.z).lengthSqr() < 0.01 ? way : out;
            Combat.push(target, out, 2.2 * (1 - 0.5 * d), 0.9 * (1 - 0.4 * d));
        }
        // The ground opens into the v27 crater (gamerule soulsBlockDestruction), its front running out with the dome
        // (the preview's 12 preview ticks): scorched in the middle, the rim lifted. In the air (a wall, a body up high)
        // the blast eats a ball out of what it hit instead.
        if (grounded) {
            com.starkinhon.battlegroundsmod.combat.Ruin.bowl(level, center.x, center.z, CRATER_R, CRATER_DEPTH, 24, 0,
                    com.starkinhon.battlegroundsmod.combat.Ruin.opts().rim(0.22).scorch(0.55).base(Math.floor(center.y) - 1));
        } else {
            JjCommon.crater(level, center, 9, 4.5, 50);
        }
        // Whoever stays in the crater while it glows keeps burning.
        Tasks.add(tick -> {
            if (tick % 20 != 0) {
                return tick >= GLOW_TICKS;
            }
            for (LivingEntity near : Combat.inRadius(level, center, GLOW_R, caster)) {
                near.igniteForSeconds(3);
                BURNING.put(near, level.getGameTime() + 100);
            }
            return tick >= GLOW_TICKS;
        });
    }

    // A death while burning from a Fuga (LivingDeathEvent, combat/SkillStop): charred like the Katon's, not the normal death.
    public static void onDeath(LivingEntity dead, net.minecraft.world.damagesource.DamageSource source) {
        Long until = BURNING.remove(dead);
        if (until == null || dead.level().getGameTime() > until || !source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
            return;
        }
        com.starkinhon.battlegroundsmod.combat.CustomDeath.mark(dead);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(dead, new ModPayloads.AshDeath(dead.getId()));
    }

    private static void send(LivingEntity caster, int phase, Vec3 pos, Vec3 dir) {
        send(caster, phase, pos, dir, 0);
    }

    private static void send(LivingEntity caster, int phase, Vec3 pos, Vec3 dir, float amount) {
        if (phase == HIT || phase == STOP) {
            FLYING.remove(caster);
        }
        // Everyone who can see the darkness hears about it (the tracking range is shorter than its 70 blocks).
        ModPayloads.FugaFx msg = new ModPayloads.FugaFx(caster.getId(), phase, pos, dir, amount);
        Vec3 c = phase == START || phase == STOP ? caster.position() : pos;
        Palco palco = GRANDES.get(caster);
        if (palco != null) {
            // everyone who can see that expansion: up in the closed one's own space, or in the world round the open one
            for (net.minecraft.server.level.ServerPlayer p : Combat.level(caster).players()) {
                if (p == caster || (palco.closed ? !ShrineDomain.apart(caster, p) && ShrineDomain.insideAny(p) : !ShrineOpen.elsewhere(p) && p.position().distanceTo(palco.center) < 420)) {
                    PacketDistributor.sendToPlayer(p, msg);
                }
            }
            return;
        }
        PacketDistributor.sendToPlayersNear(Combat.level(caster), null, c.x, c.y, c.z, DARK_RADIUS + 40, msg);
    }
}
