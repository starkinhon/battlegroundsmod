// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.ClientHeights;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.shig.AbsorbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShigPecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShigPecas.Raios;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShigPecas.Traco;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.shigaraki.Shigaraki;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Shigaraki as the anime draws him (forja/shigaraki-remake, the page Stark approved 2026-12-30: "pode passar tudo"): the Z that
// lands and the one that misses, the X, the C, the V, the B and the three stolen powers. What happens and when still comes from
// the server, message by message; this is only how it looks. A scene is one of those moments: a place in the world with him
// looking down +z, as on the page, and the pieces it throws (ShigPecas). The blocks are ShigBlocos, the tentacles ShigTenta, the
// flesh of the Shift+Z ShigCarne. Where this can't run (low quality, shader packs) client/fx/shig keeps the look it had; the End
// of the World is always its own.
public final class ShigPele {
    private static final int MAX = 40;
    private static final double VISTA = 110;

    private ShigPele() {
    }

    public static boolean on() {
        return UltCena.on();
    }

    public static boolean active() {
        return !CENAS.isEmpty() || !ROUBOS.isEmpty() || !GUARDADOS.isEmpty() || !VIDROS.isEmpty() || ShigBlocos.active() || ShigCarne.active();
    }

    public static void clear() {
        CENAS.forEach(Cena::solta);
        CENAS.clear();
        ROUBOS.clear();
        GUARDADOS.clear();
        VIDROS.clear();
        ShigBlocos.clear();
        ShigCarne.clear();
    }

    public static void tick() {
        ShigBlocos.tick();
        vidros();
        ShigCarne.tick();
    }

    // ---------- how it is seen ----------

    private static final Matrix4f VISAO = new Matrix4f(), PROJ = new Matrix4f(), INV = new Matrix4f();
    private static float hora;

    private static Vec3 lado(Vec3 f) {
        Vec3 x = new Vec3(0, 1, 0).cross(f);
        return x.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : x.normalize();
    }

    // A place o looked at as if f were its +z (null: the world's own axes).
    static void olho(Vals v, Vec3 o, Vec3 f, Vec3 cam) {
        Vec3 r = o.subtract(cam);
        Matrix4f m = new Matrix4f(VISAO);
        Vec3 c = r.scale(-1);
        if (f == null) {
            m.translate((float) r.x, (float) r.y, (float) r.z);
        } else {
            Vec3 x = lado(f), y = f.cross(x);
            m.mul(new Matrix4f((float) x.x, (float) x.y, (float) x.z, 0, (float) y.x, (float) y.y, (float) y.z, 0, (float) f.x, (float) f.y, (float) f.z, 0, (float) r.x, (float) r.y,
                    (float) r.z, 1));
            c = new Vec3(c.dot(x), c.dot(y), c.dot(f));
        }
        v.set("uCam", (float) c.x, (float) c.y, (float) c.z).mat("viewMatrix", m).mat("uIV", new Matrix4f(m).invert()).mat("projectionMatrix", PROJ).mat("uIP", INV).set("uT", hora)
                .set("uPlaca", .66f, .52f, .90f);
    }

    // The game's light where a piece is.
    static void lugar(Vals v, Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        int tocha = level == null ? 0xF0 : 0, ceu = tocha;
        // what is inside the ground (the plates of a floor that falls) takes the light from just over it
        for (int i = 0; i < 3 && level != null; i++) {
            int l = LevelRenderer.getLightColor(level, BlockPos.containing(p.x, p.y + .6 + i, p.z));
            tocha = Math.max(tocha, l & 0xFFFF);
            ceu = Math.max(ceu, l >> 16 & 0xFFFF);
        }
        v.set("uLugar", (tocha + 8) / 256f, (ceu + 8) / 256f);
    }

    // The light of the move that is on nearest to p, for what is drawn from o in the world's own axes.
    static void claridade(Vals v, Vec3 o, Vec3 p) {
        Cena m = null;
        double d = 0;
        for (Cena c : CENAS) {
            if (c.luz > .003) {
                double q = c.mundo(c.foco).distanceToSqr(p);
                if (m == null || q < d) {
                    m = c;
                    d = q;
                }
            }
        }
        if (m == null) {
            v.set("uLuz", 0);
            return;
        }
        Vec3 b = m.mundo(m.foco).subtract(o);
        v.set("uBola", (float) b.x, (float) b.y, (float) b.z).set("uCorL", m.cor).set("uBr", (float) m.br).set("uLuz", (float) m.luz).set("uAlc", (float) m.alc);
    }

    static void luzes() {
        int dono = UltCena.donoDe(AtoFim.class);
        for (Cena c : CENAS) {
            if (c.luz > .003) {
                Luzes.poe(c.mundo(c.foco), c.cor, (float) c.luz, (float) c.alc, dono);
            }
        }
    }

    public static LuaPele.Luz luz() {
        Cena m = null;
        for (Cena c : CENAS) {
            if (c.luz > .003 && (m == null || c.luz > m.luz)) {
                m = c;
            }
        }
        if (m == null) {
            return null;
        }
        ClientLevel level = Minecraft.getInstance().level;
        double noite = level == null ? 0 : 1 - UltCena.dia(level);
        float f = (float) (Math.min(m.luz, 1.3) * .62 * (1 + .7 * noite) - .02);
        // pale: the light pass tints what it falls on, and a deep colour would darken the grass
        float[] c = {.42f + .66f * m.cor[0], .42f + .66f * m.cor[1], .42f + .66f * m.cor[2]};
        return f <= 0 ? null : new LuaPele.Luz(m.mundo(m.foco), c, f, (float) m.alc * 1.9f);
    }

    // ---------- a scene ----------

    private record Dobra(double t, Vec3 p, double raio, double forca, double dura) {
    }

    // The ground humping as the blow runs under it (Terra).
    private static final class Onda {
        final Terra terra;
        final Vec3 o;
        final double t, vel, alta, cai, largo;
        final boolean grito;

        Onda(Vec3 o, double t, double vel, double alta, double cai, double largo, Vec3 rumo) {
            this.o = o;
            this.t = t;
            this.vel = vel;
            this.alta = alta;
            this.cai = cai;
            this.largo = largo;
            grito = rumo != null;
            terra = new Terra(o, new Vector3f(), 1, grito ? 44 : (int) Math.ceil(vel * Math.log(alta / .03) / cai) + 1);
            if (grito) {
                terra.leque(rumo.x, rumo.z, .5);
            }
        }

        boolean desenha(double agora, Vals v) {
            double q = agora - t, R = q * vel, a = grito ? alta * Math.pow(Math.max(0, 1 - R / 46), .8) : alta * Math.exp(-q * cai);
            if (q <= 0) {
                return true;
            }
            if (a < .03) {
                return false;
            }
            terra.anda((float) R);
            terra.desenha(v, (float) R, (float) a, (float) largo, false);
            return true;
        }
    }

    private abstract static class Cena {
        final int chave;
        final Vec3 o, x, y, z;
        final double t0 = Tinta.agora();
        double fim;
        final List<Peca> pecas = new ArrayList<>();
        final List<Dobra> dobras = new ArrayList<>();
        final List<Onda> ondas = new ArrayList<>();
        final Vals v = new Vals();
        // its light, from here (foco), and where the game's own light is read
        float[] cor = {.74f, .52f, 1};
        Vec3 foco = Vec3.ZERO, meio = Vec3.ZERO;
        double luz, br = .4, alc = 3.4;

        Cena(int chave, Vec3 o, Vec3 f, double fim) {
            this.chave = chave;
            this.o = o;
            this.z = f;
            this.x = lado(f);
            this.y = f.cross(x);
            this.fim = fim;
        }

        Vec3 mundo(Vec3 p) {
            return o.add(x.scale(p.x)).add(y.scale(p.y)).add(z.scale(p.z));
        }

        Vec3 local(Vec3 p) {
            Vec3 d = p.subtract(o);
            return new Vec3(d.dot(x), d.dot(y), d.dot(z));
        }

        <T extends Peca> T bota(T p) {
            pecas.add(p);
            return p;
        }

        void dobra(double t, Vec3 p, double raio, double forca, double dura) {
            dobras.add(new Dobra(t, mundo(p), raio, forca, dura));
        }

        void onda(double t, Vec3 p, double vel, double alta, double cai, double largo) {
            if (FxConfig.effectQuality() > 1) {
                ondas.add(new Onda(mundo(p), t0 + t, vel, alta, cai, largo, null));
            }
        }

        // Where the light is now, and what else moves.
        void passa(double t) {
        }

        void desenha(double t) {
        }

        void solta() {
            pecas.forEach(Peca::solta);
            pecas.clear();
            ondas.forEach(q -> q.terra.livra());
            ondas.clear();
        }
    }

    private static final List<Cena> CENAS = new ArrayList<>();

    private static <T extends Cena> T entra(T c) {
        CENAS.add(c);
        while (CENAS.size() > MAX) {
            CENAS.remove(0).solta();
        }
        return c;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Cena> T acha(Class<T> tipo, int chave) {
        for (int i = CENAS.size() - 1; i >= 0; i--) {
            if (CENAS.get(i).chave == chave && tipo.isInstance(CENAS.get(i))) {
                return (T) CENAS.get(i);
            }
        }
        return null;
    }

    public static void render(Vec3 cam) {
        if (!active()) {
            return;
        }
        double t = Tinta.agora();
        for (Iterator<Cena> it = CENAS.iterator(); it.hasNext();) {
            Cena c = it.next();
            if (t - c.t0 > c.fim || t < c.t0 - 60) {
                c.solta();
                it.remove();
            }
        }
        ROUBOS.values().removeIf(g -> t - g.t0 > 2.6 || t < g.t0 - 60);
        GUARDADOS.values().removeIf(g -> t > g.ate + .1 || t < g.t0 - 60);
        if (!on() || UltCena.coberto()) {
            if (!on()) {
                clear();
            }
            return;
        }
        VISAO.set(RenderSystem.getModelViewMatrix());
        PROJ.set(RenderSystem.getProjectionMatrix());
        INV.set(PROJ).invert();
        hora = (float) (t % 1800);
        Minecraft mc = Minecraft.getInstance();
        mc.gameRenderer.lightTexture().turnOnLightLayer();
        int luzes = RenderSystem.getShaderTexture(2);
        UltGl.begin();
        try {
            // (the scenes don't keep whose they are: they sink into anybody's but the End of the World's own)
            UltCena.afunda(UltCena.donoDe(AtoFim.class));
            UltGl.texture("uLuzes", luzes);
            UltGl.texture("uAtlas", mc.getTextureManager().getTexture(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS).getId());
            for (Cena c : CENAS) {
                c.luz = 0;
                c.passa(t - c.t0);
            }
            for (Cena c : CENAS) {
                for (Iterator<Onda> it = c.ondas.iterator(); it.hasNext();) {
                    Onda q = it.next();
                    Vals v = new Vals();
                    olho(v, q.o, null, cam);
                    if (!q.desenha(t, v)) {
                        q.terra.livra();
                        it.remove();
                    }
                }
            }
            ShigBlocos.desenha(t, cam);
            for (Cena c : List.copyOf(CENAS)) {
                double k = t - c.t0;
                for (Dobra d : c.dobras) {
                    double q = (k - d.t) / d.dura;
                    if (q > 0 && q < 1) {
                        Tinta.dobra(d.p, d.raio, d.forca * (1 - q), 2, q * d.dura);
                    }
                }
                if (c.mundo(c.meio).distanceToSqr(cam) > VISTA * VISTA) {
                    continue;
                }
                olho(c.v, c.o, c.z, cam);
                lugar(c.v, c.mundo(c.meio));
                c.v.set("uBola", (float) c.foco.x, (float) c.foco.y, (float) c.foco.z).set("uCorL", c.cor).set("uBr", (float) c.br).set("uLuz", (float) c.luz).set("uAlc", (float) c.alc);
                for (Peca p : c.pecas) {
                    if (p.modo == UltGl.SOLIDA) {
                        p.desenha(k, c.v);
                    }
                }
                c.desenha(k);
                for (Peca p : c.pecas) {
                    if (p.modo != UltGl.SOLIDA) {
                        p.desenha(k, c.v);
                    }
                }
            }
            poderes(t, cam);
            ShigCarne.desenha(t, cam);
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("Shigaraki's kit failed to draw", e);
            clear();
            UltGl.falhou();
        } finally {
            UltGl.end();
        }
    }

    // ---------- the screen and the camera ----------

    private static final int PRETO_BRANCO = 0, COM_COR = 1, BRANCO = 2;

    private static boolean perto(Vec3 p, double d) {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p) < d * d;
    }

    private static void quadros(int qual, int cor, Vec3 p) {
        if (perto(p, 40)) {
            ScreenFx.impactFrame(qual == BRANCO ? new int[] {23} : qual == COM_COR ? new int[] {23, 24, 1} : new int[] {23, 24}, 1, cor, p, 0);
        }
    }

    private static boolean eu(int id) {
        var p = Minecraft.getInstance().player;
        return p != null && p.getId() == id;
    }

    private static Vec3 reto(Vec3 d) {
        Vec3 f = new Vec3(d.x, 0, d.z);
        return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize();
    }

    private static int n(int quantas) {
        return FxConfig.effectQuality() > 1 ? quantas : quantas * 2 / 5;
    }

    private static Entity quem(int id) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null || id < 0 ? null : level.getEntity(id);
    }

    // The ground at a place of a scene, from its own ground; where there is none near, the same height.
    private static double chao(Cena c, double x, double z) {
        ClientLevel level = Minecraft.getInstance().level;
        Vec3 p = c.mundo(new Vec3(x, 0, z));
        double y = level == null ? 0 : ClientHeights.noLeaves(level, Mth.floor(p.x), Mth.floor(p.z)) - c.o.y;
        return Math.abs(y) < 5 ? y : 0;
    }

    private static final double PI2 = Math.PI * 2;
    private static int semente = 11;

    private static Sorte dado() {
        semente = semente * 31 + 7919 & 0x7FFFFFF;
        return new Sorte(semente);
    }

    private static Vec3 v(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    // ---------- the messages ----------

    public static void semente(int dono, Vec3 p) {
        Erra e = acha(Erra.class, dono);
        if (e != null) {
            e.alvo = e.local(p);
        }
    }

    public static void bloco(BlockPos pos, BlockState st, double t, boolean quebra) {
        ShigBlocos.poe(pos, st, t, quebra);
    }

    public static void toque(int id, Vec3 de, Vec3 ate, boolean erra, boolean contato) {
        if (!contato) {
            entra(new Arranca(id, de, ate));
        } else if (erra) {
            entra(new Erra(id, de, ate));
        } else {
            entra(new Acerta(id, de, ate));
        }
    }

    // ---------- Z ----------

    // The dash: low dust at each step and the air torn behind him.
    private static final class Arranca extends Cena {
        Arranca(int id, Vec3 de, Vec3 ate) {
            super(id, de, reto(ate.subtract(de)), 2);
            double T = .25, z1 = Math.max(.5, de.distanceTo(ate));
            Sorte r = dado();
            List<float[]> po = new ArrayList<>(), f = new ArrayList<>();
            for (int i = 0; i < 9; i++) {
                double u = i / 8.0, q = z1 * u;
                for (int j = 0; j < 3; j++) {
                    po.add(ShigPecas.fumo(v((i % 2 == 1 ? .3 : -.3) + .5 * (r.d() - .5), .06, q - .3 - .3 * j * r.d()), (r.d() - .5) * 1.6, .3 + .6 * r.d(), -.8 - 1.6 * r.d(),
                            T + .3 * (1 - Math.cbrt(1 - u)) + .01, .45 + .4 * r.d(), (.42 - .2 * u) * (.6 + .7 * r.d())));
                }
            }
            for (int i = 0; i < 26; i++) {
                double a = r.d() * PI2, q = .25 + .75 * r.d(), s = z1 * .75 * r.d(), h = 1 + .85 * Math.sin(a) * q;
                f.add(ShigPecas.fio(v(Math.cos(a) * q * .8, h, s), v(Math.cos(a) * q * .7, h + .1 * (r.d() - .5), Math.min(z1 + .2, s + 1.4 + 3 * r.d())), 0, T + .22 * s / z1 + .03 * r.d(),
                        .16 + .16 * r.d(), .55, .010 + .016 * r.d()));
            }
            bota(ShigPecas.fumos(po, 9, ShigPecas.POEIRA1, ShigPecas.POEIRA2));
            bota(ShigPecas.fios(f, 4, 6, false));
            if (eu(id)) {
                Tinta.depois(T, () -> ScreenFx.radialBlur(ate.add(0, 1.2, 0).add(z.scale(6)), .3f, 5));
            }
        }
    }

    private static final int LILAS = 0xB880FF, CREME = 0xF2E0C7;

    private static final class Acerta extends Cena {
        final Vec3 pt;

        Acerta(int id, Vec3 pes, Vec3 toque) {
            super(id, pes, reto(toque.subtract(pes)), 3.2);
            pt = local(toque);
            meio = foco = pt;
            Sorte r = dado();
            List<float[]> l = new ArrayList<>();
            for (int i = 0; i < 46; i++) {
                Vec3 d = ShigPecas.un(r);
                d = v(d.x, d.y, Math.abs(d.z) * .8 - .1);
                Vec3 q = d.scale(2 + 5 * r.d());
                l.add(ShigPecas.placa(pt.add(d.scale(.12)), q.x, q.y, q.z, .03 * r.d(), .4 + .5 * r.d(), .04 + .08 * r.d(), 2));
            }
            bota(ShigPecas.placas(l, 3, 1, ShigPecas.SECO1, ShigPecas.SECO2));
            dobra(0, pt, 4, .55, .28);
            quadros(COM_COR, LILAS, toque);
            Tinta.treme(toque, .17, 7);
            Tinta.depois(.7, () -> Tinta.treme(toque, .05, 3));
        }

        @Override
        void passa(double q) {
            luz = .9 * Math.exp(-q * 7) + .26 * Tinta.su(q / .3) * (1 - Tinta.su((q - 1) / 1.1)) + .22 * Tinta.su((q - .7) / .4) * (1 - Tinta.su((q - 1.6) / 1));
        }
    }

    private static final class Erra extends Cena {
        Vec3 alvo;

        Erra(int id, Vec3 pes, Vec3 palma) {
            super(id, palma, reto(palma.subtract(pes)), 3);
            alvo = Vec3.ZERO;
            alc = 3.2;
            br = .5;
            Sorte r = dado();
            List<float[]> l = new ArrayList<>();
            for (int i = 0; i < 90; i++) {
                double a = r.d() * PI2, f = 1.5 + 4 * r.d();
                l.add(ShigPecas.placa(v(Math.cos(a) * .3, .08, Math.sin(a) * .3), Math.cos(a) * f, 1.5 + 4 * r.d(), Math.sin(a) * f, .03 * r.d(), .6 + .7 * r.d(), .06 + .16 * r.d() * r.d(), 7));
            }
            bota(ShigPecas.placas(l, 3, 1, ShigPecas.SECO1, ShigPecas.SECO2));
            onda(0, Vec3.ZERO, 16, .22, 7, 1.6);
            dobra(0, v(0, .4, 0), 5, .5, .28);
            poeira(palma, .8, 3.6, .8);
            quadros(PRETO_BRANCO, LILAS, palma);
            Tinta.treme(palma, .24, 7);
        }

        @Override
        void passa(double q) {
            foco = foco.lerp(v(alvo.x, .35, alvo.z), .12);
            meio = foco;
            luz = .32 * Tinta.su(q / .08) * (1 - Tinta.su((q - 1.5) / .8));
        }
    }

    private static void poeira(Vec3 p, double dura, double abre, double E) {
        if (FxConfig.effectQuality() > 1) {
            Tinta.anel(p, dura, abre, E);
        }
    }

    // ---------- a body the Decadência takes ----------

    // at: where the crumbling is, as the body's own shader counts it (souls_ash, style 3).
    public static void desfaz(LivingEntity e, Vec3 toque, double vel) {
        entra(new Corpo(e, toque, vel));
    }

    private static final class Corpo extends Cena {
        Corpo(LivingEntity e, Vec3 toque, double vel) {
            super(e.getId(), e.position(), new Vec3(0, 0, 1), 4.2);
            double lar = e.getBbWidth() / .6, alt = e.getBbHeight() / 1.8, tam = Math.sqrt(lar * alt);
            meio = v(0, e.getBbHeight() / 2, 0);
            Vec3 pt = toque.subtract(o), vento = pt.lengthSqr() < 1e-4 ? Vec3.ZERO : reto(pt).scale(-1.3);
            Sorte r = dado();
            List<float[]> l = new ArrayList<>(), f = new ArrayList<>();
            double ang = Math.toRadians(-e.yBodyRot), co = Math.cos(ang), si = Math.sin(ang);
            for (int i = 0; i < n((int) Math.min(900, 700 * tam)); i++) {
                Vec3 p = ShigPecas.pele(r), d = v(p.x * .8, 0, p.z).normalize();
                p = v((p.x * co + p.z * si) * lar, p.y * alt, (p.z * co - p.x * si) * lar);
                d = v(d.x * co + d.z * si, 0, d.z * co - d.x * si).scale(.5 + 1.3 * r.d());
                l.add(ShigPecas.placa(p, d.x + vento.x * r.d(), .3 + 1.1 * r.d(), d.z + vento.z * r.d(), p.distanceTo(pt) / vel + .16 + .62 * r.d(), .7 + 1.1 * r.d(),
                        (.05 + .13 * r.d() * r.d()) * Math.min(2, tam), .5));
            }
            for (int i = 0; i < 9; i++) {
                double h = r.d();
                f.add(ShigPecas.fumo(v((r.d() - .5) * .5 * lar, h * 1.7 * alt, (r.d() - .5) * .4 * lar), (r.d() - .5) * .8 + vento.x * .4, .4 + .5 * r.d(), (r.d() - .5) * .8 + vento.z * .4,
                        .35 + .8 * r.d(), .8 + .6 * r.d(), (.22 + .26 * r.d()) * tam));
            }
            bota(ShigPecas.placas(l, 1, 1, ShigPecas.SECO1, ShigPecas.SECO2));
            bota(ShigPecas.fumos(f, 4, ShigPecas.POEIRA1, ShigPecas.POEIRA2));
        }

        @Override
        void passa(double q) {
            foco = meio;
            luz = .3 * Tinta.su(q / .2) * (1 - Tinta.su((q - .7) / .9));
        }
    }

    // ---------- X ----------

    public static void grito(int id, Vec3 boca, Vec3 rumo, boolean sai) {
        if (!sai) {
            entra(new Puxa(id, boca, rumo));
            return;
        }
        Entity e = quem(id);
        double altura = e == null ? 1.62 : boca.y - e.getY();
        entra(new Grito(id, boca, rumo.normalize(), altura));
        entra(new GritoChao(id, boca.add(0, -altura, 0), rumo));
        var p = Minecraft.getInstance().player;
        if (p != null && p.position().distanceTo(boca) < 30) {
            com.starkinhon.battlegroundsmod.client.ScreenShake.start(.6f, 26);
        }
        if (perto(boca, 40)) {
            ScreenFx.flash(0xFFFFFF, .22f, 3);
        }
        quadros(BRANCO, 0xCCE6FF, boca);
        if (eu(id)) {
            ScreenFx.radialBlur(boca.add(rumo.normalize().scale(12)), .4f, 9);
        }
    }

    // He breathes in: the air runs to his mouth.
    private static final class Puxa extends Cena {
        private final Peca fios;

        Puxa(int id, Vec3 boca, Vec3 rumo) {
            super(id, boca, rumo.normalize(), .6);
            Sorte r = dado();
            List<float[]> f = new ArrayList<>();
            for (int i = 0; i < 44; i++) {
                double a = (r.d() * 2 - 1) * 1.15, b = (r.d() - .4) * 1.1, q = 1 + 1.6 * r.d();
                f.add(ShigPecas.fio(v(Math.sin(a) * Math.cos(b) * q, Math.sin(b) * q, Math.cos(a) * Math.cos(b) * q + .32), v(0, 0, .02), 1.5 * (r.d() - .5), .02 + .16 * r.d(), .14 + .12 * r.d(), .5,
                        .007 + .013 * r.d()));
            }
            fios = bota(ShigPecas.fios(f, 3, 6, true));
            fios.v.set("uAlvo", 0, 0, .32f);
        }
    }

    private static final double VEL = 34, ALC = 46, MEIO = .5, CALA = 1.25;

    // The walls of squeezed air (vol_grito), one behind the other.
    private static final class Grito extends Cena {
        final double altura;
        final float claro;

        Grito(int id, Vec3 boca, Vec3 rumo, double altura) {
            // the page's mouth is at (0, 1.62, .32)
            super(id, boca.subtract(rumo.cross(lado(rumo)).scale(1.62)).subtract(rumo.scale(.32)), rumo, CALA + 47 / VEL + .2);
            this.altura = altura;
            claro = Tinta.luz(boca);
            meio = v(0, 1.62, 6);
        }

        @Override
        void desenha(double q) {
            for (int i = 0; i < 3; i++) {
                double d = VEL * (q - i * .4);
                if (d > 1 && d < 30 && i * .4 < CALA) {
                    Tinta.dobra(mundo(v(0, 1.62, d)), 2 + d * .5, .55 * (1 - d / 34), 2, .16);
                }
            }
            if (FxConfig.effectQuality() < 1 || q <= 0) {
                return;
            }
            float l = (float) Math.min(q * VEL + 2, 48);
            v.set("uGr", (float) q).set("uSobe", (float) x.y, (float) y.y, (float) z.y).set("uPe", (float) altura).set("uVS", 0, 1.62f, l * .52f, l * .74f + 1.5f).set("uPiso", -90)
                    .set("uPassos", FxConfig.effectQuality() > 1 ? 44 : 26).set("uCinza", 0);
            FxPost.refreshDepth();
            Tinta.volume("vol_grito", v, v, claro, UltCena.donoDe(AtoFim.class));
            UltGl.begin();
            UltCena.afunda(UltCena.donoDe(AtoFim.class));
        }
    }

    private static final class GritoChao extends Cena {
        GritoChao(int id, Vec3 pes, Vec3 rumo) {
            super(id, pes, reto(rumo), 3.4);
            meio = v(0, .5, 9);
            Sorte r = dado();
            List<float[]> e = new ArrayList<>(), u = new ArrayList<>();
            for (int i = 0; i < n(620); i++) {
                double a = (r.d() * 2 - 1) * MEIO, d = 2 + 34 * Math.sqrt(r.d()), k = 1 - d / ALC, s = (3 + 10 * r.d()) * k, px = Math.sin(a) * d, pz = Math.cos(a) * d;
                e.add(ShigPecas.placa(v(px, chao(this, px, pz) + .06, pz), Math.sin(a) * s, (2 + 5 * r.d()) * k, Math.cos(a) * s, d / VEL + .02 * r.d() + (r.d() < .4 ? .2 + .8 * r.d() : 0),
                        .6 + .7 * r.d(), .05 + .17 * r.d() * r.d(), 9));
            }
            for (int i = 0; i < n(70); i++) {
                double a = (r.d() * 2 - 1) * MEIO * .95, d = 2.5 + 30 * r.d(), px = Math.sin(a) * d, pz = Math.cos(a) * d;
                u.add(ShigPecas.fumo(v(px, chao(this, px, pz) + .05, pz), Math.sin(a) * 2.4, .5 + .6 * r.d(), Math.cos(a) * 2.4, d / VEL + .04 + .9 * r.d() * r.d(), .8 + .8 * r.d(),
                        (.4 + .7 * r.d()) * (.6 + d / 34)));
            }
            bota(ShigPecas.placas(e, 4, 0, ShigPecas.TERRA1, ShigPecas.TERRA2));
            bota(ShigPecas.fumos(u, 6, ShigPecas.POEIRA1, ShigPecas.POEIRA2));
            if (FxConfig.effectQuality() > 1) {
                ondas.add(new Onda(pes, t0, VEL, .85, 0, 1.5, z));
            }
            vidros(this);
        }
    }

    // The windows in the way: each one that the server really breaks throws its shards.
    private record Vidro(BlockPos pos, BlockState st, double t, Vec3 o) {
    }

    private static final List<Vidro> VIDROS = new ArrayList<>();

    private static boolean vidro(BlockState st) {
        return !st.isAir() && (st.is(BlockTags.IMPERMEABLE) || st.is(Blocks.GLASS_PANE) || st.is(Blocks.TINTED_GLASS) || st.getBlock().getDescriptionId().contains("glass_pane"));
    }

    private static void vidros(Cena c) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        int R = (int) ALC, ox = Mth.floor(c.o.x), oy = Mth.floor(c.o.y + 1.6), oz = Mth.floor(c.o.z);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        double co = Math.cos(MEIO + .25);
        for (int dx = -R; dx <= R; dx++) {
            for (int dz = -R; dz <= R; dz++) {
                double px = ox + dx + .5 - c.o.x, pz = oz + dz + .5 - c.o.z, d = Math.sqrt(px * px + pz * pz);
                if (d > R || d < .8 || (px * c.z.x + pz * c.z.z) / d < co) {
                    continue;
                }
                int topo = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, ox + dx, oz + dz);
                for (int h = oy - 6; h <= Math.min(oy + 30, topo) && VIDROS.size() < 1500; h++) {
                    BlockState st = level.getBlockState(p.set(ox + dx, h, oz + dz));
                    if (vidro(st)) {
                        VIDROS.add(new Vidro(p.immutable(), st, c.t0 + d / VEL, c.o));
                    }
                }
            }
        }
    }

    private static void vidros() {
        ClientLevel level = Minecraft.getInstance().level;
        if (VIDROS.isEmpty() || level == null) {
            return;
        }
        double t = Tinta.agora();
        List<Vidro> foram = new ArrayList<>();
        VIDROS.removeIf(q -> {
            if (t > q.t - .1 && level.getBlockState(q.pos).isAir()) {
                foram.add(q);
                return true;
            }
            return t > q.t + .6;
        });
        if (foram.isEmpty()) {
            return;
        }
        Vec3 o = Vec3.atLowerCornerOf(foram.get(0).pos);
        Cena c = entra(new Cena(-1, o, new Vec3(0, 0, 1), 1.8) {
        });
        Sorte r = dado();
        int cada = Math.max(2, Math.min(n(9), 1100 / foram.size()));
        List<float[]> l = new ArrayList<>();
        for (Vidro q : foram) {
            Vec3 b = Vec3.atLowerCornerOf(q.pos).subtract(o), f = reto(Vec3.atCenterOf(q.pos).subtract(q.o));
            for (int i = 0; i < cada; i++) {
                double k = 5 + 9 * r.d();
                l.add(ShigPecas.placa(b.add(r.d(), r.d(), r.d()), f.x * k + (r.d() - .5) * 5, 1.5 + 5 * r.d(), f.z * k + (r.d() - .5) * 5, .03 * r.d(), .8 + .8 * r.d(), .10 + .26 * r.d() * r.d(), 9.8));
            }
        }
        c.bota(ShigPecas.placas(l, 2, 0, new float[] {.50f, .68f, .78f}, new float[] {.90f, .98f, 1.04f}));
    }

    // ---------- C ----------

    // id: the run. a: 0 the slap, 4 the front moved, 2 caught, 3 over.
    public static void maos(int id, Vec3 pos, Vec3 rumo, int a) {
        if (a == 0) {
            entra(new Maos(id, pos, reto(rumo)));
            return;
        }
        Maos m = acha(Maos.class, id);
        if (m != null) {
            m.chega(pos, a);
        }
    }

    private static double volta(double q, double k) {
        return q <= 0 ? 0 : q >= 1 ? 1 : 1 + (k + 1) * Math.pow(q - 1, 3) + k * Math.pow(q - 1, 2);
    }

    // One of the hands that run: it tears the ground, pulls the earth and sinks again when the next is already out.
    private record Corre(Vec3 p, Vec3 f, double t, double s, double gi, double dura, int qual) {
    }

    private record Garra(double a, double rad, double h, double at, double s, double roda, int qual) {
    }

    private static final class Maos extends Cena {
        private static int conta;
        private final Sorte r = dado();
        private final List<Corre> correm = new ArrayList<>();
        private final List<Garra> garras = new ArrayList<>();
        private Vec3 frente;
        private double andou, proxima = .75, pega = -1;
        private Vec3 alvo;
        private boolean lado;

        Maos(int id, Vec3 pos, Vec3 f) {
            super(id, pos, f, 30);
            frente = pos;
            cor = new float[] {.9f, .8f, 1};
            List<float[]> u = new ArrayList<>();
            for (int i = 0; i < 26; i++) {
                double a = r.d() * PI2;
                u.add(ShigPecas.fumo(v(Math.cos(a) * .35, .02, Math.sin(a) * .35), Math.cos(a) * 2.6, .4 * r.d(), Math.sin(a) * 2.6, .02 * r.d(), .5 + .4 * r.d(), .24 + .25 * r.d()));
            }
            bota(ShigPecas.fumos(u, 3, ShigPecas.POEIRA1, ShigPecas.POEIRA2));
            onda(0, Vec3.ZERO, 14, .16, 7, 1.2);
            Tinta.treme(pos, .16, 8);
        }

        void chega(Vec3 p, int a) {
            double t = Tinta.agora() - t0;
            if (a == 3) {
                fim = pega < 0 ? t + 2 : fim;
                return;
            }
            if (pega >= 0) {
                return;
            }
            if (a == 4) {
                double passo = Math.hypot(p.x - frente.x, p.z - frente.z), antes = andou;
                Vec3 f = reto(p.subtract(frente));
                List<double[]> rasgos = new ArrayList<>();
                andou += passo;
                while (andou >= proxima) {
                    double k = passo < 1e-4 ? 1 : Tinta.cl((proxima - antes) / passo), s = .85 + .75 * r.d() * Math.min(1, andou / 13) + .15 * r.d(), gi = (lado ? -.35 : .35) + (r.d() - .5) * .7;
                    Vec3 q = frente.lerp(p, k).add(ShigPele.lado(f).scale((lado ? .34 : -.34) * (.5 + r.d())));
                    double dura = .46 + .2 * r.d();
                    correm.add(new Corre(local(q), local(o.add(f)), t + k * .05, s, gi, dura, conta++));
                    Vec3 l = local(q);
                    rasgos.add(new double[] {l.x, l.y, l.z, t + k * .05 - .02, .42 * s + .1, dura + 1.3, 1});
                    lado = !lado;
                    proxima += .78 + .3 * r.d();
                }
                rasga(rasgos, local(o.add(f)));
                frente = p;
                Tinta.treme(p, .035, 9);
                return;
            }
            pega = t;
            alvo = local(p);
            fim = t + 4.4;
            List<double[]> rasgos = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                Garra g = new Garra(i / 8.0 * PI2 + (r.d() - .5) * .5, 1.15 + .7 * r.d(), .15 + 1.15 * r.d(), .16 * r.d(), 1.3 + .6 * r.d(), (r.d() - .5) * 1.6, conta++);
                garras.add(g);
                rasgos.add(new double[] {alvo.x + Math.cos(g.a) * g.rad, alvo.y, alvo.z + Math.sin(g.a) * g.rad, t + g.at - .02, .5 * g.s, 3.9, 0});
            }
            rasga(rasgos, Vec3.ZERO);
            List<float[]> l = new ArrayList<>();
            for (int i = 0; i < n(520); i++) {
                Garra g = garras.get((int) (r.d() * 8));
                Vec3 q = v(Math.cos(g.a) * g.rad, .1, Math.sin(g.a) * g.rad).lerp(v(0, g.h + .4, 0), r.d() * .9).add(alvo);
                l.add(ShigPecas.placa(q.add((r.d() - .5) * .35, (r.d() - .5) * .3, (r.d() - .5) * .35), (r.d() - .5) * 1.4, .3 + 1.1 * r.d(), (r.d() - .5) * 1.4 + .6, t + 2.7 + .65 * r.d(),
                        .6 + .9 * r.d(), .04 + .12 * r.d() * r.d(), .8));
            }
            bota(ShigPecas.placas(l, 6, 0, new float[] {.55f, .50f, .47f}, new float[] {.86f, .81f, .74f}));
            onda(t, alvo, 14, .2, 8, 1.3);
            dobra(t, alvo.add(0, 1, 0), 4, .45, .25);
            poeira(p, .9, 4.2, .8);
            Tinta.treme(p, .14, 7);
            Tinta.depois(.28, () -> quadros(PRETO_BRANCO, CREME, p));
        }

        // The holes, with the earth and the dust they throw.
        private void rasga(List<double[]> onde, Vec3 f) {
            if (onde.isEmpty()) {
                return;
            }
            List<float[]> h = new ArrayList<>(), l = new ArrayList<>(), u = new ArrayList<>();
            for (double[] q : onde) {
                h.add(new float[] {(float) q[0], (float) q[1], (float) q[2], (float) q[3], (float) q[4], (float) q[5], r.f()});
                Vec3 p = v(q[0], q[1], q[2]);
                for (int i = 0; i < n(20); i++) {
                    double a = r.d() * PI2, s = .8 + 2.4 * r.d(), k = q[6] * 2 * r.d();
                    l.add(ShigPecas.placa(p.add(Math.cos(a) * .2, .04, Math.sin(a) * .2), Math.cos(a) * s + f.x * k, 2 + 4.5 * r.d(), Math.sin(a) * s + f.z * k, q[3] + .03 * r.d(), .5 + .5 * r.d(),
                            .05 + .15 * r.d() * r.d(), 13));
                }
                for (int i = 0; i < 2; i++) {
                    u.add(ShigPecas.fumo(p.add((r.d() - .5) * .5, .02, (r.d() - .5) * .5), (r.d() - .5) * 1.4, .4 + .5 * r.d(), (r.d() - .5) * 1.4, q[3] + .02 + .05 * r.d(), .5 + .4 * r.d(),
                            .22 + .24 * r.d()));
                }
            }
            bota(ShigPecas.furos(h));
            bota(ShigPecas.placas(l, 4 + pecas.size(), 0, new float[] {.32f, .22f, .15f}, new float[] {.60f, .45f, .30f}));
            bota(ShigPecas.fumos(u, 3 + pecas.size(), ShigPecas.POEIRA1, ShigPecas.POEIRA2));
        }

        @Override
        void passa(double t) {
            meio = pega >= 0 ? alvo.add(0, .6, 0) : local(frente).add(0, .4, 0);
            correm.removeIf(c -> t - c.t > c.dura);
            for (Iterator<Peca> it = pecas.iterator(); it.hasNext();) {
                Peca p = it.next();
                if (t > p.fim + .1) {
                    p.solta();
                    it.remove();
                }
            }
        }

        private static Matrix4f olhaPra(Vec3 p, Vec3 alvo, double gira, double s) {
            Vec3 f = alvo.subtract(p).normalize(), a = ShigPele.lado(f), b = f.cross(a);
            return new Matrix4f((float) a.x, (float) a.y, (float) a.z, 0, (float) b.x, (float) b.y, (float) b.z, 0, (float) f.x, (float) f.y, (float) f.z, 0, (float) p.x, (float) p.y, (float) p.z, 1)
                    .rotateZ((float) gira).scale((float) s);
        }

        @Override
        void desenha(double t) {
            for (Corre c : correm) {
                double s = (t - c.t) / c.dura;
                if (s <= 0) {
                    continue;
                }
                double sobe = volta(s / .3, 1.6) * (1 - Math.pow(Tinta.cl((s - .5) / .5), 2)), vai = -.12 + .34 * s, fr = Tinta.mx(.35, 1.1, Tinta.su(s / .6)), la = Math.sin(c.gi) * .5;
                Vec3 l = v(c.f.z, 0, -c.f.x), p = c.p.add(c.f.scale(vai)).add(0, -.95 * c.s + 1.02 * c.s * sobe, 0);
                Vec3 q = p.add(l.scale(la)).add(c.f.scale(fr)).add(0, Tinta.mx(1.25, .15, Tinta.su((s - .15) / .5)), 0);
                ShigPecas.mao(false, c.qual, olhaPra(p, q, Math.PI + c.gi * .4, c.s), Tinta.su((s - .22) / .4), 0, v);
            }
            if (pega < 0) {
                return;
            }
            double q = t - pega;
            for (Garra g : garras) {
                double s = q - g.at, di = Tinta.su((q - 2.6 - g.at * .5) / .8);
                if (s <= 0 || di >= 1) {
                    continue;
                }
                double sobe = volta(s / .28, 1.3), k = Tinta.su((s - .22) / .3);
                Vec3 b = alvo.add(Math.cos(g.a) * g.rad, 0, Math.sin(g.a) * g.rad);
                Vec3 al = alvo.add(0, g.h + .45 - .2 * k, 0).lerp(b.add(0, 3.2, 0), .32 * (1 - k)), d = al.subtract(b).normalize();
                Vec3 p = b.add(0, .30 * sobe + .12 * g.h, 0).add(d.scale(Tinta.mx(-1.6, .62 + g.h * .62, sobe) - .05 * Math.sin(t * 9 + g.a * 3) * k * (1 - di)));
                Vec3 rumo = al.subtract(p).normalize().lerp(d, .35);
                ShigPecas.mao(true, g.qual, olhaPra(p, p.add(rumo), g.roda + .05 * Math.sin(t * 3 + g.a), g.s * (1 - .08 * di)), k * (1 + .05 * Math.sin(t * 11 + g.a * 5)), di, v);
            }
        }
    }

    // ---------- V ----------

    public static void prepara() {
        ShigTenta.prepara();
    }

    public static void tentaculos(int id, Vec3 pes, Vec3 rumo, boolean corta, int marca) {
        if (corta) {
            Tenta c = acha(Tenta.class, id);
            if (c != null && c.corte < 0) {
                c.corte = Tinta.agora() - c.t0;
            }
            return;
        }
        entra(new Tenta(id, pes, reto(rumo), marca));
    }

    // when they hit the ground: {when, which tentacle}
    private static final double[][] PANCADAS = {{1.95, 0}, {2.05, 1}, {2.05, 3}, {2.15, 4}, {4.4, 2}, {5.55, 0}, {5.67, 1}};

    private static final class Tenta extends Cena {
        final ShigTenta corpo;
        double corte = -1;
        private int bateu;
        private boolean choque;
        private final Sorte r = dado();

        Tenta(int id, Vec3 pes, Vec3 f, int marca) {
            super(id, pes, f, 10.6);
            corpo = new ShigTenta(marca);
            meio = v(0, 2, 6);
            cor = new float[] {1, .92f, .84f};
        }

        private void choca() {
            List<float[]> e = new ArrayList<>();
            for (int i = 0; i < n(260); i++) {
                double a = r.d() * PI2, f = 6 + 13 * r.d();
                e.add(ShigPecas.placa(v(Math.cos(a) * .8, .08, Math.sin(a) * .8), Math.cos(a) * f, 2 + 7 * r.d(), Math.sin(a) * f, .5 + .03 * r.d(), .7 + .8 * r.d(), .07 + .2 * r.d() * r.d(), 9));
            }
            bota(ShigPecas.placas(e, 4, 0, ShigPecas.TERRA1, ShigPecas.TERRA2));
            onda(.5, Vec3.ZERO, 16, .34, 3.2, 1.6);
            dobra(.5, v(0, 1.2, 0), 12, .6, .4);
            poeira(o, 1.5, 11, 1.5);
            quadros(PRETO_BRANCO, CREME, o);
            Tinta.treme(o, .24, 6);
        }

        private void bate(double t, double[] q) {
            Vec3 p = corpo.ponta((int) q[1]);
            if (p == null) {
                return;
            }
            Vec3 w = mundo(p);
            double y = Tinta.piso(w.add(0, .5, 0), 1.5, 5);
            boolean forte = q[0] == 1.95 || q[0] == 5.55;
            Tinta.treme(w, forte ? .28 : .16, 6);
            if (y < -900) {
                return;
            }
            Vec3 b = v(p.x, y - o.y, p.z);
            List<float[]> l = new ArrayList<>();
            for (int i = 0; i < n(70); i++) {
                double a = r.d() * PI2, f = 3 + 8 * r.d();
                l.add(ShigPecas.placa(b.add(Math.cos(a) * 1.4, .2, Math.sin(a) * 1.4), Math.cos(a) * f, 4 + 9 * r.d(), Math.sin(a) * f, t + .04 * r.d(), .9 + .9 * r.d(), .12 + .45 * r.d() * r.d(), 12));
            }
            bota(ShigPecas.placas(l, 8 + bateu, .3f, ShigPecas.SECO1, ShigPecas.SECO2));
            if (forte) {
                onda(t, b, 16, .42, 3.2, 1.6);
                poeira(mundo(b), 1.5, 9, 1.5);
                quadros(PRETO_BRANCO, CREME, w);
            }
        }

        @Override
        void passa(double t) {
            if (!choque && t > .5) {
                choque = true;
                if (corte < 0) {
                    choca();
                }
            }
            corpo.anda(this::local, t, corte);
            while (bateu < PANCADAS.length && t > PANCADAS[bateu][0]) {
                if (corte < 0 && t < PANCADAS[bateu][0] + .4) {
                    bate(t, PANCADAS[bateu]);
                }
                bateu++;
            }
            if (corte >= 0 && t > corte + 1) {
                fim = Math.min(fim, corte + 2);
            }
        }

        @Override
        void desenha(double t) {
            corpo.desenha(t, v);
        }
    }

    // ---------- Shift+Z ----------

    static double coracao(double t) {
        double f = t * 1.55 % 1;
        return t < 0 ? 0 : Math.exp(-f * 18) + (f > .16 ? .6 * Math.exp(-(f - .16) * 22) : 0);
    }

    public static void volta(int id, boolean corta) {
        Entity e = quem(id);
        if (corta) {
            Volta c = acha(Volta.class, id);
            if (c != null) {
                c.fim = Math.min(c.fim, Tinta.agora() - c.t0 + .3);
            }
        } else if (e != null) {
            float g = (float) Math.toRadians(e instanceof LivingEntity l ? l.yBodyRot : e.getYRot());
            entra(new Volta(id, e.position(), new Vec3(-Mth.sin(g), 0, Mth.cos(g))));
        }
    }

    // What falls from the shoulder, and the light that beats with his heart (the flesh itself is ShigCarne's).
    private static final class Volta extends Cena {
        Volta(int id, Vec3 pes, Vec3 f) {
            super(id, pes, f, 4.2);
            cor = new float[] {1, .10f, .10f};
            br = .3;
            alc = 3.2;
            meio = foco = v(-.2, 1.1, .5);
            Sorte r = dado();
            List<float[]> l = new ArrayList<>();
            for (int i = 0; i < 46; i++) {
                double a = r.d() * PI2;
                l.add(ShigPecas.placa(v(-.33 + .12 * (r.d() - .5), 1.25 - .3 * r.d(), .1 * (r.d() - .5)), Math.cos(a) * .9, .8 + 1.2 * r.d(), Math.sin(a) * .9, .3 + 1.4 * r.d(), .5 + .5 * r.d(),
                        .016 + .03 * r.d(), 7));
            }
            bota(ShigPecas.placas(l, 5, 0, new float[] {.30f, .01f, .02f}, new float[] {.62f, .05f, .06f}));
        }

        @Override
        void passa(double q) {
            luz = .24 * coracao(q) * (1 - Tinta.su((q - 3.2) / .8)) + .07 * Tinta.su(q / .3) * (1 - Tinta.su((q - 3) / .8));
        }
    }

    // ---------- B: stealing ----------

    static final float[][] CORES = {{1, .45f, .08f}, {1, .82f, .2f}, {.35f, .75f, 1}};
    private static final int[] PALETA = {7, 8, 9}, TINTA = {0xFF731A, 0xFFD133, 0x59BFFF};

    private static final class Roubo {
        final double t0;
        double pega = -1;
        int vitima = -1, elemento;
        boolean roubou;

        Roubo(double t0) {
            this.t0 = t0;
        }
    }

    private static final class Guardado {
        double t0, ate;
        int elemento;
    }

    private static final Map<Integer, Roubo> ROUBOS = new HashMap<>();
    private static final Map<Integer, Guardado> GUARDADOS = new HashMap<>();
    private static final Vals PODER = new Vals();
    private static Raios faisca;
    private static long quadroFaisca = -1;

    public static void rouba(int id, Vec3 rumo, int a, float b, float c) {
        double t = Tinta.agora();
        switch (a) {
            case 0 -> ROUBOS.put(id, new Roubo(t));
            case 1 -> {
                Roubo g = ROUBOS.computeIfAbsent(id, k -> new Roubo(t - .65));
                g.pega = t;
                g.vitima = Math.round(b);
                g.elemento = Math.floorMod(Math.round(c), 3);
                Entity e = quem(id);
                if (e != null) {
                    entra(new Avanco(id, e.position(), reto(rumo), g));
                }
            }
            case 2 -> {
                Guardado s = new Guardado();
                s.t0 = t;
                s.ate = t + b / 20.0;
                s.elemento = Math.floorMod(Math.round(c), 3);
                GUARDADOS.put(id, s);
                Roubo g = ROUBOS.get(id);
                if (g != null) {
                    g.roubou = true;
                }
                Entity e = quem(id);
                if (e != null) {
                    entra(new Roubou(id, e.position(), reto(rumo), s.elemento));
                }
            }
            case 3 -> {
                Roubo g = ROUBOS.get(id);
                if (g != null && !g.roubou) {
                    ROUBOS.remove(id);
                }
                Guardado s = GUARDADOS.get(id);
                if (s != null) {
                    s.ate = Math.min(s.ate, t + 1.2);
                }
            }
            default -> {
            }
        }
    }

    // Where his right hand is while he holds or throws a power.
    private static Vec3 mao(Entity e, float parcial) {
        float g = (float) Math.toRadians(e instanceof LivingEntity l ? Mth.rotLerp(parcial, l.yBodyRotO, l.yBodyRot) : e.getYRot());
        Vec3 f = new Vec3(-Mth.sin(g), 0, Mth.cos(g)), r = new Vec3(-f.z, 0, f.x);
        double h = e.getBbHeight() / 1.8;
        return e.getPosition(parcial).add(f.scale(.72 * h)).add(r.scale(.22 * h)).add(0, 1.36 * h, 0);
    }

    // He got there and pulls: the wind of the dash that brought him, and the light of what runs to his hand.
    private static final class Avanco extends Cena {
        private final Roubo g;

        Avanco(int id, Vec3 pes, Vec3 f, Roubo g) {
            super(id, pes, f, 1.8);
            this.g = g;
            cor = g.elemento == 0 ? new float[] {1, .42f, .10f} : CORES[g.elemento];
            br = .3;
            Sorte r = dado();
            List<float[]> l = new ArrayList<>(), u = new ArrayList<>();
            double L = 5;
            for (int i = 0; i < 26; i++) {
                double a = r.d() * PI2, q = .25 + .75 * r.d(), s = -L * (.25 + .75 * r.d()), h = 1 + .85 * Math.sin(a) * q;
                l.add(ShigPecas.fio(v(Math.cos(a) * q * .8, h, s), v(Math.cos(a) * q * .7, h, Math.min(.2, s + 1.2 + 2.6 * r.d())), 0, .03 * r.d(), .15 + .15 * r.d(), .55, .010 + .015 * r.d()));
            }
            for (int i = 0; i < 24; i++) {
                double k = i / 23.0;
                u.add(ShigPecas.fumo(v((i % 2 == 1 ? .3 : -.3) + .4 * (r.d() - .5), .05, -L * (1 - k) - .3), (r.d() - .5) * 1.4, .3 + .5 * r.d(), -.8 - 1.2 * r.d(), .01 * r.d(), .4 + .4 * r.d(),
                        .16 + .2 * r.d()));
            }
            bota(ShigPecas.fios(l, 4, 6, false));
            bota(ShigPecas.fumos(u, 9, ShigPecas.POEIRA1, ShigPecas.POEIRA2));
            Tinta.treme(pes, .14, 7);
        }

        @Override
        void passa(double q) {
            Entity e = quem(chave);
            if (e != null) {
                foco = local(mao(e, UltCena.parcial()));
            }
            meio = foco;
            luz = .40 * Tinta.su(q / .2) * (1 - .45 * Tinta.su((q - 1.35) / .6)) * (1 + .12 * Math.sin(q * 31)) * (1 - Tinta.su((q - 1.3) / .5));
        }
    }

    private static final class Roubou extends Cena {
        Roubou(int id, Vec3 pes, Vec3 f, int el) {
            super(id, pes, f, 2);
            cor = CORES[el];
            foco = v(0, 1.2, .5);
            Sorte r = dado();
            List<float[]> b = new ArrayList<>();
            for (int i = 0; i < 90; i++) {
                Vec3 d = ShigPecas.un(r), q = d.scale(2 + 4 * r.d());
                b.add(brasa(v(0, 1, 0).add(d.scale(.3)), q.add(0, 2, 0), .02 * r.d(), .5 + .8 * r.d(), .025 + .05 * r.d(), .8));
            }
            bota(ShigPecas.brasas(b, 3, PALETA[el], 1.4f, false));
            onda(0, Vec3.ZERO, 14, .16, 7, 1.2);
            dobra(0, v(0, 1.2, 0), 4.5, .55, .3);
            poeira(pes, .9, 4, .8);
            quadros(COM_COR, TINTA[el], pes.add(0, 1, 0));
            Tinta.treme(pes, .2, 6);
        }

        @Override
        void passa(double q) {
            luz = .5 * Math.exp(-q * 3);
        }
    }

    private static float[] brasa(Vec3 p, Vec3 v, double t, double dura, double g, double vai) {
        return new float[] {(float) p.x, (float) p.y, (float) p.z, 0, (float) v.x, (float) v.y, (float) v.z, (float) t, (float) dura, (float) g, (float) vai};
    }

    // The power somebody wears, whatever it is made of: tongues of fire, sparks, or ice.
    private static void veste(Entity e, int el, double forca, double t, Vec3 ancora, List<Traco> raios) {
        if (forca <= .01) {
            return;
        }
        Vec3 p = e.getPosition(UltCena.parcial()), q = p.subtract(ancora);
        double alt = e.getBbHeight() / 1.8, lar = e.getBbWidth() / .6;
        lugar(PODER, p.add(0, .5, 0));
        switch (el) {
            case 0 -> ShigPecas.linguas(0, t + e.getId() * 1.7, q.x, q.y, q.z, Math.max(alt, lar * .8), forca, PODER);
            case 1 -> ShigPecas.faiscas(raios, t, q, lar, alt, forca * .95, 18, e.getId());
            default -> ShigPecas.auraGelo(t + e.getId(), q.x, q.y, q.z, forca * 1.3, PODER);
        }
    }

    private static void poderes(double t, Vec3 cam) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || ROUBOS.isEmpty() && GUARDADOS.isEmpty()) {
            return;
        }
        Vec3 anc = Vec3.atLowerCornerOf(BlockPos.containing(cam));
        olho(PODER, anc, null, cam);
        PODER.set("uLuz", 0);
        var eu = Minecraft.getInstance().player;
        boolean primeira = Minecraft.getInstance().options.getCameraType().isFirstPerson();
        List<Traco> raios = new ArrayList<>();
        Set<Integer> visto = new HashSet<>();
        for (Map.Entry<Integer, Roubo> x : ROUBOS.entrySet()) {
            Roubo g = x.getValue();
            double k = t - g.t0, q = g.pega < 0 ? -1 : t - g.pega;
            Entity dono = level.getEntity(x.getKey()), vit = level.getEntity(g.vitima);
            double ve = Tinta.su(k / .3) * (1 - Tinta.su((k - 1.8) / .4)), seca = q < 0 ? 1 : 1 - .97 * Tinta.su((q - .1) / 1.1);
            // everybody's power shows only through his own eyes
            if (dono != null && dono == eu && ve > .01) {
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(dono.position(), dono.position()).inflate(24), e -> e != dono && e.isAlive())) {
                    if (visto.size() < 14 && visto.add(e.getId())) {
                        boolean dele = e == vit;
                        veste(e, dele ? g.elemento : AbsorbFx.elementOf(e), dele ? seca : ve, t, anc, raios);
                    }
                }
            } else if (vit != null && q >= 0 && q < 1.4) {
                veste(vit, g.elemento, seca, t, anc, raios);
            }
            if (dono != null && vit != null && q > 0 && q < 1.6) {
                float parcial = UltCena.parcial();
                Vec3 de = vit.getPosition(parcial).add(0, vit.getBbHeight() * .66, 0).subtract(anc), ate = mao(dono, parcial).subtract(anc);
                ShigPecas.cordao(t, de, ate, Tinta.eo(q / .2, 2), Tinta.su((q - 1.03) / .22), PALETA[g.elemento], PODER);
                // his own begins to light up while the other's dies
                if (!(dono == eu && primeira)) {
                    veste(dono, g.elemento, Tinta.su((q - .35) / .8), t, anc, raios);
                }
            }
        }
        for (Map.Entry<Integer, Guardado> x : GUARDADOS.entrySet()) {
            Entity e = level.getEntity(x.getKey());
            Guardado g = x.getValue();
            Roubo r = ROUBOS.get(x.getKey());
            boolean ainda = r != null && r.pega >= 0 && t - r.pega < 1.6;
            if (e == null || !e.isAlive() || e == eu && primeira || ainda) {
                continue;
            }
            veste(e, g.elemento, (1 - .25 * Tinta.su((t - g.t0 - 1) / 2)) * (1 - Tinta.su((t - g.ate + 1.2) / 1.2)), t, anc, raios);
        }
        if (!raios.isEmpty()) {
            if (faisca == null) {
                faisca = new Raios();
            }
            faisca.muda(raios);
            faisca.desenha(PODER);
        }
    }

    // ---------- B again: the stolen power used ----------

    public static void usa(int id, Vec3 de, Vec3 ate, int elemento, int alvo) {
        switch (Math.floorMod(elemento, 3)) {
            case 0 -> entra(new Fogo(id, de, ate, alvo));
            case 1 -> entra(new Raio(id, de, ate, alvo));
            default -> entra(new Gelo(id, de, ate, alvo));
        }
    }

    private static final double SAI = .12;

    private static Vec3 centro(int alvo, Vec3 senao) {
        Entity e = quem(alvo);
        return e != null && e.isAlive() ? e.getPosition(UltCena.parcial()).add(0, e.getBbHeight() / 2, 0) : senao;
    }

    private static final class Fogo extends Cena {
        private final int alvo;
        private final Vec3 ate;
        private final double bate;
        private boolean bateu;
        private Vec3 onde;
        private double piso = -99;

        Fogo(int id, Vec3 de, Vec3 ate, int alvo) {
            super(id, de, reto(ate.subtract(de)), 9);
            this.alvo = alvo;
            this.ate = ate;
            this.cor = CORES[0];
            bate = SAI + Math.max(.05, de.distanceTo(ate) / 26);
            fim = bate + 3.4;
            onde = local(ate);
            Sorte r = dado();
            List<float[]> l = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                double k = i / 10.0;
                l.add(ShigPecas.estouro(onde.scale(k).add((r.d() - .5) * .25, (r.d() - .5) * .25, 0), SAI + k * (bate - SAI) + .03, .22 + .2 * r.d(), .3 + .2 * r.d(), 0));
            }
            bota(ShigPecas.estouros(l, 7, 9));
            Tinta.treme(de, .05, 9);
        }

        private void explode() {
            bateu = true;
            onde = local(centro(alvo, ate));
            Vec3 w = mundo(onde);
            piso = Tinta.piso(w, 0, 4);
            Sorte r = dado();
            List<float[]> l = new ArrayList<>(), f = new ArrayList<>(), b = new ArrayList<>();
            l.add(ShigPecas.estouro(onde, bate, 3.5, 1.15, .31));
            for (int i = 0; i < 15; i++) {
                Vec3 d = ShigPecas.un(r);
                d = v(d.x, Math.abs(d.y) * .8, d.z);
                l.add(ShigPecas.estouro(onde.add(d.scale(1.5 + 1.1 * r.d())), bate + .03 + .16 * r.d(), 1.1 + 1.1 * r.d(), .75 + .5 * r.d(), 0));
            }
            for (int i = 0; i < n(46); i++) {
                Vec3 d = ShigPecas.un(r);
                d = v(d.x, Math.abs(d.y), d.z);
                f.add(ShigPecas.fumo(onde.add(d.scale(1 + 2 * r.d())), d.x * 1.4, 1.2 + 1.6 * r.d(), d.z * 1.4, bate + .35 + .55 * r.d(), 1.2 + 1.1 * r.d(), .5 + .85 * r.d()));
            }
            for (int i = 0; i < n(260); i++) {
                Vec3 d = ShigPecas.un(r);
                d = v(d.x, Math.abs(d.y) * 1.1, d.z);
                b.add(brasa(onde.add(d.scale(.8)), d.scale(4 + 9 * r.d()), bate + .05 * r.d(), .8 + 1.8 * r.d(), .03 + .07 * r.d() * r.d(), 1));
            }
            // the small ones do not need the big one's detail; the seed goes by their place in the whole list
            for (int i = 1; i < l.size(); i++) {
                l.get(i)[6] = ShigPecas.ha(i + 3.3);
            }
            bota(ShigPecas.estouros(l.subList(0, 1), 7, FxConfig.effectQuality() > 1 ? 18 : 12));
            bota(ShigPecas.estouros(l.subList(1, l.size()), 7, FxConfig.effectQuality() > 1 ? 12 : 9));
            bota(ShigPecas.fumos(f, 6, new float[] {.33f, .29f, .28f}, new float[] {.17f, .145f, .15f}));
            bota(ShigPecas.brasas(b, 5, 7, .9f, true));
            if (piso > -900) {
                Vec3 c = local(v(w.x, piso, w.z));
                onda(bate, c, 16, .34, 5, 1.5);
                poeira(v(w.x, piso, w.z), 1.2, 7, 1.2);
            }
            dobra(bate, onde, 8, .6, .35);
            quadros(COM_COR, TINTA[0], w);
            if (perto(w, 40)) {
                ScreenFx.flash(0xFFB259, .25f, 3);
            }
            Tinta.treme(w, .34, 4.5);
        }

        private Vec3 pos(double t) {
            return local(centro(alvo, ate)).scale(Tinta.cl((t - SAI) / (bate - SAI)));
        }

        @Override
        void passa(double t) {
            if (!bateu && t >= bate) {
                explode();
            }
            double q = t - bate;
            foco = q > 0 ? onde : pos(t);
            meio = foco;
            br = q > 0 ? 2 : .5;
            alc = q > 0 ? 9 : 4;
            luz = q > 0 ? 1.5 * Math.exp(-q * 2.2) + .3 * (1 - Tinta.su((q - .8) / 1.4)) : .5;
        }

        @Override
        void desenha(double t) {
            double q = t - bate;
            if (q < 0) {
                Vec3 p = pos(t);
                Vec3 d = onde.lengthSqr() < 1e-4 ? v(0, 0, 1) : onde.normalize();
                ShigPecas.bola(p, .5 * Tinta.su(t / .11), d, t > SAI ? Math.min(3.2, (t - SAI) * 22) : 0, t * 3, .08, v);
            } else if (piso > -900) {
                Vec3 c = local(v(o.x, piso, o.z));
                for (int i = 0; i < 3; i++) {
                    ShigPecas.linguas(i + 1, t + i * 3, onde.x, c.y, onde.z, 1, q > .1 ? Tinta.su((q - .1) / .25) * (1 - Tinta.su((q - 1.1 - .25 * i) / 1.2)) * .9 : 0, v);
                }
            }
        }
    }

    private static final class Raio extends Cena {
        private final int alvo;
        private final Vec3 ate;
        private final Raios fitas = new Raios();
        private int quadro = -1;
        private Vec3 onde;
        private double piso;

        Raio(int id, Vec3 de, Vec3 ate, int alvo) {
            super(id, de, reto(ate.subtract(de)), SAI + 3.4);
            this.alvo = alvo;
            this.ate = ate;
            this.cor = CORES[1];
            onde = local(ate);
            Vec3 w = centro(alvo, ate);
            double y = Tinta.piso(w, 0, 4);
            piso = y > -900 ? local(v(w.x, y, w.z)).y : onde.y - 1;
            Sorte r = dado();
            List<float[]> b = new ArrayList<>(), f = new ArrayList<>();
            for (int i = 0; i < n(170); i++) {
                Vec3 d = ShigPecas.un(r);
                b.add(brasa(onde.add(d.scale(.3)), d.scale(3 + 8 * r.d()), SAI + .5 * r.d() * r.d(), .25 + .5 * r.d(), .02 + .04 * r.d(), .6));
            }
            for (int i = 0; i < 16; i++) {
                f.add(ShigPecas.fumo(onde.add((r.d() - .5) * .7, (r.d() - .5) * 1.4, (r.d() - .5) * .5), (r.d() - .5) * .5, .7 + .6 * r.d(), (r.d() - .5) * .5, SAI + .5 + 1.5 * r.d(), .8 + .7 * r.d(),
                        .12 + .16 * r.d()));
            }
            bota(ShigPecas.brasas(b, 5, 8, -.6f, false));
            if (alvo >= 0) {
                bota(ShigPecas.fumos(f, 6, new float[] {.50f, .47f, .46f}, new float[] {.29f, .27f, .28f}));
            }
            Vec3 c = v(onde.x, piso, onde.z);
            onda(SAI, c, 16, .2, 6, 1.3);
            Tinta.depois(SAI, () -> {
                poeira(mundo(c), 1, 4.5, .9);
                quadros(COM_COR, TINTA[1], ate);
                if (perto(ate, 40)) {
                    ScreenFx.flash(0xFFF2B3, .3f, 3);
                }
                Tinta.treme(ate, .28, 5);
            });
        }

        private void ramos(List<Traco> l, Sorte r, Vec3 a, Vec3 b) {
            Vec3[] p = ShigPecas.zig(r, a, b, 15, .055);
            l.add(new Traco(p, .20, true));
            for (int i = 0; i < 9; i++) {
                Vec3 k = p[1 + (int) (r.d() * 13)];
                Vec3[] q = ShigPecas.zig(r, k, k.add((r.d() - .5) * 2.6, (r.d() - .45) * 2, .6 + 1.8 * r.d()), 6, .16);
                l.add(new Traco(q, .03 + .04 * r.d(), false));
                if (r.d() < .6) {
                    l.add(new Traco(ShigPecas.zig(r, q[3], q[3].add(r.d() - .5, r.d() - .5, r.d() * .8), 4, .2), .02, false));
                }
            }
        }

        @Override
        void passa(double t) {
            double q = t - SAI, pr = q > 0 ? Tinta.su(q / .06) * (1 - Tinta.su((q - 2.4) / .35)) : 0;
            boolean liga = q > 0 && q < .55;
            onde = local(centro(alvo, ate));
            int st = (int) Math.floor((t + t0) * 12);
            double h = .7 + .3 * ShigPecas.ha(st % 997);
            foco = q > 0 ? onde : Vec3.ZERO;
            meio = foco;
            br = q > 0 ? 1.2 : .4;
            alc = q > 0 ? 7 : 3;
            luz = liga ? .85 * h : q > 0 ? .5 * h * pr * (alvo >= 0 ? 1 : 0) : .3 * h;
            int chaveQ = st * 2 + (liga ? 1 : 0);
            if (chaveQ == quadro) {
                return;
            }
            quadro = chaveQ;
            Sorte r = new Sorte(st % 100000 * 7919 + 13);
            List<Traco> l = new ArrayList<>();
            Entity e = quem(alvo);
            if (liga) {
                ramos(l, r, Vec3.ZERO, onde);
                for (int i = 0; i < 7; i++) {
                    double a = r.d() * PI2, R = 1.2 + 1.7 * r.d();
                    Vec3 p0 = i < 4 ? v(onde.x + Math.cos(a) * .3, piso + .06, onde.z + Math.sin(a) * .3) : onde;
                    Vec3[] p = ShigPecas.zig(r, p0, v(onde.x + Math.cos(a) * R, i < 4 ? piso + .06 : onde.y + 1.4 * (r.d() - .4), onde.z + Math.sin(a) * R), 7, .14);
                    for (int j = 0; j < p.length; j++) {
                        p[j] = v(p[j].x, Math.max(p[j].y, piso + .05), p[j].z);
                    }
                    l.add(new Traco(p, .035 + .03 * r.d(), false));
                }
            }
            if (pr > .02 && e != null && e.isAlive()) {
                double alt = e.getBbHeight() / 1.8;
                ShigPecas.faiscas(l, t + t0, v(onde.x, onde.y - e.getBbHeight() / 2, onde.z), e.getBbWidth() / .6, alt, pr * (q < .6 ? 1 : .6), 15, 9);
            }
            fitas.muda(l);
        }

        @Override
        void desenha(double t) {
            fitas.desenha(v);
        }

        @Override
        void solta() {
            super.solta();
            fitas.solta();
        }
    }

    private static final class Gelo extends Cena {
        private static final double BATE = .6, QUEBRA = 3.4;
        private final Vec3 onde;

        private record E(Vec3 p, Vec3 d, double h, double r, double t, double sai) {
        }

        Gelo(int id, Vec3 de, Vec3 ate, int alvo) {
            super(id, de.subtract(reto(ate.subtract(de)).scale(.8)).subtract(0, 1.35, 0), reto(ate.subtract(de)), QUEBRA + 1.8);
            cor = CORES[2];
            alc = 4.5;
            br = 1;
            Vec3 a = local(ate);
            double ZB = Math.max(3.2, a.z);
            onde = v(0, chao(this, 0, ZB), ZB);
            Entity e = quem(alvo);
            double alt = e == null ? 1 : Mth.clamp(e.getBbHeight() / 1.8, .5, 3.5), lar = e == null ? 1 : Mth.clamp(e.getBbWidth() / .6, .7, 4);
            // on somebody in the air the ice closes where they are
            Vec3 pe = e == null ? onde : local(e.position());
            if (Math.abs(pe.y - onde.y) < 1.5) {
                pe = v(pe.x, onde.y, pe.z);
            }
            Sorte r = dado();
            List<E> es = new ArrayList<>(), bl = new ArrayList<>();
            int filas = (int) Mth.clamp(ZB * 2.4, 12, 60);
            for (int i = 0; i < filas; i++) {
                double u = (i + .5) / filas;
                int k = i % 2;
                double px = (r.d() - .5) * (k == 1 ? 1.9 : .8), pz = 1.7 + u * (ZB - 3);
                es.add(new E(v(px, chao(this, px, pz) - .1, pz), v((r.d() - .5) * .55, 1, .30 + .5 * r.d()), (.7 + 1.3 * r.d() + u) * (k == 1 ? .6 : 1), (.12 + .16 * r.d() + u * .1) * (k == 1 ? .8 : 1),
                        .1 + u * .45, 3.3 + u * .22 + .05 * r.d()));
            }
            for (int i = 0; i < 22; i++) {
                double an = r.d() * PI2, R = (.7 + .7 * r.d()) * lar;
                es.add(new E(pe.add(Math.cos(an) * R, -.08, Math.sin(an) * R), v(Math.cos(an) * .9, 1, Math.sin(an) * .9), .4 + .8 * r.d(), .09 + .12 * r.d(), BATE + .02 + .12 * r.d(), QUEBRA + .1 * r.d()));
            }
            for (int i = 0; i < (alvo >= 0 ? 15 : 0); i++) {
                double an = i / 15.0 * PI2 + r.d() * .3, R = (.22 + .28 * r.d()) * lar;
                bl.add(new E(pe.add(Math.cos(an) * R, -.12, Math.sin(an) * R), v(Math.cos(an) * .22, 1, Math.sin(an) * .22), (1.5 + 1.25 * r.d()) * alt, (.30 + .2 * r.d()) * lar, BATE - .03 + .08 * r.d(),
                        QUEBRA + .06 * r.d()));
            }
            List<E> todos = new ArrayList<>(es);
            todos.addAll(bl);
            List<float[]> c = new ArrayList<>(), k = new ArrayList<>(), b = new ArrayList<>(), f = new ArrayList<>();
            for (E x : todos) {
                Vec3 d = x.d.normalize();
                for (int i = 0; i < n(x.r > .28 ? 16 : 7); i++) {
                    c.add(ShigPecas.placa(x.p.add(d.scale(x.h * r.d())).add((r.d() - .5) * x.r * 2, .1, (r.d() - .5) * x.r * 2), (r.d() - .5) * 5, 1 + 3.5 * r.d(), (r.d() - .5) * 5, x.sai + .06 * r.d(),
                            .7 + .8 * r.d(), .06 + .22 * r.d() * r.d(), 10));
                }
                for (int i = 0; i < 4; i++) {
                    k.add(ShigPecas.placa(x.p.add(0, .15, 0), (r.d() - .5) * 4, 2 + 3 * r.d(), (r.d() - .5) * 4, x.t + .02 * r.d(), .4 + .4 * r.d(), .04 + .09 * r.d(), 11));
                }
                f.add(ShigPecas.fumo(x.p.add(0, .18, 0), (r.d() - .5) * 1.2, .25 + .3 * r.d(), (r.d() - .5) * 1.2, x.t + .02, .6 + .6 * r.d(), .18 + .22 * r.d()));
            }
            for (int i = 0; i < n(120); i++) {
                double an = r.d() * PI2, R = .7 + 1.4 * r.d();
                b.add(brasa(pe.add(Math.cos(an) * R, .2 + 2.2 * r.d(), Math.sin(an) * R), v((r.d() - .5) * .3, -.35 * r.d(), (r.d() - .5) * .3), BATE + 3 * r.d(), .8 + 1.2 * r.d(), .012 + .022 * r.d(), .4));
            }
            float[] g1 = {.36f, .62f, .86f}, g2 = {.86f, 1, 1.08f};
            bota(ShigPecas.cristais(lista(es), 3, false));
            if (!bl.isEmpty()) {
                bota(ShigPecas.cristais(lista(bl), 9, true));
            }
            bota(ShigPecas.placas(c, 3, 0, g1, g2));
            bota(ShigPecas.placas(k, 5, 0, g1, g2));
            bota(ShigPecas.brasas(b, 7, 9, -.1f, true));
            bota(ShigPecas.fumos(f, 2, new float[] {.88f, .95f, 1}, new float[] {.62f, .76f, .88f}));
            onda(BATE, pe, 14, .2, 7, 1.2);
            onda(QUEBRA, pe, 14, .2, 7, 1.2);
            dobra(BATE, pe.add(0, 1.05, 0), 4, .4, .25);
            Vec3 w = mundo(pe);
            Tinta.depois(BATE, () -> {
                quadros(PRETO_BRANCO, TINTA[2], w);
                Tinta.treme(w, .2, 7);
            });
            Tinta.depois(QUEBRA, () -> {
                poeira(w, .9, 3.6, .8);
                Tinta.treme(w, .2, 6);
            });
        }

        private static List<float[]> lista(List<E> l) {
            List<float[]> o = new ArrayList<>();
            for (E e : l) {
                o.add(ShigPecas.cristal(e.p, e.d.x, e.d.y, e.d.z, e.h, e.r, e.t, e.sai, 0));
            }
            return o;
        }

        @Override
        void passa(double t) {
            double q = t - BATE;
            foco = q > 0 ? onde.add(0, 1.05, 0) : v(0, .4, Tinta.mx(1.5, onde.z, Tinta.cl((t - .1) / .45)));
            meio = foco;
            luz = q > 0 ? (.9 * Math.exp(-q * 4) + .28) * (1 - Tinta.su((t - QUEBRA) / .5)) : .6;
        }
    }
}
