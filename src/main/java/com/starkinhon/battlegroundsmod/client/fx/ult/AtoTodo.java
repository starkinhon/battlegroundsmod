// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.TodoPecas.Raio;
import com.starkinhon.battlegroundsmod.client.fx.ult.TodoPecas.Raios;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.fx.Smoke;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.TodoNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Todo (forja/todo-remake/site/golpes/todo.js, approved whole 2026-12-31). As Goku's: the sky is never touched,
// they only light the place they happen in, and the server says each moment (TodoNet). Here is what several of his moves share: the
// blow of a fist, the clap, the Black Flash's lightning. The page's numbers, move by move, are in the classes below it.
abstract class AtoTodo extends AtoGoku {
    // the blue of his energy and the red of his Black Flash
    static final float[] AZ = {.42f, .92f, 1.1f}, VF = {1, .035f, .06f};

    // a flash that opens and dies: palma, the clap's, or the fist's
    private record Claro(Vector3f p, float t, float k, float semente, int pal, boolean palma) {
    }

    private record Dobra(Vector3f p, float raio, float forca, float t, float dura) {
    }

    // The lit edge of somebody: from when, how long.
    private record Borda(int id, float t, float dura, float some, float dela) {
    }

    final Sorte r;
    final TodoPecas.Sos sos = new TodoPecas.Sos();
    private final Lote ar = lote(TodoPecas.estalo(TodoPecas.CIANO)), arN = lote(TodoPecas.estalo(TodoPecas.NEGRO)), laminas = lote(TodoPecas.pancada(TodoPecas.CIANO)),
            laminasN = lote(TodoPecas.pancada(TodoPecas.NEGRO)), gotas = lote(TodoPecas.respingo(TodoPecas.CIANO, 9)), gotasP = lote(TodoPecas.respingo(TodoPecas.CIANO, 2)),
            gotasN = lote(TodoPecas.respingo(TodoPecas.NEGRO, 8)), rolos;
    private final List<Claro> claros = new ArrayList<>();
    private final List<Dobra> dobras = new ArrayList<>();
    private final List<Borda> bordas = new ArrayList<>();
    private final List<Raios> raios = new ArrayList<>();
    float alcance = 8, acaba = 1.0e9f;
    private Vec3 meio;
    private boolean apagado;

    AtoTodo(int golpe, int dono, Vec3 pos, Vec3 dir, double agora) {
        super(golpe, dono, pos, dir, agora);
        cena = "todo";
        bloom = .22f;
        brilhoSo = true;
        r = new Sorte((int) (Math.random() * 1.0e6));
        cor(AZ);
        v.set("uTinge", 0).set("uCinza", 0).set("uOndaF", 0);
        meio = pos;
        rolos = lote(TodoPecas.rolo(Minecraft.getInstance().level == null ? 0xB9AA90 : Smoke.groundColor(Minecraft.getInstance().level, pos)));
    }

    // What goes on this frame: s seconds since the move began.
    abstract void anda(float s);

    // Pieces of its own, after the smoke and before the light.
    void pecas(float s) {
    }

    // ---------- the page's tools ----------

    // The page's x, y, z (z forward) as a direction, and round a point.
    Vector3f vai(double x, double y, double z) {
        return GokuPecas.vira(x, y, z, rx, rz);
    }

    Vector3f perto(Vector3f p, double x, double y, double z) {
        return vai(x, y, z).add(p);
    }

    static LivingEntity vivo(int id) {
        return Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(id) instanceof LivingEntity l && l.isAlive() ? l : null;
    }

    static Entity coisa(int id) {
        return Minecraft.getInstance().level == null || id < 0 ? null : Minecraft.getInstance().level.getEntity(id);
    }

    Vector3f onde(Entity e) {
        return rel(e.getPosition(UltCena.parcial()));
    }

    // Between his palms.
    Vector3f palmas() {
        Entity e = entidade();
        if (e == null) {
            return perto(pe, 0, 1.05, .55);
        }
        Vec3 o = Vec3.directionFromRotation(e.getViewXRot(1), e.getViewYRot(1));
        return rel(e.getPosition(UltCena.parcial()).add(0, e.getBbHeight() * .62, 0).add(o.scale(.6)));
    }

    boolean olhos() {
        return FxAnchor.firstPersonSelf(dono);
    }

    // Is this near enough for the screen to feel it?
    boolean sente(Vector3f p) {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(mundo(p)) < 48 * 48;
    }

    void treme(Vector3f p, float k, float solta) {
        Tinta.treme(mundo(p), k, solta);
    }

    // The two negative frames and the blur that comes right after them.
    void estampa(Vector3f p, float borra, int dura) {
        if (sente(p)) {
            Vec3 m = mundo(p);
            ScreenFx.impactFrame(new int[] {24, 24}, 1, 0xFFFFFF, m, 0);
            Tinta.depois(.1, () -> ScreenFx.radialBlur(m, borra, dura));
        }
    }

    void vinheta(Vector3f p, int cor, float f) {
        if (f > .02f && sente(p)) {
            ScreenFx.vignette(cor, f, 3);
        }
    }

    // The light on the place, stronger at night.
    void brilha(Vector3f p, float f) {
        luz(p, .5f, alcance, f * (1 + 1.2f * noite));
    }

    void brilhaVermelho(Vector3f p, float f) {
        cor(VF);
        v.set("uTinge", 1);
        luz(p, .3f, alcance, f * (1.8f + .4f * noite));
    }

    void dobra(Vector3f p, float raio, float forca, float dura) {
        dobras.add(new Dobra(new Vector3f(p), raio, forca, t, dura));
    }

    void borda(int id, float espera, float dura, float some, float dela) {
        if (id >= 0) {
            bordas.add(new Borda(id, t + espera, dura, some, dela));
        }
    }

    void arPraFora(Vector3f p, Vector3f eixo, Vector3f fr, float raio, float dura, float abre, float espera, int pal) {
        for (int s = 1; s >= -1; s -= 2) {
            (pal == 0 ? ar : arN).mais(t, t + espera, dura, p.x, p.y, p.z, t + espera, eixo.x, eixo.y, eixo.z, raio, fr.x, fr.y, fr.z, abre, dura, s, s > 0 ? semente() : semente, pal);
        }
    }

    private float semente;

    private float semente() {
        return semente = r.f();
    }

    void rolo(Vector3f p, float de, float ate, float alto, float dura, float espera) {
        rolos.mais(t, t + espera, dura, p.x, p.y, p.z, t + espera, de, ate, alto, 0, dura, r.f());
    }

    // The clap: the air gets away in two trumpet mouths, a flash between the hands, drops of light.
    void palma(Vector3f p, Vector3f eixo, Vector3f fr, float k, float dura) {
        arPraFora(p, eixo, fr, k, dura, .36f, 0, 0);
        Vector3f a = new Vector3f(fr).fma(-fr.dot(eixo), eixo);
        a = a.lengthSquared() < 1.0e-4f ? new Vector3f(0, 1, 0) : a.normalize();
        Vector3f b = new Vector3f(eixo).cross(a);
        for (int i = n(30); i > 0; i--) {
            double g = r.d() * 6.283;
            Vector3f d = new Vector3f(eixo).mul((r.f() - .5f) * .7f).fma((float) Math.sin(g), a).fma((float) Math.cos(g), b);
            Vector3f q = new Vector3f(d).mul(.15f).add(p);
            d.mul(k * (2 + 3.5f * r.f()));
            float q0 = t + .02f * r.f(), vive = .16f + .22f * r.f();
            gotasP.mais(t, q0, vive, q.x, q.y, q.z, q0, d.x, d.y, d.z, vive, .012f + .02f * r.f() * r.f());
        }
        claros.add(new Claro(new Vector3f(p), t, k, r.f() * 40, 0, true));
        dobra(p, k * 1.7f, .6f, .28f);
    }

    void palma(Vector3f p, float k, float dura) {
        palma(p, vai(1, 0, 0), vai(0, 0, 1), k, dura);
    }

    // The blow of a fist: blades of light, a flash, a mouth of air the way it goes, drops.
    void soco(Vector3f p, Vector3f rumo, float k, int quantas, float puxa, float lente, boolean chao, int pal) {
        Vector3f d = new Vector3f(rumo).normalize();
        for (int i = n(quantas); i > 0; i--) {
            float f = r.f();
            Vector3f q = VegetaPecas.un(r).fma(puxa * (f < .3f ? 2.2f : .7f), d).normalize();
            if (chao && q.y < .08f) {
                q.y = .08f + .3f * r.f();
                q.normalize();
            }
            float q0 = t + .03f * r.f(), vive = .16f + .16f * r.f(), comp = k * (1.1f + 2.6f * r.f() * r.f() + (f < .3f ? 1.1f : 0));
            (pal == 0 ? laminas : laminasN).mais(t, q0, vive, p.x, p.y, p.z, q0, q.x, q.y, q.z, comp, k * (.045f + .10f * r.f() * r.f()), vive, (r.f() - .5f) * .8f, 0, r.f() * 6.283f, r.f());
        }
        for (int i = n(46); i > 0; i--) {
            Vector3f q = VegetaPecas.un(r).fma(.6f, d);
            if (chao) {
                q.y = Math.abs(q.y);
            }
            float q0 = t + .04f * r.f(), vive = .25f + .4f * r.f(), f = k * (3 + 9 * r.f());
            (pal == 0 ? gotas : gotasN).mais(t, q0, vive, p.x + q.x * .2f, p.y + q.y * .2f, p.z + q.z * .2f, q0, q.x * f, q.y * f, q.z * f, vive, .018f + .028f * r.f() * r.f());
        }
        arPraFora(p, d, Math.abs(d.y) > .8f ? vai(0, 0, 1) : new Vector3f(0, 1, 0), k * 2.7f, .34f, .16f, 0, pal);
        dobra(p, k * 3.4f, lente, .3f);
        claros.add(new Claro(new Vector3f(p), t, k, r.f() * 40, pal, false));
    }

    void gota(Vector3f p, Vector3f vel, float vive, float g) {
        gotas.mais(t, t, vive, p.x, p.y, p.z, t, vel.x, vel.y, vel.z, vive, g);
    }

    // The black lightning out of a point, with its black drops.
    void negro(Vector3f p, Vector3f rumo, float forca, int quantos, float puxa, float sobe, float fica) {
        if (olhos()) {
            // through his own eyes they would hide the whole fight
            forca *= .55f;
        }
        List<Raio> l = new ArrayList<>();
        Vector3f d0 = new Vector3f(rumo).normalize(), lado = new Vector3f(-d0.z, 0, d0.x);
        lado = lado.lengthSquared() < .1f ? new Vector3f(1, 0, 0) : lado.normalize();
        float k = 1.2f * forca;
        for (int i = 0; i < quantos; i++) {
            Vector3f d = VegetaPecas.un(r);
            d.y *= .55f;
            d.fma(puxa, d0).add(0, sobe, 0).fma((r.f() * 2 - 1) * .8f, lado).normalize();
            if (d.y < -.25f) {
                d.y = -.25f;
                d.normalize();
            }
            l.add(new Raio(new Vector3f(d).mul(.15f).add(p), d, (1.9f + 2.9f * r.f()) * k, (.15f + .13f * r.f()) * k, t, r.f() * 1.2f, fica + 2 * r.f(), 7 + 4 * r.f(), .26f, null));
        }
        raios.add(new Raios(l, (int) (r.d() * 1.0e6)));
        for (int i = n(Math.round(70 * forca)); i > 0; i--) {
            Vector3f q = VegetaPecas.un(r).fma(.4f, d0).add(0, .3f, 0);
            float q0 = t + .05f * r.f(), vive = .35f + .5f * r.f(), f = 4 + 10 * r.f();
            gotasN.mais(t, q0, vive, p.x + q.x * .3f, p.y + q.y * .3f, p.z + q.z * .3f, q0, q.x * f, q.y * f, q.z * f, vive, .025f + .04f * r.f() * r.f());
        }
    }

    // The ground cracked in black and red round the hole.
    void racha(Vector3f c, float raio) {
        List<Raio> l = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            double a = (i + .2 + .6 * r.d()) / 10 * 6.283;
            Vector3f d = new Vector3f((float) Math.cos(a), 0, (float) Math.sin(a));
            l.add(new Raio(new Vector3f(c).fma(raio, d), d, 2.4f + 3.4f * r.f(), .15f + .15f * r.f(), t, 1 + r.f() * 1.5f, 16 + 8 * r.f(), 24, .15f, (x, z) -> chao(x, z, c.y, 7)));
        }
        raios.add(new Raios(l, (int) (r.d() * 1.0e6)));
    }

    // ---------- the frame ----------

    @Override
    void quadro(double agora) {
        v.set("uLuz", 0).set("uCinza", 0).set("uTinge", 0).set("uOndaF", 0);
        cor(AZ);
        anda(t - INI);
        dobras.removeIf(d -> t - d.t > d.dura);
        for (Dobra d : dobras) {
            float q = (t - d.t) / d.dura;
            if (q > 0) {
                Tinta.dobra(mundo(d.p), d.raio, d.forca * (1 - q), 2, eo(q, 3) * .9f);
            }
        }
        if (cortado()) {
            v.set("uCinza", v.get("uCinza") * corta);
        }
        apagado = v.get("uLuz") < .02f && v.get("uCinza") < .01f && v.get("uOndaF") < .01f;
    }

    // With its light gone there is nothing to repaint in the world: the whole-screen pass, the heaviest part, stops there.
    @Override
    boolean quieto() {
        return apagado;
    }

    @Override
    void malhas() {
        float s = t - INI;
        bordas.removeIf(b -> t - b.t > b.dura);
        for (Borda b : bordas) {
            if (t > b.t) {
                contorno(b.id, 1, cl((t - b.t - b.some) / b.dela, 0, 1), .9f);
            }
        }
        soltos(rolos);
        pecas(s);
        soltos(ar, arN);
        raios.removeIf(x -> {
            if (x.acabou(t)) {
                x.livra();
                return true;
            }
            return false;
        });
        claros.removeIf(c -> t - c.t > (c.palma ? .4f : .5f));
        clarao(TodoPecas.NEGRO);
        raios.forEach(x -> x.desenha(this, t, true));
        soltos(laminas, laminasN, gotas, gotasP, gotasN);
        raios.forEach(x -> x.desenha(this, t, false));
        clarao(TodoPecas.CIANO);
        porCima(s);
    }

    // What goes over everything: the black heart, the hands.
    void porCima(float s) {
    }

    private void clarao(int pal) {
        for (Claro c : claros) {
            if (c.pal == pal) {
                float w = t - c.t;
                sos.clarao(this, c.p, c.palma ? c.k * mx(.35f, .8f, eo(w / .07f, 3)) : c.k * mx(1.1f, 2.6f, eo(w / .08f, 3)), c.palma ? exp(-w * 15) : 1.15f * exp(-w * 13), c.semente, pal);
            }
        }
    }

    // The lit edge round somebody now: f how much, some 0 whole to 1 gone from the feet up.
    void contorno(int id, float f, float some, float grossa) {
        LivingEntity e = vivo(id);
        if (e == null || f <= .01f || e.isInvisible() || FxAnchor.firstPersonSelf(id)) {
            return;
        }
        Corpo c = Corpo.de(e);
        if (c != null) {
            TodoPecas.borda(this, c, f * corta, some, grossa);
        }
    }

    @Override
    float fim() {
        return acaba;
    }

    // It is over this many seconds from now.
    void acabaEm(float segundos) {
        acaba = t + segundos;
    }

    // Where the fight is now.
    void meio(Vector3f p) {
        meio = mundo(p);
    }

    @Override
    Vec3 centro() {
        return meio;
    }

    @Override
    void livra() {
        super.livra();
        raios.forEach(Raios::livra);
        raios.clear();
        sos.livra();
    }

    static AtoTodo novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case TodoNet.Z -> new AtoTodoPalmas.Troca(dono, pos, dir, (int) b, (int) c, agora);
            case TodoNet.Z_HELD -> new AtoTodoPalmas.Dois(dono, pos, (int) b, agora);
            case TodoNet.C -> new AtoTodoPalmas.Falsa(dono, pos, dir, agora);
            case TodoNet.X -> new AtoTodoPedras.QuebraChao(dono, pos, dir, agora);
            case TodoNet.SHIFT_X -> new AtoTodoPedras.Salto(dono, pos, dir, agora);
            case TodoNet.STONE -> new AtoTodoPedras.Quebra(dono, pos, dir, b, (int) c, agora);
            case TodoNet.B -> new AtoTodoPedras.Bala(dono, pos, dir, (int) b, agora);
            case TodoNet.SHIFT_Z -> new AtoTodoPedras.Trocado(dono, pos, dir, (int) b, agora);
            case TodoNet.V -> new AtoTodoNegro.Jogado(dono, pos, (int) b, agora);
            case TodoNet.SHIFT_V -> new AtoTodoNegro.Garantido(dono, pos, dir, agora);
            default -> null;
        };
    }
}
