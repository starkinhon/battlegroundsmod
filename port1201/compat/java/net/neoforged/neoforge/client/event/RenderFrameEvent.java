package net.neoforged.neoforge.client.event;

import com.starkinhon.battlegroundsmod.port.DeltaTracker;

import net.minecraftforge.eventbus.api.Event;

// Port 1.20.1: TickEvent.RenderTickEvent.
public abstract class RenderFrameEvent extends Event {
    private final DeltaTracker partialTick;

    protected RenderFrameEvent(DeltaTracker partialTick) {
        this.partialTick = partialTick;
    }

    public DeltaTracker getPartialTick() {
        return partialTick;
    }

    public static class Pre extends RenderFrameEvent {
        public Pre(DeltaTracker t) {
            super(t);
        }
    }

    public static class Post extends RenderFrameEvent {
        public Post(DeltaTracker t) {
            super(t);
        }
    }
}
