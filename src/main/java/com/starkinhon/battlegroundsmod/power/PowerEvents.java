// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.CombatMode;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Destructible;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Melee;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.movement.Movement;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.Izanami;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.Susanoo;
import com.starkinhon.battlegroundsmod.skill.ComboSpec;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Game events that drive the power system.
public final class PowerEvents {

    private PowerEvents() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(PowerEvents::onServerTick);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onServerStopped);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onLogin);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onRespawn);
        // before the Shenlong's own drop handling (it remembers what the death dropped)
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, PowerLogic::onDrops);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onAttack);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onFall);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onDrops);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onKnockBack);
        NeoForge.EVENT_BUS.addListener(com.starkinhon.battlegroundsmod.power.powers.opm.Opm::onLevelTick);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onProjectileImpact);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onLeftClickBlock);
        NeoForge.EVENT_BUS.addListener(PowerEvents::onStartTracking);
        NeoForge.EVENT_BUS.addListener(Izanami::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Izanami::onDeath);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid::onDeath);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, com.starkinhon.battlegroundsmod.boss.BossFalas::onDeath);
        // Last, so a death the Izanami undoes never stops anything.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, com.starkinhon.battlegroundsmod.combat.SkillStop::onDeath);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        Tasks.tick();
        com.starkinhon.battlegroundsmod.combat.clash.Clash.tick();
        com.starkinhon.battlegroundsmod.combat.Loose.flush();
        com.starkinhon.battlegroundsmod.combat.BlockBreakFx.flush();
        if (event.getServer().getTickCount() % 20 == 0) {
            com.starkinhon.battlegroundsmod.combat.BlocosVoando.sync(event.getServer());
        }
        if (event.getServer().getTickCount() % 200 == 0) {
            Defense.prune();
            com.starkinhon.battlegroundsmod.combat.Grab.prune();
        }
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        Tasks.clear();
        com.starkinhon.battlegroundsmod.combat.Loose.clear();
        com.starkinhon.battlegroundsmod.combat.BlockBreakFx.clear();
        com.starkinhon.battlegroundsmod.combat.BlocosVoando.clear();
        com.starkinhon.battlegroundsmod.boss.BossFalas.clear();
        Freeze.clear();
        com.starkinhon.battlegroundsmod.power.powers.luffy.Kaminari.clear();
        com.starkinhon.battlegroundsmod.power.powers.luffy.Gigante.clear();
        com.starkinhon.battlegroundsmod.combat.Hurl.clear();
        Intangible.clear();
        com.starkinhon.battlegroundsmod.combat.Capture.clear();
        com.starkinhon.battlegroundsmod.power.powers.gojo.Surra.clear();
        com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon.clear();
        com.starkinhon.battlegroundsmod.power.powers.sub.nr.Ino.clear();
        com.starkinhon.battlegroundsmod.power.powers.sub.jj.JjCommon.clear();
        Destructible.clear();
        com.starkinhon.battlegroundsmod.combat.clash.Clash.clear();
        Defense.clear();
        com.starkinhon.battlegroundsmod.combat.Grab.clear();
        Susanoo.clear();
        Izanami.clear();
        com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid.clear();
        com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain.clear();
        com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpen.clear();
        com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.clear();
        com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.clear();
        com.starkinhon.battlegroundsmod.power.powers.aizen.KyokaSuigetsu.clear();
        com.starkinhon.battlegroundsmod.power.powers.aizen.UmDedo.clear();
        com.starkinhon.battlegroundsmod.power.powers.aizen.Hogyoku.clear();
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Tasks.as(player, () -> {
                PowerLogic.tick(player);
                Movement.tick(player);
                com.starkinhon.battlegroundsmod.movement.SuperJump.tick(player);
                Defense.tick(player);
                com.starkinhon.battlegroundsmod.combat.Charge.tick(player);
                com.starkinhon.battlegroundsmod.item.SoulInsectItem.tick(player);
            });
        }
    }

    // First time a player joins, they get the power book. Not in a world with universes and progression (Stark
    // 2026-11-10): there everyone is born with only the basic attacks and gets souls from the characters they beat.
    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            // told again whether real blocks fly (combat/BlocosVoando), within a second
            com.starkinhon.battlegroundsmod.combat.BlocosVoando.forget(player.getUUID());
            // A move that held the player in the air (Vermelho, Hakai, Freeza, Toji, Gaara's platform...) gives gravity
            // back with a task, and a logout drops that task: Minecraft saved NoGravity with the player, who came back
            // floating. Nothing keeps a player weightless across a login (Hover puts its own back on join, by its tag).
            if (player.isNoGravity() && !player.getTags().contains("soulsbattlegrounds.hover")) {
                player.setNoGravity(false);
            }
            com.starkinhon.battlegroundsmod.power.powers.sub.nr.Gaara.onLogin(player);
            PowerData data = player.getData(ModAttachments.POWER);
            if (!data.receivedBook && !com.starkinhon.battlegroundsmod.power.Progression.on(player)) {
                data.receivedBook = true;
                player.getInventory().add(new ItemStack(ModItems.POWER_BOOK.get()));
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.welcome"), false);
            }
            // a save from before the taught techniques lived together: the lone Kamehameha or Rasengan becomes the
            // player's own kit (Powers.INATA), with what was learned still open there
            for (com.starkinhon.battlegroundsmod.power.Power p : com.starkinhon.battlegroundsmod.power.Powers.TAUGHT_TECHNIQUES) {
                if (p.id().equals(data.power)) {
                    data.power = com.starkinhon.battlegroundsmod.power.Powers.INATA.id();
                    com.starkinhon.battlegroundsmod.power.SoulSync.touch(player, data.power);
                }
            }
            com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid.onLogin(player);
            com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain.onLogin(player);
            com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.onLogin(player);
            PowerLogic.ensureSoulWeapon(player);
            PowerLogic.sync(player);
        }
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer watcher)) {
            return;
        }
        if (event.getTarget() instanceof ServerPlayer target) {
            PowerLogic.sendAura(target, watcher);
            int dir = com.starkinhon.battlegroundsmod.universe.EnergyControl.runDir(target);
            if (dir >= 0) {
                PacketDistributor.sendToPlayer(watcher, new ModPayloads.WallRun(target.getId(), dir));
            }
        }
        if (Defense.isGuarding(event.getTarget())) {
            PacketDistributor.sendToPlayer(watcher, new ModPayloads.GuardPose(event.getTarget().getId(), true));
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getData(ModAttachments.POWER).resetCombat();
            PowerLogic.ensureSoulWeapon(player);
            PowerLogic.sync(player);
            PacketDistributor.sendToPlayer(player, new ModPayloads.SyncCharge(-1));
            // The new body keeps the dead one's entity id: no pose or guard of the move they died in carries over.
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.PlaySkillAnimation(player.getId(), "", false));
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.GuardPose(player.getId(), false));
        }
    }

    // In combat mode, left click with an empty hand runs the punch combo instead of the vanilla hit.
    private static void onAttack(AttackEntityEvent event) {
        if (Freeze.isFrozen(event.getEntity()) || !Stun.canAttack(event.getEntity())) {
            event.setCanceled(true);
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getTarget() instanceof LivingEntity target)) {
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.gloved(player)) {
            // whatever is in the glove hits like a fist
            event.setCanceled(true);
            Melee.punch(player, target);
            return;
        }
        if (!CombatMode.freeHand(player) || !CombatMode.fighter(player) || !CombatMode.in(player)) {
            return;
        }
        event.setCanceled(true);
        Melee.punch(player, target);
    }

    // Dealing damage charges the ultimate, fighting keeps combat mode going for both sides, and whoever took the hit
    // gets the Cooldown effect (unless they blocked it).
    private static final float ULT_SCALE = 0.4f;

    private static final float COMMON_MULT = 4f;

    private static void onDamage(LivingDamageEvent.Post event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player && player != event.getEntity()
                && !com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpen.erasing()) {
            // Measured on the move's maximum, so higher tiers don't fill the ult in one combo; the maximums are about 2.5x
            // the old base damages (rebalance of 2026-11-08), hence ULT_SCALE.
            PowerLogic.addUltCharge(player, event.getEntity(), event.getNewDamage() / Tiers.damageMultiplier(player) * ULT_SCALE);
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker != event.getEntity()) {
            com.starkinhon.battlegroundsmod.power.powers.kokushibo.OniBody.onHurt(event.getEntity(), attacker);
            CombatMode.refresh(attacker);
            // Hitting a cow is not a fight, the same as for the ult
            if (attacker instanceof ServerPlayer && PowerLogic.chargesUlt(event.getEntity())) {
                CombatMode.markAttack(attacker);
            }
            CombatMode.refresh(event.getEntity());
            long now = attacker.level().getGameTime();
            PowerData attackerData = attacker.getData(ModAttachments.POWER);
            attackerData.foughtId = event.getEntity().getId();
            attackerData.foughtAt = now;
            PowerData victimData = event.getEntity().getData(ModAttachments.POWER);
            victimData.foughtId = attacker.getId();
            victimData.foughtAt = now;
            // Shigaraki's passive (Esfarelar) only crumbles the body: its blows never stun
            if (!com.starkinhon.battlegroundsmod.combat.Combat.quiet() && !Defense.blockedThisTick(event.getEntity())
                    && !com.starkinhon.battlegroundsmod.power.powers.shigaraki.Esfarelar.passive()) {
                Stun.cooldown(event.getEntity(), ComboSpec.get().cooldownAoApanharTicks());
            }
        }
    }

    // The Meteoro used to make clouds out of block displays; any left in a world are thrown away when they load.
    private static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getEntity().getTags().contains("soulsbattlegrounds_meteor_cloud")) {
            event.setCanceled(true);
        }
    }

    private static void onFall(LivingFallEvent event) {
        if (Movement.ignoresFall(event.getEntity())) {
            event.setCanceled(true);
            return;
        }
        if (event.getEntity() instanceof ServerPlayer jumper && com.starkinhon.battlegroundsmod.movement.SuperJump.ignoresFall(jumper)) {
            event.setCanceled(true);
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player && player.getData(ModAttachments.POWER).noFallTicks > 0) {
            event.setCanceled(true);
        }
    }

    // Intangible or shielded entities take no damage, knockback or projectile hits (arrows fly through them). Only the
    // one whose cutscene holds them (Intangible.holdExcept) still lands its own blows.
    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        com.starkinhon.battlegroundsmod.combat.DamageDebug.incoming(event.getAmount());
        // No friendly fire in a group: nothing a mate throws hurts (punches, techniques, shots, clones), not even
        // Sukuna's World Cutting Slash. To fight a friend, leave the group.
        if (com.starkinhon.battlegroundsmod.challenge.ArenaParty.friendly(event.getSource().getEntity(), event.getEntity())
                || com.starkinhon.battlegroundsmod.challenge.ArenaParty.friendly(event.getSource().getDirectEntity(), event.getEntity())) {
            event.setCanceled(true);
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("mesmo grupo (party)");
            return;
        }
        // Lifted and dropped by a boss in an incursion: the fall is the move's, and its blow was already counted. A fall takes the same from
        // everybody, 18 of the 20 a human has (Stark 2027-01-01).
        if (com.starkinhon.battlegroundsmod.universe.namek.Incursao.dentro(event.getEntity())
                || com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.dentro(event.getEntity())) {
            if (event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
                event.setCanceled(true);
                return;
            }
            // The flames the blows leave burn by the life one has too (right as they are for Tier 6 up).
            if (event.getSource().is(net.minecraft.world.damagesource.DamageTypes.ON_FIRE) || event.getSource().is(net.minecraft.world.damagesource.DamageTypes.IN_FIRE)) {
                event.setAmount((float) (event.getAmount() * Math.min(1, event.getEntity().getMaxHealth() / Tiers.playerHealth(6))));
            }
        }
        if (com.starkinhon.battlegroundsmod.universe.namek.Incursao.poupa(event.getSource().getEntity(), event.getEntity())
                || com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.poupa(event.getSource().getEntity(), event.getEntity())) {
            event.setCanceled(true);
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("aliado ou fora da incursao");
            return;
        }
        if (com.starkinhon.battlegroundsmod.combat.Combat.piercing()) {
            // Sukuna's World Cutting Slash: it ignores every defense.
            return;
        }
        if (Intangible.untouchableBy(event.getEntity(), event.getSource().getEntity())
                && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setCanceled(true);
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("Intangible (cutscene/escudo de skill)");
            return;
        }
        // A stunned mob's swing (or one with the Cooldown) does nothing (players are stopped in onAttack, bosses in Melee).
        if (event.getSource().is(DamageTypes.MOB_ATTACK) && !Stun.canAttack(event.getSource().getDirectEntity())) {
            event.setCanceled(true);
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("atacante atordoado/Cooldown");
            return;
        }
        com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid.onIncomingDamage(event);
        if (event.isCanceled()) {
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("Expansao do Gojo (InfiniteVoid)");
            return;
        }
        com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain.onIncomingDamage(event);
        com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpen.onIncomingDamage(event);
        com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.onIncomingDamage(event);
        com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.onIncomingDamage(event);
        if (event.isCanceled()) {
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("Santuario do Sukuna ou Duelo de Expansoes");
            return;
        }
        com.starkinhon.battlegroundsmod.power.powers.aizen.UmDedo.onIncomingDamage(event.getEntity(), event);
        if (event.isCanceled()) {
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("Um Dedo do Aizen");
            return;
        }
        // Saitama's B: the blow is caught in his hand.
        com.starkinhon.battlegroundsmod.power.powers.opm.Opm.onIncomingDamage(event);
        if (event.isCanceled()) {
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("Counter do Saitama");
            return;
        }
        // Luffy's Fusen: the blow sinks into the balloon and goes back.
        com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyMoves.onIncomingDamage(event);
        if (event.isCanceled()) {
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("Fusen do Luffy");
            return;
        }
        com.starkinhon.battlegroundsmod.power.powers.sub.SubDefense.onIncomingDamage(event);
        if (event.isCanceled()) {
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("defesa de SubAlma (SubDefense)");
            return;
        }
        // Pain's Preta barrier drinks the energy techniques (or bursts with too much).
        com.starkinhon.battlegroundsmod.power.powers.pain.Preta.onIncomingDamage(event);
        if (event.isCanceled()) {
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("barreira Preta do Pain");
            return;
        }
        Defense.onIncomingDamage(event.getEntity(), event);
        if (event.isCanceled()) {
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("defesa/parry (Defense)");
            return;
        }
        Susanoo.onIncomingDamage(event.getEntity(), event);
        // Barba Negra's body of darkness: +15% taken, a share of an energy technique swallowed.
        com.starkinhon.battlegroundsmod.power.powers.barbanegra.BarbaNegra.onIncomingDamage(event);
        // A body under Shigaraki's piled-up Decadência takes more from everything.
        if (!event.isCanceled()) {
            event.setAmount(event.getAmount() * com.starkinhon.battlegroundsmod.power.powers.shigaraki.Esfarelar.vulnerability(event.getEntity()));
        }
        // Bosses hit as hard as their file says.
        if (!event.isCanceled() && event.getSource().getEntity() instanceof SoulBoss boss) {
            event.setAmount(event.getAmount() * boss.atributos().multDano() * boss.partDano() * boss.missionDano());
        }
        if (!event.isCanceled() && event.getSource().getEntity() != null) {
            event.setAmount(event.getAmount() * com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.capanga(event.getSource().getEntity()));
        }
        // The target's Escudo against a lower tier (Stark, 2026-11-08): a god takes nothing from a human. Every blow
        // with an attacker goes through here, the mod's moves, vanilla hits and mobs alike (a plain mob is a human).
        if (!event.isCanceled() && event.getSource().getEntity() instanceof LivingEntity attacker && attacker != event.getEntity()
                && event.getEntity() instanceof SoulBoss common && common.common()) {
            // Common enemies (Saibaman, ninjas, curses): no Escudo, and a player hits them COMMON_MULT times harder
            // (Stark, 2026-11-10: a human could not kill a Saibaman in 5 minutes of punches). A human's punch (0,4)
            // becomes 1,6: about 18 punches for a Tier 9 Saibaman.
            if (attacker instanceof net.minecraft.world.entity.player.Player) {
                event.setAmount(event.getAmount() * COMMON_MULT);
            }
        } else if (!event.isCanceled() && event.getSource().getEntity() instanceof LivingEntity attacker && attacker != event.getEntity()) {
            event.setAmount(Tiers.shield(attacker, event.getEntity(), event.getAmount()));
            com.starkinhon.battlegroundsmod.combat.DamageDebug.shielded(event.getAmount());
        }
        // The target's Resistencia (2026-11-09): every blow, the same tier's too; the Armadura comes after this, in vanilla.
        if (!event.isCanceled()) {
            event.setAmount(Tiers.resist(event.getEntity(), event.getSource(), event.getAmount()));
            // Saitama: he takes a lot of beating (and the blows fill his Barra Seria).
            event.setAmount(com.starkinhon.battlegroundsmod.power.powers.opm.Opm.resist(event.getEntity(), event.getAmount()));
            com.starkinhon.battlegroundsmod.combat.DamageDebug.finished(event.getAmount());
        } else {
            com.starkinhon.battlegroundsmod.combat.DamageDebug.blocked("Susanoo");
        }
    }

    private static void onKnockBack(LivingKnockBackEvent event) {
        if (com.starkinhon.battlegroundsmod.combat.Combat.quiet() || Intangible.untouchable(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    // What the open Domain of Sukuna wipes out leaves nothing on the floor.
    private static void onDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if (com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpen.erasing()) {
            event.setCanceled(true);
        }
    }

    private static void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult hit && (Intangible.untouchable(hit.getEntity())
                || com.starkinhon.battlegroundsmod.universe.namek.Incursao.poupa(event.getProjectile(), hit.getEntity())
                || com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.poupa(event.getProjectile(), hit.getEntity())
                || com.starkinhon.battlegroundsmod.challenge.ArenaParty.friendly(event.getProjectile(), hit.getEntity()))) {
            // a mate's shot flies through his friends
            event.setCanceled(true);
        }
    }

    // Frozen players can't use or break anything.
    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        // (with Itadori's gloves on, only what is eaten or drunk)
        if (Freeze.isFrozen(event.getEntity()) || !event.getItemStack().has(net.minecraft.core.component.DataComponents.FOOD)
                && !(event.getItemStack().getItem() instanceof net.minecraft.world.item.PotionItem && !(event.getItemStack().getItem() instanceof net.minecraft.world.item.ThrowablePotionItem))
                && com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.gloved(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (Freeze.isFrozen(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (Freeze.isFrozen(event.getEntity())) {
            event.setCanceled(true);
            return;
        }
        // a blow on the Hashirama's Prisão Gigante: the third on the same wall bursts a hole (the wall never just breaks)
        if (!event.getLevel().isClientSide() && event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START
                && com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNew.hitWall(event.getEntity(), event.getPos())) {
            event.setCanceled(true);
        }
    }
}
