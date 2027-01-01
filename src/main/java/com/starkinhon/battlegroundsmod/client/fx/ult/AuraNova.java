// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.Aura;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.Mescla;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

// The auras of the page Stark approved on 2026-12-31 (forja/auras-novas): Kaioken, the golden one, Freeza's full power, the ki
// of the souls in the air and the flight's comet. Each is a flame standing in the world, never turned to the eye. client/fx/AuraFx
// says every frame which ones are lit; here they are drawn. A flame costs little: a small picture (au_guia) finds where along
// each line of sight it is deepest, and the full size one (au_chama) works it out only there, once for the half behind the body
// and once for the half in front. Where this can't run (low quality, shader packs) AuraFx keeps the aura it had.
public final class AuraNova {
    // The page's FORMA: how each one is shaped.
    public enum Tipo {
        OURO(0, 3.5f, 1.14f, 11, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0, .62f),
        KAIO(1, 3.3f, 1.05f, 9, 1.2f, .78f, -.12f, .50f, .62f, .40f, .80f, -.42f, 0, .30f, .95f),
        FREEZA(1, 3.7f, .92f, 9, 1.2f, .85f, .55f, .34f, .62f, .21f, 1.15f, 1.25f, 15, .20f, .80f),
        KI(0, 3.1f, 1.06f, 6, .62f, .50f, 0, 0, 0, 1, 1, 0, 0, 0, .62f);

        final int modo, vale;
        final float h, l, rit, vel, den, topo, ling, dens, incl, raio;
        // what never changes in it
        final Vals fixo;

        Tipo(int modo, float h, float l, float rit, float vel, float den, float abre, float topo, float ling, float dens, float fino, float incl, int vale, float cupu, float cob) {
            this.modo = modo;
            this.vale = vale;
            this.h = h;
            this.l = l;
            this.rit = rit;
            this.vel = vel;
            this.den = den;
            this.topo = topo;
            this.ling = ling;
            this.dens = dens;
            this.incl = incl;
            raio = l * (1.2f + 1.6f * Math.max(incl, 0) * (vale > 0 ? 1 : 0)) + .85f;
            fixo = new Vals().set("uH", h).set("uL", l).set("uRit", rit).set("uVel", vel).set("uDen", den).set("uModo", modo).set("uAbre", abre).set("uFino", fino)
                    .set("uIncl", incl).set("uVale", vale).set("uCupu", cupu).set("uCob", cob).set("uSem", 7.1f).set("uYc", 1);
        }
    }

    // The page's COR: the three tones of the flame and its light.
    public enum Cor {
        OURO(0xfffbd6, 0xffe14a, 0xffab1c, 1, .74f, .26f),
        KAIO(0xff9c78, 0xff2416, 0xd80410, 1, .22f, .12f),
        FREEZA(0xfbeeff, 0xc06cff, 0x7f1cf0, .72f, .32f, 1),
        ROXO(0xfff2ff, 0xd58cff, 0xb040ff, .7f, .3f, 1),
        ROSA(0xffffff, 0xffb0ea, 0xff55cc, 1, .4f, .8f),
        AZUL(0xffffff, 0x9fe0ff, 0x3fa4ff, .35f, .7f, 1),
        BRANCO(0xffffff, 0xe6f6ff, 0xa8d8f8, .75f, .9f, 1),
        VERDE(0xffffff, 0xd8ffb0, 0x86e860, .6f, 1, .5f),
        LARANJA(0xfffbe8, 0xffd9a0, 0xffa050, 1, .7f, .4f);

        final float[] a, b, c, luz;

        Cor(int a, int b, int c, float... luz) {
            this.a = rgb(a);
            this.b = rgb(b);
            this.c = rgb(c);
            this.luz = luz;
        }

        private static float[] rgb(int h) {
            return new float[] {(h >> 16 & 255) / 255f, (h >> 8 & 255) / 255f, (h & 255) / 255f};
        }

        Vals em(Vals v) {
            return v.set("cA", a).set("cB", b).set("cC", c);
        }

        // By the ki's colour (Db).
        public static Cor de(int db) {
            return switch (db) {
                case Db.KAME, Db.KAME_W, Db.BLUE, Db.BIG_BANG -> AZUL;
                case Db.GOLD, Db.GOLD_W -> OURO;
                case Db.RED, Db.RED_W -> KAIO;
                case Db.PURPLE -> ROXO;
                case Db.PINK, Db.PINK_W -> ROSA;
                case Db.GREEN -> VERDE;
                case Db.ORANGE -> LARANJA;
                default -> BRANCO;
            };
        }

        // By who flies.
        public static Cor de(Entity e) {
            if (e instanceof Player) {
                return BRANCO;
            }
            return switch (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath()) {
                case "goku" -> AZUL;
                case "vegeta" -> OURO;
                case "piccolo" -> VERDE;
                case "kuririn" -> LARANJA;
                case "freeza" -> ROSA;
                default -> BRANCO;
            };
        }
    }

    // One flame of this frame. tipo null = the comet.
    private static final class Chama {
        Tipo tipo;
        Cor cor;
        Vec3 p;
        LivingEntity corpo;
        int dono;
        boolean minha;
        // seconds since it was lit; size; 1 lit to 0 out; the heart's beat; 1 in the air; strength of the comet
        double s;
        float tam, g, pul, ar, forca, noCorpo;
        Vector3f leva, eixo;
        double longe;
    }

    private static final int LARG = 1024, ALT = 512;
    private static final double PERTO_CORPO = 24, BRILHA = 40;
    private static final List<Chama> FILA = new ArrayList<>();
    private static final Mesh CAIXA = UltGl.cube(), CONES_CHAO = cones(110), CONES_ALTO = cones(30), CONES_VOO = cones(84), BOLA = UltGl.sphere(64, 40);
    private static final float[] LG = new float[120], PT = new float[2];
    private static TextureTarget guia;
    private static LuaPele.Luz luz;
    private static double luzAte;

    private AuraNova() {
    }

    // the tests' switch (/devc aura antiga): the aura it had, to see the two at the same moment
    public static boolean antiga;

    public static boolean on() {
        return !antiga && UltCena.on();
    }

    // An aura that stands on (or floats round) someone. leva: which way and how far its top leans, in blocks.
    public static void chama(Entity e, Tipo tipo, Cor cor, Vec3 pes, double s, float tam, float g, float pul, float ar, Vector3f leva, boolean minha) {
        if (g <= .01f || s < 0) {
            return;
        }
        Chama c = nova(e, cor, pes, s, g, minha);
        c.tipo = tipo;
        c.tam = tam;
        c.pul = pul;
        c.ar = ar;
        c.leva = leva;
        c.noCorpo = g * (tipo == Tipo.KAIO ? .75f + .31f * pul : tipo == Tipo.KI ? .5f : 1);
        FILA.add(c);
    }

    // The comet of someone lying in the air. eixo: against the way he goes; curva: how the tail lags in a turn.
    public static void cometa(Entity e, Cor cor, Vec3 meio, Vector3f eixo, double s, float g, float forca, Vector3f curva, boolean minha) {
        if (g <= .01f || s < 0) {
            return;
        }
        Chama c = nova(e, cor, meio, s, g, minha);
        c.eixo = eixo;
        c.forca = forca;
        c.leva = curva;
        c.tam = 1;
        c.noCorpo = g * .8f;
        FILA.add(c);
    }

    private static Chama nova(Entity e, Cor cor, Vec3 p, double s, float g, boolean minha) {
        Chama c = new Chama();
        c.cor = cor;
        c.p = p;
        c.s = s;
        c.g = g;
        c.minha = minha;
        c.dono = e == null ? UltCena.NINGUEM : e.getId();
        c.corpo = e instanceof LivingEntity l && !l.isInvisible() ? l : null;
        return c;
    }

    // The strongest one's light on the ground and the walls, from the frame before (the light goes under everything).
    public static LuaPele.Luz luz() {
        return luz != null && Tinta.agora() < luzAte ? luz : null;
    }

    public static void clear() {
        FILA.clear();
        luz = null;
    }

    // ---------- the frame ----------

    private static final Matrix4f VISTA = new Matrix4f(), PROJ = new Matrix4f();

    public static void render(Vec3 cam) {
        if (FILA.isEmpty()) {
            return;
        }
        List<Chama> fila = new ArrayList<>(FILA);
        FILA.clear();
        if (!on() || UltCena.coberto()) {
            return;
        }
        double t = Tinta.agora();
        for (Chama c : fila) {
            c.longe = c.p.distanceTo(cam);
        }
        fila.sort((a, b) -> Double.compare(b.longe, a.longe));
        Vals v = Tinta.prepara(t);
        VISTA.set(RenderSystem.getModelViewMatrix());
        PROJ.set(RenderSystem.getProjectionMatrix());
        // everything is placed from the eye
        v.set("uCam", 0, 0, 0).mat("viewMatrix", VISTA).set("uK", (float) (t % 1800)).set("uPas", FxConfig.effectQuality() > 1 ? 10 : 8);
        ilumina(fila, t);
        // where on the screen they are, with room for the glow round them; those off it are left out
        float[] tudo = {1, 1, 0, 0};
        boolean perto = false;
        List<Chama> vistas = new ArrayList<>();
        for (Chama c : fila) {
            float alto = c.tipo == null ? 9 : c.tipo.h * 1.45f * c.tam * 1.7f;
            float[] onde = UltCena.quadro(VISTA, PROJ, c.p.subtract(cam).add(0, c.tipo == null ? 0 : alto * .4, 0), alto);
            if (onde == null) {
                onde = new float[] {0, 0, 1, 1};
            } else if (onde[2] <= onde[0] || onde[3] <= onde[1]) {
                continue;
            }
            vistas.add(c);
            if (!c.minha && c.longe < BRILHA) {
                perto = true;
                tudo = new float[] {Math.min(tudo[0], onde[0]), Math.min(tudo[1], onde[1]), Math.max(tudo[2], onde[2]), Math.max(tudo[3], onde[3])};
            }
        }
        if (vistas.isEmpty()) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            tudo[i] = Mth.clamp(tudo[i] + (i < 2 ? -.04f : .04f), 0, 1);
        }
        boolean brilha = perto && FxConfig.effectQuality() > 1 && FxConfig.get(FxConfig.BLOOM);
        UltGl.begin();
        try {
            // the far ones straight on the picture, the near ones with the page's glow
            onde(null);
            boolean aberto = false;
            for (Chama c : vistas) {
                if (brilha && !aberto && c.longe < BRILHA) {
                    aberto = true;
                    abre(tudo);
                }
                Mescla.de(null);
                Mescla.de(c.dono);
                Mescla.marca();
                UltCena.afunda(c.dono);
                desenha(c, v, cam, t);
            }
            UltGl.solta();
            if (aberto) {
                fecha(v, tudo, vistas.get(vistas.size() - 1).cor == Cor.KAIO ? 1 : 0);
            }
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("The auras failed to draw", e);
            clear();
            UltGl.falhou();
        } finally {
            RenderSystem.disableScissor();
            UltGl.end();
        }
    }

    // ---------- the page's glow, only on the piece of the screen where they are ----------

    private static TextureTarget mundo, luzes;
    private static RenderTarget saida;

    private static void onde(RenderTarget t) {
        saida = t == null ? Minecraft.getInstance().getMainRenderTarget() : t;
    }

    // A copy of the world to know what was there, another with room for light over 1 to draw on, sharing the world's depth.
    private static void abre(float[] tudo) {
        RenderTarget tela = Minecraft.getInstance().getMainRenderTarget();
        mundo = UltGl.fit(mundo, tela.width, tela.height, false);
        luzes = UltGl.fit(luzes, tela.width, tela.height, false);
        UltCena.tesoura(tela.width, tela.height, tudo);
        UltGl.copia(tela, mundo);
        UltGl.copia(tela, luzes);
        RenderSystem.disableScissor();
        luzes.bindWrite(true);
        GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, tela.getDepthTextureId(), 0);
        onde(luzes);
    }

    // cru: 1 when the nearest is red, whose light keeps its colour (as on the page)
    private static void fecha(Vals v, float[] tudo, float cru) {
        RenderTarget tela = Minecraft.getInstance().getMainRenderTarget();
        // the picture stops sharing the depth before that one is on again
        luzes.bindWrite(true);
        GlStateManager._glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, 0, 0);
        int brilho = UltCena.brilho(luzes.getColorTextureId(), tela.width, tela.height, v, .8f, true, mundo.getColorTextureId(), tudo);
        onde(null);
        tela.bindWrite(true);
        UltCena.tesoura(tela.width, tela.height, tudo);
        UltGl.texture("uA", luzes.getColorTextureId());
        UltGl.texture("uB", brilho);
        UltGl.texture("uC", mundo.getColorTextureId());
        UltGl.screen("au_sai", v, new Vals().set("uK", .27f).set("uCru", cru), false);
        RenderSystem.disableScissor();
    }

    private static void desenha(Chama c, Vals comum, Vec3 cam, double t) {
        boolean voo = c.tipo == null;
        double s = c.s;
        float est = (float) (Math.exp(-s * (voo ? 5 : 4.5)) * Math.min(1, s / .03));
        float px = (float) (c.p.x - cam.x), py = (float) (c.p.y - cam.y), pz = (float) (c.p.z - cam.z);
        Vals v = new Vals().junta(comum);
        c.cor.em(v);
        v.set("uPe", px, py, pz).set("uEst", est).set("uG", c.g).set("uPul", c.pul);
        float tam, y0, y1, raio;
        if (voo) {
            tam = 1;
            Vector3f y = new Vector3f(c.eixo).normalize(), x = Math.abs(y.y) > .95f ? new Vector3f(0, 0, 1) : new Vector3f(0, 1, 0);
            x.fma(-x.dot(y), y).normalize();
            Vector3f z = new Vector3f(x).cross(y);
            raio = 2;
            y0 = -2.4f;
            y1 = (2.2f + 3.4f * c.forca) * (1 + .3f * est) + .8f;
            v.set("uBX", x.x, x.y, x.z).set("uBY", y.x, y.y, y.z).set("uBZ", z.x, z.y, z.z).set("uEixo2", y.x, y.y, y.z).set("uForca", c.forca).set("uRit", 13)
                    .set("uSem", 7.1f).set("uYc", .4f).set("uLeva", c.leva.x, c.leva.y, c.leva.z);
        } else {
            Tipo f = c.tipo;
            v.junta(f.fixo);
            tam = c.tam * (float) (s < .05 ? .4 + 1.3 * s / .05 : 1 + .7 * Math.exp(-4.5 * (s - .05))) * (.8f + .2f * c.g);
            linguas(f, t % 1800, est, c.pul);
            float k = 1.6f / (f.h * f.h);
            raio = f.raio + c.leva.length() * 1.6f;
            y0 = -.27f * f.h;
            y1 = f.h * 1.45f;
            v.set("uBX", 1, 0, 0).set("uBY", 0, 1, 0).set("uBZ", 0, 0, 1).set("uEixo2", 0, 1, 0).set("uForca", 1).set("uAr", c.ar).set("uLeva", c.leva.x * k, c.leva.y * k, c.leva.z * k)
                    .set("uPt", PT).set("uLg", LG);
        }
        v.set("uTam", tam).set("uLim", raio, y0, y1);
        // ponta: how much the comet is seen along its length (1 = right from behind or ahead). It is short on the screen and deep
        // along the line of sight then, so the small picture needs more points and more steps. tras: seen from behind (the
        // eye is inside the tail) or from ahead, the crown takes the volume's place (au_coroa).
        float ponta = 0, tras = 0;
        if (voo) {
            float o = -new Vector3f(px, py, pz).dot(new Vector3f(c.eixo).normalize()) / (float) Math.max(.01, c.longe), q;
            ponta = Math.min(1, Math.abs(o));
            q = Mth.clamp((ponta - .5f) / .22f, 0, 1);
            tras = q * q * (3 - 2 * q);
            v.set("uTras", tras).set("uPas", Math.round((FxConfig.effectQuality() > 1 ? 10 : 8) + 4 * ponta * ponta));
        }

        if (c.corpo != null && !c.minha && c.longe < PERTO_CORPO && c.noCorpo > .02f) {
            CORPO.desenha(c, comum, cam);
        }
        // far away a few of the little ones are enough
        int parte = c.longe > 40 ? 3 : c.longe > 20 ? 2 : 1;
        if (!voo && c.ar < .98f) {
            UltGl.mesh("au_lingua", CONES_CHAO, 110 / parte, UltGl.ANVERSO, v, new Vals().set("uVoo", 0).set("uG", c.g * (1 - c.ar)));
        }
        if (c.minha) {
            return;
        }
        boolean feito = tras < .98f && guia(voo ? "au_voo_guia" : "au_guia", v, c, (y1 - y0) * tam * (1 - ponta) + 4.5f * ponta);
        String tinta = voo ? "au_voo" : "au_chama";
        if (feito) {
            UltGl.mesh(tinta, CAIXA, 0, UltGl.VERSO, v, new Vals().set("uFr", 0));
        }
        if (tras > .02f) {
            UltGl.mesh("au_coroa", CAIXA, 0, UltGl.VERSO, v, null);
        }
        if (voo) {
            UltGl.mesh("au_lingua", CONES_VOO, 84 / parte, UltGl.ANVERSO, v, new Vals().set("uVoo", 1));
        } else {
            UltGl.mesh("au_lingua", CONES_ALTO, 30 / parte, UltGl.ANVERSO, v, new Vals().set("uVoo", -1));
        }
        double k = s / .35;
        if (k < 1) {
            float abre = (float) (1 - Math.pow(1 - k, 3)), r = voo ? .5f + 3 * abre : (.5f + 3.2f * abre) * c.tam;
            UltGl.mesh("au_estouro", BOLA, 0, UltGl.ALFA, v, new Vals().mat("modelMatrix", new Matrix4f().translation(px, py + (voo ? 0 : c.tam), pz).scale(r)).set("uK", (float) s)
                    .set("uA", (float) ((1 - k) * (1 - k) * (voo ? .9 : 1)) * c.g));
            if (!voo && c.tipo != Tipo.KI) {
                ScreenFx.holdWarp(c.p.add(0, 1.2, 0), c.tipo == Tipo.FREEZA ? 7 : c.tipo == Tipo.OURO ? 6 : 4, (float) (.3 * (1 - k)), 0, new Vec3(0, 1, 0), (float) s);
            }
        }
        if (feito) {
            UltGl.mesh(tinta, CAIXA, 0, UltGl.VERSO, v, new Vals().set("uFr", 1));
        }
    }

    // The small picture: always about as many points for the flame's height, near or far, so it costs the same from anywhere.
    private static boolean guia(String shader, Vals v, Chama c, float altura) {
        RenderTarget tela = saida;
        int w = tela.width, h = tela.height;
        float px = h * altura * PROJ.m11() / (2 * (float) Math.max(1, c.longe)), pontos = (FxConfig.effectQuality() > 1 ? 130 : 100) * (c.tipo == null ? 1.6f : 1);
        float k = Math.min(Math.min(1, pontos / px), Math.min(LARG / (float) w, ALT / (float) h));
        int gw = Math.max(2, Mth.ceil(w * k)), gh = Math.max(2, Mth.ceil(h * k));
        gw = Math.min(gw, LARG);
        gh = Math.min(gh, ALT);
        guia = UltGl.fit(guia, LARG, ALT, false);
        guia.bindWrite(false);
        RenderSystem.viewport(0, 0, gw, gh);
        RenderSystem.enableScissor(0, 0, gw, gh);
        RenderSystem.clearColor(-9, 1, -9, 1);
        RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
        RenderSystem.disableScissor();
        UltGl.semNevoa(() -> UltGl.mesh(shader, CAIXA, 0, UltGl.FUNDO, v, null));
        RenderSystem.clearColor(0, 0, 0, 0);
        tela.bindWrite(true);
        UltGl.texture("uE", guia.getColorTextureId());
        v.set("uGu", gw / (float) w, gw, gh, gh / (float) h);
        return true;
    }

    // ---------- each tongue's dice (aura_nova.js linguas) ----------

    private static double fr(double a) {
        return a - Math.floor(a);
    }

    private static double hs(double a, double b) {
        return fr(Math.sin(a * 37.1 + b * 17.3 + 5.7) * 4375.5);
    }

    private static double dado(int i, double k) {
        k += i * .37;
        double n = Math.floor(k), q = Mth.clamp((k - n - .35) / .65, 0, 1), e = q * q * (3 - 2 * q);
        return .26 + .60 * (hs(i, n) * (1 - e) + hs(i, n + 1) * e);
    }

    private static void linguas(Tipo f, double relogio, float est, float pul) {
        double k = relogio * f.rit;
        if (f.modo == 0) {
            PT[0] = (float) dado(3, k);
            PT[1] = (float) dado(8, k);
            return;
        }
        int n = f.incl < 0 ? 8 : f.vale;
        for (int i = 0; i < n; i++) {
            double r1 = fr(Math.sin(i * 37.1 + 3) * 91.7), r2 = fr(Math.sin(i * 71.7 + 1) * 57.3), r3 = fr(Math.sin(i * 19.3 + 8) * 133.1), a = (i + .62 * r1) / n * 6.2831853;
            double meio = f.incl < 0 && i > n - 1.5 ? .12 : 1, b = f.l * (.66 + .12 * r3) * meio;
            int o = i * 8;
            LG[o] = (float) -Math.cos(a);
            LG[o + 1] = (float) -Math.sin(a);
            LG[o + 2] = (float) b;
            LG[o + 3] = (float) (b * f.incl * (1 + .5 * r2) / f.h);
            LG[o + 4] = (float) (f.h * (f.topo + f.ling * (.35 * r2 + .65 * dado(i, k))) * (meio < .5 ? 1.22 : 1) * (1 + .12 * pul + .4 * est));
            LG[o + 5] = (float) (f.dens * (.75 + .5 * r3) * (1 + .3 * est));
            LG[o + 6] = (float) ((relogio * (5 + 3 * r1) * f.vel - i * 2.1) % 62.831853);
            LG[o + 7] = (float) (1.7 + r3);
        }
    }

    // ---------- the light ----------

    private static void ilumina(List<Chama> fila, double t) {
        luz = null;
        double melhor = 0;
        for (Chama c : fila) {
            double e = Math.exp(-c.s * 5), f, alc, sobe = 1.1;
            if (c.tipo == null) {
                f = .5;
                alc = 4;
                sobe = 0;
            } else if (c.tipo == Tipo.KAIO) {
                f = (.5 + .12 * Mth.clamp((c.tam - 1.15) / .225, 0, 2) + .5 * e) * (.94 + .06 * Math.sin(t * 21) + .125 * c.pul);
                alc = 3.2 * c.tam;
            } else if (c.tipo == Tipo.FREEZA) {
                f = .62 + .5 * e;
                alc = 4.6;
            } else if (c.tipo == Tipo.OURO) {
                f = .6 + .5 * e;
                alc = 4.2;
            } else {
                f = .4;
                alc = 4;
                sobe = 1;
            }
            double nota = f * c.g / (1 + c.longe * .05);
            Luzes.aura(c.p.add(0, sobe, 0), c.cor.luz, (float) (f * c.g), (float) alc, c.dono);
            // high over the ground there is nothing for it to light
            if (nota <= melhor || c.longe > 64 || c.corpo == null || c.p.y - c.corpo.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(c.p.x), Mth.floor(c.p.z)) > alc * 1.9) {
                continue;
            }
            melhor = nota;
            luz = new LuaPele.Luz(c.p.add(0, sobe, 0), c.cor.luz, (float) (f * c.g), (float) (alc * 1.9));
            luzAte = t + .25;
        }
    }

    // ---------- the body's edges ----------

    // The body as it is posed this frame, in arrays that are kept from one to the next.
    private static final class Corpo implements VertexConsumer {
        private float[] p = new float[4096 * 3], n = new float[4096 * 3], uv = new float[4096 * 2], bd = new float[4096 * 4];
        private int q;
        private Mesh malha;
        private int cabe;
        private Vector3f de = new Vector3f();

        void desenha(Chama c, Vals comum, Vec3 cam) {
            float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            Vec3 pes = c.corpo.getPosition(partial), rel = pes.subtract(cam);
            q = 0;
            de = rel.toVector3f();
            Aura.copia(c.corpo, rel, partial, this);
            int faces = q / 4;
            if (faces == 0) {
                return;
            }
            for (int i = 0; i < faces; i++) {
                int a = i * 4;
                float w = lado(a, a + 1), h = lado(a, a + 3);
                for (int j = 0; j < 4; j++) {
                    int o = (a + j) * 4;
                    bd[o] = j == 1 || j == 2 ? 1 : 0;
                    bd[o + 1] = j > 1 ? 1 : 0;
                    bd[o + 2] = w;
                    bd[o + 3] = h;
                }
            }
            if (malha == null || cabe < p.length / 12) {
                if (malha != null) {
                    malha.free();
                }
                cabe = p.length / 12;
                int[] ix = new int[cabe * 6];
                for (int i = 0; i < cabe; i++) {
                    int o = i * 6, a = i * 4;
                    ix[o] = ix[o + 3] = a;
                    ix[o + 1] = a + 1;
                    ix[o + 2] = ix[o + 4] = a + 2;
                    ix[o + 5] = a + 3;
                }
                malha = new Mesh(ix).data(0, 3, p).data(1, 3, n).data(2, 2, uv).data(4, 4, bd);
            }
            malha.change(0, q * 3);
            malha.change(1, q * 3);
            malha.change(2, q * 2);
            malha.change(4, q * 4);
            malha.usa = faces * 6;
            UltGl.texture("uSkin", Olhos.pele(c.corpo));
            Vals v = c.cor.em(new Vals().set("uA", c.noCorpo));
            Tinta.olho(v, pes, cam);
            UltGl.mesh("au_corpo", malha, 0, UltGl.ANVERSO, comum, v.mat("modelMatrix", new Matrix4f()));
        }

        // an edge's length in the skin's pixels (a body is drawn at 15/16 of its size)
        private float lado(int a, int b) {
            float x = p[a * 3] - p[b * 3], y = p[a * 3 + 1] - p[b * 3 + 1], z = p[a * 3 + 2] - p[b * 3 + 2];
            return Math.max(1, Math.round(Mth.sqrt(x * x + y * y + z * z) * 16 / .9375f - .4f));
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if (q * 3 + 3 > p.length) {
                p = Arrays.copyOf(p, p.length * 2);
                n = Arrays.copyOf(n, n.length * 2);
                uv = Arrays.copyOf(uv, uv.length * 2);
                bd = Arrays.copyOf(bd, bd.length * 2);
            }
            p[q * 3] = x - de.x;
            p[q * 3 + 1] = y - de.y;
            p[q * 3 + 2] = z - de.z;
            q++;
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            uv[q * 2 - 2] = u;
            uv[q * 2 - 1] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            n[q * 3 - 3] = x;
            n[q * 3 - 2] = y;
            n[q * 3 - 1] = z;
            return this;
        }
    }

    private static final Corpo CORPO = new Corpo();

    // ---------- shapes ----------

    // Cones of radius 1 and height 1, open below: the shader gives each its place, size and life by its number (iA).
    private static Mesh cones(int n) {
        int w = 9, h = 10, q = 0;
        float[] p = new float[(w + 1) * (h + 1) * 3], cada = new float[n];
        int[] ix = new int[w * h * 6];
        for (int j = 0; j <= h; j++) {
            for (int i = 0; i <= w; i++) {
                double a = i / (double) w * Math.PI * 2, r = 1 - j / (double) h;
                int o = j * (w + 1) + i;
                p[o * 3] = (float) (Math.sin(a) * r);
                p[o * 3 + 1] = j / (float) h;
                p[o * 3 + 2] = (float) (Math.cos(a) * r);
                if (i < w && j < h) {
                    ix[q++] = o;
                    ix[q++] = o + 1;
                    ix[q++] = o + w + 1;
                    ix[q++] = o + 1;
                    ix[q++] = o + w + 2;
                    ix[q++] = o + w + 1;
                }
            }
        }
        for (int i = 0; i < n; i++) {
            cada[i] = (i + .5f) / n;
        }
        return new Mesh(ix).data(0, 3, p).each(9, 1, cada);
    }
}
