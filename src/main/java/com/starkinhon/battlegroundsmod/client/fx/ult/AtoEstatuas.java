// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Whoever Rukia froze, whichever move did it (SubNet.BL_ICE, BL_FLOWER): ice grown over the body from the feet or from the wound,
// with them to be seen inside, and the lotus of her Bankai round it. It cracks and goes to pieces when the server says so. One act
// holds them all: a wave can catch a crowd.
final class AtoEstatuas extends AtoRukia {
    private static final class Gelado {
        final int id, jeito;
        final float t0, dura;
        // from the anchor: the feet, and where the ice starts
        Vector3f pes;
        final Vector3f foco;
        // next to a player's: how tall and how wide
        final float alto, largo;
        float fim = -1;
        Corpo corpo;
        double visto = -9;
        final Vals u = new Vals();

        Gelado(int id, int jeito, float t0, float dura, Vector3f pes, Vector3f foco, float alto, float largo) {
            this.id = id;
            this.jeito = jeito;
            this.t0 = t0;
            this.dura = dura;
            this.pes = pes;
            this.foco = foco;
            this.alto = alto;
            this.largo = largo;
        }

        boolean flor() {
            return jeito == SubNet.ICE_FLOWER;
        }

        float frio(float t) {
            return fim < 0 ? 1 : 1 - su((t - fim - .6f) / .8f);
        }
    }

    private final List<Gelado> gelados = new ArrayList<>();
    private final Lote petalas;
    private final Peca flor = RukiaPecas.flor(26);
    private float ultimo = INI;

    AtoEstatuas(Vec3 pos, double agora) {
        super(-1, pos, new Vec3(0, 0, 1), "", 8, agora, RukiaPecas.cacos(15, 1, 0), RukiaPecas.neve(.7f), RukiaPecas.bruma(.42f, .5f));
        petalas = lote(RukiaPecas.cacos(5.5f, .16f, .34f));
        e.poe(new Vector3f(), 0, 1);
    }

    boolean cabe(Vec3 pos) {
        return pos.distanceToSqr(ancora.x, ancora.y, ancora.z) < 300 * 300;
    }

    private Gelado de(int id) {
        for (int i = gelados.size() - 1; i >= 0; i--) {
            if (gelados.get(i).id == id && gelados.get(i).fim < 0) {
                return gelados.get(i);
            }
        }
        return null;
    }

    // dura: when it is due to break, from now
    void gela(int id, int jeito, Vec3 pos, Vec3 ferida, float dura, double agora) {
        tempo(agora);
        ultimo = t;
        Entity x = quem(id);
        Gelado antes = de(id);
        if (antes != null) {
            // another of her moves on top: the ice that was there goes on as that one's
            antes.fim = t - 9;
        }
        float alto = x == null ? 1 : Mth.clamp(x.getBbHeight() / 1.8f, .4f, 6), largo = x == null ? 1 : Mth.clamp(x.getBbWidth() / .6f, .5f, 6);
        Vector3f p = rel(x == null ? pos : x.position()), f = switch (jeito) {
            case SubNet.ICE_SHIRA -> rel(ferida);
            case SubNet.ICE_HAKUREN -> new Vector3f(p).add(0, alto, 0);
            default -> new Vector3f(p);
        };
        gelados.add(new Gelado(id, jeito, t, dura, p, f, alto, largo));
        if (jeito == SubNet.ICE_TRAP) {
            punhado(ns, n(50), new Vector3f(p).add(0, .9f * alto, 0), v(0, .6, .2), t, 4, 1, .035, 1.3, 0);
            nuvem(8, p, t, new Nuvem(.6, 2.2, .42, 1.3));
            Tinta.treme(mundo(p), .06, 8);
        }
    }

    @Override
    float solo(float x, float z) {
        return 0;
    }

    // Everything here is in blocks from the anchor already: only the ground under each piece has to be found.
    private float piso(Vector3f p) {
        return (float) (ShikaPecas.piso(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z) - ancora.y);
    }

    @Override
    void caco(Lote l, Vector3f p, Vector3f v, float t, double dura, double g, double e) {
        l.mais(this.t, t, (float) dura, p.x, p.y, p.z, KamePecas.ha(l.quantos() * 1.73 + 8), v.x, v.y, v.z, t, (float) g, piso(p), (float) dura, (float) e);
    }

    @Override
    void floco(Lote l, Vector3f p, Vector3f v, float t, double dura, double g, double s) {
        l.mais(this.t, t, (float) dura, p.x, p.y, p.z, KamePecas.ha(l.quantos() * 2.17 + 5), v.x, v.y, v.z, t, (float) dura, (float) g, (float) s, piso(p));
    }

    @Override
    void rolo(Vector3f p, Vector3f v, float t, double dura, double g) {
        bs.mais(this.t, t, (float) dura, p.x, p.y, p.z, KamePecas.ha(bs.quantos() * 1.91 + 3), v.x, v.y, v.z, t, (float) dura, (float) g, piso(p));
    }

    // It breaks. true = this one is held here
    boolean parte(int id, double agora) {
        Gelado g = de(id);
        if (g == null) {
            return false;
        }
        tempo(agora);
        parte(g);
        return true;
    }

    // It melts away without breaking.
    boolean derrete(int id, double agora) {
        Gelado g = de(id);
        if (g == null) {
            return false;
        }
        tempo(agora);
        g.fim = t;
        ultimo = t;
        return true;
    }

    private void parte(Gelado g) {
        g.fim = ultimo = t;
        // a crowd breaking at once: each with less, all of them with enough
        int vivos = 0;
        for (Gelado o : gelados) {
            vivos += o.fim < 0 || o.fim > t - .3f ? 1 : 0;
        }
        float k = Math.min(1, 6f / vivos), al = g.alto, la = g.largo;
        for (int i = (int) (n(g.flor() ? 40 : 46) * k); i > 0; i--) {
            double y = .1 + 1.75 * r.d(), a = r.d() * 6.283, q = (y > .75 && y < 1.4 ? .42 : .24) * Math.sqrt(r.d()) * la;
            caco(cs, v(Math.cos(a) * q, y * al, Math.sin(a) * q * .8).add(g.pes), v(Math.cos(a) * (1 + 3 * r.d()), .6 + 3.2 * r.d(), Math.sin(a) * (1 + 3 * r.d())), (float) (t + .03 * r.d()), 1 + .7 * r.d(),
                    (.045 + .13 * Math.pow(r.d(), 1.8)) * Math.sqrt(al), 1 + r.d());
        }
        for (int i = (int) (n(g.flor() ? 150 : 90) * k); i > 0; i--) {
            double a = r.d() * 6.283;
            floco(ns, v(Math.cos(a) * .35 * r.d() * la, (.1 + 1.8 * r.d()) * al, Math.sin(a) * .3 * r.d() * la).add(g.pes), v(Math.cos(a) * 2.4 * r.d(), .4 + 1.8 * r.d(), Math.sin(a) * 2.4 * r.d()), (float) (t + .05 * r.d()),
                    1.1 + 1.1 * r.d(), .018 + .03 * r.d() * r.d(), 1);
        }
        if (g.flor()) {
            for (int i = (int) (n(95) * k); i > 0; i--) {
                double a = r.d() * 6.283, el = r.d(), q = (.3 + 2.1 * r.d()) * (1 - .35 * el) * la;
                caco(petalas, v(Math.cos(a) * q, .15 + 1.9 * el * r.d() * al, Math.sin(a) * q).add(g.pes), v(Math.cos(a) * (.6 + 1.7 * r.d()), .8 + 2.6 * r.d(), Math.sin(a) * (.6 + 1.7 * r.d())), (float) (t + .10 * r.d()),
                        1.9 + r.d(), .10 + .24 * Math.pow(r.d(), 1.6), 1.5 + .8 * r.d());
            }
            for (int i = (int) (n(90) * k); i > 0; i--) {
                double a = r.d() * 6.283, q = 2.2 * r.d() * la;
                floco(ns, v(Math.cos(a) * q, .3 + 2 * r.d(), Math.sin(a) * q).add(g.pes), v(Math.cos(a) * r.d(), 1 + 1.4 * r.d(), Math.sin(a) * r.d()), (float) (t + .3 * r.d()), 1.8 + 1.5 * r.d(), .02 + .03 * r.d() * r.d(), 1.6);
            }
        }
        Tinta.treme(mundo(g.pes), g.flor() ? .03 : .05, 7);
    }

    @Override
    void quadro(double agora) {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        gelados.removeIf(g -> {
            boolean foi = g.fim >= 0 && t > g.fim + 1.5f;
            if (foi && g.corpo != null) {
                g.corpo.livra();
            }
            return foi;
        });
        for (Gelado g : gelados) {
            if (g.fim < 0) {
                Entity x = quem(g.id);
                if (x != null) {
                    g.pes = rel(x.getPosition(UltCena.parcial()));
                }
                if (t > g.t0 + g.dura + .7f) {
                    // the word never came (it went too far away)
                    parte(g);
                }
            }
        }
        gelados.sort(Comparator.comparingDouble(g -> mundo(g.pes).distanceToSqr(cam)));
        geada.limpa();
        for (Gelado g : gelados) {
            float q = t - g.t0, raio = g.jeito == SubNet.ICE_SHIRA ? 1.9f : g.jeito == SubNet.ICE_TRAP ? 2.3f : g.flor() ? 2.9f : 0;
            if (raio > 0 && !geada.cheia()) {
                geada.mancha(g.pes, raio * (.4f + .6f * g.largo) * eo(q / .5f), g.frio(t) * (g.flor() ? .9f : 1));
            }
        }
        luz(pe, .3f, 1, 0);
    }

    private void copia(Gelado g, int ordem) {
        // the pose underneath still moves a little: the near ones follow it
        double agora = UltCena.agora();
        if (g.corpo != null && (g.fim >= 0 || agora - g.visto < (ordem < 4 ? 0 : .1 + .02 * ordem))) {
            return;
        }
        Corpo c = quem(g.id) instanceof LivingEntity l && l.isAlive() && !l.isInvisible() ? Corpo.de(l) : null;
        if (c != null) {
            if (g.corpo != null) {
                g.corpo.livra();
            }
            g.corpo = c;
            g.visto = agora;
        }
    }

    @Override
    void pecas() {
        desenha(cs);
        desenha(petalas);
        desenha(ns);
        for (int i = 0; i < gelados.size(); i++) {
            Gelado g = gelados.get(i);
            float q = t - g.t0;
            if (g.fim >= 0 || q <= 0) {
                continue;
            }
            float racha = su((q - g.dura + .45f) / .45f);
            if (g.flor() && q > .22f) {
                flor.u.set("uP", g.pes.x, g.pes.y, g.pes.z).set("uF", 2.55f * (.35f + .65f * Math.max(g.largo, g.alto * .8f)), c1((q - .22f) / .95f), racha, 3.1f + g.id % 7);
                flor.desenha(this, null);
            }
            if (FxAnchor.firstPersonSelf(g.id)) {
                continue;
            }
            copia(g, i);
            if (g.corpo != null) {
                float cresce = switch (g.jeito) {
                    case SubNet.ICE_HAKUREN -> 1.9f * eo(q / .2f);
                    case SubNet.ICE_SHIRA -> 1.75f * su(q / .55f);
                    case SubNet.ICE_TRAP -> 2.4f * su(q / .35f);
                    default -> 2.4f * eo(q / (g.flor() ? .3f : .22f));
                };
                boolean dosPes = g.jeito != SubNet.ICE_HAKUREN && g.jeito != SubNet.ICE_SHIRA;
                Vector3f f = dosPes ? g.pes : g.foco;
                g.corpo.gelo(this, g.u.set("uE", f.x, f.y, f.z, cresce * Math.max(g.alto, dosPes ? 0 : g.largo)).set("uRac", racha).set("uG", .55f * RukiaPecas.PX * (float) Math.sqrt(g.alto)).set("uMd", dosPes ? 0 : 1));
            }
        }
        desenha(bs);
    }

    @Override
    Vec3 centro() {
        return gelados.isEmpty() ? mundo(pe) : mundo(gelados.get(0).pes);
    }

    @Override
    Vector3f claro() {
        return gelados.isEmpty() ? pe : gelados.get(0).pes;
    }

    @Override
    boolean minha(String skill) {
        return true;
    }

    @Override
    boolean quieto() {
        return true;
    }

    @Override
    float fim() {
        return gelados.stream().anyMatch(g -> g.fim < 0) ? t + 9 : ultimo + 3.6f;
    }

    @Override
    void livra() {
        super.livra();
        gelados.forEach(g -> {
            if (g.corpo != null) {
                g.corpo.livra();
            }
        });
    }
}
