// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.skill;

import java.util.List;

// Bills' Destruction Bop (bills.destruction_bop.json): he appears in front of the target and freezes them, flicks them
// up into the air with one finger, vanishes and comes back behind them up there. In a close shot his hand slowly
// reaches their shoulder, then the camera cuts and the slap sends them diagonally down and forward into the ground.
// The target is stunned and sealed the whole time, just taking it.
// Sound and vfx momentos: "uso" (start), "sumir" / "aparecer" (each time he vanishes and comes back), "parar" (the
// target freezes), "peteleco" (the flick), "subir" (the target flying up), "aproximar" (the close shot of the hand
// starts), "tapa" (the slap), "chao" (the target hits the ground), "pousar" (he is back on the ground).
public record DestructionBopSpec(String skill, String nome, Alvo alvo, Tempo tempo, Peteleco peteleco, Tapa tapa, Chao chao,
        Rastro rastro, Cutscene cutscene, List<Som> sons) {

    // alcance: how far he can pick a target. distancia: how far in front of them he appears.
    public record Alvo(double alcance, double distancia) {
    }

    // From the moment he appears: pararTicks frozen before the flick, subirTicks flying up, pairarTicks hanging up there
    // (he vanishes at the start of it and comes back aparecerDepoisTicks later; the last aproximarTicks are the close
    // shot of his hand reaching the shoulder), descidaTicks falling, depoisTapaTicks he stays up in the air after the
    // slap before landing.
    public record Tempo(int pararTicks, int subirTicks, int pairarTicks, int aparecerDepoisTicks, int aproximarTicks, int descidaTicks,
            int depoisTapaTicks) {
    }

    // altura: how many blocks the flick sends the target up (less if there's a ceiling).
    public record Peteleco(float dano, double altura) {
    }

    // Where he comes back for the slap: atras blocks behind the target (seen from where he was) and acima blocks above.
    // The slap throws them diagonally: down to the ground and frente blocks forward, away from him.
    public record Tapa(float dano, double atras, double acima, double frente) {
    }

    // The fall: dano on landing, presoTicks stuck in the hole, the hole itself and poeira dust specks.
    public record Chao(float dano, int presoTicks, boolean quebrarBlocos, double raioCratera, double profundidadeCratera, int poeira,
            String corOnda, double velocidadeOnda) {
    }

    // densidade: wind streaks per tick around the target while it flies up and falls.
    public record Rastro(boolean ativa, int densidade, String cor, String cor2) {
    }

    // Only the two fighters see it. depoisTicks: after the landing before the camera goes back over voltarTicks.
    public record Cutscene(boolean ativa, int depoisTicks, int voltarTicks, boolean barrasPretas, boolean intangivel) {
    }

    public static final String SKILL = "bills.destruction_bop";
    // The body animations (animations/*.json, made with tools/poses/divinas on these same ticks): showing up in front of
    // the target, the move from the moment it freezes, and the target's own until it is out of the hole.
    public static final String ANIM_TELL = "bills.bop_surge";
    public static final String ANIM = "bills.bop";
    public static final String ANIM_VICTIM = "bills.bop_alvo";

    public static DestructionBopSpec get(boolean awakened) {
        return SkillSpecs.get(SKILL, DestructionBopSpec.class, awakened);
    }

    // Ticks from the moment he appears.
    public int flickTick() {
        return Math.max(1, tempo.pararTicks());
    }

    public int topTick() {
        return flickTick() + Math.max(1, tempo.subirTicks());
    }

    public int slapTick() {
        return topTick() + Math.max(1, tempo.pairarTicks());
    }

    public int vanishTick() {
        return topTick();
    }

    public int appearTick() {
        return Math.min(slapTick() - 1, vanishTick() + Math.max(1, tempo.aparecerDepoisTicks()));
    }

    // When the close shot of his hand starts.
    public int closeTick() {
        return Math.max(appearTick(), slapTick() - Math.max(1, tempo.aproximarTicks()));
    }

    public int groundTick() {
        return slapTick() + Math.max(1, tempo.descidaTicks());
    }

    public int landTick() {
        return Math.max(groundTick(), slapTick() + Math.max(0, tempo.depoisTapaTicks()));
    }
}
