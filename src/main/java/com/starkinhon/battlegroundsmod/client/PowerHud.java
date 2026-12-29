// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubHud;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.SharinganMemory;
import com.starkinhon.battlegroundsmod.power.Tiers;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// Skill column on the right side of the screen, in the same look as the hotbar (Stark 2026-11-22, approved in the web
// preview "Diário Sem Cara de IA", aba Coluna): a plate with cut corners in the soul's shades, a glow breathing behind,
// a band of light sweeping the frame and little stars. One glass slot per skill in key order, the key on a tiny plate at
// the left edge, and the ult a bit bigger at the bottom under a notch. The power's name and tier sit above, with the
// Poder bar on the plate's top edge. A skill on cooldown darkens from the top with a lit edge and the seconds on it; a
// band of light runs over the icon when it comes back. The ult fills with a wavy line of light and gets a bright rim
// when full. While Shift is held the column shows the Shift variants (small up arrow). The skill names show next to the
// keys for a moment when the power changes or Shift is pressed. The base attacks have their own selector above the
// hotbar (BaseAttacks).
public final class PowerHud {
    private static final int SLOT = 22;
    private static final int GAP = 5;
    private static final int ULT_GAP = 11;
    private static final int W = 34;
    private static final int MARGIN = 6;
    private static final int GLOW_PAD = 14;
    private static final long READY_MS = 700;
    private static final long NAMES_MS = 2600;

    // The plate texture, rebuilt when the soul, the style or the column height changes.
    private static boolean broken;
    private static String builtFor;
    private static ResourceLocation plateTex;
    private static ResourceLocation glowTex;
    private static int[] lit;
    private static int[] spots;

    // Longest cooldown seen since each slot last came back, so the shade knows how full it started.
    private static final int[] FULL = new int[PowerData.SLOT_COUNT];
    private static final int[] LAST = new int[PowerData.SLOT_COUNT];
    private static final long[] FLASH = new long[PowerData.SLOT_COUNT];
    private static String lastPower = "";
    private static int lastSwaps;
    private static boolean lastShift;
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
        Font font = minecraft.font;
        boolean shiftHeld = minecraft.options.keyShift.isDown();
        boolean shift = shiftHeld && com.starkinhon.battlegroundsmod.client.fx.LuffyFx.shift(power, minecraft.player.getId());
        if (!power.id().equals(lastPower) || shiftHeld != lastShift || lastSwaps != com.starkinhon.battlegroundsmod.power.SkillSwap.clientVersion) {
            lastSwaps = com.starkinhon.battlegroundsmod.power.SkillSwap.clientVersion;
            namesUntil = now + NAMES_MS;
            lastPower = power.id();
            lastShift = shiftHeld;
        }

        // The slots shown, in key order with the ult last: each key's Shift variant while Shift is held.
        List<Integer> slots = new ArrayList<>();
        List<Integer> keys = new ArrayList<>(power.slots());
        if (!keys.contains(PowerData.SLOT_EXTRA) && keys.contains(PowerData.SLOT_ULT)
                && com.starkinhon.battlegroundsmod.power.SkillSwap.ref(minecraft.player, PowerData.SLOT_EXTRA) != null) {
            // a fifth skill from the Dungeon's Montar Kit on a soul with no B: its key shows up before the ult
            keys.add(keys.indexOf(PowerData.SLOT_ULT), PowerData.SLOT_EXTRA);
        }
        boolean giant = com.starkinhon.battlegroundsmod.client.fx.LuffyFx.giant(power, minecraft.player);
        for (int slot : keys) {
            if (giant && (slot == 1 || slot == PowerData.SLOT_EXTRA) && com.starkinhon.battlegroundsmod.power.SkillSwap.ref(minecraft.player, slot) == null) {
                // Luffy's Giant has no move on X nor on B
                continue;
            }
            int kitShift = com.starkinhon.battlegroundsmod.power.SkillSwap.shiftOf(slot);
            if (shiftHeld && kitShift >= 0 && com.starkinhon.battlegroundsmod.power.SkillSwap.ref(minecraft.player, kitShift) != null) {
                // a Shift variant built in Montar Kit
                slots.add(kitShift);
                continue;
            }
            // a key holding another soul's skill (the Dungeon's Modo Caos, SkillSwap) shows that skill with Shift too
            boolean swapped = com.starkinhon.battlegroundsmod.power.SkillSwap.ref(minecraft.player, slot) != null;
            // (Kokushibo's Shift + V with the normal sword is plain V: its own slot and cooldown show)
            slots.add(shift && !swapped ? com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy.key(minecraft.player, power,
                    com.starkinhon.battlegroundsmod.power.powers.MoonDemon.key(minecraft.player, power, power.shiftSlot(power.slotKey(slot)))) : slot);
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

        int[] R = CrystalInventory.rampFor(SoulColors.hud(power.id()));
        float hue = CrystalInventory.hueFor(SoulColors.hud(power.id()));
        boolean light = com.starkinhon.battlegroundsmod.client.fx.FxConfig.inventoryStyle() == 1;
        float t = (now % 3_600_000L) / 1000f;

        // Layout: one glass slot per key, the ult a bit bigger at the bottom under a notch.
        int count = slots.size();
        int[] ys = new int[count];
        int cursor = 6;
        for (int i = 0; i < count; i++) {
            boolean ult = PowerData.isUlt(slots.get(i));
            if (ult && i > 0) {
                cursor += ULT_GAP - GAP;
            }
            ys[i] = cursor;
            cursor += size(ult) + GAP;
        }
        int columnHeight = cursor - GAP + 6;
        int right = graphics.guiWidth() - MARGIN;
        int left = right - W;
        int headerHeight = 24;
        int top = Math.max(headerHeight + 4, (graphics.guiHeight() - columnHeight) / 2 + headerHeight / 2);

        build(power.id(), light, columnHeight, R, hue);
        // "Coluna de técnicas: Compacta" (Experiência do jogador, Stark 2026-11-23): the column one GUI scale smaller (at
        // interface 4 it looks like interface 3), shrunk toward the right edge's middle, where it sits
        float scale = columnScale(minecraft);
        graphics.pose().pushPose();
        if (scale < 1) {
            graphics.pose().translate(graphics.guiWidth(), graphics.guiHeight() / 2f, 0);
            graphics.pose().scale(scale, scale, 1);
            graphics.pose().translate(-graphics.guiWidth(), -graphics.guiHeight() / 2f, 0);
        }
        RenderSystem.enableBlend();
        // The glow breathing behind, the plate, the light band and the stars (same as the hotbar).
        if (glowTex != null) {
            graphics.setColor(1, 1, 1, 0.7f + 0.3f * Mth.sin(t * 1.3f));
            graphics.blit(glowTex, left - GLOW_PAD, top - GLOW_PAD, 0, 0, W + GLOW_PAD * 2, columnHeight + GLOW_PAD * 2,
                    W + GLOW_PAD * 2, columnHeight + GLOW_PAD * 2);
            graphics.setColor(1, 1, 1, 1);
        }
        if (plateTex != null) {
            graphics.blit(plateTex, left, top, 0, 0, W, columnHeight, W, columnHeight);
            CrystalInventory.sweep(graphics, lit, left, top, t, W, columnHeight, light ? 0xFFFFFFFF : R[6]);
        } else {
            graphics.fill(left, top, right, top + columnHeight, 0xC8050308);
        }

        GuiBatch.run(graphics, () -> header(graphics, font, power, data, shift, left, right, top, R, light));
        RenderSystem.enableBlend();

        float namesAlpha = Mth.clamp((namesUntil - now) / 500f, 0, 1);
        boolean ultReady = data.ult >= PowerData.MAX_ULT;
        for (int i = 0; i < count; i++) {
            int slot = slots.get(i);
            boolean ult = PowerData.isUlt(slot);
            int s = size(ult);
            int x = left + (W - s) / 2;
            int y = top + ys[i];
            if (ult && i > 0) {
                notch(graphics, left, y - (ULT_GAP - GAP) / 2 - GAP / 2 - 1, R, light);
            }
            boolean variant = shiftHeld && slot >= PowerData.SLOT_SHIFT;
            boolean second = secondUlt(power, slot);
            slot(graphics, font, power, data, slot, x, y, s, ult || second, ultReady, variant, now, t, R, hue, light);
            GuiBatch.run(graphics, () -> {
                int keyLeft = keyChip(graphics, font, power, slot, left + 3, y + s / 2 - 5, data.cooldowns[slot] > 0 && !second, R, light);
                if (namesAlpha > 0.03f || sharinganHeld(slot) != null) {
                    name(graphics, font, power, slot, keyLeft - 3, y + s / 2 - 4, ult || second, namesAlpha, R);
                }
            });
            RenderSystem.enableBlend();
        }
        if (spots != null) {
            CrystalInventory.stars(graphics, spots, left, top, t, new java.util.Random(builtFor.hashCode() * 13L + 1), R, light, 4);
        }
        RenderSystem.disableBlend();
        graphics.pose().popPose();
        meter(graphics, font, power);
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

    // 1 normally; compact: the size the column has one GUI scale down ((s - 1) / s, so 3/4 at interface 4).
    private static float columnScale(Minecraft minecraft) {
        double gui = minecraft.getWindow().getGuiScale();
        if (!com.starkinhon.battlegroundsmod.client.fx.FxConfig.compactColumn() || gui < 2) {
            return 1;
        }
        return (float) ((gui - 1) / gui);
    }

    private static int size(boolean ult) {
        return ult ? SLOT + 4 : SLOT;
    }

    // The plate (and its glow) built into a texture once per soul, style and column height.
    private static void build(String soul, boolean light, int h, int[] R, float hue) {
        String key = soul + "|" + light + "|" + h;
        if (key.equals(builtFor) || broken) {
            return;
        }
        try {
            int[] buf = new int[W * h];
            List<Integer> litList = new ArrayList<>();
            List<Integer> spotList = new ArrayList<>();
            CrystalInventory.plate(buf, W, 0, 0, W, h, 3, R, hue, light, false, litList, spotList);
            lit = CrystalInventory.toRelative(litList, 0, 0);
            spots = CrystalInventory.toRelative(spotList, 0, 0);
            Minecraft mc = Minecraft.getInstance();
            ResourceLocation plateLoc = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "dyn/soul_column");
            ResourceLocation glowLoc = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "dyn/soul_column_glow");
            // register() closes the texture it replaces.
            mc.getTextureManager().register(plateLoc, new DynamicTexture(CrystalInventory.image(buf, W, h)));
            mc.getTextureManager().register(glowLoc, new DynamicTexture(CrystalInventory.glow(W + GLOW_PAD * 2, h + GLOW_PAD * 2,
                    light ? R[5] : R[4], light ? 0.3f : 0.4f)));
            plateTex = plateLoc;
            glowTex = glowLoc;
            builtFor = key;
        } catch (Exception e) {
            broken = true;
            plateTex = null;
            glowTex = null;
            lit = null;
            spots = null;
            BattlegroundsMod.LOGGER.error("Skill column plate failed, drawing a plain backing", e);
        }
    }

    private static void header(GuiGraphics graphics, Font font, Power power, PowerData data, boolean shift, int left, int right, int top,
                               int[] R, boolean light) {
        boolean x1 = com.starkinhon.battlegroundsmod.client.x1.X1Client.barras();
        if (x1 && !shift) {
            return;     // the X1's own bar is there, with the name on it
        }
        Component name = x1 ? Component.empty() : power.name();
        Component second = shift
                ? Component.literal("Shift")
                : Tiers.name(data.tier);
        double cost = com.starkinhon.battlegroundsmod.power.Progression.cost(data.tier);
        if (!shift && com.starkinhon.battlegroundsmod.power.Progression.clientOn && cost > 0) {
            // the Poder in numbers next to the tier (Stark 2026-11-10)
            second = second.copy().append(Component.literal("  " + Math.round(data.poder) + "/" + Math.round(cost))
                    .withStyle(s -> s.withColor(0x9A93A6)));
        }
        int nameColor = 0xFF000000 | CrystalInventory.mix(R[5], 0xFFFFFF, 0.2f);
        int secondColor = shift ? 0xFF000000 | R[6] : 0xFF000000 | CrystalInventory.mix(R[4], 0xC8C8C8, 0.5f);
        graphics.drawString(font, name, right - 3 - font.width(name), top - 23, nameColor, true);
        graphics.drawString(font, second, right - 3 - font.width(second), top - 13, secondColor, true);
        // The tier's Poder bar (power/Progression) on the plate's top edge: full = next tier.
        if (!com.starkinhon.battlegroundsmod.power.Progression.clientOn) {
            return;
        }
        float fraction = cost <= 0 ? 1 : Mth.clamp((float) (data.poder / cost), 0, 1);
        int barLeft = left + 4;
        int barRight = right - 4;
        int filled = barLeft + Math.round((barRight - barLeft) * fraction);
        graphics.fill(barLeft, top - 4, barRight, top - 2, 0xFF000000 | R[0]);
        if (filled > barLeft) {
            graphics.fill(barLeft, top - 4, filled, top - 2, 0xFF000000 | R[5]);
        }
    }

    // The notch before the ult: a dark groove with a lit line under it and two bright pixels in the middle.
    private static void notch(GuiGraphics graphics, int left, int y, int[] R, boolean light) {
        graphics.fill(left + 5, y, left + W - 5, y + 1, 0xFF000000 | (light ? R[2] : R[0]));
        graphics.fill(left + 5, y + 1, left + W - 5, y + 2, 0xFF000000 | (light ? 0xFFFFFF : R[2]));
        graphics.fill(left + W / 2 - 1, y, left + W / 2 + 1, y + 1, 0xFF000000 | (light ? R[3] : R[6]));
    }

    // The key on a tiny plate sticking out of the column's left edge (its right edge at rightEdge): outline, lit
    // top/left, shaded bottom/right, cut corners. Returns its left edge.
    private static int keyChip(GuiGraphics graphics, Font font, Power power, int slot, int rightEdge, int y, boolean cooling, int[] R,
                               boolean light) {
        String key = shortKey(Keybinds.forSlot(power, slot).getTranslatedKeyMessage().getString());
        int w = Math.max(11, font.width(key) + 4);
        int x = rightEdge - w;
        int h = 11;
        int outline = 0xFF000000 | (light ? R[2] : R[0]);
        int hi = 0xFF000000 | (light ? 0xFFFFFF : R[4]);
        int lo = 0xFF000000 | (light ? R[4] : R[1]);
        int body = light ? CrystalInventory.mix(R[6], R[5], 0.5f) : CrystalInventory.mix(R[1], R[0], 0.4f);
        graphics.fill(x + 1, y, x + w - 1, y + h, outline);
        graphics.fill(x, y + 1, x + w, y + h - 1, outline);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, lo);
        graphics.fill(x + 1, y + 1, x + w - 1, y + 2, hi);
        graphics.fill(x + 1, y + 1, x + 2, y + h - 2, hi);
        graphics.fill(x + 2, y + 2, x + w - 2, y + h - 2, body);
        int text = cooling ? 0xFF000000 | R[3] : 0xFF000000 | (light ? R[1] : R[6]);
        graphics.drawString(font, key, x + w / 2 - font.width(key) / 2 + 1, y + 2, text, false);
        return x;
    }

    private static void slot(GuiGraphics graphics, Font font, Power power, PowerData data, int slot, int x, int y, int s, boolean ult,
                             boolean ultReady, boolean variant, long now, float t, int[] R, float hue, boolean light) {
        int cooldown = secondUlt(power, slot) ? 0 : data.cooldowns[slot];
        boolean cooling = cooldown > 0;
        boolean waitingUlt = ult && !ultReady;
        // another soul's skill on this key (SkillSwap): its own icon, name and color
        com.starkinhon.battlegroundsmod.power.SkillSwap.Ref swap = com.starkinhon.battlegroundsmod.power.SkillSwap.ref(
                net.minecraft.client.Minecraft.getInstance().player, slot);
        float pulse = 0.5f + 0.5f * Mth.sin(now / 260f);
        // Kakashi's C (the Sharingan Copy): the slot shows the skill the eye memorized, or a dim eye when it holds none.
        boolean sharingan = sharinganKey(slot);
        com.starkinhon.battlegroundsmod.power.SkillSwap.Ref held = sharingan ? sharinganHeld(slot) : null;
        if (held != null && SharinganMemory.clientSeenAt > FLASH[slot]) {
            FLASH[slot] = SharinganMemory.clientSeenAt;
        }

        int ix = x + 1;
        int iy = y + 1;
        int icon = s - 2;
        if (ult && ultReady && !cooling) {
            GuiDraw.glow(graphics, x + s / 2f, y + s / 2f, s * 1.1f, R[5] & 0xFFFFFF, 0.3f + 0.25f * pulse);
            RenderSystem.enableBlend();
        }
        // "Aperte de novo" (power/PressAgain): a soft halo of the soul's light breathing behind the slot.
        float again = com.starkinhon.battlegroundsmod.power.PressAgain.clientStrength(slot, now);
        float breath = again > 0 ? againBreath(slot, now) : 0;
        if (again > 0) {
            GuiDraw.glow(graphics, x + s / 2f, y + s / 2f, s * 1.05f, (light ? R[5] : R[6]) & 0xFFFFFF, again * (0.16f + 0.24f * breath));
            RenderSystem.enableBlend();
        }
        CrystalInventory.slotFrame(graphics, x, y, s, R, hue, light);
        boolean locked = swap == null && !com.starkinhon.battlegroundsmod.power.SoulSync.awake(net.minecraft.client.Minecraft.getInstance().player, power, slot);
        // Shigaraki's Regeneração is banned in the Modo X1 (Regeneracao.use)
        Power dona = swap != null ? swap.power() : power;
        if (com.starkinhon.battlegroundsmod.client.x1.X1Client.barras() && (swap != null ? swap.slot() : slot) == PowerData.SLOT_SHIFT && dona.id().equals(com.starkinhon.battlegroundsmod.power.powers.shigaraki.Shigaraki.ID)) {
            locked = true;
        }
        // Just awakened (Sincronia, DespertarHud): the padlock until it lights, the icon fading in, a band of light over it.
        float[] wake = locked || swap != null ? null : DespertarHud.slotWake(power.id(), slot);
        if (wake != null && wake[0] <= 0) {
            locked = true;
        }
        float wakeAlpha = wake != null ? wake[0] : 1;
        // A sword skill without the sword in the main hand (WeaponSkills): the icon goes dim, like a locked one.
        boolean unarmed = !locked && held == null && com.starkinhon.battlegroundsmod.power.WeaponSkills.missing(
                net.minecraft.client.Minecraft.getInstance().player, power, slot) != null;
        if (held != null) {
            SkillIcons.draw(graphics, font, held.power(), held.slot(), ix, iy, icon, locked ? 0.22f : cooling ? 0.42f : 1f);
        } else if (secondUlt(power, slot)) {
            SkillIcons.drawPorta(graphics, ix, iy, icon, locked ? 0.22f : wakeAlpha);
        } else {
            SkillIcons.draw(graphics, font, swap != null ? swap.power() : power, swap != null ? swap.slot() : slot, ix, iy, icon,
                    (locked || unarmed ? 0.22f : cooling ? 0.42f : sharingan ? 0.5f : 1f) * (locked ? 1 : wakeAlpha));
        }
        RenderSystem.enableBlend();
        boolean asleep = locked;
        GuiBatch.run(graphics, () -> overIcon(graphics, font, power, data, slot, x, y, s, ult, waitingUlt, variant, now, t, R, light, swap, held, asleep, wake,
                again, breath, pulse));
        RenderSystem.enableBlend();
    }

    // What goes over a slot's icon.
    private static void overIcon(GuiGraphics graphics, Font font, Power power, PowerData data, int slot, int x, int y, int s, boolean ult,
                                 boolean waitingUlt, boolean variant, long now, float t, int[] R, boolean light,
                                 com.starkinhon.battlegroundsmod.power.SkillSwap.Ref swap, com.starkinhon.battlegroundsmod.power.SkillSwap.Ref held,
                                 boolean locked, float[] wake, float again, float breath, float pulse) {
        int cooldown = secondUlt(power, slot) ? 0 : data.cooldowns[slot];
        boolean spent = cooldown >= PowerData.SPENT / 2;
        boolean cooling = cooldown > 0;
        int ix = x + 1;
        int iy = y + 1;
        int icon = s - 2;
        if (wake != null) {
            wakeSweep(graphics, x, y, s, ix, iy, icon, wake[1], R);
        }
        if (locked) {
            // Not awakened yet (Sincronia, Livro das Almas): a small padlock instead of the cooldown.
            SoulBookDraw.padlock(graphics, x + s / 2 - 4, y + s / 2 - 5);
            // the points in hand can wake it: a white rim blinking (DespertarHud.ready)
            float ready = wake == null ? DespertarHud.ready(power, slot) : 0;
            if (ready > 0) {
                int rim = (Math.round((0.35f + 0.65f * ready) * 255) << 24) | 0xFFFFFF;
                graphics.fill(x - 2, y - 2, x + s + 2, y - 1, rim);
                graphics.fill(x - 2, y + s + 1, x + s + 2, y + s + 2, rim);
                graphics.fill(x - 2, y - 1, x - 1, y + s + 1, rim);
                graphics.fill(x + s + 1, y - 1, x + s + 2, y + s + 1, rim);
            }
            return;
        }

        if (cooling) {
            // The shade goes away from the top down, with a lit edge, and the seconds on it.
            float fraction = spent ? 1 : Mth.clamp(cooldown / (float) Math.max(1, FULL[slot]), 0, 1);
            int shade = Math.round(icon * fraction);
            graphics.fill(ix, iy, ix + icon, iy + shade, 0x99000000);
            if (shade < icon) {
                graphics.fill(ix, iy + shade, ix + icon, iy + shade + 1, CrystalInventory.argb(R[6], 0.9f));
            }
            // "Recarga em números" off (Experiência do jogador): only the shade; the ✕ of a spent skill stays
            if (spent || com.starkinhon.battlegroundsmod.client.fx.FxConfig.cooldownNumbers()) {
                Component left = Component.literal(spent ? "✕" : seconds(cooldown));
                graphics.drawString(font, left, x + s / 2 - font.width(left) / 2 + 1, y + s / 2 - 3, 0xFFFFFFFF, true);
            }
        } else if (waitingUlt) {
            // The ult charge rises from the bottom as a wavy line of light.
            float charge = Mth.clamp(data.ult / PowerData.MAX_ULT, 0, 1);
            for (int q = 0; q < icon; q++) {
                int surface = Mth.clamp(Math.round(icon * (1 - charge) + Mth.sin(q * 0.6f + t * 3) * 1.2f), 0, icon);
                if (surface > 0) {
                    graphics.fill(ix + q, iy, ix + q + 1, iy + surface, 0x73000000);
                }
                if (surface < icon) {
                    graphics.fill(ix + q, iy + surface, ix + q + 1, iy + icon, CrystalInventory.argb(R[4], 0.22f));
                    graphics.fill(ix + q, iy + surface, ix + q + 1, iy + surface + 1, CrystalInventory.argb(R[6], 0.95f));
                }
            }
        } else if (SubHud.clientReady() == slot) {
            // Ready because of the fight (a stunned target in the aim for the Hellzone or the Mafuba: SubHud): a gold rim
            // blinking fast, so it reads as "now".
            float fast = 0.5f + 0.5f * Mth.sin(now / 90f);
            int rim = 0xFF000000 | 0xFFD84A;
            rim = (Math.round((0.55f + 0.45f * fast) * 255) << 24) | (rim & 0xFFFFFF);
            graphics.fill(x - 3, y - 3, x + s + 3, y - 2, rim);
            graphics.fill(x - 3, y + s + 2, x + s + 3, y + s + 3, rim);
            graphics.fill(x - 3, y - 2, x - 2, y + s + 2, rim);
            graphics.fill(x + s + 2, y - 2, x + s + 3, y + s + 2, rim);
        } else if (ult) {
            // Full: a bright rim, like the hotbar's selected slot, breathing.
            int rim = CrystalInventory.argb(light ? R[1] : R[6], 0.6f + 0.4f * pulse);
            graphics.fill(x - 3, y - 3, x + s + 3, y - 2, rim);
            graphics.fill(x - 3, y + s + 2, x + s + 3, y + s + 3, rim);
            graphics.fill(x - 3, y - 2, x - 2, y + s + 2, rim);
            graphics.fill(x + s + 2, y - 2, x + s + 3, y + s + 2, rim);
        }

        if (again > 0.01f && !locked) {
            pressAgain(graphics, x, y, s, ix, iy, icon, again, breath, now, R, light);
        }

        // The moment it comes back: a diagonal band of light runs over the icon once.
        long since = now - FLASH[slot];
        if (FLASH[slot] > 0 && since >= 0 && since < READY_MS && !cooling) {
            float p = since / (float) READY_MS * (icon * 2 + 6) - 6;
            for (int k = 0; k < 4; k++) {
                int c = CrystalInventory.argb(R[6], k == 1 || k == 2 ? 0.55f : 0.25f);
                for (int q = 0; q < icon; q++) {
                    int d = Math.round(p + k - q);
                    if (d >= 0 && d < icon) {
                        graphics.fill(ix + d, iy + q, ix + d + 1, iy + q + 1, c);
                    }
                }
            }
        }

        if (held != null) {
            // the copy's time: a red bar under the icon running out, and the owner's color in the corner
            int bar = Math.round(icon * SharinganMemory.clientLeft());
            graphics.fill(ix, y + s - 3, ix + icon, y + s - 1, 0xFF1A0306);
            graphics.fill(ix, y + s - 3, ix + bar, y + s - 1, 0xFFE0242C);
            int owner = SoulColors.of(held.power());
            graphics.fill(x + s - 5, y, x + s, y + 5, 0xFF000000 | R[0]);
            graphics.fill(x + s - 4, y + 1, x + s - 1, y + 4, 0xFF000000 | owner);
        } else if (swap != null) {
            // stolen: a small square in the owner's color in the bottom right corner
            int owner = SoulColors.of(swap.power());
            graphics.fill(x + s - 5, y + s - 5, x + s, y + s, 0xFF000000 | R[0]);
            graphics.fill(x + s - 4, y + s - 4, x + s - 1, y + s - 1, 0xFF000000 | owner);
        }
        if (variant) {
            // Shift variant: a small up arrow in the top right corner
            int c = 0xFF000000 | (light ? R[1] : R[6]);
            int ax = x + s - 5;
            int ay = y + 2;
            graphics.fill(ax + 1, ay, ax + 2, ay + 1, c);
            graphics.fill(ax, ay + 1, ax + 3, ay + 2, c);
            graphics.fill(ax + 1, ay + 2, ax + 2, ay + 4, c);
        }
    }

    // A skill waking (the preview's drawCol sweep): a soft band of light running across the icon and a rim in the soul's
    // light round the slot, swelling and going.
    private static void wakeSweep(GuiGraphics graphics, int x, int y, int s, int ix, int iy, int icon, float sw, int[] R) {
        if (sw <= 0 || sw >= 1) {
            return;
        }
        float bx = ix - icon + sw * icon * 3;
        for (int q = 0; q < icon; q++) {
            float d = Math.abs(ix + q + 0.5f - bx) / 7f;
            if (d < 1) {
                graphics.fill(ix + q, iy, ix + q + 1, iy + icon, (Math.round(0.9f * (1 - d) * 255) << 24) | 0xFFFFFF);
            }
        }
        int rim = CrystalInventory.argb(R[6], Mth.sin(sw * Mth.PI));
        graphics.fill(x - 3, y - 3, x + s + 3, y - 2, rim);
        graphics.fill(x - 3, y + s + 2, x + s + 3, y + s + 3, rim);
        graphics.fill(x - 3, y - 2, x - 2, y + s + 2, rim);
        graphics.fill(x + s + 2, y - 2, x + s + 3, y + s + 2, rim);
    }

    // The breathing of a key's "aperte de novo" glow, 0 to 1: a slow sine (1.6 s) that starts dark the moment the key lights,
    // so it swells in and never blinks.
    private static float againBreath(int slot, long now) {
        long since = Math.max(0, now - com.starkinhon.battlegroundsmod.power.PressAgain.clientOnAt(slot));
        return 0.5f - 0.5f * Mth.cos(since / 1600f * Mth.TWO_PI);
    }

    // "Aperte de novo" (Stark 2026-11-29): the icon lights up a little with each breath, a thin rim of the soul's light
    // round the slot swells and fades with it, and a spark runs round the rim (a loop: "again") with a fading trail.
    private static void pressAgain(GuiGraphics graphics, int x, int y, int s, int ix, int iy, int icon, float again, float breath,
                                   long now, int[] R, boolean light) {
        int tone = light ? R[1] : R[6];
        int spark = light ? 0xFFFFFF : CrystalInventory.mix(R[6], 0xFFFFFF, 0.55f);
        // the icon brightening
        graphics.fill(ix, iy, ix + icon, iy + icon, CrystalInventory.argb(light ? 0xFFFFFF : R[6], again * (0.04f + 0.12f * breath)));
        // the rim, one pixel outside the frame
        int rim = CrystalInventory.argb(tone, again * (0.28f + 0.42f * breath));
        int x0 = x - 2;
        int y0 = y - 2;
        int x1 = x + s + 1;
        int y1 = y + s + 1;
        graphics.fill(x0 + 1, y0, x1, y0 + 1, rim);
        graphics.fill(x0 + 1, y1, x1, y1 + 1, rim);
        graphics.fill(x0, y0 + 1, x0 + 1, y1, rim);
        graphics.fill(x1, y0 + 1, x1 + 1, y1, rim);
        // the spark going round clockwise once every 1.4 s, its trail 7 pixels long
        int side = x1 - x0;
        int perimeter = side * 4;
        float head = (now % 1400L) / 1400f * perimeter;
        for (int k = 0; k < 8; k++) {
            float fade = 1 - k / 8f;
            int[] p = rimPoint(Math.floorMod(Math.round(head) - k, perimeter), x0, y0, side);
            graphics.fill(p[0], p[1], p[0] + 1, p[1] + 1, CrystalInventory.argb(k == 0 ? spark : tone, again * fade * fade * (k == 0 ? 0.95f : 0.8f)));
        }
    }

    // A point on the square ring of the given side starting at (x0, y0), d pixels along it clockwise.
    private static int[] rimPoint(int d, int x0, int y0, int side) {
        if (d < side) {
            return new int[] {x0 + d, y0};
        }
        d -= side;
        if (d < side) {
            return new int[] {x0 + side, y0 + d};
        }
        d -= side;
        if (d < side) {
            return new int[] {x0 + side - d, y0 + side};
        }
        d -= side;
        return new int[] {x0, y0 + side - d};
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

    private static void name(GuiGraphics graphics, Font font, Power power, int slot, int right, int y, boolean ult, float alpha, int[] R) {
        net.minecraft.world.entity.player.Player who = net.minecraft.client.Minecraft.getInstance().player;
        com.starkinhon.battlegroundsmod.power.SkillSwap.Ref held = sharinganHeld(slot);
        if (held != null) {
            // what C copies now, always on while the eye holds it, in the Sharingan's red
            Component copy = held.power().abilityName(held.slot());
            graphics.drawString(font, copy, right - font.width(copy), y, 0xFFFF4A4A, true);
            return;
        }
        Component name = com.starkinhon.battlegroundsmod.power.SkillSwap.ref(who, slot) != null
                ? com.starkinhon.battlegroundsmod.power.SkillSwap.name(who, power, slot)
                : secondUlt(power, slot) ? Component.translatable("ability.soulsbattlegrounds.gilgamesh.porta")
                : com.starkinhon.battlegroundsmod.client.fx.LuffyFx.g5Key(power, who, slot) ? Component.translatable("ability.soulsbattlegrounds.rubber_boy." + (com.starkinhon.battlegroundsmod.client.fx.LuffyFx.giant(power, who) ? "gigante." : "g5.") + slot)
                : com.starkinhon.battlegroundsmod.power.powers.MoonDemon.abilityName(power, who, slot);
        int width = font.width(name);
        int a = Math.max(8, Math.round(alpha * 255));
        graphics.drawString(font, name, right - width, y, GuiDraw.argb(a, ult ? R[6] & 0xFFFFFF : 0xFFFFFF), true);
    }

    private static String seconds(int ticks) {
        float seconds = ticks / 20f;
        return seconds >= 10 ? String.valueOf(Mth.ceil(seconds)) : String.format("%.1f", seconds);
    }

    // Key names that fit the badge ("Left Alt" -> "LAl").
    static String shortKey(String key) {
        if (key.length() <= 2) {
            return key.toUpperCase();
        }
        return key.substring(0, 3);
    }
}
