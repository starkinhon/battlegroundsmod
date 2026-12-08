package net.neoforged.neoforge.registries;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.mojang.datafixers.util.Either;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.RegistryObject;

// Port 1.20.1: o DeferredHolder da NeoForge em cima do RegistryObject do Forge. Também é um Holder (como na NeoForge),
// lido do registro na primeira vez.
public class DeferredHolder<R, T extends R> implements Supplier<T> {
    protected final RegistryObject<T> object;
    private final ResourceLocation id;
    private final Supplier<T> direct;

    public DeferredHolder(RegistryObject<T> object) {
        this.object = object;
        this.id = object.getId();
        this.direct = null;
    }

    // Sem registro do Forge por trás (attachments, ver port.Att).
    protected DeferredHolder(ResourceLocation id, Supplier<T> direct) {
        this.object = null;
        this.id = id;
        this.direct = direct;
    }

    public static <R, T extends R> DeferredHolder<R, T> direct(ResourceLocation id, Supplier<T> value) {
        return new DeferredHolder<>(id, value);
    }

    @Override
    public T get() {
        return object != null ? object.get() : direct.get();
    }

    @SuppressWarnings("unchecked")
    public R value() {
        return (R) get();
    }

    public ResourceLocation getId() {
        return id;
    }

    @SuppressWarnings("unchecked")
    public ResourceKey<R> getKey() {
        return object != null ? (ResourceKey<R>) object.getKey() : null;
    }

    @SuppressWarnings("unchecked")
    // No 1.20.1 o Holder estende Supplier<R>, que bate com o Supplier<T> daqui: o Holder de verdade sai por aqui.
    public Holder<R> asHolder() {
        return holder();
    }

    private Holder<R> holder() {
        return (Holder<R>) object.getHolder().orElseThrow(() -> new IllegalStateException("Souls port: sem holder " + object.getId()));
    }

    public boolean isBound() {
        return object == null || object.isPresent();
    }

    public boolean is(ResourceLocation id) {
        return id.equals(this.id);
    }

    public boolean is(ResourceKey<R> key) {
        return key.location().equals(id);
    }

    public boolean is(Predicate<ResourceKey<R>> predicate) {
        return predicate.test(getKey());
    }

    public boolean is(TagKey<R> tag) {
        return holder().is(tag);
    }

    public Stream<TagKey<R>> tags() {
        return holder().tags();
    }

    public Either<ResourceKey<R>, R> unwrap() {
        return Either.left(getKey());
    }

    public Optional<ResourceKey<R>> unwrapKey() {
        return Optional.of(getKey());
    }

    public Holder.Kind kind() {
        return Holder.Kind.REFERENCE;
    }

    public boolean canSerializeIn(HolderOwner<R> owner) {
        return holder().canSerializeIn(owner);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof DeferredHolder<?, ?> h && h.id.equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "DeferredHolder{" + id + "}";
    }
}
