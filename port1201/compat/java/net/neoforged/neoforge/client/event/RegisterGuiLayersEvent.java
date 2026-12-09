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

    private static final com.mojang.blaze3d.shaders.BlendMode GUI_BLEND = new com.mojang.blaze3d.shaders.BlendMode(770, 771, 32774);

    private static IGuiOverlay wrap(LayeredDraw.Layer layer) {
        // A GUI do 1.20.1 conta com o blend ligado e com o BlendMode.lastApplied igual ao dos shaders da GUI
        // (srcalpha, 1-srcalpha). A vinheta do vanilla põe o blend dela e só depois aplica o shader: se o lastApplied
        // ficou opaco, o shader reaplica o blend padrão por cima e a vinheta sai preta (tela preta nos passes de tela).
        return (gui, graphics, partialTick, width, height) -> {
            layer.render(graphics, DeltaTracker.of(partialTick));
            GUI_BLEND.apply();
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        };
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
