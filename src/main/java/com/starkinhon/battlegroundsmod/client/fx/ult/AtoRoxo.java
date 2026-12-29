// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.RoxoRenderer;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Gojo's Purple (forja/ults-camera/site/golpes/gojo.js): the Red and the Blue each paint one side of the place, sky and all,
// until they are one color; the shot tears the clouds along its way and turns to purple dust what it erases. The ball, its
// rays, halos and bolts are still RoxoRenderer's: this is what happens to the world round them.
final class AtoRoxo extends UltAto {
    private static final float S0 = .5f, S1 = 2, S2 = 5;
    private static final int PO = 1500;

    private RoxoRenderer.Segura preso;
    private RoxoRenderer.Tiro tiro;
    private Vector3f de = new Vector3f(), dir = new Vector3f(0, 0, 1), chao = new Vector3f(0, 0, 1);
    // seconds of flight, the whole flight, and when it was over (this attack's time)
    private float voo, dura = 1, parou = -1, voado, carga, q;
    private boolean intacto, olhou;
    private Mesh po;
    private int graos;

    AtoRoxo(int dono, Vec3 onde, double agora) {
        super("roxo", dono, onde, agora);
        bloom = .4f;
        v.set("uAmb", .3f, .24f, .44f).set("uFogE", .2f, .11f, .33f).set("uDes", .35f).set("uForma", 2).set("uR", 22).set("uQ1", .2f, .03f, .42f)
                .set("uQ2", .86f, .42f, 1.1f).set("uFog", 108, 156);
    }

    private void conta(double agora) {
        if (cortado()) {
            return;
        }
        if (tiro == null) {
            tiro = RoxoRenderer.tiro(dono, UltCena.parcial());
            if (tiro != null) {
                de = rel(tiro.de());
                dir = tiro.dir().toVector3f();
                chao = new Vector3f(dir.x, 0, dir.z);
                if (chao.lengthSquared() < 1.0e-4f) {
                    chao.set(0, 0, 1);
                }
                chao.normalize();
                dura = tiro.fim() / 20;
                poeira();
            }
        }
        if (tiro != null) {
            if (parou >= 0) {
                voo = parou + t - noFim;
                return;
            }
            float f = tiro.idade(UltCena.parcial()) / 20;
            if (!tiro.vivo()) {
                // taken out of the air (or its own time is over and nobody draws it any more)
                parou = voo;
                noFim = t;
                dura = Math.min(dura, voo);
                return;
            }
            voo = f;
            voado = tiro.voado(Math.min(f, dura) * 20);
            if (f >= dura + .5f) {
                parou = f;
                noFim = t;
            }
            return;
        }
        RoxoRenderer.Segura s = RoxoRenderer.segura(dono, UltCena.parcial());
        if (s == null || s.acabou()) {
            corta(agora);
            return;
        }
        preso = s;
        q = s.tick() / 20;
        carga = s.carga();
        if (Math.abs(t - INI - q) > .12f) {
            acerta(agora, INI + q);
            tempo(agora);
        }
    }

    private float noFim;

    // Purple dust where each block was, at the moment the ball went through.
    private void poeira() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        UltGl.Sorte r = new UltGl.Sorte(33);
        float[] a = new float[PO * 4], b = new float[PO * 4];
        Vector3f x = new Vector3f(dir).cross(Math.abs(dir.y) > .9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).normalize(), y = new Vector3f(x).cross(dir);
        float longe = tiro.voado(dura * 20);
        // when it gets to each block of its way
        float[] chega = new float[(int) longe + 2];
        int passo = 0;
        for (int i = 0; i < chega.length; i++) {
            while (passo < dura * 20 && tiro.voado(passo) < i) {
                passo++;
            }
            chega[i] = passo / 20f;
        }
        BlockPos.MutableBlockPos onde = new BlockPos.MutableBlockPos();
        int n = 0;
        for (int i = 0; i < PO * 7 && n < PO; i++) {
            float ao = longe * (float) Math.cbrt(.02 + .98 * r.d()), raio = Math.min(22, 2 + .9f * ao) * (float) Math.sqrt(r.d()), g = r.f() * 6.283f;
            Vector3f p = new Vector3f(dir).mul(ao).add(new Vector3f(x).mul((float) Math.cos(g) * raio)).add(new Vector3f(y).mul((float) Math.sin(g) * raio));
            onde.set(ancora.x + de.x + p.x, ancora.y + de.y + p.y, ancora.z + de.z + p.z);
            if (!level.isLoaded(onde) || level.getBlockState(onde).isAir() || !level.getFluidState(onde).isEmpty()) {
                continue;
            }
            Vector3f sai = new Vector3f(p).sub(new Vector3f(dir).mul(ao));
            if (sai.lengthSquared() > 1.0e-4f) {
                sai.normalize();
            }
            sai.mul(-1 - r.f() * 3).add(new Vector3f(dir).mul(2 + r.f() * 5));
            a[n * 4] = de.x + p.x;
            a[n * 4 + 1] = de.y + p.y;
            a[n * 4 + 2] = de.z + p.z;
            a[n * 4 + 3] = chega[Math.min(chega.length - 1, (int) ao)] + r.f() * .12f;
            b[n * 4] = sai.x;
            b[n * 4 + 1] = sai.y;
            b[n * 4 + 2] = sai.z;
            b[n * 4 + 3] = r.f();
            n++;
        }
        graos = n;
        if (n > 0) {
            po = UltGl.quad().each(3, 4, a).each(4, 4, b);
        }
    }

    // Seconds since the shot ended (less than zero: still flying).
    private float depois() {
        return voo - dura;
    }

    @Override
    float fim() {
        return tiro == null ? t + 10 : t - depois() + 4.4f;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("gojo.roxo");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("gojo.roxo");
    }

    @Override
    Vec3 centro() {
        return tiro == null ? ancora : ancora.add(de.x + dir.x * voado, de.y + dir.y * voado, de.z + dir.z * voado);
    }

    @Override
    void quadro(double agora) {
        conta(agora);
        boolean voa = tiro != null;
        float fv = depois(), m = su((q - S1 - .4f) / 2.9f), nasce = su(q / S0) * corta;
        Vector3f a, b;
        float r;
        if (voa) {
            a = b = new Vector3f(dir).mul(voado).add(de);
            r = tiro.raio() * (1 - su(fv / .3f));
            nasce = 1;
            m = 1;
        } else if (preso != null) {
            a = rel(preso.a());
            b = rel(preso.b());
            r = preso.raio() * nasce;
            Entity e = entidade();
            float yaw = (float) Math.toRadians(e == null ? 0 : e.getViewYRot(UltCena.parcial()));
            chao = new Vector3f((float) -Math.sin(yaw), 0, (float) Math.cos(yaw));
        } else {
            a = b = new Vector3f(0, 1.3f, 0);
            r = 0;
        }
        boolean vis = r > .01f;
        v.set("uDark", .86f * su(Math.min(q, tc - INI) / 1.6f) * cc * (1 - su((fv - 1) / 3))).set("uJunta", su((q - S1 - .3f) / 2.6f));
        float cres = q > S2 || voa ? su(voa ? 1 : carga) : 0, pul = 1 + .05f * (float) Math.sin(t * 17) * m;
        float cl = voa ? 1.1f * exp(-Math.max(0, fv) * 5) + .5f * exp(-voo * 4) : 1;
        v.set("uBola", a.x, a.y, a.z).set("uBola2", b.x, b.y, b.z).set("uBr", Math.max(r, .4f)).set("uCorL", mx(1, .66f, m), mx(.1f, .26f, m), mx(.14f, 1, m))
                .set("uCorL2", mx(.18f, .66f, m), mx(.46f, .26f, m), 1).set("uLuz", vis ? mx(.62f, .62f + .5f * cres, m) * nasce * cl * pul : 0)
                .set("uLuz2", vis ? 1.15f * nasce * (1 - m) : 0).set("uAlc", mx(9, 13 + 13 * cres, m) + (voa ? 6 : 0)).set("uAlc2", 9);
        v.set("uLat", chao.z, 0, -chao.x).set("uEixoC", chao.x, chao.z).set("uFenda", de.x, de.z, voa ? 30 * eo(voo / 2.4f, 2) : 0, voa ? voado + Math.max(0, fv) * 90 : -99)
                .set("uClar", voa ? exp(-Math.max(0, voo - .8f) * .8f) : 0);
        v.set("uImp", de.x, de.y, de.z).set("uEixo", dir.x, dir.y, dir.z);
        float frente = voa ? Math.max(.1f, voado + Math.max(0, fv) * 52) : -1;
        if (voa && !olhou && voado > 14) {
            // with block damage off nothing opened: no glowing edges and no dust of blocks that are still there
            olhou = true;
            intacto = cheio();
        }
        v.set("uFrente", intacto ? -1 : frente > 400 ? 999 : frente);
        volLiga = voa && fv < 4;
        // inside an expansion there is no ground for it to throw up
        v.set("uR", UltCena.coberto() ? -1000 : 22);
        ganhoVol = mx(1, .8f, noite);
        if (volLiga) {
            Vector3f meio = new Vector3f(dir).mul(voado / 2).add(de).add(0, 3, 0);
            v.set("uB", a.x, a.y, a.z, tiro.raio()).set("uVoo", 1).set("uFimV", Math.max(0, fv)).set("uVS", meio.x, meio.y, meio.z, voado / 2 + 24).set("uPiso", de.y - 26);
            passos = 90;
        }
    }

    private boolean cheio() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || po == null) {
            return false;
        }
        int ha = 0, tem = 0;
        // straight ahead and a little under it, where it surely passed
        for (int i = 3; i <= 9; i++) {
            for (int y = 0; y <= 3; y++) {
                BlockPos p = BlockPos.containing(ancora.x + de.x + dir.x * i, ancora.y + de.y + dir.y * i - y, ancora.z + de.z + dir.z * i);
                tem++;
                ha += level.getBlockState(p).isSolidRender(level, p) ? 1 : 0;
            }
        }
        return ha > tem / 5;
    }

    @Override
    void malhas() {
        if (tiro != null && po != null && !intacto && depois() < 2.2f) {
            desenha("po", po, graos, UltGl.ALFA, new Vals().set("uTr", voo));
        }
    }

    @Override
    void livra() {
        if (po != null) {
            po.free();
            po = null;
        }
    }

    @Override
    void camera(Lente c, float n) {
        boolean voa = tiro != null;
        float junta = n * lento((q - .3f) / 1.7f), cres = n * (voa ? lento(carga + .1f) : q > S2 - .3f ? lento(Math.min((q - S2 + .3f) / 3, carga + .1f)) : 0);
        float vai = voa ? n * lento((voo - .08f) / 1.5f) : 0, k = 1 - (voa ? n * lento((depois() - 1.9f) / 2.2f) : 0), tranco = voa ? tranco(voo, 3.2f) : 0;
        c.d = 4 + (1.3f * junta + 1.2f * cres + 6.4f * vai) * k + 1.5f * n * tranco;
        c.lado = .95f + (.45f * junta + 2.1f * cres - 1.1f * vai) * k;
        c.alto = .15f + (.1f * junta + 1.15f * cres + 5.4f * vai) * k;
        c.fov = 70 + (4 * junta + 8 * cres) * k + 10 * n * tranco;
    }
}
