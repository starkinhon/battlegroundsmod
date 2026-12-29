// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

// Goku's Genki Dama (forja/genki-cinema/site): the sky turns into a spiral of energy over the ball, everything alive round him
// gives threads of light to it, and where it lands the blue fire opens a hole in the clouds. Place and size of the ball are the
// server's, tick by tick (SubNet.GENKI), and so is the radius of the blast (SubNet.GENKI_BOOM).
final class AtoGenki extends UltAto {
    // the press before it opens: the 2.4 ticks the old explosion waited, so the crater still comes out from inside it
    private static final float PRENSA = .12f;
    private static final int SEG = 9;
    private static Mesh bola, cartao, cortina;

    // the ball: where it was drawn when the last word came, and where that word put it
    private Vec3 de, para;
    private float rDe = .2f, rPara = .2f;
    private double chegou = -1, sumiu = -1;
    private float solta = -1, bate = -1, r0 = 1, raio = 15;
    private Vec3 lancada;
    private Mesh fios;
    // the server's number for this ball, -1 until its first word
    int fluxo = -1;
    private int quantos;

    AtoGenki(int dono, Vec3 onde, double agora) {
        super("genki", dono, onde, agora);
        bloom = .3f;
        v.set("uCorL", .29f, .68f, 1).set("uAmb", .15f, .225f, .46f).set("uFogE", .135f, .17f, .36f).set("uDes", .4f).set("uOndaC", .32f, .8f, 1).set("uQ1", .05f, .24f, .62f)
                .set("uQ2", .5f, .9f, 1);
    }

    // ---------- the server ----------

    void bola(Vec3 pos, float r, boolean carrega, boolean acabou, double agora) {
        if (cortado() || bate >= 0) {
            return;
        }
        tempo(agora);
        if (acabou) {
            // either the blast comes right behind it, or it was lost
            sumiu = sumiu < 0 ? agora : sumiu;
            return;
        }
        de = para == null ? pos : lugarBola(agora);
        rDe = para == null ? r : tamanho(agora);
        para = pos;
        rPara = r;
        chegou = agora;
        if (!carrega && solta < 0) {
            solta = t;
            r0 = r;
            lancada = pos;
        }
    }

    boolean espera() {
        return bate < 0 && !cortado();
    }

    // How far (squared, on the ground) from where he started it.
    double longe(Vec3 p) {
        double x = p.x - ancora.x - .5, z = p.z - ancora.z - .5;
        return x * x + z * z;
    }

    Vec3 ultima() {
        return para == null ? ancora : para;
    }

    void explode(Vec3 centro, double chao, float quanto, double agora) {
        tempo(agora);
        bate = t;
        if (solta < 0) {
            solta = t;
            r0 = rPara;
        }
        de = para = para == null ? centro : para;
        rDe = rPara;
        raio = quanto;
        // from here on everything is measured from the crater
        chao = UltCena.piso(this, new Vec3(centro.x, chao, centro.z)).y;
        muda(new Vec3(centro.x, chao, centro.z));
        Vector3f i = rel(new Vec3(centro.x, chao, centro.z));
        v.set("uImp", i.x, i.y, i.z).set("uR", raio);
    }

    private Vec3 lugarBola(double agora) {
        return de.lerp(para, cl((float) (agora - chegou) * 20, 0, 1));
    }

    private float tamanho(double agora) {
        return mx(rDe, rPara, cl((float) (agora - chegou) * 20, 0, 1));
    }

    // ---------- who gives the energy ----------

    private void junta() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        UltGl.Sorte r = new UltGl.Sorte(dono * 31 + 7);
        List<Float> s = new ArrayList<>(), m = new ArrayList<>(), h = new ArrayList<>(), k = new ArrayList<>();
        List<LivingEntity> vivos = new ArrayList<>();
        for (Entity e : level.entitiesForRendering()) {
            if (e instanceof LivingEntity l && l.getId() != dono && l.isAlive() && !l.isSpectator() && !l.isInvisible()
                    && !(l instanceof net.minecraft.world.entity.decoration.ArmorStand) && l.distanceToSqr(ancora) < 70 * 70) {
                vivos.add(l);
            }
        }
        vivos.sort((a, b) -> Double.compare(a.distanceToSqr(ancora), b.distanceToSqr(ancora)));
        for (int i = 0; i < Math.min(18, vivos.size()); i++) {
            LivingEntity e = vivos.get(i);
            Vector3f p = rel(e.position());
            float d = (float) Math.hypot(p.x, p.z);
            boolean gente = e.getBbHeight() > 1.5f;
            fio(s, m, h, k, r, p, 1, 2.1f + d * .02f, (gente ? 0 : .25f) + d * .019f, gente ? 30 : 15);
        }
        // the trees: the top of the leaves, far enough from each other to be another tree
        List<Vector3f> arvores = new ArrayList<>();
        for (int i = 0; i < 700 && arvores.size() < 46; i++) {
            double a = r.d() * 6.283, d = 6 + Math.sqrt(r.d()) * 74;
            int x = Mth.floor(ancora.x + Math.cos(a) * d), z = Mth.floor(ancora.z + Math.sin(a) * d);
            BlockPos p = new BlockPos(x, 0, z);
            if (!level.isLoaded(p)) {
                continue;
            }
            p = p.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1);
            if (!level.getBlockState(p).is(BlockTags.LEAVES)) {
                continue;
            }
            Vector3f q = rel(new Vec3(x + .5, p.getY() - .5, z + .5));
            if (arvores.stream().noneMatch(o -> Math.hypot(o.x - q.x, o.z - q.z) < 4.5)) {
                arvores.add(q);
                float l = (float) Math.hypot(q.x, q.z);
                fio(s, m, h, k, r, q, .4f, 2.8f + l * .02f, .9f + l * .022f, l < 45 ? 5 : 3);
            }
        }
        // and the loose ones, from the land and the air far away
        for (int i = 0; i < 620; i++) {
            double a = r.d() * 6.283, d = 26 + r.d() * 62, x = Math.cos(a) * d, z = Math.sin(a) * d;
            float y = UltCena.chao(ancora, x, z, 0) + (r.d() < .4 ? 0 : 2 + r.f() * 26);
            fio(s, m, h, k, r, new Vector3f((float) x, y, (float) z), 0, 2.6f + r.f() * 1.6f, .8f + r.f() * 3.4f, 1);
        }
        quantos = s.size() / 3;
        float[] p = new float[(SEG + 1) * 6 + 12];
        int[] ix = new int[SEG * 6 + 6];
        for (int i = 0; i <= SEG; i++) {
            p[i * 6] = -1;
            p[i * 6 + 3] = 1;
            p[i * 6 + 1] = p[i * 6 + 4] = i / (float) SEG;
            if (i < SEG) {
                int o = i * 2, j = i * 6;
                ix[j] = o;
                ix[j + 1] = o + 1;
                ix[j + 2] = o + 2;
                ix[j + 3] = o + 1;
                ix[j + 4] = o + 3;
                ix[j + 5] = o + 2;
            }
        }
        // the head of each thread, a little square (z = 1 tells it apart)
        float[] cab = {-1, 0, 1, 1, 0, 1, 1, 1, 1, -1, 1, 1};
        System.arraycopy(cab, 0, p, (SEG + 1) * 6, 12);
        int o = (SEG + 1) * 2, j = SEG * 6;
        int[] fim = {o, o + 1, o + 2, o, o + 2, o + 3};
        System.arraycopy(fim, 0, ix, j, 6);
        fios = new Mesh(ix).data(0, 3, p).each(3, 3, solto(s)).each(4, 3, solto(m)).each(5, 4, solto(h)).each(6, 3, solto(k));
    }

    private static void fio(List<Float> s, List<Float> m, List<Float> h, List<Float> k, UltGl.Sorte r, Vector3f p, float viv, float per, float atraso, int n) {
        float d = (float) Math.hypot(p.x, p.z), a = (float) Math.atan2(p.z, p.x) + (r.f() * 2 - 1) * .5f;
        for (int i = 0; i < n; i++) {
            s.addAll(List.of(p.x, p.y, p.z));
            m.addAll(List.of((float) Math.cos(a) * d * .5f, 6 + d * .16f, (float) Math.sin(a) * d * .5f));
            h.addAll(List.of(r.f(), r.f(), r.f(), r.f()));
            k.addAll(List.of(viv, per * (.85f + r.f() * .3f), atraso + r.f() * .3f));
        }
    }

    private static float[] solto(List<Float> l) {
        float[] f = new float[l.size()];
        for (int i = 0; i < f.length; i++) {
            f[i] = l.get(i);
        }
        return f;
    }

    // ---------- what it is ----------

    @Override
    float fim() {
        return bate < 0 ? t + 10 : bate + 7.2f;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals("goku.genki") || skill.equals("goku.genki_segura") || skill.equals("goku.genki_lanca");
    }

    @Override
    boolean cobre(String skill) {
        // lost, it is this one that shows it falling apart
        return skill.equals("goku.genki");
    }

    @Override
    Vec3 centro() {
        return bate >= 0 || para == null ? ancora : para;
    }

    private float tb() {
        return bate < 0 ? -1 : t - bate - PRENSA;
    }

    // ---------- the frame ----------

    private Vector3f p = new Vector3f();
    private float r = .05f, some = 1, crescido;

    @Override
    void quadro(double agora) {
        if (bate < 0 && (sumiu >= 0 && agora - sumiu > .2 || agora - Math.max(chegou, 0) > 1.2 && chegou >= 0 || chegou < 0 && t > INI + 1.5f)) {
            corta(agora);
        }
        float tb = tb();
        if (bate < 0) {
            crescido = su(((solta < 0 ? tc : solta) - INI) * 20 / 130 - .077f);
        }
        float k = para == null ? .2f : tamanho(agora);
        p = para == null ? pes().add(0, 13, 0) : rel(lugarBola(agora));
        r = k * su((tc - INI - .3f) / .4f);
        some = 1;
        if (th >= 0) {
            p.y -= .5f * th;
            r *= 1 + .5f * su(th / .4f);
            some = 1 - su(th / .4f);
        }
        float am = 0;
        if (bate >= 0) {
            float[] i = v.all("uImp");
            am = su((t - bate) / PRENSA);
            p.lerp(new Vector3f(i[0], i[1] + 1.6f, i[2]), am);
            some = 1 - su(tb / .1f);
        }

        float sobe = su((tc - INI - .5f) / 3.2f), fim = bate < 0 ? 0 : su((t - bate - 1) / 3.6f);
        v.set("uDark", .93f * sobe * cc * (1 - fim) * (tb > 0 ? 1 - .42f * exp(-tb * 1.1f) : 1));
        v.set("uRedem", (.35f + .65f * su((tc - INI) / 6)) * sobe * cc * (1 - fim));
        float luz = (.12f + .88f * (float) Math.pow(cl((k - .2f) / 4.3f, 0, 1), .8)) * su((tc - INI - .3f) / .6f) * corta * 1.05f, alc = 11 + k * 3.6f;
        // a bigger blast lights and runs farther (the page's was 15 blocks)
        float g = Math.max(1, raio / 15);
        if (bate >= 0) {
            float q = t - bate;
            luz = (q < PRENSA ? mx(Math.max(luz, .3f), 2.1f, su(q / PRENSA)) : 2.1f * exp(-(q - PRENSA) * .75f)) * (1 - su((q - 3) / 2));
            alc = 30 * (float) Math.sqrt(g);
        }
        v.set("uLuz", luz).set("uAlc", alc).set("uBr", Math.max(r, .05f));
        float[] i = v.all("uImp");
        if (tb > 0 && i != null) {
            v.set("uBola", i[0], i[1] + 1.6f + 15 * g * su(tb / .6f), i[2]);
        } else {
            v.set("uBola", p.x, p.y, p.z);
        }
        v.set("uBuraco", tb > .25f ? (tb - .25f) * 42 : -1);
        v.set("uFrente", tb > .7f ? 999 : tb > 0 ? raio * 1.62f * eo(tb / .6f, 2.4f) : -1);
        v.set("uOnda", tb > 0 ? 3 + 64 * g * (1 - exp(-tb * 1.05f)) : -1).set("uOndaF", tb > 0 ? exp(-tb * 1.15f) * 1.25f : 0);
        v.set("uBrasa", tb > 0 ? exp(-Math.max(0, tb - 1.2f) * .3f) * (1 - su((tb - 3) / 4)) : 0);

        volLiga = tb > 0 && tb < 7;
        if (volLiga) {
            v.set("uTb", tb).set("uRd", .12f + .98f * eo(tb / .75f, 3) + .1f * su(tb / 4)).set("uEro", tb < .7f ? 0 : 1.32f * (float) Math.pow(cl((tb - .7f) / 3.9f, 0, 1), .95));
            v.set("uQuente", 1.25f * exp(-tb * 1.7f) - .3f * su((tb - .8f) / 3)).set("uSobe", 1.25f * su((tb - .4f) / 4.6f));
            v.set("uPoR", .5f + 1.25f * (1 - exp(-tb * 1.15f))).set("uPo", .26f + .24f * su(tb / 1.6f)).set("uPoA", su(tb / .3f) * (1 - su((tb - 2.2f) / 4)));
        }
        v.set("uApBola", some * (1 + .5f * am)).set("uAm", am);
    }

    @Override
    void malhas() {
        if (bola == null) {
            bola = UltGl.sphere(64, 40);
            cartao = UltGl.quad();
            cortina = tubo(128, 6);
        }
        float tb = tb();
        // the threads: they come from everybody until the throw
        float solto = th >= 0 ? corta : solta < 0 ? 1 : 1 - su((t - solta + .05f) / .3f);
        if (bate < 0 && solto > .01f && t > INI) {
            if (fios == null) {
                junta();
            }
            if (fios != null && quantos > 0) {
                Vector3f d = lancada == null ? p : rel(lancada);
                float ate = Math.min(solta < 0 ? 1.0e6f : solta, th >= 0 ? tc : 1.0e6f);
                desenha("genki_fio", fios, quantos, UltGl.SOMA, new Vals().set("uDest", d.x, d.y, d.z).set("uIni", INI + .55f).set("uFim", ate).set("uDr", r).set("uCorta", solto));
            }
        }
        if (r > .02f && some > .01f) {
            float am = v.get("uAm"), w = r * (1 + .16f * am);
            desenha("genki_bola", bola, 0, UltGl.SOLIDA,
                    new Vals().set("uAp", v.get("uApBola")).mat("modelMatrix", new Matrix4f().translation(p).scale(w, r * (1 - .2f * am), w)));
            solidas = true;
            Vector3f c = new Vector3f(v.all("uCam"));
            float perto = .22f + .78f * su((c.distance(p) / Math.max(r, .3f) - 1.2f) / 2.2f);
            desenha("genki_halo", cartao, 0, UltGl.SOMA, new Vals().set("uTam", 5.5f).set("uAp", some * (1 + .9f * am) * perto)
                    .set("uRaios", su((r - 1.6f) / 2.4f) * (solta < 0 ? 1 : 1 - su((t - solta) / .8f) * .6f)));
        }
        if (tb > .02f && tb < 3.2f) {
            desenha("genki_cort", cortina, 0, UltGl.SOMA, new Vals().set("uAp", exp(-tb * 1.5f)));
        }
    }

    private static Mesh tubo(int n, int h) {
        float[] p = new float[(n + 1) * (h + 1) * 3], uv = new float[(n + 1) * (h + 1) * 2];
        int[] ix = new int[n * h * 6];
        int o = 0, q = 0;
        for (int j = 0; j <= h; j++) {
            for (int i = 0; i <= n; i++) {
                double a = i / (double) n * Math.PI * 2;
                p[o * 3] = (float) Math.cos(a);
                p[o * 3 + 2] = (float) Math.sin(a);
                uv[o * 2] = i / (float) n;
                uv[o * 2 + 1] = j / (float) h;
                if (i < n && j < h) {
                    int b = o + n + 1;
                    int[] f = {o, o + 1, b, o + 1, b + 1, b};
                    System.arraycopy(f, 0, ix, q, 6);
                    q += 6;
                }
                o++;
            }
        }
        return new Mesh(ix).data(0, 3, p).data(2, 2, uv);
    }

    @Override
    void livra() {
        if (fios != null) {
            fios.free();
            fios = null;
        }
    }

    // ---------- the light camera: it opens as the ball grows ----------

    @Override
    void camera(Lente c, float n) {
        float tam = Math.min(5.5f, bate < 0 ? solta < 0 ? rPara : r0 : r0);
        float longe = n * su((t - INI) / 2.4f), tiro = solta < 0 ? 0 : n * lento((t - solta) / 1.6f), fim = bate < 0 ? 0 : n * lento((t - bate - .1f) / 1.8f);
        float w = bate < 0 ? 1 : 1 - n * lento((t - bate - 4.6f) / 2.2f);
        float d = 4 + (longe * (1.5f + 2.25f * tam) + 1.5f * tiro - 6 * fim) * w;
        c.d = Math.max(3.5f, d);
        c.lado = .95f + longe * .62f * tam * w;
        // looking down, the camera stays low: from above the ball would cover him
        Entity e = entidade();
        float desce = e == null ? 0 : Math.min(0, -Mth.sin(e.getViewXRot(UltCena.parcial()) * Mth.DEG_TO_RAD));
        c.alto = .15f + (10 * fim + .78f * longe * (1 - fim) * desce * c.d) * w;
        c.fov = 70 + (9 * longe * crescido + 7 * n * (bate < 0 ? 0 : exp(-(t - bate) * 1.6f))) * w + 11 * n * (solta < 0 ? 0 : tranco(t - solta - .22f, 3.2f));
    }
}
