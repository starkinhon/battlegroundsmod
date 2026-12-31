// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.client.x1.LutaArte;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.SkillSwap;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubHud;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.SharinganMemory;


import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

// The skills on the right side of the screen (x1/LutaArte draws them; preview "Interface nova", approved by Stark 2026-12-31):
// one card per skill in key order, loose over the world, the key on a tag beside it and the ult a bit bigger at the bottom.
// The power's name, the tier and its Poder sit above. A skill on cooldown goes gray and its color comes back from the bottom
// up, with the seconds on it; the ult fills the same way and catches fire when full. Holding Shift turns the cards to the
// Shift variants. The names show next to the keys for a moment when the power changes, and while Shift is held. The base
// attacks have their own selector above the hotbar (BaseAttacks).
public final class PowerHud {
    private static final long NAMES_MS = 2600;

    // Longest cooldown seen since each slot last came back, so the shade knows how full it started.
    private static final int[] FULL = new int[PowerData.SLOT_COUNT];
    private static final int[] LAST = new int[PowerData.SLOT_COUNT];
    private static final long[] FLASH = new long[PowerData.SLOT_COUNT];
    private static String lastPower = "";
    private static int lastSwaps;
    private static boolean lastShift;
    private static boolean ultWasFull;
    // when the soul changed, when Shift did, when the names were called and until when they stay
    private static long bornAt;
    private static long turnedAt;
    private static long namesAt;
    private static long namesUntil;

    private PowerHud() {
    }

    private static boolean cutscene() {
        return com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene.hidesHud() || com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.cutscene() || GrabCutscene.active() || BopCutscene.active() || HakaiCutscene.active() || EsferaCutscene.active()
                || ShoulderCutscene.active();
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.player == null || cutscene() || com.starkinhon.battlegroundsmod.client.fx.DuelScene.cutscene()) {
            return;
        }
        PowerData data = minecraft.player.getData(ModAttachments.POWER);
        Power power = com.starkinhon.battlegroundsmod.client.x1.X1Client.assistindo() ? null : Powers.get(data.power);
        if (power == null) {
            lastPower = "";
            return;
        }
        long now = Util.getMillis();
        boolean shiftHeld = minecraft.options.keyShift.isDown();
        int swaps = com.starkinhon.battlegroundsmod.power.SkillSwap.clientVersion;
        if (!power.id().equals(lastPower) || lastSwaps != swaps) {
            if (!power.id().equals(lastPower)) {
                bornAt = now;
                ultWasFull = data.ult >= PowerData.MAX_ULT;
            }
            lastPower = power.id();
            lastSwaps = swaps;
            lastShift = shiftHeld;
            namesAt = now;
            namesUntil = now + NAMES_MS;
        } else if (shiftHeld != lastShift) {
            lastShift = shiftHeld;
            turnedAt = now;
            namesAt = shiftHeld ? now : namesAt;
            namesUntil = now + 900;
        }
        if (shiftHeld) {
            namesUntil = Math.max(namesUntil, now + 900);
        }
        for (int slot = 0; slot < PowerData.SLOT_COUNT; slot++) {
            int cooldown = data.cooldowns[slot];
            if (cooldown <= 0) {
                if (LAST[slot] > 0) {
                    FLASH[slot] = now;
                }
                FULL[slot] = 0;
            } else if (cooldown > FULL[slot] || LAST[slot] <= 0) {
                FULL[slot] = cooldown;
            }
            LAST[slot] = cooldown;
        }
        boolean ultReady = data.ult >= PowerData.MAX_ULT;
        if (ultReady && !ultWasFull) {
            FLASH[PowerData.SLOT_ULT] = FLASH[PowerData.SLOT_SHIFT_ULT] = now;
        }
        ultWasFull = ultReady;

        // each card shows the side Shift asks for once it is past the middle of its turn
        List<Integer> plain = slots(minecraft.player, power, false);
        List<Integer> shifted = slots(minecraft.player, power, true);
        List<LutaArte.Carta> cards = new ArrayList<>();
        boolean[] turning = new boolean[plain.size()];
        for (int i = 0; i < plain.size(); i++) {
            turning[i] = !plain.get(i).equals(shifted.get(i));
            boolean side = turning[i] && LutaArte.vira(now - turnedAt, i) < 0.5f ? !shiftHeld : shiftHeld;
            cards.add(card(minecraft.player, power, data, side ? shifted.get(i) : plain.get(i), side, ultReady, now));
        }
        // the X1's own bar is there, with the name on it
        String title = com.starkinhon.battlegroundsmod.client.x1.X1Client.barras() ? null : power.name().getString();
        double cost = com.starkinhon.battlegroundsmod.power.Progression.cost(data.tier);
        float fraction = !com.starkinhon.battlegroundsmod.power.Progression.clientOn ? -1 : cost <= 0 ? 1 : Mth.clamp((float) (data.poder / cost), 0, 1);
        LutaArte.coluna(graphics, cards, turning, CrystalInventory.rampFor(SoulColors.hud(power.id())),
                com.starkinhon.battlegroundsmod.client.fx.FxConfig.compactColumn(), title,
                com.starkinhon.battlegroundsmod.client.x1.Dono.tier(), fraction, now - bornAt, now - turnedAt, Math.max(0, namesUntil - now), now - namesAt);
        meter(graphics, minecraft.font, power);
    }

    // The slots shown, in key order with the ult last: with Shift held, each key's Shift variant.
    private static List<Integer> slots(Player player, Power power, boolean shiftHeld) {
        boolean shift = shiftHeld && com.starkinhon.battlegroundsmod.client.fx.LuffyFx.shift(power, player.getId());
        List<Integer> slots = new ArrayList<>();
        List<Integer> keys = new ArrayList<>(power.slots());
        if (!keys.contains(PowerData.SLOT_EXTRA) && keys.contains(PowerData.SLOT_ULT)
                && SkillSwap.ref(player, PowerData.SLOT_EXTRA) != null) {
            // a fifth skill from the Dungeon's Montar Kit on a soul with no B: its key shows up before the ult
            keys.add(keys.indexOf(PowerData.SLOT_ULT), PowerData.SLOT_EXTRA);
        }
        boolean giant = com.starkinhon.battlegroundsmod.client.fx.LuffyFx.giant(power, player);
        for (int slot : keys) {
            if (giant && (slot == 1 || slot == PowerData.SLOT_EXTRA) && SkillSwap.ref(player, slot) == null) {
                // Luffy's Giant has no move on X nor on B
                continue;
            }
            int kitShift = SkillSwap.shiftOf(slot);
            if (shiftHeld && kitShift >= 0 && SkillSwap.ref(player, kitShift) != null) {
                // a Shift variant built in Montar Kit
                slots.add(kitShift);
                continue;
            }
            // a key holding another soul's skill (the Dungeon's Modo Caos, SkillSwap) shows that skill with Shift too
            boolean swapped = SkillSwap.ref(player, slot) != null;
            // (Kokushibo's Shift + V with the normal sword is plain V: its own slot and cooldown show)
            slots.add(shift && !swapped ? com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy.key(player, power,
                    com.starkinhon.battlegroundsmod.power.powers.MoonDemon.key(player, power, power.shiftSlot(power.slotKey(slot)))) : slot);
        }
        return slots;
    }

    // Everything there is to say about one skill right now.
    private static LutaArte.Carta card(Player player, Power power, PowerData data, int slot, boolean shiftHeld, boolean ultReady, long now) {
        boolean second = secondUlt(power, slot);
        boolean ult = PowerData.isUlt(slot);
        int cooldown = second ? 0 : data.cooldowns[slot];
        // another soul's skill on this key (SkillSwap): its own icon, name and color
        SkillSwap.Ref swap = SkillSwap.ref(player, slot);
        // Kakashi's C (the Sharingan Copy): the card shows the skill the eye memorized, or a dim eye when it holds none
        boolean sharingan = sharinganKey(slot);
        SkillSwap.Ref held = sharingan ? sharinganHeld(slot) : null;
        if (held != null && SharinganMemory.clientSeenAt > FLASH[slot]) {
            FLASH[slot] = SharinganMemory.clientSeenAt;
        }
        boolean locked = swap == null && !com.starkinhon.battlegroundsmod.power.SoulSync.awake(player, power, slot);
        Power owner = swap != null ? swap.power() : power;
        int ownerSlot = swap != null ? swap.slot() : slot;
        // Shigaraki's Regeneração is banned in the Modo X1 (Regeneracao.use)
        if (com.starkinhon.battlegroundsmod.client.x1.X1Client.barras() && ownerSlot == PowerData.SLOT_SHIFT
                && owner.id().equals(com.starkinhon.battlegroundsmod.power.powers.shigaraki.Shigaraki.ID)) {
            locked = true;
        }
        // Just awakened (Sincronia, DespertarHud): the padlock until it lights, the icon fading in, a band of light over it.
        float[] wake = locked || swap != null ? null : DespertarHud.slotWake(power.id(), slot);
        if (wake != null && wake[0] <= 0) {
            locked = true;
        }
        // A sword skill without the sword in the main hand (WeaponSkills): the icon goes dim, like a locked one.
        boolean unarmed = !locked && held == null && com.starkinhon.battlegroundsmod.power.WeaponSkills.missing(player, power, slot) != null;
        if (held != null) {
            owner = held.power();
            ownerSlot = held.slot();
        }
        float again = com.starkinhon.battlegroundsmod.power.PressAgain.clientStrength(slot, now);
        return new LutaArte.Carta(shortKey(Keybinds.forSlot(power, slot).getTranslatedKeyMessage().getString()), ult || second, owner, ownerSlot,
                second ? SkillIcons.PORTA : SkillIcons.icon(owner, ownerSlot), name(power, slot).getString(), held != null, cooldown,
                cooldown >= PowerData.SPENT / 2, cooldown >= PowerData.SPENT / 2 ? 1 : Mth.clamp(cooldown / (float) Math.max(1, FULL[slot]), 0, 1),
                (ult || second) && !ultReady ? Mth.clamp(data.ult / PowerData.MAX_ULT, 0, 0.999f) : 1, locked, unarmed || sharingan && held == null, wake,
                locked && wake == null ? DespertarHud.ready(power, slot) : 0, again, again > 0 ? againBreath(slot, now) : 0,
                SubHud.clientReady() == slot, FLASH[slot] > 0 ? now - FLASH[slot] : 9999, held != null ? SharinganMemory.clientLeft() : -1,
                held != null || swap != null ? SoulColors.of(owner) & 0xFFFFFF : -1, shiftHeld && slot >= PowerData.SLOT_SHIFT);
    }

    // The small bar under the crosshair (SubHud): Inumaki's throat, Shikamaru's shadow.
    private static void meter(GuiGraphics graphics, Font font, Power power) {
        int kind = SubHud.clientKind();
        boolean mine = kind == SubHud.THROAT ? "inumaki".equals(power.id()) : kind == SubHud.SHADOW && "shikamaru".equals(power.id());
        if (!mine) {
            return;
        }
        float v = Mth.clamp(SubHud.clientValue(), 0, 1);
        int w = 44;
        int x = graphics.guiWidth() / 2 - w / 2;
        int y = graphics.guiHeight() / 2 + 14;
        int color;
        if (kind == SubHud.THROAT) {
            // purple, going red near the burst
            color = v < 0.7f ? 0xFFB49CFF : 0xFFFF4A4A;
        } else {
            color = v > 0.3f ? 0xFF9FB06A : 0xFFFFB02E;
        }
        Component label = Component.translatable(kind == SubHud.THROAT ? "hud.soulsbattlegrounds.throat" : "hud.soulsbattlegrounds.shadow");
        graphics.pose().pushPose();
        graphics.pose().translate(graphics.guiWidth() / 2f, y - 1, 0);
        graphics.pose().scale(0.75f, 0.75f, 1);
        graphics.drawString(font, label, -font.width(label) / 2, -9, color, true);
        graphics.pose().popPose();
        graphics.fill(x - 1, y - 1, x + w + 1, y + 3, 0xC0000000);
        graphics.fill(x, y, x + Math.round(w * v), y + 2, color);
    }

    // The breathing of a key's "aperte de novo" glow, 0 to 1: a slow sine (1.6 s) that starts dark the moment the key lights,
    // so it swells in and never blinks.
    private static float againBreath(int slot, long now) {
        long since = Math.max(0, now - com.starkinhon.battlegroundsmod.power.PressAgain.clientOnAt(slot));
        return 0.5f - 0.5f * Mth.cos(since / 1600f * Mth.TWO_PI);
    }

    // The Sharingan Copy's key for the local player (Kakashi's C, or the key holding it in Montar Kit).
    private static boolean sharinganKey(int slot) {
        net.minecraft.world.entity.player.Player who = net.minecraft.client.Minecraft.getInstance().player;
        return who != null && SharinganMemory.copyKey(who) == slot;
    }

    private static com.starkinhon.battlegroundsmod.power.SkillSwap.Ref sharinganHeld(int slot) {
        return sharinganKey(slot) ? SharinganMemory.clientHeld() : null;
    }

    // The key is Gilgamesh's Porta dos Deuses now (Shift+C with the bar full), not its own skill.
    private static boolean secondUlt(Power power, int slot) {
        net.minecraft.world.entity.player.Player player = Minecraft.getInstance().player;
        return slot == com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.SLOT && player != null
                && com.starkinhon.battlegroundsmod.power.SkillSwap.ref(player, slot) == null
                && com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.ready(player)
                && com.starkinhon.battlegroundsmod.power.SoulSync.awake(player, power, PowerData.SLOT_ULT);
    }

    private static Component name(Power power, int slot) {
        Player who = Minecraft.getInstance().player;
        SkillSwap.Ref held = sharinganHeld(slot);
        if (held != null) {
            // what C copies now, always on while the eye holds it
            return held.power().abilityName(held.slot());
        }
        return SkillSwap.ref(who, slot) != null ? SkillSwap.name(who, power, slot)
                : secondUlt(power, slot) ? Component.translatable("ability.soulsbattlegrounds.gilgamesh.porta")
                : com.starkinhon.battlegroundsmod.client.fx.LuffyFx.g5Key(power, who, slot) ? Component.translatable("ability.soulsbattlegrounds.rubber_boy." + (com.starkinhon.battlegroundsmod.client.fx.LuffyFx.giant(power, who) ? "gigante." : "g5.") + slot)
                : com.starkinhon.battlegroundsmod.power.powers.MoonDemon.abilityName(power, who, slot);
    }

    // Key names that fit the badge ("Left Alt" -> "LAl").
    public static String shortKey(String key) {
        if (key.length() <= 2) {
            return key.toUpperCase();
        }
        return key.substring(0, 3);
    }
}
