// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.ult.AtoAberta;
import static com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineOpenTimes.*;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

// The sounds of Sukuna's open Domain, all its own (tools/sounds/sukuna_aberta_sounds.py), on the clock of its scene: one
// for each moment, one for each giant blade and each tear in the sky, and two beds under the thirty seconds of cuts, the
// ruined city and the blades, which breathe with the rain that is drawn. Same times as the preview Stark heard
// (forja/sukuna-aberta-som). The cuts landing on people are the server's (ShrineOpen.cut).
final class ShrineOpenSound {
    private record Cue(double at, String name, float volume) {
    }

    private static final List<Cue> CUES = new ArrayList<>();
    // The beds come in under the first cuts of the rain.
    private static final double BEDS = CHUVA + .8;
    // Heard whole inside, gone this many blocks past the edge.
    private static final double PAST = 40;

    static {
        cue(INI, "gesto", 1);
        cue(PRETO, "preto", 1);
        cue(MAOS, "maos", 1);
        cue(PILAR, "pilares", 1);
        cue(POCA, "fecha", 1);
        cue(INCHA, "incha", 1);
        cue(BUM, "estoura", 1);
        cue(QUEDA, "queda", 1);
        cue(CAVE, "caveiras", 1);
        cue(DENTRO, "cidade", 1);
        cue(CORTE, "corte", 1);
        cue(DESL, "desliza", 1);
        cue(CHUVA, "chuva", .9f);
        cue(COME, "come", .7f);
        cue(PULO, "pouso", .9f);
        double[] first = {.95, 1.9, 2.75, 3.7};
        for (int i = 0; i < first.length; i++) {
            cue(PULO + first[i], "gigante_" + (i + 1), .75f);
        }
        int n = 0;
        for (double q : AtoAberta.giants()) {
            cue(q, "gigante_" + (n++ * 3 % 5 + 1), .7f);
        }
        n = 0;
        for (double q : AtoAberta.tears()) {
            cue(q, "ceu_" + (n++ % 3 + 1), .7f);
        }
    }

    private final ShrineOpenScene.Open o;
    // One key for what plays once, one for the two beds.
    private final Object once = new Object(), beds = new Object();
    private float near;
    // His arrow hushes the cuts while it is on (Fuga in here): 1 = heard, 0 = not.
    private double cuts = 1;
    private boolean bedsOn, cut, ended;

    ShrineOpenSound(ShrineOpenScene.Open o) {
        this.o = o;
    }

    private static void cue(double at, String name, float volume) {
        CUES.add(new Cue(at, name, volume));
    }

    // From the moment a to the moment b of the scene. here: this viewer is in the world it happens in.
    void tick(Vec3 cam, double a, double b, boolean here) {
        double past = Math.hypot(cam.x - o.center.x, cam.z - o.center.z) - RADIUS;
        near = here ? (float) (1 - ShrineOpenScene.sm(past / PAST)) : 0;
        boolean opening = o.closing() && o.closedAt < CHUVA;
        // broken before the cuts, wiped out by something else, or left behind: what is still sounding goes with it
        boolean silent = near <= 0 || opening || o.goneAt >= 0 && o.end() < FIM - .3;
        if (silent != cut) {
            cut = silent;
            if (silent) {
                SkillAudio.stop(once);
            }
        }
        boolean arrow = FugaRenderer.divina(o.caster);
        cuts = Math.clamp(cuts + (arrow ? -.15 : .1), 0, 1);
        if (!silent && !o.closing() && !arrow) {
            for (Cue c : CUES) {
                if (a < c.at && b >= c.at) {
                    play(c.name, c.volume);
                }
            }
        }
        if (!ended && !opening && o.end() >= VAZIO) {
            ended = true;
            if (!silent && o.end() < VAZIO + 1) {
                play("fim", 1);
            }
        }
        boolean on = !silent && b > BEDS && o.end() < VAZIO;
        if (on && !bedsOn) {
            SkillAudio.bed(beds, id("fundo"), () -> near * cuts * su((o.scene() - BEDS) / 4));
            SkillAudio.bed(beds, id("laminas"), () -> near * cuts * su((o.scene() - BEDS) / 2.5) * (.3 + .55 * AtoAberta.breath(o.scene())));
        } else if (!on && bedsOn) {
            SkillAudio.stop(beds);
        }
        bedsOn = on;
    }

    void stop() {
        // the last sound rings past the end of the scene by itself
        if (!ended || cut) {
            SkillAudio.stop(once);
        }
        SkillAudio.stop(beds);
        bedsOn = false;
    }

    private void play(String name, float volume) {
        SkillAudio.screen(once, id(name), volume * near, false);
    }

    private static double su(double x) {
        return ShrineOpenScene.sm(x);
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "sukuna_aberta_" + name);
    }
}
