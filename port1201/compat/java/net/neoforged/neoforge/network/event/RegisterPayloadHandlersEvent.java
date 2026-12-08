package net.neoforged.neoforge.network.event;

import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

// Port 1.20.1: disparado pelo port.Net no barramento do mod, na construção do mod.
public class RegisterPayloadHandlersEvent extends Event implements IModBusEvent {
    public PayloadRegistrar registrar(String version) {
        return new PayloadRegistrar();
    }
}
