// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.power.powers.DomainSpace;
import com.starkinhon.battlegroundsmod.power.powers.makima.Almas;
import com.starkinhon.battlegroundsmod.power.powers.makima.Puppets;
import com.starkinhon.battlegroundsmod.power.powers.sub.MoveSound;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Shift+B, the Extraction: whoever he (or a shadow of his) kills leaves a soul over the ground for a while, and close to it he
// orders it up. Anything common becomes a soldier (8 in 10) or a mage and almost never resists; a SubAlma or a divine soul may
// resist, three tries, and comes with who it was and its powers (Stark 2026-12-25).
public final class Extracao {
    private static final int LASTS = 900, MOST = 30;
    // An arena or Dungeon fight won with a strong soul still on the ground waits for him (Stark 2026-12-26: "nao tem tempo direito de
    // extrair as almas em dungeons ou arena, principalmente se falhar"): this long, again from the start after each failure, and
    // then what the end of the scene takes.
    private static final int WAITS = 600, ROSE = 80, LOST = 50;
    private static final double REACH = 18;
    private static final double[] CHANCE = {.95, .50, .25};
    // a strong soul that held on is crushed this long before it bursts, and its shadow comes out of the burst (client/fx/jw/JwAlma.BLOWS)
    private static final int BLOWS = 12, RISES = 11;
    // tests: 1 it always fails, 2 it always works, 0 as it falls (/soul extracao)
    static int forced;

    private static final class Soul {
        final int id;
        LivingEntity lord;
        ServerLevel level;
        Vec3 at;
        // 0 anybody, 1 a SubAlma, 2 a divine soul
        int kind, tries = 3, age;
        String type;
        Component name;
        float height;
        boolean busy;
        // a won fight waits for this one
        boolean held;

        Soul(int id) {
            this.id = id;
        }
    }

    private static final List<Soul> SOULS = new ArrayList<>();
    private static final Map<UUID, Long> SCENE = new HashMap<>();
    private static int next = 1;

    private Extracao() {
    }

    static void register(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST, Extracao::died);
        bus.addListener((ServerTickEvent.Post e) -> tick());
    }

    static void resetStatics() {
        SOULS.clear();
        SCENE.clear();
    }

    private static void died(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel level) || !(e.getSource().getEntity() instanceof LivingEntity by)) {
            return;
        }
        LivingEntity lord = Sombras.ownerOf(by) != null ? Sombras.ownerOf(by) : by;
        if (!Jinwoo.is(lord) || lord == dead || !(dead instanceof Mob) && !(dead instanceof Player) || Sombras.ownerOf(dead) != null || Puppets.isPuppet(dead)
                || dead instanceof OwnableEntity o && o.getOwnerUUID() != null) {
            return;
        }
        Soul s = new Soul(next++);
        s.lord = lord;
        s.level = level;
        s.at = SubCommon.ground(level, dead.position().add(0, .3, 0));
        s.name = dead.getName();
        s.height = dead.getBbHeight();
        if (dead instanceof SoulBoss b) {
            if (b.puppetOwner() != null) {
                return;
            }
            s.kind = b.isBoss() ? 2 : 1;
            s.type = BuiltInRegistries.ENTITY_TYPE.getKey(b.getType()).toString();
        } else if (dead instanceof Player) {
            s.type = Almas.bodyOf(dead.getData(ModAttachments.POWER).power);
            if (s.type != null && net.minecraft.world.entity.EntityType.byString(s.type).map(t -> t.create(level)).orElse(null) instanceof SoulBoss b) {
                s.kind = b.isBoss() ? 2 : 1;
            }
        }
        if (SOULS.stream().filter(q -> q.lord == lord).count() >= MOST) {
            SOULS.stream().filter(q -> q.lord == lord && !q.busy).findFirst().ifPresent(q -> gone(q, 3));
        }
        SOULS.add(s);
        JwNet.send(level, JwNet.SOUL, s.id, s.at, 0, s.kind, s.height, lord.getId());
    }

    private static void gone(Soul s, int how) {
        gone(s, how, how == 4 ? 3 - s.tries : 0);
    }

    // failed: how many times it had held on before giving in, or 1 when it is lost for good
    private static void gone(Soul s, int how, int failed) {
        SOULS.remove(s);
        if (s.held && (how == 4 || failed > 0)) {
            SCENE.put(s.lord.getUUID(), s.level.getGameTime() + (how == 4 ? ROSE : LOST));
        }
        JwNet.send(s.level, JwNet.SOUL, s.id, s.at, how, s.kind, s.height, s.lord.getId(), failed);
    }

    private static void tick() {
        if (SOULS.isEmpty()) {
            return;
        }
        for (Soul s : List.copyOf(SOULS)) {
            if (!s.busy && (++s.age > (s.held ? WAITS : LASTS) || !s.lord.isAlive() || s.lord.isRemoved())) {
                gone(s, 3);
            } else if (s.age % 60 == 0) {
                // for whoever arrives later
                JwNet.send(s.level, JwNet.SOUL, s.id, s.at, 0, s.kind, s.height, s.lord.getId());
            }
            if (s.held && !s.busy && SOULS.contains(s)) {
                within(s);
            }
        }
    }

    // The fight in this player's arena was won: the strong souls that are his wait for him, and the fight's end with them
    // (challenge/ChallengeArenas, challenge/Dungeon). False when there is none, and then nothing changes.
    public static boolean hold(ServerPlayer p) {
        SCENE.remove(p.getUUID());
        for (Soul s : SOULS) {
            if (s.lord == p && s.kind > 0 && s.level == p.level()) {
                s.held = true;
                if (!s.busy) {
                    s.age = 0;
                }
            }
        }
        return waiting(p);
    }

    // Whether the fight's end still has to wait for him.
    public static boolean waiting(ServerPlayer p) {
        if (SOULS.stream().anyMatch(s -> s.held && s.lord == p && s.level == p.level())) {
            return true;
        }
        Long end = SCENE.get(p.getUUID());
        if (end != null && p.level().getGameTime() < end) {
            return true;
        }
        SCENE.remove(p.getUUID());
        return false;
    }

    // He would rather go on without it.
    static void skip(ServerPlayer p) {
        for (Soul s : List.copyOf(SOULS)) {
            if (s.held && !s.busy && s.lord == p) {
                gone(s, 3);
            }
        }
    }

    private static void within(Soul s) {
        if (!(s.lord instanceof ServerPlayer p) || s.level != p.level()) {
            return;
        }
        // who died inside an expansion, or falling, left it where he can't go
        if (p.onGround() && Math.abs(s.at.y - p.getY()) > 24 && !DomainSpace.inside(p)) {
            JwNet.send(s.level, JwNet.SOUL, s.id, s.at, 3, s.kind, s.height, p.getId(), 0);
            int i = SOULS.indexOf(s);
            Soul n = new Soul(next++);
            n.lord = s.lord;
            n.level = s.level;
            n.at = SubCommon.ground(s.level, p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(4)).add(0, .3, 0));
            if (Math.abs(n.at.y - p.getY()) > 6) {
                n.at = p.position();
            }
            n.kind = s.kind;
            n.tries = s.tries;
            n.age = s.age;
            n.type = s.type;
            n.name = s.name;
            n.height = s.height;
            n.held = true;
            SOULS.set(i, n);
            JwNet.send(n.level, JwNet.SOUL, n.id, n.at, 0, n.kind, n.height, p.getId());
            return;
        }
        if (s.age % 20 == 1) {
            double far = s.at.distanceTo(p.position());
            Component skip = Component.keybind("key.soulsbattlegrounds.stretch_sword");
            int left = (WAITS - s.age) / 20 + 1;
            if (far < REACH) {
                say(p, "espera", Component.keybind("key.soulsbattlegrounds.ability_4"), left, skip);
            } else {
                say(p, "espera_longe", (int) far, left, skip);
            }
        }
    }

    // Whether there is a soul close enough to call.
    static boolean any(LivingEntity caster) {
        return SOULS.stream().anyMatch(s -> near(s, caster));
    }

    private static boolean near(Soul s, LivingEntity caster) {
        return s.lord == caster && !s.busy && s.level == caster.level() && s.at.distanceTo(caster.position()) < REACH;
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        List<Soul> all = new ArrayList<>(SOULS.stream().filter(s -> near(s, caster)).toList());
        if (all.isEmpty()) {
            return Jinwoo.no(caster, "sem_morto");
        }
        if (caster instanceof Player && Arsenal.count(Arsenal.of(caster)) >= Arsenal.MOST) {
            return Jinwoo.no(caster, "cheio");
        }
        all.forEach(s -> s.busy = true);
        Vec3 mid = Vec3.ZERO;
        for (Soul s : all) {
            mid = mid.add(s.at.scale(1.0 / all.size()));
        }
        Vec3 d = mid.subtract(caster.position()).multiply(1, 0, 1);
        // only how long he stands there comes out of the recording: his hands are in his pockets (client/fx/jw/JwBolso)
        Cena c = new Cena(caster, level, "extr_comuns").on(caster.position(), JwNet.yaw(d.lengthSqr() < .2 ? net.minecraft.world.phys.Vec3.directionFromRotation(0, caster.getYRot()) : d));
        c.flags |= JwNet.POSE;
        c.skip = 2.3;
        c.free = 4.9;
        c.until = 5;
        c.sounds = false;
        SubCommon.Guard guard = SubCommon.guard(caster);
        c.start();
        MoveSound.own(level, caster.position(), ModSounds.JINWOO_EXTRAI_ORDEM);
        for (Soul s : all) {
            JwNet.send(level, JwNet.SOUL, s.id, s.at, 1, s.kind, s.height, caster.getId());
        }
        Tasks.later(25, () -> {
            if (guard.broken() || !caster.isAlive()) {
                all.forEach(s -> s.busy = false);
                return;
            }
            MoveSound.loose(level, caster.position(), ModSounds.JINWOO_ERGASE);
            for (int i = 0; i < all.size(); i++) {
                Soul s = all.get(i);
                Tasks.later(i * 3, () -> order(caster, s));
            }
        });
        Jinwoo.cooldown(caster, 12, 60);
        return true;
    }

    private static void order(LivingEntity caster, Soul s) {
        s.busy = false;
        if (!SOULS.contains(s) || !caster.isAlive()) {
            return;
        }
        // a stronger soul than his own holds on harder
        double chance = CHANCE[s.kind] * (s.kind == 0 ? 1 : 1.3 - .06 * Tiers.of(caster));
        ServerPlayer p = caster instanceof ServerPlayer q ? q : null;
        if (forced == 0 ? SubCommon.RANDOM.nextDouble() > chance : forced == 1) {
            s.tries--;
            if (s.held) {
                s.age = 0;
            }
            if (s.tries <= 0) {
                gone(s, 3, 1);
                MoveSound.loose(s.level, s.at, ModSounds.JINWOO_EXTRAI_PERDE);
            } else {
                JwNet.send(s.level, JwNet.SOUL, s.id, s.at, 2, s.kind, s.height, caster.getId(), s.tries);
                MoveSound.loose(s.level, s.at, ModSounds.JINWOO_EXTRAI_RESISTE);
            }
            return;
        }
        Vec3 look = caster.position().subtract(s.at);
        float yRot = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
        if (s.type == null) {
            boolean mage = SubCommon.RANDOM.nextInt(5) == 0;
            if (p != null && !Arsenal.troop(p, mage)) {
                gone(s, 3);
                say(p, "cheio");
                return;
            }
            gone(s, 4);
            Sombras.rise(caster, s.level, mage ? SombraEntity.Kind.MAGO : SombraEntity.Kind.SOLDADO, s.at, yRot, SubCommon.RANDOM.nextInt(24), 0, false);
            say(p, mage ? "virou_mago" : "virou_soldado");
        } else {
            int uid = p == null ? 0 : Arsenal.take(p, s.type, s.name.getString());
            if (p != null && uid == 0) {
                gone(s, 3);
                say(p, "cheio");
                return;
            }
            gone(s, 4);
            net.minecraft.nbt.CompoundTag a = new net.minecraft.nbt.CompoundTag();
            a.putInt("u", uid);
            a.putString("t", s.type);
            Runnable rise = () -> {
                boolean up = caster.isAlive() && Sombras.soul(caster, s.level, p == null ? a : Arsenal.soul(Arsenal.of(p), uid), s.at, yRot, false) != null;
                say(p, up ? "virou_sombra" : "virou_guardada", s.name);
                if (p != null) {
                    Arsenal.sync(p, false);
                }
            };
            if (s.tries < 3) {
                Tasks.later(BLOWS, () -> {
                    MoveSound.loose(s.level, s.at, ModSounds.JINWOO_EXTRAI_LEVANTA, 1, .8f);
                    MoveSound.loose(s.level, s.at, ModSounds.JINWOO_DANCA_ESTOURA, 1.6f, s.kind > 1 ? .7f : .85f);
                    MoveSound.loose(s.level, s.at, ModSounds.JINWOO_MAO_ESMAGA, 1.6f, s.kind > 1 ? .75f : .95f);
                });
                Tasks.later(BLOWS + RISES, rise);
                if (p != null) {
                    Arsenal.sync(p, false);
                }
                return;
            }
            rise.run();
        }
        if (MoveSound.paced(s.level, caster, "jwalma", 5)) {
            MoveSound.loose(s.level, s.at, ModSounds.JINWOO_EXTRAI_LEVANTA, 1, MoveSound.vary());
        }
        if (p != null) {
            Arsenal.sync(p, false);
        }
    }

    private static void say(ServerPlayer p, String key, Object... args) {
        if (p != null) {
            p.displayClientMessage(Component.translatable("message.soulsbattlegrounds.jinwoo." + key, args), true);
        }
    }
}
