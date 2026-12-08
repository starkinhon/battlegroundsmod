package net.neoforged.neoforge.client.event;

import com.starkinhon.battlegroundsmod.port.DeltaTracker;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

// Port 1.20.1: RenderGuiOverlayEvent do Forge (o nome da camada é o id do overlay).
public abstract class RenderGuiLayerEvent extends Event {
    private final ResourceLocation name;
    private final GuiGraphics guiGraphics;
    private final DeltaTracker partialTick;

    protected RenderGuiLayerEvent(ResourceLocation name, GuiGraphics guiGraphics, float partialTick) {
        this.name = name;
        this.guiGraphics = guiGraphics;
        this.partialTick = DeltaTracker.of(partialTick);
    }

    public ResourceLocation getName() {
        return name;
    }

    public GuiGraphics getGuiGraphics() {
        return guiGraphics;
    }

    public DeltaTracker getPartialTick() {
        return partialTick;
    }

    @Cancelable
    public static class Pre extends RenderGuiLayerEvent {
        public Pre(ResourceLocation n, GuiGraphics g, float t) {
            super(n, g, t);
        }
    }

    public static class Post extends RenderGuiLayerEvent {
        public Post(ResourceLocation n, GuiGraphics g, float t) {
            super(n, g, t);
        }
    }
}
