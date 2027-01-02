// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.convidado;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.challenge.ArenaParty;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Stamina;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Tiers;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

// Another mod's characters as guests of this one (Stark 2027-01-02: the six of Souls: End in a tab of the Livro das
// Almas, only when both mods are installed). Nothing of theirs lives here: with no guest mod this class answers "no" to
// everything and the book has no extra tab.
//
// A player is either a fighter of this mod (soul or soulless human) or a guest, never both. A guest's keys, bars, punches
// and skills are the guest mod's; the tier, the health, the arenas, the groups and the camera stay this mod's. What one
// side does to the other (stun, hold, guard, seal) goes through here.
public final class Convidados {
    // In the book and in SelectPower the guests' ids carry this, so they never meet a soul's id.
    public static final String PREFIXO = "convidado.";

    // What the guest mod answers and does for its own characters. Every method here is only about its own side: it never
    // asks this mod back (the two would call each other forever).
    public interface Mod {
        // The character this player is, or "". Works on both sides.
        String de(Player player);

        // Becomes this character ("" = stops being one). False when it can't now (dead, in the middle of a fight).
        boolean escolhe(ServerPlayer player, String id);

        void atordoa(LivingEntity alvo, int ticks, boolean inteiro);

        void esfria(LivingEntity alvo, int ticks);

        // real: only a technique's stun, not the punches' short one.
        boolean atordoado(LivingEntity alvo, boolean real);

        boolean exausto(LivingEntity alvo);

        // Held in place by one of the guest mod's moves (anyone, not only its characters).
        boolean preso(Entity e);

        // Untouchable because of one of the guest mod's moves (anyone). quem null = by nobody at all.
        boolean intocavel(Entity e, Entity quem);

        void interrompe(LivingEntity alvo);

        void sela(LivingEntity alvo, int ticks);

        // What the guard does to a hit from quem: 0 nothing, 1 blocks, 2 parries.
        int guarda(LivingEntity alvo, Entity quem);

        boolean quebraGuarda(LivingEntity alvo, LivingEntity quem);

        boolean bloqueiaAgarrao(LivingEntity alvo, LivingEntity quem);

        // The blow being dealt right now is one of its ults.
        boolean ult(LivingEntity quem);

        // Same group in the guest mod's own groups.
        boolean juntos(Entity a, Entity b);
    }

    private static Mod mod;

    private Convidados() {
    }

    // Called once by the guest mod while it loads.
    public static void entra(Mod m) {
        mod = m;
    }

    public static Mod mod() {
        return mod;
    }

    public static String de(Entity e) {
        return mod != null && e instanceof Player p ? mod.de(p) : "";
    }

    public static boolean e(Entity e) {
        return mod != null && e instanceof Player p && !mod.de(p).isEmpty();
    }

    // The pick of the book. The soul goes only when the guest really came in.
    public static void escolhe(ServerPlayer player, String id) {
        if (mod != null && mod.escolhe(player, id) && !id.isEmpty() && player.getData(ModAttachments.POWER).hasPower()) {
            PowerLogic.clear(player);
        }
    }

    // ------------------------------------------------ asked by this mod

    public static boolean preso(Entity e) {
        return mod != null && mod.preso(e);
    }

    public static boolean intocavel(Entity e, Entity quem) {
        return mod != null && mod.intocavel(e, quem);
    }

    public static boolean ult(LivingEntity quem) {
        return mod != null && mod.ult(quem);
    }

    public static boolean juntos(Entity a, Entity b) {
        return mod != null && a != null && b != null && mod.juntos(a, b);
    }

    // ------------------------------------------------ asked by the guest mod

    public static boolean temAlma(Player p) {
        return p.getData(ModAttachments.POWER).hasPower();
    }

    public static int tier(LivingEntity e) {
        return Tiers.of(e);
    }

    public static void poeTier(ServerPlayer p, int tier) {
        p.getData(ModAttachments.POWER).tier = Tiers.clamp(tier);
        Tiers.apply(p);
        PowerLogic.sync(p);
    }

    public static void largaAlma(ServerPlayer p) {
        PowerLogic.clear(p);
    }

    public static void atordoaAlma(LivingEntity alvo, int ticks, boolean inteiro) {
        Stun.apply(alvo, ticks, inteiro);
    }

    public static void esfriaAlma(LivingEntity alvo, int ticks) {
        Stun.cooldown(alvo, ticks);
    }

    public static boolean almaAtordoada(LivingEntity alvo, boolean real) {
        return real ? Stun.real(alvo) : Stun.is(alvo);
    }

    public static boolean almaExausta(LivingEntity alvo) {
        return Stamina.exhausted(alvo);
    }

    public static boolean presoAqui(Entity e) {
        return Freeze.holds(e);
    }

    public static boolean intocavelAqui(Entity e, Entity quem) {
        return quem == null ? Intangible.own(e) : Intangible.ownBy(e, quem);
    }

    public static int guardaDaAlma(LivingEntity alvo, Entity quem) {
        return Defense.check(alvo, quem).ordinal();
    }

    public static boolean quebraGuardaDaAlma(LivingEntity alvo, LivingEntity quem) {
        return Defense.breakGuard(alvo, quem);
    }

    public static boolean almaBloqueiaAgarrao(LivingEntity alvo, LivingEntity quem) {
        return Defense.blockGrab(alvo, quem);
    }

    public static boolean ultDaAlma(LivingEntity quem) {
        return Defense.ultNow(quem);
    }

    public static boolean carregaUlt(LivingEntity alvo) {
        return PowerLogic.chargesUlt(alvo);
    }

    public static boolean amigos(Entity a, Entity b) {
        return ArenaParty.friendlyHere(a, b);
    }
}
