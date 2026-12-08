package net.neoforged.neoforge.client.event;

import net.minecraftforge.eventbus.api.Event;

// Port 1.20.1: TickEvent.ClientTickEvent (fase START/END) virou ClientTickEvent.Pre/Post na NeoForge.
public abstract class ClientTickEvent extends Event {
    public static class Pre extends ClientTickEvent {
    }

    public static class Post extends ClientTickEvent {
    }
}
