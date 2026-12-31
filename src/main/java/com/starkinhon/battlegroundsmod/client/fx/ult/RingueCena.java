// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain;

import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The boxing ring of Itadori's Expansão de Domínio, as the preview Stark approved (forja/itadori-ringue, golpes/ringue.js):
// the canvas, posts, ropes, lamps and their beams, the scoreboard, the crowd that only shows by its flashes, and the gloves on
// those who were caught. client/fx/ItadoriDomainScene owns the domain and calls it; here everything is in the ring's frame (his
// feet at 0, facing +z, blocks). The shaders rg_* come out of the page by mod/extrair-ringue.js.
public final class RingueCena {
    private static final float HR = (float) ItadoriDomain.HALF, ALT = 4.6f, FUNDO = -1.75f, TETO = 13;
    private static final float[] CORDAS = {1.05f, 1.95f, 2.85f, 3.75f};
    // seconds after it opens
    private static final float FOCO = ItadoriDomain.LAMP / 20f, CORDA = ItadoriDomain.ROPES / 20f + .02f, SINO = ItadoriDomain.BELL / 20f, LUVA = ItadoriDomain.GLOVES / 20f;
    private static final float[] POSTE = {.75f, .90f, 1.05f, 1.20f}, LUZES = {1.75f, 1.87f, 1.99f, 2.11f};
    private static final int AMARELO = 0xFFFFD35A, SOMBRAS = 8;

    // What this ring remembers from one frame to the next.
    public static final class Estado {
        // each rope side: how it shakes, how deep someone was in it
        private final float[] vib = new float[4], fundo = new float[4], pico = new float[4];
        private float antes = -1;
        // seconds after it opens, by entity: when the gloves shut on them
        public final Map<Integer, Float> luvas = new HashMap<>();
        // the Black Flash: caught in it, let go (the lamps go red)
        public float preso = -9, solto = -9;
        // the count: who, at which number (0 = just fell), since when
        public int caido = -1, conta = -1;
        public float contaEm = -9;
        // seconds after it opens when it started to close (-1 = open)
        public float fecha = -1;
        private float a;
        private final Vals v = new Vals();
        private float[] luzT = new float[4], luzC = new float[4];
        private float foco, focoR, alarme;
        private Matrix4f vista;
    }

    private static Mesh ringue, cordas, feixes, luvaD, luvaE, tela, bola;
    private static DynamicTexture lona, aba;
    private static final Map<String, Letras> LETRAS = new HashMap<>();

    private RingueCena() {
    }

    // The new look can be drawn here.
    public static boolean pronto() {
        return UltGl.ok();
    }

    // ---------- the times, the same as on the page ----------

    private static float su(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static float mx(float a, float b, float k) {
        return a + (b - a) * k;
    }

    private static float exp(float x) {
        return (float) Math.exp(x);
    }

    private static float pisca(float a, float q) {
        return a < q ? 0 : a < q + .05f ? 1.3f : a < q + .09f ? .25f : 1 + .25f * exp(-(a - q) * 9);
    }

    private static float sobe(float a, float q) {
        float k = (a - q + .10f) / .10f;
        return k <= 0 ? 0 : k < 1 ? k * k : 1 + .03f * exp(-(k - 1) * 1.2f) * Mth.sin(k * 6);
    }

    // The camera steps back to show the ring coming together, and returns for the fight.
    static UltAto.Lente lente(double a) {
        float k = a < 0 ? 0 : su(((float) a - .35f) / .85f) * (1 - su(((float) a - 2.4f) / .5f));
        if (k <= .001f) {
            return null;
        }
        UltAto.Lente c = new UltAto.Lente();
        c.d += 6.2f * k;
        c.lado += .8f * k;
        c.alto += 2 * k;
        return c;
    }

    // One frame: who is in the ring (feet, in its frame) and what they do to it.
    public static void quadro(Estado e, float a, Matrix4f vista, Matrix4f proj, Vec3 cam, List<LivingEntity> gente, Vec3 arena, float yaw, float parcial) {
        Vals v = e.v;
        float dt = e.antes < 0 ? 0 : Mth.clamp(a - e.antes, 0, .1f);
        e.antes = a;
        e.a = a;
        e.vista = vista;
        float t = a % 600;
        float ale = 0;
        if (a - e.preso < 2 && e.solto < e.preso) {
            ale = su((a - e.preso) / .05f) * (.86f + .14f * Mth.sin(t * 60));
        } else if (a - e.solto < 1.2f) {
            ale = exp(-Math.max(0, a - e.solto - .12f) * 4);
        }
        e.alarme = ale;
        float[] po = new float[4];
        for (int i = 0; i < 4; i++) {
            float vivo = e.fecha >= 0 && a > e.fecha + .09f * i ? 0 : 1;
            e.luzT[i] = pisca(a, LUZES[i]) * vivo;
            e.luzC[i] = a < POSTE[i] ? 0 : (1 + .8f * exp(-(a - POSTE[i]) * 14)) * mx(1, .22f, su((a - LUZES[2]) / .3f)) * vivo;
            po[i] = sobe(a, POSTE[i]);
        }
        e.focoR = 5.6f + 1.5f * su((a - 1.7f) / .5f);
        e.foco = pisca(a, FOCO) * mx(1, .28f, su((a - LUZES[1]) / .4f)) * (e.fecha < 0 ? 1 : 1 - su((a - e.fecha - .4f) / .2f));
        float vivo = e.fecha < 0 ? 1 : 0, festa = a < LUZES[0] ? 0 : a - e.solto < 3 || e.conta >= 0 && e.conta < 4 ? .16f : a < SINO + 1.2f ? .10f : .035f;
        v.mat("projectionMatrix", proj).mat("viewMatrix", vista).set("uCam", (float) cam.x, (float) cam.y, (float) cam.z).set("uT", t).set("uK", t)
                .set("uTt", e.luzT.clone()).set("uCa", e.luzC.clone()).set("uPo", po).set("uFoc", 0, 3, e.focoR, e.foco)
                .set("uAle", ale, su((a - LUZES[0]) / .6f) * vivo, festa * vivo, 0).set("uDom", 1).set("uAlc", 6).set("uLuz", 0).set("uBola", 0, 1, 0).set("uCorL", 1, 1, 1);
        UltCena.Clarao c = UltCena.clarao(arena, 40);
        if (c != null) {
            Vec3 p = ItadoriDomain.toLocal(arena, yaw, c.onde());
            v.set("uBola", (float) p.x, (float) p.y, (float) p.z).set("uCorL", c.r(), c.g(), c.b()).set("uLuz", Math.min(1.2f, c.luz())).set("uAlc", Mth.clamp(c.alcance(), 4, 14));
        }
        encosta(e, a, dt, gente, arena, yaw, parcial);
    }

    // Shadows on the canvas, and the ropes under whoever leans on them.
    private static void encosta(Estado e, float a, float dt, List<LivingEntity> gente, Vec3 arena, float yaw, float parcial) {
        float[] so = new float[SOMBRAS * 4], emp = new float[16];
        int n = 0;
        for (LivingEntity g : gente) {
            Vec3 p = ItadoriDomain.toLocal(arena, yaw, g.getPosition(parcial));
            if (n < SOMBRAS) {
                so[n * 4] = (float) p.x;
                so[n * 4 + 1] = (float) p.y;
                so[n * 4 + 2] = (float) p.z;
                so[n++ * 4 + 3] = 1;
            }
            float borda = (float) (HR - .2 - g.getBbWidth() / 2);
            // sides as the shader counts them: -z, +x, +z, -x
            double[] fora = {-p.z, p.x, p.z, -p.x}, onde = {p.x, p.z, p.x, p.z};
            for (int s = 0; s < 4; s++) {
                float d = (float) Math.min(ItadoriDomain.GIVE + .3, fora[s] - borda);
                if (d > emp[s * 4 + 2] && p.y < 6) {
                    emp[s * 4 + 1] = (float) Mth.clamp(onde[s], -HR + 1.5, HR - 1.5);
                    emp[s * 4 + 2] = d;
                    emp[s * 4 + 3] = (float) Mth.clamp(p.y + g.getBbHeight() * .8, .9, 3.9);
                }
            }
        }
        float nova = a > CORDA + .3f && a < CORDA + 3 ? .8f * exp(-(a - CORDA - .3f) * 5) : 0;
        for (int s = 0; s < 4; s++) {
            float d = emp[s * 4 + 2];
            e.pico[s] = d > e.fundo[s] ? Math.max(e.pico[s], d) : e.pico[s];
            if (d < .15f && e.pico[s] > .5f) {
                // let go: it shakes, and pulls the two beside it
                float q = Math.min(1.4f, .55f * e.pico[s]);
                e.vib[s] = Math.max(e.vib[s], q);
                e.vib[(s + 1) % 4] = Math.max(e.vib[(s + 1) % 4], q * .3f);
                e.vib[(s + 3) % 4] = Math.max(e.vib[(s + 3) % 4], q * .3f);
                e.pico[s] = 0;
            } else if (d <= 0) {
                e.pico[s] = 0;
            }
            e.fundo[s] = d;
            e.vib[s] *= exp(-dt * 2.6f);
        }
        float abre = Mth.clamp((a - CORDA) / .38f, 0, 1);
        e.v.set("uSo", so).set("uEmp", emp).set("uVib", e.vib[0] + nova, e.vib[1] + nova, e.vib[2] + nova, e.vib[3] + nova)
                .set("uCr", (1 - (1 - abre) * (1 - abre)) * .999f + (a > CORDA + .38f ? .25f : 0));
    }

    // ---------- drawing ----------

    // In place of the world: the crowd in the dark, then the ring.
    public static void fundo(Estado e, int restam) {
        malhas();
        UltGl.begin();
        try {
            UltGl.mesh("rg_plateia", bola, 0, UltGl.FRENTE, e.v, null);
            UltGl.texture("uA", lona.getId());
            UltGl.texture("uB", aba.getId());
            UltGl.mesh("rg_ringue", ringue, 0, UltGl.SOLIDA, e.v, null);
            if (e.a > CORDA) {
                UltGl.mesh("rg_corda", cordas, 16, UltGl.SOLIDA, e.v, null);
            }
            Letras placar = placar(e, restam);
            for (int i = 0; i < 4; i++) {
                placar.poe(e.v, new Matrix4f().translate(0, TETO - .45f, 0).rotateY(i * Mth.HALF_PI).translate(0, 0, 3.33f), 6.2f, 1);
            }
        } finally {
            UltGl.end();
        }
    }

    // After the people: the gloves on their hands, the beams, the signs over their heads.
    public static void frente(Estado e, List<LivingEntity> gente, Vec3 arena, float yaw, float parcial) {
        UltGl.begin();
        try {
            for (LivingEntity g : gente) {
                Float quando = e.luvas.get(g.getId());
                if (quando != null && !g.isInvisible()) {
                    luvas(e, g, e.a - quando, arena, yaw, parcial);
                }
            }
            UltGl.mesh("rg_feixe", feixes, 5, UltGl.ALFA, e.v, null);
            for (LivingEntity g : gente) {
                Vec3 p = ItadoriDomain.toLocal(arena, yaw, g.getPosition(parcial));
                Float quando = e.luvas.get(g.getId());
                float q = quando == null ? -1 : e.a - quando;
                if (q > 0 && q < 1.35f) {
                    float f = su(q / .06f) * (1 - su((q - 1.05f) / .3f)) * (q < .22f && (int) (q * 25) % 2 == 1 ? .4f : 1);
                    Letras l = aviso();
                    l.poe(e.v, vira(e, p.x, p.y + g.getBbHeight() + (g == net.minecraft.client.Minecraft.getInstance().player ? .6 : 1.1), p.z), 3.6f * l.w / 48f * (1.25f + .5f * exp(-q * 14)) * (g == net.minecraft.client.Minecraft.getInstance().player ? .4f : 1), f);
                }
                float w = e.a - e.contaEm;
                if (g.getId() == e.caido && e.conta > 0 && e.conta < 4 && w >= 0 && w < .56f) {
                    numero(e.conta).poe(e.v, vira(e, p.x, p.y + 2.1, p.z), 1.5f * (1.1f + exp(-w * 16)), su(w / .04f) * (1 - su((w - .4f) / .15f)));
                }
            }
        } finally {
            UltGl.end();
        }
    }

    // Turned to the eye at this place.
    private static Matrix4f vira(Estado e, double x, double y, double z) {
        return new Matrix4f(e.vista).invert().setTranslation((float) x, (float) y, (float) z);
    }

    private static void luvas(Estado e, LivingEntity g, float q, Vec3 arena, float yaw, float parcial) {
        if (q < -.1f) {
            return;
        }
        Vec3 p = ItadoriDomain.toLocal(arena, yaw, g.getPosition(parcial));
        float k = Mth.clamp((q + .10f) / .10f, 0, 1), tam = q < 0 ? mx(3.2f, 1.12f, k * k) : 1 + .28f * exp(-q * 12);
        for (int i = 0; i < 2; i++) {
            Matrix4f braco = HandTrack.held(g, i == 0, parcial);
            if (braco == null) {
                continue;
            }
            // (the fist is 9.6 pixels down the arm, a pixel off its pivot)
            Matrix4f m = new Matrix4f().translation((float) p.x, (float) p.y, (float) p.z).rotateY(yaw * Mth.DEG_TO_RAD).mul(braco).scale(.9375f / 16).translate(i == 0 ? -1 : 1, -9.6f, 0)
                    .rotateY(q < 0 ? (1 - k) * 2.4f * (i == 0 ? 1 : -1) : 0).scale(tam);
            Vals v = new Vals().mat("modelMatrix", m).set("uNova", q < 0 ? .85f : .85f * exp(-q * 7));
            UltGl.mesh("rg_luva", i == 0 ? luvaD : luvaE, 0, UltGl.SOLIDA, e.v, v);
        }
    }

    // The ring's light on someone standing at this place, for the game's own drawing of them (the page's luzRing).
    public static float[] luz(Estado e, Vec3 w) {
        float x = (float) w.x, y = (float) w.y, z = (float) w.z, d = .80f;
        float[] c = {.05f, .055f, .08f};
        float f = passo(e.focoR, e.focoR * .62f, (float) Math.hypot(x, z - 3)) * e.foco * d;
        soma(c, 1.05f, .99f, .88f, f);
        float s = 0, to = 0;
        for (int i = 0; i < 4; i++) {
            float l = (float) Math.hypot(x - (i % 2 == 0 ? -7 : 7), z - (i < 2 ? -7 : 7));
            s += e.luzT[i] * .42f * passo(21, 3, l);
            to += e.luzT[i] * .25f;
            float px = x - (i % 2 == 0 ? -12.4f : 12.4f), pz = z - (i < 2 ? -12.4f : 12.4f), py = (y - 2) * .7f, r = (float) Math.sqrt(px * px + py * py + pz * pz);
            float q = e.luzC[i] * 1.1f / (1 + r * r * .1f) * passo(11, 3, r) * .8f;
            soma(c, i == 0 ? .35f : i == 3 ? 1.3f : 1, i == 0 ? .55f : i == 3 ? .42f : .98f, i == 0 ? 1.25f : i == 3 ? .36f : .92f, q);
        }
        soma(c, 1, .965f, .9f, Math.min(s, 1.05f) * d);
        float az = passo(15, 2, (float) Math.hypot(x + 14, z + 14)) * .5f * to * d, vm = passo(15, 2, (float) Math.hypot(x - 14, z - 14)) * .5f * to * d;
        soma(c, .08f, .26f, 1, az);
        soma(c, 1, .10f, .09f, vm);
        c[0] = mx(c[0], c[0] * .8f + .08f, e.alarme);
        c[1] = mx(c[1], c[1] * .11f, e.alarme);
        c[2] = mx(c[2], c[2] * .12f, e.alarme);
        float[] b = e.v.all("uBola"), cor = e.v.all("uCorL");
        float alc = e.v.get("uAlc"), bx = b[0] - x, by = b[1] - y - 1, bz = b[2] - z;
        soma(c, cor[0], cor[1], cor[2], e.v.get("uLuz") * .7f / (1 + (bx * bx + by * by + bz * bz) / (alc * alc) * 4));
        for (int i = 0; i < 3; i++) {
            c[i] = Math.min(1, c[i] * 1.12f);
        }
        return c;
    }

    private static void soma(float[] c, float r, float g, float b, float k) {
        c[0] += r * k;
        c[1] += g * k;
        c[2] += b * k;
    }

    private static float passo(float a, float b, float x) {
        return su((x - a) / (b - a));
    }

    // ---------- letters made of points ----------

    // 5 x 7 points, row by row.
    private static final Map<Character, String> LET = Map.ofEntries(Map.entry('A', "01110100011000111111100011000110001"), Map.entry('D', "11110100011000110001100011000111110"), Map.entry('E', "11111100001000011110100001000011111"),
            Map.entry('I', "01110001000010000100001000010001110"), Map.entry('N', "10001110011010110011100011000110001"), Map.entry('O', "01110100011000110001100011000101110"), Map.entry('R', "11110100011000111110101001001010001"),
            Map.entry('S', "01111100001000001110000010000111110"), Map.entry('C', "01110100011000010000100001000101110"), Map.entry('U', "10001100011000110001100011000101110"), Map.entry('T', "11111001000010000100001000010000100"),
            Map.entry('F', "11111100001000011110100001000010000"), Map.entry('L', "10000100001000010000100001000011111"), Map.entry('Y', "10001100010101000100001000010000100"), Map.entry('W', "10001100011000110101101011101110001"),
            Map.entry('Ó', "00010001000111010001100011000101110"), Map.entry('0', "01110100011001110101110011000101110"), Map.entry('1', "00100011000010000100001000010001110"), Map.entry('2', "01110100010000100010001000100011111"),
            Map.entry('3', "11110000010000101110000010000111110"), Map.entry('4', "00010001100101010010111110001000010"), Map.entry('5', "11111100001111000001000011000101110"), Map.entry('6', "00110010001000011110100011000101110"),
            Map.entry('7', "11111000010001000100010000100001000"), Map.entry('8', "01110100011000101110100011000101110"), Map.entry('9', "01110100011000101111000010001001100"), Map.entry(':', "00000001000010000000001000010000000"), Map.entry('!', "00100001000010000100001000000000100"));

    // Colours as ARGB.
    private static void ret(NativeImage im, int x, int y, int w, int h, int cor) {
        int abgr = cor & 0xFF00FF00 | cor >> 16 & 0xFF | (cor & 0xFF) << 16;
        for (int j = Math.max(0, y); j < Math.min(im.getHeight(), y + h); j++) {
            for (int i = Math.max(0, x); i < Math.min(im.getWidth(), x + w); i++) {
                im.setPixelRGBA(i, j, abgr);
            }
        }
    }

    private static void escreve(NativeImage im, String s, int x, int y, int cor, int e) {
        for (int i = 0; i < s.length(); i++) {
            String b = LET.get(s.charAt(i));
            for (int k = 0; b != null && k < 35; k++) {
                if (b.charAt(k) == '1') {
                    ret(im, x + (i * 6 + k % 5) * e, y + k / 5 * e, e, e, cor);
                }
            }
        }
    }

    private static int largura(String s) {
        return s.length() * 6 - 1;
    }

    private static final class Letras {
        final int w, h;
        final DynamicTexture t;
        String diz;

        Letras(int w, int h) {
            this.w = w;
            this.h = h;
            t = new DynamicTexture(new NativeImage(w, h, true));
            pontos(t);
        }

        void poe(Vals comum, Matrix4f onde, float largura, float forca) {
            if (forca < .01f) {
                return;
            }
            UltGl.mesh("rg_letra", tela, 0, UltGl.ALFA, comum, new Vals().mat("modelMatrix", onde.scale(largura / 2, largura / 2 * h / w, 1)).set("uN", w, h).set("uFo", forca).set("uIm", t.getId()));
        }
    }

    private static Letras placar(Estado e, int restam) {
        Letras l = LETRAS.computeIfAbsent("placar", k -> new Letras(72, 34));
        String diz = e.a < SINO ? "" : e.conta == 0 ? palavra("caiu") : e.conta > 0 && e.conta < 4 ? "" + e.conta : "0:" + (restam < 10 ? "0" : "") + restam;
        if (diz.equals(l.diz)) {
            return l;
        }
        l.diz = diz;
        NativeImage im = l.t.getPixels();
        ret(im, 0, 0, 72, 34, 0xFF07080C);
        ret(im, 1, 1, 35, 2, 0xFF23419F);
        ret(im, 36, 1, 35, 2, 0xFFB3262C);
        if (diz.startsWith("0:")) {
            escreve(im, "ROUND 1", 16, 6, AMARELO, 1);
            escreve(im, diz, 13, 17, 0xFFF4F1E6, 2);
        } else if (diz.length() == 1) {
            escreve(im, diz, 28, 6, AMARELO, 3);
        } else {
            int m = largura(diz) * 2 <= 70 ? 2 : 1;
            escreve(im, diz, (72 - largura(diz) * m) / 2, m == 2 ? 10 : 14, 0xFFFF5A4A, m);
        }
        l.t.upload();
        pontos(l.t);
        return l;
    }

    private static Letras aviso() {
        String s = palavra("so_soco");
        return LETRAS.computeIfAbsent("aviso " + s, k -> {
            Letras l = new Letras(largura(s) + 7, 13);
            NativeImage im = l.t.getPixels();
            ret(im, 0, 0, l.w, 13, 0xFF12090C);
            ret(im, 0, 0, l.w, 1, 0xFFB3262C);
            ret(im, 0, 12, l.w, 1, 0xFFB3262C);
            escreve(im, s, 4, 3, 0xFFFF8A78, 1);
            l.t.upload();
            pontos(l.t);
            return l;
        });
    }

    private static Letras numero(int n) {
        return LETRAS.computeIfAbsent("n" + n, k -> {
            Letras l = new Letras(9, 11);
            escreve(l.t.getPixels(), "" + n, 2, 2, AMARELO, 1);
            l.t.upload();
            pontos(l.t);
            return l;
        });
    }

    private static String palavra(String qual) {
        return I18n.get("soulsbattlegrounds.ringue." + qual).toUpperCase(Locale.ROOT);
    }

    // Each point of it whole up close.
    private static void pontos(DynamicTexture t) {
        GlStateManager._bindTexture(t.getId());
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 0);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GlStateManager._bindTexture(0);
    }

    // ---------- the canvas, 16 points a block ----------

    private static int cor(int[] c, double k) {
        return 0xFF000000 | Mth.clamp((int) (c[0] * k), 0, 255) << 16 | Mth.clamp((int) (c[1] * k), 0, 255) << 8 | Mth.clamp((int) (c[2] * k), 0, 255);
    }

    private static double suave(double x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static DynamicTexture lona() {
        int n = (int) HR * 32;
        NativeImage im = new NativeImage(n, n, false);
        UltGl.Sorte r = new UltGl.Sorte(808);
        int[] azul = {38, 74, 186}, verm = {190, 34, 40};
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double u = (x + .5) / 16 - HR, w = (y + .5) / 16 - HR, q = Math.max(Math.abs(u), Math.abs(w)), d = Math.hypot(u, w);
                double k = .93 + (r.d() - .5) * .055 - .12 * suave((UltGl.fbm(u * .55 + 40, w * .55 + 9) - .5) * 5) * suave((11 - d) / 6);
                int[] c = {222, 219, 210};
                if (q > 12.4 && q < 12.95) {
                    c = u + w < 0 ? azul : verm;
                } else if (q > 13.1 && q < 13.22) {
                    c = new int[] {40, 42, 54};
                }
                if (Math.floor((u + 14) / 7) != Math.floor((u + 14 - 1 / 16.) / 7) || Math.floor((w + 14) / 7) != Math.floor((w + 14 - 1 / 16.) / 7)) {
                    k *= .84;
                }
                if (u + w < -20.5) {
                    c = azul;
                }
                if (u + w > 20.5) {
                    c = verm;
                }
                ret(im, x, y, 1, 1, cor(c, k));
            }
        }
        // the emblem: a dashed ring ("cut here") and the fist from the front
        int m = n / 2;
        for (int y = -21; y <= 21; y++) {
            for (int x = -21; x <= 21; x++) {
                double d = Math.hypot(x, y), a = Math.atan2(y, x) / (2 * Math.PI) * 20;
                if (d > 18.4 && d < 20.4 && a - Math.floor(a) < .62) {
                    mistura(im, m + x * 4, m + y * 4, 4, 0xB3262C, .84);
                }
                if (d > 16 && d < 16.9) {
                    mistura(im, m + x * 4, m + y * 4, 4, 0x2F4FAE, .84);
                }
            }
        }
        for (int y = -24; y <= 27; y++) {
            for (int x = -25; x <= 22; x++) {
                int k = punho(x, y);
                if (k < 0) {
                    continue;
                }
                boolean beira = punho(x + 1, y) < k || punho(x - 1, y) < k || punho(x, y + 1) < k || punho(x, y - 1) < k || punho(x + 2, y) < k || punho(x, y + 2) < k;
                mistura(im, m + (x + 2) * 2, m + (y - 2) * 2, 2, 0xB3262C, beira ? .88 : .13);
            }
        }
        // old stains
        for (int i = 0; i < 46; i++) {
            double a = r.d() * 6.28, d = 2 + 9 * r.d(), x = m + Math.cos(a) * d * 16, y = m + Math.sin(a) * d * 16;
            for (int k = 0; k < 7; k++) {
                boolean e = r.d() < .5;
                int px = (int) Math.floor(x + (r.d() - .5) * 12), py = (int) Math.floor(y + (r.d() - .5) * 12);
                mistura(im, px, py, 1 + (int) (r.d() * 2), e ? 0x601E1E : 0x783C34, e ? .42 : .30);
            }
        }
        DynamicTexture t = new DynamicTexture(im);
        pontos(t);
        return t;
    }

    // The fist in outline: the wrist, the back of it, four bent fingers, the thumb over them. Which of them is here (-1 none).
    private static int punho(int x, int y) {
        double[][] p = {{-9, 14, 11, 25, 2}, {-19, -5, 17, 17, 6}, {-19, -17, -9.5, 4, 4}, {-10, -20, -.5, 3, 4}, {-1, -20, 8.5, 3, 4}, {8, -17, 17.5, 4, 4}, {-21, 0, 6, 9.5, 4.5}};
        for (int i = p.length - 1; i >= 0; i--) {
            double q = p[i][4], dx = Math.max(Math.max(p[i][0] + q - x, 0), x - p[i][2] + q), dy = Math.max(Math.max(p[i][1] + q - y, 0), y - p[i][3] + q);
            if (Math.hypot(dx, dy) < q) {
                return i;
            }
        }
        return -1;
    }

    private static void mistura(NativeImage im, int x, int y, int lado, int rgb, double k) {
        for (int j = y; j < y + lado; j++) {
            for (int i = x; i < x + lado; i++) {
                if (i < 0 || j < 0 || i >= im.getWidth() || j >= im.getHeight()) {
                    continue;
                }
                int c = im.getPixelRGBA(i, j);
                int r = (int) Mth.lerp(k, c & 0xFF, rgb >> 16 & 0xFF), g = (int) Mth.lerp(k, c >> 8 & 0xFF, rgb >> 8 & 0xFF), b = (int) Mth.lerp(k, c >> 16 & 0xFF, rgb & 0xFF);
                im.setPixelRGBA(i, j, 0xFF000000 | b << 16 | g << 8 | r);
            }
        }
    }

    private static DynamicTexture aba() {
        NativeImage im = new NativeImage(224, 24, true);
        ret(im, 0, 1, 224, 2, 0xFFB3262C);
        ret(im, 0, 21, 224, 2, 0xFFB3262C);
        escreve(im, "ROUND", 40, 8, 0xFFE9E4D8, 1);
        escreve(im, "ROUND", 152, 8, 0xFFE9E4D8, 1);
        for (int x : new int[] {16, 100, 212}) {
            ret(im, x - 5, 7, 10, 9, 0xFFB3262C);
            for (int k = 0; k < 4; k++) {
                ret(im, x - 4 + k * 2 + (k > 1 ? 1 : 0), 8, 1, 4, 0xFFE9E4D8);
            }
        }
        DynamicTexture t = new DynamicTexture(im);
        pontos(t);
        return t;
    }

    // ---------- the shapes ----------

    // Boxes in one mesh. kind: 0 canvas, 1 the rest, 2 apron, 3 lamp, 4 floor; who: the post it goes up with (0 to 3), 4 = already there
    private static final class Caixas {
        final List<float[]> pos = new ArrayList<>(), nor = new ArrayList<>(), cor = new ArrayList<>(), tipo = new ArrayList<>();

        void face(float[] a, float[] b, float[] c, float[] d, float[] n, float[] cor, int tipo, int quem) {
            for (float[] p : new float[][] {a, b, c, d}) {
                pos.add(p);
                nor.add(n);
                this.cor.add(cor);
                this.tipo.add(new float[] {tipo, quem, 0, 0});
            }
        }

        void caixa(double x, double y, double z, double w, double h, double d, float[] cor, int tipo, int quem) {
            for (int eixo = 0; eixo < 3; eixo++) {
                for (int s = -1; s <= 1; s += 2) {
                    float[] n = new float[3];
                    n[eixo] = s;
                    float[][] q = new float[4][];
                    int u = (eixo + 1) % 3, v = (eixo + 2) % 3;
                    double[] meio = {x, y, z}, lado = {w / 2, h / 2, d / 2};
                    for (int i = 0; i < 4; i++) {
                        float[] p = new float[3];
                        p[eixo] = (float) (meio[eixo] + s * lado[eixo]);
                        p[u] = (float) (meio[u] + (i == 1 || i == 2 ? lado[u] : -lado[u]));
                        p[v] = (float) (meio[v] + (i > 1 ? lado[v] : -lado[v]));
                        q[i] = p;
                    }
                    face(q[0], q[1], q[2], q[3], n, cor, tipo, quem);
                }
            }
        }

        void caixa(double x, double y, double z, double w, double h, double d, float... cor) {
            caixa(x, y, z, w, h, d, cor, 1, 4);
        }

        Mesh malha(boolean tipos) {
            int n = pos.size();
            int[] ix = new int[n / 4 * 6];
            for (int i = 0, o = 0; i < n; i += 4) {
                for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                    ix[o++] = i + k;
                }
            }
            Mesh m = new Mesh(ix).data(0, 3, junta(pos)).data(1, 3, junta(nor)).data(4, 3, junta(cor));
            return tipos ? m.data(5, 4, junta(tipo)) : m;
        }

        private static float[] junta(List<float[]> l) {
            float[] o = new float[l.size() * l.get(0).length];
            int i = 0;
            for (float[] p : l) {
                System.arraycopy(p, 0, o, i, p.length);
                i += p.length;
            }
            return o;
        }
    }

    private static final float[] AZUL = {.13f, .27f, .78f}, VERM = {.76f, .12f, .14f}, BRANCO = {.86f, .86f, .84f}, PRETO = {.055f, .058f, .08f}, FERRO = {.42f, .45f, .52f}, TRELICA = {.16f, .17f, .2f};

    private static Caixas caixas() {
        Caixas c = new Caixas();
        double e = HR + 1.1;
        c.face(new float[] {-HR, 0, -HR}, new float[] {HR, 0, -HR}, new float[] {HR, 0, HR}, new float[] {-HR, 0, HR}, new float[] {0, 1, 0}, new float[] {1, 1, 1}, 0, 4);
        for (int s = -1; s <= 1; s += 2) {
            c.caixa(0, -.15, s * (HR + e) / 2, 2 * e, .3, e - HR, .17f, .18f, .24f);
            c.caixa(s * (HR + e) / 2, -.15, 0, e - HR, .3, 2 * HR, .17f, .18f, .24f);
            c.caixa(0, (FUNDO - .3) / 2, s * (e - .1), 2 * e - .2, -FUNDO - .3, .1, PRETO, 2, 4);
            c.caixa(s * (e - .1), (FUNDO - .3) / 2, 0, .1, -FUNDO - .3, 2 * e - .2, PRETO, 2, 4);
        }
        c.caixa(0, FUNDO - .5, 0, 90, 1, 90, new float[] {.20f, .20f, .235f}, 4, 4);
        for (int i = 0; i < 4; i++) {
            int a = i % 2 == 0 ? -1 : 1, b = i < 2 ? -1 : 1;
            float[] cor = i == 0 ? AZUL : i == 3 ? VERM : BRANCO;
            double x = a * HR, z = b * HR;
            c.caixa(x, ALT / 2 - .3, z, .75, ALT + .6, .75, FERRO, 1, i);
            c.caixa(x, ALT + .12, z, .95, .24, .95, cor, 1, i);
            for (float y : CORDAS) {
                c.caixa(x - a * .58, y, z - b * .58, .62, .56, .62, cor, 1, i);
                c.caixa(x - a * .3, y, z - b * .3, .5, .16, .5, new float[] {.7f, .7f, .74f}, 1, i);
            }
        }
        for (int a = -1; a <= 1; a += 2) {
            for (int k = 0; k < 3; k++) {
                c.caixa(a * (e + .45 + .5 * k), FUNDO + .42 * (3 - k) / 2, a * (HR - 2.6), .5, .42 * (3 - k), 2.4, k > 0 ? FERRO : a < 0 ? AZUL : VERM);
            }
        }
        // what holds the lamps, and the four sided scoreboard
        for (int s = -1; s <= 1; s += 2) {
            for (double y : new double[] {TETO + 1.2, TETO + 2.2}) {
                c.caixa(0, y, s * 7, 15, .22, .22, TRELICA);
                c.caixa(s * 7, y, 0, .22, .22, 15, TRELICA);
            }
            for (double k = -7; k <= 7; k += 1.75) {
                c.caixa(k, TETO + 1.7, s * 7, .14, 1, .14, TRELICA);
                c.caixa(s * 7, TETO + 1.7, k, .14, 1, .14, TRELICA);
            }
            for (int t = -1; t <= 1; t += 2) {
                c.caixa(s * 7, TETO + .75, t * 7, 2.2, .7, 2.2, .13f, .14f, .17f);
                for (double i = -.5; i < 1; i++) {
                    for (double j = -.5; j < 1; j++) {
                        c.caixa(s * 7 + i, TETO + .36, t * 7 + j, .8, .12, .8, new float[] {1, .97f, .9f}, 3, 4);
                    }
                }
                c.caixa(s * 2.6, TETO + 1.9, t * 2.6, .12, 1.6, .12, TRELICA);
            }
        }
        c.caixa(0, TETO - .4, 0, 6.6, 3.5, 6.6, .075f, .08f, .1f);
        return c;
    }

    private static Mesh luva(int lado) {
        Caixas c = new Caixas();
        float[] v = {.80f, .075f, .085f}, b = {.90f, .89f, .86f};
        c.caixa(0, 3.4, 0, 5.2, 2.2, 5.2, b);
        c.caixa(0, 2.1, 0, 5.4, .6, 5.4, .16f, .16f, .19f);
        c.caixa(0, -.4, .2, 6.6, 5, 6.2, v);
        c.caixa(0, -1.2, .6, 5.6, 5, 7.2, v);
        c.caixa(0, -3.2, .5, 5.4, 1.4, 5.4, v);
        c.caixa(lado * 3.4, .3, 1.6, 2.2, 3.4, 3, v);
        c.caixa(0, 3.4, 2.75, 2.6, 1.0, .3, v);
        return c.malha(false);
    }

    private static Mesh cordas() {
        int n = 56, m = 6, o = 0;
        float[] p = new float[(n + 1) * (m + 1) * 3];
        int[] ix = new int[n * m * 6];
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= m; j++) {
                int k = i * (m + 1) + j;
                p[k * 3] = i / (float) n;
                p[k * 3 + 1] = j / (float) m;
                if (i < n && j < m) {
                    for (int q : new int[] {k, k + 1, k + m + 1, k + 1, k + m + 2, k + m + 1}) {
                        ix[o++] = q;
                    }
                }
            }
        }
        float[] a = new float[64], c = new float[48];
        float[][] cor = {{.13f, .27f, .80f}, {.88f, .88f, .86f}, {.88f, .88f, .86f}, {.80f, .12f, .14f}};
        for (int i = 0; i < 16; i++) {
            a[i * 4] = i / 4;
            a[i * 4 + 1] = CORDAS[i % 4];
            a[i * 4 + 2] = i / 4f;
            System.arraycopy(cor[i % 4], 0, c, i * 3, 3);
        }
        return new Mesh(ix).data(0, 3, p).each(3, 4, a).each(4, 3, c);
    }

    private static Mesh feixes() {
        Mesh t = UltGl.tube(28, 6);
        t.molda(p -> p[1] = .5f - p[1]);
        return t.each(3, 4, -7, TETO + .3f, -7, 0, 7, TETO + .3f, -7, 1, -7, TETO + .3f, 7, 2, 7, TETO + .3f, 7, 3, 0, TETO - 2.2f, 3, 4);
    }

    private static void malhas() {
        if (ringue != null) {
            return;
        }
        ringue = caixas().malha(true);
        cordas = cordas();
        feixes = feixes();
        luvaD = luva(1);
        luvaE = luva(-1);
        tela = UltGl.quad();
        bola = UltGl.sphere(24, 16);
        lona = lona();
        aba = aba();
    }

    // ---------- without the shaders ----------

    // The ring in plain colours: each box's corners, colour and side light (x, y, z, r, g, b), four to a face.
    public static List<float[]> simples() {
        Caixas c = caixas();
        for (int s = 0; s < 4; s++) {
            for (int k = 0; k < 4; k++) {
                float[] cor = k == 0 ? AZUL : k == 3 ? VERM : BRANCO;
                boolean x = s % 2 == 0;
                double la = s < 2 ? -HR : HR;
                c.caixa(x ? 0 : la, CORDAS[k], x ? la : 0, x ? 2 * HR - 1.4 : .27, .27, x ? .27 : 2 * HR - 1.4, cor);
            }
        }
        List<float[]> l = new ArrayList<>();
        for (int i = 0; i < c.pos.size(); i++) {
            float[] p = c.pos.get(i), q = c.cor.get(i);
            float k = c.nor.get(i)[1] > .5f ? .85f : c.nor.get(i)[2] != 0 ? .7f : .55f;
            l.add(new float[] {p[0], p[1], p[2], q[0] * k, q[1] * k, q[2] * k});
        }
        return l;
    }
}
