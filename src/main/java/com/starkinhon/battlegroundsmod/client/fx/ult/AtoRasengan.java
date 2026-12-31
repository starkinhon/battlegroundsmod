// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.client.SkillAnimations;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fumo;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Leva;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Uzumaki;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoClone;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Rasengan and Oodama Rasengan (Z): the chakra comes from far, winds into the palm and becomes the ball; it grinds in a whirlpool
// and whoever took it flies turning like a drill. In the Oodama a clone (only to be seen) comes out of the smoke to help mold it.
final class AtoRasengan extends AtoNaruto {
    private static int fora = -7_680_000;

    private final float r0, g;
    private final int id;
    private final Bola bola = new Bola(2.7f);
    private final Fitas entra = fitas(NarutoPecas.CHAKRA, 2), rasto = fitas(NarutoPecas.CHAKRA, 5, true);
    private final Uzumaki sob = giro(NarutoPecas.TERRA, 2.4f);
    private final Pancada pancada;
    private final Broca broca = new Broca();
    private final Poeira passos = poeira(2);
    private final Lascas pedras;
    private final Fumo fumo = new Fumo();
    private NarutoClone ajuda;
    private boolean veio;
    private float corre = -1, errou = -1, sumiu;
    private final Vector3f h = new Vector3f();

    AtoRasengan(int dono, Vec3 pos, Vec3 dir, int id, boolean grande, double agora) {
        super(NarutoNet.RASENGAN, dono, pos, dir, grande ? 31 : 11, agora, AZUL);
        this.id = id;
        r0 = grande ? .42f : .21f;
        g = grande ? 1.4f : 1;
        pancada = new Pancada(r0, g);
        lote(fumo.l);
        entra.joga(r, t, n(grande ? 34 : 26), new Leva(t + .22f, 1.3f, .62f, 1.35f * g, .06f, .95f, 0, 0, .7f, .02f, .055f * g, .55f, 1))
                .joga(r, t, n(9), new Leva(t + .7f, .8f, .75f, 2.3f * g, .08f, 1.2f, 0, 0, 1.1f, .02f, .08f * g, .5f, 1));
        rasto.joga(r, t, n(12), new Leva(0, .4f, .30f, r0 * .9f, r0 * 1.9f, .8f, .1f, -2.6f * g, 0, .07f * g, .7f));
        pedras = new Lascas(grande ? 31 : 11, pos, n(grande ? 26 : 14), 2.4f * g, t + .6f, 1.1f, .25f, .4f, .04f, .08f);
        h.set(pe).add(0, 1.2f, 0);
        if (grande) {
            nuvem(t + .10f);
        }
        veio = !grande;
    }

    private Vector3f lugar() {
        return noChao(perto(pe, -1.05, 0, .55));
    }

    private void nuvem(float quando) {
        Vector3f p = lugar();
        fumo.nuvem(r, t, new Vector3f(p).add(0, .95f, 0), quando, 1, n(15), 1, p.y);
    }

    // A clone nobody can touch: it is only here, on this screen.
    private void chama() {
        veio = true;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !(entidade() instanceof LivingEntity e)) {
            return;
        }
        NarutoClone c = ModEntities.NARUTO_CLONE.get().create(level);
        if (c == null) {
            return;
        }
        Vec3 p = mundo(lugar());
        float yaw = yaw(1.0 * rz - .15 * rx, -1.0 * rx - .15 * rz);
        c.copy(e, 100, true);
        c.setId(--fora);
        c.moveTo(p.x, p.y, p.z, yaw, 0);
        c.setYHeadRot(yaw);
        c.setYBodyRot(yaw);
        c.yBodyRotO = c.yHeadRotO = yaw;
        level.addEntity(c);
        ajuda = c;
        SkillAnimations.play(c.getId(), "naruto.rasengan_molda", false);
    }

    private void dispensa() {
        if (ajuda != null) {
            if (Minecraft.getInstance().level == ajuda.level()) {
                nuvem(t);
                Minecraft.getInstance().level.removeEntity(ajuda.getId(), Entity.RemovalReason.DISCARDED);
            }
            ajuda = null;
        }
        veio = true;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            corre = t;
            dispensa();
        } else if (fase == 2) {
            pancada.encosta(pos, dir, (int) valor);
        } else if (fase == 3) {
            pancada.solta(pos, dir, (int) valor);
            broca.solta((int) valor, pancada.d);
        } else if (fase == 4) {
            errou = t;
            Vector3f p = rel(pos);
            fumo.nuvem(r, t, p, t, .6f, n(10), .8f, chao(p.x, p.z, p.y - 1, 2));
        }
    }

    @Override
    void corta(double agora) {
        super.corta(agora);
        dispensa();
    }

    @Override
    float fim() {
        return errou > 0 ? errou + 1.2f : pancada.sol < 0 ? falou + 2.6f : Math.max(pancada.sol + 1.4f, broca.fim());
    }

    @Override
    boolean quieto() {
        return pancada.sol > 0 && t > pancada.sol + 1;
    }

    @Override
    Quaternionf corpo(Entity e, float parcial) {
        return broca.corpo(e);
    }

    @Override
    Vector3f treme(Entity e) {
        return pancada.bat > 0 && pancada.sol < 0 && !cortado() && e.getId() == pancada.alvo ? new Vector3f(.035f * sin(t * 95), 0, .03f * sin(t * 81)) : null;
    }

    @Override
    boolean blocos(Vec3 cam) {
        float solta = corre > 0 ? corre : cortado() ? tc : -1;
        if (solta > 0 && t - solta > 1.2f) {
            return false;
        }
        pedras.desenha(cam, t, solta > 0 ? solta : t, solta > 0 ? t - solta : -1);
        return true;
    }

    @Override
    void quadro(double agora) {
        float q = t - INI, f = su((q - .3f) / 1.4f), so = su((q - .3f) / .3f);
        sumiu = cortado() ? su(th / .2f) : errou > 0 ? su((t - errou) / .12f) : 0;
        if (!veio && q > .14f && !cortado()) {
            chama();
        }
        broca.quadro();
        if (pancada.bat > 0) {
            pancada.quadro();
            return;
        }
        rumoDe(entidade());
        boolean anda = corre > 0;
        Vector3f m = palma(), s = fluxo(SubNet.RASENGAN, id);
        if (m != null) {
            h.set(anda ? perto(m, 0, .02, r0 + .10) : perto(m, 0, r0 + .10, .05));
        } else if (s != null) {
            h.set(s);
        }
        if (anda && errou < 0 && !cortado()) {
            // what his feet throw back
            Vector3f p = pes();
            float y = chao(p.x, p.z, p.y, 1.2f);
            if (temChao(new Vector3f(p.x, y, p.z), .4f)) {
                for (int i = agora(r, 60); i > 0; i--) {
                    passos.um(t, perto(new Vector3f(p.x, y + .08f, p.z), (r.d() - .5) * .5, 0, 0), gira((r.d() - .5) * 3.2, .8 + 1.2 * r.d(), -2.5 * r.d()), t, .5f + .5f * r.f(), .16f + .22f * r.f(), y + .04f);
                }
            }
        }
        clareia(h, r0, 3.5f + 2 * g, .95f * so * (.4f + .6f * f) * (.94f + .06f * sin(t * 31)) * (1 - sumiu));
        v.set("uVento", .5f * f);
    }

    @Override
    void malhas() {
        fumo.l.desenha(this, t);
    }

    @Override
    void frente() {
        float q = t - INI, c = corre < 0 ? -1 : t - corre, f = su((q - .3f) / 1.4f), so = su((q - .3f) / .3f);
        if (c < .4f) {
            sob.desenha(this, t, noChao(pe).add(0, .05f, 0), CIMA, (1.1f + .5f * f) * g, .02f, c > 0 ? cl(c / .4f, 0, 1) : .22f, t * 5, .55f * so * corta, .28f);
        }
        pancada.chao();
        broca.chao();
        if (pancada.bat < 0) {
            // in his own eyes the threads that come from far would cross the whole screen
            entra.desenha(this, t, h, gira(-.25, .55, .8), (olhos ? .55f : 1) * (1 - sumiu), olhos ? .6f : 1);
            rasto.desenha(this, t, h, gira(0, 0, 1), c > 0 ? su(c / .08f) * (1 - sumiu) : 0, 1);
            if (q > .3f) {
                bola.desenha(this, t, h, (olhos ? .6f : 1) * (c < 0 ? (.04f + .17f * f) * r0 / .21f : r0) * (1 + .03f * sin(t * 50)), so, sumiu, .7f + .3f * f);
            }
        }
        broca.desenha();
        pancada.desenha(bola);
        po();
    }

    @Override
    void livra() {
        super.livra();
        bola.livra();
        dispensa();
    }
}
