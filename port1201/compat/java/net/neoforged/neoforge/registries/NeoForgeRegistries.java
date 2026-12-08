package net.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.attachment.AttachmentType;

// Port 1.20.1: as chaves de registro da NeoForge que o mod usa.
public final class NeoForgeRegistries {
    public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = ResourceKey.createRegistryKey(
            new ResourceLocation("neoforge", "attachment_types"));

    public static final class Keys {
        public static final ResourceKey<Registry<com.mojang.serialization.Codec<? extends net.minecraftforge.common.loot.IGlobalLootModifier>>> GLOBAL_LOOT_MODIFIER_SERIALIZERS = net.minecraftforge.registries.ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS;
        public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = NeoForgeRegistries.ATTACHMENT_TYPES;
    }

    private NeoForgeRegistries() {
    }
}
