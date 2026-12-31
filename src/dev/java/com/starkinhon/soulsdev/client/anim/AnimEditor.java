// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client.anim;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.starkinhon.battlegroundsmod.client.KeyframeAnimation;
import com.starkinhon.battlegroundsmod.client.SkillAnimations;
import com.starkinhon.soulsdev.SoulsDev;
import com.starkinhon.soulsdev.client.CameraDev;
import com.starkinhon.soulsdev.client.Teclas;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// Editor de animação dentro do jogo (Stark 2026-11-30): usa a skill, aperta F7 e o editor abre nela, com o próprio
// boneco no mundo. Gira/move as partes com o gizmo (rodinha e setinha), timeline embaixo, play, e "Usar skill" fecha,
// usa a skill de verdade com a animação nova e volta pro editor quando acaba.
//
// Só no Souls Dev: nada disso vai no jar do mod. A animação editada vale na hora pra este cliente
// (KeyframeAnimation.override) e "Salvar" grava em <pasta do jogo>/souls-anim/<skill>.json, que volta sozinho na próxima
// vez que o jogo abrir. Pra ir pro mod de verdade, o arquivo vai pra src/main/resources/assets/soulsbattlegrounds/animations.
public final class AnimEditor {
    public static final KeyMapping ABRIR = new KeyMapping("key.soulsdev.editor_animacao", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F7, "key.categories.soulsdev");

    // ---- estado do editor (a tela lê e escreve aqui)
    static String skill;
    static AnimDoc doc;
    static AnimDoc original;
    static float tempo; // em ticks
    static boolean tocando;
    static float velocidade = 1;
    static int parte = 2;
    static boolean modoMover;
    static boolean eixoLocal;
    static float camYaw, camPitch = 12, camDist = 3.4f;
    static String aviso = "";
    static long avisoAte;
    private static final List<String> DESFAZER = new ArrayList<>();
    private static KeyframeAnimation pronta;
    private static boolean mudou = true;

    // ---- "usar a skill de novo": qual tecla (e por quanto tempo) o Stark usou pra cada skill
    record Atalho(String tecla, boolean shift, boolean alt, int segurar) {
    }

    private static final Map<String, Atalho> ATALHOS = new HashMap<>();
    private static String teclaApertada;
    private static boolean shiftApertado, altApertado;
    private static long apertouEm = -1000, soltouEm = -1;
    private static long ticks;
    private static String ultimaSkillVista;
    private static long voltarEm = -1;
    private static String voltarPara;

    private AnimEditor() {
    }

    public static void registrarTeclas(RegisterKeyMappingsEvent event) {
        event.register(ABRIR);
    }

    static Path pasta() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("souls-anim");
    }

    static void avisar(String texto) {
        aviso = texto;
        avisoAte = System.currentTimeMillis() + 4000;
        SoulsDev.log("editor: " + texto);
    }

    // ------------------------------------------------------------------ abrir / carregar / salvar

    // novo: true começa do zero; false abre o rascunho salvo (souls-anim) ou, sem ele, a animação do mod.
    public static String abrir(String nome, Boolean novo) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return "entre num mundo primeiro";
        }
        if (nome == null || nome.isBlank()) {
            nome = SkillAnimations.lastSkill(mc.player.getId());
            if (nome == null) {
                return "use uma skill primeiro (ou /devc anim <skill>)";
            }
        }
        nome = nome.split("#")[0];
        if (!nome.equals(skill) || doc == null || novo != null) {
            skill = nome;
            original = lerOriginal(nome);
            AnimDoc rascunho = lerRascunho(nome);
            if (Boolean.TRUE.equals(novo)) {
                doc = AnimDoc.blank(original);
            } else if (Boolean.FALSE.equals(novo)) {
                doc = original != null ? original.copy() : AnimDoc.blank(null);
            } else if (rascunho != null) {
                doc = rascunho;
            } else {
                // Stark: "sem a animação de antes, quero fazer uma totalmente nova"
                doc = AnimDoc.blank(original);
            }
            DESFAZER.clear();
            tempo = 0;
            tocando = false;
            // câmera de 3/4 pela frente; ao voltar do "Usar skill" fica onde estava
            camYaw = mc.player.getYRot() + 150;
        }
        mudou = true;
        if (camDist <= 0.5f) {
            camDist = 3.4f;
        }
        mc.setScreen(new AnimEditorScreen());
        return "editor: " + skill + (original == null ? " (skill sem animação no mod: nova)" : "");
    }

    private static String pedido;
    private static Boolean pedidoNovo;
    private static boolean temPedido;

    // Pelo comando: abre no próximo tick (o chat ainda está fechando agora).
    public static String pedir(String nome, Boolean novo) {
        pedido = nome;
        pedidoNovo = novo;
        temPedido = true;
        return "abrindo o editor" + (nome == null ? " na última skill usada" : ": " + nome);
    }

    static AnimDoc lerOriginal(String nome) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("soulsbattlegrounds", "animations/" + nome + ".json");
        var res = Minecraft.getInstance().getResourceManager().getResource(id);
        if (res.isEmpty()) {
            return null;
        }
        try (Reader r = com.starkinhon.battlegroundsmod.pacote.Pacote.reader(res.get().open())) {
            return AnimDoc.fromJson(JsonParser.parseReader(r).getAsJsonObject(), true);
        } catch (Exception e) {
            SoulsDev.log("editor: animação do mod ilegível " + nome + ": " + e);
            return null;
        }
    }

    static AnimDoc lerRascunho(String nome) {
        Path p = pasta().resolve(nome + ".json");
        if (!Files.exists(p)) {
            return null;
        }
        try {
            return AnimDoc.parse(Files.readString(p, StandardCharsets.UTF_8));
        } catch (Exception e) {
            SoulsDev.log("editor: rascunho ilegível " + p + ": " + e);
            return null;
        }
    }

    static void salvar() {
        try {
            Files.createDirectories(pasta());
            Path p = pasta().resolve(skill + ".json");
            Files.writeString(p, doc.toJson().toString(), StandardCharsets.UTF_8);
            avisar("salvo: souls-anim/" + skill + ".json");
        } catch (Exception e) {
            avisar("não salvou: " + e.getMessage());
        }
    }

    // Tudo que já foi salvo volta a valer quando o jogo abre (as skills tocam a animação nova).
    private static void carregarSalvas() {
        Path dir = pasta();
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (var files = Files.list(dir)) {
            for (Path p : (Iterable<Path>) files::iterator) {
                String n = p.getFileName().toString();
                if (!n.endsWith(".json")) {
                    continue;
                }
                try {
                    JsonObject j = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
                    KeyframeAnimation.override(n.substring(0, n.length() - 5), KeyframeAnimation.fromJson(j));
                    SoulsDev.log("editor: animação salva carregada " + n);
                } catch (Exception e) {
                    SoulsDev.log("editor: " + n + " ilegível: " + e);
                }
            }
        } catch (Exception e) {
            SoulsDev.log("editor: não leu " + dir + ": " + e);
        }
    }

    // ------------------------------------------------------------------ edição (com desfazer)

    static void antesDeMudar() {
        DESFAZER.add(doc.toJson().toString());
        if (DESFAZER.size() > 100) {
            DESFAZER.remove(0);
        }
    }

    static void mudou() {
        mudou = true;
    }

    static void desfazer() {
        if (DESFAZER.isEmpty()) {
            avisar("nada pra desfazer");
            return;
        }
        doc = AnimDoc.parse(DESFAZER.remove(DESFAZER.size() - 1));
        mudou = true;
    }

    // Tempo mostrado: tocando anda liso entre os ticks; parado fica no tick (onde as chaves entram).
    static float segundos() {
        return tocando ? tempo / 20f : Math.round(tempo) / 20f;
    }

    // A animação do editor, pronta pro jogo (refeita só quando muda).
    static KeyframeAnimation pronta() {
        if (mudou || pronta == null) {
            pronta = KeyframeAnimation.fromJson(doc.toJson());
            KeyframeAnimation.override(skill, pronta);
            mudou = false;
        }
        return pronta;
    }

    static void fechou() {
        tocando = false;
        SkillAnimations.preview(-1, null, 0);
        CameraDev.desligar();
        if (doc != null && skill != null) {
            // a skill continua com a animação editada (não salva no disco até apertar Salvar)
            pronta();
        }
    }

    // ------------------------------------------------------------------ usar a skill com a animação nova

    static String usarSkill() {
        Atalho a = ATALHOS.get(skill);
        if (a == null) {
            return "use " + skill + " uma vez com a tecla (fora do editor) que eu aprendo qual é";
        }
        Minecraft mc = Minecraft.getInstance();
        pronta();
        mc.setScreen(null);
        if (a.shift()) {
            Teclas.apertar("shift", a.segurar() + 2);
        }
        if (a.alt()) {
            Teclas.apertar("alt", a.segurar() + 2);
        }
        Teclas.apertar(a.tecla(), a.segurar());
        voltarPara = skill;
        voltarEm = ticks + Math.max(doc.ticks(), a.segurar()) + 20;
        return "usando " + skill + " (" + (a.shift() ? "shift+" : "") + a.tecla() + ")";
    }

    // Lembra a tecla de cada skill: a última tecla apertada fora de tela até 10 ticks antes da skill começar.
    @SubscribeEvent
    public static void tecla(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null) {
            return;
        }
        int k = event.getKey();
        boolean letra = k >= GLFW.GLFW_KEY_A && k <= GLFW.GLFW_KEY_Z;
        if (!letra && !(k >= GLFW.GLFW_KEY_0 && k <= GLFW.GLFW_KEY_9)) {
            return;
        }
        String nome = letra ? String.valueOf((char) ('a' + (k - GLFW.GLFW_KEY_A))) : String.valueOf((char) ('0' + (k - GLFW.GLFW_KEY_0)));
        if (event.getAction() == GLFW.GLFW_PRESS) {
            teclaApertada = nome;
            shiftApertado = (event.getModifiers() & GLFW.GLFW_MOD_SHIFT) != 0;
            altApertado = (event.getModifiers() & GLFW.GLFW_MOD_ALT) != 0;
            apertouEm = ticks;
            soltouEm = -1;
        } else if (event.getAction() == GLFW.GLFW_RELEASE && nome.equals(teclaApertada)) {
            soltouEm = ticks;
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        ticks++;
        Minecraft mc = Minecraft.getInstance();
        while (ABRIR.consumeClick()) {
            if (mc.screen == null) {
                String r = abrir(null, null);
                if (mc.player != null && !(mc.screen instanceof AnimEditorScreen)) {
                    mc.player.displayClientMessage(Component.literal(r), true);
                }
            }
        }
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        if (temPedido && mc.screen == null) {
            temPedido = false;
            String r = abrir(pedido, pedidoNovo);
            if (!(mc.screen instanceof AnimEditorScreen)) {
                player.displayClientMessage(Component.literal(r), false);
            }
        }
        String agora = SkillAnimations.lastSkill(player.getId());
        if (agora != null && !agora.equals(ultimaSkillVista)) {
            ultimaSkillVista = agora;
            String base = agora.split("#")[0];
            if (teclaApertada != null && ticks - apertouEm <= 10 && voltarEm < 0) {
                ATALHOS.put(base, new Atalho(teclaApertada, shiftApertado, altApertado, 2));
            }
        }
        // quanto tempo segurou (skill de carregar): atualiza quando solta
        if (soltouEm > 0 && ultimaSkillVista != null && voltarEm < 0) {
            Atalho a = ATALHOS.get(ultimaSkillVista.split("#")[0]);
            if (a != null && a.tecla().equals(teclaApertada)) {
                ATALHOS.put(ultimaSkillVista.split("#")[0], new Atalho(a.tecla(), a.shift(), a.alt(), (int) Math.max(2, Math.min(400, soltouEm - apertouEm))));
            }
            soltouEm = -1;
        }
        if (voltarEm >= 0 && ticks >= voltarEm) {
            voltarEm = -1;
            if (mc.screen == null && voltarPara != null) {
                abrir(voltarPara, null);
            }
        }
    }

    @SubscribeEvent
    public static void entrou(ClientPlayerNetworkEvent.LoggingIn event) {
        carregarSalvas();
    }

    @SubscribeEvent
    public static void saiu(ClientPlayerNetworkEvent.LoggingOut event) {
        SkillAnimations.preview(-1, null, 0);
        voltarEm = -1;
    }

    // ------------------------------------------------------------------ geometria do boneco no mundo

    // Últimas matrizes da câmera (do quadro desenhado): a tela usa pra saber o que está embaixo do mouse.
    static final Matrix4f PROJ = new Matrix4f();
    static final Matrix4f VIEW = new Matrix4f();
    static Vec3 cam = Vec3.ZERO;
    static boolean temMatriz;

    // Orientação do jogador no mundo (LivingEntityRenderer: Y 180 - corpo, depois escala -1,-1,1 e 0.9375).
    static Matrix3f orientacao(LocalPlayer p, float pt) {
        float corpo = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot);
        return new Matrix3f().rotationY((180 - corpo) * Mth.DEG_TO_RAD).scale(-1, -1, 1);
    }

    // Matriz de uma parte: espaço da parte (pixels) -> mundo relativo à câmera.
    static Matrix4f matrizParte(LocalPlayer p, float pt, int b) {
        Vec3 pos = p.getPosition(pt);
        float corpo = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot);
        float[] pv = parte(b);
        float[] rv = rotacaoJogo(b);
        float[] sv = doc.sample(b, 2, segundos());
        return new Matrix4f()
                .translate((float) (pos.x - cam.x), (float) (pos.y - cam.y), (float) (pos.z - cam.z))
                .rotateY((180 - corpo) * Mth.DEG_TO_RAD)
                .scale(-0.9375f, -0.9375f, 0.9375f)
                .translate(0, -1.501f, 0)
                .scale(1 / 16f)
                .translate(pv[0], pv[1], pv[2])
                .rotateZYX(rv[2], rv[1], rv[0])
                .scale(sv[0], sv[1], sv[2]);
    }

    // Onde o pivô da parte está no modelo (pixels): pé de pé + posição do arquivo (x e y invertidos, como no jogo).
    static float[] parte(int b) {
        float[] f = doc.sample(b, 1, segundos());
        float[] p = AnimDoc.PIVO[b];
        return new float[] {p[0] - f[0], p[1] - f[1], p[2] + f[2]};
    }

    // Rotação do jogo (radianos) a partir dos números do arquivo (graus, eixos do Blockbench).
    static float[] rotacaoJogo(int b) {
        float[] f = doc.sample(b, 0, segundos());
        return new float[] {-f[0] * Mth.DEG_TO_RAD, -f[1] * Mth.DEG_TO_RAD, f[2] * Mth.DEG_TO_RAD};
    }

    static Matrix3f rotacaoParte(int b) {
        float[] r = rotacaoJogo(b);
        return new Matrix3f().rotationZYX(r[2], r[1], r[0]);
    }

    // Mundo (relativo à câmera) -> tela em pixels de GUI; null atrás da câmera.
    static float[] tela(Vector3f v) {
        Minecraft mc = Minecraft.getInstance();
        Vector4f c = new Vector4f(v.x, v.y, v.z, 1);
        VIEW.transform(c);
        PROJ.transform(c);
        if (c.w <= 1.0E-4f) {
            return null;
        }
        float w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        return new float[] {(c.x / c.w + 1) / 2 * w, (1 - c.y / c.w) / 2 * h};
    }

    // Raio do mouse (pixels de GUI): origem e direção no mundo relativo à câmera.
    static Vector3f[] raio(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        float w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        float nx = (float) (mx / w * 2 - 1), ny = (float) (1 - my / h * 2);
        Matrix4f inv = new Matrix4f(PROJ).mul(VIEW).invert();
        Vector4f a = inv.transform(new Vector4f(nx, ny, -1, 1));
        Vector4f b = inv.transform(new Vector4f(nx, ny, 1, 1));
        Vector3f o = new Vector3f(a.x / a.w, a.y / a.w, a.z / a.w);
        Vector3f d = new Vector3f(b.x / b.w, b.y / b.w, b.z / b.w).sub(o).normalize();
        return new Vector3f[] {o, d};
    }

    // ------------------------------------------------------------------ gizmo

    static final int[] COR_EIXO = {0xFFE8453C, 0xFF5BD15B, 0xFF4A8CFF};
    static int pegando = -1;   // eixo sendo arrastado (0-2) ou -1
    static int emCima = -1;    // eixo embaixo do mouse

    // Eixos do gizmo no mundo: os do boneco (X lado, Y altura, Z frente/trás do modelo) ou os da própria parte.
    static Vector3f[] eixos(LocalPlayer p, float pt) {
        Matrix3f c = orientacao(p, pt);
        Matrix3f m = eixoLocal && !modoMover ? new Matrix3f(c).mul(rotacaoParte(parte)) : c;
        Vector3f[] e = new Vector3f[3];
        for (int i = 0; i < 3; i++) {
            e[i] = m.transform(new Vector3f(i == 0 ? 1 : 0, i == 1 ? 1 : 0, i == 2 ? 1 : 0)).normalize();
        }
        return e;
    }

    static Vector3f pivo(LocalPlayer p, float pt) {
        return matrizParte(p, pt, parte).transformPosition(new Vector3f());
    }

    static float raioGizmo(Vector3f pivo) {
        return Math.max(0.25f, pivo.length() * 0.11f);
    }

    // pontos do anel do eixo i (mundo relativo à câmera)
    static Vector3f[] anel(Vector3f pivo, Vector3f eixo, float r) {
        Vector3f u = Math.abs(eixo.y) < 0.9f ? new Vector3f(0, 1, 0).cross(eixo).normalize() : new Vector3f(1, 0, 0).cross(eixo).normalize();
        Vector3f v = new Vector3f(eixo).cross(u).normalize();
        Vector3f[] pts = new Vector3f[49];
        for (int i = 0; i <= 48; i++) {
            float a = (float) (i * Math.PI * 2 / 48);
            pts[i] = new Vector3f(pivo).add(new Vector3f(u).mul(Mth.cos(a) * r)).add(new Vector3f(v).mul(Mth.sin(a) * r));
        }
        return pts;
    }

    @SubscribeEvent
    public static void desenhar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        PROJ.set(event.getProjectionMatrix());
        VIEW.set(event.getModelViewMatrix());
        cam = event.getCamera().getPosition();
        temMatriz = true;
        if (!(mc.screen instanceof AnimEditorScreen) || mc.player == null || doc == null) {
            return;
        }
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        LocalPlayer p = mc.player;
        Vector3f pv = pivo(p, pt);
        Vector3f[] e = eixos(p, pt);
        float r = raioGizmo(pv);
        Matrix4fStack mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        try {
            RenderSystem.disableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            Matrix4f id = new Matrix4f();
            for (int i = 0; i < 3; i++) {
                int cor = (i == pegando || (pegando < 0 && i == emCima)) ? 0xFFFFE04A : COR_EIXO[i];
                if (modoMover) {
                    Vector3f fim = new Vector3f(e[i]).mul(r * 1.3f).add(pv);
                    tubo(b, id, pv, fim, cor, 0.010f);
                    // ponta
                    Vector3f ponta = new Vector3f(e[i]).mul(r * 1.3f + r * 0.18f).add(pv);
                    tubo(b, id, fim, ponta, cor, 0.028f);
                } else {
                    Vector3f[] pts = anel(pv, e[i], r);
                    for (int k = 0; k < 48; k++) {
                        tubo(b, id, pts[k], pts[k + 1], cor, 0.008f);
                    }
                }
            }
            // pontinho no pivô
            tubo(b, id, new Vector3f(pv).add(0, -r * 0.04f, 0), new Vector3f(pv).add(0, r * 0.04f, 0), 0xFFFFFFFF, 0.02f);
            var mesh = b.build();
            if (mesh != null) {
                BufferUploader.drawWithShader(mesh);
            }
        } finally {
            RenderSystem.restoreProjectionMatrix();
            mv.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.enableDepthTest();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    // Segmento grosso virado pra câmera (a câmera está na origem): grossura proporcional à distância = fixa na tela.
    private static void tubo(BufferBuilder b, Matrix4f m, Vector3f a, Vector3f c, int cor, float grossura) {
        Vector3f dir = new Vector3f(c).sub(a);
        Vector3f lado = new Vector3f(dir).cross(a);
        if (lado.lengthSquared() < 1.0E-10f) {
            return;
        }
        lado.normalize().mul(grossura * a.length());
        Vector3f lado2 = new Vector3f(dir).cross(c).normalize().mul(grossura * c.length());
        b.addVertex(m, a.x - lado.x, a.y - lado.y, a.z - lado.z).setColor(cor);
        b.addVertex(m, a.x + lado.x, a.y + lado.y, a.z + lado.z).setColor(cor);
        b.addVertex(m, c.x + lado2.x, c.y + lado2.y, c.z + lado2.z).setColor(cor);
        b.addVertex(m, c.x - lado2.x, c.y - lado2.y, c.z - lado2.z).setColor(cor);
    }

    // Caixas das partes (pixels, no espaço da parte), pra clicar no boneco.
    static final float[][] CAIXA = {{-4, -8, -4, 8, 8, 8}, {-4, 0, -2, 8, 12, 4}, {-3, -2, -2, 4, 12, 4}, {-1, -2, -2, 4, 12, 4},
            {-2, 0, -2, 4, 12, 4}, {-2, 0, -2, 4, 12, 4}};

    // Parte embaixo do mouse, ou -1.
    static int parteNoMouse(double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        if (!temMatriz || mc.player == null) {
            return -1;
        }
        Vector3f[] r = raio(mx, my);
        float pt = mc.getTimer().getGameTimeDeltaPartialTick(false);
        int melhor = -1;
        float perto = Float.MAX_VALUE;
        for (int b = 0; b < AnimDoc.BONES.length; b++) {
            Matrix4f inv = matrizParte(mc.player, pt, b).invert();
            Vector3f o = inv.transformPosition(new Vector3f(r[0]));
            Vector3f d = inv.transformDirection(new Vector3f(r[1]));
            float t = caixa(o, d, CAIXA[b]);
            if (t >= 0) {
                // compara pela distância no mundo
                Vector3f hit = new Vector3f(d).mul(t).add(o);
                Vector3f w = matrizParte(mc.player, pt, b).transformPosition(hit);
                float dist = w.distance(r[0]);
                if (dist < perto) {
                    perto = dist;
                    melhor = b;
                }
            }
        }
        return melhor;
    }

    private static float caixa(Vector3f o, Vector3f d, float[] c) {
        float tmin = -Float.MAX_VALUE, tmax = Float.MAX_VALUE;
        float[] oo = {o.x, o.y, o.z}, dd = {d.x, d.y, d.z};
        for (int i = 0; i < 3; i++) {
            float lo = c[i], hi = c[i] + c[i + 3];
            if (Math.abs(dd[i]) < 1.0E-8f) {
                if (oo[i] < lo || oo[i] > hi) {
                    return -1;
                }
                continue;
            }
            float t1 = (lo - oo[i]) / dd[i], t2 = (hi - oo[i]) / dd[i];
            tmin = Math.max(tmin, Math.min(t1, t2));
            tmax = Math.min(tmax, Math.max(t1, t2));
        }
        return tmax >= Math.max(0, tmin) ? Math.max(0, tmin) : -1;
    }
}
