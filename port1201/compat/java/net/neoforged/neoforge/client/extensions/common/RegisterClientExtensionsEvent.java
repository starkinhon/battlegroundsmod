package net.neoforged.neoforge.client.extensions.common;

import java.lang.reflect.Field;

import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

// Port 1.20.1: no Forge a extensão de cliente do item vem do Item.initializeClient(). Aqui ela é posta direto no
// campo renderProperties do item (campo do Forge, sem ofuscação), que é o que o Forge lê.
public class RegisterClientExtensionsEvent extends Event implements IModBusEvent {
    private static Field field;

    public void registerItem(IClientItemExtensions ext, Item... items) {
        try {
            if (field == null) {
                field = Item.class.getDeclaredField("renderProperties");
                field.setAccessible(true);
            }
            for (Item item : items) {
                field.set(item, ext);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Souls port: renderProperties", e);
        }
    }
}
