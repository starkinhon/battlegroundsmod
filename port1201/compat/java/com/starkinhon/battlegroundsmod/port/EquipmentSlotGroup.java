package com.starkinhon.battlegroundsmod.port;

import net.minecraft.world.entity.EquipmentSlot;

// Port 1.20.1: EquipmentSlotGroup da 1.21.
public enum EquipmentSlotGroup {
    ANY, MAINHAND, OFFHAND, HAND, FEET, LEGS, CHEST, HEAD, ARMOR, BODY;

    public boolean test(EquipmentSlot slot) {
        return switch (this) {
            case ANY -> true;
            case MAINHAND -> slot == EquipmentSlot.MAINHAND;
            case OFFHAND -> slot == EquipmentSlot.OFFHAND;
            case HAND -> slot.getType() == EquipmentSlot.Type.HAND;
            case FEET -> slot == EquipmentSlot.FEET;
            case LEGS -> slot == EquipmentSlot.LEGS;
            case CHEST, BODY -> slot == EquipmentSlot.CHEST;
            case HEAD -> slot == EquipmentSlot.HEAD;
            case ARMOR -> slot.getType() == EquipmentSlot.Type.ARMOR;
        };
    }
}
