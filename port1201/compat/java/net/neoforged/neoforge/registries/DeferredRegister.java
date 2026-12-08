package net.neoforged.neoforge.registries;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.neoforged.neoforge.attachment.AttachmentType;

// Port 1.20.1: o DeferredRegister da NeoForge em cima do do Forge. Os attachments (NeoForgeRegistries.ATTACHMENT_TYPES)
// não são um registro no Forge: ficam com o port.Att.
public class DeferredRegister<T> {
    protected final net.minecraftforge.registries.DeferredRegister<T> forge;
    protected final String namespace;
    private final boolean attachments;
    private final List<DeferredHolder<T, ? extends T>> entries = new ArrayList<>();

    @SuppressWarnings("unchecked")
    protected DeferredRegister(ResourceKey<? extends Registry<T>> key, String namespace) {
        this.namespace = namespace;
        this.attachments = key == (Object) NeoForgeRegistries.ATTACHMENT_TYPES;
        this.forge = attachments ? null : net.minecraftforge.registries.DeferredRegister.create((ResourceKey<Registry<T>>) key, namespace);
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
        return new DeferredRegister<>(key, namespace);
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
        return new DeferredRegister<>(registry.key(), namespace);
    }

    public static Items createItems(String namespace) {
        return new Items(namespace);
    }

    public static Blocks createBlocks(String namespace) {
        return new Blocks(namespace);
    }

    @SuppressWarnings("unchecked")
    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> sup) {
        if (attachments) {
            DeferredHolder<T, I> h = (DeferredHolder<T, I>) com.starkinhon.battlegroundsmod.port.Att.holder(namespace, name,
                    (Supplier<AttachmentType<?>>) (Supplier<?>) sup);
            entries.add(h);
            return h;
        }
        DeferredHolder<T, I> h = wrap(forge.register(name, sup));
        entries.add(h);
        return h;
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Function<ResourceLocation, ? extends I> func) {
        ResourceLocation id = new ResourceLocation(namespace, name);
        return register(name, () -> func.apply(id));
    }

    protected <I extends T> DeferredHolder<T, I> wrap(RegistryObject<I> object) {
        return new DeferredHolder<>(object);
    }

    public void register(IEventBus bus) {
        if (forge != null) {
            forge.register(bus);
        }
    }

    // Port 1.20.1: apelido de id antigo (só a 1.21 precisa: o port começa sem mundos antigos).
    public void addAlias(net.minecraft.resources.ResourceLocation from, net.minecraft.resources.ResourceLocation to) {
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public String getNamespace() {
        return namespace;
    }

    public static class Items extends DeferredRegister<Item> {
        protected Items(String namespace) {
            super(net.minecraft.core.registries.Registries.ITEM, namespace);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> sup) {
            return (DeferredItem<I>) super.register(name, sup);
        }

        @Override
        public <I extends Item> DeferredItem<I> register(String name, Function<ResourceLocation, ? extends I> func) {
            ResourceLocation id = new ResourceLocation(namespace, name);
            return register(name, () -> func.apply(id));
        }

        @Override
        @SuppressWarnings({ "unchecked", "rawtypes" })
        protected <I extends Item> DeferredHolder<Item, I> wrap(RegistryObject<I> object) {
            return (DeferredHolder) new DeferredItem<>(object);
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func, Item.Properties props) {
            return register(name, () -> func.apply(props));
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func) {
            return registerItem(name, func, new Item.Properties());
        }

        public DeferredItem<Item> registerSimpleItem(String name, Item.Properties props) {
            return registerItem(name, Item::new, props);
        }

        public DeferredItem<Item> registerSimpleItem(String name) {
            return registerItem(name, Item::new, new Item.Properties());
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, Item.Properties props) {
            return register(name, () -> new BlockItem(block.get(), props));
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
            return registerSimpleBlockItem(name, block, new Item.Properties());
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredHolder<Block, ?> block, Item.Properties props) {
            return registerSimpleBlockItem(block.getId().getPath(), block::get, props);
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredHolder<Block, ?> block) {
            return registerSimpleBlockItem(block, new Item.Properties());
        }
    }

    public static class Blocks extends DeferredRegister<Block> {
        protected Blocks(String namespace) {
            super(net.minecraft.core.registries.Registries.BLOCK, namespace);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> sup) {
            return (DeferredBlock<B>) super.register(name, sup);
        }

        @Override
        public <B extends Block> DeferredBlock<B> register(String name, Function<ResourceLocation, ? extends B> func) {
            ResourceLocation id = new ResourceLocation(namespace, name);
            return register(name, () -> func.apply(id));
        }

        @Override
        @SuppressWarnings({ "unchecked", "rawtypes" })
        protected <B extends Block> DeferredHolder<Block, B> wrap(RegistryObject<B> object) {
            return (DeferredHolder) new DeferredBlock<>(object);
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func,
                BlockBehaviour.Properties props) {
            return register(name, () -> func.apply(props));
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func) {
            return registerBlock(name, func, BlockBehaviour.Properties.of());
        }

        public DeferredBlock<Block> registerSimpleBlock(String name, BlockBehaviour.Properties props) {
            return registerBlock(name, Block::new, props);
        }

        public DeferredBlock<Block> registerSimpleBlock(String name) {
            return registerBlock(name, Block::new, BlockBehaviour.Properties.of());
        }
    }
}
