package net.neoforged.neoforge.common;

import java.util.function.Supplier;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;

// Port 1.20.1: o DeferredSpawnEggItem da NeoForge é o ForgeSpawnEggItem do Forge.
public class DeferredSpawnEggItem extends ForgeSpawnEggItem {
    public DeferredSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Item.Properties props) {
        super(type, backgroundColor, highlightColor, props);
    }
}
