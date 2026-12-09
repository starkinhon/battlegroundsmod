package com.starkinhon.battlegroundsmod.port;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Port 1.20.1: dispara no barramento do Forge os eventos com a cara da NeoForge 1.21 que o mod escuta, a partir dos
// eventos do Forge 1.20.1. A parte de cliente fica em ClientEventBridge.
public final class EventBridge {
    private EventBridge() {
    }

    private static final IEventBus BUS = MinecraftForge.EVENT_BUS;

    public static void init(IEventBus modBus) {
        ForeignStun.init();
        BUS.addListener(EventPriority.HIGHEST, false, net.minecraftforge.event.entity.EntityEvent.Size.class, Eyes::onSize);
        BUS.addListener(EventPriority.NORMAL, false, net.minecraftforge.event.ItemAttributeModifierEvent.class, e -> {
            ItemAttributeModifiers attrs = Props.attributes(e.getItemStack().getItem());
            if (attrs != null) {
                for (ItemAttributeModifiers.Entry entry : attrs.entries) {
                    if (entry.slot().test(e.getSlotType())) {
                        e.addModifier(entry.attribute(), entry.modifier());
                    }
                }
            }
        });
        BUS.addListener(EventPriority.NORMAL, false, net.minecraftforge.event.entity.player.PlayerEvent.ItemPickupEvent.class,
                e -> BUS.post(new net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Post(e.getEntity(), e.getOriginalEntity(), e.getStack())));
        BUS.addListener(EventPriority.NORMAL, false, TickEvent.ServerTickEvent.class, e -> {
            BUS.post(e.phase == TickEvent.Phase.START ? new ServerTickEvent.Pre(e.getServer()) : new ServerTickEvent.Post(e.getServer()));
        });
        BUS.addListener(EventPriority.NORMAL, false, TickEvent.PlayerTickEvent.class, e -> {
            BUS.post(e.phase == TickEvent.Phase.START ? new PlayerTickEvent.Pre(e.player) : new PlayerTickEvent.Post(e.player));
        });
        BUS.addListener(EventPriority.NORMAL, false, TickEvent.LevelTickEvent.class, e -> {
            BUS.post(e.phase == TickEvent.Phase.START ? new LevelTickEvent.Pre(e.level, e::haveTime)
                    : new LevelTickEvent.Post(e.level, e::haveTime));
        });
        // LivingIncomingDamageEvent (NeoForge) <- LivingHurtEvent (Forge): antes da armadura, valor e cancelamento voltam.
        BUS.addListener(EventPriority.NORMAL, false, LivingHurtEvent.class, e -> {
            LivingIncomingDamageEvent n = new LivingIncomingDamageEvent(e.getEntity(), e.getSource(), e.getAmount());
            if (BUS.post(n)) {
                e.setCanceled(true);
                return;
            }
            e.setAmount(n.getAmount());
        });
        // LivingDamageEvent.Pre/Post (NeoForge) <- LivingDamageEvent (Forge).
        BUS.addListener(EventPriority.NORMAL, false, net.minecraftforge.event.entity.living.LivingDamageEvent.class, e -> {
            LivingDamageEvent.Pre n = new LivingDamageEvent.Pre(e.getEntity(), e.getSource(), e.getAmount());
            BUS.post(n);
            e.setAmount(n.getNewDamage());
        });
        BUS.addListener(EventPriority.LOWEST, false, net.minecraftforge.event.entity.living.LivingDamageEvent.class, e -> {
            if (e.getAmount() > 0) {
                BUS.post(new LivingDamageEvent.Post(e.getEntity(), e.getSource(), e.getAmount()));
            }
        });
    }

    // EntityTickEvent.Post: chamado pelo mixin de tick (port.mixin) depois do tick de qualquer entidade.
    // EntityTickEvent da NeoForge: o mixin PortLevelMixin chama em volta do tick de cada entidade (Level.guardEntityTick).
    public static boolean entityTickPre(net.minecraft.world.entity.Entity entity) {
        return BUS.post(new EntityTickEvent.Pre(entity));
    }

    public static void entityTickPost(net.minecraft.world.entity.Entity entity) {
        BUS.post(new EntityTickEvent.Post(entity));
    }

    public static boolean post(Event event) {
        return BUS.post(event);
    }

    static boolean isLiving(Object o) {
        return o instanceof LivingEntity;
    }
}
