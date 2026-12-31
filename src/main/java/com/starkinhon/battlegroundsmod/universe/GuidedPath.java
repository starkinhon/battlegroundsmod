// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.mojang.datafixers.util.Pair;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;
import com.starkinhon.battlegroundsmod.combat.Fx;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.npc.UniverseNpc;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.skill.ChallengeSpec;
import com.starkinhon.battlegroundsmod.world.Loaded;
import com.starkinhon.battlegroundsmod.world.ModWorldgen;
import com.starkinhon.battlegroundsmod.world.NarutoSites;
import com.starkinhon.battlegroundsmod.world.NarutoStructGen;
import com.starkinhon.battlegroundsmod.world.TimeChamber;
import com.starkinhon.battlegroundsmod.world.WorldSites;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// O Caminho (Stark 2026-11-19, "o mod tá com muito conteúdo, mas não tá amarrado pro player cabação entender"): after the
// intro, a mission shows up in the corner on its own and each universe has one path of 7 steps where every master sends
// the player to the next one. Approved doc: https://claude.ai/artifact/FANa91tMDfW4tA74cvJJhP.
// - It starts with the master nearest to where the player woke up (Stark picked it): Mestre Kame (Kame House), Kakashi
//   (Vila da Folha) or Yaga (Templos Antigos). The other two paths are there from the start (Diário, aba Caminho) and the
//   player picks which one the corner shows.
// - Flying is always the 3rd step (Stark: "voo é o meta completo do mod"). Gohan keeps his Tier 9 lock: finishing the
//   2nd step gives the Poder up to Tier 9 (Stark), and the step before a Tier 8 teacher (Rasengan, Reversão) up to Tier 8.
// - Every step is checked from what the game already keeps (the Kamehameha learned, the flight, the arena wins...), so an
//   old save starts where it already is, and a step done for one path counts for the others (flying is everyone's 3rd).
// - The three paths end in their book's boss (Freeza, Madara, Sukuna); all three done open the last one: Os mais fortes,
//   Hashirama or Freeza Poder Total out in the world.
// Only with progression on, in the overworld (Souls world or a normal one; Stark: never in a flat world).
// Kept per player in its persistent data (copied on death like the other missions).
public final class GuidedPath {
    public static final List<String> UNIS = List.of("dragonball", "naruto", "jujutsu");
    private static final List<String> SHORT = List.of("db", "nr", "jj");
    public static final int STEPS = 7;
    private static final String ON = "souls_cam_on";
    private static final String ACTIVE = "souls_cam_ativo";
    private static final String STEP = "souls_cam_";
    private static final String COUNT = "souls_cam_conta_";
    private static final String FINAL = "souls_cam_fim";
    private static final String MET = "souls_cam_viu_";
    private static final String RADAR = "souls_cam_radar";
    // Freeza beaten in Namek, at the end of the incursion (universe/namek/Incursao)
    private static final String NAMEK = "souls_cam_namek";
    private static final String INTERVIEW = "souls_cam_entrevista";
    private static final String YAGA_TALK = "souls_cam_yaga_perg";
    private static final String MAKI = "souls_cam_maki";
    private static final String CHOSEN = "souls_cam_escolhido";
    // the player took the path off the screen (Stark 2026-11-20, "fica na tela o tempo todo"): no corner panel, no arrow,
    // no gold diamond, no NOVA MISSÃO; the path keeps counting the same. Starts with STEP, so it survives death (Clone).
    private static final String HIDDEN = "souls_cam_oculto";
    private static final int INTERVIEW_TICKS = 60 * 20;

    private GuidedPath() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(GuidedPath::onTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, false, LivingDeathEvent.class, GuidedPath::onDeath);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            WAYS.remove(e.getEntity().getUUID());
            SEARCHES.remove(e.getEntity().getUUID());
            // the Yaga's corpses go with the player (they were left in the world, and two more came at the next try)
            stopInterview(e.getEntity().getUUID(), e.getEntity().level() instanceof ServerLevel level ? level : null);
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.Clone e) -> {
            // the path survives death like the other missions (persistent data is not copied by itself)
            CompoundTag from = e.getOriginal().getPersistentData(), to = e.getEntity().getPersistentData();
            for (String key : from.getAllKeys()) {
                if (key.startsWith(STEP) && !to.contains(key)) {
                    to.put(key, from.get(key).copy());
                }
            }
        });
        introHook();
    }

    // ---------------------------------------------------------------- start

    // The intro (intro.Intro) posts IntroDoneEvent when it ends or is skipped: the path starts there. The tick also starts
    // it once the intro is marked done, for a save that went through the intro before this was in the game.
    private static void introHook() {
        NeoForge.EVENT_BUS.addListener((com.starkinhon.battlegroundsmod.intro.IntroDoneEvent e) -> begin(e.getPlayer()));
    }

    private static boolean here(ServerPlayer player) {
        return Progression.on(player) && player.level().dimension() == Level.OVERWORLD;
    }

    public static boolean started(ServerPlayer player) {
        return player.getPersistentData().getBoolean(ON);
    }

    // Starts the path (once): the nearest of the three masters goes in the corner.
    public static void begin(ServerPlayer player) {
        if (started(player) || !here(player)) {
            return;
        }
        searching = false;
        String first = nearest(player);
        if (searching) {
            return; // the biome is still being looked for: the tick asks again in a second
        }
        CompoundTag tag = player.getPersistentData();
        tag.putBoolean(ON, true);
        tag.putString(ACTIVE, first);
        // an old save: steps already done count right away (quietly)
        for (String uni : UNIS) {
            check(player, uni, false);
        }
        announce(player);
        sync(player);
    }

    // The master nearest to the player: Kame House, the Vila da Folha or the Templos Antigos.
    private static String nearest(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos from = player.blockPosition();
        double best = Double.MAX_VALUE;
        String pick = "dragonball";
        BlockPos kame = WorldSites.locate(level, WorldSites.KAME, from, 6);
        if (kame != null) {
            best = dist(from, kame);
        }
        BlockPos folha = NarutoSites.locate(level, NarutoStructGen.FOLHA, from, 5);
        if (folha != null && dist(from, folha) < best) {
            best = dist(from, folha);
            pick = "naruto";
        }
        BlockPos templo = biome(player, ModWorldgen.TEMPLOS_ANTIGOS, from, 2400);
        if (templo != null && dist(from, templo) < best) {
            pick = "jujutsu";
        }
        return pick;
    }

    private static double dist(BlockPos a, BlockPos b) {
        double dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }

    // The nearest patch of a biome, from the world's noise. The search takes from tens to hundreds of ms, so it runs beside the server
    // (Stark's PC, 2026-12-31: the arrow's search froze the mobs for over 300 ms at Goku's house): "searching" is set and null comes back
    // until the answer is there.
    private static BlockPos biome(ServerPlayer player, ResourceKey<Biome> key, BlockPos from, int radius) {
        searchedBiome = true;
        lastBiome = key;
        Search search = SEARCHES.get(player.getUUID());
        ServerLevel level = player.serverLevel();
        if (search == null || search.key() != key || search.level() != level || search.from().distSqr(from) > 200 * 200) {
            var source = level.getChunkSource();
            var biomes = source.getGenerator().getBiomeSource();
            var sampler = source.randomState().sampler();
            search = new Search(key, level, from, CompletableFuture.supplyAsync(() -> {
                Pair<BlockPos, Holder<Biome>> found = biomes.findClosestBiome3d(from, radius, 32, 64, h -> h.is(key), sampler, level);
                return found == null ? Optional.empty() : Optional.of(found.getFirst());
            }, Util.backgroundExecutor()));
            SEARCHES.put(player.getUUID(), search);
        }
        if (!search.found().isDone()) {
            searching = true;
            return null;
        }
        SEARCHES.remove(player.getUUID());
        return search.found().isCompletedExceptionally() ? null : search.found().join().orElse(null);
    }

    private record Search(ResourceKey<Biome> key, ServerLevel level, BlockPos from, CompletableFuture<Optional<BlockPos>> found) {
    }

    private static final Map<UUID, Search> SEARCHES = new HashMap<>();
    // Set by biome() while its answer is not there yet.
    private static boolean searching;

    // ---------------------------------------------------------------- state

    public static int step(ServerPlayer player, String uni) {
        return Math.max(0, Math.min(STEPS, player.getPersistentData().getInt(STEP + uni)));
    }

    public static boolean finished(ServerPlayer player, String uni) {
        return step(player, uni) >= STEPS;
    }

    public static String active(ServerPlayer player) {
        String a = player.getPersistentData().getString(ACTIVE);
        return a.isEmpty() ? "dragonball" : a;
    }

    // 0 closed, 1 open (Os mais fortes), 2 done
    private static int fin(ServerPlayer player) {
        return player.getPersistentData().getInt(FINAL);
    }

    private static String id(String uni, int step) {
        return "cam_" + SHORT.get(UNIS.indexOf(uni)) + (step + 1);
    }

    // The id of the step the corner shows ("cam_db3", "cam_fim"), or "" when nothing.
    private static String shownId(ServerPlayer player) {
        if (!started(player)) {
            return "";
        }
        String uni = active(player);
        if (!finished(player, uni)) {
            return id(uni, step(player, uni));
        }
        return fin(player) == 1 ? "cam_fim" : "";
    }

    private static int count(ServerPlayer player, String uni) {
        return player.getPersistentData().getInt(COUNT + uni);
    }

    private static boolean met(ServerPlayer player, String npc) {
        return player.getPersistentData().getBoolean(MET + npc);
    }

    private static void meet(ServerPlayer player, String npc) {
        player.getPersistentData().putBoolean(MET + npc, true);
    }

    private static boolean flag(ServerPlayer player, String key) {
        return player.getPersistentData().getBoolean(key);
    }

    // The universe's SubAlmas beaten in the Livro dos Desafios (Stark 2026-12-04, the audit: the step asked for 2 wins and
    // the book's boss opens with 3 SubAlmas, so the step ended with the boss still locked; now the step is the boss's lock).
    private static int winsIn(ServerPlayer player, String uni) {
        ChallengeSpec.Universe u = ChallengeSpec.get().universe(uni);
        return u == null ? 0 : ChallengeArenas.subsBeaten(ChallengeArenas.wins(player), u);
    }

    // How many SubAlmas open the universe's bosses (ChallengeArenas.subsNeeded, 3).
    private static int winsGoal(String uni) {
        ChallengeSpec.Universe u = ChallengeSpec.get().universe(uni);
        return u == null ? 3 : Math.max(1, ChallengeArenas.subsNeeded(u));
    }

    // Whether the step is done, from what the game keeps.
    private static boolean done(ServerPlayer player, String uni, int step) {
        return switch (uni) {
            case "dragonball" -> switch (step) {
                case 0 -> met(player, "mestre_kame") || DbActivities.knowsKamehameha(player);
                case 1 -> DbActivities.knowsKamehameha(player);
                case 2 -> Flight.knows(player);
                // the radar from Bulma first (Stark 2026-12-04, auditoria: Gohan's four-star ball closed this step the
                // second the flight was learned, so Bulma and her radar were skipped while he sent you to her)
                case 3 -> flag(player, RADAR) && (DragonBallWorld.hasAnyBall(player) || DragonBallWorld.noneFree(player));
                case 4 -> winsIn(player, uni) >= winsGoal(uni);
                case 5 -> TimeChamber.entered(player);
                // Stark, 2026-12-31: the path ends in Namek itself; the book's Freeza only on a world whose Namek is the old one
                default -> flag(player, NAMEK)
                        || !com.starkinhon.battlegroundsmod.universe.namek.Incursao.existe(player.server) && ChallengeArenas.wins(player).contains("freeza");
            };
            case "naruto" -> switch (step) {
                case 0 -> met(player, "kakashi") || EnergyControl.knows(player) || flag(player, MasterTraining.BELLS_DONE);
                case 1 -> EnergyControl.knows(player);
                case 2 -> Flight.knows(player);
                case 3 -> flag(player, MasterTraining.RASENGAN_DONE);
                case 4 -> winsIn(player, uni) >= winsGoal(uni);
                case 5 -> SageMode.knows(player);
                default -> ChallengeArenas.wins(player).contains("madara");
            };
            default -> switch (step) {
                case 0 -> met(player, "yaga") || flag(player, INTERVIEW);
                case 1 -> flag(player, INTERVIEW);
                case 2 -> Flight.knows(player);
                case 3 -> count(player, uni) >= 10;
                case 4 -> ReverseCurse.knows(player);
                case 5 -> flag(player, MAKI) && winsIn(player, uni) >= winsGoal(uni);
                default -> ChallengeArenas.wins(player).contains("sukuna");
            };
        };
    }

    // The bar of the step (count, goal), goal 0 = no bar.
    private static int[] bar(ServerPlayer player, String uni, int step) {
        if (step == 4 && !uni.equals("jujutsu")) {
            return new int[] {Math.min(winsGoal(uni), winsIn(player, uni)), winsGoal(uni)};
        }
        if (uni.equals("jujutsu")) {
            if (step == 1) {
                Interview f = FIGHTS.get(player.getUUID());
                return new int[] {f == null ? 0 : Math.min(60, f.ticks / 20), 60};
            }
            if (step == 3) {
                return new int[] {Math.min(10, count(player, uni)), 10};
            }
            if (step == 5 && flag(player, MAKI)) {
                return new int[] {Math.min(winsGoal(uni), winsIn(player, uni)), winsGoal(uni)};
            }
        }
        return new int[] {0, 0};
    }

    // Poder each step pays (a part of the tier, like the old Bulma chain) and the tier it makes sure of.
    private static final double[] PODER = {0.15, 0.3, 0.3, 0.3, 0.5, 0.5, 1.0};
    // Stark 2026-12-04 ("concluir as missões dos paths tá dando MT POWER... um pouco menos da metade na vdd"): every step
    // pays 45% of the table above (a whole path went from 3.05 tiers' worth of Poder to ~1.37). The tier floors (reach) stay.
    private static final double PODER_MULT = 0.45;

    private static int tierAfter(String uni, int step) {
        if (step == 1) {
            return Tiers.HUMANO - 1;
        }
        if (uni.equals("naruto") && step == 2 || uni.equals("jujutsu") && step == 3) {
            return Tiers.HUMANO - 2;
        }
        return -1;
    }

    // ---------------------------------------------------------------- the tick

    private static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 10 == 3) {
            interview(player);
        }
        if (player.tickCount % 20 != 7 || !here(player)) {
            return;
        }
        if (!started(player)) {
            if (com.starkinhon.battlegroundsmod.intro.Intro.done(player)) {
                begin(player);
            }
            return;
        }
        boolean changed = false;
        for (String uni : UNIS) {
            changed |= check(player, uni, true);
        }
        if (player.tickCount % 100 == 7) {
            homes(player);
        }
        if (changed || player.tickCount % 200 == 7) {
            sync(player);
        }
    }

    // Moves a path on while its step is done; returns whether it moved.
    private static boolean check(ServerPlayer player, String uni, boolean loud) {
        boolean moved = false, was = finished(player, uni);
        int guard = 0;
        while (!finished(player, uni) && done(player, uni, step(player, uni)) && guard++ < STEPS) {
            complete(player, uni, loud && uni.equals(active(player)));
            moved = true;
        }
        if (moved) {
            afterMove(player, uni, loud);
            if (!was && finished(player, uni)) {
                unlocked(player, uni, loud);
            }
        }
        if (fin(player) == 0 && finished(player, "dragonball") && finished(player, "naruto") && finished(player, "jujutsu")) {
            player.getPersistentData().putInt(FINAL, 1);
            if (loud) {
                player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
                player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.soulsbattlegrounds.caminho.acordou")
                        .withStyle(s -> s.withColor(0xD8352A).withBold(true))));
                player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("message.soulsbattlegrounds.caminho.acordou_sub")));
                Fx.sound(player.serverLevel(), player.position(), SoundEvents.WITHER_SPAWN, 0.5f, 0.7f);
            }
            moved = true;
        }
        return moved;
    }

    // The incursion in Namek won: the last step closes there, without waiting to be back on Earth.
    public static void namek(ServerPlayer player) {
        player.getPersistentData().putBoolean(NAMEK, true);
        if (started(player)) {
            check(player, "dragonball", true);
            sync(player);
            DbQuests.sync(player);
        }
    }

    // Tests: the path right at its last step (/soul incursao passo).
    public static void testaNamek(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        tag.putBoolean(ON, true);
        tag.putString(ACTIVE, "dragonball");
        tag.putInt(STEP + "dragonball", STEPS - 1);
        tag.remove(NAMEK);
        announce(player);
        sync(player);
        DbQuests.sync(player);
    }

    private static void complete(ServerPlayer player, String uni, boolean shown) {
        int step = step(player, uni);
        String sid = id(uni, step);
        CompoundTag tag = player.getPersistentData();
        tag.putInt(STEP + uni, step + 1);
        tag.putInt(COUNT + uni, 0);
        double poder = PODER[Math.min(step, PODER.length - 1)] * PODER_MULT;
        Progression.add(player, Progression.cost(Tiers.of(player)) * poder);
        int tier = tierAfter(uni, step);
        if (tier >= 0) {
            reach(player, tier);
        }
        List<String> rewards = new ArrayList<>();
        rewards.add("__poder");
        if (uni.equals("jujutsu") && step == 1) {
            give(player, new ItemStack(ModItems.CURSED_DOLL.get()));
            rewards.add("boneco_amaldicoado 1");
        }
        if (shown) {
            PacketDistributor.sendToPlayer(player, new ModPayloads.MissionEvent(sid, sid, color(uni), true, List.copyOf(rewards)));
        }
        push(player, uni, step);
    }

    // A finished path opens its end-game boss (Stark 2026-12-02: "as missões agora vão ser requisito pra liberar os chefes"):
    // Dragon Ball the Freeza em Poder Total ship (FzShip), Naruto Hashirama at the Senju crest (NarutoActivities), Jujutsu
    // Toji in Shibuya (TojiHunt). The tier, the once a day and the 10 days of the world still hold on top of it.
    public static boolean bossOpen(ServerPlayer player, String uni) {
        return finished(player, uni);
    }

    // The title and a chat line saying which boss the path just opened (only when it ends live, not on an old save).
    private static void unlocked(ServerPlayer player, String uni, boolean loud) {
        if (!loud) {
            return;
        }
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.soulsbattlegrounds.caminho.libera." + uni)
                .withStyle(s -> s.withColor(0xD8352A).withBold(true))));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("message.soulsbattlegrounds.caminho.libera." + uni + ".sub")));
        player.sendSystemMessage(Component.translatable("message.soulsbattlegrounds.caminho.libera." + uni + ".chat").withStyle(s -> s.withColor(0xFF8A7A)));
    }

    // Makes sure the player is at least at this tier (Stark: "concluindo a missão anterior você ganha o tier 9").
    private static void reach(ServerPlayer player, int tier) {
        if (Tiers.of(player) <= tier) {
            return;
        }
        var data = player.getData(ModAttachments.POWER);
        double need = -data.poder;
        for (int t = data.tier; t > tier; t--) {
            need += Progression.cost(t);
        }
        if (need > 0) {
            Progression.add(player, need + 0.01);
        }
    }

    // A path moved: the next one is the active when it ended, and the new step shows (NOVA MISSÃO).
    private static void afterMove(ServerPlayer player, String uni, boolean loud) {
        if (finished(player, uni) && uni.equals(active(player))) {
            for (String other : UNIS) {
                if (!finished(player, other)) {
                    player.getPersistentData().putString(ACTIVE, other);
                    break;
                }
            }
        }
        if (loud && (uni.equals(active(player)) || finished(player, uni))) {
            announce(player);
        }
    }

    private static void announce(ServerPlayer player) {
        if (hidden(player)) {
            return;
        }
        String sid = shownId(player);
        if (!sid.isEmpty()) {
            PacketDistributor.sendToPlayer(player, new ModPayloads.MissionEvent(sid, sid, color(active(player)), false, List.of()));
        }
    }

    private static int color(String uni) {
        return switch (uni) {
            case "naruto" -> 0xF28C28;
            case "jujutsu" -> 0x7A5CFF;
            default -> 0xFF9A2E;
        };
    }

    // The player picked which path the corner shows (Diário, aba Caminho).
    public static void pick(ServerPlayer player, String uni) {
        if (!started(player) || !UNIS.contains(uni) || finished(player, uni)) {
            return;
        }
        player.getPersistentData().putString(ACTIVE, uni);
        player.getPersistentData().putBoolean(CHOSEN, true);
        // picking a path to follow puts it back on the screen
        player.getPersistentData().remove(HIDDEN);
        WAYS.remove(player.getUUID());
        announce(player);
        sync(player);
        DbQuests.sync(player);
    }

    public static boolean hidden(ServerPlayer player) {
        return player.getPersistentData().getBoolean(HIDDEN);
    }

    // The player shows or hides the path on the screen (Diário, aba Caminho: clicking the path being followed). Only the
    // screen: the steps, the masters and the rewards run the same.
    public static void track(ServerPlayer player, boolean show) {
        if (!started(player) || hidden(player) == !show) {
            // nothing to change: the Diário had guessed it, put it right
            sync(player);
            return;
        }
        if (show) {
            player.getPersistentData().remove(HIDDEN);
        } else {
            player.getPersistentData().putBoolean(HIDDEN, true);
        }
        player.displayClientMessage(Component.translatable(show ? "message.soulsbattlegrounds.caminho.mostrar" : "message.soulsbattlegrounds.caminho.ocultar")
                .withStyle(s -> s.withColor(0xF2C94C)), true);
        sync(player);
        DbQuests.sync(player);
    }

    // ---------------------------------------------------------------- what the masters say

    // One line said by an NPC (the talk scene's style in the chat: gold name), for the ones said on their own when a step
    // ends next to them.
    private static void say(ServerPlayer player, String npc, Component line) {
        Component name = Component.translatable("entity.soulsbattlegrounds.npc_" + npc);
        player.sendSystemMessage(Component.empty().append(name.copy().withStyle(s -> s.withColor(0xF2C94C).withBold(true)))
                .append(Component.literal(": ").withStyle(s -> s.withColor(0xAAAAAA))).append(line.copy().withStyle(s -> s.withColor(0xE6E0EE))));
    }

    private static Component line(String key) {
        return Component.translatable("caminho.soulsbattlegrounds." + key);
    }

    private static boolean near(ServerPlayer player, String npc, double radius) {
        return !player.serverLevel().getEntitiesOfClass(UniverseNpc.class, player.getBoundingBox().inflate(radius),
                n -> n.isAlive() && n.npcId().equals(npc)).isEmpty();
    }

    // What the master says when a step ends next to them (and the line that sends the player on).
    private static void push(ServerPlayer player, String uni, int step) {
        String key = null, npc = null;
        if (step == 2) {
            // the flight: Gohan sends you on, by the path the corner shows
            npc = "gohan";
            key = "gohan." + active(player);
        } else if (step == 1 && !uni.equals("naruto")) {
            // Kakashi's step ends while talking to him: his "passou" comes in the same talk (after), not again in the chat
            npc = uni.equals("dragonball") ? "mestre_kame" : "yaga";
            key = npc + ".passou";
        }
        if (key != null && near(player, npc, 32)) {
            say(player, npc, line(key));
        }
    }

    // A conversation the path takes over (the first meeting with questions, Bulma's radar, the Yaga's interview...).
    public record Question(Component label, Component answer, boolean server) {
    }

    public record Talk(Component line, List<Question> questions) {
    }

    // The path's own conversation with this NPC now, or null (then the NPC talks as always).
    public static Talk talk(ServerPlayer player, UniverseNpc npc) {
        if (!started(player) || !here(player)) {
            return null;
        }
        String who = npc.npcId();
        int db = step(player, "dragonball"), nr = step(player, "naruto"), jj = step(player, "jujutsu");
        switch (who) {
            case "mestre_kame" -> {
                if (db == 0 && !met(player, who)) {
                    return new Talk(line("kame.chegada"), List.of(
                            new Question(line("p.lugar"), line("kame.lugar"), false),
                            new Question(line("p.almas"), line("kame.almas"), false),
                            new Question(line("p.lutar"), line("kame.lutar"), true)));
                }
            }
            case "kakashi" -> {
                if (nr == 0 && !met(player, who)) {
                    return new Talk(line("kakashi.chegada"), List.of(
                            new Question(line("p.lugar"), line("kakashi.lugar"), false),
                            new Question(line("p.energia"), line("kakashi.energia"), false),
                            new Question(line("p.treina"), line("kakashi.treina"), true)));
                }
            }
            case "yaga" -> {
                if (jj == 0) {
                    return new Talk(line("yaga.chegada"), List.of(
                            new Question(line("p.forte"), line("yaga.hm"), true),
                            new Question(line("p.proteger"), line("yaga.hm"), true),
                            new Question(line("p.seila"), line("yaga.hm"), true)));
                }
                if (jj == 1 && !FIGHTS.containsKey(player.getUUID())) {
                    startInterview(player, npc);
                    return new Talk(line("yaga.denovo"), List.of());
                }
                if (jj >= 2 && !flag(player, YAGA_TALK)) {
                    player.getPersistentData().putBoolean(YAGA_TALK, true);
                    return new Talk(line("yaga.pergunta"), List.of(
                            new Question(line("p.lugar"), line("yaga.lugar"), false),
                            new Question(line("p.maldicoes"), line("yaga.maldicoes"), false),
                            new Question(line("p.agora"), line(jj == 2 ? "yaga.voo" : jj == 3 ? "yaga.aldeia" : "yaga.agora"), false)));
                }
            }
            case "bulma" -> {
                if (db == 3 && !flag(player, RADAR)) {
                    player.getPersistentData().putBoolean(RADAR, true);
                    give(player, new ItemStack(ModItems.DRAGON_RADAR.get()));
                    // one star comes near, so the first hunt with it is a walk (universe/DragonBallWorld.firstRadar); not
                    // for one who already carries a ball (Gohan's): the step closes at once and the star sat there for
                    // nothing (Stark 2026-12-04, 2ª revisão)
                    boolean has = DragonBallWorld.hasAnyBall(player);
                    if (!has) {
                        DragonBallWorld.firstRadar(player);
                    }
                    give(player, new ItemStack(ModItems.SCOUTER.get()));
                    WAYS.remove(player.getUUID());
                    sync(player);
                    DbQuests.sync(player);
                    // every ball has an owner: the radar alone closes the step, and she says so
                    return new Talk(line(!has && DragonBallWorld.noneFree(player) ? "bulma.radar_dono" : "bulma.radar"), List.of());
                }
            }
            case "jiraiya" -> {
                if (nr == 5 && !SageMode.knows(player)) {
                    List<String> techniques = new ArrayList<>(player.getData(ModAttachments.TECHNIQUES));
                    techniques.add(SageMode.TECHNIQUE);
                    player.setData(ModAttachments.TECHNIQUES, List.copyOf(techniques));
                    EnergyControl.sync(player);
                    player.connection.send(new ClientboundSetTitlesAnimationPacket(8, 60, 20));
                    player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("message.soulsbattlegrounds.technique_learned")
                            .withStyle(s -> s.withColor(0xF2C94C).withBold(true))));
                    player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("technique.soulsbattlegrounds.modo_sabio")));
                    Fx.sound(player.serverLevel(), player.position(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1.2f);
                    return new Talk(line("jiraiya.sabio"), List.of());
                }
            }
            case "maki" -> {
                if (jj == 5 && makiGives(player)) {
                    return new Talk(line("maki.chegada"), List.of());
                }
            }
            default -> {
            }
        }
        return null;
    }

    // A question answered on the server's side (choice = its place in the list).
    public static Component answer(ServerPlayer player, UniverseNpc npc, int choice) {
        if (!started(player)) {
            return null;
        }
        switch (npc.npcId()) {
            case "mestre_kame" -> {
                meet(player, "mestre_kame");
                check(player, "dragonball", true);
                sync(player);
                return line("kame.lutar"); // and the Turtle Training starts (npc/Talks)
            }
            case "kakashi" -> {
                meet(player, "kakashi");
                check(player, "naruto", true);
                sync(player);
                return line("kakashi.treina");
            }
            case "yaga" -> {
                if (step(player, "jujutsu") == 0) {
                    meet(player, "yaga");
                    check(player, "jujutsu", true);
                    startInterview(player, npc);
                    sync(player);
                    return line("yaga.hm");
                }
                return null;
            }
            default -> {
                return null;
            }
        }
    }

    // A line said before the NPC's own (the first time a master sees you on this step), or null.
    public static Component before(ServerPlayer player, String npc) {
        if (!started(player) || !here(player)) {
            return null;
        }
        int nr = step(player, "naruto"), jj = step(player, "jujutsu");
        if (npc.equals("jiraiya") && nr == 3 && !met(player, "jiraiya")) {
            meet(player, "jiraiya");
            return line("jiraiya.chegada");
        }
        if (npc.equals("shoko") && jj == 4 && !met(player, "shoko")) {
            meet(player, "shoko");
            return line("shoko.chegada");
        }
        return null;
    }

    // A line said after the NPC's own, that points to the next place, or null.
    public static Component after(ServerPlayer player, String npc) {
        if (!started(player) || !here(player)) {
            return null;
        }
        int nrBefore = step(player, "naruto");
        for (String uni : UNIS) {
            check(player, uni, true);
        }
        int db = step(player, "dragonball"), nr = step(player, "naruto"), jj = step(player, "jujutsu");
        String key = switch (npc) {
            case "mestre_kame" -> db == 2 ? "kame.voo" : null;
            case "gohan" -> db == 3 ? "gohan.dragonball" : null;
            case "bulma" -> db == 3 && flag(player, RADAR) ? "bulma.esfera" : db == 4 ? "bulma.livro" : db == 5 ? "bulma.karin"
                    : db == 6 && com.starkinhon.battlegroundsmod.universe.namek.Incursao.existe(player.server) ? "bulma.namek" : null;
            case "korin" -> db == 5 ? "korin.sala" : db == 6 ? com.starkinhon.battlegroundsmod.universe.namek.Incursao.existe(player.server) ? "korin.namek" : "korin.freeza" : null;
            case "kakashi" -> nr == 2 ? (nrBefore == 1 ? "kakashi.passou" : "kakashi.voo") : nr == 3 ? "kakashi.jiraiya" : null;
            case "jiraiya" -> nr == 4 ? "jiraiya.livro" : nr == 6 ? "jiraiya.madara" : null;
            case "yaga" -> jj == 2 ? "yaga.voo" : jj == 3 ? "yaga.aldeia" : jj == 4 ? "yaga.shoko" : jj == 6 ? "yaga.sukuna" : null;
            case "shoko" -> jj == 5 ? "shoko.maki" : null;
            case "maki" -> jj >= 5 && flag(player, MAKI) ? "maki.livro" : null;
            default -> null;
        };
        return key == null ? null : line(key);
    }

    // Maki's Nuvem Brincalhona, once per player (the path's step 6, or an NPC met off the path: npc/Npcs). True when given now.
    public static boolean makiGives(ServerPlayer player) {
        if (flag(player, MAKI)) {
            return false;
        }
        player.getPersistentData().putBoolean(MAKI, true);
        give(player, new ItemStack(ModItems.PLAYFUL_CLOUD.get()));
        sync(player);
        DbQuests.sync(player);
        return true;
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    // ---------------------------------------------------------------- the Yaga's interview

    // The manga's interview: the answer does not matter, his cursed corpses attack. Hold out 60 s near him; two straw
    // corpses (the Templos' boneco) are always on you, a new one when one falls. Dying or running off ends it: talk to
    // him again.
    private static final class Interview {
        final BlockPos at;
        final List<UUID> dolls = new ArrayList<>();
        int ticks, wait = 60;

        Interview(BlockPos at) {
            this.at = at;
        }
    }

    private static final Map<UUID, Interview> FIGHTS = new HashMap<>();

    private static void startInterview(ServerPlayer player, UniverseNpc npc) {
        stopInterview(player.getUUID(), player.serverLevel());
        FIGHTS.put(player.getUUID(), new Interview(npc.blockPosition()));
    }

    private static void stopInterview(UUID id, ServerLevel level) {
        Interview f = FIGHTS.remove(id);
        if (f == null || level == null) {
            return;
        }
        for (UUID d : f.dolls) {
            if (level.getEntity(d) instanceof Entity e) {
                e.discard();
            }
        }
    }

    // every 10 ticks
    private static void interview(ServerPlayer player) {
        Interview f = FIGHTS.get(player.getUUID());
        if (f == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!player.isAlive() || player.level().dimension() != Level.OVERWORLD || player.blockPosition().distSqr(f.at) > 40 * 40) {
            stopInterview(player.getUUID(), level);
            say(player, "yaga", line("yaga.falhou"));
            return;
        }
        if (f.wait > 0) {
            // the scene closes before the corpses stand up
            f.wait -= 10;
            return;
        }
        f.dolls.removeIf(d -> !(level.getEntity(d) instanceof LivingEntity e) || !e.isAlive());
        var type = ModEntities.JJ_MOBS.get("jj_boneco");
        while (type != null && f.dolls.size() < 2) {
            double a = player.getRandom().nextDouble() * Math.PI * 2;
            // on the player's floor (the courtyard), not the heightmap's top: that was the hall's roof or a lantern
            BlockPos at = DbActivities.groundNear(level, player, (int) Math.floor(player.getX() + Math.cos(a) * 6),
                    (int) Math.floor(player.getZ() + Math.sin(a) * 6), 4);
            if (at == null) {
                break;
            }
            Entity doll = type.get().spawn(level, at, MobSpawnType.EVENT);
            if (!(doll instanceof Mob mob)) {
                break;
            }
            mob.setTarget(player);
            mob.setLastHurtByMob(player);
            MissionMobs.mark(mob);
            Fx.burst(level, net.minecraft.core.particles.ParticleTypes.CLOUD, mob.position().add(0, 0.6, 0), 10, 0.3, 0.02);
            f.dolls.add(mob.getUUID());
        }
        for (UUID d : f.dolls) {
            if (level.getEntity(d) instanceof Mob mob && mob.getTarget() != player) {
                mob.setTarget(player);
            }
        }
        f.ticks += 10;
        if (f.ticks % 200 == 0 && f.ticks < INTERVIEW_TICKS) {
            DbQuests.sync(player);
        }
        if (f.ticks == 400) {
            say(player, "yaga", line("yaga.meio"));
        }
        if (f.ticks >= INTERVIEW_TICKS) {
            stopInterview(player.getUUID(), level);
            player.getPersistentData().putBoolean(INTERVIEW, true);
            check(player, "jujutsu", true);
            sync(player);
            DbQuests.sync(player);
        }
    }

    // ---------------------------------------------------------------- kills

    private static void onDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead.level().isClientSide()) {
            return;
        }
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()).getPath();
        // who gets the kill like the Poder does (Progression.killer): the one who hit, else whoever the game credits, so a
        // curse burned, bled or finished by a summon counts too (Stark 2026-12-04, second review)
        ServerPlayer killer = event.getSource().getEntity() instanceof ServerPlayer hit ? hit
                : dead.getKillCredit() instanceof ServerPlayer credit ? credit : null;
        if (killer != null && !killer.isSpectator() && curse(id)) {
            // the killer and the friends of their group nearby (Progression.PARTY_RANGE, the same as the shared Poder):
            // playing together, each one used to need ten kills of their own (Stark 2026-12-04, the audit)
            List<ServerPlayer> who = new ArrayList<>();
            who.add(killer);
            for (ServerPlayer mate : com.starkinhon.battlegroundsmod.challenge.ArenaParty.others(killer)) {
                if (mate.isAlive() && mate.level() == killer.level()
                        && mate.distanceToSqr(killer) <= com.starkinhon.battlegroundsmod.power.Progression.PARTY_RANGE * com.starkinhon.battlegroundsmod.power.Progression.PARTY_RANGE) {
                    who.add(mate);
                }
            }
            for (ServerPlayer player : who) {
                if (started(player) && step(player, "jujutsu") == 3) {
                    CompoundTag tag = player.getPersistentData();
                    tag.putInt(COUNT + "jujutsu", tag.getInt(COUNT + "jujutsu") + 1);
                    DbQuests.sync(player);
                }
            }
        }
        if (dead.getType() == ModEntities.HASHIRAMA.get() || dead.getType() == ModEntities.FREEZA_TOTAL.get() || dead.getType() == ModEntities.TOJI.get()) {
            // only the ones that came by themselves out in the world count (not a spawn egg, an arena or a run)
            if (!dead.getPersistentData().getBoolean(com.starkinhon.battlegroundsmod.boss.EndBossLoot.WORLD_TAG)) {
                return;
            }
            if (dead.level() instanceof ServerLevel level) {
                // beaten: now the 10 Minecraft days for the whole world (boss/WorldBossCooldown)
                com.starkinhon.battlegroundsmod.boss.WorldBossCooldown.used(level, dead.getType() == ModEntities.HASHIRAMA.get()
                        ? com.starkinhon.battlegroundsmod.boss.WorldBossCooldown.HASHIRAMA : dead.getType() == ModEntities.TOJI.get()
                        ? com.starkinhon.battlegroundsmod.boss.WorldBossCooldown.TOJI : com.starkinhon.battlegroundsmod.boss.WorldBossCooldown.FREEZA);
                for (ServerPlayer p : level.getPlayers(p -> p.distanceToSqr(dead) < 96 * 96)) {
                    if (fin(p) == 1) {
                        p.getPersistentData().putInt(FINAL, 2);
                        PacketDistributor.sendToPlayer(p, new ModPayloads.MissionEvent("cam_fim", "cam_fim", 0xD8352A, true, List.of()));
                        sync(p);
                        DbQuests.sync(p);
                    }
                }
            }
        }
    }

    // An exorcised curse: the Jujutsu biomes' (not the Colônia's people, nor Mechamaru's puppet) and the old ones.
    private static boolean curse(String id) {
        if (id.equals("maldicao_menor") || id.equals("maldicao_grau2")) {
            return true;
        }
        return id.startsWith("jj_") && !id.equals("jj_abate") && !id.equals("jj_kogane") && !id.equals("jj_mechamaru");
    }

    // ---------------------------------------------------------------- where the arrow points

    // slow: the arrow came from the biome search (or found nothing), the costly one; npc: it is the master himself;
    // biome: the biome the arrow fell back to (null: a place or an NPC); inside: looked for again from inside that biome
    private record Way(String id, BlockPos pos, long at, BlockPos from, boolean slow, boolean npc, ResourceKey<Biome> biome,
            boolean inside) {
    }

    // Set by biome() while target() runs: whether the arrow had to come from the biome search.
    private static boolean searchedBiome;
    // Set by biome() and npcNear() while target() runs: the biome the arrow fell back to, whether it is the master himself.
    private static ResourceKey<Biome> lastBiome;
    private static boolean fromNpc;

    private static final Map<UUID, Way> WAYS = new HashMap<>();

    public static void resetStatics() {
        FIGHTS.clear();
        WAYS.clear();
        SEARCHES.clear();
    }

    // The place the step sends the player (null: none, like the Livro dos Desafios).
    private static BlockPos target(ServerPlayer player, String sid) {
        ServerLevel level = player.serverLevel();
        BlockPos from = player.blockPosition();
        return switch (sid) {
            // Every step that sends the player to someone or somewhere: the NPC if he is around, else the nearest place
            // (the ones already made, then the noise out to about 2,700 blocks), else the place's biome, so the arrow
            // never just vanishes (Stark 2026-12-04: Bulma's and Jiraiya's steps showed no arrow when the place was
            // farther than that). The place itself comes in as the player walks there (way: again after 150 blocks).
            case "cam_db1", "cam_db2" -> orElse(npcNear(player, ModEntities.NPC_MESTRE_KAME.get()),
                    () -> place(c -> WorldSites.locate(level, WorldSites.KAME, from, c), 6),
                    () -> biome(player, ModWorldgen.MAR_DO_SUL, from, 2400));
            case "cam_db3", "cam_nr3", "cam_jj3" -> orElse(npcNear(player, ModEntities.NPC_GOHAN.get()),
                    () -> place(c -> WorldSites.locate(level, WorldSites.GOKU, from, c), 6),
                    () -> biome(player, ModWorldgen.MONTANHAS_PAOZU, from, 2400));
            case "cam_db4" -> flag(player, RADAR) ? null : orElse(npcNear(player, ModEntities.NPC_BULMA.get()),
                    () -> place(c -> WorldSites.locate(level, WorldSites.CAPSULE, from, c), 6),
                    () -> biome(player, ModWorldgen.TERRAS_DO_DRAGAO, from, 2400));
            case "cam_db6" -> orElse(npcNear(player, ModEntities.NPC_KORIN.get()),
                    () -> place(c -> WorldSites.locate(level, WorldSites.KARIN, from, c), 6),
                    () -> biome(player, ModWorldgen.TERRA_SAGRADA, from, 2400));
            // the pad to Namek, in the yard of the Capsule Corp
            case "cam_db7" -> com.starkinhon.battlegroundsmod.universe.namek.Incursao.existe(player.server) ? orElse(
                    place(c -> WorldSites.namekPad(level, from, c), 6),
                    () -> biome(player, ModWorldgen.TERRAS_DO_DRAGAO, from, 2400)) : null;
            case "cam_db6b" -> {
                // the tower climbed: the arrow goes on to the Sala do Tempo's door, behind Kami's palace (Stark
                // 2026-11-20: up at the palace the arrow still pointed back down at Korin)
                BlockPos tower = WorldSites.locate(level, WorldSites.KARIN, from, 6);
                yield tower == null ? null : WorldSites.timeChamberDoor(level, tower);
            }
            case "cam_nr1", "cam_nr2" -> orElse(npcNear(player, ModEntities.NPC_KAKASHI.get()),
                    () -> place(c -> NarutoSites.locate(level, NarutoStructGen.FOLHA, from, c), 5),
                    () -> biome(player, ModWorldgen.FLORESTA_DA_FOLHA, from, 2400));
            case "cam_nr4", "cam_nr6" -> orElse(npcNear(player, ModEntities.NPC_JIRAIYA.get()),
                    () -> place(c -> nearest(from, NarutoSites.locate(level, NarutoStructGen.MYOBOKU, from, c),
                            NarutoSites.locate(level, NarutoStructGen.PICO, from, c)), 5),
                    () -> biome(player, ModWorldgen.MONTE_MYOBOKU, from, 2400));
            case "cam_jj1", "cam_jj2", "cam_jj5" -> {
                BlockPos npc = npcNear(player, sid.equals("cam_jj5") ? ModEntities.NPC_SHOKO.get() : ModEntities.NPC_YAGA.get());
                if (npc != null) {
                    yield npc;
                }
                // in the Templos Antigos: the temple where they will be waiting (standBy), not just the biome
                BlockPos yard = level.getBiome(from).is(ModWorldgen.TEMPLOS_ANTIGOS)
                        ? com.starkinhon.battlegroundsmod.world.TemploFeature.courtyard(level, from.getX(), from.getZ(), TEMPLE_REACH, 0)
                        : null;
                yield yard != null ? yard : biome(player, ModWorldgen.TEMPLOS_ANTIGOS, from, 2400);
            }
            case "cam_jj4" -> biome(player, ModWorldgen.ALDEIA_AMALDICOADA, from, 2400);
            case "cam_jj6" -> {
                if (flag(player, MAKI)) {
                    yield null;
                }
                BlockPos npc = npcNear(player, ModEntities.NPC_MAKI.get());
                yield npc != null ? npc : biome(player, ModWorldgen.OUTONO_DE_KYOTO, from, 2400);
            }
            // the Vale is not one of the noise's places (NarutoSites.locate never finds it): its biome
            case "cam_fim" -> Tiers.of(player) <= 2 ? orElse(NarutoSites.locate(level, NarutoSites.VALE, from, 5),
                    () -> biome(player, ModWorldgen.VALE_DO_FIM, from, 2400)) : null;
            default -> null;
        };
    }

    // The nearer of two places (either may be null): Jiraiya stands at the Sanctuary and at the peak.
    private static BlockPos nearest(BlockPos from, BlockPos a, BlockPos b) {
        if (a == null || b == null) {
            return a != null ? a : b;
        }
        double da = Math.pow(a.getX() - from.getX(), 2) + Math.pow(a.getZ() - from.getZ(), 2);
        double db = Math.pow(b.getX() - from.getX(), 2) + Math.pow(b.getZ() - from.getZ(), 2);
        return da <= db ? a : b;
    }

    @SafeVarargs
    private static BlockPos orElse(BlockPos first, java.util.function.Supplier<BlockPos>... rest) {
        if (first != null) {
            return first;
        }
        for (java.util.function.Supplier<BlockPos> next : rest) {
            BlockPos p = next.get();
            if (p != null) {
                return p;
            }
        }
        return null;
    }

    // Up at Korin's floor or above without the climb (flown up): the arrow goes on to the Sala do Tempo's door, since
    // entering it closes the step anyway (Stark 2026-12-04, auditoria: it kept pointing back down at the tower's foot).
    private static boolean upTheTower(ServerPlayer player) {
        BlockPos korin = npcNear(player, ModEntities.NPC_KORIN.get());
        return korin != null && player.getY() >= korin.getY() - 40 || player.getY() > 250;
    }

    private static BlockPos npcNear(ServerPlayer player, EntityType<UniverseNpc> type) {
        List<UniverseNpc> list = player.serverLevel().getEntities(type, player.getBoundingBox().inflate(200), Entity::isAlive);
        UniverseNpc best = null;
        for (UniverseNpc n : list) {
            if (best == null || n.distanceToSqr(player) < best.distanceToSqr(player)) {
                best = n;
            }
        }
        if (best != null) {
            fromNpc = true;
        }
        return best == null ? null : best.blockPosition();
    }

    // A place out to the usual reach (cells), else out to about twice it, before the arrow falls back to a biome (Stark
    // 2026-12-04: the arrow led ~3,000 blocks to a patch of the Floresta da Folha with no village in it, and ~10 s after he
    // got there jumped to the real village, another ~3,000 blocks off). The wide look is the costly one: marked slow.
    private static BlockPos place(java.util.function.IntFunction<BlockPos> locate, int cells) {
        BlockPos p = locate.apply(cells);
        if (p == null) {
            searchedBiome = true;
            p = locate.apply(cells * 2 - 1);
        }
        return p;
    }

    // The master a step sends the player to, when the arrow can snap to him as soon as he is around (null: none).
    private static EntityType<UniverseNpc> master(String sid) {
        return switch (sid) {
            case "cam_db1", "cam_db2" -> ModEntities.NPC_MESTRE_KAME.get();
            case "cam_db3", "cam_nr3", "cam_jj3" -> ModEntities.NPC_GOHAN.get();
            case "cam_db4" -> ModEntities.NPC_BULMA.get();
            case "cam_db6" -> ModEntities.NPC_KORIN.get();
            case "cam_nr1", "cam_nr2" -> ModEntities.NPC_KAKASHI.get();
            case "cam_nr4", "cam_nr6" -> ModEntities.NPC_JIRAIYA.get();
            case "cam_jj1", "cam_jj2" -> ModEntities.NPC_YAGA.get();
            case "cam_jj5" -> ModEntities.NPC_SHOKO.get();
            case "cam_jj6" -> ModEntities.NPC_MAKI.get();
            default -> null;
        };
    }

    private static BlockPos way(ServerPlayer player, String sid) {
        long now = player.serverLevel().getGameTime();
        Way cached = WAYS.get(player.getUUID());
        // the biome search is the slow one (Stark 2026-12-04, second audit: out to 2,400 blocks, redone every 150 blocks
        // of flight it could hitch the server far from the biomes): an arrow that came from it, or found nothing, is
        // looked for again only every 30 s or after 300 blocks (nothing found: every minute or 600 blocks); a place or an NPC
        // as before
        boolean slow = cached != null && cached.slow();
        boolean none = slow && cached.pos() == null;
        int reach = none ? 600 : slow ? 300 : 150;
        boolean far = cached != null && cached.from().distSqr(player.blockPosition()) > (long) reach * reach;
        int every = none ? 1200 : slow ? 600 : sid.startsWith("cam_jj") ? 600 : 300;
        BlockPos here = player.blockPosition();
        boolean same = cached != null && cached.id().equals(sid);
        // the master around (the one at the place, or the one who comes to the player in the Templos Antigos and the
        // Outono de Kyoto): the arrow goes to him at once, not at the next look (Stark 2026-12-04: "when I get to the
        // biome, point at the master"). Only while the step points somewhere (a done flag leaves it null).
        if (same && cached.pos() != null && !cached.npc()) {
            EntityType<UniverseNpc> type = master(sid);
            BlockPos npc = type == null ? null : npcNear(player, type);
            if (npc != null) {
                WAYS.put(player.getUUID(), new Way(sid, npc, now, here, false, true, null, false));
                return npc;
            }
        }
        // just got into the biome the arrow fell back to: look again from inside it right away (the master's place or
        // the master himself may be close now), once
        boolean arrived = same && cached.biome() != null && !cached.inside()
                && player.serverLevel().getBiome(here).is(cached.biome());
        if (same && !arrived && now - cached.at() < every && !far) {
            return cached.pos();
        }
        searchedBiome = false;
        lastBiome = null;
        fromNpc = false;
        searching = false;
        BlockPos pos = target(player, sid);
        if (searching && pos == null) {
            // the arrow stays where it was until the search is done
            return same ? cached.pos() : null;
        }
        boolean slowNow = pos == null || searchedBiome;
        ResourceKey<Biome> fell = searchedBiome && !fromNpc ? lastBiome : null;
        boolean inside = arrived || cached != null && same && cached.inside() && fell != null && fell.equals(cached.biome());
        if (same && cached.pos() != null && pos != null && !fromNpc) {
            // the arrow never jumps to somewhere farther while the player has not reached where it pointed (the place
            // windows move as he flies; a biome patch is still there): it keeps the old target
            double was = Math.sqrt(dist(here, cached.pos())), now2 = Math.sqrt(dist(here, pos));
            if (now2 > was + 200) {
                boolean reached = was < 96 || cached.biome() != null && player.serverLevel().getBiome(here).is(cached.biome());
                if (!reached) {
                    WAYS.put(player.getUUID(), new Way(sid, cached.pos(), now, here, cached.slow(), false, cached.biome(), cached.inside()));
                    return cached.pos();
                }
                // reached it and the master is not there (a patch of the biome without his place): say why it moves on
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.caminho.mestre_longe")
                        .withStyle(st -> st.withColor(0xFFD27A)), true);
            }
        }
        WAYS.put(player.getUUID(), new Way(sid, pos, now, here, slowNow, fromNpc, fell, inside));
        return pos;
    }

    // ---------------------------------------------------------------- the masters that come to you

    // Yaga and Shoko stand at the Escola Jujutsu, 1 in 10 temples: a player on the path finds them in the first temple
    // of the Templos Antigos instead (the nearest one keeps them; never two). Maki trains alone in the Outono de Kyoto.
    private static void homes(ServerPlayer player) {
        int jj = step(player, "jujutsu");
        ServerLevel level = player.serverLevel();
        Holder<Biome> biome = level.getBiome(player.blockPosition());
        if (jj <= 4 && biome.is(ModWorldgen.TEMPLOS_ANTIGOS)) {
            standBy(player, ModEntities.NPC_YAGA.get(), 0, -1);
            if (jj >= 3) {
                standBy(player, ModEntities.NPC_SHOKO.get(), 5, 1);
            }
        }
        if (jj == 5 && !flag(player, MAKI) && biome.is(ModWorldgen.OUTONO_DE_KYOTO)) {
            standBy(player, ModEntities.NPC_MAKI.get(), 0, 0);
        }
        if (jj == 3) {
            pathCurses(player);
        }
    }

    // Peaceful, or mob spawning off (Stark 2026-12-04, second audit): the world brings no curses at all and "kill 10 curses"
    // could never end. Then the path brings them itself, in the Jujutsu biomes: two at a time around the player, marked
    // so Peaceful keeps them (MissionMobs). In a normal world nothing changes: the curses of the world count as always.
    private static void pathCurses(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                && level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        if (!player.isAlive() || player.isSpectator() || com.starkinhon.battlegroundsmod.intro.Intro.busy(player)
                || !JujutsuWorld.UNIVERSE.equals(UniverseBiomes.universeAt(level, player.blockPosition()))) {
            return;
        }
        EntityType<?> type = ModEntities.MALDICAO_MENOR.get();
        int around = level.getEntities(type, player.getBoundingBox().inflate(128),
                e -> e.isAlive() && e.getTags().contains(MissionMobs.TAG)).size();
        for (int i = around; i < 2; i++) {
            double a = player.getRandom().nextDouble() * Math.PI * 2;
            BlockPos at = DbActivities.groundNear(level, player, (int) Math.floor(player.getX() + Math.cos(a) * 14),
                    (int) Math.floor(player.getZ() + Math.sin(a) * 14), 4);
            if (at == null) {
                return;
            }
            Entity e = type.spawn(level, at, MobSpawnType.EVENT);
            if (!(e instanceof Mob mob)) {
                return;
            }
            MissionMobs.mark(mob);
            mob.setTarget(player);
            Fx.burst(level, net.minecraft.core.particles.ParticleTypes.SMOKE, mob.position().add(0, 0.6, 0), 14, 0.4, 0.03);
        }
    }

    // How far from the player a temple's courtyard is looked for (a cell of the temples is 150).
    private static final int TEMPLE_REACH = 200;

    // temple: 0 = by the player (Maki in the woods); -1 / 1 = Yaga / Shoko, in the nearest temple's courtyard, one each
    // side of the stone path (Stark 2026-12-04: by the player's heightmap they spawned on a hall's roof and on the
    // stairway outside, "bota eles no meio aq"); by the player only when no temple is in reach.
    private static void standBy(ServerPlayer player, EntityType<UniverseNpc> type, int side, int temple) {
        ServerLevel level = player.serverLevel();
        if (!com.starkinhon.battlegroundsmod.npc.NpcGuard.settled(level, player.getX(), player.getZ(), 32)) {
            // just arrived: the entities around are not in yet
            return;
        }
        if (!level.getEntities(type, player.getBoundingBox().inflate(220), Entity::isAlive).isEmpty()) {
            return;
        }
        BlockPos at = null;
        if (temple != 0) {
            BlockPos yard = com.starkinhon.battlegroundsmod.world.TemploFeature.courtyard(level, player.getBlockX(), player.getBlockZ(),
                    TEMPLE_REACH, temple);
            if (yard != null) {
                if (!Loaded.at(level, yard) || !com.starkinhon.battlegroundsmod.npc.NpcGuard.settled(level, yard.getX(), yard.getZ(), 8)) {
                    return; // the temple is there but not loaded yet: they wait for the player to come closer
                }
                // null (the courtyard's floor blown up in a fight, something built on it): by the player below, never
                // nobody (Stark 2026-12-04, second review: the step waited forever with the arrow on that courtyard)
                at = clearSpot(level, yard);
            }
        }
        if (at == null) {
            var look = player.getLookAngle();
            double len = Math.max(0.01, Math.sqrt(look.x * look.x + look.z * look.z));
            double fx = look.x / len, fz = look.z / len;
            int x = (int) (player.getX() + fx * 18 - fz * side), z = (int) (player.getZ() + fz * 18 + fx * side);
            at = naturalGround(level, x, z, 10);
            if (at == null) {
                at = DbActivities.dryGround(level, x, z, 10);
            }
            if (at == null) {
                return;
            }
        }
        // one per world for each of these masters: the one left far behind is dropped when it comes back (NpcGuard)
        UniverseNpc npc = com.starkinhon.battlegroundsmod.npc.NpcGuard.spawn(level, type, at, "perto/" + EntityType.getKey(type).getPath());
        if (npc != null) {
            npc.restrictTo(at, 8);
            npc.setCustomName(npc.getType().getDescription());
            npc.setCustomNameVisible(true);
            WAYS.remove(player.getUUID());
        }
    }

    // The courtyard spot itself, or the first one along the same row that has room for a person (feet and head free,
    // something solid underfoot): a lantern or a fallen tree never puts them on top of it.
    private static BlockPos clearSpot(ServerLevel level, BlockPos spot) {
        // the courtyard's own height first, then up to 3 above or below (a crater, a raised floor), out to 6 blocks
        for (int r = 0; r <= 6; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    for (int dy : new int[] {0, 1, -1, 2, -2, 3, -3}) {
                        BlockPos p = spot.offset(dx, dy, dz);
                        if (level.getBlockState(p.below()).isSolid() && level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                                && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                                && level.getFluidState(p).isEmpty() && level.getFluidState(p.below()).isEmpty()) {
                            return p;
                        }
                    }
                }
            }
        }
        return null;
    }

    // The top of the ground itself near x, z (dirt, grass, sand, stone, gravel or snow underfoot): never a roof, a
    // stairway, a wall or a lantern of a building nearby. Null when there is none within the radius.
    private static BlockPos naturalGround(ServerLevel level, int x, int z, int radius) {
        for (int r = 0; r <= radius; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r || !Loaded.at(level, x + dx, z + dz)) {
                        continue;
                    }
                    BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x + dx, 0, z + dz));
                    if (top.getY() <= level.getMinBuildHeight() + 1 || !level.getFluidState(top).isEmpty()) {
                        continue;
                    }
                    BlockState under = level.getBlockState(top.below());
                    if (under.is(BlockTags.DIRT) || under.is(BlockTags.SAND) || under.is(BlockTags.BASE_STONE_OVERWORLD)
                            || under.is(Blocks.GRAVEL) || under.is(Blocks.SNOW_BLOCK)) {
                        return top;
                    }
                }
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- to the client

    // The corner panel's line for the path (DbQuests.sync: after a running activity and the structure's mission).
    public record Hud(String id, int count, int goal, int x, int z, boolean way) {
    }

    public static Hud hud(ServerPlayer player) {
        if (!here(player) || hidden(player)) {
            return null;
        }
        String sid = shownId(player);
        if (sid.isEmpty()) {
            return null;
        }
        // Bulma's step tells you to come first, then to find a ball; Maki's the same
        if (sid.equals("cam_db4") && flag(player, RADAR)) {
            sid = "cam_db4b";
        } else if (sid.equals("cam_db6") && StructureMissions.korinDone(player)) {
            sid = "cam_db6b";
        } else if (sid.equals("cam_db7") && !com.starkinhon.battlegroundsmod.universe.namek.Incursao.existe(player.server)) {
            sid = "cam_db7b";
        } else if (sid.equals("cam_nr2") && flag(player, MasterTraining.BELLS_DONE)) {
            // passed the bell test: now back to Kakashi, who teaches (Stark 2026-12-04: the corner still said "grab a bell")
            sid = "cam_nr2b";
        } else if (sid.equals("cam_jj6") && flag(player, MAKI)) {
            sid = "cam_jj6b";
        } else if (sid.equals("cam_fim") && Tiers.of(player) > 2) {
            sid = "cam_fim_tier";
        }
        int[] b = new int[] {0, 0};
        String uni = active(player);
        if (!finished(player, uni)) {
            b = bar(player, uni, step(player, uni));
        }
        String base = sid.equals("cam_db6b") || sid.equals("cam_db6") && upTheTower(player) ? "cam_db6b" : sid.replace("cam_db4b", "cam_db4").replace("cam_jj6b", "cam_jj6").replace("cam_nr2b", "cam_nr2").replace("cam_fim_tier", "cam_fim").replace("cam_db7b", "cam_db7");
        BlockPos to = way(player, base);
        return new Hud(sid, b[0], b[1], to == null ? 0 : to.getX(), to == null ? 0 : to.getZ(), to != null);
    }

    // Who the corner sends the player to (the gold diamond over their head, client/NpcRenderer), "" for none.
    private static String targetNpc(ServerPlayer player) {
        String sid = shownId(player);
        return switch (sid) {
            case "cam_db1", "cam_db2" -> "mestre_kame";
            case "cam_db3", "cam_nr3", "cam_jj3" -> Flight.knows(player) ? "" : "gohan";
            case "cam_db4" -> flag(player, RADAR) ? "" : "bulma";
            case "cam_db6" -> StructureMissions.korinDone(player) ? "" : "korin";
            case "cam_nr1", "cam_nr2" -> "kakashi";
            case "cam_nr4", "cam_nr6" -> "jiraiya";
            case "cam_jj1", "cam_jj2" -> FIGHTS.containsKey(player.getUUID()) ? "" : "yaga";
            case "cam_jj5" -> "shoko";
            case "cam_jj6" -> flag(player, MAKI) ? "" : "maki";
            default -> "";
        };
    }

    public static void sync(ServerPlayer player) {
        List<Integer> steps = new ArrayList<>();
        for (String uni : UNIS) {
            steps.add(step(player, uni));
        }
        steps.add(fin(player));
        boolean on = started(player) && here(player);
        PacketDistributor.sendToPlayer(player, new ModPayloads.PathSync(on ? active(player) : "", steps,
                on && !hidden(player) ? targetNpc(player) : "", on && hidden(player)));
    }
}
