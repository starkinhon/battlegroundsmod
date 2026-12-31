// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.InoFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Flores;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Losango;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Novelo;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Olho;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Solto;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.InoNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// What the Ino's moves leave on others and on the ground, all of it in one act that lives while there is anything: the lilac eyes and
// the wave down a body she holds, the double images and the tangled thought of who is confused, the pollen on who is marked, her beds of
// flowers, the Leitura Mental and the sparks of the small blows. It is only made here: the server's old messages (InoFx) feed it.
public final class AtoMentes extends AtoIno {
    // whose double images are drawn at once, the nearest to the eye
    private static final int CORPOS = 6;
    private static final float[] ROSA = {1.35f, .62f, .95f}, AZUL = {.55f, .72f, 1.5f}, OURO = {1.35f, .66f, .16f}, NUVEM = {1.3f, .85f, .25f};

    private static AtoMentes unico;

    private static final class Mente {
        // lilac eyes: from, until (they go out slowly)
        float olhos = -1, ateOlhos = -1, tom = .4f;
        // held by something that says so every frame
        float presa = -1, forte, tomPresa;
        // the wave: when, how strong, how long
        float onda = -9, forca, dura = 1;
        // confused: from, until, with double images
        float tonto = -1, ateTonto = -1;
        boolean eco;
        // pollen: from, until
        float polen = -1, atePolen = -1;
        double sem;
    }

    private static final class Canteiro {
        Vec3 onde;
        float raio, nasceu, murcha, visto, acabou = -1;
        Flores flores;
        boolean pisado;
    }

    private record Brilho(Vector3f p, float t, float dura, float forca, float raio, float[] cor) {
    }

    private record Leitura(int id, float t) {
    }

    private final Map<Integer, Mente> mentes = new HashMap<>();
    private final Map<Integer, Canteiro> canteiros = new HashMap<>();
    private final List<Brilho> brilhos = new ArrayList<>();
    private final List<Leitura> leituras = new ArrayList<>();
    private final Novelo novelo = new Novelo();
    private final Olho olho = new Olho();
    private final Losango losango = new Losango();
    private final Fios fios = new Fios();
    private final Nuvem nuvem = new Nuvem();
    private float ate = INI + .5f;
    private boolean luzAcesa;

    AtoMentes(Vec3 pos, double agora) {
        super(InoNet.MENTES, InoNet.NINGUEM, pos, new Vec3(0, 0, 1), 77, agora);
        lote(nuvem.l);
        peca(novelo, novelo::livra);
        peca(olho, olho::livra);
        peca(losango, losango::livra);
        peca(fios, fios::livra);
    }

    // ---------- what is said to it ----------

    // The one that is up, or a new one; null when the new look is off.
    private static AtoMentes ja() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !UltCena.freeza()) {
            return null;
        }
        if (unico == null || !UltCena.temAto(unico)) {
            UltCena.goku(InoNet.NINGUEM, InoNet.MENTES, 0, mc.gameRenderer.getMainCamera().getPosition(), new Vec3(0, 0, 1), 0, 0);
            unico = UltCena.acha(AtoMentes.class, InoNet.NINGUEM);
        }
        if (unico != null) {
            unico.ouve(UltCena.agora());
            unico.ate = Math.max(unico.ate, unico.t + .5f);
        }
        return unico;
    }

    private Mente de(int id) {
        return mentes.computeIfAbsent(id, k -> {
            Mente m = new Mente();
            m.sem = InoPecas.ha(id * .37) * 6;
            return m;
        });
    }

    public static void olhos(int id, float ticks) {
        AtoMentes a = ticks > 0 ? ja() : unico;
        if (a == null) {
            return;
        }
        Mente m = a.de(id);
        if (ticks > 0) {
            m.olhos = a.t < m.ateOlhos ? m.olhos : a.t;
            m.ateOlhos = a.t + ticks * TK;
        } else {
            m.ateOlhos = Math.min(m.ateOlhos, a.t);
        }
    }

    // Another act is about to need it. The two below may be called while the acts are being drawn, when none can be made.
    static void acorda() {
        AtoMentes a = ja();
        if (a != null) {
            a.ate = Math.max(a.ate, a.t + 2);
        }
    }

    static void prende(int id, float forte, float tom) {
        AtoMentes a = unico;
        if (a != null) {
            Mente m = a.de(id);
            m.presa = a.t;
            m.forte = forte;
            m.tomPresa = tom;
        }
    }

    static void varre(int id, float forca, float dura) {
        AtoMentes a = unico;
        if (a != null) {
            Mente m = a.de(id);
            m.onda = a.t;
            m.forca = forca;
            m.dura = dura;
        }
    }

    // modo: 0 dizzy, 1 Shinranshin's (he sees himself double), 2 the end of the theatre (it comes after the glass)
    public static void confunde(int id, float ticks, int modo) {
        AtoMentes a = ja();
        if (a == null) {
            return;
        }
        Mente m = a.de(id);
        m.tonto = a.t + (modo == 2 ? .3f : .05f);
        m.ateTonto = a.t + ticks * TK;
        m.eco = modo == 1;
        Entity e = a.quem(id);
        if (modo == 1) {
            varre(id, 1.3f, .4f);
            if (e != null) {
                a.caco(a.t, a.meio(e), 14);
            }
        }
    }

    public static void polen(int id, boolean tem) {
        AtoMentes a = tem ? ja() : unico;
        if (a == null) {
            return;
        }
        Mente m = a.de(id);
        if (tem) {
            m.polen = a.t < m.atePolen ? m.polen : a.t;
            m.atePolen = a.t + .3f;
        } else {
            m.atePolen = Math.min(m.atePolen, a.t);
        }
    }

    // One tick of a bed; idade: how old the server says it is.
    public static void canteiro(int id, Vec3 onde, float raio, float murcha, float idade, boolean acabou) {
        AtoMentes a = ja();
        if (a == null) {
            return;
        }
        Canteiro c = a.canteiros.get(id);
        if (c == null) {
            if (acabou) {
                return;
            }
            c = new Canteiro();
            c.onde = onde;
            c.raio = raio;
            c.nasceu = a.t - idade * TK;
            a.canteiros.put(id, c);
            if (idade < 5) {
                a.brilhos.add(new Brilho(a.rel(onde).add(0, .8f, 0), a.t, .5f, .5f, 1, OURO));
            }
        }
        c.murcha = murcha;
        c.visto = a.t;
        if (acabou && c.acabou < 0) {
            c.acabou = a.t;
        }
    }

    // Somebody stepped in.
    public static void pisa(int id, Vec3 onde) {
        AtoMentes a = ja();
        if (a != null) {
            a.levanta(a.canteiros.get(id), a.rel(onde).sub(0, .6f, 0));
        }
    }

    public static void le(int id) {
        AtoMentes a = ja();
        if (a != null) {
            a.leituras.removeIf(l -> l.id == id);
            a.leituras.add(new Leitura(id, a.t));
        }
    }

    // A small blow of her moves: n as many sparks as the old look had.
    public static void faisca(Vec3 onde, float n) {
        AtoMentes a = ja();
        if (a != null) {
            Vector3f p = a.rel(onde);
            a.caco(a.t, p, (int) cl(n * .7f, 8, 24));
            a.brilhos.add(new Brilho(p, a.t, .25f, .3f, .3f, ROXO));
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    // ---------- the pollen that goes up ----------

    private void levanta(Canteiro c, Vector3f p) {
        for (int i = 0, n = n(15); i < n; i++) {
            float a = i * 2.4f + r.f(), d = r.f(), x = (float) Math.cos(a), z = sin(a);
            nuvem.um(t, new Vector3f(p).add(x * .4f * d, .35f + .5f * r.f(), z * .4f * d), new Vector3f(x * (1.2f + 3.4f * d), .5f + 1.7f * r.f(), z * (1.2f + 3.4f * d)), t + .06f * r.f(), .9f + .8f * r.f(), .42f + .40f * r.f());
        }
        for (int i = 0, n = n(130); i < n; i++) {
            Vector3f d = solto();
            pontos.um(t, new Solto(new Vector3f(d).mul(.3f).add(p).add(0, .5f, 0), d.mul(1.5f + 6 * r.f() * r.f()).add(0, 2.2f, 0), t, 1 + 1.8f * r.f(), .016f + .034f * r.f() * r.f(), 1.9f, .8f, .9f, InoPecas.OURO[i % 3]));
        }
        if (c != null && c.flores != null) {
            c.pisado = true;
            Vector3f m = rel(c.onde);
            for (int i = 0, n = n(64); i < n && !c.flores.copas.isEmpty(); i++) {
                Vector3f f = c.flores.copas.get((int) (r.d() * c.flores.copas.size()));
                float x = f.x - m.x, z = f.z - m.z, l = Math.max(.1f, (float) Math.hypot(x, z));
                petalas.um(t, new Solto(new Vector3f(f), new Vector3f((r.f() - .5f) * 3 + x / l * 1.5f, 2 + 3.4f * r.f(), (r.f() - .5f) * 3 + z / l * 1.5f), t + .03f * l + .05f * r.f(), 1.4f + 1.4f * r.f(), .13f + .10f * r.f(), 1.6f, 2.2f,
                        .9f, InoPecas.PETALA[i % 4]));
            }
        }
        brilhos.add(new Brilho(new Vector3f(p).add(0, .9f, 0), t, .6f, 1, 1, OURO));
    }

    // ---------- every frame ----------

    private float acesos(Mente m) {
        float k = m.olhos < 0 ? 0 : su((t - m.olhos) / .25f) * (1 - su((t - m.ateOlhos) / .5f));
        float p = m.presa < 0 ? 0 : m.forte * (1 - su((t - m.presa - .06f) / .3f));
        return Math.max(k, p);
    }

    private float tonto(Mente m) {
        return m.tonto < 0 || t < m.tonto ? 0 : su((t - m.tonto) / .3f) * (1 - su((t - m.ateTonto) / .4f));
    }

    private float polen(Mente m) {
        return m.polen < 0 ? 0 : su((t - m.polen) / .3f) * (1 - su((t - m.atePolen) / .5f));
    }

    @Override
    void quadro(double agora) {
        luzAcesa = false;
        Minecraft mc = Minecraft.getInstance();
        boolean vivo = !leituras.isEmpty();
        for (Iterator<Map.Entry<Integer, Mente>> it = mentes.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Integer, Mente> en = it.next();
            Mente m = en.getValue();
            Entity e = quem(en.getKey());
            boolean on = t < m.ateOlhos + .6f || t < m.presa + .5f || t < m.ateTonto + .5f || t < m.atePolen + .6f || t < m.onda + m.dura;
            if (!on || e == null) {
                it.remove();
                continue;
            }
            vivo = true;
            float po = polen(m), w = t - m.tonto;
            // the pollen that comes off him
            for (int i = po > .5f && !porDentro(e.getId()) ? agora(r, 22) : 0; i > 0; i--) {
                float a = r.f() * 6.28f, l = e.getBbWidth() / .6f;
                pontos.um(t, new Solto(rel(e.getPosition(UltCena.parcial())).add(.34f * l * (float) Math.cos(a), e.getBbHeight() * (.15f + .8f * r.f()), .28f * l * sin(a)), new Vector3f((float) Math.cos(a) * .25f, -.15f + .25f * r.f(), sin(a) * .25f), t,
                        .7f + .8f * r.f(), .014f + .02f * r.f(), 1, .25f, .35f, InoPecas.OURO[i % 3]));
            }
            if (m.eco && w > 0 && w < .3f) {
                amassa(meio(e), 1.1f, .16f * (1 - w / .3f), 1, 0);
            }
        }
        for (Iterator<Canteiro> it = canteiros.values().iterator(); it.hasNext();) {
            Canteiro c = it.next();
            // out of sight of the server it is not told of it any more
            if (c.acabou < 0 && t - c.visto > 1) {
                c.acabou = t;
            }
            if (c.acabou >= 0 && t - c.acabou > .45f) {
                if (c.flores != null) {
                    c.flores.livra();
                }
                it.remove();
                continue;
            }
            vivo = true;
            Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
            if (c.flores == null && mc.level != null) {
                c.flores = new Flores(rel(c.onde), c.raio * .92f, n(140), new UltGl.Sorte(33), (x, z) -> InoFx.groundAt(mc.level, x + ancora.x, c.onde.y, z + ancora.z) - (float) ancora.y);
            }
            if (c.flores != null && c.murcha <= 0 && t - c.nasceu > .5f && !c.flores.copas.isEmpty() && c.onde.distanceToSqr(cam) < 40 * 40) {
                for (int i = agora(r, t - c.nasceu < 3 ? 22 : 8); i > 0; i--) {
                    pontos.um(t, new Solto(new Vector3f(c.flores.copas.get((int) (r.d() * c.flores.copas.size()))), new Vector3f((r.f() - .5f) * .3f, .22f + .3f * r.f(), (r.f() - .5f) * .3f), t, 1.2f + 1.5f * r.f(), .012f + .018f * r.f(), .5f, -.1f, .5f,
                            InoPecas.OURO[i % 3]));
                }
            }
        }
        brilhos.removeIf(b -> t - b.t > b.dura);
        for (Brilho b : brilhos) {
            float k = 1 - (t - b.t) / b.dura;
            cor(b.cor);
            acende(b.p, b.forca * k, b.raio);
            luzAcesa = true;
            if (b.forca >= 1) {
                amassa(b.p, 2.6f, .12f * k, 2, 1 - k);
            }
        }
        leituras.removeIf(l -> t - l.t > 1.3f);
        if (vivo || luzAcesa) {
            ate = Math.max(ate, t + 2.6f);
        }
    }

    // ---------- drawing ----------

    @Override
    void malhas() {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        for (Canteiro c : canteiros.values()) {
            if (c.flores == null || c.onde.distanceToSqr(cam) > 96 * 96) {
                continue;
            }
            float some = c.acabou < 0 ? 0 : su((t - c.acabou) / .45f), mu = c.murcha <= 0 ? some : Math.max(su(c.murcha), some);
            Vector3f p = rel(c.onde).add(0, .6f, 0);
            float l = luzDo(p);
            petalas.l.u.set("uLm", l, l, l);
            c.flores.desenha(this, t, t - c.nasceu, mu, l);
        }
        if (canteiros.isEmpty()) {
            petalas.l.u.set("uLm", 1 - .7f * noite, 1 - .7f * noite, 1 - .7f * noite);
        }
        petalas.l.desenha(this, t);
    }

    @Override
    void frente() {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        List<LivingEntity> l = new ArrayList<>();
        for (int id : mentes.keySet()) {
            if (quem(id) instanceof LivingEntity e && !e.isInvisible() && e.distanceToSqr(cam) < 64 * 64) {
                l.add(e);
            }
        }
        l.sort((a, b) -> Double.compare(a.distanceToSqr(cam), b.distanceToSqr(cam)));
        for (int i = 0; i < l.size(); i++) {
            if (!porDentro(l.get(i).getId())) {
                corpo(l.get(i), mentes.get(l.get(i).getId()), i < CORPOS);
            }
        }
        nuvem.l.desenha(this, t);
        for (Brilho b : brilhos) {
            if (b.forca >= 1) {
                float q = (t - b.t) / b.dura;
                clarao.desenha(this, b.p, .8f + 2.6f * sai(q * b.dura * 3), .6f * (1 - q), NUVEM);
            }
        }
        leituras();
        super.frente();
    }

    private void corpo(LivingEntity e, Mente m, boolean inteiro) {
        float aceso = acesos(m), k = tonto(m), po = polen(m), on = (t - m.onda) / m.dura, w = t - m.tonto, alto = e.getBbHeight() / 1.9f;
        boolean onda = on > 0 && on < 1;
        float tom = Math.max(aceso * (m.presa >= 0 && t - m.presa < .4f ? m.tomPresa : m.tom), .35f * k);
        Corpo c = inteiro && (onda || po > .01f || tom > .01f || m.eco && k > .01f) ? Corpo.de(e) : null;
        if (c != null) {
            Vector3f pe = rel(e.getPosition(UltCena.parcial()));
            float luz = luzDo(new Vector3f(pe).add(0, 1, 0));
            c.veste(this, "in_corpo", UltGl.ALFA, null, true, new Vals().set("uPol", po).set("uLm", luz, luz, luz).set("uMen", pe.y + (2.1f - 2.4f * on) * alto, onda ? m.forca * sin(Math.min(1, on * 1.15f) * PI) : 0, tom));
            if (m.eco && k > .01f) {
                float ab = (.55f + .45f * exp(-w * 2.2f)) * k * (.8f + .2f * sin(w * 7 + m.sem)), q = .40f + .5f * exp(-w * 4);
                Vector3f lado = gira(Math.cos(w * 2.1 + m.sem) * q, .10 * Math.sin(w * 4) * q, .35 * Math.sin(w * 1.6 + m.sem) * q);
                Vals u = new Vals().set("uCe", pe.x, pe.y + 1, pe.z).set("uEixoC", 0, 1, 0).set("uDi", 0).set("uPe", 0);
                Vector3f outro = new Vector3f(lado).mul(-1.1f);
                c.veste(this, "in_espirito", UltGl.FUNDURA, lado, false, u.set("uAl", .62f * ab).set("uTom", ROSA));
                c.veste(this, "in_espirito", UltGl.FUNDURA, outro, false, u.set("uAl", .56f * ab).set("uTom", AZUL));
                c.veste(this, "in_espirito", UltGl.ALFA, lado, false, u.set("uAl", .62f * ab).set("uTom", ROSA));
                c.veste(this, "in_espirito", UltGl.ALFA, outro, false, u.set("uAl", .56f * ab).set("uTom", AZUL));
            }
            c.livra();
        }
        float luzes = Math.max(aceso, k * (.8f + .2f * sin(w * 6)));
        Matrix4f cabeca = luzes > .01f ? parte(e, 5) : null;
        if (cabeca != null) {
            Vector3f pe = rel(e.getPosition(UltCena.parcial()));
            olho.desenha(this, new Matrix4f().translation(pe).mul(cabeca), alturaDosOlhos(e), luzes);
        }
        if (k > .01f) {
            novelo.desenha(this, t, topo(e).add(0, .42f * alto, 0), .55f * sai(w * 5) * alto, k, sai(w * 2.4f), (float) (1.3 + m.sem));
        }
    }

    // A player's own skin has its eyes higher up than the souls' skins.
    private static float alturaDosOlhos(LivingEntity e) {
        return !(e instanceof AbstractClientPlayer p) || p.getSkin().texture().getNamespace().equals(BattlegroundsMod.MODID) ? 2 : 3.5f;
    }

    // Leitura Mental, that only she is told of: the diamond over whoever is getting a blow ready and the thought that runs to her.
    private void leituras() {
        Minecraft mc = Minecraft.getInstance();
        if (leituras.isEmpty() || mc.player == null) {
            return;
        }
        Vector3f cam = rel(mc.gameRenderer.getMainCamera().getPosition());
        Vector3f f = testa(mc.player);
        boolean dentro = porDentro(mc.player.getId());
        if (dentro) {
            Vec3 olha = mc.player.getViewVector(UltCena.parcial());
            f = new Vector3f(cam).add((float) olha.x * .5f, (float) olha.y * .5f - .22f, (float) olha.z * .5f);
        }
        fios.limpa();
        int i = 0;
        for (Leitura l : leituras) {
            Entity e = quem(l.id);
            if (e == null) {
                continue;
            }
            float q = t - l.t, al = 1 - su((q - .9f) / .3f);
            Vector3f h = topo(e).add(0, .60f, 0), n = new Vector3f(cam).sub(h);
            n.y = 0;
            losango.desenha(this, t, h, n.lengthSquared() < 1.0e-4f ? n.set(0, 0, 1) : n.normalize(), .36f * (1 + .5f * exp(-q * 9)), sai(q * 4), al * su(q / .06f));
            fios.poe(i++, h, f, su(q / .4f), al, -.35f, dentro ? .006f : .012f, q * 2, 0);
            if (q > .4f && !dentro) {
                clarao.desenha(this, f, .4f * al, .6f);
            }
        }
        fios.desenha(this, t);
    }

    // ---------- what the engine asks ----------

    // Flowers and pollen touch nothing of the world: only a light or a glow asks for the scene.
    @Override
    boolean quieto() {
        if (luzAcesa || !leituras.isEmpty() || !brilhos.isEmpty()) {
            return false;
        }
        for (Mente m : mentes.values()) {
            if (t < m.ateOlhos + .5f || t < m.presa + .4f || t < m.ateTonto + .4f || t < m.onda + m.dura) {
                return false;
            }
        }
        return true;
    }

    // Any other of her moves has the ground before this one.
    @Override
    float vale() {
        return .02f;
    }

    @Override
    Vec3 centro() {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
    }

    @Override
    float peso() {
        return 1;
    }

    @Override
    float fim() {
        return ate;
    }

    @Override
    void livra() {
        super.livra();
        for (Canteiro c : canteiros.values()) {
            if (c.flores != null) {
                c.flores.livra();
            }
        }
        if (unico == this) {
            unico = null;
        }
    }
}
