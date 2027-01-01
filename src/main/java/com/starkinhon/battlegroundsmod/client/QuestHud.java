// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.ui.Journal;
import com.starkinhon.battlegroundsmod.client.ui.UiIcons;
import com.starkinhon.battlegroundsmod.client.x1.Beira;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

// The missions on screen, painted by x1/Beira as torn strips in the color of each universe (preview rastreio.js, approved by
// Stark 2026-12-31):
// - The corner: the face of who gives the mission, the place, what to do, the progress and, when it points to a place, an
//   arrow turning with the camera and the distance (the Dragon Ball chain, universe/DbQuests, or the structure the player is
//   in, universe/StructureMissions).
// - Under it the mission tracked in the Diário (x1/Mapa) with its arrow.
// - Walking into a structure: its name comes in over a torn band with who lives there (instead of the vanilla title).
// - A mission done: its name and the rewards flying down to the hotbar.
public final class QuestHud {
    private static String id = "";
    private static int count, goal, x, z;
    private static boolean way;
    // the corner panel sliding in when the quest changes
    private static long shownAt;
    // the arrival title (a structure walked into) and the mission done banner
    private static String arriveMission = "";
    private static long arriveAt = -1;
    private static int arriveColor;
    private static String doneMission = "", doneQuest = "";
    private static long doneAt = -1;
    private static List<String> doneRewards = List.of();
    private static boolean doneSeen, arriveSeen;

    private QuestHud() {
    }

    static void set(String id, int count, int goal, int x, int z, boolean way) {
        if (!id.equals(QuestHud.id)) {
            shownAt = System.currentTimeMillis();
        }
        QuestHud.id = id;
        QuestHud.count = count;
        QuestHud.goal = goal;
        QuestHud.x = x;
        QuestHud.z = z;
        QuestHud.way = way;
    }

    public static void clear() {
        id = "";
    }

    // The step of the Caminho the corner is on ("" while something else is there), and how far and which way it is.
    public static String caminho() {
        return id.startsWith("cam_") ? id : "";
    }

    public static int[] rumo() {
        Minecraft mc = Minecraft.getInstance();
        if (!way || mc.player == null || caminho().isEmpty()) {
            return null;
        }
        return aponta(x, z);
    }

    // From the server (ModPayloads.MissionEvent): a structure walked into, or a mission done.
    public static void event(String mission, String quest, int color, boolean done, List<String> rewards) {
        if (done) {
            doneMission = mission;
            doneQuest = quest;
            doneRewards = List.copyOf(rewards);
            doneAt = System.currentTimeMillis();
            doneSeen = false;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f, 0.8f));
        } else {
            arriveMission = mission;
            arriveColor = color;
            arriveAt = System.currentTimeMillis();
            arriveSeen = false;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_IN, 1f, 1f));
        }
    }

    private static String tr(String key, Object... args) {
        return Component.translatable("hud.soulsbattlegrounds.missao." + key, args).getString();
    }

    // The mission of a quest id (est_<place>[_state] = a structure's; the activities of universe/DbActivities run in a
    // structure too: kame_*, gravidade, <waves>_luta). Without it the panel fell back to Bulma's face (Stark 2026-11-19:
    // the Kame's milk run showed Bulma).
    private static Journal.Mission missionOf(String quest) {
        if (quest == null) {
            return null;
        }
        String activity = activityPlace(quest);
        if (activity != null) {
            return Journal.mission(activity);
        }
        if (!quest.startsWith("est_")) {
            return null;
        }
        String rest = quest.substring(4);
        for (List<Journal.Mission> list : Journal.catalog().values()) {
            for (Journal.Mission m : list) {
                if (rest.equals(m.id()) || rest.startsWith(m.id() + "_")) {
                    return m;
                }
            }
        }
        return rest.equals("pico") ? Journal.mission("myoboku") : null;
    }

    // The structure an activity of universe/DbActivities belongs to (its Hud ids), or null.
    private static String activityPlace(String quest) {
        if (quest.startsWith("kame_")) {
            return "kame";
        }
        return switch (quest) {
            case "gravidade" -> "nave";
            case "cell_luta" -> "cell";
            case "babidi_luta" -> "babidi";
            case "namek_luta" -> "vila";
            default -> null;
        };
    }

    // The face of a Naruto structure with no mission in the journal (est_covil, est_deserto): who lives there.
    private static String narutoFace(String quest) {
        if (quest.startsWith("est_covil")) {
            return "ninja_som";            // the 64x64 skin: ninja_som_0 is the 128x128 blocky model texture (drew a garbled head)
        }
        if (quest.startsWith("est_deserto")) {
            return "gaara";                // the hideout where Gaara was taken; marionetista_0 is a blocky model texture (garbled head)
        }
        return null;
    }

    // Where the corner ends this frame, in its own units (FirstTips sits right under it).
    static float bottom = 10;
    // Where the missions in the corner end to the right, 0 without any: the bosses' bars step out from under them.
    static float direita;
    // how far the corner is out of the way (0 = in place, 1 = gone): hidden with the key, or while a place or a mission done
    // takes the screen
    private static float fora;
    private static long antes;

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        bottom = 10;
        direita = 0;
        if (minecraft.player == null || minecraft.options.hideGui || CutsceneHud.hidden() || minecraft.screen != null || IntroHud.active() || IntroHud.running()) {
            // held at their start while something covers the HUD (the talk scene, a menu): seen when it closes
            // (only until it starts: one already on screen runs out, it does not play again after the next talk)
            long now = System.currentTimeMillis();
            if (doneAt >= 0 && !doneSeen) {
                doneAt = now;
            }
            if (arriveAt >= 0 && !arriveSeen) {
                arriveAt = now;
            }
            return;
        }
        if (doneAt >= 0) {
            doneSeen = true;
        }
        if (arriveAt >= 0) {
            arriveSeen = true;
        }
        long now = System.currentTimeMillis();
        float d = Math.min(100, now - antes);
        antes = now;
        boolean x1 = com.starkinhon.battlegroundsmod.client.x1.X1Client.barras(), some = FxConfig.questHudHidden() || ocupada() || x1;
        fora = some ? Math.min(1, fora + d / 260) : Math.max(0, fora - d / 380);
        if (x1) {
            // the X1's bars have the top of the screen: no mission there, and the tips go under them
            fora = 1;
            bottom = com.starkinhon.battlegroundsmod.client.x1.X1Hud.embaixo();
        } else if (fora < 1) {
            List<Beira.Tira> l = new ArrayList<>();
            corner(minecraft, l, -fora * fora * 260);
            tracked(l, -fora * fora * 300);
            bottom = l.isEmpty() ? 10 : Beira.tiras(graphics, l, 10, fora > 0 ? "" : tr("ocultar", keyName()), .85f) - 4;
            direita = Beira.direita(l);
        } else if (toggledAt >= 0) {
            hiddenHint(graphics);
        }
        arrival(graphics);
        done(graphics);
    }

    // A big moment (a place, a mission done, the soul growing) has the screen: the corner and the tips step aside.
    static boolean ocupada() {
        return arriveAt >= 0 || doneAt >= 0 || DespertarHud.ocupa();
    }

    // The arrow and the distance to (x, z) from where the player looks.
    private static int[] aponta(int x, int z) {
        var eu = Minecraft.getInstance().player;
        double dx = x + 0.5 - eu.getX(), dz = z + 0.5 - eu.getZ();
        float rel = Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f - eu.getYRot());
        return new int[] {(int) Math.round(Math.sqrt(dx * dx + dz * dz)), Math.floorMod(Math.round(rel / 45f), 8)};
    }

    private static void corner(Minecraft minecraft, List<Beira.Tira> l, float x) {
        if (!cornerShown()) {
            return;
        }
        float in = 1 - Math.min(1, (System.currentTimeMillis() - shownAt) / 400f);
        Journal.Mission m = missionOf(id);
        String own = "quest.soulsbattlegrounds." + id + ".titulo";
        String head = m != null ? m.lugar() : I18n.exists(own) ? I18n.get(own) : I18n.get("message.soulsbattlegrounds.missao");
        String skin = m != null ? m.skin() : "npc_bulma", uni = m != null ? m.uni() : pathUni(id), naruto = m == null ? narutoFace(id) : null;
        if (naruto != null) {
            skin = naruto;
            uni = "naruto";
        }
        if (m == null && id.startsWith("cam_")) {
            // the Caminho (universe/GuidedPath): who sends you there, in the path's color
            String face = "quest.soulsbattlegrounds." + id + ".rosto";
            skin = I18n.exists(face) ? I18n.get(face) : skin;
        }
        l.add(new Beira.Tira(skin, head, I18n.get("quest.soulsbattlegrounds." + id, count, goal), Beira.rampa(uni), count, goal,
                way ? aponta(QuestHud.x, z) : null, "", x - in * in * in * 250, 206, 0));
    }

    private static String pathUni(String quest) {
        return quest.startsWith("cam_nr") ? "naruto" : quest.startsWith("cam_jj") ? "jujutsu" : quest.startsWith("cam_fim") ? "fim" : "dragonball";
    }

    // "Rastrear missões sozinho" off (Experiência do jogador): the structure's mission and the Caminho's next step no
    // longer come up in the corner by themselves; an activity the player started (the Kame's training, a fight) still
    // shows its count, and the mission tracked in the journal shows as always.
    // The Caminho the player follows in the Diário always shows (Stark 2026-12-02: "Following" there and nothing here with
    // the option off); it goes off only with Ocultar missão or by holding the missions key.
    private static boolean cornerShown() {
        return !id.isEmpty() && (com.starkinhon.battlegroundsmod.client.fx.FxConfig.autoTrack() || activityPlace(id) != null || id.startsWith("cam_"));
    }

    // The mission tracked in the journal, under the corner panel (unless it is the one already shown).
    private static void tracked(List<Beira.Tira> l, float x) {
        String t = Journal.tracked;
        if (t == null || t.isEmpty()) {
            return;
        }
        Journal.Mission m = Journal.mission(t);
        String id = cornerShown() ? QuestHud.id : "";
        Journal.Mission here = id.isEmpty() ? null : missionOf(id);
        // the corner panel already runs this mission (the Kame's milk: "kame_casco_leite"), with its own arrow to the
        // spot: a second line pointing at the structure sent Stark the wrong way (2026-11-13)
        if (m == null || m == here || !id.isEmpty() && (id.equals(t) || id.startsWith(t + "_"))) {
            return;
        }
        // done (for good or for today): gone at once, the server drops the tracking on its next sync
        String state = Journal.entry(t).state();
        if (state.equals("concluida") || state.equals("feita")) {
            return;
        }
        int[] w = Journal.way(t);
        List<Journal.Step> st = Journal.steps(m);
        int k = 0;
        while (k < st.size() - 1 && Journal.progress(m, k) >= st.get(k).goal()) {
            k++;
        }
        l.add(new Beira.Tira(m.skin(), m.nome(), Journal.currentStep(m), Beira.rampa(m.uni()), st.isEmpty() ? 0 : Math.min(st.get(k).goal(), Journal.progress(m, k)),
                st.isEmpty() ? 0 : st.get(k).goal(), w, w == null ? tr("outro_mundo") : "", x, 184, 0));
    }

    // ---- hiding the corner (Stark 2026-12-01): hold the missions key (J unless remapped, Keybinds) to hide the
    // missions in the corner, hold it again to show them; the choice stays saved (FxConfig.QUEST_HUD_HIDDEN). The
    // arrival title and MISSÃO CONCLUÍDA still show.
    private static long toggledAt = -1;

    static void toggleHidden() {
        FxConfig.set(FxConfig.QUEST_HUD_HIDDEN, !FxConfig.questHudHidden());
        toggledAt = System.currentTimeMillis();
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 0.6f));
    }

    // The key's name as the player set it in Controls.
    private static String keyName() {
        return Keybinds.MISSIONS.getTranslatedKeyMessage().getString();
    }

    // Just hidden: a few seconds of "Segure J para mostrar" where the panels were, then nothing.
    private static void hiddenHint(GuiGraphics graphics) {
        float t = (System.currentTimeMillis() - toggledAt) / 1000f;
        if (t > 3) {
            toggledAt = -1;
            return;
        }
        bottom = Beira.tiras(graphics, List.of(), 12, tr("mostrar", keyName()), t > 2.4f ? (3 - t) / .6f : 1) + 4;
    }

    // Walking into a structure: the place, who lives there, the mission and what it gives. The next step of the Caminho comes in
    // the same way.
    private static void arrival(GuiGraphics graphics) {
        if (arriveAt < 0) {
            return;
        }
        float t = System.currentTimeMillis() - arriveAt;
        if (t > 3600) {
            arriveAt = -1;
            return;
        }
        if (arriveMission.startsWith("cam_")) {
            String q = "quest.soulsbattlegrounds." + arriveMission, face = q + ".rosto";
            Beira.chegada(graphics, I18n.exists(face) ? I18n.get(face) : "npc_bulma", tr("nova"), I18n.get(q + ".titulo"), I18n.get(q), "", Beira.rampa(pathUni(arriveMission)), t, 3600);
            return;
        }
        Journal.Mission m = Journal.mission(arriveMission);
        if (m == null) {
            return;
        }
        String kind = Journal.dailyFirst(m) ? tr("diaria") : Journal.onceFirst(m) ? tr("unica") : tr("missao");
        String reward = m.rec().isEmpty() ? "" : rewardName(m.rec().get(0));
        Beira.chegada(graphics, m.skin(), "", m.lugar(), m.nome(), reward.isEmpty() ? kind : tr("recompensa", kind, reward), Beira.rampa(m.uni()), t, 3600);
    }

    private static String rewardName(Journal.Reward r) {
        if (!r.name().isEmpty()) {
            return r.name();
        }
        if (r.id().equals(UiIcons.PODER)) {
            return tr("poder");
        }
        ItemStack s = r.stack();
        return s.isEmpty() ? "" : s.getHoverName().getString();
    }

    // MISSÃO CONCLUÍDA: the mission, and what it gave flying down to the hotbar.
    private static void done(GuiGraphics graphics) {
        if (doneAt < 0) {
            return;
        }
        float t = System.currentTimeMillis() - doneAt;
        int n = doneRewards.size();
        float dura = 4000 + Math.max(0, n - 4) * 220;
        if (t > dura) {
            doneAt = -1;
            return;
        }
        Journal.Mission m = Journal.mission(doneMission);
        String sub = m != null ? m.nome() + " · " + m.lugar() : I18n.get("quest.soulsbattlegrounds." + doneQuest + ".titulo") + (doneQuest.startsWith("cam_") ? " · " + tr("caminho") : "");
        List<Beira.Premio> l = new ArrayList<>();
        for (String r : doneRewards) {
            if (r.equals(UiIcons.PODER)) {
                l.add(new Beira.Premio(r, ItemStack.EMPTY, 1, tr("poder")));
                continue;
            }
            String[] p = r.split(" ");
            ItemStack s = Journal.stack(p[0], p.length > 1 ? Integer.parseInt(p[1]) : 1);
            if (!s.isEmpty()) {
                l.add(new Beira.Premio(p[0], s, s.getCount(), s.getHoverName().getString()));
            }
        }
        Beira.feito(graphics, tr("concluida"), sub, l, t, dura);
    }
}
