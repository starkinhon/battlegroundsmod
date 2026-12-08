package com.starkinhon.battlegroundsmod.port;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

import com.mojang.serialization.Dynamic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

// Port 1.20.1: os dados por entidade da NeoForge (attachments). Ficam na memória por entidade; os que têm codec vão pro
// NBT persistente da entidade quando ela é salva (port.mixin.EntitySaveMixin e eventos do jogador) e voltam de lá na
// primeira leitura. O código da main chama entity.getData(X); o convert.py troca por Att.get(entity, X).
public final class Att {
    private static final String ROOT = "soulsbattlegrounds_att";
    private static final Map<Entity, Map<AttachmentType<?>, Object>> DATA = new WeakHashMap<>();
    private static final Map<String, AttachmentType<?>> TYPES = new HashMap<>();

    private Att() {
    }

    // DeferredRegister.register(...) dos ATTACHMENT_TYPES cai aqui.
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static DeferredHolder<AttachmentType<?>, ? extends AttachmentType<?>> holder(String namespace, String name,
            Supplier<AttachmentType<?>> factory) {
        AttachmentType<?> type = factory.get();
        type.name = name;
        TYPES.put(name, type);
        return (DeferredHolder) DeferredHolder.direct(new ResourceLocation(namespace, name), () -> type);
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerEvent.SaveToFile.class, e -> save(e.getEntity()));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerLoggedOutEvent.class, e -> save(e.getEntity()));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, PlayerEvent.Clone.class, Att::onClone);
    }

    private static synchronized Map<AttachmentType<?>, Object> map(Entity entity) {
        return DATA.computeIfAbsent(entity, e -> new HashMap<>());
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(Entity entity, Supplier<AttachmentType<T>> supplier) {
        AttachmentType<T> type = supplier.get();
        Map<AttachmentType<?>, Object> map = map(entity);
        Object value = map.get(type);
        if (value == null) {
            value = load(entity, type);
            if (value == null) {
                value = type.defaults.get();
            }
            map.put(type, value);
        }
        return (T) value;
    }

    public static <T> boolean has(Entity entity, Supplier<AttachmentType<T>> supplier) {
        AttachmentType<T> type = supplier.get();
        return map(entity).containsKey(type) || entity.getPersistentData().getCompound(ROOT).contains(type.name);
    }

    public static <T> T set(Entity entity, Supplier<AttachmentType<T>> supplier, T value) {
        T old = has(entity, supplier) ? get(entity, supplier) : null;
        map(entity).put(supplier.get(), value);
        return old;
    }

    @SuppressWarnings("unchecked")
    public static <T> T remove(Entity entity, Supplier<AttachmentType<T>> supplier) {
        T old = (T) map(entity).remove(supplier.get());
        entity.getPersistentData().getCompound(ROOT).remove(supplier.get().name);
        return old;
    }

    private static <T> T load(Entity entity, AttachmentType<T> type) {
        if (type.codec == null) {
            return null;
        }
        CompoundTag root = entity.getPersistentData().getCompound(ROOT);
        if (!root.contains(type.name)) {
            return null;
        }
        return type.codec.parse(new Dynamic<>(NbtOps.INSTANCE, root.get(type.name))).result().orElse(null);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void save(Entity entity) {
        Map<AttachmentType<?>, Object> map;
        synchronized (Att.class) {
            map = DATA.get(entity);
        }
        if (map == null) {
            return;
        }
        CompoundTag root = entity.getPersistentData().getCompound(ROOT);
        for (Map.Entry<AttachmentType<?>, Object> e : map.entrySet()) {
            AttachmentType type = e.getKey();
            if (type.codec != null) {
                type.codec.encodeStart(NbtOps.INSTANCE, e.getValue()).result().ifPresent(tag -> root.put(type.name, (Tag) tag));
            }
        }
        entity.getPersistentData().put(ROOT, root);
    }

    private static void onClone(PlayerEvent.Clone event) {
        Player old = event.getOriginal();
        Map<AttachmentType<?>, Object> map;
        synchronized (Att.class) {
            map = DATA.get(old);
        }
        if (map != null) {
            for (Map.Entry<AttachmentType<?>, Object> e : map.entrySet()) {
                if (e.getKey().copyOnDeath || !event.isWasDeath()) {
                    map(event.getEntity()).put(e.getKey(), e.getValue());
                }
            }
        }
        save(old);
        CompoundTag root = old.getPersistentData().getCompound(ROOT);
        CompoundTag copy = new CompoundTag();
        for (String key : root.getAllKeys()) {
            AttachmentType<?> type = TYPES.get(key);
            if (type != null && (type.copyOnDeath || !event.isWasDeath())) {
                copy.put(key, root.get(key).copy());
            }
        }
        event.getEntity().getPersistentData().put(ROOT, copy);
    }
}
