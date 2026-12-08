package com.starkinhon.battlegroundsmod.port;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Tier;

// Port 1.20.1: os modificadores de atributo de um item (componente da 1.21). Guardados por item (Props) e aplicados
// no ItemAttributeModifierEvent do Forge (EventBridge).
public final class ItemAttributeModifiers {
    public static final ResourceLocation BASE_ATTACK_DAMAGE_ID = new ResourceLocation("base_attack_damage");
    public static final ResourceLocation BASE_ATTACK_SPEED_ID = new ResourceLocation("base_attack_speed");
    public static final ItemAttributeModifiers EMPTY = new ItemAttributeModifiers(List.of());

    public record Entry(Attribute attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
    }

    final List<Entry> entries;

    private ItemAttributeModifiers(List<Entry> entries) {
        this.entries = entries;
    }

    public static Builder builder() {
        return new Builder();
    }

    // SwordItem.createAttributes(tier, dano, velocidade) da 1.21.
    public static ItemAttributeModifiers sword(Tier tier, int damage, float speed) {
        return builder()
                .add(Attributes.ATTACK_DAMAGE, Mods.of(BASE_ATTACK_DAMAGE_ID, damage + tier.getAttackDamageBonus(), AttributeModifier.Operation.ADDITION),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, Mods.of(BASE_ATTACK_SPEED_ID, speed, AttributeModifier.Operation.ADDITION), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    public static final class Builder {
        private final List<Entry> entries = new ArrayList<>();

        public Builder add(Attribute attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
            entries.add(new Entry(attribute, modifier, slot));
            return this;
        }

        public ItemAttributeModifiers build() {
            return new ItemAttributeModifiers(List.copyOf(entries));
        }
    }
}
