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

    private static final UUID BASE_DAMAGE = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    private static final UUID BASE_SPEED = UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");

    public static UUID uuid(ResourceLocation id) {
        // os do item na mão: os UUIDs vanilla (o tooltip verde de dano/velocidade depende deles)
        if (id.equals(ItemAttributeModifiers.BASE_ATTACK_DAMAGE_ID)) {
            return BASE_DAMAGE;
        }
        if (id.equals(ItemAttributeModifiers.BASE_ATTACK_SPEED_ID)) {
            return BASE_SPEED;
        }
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
