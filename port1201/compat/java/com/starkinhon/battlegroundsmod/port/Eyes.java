package com.starkinhon.battlegroundsmod.port;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraftforge.event.entity.EntityEvent;

// Port 1.20.1: EntityType.Builder.eyeHeight() não existe. O conversor troca a cadeia por Eyes.put(tipo, altura)
// e a altura do olho é aplicada no EntityEvent.Size (escalada pela altura atual, como na 1.21).
public final class Eyes {
    private static final Map<EntityType<?>, Float> EYES = new IdentityHashMap<>();

    private Eyes() {
    }

    public static <T extends EntityType<?>> T put(T type, float eye) {
        EYES.put(type, eye);
        return type;
    }

    static void onSize(EntityEvent.Size event) {
        Float eye = EYES.get(event.getEntity().getType());
        if (eye == null || event.getPose() == Pose.SLEEPING) {
            return;
        }
        float base = event.getEntity().getType().getHeight();
        float scale = base > 0 ? event.getNewSize().height / base : 1.0f;
        event.setNewEyeHeight(eye * scale);
    }
}
