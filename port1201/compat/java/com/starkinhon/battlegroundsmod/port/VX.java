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

    private static final ThreadLocal<W> LOOSE = ThreadLocal.withInitial(W::new);

    // Setters soltos ("x.setColor(...);") do vértice aberto de x.
    public static W last(VertexConsumer target) {
        W w = POOL.get();
        if (w.target == target && (w.direct != null || (w.pending && !w.done))) {
            return w;
        }
        W l = LOOSE.get();
        l.target = target;
        l.direct = target instanceof VertexConsumer121 c ? c : null;
        l.loose = l.direct == null ? target : null;
        return l;
    }

    // Fecha o vértice aberto (antes de terminar o buffer).
    public static void flush() {
        W w = POOL.get();
        if (w.pending && !w.done) {
            w.endVertex();
        }
    }

    // 1.21 Tesselator.getInstance().begin(mode, format).
    public static BufferBuilder begin(VertexFormat.Mode mode, VertexFormat format) {
        flush();
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        if (builder.building()) {
            builder.end().release();
        }
        builder.begin(mode, format);
        return builder;
    }

    // 1.21 new BufferBuilder(bytes, modo, formato): abre o buffer do ByteBufferBuilder.
    public static BufferBuilder begin(BufferBuilder bytes, VertexFormat.Mode mode, VertexFormat format) {
        flush();
        if (bytes.building()) {
            bytes.end().release();
        }
        bytes.begin(mode, format);
        return bytes;
    }

    // 1.21 MeshData.close(): no 1.20.1 o RenderedBuffer reclama se já foi liberado (desenhar/subir já libera).
    public static void close(BufferBuilder.RenderedBuffer mesh) {
        if (mesh == null) {
            return;
        }
        try {
            mesh.release();
        } catch (IllegalStateException e) {
            // já liberado
        }
    }

    // 1.21 BufferBuilder.build(): null quando nada foi desenhado.
    public static BufferBuilder.RenderedBuffer build(BufferBuilder builder) {
        flush();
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
        return formatOf(target, 0);
    }

    private static VertexFormat formatOf(VertexConsumer target, int depth) {
        if (target == null || target instanceof VertexConsumer121 || depth > 3) {
            return null;
        }
        Field f = FORMAT_FIELDS.computeIfAbsent(target.getClass(), VX::findFormatField).orElse(null);
        if (f == null) {
            // embrulhos (VertexMultiConsumer, contorno, decal): o formato do primeiro destino de dentro
            for (Field d : DELEGATES.computeIfAbsent(target.getClass(), VX::findDelegates)) {
                try {
                    VertexFormat inner = formatOf((VertexConsumer) d.get(target), depth + 1);
                    if (inner != null) {
                        return inner;
                    }
                } catch (ReflectiveOperationException | RuntimeException e) {
                    // segue
                }
            }
            return null;
        }
        try {
            return (VertexFormat) f.get(target);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static final java.util.Map<Class<?>, java.util.List<Field>> DELEGATES = new java.util.concurrent.ConcurrentHashMap<>();

    private static java.util.List<Field> findDelegates(Class<?> type) {
        java.util.List<Field> out = new java.util.ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (VertexConsumer.class.isAssignableFrom(f.getType()) && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    try {
                        f.setAccessible(true);
                        out.add(f);
                    } catch (RuntimeException e) {
                        // sem acesso
                    }
                }
            }
        }
        return out;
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

        // pending: "x.addVertex(...);" sozinho, com os setters em comandos seguidos (o vértice é escrito quando o
        // formato do destino fica completo). direct: o destino é um VertexConsumer121 e recebe os setters da 1.21 na hora.
        // loose: setter sem vértice nosso aberto: vai direto pras chamadas do 1.20.1.
        boolean pending;
        VertexFormat fmt;
        VertexConsumer121 direct;
        VertexConsumer loose;

        W start(VertexConsumer target, float x, float y, float z) {
            if (pending && !done) {
                endVertex();
            }
            pending = false;
            fmt = null;
            direct = null;
            loose = null;
            this.target = target;
            this.x = x;
            this.y = y;
            this.z = z;
            hasColor = hasUv = hasOverlay = hasLight = hasNormal = done = false;
            r = g = b = a = 255;
            return this;
        }

        public W setColor(int r, int g, int b, int a) {
            if (direct != null) {
                direct.setColor(r, g, b, a);
                return this;
            }
            if (loose != null) {
                loose.color(r, g, b, a);
                return this;
            }
            this.r = r;
            this.g = g;
            this.b = b;
            this.a = a;
            hasColor = true;
            return check();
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
            if (direct != null) {
                direct.setUv(u, v);
                return this;
            }
            if (loose != null) {
                loose.uv(u, v);
                return this;
            }
            this.u = u;
            this.v = v;
            hasUv = true;
            return check();
        }

        public W setUv1(int u, int v) {
            if (direct != null) {
                direct.setUv1(u, v);
                return this;
            }
            if (loose != null) {
                loose.overlayCoords(u, v);
                return this;
            }
            ou = u;
            ov = v;
            hasOverlay = true;
            return check();
        }

        public W setOverlay(int overlay) {
            return setUv1(overlay & 0xFFFF, overlay >> 16 & 0xFFFF);
        }

        public W setUv2(int u, int v) {
            if (direct != null) {
                direct.setUv2(u, v);
                return this;
            }
            if (loose != null) {
                loose.uv2(u, v);
                return this;
            }
            lu = u;
            lv = v;
            hasLight = true;
            return check();
        }

        public W setLight(int light) {
            return setUv2(light & 0xFFFF, light >> 16 & 0xFFFF);
        }

        public W setNormal(float x, float y, float z) {
            if (direct != null) {
                direct.setNormal(x, y, z);
                return this;
            }
            if (loose != null) {
                loose.normal(x, y, z);
                return this;
            }
            nx = x;
            ny = y;
            nz = z;
            hasNormal = true;
            return check();
        }

        public W setNormal(PoseStack.Pose pose, float x, float y, float z) {
            Vector3f n = pose.normal().transform(new Vector3f(x, y, z));
            return setNormal(n.x, n.y, n.z);
        }

        public W setNormal(PoseStack.Pose pose, Vector3f n) {
            return setNormal(pose, n.x, n.y, n.z);
        }

        W check() {
            if (pending && !done && fmt != null && complete()) {
                endVertex();
            }
            return this;
        }

        private boolean complete() {
            for (VertexFormatElement e : fmt.getElements()) {
                boolean ok = switch (e.getUsage()) {
                    case COLOR -> hasColor;
                    case UV -> e.getIndex() == 0 ? hasUv : e.getIndex() == 1 ? hasOverlay : hasLight;
                    case NORMAL -> hasNormal;
                    default -> true;
                };
                if (!ok) {
                    return false;
                }
            }
            return true;
        }

        // "x.addVertex(...);" sem cadeia: o vértice fica aberto pros setters dos próximos comandos.
        public VertexConsumer pending() {
            if (done) {
                return target;
            }
            if (target instanceof VertexConsumer121 c) {
                direct = c;
                done = true;
                c.addVertex(x, y, z);
                return target;
            }
            pending = true;
            fmt = formatOf(target);
            check();
            return target;
        }

        public void endVertex() {
            if (done || direct != null || loose != null) {
                return;
            }
            done = true;
            pending = false;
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
