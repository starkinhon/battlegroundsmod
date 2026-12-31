// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Leva;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The clone that comes out of the false rock (B) or of the Fuuma Shuriken (Shift+B) with a Rasengan forming in its hand. Its owner
// here is the clone itself; when it goes the blow goes on where it was.
final class AtoEmbosca extends AtoNaruto {
    private static final float R0 = .21f;

    private final int id;
    private final float forma;
    private final Bola bola = new Bola(2.7f);
    private final Fitas entra = fitas(NarutoPecas.CHAKRA, 4);
    private final Pancada pancada = new Pancada(R0, 1);
    private final Broca broca = new Broca();
    private final Vector3f h = new Vector3f();

    AtoEmbosca(int dono, Vec3 pos, Vec3 dir, int id, int forma, double agora) {
        super(NarutoNet.EMBOSCA, dono, pos, dir, 71, agora, AZUL);
        this.id = id;
        this.forma = Math.max(1, forma) / 20f;
        entra.joga(r, t, n(16), new Leva(t, .12f, .28f, 1, .06f, .7f, 0, 0, .5f, .02f, .05f, .6f, 1));
        h.set(perto(pe, -.4, 1.1, .5));
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 2) {
            pancada.encosta(pos, dir, (int) valor);
        } else if (fase == 3) {
            pancada.solta(pos, dir, (int) valor);
            broca.solta((int) valor, pancada.d);
        }
    }

    @Override
    float fim() {
        return pancada.sol < 0 ? falou + 1.5f : Math.max(pancada.sol + 1.4f, broca.fim());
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
    void quadro(double agora) {
        broca.quadro();
        if (pancada.bat > 0) {
            pancada.quadro();
            return;
        }
        Vector3f m = palma(), s = fluxo(SubNet.RASENGAN, id);
        if (m != null) {
            h.set(perto(m, 0, 0, R0 + .08));
        } else if (s != null) {
            h.set(s);
        }
        clareia(h, .2f, 5, .9f * su((t - INI) / .1f));
        v.set("uVento", 0);
    }

    @Override
    void frente() {
        pancada.chao();
        broca.chao();
        if (pancada.bat < 0) {
            float q = t - INI;
            entra.desenha(this, t, h, gira(0, .6, .8), corta, 1);
            bola.desenha(this, t, h, R0 * (.3f + .7f * su(q / forma)), su(q / .08f), 1 - corta, 1);
        }
        broca.desenha();
        pancada.desenha(bola);
        po();
    }

    @Override
    void livra() {
        super.livra();
        bola.livra();
    }
}
