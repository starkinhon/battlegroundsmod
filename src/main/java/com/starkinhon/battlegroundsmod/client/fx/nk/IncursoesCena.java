// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4fStack;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;
import com.starkinhon.battlegroundsmod.client.fx.FxShaders;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.universe.incursao.Capitulo;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.Input;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Plays the cutscenes of the story's incursions (universe/incursao/Incursoes) and keeps their sky while the fight lasts. The clock is the
// world's, so everyone of the group sees the same instant; each one sees his own character in front. Each scene is a Cena.
public final class IncursoesCena {
    private static ModPayloads.IncursoesState st;
    private static Cena cena;
    private static boolean camera, pediu, quebrou;
    private static double tocou = -1;

    private IncursoesCena() {
    }

    private static Cena nova(ModPayloads.IncursoesState s, ClientLevel level) {
        if (s.cap() < 0 || s.cap() >= Incursoes.TODAS.size()) {
            return null;
        }
        Capitulo c = Incursoes.TODAS.get(s.cap());
        Palco p = c.palco(s.onde(), s.giro());
        return switch (c.id) {
            case "estacao" -> new CenaEstacao(p, level, c.segundos);
            case "principe" -> new CenaPrincipe(p, level, c.segundos);
            case "chuva" -> new CenaChuva(p, level, c.segundos);
            case "nevoa" -> new CenaNevoa(p, level, c.segundos);
            case "reis" -> new CenaReis(p, level, c.segundos);
            case "floresta" -> new CenaFloresta(p, level, c.segundos);
            case "freeza" -> new CenaFreeza(p, level, c.segundos);
            case "jogo" -> new CenaJogo(p, level, c.segundos);
            case "irmao" -> new CenaSinal(p, level, c.segundos);
            case "medo" -> new CenaMedo(p, level, c.segundos);
            default -> null;
        };
    }

    // ---------------------------------------------------------------- from the server

    public static void state(ModPayloads.IncursoesState s) {
        Minecraft mc = Minecraft.getInstance();
        boolean outra = st == null || s.cap() != st.cap() || s.cena() != st.cena();
        boolean emCena = cena != null && cena.fase() == Fase.CENA;
        st = s;
        if (outra && mc.level != null) {
            solta();
            cena = nova(s, mc.level);
            tocou = -1;
            pediu = quebrou = false;
        }
        if (cena != null) {
            cena.st = s;
        }
        if (cutscene() && !camera) {
            camera = true;
            CutsceneCamera.begin("incursoes");
            com.starkinhon.battlegroundsmod.client.x1.Beira.prepara();
            if (mc.screen != null) {
                mc.setScreen(null);
            }
        } else if (!cutscene() && camera) {
            fecha();
        }
        if (emCena && (cena == null || cena.fase() != Fase.CENA)) {
            cala();
        }
    }

    // Something of the fight broke apart.
    public static void fx(ModPayloads.IncursoesFx f) {
        if (cena != null) {
            cena.estilhacos.add(new Cena.Estilhaco(f.tipo(), new Vec3(f.x(), f.y(), f.z()), f.yaw(), cena.level.getGameTime()));
        }
    }

    public static void clear() {
        st = null;
        solta();
        if (camera) {
            fecha();
        }
        tocou = -1;
    }

    private static void solta() {
        cala();
        if (cena != null) {
            cena.close();
            cena = null;
        }
    }

    private static void fecha() {
        camera = false;
        CutsceneCamera.end("incursoes");
    }

    private static boolean aqui() {
        Minecraft mc = Minecraft.getInstance();
        return cena != null && mc.player != null && mc.level == cena.level;
    }

    // An incursion is on around here, in its cutscene or its fight.
    public static boolean ocupa() {
        return aqui() && cena.fase() != Fase.NADA;
    }

    // The place's own crowd is not drawn here now (Incursoes.vazio).
    public static boolean vazio(double x, double z) {
        if (st == null || !ocupa()) {
            return false;
        }
        Capitulo c = Incursoes.TODAS.get(st.cap());
        return c.coberto() || Incursoes.vazio(c, st.onde(), x, z);
    }

    // One is on around here or has just ended: its last title is still up.
    public static boolean perto() {
        return aqui();
    }

    // This player is in the cutscene now.
    static boolean cutscene() {
        return aqui() && cena.fase() == Fase.CENA && st.gente().contains(Minecraft.getInstance().player.getUUID());
    }

    // Seconds of the scene; past its end while the fight goes on (or when it was skipped).
    private static double tempo(float partial) {
        double t = Math.max(0, (cena.level.getGameTime() + partial - st.cena()) / 20.0);
        return cena.fase() == Fase.CENA ? Math.min(t, cena.fim - .001) : Math.max(t, cena.fim);
    }

    static boolean semNuvens() {
        return aqui() && cena.fase() != Fase.NADA && cena.escuro(tempo(0)) > .1;
    }

    static FaceCutscene.Shot shot(float partial) {
        double t = tempo(partial), a = cena.tremor(t);
        Plano c = cena.plano(t);
        Vec3 p = c.p().add(Math.sin(t * .9) * .01 + treme(t, 1, 47) * a, Math.sin(t * 1.27 + 1) * .008 + treme(t, 4, 53) * a, treme(t, 7, 41) * a);
        Vec3 d = c.q().subtract(p).normalize();
        return new FaceCutscene.Shot(p, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.asin(Mth.clamp(d.y, -1, 1))));
    }

    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (cutscene()) {
            event.setFOV(cena.plano(tempo((float) event.getPartialTick())).fov());
        }
    }

    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (cutscene()) {
            Input in = event.getInput();
            in.forwardImpulse = in.leftImpulse = 0;
            in.up = in.down = in.left = in.right = in.jumping = in.shiftKeyDown = false;
        }
    }

    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (aqui() && cena.fase() != Fase.NADA) {
            cena.partial = (float) event.getPartialTick();
            float k = (float) cena.escuro(tempo(cena.partial)) * .8f;
            float[] q = cena.tom();
            event.setRed(Mth.lerp(k, event.getRed(), .33f * q[0]));
            event.setGreen(Mth.lerp(k, event.getGreen(), .35f * q[1]));
            event.setBlue(Mth.lerp(k, event.getBlue(), .41f * q[2]));
        }
    }

    // Whoever is not in the scene is not seen: the real bodies, and what happens to walk by.
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        if (agora == null && (cutscene() || aqui() && cena.fase() != Fase.NADA && cena.esconde(event.getEntity()))) {
            event.setCanceled(true);
        }
    }

    // ---------------------------------------------------------------- sound

    private static final List<Som> TOCANDO = new ArrayList<>();

    private static final class Som extends AbstractTickableSoundInstance {
        private final double corta;
        private final float cheio;
        private boolean cala;

        Som(String nome, double volume, double corta) {
            super(SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, nome)), SoundSource.PLAYERS, RandomSource.create());
            this.volume = cheio = (float) volume;
            this.corta = corta;
            attenuation = SoundInstance.Attenuation.NONE;
            relative = true;
        }

        @Override
        public void tick() {
            if (cala || corta > 0 && cena != null && tempo(0) >= corta) {
                volume -= cheio / 6;
                if (volume <= 0) {
                    stop();
                }
            }
        }
    }

    private static void cala() {
        TOCANDO.forEach(s -> s.cala = true);
        TOCANDO.clear();
    }

    public static void tick() {
        if (!aqui()) {
            if (camera) {
                fecha();
            }
            return;
        }
        long now = cena.level.getGameTime();
        cena.estilhacos.removeIf(e -> now - e.quando() > 80);
        if (!cutscene()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        double t = tempo(0);
        for (Object[] s : cena.sons()) {
            double at = ((Number) s[1]).doubleValue();
            if (tocou < at && t >= at) {
                Som som = new Som((String) s[0], ((Number) s[2]).doubleValue(), ((Number) s[3]).doubleValue());
                TOCANDO.add(som);
                mc.getSoundManager().play(som);
            }
        }
        TOCANDO.removeIf(AbstractTickableSoundInstance::isStopped);
        tocou = t;
        if (!pediu && t > .6 && mc.screen == null && mc.options.keyJump.isDown()) {
            pediu = true;
            PacketDistributor.sendToServer(new ModPayloads.IncursaoPula());
        }
    }

    // ---------------------------------------------------------------- drawing

    public static void onFog(net.neoforged.neoforge.client.event.ViewportEvent.RenderFog event) {
        if (quebrou || !aqui() || cena.fase() == Fase.NADA || event.getMode() != net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        cena.partial = (float) event.getPartialTick();
        double[] n = cena.neblina();
        if (n != null) {
            event.setNearPlaneDistance((float) n[0]);
            event.setFarPlaneDistance((float) Math.min(n[1], event.getFarPlaneDistance()));
            event.setCanceled(true);
        }
    }

    public static void onRenderLevel(RenderLevelStageEvent event) {
        boolean corpos = event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES, efeitos = event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL;
        if (!corpos && !efeitos || quebrou || !aqui() || cena.fase() == Fase.NADA) {
            return;
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double t = tempo(partial);
        Vec3 cam = event.getCamera().getPosition();
        Matrix4fStack mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        try {
            cena.cam = cam;
            cena.partial = partial;
            if (corpos) {
                MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
                if (cena.fase() == Fase.CENA) {
                    cena.pinta(t, cam, partial, buffers);
                } else {
                    cena.pintaLuta(cena.naFase(), cam, partial, buffers);
                }
                buffers.endBatch();
            } else if (efeitos && FxShaders.nkCeu != null && FxShaders.nkBloco != null && FxShaders.nkPo != null) {
                ceuDaCena(t, cam);
                if (cena.fase() == Fase.CENA) {
                    cena.efeitos(t);
                } else {
                    cena.naLuta(cena.naFase());
                }
            }
        } catch (RuntimeException e) {
            quebrou = true;
            BattlegroundsMod.LOGGER.error("Drawing the incursion {} failed; it stops drawing", cena.id, e);
        } finally {
            RenderSystem.restoreProjectionMatrix();
            mv.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(515);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            VertexBuffer.unbind();
        }
    }

    private static void ceuDaCena(double t, Vec3 cam) {
        boolean emCena = cena.fase() == Fase.CENA;
        double ab = cena.aberto(t), tem = cena.escuro(t), w = t - cena.racha(), raio = emCena && w > 0 ? Math.exp(-w * 9) : 0;
        if (!emCena && cena.fase() == Fase.LUTA) {
            double q = cena.naFase() % 11.3;
            raio = Math.max(Math.exp(-q * 9), q > .22 ? .7 * Math.exp(-(q - .22) * 9) : 0) * tem;
        }
        float[] q = cena.tom();
        if (tem > .001) {
            tinge(mx(1, .62 + .14 * q[0], tem) + raio * .25, mx(1, .62 + .14 * q[1], tem) + raio * .27, mx(1, .68 + .16 * q[2], tem) + raio * .3);
        }
        if (tem > .001 || ab > .001 || emCena && w > .3) {
            double corre = emCena ? .62 * su((w - .35) / .9) + .38 * ab : ab;
            Vec3 f = cena.furo();
            ceu(cam, f, cena.escala(), q, t, ab, corre, raio, tem * .82, su((w - 3) / 1.8));
        }
    }

    // ---------------------------------------------------------------- the screen: bars, flash and lines

    public static void renderGui(GuiGraphics g, DeltaTracker delta) {
        if (!cutscene()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        double t = tempo(delta.getGameTimeDeltaPartialTick(false));
        int w = g.guiWidth(), h = g.guiHeight(), barra = Math.round(h * .095f);
        double b = t - cena.racha(), branco = Math.max(cena.clarao(t), b > 0 ? .6 * Math.exp(-b * 9) : 0), preto = Math.max(1 - su(t / .8), su((t - cena.fim + .6) / .6));
        if (branco > .01) {
            g.fill(0, 0, w, h, (int) (Math.min(1, branco) * 255) << 24 | 0xF5F2FF);
        }
        if (preto > .01) {
            g.fill(0, 0, w, h, (int) (preto * 255) << 24);
        }
        g.fill(0, 0, w, barra, 0xFF000000);
        g.fill(0, h - barra, w, h, 0xFF000000);
        double[][] falas = cena.falas();
        for (int i = 0; i < falas.length; i++) {
            if (t < falas[i][0] || t >= falas[i][1]) {
                continue;
            }
            double k = Math.min(cl((t - falas[i][0]) / .2), cl((falas[i][1] - t) / .25));
            int a = Math.max(8, (int) (k * 255));
            float s = i == falas.length - 1 ? 2f : 1.5f;
            var linhas = mc.font.split(Component.translatable("incursao.soulsbattlegrounds." + cena.id + ".fala" + (i + 1)), (int) (w * .8 / s));
            g.pose().pushPose();
            g.pose().translate(w / 2f, h - barra - 12 - linhas.size() * 11 * s, 0);
            g.pose().scale(s, s, 1);
            int y = 0;
            for (var l : linhas) {
                int x = -mc.font.width(l) / 2;
                for (int[] o : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
                    g.drawString(mc.font, l, x + o[0], y + o[1], a << 24 | 0x0B0E14, false);
                }
                g.drawString(mc.font, l, x, y, a << 24 | cena.corFala(i), false);
                y += 11;
            }
            g.pose().popPose();
        }
        Component tecla = mc.options.keyJump.getTranslatedKeyMessage();
        Component pula = st.gente().size() > 1 ? Component.translatable("incursao.soulsbattlegrounds.pular_votos", tecla, st.votos(), st.gente().size())
                : Component.translatable("incursao.soulsbattlegrounds.pular", tecla);
        g.drawString(mc.font, pula, w - mc.font.width(pula) - 10, h - barra / 2 - 4, pediu ? 0xFF8A8F9C : 0xFFC9CEDA, false);
    }
}
