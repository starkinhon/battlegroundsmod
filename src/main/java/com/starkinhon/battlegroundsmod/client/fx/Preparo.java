// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.jw.JwWarm;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.progress.ProgressMeter;
import net.neoforged.fml.loading.progress.StartupNotificationManager;

// The loading screen stays until every attack's shader is built, and says how far it is. The first fight after an update used to
// stop for up to a second per attack while the card built them (Stark 2026-12-31, who chose the longer loading). The card keeps
// what it built, so it only waits when the shaders, the card or its driver are not the ones of last time.
public final class Preparo implements PreparableReloadListener {
    private static final long POR_QUADRO = 30_000_000L, LIMITE = 180_000_000_000L;

    private static CompletableFuture<Void> espera;
    private static ProgressMeter barra;
    private static String marca;
    private static long desde;
    private static int total;

    @Override
    public CompletableFuture<Void> reload(PreparationBarrier barreira, ResourceManager rm, ProfilerFiller a, ProfilerFiller b, Executor fundo, Executor jogo) {
        return barreira.wait(Unit.INSTANCE).thenComposeAsync(u -> comeca(), jogo);
    }

    @Override
    public String getName() {
        return "Souls shaders";
    }

    // After UltCena.reload, which asks for all of them.
    private static CompletableFuture<Void> comeca() {
        if (espera != null) {
            solta();
        }
        if (Warm.faltam() == 0) {
            // low quality or a shader pack: the attacks don't use them
            return CompletableFuture.completedFuture(null);
        }
        espera = new CompletableFuture<>();
        desde = System.nanoTime();
        marca = null;
        return espera;
    }

    // Each frame, also with the loading screen up.
    public static void quadro() {
        if (espera == null) {
            return;
        }
        try {
            passo();
        } catch (RuntimeException | LinkageError e) {
            // the game must open whatever happens here
            BattlegroundsMod.LOGGER.error("The attacks' shaders were not all made ready", e);
            solta();
        }
    }

    private static void passo() {
        if (marca == null) {
            if (!JwWarm.pedidos()) {
                return;
            }
            String placa = String.valueOf(GL11.glGetString(GL11.GL_RENDERER));
            marca = Forno.marca() + " " + placa + " " + GL11.glGetString(GL11.GL_VERSION);
            // (without a card, as in the tests, each one takes half a second and the attacks are slow anyway)
            if (marca.equals(ultima()) || placa.startsWith("llvmpipe")) {
                solta();
                return;
            }
            total = Warm.faltam();
            barra = StartupNotificationManager.addProgressBar(texto(0), total);
            BattlegroundsMod.LOGGER.info("The loading screen waits for {} steps of the attacks' shaders", total);
        }
        Warm.adianta(POR_QUADRO);
        int feitos = Math.max(0, total - Warm.faltam());
        barra.setAbsolute(feitos);
        barra.label(texto(feitos));
        if (Warm.faltam() == 0) {
            BattlegroundsMod.LOGGER.info("The attacks' shaders are all ready after {} ms", (System.nanoTime() - desde) / 1_000_000);
            guarda();
            solta();
        } else if (System.nanoTime() - desde > LIMITE) {
            BattlegroundsMod.LOGGER.warn("The attacks' shaders take too long: {} are left for later", Warm.faltam());
            // once is enough: the next start goes on as before
            guarda();
            solta();
        }
    }

    private static String texto(int feitos) {
        return I18n.get("loading.soulsbattlegrounds.efeitos") + " " + feitos + "/" + total;
    }

    private static void solta() {
        if (barra != null) {
            barra.complete();
            barra = null;
        }
        CompletableFuture<Void> e = espera;
        espera = null;
        e.complete(null);
    }

    // ---------- what was built last time ----------

    private static Path arquivo() {
        return FMLPaths.GAMEDIR.get().resolve(".cache").resolve("souls_efeitos.txt");
    }

    private static String ultima() {
        try {
            return Files.exists(arquivo()) ? Files.readString(arquivo()) : "";
        } catch (IOException e) {
            return "";
        }
    }

    private static void guarda() {
        try {
            Files.createDirectories(arquivo().getParent());
            Files.writeString(arquivo(), marca);
        } catch (IOException e) {
            BattlegroundsMod.LOGGER.warn("The next start will wait for the shaders again", e);
        }
    }
}
