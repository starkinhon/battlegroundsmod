// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.ARBInstancedArrays;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.system.MemoryUtil;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.Forno;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.Warm;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;

// How everything of Sung Jinwoo is drawn. The approved preview (forja/jinwoo-kit-v3) was recorded by tools/jinwoo/port: its
// meshes (fx/jw/malhas.bin), its own shaders, word for word (fx/jw/materiais.json) and what each of them did frame by frame
// (fx/jw/clipes). Here the same shader runs over the same mesh with the same numbers, so the game shows what was approved.
// The preview's coordinates are the game's: one unit is one block. A Scene says where in the world its origin is.
final class JwGl {
    private static final String ROOT = "fx/jw/";

    // ---------- what came from the preview ----------

    static final class Attr {
        String name;
        int size, count;
        boolean instance, live;
        float[] data;
    }

    static final class Geo {
        int id, verts;
        String name;
        Attr[] attrs;
        int[][] lods;
        int[] lodAt, lodSize;
        int vbo, ibo;
        int[] at; // where each attribute starts in the buffer, in bytes
        final Map<Integer, Integer> vaos = new HashMap<>();
        int stream;

        Attr attr(String n) {
            for (Attr a : attrs) {
                if (a.name.equals(n)) {
                    return a;
                }
            }
            return null;
        }
    }

    private static final Map<Integer, float[]> ZEROS = new HashMap<>();

    static final class Uniform {
        String name;
        int kind; // numbers in each one: 1, 2, 3, 4, 16; -1 a picture
        int many;
        int loc;
    }

    static final class Mat {
        int id, program;
        String vs, fs;
        int blend, side;
        boolean depthWrite, depthTest;
        final List<Uniform> uniforms = new ArrayList<>();
        final Map<String, Integer> index = new HashMap<>();
        final Map<String, Integer> slots = new HashMap<>(); // where the driver put each attribute
        int lModel, lModelView, lProj, lView, lNormal, lCam, lDepth, lRes, lNear, lFar, lCamF, lRo, lRoI, lRoS, lTm, lGlow, lPx;
        boolean depth, shell, failed;
        final com.starkinhon.battlegroundsmod.client.fx.Mescla.Liga mescla = new com.starkinhon.battlegroundsmod.client.fx.Mescla.Liga();
        Forno.Pedido linking; // the program while it is still being built

        int slot(String name) {
            Integer i = index.get(name);
            return i == null ? -1 : i;
        }
    }

    // a mesh with its shader and the numbers it had in the preview
    static final class Piece {
        Mat mat;
        Geo geo;
        float order;
        float[][] values;
    }

    record Tex(boolean near, boolean flip, int w, int h) {
    }

    private static Geo[] geos;
    private static Mat[] mats;
    private static Tex[] texs;
    private static int[] texIds;
    private static final Map<String, Piece> PIECES = new HashMap<>();
    private static CompletableFuture<Boolean> loading;
    private static boolean ready, broken;

    private JwGl() {
    }

    static InputStream open(String path) throws IOException {
        return Minecraft.getInstance().getResourceManager().open(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, ROOT + path));
    }

    // Starts reading everything on another thread the first time someone asks; true once it is all here.
    static boolean ready() {
        if (ready || broken) {
            return ready;
        }
        if (loading == null) {
            GLCapabilities caps = GL.getCapabilities();
            if (!caps.OpenGL33 && !caps.GL_ARB_instanced_arrays) {
                broken = true;
                return false;
            }
            loading = CompletableFuture.supplyAsync(() -> {
                try {
                    load();
                    return true;
                } catch (Exception e) {
                    BattlegroundsMod.LOGGER.error("Could not load Jinwoo's meshes", e);
                    return false;
                }
            }, net.minecraft.Util.backgroundExecutor());
        }
        if (loading.isDone()) {
            ready = loading.join();
            broken = !ready;
        }
        return ready;
    }

    static boolean broken() {
        return broken;
    }

    // What his shaders are made of, without the meshes.
    private record Base(JsonObject o, Mat[] mats) {
    }

    private static Base base;

    private static synchronized Base base() {
        if (base == null) {
            try {
                base = materials();
            } catch (IOException | RuntimeException e) {
                BattlegroundsMod.LOGGER.error("Could not read Jinwoo's shaders", e);
            }
        }
        return base;
    }

    private static Base materials() throws IOException {
        JsonObject o;
        try (InputStream in = open("materiais.json")) {
            o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        JsonArray ms = o.getAsJsonArray("mats");
        Mat[] mm = new Mat[ms.size() + 1];
        for (int i = 0; i < ms.size(); i++) {
            JsonObject j = ms.get(i).getAsJsonObject();
            Mat m = mm[i] = new Mat();
            m.id = i;
            m.vs = j.get("vs").getAsString();
            m.fs = j.get("fs").getAsString();
            JsonArray st = j.getAsJsonArray("st");
            m.blend = st.get(0).getAsInt();
            m.depthWrite = st.get(1).getAsInt() != 0 && m.blend == 0;
            m.depthTest = st.get(2).getAsInt() != 0;
            m.side = st.get(3).getAsInt();
            m.depth = m.fs.contains("uDepth");
            m.shell = m.vs.contains("attribute float aL;") && m.blend == 1;
            for (Map.Entry<String, JsonElement> e : j.getAsJsonObject("uni").entrySet()) {
                if (e.getKey().matches("uDepth|uRes|uNear|uFar|uCamF|uRo|uRoI|uRoS|uTm|uPx")) {
                    continue;
                }
                Uniform u = new Uniform();
                u.name = e.getKey();
                if (e.getValue().isJsonArray()) {
                    u.many = e.getValue().getAsJsonArray().get(0).getAsInt();
                    u.kind = e.getValue().getAsJsonArray().get(1).getAsInt();
                } else {
                    u.many = 1;
                    u.kind = e.getValue().getAsInt();
                }
                m.index.put(u.name, m.uniforms.size());
                m.uniforms.add(u);
            }
        }
        mm[ms.size()] = soul(mm[o.getAsJsonObject("nomes").getAsJsonObject("soldado_corpo").get("mat").getAsInt()], ms.size());
        for (Mat m : mm) {
            if (LIGHT.contains(m.id) || m.id == mm.length - 1) {
                m.fs = lighten(m.fs);
            } else if (PALE.contains(m.id)) {
                m.fs = deep(m.fs);
            }
        }
        return new Base(o, mm);
    }

    private static void load() throws IOException {
        Base b = base();
        if (b == null) {
            throw new IOException("materiais.json");
        }
        JsonObject o = b.o();
        Mat[] mm = b.mats();
        JsonArray ts = o.getAsJsonArray("tex");
        Tex[] tt = new Tex[ts.size()];
        for (int i = 0; i < tt.length; i++) {
            JsonObject t = ts.get(i).getAsJsonObject();
            tt[i] = new Tex(t.get("near").getAsBoolean(), t.get("flip").getAsBoolean(), t.get("w").getAsInt(), t.get("h").getAsInt());
        }
        Geo[] gg;
        try (InputStream in = open("malhas.bin")) {
            byte[] all = in.readAllBytes();
            if (java.nio.ByteBuffer.wrap(all).getInt() != 0x4a574d33) {
                throw new IOException("malhas.bin");
            }
            JwCod d = new JwCod(all, 4);
            gg = new Geo[d.u(220)];
            for (int i = 0; i < gg.length; i++) {
                gg[i] = JwMesh.read(d);
                gg[i].id = i;
            }
        }
        for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("nomes").entrySet()) {
            JsonObject j = e.getValue().getAsJsonObject();
            Piece p = new Piece();
            p.mat = mm[j.get("mat").getAsInt()];
            p.geo = gg[j.get("geo").getAsInt()];
            p.order = j.get("ro").getAsFloat();
            p.values = new float[p.mat.uniforms.size()][];
            for (Map.Entry<String, JsonElement> u : j.getAsJsonObject("u").entrySet()) {
                int s = p.mat.slot(u.getKey());
                if (s < 0) {
                    continue;
                }
                if (u.getValue().isJsonObject()) {
                    p.values[s] = new float[] {u.getValue().getAsJsonObject().get("tex").getAsInt()};
                } else {
                    JsonArray a = u.getValue().getAsJsonArray();
                    p.values[s] = new float[a.size()];
                    for (int k = 0; k < a.size(); k++) {
                        p.values[s][k] = a.get(k).getAsFloat();
                    }
                }
            }
            PIECES.put(e.getKey(), p);
        }
        gg = java.util.Arrays.copyOf(gg, gg.length + 1);
        soul(gg, mm[mm.length - 1]);
        geos = gg;
        mats = mm;
        texs = tt;
        texIds = new int[tt.length];
    }

    // What the shadows themselves are made of (bodies, wings, capes, flames, swords, and whoever is raised), by their place in
    // materiais.json. Everything else that is blue (his own skills, the pool) keeps the strong blue, Kaisel brings his
    // own colours, and what the shadows share with his skills (their cuts) has a second, lighter shader: see light.
    private static final java.util.Set<Integer> LIGHT = java.util.Set.of(1, 2, 3, 4, 14, 15, 16, 17, 19, 20, 21, 22, 24, 25, 26, 27, 28, 29, 30, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46,
            47, 64, 65, 66, 67, 68, 69);
    private static final String PURPLE = "gl_FragColor.rgb = roxoC(gl_FragColor.rgb);";
    // The manhwa's light: what shines goes from blue to a pale cyan, what is black stays black, reds are left alone, and inside the
    // purple of his Shift V the strong blue it is mixed from comes back. The halo is a deeper blue around the
    // pale light: it is the bloom minus the sharp light, channel by channel, and any red or too much green in it was left over as
    // brown stains on the flames.
    private static final String CYAN = """
            vec3 claroC(vec3 c){
              float d = smoothstep(.08, .45, (c.b - c.r) / max(c.b, 1e-4)), k = 1.;
              if (uRo.w >= .002) { vec4 w = uRoI * vec4(gl_FragCoord.xy / uRoS * 2. - 1., gl_FragCoord.z * 2. - 1., 1.); k = 1. - smoothstep(uRo.z, uRo.z - 1.6, length(w.xz / w.w - uRo.xy)) * uRo.w; }
              vec3 v = mix(mix(vec3(.02, .16, .55), vec3(.16, .68, .98), smoothstep(.10, .42, c.b)), vec3(.50, .92, 1.04), smoothstep(.42, 1., c.b));
              v = max(min(c, vec3(.48, .92, 1.04)), v * smoothstep(.05, .42, c.b));
              if (uGlow > 0.) v = vec3(.03, .30, 1.) * min(v.b, 1.);
              return mix(c, v, d * k); }
            """;

    // Kaisel and the mages' balls shine so pale that the violet came out white: under the Decree theirs keeps its hue however bright it is.
    private static final java.util.Set<Integer> PALE = java.util.Set.of(33, 34, 35, 70, 71);

    private static String deep(String fs) {
        int i = fs.lastIndexOf("void main()");
        return swap(fs.substring(0, i) + """
                vec3 roxoF(vec3 c){
                  if (uRo.w < .002) return c;
                  vec4 w = uRoI * vec4(gl_FragCoord.xy / uRoS * 2. - 1., gl_FragCoord.z * 2. - 1., 1.);
                  float m = max(c.b, c.g), k = smoothstep(uRo.z, uRo.z - 1.6, length(w.xz / w.w - uRo.xy)) * uRo.w, d = smoothstep(.02, .20, (m - c.r) / max(m, 1e-4));
                  vec3 v = mix(vec3(.36, .04, .94) * min(m * 1.25, 1.), vec3(.80, .40, 1.), smoothstep(.22, 1.3, c.r + c.g * .6));
                  if (uGlow > 0.) v = vec3(.34, .03, 1.) * min(m, 1.) * .6;
                  return mix(c, v, k * d); }
                """ + fs.substring(i), PURPLE, "gl_FragColor.rgb = roxoF(gl_FragColor.rgb);");
    }

    // What the shadows' blows are made of: the glint, the cuts on a body and in the air, Beru's aura, the rings on the ground, Tank's
    // crystals, the trail of a blade, the flash (7) and Tusk's fire (19, 32). Jinwoo's skills are made of the same, and stay as they are.
    private static final java.util.Set<Integer> BLOWS = java.util.Set.of(5, 7, 8, 9, 10, 11, 18, 19, 23, 32, 51);
    private static final Map<Integer, Mat> LIGHTER = new HashMap<>();
    // the flash of a blow, when it is blue
    private static final float[] FLASH = {.22f, .74f, 1};

    // The same shader in the shadows' cyan; the same one back for what is not a blow (its pools).
    static Mat light(Mat m) {
        return BLOWS.contains(m.id) ? LIGHTER.computeIfAbsent(m.id, i -> {
            Mat n = copy(m, own++);
            // the flash and Tusk's balls of fire came without the violet of the Decree
            n.fs = m.fs.contains("vec3 roxoC(") ? m.fs : violet(m.fs);
            if (i != 7 && !LIGHT.contains(i)) {
                n.fs = lighten(n.fs);
            }
            n.fs = warm(n.fs);
            return n;
        }) : m;
    }

    // One of a shadow's blows, already with its numbers.
    static void light(Draw d) {
        d.mat = light(d.mat);
        int i = d.mat.slot("uColor");
        if (i >= 0 && d.values[i] != null && d.values[i][2] > d.values[i][0] * 1.5f) {
            d.values[i] = FLASH;
        }
    }

    private static String violet(String fs) {
        String from = mats[51].fs;
        int i = fs.lastIndexOf("void main()");
        return fs.substring(0, i) + "void azMain()" + fs.substring(i + 11) + from.substring(from.lastIndexOf("uniform vec4 uRo;"), from.lastIndexOf("void main()"))
                + "void main(){ azMain(); " + PURPLE + " }";
    }

    // Under the Decree the red of a blow is violet as well; the red of who they are (Igris' plume, Tusk's face) stays.
    private static String warm(String fs) {
        int i = fs.lastIndexOf("void main()"), j = fs.lastIndexOf("}");
        return fs.substring(0, i) + """
                vec3 quenteC(vec3 c){
                  if (uRo.w < .002) return c;
                  vec4 w = uRoI * vec4(gl_FragCoord.xy / uRoS * 2. - 1., gl_FragCoord.z * 2. - 1., 1.);
                  float k = smoothstep(uRo.z, uRo.z - 1.6, length(w.xz / w.w - uRo.xy)) * uRo.w, d = smoothstep(.08, .45, (c.r - c.b) / max(c.r, 1e-4));
                  return mix(c, vec3(c.r * .62 + c.g * .25, c.g * .45, c.r * 1.35 + c.b), k * d); }
                """ + fs.substring(i, j) + " gl_FragColor.rgb = quenteC(gl_FragColor.rgb); }";
    }

    private static Mat copy(Mat a, int id) {
        Mat m = new Mat();
        m.id = id;
        m.vs = a.vs;
        m.fs = a.fs;
        m.blend = a.blend;
        m.side = a.side;
        m.depthWrite = a.depthWrite;
        m.depthTest = a.depthTest;
        m.depth = a.depth;
        m.shell = a.shell;
        for (Uniform u : a.uniforms) {
            Uniform n = new Uniform();
            n.name = u.name;
            n.kind = u.kind;
            n.many = u.many;
            m.uniforms.add(n);
        }
        m.index.putAll(a.index);
        return m;
    }

    private static String lighten(String fs) {
        int i = fs.lastIndexOf("void main()");
        return swap("#define PESO .36\n" + fs.substring(0, i) + "\n" + CYAN + fs.substring(i), PURPLE, "gl_FragColor.rgb = roxoC(claroC(gl_FragColor.rgb));");
    }

    // Somebody else's skin on the soldier's body (JwVeste). The game keeps a skin's first row at the top, the preview kept its own at
    // the bottom; the blue follows how light each pixel is, so the face and the clothes still show; and thin arms are three wide.
    private static Mat soul(Mat a, int id) {
        Mat m = copy(a, id);
        m.fs = swap(swap(swap(swap(swap(a.fs, "texture2D(tT, u)", "texture2D(tT, vec2(u.x, 1. - u.y))"), "(q.x > .52) != (l.x > .52)", "(q.x > uLimpa) != (l.x > uLimpa)"), "smoothstep(.44, .60, l.x)",
                "smoothstep(uLimpa - .07, uLimpa + .07, l.x)"), " * (1. - uLimpa * vX)", ""), "mix(vec3(.0018, .003, .008), vec3(.017, .068, .290), cl)",
                "mix(mix(vec3(.0014, .002, .006), vec3(.011, .044, .165), l.x / uLimpa), mix(vec3(.009, .040, .190), vec3(.040, .165, .600), smoothstep(uLimpa, 1., l.x)), cl)");
        return m;
    }

    private static void soul(Geo[] gg, Mat m) {
        Piece from = PIECES.get("soldado_corpo");
        Geo w = from.geo, g = gg[gg.length - 1] = new Geo();
        g.id = gg.length - 1;
        g.name = "alma_fina";
        g.verts = w.verts;
        g.lods = w.lods;
        g.attrs = new Attr[w.attrs.length];
        for (int k = 0; k < g.attrs.length; k++) {
            Attr o = w.attrs[k], n = g.attrs[k] = new Attr();
            n.name = o.name;
            n.size = o.size;
            n.count = o.count;
            n.instance = o.instance;
            n.live = o.live;
            n.data = o.data == null ? null : o.data.clone();
        }
        float[] at = g.attr("position").data, uv = g.attr("uv").data, up = g.attr("normal").data, joint = g.attr("aJ").data, over = g.attr("aX").data;
        float px = .9375f / 16;
        for (int i = 0; i < g.verts; i++) {
            int j = Math.round(joint[i]);
            if (j != 2 && j != 3) {
                continue;
            }
            at[i * 3] = at[i * 3] * (over[i] > .5f ? 3.5f / 4.5f : .75f) + (j == 2 ? .5f : -.5f) * px;
            float side = j == 2 ? 40 : over[i] > .5f ? 48 : 32, u = uv[i * 2] * 64 - side;
            if (Math.abs(up[i * 3 + 1]) > .5f) {
                u = u < 8 ? 4 + (u - 4) * .75f : 7 + (u - 8) * .75f;
            } else if (u > 4) {
                u = u < 8 ? 4 + (u - 4) * .75f : u < 12 ? u - 1 : 11 + (u - 12) * .75f;
            }
            uv[i * 2] = (side + u) / 64;
        }
        for (int i = 0; i < 2; i++) {
            Piece p = new Piece();
            p.mat = m;
            p.geo = i == 0 ? w : g;
            p.order = from.order;
            p.values = from.values.clone();
            PIECES.put(i == 0 ? "alma_corpo" : "alma_fina_corpo", p);
        }
    }

    private static String swap(String s, String a, String b) {
        if (!s.contains(a)) {
            throw new IllegalStateException(a);
        }
        return s.replace(a, b);
    }

    static Mat mat(int i) {
        return mats[i];
    }

    // The shader of one of the preview's pieces, whose mesh may not be here yet.
    static Mat mat(String piece) {
        return mats[base().o().getAsJsonObject("nomes").getAsJsonObject(piece).get("mat").getAsInt()];
    }

    static Geo geo(int i) {
        return geos[i];
    }

    static Piece piece(String name) {
        return PIECES.get(name);
    }

    // ---------- on the card ----------

    private static final String VERT = """
            #version 150
            #define attribute in
            #define varying out
            #define texture2D texture
            uniform mat4 modelMatrix, modelViewMatrix, projectionMatrix, viewMatrix;
            uniform mat3 normalMatrix;
            uniform vec3 cameraPosition;
            in vec3 position;
            in vec3 normal;
            in vec2 uv;
            """;
    private static final String FRAG = """
            #version 150
            #define varying in
            #define texture2D texture
            #define gl_FragColor fragColor
            uniform mat4 viewMatrix;
            uniform vec3 cameraPosition;
            uniform float uGlow;
            out vec4 fragColor;
            """;
    // the preview's bloom: only what shines past .86 spreads. A shader can say how much each part of it gives (PESO: Kaisel's wings)
    private static final String GLOW = """

            #ifndef PESO
            #define PESO 1.
            #endif
            void peca_(){ cenaMain(); if (uGlow > 0.) { float l = max(fragColor.r, max(fragColor.g, fragColor.b)); fragColor.rgb = min(fragColor.rgb, vec3(3.)) * smoothstep(.42, 1.05, l) * uGlow * PESO; } }
            """;

    // His shaders alone, with the loading screen still up: asked for when his soul showed up, they came after everybody else's and
    // the first fight waited for them. Their text is read on another thread.
    static void shaders() {
        if (pedidos) {
            return;
        }
        pedidos = true;
        Warm.read(() -> {
            Base b = base();
            if (b != null) {
                Minecraft.getInstance().execute(() -> {
                    mats = b.mats();
                    // (the ones made here and not in the preview)
                    JwParts.warm();
                    JwCapa.warm();
                    JwAlma.warm();
                    JwBody.warm();
                    List<Mat> all = todos();
                    all.forEach(JwGl::begin);
                    all.forEach(JwGl::collect);
                    asked = true;
                    BattlegroundsMod.LOGGER.info("{} of Jinwoo's shaders asked for early", all.size());
                });
            } else {
                asked = true;
            }
        });
    }

    private static boolean pedidos;
    private static volatile boolean asked;

    static boolean asked() {
        return asked || !pedidos;
    }

    // Takes it when it is built, in some frame.
    private static void collect(Mat m) {
        Warm.add(() -> {
            if (m.program == 0 && m.linking != null && !m.linking.pronto()) {
                return false;
            }
            link(m);
            return true;
        });
    }

    private static List<Mat> todos() {
        for (int i : BLOWS) {
            light(mats[i]);
        }
        List<Mat> all = new ArrayList<>(List.of(mats));
        all.addAll(LIGHTER.values());
        all.addAll(OWN);
        return all;
    }

    // Everything on its way to the graphics card before it is needed (JwWarm).
    static void warm() {
        for (Mat m : todos()) {
            Warm.add(() -> {
                begin(m);
                return true;
            });
            collect(m);
        }
        for (Geo g : geos) {
            Warm.add(() -> {
                upload(g);
                GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
                return true;
            });
        }
        for (int i = 0; i < texs.length; i++) {
            int t = i;
            Warm.add(() -> {
                texture(t);
                return true;
            });
        }
    }

    static String vertexText(Mat m) {
        return VERT + m.vs;
    }

    static String fragmentText(Mat m) {
        String f = m.fs;
        int i = f.lastIndexOf("void main()");
        return com.starkinhon.battlegroundsmod.client.fx.Mescla.veste(FRAG + f.substring(0, i) + "void cenaMain()" + f.substring(i + 11) + GLOW, "uBrm.y");
    }

    private static void begin(Mat m) {
        if (m.program != 0 || m.linking != null || m.failed) {
            return;
        }
        m.linking = Forno.pede(vertexText(m), fragmentText(m), p -> {
            GL20.glBindAttribLocation(p, 0, "position");
            GL30.glBindFragDataLocation(p, 0, "fragColor");
        });
    }

    private static boolean link(Mat m) {
        if (m.program != 0) {
            return true;
        }
        if (m.failed) {
            return false;
        }
        try {
            begin(m);
            int p = m.linking.pega();
            m.program = p;
            m.lModel = GL20.glGetUniformLocation(p, "modelMatrix");
            m.lModelView = GL20.glGetUniformLocation(p, "modelViewMatrix");
            m.lProj = GL20.glGetUniformLocation(p, "projectionMatrix");
            m.lView = GL20.glGetUniformLocation(p, "viewMatrix");
            m.lNormal = GL20.glGetUniformLocation(p, "normalMatrix");
            m.lCam = GL20.glGetUniformLocation(p, "cameraPosition");
            m.lDepth = GL20.glGetUniformLocation(p, "uDepth");
            m.lRes = GL20.glGetUniformLocation(p, "uRes");
            m.lNear = GL20.glGetUniformLocation(p, "uNear");
            m.lFar = GL20.glGetUniformLocation(p, "uFar");
            m.lCamF = GL20.glGetUniformLocation(p, "uCamF");
            m.lRo = GL20.glGetUniformLocation(p, "uRo");
            m.lRoI = GL20.glGetUniformLocation(p, "uRoI");
            m.lRoS = GL20.glGetUniformLocation(p, "uRoS");
            m.lTm = GL20.glGetUniformLocation(p, "uTm");
            m.lPx = GL20.glGetUniformLocation(p, "uPx");
            m.lGlow = GL20.glGetUniformLocation(p, "uGlow");
            for (Uniform u : m.uniforms) {
                u.loc = GL20.glGetUniformLocation(p, u.name);
            }
            return true;
        } catch (RuntimeException e) {
            m.failed = true;
            BattlegroundsMod.LOGGER.error("Jinwoo's shader {} failed", m.id, e);
            return false;
        }
    }

    private static void upload(Geo g) {
        if (g.vbo != 0) {
            return;
        }
        int floats = 0;
        g.at = new int[g.attrs.length];
        for (int k = 0; k < g.attrs.length; k++) {
            g.at[k] = floats * 4;
            floats += g.attrs[k].live ? 0 : g.attrs[k].data.length;
        }
        FloatBuffer b = MemoryUtil.memAllocFloat(Math.max(1, floats));
        for (Attr a : g.attrs) {
            if (!a.live) {
                b.put(a.data);
                a.data = null;
            }
        }
        b.flip();
        g.vbo = GL15.glGenBuffers();
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, g.vbo);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, b, GL15.GL_STATIC_DRAW);
        MemoryUtil.memFree(b);
        if (g.lods != null) {
            int n = 0;
            g.lodAt = new int[g.lods.length];
            g.lodSize = new int[g.lods.length];
            for (int l = 0; l < g.lods.length; l++) {
                g.lodAt[l] = n;
                g.lodSize[l] = g.lods[l].length;
                n += g.lods[l].length;
            }
            IntBuffer ix = MemoryUtil.memAllocInt(n);
            for (int[] l : g.lods) {
                ix.put(l);
            }
            ix.flip();
            g.ibo = GL15.glGenBuffers();
            // not as ELEMENT_ARRAY: that would change the indices of whatever vertex array the game left bound
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, g.ibo);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, ix, GL15.GL_STATIC_DRAW);
            MemoryUtil.memFree(ix);
            g.lods = null;
        }
        g.stream = GL15.glGenBuffers();
    }

    private static void divisor(int at, int n) {
        if (GL.getCapabilities().OpenGL33) {
            GL33.glVertexAttribDivisor(at, n);
        } else {
            ARBInstancedArrays.glVertexAttribDivisorARB(at, n);
        }
    }

    private static int vao(Geo g, Mat m) {
        Integer v = g.vaos.get(m.id);
        if (v != null) {
            return v;
        }
        int a = GL30.glGenVertexArrays();
        g.vaos.put(m.id, a);
        GL30.glBindVertexArray(a);
        if (g.ibo != 0) {
            GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, g.ibo);
        }
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, g.vbo);
        for (int k = 0; k < g.attrs.length; k++) {
            Attr t = g.attrs[k];
            int at = GL20.glGetAttribLocation(m.program, t.name);
            if (at < 0) {
                continue;
            }
            GL20.glEnableVertexAttribArray(at);
            if (!t.live) {
                GL20.glVertexAttribPointer(at, t.size, GL11.GL_FLOAT, false, 0, g.at[k]);
            }
            if (t.instance) {
                divisor(at, 1);
            }
        }
        return a;
    }

    private static int texture(int i) {
        if (texIds[i] == 0) {
            int id = GL11.glGenTextures();
            texIds[i] = id;
            Tex t = texs[i];
            RenderSystem.bindTexture(id);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, t.near ? GL11.GL_NEAREST : GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, t.near ? GL11.GL_NEAREST : GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12_CLAMP);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12_CLAMP);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, 0x813D, 0);
            ByteBuffer px = MemoryUtil.memAlloc(t.w * t.h * 4);
            try {
                byte[] raw = null;
                java.awt.image.BufferedImage im = null;
                try (InputStream in = open("tex/" + i + ".png")) {
                    im = javax.imageio.ImageIO.read(new ByteArrayInputStream(in.readAllBytes()));
                } catch (java.io.FileNotFoundException e) {
                    try (InputStream in = open("tex/" + i + ".bin")) {
                        raw = in.readAllBytes();
                    }
                }
                int n = raw == null ? 4 : raw.length / (t.w * t.h);
                for (int y = 0; y < t.h; y++) {
                    for (int x = 0; x < t.w; x++) {
                        if (raw != null) {
                            int o = (y * t.w + x) * n;
                            px.put(raw[o]).put(n > 1 ? raw[o + 1] : raw[o]).put(n > 2 ? raw[o + 2] : raw[o]).put(n > 3 ? raw[o + 3] : (byte) 255);
                        } else {
                            int c = im.getRGB(x, t.flip ? t.h - 1 - y : y);
                            px.put((byte) (c >> 16)).put((byte) (c >> 8)).put((byte) c).put((byte) (c >>> 24));
                        }
                    }
                }
                px.flip();
                unpack();
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, t.w, t.h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, px);
            } catch (IOException | RuntimeException e) {
                BattlegroundsMod.LOGGER.error("Jinwoo's picture {}", i, e);
            } finally {
                MemoryUtil.memFree(px);
            }
        }
        return texIds[i];
    }

    private static final int GL12_CLAMP = 0x812F;
    private static int white;

    private static void unpack() {
        GlStateManager._pixelStore(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 1);
    }

    // stands for the depth when the game has no copy of it: everything infinitely far
    private static int white() {
        if (white == 0) {
            white = GL11.glGenTextures();
            RenderSystem.bindTexture(white);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            ByteBuffer px = MemoryUtil.memAlloc(4);
            px.putInt(-1).flip();
            unpack();
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, 1, 1, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, px);
            MemoryUtil.memFree(px);
        }
        return white;
    }

    // ---------- the frame ----------

    // Where the preview's origin is in the world, and which way its +z looks.
    static final class Scene {
        final Matrix4f view = new Matrix4f();
        final Vector3f cam = new Vector3f(), look = new Vector3f();
        double x, y, z;
        float yaw;
        float[] ro = {0, 0, 0, 0};

        Scene at(double x, double y, double z, float yaw) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            return this;
        }

        // a point of the scene, in the world
        net.minecraft.world.phys.Vec3 world(double px, double py, double pz) {
            double s = Math.sin(yaw), c = Math.cos(yaw);
            return new net.minecraft.world.phys.Vec3(x + c * px + s * pz, y + py, z - s * px + c * pz);
        }

        net.minecraft.world.phys.Vec3 turn(double px, double py, double pz) {
            double s = Math.sin(yaw), c = Math.cos(yaw);
            return new net.minecraft.world.phys.Vec3(c * px + s * pz, py, -s * px + c * pz);
        }
    }

    static final class Draw {
        Mat mat;
        Geo geo;
        Scene scene;
        final Matrix4f model = new Matrix4f();
        float order, far;
        int lod;
        int count; // instances, or -1: the mesh once
        float[][] values;
        float[][] live;
        float glow = 1;
        float time = Float.NaN;

        void set(String name, float... v) {
            int i = mat.slot(name);
            if (i >= 0) {
                values[i] = v;
            }
        }
    }

    private static final List<Draw> DRAWS = new ArrayList<>();
    // the world itself: for what is made here and not in a recording
    static final Scene WORLD = new Scene();

    static void begin(net.minecraft.world.phys.Vec3 cam) {
        DRAWS.clear();
        WORLD.at(Math.floor(cam.x), Math.floor(cam.y), Math.floor(cam.z), 0);
    }

    // ---------- what is made here and not in the preview ----------

    private static int own = 1000;
    private static final List<Mat> OWN = new ArrayList<>();

    // A shader of ours, in the preview's conventions. uniforms: name, kind.
    static Mat make(String vs, String fs, int blend, int side, Object... uniforms) {
        Mat m = new Mat();
        m.id = own++;
        m.vs = vs;
        m.fs = fs;
        m.blend = blend;
        m.side = side;
        m.depthTest = true;
        m.depthWrite = blend == 0;
        for (int i = 0; i < uniforms.length; i += 3) {
            Uniform u = new Uniform();
            u.name = (String) uniforms[i];
            u.kind = (Integer) uniforms[i + 1];
            u.many = (Integer) uniforms[i + 2];
            m.index.put(u.name, m.uniforms.size());
            m.uniforms.add(u);
        }
        OWN.add(m);
        return m;
    }

    static Attr attr(String name, int size, boolean instance, float[] data) {
        Attr a = new Attr();
        a.name = name;
        a.size = size;
        a.instance = instance;
        a.live = data == null;
        a.data = data;
        a.count = data == null ? 0 : data.length / size;
        return a;
    }

    static Geo mesh(int[] index, Attr... attrs) {
        Geo g = new Geo();
        g.id = own++;
        g.attrs = attrs;
        g.verts = attrs[0].count;
        g.lods = new int[][] {index};
        return g;
    }

    static boolean any() {
        return !DRAWS.isEmpty();
    }

    static Draw last;

    static Draw add(Mat m, Geo g, Scene s, float order) {
        Draw d = last = new Draw();
        d.mat = m;
        d.geo = g;
        d.scene = s;
        d.order = order;
        d.count = -1;
        d.values = new float[m.uniforms.size()][];
        DRAWS.add(d);
        return d;
    }

    static Draw add(String piece, Scene s) {
        Piece p = PIECES.get(piece);
        Draw d = add(p.mat, p.geo, s, p.order);
        System.arraycopy(p.values, 0, d.values, 0, d.values.length);
        return d;
    }

    private static final FloatBuffer F = MemoryUtil.memAllocFloat(16 * 64);
    private static FloatBuffer up = MemoryUtil.memAllocFloat(1 << 14);

    private static void m4(int loc, Matrix4f m) {
        if (loc >= 0) {
            F.clear();
            m.get(F);
            F.limit(16);
            GL20.glUniformMatrix4fv(loc, false, F);
        }
    }

    // Draws everything asked for this frame. glow: only what shines, into the bloom's layer.
    static void flush(Matrix4f view, Matrix4f proj, net.minecraft.world.phys.Vec3 cam, float time, boolean glow) {
        if (DRAWS.isEmpty() || !ready) {
            return;
        }
        if (!glow) {
            Matrix4f inv = new Matrix4f(view).invert();
            java.util.Set<Scene> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            for (Draw d : DRAWS) {
                Scene s = d.scene;
                if (seen.add(s)) {
                    s.view.set(view).translate((float) (s.x - cam.x), (float) (s.y - cam.y), (float) (s.z - cam.z)).rotateY(s.yaw);
                    double dx = cam.x - s.x, dz = cam.z - s.z, sn = Math.sin(-s.yaw), cs = Math.cos(-s.yaw);
                    s.cam.set((float) (cs * dx + sn * dz), (float) (cam.y - s.y), (float) (-sn * dx + cs * dz));
                    Vector3f l = inv.transformDirection(new Vector3f(0, 0, -1));
                    s.look.set((float) (cs * l.x + sn * l.z), l.y, (float) (-sn * l.x + cs * l.z));
                }
            }
            DRAWS.sort(Comparator.<Draw>comparingInt(d -> d.mat.blend == 0 ? 0 : 1).thenComparingDouble(d -> d.mat.blend == 0 ? d.mat.id : d.order)
                    .thenComparingDouble(d -> d.mat.blend == 0 ? 0 : -d.far));
        }
        var target = Minecraft.getInstance().getMainRenderTarget();
        float near = proj.m32() / (proj.m22() - 1), far = proj.m32() / (proj.m22() + 1);
        int depth = FxPost.sceneDepth();
        Matrix4f mv = new Matrix4f();
        Mat used = null;
        Scene scene = null;
        int active = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        // the pools and the domain are painted on whatever the depth says is there: it has to know the bodies drawn just before them,
        // or they would paint over the shadows (Stark 2026-12-25)
        boolean stale = !glow && depth > 0 && DRAWS.get(0).mat.blend == 0 && DRAWS.stream().anyMatch(d -> d.mat.blend != 0 && d.mat.depth);
        try {
            for (Draw d : DRAWS) {
                if (glow && (d.glow <= 0 || d.mat.shell) || !link(d.mat) || d.count == 0) {
                    continue;
                }
                if (stale && d.mat.blend != 0) {
                    stale = false;
                    FxPost.refreshDepth();
                }
                upload(d.geo);
                Mat m = d.mat;
                if (m != used) {
                    used = m;
                    scene = null;
                    GlStateManager._glUseProgram(m.program);
                    state(m);
                    m.mescla.poe(m.program);
                    m4(m.lProj, proj);
                    if (m.lGlow >= 0) {
                        GL20.glUniform1f(m.lGlow, glow ? 1 : 0);
                    }
                    if (m.lRes >= 0) {
                        GL20.glUniform2f(m.lRes, target.width, target.height);
                    }
                    if (m.lRoS >= 0) {
                        GL20.glUniform2f(m.lRoS, target.width, target.height);
                    }
                    if (m.lNear >= 0) {
                        GL20.glUniform1f(m.lNear, near);
                    }
                    if (m.lFar >= 0) {
                        GL20.glUniform1f(m.lFar, far);
                    }
                    if (m.lPx >= 0) {
                        GL20.glUniform1f(m.lPx, target.height * proj.m11() * .5f);
                    }
                    if (m.lDepth >= 0) {
                        int id = depth > 0 ? depth : white();
                        RenderSystem.activeTexture(GL13.GL_TEXTURE7);
                        RenderSystem.bindTexture(id);
                        GL20.glUniform1i(m.lDepth, 7);
                    }
                }
                if (m.lTm >= 0) {
                    GL20.glUniform1f(m.lTm, Float.isNaN(d.time) ? time : d.time);
                }
                if (scene != d.scene) {
                    scene = d.scene;
                    m4(m.lView, scene.view);
                    if (m.lCam >= 0) {
                        GL20.glUniform3f(m.lCam, scene.cam.x, scene.cam.y, scene.cam.z);
                    }
                    if (m.lCamF >= 0) {
                        GL20.glUniform3f(m.lCamF, scene.look.x, scene.look.y, scene.look.z);
                    }
                    if (m.lRo >= 0) {
                        GL20.glUniform4f(m.lRo, scene.ro[0], scene.ro[1], scene.ro[2], scene.ro[3]);
                        if (scene.ro[3] > 0) {
                            m4(m.lRoI, new Matrix4f(proj).mul(scene.view).invert());
                        }
                    }
                }
                m4(m.lModel, d.model);
                if (m.lModelView >= 0 || m.lNormal >= 0) {
                    mv.set(scene.view).mul(d.model);
                    m4(m.lModelView, mv);
                    if (m.lNormal >= 0) {
                        F.clear();
                        mv.normal(new org.joml.Matrix3f()).get(F);
                        F.limit(9);
                        GL20.glUniformMatrix3fv(m.lNormal, false, F);
                    }
                }
                int unit = 0;
                for (int i = 0; i < d.values.length; i++) {
                    float[] v = d.values[i];
                    Uniform u = m.uniforms.get(i);
                    if (u.loc < 0) {
                        continue;
                    }
                    if (v == null) {
                        // what a shader keeps from the last draw is not ours: a number nobody set is zero, as in the preview
                        v = ZEROS.computeIfAbsent(Math.max(1, u.kind) * u.many, float[]::new);
                    }
                    if (u.kind == -1) {
                        int id = v[0] < 0 ? -(int) v[0] : texture((int) v[0]);
                        RenderSystem.activeTexture(GL13.GL_TEXTURE3 + unit);
                        RenderSystem.bindTexture(id);
                        GL20.glUniform1i(u.loc, 3 + unit++);
                        continue;
                    }
                    switch (u.kind) {
                        case 1 -> GL20.glUniform1fv(u.loc, v);
                        case 2 -> GL20.glUniform2fv(u.loc, v);
                        case 3 -> GL20.glUniform3fv(u.loc, v);
                        case 4 -> GL20.glUniform4fv(u.loc, v);
                        default -> GL20.glUniformMatrix4fv(u.loc, false, v);
                    }
                }
                emit(d);
            }
        } catch (RuntimeException e) {
            broken = true;
            ready = false;
            BattlegroundsMod.LOGGER.error("Jinwoo's effects failed to draw; they are off", e);
        } finally {
            GL30.glBindVertexArray(0);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
            GlStateManager._glUseProgram(0);
            ShaderInstance any = net.minecraft.client.renderer.GameRenderer.getPositionShader();
            if (any != null) {
                // makes the game forget which program it thinks is in use
                any.clear();
            }
            BufferUploader.invalidate();
            VertexBuffer.unbind();
            RenderSystem.activeTexture(active);
            RenderSystem.enableCull();
            GL11.glCullFace(GL11.GL_BACK);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }

    private static void emit(Draw d) {
        Geo g = d.geo;
        GL30.glBindVertexArray(vao(g, d.mat));
        if (d.live != null) {
            int n = 0;
            for (float[] a : d.live) {
                n += a == null ? 0 : a.length;
            }
            if (up.capacity() < n) {
                MemoryUtil.memFree(up);
                up = MemoryUtil.memAllocFloat(n * 2);
            }
            up.clear();
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, g.stream);
            int k = 0;
            for (int i = 0; i < g.attrs.length; i++) {
                if (!g.attrs[i].live && !(k < d.live.length && d.live.length == g.attrs.length)) {
                    continue;
                }
                float[] a = d.live.length == g.attrs.length ? d.live[i] : d.live[k++];
                if (a == null) {
                    continue;
                }
                // (asking the driver makes it wait for everything drawn so far)
                int at = d.mat.slots.computeIfAbsent(g.attrs[i].name, name -> GL20.glGetAttribLocation(d.mat.program, name));
                if (at >= 0) {
                    GL20.glVertexAttribPointer(at, g.attrs[i].size, GL11.GL_FLOAT, false, 0, (long) up.position() * 4);
                }
                up.put(a);
            }
            up.flip();
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, up, GL15.GL_STREAM_DRAW);
        }
        if (g.ibo != 0) {
            int l = Math.min(d.lod, g.lodSize.length - 1);
            if (d.count >= 0) {
                GL31.glDrawElementsInstanced(GL11.GL_TRIANGLES, g.lodSize[l], GL11.GL_UNSIGNED_INT, g.lodAt[l] * 4L, d.count);
            } else {
                GL11.glDrawElements(GL11.GL_TRIANGLES, g.lodSize[l], GL11.GL_UNSIGNED_INT, g.lodAt[l] * 4L);
            }
        } else if (d.count >= 0) {
            GL31.glDrawArraysInstanced(GL11.GL_TRIANGLES, 0, g.verts, d.count);
        } else {
            GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, g.verts);
        }
    }

    private static void state(Mat m) {
        if (m.side == 2) {
            RenderSystem.disableCull();
        } else {
            RenderSystem.enableCull();
            GL11.glCullFace(m.side == 1 ? GL11.GL_FRONT : GL11.GL_BACK);
        }
        if (m.depthTest) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
        } else {
            RenderSystem.disableDepthTest();
        }
        RenderSystem.depthMask(m.depthWrite);
        if (m.blend == 0) {
            RenderSystem.disableBlend();
            return;
        }
        RenderSystem.enableBlend();
        if (m.blend == 1) {
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        } else if (m.blend == 2) {
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        } else {
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        }
    }
}
