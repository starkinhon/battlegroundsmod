package com.starkinhon.battlegroundsmod.port;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

// Port 1.20.1: os componentes de item que o mod usa, guardados no NBT do ItemStack.
// CUSTOM_DATA fica num sub-compound próprio pra nunca apagar Damage/encantamentos ao limpar.
public final class DataComponents {
    public static final DataComponentType<CustomData> CUSTOM_DATA = new DataComponentType<>(CustomData.KEY);
    public static final DataComponentType<Component> CUSTOM_NAME = new DataComponentType<>("display");
    public static final DataComponentType<Unbreakable> UNBREAKABLE = new DataComponentType<>("Unbreakable");

    private DataComponents() {
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(ItemStack stack, DataComponentType<T> type) {
        if (type == CUSTOM_DATA) {
            return stack.getTagElement(CustomData.KEY) == null ? null : (T) CustomData.of(stack.getTagElement(CustomData.KEY));
        }
        if (type == CUSTOM_NAME) {
            return stack.hasCustomHoverName() ? (T) stack.getHoverName() : null;
        }
        if (type == UNBREAKABLE) {
            return stack.getTag() != null && stack.getTag().getBoolean("Unbreakable") ? (T) new Unbreakable(true) : null;
        }
        return null;
    }

    public static <T> T getOrDefault(ItemStack stack, DataComponentType<T> type, T fallback) {
        T value = get(stack, type);
        return value != null ? value : fallback;
    }

    public static boolean has(ItemStack stack, DataComponentType<?> type) {
        return get(stack, type) != null;
    }

    public static void remove(ItemStack stack, DataComponentType<?> type) {
        if (type == CUSTOM_DATA) {
            stack.removeTagKey(CustomData.KEY);
        } else if (type == CUSTOM_NAME) {
            stack.resetHoverName();
        } else if (type == UNBREAKABLE) {
            stack.removeTagKey("Unbreakable");
        }
    }

    public static <T> void set(ItemStack stack, DataComponentType<T> type, T value) {
        if (value == null) {
            remove(stack, type);
        } else if (type == CUSTOM_DATA) {
            stack.addTagElement(CustomData.KEY, ((CustomData) value).copyTag());
        } else if (type == CUSTOM_NAME) {
            stack.setHoverName((Component) value);
        } else if (type == UNBREAKABLE) {
            stack.getOrCreateTag().putBoolean("Unbreakable", true);
        }
    }

    public record Unbreakable(boolean showInTooltip) {
    }
}
