package com.starkinhon.battlegroundsmod.port;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

// Port 1.20.1: na 1.21 a caixa de desenho de um bloco-entidade vem do renderer (getRenderBoundingBox(be)); no
// 1.20.1 vem do próprio bloco-entidade. O conversor põe no bloco-entidade um getRenderBoundingBox() que pergunta
// ao renderer dele (só no cliente, que é onde essa caixa é usada).
public final class BeBoxes {
    private static final Map<Class<?>, Optional<Method>> METHODS = new ConcurrentHashMap<>();

    private BeBoxes() {
    }

    public static AABB box(BlockEntity be, AABB fallback) {
        try {
            BlockEntityRenderer<BlockEntity> r = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(be);
            if (r == null) {
                return fallback;
            }
            Method m = METHODS.computeIfAbsent(r.getClass(), c -> {
                for (Method x : c.getMethods()) {
                    if (x.getName().equals("getRenderBoundingBox") && x.getParameterCount() == 1 && x.getReturnType() == AABB.class
                            && x.getParameterTypes()[0].isInstance(be)) {
                        return Optional.of(x);
                    }
                }
                return Optional.empty();
            }).orElse(null);
            return m == null ? fallback : (AABB) m.invoke(r, be);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return fallback;
        }
    }
}
