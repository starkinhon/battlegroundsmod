package net.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;

// Port 1.20.1: o ItemEntityPickupEvent.Post da NeoForge, postado pelo port.EventBridge a partir do
// PlayerEvent.ItemPickupEvent do Forge (que também vem depois de pegar).
public abstract class ItemEntityPickupEvent extends Event {
    private final Player player;
    private final ItemEntity item;

    protected ItemEntityPickupEvent(Player player, ItemEntity item) {
        this.player = player;
        this.item = item;
    }

    public Player getPlayer() {
        return player;
    }

    public ItemEntity getItemEntity() {
        return item;
    }

    public static class Post extends ItemEntityPickupEvent {
        private final ItemStack original;

        public Post(Player player, ItemEntity item, ItemStack original) {
            super(player, item);
            this.original = original;
        }

        public ItemStack getOriginalStack() {
            return original;
        }

        public ItemStack getCurrentStack() {
            return getItemEntity().getItem();
        }
    }
}
