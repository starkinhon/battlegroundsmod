// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.VermelhoRenderer;
import com.starkinhon.battlegroundsmod.client.fx.VermelhoRenderer.Blast;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

// Gojo's Red, tapped, held or point-blank (approved preview, forja/gojo-remake/site/golpes/vermelho.js and queima.js): a small
// white-hot core at his fingertip with its whirl, from half charge on jets of light opening out of it; fired, it is no beam:
// a torn shell of pressure runs down the path, the wall of the tunnel boils a moment and the dust goes to the sides.
final class AtoVermelho extends AtoGojo {
    private static final float[] FORA = {1, .02f, .05f}, DENTRO = {1.1f, .3f, .3f};
    private static final int PISOS = 9;

    private final VermelhoRenderer.Orb orbe;
    private Blast tiro;
    private Vector3f ponta = new Vector3f(), boca, dir = new Vector3f(0, 0, 1), frente = new Vector3f();
    private final float[] piso = new float[PISOS];
    private float ch, k, q = -1, fv;
    // seconds after the shot when its dust starts to go into the Purple
    private float solta = 1.0e6f;
    private boolean colado;

    private final Vals vBola = new Vals(), vFag = new Vals(), vLaco = new Vals(), vEst = new Vals();
    private boolean temBola, temFag, temLaco, temEst, depois;
    private float auraR, auraF, bolaR, claR, claF;

    AtoVermelho(VermelhoRenderer.Orb orbe, Blast tiro, double agora) {
        super("vermelho", orbe == null ? -1 : orbe.owner(), lugar(orbe, tiro), agora);
        this.orbe = orbe;
        bloom = .34f;
        parte = 3;
        v.set("uCorL", 1, .13f, .13f).set("uTb", 9, 0, 100, 0).set("uTi", 0, 1, 0, 3.3f);
        vFag.set("uC1", 1, .06f, .1f).set("uC2", 1.3f, 1, 1).set("uModo", 0).set("uIda", 0).set("uAlcF", 9);
        vEst.set("uC1", 1, .07f, .1f).set("uC2", 1.3f, .9f, .85f).set("uModo", 2).set("uNo", 0, 1, 0);
        vLaco.set("uAb", 1);
        ponta = rel(lugar(orbe, tiro));
        if (tiro != null) {
            dispara(tiro);
        }
    }

    private static Vec3 lugar(VermelhoRenderer.Orb orbe, Blast tiro) {
        Vec3 p = orbe == null ? tiro.from() : VermelhoRenderer.fingertip(orbe.owner(), UltCena.parcial());
        return p == null ? Vec3.ZERO : p;
    }

    // Could that shot be this ball's?
    boolean espera(Blast b) {
        return tiro == null && orbe != null && longe(b) < 8;
    }

    float longe(Blast b) {
        return (float) mundo(ponta).distanceTo(b.from());
    }

    // Does its shot end in there?
    boolean vaiPara(Vec3 onde) {
        if (tiro == null) {
            return false;
        }
        double ao = Math.max(0, Math.min(tiro.range() + 6, onde.subtract(tiro.from()).dot(tiro.dir())));
        return tiro.from().add(tiro.dir().scale(ao)).distanceToSqr(onde) < 64;
    }

    // It became the Purple (UltCena.irrestrito): its own dust is gone before that ball grows.
    void vira(double nasce) {
        solta = (float) (nasce - tiro.born()) / 20 - .35f;
    }

    void dispara(Blast b) {
        tiro = b;
        boca = rel(b.from());
        dir = b.dir().toVector3f();
        fv = b.reach() / 20;
        // the ground under the path: the dust runs along it
        for (int i = 0; i < PISOS; i++) {
            Vector3f p = new Vector3f(dir).mul(b.range() * i / (PISOS - 1f)).add(boca);
            float raio = Math.min(b.radius(), .45f + b.range() * i / (PISOS - 1f) * .55f), g = UltCena.chao(ancora, p.x, p.z, -999);
            piso[i] = p.y - g > raio * 1.3f + 2.2f || g > p.y + raio ? -999 : g;
        }
    }

    @Override
    boolean mostra(Object fonte) {
        return fonte == orbe || fonte == tiro;
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("gojo.vermelho");
    }

    @Override
    boolean acabou() {
        return tiro != null ? q > fv + mx(1.7f, 2.8f, ch) : orbe == null || orbe.ended(ScreenFx.now()) > 12;
    }

    @Override
    Vec3 centro() {
        return tiro == null ? mundo(ponta) : mundo(new Vector3f(boca).lerp(frente, .5f));
    }

    private boolean primeira() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.player.getId() == dono && mc.options.getCameraType().isFirstPerson();
    }

    @Override
    void quadro(double agora) {
        double now = agora * 20;
        float partial = UltCena.parcial();
        boolean foi = tiro != null;
        q = foi ? (float) (now - tiro.born()) / 20 : -1;
        temBola = temFag = temLaco = temEst = volLiga = false;
        auraF = claF = 0;
        float corta = 1;
        if (orbe != null) {
            colado = colado || VermelhoRenderer.flipped(orbe.owner());
            k = orbe.age(now) / 20;
            float fim = orbe.ended(now) / 20;
            if (!foi) {
                ch = orbe.charge(partial);
                // cut short (or fired and the shot's own word is still on its way)
                corta = fim < 0 || orbe.fired() ? 1 : 1 - su(fim / .45f);
            }
            if (!foi || q < .1f) {
                Vec3 p = VermelhoRenderer.fingertip(orbe.owner(), partial);
                ponta = p == null ? ponta : rel(p);
            }
        } else {
            ch = tiro.charge();
        }
        float gr = colado ? su((ch - .2f) / .4f) : su((ch - .5f) / .5f), forte = colado ? 1 : su(ch / .3f), menor = primeira() ? .4f : 1;
        float nasce = orbe == null ? 0 : su(k / (colado ? .1f : .2f)) * (foi ? 1 - su(q / .08f) : corta), R = .0465f * (1 + .8f * su(ch)) * nasce, pul = 1 + .07f * s(k * 19);
        Vector3f d = foi ? dir : mira(partial);
        bolaR = R;
        if (nasce > .01f) {
            temBola = true;
            float nx = d.x * .8f + s(k * .5f) * .25f, ny = .34f + c(k * .43f) * .12f, nz = d.z * .8f, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            vBola.set("uO", ponta.x, ponta.y, ponta.z, R).set("uLado2", R * mx(6, 13.5f, gr)).set("uGi", k * (colado ? 5 : 4.2f + 1.2f * ch)).set("uQu", k * 1.7f).set("uGr", gr).set("uAp", 1)
                    .set("uNo", nx / l, ny / l, nz / l);
            dobra(ponta, R * (2.6f + 3 * gr), .3f, 2, k);
            // the sparks go out as the jets come
            float fq = colado ? 0 : su(k / .4f) * (1 - su((ch - .5f) / .12f));
            temFag = fq > .01f;
            vFag.set("uO", ponta.x, ponta.y, ponta.z, R).set("uNo", nx / l, ny / l, nz / l).set("uQt", fq).set("uTamF", R * .24f);
            auraR = (.55f + (colado ? .95f : 1.15f) * gr) * pul * menor;
            auraF = nasce * (.6f + .25f * gr);
        }
        // the jets: only charged, one by one, growing until the charge is full; the shot tears them off
        float cresce = colado ? cl((k - .06f) / .62f, 0, 1) : cl((ch - .5f) / .38f, 0, 1);
        temLaco = orbe != null && cresce > 0 && corta > .01f && (!foi || q < .5f);
        vLaco.set("uO", ponta.x, ponta.y, ponta.z, R).set("uDi", d.x, d.y, d.z).set("uK", k * (colado ? 1.6f : 1)).set("uG", cresce).set("uSo", foi ? q : .45f * (1 - corta))
                .set("uTam", (colado ? .1f : .13f) * mx(menor, 1, .4f)).set("uRaio", (colado ? 1.05f : 1.35f) * menor);

        if (!foi) {
            v.set("uBola", ponta.x, ponta.y, ponta.z).set("uBr", .3f).set("uLuz", nasce * (.75f + .6f * gr) * (1 + .06f * s(k * 19))).set("uAlc", 3.4f + (colado ? 4 : 6) * gr);
            depois = true;
            return;
        }
        float range = tiro.range(), raio = tiro.radius(), vel = tiro.speed() * 20, anda = Math.min(range, Math.max(0, q) * vel), some = q < fv ? 1 : exp(-(q - fv) * 6);
        frente.set(dir).mul(anda).add(boca);
        v.set("uBola", frente.x, frente.y + raio * .4f, frente.z).set("uBr", raio * .6f).set("uLuz", (colado ? 2 : mx(1.5f, 2.1f, forte)) * some).set("uAlc", colado ? 17 : mx(10, 20, forte));
        claR = raio * 3.2f;
        claF = .6f * some;
        volLiga = q < Math.min(solta + .35f, fv + mx(1.7f, 2.8f, ch));
        passos = colado ? 34 : Math.round(mx(28, 36, forte));
        float meio = anda / 2, baixo = 1.0e6f;
        for (float p : piso) {
            baixo = p > -900 ? Math.min(baixo, p) : baixo;
        }
        v.set("uImp", boca.x, boca.y, boca.z).set("uEixo", dir.x, dir.y, dir.z).set("uTi", anda, raio, Math.max(0, q - fv), 3.3f).set("uTb", q, colado ? .8f : ch * .85f + .15f, vel, su((q - solta) / .35f))
                .set("uVS", boca.x + dir.x * meio, boca.y + dir.y * meio, boca.z + dir.z * meio, meio + raio * 1.9f + 1.5f)
                .set("uPiso", Math.min(baixo, Math.min(boca.y, boca.y + dir.y * range) - raio * 1.2f) - .6f).set("uPi", piso).set("uAlcT", range);
        if (q < fv + .1f) {
            dobra(frente, raio * 1.6f, .7f, 0, q);
            dobra(frente, raio * 1.1f, .4f, 2, q);
        }
        if (q < .5f) {
            dobra(ponta, mx(3.4f, 8, forte), .7f * (1 - q / .5f), 0, q);
        }
        temEst = q < 1;
        vEst.set("uIda", q).set("uQt", mx(.42f, 1, forte)).set("uO", ponta.x, ponta.y, ponta.z, .1f).set("uAlcF", mx(3, 7, forte)).set("uTamF", mx(.03f, .06f, forte) * mx(menor, 1, .5f));
        float[] cam = v.all("uCam"), meia = v.all("uVS");
        depois = cam == null || ponta.distance(cam[0], cam[1], cam[2]) < new Vector3f(meia[0], meia[1], meia[2]).distance(cam[0], cam[1], cam[2]);
    }

    // The way he aims it.
    private Vector3f mira(float partial) {
        net.minecraft.world.entity.Entity e = entidade();
        return e == null ? dir : dir.set(e.getViewVector(partial).toVector3f());
    }

    @Override
    void malhas() {
        aura(frente, claR, claF, 0, FORA, DENTRO);
        if (!depois) {
            naPonta();
        }
    }

    @Override
    void frente() {
        if (depois) {
            naPonta();
        }
    }

    // Everything at his fingertip: over the shot's volume when it is the nearer of the two.
    private void naPonta() {
        aura(ponta, auraR, auraF, bolaR, FORA, DENTRO);
        if (temFag) {
            desenha("gojo_fagulha", fagulhas(60, 15), 60, UltGl.ALFA, vFag);
        }
        if (temLaco) {
            int n = colado ? 6 : 7;
            desenha("gojo_laco", lacos(n, colado ? 83 : 61), n * 2, UltGl.ALFA, vLaco);
        }
        if (temEst) {
            desenha("gojo_fagulha", fagulhas(80, 18), 80, UltGl.ALFA, vEst);
        }
        if (temBola) {
            desenha("gojo_bola", cartao(), 0, UltGl.ALFA, vBola);
        }
    }
}
