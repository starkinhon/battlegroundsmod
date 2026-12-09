package com.starkinhon.battlegroundsmod.port;

import org.joml.Matrix3f;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

// Port 1.20.1: lado do cliente da ponte de eventos (ver EventBridge).
public final class ClientEventBridge {
    private ClientEventBridge() {
    }

    private static final IEventBus BUS = MinecraftForge.EVENT_BUS;

    public static void init(IEventBus modBus) {
        Net.clientPlayer = () -> Minecraft.getInstance().player;
        BUS.addListener(EventPriority.NORMAL, false, TickEvent.ClientTickEvent.class, e -> {
            BUS.post(e.phase == TickEvent.Phase.START ? new ClientTickEvent.Pre() : new ClientTickEvent.Post());
        });
        BUS.addListener(EventPriority.NORMAL, false, TickEvent.RenderTickEvent.class, e -> {
            DeltaTracker t = DeltaTracker.of(e.renderTickTime);
            BUS.post(e.phase == TickEvent.Phase.START ? new RenderFrameEvent.Pre(t) : new RenderFrameEvent.Post(t));
        });
        BUS.addListener(EventPriority.NORMAL, false, net.minecraftforge.client.event.RenderLevelStageEvent.class, e -> {
            RenderLevelStageEvent.Stage stage = RenderLevelStageEvent.Stage.of(e.getStage());
            if (stage != null) {
                postStage(new RenderLevelStageEvent(e, stage));
            }
        });
        BUS.addListener(EventPriority.NORMAL, false, RenderGuiOverlayEvent.Pre.class, e -> {
            if (BUS.post(new RenderGuiLayerEvent.Pre(e.getOverlay().id(), e.getGuiGraphics(), e.getPartialTick()))) {
                e.setCanceled(true);
            }
        });
        BUS.addListener(EventPriority.NORMAL, false, RenderGuiOverlayEvent.Post.class, e -> {
            BUS.post(new RenderGuiLayerEvent.Post(e.getOverlay().id(), e.getGuiGraphics(), e.getPartialTick()));
        });
        modBus.addListener(EventPriority.NORMAL, false, RegisterGuiOverlaysEvent.class, e -> modBus.post(new RegisterGuiLayersEvent(e)));
        modBus.addListener(EventPriority.LOWEST, false, FMLClientSetupEvent.class, e -> e.enqueueWork(() -> modBus.post(new RegisterClientExtensionsEvent())));
    }

    // Na 1.21 a rotação da câmera fica no modelView global (RenderSystem) durante todo o desenho do mundo, e o código do
    // mod desenha com PoseStack vazia contando com isso (e deixa coisa no bufferSource pro jogo desenhar depois). No
    // 1.20.1 o modelView global é identidade e a rotação vai na PoseStack: sem isto, o que o mod desenha ficava grudado
    // na tela (meteoro do Madara, aviso vermelho). Durante os nossos ouvintes o modelView global vira a rotação, como na
    // 1.21; o que já estava no bufferSource (do jogo) é desenhado antes, e o que o mod deixou lá, antes de voltar.
    private static void postStage(RenderLevelStageEvent event) {
        PortView.reset();
        MultiBufferSource.BufferSource buffers = mc().renderBuffers().bufferSource();
        buffers.endBatch();
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.last().pose().set(event.getModelViewMatrix());
        modelView.last().normal().set(new Matrix3f(event.getModelViewMatrix()));
        RenderSystem.applyModelViewMatrix();
        try {
            BUS.post(event);
            buffers.endBatch();
        } finally {
            modelView.popPose();
            RenderSystem.applyModelViewMatrix();
        }
    }

    static Minecraft mc() {
        return Minecraft.getInstance();
    }
}
