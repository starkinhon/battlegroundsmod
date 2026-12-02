// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;

// Where each of the mod's advancements sits in its tab (Stark 2026-12-02: "Alvos, Senhor do Multiverso e Devorador de
// Deuses tinham que estar na mesma linha"; the Souls tab was one long line down to the first soul). Vanilla's layout
// takes the children in hash order, so the rows came out shuffled. Here every tab of the mod is laid out again after
// each (re)load, in a fixed order: one column per step, a node on the same row as its first child, each next child
// on the first row below everything its older siblings took. Other mods' tabs are left alone.
public final class AdvancementLayout {
    // parent -> the children that come first, in this order (the rest follow by name).
    private static final Map<String, List<String>> FIRST = Map.of(
            "alvos/root", List.of("alvos/multiverso", "alvos/dragonball", "alvos/naruto", "alvos/jujutsu", "alvos/bleach",
                    "alvos/demonslayer", "alvos/outros"),
            "exploracao/root", List.of("exploracao/biomas_dragonball", "exploracao/sete_esferas", "exploracao/missoes_bulma",
                    "exploracao/biomas_naruto", "exploracao/biomas_jujutsu", "exploracao/arsenal"),
            "tecnicas/root", List.of("tecnicas/tecnica_reversao", "tecnicas/tecnica_voo", "tecnicas/tecnica_kaioh",
                    "tecnicas/tecnica_marca_majin", "tecnicas/tecnica_modo_sabio", "tecnicas/tecnica_controle_energia"));

    // The mod's tabs, first and in this order (mixin/PlayerAdvancementsMixin).
    public static final List<String> TAB_ORDER = List.of("almas/root", "alvos/root", "tiers/root", "tecnicas/root", "exploracao/root");

    private AdvancementLayout() {
    }

    // The advancements sent to a player, the mod's tab roots first in TAB_ORDER; everything else keeps its order.
    public static Collection<AdvancementHolder> sorted(Collection<AdvancementHolder> added) {
        List<AdvancementHolder> list = new ArrayList<>(added);
        list.sort(Comparator.comparingInt(AdvancementLayout::tabRank));
        return list;
    }

    private static int tabRank(AdvancementHolder holder) {
        if (!holder.id().getNamespace().equals(BattlegroundsMod.MODID)) {
            return TAB_ORDER.size();
        }
        int i = TAB_ORDER.indexOf(holder.id().getPath());
        return i < 0 ? TAB_ORDER.size() : i;
    }

    public static void apply(AdvancementTree tree) {
        for (AdvancementNode root : tree.roots()) {
            if (root.holder().id().getNamespace().equals(BattlegroundsMod.MODID) && root.holder().value().display().isPresent()) {
                place(root, 0, 0);
            }
        }
    }

    // Places the node and its children from this row down; returns the first row free below them.
    private static int place(AdvancementNode node, int column, int row) {
        node.holder().value().display().ifPresent(display -> display.setLocation(column, row));
        int next = row;
        boolean first = true;
        for (AdvancementNode child : ordered(node)) {
            int start = first ? row : next;
            next = Math.max(next, place(child, column + 1, start));
            first = false;
        }
        return Math.max(next, row + 1);
    }

    private static List<AdvancementNode> ordered(AdvancementNode node) {
        List<AdvancementNode> children = new ArrayList<>();
        node.children().forEach(children::add);
        List<String> first = order(node.holder().id().getPath());
        children.sort(Comparator.comparingInt((AdvancementNode c) -> {
            int i = first.indexOf(c.holder().id().getPath());
            return i < 0 ? Integer.MAX_VALUE : i;
        }).thenComparing(c -> c.holder().id().toString()));
        return children;
    }

    private static List<String> order(String parent) {
        if (parent.equals("almas/root")) {
            // Soul Hunger, then the collector (Stark 2026-12-02), then the souls in the order of the soul screen
            List<String> list = new ArrayList<>(List.of("soul_insect", "almas/colecionador"));
            for (String soul : Achievements.soulOrder()) {
                list.add("almas/" + soul);
            }
            return list;
        }
        return FIRST.getOrDefault(parent, List.of());
    }
}
