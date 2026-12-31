// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.bills.DestructionEnergy;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Bills' rain of Destruction Energy (Shift + Z) as in the approved preview (forja/bills-remake/site/golpes/chuva.js): the balls and
// the light of their bursts are the Z's of always (EnergyRenderer, the vfx of the skill), Stark kept them; what is here is the
// violet sky, the light each burst throws on the place, the dust of what it destroyed and the camera.
final class AtoChuva extends AtoDestruicao {
    static final String SKILL = DestructionEnergy.RAIN;
    private static final int BOLAS = 40, VOAM = 110;

    private record Estouro(Vector3f p, float t) {
    }

    private final UltGl.Sorte dado = new UltGl.Sorte(51);
    private final List<Estouro> estouros = new ArrayList<>();
    private final Fogo.Brasas po = new Fogo.Brasas(8, 1.1f).pal(Energia.ROXO, 1);
    private final Voo voo = new Voo(31, 21);
    // when the first ball was thrown, the last one, and the first and the last burst, -1 until then
    private float atira = -1, tiro = -1, primeiro = -1, ultimo = -1;

    AtoChuva(int dono, Vec3 pes, double agora) {
        super("chuva", dono, pes, agora);
        bloom = .24f;
        ceu(new float[] {.030f, .016f, .095f}, new float[] {.20f, .085f, .34f}, new float[] {.46f, .26f, .80f});
        v.set("uCorL", .40f, .15f, 1).set("uAmb", .34f, .28f, .60f).set("uFogE", .17f, .08f, .29f).set("uDes", .25f).set("uQ1", .30f, .05f, .72f).set("uQ2", .86f, .62f, 1.05f).set("uOndaC", .55f, .30f, 1)
                .set("uCorL2", .60f, .32f, 1).set("uAlc2", 13);
    }

    // ---------- the server ----------

    void momento(String m, Vec3 pos, double agora) {
        tempo(agora);
        switch (m) {
            case "lancar" -> {
                atira = atira < 0 ? t : atira;
                tiro = t;
            }
            case "explosao" -> explode(pos);
            case "cancelar" -> {
                if (atira < 0) {
                    corta(agora);
                }
            }
            default -> {
            }
        }
    }

    private void explode(Vec3 pos) {
        Vector3f p = rel(pos);
        if (primeiro < 0) {
            primeiro = t;
            clarao(pos, 0xDBB8FF, .2f, 3);
            Tinta.depois(.5, () -> Tinta.anel(pos, 3.4, 13, 1.6));
        }
        ultimo = t;
        estouros.add(new Estouro(p, t));
        float y = chao(p, 3.5f);
        if (y != p.y) {
            Energia.po(po, dado, n(60), new Vector3f(p.x, y, p.z), 4.6f, t + .2f, 2.4f, 1.6f, 1.1f, 1.4f, .18f);
        }
        Tinta.quente(pos, null, 6.4, 0, .5, 2, dono);
    }

    // Loose blocks of the holes it opens: one here and there.
    @Override
    void bloco(BlockPos p, BlockState era) {
        if (primeiro < 0 || voo.quantas() >= n(VOAM) || !era.canOcclude() || dado.f() > .06f) {
            return;
        }
        Vector3f r = rel(Vec3.atCenterOf(p));
        for (int i = estouros.size() - 1; i >= 0 && t - estouros.get(i).t < .5f; i--) {
            Vector3f d = new Vector3f(r).sub(estouros.get(i).p);
            if (d.lengthSquared() < 42) {
                d.y = 3 + 2 * dado.f();
                voo.poe(ancora, era, r, d.normalize(6 + 7 * dado.f()).add(0, 2 + 3 * dado.f(), 0), t + .04f * dado.f(), dado.f() < .45f ? 1 : .35f + .45f * dado.f());
                return;
            }
        }
    }

    // ---------- the frame ----------

    // When the last ball lands, as far as it is known now.
    private float acaba() {
        float vai = primeiro < 0 ? cl(t - atira, 1.5f, 4.7f) : Math.min(4.7f, primeiro - atira + .2f);
        return Math.max(ultimo, atira + BOLAS * .1f + vai);
    }

    // He comes down.
    private float desce() {
        return atira + BOLAS * .1f + .5f;
    }

    @Override
    float fim() {
        return atira < 0 ? t + 5 : acaba() + 2.8f;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    boolean cobre(String skill) {
        return false;
    }

    @Override
    boolean duasLuzes() {
        return true;
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        voo.anda(ancora, t, dt);
    }

    @Override
    void quadro(double agora) {
        if (atira < 0 && t > 6 || entidade() == null && atira < 0) {
            corta(agora);
        }
        Vector3f p = pes();
        float br = 0, tn = atira < 0 ? -1 : acaba();
        Vector3f luz = null;
        for (int i = estouros.size() - 1; i >= 0 && t - estouros.get(i).t < .5f; i--) {
            float k = exp(-(t - estouros.get(i).t) * 6);
            if (k > br) {
                br = k;
                luz = estouros.get(i).p;
            }
        }
        float n = su((t - .8f) / 1.6f) * (atira < 0 ? 1 : 1 - su((t - atira) / 3.5f)) * cc, dk = su(t / 1.4f) * (tn < 0 ? 1 : 1 - su((t - tn - .3f) / 1.7f));
        v.set("uBola2", p.x, p.y + 1, p.z).set("uLuz2", .85f * n * (1 + .5f * dk));
        if (luz != null || !estouros.isEmpty()) {
            luz = luz == null ? estouros.get(estouros.size() - 1).p : luz;
            v.set("uBola", luz.x, luz.y + 2, luz.z);
        } else {
            v.set("uBola", p.x, p.y + 1, p.z);
        }
        v.set("uBr", 1.5f).set("uAlc", 8).set("uLuz", 1.35f * br + (primeiro < 0 ? .001f : .3f * (1 - su((t - tn) / 1.6f))));
        v.set("uDark", .93f * dk).set("uFogoC", 0).set("uEstr", 1);
        aro(p.x, p.z + 1, 26 + 46 * su((t - .8f) / 2), .55f * n + .9f * br);
    }

    @Override
    boolean blocos(Vec3 cam) {
        voo.desenha(ancora, cam, t);
        return voo.quantas() > 0;
    }

    @Override
    void malhas() {
        solidas = true;
        po.desenha(this, t, Fogo.MUNDO, -1);
    }

    @Override
    void livra() {
        super.livra();
        po.livra();
    }

    @Override
    void camera(Lente l, float k) {
        float so = atira < 0 ? 0 : lento((t - desce()) / 1.4f), f = k * (1 - so), sobe = lento(t / 1.1f), g = lento((t - .65f) / 1.6f), at = lento((t - (atira < 0 ? 3.3f : atira) + .25f) / 1);
        float tr = primeiro < 0 ? 0 : tranco(t - primeiro, 3), coice = tiro < 0 ? 0 : .10f * exp(-(t - tiro) * 7);
        l.d = 4 + f * (-.7f * sobe * (1 - g) + 7.2f * g - 1.6f * at + coice + 1.4f * tr);
        l.lado = .95f + f * (2.4f * g - .8f * at);
        l.alto = .15f + f * (-.9f * sobe * (1 - g) - 1.5f * g * (1 - at) + 2.3f * at);
        l.sobe = 12 * f * g * (1 - at);
        l.fov = 70 + f * (5 * g * (1 - at) + 8 * at + 6 * tr);
    }
}
