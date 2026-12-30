// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.KuririnPecas.Brilho;
import com.starkinhon.battlegroundsmod.client.fx.ult.KuririnPecas.Disco;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Kienzan (Z), the two of them (Z held) and the guided one (V): the disc is made of what rises from the palm, flies where the
// server's own disc flies and lifts splinters of whatever it goes through.
final class AtoDisco extends AtoKuririn {
    // how long the ki takes to become the disc
    private final float forma, tamanho;
    private final boolean guiado;
    private final int[] id = new int[2];
    private final Disco[] discos;
    private final Brilho dedo;
    private final Lote cortes = lote(KuririnPecas.cortes()), junta = lote(KuririnPecas.faiscas(0));
    // thrown, the second one born, the two back to one
    private float lanca = -1, dois = -1, um = -1, giro, corteEm = -9, curva;
    private final float[] sumiu = {-1, -1};
    private final Vector3f[] onde = {null, null}, norma = {new Vector3f(CIMA), new Vector3f(CIMA)}, vai = {new Vector3f(0, 0, 1), new Vector3f(0, 0, 1)};
    // blocks that slid off what was cut and are still falling: each raises dust where it lands
    private final Map<Integer, Vector3f> caem = new HashMap<>();
    private int tique, cor = 0xDBA875;

    AtoDisco(boolean guiado, int dono, Vec3 pos, Vec3 dir, int direita, int esquerda, double agora) {
        super(guiado ? GokuNet.GUIADO : GokuNet.KIENZAN, guiado ? 15 : 11, dono, pos, dir, agora);
        this.guiado = guiado;
        id[0] = direita;
        id[1] = esquerda;
        forma = guiado ? 1.08f : .78f;
        tamanho = guiado ? .9f : .65f;
        discos = guiado ? new Disco[] {new Disco(.31f, 12)} : new Disco[] {new Disco(.13f, 9), new Disco(.57f, 8)};
        dedo = guiado ? new Brilho(1, .86f, .45f) : null;
        if (guiado) {
            v.set("uAlc", 9);
        }
    }

    // The needles that turn their way up out of the palm.
    private boolean juntou;

    private void nasce(Vector3f mao) {
        juntou = true;
        float dura = guiado ? 1 : .75f, alto = guiado ? .45f : .35f;
        for (int i = 0; i < n(26); i++) {
            double a = i * 2.4 + r.d(), k = tamanho * 5.2 * (.6 + .5 * r.d());
            KuririnPecas.faisca(junta, t, new Vector3f(mao).add((float) Math.cos(a) * .08f, .05f, (float) Math.sin(a) * .08f),
                    v3(Math.cos(a) * k, alto * 5.5 * (.7 + .5 * r.d()), Math.sin(a) * k), t + r.f() * dura * .72f, .16f + .14f * r.f(), .010f + .014f * r.f(), .9f, 3.5f);
        }
    }

    @Override
    boolean guarda(int kind, int qual) {
        return kind == SubNet.SAW && (qual == id[0] || qual == id[1] && !guiado);
    }

    // 1 thrown (valor: the two of them); 2 it went through somebody (valor: which one); 3 it went through a block (valor: its colour,
    // outro: which one + 2 if it is the ground); 4 the second one is born; 5 back to one
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        switch (fase) {
            case 1 -> {
                lanca = t;
                if (dois < 0) {
                    sumiu[1] = 0;
                }
            }
            case 2 -> talho(rel(pos), new Vector3f((float) dir.x, (float) dir.y, (float) dir.z), (int) valor);
            case 3 -> bloco(rel(pos), new Vector3f((float) dir.x, (float) dir.y, (float) dir.z), (int) valor, (int) outro % 2, outro >= 2);
            case 4 -> dois = t;
            case 5 -> um = t;
            default -> {
            }
        }
    }

    // A thin cut across the body, in the plane of the disc, and the sparks go with its turn.
    private void talho(Vector3f p, Vector3f ru, int qual) {
        Vector3f d = v3(-ru.z, 0, ru.x).normalize();
        if (onde[qual] != null) {
            p.y = cl(onde[qual].y, p.y - .7f, p.y + .7f);
        }
        p.sub(new Vector3f(ru).mul(.28f));
        boolean par = dois >= 0 && um < 0;
        KuririnPecas.corte(cortes, t, p, new Vector3f(d).add(0, par ? qual == 0 ? .16f : -.12f : guiado ? .16f : .10f, 0), guiado ? 3.5f : par ? qual == 0 ? 2 : 1.8f : 3.1f, t, .34f);
        for (int i = n(26); i > 0; i--) {
            float s = r.f() < .5f ? -1 : 1;
            KuririnPecas.faisca(faiscas, t, new Vector3f(d).mul(s * .25f * r.f()).add(p), new Vector3f(d).mul(s * (2 + 9 * r.f())).add(new Vector3f(ru).mul(2 + 9 * r.f())).add(0, -1 + 5 * r.f(), 0),
                    t + .04f * r.f(), .18f + .34f * r.f(), .018f + .026f * r.f() * r.f(), 1.3f, 2);
        }
    }

    private void bloco(Vector3f p, Vector3f ru, int tinta, int qual, boolean chao) {
        cor = tinta;
        corteEm = t;
        Vector3f lado = v3(-ru.z, 0, ru.x).normalize(), fio = onde[qual] == null ? p : onde[qual];
        float s = Math.signum(new Vector3f(p).sub(fio).dot(lado));
        s = s == 0 ? 1 : s;
        for (int i = n(chao ? 3 : 2); i > 0; i--) {
            Vector3f d = chao ? v3(0, .55 + .5 * r.d(), 0).add(new Vector3f(lado).mul((r.f() - .5f) * 1.7f)).add(new Vector3f(ru).mul(.9f * r.f() - .15f))
                    : v3(0, (r.d() - .35) * .7, 0).add(new Vector3f(lado).mul(s * (.5f + .8f * r.f()))).add(new Vector3f(ru).mul(-.6f + .9f * r.f()));
            Vector3f q = chao ? new Vector3f(p).add((r.f() - .5f) * .6f, .42f, (r.f() - .5f) * .6f) : new Vector3f(lado).mul(s * .4f).add(p);
            KuririnPecas.farpa(farpas, t, q, d, (chao ? .9f : .7f) + 1.3f * r.f() * r.f() + .2f, .10f + .12f * r.f(), t + .03f * r.f(), .30f + .28f * r.f(), tinta);
        }
        for (int i = n(5); i > 0; i--) {
            KuririnPecas.faisca(faiscas, t, new Vector3f(lado).mul(s * .3f).add(p).add(0, chao ? .5f : 0, 0), new Vector3f(lado).mul(s * (2 + 7 * r.f())).add(new Vector3f(ru).mul(-3 + 9 * r.f())).add(0, 1 + 4.5f * r.f(), 0),
                    t + .05f * r.f(), .16f + .30f * r.f(), .016f + .020f * r.f(), 1.2f, 2);
        }
        if (r.f() < .8f) {
            KuririnPecas.po(poeira, t, new Vector3f(p).add((r.f() - .5f) * .8f, chao ? .5f : 0, (r.f() - .5f) * .8f), new Vector3f(lado).mul(s * (.6f + 1.4f * r.f())).add(ru.x, .4f + .5f * r.f(), ru.z),
                    t + .04f * r.f(), .6f + .7f * r.f(), .34f + .34f * r.f(), tinta);
        }
    }

    // Once a tick: which of the fallen blocks have landed.
    private void caidos() {
        var level = Minecraft.getInstance().level;
        if (level == null || t - corteEm > 4 || level.getGameTime() == tique) {
            return;
        }
        tique = (int) level.getGameTime();
        if (t - corteEm < .3f && onde[0] != null) {
            Vec3 c = mundo(onde[0]);
            for (FallingBlockEntity b : level.getEntitiesOfClass(FallingBlockEntity.class, new AABB(c, c).inflate(5, 12, 5))) {
                caem.putIfAbsent(b.getId(), rel(b.position()));
            }
        }
        for (Iterator<Map.Entry<Integer, Vector3f>> it = caem.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Integer, Vector3f> e = it.next();
            if (level.getEntity(e.getKey()) instanceof FallingBlockEntity b) {
                e.getValue().set(rel(b.position()));
                continue;
            }
            it.remove();
            if (r.f() < .55f) {
                KuririnPecas.po(poeira, t, new Vector3f(e.getValue()).add(0, .1f, 0), v3((r.d() - .5) * 2, .3, (r.d() - .5) * 2), t, .5f + .5f * r.f(), .34f + .25f * r.f(), cor);
            }
        }
    }

    // The edge comes apart in pieces and goes out.
    private void acaba(int i) {
        sumiu[i] = t;
        if (onde[i] == null || lanca < 0) {
            return;
        }
        for (int k = n(guiado ? 44 : 30); k > 0; k--) {
            double a = r.d() * 6.283, f = guiado ? 7 : 6;
            KuririnPecas.faisca(faiscas, t, new Vector3f(onde[i]).add((float) Math.cos(a) * tamanho, 0, (float) Math.sin(a) * tamanho), v3(-Math.sin(a) * f, 1 + 3 * r.d(), Math.cos(a) * f), t + .05f * r.f(),
                    .2f + .35f * r.f(), .02f + .022f * r.f(), 1, 2);
        }
    }

    @Override
    float fim() {
        boolean acabou = sumiu[0] >= 0 && (guiado || sumiu[1] >= 0 || dois < 0);
        return acabou ? Math.max(Math.max(sumiu[0], sumiu[1]), Math.min(corteEm + 1.2f, falou + 2)) + .7f : falou + (lanca < 0 ? 3 : 1.5f);
    }

    // the last of the dust asks for nothing of the scene
    @Override
    boolean quieto() {
        return sumiu[0] >= 0 && t > Math.max(sumiu[0], sumiu[1]) + .3f;
    }

    @Override
    Vec3 centro() {
        return onde[0] == null ? ancora : mundo(onde[0]);
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float s = t - INI, q = lanca < 0 ? -1 : t - lanca;
        giro += dt * (guiado ? 6 + 13 * su((s - .4f) / 1.4f) : 7 + 15 * su((s - .2f) / 1.2f));
        for (int i = 0; i < discos.length; i++) {
            disco(i, s, q);
        }
        caidos();
        Vector3f p = onde[0];
        float k = su(s / (guiado ? 1.1f : .8f)), some = sumiu[0] < 0 ? 1 : 1 - cl((t - sumiu[0]) / .22f, 0, 1);
        if (p == null) {
            luz(pe, .5f, 7, 0);
        } else {
            clareia(p, (guiado ? .24f : .20f) * k * some * corta, .5f, guiado ? 9 : 7);
        }
    }

    private void disco(int i, float s, float q) {
        float parcial = UltCena.parcial();
        DbFx.Ponto p = DbFx.ponto(SubNet.SAW, id[i], parcial);
        boolean segundo = i == 1;
        float desde = segundo ? dois < 0 ? -1 : t - dois : s;
        if (p != null && !p.fim() && !(segundo && um >= 0 && lanca < 0)) {
            falou = t;
        } else if (sumiu[i] < 0 && desde > .15f && (p == null || p.fim() || segundo && um >= 0 && lanca < 0)) {
            acaba(i);
        }
        if (desde < 0 || segundo && um >= 0 && t > um + .3f) {
            discos[i].em(pe, CIMA, 0, 0, 1, 0, 0, null);
            return;
        }
        // the two part from each other over the hands
        float div = dois < 0 ? 0 : su((t - dois) / .28f) * (um < 0 ? 1 : 1 - su((t - um) / .28f)), sai = q < 0 ? 0 : su(q / (guiado ? .16f : .13f)), vivo = sumiu[i] < 0 ? 1 : 1 - cl((t - sumiu[i]) / (guiado ? .28f : .22f), 0, 1);
        Vector3f lado = v3(-rz, 0, rx), m = punho(!segundo), d = punho(true), novo;
        if (sai < 1 && m != null && d != null) {
            float alto = guiado ? .42f : mx(.34f, .42f, div);
            novo = new Vector3f(m).add(0, alto, 0);
            if (segundo) {
                novo = new Vector3f(d).add(0, .4f, 0).lerp(novo, div);
            }
            novo.add(new Vector3f(lado).mul((segundo ? -.16f : .16f) * div));
            if (!juntou) {
                nasce(d);
            }
        } else {
            novo = p == null ? onde[i] : rel(p.pos());
            if (novo == null) {
                return;
            }
            if (!juntou) {
                nasce(new Vector3f(novo).sub(0, .35f, 0));
            }
        }
        Vector3f[] rastro = null;
        if (q >= 0) {
            Vec3[] c = DbFx.curva(SubNet.SAW, id[i], parcial, Disco.passos(), guiado ? 10 : 3.4f);
            if (c != null) {
                rastro = new Vector3f[c.length];
                for (int k = 0; k < c.length; k++) {
                    rastro[k] = rel(c[k]);
                }
                novo = new Vector3f(novo).lerp(rastro[0], sai);
                Vector3f foi = new Vector3f(rastro[0]).sub(rastro[guiado ? 3 : 8]);
                if (foi.lengthSquared() > .01f) {
                    foi.normalize();
                    // how hard it is turning, for how far it leans into the curve
                    float cu = vai[i].x * foi.z - vai[i].z * foi.x;
                    curva = mx(curva, dt > 0 ? cl(cu / Math.max(dt, .004f) * .15f, -.6f, .6f) : curva, Math.min(1, dt * 12));
                    vai[i].set(foi);
                }
            } else {
                // gone from the server's list: it goes out where it was
                novo = onde[i] == null ? novo : onde[i];
            }
        }
        float perto = olhos() ? 1 - sai : 0;
        if (perto > 0) {
            novo = new Vector3f(novo).add(rx * .5f * perto, .42f * perto, rz * .5f * perto);
        }
        onde[i] = novo;
        Vector3f n = norma[i];
        if (guiado) {
            n.set(.08f * sin(s * 8), 1, .08f * (float) Math.cos(s * 6));
            if (q > 0) {
                Vector3f o = v3(-vai[i].z, 0, vai[i].x).normalize();
                n.lerp(new Vector3f(CIMA).add(o.mul(cl(curva * 1.5f, -.55f, .55f))).add(new Vector3f(vai[i]).mul(-.10f - vai[i].y * .8f)), su(q / .25f));
            }
        } else {
            n.set(.09f * sin(s * 9 + i * 2), 1, .08f * (float) Math.cos(s * 7 + i));
            n.add(GokuPecas.vira(segundo ? -.5 : .5, 0, -.12, rx, rz).mul(div * (1 - su(q / .25f))));
            if (q > 0) {
                n.lerp(GokuPecas.vira(.12, 1, -.10, rx, rz), su(q / .2f) * (1 - div));
            }
        }
        float k = su(s / (guiado ? 1.1f : .8f)), tam = tamanho * mx(k, 1, su(q)) * (1 + .03f * sin(s * 38)) * (segundo ? mx(.55f, 1, div) : 1) * (cortado() ? corta : 1) * (1 - .4f * perto);
        discos[i].em(novo, n, tam, giro * (segundo ? -2 : 2) + i, cl(segundo ? desde / .4f : s / forma, .001f, 1), su(q / .15f), vivo, rastro);
    }

    @Override
    void malhas() {
        solidas = true;
        for (Disco d : discos) {
            d.solido(this);
        }
        soltos(junta, faiscas, farpas, cortes);
    }

    @Override
    void frente() {
        soltos(poeira);
        for (Disco d : discos) {
            d.luz(this);
        }
        Vector3f m = guiado && lanca >= 0 ? punho(true) : null;
        if (m != null) {
            float gu = su((t - lanca - .2f) / .15f) * (sumiu[0] < 0 ? 1 : 1 - su((t - sumiu[0]) / .1f));
            dedo.desenha(this, m, .30f, .40f * gu * (.8f + .2f * sin(t * 23)));
        }
    }

    @Override
    void livra() {
        super.livra();
        for (Disco d : discos) {
            d.livra();
        }
        if (dedo != null) {
            dedo.livra();
        }
    }
}
