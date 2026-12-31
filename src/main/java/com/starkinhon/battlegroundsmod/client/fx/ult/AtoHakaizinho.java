// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.power.powers.bills.Hakaizinho;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Bills' Hakaizinho (Shift + V) as in the approved preview (forja/bills-remake/site/golpes/hakai.js): a little star of four points
// that is born turning at his fingertip and goes through everything like a needle. What it erased stays in the air as pink dust
// along its way, and the holes it opened are born lit and cool down (Tinta.quente).
final class AtoHakaizinho extends AtoDestruicao {
    static final String SKILL = Hakaizinho.SKILL;
    private static final int PEDRA = 1400;

    private final UltGl.Sorte dado = new UltGl.Sorte(83);
    private final Fogo.Fios entra = new Fogo.Fios(3, 0, true).pal(Energia.ROSA);
    private final Fogo.Brasas rasto = new Fogo.Brasas(4, .35f).pal(Energia.ROSA, 1), brasa = new Fogo.Brasas(6, .3f).pal(Energia.ROSA, 0), po = new Fogo.Brasas(7, .5f).pal(Energia.ROSA, 1);
    private final List<Energia.Raiada> raios = new ArrayList<>();
    private final List<Energia.Estouro> estouros = new ArrayList<>();
    // this scene's time when it left the finger and when it last hit something, -1 until then
    private float saiu = -1, bateu = -1, vel = 60, voo = 2;
    private Vector3f de = new Vector3f(), dir = new Vector3f(0, 0, 1), em = new Vector3f();
    private float forte = 1;

    AtoHakaizinho(int dono, Vec3 pes, double agora) {
        super("hakaizinho", dono, pes, agora);
        bloom = .28f;
        v.set("uCorL", 1, .28f, .78f).set("uQ1", .80f, .05f, .48f).set("uQ2", 1.1f, .62f, .98f);
        for (int i = 0; i < 16; i++) {
            Vector3f d = solto(dado);
            entra.poe(new Vector3f(d).mul(.35f + .4f * dado.f()), new Vector3f(d).mul(.05f), 3 + 2 * dado.f(), .02f + .22f * dado.f(), .14f + .1f * dado.f(), .5f, .008f + .012f * dado.f());
        }
    }

    // ---------- the server ----------

    boolean espera(Vec3 onde) {
        return saiu < 0 && !cortado() && ancora.distanceToSqr(onde) < 100;
    }

    // How far this point is from the way it goes.
    boolean passa(Vec3 onde) {
        if (saiu < 0 || cortado()) {
            return false;
        }
        Vector3f p = rel(onde).sub(de);
        float s = p.dot(dir);
        return s > -4 && s < vel * voo + 6 && p.sub(new Vector3f(dir).mul(s)).lengthSquared() < 100;
    }

    void lanca(Vec3 inicio, Vec3 v, int ticks, double agora) {
        tempo(agora);
        saiu = t;
        de = rel(inicio);
        vel = (float) v.length() * 20;
        voo = ticks / 20f;
        dir = v.normalize().toVector3f();
        Vector3f x = new Vector3f(dir).cross(Math.abs(dir.y) > .9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).normalize(), y = new Vector3f(dir).cross(x);
        for (int i = 0; i < n(620); i++) {
            float s = 1 + (vel * voo - 10) * (float) Math.pow(dado.d(), 1.15), a = dado.f() * 6.283f, q = .15f + (float) Math.sqrt(dado.d());
            Vector3f p = new Vector3f(de).add(new Vector3f(dir).mul(s)).add(new Vector3f(x).mul((float) Math.cos(a) * q)).add(new Vector3f(y).mul((float) Math.sin(a) * q));
            rasto.poe(p, new Vector3f((dado.f() - .5f) * .8f, .25f + .5f * dado.f(), (dado.f() - .5f) * .8f).add(new Vector3f(dir).mul(3 * dado.f())), t + s / vel + .02f * dado.f(), .5f + 1.5f * dado.f(),
                    .02f + .075f * dado.f() * dado.f(), .5f);
        }
        raios.add(new Energia.Raiada(dado, de, t, .75f, .28f, 26, dir, .5f, Energia.ROSA));
        Tinta.quente(inicio, v.normalize(), 1.9, vel * voo + 2, voo + .4, 4, dono);
        Tinta.treme(inicio, .06, 10);
        if (perto(inicio, 32) > 0) {
            ScreenFx.radialBlur(inicio, .35f * perto(inicio, 32), 5);
        }
    }

    // It went through someone.
    void acerta(Vec3 pos, double agora) {
        tempo(agora);
        bateu = t;
        em = rel(pos);
        forte = 1;
        raios.add(new Energia.Raiada(dado, em, t, 3.1f, .6f, 58, dir, .35f, Energia.ROSA));
        solta(90, 4, 10, .35f, .6f, .02f, .08f);
        Tinta.treme(pos, .16, 7);
        clarao(pos, 0xFFD1F5, .22f, 3);
        float k = perto(pos, 48);
        if (k > .1f) {
            ScreenFx.impactFrame(new int[] {0, 2}, 1, 0xFF52C7, pos, 0);
        }
    }

    // It met another attack and that one is gone.
    void pulveriza(Vec3 pos, double agora) {
        tempo(agora);
        bateu = t;
        em = rel(pos);
        forte = 3;
        raios.add(new Energia.Raiada(dado, em, t, 11, .75f, 64, dir, .15f, Energia.ROSA));
        estouros.add(new Energia.Estouro(em, t, 5.5f, 1.1f, .37f, 1, Energia.ROSA));
        solta(260, 10, 24, .6f, 1.1f, .05f, .20f);
    }

    private void solta(int n, float v0, float v1, float d0, float d1, float g0, float g1) {
        for (int i = 0; i < n(n); i++) {
            Vector3f d = solto(dado).mul(v0 + v1 * dado.f()).add(new Vector3f(dir).mul(8 * dado.f()));
            brasa.poe(new Vector3f(em), d, t + .03f * dado.f(), d0 + d1 * dado.f(), g0 + g1 * dado.f() * dado.f(), 1);
        }
    }

    // The dust of each block, where and when it goes away.
    @Override
    void bloco(BlockPos p, BlockState era) {
        if (saiu < 0 || t - saiu > voo + .4f || po.quantas() >= n(PEDRA)) {
            return;
        }
        Vector3f r = rel(Vec3.atCenterOf(p)), q = new Vector3f(r).sub(de);
        float s = q.dot(dir);
        if (s < -2 || s > vel * voo + 3 || q.sub(new Vector3f(dir).mul(s)).lengthSquared() > 6) {
            return;
        }
        for (int i = 0; i < n(14); i++) {
            po.poe(new Vector3f(r).add(dado.f() - .5f, dado.f() - .5f, dado.f() - .5f), new Vector3f((dado.f() - .5f) * 1.2f, .3f + .9f * dado.f(), (dado.f() - .5f) * 1.2f).add(new Vector3f(dir).mul((dado.f() - .7f) * 3)),
                    Math.max(t, saiu + s / vel) + .05f * dado.f(), .6f + 1.4f * dado.f(), .04f + .10f * dado.f() * dado.f(), .6f);
        }
    }

    // ---------- the frame ----------

    // The tip of his finger, as the server works it out.
    private Vector3f dedo() {
        Entity e = entidade();
        if (e == null) {
            return new Vector3f(de);
        }
        Vec3 olha = e.getViewVector(UltCena.parcial()), f = Vec3.directionFromRotation(0, e.getViewYRot(UltCena.parcial()));
        return rel(e.getEyePosition(UltCena.parcial()).add(-f.z * .35, 0, f.x * .35).add(olha.scale(.8)).add(0, -.1, 0));
    }

    private Vector3f onde() {
        return saiu < 0 ? dedo() : new Vector3f(dir).mul(vel * Math.min(t - saiu, voo)).add(de);
    }

    @Override
    void poseCortou(double agora) {
    }

    @Override
    float fim() {
        return saiu < 0 ? bateu < 0 ? t + 5 : bateu + 1.8f : Math.max(saiu + voo + 2.4f, bateu + 1.8f);
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    boolean camada() {
        return true;
    }

    @Override
    Vec3 centro() {
        return bateu >= 0 ? mundo(em) : saiu < 0 ? ancora : mundo(onde());
    }

    @Override
    void quadro(double agora) {
        if (saiu < 0 && bateu < 0 && t > 1.2f) {
            corta(agora);
        }
        float s = saiu < 0 ? -1 : t - saiu, q = bateu < 0 ? -1 : t - bateu, n = eo(t / .3f, 3);
        if (q >= 0 && q < .9f) {
            v.set("uBola", em.x, em.y, em.z).set("uBr", .6f * forte).set("uAlc", 4.5f * forte).set("uLuz", 1.6f * exp(-q * 4));
        } else {
            Vector3f c = onde();
            v.set("uBola", c.x, c.y, c.z).set("uBr", .3f).set("uAlc", s > 0 ? 4 : 2.4f).set("uLuz", s > voo || saiu < 0 && bateu >= 0 ? 0 : n * (s > 0 ? 1.3f : .9f) * corta);
        }
        if (s >= 0 && s < .25f) {
            Tinta.dobra(mundo(de), 2.2, .7 * (1 - s / .25), 2, eo(s / .25f, 2) * .95);
        }
        if (q >= 0 && q < .3f) {
            Tinta.dobra(mundo(em), 5 * forte, .7 * (1 - q / .3), 2, eo(q / .3f, 2) * .95);
        }
    }

    @Override
    void malhas() {
        solidas = true;
        float s = saiu < 0 ? -1 : t - saiu;
        if (s < voo && (saiu >= 0 || bateu < 0) && corta > .02f) {
            Vector3f c = onde();
            Energia.estrela(this, c, (s > 0 ? .62f : .30f * eo(t / .3f, 3) * (1 + .18f * (float) Math.sin(t * 40))) * corta, t * 3.2f, t * 2.1f, Energia.ROSA);
            entra.desenha(this, t, new org.joml.Matrix4f().translation(saiu < 0 ? c : de), new Vector3f(), saiu >= 0 ? saiu : cortado() ? tc : -1);
        }
        rasto.desenha(this, t, Fogo.MUNDO, -1);
        po.desenha(this, t, Fogo.MUNDO, -1);
        raios.forEach(r -> r.desenha(this, t));
        estouros.forEach(r -> r.desenha(this, t));
        brasa.desenha(this, t, Fogo.MUNDO, -1);
    }

    @Override
    void livra() {
        super.livra();
        entra.livra();
        rasto.livra();
        po.livra();
        brasa.livra();
        raios.forEach(Energia.Raiada::livra);
        estouros.forEach(Energia.Estouro::livra);
    }

    @Override
    void camera(Lente l, float n) {
        float s = saiu < 0 ? -1 : t - saiu;
        l.d = 4 - .8f * n * su(t / .3f) * (1 - su(s / .2f));
        l.fov = 70 + 7 * n * su(s / .05f) * (1 - su((s - .1f) / .6f));
    }
}
