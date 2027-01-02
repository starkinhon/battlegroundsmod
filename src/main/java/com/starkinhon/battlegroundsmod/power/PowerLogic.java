// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.CombatMode;
import com.starkinhon.battlegroundsmod.combat.DashAttack;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.combat.Melee;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.Susanoo;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// Server-side rules: using abilities, ult charge, picking a power.
public final class PowerLogic {
    private static final float ULT_PASSIVE_PER_TICK = 0.03f;
    private static final float ULT_PER_DAMAGE = 2.0f;
    // Most of the ult one hit can give: a big skill no longer refills it in one go (Destruction Touch gave the whole bar).
    private static final float ULT_MAX_PER_HIT = 15f;
    private static final int SYNC_INTERVAL = 4;
    private static final int SLOW_SYNC = 20;

    private PowerLogic() {
    }

    public static Ability ability(Power power, int slot) {
        if (slot >= PowerData.SLOT_SHIFT) {
            int index = slot - PowerData.SLOT_SHIFT;
            return index < power.shiftAbilities().size() ? power.shiftAbilities().get(index) : null;
        }
        if (power == null) {
            // The soulless human (CombatMode.fighter): only the base fighting.
            return switch (slot) {
                case PowerData.SLOT_STRONG -> Melee.STRONG;
                case PowerData.SLOT_BARRAGE -> Melee.BARRAGE;
                case PowerData.SLOT_DASH_ATTACK -> DashAttack.ability();
                default -> null;
            };
        }
        return switch (slot) {
            case PowerData.SLOT_STRONG -> Melee.STRONG;
            case PowerData.SLOT_BARRAGE -> Melee.BARRAGE;
            case PowerData.SLOT_DASH_ATTACK -> DashAttack.ability();
            case PowerData.SLOT_EXTRA -> power.abilities().size() > 4 ? power.abilities().get(4) : null;
            default -> slot < power.abilities().size() ? power.abilities().get(slot) : null;
        };
    }

    // The move a fighter's key runs right now: as above, but Kokushibo's keys change with his sword stretched (MoonDemon).
    // A key holding another soul's skill (the Dungeon's Modo Caos, SkillSwap) runs that one.
    public static Ability ability(LivingEntity caster, Power power, int slot) {
        Ability swapped = SkillSwap.ability(caster, slot);
        if (swapped != null) {
            return swapped;
        }
        return com.starkinhon.battlegroundsmod.power.powers.MoonDemon.swap(caster, power, slot, ability(power, slot));
    }

    public static void tryUse(ServerPlayer player, int slot) {
        PowerData data = player.getData(ModAttachments.POWER);
        Power power = Powers.get(data.power);
        // Shift on a key holding another soul's skill runs that skill too (SkillSwap)
        slot = SkillSwap.redirect(player, slot);
        boolean swapped = SkillSwap.ref(player, slot) != null;
        if (!swapped) {
            // Kokushibo's Shift + V with the normal sword is just V (same 6th, same cooldown)
            slot = com.starkinhon.battlegroundsmod.power.powers.MoonDemon.key(player, power, slot);
            slot = com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy.key(player, power, slot);
        }
        if (power == null && !swapped && !(isBaseAttack(slot) && CombatMode.fighter(player))) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.no_power"), true);
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.forbids(player, slot)) {
            com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.tell(player);
            return;
        }
        if (!isBaseAttack(slot) && com.starkinhon.battlegroundsmod.intro.Intro.skillsLocked(player)) {
            // Act 3 of the introduction: the Itadori's skills show on the HUD (Gojo's tip about Shift), but a press does
            // nothing, no message either (Stark 2026-12-03).
            return;
        }
        if (power != null && !swapped && !SoulSync.awake(player, power, slot)) {
            // Not awakened yet: the Sincronia opens it in the Livro das Almas (or a master teaches it).
            player.displayClientMessage(power == Powers.INATA
                    ? Component.translatable("message.soulsbattlegrounds.inata_falta." + slot)
                    : SoulSync.taught(power, slot)
                    ? Component.translatable("message.soulsbattlegrounds.goku.kaioh_falta", power.abilityName(slot))
                    : Component.translatable("message.soulsbattlegrounds.sync_locked", power.abilityName(slot), Component.keybind("key.soulsbattlegrounds.skills_menu")), true);
            return;
        }
        if (slot >= 0 && slot < PowerData.SLOT_COUNT && player.isAlive() && !player.isSpectator()) {
            // Any skill key puts the fighter in combat mode (and gives it its full 30 s again) right away, before the
            // move itself: also the second presses below (closing the domain, stopping the Katon, commanding the Blue)
            // and a press that fails (cooldown, no target), since pressing a skill means fighting (Stark, 2026-11-07).
            enterCombat(player);
        }
        if (com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.press(player, slot)) {
            // Sung Jinwoo: calling the loose daggers back, the second swap with a shadow.
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Enkidu.press(player, slot)) {
            // X again with someone bound: Gilgamesh's chains slam them (their cooldown already runs from the first X).
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.press(player, slot)) {
            // The same key again while Sukuna's Fuga is forming: the arrow goes (as soon as the bow is drawn).
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5.press(player, slot)) {
            // C again with somebody flattened on Luffy's finger: the disc flies.
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.luffy.Kaminari.press(player, slot)) {
            // The same key again while Luffy is up there with the lightning in his hand: he throws it.
            return;
        }
        if (PowerData.isUlt(slot) && com.starkinhon.battlegroundsmod.power.powers.aizen.Hogyoku.press(player, slot)) {
            // V or Shift+V while evolved: Aizen's Fragor or Hado 99 (Shift+V outside the form only says so).
            return;
        }
        if (slot == com.starkinhon.battlegroundsmod.power.powers.aizen.KyokaSuigetsu.SLOT
                && com.starkinhon.battlegroundsmod.power.powers.aizen.KyokaSuigetsu.breakIllusion(player)) {
            // X with the illusion up: it breaks and he shows up.
            return;
        }
        if (PowerData.isUlt(slot) && com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.press(player)) {
            // V in a Duelo de Expansões: Gojo reopening the void in the tie (any other press is swallowed).
            return;
        }
        if (PowerData.isUlt(slot) && com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid.cancel(player)) {
            // V with his domain open: Gojo closes it.
            return;
        }
        if (PowerData.isUlt(slot) && com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.press(player)) {
            // Shift+V with his domain open: Itadori closes it.
            return;
        }
        if (PowerData.isUlt(slot) && com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain.press(player)) {
            // V with his Santuário open: Sukuna closes it (the second press right after the first: the fast version).
            return;
        }
        if (PowerData.isUlt(slot) && com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpen.press(player)) {
            // Shift+V (or V) with his open Domain standing: Sukuna closes it, once he is back on the ground.
            return;
        }
        if (PowerData.isUlt(slot) && com.starkinhon.battlegroundsmod.power.powers.makima.Makima.ultAgain(player)) {
            // V with her chains or her souls out: Makima's "Morram."
            return;
        }
        if (slot == com.starkinhon.battlegroundsmod.power.powers.makima.Ratos.SLOT
                && com.starkinhon.battlegroundsmod.power.powers.makima.Makima.is(player)
                && com.starkinhon.battlegroundsmod.power.powers.makima.Ratos.press(player)) {
            // Shift+C with her rats out: Makima goes to the one she looks at.
            return;
        }
        if (slot == 0 && com.starkinhon.battlegroundsmod.power.powers.sub.jj.Itadori.divergentPress(player)) {
            // Z in Itadori's Divergent mode: the Black Flash press on the ring (nothing off it).
            return;
        }
        if (PowerData.isUlt(slot) && com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nanami.overtimePress(player)) {
            // V in Nanami's Overtime: the leap onto the ground's 7:3 point.
            return;
        }
        if (PowerData.isUlt(slot) && "miwa".equals(data.power) && com.starkinhon.battlegroundsmod.power.powers.sub.jj.Miwa.luaPress(player)) {
            // V again with the Lua Partida's circle open: Miwa draws at once.
            return;
        }
        if (PowerData.isUlt(slot) && com.starkinhon.battlegroundsmod.power.powers.sub.jj.Todo.flashPress(player)) {
            // V with the Black Flash's stone up: Todo swaps the target with it.
            return;
        }
        if (slot == 0 && com.starkinhon.battlegroundsmod.power.powers.uchiha.Katon.cancel(player)) {
            // Z while Madara breathes fire: he stops it.
            return;
        }
        if (slot == 0 && com.starkinhon.battlegroundsmod.power.powers.gojo.Azul.press(player)) {
            // Z with his held Blue out: a command to it (park, shoot, circle), not a new Blue.
            return;
        }
        if (slot >= 0 && slot < PowerData.SLOT_COUNT && !swapped) {
            // A sword skill without the sword in the main hand (WeaponSkills): only the message, no cooldown spent.
            net.minecraft.world.item.Item weapon = WeaponSkills.missing(player, power, slot);
            if (weapon != null) {
                player.displayClientMessage(WeaponSkills.message(weapon), true);
                return;
            }
        }
        if (!swapped && slot == com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.SLOT && secondUlt(player, power, data)) {
            // Shift+C with the bar full: Gilgamesh's Porta dos Deuses, in place of the Onda do Rei.
            return;
        }
        if (slot < 0 || slot >= PowerData.SLOT_COUNT || !canCast(player, data, slot)) {
            return;
        }
        boolean skill = !isBaseAttack(slot);
        // Answering the other one's domain (the Duelo de Expansões) works out of stamina too: the domain's own drain is
        // what empties it while they wait to answer (playtest 2026-11-25).
        boolean clash = slot == PowerData.SLOT_ULT && com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.canClash(player);
        if (skill && !clash && com.starkinhon.battlegroundsmod.combat.Stamina.exhausted(player)) {
            // Out of stamina: only the base fighting until it comes back.
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.stamina_exhausted"), true);
            return;
        }
        Ability ability = ability(player, power, slot);
        boolean ultimate = PowerData.isUlt(slot);
        // Creative mode skips the costs so moves can be recorded freely.
        boolean free = player.isCreative() || data.noCooldown;
        // (a stolen ult, Montar Kit, always spends the bar: the soul's own free ult is for its own V)
        if (!free && ultimate && data.ult < PowerData.MAX_ULT && (swapped || !com.starkinhon.battlegroundsmod.power.powers.opm.Opm.freeUlt(player)
                && !com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy.freeUlt(player))) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.ult_not_ready"), true);
            return;
        }
        if (!cast(player, slot)) {
            return;
        }
        // the key that started the Fuga is the one that lets it go
        com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga.bind(player, slot);
        com.starkinhon.battlegroundsmod.power.powers.luffy.Kaminari.bind(player, slot);
        com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5.bind(player, slot);
        // (Luffy's V is each Gear's own move: his bar is the Tambores da Libertacao, spent by B)
        if (!free && ultimate && (swapped || !com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy.is(player))) {
            data.ult = 0;
        }
        if (skill) {
            if (swapped || !com.starkinhon.battlegroundsmod.power.powers.makima.Makima.freeOfStamina(player, slot)) {
                com.starkinhon.battlegroundsmod.combat.Stamina.spend(player, ultimate);
            }
            fightSync(player, ability);
        } else {
            com.starkinhon.battlegroundsmod.combat.Stamina.gain(player,
                    com.starkinhon.battlegroundsmod.skill.StaminaSpec.get().ganhoAtaqueBasePct());
        }
        if (!data.noCooldown) {
            // Max, never overwrite: a move that sets its own cooldown by hand while it runs (Makima's, all on 0 here) kept
            // being reset to the key's 0 right after, so a player's Makima had no cooldown at all (tournament 2026-11-20).
            data.cooldowns[slot] = Math.max(data.cooldowns[slot],
                    com.starkinhon.battlegroundsmod.item.GojoBlindfoldItem.cooldown(player, power, ability.cooldown()));
            if (skill && power != null && !swapped) {
                com.starkinhon.battlegroundsmod.power.powers.MoonDemon.lockOthers(player, power, slot);
                com.starkinhon.battlegroundsmod.power.powers.sub.Rukia.lockOthers(player, power, slot);
            }
        }
        sync(player);
    }

    // A skill used in a fight fills the soul's Sincronia, blow or not (Stark 2026-11-13: Mestre Kame's soul starts with
    // only the Suiken, a stance, and never got anywhere). Only with an enemy close by, so it can't be farmed alone, and a
    // longer cooldown is worth more: 1/40 of a kill of the player's tier per second of cooldown, at most half a kill.
    private static void fightSync(ServerPlayer player, Ability ability) {
        if (player.isCreative() || ability.cooldown() <= 0) {
            return;
        }
        boolean fight = !player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(16),
                m -> m.isAlive() && (m.getTarget() == player || m instanceof net.minecraft.world.entity.monster.Enemy)).isEmpty();
        if (fight) {
            double kill = Progression.value(Tiers.of(player));
            SoulSync.gain(player, kill * Math.min(0.5, ability.cooldown() / 20.0 / 40.0));
        }
    }

    // Forte, Barragem and Dash Attack: the base fighting, which gives stamina back instead of spending it.
    public static boolean isBaseAttack(int slot) {
        return slot == PowerData.SLOT_STRONG || slot == PowerData.SLOT_BARRAGE || slot == PowerData.SLOT_DASH_ATTACK;
    }

    // A soul's second ult, on the key of another skill while the bar is full. The bar pays for it, so that skill's own cooldown
    // neither stops it nor starts. False: it is not for now (stunned, no room), the key's own skill goes.
    private static boolean secondUlt(ServerPlayer player, Power power, PowerData data) {
        Ability ult = com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.ABILITY;
        if (!com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.ready(player) || !SoulSync.awake(player, power, PowerData.SLOT_ULT)
                || !able(player, data, PowerData.SLOT_ULT, ult) || com.starkinhon.battlegroundsmod.combat.Stamina.exhausted(player)) {
            return false;
        }
        enterCombat(player);
        Combat.aimAtFlier(player, 64);
        boolean ultBefore = com.starkinhon.battlegroundsmod.combat.Tasks.ult(true);
        boolean used;
        try {
            used = ult.action().use(player, player.serverLevel());
        } finally {
            com.starkinhon.battlegroundsmod.combat.Tasks.ult(ultBefore);
        }
        if (!used) {
            return false;
        }
        data.lastCastSlot = PowerData.SLOT_ULT;
        data.lastCastTime = player.level().getGameTime();
        if (!player.isCreative() && !data.noCooldown) {
            data.ult = 0;
        }
        com.starkinhon.battlegroundsmod.combat.Stamina.spend(player, true);
        sync(player);
        return true;
    }

    // Being hit (stun, Cooldown effect) blocks every move but a counter (a beaten counter only out of punches, not a real stun).
    private static boolean canCast(LivingEntity caster, PowerData data, int slot) {
        Power power = Powers.get(data.power);
        Ability ability = SkillSwap.ability(caster, slot);
        if (ability == null) {
            ability = power == null ? (caster instanceof Player && CombatMode.fighter(caster) ? ability(null, slot) : null)
                    : ability(caster, power, slot);
        }
        if (ability == null) {
            return false;
        }
        if (slot == PowerData.SLOT_ULT && com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.canClash(caster)) {
            // Answering the other one's domain with their own (the Duelo de Expansões): allowed though that domain has
            // them caught and held.
            return !caster.isSpectator() && caster.isAlive() && data.cooldowns[slot] <= 0 && !sealed(caster);
        }
        return data.cooldowns[slot] <= 0 && able(caster, data, slot, ability);
    }

    // canCast without the slot's cooldown: nothing holding or stopping whoever casts it.
    private static boolean able(LivingEntity caster, PowerData data, int slot, Ability ability) {
        if (com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.calls(caster, slot)) {
            return true;
        }
        boolean counter = ability.counter() || ability.beatenCounter() && !Stun.real(caster);
        // Saitama hits back out of a stun with the base fighting (stamina, once every 8 s)
        if (isBaseAttack(slot) && !Stun.canAttack(caster) && data.cooldowns[slot] <= 0 && data.busyTicks <= 0) {
            com.starkinhon.battlegroundsmod.power.powers.opm.Opm.shrugOff(caster);
        }
        boolean free = data.busyTicks <= 0 || com.starkinhon.battlegroundsmod.power.powers.sub.jj.Miwa.castsWhileBusy(data.power, slot);
        return !caster.isSpectator() && caster.isAlive() && free && !Freeze.isFrozen(caster)
                && (counter || Stun.canAttack(caster)) && !Defense.isGuarding(caster) && !sealed(caster)
                && !com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid.blocks(caster)
                && !com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain.blocks(caster)
                && !com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpen.blocks(caster)
                && !com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.blocks(caster) && !com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.forbids(caster, slot);
    }

    public static boolean sealed(LivingEntity caster) {
        return caster.getData(ModAttachments.POWER).sealedUntil > caster.level().getGameTime();
    }

    // No skills for ticks: every slot shows the lock as its cooldown, and whatever the fighter was doing stops.
    public static void seal(LivingEntity target, int ticks) {
        if (com.starkinhon.battlegroundsmod.convidado.Convidados.e(target)) {
            com.starkinhon.battlegroundsmod.convidado.Convidados.mod().sela(target, ticks);
        }
        PowerData data = target.getData(ModAttachments.POWER);
        data.sealedUntil = Math.max(data.sealedUntil, target.level().getGameTime() + ticks);
        for (int i = 0; i < data.cooldowns.length; i++) {
            data.cooldowns[i] = Math.max(data.cooldowns[i], ticks);
        }
        interrupt(target);
        if (target instanceof ServerPlayer player) {
            sync(player);
        }
    }

    // Cuts off the moves the fighter has going: wind-ups, fire still pouring out, a meteor not yet thrown, a counter
    // waiting, a queued punch, and the body animation that went with them.
    public static void interrupt(LivingEntity target) {
        if (com.starkinhon.battlegroundsmod.convidado.Convidados.e(target)) {
            com.starkinhon.battlegroundsmod.convidado.Convidados.mod().interrompe(target);
        }
        PowerData data = target.getData(ModAttachments.POWER);
        data.interrupts++;
        data.busyTicks = 0;
        data.endUltPrep();
        data.punchDelay = 0;
        data.punchQueued = false;
        Susanoo.cancel(target);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target, new ModPayloads.PlaySkillAnimation(target.getId(), "", false));
        // Their sounds and effects stop with the move.
        com.starkinhon.battlegroundsmod.combat.SkillStop.stop(target);
    }

    // Runs a move of the caster's power, with no costs and no cooldown set: players go through tryUse, bosses set
    // their own cooldowns. Returns false when the move did not happen.
    public static boolean cast(LivingEntity caster, int slot) {
        PowerData data = caster.getData(ModAttachments.POWER);
        Power power = Powers.get(data.power);
        if (slot < 0 || slot >= PowerData.SLOT_COUNT || !canCast(caster, data, slot)) {
            return false;
        }
        ServerLevel level = Combat.level(caster);
        // In combat mode before the move runs, so the move starts with everything that comes with it already on (the
        // aura, Kokushibo's sword out of the sheath on the first frame, the ult bar). Bosses come through here too.
        enterCombat(caster);
        // A launched technique at someone flying lands on them (no combat flight without Dragon Ball): the look goes there.
        Combat.aimAtFlier(caster, 64);
        // Everything the ult starts (its tasks, however late they hit) is the ult's: Tasks.ult.
        boolean ultBefore = com.starkinhon.battlegroundsmod.combat.Tasks.ult(PowerData.isUlt(slot));
        // Before the move runs: one that goes off at once says so (UltPrep.done).
        if (PowerData.isUlt(slot)) {
            com.starkinhon.battlegroundsmod.combat.UltPrep.begin(caster);
        }
        boolean used;
        try {
            used = ability(caster, power, slot).action().use(caster, level);
        } finally {
            com.starkinhon.battlegroundsmod.combat.Tasks.ult(ultBefore);
        }
        if (!used) {
            if (PowerData.isUlt(slot)) {
                com.starkinhon.battlegroundsmod.combat.UltPrep.refused(caster);
            }
            return false;
        }
        data.lastCastSlot = slot;
        data.lastCastTime = level.getGameTime();
        com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.used(caster, slot);
        // Kakashi's Sharingan remembers what was used near him.
        SkillSwap.Ref swappedRef = SkillSwap.ref(caster, slot);
        if (swappedRef != null) {
            // what was really used: the owner's skill (so the Sharingan copies it)
            com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon.recordCast(caster, swappedRef.power().id(), swappedRef.slot());
        } else if (power != null) {
            com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon.recordCast(caster, power.id(), slot);
        }
        // The Ino's Leitura Mental: every Ino near feels the skill start.
        com.starkinhon.battlegroundsmod.power.powers.sub.nr.Ino.sense(caster, level);
        return true;
    }

    // Starts combat mode (or gives it its full time again) and, for a player, tells everyone at once that the sword left
    // the sheath, instead of waiting for the next tick.
    public static void enterCombat(LivingEntity caster) {
        CombatMode.attack(caster);
        if (caster instanceof ServerPlayer player) {
            syncSheath(player);
        }
    }

    public static void selectFromBook(ServerPlayer player, String id) {
        // a guest's page: open to everyone, the pick is the guest mod's
        if (id.startsWith(com.starkinhon.battlegroundsmod.convidado.Convidados.PREFIXO)) {
            com.starkinhon.battlegroundsmod.convidado.Convidados.escolhe(player, id.substring(com.starkinhon.battlegroundsmod.convidado.Convidados.PREFIXO.length()));
            return;
        }
        // The Livro das Almas also opens on U (it replaced the old constellation screen), so no book in hand is needed.
        // With universes and progression souls come only from beating their characters (creative still picks freely);
        // a soul already worn once can be put back on from the book, with its own Sincronia (SoulSync).
        boolean known = Powers.INATA.id().equals(id) ? SoulSync.innateAny(player) : SoulSync.known(player, id);
        if (Progression.on(player) && !player.isCreative() && !known) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.book_locked"), true);
            return;
        }
        Power power = Powers.get(id);
        if (power != null) {
            select(player, power);
        }
    }

    // The weapon each soul carries, by power id (Stark 2026-11-20: the Kokushibo's soul comes with his Kyokokukamusari and the
    // Aizen's with his Kyoka Suigetsu, like the 3D ones of Nanami, Rukia, Byakuya, Miwa and Nobara). Another character with
    // an iconic weapon only needs a line here: picking the soul gives it, switching or releasing the soul takes it away.
    private static final java.util.Map<String, java.util.function.Supplier<? extends net.minecraft.world.item.Item>> SOUL_WEAPONS = java.util.Map.of(
            "nanami", com.starkinhon.battlegroundsmod.ModItems.NANAMI_BLADE,
            "rukia", com.starkinhon.battlegroundsmod.ModItems.SODE_NO_SHIRAYUKI,
            "byakuya", com.starkinhon.battlegroundsmod.ModItems.SENBONZAKURA,
            "miwa", com.starkinhon.battlegroundsmod.ModItems.MIWA_SWORD,
            "nobara", com.starkinhon.battlegroundsmod.ModItems.NOBARA_HAMMER,
            "sasuke", com.starkinhon.battlegroundsmod.ModItems.KUSANAGI,
            com.starkinhon.battlegroundsmod.power.powers.MoonDemon.ID, com.starkinhon.battlegroundsmod.ModItems.KOKUSHIBO_SWORD,
            "manipulator", com.starkinhon.battlegroundsmod.ModItems.AIZEN_SWORD,
            com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.ID, com.starkinhon.battlegroundsmod.ModItems.JINWOO_DAGGERS);

    // The weapon a soul carries, or null.
    public static net.minecraft.world.item.Item soulWeapon(String power) {
        java.util.function.Supplier<? extends net.minecraft.world.item.Item> weapon = SOUL_WEAPONS.get(power);
        return weapon == null ? null : weapon.get();
    }

    private static boolean isSoulWeapon(net.minecraft.world.item.ItemStack stack) {
        for (java.util.function.Supplier<? extends net.minecraft.world.item.Item> weapon : SOUL_WEAPONS.values()) {
            if (stack.is(weapon.get())) {
                return true;
            }
        }
        return false;
    }

    // The soul's weapon comes with it and goes with it: picking a soul takes every soul weapon out of the inventory and the ender
    // chest (one of the new soul's own is kept) and gives the new soul's if there is none. Picking the soul again never adds a
    // second one, and switching souls back and forth never piles them up (each pick used to hand out a new unbreakable sword).
    // Releasing the soul (clear) takes them all. Inside a Dungeon run or the introduction the ender chest is the real
    // character's: it is left alone there (the run's inventory is a separate one, put back at the end).
    private static void giveSoulWeapon(ServerPlayer player, String power) {
        net.minecraft.world.item.Item own = soulWeapon(power);
        boolean kept = false;
        boolean borrowed = com.starkinhon.battlegroundsmod.challenge.Dungeon.inRun(player)
                || com.starkinhon.battlegroundsmod.intro.Intro.active(player);
        net.minecraft.world.Container[] boxes = borrowed
                ? new net.minecraft.world.Container[] {player.getInventory()}
                : new net.minecraft.world.Container[] {player.getInventory(), player.getEnderChestInventory()};
        for (net.minecraft.world.Container box : boxes) {
            for (int i = 0; i < box.getContainerSize(); i++) {
                net.minecraft.world.item.ItemStack stack = box.getItem(i);
                if (!isSoulWeapon(stack)) {
                    continue;
                }
                if (!kept && own != null && stack.is(own) && box == player.getInventory()) {
                    kept = true;
                    continue;
                }
                box.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
            }
        }
        // the cursor (an item held with the mouse in an open inventory) also counts, so it can't slip a second one through
        net.minecraft.world.item.ItemStack carried = player.containerMenu.getCarried();
        if (isSoulWeapon(carried)) {
            if (!kept && own != null && carried.is(own)) {
                kept = true;
            } else {
                player.containerMenu.setCarried(net.minecraft.world.item.ItemStack.EMPTY);
            }
        }
        if (own != null && !kept) {
            net.minecraft.world.item.ItemStack weaponStack = new net.minecraft.world.item.ItemStack(own);
            if (!player.getInventory().add(weaponStack)) {
                player.drop(weaponStack, false);
            }
        }
    }

    // The soul's weapon is never lost for good now that its skills need it in hand (WeaponSkills, 2026-11-26): the death
    // doesn't drop it (onDrops) and coming back (respawn, login) gives one again if the inventory has none. Login also hands
    // the Kusanagi to a Sasuke picked before the soul gave it.
    public static void ensureSoulWeapon(ServerPlayer player) {
        net.minecraft.world.item.Item own = soulWeapon(player.getData(ModAttachments.POWER).power);
        if (own == null || player.getInventory().contains(new net.minecraft.world.item.ItemStack(own))
                || player.containerMenu.getCarried().is(own)) {
            return;
        }
        net.minecraft.world.item.ItemStack weaponStack = new net.minecraft.world.item.ItemStack(own);
        if (!player.getInventory().add(weaponStack)) {
            player.drop(weaponStack, false);
        }
    }

    // The dying player's own soul weapon stays out of the death's drops (ensureSoulWeapon gives it back on respawn).
    public static void onDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        net.minecraft.world.item.Item own = soulWeapon(player.getData(ModAttachments.POWER).power);
        if (own != null) {
            event.getDrops().removeIf(drop -> drop.getItem().is(own));
        }
    }

    // The soul of a borrowed character (challenge/X1), put on without the moment of choosing one.
    public static void lend(ServerPlayer player, Power power) {
        PowerData data = player.getData(ModAttachments.POWER);
        data.power = power.id();
        giveSoulWeapon(player, power.id());
        data.ult = 0;
        data.resetCombat();
        PacketDistributor.sendToPlayer(player, new ModPayloads.SyncCharge(-1));
        sync(player);
    }

    public static void select(ServerPlayer player, Power power) {
        PowerData data = player.getData(ModAttachments.POWER);
        data.power = power.id();
        SoulSync.touch(player, power.id());
        giveSoulWeapon(player, power.id());
        data.ult = 0;
        // the outfit is the player's choice (Livro das Almas): picking a soul no longer puts it on (Stark 2026-11-22)
        data.resetCombat();
        PacketDistributor.sendToPlayer(player, new ModPayloads.SyncCharge(-1));
        Vec3 pos = player.position().add(0, 1, 0);
        Fx.burst(player.serverLevel(), Fx.dust(power.color(), 2f), pos, 60, 0.6, 0);
        Fx.burst(player.serverLevel(), ParticleTypes.TOTEM_OF_UNDYING, pos, 40, 0.5, 0.4);
        Fx.sound(player.serverLevel(), pos, SoundEvents.PLAYER_LEVELUP, 1f, 0.8f);
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.power_selected",
                power.name().copy().withStyle(s -> s.withColor(power.color()))), false);
        sync(player);
    }

    public static void clear(ServerPlayer player) {
        PowerData data = player.getData(ModAttachments.POWER);
        data.power = "";
        // the soul's weapon goes with it (Stark 2026-11-20): nobody keeps the Kokushibo's or the Aizen's sword without the soul
        giveSoulWeapon(player, "");
        data.ult = 0;
        data.resetCombat();
        PacketDistributor.sendToPlayer(player, new ModPayloads.SyncCharge(-1));
        CombatMode.leave(player);
        sync(player);
    }

    // Only a real fight charges the ult: players, monsters (bosses and soul mobs too) and the training dummies.
    // Hitting cows or villagers no longer fills it.
    public static void addUltCharge(ServerPlayer player, LivingEntity target, float damageDealt) {
        PowerData data = player.getData(ModAttachments.POWER);
        if (!data.hasPower() || !chargesUlt(target)) {
            return;
        }
        float gain = Math.min(ULT_MAX_PER_HIT, damageDealt * ULT_PER_DAMAGE);
        // Saitama's Barra Seria fills faster (the Serio is his whole kit's payoff)
        if (com.starkinhon.battlegroundsmod.power.powers.opm.Opm.is(player)) {
            gain *= com.starkinhon.battlegroundsmod.power.powers.opm.Opm.FILL;
        }
        data.ult = Math.min(PowerData.MAX_ULT, data.ult + gain);
    }

    public static boolean chargesUlt(LivingEntity target) {
        return target instanceof Player || target instanceof net.minecraft.world.entity.monster.Enemy
                || target instanceof com.starkinhon.battlegroundsmod.dummy.TrainingDummy;
    }

    public static void tick(LivingEntity player) {
        PowerData data = player.getData(ModAttachments.POWER);
        // In a clash de poderes the cooldowns stand still (Stark 2026-11-21): the attack that clashed (or any other)
        // can't be ready again the moment the clash is over.
        boolean clash = com.starkinhon.battlegroundsmod.combat.clash.Clash.inClash(player);
        // Shenlong's "Poder do Dragão Eterno": cooldowns run twice as fast (half as long); a move spent until death stays spent
        boolean dragon = com.starkinhon.battlegroundsmod.universe.shenlong.Wishes.dragon(player);
        for (int i = 0; i < data.cooldowns.length && !clash; i++) {
            if (data.cooldowns[i] > 0) {
                data.cooldowns[i]--;
                if (dragon && data.cooldowns[i] > 0 && data.cooldowns[i] < PowerData.SPENT / 2) {
                    data.cooldowns[i]--;
                }
            }
        }
        if (data.noFallTicks > 0) {
            data.noFallTicks--;
        }
        if (data.punchDelay > 0) {
            data.punchDelay--;
        }
        if (data.punchQueued && data.punchDelay <= 0) {
            Melee.punch(player, null);
        }
        if (data.busyTicks > 0) {
            data.busyTicks--;
        }
        com.starkinhon.battlegroundsmod.combat.UltPrep.tick(player, data);
        if (data.comboResetTicks > 0 && --data.comboResetTicks == 0) {
            data.comboStep = 0;
        }
        CombatMode.tick(player);
        com.starkinhon.battlegroundsmod.combat.Stamina.tick(player);
        // Bosses get their tier's damage only; their health and armor come from their own file.
        if (player instanceof Player) {
            Tiers.apply(player);
        }
        if (!player.level().isClientSide()) {
            com.starkinhon.battlegroundsmod.power.powers.kokushibo.OniBody.tick(player);
            com.starkinhon.battlegroundsmod.power.powers.jinwoo.Adagas.tick(player);
        }
        if (data.hasPower()) {
            data.ult = Math.min(PowerData.MAX_ULT, data.ult + ULT_PASSIVE_PER_TICK);
        }
        if (player instanceof ServerPlayer serverPlayer && player.tickCount % SYNC_INTERVAL == 0) {
            if (player.tickCount % SLOW_SYNC == 0) {
                sync(serverPlayer);
            } else {
                PacketDistributor.sendToPlayer(serverPlayer, ModPayloads.SyncPower.of(data));
                com.starkinhon.battlegroundsmod.combat.Stamina.sync(serverPlayer);
                // the soul map and the Poder bar almost never change: only then, or with the whole sync of each second
                Progression.syncChanged(serverPlayer);
                SoulSync.syncChanged(serverPlayer);
            }
        }
        if (player instanceof ServerPlayer serverPlayer) {
            String aura = auraOf(serverPlayer);
            if (!aura.equals(data.auraSent)) {
                data.auraSent = aura;
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(serverPlayer, new ModPayloads.AuraState(serverPlayer.getId(), aura));
            }
            String outfit = outfitOf(serverPlayer);
            if (!outfit.equals(data.outfitSent)) {
                data.outfitSent = outfit;
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(serverPlayer, new ModPayloads.OutfitState(serverPlayer.getId(), outfit));
            }
            String soulSkin = soulSkinOf(serverPlayer);
            if (!soulSkin.equals(data.soulSkinSent)) {
                data.soulSkinSent = soulSkin;
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(serverPlayer, new ModPayloads.SoulSkinState(serverPlayer.getId(), soulSkin));
            }
            syncSheath(serverPlayer);
        }
    }

    // The aura other players should see on this one: their power while in combat mode, else none.
    public static String auraOf(ServerPlayer player) {
        PowerData data = player.getData(ModAttachments.POWER);
        return data.hasPower() && CombatMode.in(player) && player.isAlive() ? data.power : "";
    }

    // Someone just started seeing this player: tell them about the aura and the outfit.
    public static void sendAura(ServerPlayer player, ServerPlayer watcher) {
        PacketDistributor.sendToPlayer(watcher, new ModPayloads.AuraState(player.getId(), auraOf(player)));
        PacketDistributor.sendToPlayer(watcher, new ModPayloads.OutfitState(player.getId(), outfitOf(player)));
        PacketDistributor.sendToPlayer(watcher, new ModPayloads.SoulSkinState(player.getId(), soulSkinOf(player)));
        PacketDistributor.sendToPlayer(watcher, sheathState(player, sheathCode(player)));
    }

    // Tells the watchers when Kokushibo's sword goes in or out of the sheath, or the sheath on or off the hip. Every tick,
    // and right away from the move that draws it (SwordArts), so the draw shows with the move's first frame.
    public static void syncSheath(ServerPlayer player) {
        PowerData data = player.getData(ModAttachments.POWER);
        int code = sheathCode(player);
        if (code != data.sheathSent) {
            data.sheathSent = code;
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, sheathState(player, code));
        }
    }

    private static ModPayloads.SheathState sheathState(ServerPlayer player, int code) {
        return new ModPayloads.SheathState(player.getId(), (code & 1) != 0, (code & 2) != 0, (code & 4) != 0, (code & 8) != 0);
    }

    // 0: no sheath. 1: the sword rests in the sheath, also while in hand out of combat mode (Stark, 2026-11-07: it only
    // comes out to fight). 3: drawn, held in combat mode (or by someone without a power, who never enters it), or in the
    // off hand. +4: Kokushibo has the sword stretched (H): the sheath's flesh went into the blade, so there is no sheath on
    // the hip and the long sword stays in his hand even out of combat mode (Stark, 2026-11-08).
    // +8: the Cabaça de Areia is worn in the chest slot (it rides on the back, client GourdLayer).
    public static int sheathCode(ServerPlayer player) {
        int gourd = com.starkinhon.battlegroundsmod.universe.NarutoGear.hasGourd(player) ? 8 : 0;
        if (!carriesSheath(player)) {
            return gourd;
        }
        boolean main = player.getMainHandItem().getItem() instanceof com.starkinhon.battlegroundsmod.item.KokushiboSwordItem;
        boolean off = player.getOffhandItem().getItem() instanceof com.starkinhon.battlegroundsmod.item.KokushiboSwordItem;
        boolean stretched = com.starkinhon.battlegroundsmod.power.powers.MoonDemon.stretched(player);
        boolean fighting = stretched || !player.getData(ModAttachments.POWER).hasPower() || com.starkinhon.battlegroundsmod.combat.CombatMode.in(player);
        return (main && fighting || off ? 3 : 1) | (stretched ? 4 : 0) | gourd;
    }

    // Kokushibo's sheath goes on the hip of whoever has his sword anywhere in the inventory.
    public static boolean carriesSheath(ServerPlayer player) {
        for (net.minecraft.world.item.ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof com.starkinhon.battlegroundsmod.item.KokushiboSwordItem) {
                return true;
            }
        }
        return player.getOffhandItem().getItem() instanceof com.starkinhon.battlegroundsmod.item.KokushiboSwordItem;
    }

    // The 3D outfit others should draw on this player: the power's, unless they took it off. Powers without an
    // outfit send their id too; the clients just have nothing to draw for them.
    public static String outfitOf(ServerPlayer player) {
        PowerData data = player.getData(ModAttachments.POWER);
        return data.hasPower() && data.outfit ? data.power : "";
    }

    // The soul skin others should draw on this player (Aparência da Alma): the power's while it is on, else "". Powers
    // without a skin send their id too; the clients keep the player's own skin for them (client/SoulSkins).
    public static String soulSkinOf(ServerPlayer player) {
        PowerData data = player.getData(ModAttachments.POWER);
        return data.hasPower() && data.soulSkin ? data.power : "";
    }

    public static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, ModPayloads.SyncPower.of(player.getData(ModAttachments.POWER)));
        com.starkinhon.battlegroundsmod.combat.Stamina.sync(player);
        Progression.sync(player);
        SoulSync.sync(player);
    }
}
