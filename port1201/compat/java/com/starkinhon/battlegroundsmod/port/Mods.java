package com.starkinhon.battlegroundsmod.port;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

// Port 1.20.1: modificadores de atributo da 1.21 têm id ResourceLocation; no 1.20.1 é UUID + nome.
// O UUID sai do id (sempre o mesmo pro mesmo id), então tirar/checar pelo id continua funcionando.
public final class Mods {
    private Mods() {
    }

    public static UUID uuid(ResourceLocation id) {
        return UUID.nameUUIDFromBytes(("souls:" + id).getBytes(StandardCharsets.UTF_8));
    }

    public static UUID uuid(UUID id) {
        return id;
    }

    public static AttributeModifier of(ResourceLocation id, double amount, AttributeModifier.Operation op) {
        return new AttributeModifier(uuid(id), id.toString(), amount, op);
    }

    public static void remove(AttributeInstance inst, ResourceLocation id) {
        inst.removeModifier(uuid(id));
    }

    public static void remove(AttributeInstance inst, AttributeModifier mod) {
        inst.removeModifier(mod);
    }

    public static boolean has(AttributeInstance inst, ResourceLocation id) {
        return inst.getModifier(uuid(id)) != null;
    }

    public static boolean has(AttributeInstance inst, AttributeModifier mod) {
        return inst.hasModifier(mod);
    }

    public static AttributeModifier get(AttributeInstance inst, ResourceLocation id) {
        return inst.getModifier(uuid(id));
    }

    // 1.21 addOrUpdateTransientModifier / addOrReplacePermanentModifier
    public static void putTransient(AttributeInstance inst, AttributeModifier mod) {
        inst.removeModifier(mod.getId());
        inst.addTransientModifier(mod);
    }

    public static void putPermanent(AttributeInstance inst, AttributeModifier mod) {
        inst.removeModifier(mod.getId());
        inst.addPermanentModifier(mod);
    }
}
