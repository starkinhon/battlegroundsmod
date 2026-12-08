package com.starkinhon.battlegroundsmod.port;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

// Port 1.20.1: atributos da 1.21 que não existem. SCALE não é registrado em ninguém, então getAttribute devolve null
// e o código do mod (que já checa null) simplesmente não muda o tamanho.
public final class Attrs {
    public static final Attribute SCALE = new RangedAttribute("attribute.name.generic.scale", 1.0, 0.0625, 16.0);

    private Attrs() {
    }
}
