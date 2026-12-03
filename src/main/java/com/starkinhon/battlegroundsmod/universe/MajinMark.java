// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.world.WorldSites;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Babidi's mark (Stark 2026-11-12: "você pode conseguir a marca Majin, que você vira um cara mau, mas fica mais
// poderoso"; remade 2026-12-03, preview forja/majin-marca approved). Earned when Babidi's guardians fall in his ship
// (DbActivities.waves): the M burns onto the forehead and the ink aura shows, that one time only (client/fx/MajinFx).
// From then on it is a fixed passive until death, no key and no way to let it go: +20% to the damage you deal, +15% to
// the damage you take, and every hit you deal or take pops Nobara's nail impact in purple with a pulse of the M.
// Dying with it: the M leaves the forehead, drinks the power and flies back to the ship; Babidi steals a tier for Majin
// Buu (Tier 10 is the floor: there only the mark goes). Respawned without it, it can be earned again at the ship.
public final class MajinMark {
    public static final String TECHNIQUE = "marca_majin";
    // Where the ship that marked you is (the M flies back there when you die).
    private static final String SHIP = "souls_majin_nave";
    // Set at death, read at respawn: the tier before and after (-1 when no tier was lost).
    private static final String LOST = "souls_majin_perdeu";
    // Old switch (crouching in the ship let it go): the mark can't be let go anymore.
    private static final String OLD_OFF = "souls_majin_solta";
    private static final float DEALT = 1.2f;
    private static final float TAKEN = 1.15f;
    public static final int SCENE_GRANT = 1, SCENE_DEATH = 2;
    // The title comes when the M has burned in and burst (the preview's 3.0 s).
    private static final int TITLE_DELAY = 60;
    // Ticks between two purple pops on the same body (a beam that hits every tick pops once in a while).
    private static final int POP_GAP = 5;

    private record Later(UUID player, long at, Runnable run) {
    }

    private static final List<Later> LATER = new ArrayList<>();
    private static final Map<Integer, Long> LAST_POP = new HashMap<>();

    private MajinMark() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(MajinMark::onIncoming);
        NeoForge.EVENT_BUS.addListener(MajinMark::onDamaged);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LivingDeathEvent.class, MajinMark::onDeath);
        NeoForge.EVENT_BUS.addListener(MajinMark::onServerTick);
        NeoForge.EVENT_BUS.addListener(MajinMark::onStartTracking);
        NeoForge.EVENT_BUS.addListener(MajinMark::onLogin);
        NeoForge.EVENT_BUS.addListener(MajinMark::onRespawn);
        NeoForge.EVENT_BUS.addListener(MajinMark::onDimension);
    }

    public static boolean knows(Player player) {
        return player.getData(ModAttachments.TECHNIQUES).contains(TECHNIQUE);
    }

    // Worn: from the guardians until death.
    public static boolean active(Player player) {
        return knows(player);
    }

    // The guardians fell: Babidi marks you (again, if a death took the last one).
    static void grant(ServerPlayer player) {
        if (knows(player)) {
            return;
        }
        List<String> techniques = new ArrayList<>(player.getData(ModAttachments.TECHNIQUES));
        techniques.add(TECHNIQUE);
        player.setData(ModAttachments.TECHNIQUES, List.copyOf(techniques));
        player.getPersistentData().remove(OLD_OFF);
        WorldSites.Site ship = WorldSites.near(player.level(), WorldSites.BABIDI, player.blockPosition(), 96);
        BlockPos at = ship != null ? ship.pos() : player.blockPosition();
        player.getPersistentData().putLong(SHIP, at.asLong());
        sync(player);
        // the scene (the M burning in, the burst, the aura) on everyone near; the title once it has burst
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.MajinScene(player.getId(), SCENE_GRANT, 0, 0));
        later(player, TITLE_DELAY, () -> {
            DbActivities.title(player, Component.translatable("message.soulsbattlegrounds.majin_titulo"),
                    Component.translatable("message.soulsbattlegrounds.majin_sub"), 0xB04AD0);
            player.sendSystemMessage(Component.translatable("message.soulsbattlegrounds.majin_explica").withStyle(s -> s.withColor(0xC78BE0)));
        });
    }

    private static void later(ServerPlayer player, int ticks, Runnable run) {
        LATER.add(new Later(player.getUUID(), player.server.getTickCount() + ticks, run));
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (LATER.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        long now = server.getTickCount();
        List<Runnable> due = new ArrayList<>();
        for (Iterator<Later> it = LATER.iterator(); it.hasNext();) {
            Later l = it.next();
            if (now < l.at()) {
                continue;
            }
            it.remove();
            if (server.getPlayerList().getPlayer(l.player()) != null) {
                due.add(l.run());
            }
        }
        due.forEach(Runnable::run);
    }

    // +20% dealt, +15% taken.
    private static void onIncoming(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && attacker != victim && active(attacker)) {
            event.setAmount(event.getAmount() * DEALT);
        }
        if (victim instanceof ServerPlayer marked && active(marked) && event.getSource().getEntity() != victim) {
            event.setAmount(event.getAmount() * TAKEN);
        }
    }

    // The hit landed: Nobara's nail impact in purple on the spot (SubNet.NB_BURST, palette 2), and the M of whoever wears
    // it pulses (the burst's id). One pop every few ticks per body.
    private static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || event.getNewDamage() < 0.5f || !(victim.level() instanceof ServerLevel level)) {
            return;
        }
        ServerPlayer marked = null;
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity a && a != victim ? a : null;
        if (attacker instanceof ServerPlayer p && active(p)) {
            marked = p;
        } else if (victim instanceof ServerPlayer p && active(p)) {
            marked = p;
        }
        if (marked == null) {
            return;
        }
        long now = level.getGameTime();
        Long last = LAST_POP.get(victim.getId());
        if (last != null && now - last < POP_GAP && now >= last) {
            return;
        }
        LAST_POP.put(victim.getId(), now);
        if (LAST_POP.size() > 512) {
            LAST_POP.clear();
        }
        Vec3 center = victim.position().add(0, victim.getBbHeight() * 0.62, 0);
        Vec3 from = attacker != null ? attacker.getEyePosition() : center.add(victim.getLookAngle());
        Vec3 flew = center.subtract(from);
        flew = flew.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : flew.normalize();
        // on the near side of the body, where the blow came in
        Vec3 at = center.subtract(flew.scale(victim.getBbWidth() * 0.55));
        // the 4th punch of a combo is bigger in the preview; here a heavy blow (8+) is the big pop
        float r = event.getNewDamage() >= 8 ? 0.32f : 0.2f;
        SubNet.send(level, SubNet.NB_BURST, marked.getId(), at, flew, r, r >= 0.3f ? 0.55f : 0.32f, 2);
    }

    // Died with it: the M goes back to the ship and Babidi keeps a tier.
    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !active(player)) {
            return;
        }
        List<String> techniques = new ArrayList<>(player.getData(ModAttachments.TECHNIQUES));
        techniques.remove(TECHNIQUE);
        player.setData(ModAttachments.TECHNIQUES, List.copyOf(techniques));
        PowerData data = player.getData(ModAttachments.POWER);
        int before = data.tier;
        if (Progression.on(player) && data.tier < Tiers.HUMANO) {
            data.tier++;
            data.poder = 0;
        }
        player.getPersistentData().putInt(LOST, before * 100 + data.tier);
        // which way the ship is, for the M's flight (straight up and away when it is unknown)
        float dx = -0.8f, dz = -0.6f;
        if (player.getPersistentData().contains(SHIP)) {
            BlockPos ship = BlockPos.of(player.getPersistentData().getLong(SHIP));
            double ax = ship.getX() + 0.5 - player.getX(), az = ship.getZ() + 0.5 - player.getZ();
            double len = Math.sqrt(ax * ax + az * az);
            if (len > 1) {
                dx = (float) (ax / len);
                dz = (float) (az / len);
            }
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.MajinScene(player.getId(), SCENE_DEATH, dx, dz));
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.MajinState(player.getId(), false));
    }

    // Back from the dead: the tier really drops now, and the title says what Babidi took.
    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.getPersistentData().contains(LOST)) {
            int code = player.getPersistentData().getInt(LOST);
            player.getPersistentData().remove(LOST);
            int before = code / 100, after = code % 100;
            Component sub = before != after
                    ? Component.translatable("message.soulsbattlegrounds.majin_tier", before, after)
                    : Component.translatable("message.soulsbattlegrounds.majin_so_marca");
            player.connection.send(new ClientboundSetTitlesAnimationPacket(8, 70, 20));
            player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.soulsbattlegrounds.majin_roubou")
                    .withStyle(s -> s.withColor(0xB04AD0).withBold(true))));
            player.connection.send(new ClientboundSetSubtitleTextPacket(sub.copy().withStyle(s -> s.withColor(0xE6E0EE))));
            if (before != after) {
                Tiers.apply(player);
                player.setHealth(player.getMaxHealth());
                Progression.sync(player);
            }
        }
        if (active(player)) {
            sync(player);
        }
    }

    static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.MajinState(player.getId(), active(player)));
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer && active(target)) {
            PacketDistributor.sendToPlayer(viewer, new ModPayloads.MajinState(target.getId(), true));
        }
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && active(player)) {
            player.getPersistentData().remove(OLD_OFF);
            sync(player);
        }
    }

    private static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && active(player)) {
            sync(player);
        }
    }

    public static void resetStatics() {
        LATER.clear();
        LAST_POP.clear();
    }
}
