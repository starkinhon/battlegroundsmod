// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiPredicate;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.aizen.Hogyoku;
import com.starkinhon.battlegroundsmod.power.powers.aizen.KyokaSuigetsu;
import com.starkinhon.battlegroundsmod.power.powers.gojo.Azul;
import com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid;
import com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy;
import com.starkinhon.battlegroundsmod.power.powers.makima.Almas;
import com.starkinhon.battlegroundsmod.power.powers.makima.Corrente;
import com.starkinhon.battlegroundsmod.power.powers.makima.Makima;
import com.starkinhon.battlegroundsmod.power.powers.makima.Ratos;
import com.starkinhon.battlegroundsmod.power.powers.opm.Opm;
import com.starkinhon.battlegroundsmod.power.powers.shigaraki.Absorver;
import com.starkinhon.battlegroundsmod.power.powers.sub.Byakuya;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Freeza;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Goku;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Kame;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Piccolo;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Choso;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Itadori;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Miwa;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nanami;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nobara;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Todo;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Gaara;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Ino;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Naruto;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Shikamaru;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.Desmantelar;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpen;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.Katon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// "Aperte de novo" (Stark 2026-11-29): a skill whose key does something else when pressed again (Miwa's V draws, Todo's
// 2nd V swaps, Nobara's Z bursts the nails, a domain closes...) makes its slot glow on the skill column while that second
// press is there to take, so the player knows. The server checks every such skill for each player (every 2 ticks) and
// sends the keys lit as a bit mask, only when it changes; PowerHud draws the glow.
//
// Two kinds of entry:
// - EARLY: presses PowerLogic.tryUse takes before anything else (domain closes, Makima's "Morram.", the Katon's stop...):
//   they work on that exact key with the cooldown running or the ult bar empty, so only the state counts;
// - SKILL: the skill itself checks its state when the key runs it, so the key must be free like any cast (no cooldown,
//   the ult bar full on V), and the glow follows the skill to whatever key holds it (Montar Kit, Roleta: SkillSwap).
public final class PressAgain {
    private static final int Z = 0, X = 1, C = 2, V = PowerData.SLOT_ULT, B = PowerData.SLOT_EXTRA;
    private static final int SHIFT_C = PowerData.SLOT_SHIFT + 2, SHIFT_V = PowerData.SLOT_SHIFT_ULT;

    private record Early(int[] keys, BiPredicate<ServerPlayer, ServerLevel> on) {
    }

    // running: its second press is taken with the cooldown running, on whatever key holds it.
    private record Skill(String owner, int slot, BiPredicate<ServerPlayer, ServerLevel> on, boolean running) {
        Skill(String owner, int slot, BiPredicate<ServerPlayer, ServerLevel> on) {
            this(owner, slot, on, false);
        }
    }

    private static final List<Early> EARLY = List.of(
            // Aizen: X breaks the Kyoka Suigetsu; evolved, V throws the Fragor and Shift+V the Hado 99
            new Early(new int[] {X}, (p, l) -> KyokaSuigetsu.canBreak(p)),
            new Early(new int[] {V}, (p, l) -> Hogyoku.fragorReady(p)),
            new Early(new int[] {SHIFT_V}, (p, l) -> Hogyoku.hadoReady(p)),
            // Luffy in Gear 5: C throws the disc he made of somebody
            new Early(new int[] {C}, (p, l) -> com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5.frisbee(p)),
            // Gojo: V closes the Vazio Infinito; Z commands the held Blue
            new Early(new int[] {V}, (p, l) -> InfiniteVoid.closable(p)),
            new Early(new int[] {Z}, (p, l) -> Azul.commanding(p)),
            // Sukuna: V with the Santuario open (the fast version, then the close)
            new Early(new int[] {V}, (p, l) -> ShrineDomain.pressable(p)),
            new Early(new int[] {SHIFT_V}, (p, l) -> ShrineOpen.pressable(p)),
            // Makima: V "Morram." with her chains or souls out; Shift+C to a rat
            new Early(new int[] {V}, (p, l) -> Makima.is(p) && (Corrente.canMorram(p) || Almas.canMorram(p))),
            new Early(new int[] {SHIFT_C}, (p, l) -> Ratos.canJump(p)),
            // Madara: Z stops the Katon
            new Early(new int[] {Z}, (p, l) -> Katon.breathing(p)),
            // Itadori: Z on the Black Flash ring; V or Shift+V closes his domain
            new Early(new int[] {Z}, (p, l) -> Itadori.ringOpen(p)),
            new Early(new int[] {V, SHIFT_V}, (p, l) -> ItadoriDomain.closable(p)),
            // Miwa: V draws with the Lua Partida open
            new Early(new int[] {V}, (p, l) -> "miwa".equals(p.getData(ModAttachments.POWER).power) && Miwa.luaOpen(p)),
            // Todo: the 2nd V of the Black Flash (V or Shift+V)
            new Early(new int[] {V, SHIFT_V}, (p, l) -> Todo.flashWaiting(p)));

    private static final List<Skill> SKILLS = List.of(
            new Skill("sukuna", Z, (p, l) -> Desmantelar.comboOpen(p)),
            new Skill("shigaraki", B, (p, l) -> Absorver.holding(p) && Absorver.ready(p)),
            new Skill(Opm.ID, V, (p, l) -> Opm.serious(p)),
            new Skill("byakuya", V, (p, l) -> Byakuya.inBankai(p)),
            new Skill("kame", Z, (p, l) -> Kame.palmReady(p)),
            new Skill("kame", X, (p, l) -> Kame.maxReady(p)),
            new Skill("goku", B, (p, l) -> Goku.kaiokenCanRise(p)),
            new Skill("freeza", C, (p, l) -> Freeza.saucerOut(p)),
            new Skill("piccolo", C, (p, l) -> Piccolo.hellzoneOut(p)),
            new Skill("naruto", X, Naruto::swapReady),
            new Skill("naruto", V, (p, l) -> Naruto.sageOn(p)),
            new Skill("gaara", X, (p, l) -> Gaara.coffinHeld(p)),
            new Skill("gaara", C, (p, l) -> Gaara.flying(p)),
            new Skill("shikamaru", Z, (p, l) -> Shikamaru.chokeReady(p)),
            new Skill("shikamaru", X, (p, l) -> Shikamaru.nuiHeld(p)),
            new Skill("ino", Z, (p, l) -> Ino.exitReady(p)),
            new Skill("choso", X, (p, l) -> Choso.orbsOut(p)),
            new Skill("choso", C, (p, l) -> Choso.bindingHeld(p)),
            new Skill("nanami", Z, (p, l) -> Nanami.shortcutIdle(p)),
            new Skill("nobara", Z, (p, l) -> Nobara.hairpinReady(p)),
            new Skill("nobara", B, Nobara::recallReady),
            new Skill("miwa", X, (p, l) -> Miwa.domainUp(p)),
            // Pain: with someone in the Bansho's hand, X pushes them away and Z is the combo; B drops the moon
            new Skill(com.starkinhon.battlegroundsmod.power.powers.pain.Pain.ID, X,
                    (p, l) -> com.starkinhon.battlegroundsmod.power.powers.pain.Bansho.holding(p)),
            new Skill(com.starkinhon.battlegroundsmod.power.powers.pain.Pain.ID, Z,
                    (p, l) -> com.starkinhon.battlegroundsmod.power.powers.pain.Bansho.holding(p)),
            new Skill(com.starkinhon.battlegroundsmod.power.powers.pain.Pain.ID, B,
                    (p, l) -> com.starkinhon.battlegroundsmod.power.powers.pain.Chibaku.moonUp(p)),
            // Barba Negra: Z again with someone in the Kurouzu's hand, the seismic punch
            new Skill(com.starkinhon.battlegroundsmod.power.powers.barbanegra.BarbaNegra.ID, Z,
                    (p, l) -> com.starkinhon.battlegroundsmod.power.powers.barbanegra.Kurouzu.holding(p)),
            // Gilgamesh: X again with someone bound in the Enkidu, the slam
            new Skill(com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Gilgamesh.ID, X,
                    (p, l) -> com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Enkidu.holding(p), true));

    // Server: the mask each player was last sent.
    private static final Map<UUID, Integer> SENT = new HashMap<>();
    // Client: the keys lit now, and since when each one is lit / went dark (for the fades).
    private static int clientMask;
    private static final long[] ON_AT = new long[PowerData.SLOT_COUNT];
    private static final long[] OFF_AT = new long[PowerData.SLOT_COUNT];
    private static final float[] OFF_FROM = new float[PowerData.SLOT_COUNT];

    private PressAgain() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(PressAgain::onTick);
        NeoForge.EVENT_BUS.addListener(PressAgain::onLogout);
    }

    private static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 2 != 0
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        int mask = player.isAlive() && !player.isSpectator() ? mask(player, level) : 0;
        Integer last = SENT.get(player.getUUID());
        if (last != null && last == mask) {
            return;
        }
        SENT.put(player.getUUID(), mask);
        PacketDistributor.sendToPlayer(player, new ModPayloads.PressAgainState(mask));
    }

    private static int mask(ServerPlayer player, ServerLevel level) {
        PowerData data = player.getData(ModAttachments.POWER);
        int mask = 0;
        for (Early e : EARLY) {
            if (test(e.on(), player, level)) {
                for (int key : e.keys()) {
                    mask |= 1 << key;
                }
            }
        }
        boolean free = player.isCreative() || data.noCooldown;
        for (Skill s : SKILLS) {
            int[] keys = SkillSwap.cooldownKeys(player, s.owner(), s.slot());
            int usable = 0;
            for (int key : keys) {
                SkillSwap.Ref ref = SkillSwap.ref(player, key);
                if (ref == null ? !s.owner().equals(data.power) : !ref.power().id().equals(s.owner())) {
                    continue;
                }
                if (data.cooldowns[key] > 0 && !s.running()) {
                    continue;
                }
                // the ult bar, as PowerLogic.tryUse asks it before the skill runs
                if (PowerData.isUlt(key) && !free && data.ult < PowerData.MAX_ULT
                        && (ref != null || !Opm.freeUlt(player) && !Luffy.freeUlt(player))) {
                    continue;
                }
                usable |= 1 << key;
            }
            if (usable != 0 && test(s.on(), player, level)) {
                mask |= usable;
            }
        }
        return mask;
    }

    // A check that throws (a skill's state half torn down) never takes the HUD with it: it just counts as dark.
    private static boolean test(BiPredicate<ServerPlayer, ServerLevel> on, ServerPlayer player, ServerLevel level) {
        try {
            return on.test(player, level);
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SENT.remove(event.getEntity().getUUID());
    }

    // ---------- client ----------

    public static void receive(int mask) {
        long now = net.minecraft.Util.getMillis();
        for (int key = 0; key < PowerData.SLOT_COUNT; key++) {
            boolean was = (clientMask & (1 << key)) != 0;
            boolean is = (mask & (1 << key)) != 0;
            if (is && !was) {
                ON_AT[key] = now;
            } else if (was && !is) {
                // fades out from wherever its fade-in had got to
                OFF_FROM[key] = clientStrength(key, now);
                OFF_AT[key] = now;
            }
        }
        clientMask = mask;
    }

    public static void clearClient() {
        clientMask = 0;
    }

    // How lit the key's glow is right now, 0 to 1: it comes up in 0.3 s and goes out in 0.25 s (never pops).
    public static float clientStrength(int key, long now) {
        if (key < 0 || key >= PowerData.SLOT_COUNT) {
            return 0;
        }
        if ((clientMask & (1 << key)) != 0) {
            return smooth(Math.min(1, (now - ON_AT[key]) / 300f));
        }
        long since = now - OFF_AT[key];
        return OFF_AT[key] > 0 && since < 250 ? OFF_FROM[key] * smooth(1 - since / 250f) : 0;
    }

    // Since when the key is lit (to keep its breathing in step from the moment it turned on).
    public static long clientOnAt(int key) {
        return key < 0 || key >= PowerData.SLOT_COUNT ? 0 : ON_AT[key];
    }

    private static float smooth(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }
}
