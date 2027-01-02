// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.SkillIcons;
import com.starkinhon.battlegroundsmod.client.SoulColors;
import com.starkinhon.battlegroundsmod.client.convidado.Elenco;
import com.starkinhon.battlegroundsmod.convidado.Convidados;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.SoulSync;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;

// One soul of the Livro das Almas: a spread of the book, with everything written on it. i = its place in the whole book,
// cap = its chapter, r = its seven shades from dark to light.
public record Alma(int i, int cap, Power power, boolean divina, int[] r, String nome, String uni, String desc, String pose, ResourceLocation cristal,
        List<Skill> skills) {

    // n: the skill's number (SkillIcons.index); its key is n % 5 (Z X C V B), 5 and up with Shift.
    public record Skill(int n, int slot, String nome, String desc, String tags, ResourceLocation icone) {
    }

    // The book needs more color than the interface for the paler souls: hue and saturation of its pages.
    private static final Map<String, Float> SAT = Map.ofEntries(Map.entry("manipulator", .50f), Map.entry("rubber_boy", .62f), Map.entry("one_punch", .62f),
            Map.entry("makima", .62f), Map.entry("shigaraki", .45f), Map.entry("pain", .55f), Map.entry("barbanegra", .50f), Map.entry("freeza", .45f),
            Map.entry("kakashi", .30f), Map.entry("gaara", .48f), Map.entry("shikamaru", .40f), Map.entry("choso", .45f), Map.entry("nanami", .36f),
            Map.entry("nobara", .60f), Map.entry("todo", .45f), Map.entry("inumaki", .32f), Map.entry("miwa", .46f), Map.entry("byakuya", .50f),
            Map.entry("rukia", .40f));
    private static final Map<String, String> POSE = Map.ofEntries(Map.entry("uchiha_ghost", "cruzado"), Map.entry("manipulator", "sinal"),
            Map.entry("destruction_god", "costas"), Map.entry("strongest", "sinal"), Map.entry("sukuna", "aberto"), Map.entry("makima", "costas"),
            Map.entry("shigaraki", "palma"), Map.entry("pain", "palma"), Map.entry("barbanegra", "aberto"), Map.entry("gilgamesh", "cruzado"),
            Map.entry("vegeta", "cruzado"), Map.entry("freeza", "costas"), Map.entry("piccolo", "cruzado"), Map.entry("kame", "costas"),
            Map.entry("sasuke", "aberto"), Map.entry("kakashi", "sinal"), Map.entry("gaara", "cruzado"), Map.entry("shikamaru", "sinal"),
            Map.entry("ino", "palma"), Map.entry("choso", "palma"), Map.entry("nanami", "costas"), Map.entry("nobara", "aberto"),
            Map.entry("todo", "aberto"), Map.entry("inumaki", "sinal"), Map.entry("byakuya", "costas"), Map.entry("rukia", "aberto"));

    public static Alma de(int i, int cap, Power p, String uni) {
        boolean inata = p == Powers.INATA;
        List<Integer> slots = new ArrayList<>(inata ? SoulSync.taughtSlots(p) : SoulSync.skills(p));
        if (!inata) {
            slots.addAll(SoulSync.taughtSlots(p));
            slots.addAll(SoulSync.formSlots(p));
        }
        List<Skill> skills = new ArrayList<>();
        for (int s : slots) {
            String tags = SkillIcons.key(p, s, "tags");
            skills.add(new Skill(SkillIcons.index(s), s, limpa(p.abilityName(s).getString().split(" \\(| / ")[0]),
                    limpa(SkillIcons.description(p, s).getString()), I18n.exists(tags) ? limpa(I18n.get(tags)).replaceAll("\\s*,\\s*", ", ") : "", SkillIcons.icon(p, s)));
        }
        float h = inata ? 258 : SoulColors.has(p.id()) ? SoulColors.hue(p.id()) : 280;
        float s = inata ? .34f : SAT.getOrDefault(p.id(), SoulColors.has(p.id()) ? SoulColors.sat(p.id()) : .55f);
        return new Alma(i, cap, p, !inata && !Powers.isSub(p.id()), rampa(h, s), limpa(p.name().getString()), uni, descricao(p), POSE.getOrDefault(p.id(), "guarda"),
                ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, inata ? "textures/gui/skills/inata/0.png" : "textures/item/soul_" + p.id() + ".png"), List.copyOf(skills));
    }

    // Another mod's character (convidado/Convidados), on a page lit like a Divine Soul's.
    public static Alma convidado(int i, int cap, Elenco.Personagem q) {
        List<Skill> skills = new ArrayList<>();
        for (Elenco.Golpe g : q.golpes()) {
            skills.add(new Skill(SkillIcons.index(g.slot()), g.slot(), limpa(g.nome()), limpa(g.desc()), "", g.icone()));
        }
        return new Alma(i, cap, new Power(Convidados.PREFIXO + q.id(), 0, 1, List.of()), true, rampa(q.matiz(), q.cor()), limpa(q.nome()), "", limpa(q.desc()),
                "guarda", q.cristal(), List.copyOf(skills));
    }

    // A final boss, who is nobody's soul: only its name and colors (hue and saturation).
    public static Alma chefe(int i, String nome, float h, float s) {
        return new Alma(i, 0, null, false, rampa(h, s), nome, "", "", "guarda", null, List.of());
    }

    // The shades of a soul in the Livro dos Desafios, a little livelier for the ones that are almost gray, and its pose.
    public static int[] cores(String power) {
        return SoulColors.has(power) ? rampa(SoulColors.hue(power), Math.max(.34f, SoulColors.sat(power))) : rampa(280, .55f);
    }

    public static String pose(String power) {
        return POSE.getOrDefault(power, "guarda");
    }

    public Skill skill(int n) {
        for (Skill k : skills) {
            if (k.n == n) {
                return k;
            }
        }
        return null;
    }

    // The page has room for two or three lines: a shorter text of its own when there is one, else the soul's description
    // without its first words about universe and tier.
    private static String descricao(Power p) {
        String curta = "power." + BattlegroundsMod.MODID + "." + p.id() + ".livro";
        if (I18n.exists(curta)) {
            return limpa(I18n.get(curta));
        }
        String t = p.description().getString().split("\n\n")[0];
        return limpa(t.replaceFirst("^(?:SubAlma de |Low Soul from |SubSoul of |\\S+ SubSoul|\\S+ SubAlma)[^.]*\\.\\s*", ""));
    }

    // Without the kanji and the little square of some names (the pixel font has none) and without line breaks.
    public static String limpa(String s) {
        return s.replaceAll("[\\u25A0\\u2E80-\\u9FFF]+", "").replace("…", "...").replaceAll("\\s+", " ").trim();
    }

    // The same seven steps as SoulColors.ramp.
    public static int[] rampa(float h, float sat) {
        float t = h > 200 && h < 300 ? 1 : -1, k = sat / .55f;
        return new int[] {hsl(h + 14 * t, .45f * k, .07f), hsl(h + 10 * t, .5f * k, .16f), hsl(h + 6 * t, .5f * k, .27f), hsl(h, .5f * k, .4f),
                hsl(h - 6 * t, .55f * k, .56f), hsl(h - 12 * t, .65f * k, .73f), hsl(h - 18 * t, .7f * k, .89f)};
    }

    private static int hsl(float h, float s, float l) {
        return SoulColors.hsl(h, Math.min(1, s), l);
    }
}
