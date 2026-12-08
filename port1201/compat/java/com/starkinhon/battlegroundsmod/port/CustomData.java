package com.starkinhon.battlegroundsmod.port;

import java.util.function.Consumer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

// Port 1.20.1: o CustomData da 1.21 (um CompoundTag imutável) sobre o NBT do ItemStack.
public final class CustomData {
    static final String KEY = "souls_data";
    public static final CustomData EMPTY = new CustomData(new CompoundTag());

    private final CompoundTag tag;

    private CustomData(CompoundTag tag) {
        this.tag = tag;
    }

    public static CustomData of(CompoundTag tag) {
        return new CustomData(tag.copy());
    }

    public CompoundTag copyTag() {
        return tag.copy();
    }

    public CompoundTag getUnsafe() {
        return tag;
    }

    public boolean isEmpty() {
        return tag.isEmpty();
    }

    public boolean contains(String key) {
        return tag.contains(key);
    }

    public static void update(DataComponentType<CustomData> type, ItemStack stack, Consumer<CompoundTag> edit) {
        CompoundTag t = DataComponents.getOrDefault(stack, type, EMPTY).copyTag();
        edit.accept(t);
        if (t.isEmpty()) {
            stack.removeTagKey(KEY);
        } else {
            stack.addTagElement(KEY, t);
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CustomData c && c.tag.equals(tag);
    }

    @Override
    public int hashCode() {
        return tag.hashCode();
    }
}
