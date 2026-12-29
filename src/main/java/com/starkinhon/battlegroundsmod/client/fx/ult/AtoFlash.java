// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.LimpBody;
import com.starkinhon.battlegroundsmod.client.fx.WorldBlocks;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.gojo.AzulFlash;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Gojo's Shift + Z (approved preview, forja/gojo-remake/site/golpes/flash.js): no orb in his hand (Stark's rule), the Blue is
// seen by what it drags: threads of wind funnel into his palm and the ground comes along with the target. In the slow motion it
// all hangs in the air, and the punch sweeps it away. The black bolts are BlackFlashRenderer's, untouched: new here are their
// red light on the ground, the ring of dust that grows with each wave and the strip the throw tears.
final class AtoFlash extends AtoGojo {
    private static final int TERRA = 46, FIOS = 30;
    private static final int[] ONDAS = {8, 15, 21, 27, 33};

    private record Torrao(BlockState bloco, Vector3f de, Vector3f para, float quando, float dura, float tam, float g0, float g1, float g2, float gira, int luz) {
    }

    private Entity alvo;
    private final List<Torrao> terra = new ArrayList<>();
    private final double nasceu;
    private double lento = -1, soco = -1, joga = -1, cai = -1, cortou = -1;
    // his palm, the target's feet, where the fist lands, the ground under it
    private Vector3f palma = new Vector3f(), dele = new Vector3f(), punho = new Vector3f(), dir = new Vector3f(0, 0, 1);
    private float solo, forte = 1, corre;
    private Vector3f antes;
    private int parado;
    private float k;
    private boolean temFio;
    private final Vals vFio = new Vals();

    AtoFlash(int dono, Vec3 onde, double agora) {
        super("flash", dono, onde, agora);
        nasceu = agora;
        bloom = .3f;
        parte = 3;
        v.set("uFa", -1, 0, -1, 0);
        acha();
        if (alvo != null) {
            Vector3f a = rel(alvo.position()), p = pes();
            pe = p;
            rumo(a.x - p.x, a.z - p.z);
            arranca((float) Math.hypot(a.x - p.x, a.z - p.z));
        }
    }

    // The one it pulls: the server let their body go limp just before his pose.
    private void acha() {
        ClientLevel level = Minecraft.getInstance().level;
        Entity e = entidade();
        if (level == null || e == null) {
            return;
        }
        Vec3 olho = e.getEyePosition(), olha = e.getLookAngle();
        double melhor = 0;
        for (Entity o : level.entitiesForRendering()) {
            if (o == e || !(o instanceof LivingEntity) || !LimpBody.active(o)) {
                continue;
            }
            Vec3 ate = o.position().add(0, o.getBbHeight() / 2, 0).subtract(olho);
            double l = ate.length(), nota = l > 60 ? 0 : (1.2 + ate.dot(olha) / Math.max(l, .01)) / (4 + l * .05);
            if (nota > melhor) {
                melhor = nota;
                alvo = o;
            }
        }
    }

    // The ground on the way comes loose as they pass over it, and hangs round where the slow motion holds them.
    private void arranca(float longe) {
        ClientLevel level = Minecraft.getInstance().level;
        if (longe < 6) {
            return;
        }
        Sorte r = new Sorte(83);
        float dura = Math.clamp((float) Math.ceil((longe - 4.2f) * 2 / 3.4f), 6, 20) / 20;
        for (int i = 0; i < TERRA; i++) {
            float z = 3.4f + (longe - 5) * (float) Math.pow(r.f(), .8), x = (r.f() < .5f ? -1 : 1) * (.25f + 1.5f * r.f());
            float quando = dura * (float) Math.sqrt(cl((longe - z) / (longe - 5.4f), 0, 1)) - .03f + .06f * r.f(), tam = .1f + .26f * r.f() * r.f();
            Vector3f para = la((r.f() - .5f) * 4.2f, .35f + 2.3f * r.f(), 2.2f + 4.6f * r.f()), de = la(x, 0, z);
            float g0 = r.f() * 6, g1 = r.f() * 6, g2 = r.f() * 6, gira = (r.f() - .5f) * 9, d = .28f + .2f * r.f(), y = UltCena.chao(ancora, de.x, de.z, -999);
            if (y < -900 || Math.abs(y - pe.y) > 12) {
                continue;
            }
            de.y = y + .1f;
            BlockPos p = BlockPos.containing(ancora.x + de.x, ancora.y + y - .5, ancora.z + de.z);
            BlockState b = level.getBlockState(p);
            if (b.isAir() || !b.getFluidState().isEmpty()) {
                continue;
            }
            terra.add(new Torrao(b, de, para, quando, d, tam, g0, g1, g2, gira, LevelRenderer.getLightColor(level, p.above())));
        }
    }

    // What the server says of it (BlackFlashRenderer): the slow motion, the punch, the throw.
    void aviso(int qual, Vec3 onde, Vec3 rumo, float carga, double agora) {
        forte = carga;
        punho = rel(onde);
        dir = rumo.toVector3f();
        rumo(dir.x, dir.z);
        solo = UltCena.chao(ancora, punho.x, punho.z, punho.y - 1.1f);
        solo = punho.y - solo > 5 ? -999 : solo;
        if (qual == AzulFlash.SLOW) {
            lento = agora;
        } else if (qual == AzulFlash.PUNCH) {
            soco = agora;
        } else {
            joga = agora;
        }
    }

    @Override
    boolean mostra(Object fonte) {
        return false;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith(AzulFlash.SKILL);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(AzulFlash.SKILL);
    }

    @Override
    void poseCortou(double agora) {
        if (joga < 0 && cortou < 0) {
            cortou = agora;
        }
    }

    @Override
    Vec3 centro() {
        return mundo(soco >= 0 ? punho : new Vector3f(palma).lerp(dele, .4f));
    }

    @Override
    boolean acabou() {
        double agora = nasceu + k;
        return cortou >= 0 ? agora - cortou > .6 : joga >= 0 ? agora - joga > 3 : soco >= 0 ? agora - soco > 4 : k > 4;
    }

    private static float desde(double agora, double quando) {
        return quando < 0 ? -1 : (float) (agora - quando);
    }

    @Override
    void quadro(double agora) {
        k = (float) (agora - nasceu);
        if (alvo == null || alvo.isRemoved()) {
            acha();
        }
        float corta = cortou < 0 ? 1 : 1 - su((float) (agora - cortou) / .45f), sq = desde(agora, soco), aq = desde(agora, joga), lq = desde(agora, lento);
        float le = lq < 0 ? 0 : su(lq / .3f) * (sq < 0 ? 1 : 0), forca = su(k / .12f) * corta;
        pe = pes();
        if (alvo != null) {
            dele = rel(alvo.getPosition(UltCena.parcial()));
        }
        palma = la(.36f, 1.35f, .75f);
        temFio = volLiga = false;

        // the wind it drags; the punch throws it apart
        if (alvo != null && sq < .3f) {
            float so = Math.max(0, sq), giro = lq < 0 ? k : (float) (lento - nasceu), devagar = lq < 0 ? 0 : sq < 0 ? lq : (float) (soco - lento);
            temFio = true;
            vFio.set("uDe", dele.x, dele.y, dele.z).set("uPa", palma.x, palma.y, palma.z).set("uK", giro * 2.6f + devagar * .22f + so * 3).set("uQt", forca * (1 - su(so / .28f)))
                    .set("uSolta", so * 4).set("uSolo", Math.min(pe.y, dele.y) - 1);
            if (sq < 0) {
                dobra(new Vector3f(dele).add(0, .9f, 0), 2, .3f * Math.min(1, k * 4) * (1 - .5f * le) * corta, 2, k);
            }
        }

        // light: the pull's blue runs with the target, then the bolts' red
        if (sq < 0) {
            Vector3f p = new Vector3f(dele).add(0, .9f, 0).lerp(palma, .06f + .3f * le);
            v.set("uCorL", .13f, .4f, 1).set("uBola", p.x, p.y, p.z).set("uBr", .5f).set("uAlc", 4.6f).set("uLuz", .5f * forca);
            return;
        }
        float luz = raio(sq * 20, 1.5f, 0);
        for (int i = 0; i < ONDAS.length; i++) {
            luz = Math.max(luz, raio(sq * 20 - ONDAS[i], .7f + .09f * (i + 1), i + 1));
        }
        if (aq >= 0) {
            luz = Math.max(luz, raio(aq * 20, 1.7f, 6));
        }
        luz *= .45f * corta;
        v.set("uCorL", 1, .1f, .12f).set("uBola", punho.x, punho.y + .4f, punho.z).set("uBr", 1.2f).set("uAlc", 9 + 3 * luz).set("uLuz", luz);

        // dust: the ring each wave widens, the strip behind the throw, the puff where it ends
        if (solo < -900) {
            return;
        }
        float r = 2 + 3.2f * eo(sq / .5f, 2), some = 1 - su((aq - .35f) / 1.3f), porte = mx(.75f, 1, forte);
        for (int o : ONDAS) {
            r += sq * 20 > o ? .5f * eo((sq - o / 20f) / .3f, 2) : 0;
        }
        r = (r + (aq > 0 ? 3 * eo(aq / .7f, 2) : 0)) * porte;
        float frente = -1;
        if (aq > 0 && alvo != null) {
            corre = Math.max(corre, (dele.x - punho.x) * rx + (dele.z - punho.z) * rz);
            frente = 1.2f + corre;
            if (cai < 0) {
                parado = antes != null && aq > .12f && antes.distance(dele) < .02f ? parado + 1 : 0;
                if (aq > .15f && (alvo.onGround() || parado > 3 || aq > 1.5f)) {
                    cai = agora;
                    v.set("uCai", dele.x, dele.y, dele.z);
                }
                antes = new Vector3f(dele);
            }
        }
        float bq = desde(agora, cai);
        v.set("uAn", sq, r, (.6f + .4f * su(sq / 1.5f) + (aq > 0 ? 1.1f * eo(aq, 2) : 0)) * porte, su(sq / .12f) * some * .95f * corta).set("uFa", frente, Math.max(aq, 0), bq >= 0 ? bq + .02f : -1, 0)
                .set("uOr", punho.x - rx * 1.2f, solo, punho.z - rz * 1.2f).set("uPl", rz, -rx, rx, rz).set("uAr", 1.2f, 11.1f * mx(3.4f, 6.4f, forte)).set("uPiso", solo - 3);
        volLiga = aq < 2.7f;
        passos = 34;
        float meio = frente > 12 ? frente / 2 : 1.2f;
        v.set("uVS", punho.x + rx * meio, solo + 1, punho.z + rz * meio, Math.max(frente > 12 ? frente / 2 + 6 : 0, r * 1.5f + 2.5f));
        if (aq >= 0 && aq < .9f) {
            dobra(new Vector3f(dele).add(0, .8f, 0), 2.6f, .6f * (1 - aq / .9f), 2, aq);
        }
    }

    // One burst's light: a hard start that flickers as it dies.
    private static float raio(float ticks, float forca, int semente) {
        if (ticks < 0) {
            return 0;
        }
        float h = (float) Math.sin(Math.floor(ticks * .6) * 12.99 + semente * 78.23) * 43758.55f;
        return forca * (float) Math.exp(-ticks * .17f) * (.85f + .3f * (h - (float) Math.floor(h)));
    }

    @Override
    boolean blocos(Vec3 cam) {
        float so = soco < 0 ? -1 : (float) (nasceu + k - soco), corta = cortou < 0 ? 1 : 1 - su((float) (nasceu + k - cortou) / .45f);
        if (terra.isEmpty() || so > 1.3f || corta <= 0) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        float parou = lento < 0 ? 0 : (float) (nasceu + k - lento);
        boolean fez = false;
        for (int i = 0; i < terra.size(); i++) {
            Torrao o = terra.get(i);
            float q = k - o.quando;
            if (q <= 0) {
                continue;
            }
            fez = true;
            float u = eo(q / o.dura, 2), s = o.tam * corta * (so > 0 ? 1 - su((so - .9f) / .4f) : 1), gi = q < o.dura ? q : o.dura + (q - o.dura) * .16f;
            Vector3f p = new Vector3f(mx(o.de.x, o.para.x, u), mx(o.de.y, o.para.y, eo(q / o.dura, 3)) - .25f * cl(parou / 1.4f, 0, 1) * o.tam * 4 + .05f * s(k * 2 + i), mx(o.de.z, o.para.z, u));
            if (so > 0) {
                Vector3f d = new Vector3f(p).sub(punho).add(0, .4f, 0).normalize();
                float f = 9 + 8 * (i * 37 % 17 / 17f), chao;
                p.add(d.x * f * so, (d.y * f * .6f + 3) * so - 10.5f * so * so, d.z * f * so);
                gi += so * 1.4f;
                chao = UltCena.chao(ancora, p.x, p.z, -999);
                p.y = Math.max(p.y, chao + s / 2);
            }
            pose.pushPose();
            pose.translate(ancora.x + p.x - cam.x, ancora.y + p.y - cam.y, ancora.z + p.z - cam.z);
            pose.mulPose(new Quaternionf().rotationXYZ(o.g0 + gi * o.gira, o.g1 + gi * o.gira * .7f, o.g2));
            pose.scale(s, s, s);
            pose.translate(-.5, -.5, -.5);
            WorldBlocks.single(mc.getBlockRenderer(), o.bloco, pose, source, o.luz);
            pose.popPose();
        }
        source.endBatch();
        return fez;
    }

    @Override
    void frente() {
        if (temFio) {
            desenha("gojo_puxa", puxados(), FIOS, UltGl.ALFA, vFio);
        }
    }

    private static Mesh fios;

    private static Mesh puxados() {
        if (fios == null) {
            Sorte r = new Sorte(57);
            float[] a = new float[FIOS * 4], b = new float[FIOS * 4];
            for (int i = 0; i < FIOS; i++) {
                a[i * 4] = (i + r.f() * .8f) / FIOS;
                a[i * 4 + 1] = r.f();
                a[i * 4 + 2] = r.f();
                a[i * 4 + 3] = r.f();
                b[i * 4] = r.f();
                b[i * 4 + 1] = r.f();
                b[i * 4 + 2] = r.f();
                b[i * 4 + 3] = (i + .5f) / FIOS;
            }
            fios = fita(40).each(3, 4, a).each(5, 4, b);
        }
        return fios;
    }
}
