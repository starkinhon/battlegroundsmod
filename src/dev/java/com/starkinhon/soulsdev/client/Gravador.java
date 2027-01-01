// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;
import com.starkinhon.soulsdev.SoulsDev;

import net.minecraft.client.Minecraft;

import net.minecraft.client.Screenshot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

// Prints e gravação quadro a quadro, de dentro do jogo (sem gravador do Windows nem ffmpeg no PC). Cada quadro vira um
// PNG; o vídeo se monta depois com ffmpeg (na nuvem):
// ffmpeg -framerate 30 -pattern_type glob -i 'f*.png' -pix_fmt yuv420p video.mp4
//
// Pasta: -Dsoulsdev.shots=... (gradle -Pshots=...), senão S:/Souls/Claude/_claude_shots se existir (padrão do Stark:
// nunca no C:), senão <pasta do jogo>/soulsdev_shots.
public final class Gravador {
    private static final int MAX_NA_FILA = 24;
    private static final ExecutorService DISCO = Executors.newFixedThreadPool(3, r -> {
        Thread t = new Thread(r, "soulsdev-gravador");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicInteger NA_FILA = new AtomicInteger();

    private static Path pasta;
    private static int cada = 1;
    private static int quadro;
    private static int salvos;
    private static int pulados;
    private static long tick;
    private static double passo;
    private static double proximo;
    // Gravando em vídeo: logo depois de cada quadro, o mesmo momento sem a mistura dos efeitos (a00000.png ao lado do v00000.png).
    private static boolean par;
    private static int doPar = -1;
    private static Path foto, fotoSem;

    private Gravador() {
    }

    public static Path raiz() {
        String prop = System.getProperty("soulsdev.shots");
        if (prop != null && !prop.isBlank()) {
            return Path.of(prop);
        }
        Path stark = Path.of("S:/Souls/Claude/_claude_shots");
        if (Files.isDirectory(stark)) {
            return stark;
        }
        return Minecraft.getInstance().gameDirectory.toPath().resolve("soulsdev_shots");
    }

    // The second picture of a pair is of the very same moment: the game's clock waits for it (RelogioParMixin).
    public static boolean parado() {
        return doPar >= 0 || fotoSem != null;
    }

    public static boolean gravando() {
        return pasta != null;
    }

    public static Path print(String nome) {
        Path arquivo = raiz().resolve(nome.endsWith(".png") ? nome : nome + ".png");
        if (par) {
            foto = arquivo;
        } else {
            salvar(arquivo, true);
        }
        SoulsDev.log("print " + arquivo + " tick=" + tick + " fps=" + Minecraft.getInstance().getFps() + (Minecraft.getInstance().player == null ? "" : " olhar=" + (int) Minecraft.getInstance().player.getYRot() + " " + (int) Minecraft.getInstance().player.getXRot()));
        if (Minecraft.getInstance().level != null) {
            int n = 0;
            for (var e : Minecraft.getInstance().level.entitiesForRendering()) {
                if (e instanceof com.starkinhon.battlegroundsmod.power.powers.jinwoo.SombraEntity x && n++ < 6) {
                    SoulsDev.log("cliente " + x.kind() + " id=" + x.getId() + " pos=" + x.position() + " idade=" + x.tickCount + " removida=" + x.isRemoved() + " ticando="
                            + Minecraft.getInstance().level.shouldTickDeath(x) + " chunk=" + Minecraft.getInstance().level.hasChunk(x.chunkPosition().x, x.chunkPosition().z));
                }
            }
        }
        return arquivo;
    }

    public static Path gravar(String nome, int cadaQuadros) {
        parar();
        pasta = raiz().resolve(nome);
        cada = Math.max(1, cadaQuadros);
        quadro = 0;
        salvos = 0;
        pulados = 0;
        passo = 0;
        SoulsDev.log("gravar inicio " + pasta + " cada=" + cada + " tick=" + tick);
        return pasta;
    }

    // One picture every 1/fps second of GAME time, for making a video on a slow machine: lower /tick rate until the
    // game draws more than fps pictures for each 20 ticks. The number in the file name is the place in the video.
    public static Path gravarVideo(String nome, int fps) {
        Path p = gravar(nome, 1);
        passo = 20.0 / fps;
        proximo = 0;
        return p;
    }

    // só a luz de um no outro (etapa 4) sai e entra; sem isto, a mistura inteira
    public static boolean parLuz;

    private static void com_(boolean liga) {
        if (parLuz) {
            com.starkinhon.battlegroundsmod.client.fx.ult.Luzes.liga = liga;
        } else {
            UltCena.mistura = liga;
        }
    }

    public static String par(boolean liga) {
        par = liga;
        return liga ? "cada quadro sai duas vezes: v = com a mistura, a = sem" : "um quadro só";
    }

    public static String parar() {
        doPar = -1;
        com_(true);
        if (pasta == null) {
            return "não estava gravando";
        }
        String r = "gravar fim " + pasta + ": " + salvos + " quadros salvos, " + pulados + " pulados (disco lento) tick=" + tick;
        pasta = null;
        SoulsDev.log(r);
        return r;
    }

    private static boolean salvar(Path arquivo, boolean sempre) {
        if (!sempre && NA_FILA.get() >= MAX_NA_FILA) {
            pulados++;
            return false;
        }
        NativeImage imagem = Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget());
        NA_FILA.incrementAndGet();
        DISCO.execute(() -> {
            try {
                File pai = arquivo.getParent().toFile();
                pai.mkdirs();
                imagem.writeToFile(arquivo);
            } catch (Exception e) {
                SoulsDev.LOGGER.warn("[soulsdev] não salvou {}", arquivo, e);
            } finally {
                imagem.close();
                NA_FILA.decrementAndGet();
            }
        });
        return true;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        tick++;
    }

    // Depois do quadro inteiro (mundo + HUD) e antes de ir pra tela.
    @SubscribeEvent
    public static void quadro(RenderFrameEvent.Post event) {
        if (fotoSem != null) {
            salvar(fotoSem, true);
            fotoSem = null;
            com_(true);
            return;
        }
        if (foto != null && doPar < 0) {
            salvar(foto.resolveSibling("v" + foto.getFileName()), true);
            fotoSem = foto.resolveSibling("a" + foto.getFileName());
            foto = null;
            com_(false);
            return;
        }
        if (pasta == null || Minecraft.getInstance().level == null) {
            return;
        }
        if (doPar >= 0) {
            salvar(pasta.resolve(String.format("a%05d.png", doPar)), true);
            doPar = -1;
            com_(true);
            return;
        }
        if (passo > 0) {
            double agora = tick + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            if (proximo == 0) {
                proximo = agora;
            }
            if (agora < proximo) {
                return;
            }
            int n = quadro;
            while (proximo <= agora) {
                proximo += passo;
                quadro++;
            }
            if (salvar(pasta.resolve(String.format("v%05d.png", n)), false)) {
                salvos++;
                if (par) {
                    doPar = n;
                    com_(false);
                }
            }
            return;
        }
        if (quadro++ % cada != 0) {
            return;
        }
        // Nome com o número do quadro e o tick do cliente, pra alinhar com o roteiro e o latest.log.
        if (salvar(pasta.resolve(String.format("f%05d_t%06d.png", salvos, tick)), false)) {
            salvos++;
        }
    }
}
