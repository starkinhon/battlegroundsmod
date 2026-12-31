// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

// Sincronia: how in tune the player is with each soul (decided by Stark 2026-11-12, threads "Menu & Hud" and
// "Refazer o sistema de conquistas").
// - A soul comes with only its Z. The Poder the player earns while wearing a soul also fills that soul's Sincronia.
// - Each Sincronia level gives 1 point, and the player CHOOSES which skill to awaken with it in the Livro das Almas.
// - The ult (V, and Shift+V when there is one) only opens after every other skill is awake: the kit closes at the end.
// - Everything is saved per soul on the player: wearing Kuririn, swapping to Goku and back keeps Kuririn's Sincronia
//   and skills, so a fight can mix souls (Kuririn's stun, back to Goku).
// Only with progression on (Progression.on): in a flat world or with /gamerule soulsProgressao false every skill is
// free, like before. /soul skillcompleta wakes the whole kit for testing.
public final class SoulSync {
    // A level costs this many enemies of the player's own tier (Progression.value), a bit more each level.
    public static final double KILLS_PER_LEVEL = 4;
    public static final double GROWTH = 0.35;

    // The moments of the Sincronia (Stark 2026-12-03, preview forja/despertares v9, drawn by client/fx/DespertarFx and
    // client/DespertarHud): a new soul (its crystal dives into the chest, its name on the screen), a level (the fallen
    // enemy's energy flows in, a small crown of crystals, a toast in the interface's plate), a skill awakened (a crown, its
    // key lights up in the column) and the kit complete (the crystal breaks into seven shards that spiral into the chest).
    public static final int MOMENT_SOUL = 1, MOMENT_LEVEL = 2, MOMENT_SKILL = 3, MOMENT_KIT = 4;
    // Where the energy of the enemy that just fell comes from (Progression.onDeath sets it around the payment): the
    // level's motes fly from there to the chest.
    public static net.minecraft.world.phys.Vec3 from;

    public record Entry(int level, float xp, int points, List<Integer> awake) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.optionalFieldOf("level", 0).forGetter(Entry::level),
                Codec.FLOAT.optionalFieldOf("xp", 0f).forGetter(Entry::xp),
                Codec.INT.optionalFieldOf("points", 0).forGetter(Entry::points),
                Codec.INT.listOf().optionalFieldOf("awake", List.of(0)).forGetter(Entry::awake)
        ).apply(i, Entry::new));

        public static final Entry NEW = new Entry(0, 0, 0, List.of(0));

        public boolean has(int slot) {
            return awake.contains(slot);
        }
    }

    public static final Codec<Map<String, Entry>> MAP_CODEC = Codec.unboundedMap(Codec.STRING, Entry.CODEC);

    // Client: whether skills are gated at all (synced with the map).
    public static boolean clientOn = true;

    private SoulSync() {
    }

    public static Entry get(Player player, String power) {
        Entry entry = player.getData(ModAttachments.SOUL_SYNC).get(power);
        return entry != null ? entry : Entry.NEW;
    }

    // The soul was worn at least once (or its crystal absorbed): it can be swapped back to from the book.
    public static boolean known(Player player, String power) {
        return player.getData(ModAttachments.SOUL_SYNC).containsKey(power);
    }

    private static void put(Player player, String power, Entry entry) {
        Map<String, Entry> map = new HashMap<>(player.getData(ModAttachments.SOUL_SYNC));
        map.put(power, entry);
        player.setData(ModAttachments.SOUL_SYNC, Map.copyOf(map));
    }

    // Skills a master teaches on top of a soul (Senhor Kaioh: Goku's B and Shift+V, universe/KaiohTraining): they are
    // not awakened with Sincronia points nor counted for the ult, and the skill itself checks it was taught.
    private static final Map<String, java.util.Set<Integer>> TAUGHT = Map.of("goku", java.util.Set.of(PowerData.SLOT_EXTRA, PowerData.SLOT_SHIFT + 3));

    public static List<Integer> taughtSlots(Power power) {
        if (power == Powers.INATA) {
            return power.slots();
        }
        java.util.Set<Integer> set = TAUGHT.get(power.id());
        return set == null ? List.of() : set.stream().sorted().toList();
    }

    // Skills that come with a form of the soul (Luffy's Gear 5: its Shift moves only exist inside it): awake with the
    // skill that turns into it, nothing to spend on them.
    public static List<Integer> formSlots(Power power) {
        return com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy.ID.equals(power.id()) ? FORM : List.of();
    }

    private static final List<Integer> FORM = List.of(PowerData.SLOT_SHIFT, PowerData.SLOT_SHIFT + 1, PowerData.SLOT_SHIFT + 2, PowerData.SLOT_SHIFT_ULT);

    public static boolean taught(Power power, int slot) {
        if (power == Powers.INATA) {
            return slot >= 0 && slot < power.abilities().size();
        }
        java.util.Set<Integer> set = TAUGHT.get(power.id());
        return set != null && set.contains(slot);
    }

    // The technique the masters' training leaves in the player's list (ModAttachments.TECHNIQUES, synced to its client).
    public static final String KAIOH = "kaioh";

    public static boolean knowsTaught(Player player) {
        if (player.level().isClientSide()) {
            return com.starkinhon.battlegroundsmod.universe.EnergyControl.clientKnown.contains(KAIOH);
        }
        return player.getData(ModAttachments.TECHNIQUES).contains(KAIOH);
    }

    // Was the skill a master teaches learned? The player's own kit (Powers.INATA): that key's technique; Goku's: Kaioh.
    public static boolean taughtKnown(Player player, Power power, int slot) {
        if (power == Powers.INATA) {
            return slot >= 0 && slot < Powers.TAUGHT_TECHNIQUES.size() && known(player, Powers.TAUGHT_TECHNIQUES.get(slot).id());
        }
        return knowsTaught(player);
    }

    // Any technique learned from a master: the player's own kit shows in the book.
    public static boolean innateAny(Player player) {
        if (known(player, Powers.INATA.id())) {
            return true;
        }
        for (Power p : Powers.TAUGHT_TECHNIQUES) {
            if (known(player, p.id())) {
                return true;
            }
        }
        return false;
    }

    // A master taught a technique (Mestre Kame, Jiraiya): it joins the player's own kit with the others learned. Worn
    // right away when the player has no soul or already wears that kit; returns whether it is worn now.
    public static boolean learnInnate(ServerPlayer player, Power technique) {
        if (!known(player, technique.id())) {
            put(player, technique.id(), Entry.NEW);
        }
        PowerData data = player.getData(ModAttachments.POWER);
        boolean wear = !data.hasPower() || Powers.INATA.id().equals(data.power);
        if (wear) {
            PowerLogic.select(player, Powers.INATA);
        } else {
            touch(player, Powers.INATA.id());
        }
        sync(player);
        return wear;
    }

    // Every skill of the power, in awakening order: Z X C B, the Shift variants, then the ult(s) last.
    public static List<Integer> skills(Power power) {
        LinkedHashSet<Integer> out = new LinkedHashSet<>();
        List<Integer> ults = new ArrayList<>();
        for (int slot : power.slots()) {
            if (taught(power, slot)) {
                continue;
            }
            if (PowerData.isUlt(slot)) {
                ults.add(slot);
            } else {
                out.add(slot);
            }
        }
        for (int key = 0; key <= 4; key++) {
            int slot = power.shiftSlot(key);
            if (slot < PowerData.SLOT_SHIFT || (key == 4 && power.abilities().size() <= 4) || taught(power, slot) || formSlots(power).contains(slot)) {
                continue;
            }
            if (PowerData.isUlt(slot)) {
                ults.add(slot);
            } else {
                out.add(slot);
            }
        }
        out.addAll(ults);
        return List.copyOf(out);
    }

    // Gating on? Server: progression; client: the synced flag.
    private static boolean gated(Player player) {
        if (player instanceof ServerPlayer sp) {
            return Progression.on(sp) || com.starkinhon.battlegroundsmod.intro.Intro.active(sp);
        }
        return clientOn;
    }

    // Can this skill be used? Base attacks and anything outside progression always can.
    public static boolean awake(Player player, Power power, int slot) {
        if (power == null || PowerLogic.isBaseAttack(slot)) {
            return true;
        }
        if (power == Powers.INATA) {
            // the player's own kit: only the techniques a master taught, with or without progression
            return taughtKnown(player, power, slot);
        }
        if (!gated(player)) {
            return true;
        }
        if (taught(power, slot)) {
            return knowsTaught(player);
        }
        if (formSlots(power).contains(slot)) {
            return awake(player, power, PowerData.SLOT_EXTRA);
        }
        if (!skills(power).contains(slot)) {
            return true;
        }
        return slot == 0 || get(player, power.id()).has(slot);
    }

    // Could this skill be awakened now (a point to spend, and the ult only after all the others)?
    public static boolean canAwaken(Player player, Power power, int slot) {
        Entry e = get(player, power.id());
        List<Integer> all = skills(power);
        if (!all.contains(slot) || e.has(slot) || e.points() <= 0) {
            return false;
        }
        if (PowerData.isUlt(slot)) {
            for (int s : all) {
                if (!PowerData.isUlt(s) && !e.has(s)) {
                    return false;
                }
            }
        }
        return true;
    }

    // Sincronia needed for the next level, at the player's tier.
    public static double need(int tier, int level) {
        return Math.max(1, Progression.value(tier) * KILLS_PER_LEVEL * (1 + GROWTH * level));
    }

    // Levels left before the kit is complete: past that the bar stops (no points to spend).
    private static boolean complete(Power power, Entry e) {
        return e.awake().size() + e.points() >= skills(power).size();
    }

    // The soul is worn: make sure it has an entry (comes with its Z).
    public static void touch(ServerPlayer player, String power) {
        if (!known(player, power)) {
            put(player, power, Entry.NEW);
            boolean real = Progression.on(player) && !com.starkinhon.battlegroundsmod.intro.Intro.active(player);
            if (real) {
                unseen(player, power);
            }
            sync(player);
            if (real) {
                moment(player, MOMENT_SOUL, power, 0, 0, 0);
            }
        }
    }

    // A soul just won: the Livro das Almas discovers its page the next time it opens. Not in a Dungeon run (the souls of
    // the run are gone at its end) nor in creative, where the whole book is open.
    private static void unseen(ServerPlayer player, String id) {
        Power power = Powers.get(id);
        List<String> list = player.getData(ModAttachments.UNSEEN_SOULS);
        if (power == null || !Powers.divine().contains(power) && !Powers.sub().contains(power) || list.contains(id) || player.isCreative()
                || com.starkinhon.battlegroundsmod.challenge.Dungeon.inRun(player)) {
            return;
        }
        List<String> next = new ArrayList<>(list);
        next.add(id);
        player.setData(ModAttachments.UNSEEN_SOULS, List.copyOf(next));
    }

    // The book showed it. Both sides: the client's copy changes at once, the server's when it says so.
    public static void seen(Player player, String id) {
        List<String> list = player.getData(ModAttachments.UNSEEN_SOULS);
        if (list.contains(id)) {
            player.setData(ModAttachments.UNSEEN_SOULS, list.stream().filter(s -> !s.equals(id)).toList());
        }
    }

    // Poder earned while wearing a soul fills its Sincronia (called from Progression.add).
    public static void gain(ServerPlayer player, double amount) {
        PowerData data = player.getData(ModAttachments.POWER);
        Power power = Powers.get(data.power);
        if (power == null || amount <= 0 || !Progression.on(player)) {
            return;
        }
        Entry e = get(player, power.id());
        if (complete(power, e)) {
            return;
        }
        int level = e.level();
        int points = e.points();
        double xp = e.xp() * need(data.tier, level) + amount;
        int gained = 0;
        while (xp >= need(data.tier, level) && !complete(power, new Entry(level, 0, points, e.awake()))) {
            xp -= need(data.tier, level);
            level++;
            points++;
            gained++;
        }
        Entry next = new Entry(level, complete(power, new Entry(level, 0, points, e.awake())) ? 1f : (float) (xp / need(data.tier, level)),
                points, e.awake());
        put(player, power.id(), next);
        if (gained > 0) {
            // the moment and its toast take the place of the chat line and the vanilla level up sound
            moment(player, MOMENT_LEVEL, power.id(), level, 0, gained);
        }
        sync(player);
    }

    // The book asked to awaken a skill (ModPayloads.AwakenSkill).
    public static void awaken(ServerPlayer player, String powerId, int slot) {
        Power power = Powers.get(powerId);
        if (power == null || !canAwaken(player, power, slot)) {
            return;
        }
        Entry e = get(player, powerId);
        List<Integer> awake = new ArrayList<>(e.awake());
        awake.add(slot);
        put(player, powerId, new Entry(e.level(), e.xp(), e.points() - 1, List.copyOf(awake)));
        sync(player);
        if (powerId.equals(player.getData(ModAttachments.POWER).power)) {
            // no toast here: the level's one already said it (Stark 2026-12-03); the whole kit awake is the big moment
            moment(player, awake.size() >= skills(power).size() ? MOMENT_KIT : MOMENT_SKILL, powerId, e.level(), slot, 0);
        } else {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.sync_awake", power.abilityName(slot)), true);
        }
    }

    // /soul skillcompleta: the whole kit awake (testing, recording).
    public static void completeAll(ServerPlayer player, Power power) {
        Entry e = get(player, power.id());
        put(player, power.id(), new Entry(Math.max(e.level(), skills(power).size() - 1), 1f, 0, skills(power)));
        if (power == Powers.INATA) {
            for (Power p : Powers.TAUGHT_TECHNIQUES) {
                if (!known(player, p.id())) {
                    put(player, p.id(), Entry.NEW);
                }
            }
        } else if (!taughtSlots(power).isEmpty()) {
            learnTaught(player);
        }
        sync(player);
    }

    // The whole kit just woke at once (Shenlong's "Despertar o potencial oculto"): the kit's big moment.
    public static void kitMoment(ServerPlayer player, Power power) {
        moment(player, MOMENT_KIT, power.id(), get(player, power.id()).level(), 0, 0);
    }

    // The masters' training done (universe/KaiohTraining, or /soul skillcompleta for testing).
    public static void learnTaught(ServerPlayer player) {
        List<String> known = player.getData(ModAttachments.TECHNIQUES);
        if (!known.contains(KAIOH)) {
            List<String> next = new ArrayList<>(known);
            next.add(KAIOH);
            player.setData(ModAttachments.TECHNIQUES, List.copyOf(next));
            com.starkinhon.battlegroundsmod.universe.EnergyControl.sync(player);
        }
    }

    private static void moment(ServerPlayer player, int kind, String power, int level, int slot, int points) {
        net.minecraft.world.phys.Vec3 f = kind == MOMENT_LEVEL ? from : null;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ModPayloads.SoulMoment(player.getId(), kind, power, level, slot, points,
                f != null, f == null ? 0 : (float) f.x, f == null ? 0 : (float) f.y, f == null ? 0 : (float) f.z));
    }

    // What each player's client was last told.
    private static final Map<ServerPlayer, List<Object>> TOLD = new java.util.WeakHashMap<>();

    private static List<Object> state(ServerPlayer player) {
        return List.of(player.getData(ModAttachments.SOUL_SYNC), Progression.on(player) || com.starkinhon.battlegroundsmod.intro.Intro.active(player),
                player.getData(ModAttachments.POWER).tier, player.getData(ModAttachments.UNSEEN_SOULS), player.level().dimension());
    }

    // sync, only when something in it changed since the last one.
    public static void syncChanged(ServerPlayer player) {
        if (!state(player).equals(TOLD.get(player))) {
            sync(player);
        }
    }

    public static void sync(ServerPlayer player) {
        TOLD.put(player, state(player));
        Tag tag = MAP_CODEC.encodeStart(NbtOps.INSTANCE, player.getData(ModAttachments.SOUL_SYNC)).result().orElse(new CompoundTag());
        PacketDistributor.sendToPlayer(player, new ModPayloads.SyncSoulSync(tag instanceof CompoundTag c ? c : new CompoundTag(),
                Progression.on(player) || com.starkinhon.battlegroundsmod.intro.Intro.active(player), player.getData(ModAttachments.POWER).tier,
                player.getData(ModAttachments.UNSEEN_SOULS)));
    }

    // Client: apply the synced map.
    public static void apply(Player player, CompoundTag tag, boolean on, List<String> unseen) {
        clientOn = on;
        player.setData(ModAttachments.UNSEEN_SOULS, List.copyOf(unseen));
        player.setData(ModAttachments.SOUL_SYNC, MAP_CODEC.parse(NbtOps.INSTANCE, tag).result().map(Map::copyOf).orElse(Map.of()));
    }

    // /soul skillcompleta [alma|todas] [jogador]
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("skillcompleta").requires(s -> s.hasPermission(2))
                .executes(c -> complete(c.getSource(), c.getSource().getPlayerOrException(), null))
                .then(Commands.argument("alma", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                java.util.stream.Stream.concat(java.util.stream.Stream.of("todas"), Powers.all().stream().map(Power::id)), b))
                        .executes(c -> complete(c.getSource(), c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "alma")))
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .executes(c -> complete(c.getSource(), EntityArgument.getPlayer(c, "jogador"), StringArgumentType.getString(c, "alma")))));
    }

    private static int complete(CommandSourceStack source, ServerPlayer player, String which) {
        List<Power> targets = new ArrayList<>();
        if ("todas".equals(which)) {
            targets.addAll(Powers.all());
        } else {
            Power power = Powers.get(which != null ? which : player.getData(ModAttachments.POWER).power);
            if (power == null) {
                source.sendFailure(Component.translatable("message.soulsbattlegrounds.sync_no_soul"));
                return 0;
            }
            targets.add(power);
        }
        for (Power power : targets) {
            completeAll(player, power);
        }
        source.sendSuccess(() -> Component.translatable("message.soulsbattlegrounds.sync_complete",
                targets.size() == 1 ? targets.get(0).name() : Component.literal(String.valueOf(targets.size())), player.getDisplayName()), true);
        return targets.size();
    }
}
