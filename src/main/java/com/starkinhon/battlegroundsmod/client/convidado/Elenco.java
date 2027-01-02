// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.convidado;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;

// The guest mod's characters as the Livro das Almas shows them (convidado/Convidados): a chapter of their own, last
// before "Suas almas". The texts come already in the game's language.
public final class Elenco {
    // slot: PowerData's (0-3 Z X C V, 7 B, 8-12 with Shift). recarga in ticks, 0 = not shown.
    public record Golpe(int slot, String nome, String desc, int recarga, ResourceLocation icone) {
    }

    // matiz and cor: hue (0-360) and saturation (0-1) of the page. pose: eleven degrees, as in livro/Boneco. fundo: the left page,
    // 272 x 296. cristal: what flies around the figure, 16 x 16 or a multiple.
    public record Personagem(String id, String nome, String desc, float matiz, float cor, float[] pose, ResourceLocation pele, boolean fino,
            ResourceLocation fundo, ResourceLocation cristal, List<Golpe> golpes) {
    }

    private static String nome = "";
    private static Supplier<List<Personagem>> gente = List::of;

    private Elenco() {
    }

    // Called once by the guest mod's client side: the chapter's name and who is in it.
    public static void entra(String capitulo, Supplier<List<Personagem>> personagens) {
        nome = capitulo;
        gente = personagens;
    }

    public static String nome() {
        return nome;
    }

    public static List<Personagem> todos() {
        return gente.get();
    }
}
