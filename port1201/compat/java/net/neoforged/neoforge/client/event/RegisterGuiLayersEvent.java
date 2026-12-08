package net.neoforged.neoforge.client.event;

import com.starkinhon.battlegroundsmod.port.DeltaTracker;
import com.starkinhon.battlegroundsmod.port.LayeredDraw;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

// Port 1.20.1: RegisterGuiOverlaysEvent do Forge. As camadas (GuiGraphics, DeltaTracker) viram IGuiOverlay.
public class RegisterGuiLayersEvent extends Event implements IModBusEvent {
    private final RegisterGuiOverlaysEvent forge;

    public RegisterGuiLayersEvent(RegisterGuiOverlaysEvent forge) {
        this.forge = forge;
    }

    private static IGuiOverlay wrap(LayeredDraw.Layer layer) {
        return (gui, graphics, partialTick, width, height) -> layer.render(graphics, DeltaTracker.of(partialTick));
    }

    public void registerAboveAll(ResourceLocation id, LayeredDraw.Layer layer) {
        forge.registerAboveAll(id.getPath(), wrap(layer));
    }

    public void registerBelowAll(ResourceLocation id, LayeredDraw.Layer layer) {
        forge.registerBelowAll(id.getPath(), wrap(layer));
    }

    public void registerAbove(ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
        VanillaGuiOverlay v = vanilla(other);
        if (v != null) {
            forge.registerAbove(v.id(), id.getPath(), wrap(layer));
        } else {
            forge.registerAboveAll(id.getPath(), wrap(layer));
        }
    }

    public void registerBelow(ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
        VanillaGuiOverlay v = vanilla(other);
        if (v != null) {
            forge.registerBelow(v.id(), id.getPath(), wrap(layer));
        } else {
            forge.registerBelowAll(id.getPath(), wrap(layer));
        }
    }

    private static VanillaGuiOverlay vanilla(ResourceLocation id) {
        for (VanillaGuiOverlay v : VanillaGuiOverlay.values()) {
            if (v.id().equals(id)) {
                return v;
            }
        }
        return null;
    }
}
