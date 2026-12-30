// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.List;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.power.Ability;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

// Sung Jinwoo (Solo Leveling), the Shadow Monarch: a divine soul, the strongest of the mod by far (Stark 2026-12-24). Ported
// from the approved preview (forja/jinwoo-kit-v3, https://claude.ai/artifact/WTcNzLduzYfDgdYnNgduHw), which was recorded frame
// by frame (tools/jinwoo/port): the client plays it (client/fx/jw), the server walks the same paths (Roteiro).
//   Slot 1: two daggers, always in hand, fighting like a sword (Adagas).
//   Z Danca das Adagas (Danca): tapped, the storm of cuts; held, he runs through everything where he looks.
//   X Mao do Governante (Mao): a hand of shadow that grabs, follows the aim, slams, throws and crushes.
//   C Maos do Exercito (Maos): the hands from the ground, a real stun he can hit during.
//   V Dominio do Monarca (Dominio): the whole army rises. Shift+V: the purple one, that strengthens it.
//   B Arsenal de Sombras (Arsenal, Sombras): the army. Shift+B Extracao (Extracao): how it grows.
//   Shift+Z Troca de Sombras (Troca), Shift+X Adagas Soltas (Soltas), Shift+C A Queima-Roupa (Queima).
public final class Jinwoo {
    public static final String ID = "jinwoo";
    public static final int COLOR = 0x1E6BFF;
    static final float LIFE = 850f;

    private Jinwoo() {
    }

    public static Power create() {
        return new Power(ID, COLOR, 1.35f, List.of(
                new Ability(0, 0, Danca::use),
                new Ability(300, 0, Mao::use),
                new Ability(500, 0, Maos::use),
                new Ability(4000, 0, Dominio::use),
                new Ability(0, 0, Sombras::use)),
                List.of(new Ability(0, 0, Troca::use), new Ability(0, 0, Soltas::use), new Ability(500, 0, Queima::use),
                        new Ability(4800, 0, Dominio::purple), new Ability(0, 0, Extracao::use)));
    }

    public static void register() {
        Sombras.register(net.neoforged.neoforge.common.NeoForge.EVENT_BUS);
        Extracao.register(net.neoforged.neoforge.common.NeoForge.EVENT_BUS);
        Dominio.register(net.neoforged.neoforge.common.NeoForge.EVENT_BUS);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e) -> {
            if (e.getSource().getEntity() instanceof LivingEntity by && by != e.getEntity() && is(e.getEntity())) {
                Troca.hit(e.getEntity());
                Dominio.fought(e.getEntity());
            }
        });
    }

    // /soul extracao, tests only: 1 every Extraction fails, 2 every one works, 0 as it falls
    public static void force(int how) {
        Extracao.forced = how;
    }

    public static void resetStatics() {
        Adagas.resetStatics();
        Mao.resetStatics();
        Maos.resetStatics();
        Dominio.resetStatics();
        Extracao.resetStatics();
        Sombras.resetStatics();
        Soltas.resetStatics();
        Troca.resetStatics();
    }

    // What his client asks for (JwNet.ASK_*): nothing in it is trusted.
    public static void asked(net.minecraft.server.level.ServerPlayer player, int kind, float[] f, String text) {
        for (float v : f) {
            if (!Float.isFinite(v)) {
                return;
            }
        }
        if (!is(player) || player.isSpectator()) {
            return;
        }
        if (kind == JwNet.ASK_SCROLL && f.length > 0) {
            Mao.scroll(player, f[0]);
            return;
        }
        net.minecraft.server.level.ServerLevel level = player.serverLevel();
        switch (kind) {
            case JwNet.ASK_FOLLOW -> {
                Arsenal.of(player).putBoolean("seguir", f.length > 0 && f[0] > 0);
                player.setData(ModAttachments.ARSENAL, Arsenal.of(player));
                Arsenal.sync(player, false);
            }
            case JwNet.ASK_SKIP -> Extracao.skip(player);
            case JwNet.ASK_OPEN -> Arsenal.sync(player, false);
            case JwNet.ASK_SUMMON -> {
                if (f.length < 3 || !player.isAlive() || lost(player) || com.starkinhon.battlegroundsmod.combat.Stamina.exhausted(player)) {
                    return;
                }
                List<Integer> souls = new java.util.ArrayList<>();
                for (int i = 3; i < f.length; i++) {
                    souls.add((int) f[i]);
                }
                int mask = Sombras.allowed(player, (int) f[2]);
                boolean crowded = Sombras.crowded(player, level, souls);
                if (Sombras.summon(player, level, mask, (int) f[0], (int) f[1], souls, false) == 0) {
                    int wait = Sombras.wait(player, mask, (int) f[0], (int) f[1], souls), locked = (int) f[2] & 255 & ~mask;
                    if (mask == 0 && souls.isEmpty() && f[0] + f[1] < 1 && locked != 0) {
                        no(player, "sem_tier", Sombras.from(Integer.numberOfTrailingZeros(locked)));
                    } else if (crowded) {
                        no(player, "campo_cheio", Sombras.SOULS);
                    } else if (wait > 0) {
                        no(player, "descansa", Sombras.clock(wait));
                    } else {
                        no(player, "ja_em_campo");
                    }
                } else if (crowded) {
                    no(player, "campo_cheio", Sombras.SOULS);
                }
                Arsenal.sync(player, false);
            }
            case JwNet.ASK_RECALL -> {
                int who = f.length == 0 ? 0 : (int) f[0];
                Sombras.back(player, o -> who == 0 || o.uid == who || who == -101 && o.type.equals("soldado") || who == -102 && o.type.equals("mago"));
                Arsenal.sync(player, false);
            }
            case JwNet.ASK_RENAME -> {
                if (f.length > 0) {
                    Arsenal.rename(player, (int) f[0], text);
                }
            }
            case JwNet.ASK_DISCARD -> {
                if (f.length > 1) {
                    Arsenal.discard(player, (int) f[0], (int) f[1]);
                }
            }
            case JwNet.ASK_GROUP -> {
                if (f.length > 1) {
                    Arsenal.group(player, f, text);
                }
            }
            default -> {
            }
        }
    }

    // Stunned, or in somebody's hands.
    static boolean caught(LivingEntity e) {
        return com.starkinhon.battlegroundsmod.combat.Stun.is(e) || com.starkinhon.battlegroundsmod.combat.Freeze.isFrozen(e);
    }

    // What keeps him from calling even them: his mind is not his (Gojo's Infinite Void and the damage it leaves), or his power is
    // locked (sealedUntil: Madara's genjutsu, the Inverted Spear, Hakai).
    private static boolean lost(LivingEntity e) {
        return e.hasEffect(com.starkinhon.battlegroundsmod.ModEffects.BRAIN_DAMAGE) || com.starkinhon.battlegroundsmod.power.PowerLogic.sealed(e)
                || com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid.blocks(e);
    }

    // B, V and Shift+V: he calls his shadows at any moment, held or stunned too (Stark 2026-12-25).
    public static boolean calls(LivingEntity e, int slot) {
        if (slot != 3 && slot != 7 && slot != 11 || !is(e) || com.starkinhon.battlegroundsmod.power.SkillSwap.ref(e, slot) != null) {
            return false;
        }
        // in the middle of a move of his own the domains wait for it
        return e.isAlive() && !e.isSpectator() && !lost(e)
                && (slot == 7 || e.getData(ModAttachments.POWER).busyTicks <= 0 || com.starkinhon.battlegroundsmod.combat.Stun.is(e));
    }

    // A move of his went off: a blow or a skill, not a call.
    public static void used(LivingEntity e, int slot) {
        if (slot != 3 && slot != 7 && slot != 11 && slot != 12 && is(e)) {
            Dominio.fought(e);
        }
    }

    // The second press of a key while the first is still going (power/PowerLogic.tryUse).
    public static boolean press(net.minecraft.server.level.ServerPlayer player, int slot) {
        // riding Kaisel or Tank: a move of his own body gets him off first (the C, the B, the loose daggers and the extraction don't)
        if (player.getVehicle() instanceof SombraEntity && slot != 2 && slot != 7 && slot != Soltas.SLOT && slot != 12
                && (slot < 0 || slot >= player.getData(ModAttachments.POWER).cooldowns.length || player.getData(ModAttachments.POWER).cooldowns[slot] <= 0)) {
            player.stopRiding();
        }
        return is(player) && (slot == Soltas.SLOT && Soltas.call(player) || slot == Troca.SLOT && Troca.again(player));
    }

    static float frac(double share) {
        return (float) (LIFE * share);
    }

    static double rr(double a, double b) {
        return a + SubCommon.RANDOM.nextDouble() * (b - a);
    }

    // A move that can't go off says why (never fail in silence). Always false.
    static boolean no(LivingEntity caster, String key, Object... args) {
        SubCommon.warn(caster, "jinwoo." + key, args);
        return false;
    }

    static void cooldown(LivingEntity caster, int slot, int ticks) {
        if (caster.getData(ModAttachments.POWER).noCooldown) {
            return;
        }
        com.starkinhon.battlegroundsmod.power.SkillSwap.raiseCooldown(caster, ID, slot, ticks);
        if (caster instanceof net.minecraft.server.level.ServerPlayer player) {
            com.starkinhon.battlegroundsmod.power.PowerLogic.sync(player);
        }
    }

    // A player waits longer than a mob, whose waits are in souls_bosses: the four that hold used to come back in 12 to 18 s and could be
    // chained for some 21 (Stark 2026-12-29).
    static void recharge(LivingEntity caster, int slot, int player, int mob) {
        cooldown(caster, slot, caster instanceof net.minecraft.world.entity.player.Player ? player : mob);
    }

    public static boolean is(Entity e) {
        return e instanceof LivingEntity l && l.hasData(ModAttachments.POWER) && ID.equals(l.getData(ModAttachments.POWER).power);
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        Dominio.forget(caster);
        Cerco.forget(caster);
        Troca.forget(caster);
        Sombras.forget(caster);
    }
}
