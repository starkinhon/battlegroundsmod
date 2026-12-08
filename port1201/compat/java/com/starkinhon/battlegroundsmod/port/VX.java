package com.starkinhon.battlegroundsmod.port;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;

// Port 1.20.1: escrita de vértice da 1.21 no 1.20.1. Na 1.21 os atributos vêm em qualquer ordem e o vértice fecha
// sozinho; no 1.20.1 têm que vir na ordem do formato e terminar com endVertex(). O convert.py troca cada
// "x.addVertex(...).setColor(...)...;" por "VX.v(x, ...).setColor(...)....endVertex();": o vértice é juntado aqui e
// escrito na ordem do formato do destino no endVertex().
public final class VX {
    private VX() {
    }

    private static final ThreadLocal<W> POOL = ThreadLocal.withInitial(W::new);
    private static final Map<Class<?>, Optional<Field>> FORMAT_FIELDS = new ConcurrentHashMap<>();

    public static W v(VertexConsumer target, float x, float y, float z) {
        return POOL.get().start(target, x, y, z);
    }

    public static W v(VertexConsumer target, Vector3f p) {
        return POOL.get().start(target, p.x, p.y, p.z);
    }

    public static W v(VertexConsumer target, Matrix4f m, float x, float y, float z) {
        Vector4f p = m.transform(new Vector4f(x, y, z, 1));
        return POOL.get().start(target, p.x, p.y, p.z);
    }

    public static W v(VertexConsumer target, Matrix4f m, Vector3f p) {
        return v(target, m, p.x, p.y, p.z);
    }

    public static W v(VertexConsumer target, PoseStack.Pose pose, float x, float y, float z) {
        return v(target, pose.pose(), x, y, z);
    }

    public static W v(VertexConsumer target, PoseStack.Pose pose, Vector3f p) {
        return v(target, pose.pose(), p.x, p.y, p.z);
    }

    // O addVertex "inteiro" da 1.21 (posição, cor ARGB, uv, overlay, luz, normal).
    public static W v(VertexConsumer target, float x, float y, float z, int color, float u, float v, int overlay, int light, float nx,
            float ny, float nz) {
        W w = POOL.get().start(target, x, y, z);
        w.setColor(color).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(nx, ny, nz);
        w.endVertex();
        return w;
    }

    // 1.21 Tesselator.getInstance().begin(mode, format).
    public static BufferBuilder begin(VertexFormat.Mode mode, VertexFormat format) {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        if (builder.building()) {
            builder.end().release();
        }
        builder.begin(mode, format);
        return builder;
    }

    // 1.21 BufferBuilder.build(): null quando nada foi desenhado.
    public static BufferBuilder.RenderedBuffer build(BufferBuilder builder) {
        BufferBuilder.RenderedBuffer rendered = builder.end();
        if (rendered.isEmpty()) {
            rendered.release();
            return null;
        }
        return rendered;
    }

    // O formato que o destino está enchendo: o BufferBuilder vanilla ou o buffer de outro mod (ImmediatelyFast,
    // Embeddium) que guarda num campo próprio. Procurado uma vez por classe.
    static VertexFormat formatOf(VertexConsumer target) {
        if (target instanceof VertexConsumer121) {
            return null;
        }
        Field f = FORMAT_FIELDS.computeIfAbsent(target.getClass(), VX::findFormatField).orElse(null);
        if (f == null) {
            return null;
        }
        try {
            return (VertexFormat) f.get(target);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static Optional<Field> findFormatField(Class<?> type) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() == VertexFormat.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    try {
                        f.setAccessible(true);
                        return Optional.of(f);
                    } catch (RuntimeException e) {
                        return Optional.empty();
                    }
                }
            }
        }
        return Optional.empty();
    }

    public static final class W {
        VertexConsumer target;
        float x, y, z;
        int r = 255, g = 255, b = 255, a = 255;
        boolean hasColor, hasUv, hasOverlay, hasLight, hasNormal, done;
        float u, v;
        int ou, ov, lu, lv;
        float nx, ny, nz;

        W start(VertexConsumer target, float x, float y, float z) {
            this.target = target;
            this.x = x;
            this.y = y;
            this.z = z;
            hasColor = hasUv = hasOverlay = hasLight = hasNormal = done = false;
            r = g = b = a = 255;
            return this;
        }

        public W setColor(int r, int g, int b, int a) {
            this.r = r;
            this.g = g;
            this.b = b;
            this.a = a;
            hasColor = true;
            return this;
        }

        public W setColor(float r, float g, float b, float a) {
            return setColor((int) (r * 255.0f), (int) (g * 255.0f), (int) (b * 255.0f), (int) (a * 255.0f));
        }

        public W setColor(int argb) {
            return setColor(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24);
        }

        public W setWhiteAlpha(int alpha) {
            return setColor(255, 255, 255, alpha);
        }

        public W setUv(float u, float v) {
            this.u = u;
            this.v = v;
            hasUv = true;
            return this;
        }

        public W setUv1(int u, int v) {
            ou = u;
            ov = v;
            hasOverlay = true;
            return this;
        }

        public W setOverlay(int overlay) {
            return setUv1(overlay & 0xFFFF, overlay >> 16 & 0xFFFF);
        }

        public W setUv2(int u, int v) {
            lu = u;
            lv = v;
            hasLight = true;
            return this;
        }

        public W setLight(int light) {
            return setUv2(light & 0xFFFF, light >> 16 & 0xFFFF);
        }

        public W setNormal(float x, float y, float z) {
            nx = x;
            ny = y;
            nz = z;
            hasNormal = true;
            return this;
        }

        public W setNormal(PoseStack.Pose pose, float x, float y, float z) {
            Vector3f n = pose.normal().transform(new Vector3f(x, y, z));
            return setNormal(n.x, n.y, n.z);
        }

        public W setNormal(PoseStack.Pose pose, Vector3f n) {
            return setNormal(pose, n.x, n.y, n.z);
        }

        public void endVertex() {
            if (done) {
                return;
            }
            done = true;
            VertexConsumer t = target;
            if (t instanceof VertexConsumer121 c) {
                c.addVertex(x, y, z, hasColor ? (a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255 : -1, u, v,
                        ou & 0xFFFF | ov << 16, lu & 0xFFFF | lv << 16, nx, ny, nz);
                return;
            }
            VertexFormat format = formatOf(t);
            if (format == null) {
                t.vertex(x, y, z);
                if (hasColor) {
                    t.color(r, g, b, a);
                }
                if (hasUv) {
                    t.uv(u, v);
                }
                if (hasOverlay) {
                    t.overlayCoords(ou, ov);
                }
                if (hasLight) {
                    t.uv2(lu, lv);
                }
                if (hasNormal) {
                    t.normal(nx, ny, nz);
                }
            } else {
                for (VertexFormatElement e : format.getElements()) {
                    switch (e.getUsage()) {
                        case POSITION -> t.vertex(x, y, z);
                        case COLOR -> t.color(r, g, b, a);
                        case UV -> {
                            if (e.getIndex() == 0) {
                                t.uv(u, v);
                            } else if (e.getIndex() == 1) {
                                t.overlayCoords(ou, ov);
                            } else {
                                t.uv2(lu, lv);
                            }
                        }
                        case NORMAL -> t.normal(nx, ny, nz);
                        default -> {
                        }
                    }
                }
            }
            t.endVertex();
        }
    }
}
