package net.neoforged.neoforge.client.event;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.port.DeltaTracker;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraftforge.eventbus.api.Event;

// Port 1.20.1: a cara da NeoForge 1.21 em cima do RenderLevelStageEvent do Forge (a ponte dispara este a cada
// estágio). Diferenças tratadas aqui:
// - getModelViewMatrix(): na 1.21 é a rotação da câmera. No Forge 1.20.1 ela está na PoseStack do estágio, menos no
//   AFTER_LEVEL, que entrega a PoseStack de PROJEÇÃO (lição do addon JJC): ali vem da rotação de vista do quadro.
// - getPoseStack(): na 1.21 começa vazia (identidade), a câmera vai no modelView. Aqui é uma PoseStack nova e vazia,
//   pra o código que multiplica modelView * pose continuar certo.
// - getPartialTick(): DeltaTracker.
public class RenderLevelStageEvent extends Event {
    private final net.minecraftforge.client.event.RenderLevelStageEvent forge;
    private final Stage stage;
    private final Matrix4f modelView;
    private final PoseStack poseStack = new PoseStack();
    private final DeltaTracker partialTick;

    public RenderLevelStageEvent(net.minecraftforge.client.event.RenderLevelStageEvent forge, Stage stage) {
        this.forge = forge;
        this.stage = stage;
        if (forge.getStage() == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            this.modelView = new Matrix4f(new Matrix3f(RenderSystem.getInverseViewRotationMatrix()).invert());
        } else {
            this.modelView = new Matrix4f(forge.getPoseStack().last().pose());
        }
        this.partialTick = DeltaTracker.of(forge.getPartialTick());
    }

    public Stage getStage() {
        return stage;
    }

    public LevelRenderer getLevelRenderer() {
        return forge.getLevelRenderer();
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public Matrix4f getModelViewMatrix() {
        return modelView;
    }

    public Matrix4f getProjectionMatrix() {
        return forge.getProjectionMatrix();
    }

    public int getRenderTick() {
        return forge.getRenderTick();
    }

    public DeltaTracker getPartialTick() {
        return partialTick;
    }

    public Camera getCamera() {
        return forge.getCamera();
    }

    public Frustum getFrustum() {
        return forge.getFrustum();
    }

    public static final class Stage {
        public static final Stage AFTER_SKY = new Stage("after_sky");
        public static final Stage AFTER_SOLID_BLOCKS = new Stage("after_solid_blocks");
        public static final Stage AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS = new Stage("after_cutout_mipped_blocks");
        public static final Stage AFTER_CUTOUT_BLOCKS = new Stage("after_cutout_blocks");
        public static final Stage AFTER_ENTITIES = new Stage("after_entities");
        public static final Stage AFTER_BLOCK_ENTITIES = new Stage("after_block_entities");
        public static final Stage AFTER_TRANSLUCENT_BLOCKS = new Stage("after_translucent_blocks");
        public static final Stage AFTER_TRIPWIRE_BLOCKS = new Stage("after_tripwire_blocks");
        public static final Stage AFTER_PARTICLES = new Stage("after_particles");
        public static final Stage AFTER_WEATHER = new Stage("after_weather");
        public static final Stage AFTER_LEVEL = new Stage("after_level");

        private final String name;

        private Stage(String name) {
            this.name = name;
        }

        public static Stage of(net.minecraftforge.client.event.RenderLevelStageEvent.Stage s) {
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_SKY) return AFTER_SKY;
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS) return AFTER_SOLID_BLOCKS;
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS) return AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS;
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) return AFTER_CUTOUT_BLOCKS;
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_ENTITIES) return AFTER_ENTITIES;
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return AFTER_BLOCK_ENTITIES;
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return AFTER_TRANSLUCENT_BLOCKS;
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS) return AFTER_TRIPWIRE_BLOCKS;
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES) return AFTER_PARTICLES;
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_WEATHER) return AFTER_WEATHER;
            if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL) return AFTER_LEVEL;
            return null;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
