package com.starkinhon.battlegroundsmod.port;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.minecraft.world.item.Item;

// Port 1.20.1: Item.Properties não tem componentes. Itens "inquebráveis" (DataComponents.UNBREAKABLE na 1.21)
// ficam marcados aqui; o mixin ItemStackUnbreakableMixin diz que não levam dano.
public final class Props {
    private static final Set<Item.Properties> PENDING = Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Set<Item> UNBREAKABLE = Collections.newSetFromMap(new IdentityHashMap<>());
    private static final java.util.Map<Item.Properties, ItemAttributeModifiers> PENDING_ATTRS = new IdentityHashMap<>();
    private static final java.util.Map<Item, ItemAttributeModifiers> ATTRS = new IdentityHashMap<>();

    // Item.Properties.attributes(...) da 1.21.
    public static Item.Properties attributes(Item.Properties props, ItemAttributeModifiers attrs) {
        PENDING_ATTRS.put(props, attrs);
        return props;
    }

    public static ItemAttributeModifiers attributes(Item item) {
        return ATTRS.get(item);
    }

    private Props() {
    }

    public static Item.Properties unbreakable(Item.Properties props) {
        PENDING.add(props);
        return props;
    }

    // Chamado pelo mixin no fim do construtor de Item.
    public static void created(Item item, Item.Properties props) {
        if (PENDING.remove(props)) {
            UNBREAKABLE.add(item);
        }
        ItemAttributeModifiers attrs = PENDING_ATTRS.remove(props);
        if (attrs != null) {
            ATTRS.put(item, attrs);
        }
    }

    public static boolean isUnbreakable(Item item) {
        return UNBREAKABLE.contains(item);
    }
}
