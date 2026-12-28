// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.kokushibo.MoonForms;

import net.minecraft.world.phys.Vec3;

// Kokushibo's 16th Form, Gekkō Katawarezuki (forja/ults-camera/site/golpes/kokushibo.js): a purple night opens round a full
// moon, and each of the six cuts takes a slice off it: that slice is the one that falls on whoever it is after. The cuts and
// the small moons are MoonFormsRenderer's.
final class AtoLua extends UltAto {
    // the six lines on the moon: angle, how far from its middle, how bent
    private static final float[][] FATIAS = {{.95f, .42f, .16f}, {2.25f, .46f, -.2f}, {.35f, -.38f, .14f}, {1.72f, -.3f, -.12f}, {2.75f, -.1f, .22f}, {1.25f, .06f, -.15f}};

    private final MoonForms.Form forma;
    private final MoonForms.Basis base;
    private final float ult;
    private Vector3f onde = new Vector3f();

    AtoLua(int dono, Vec3 pes, Vec3 frente, MoonForms.Form forma, MoonForms.Basis base, double agora) {
        super("lua", dono, pes, agora);
        this.forma = forma;
        this.base = base;
        bloom = .3f;
        pe = rel(pes);
        rumoDe(entidade());
        rumo(frente.x, frente.z);
        float u = 0;
        for (MoonForms.Corte c : MoonForms.cortes(forma)) {
            u = Math.max(u, (float) c.bate());
        }
        ult = u;
        float[] f = new float[24];
        for (int i = 0; i < 6; i++) {
            f[i * 4] = (float) Math.cos(FATIAS[i][0]);
            f[i * 4 + 1] = (float) Math.sin(FATIAS[i][0]);
            f[i * 4 + 2] = FATIAS[i][1];
            f[i * 4 + 3] = FATIAS[i][2];
        }
        v.set("uFat", f).set("uAmb", .42f, .34f, .7f).set("uDes", .35f).set("uCorL", .74f, .56f, 1).set("uOndaC", .8f, .6f, 1).set("uFog", 120, 200).set("uR", 5);
    }

    @Override
    float fim() {
        return INI + ult + 6;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals("espada.lua_forma_16");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("espada.lua_forma_16");
    }

    @Override
    void quadro(double agora) {
        float q = t - INI, some = INI + ult + 2.3f, fim = su((t - some) / 2.6f), x = cl(q / 1.15f, 0, 1);
        v.set("uDark", .9f * su(q / .7f) * (1 - fim)).set("uNoite", x * x * (3 - 2 * x) * (1 - fim)).set("uLua", su((q + .02f) / .22f))
                .set("uPo2", cl((t - some + .9f) / 2.4f, 0, 1));
        List<MoonForms.Corte> cortes = MoonForms.cortes(forma);
        float[] corta = new float[6], bat = new float[24], dir = new float[12];
        float bateu = -1, longe = 0;
        Vector3f meio = new Vector3f();
        int n = Math.min(6, cortes.size());
        for (int i = 0; i < n; i++) {
            MoonForms.Corte c = cortes.get(i);
            corta[i] = Math.max(0, q - (float) c.sai() + .1f);
            Vector3f g = rel(base.world(c.onde()));
            float u = q - (float) c.bate();
            bat[i * 4] = g.x;
            bat[i * 4 + 1] = g.y;
            bat[i * 4 + 2] = g.z;
            bat[i * 4 + 3] = u > 0 ? u : -1;
            Vec3 e = base.dir(c.lado());
            dir[i * 2] = (float) e.x;
            dir[i * 2 + 1] = (float) e.z;
            meio.add(g.x / n, g.y / n, g.z / n);
            if (i == 0 && bateu < 0 || u >= 0 && (float) c.bate() > bateu) {
                onde = g;
                bateu = u >= 0 ? (float) c.bate() : -1;
            }
        }
        for (int i = 0; i < n; i++) {
            longe = Math.max(longe, (float) Math.hypot(bat[i * 4] - meio.x, bat[i * 4 + 2] - meio.z));
        }
        v.set("uCorta", corta).set("uBat", bat).set("uDir", dir);
        float u = bateu < 0 ? 0 : q - bateu, chao = UltCena.chao(ancora, onde.x, onde.z, onde.y);
        v.set("uImp", onde.x, chao, onde.z).set("uBola", onde.x, chao + (bateu < 0 ? 26 : 7), onde.z).set("uBr", 2).set("uAlc", 26)
                .set("uLuz", (bateu < 0 ? .5f * su((q - .1f) / .25f) : .42f + .95f * exp(-u * 5)) * (1 - su((q - ult - 1.4f) / 1.6f)))
                .set("uOnda", bateu < 0 ? -1 : 4 + 26 * eo(u / .45f, 2)).set("uOndaF", bateu < 0 ? 0 : .42f * (1 - su(u / .45f)));
        volLiga = bateu >= 0 && u < 3.1f;
        if (volLiga) {
            v.set("uVS", meio.x, chao + 4, meio.z, 21 + longe).set("uPiso", chao - 8);
            passos = 64;
        }
        float d = mx(1, .6f, noite);
        v.set("uFogE", .17f * d, .1f * d, .28f * d);
    }

    @Override
    void pesa(float w) {
        v.set("uNoite", v.get("uNoite") * w);
    }

    @Override
    void camera(Lente l, float n) {
        float q = t - INI, volta = 1 - lento((q - ult - .7f) / 2), a = n * lento((q + .05f) / .7f) * volta, b = n * eo((q - .3f) / 3, 1.5f) * volta, tr = 0;
        for (MoonForms.Corte c : MoonForms.cortes(forma)) {
            tr += tranco(q - (float) c.bate(), 7);
        }
        tr = n * Math.min(tr, 1.4f);
        l.d = 4 + 3.4f * a + 1.6f * b + .5f * tr;
        l.lado = .95f + .5f * a;
        l.alto = .15f - .25f * a + .3f * b;
        l.sobe = 17 * a + 2 * b;
        l.orb = .22f;
        l.fov = 70 + 13 * a + 3 * b + 2.2f * tr;
    }
}
