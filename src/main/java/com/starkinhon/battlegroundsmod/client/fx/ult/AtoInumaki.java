// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Letra;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Ondas;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Palavra;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Rumo;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Selo;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.InumakiNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A word of the SubAlma Inumaki (forja/inumaki-remake/site/golpes, approved whole 2026-12-31): the voice is seen as air that folds, the
// word is carved in front of his mouth and goes to do what it says. The sky is never touched; the server says each moment (InumakiNet).
abstract class AtoInumaki extends AtoGoku {
    // the cough: when each of its three spits comes
    private static final float[] CUSPES = {0, .22f, .5f};

    final int pal;
    final boolean mega;
    final UltGl.Sorte r;
    final Ondas on = new Ondas();
    private final Gotas gotas = new Gotas();
    private final Selo selo = new Selo();
    private final Palavra palavra;
    // the axes he spoke along; where he stood then
    Rumo rumo;
    private final Vector3f pes0;
    // when he said it (last)
    float dita = INI;
    private float tosse = -1;
    private int cuspiu;
    private boolean baixa;
    private float abre, brilho, quanto;

    AtoInumaki(int golpe, int dono, Vec3 pos, Vec3 dir, boolean mega, int pal, Palavra palavra, int semente, double agora) {
        super(golpe, dono, pos, dir, agora);
        this.pal = pal;
        this.mega = mega;
        this.palavra = palavra;
        r = new UltGl.Sorte(semente);
        bloom = .3f;
        cor(InumakiPecas.LUZ[pal]);
        lote(on.l);
        lote(gotas.l);
        pes0 = pes();
        aponta(rel(pos), dir);
        Olhos.querCorpo(dono);
    }

    void aponta(Vector3f boca, Vec3 dir) {
        rumo = Rumo.de(boca, new Vector3f((float) dir.x, (float) dir.y, (float) dir.z));
    }

    // An effect of the server's that is his: true = this act took it.
    boolean recebe(int kind, int id, float valor) {
        if (kind == SubNet.COUGH && id == dono) {
            tosse = t + engasga();
            cuspiu = 0;
            return true;
        }
        return false;
    }

    // How long after the throat broke he coughs (its sound comes then), and how much.
    float engasga() {
        return .5f;
    }

    int gotas() {
        return 18;
    }

    // Is his collar down off his mouth?
    boolean gola() {
        return baixa;
    }

    boolean olhos() {
        return FxAnchor.firstPersonSelf(dono);
    }

    // The mouth as his head is drawn this frame, and the way it faces in d.
    Vector3f boca(Vector3f d) {
        Olhos.querCorpo(dono);
        Matrix4f m = olhos() ? null : Olhos.rosto(this, dono);
        if (m != null) {
            m.transformDirection(d.set(0, 0, 1)).normalize();
            return m.transformPosition(new Vector3f(0, 1, 5.2f));
        }
        Entity e = entidade();
        if (e == null) {
            d.set(rx, 0, rz);
            return new Vector3f(pe).add(0, 1.45f, 0);
        }
        float p = UltCena.parcial();
        Vec3 o = e.getViewVector(p);
        d.set((float) o.x, (float) o.y, (float) o.z);
        return rel(e.getEyePosition(p).add(o.scale(.33)).add(0, -.18, 0));
    }

    // Collar down, how open the mouth is, how lit the seal and how much of it shows.
    void rosto(boolean baixa, float abre, float brilho) {
        this.baixa = baixa && !cortado();
        this.abre = abre * corta;
        this.brilho = brilho;
        quanto = baixa ? corta : 0;
    }

    void ilumina(Vector3f p, float forca, float alcance) {
        luz(p, .3f, alcance, forca * .68f);
    }

    void dobra(Vector3f p, float raio, float forca, int modo, float idade) {
        if (forca > .01f) {
            Tinta.dobra(mundo(p), raio, forca, modo, idade);
        }
    }

    // How far he walked since he spoke: the word in front of him goes along.
    Vector3f andou() {
        return entidade() == null ? new Vector3f() : pes().sub(pes0);
    }

    // The word at his mouth: it is born, opens in front of him, hangs and comes apart. e its size, y how high, dura how long, x aside
    void paira(float q, float e, float y, float dura, float x) {
        if (q < 0 || q > dura + .4f + .09f * palavra.n()) {
            return;
        }
        Vector3f anda = andou();
        // through his own eyes it stands farther and higher, off the aim
        float longe = olhos() ? 1.9f : 0, sobe = olhos() ? mega ? .1f : .55f : 0, u = t - dita;
        palavra.desenha(this, t, i -> {
            float c = i - (palavra.n() - 1) / 2f, k = eo(q / .30f, 3), s = FreezaPecas.ha(i + 2.2);
            return new Letra(rumo.em(-c * e * k + x, y + sobe + .10f * k + .05f * sin(i * 2.3) + .012f * sin(t * 53 + i * 2) * exp(-q * 4), .55f + longe + 1.15f * k + .1f * i * k).add(anda),
                    InumakiPecas.quat(rumo.vai(.10f * c, .03f, -1), rumo.y()), e * (.35f + .65f * eo((q - .012f * i) / .13f, 3)) * (1 + .06f * s), su((q - dura - .09f * i) / .4f), corta, .2f + 1.1f * exp(-u * 9));
        });
    }

    // Loud, through the megaphone: a voice the size of a street.
    void berra(float vel, float dura, float passo) {
        on.fala(r, t, rumo.em(0, 1.45, .9), rumo.z(), 22, .35f, 7.4f, t, new Jeito(n(9), vel, dura, passo, .10f, .075f, .42f, 1, .03f, pal));
        Tinta.treme(mundo(rumo.em(0, 1.45, 1)), .08, 5);
    }

    // What the megaphone does to the place while the word leaves it.
    void berrando(float q) {
        ilumina(rumo.em(0, 1.4, mx(1.2f, 9, cl(q / .2f, 0, 1))), .55f * exp(-q * 2.2f), 7);
        if (q < .35f) {
            dobra(rumo.em(0, 1.5, mx(1, 14, q / .35f)), mx(1, 6.5f, q / .35f), .8f * (1 - q / .35f), 2, .8f);
        }
    }

    static LivingEntity vivo(int id) {
        return AtoSasuke.vivo(id);
    }

    Vector3f onde(Entity e) {
        return rel(e.getPosition(UltCena.parcial()));
    }

    // The act's own end, without the cough.
    abstract float acaba();

    @Override
    float fim() {
        return Math.max(acaba(), tosse < 0 ? 0 : tosse + 3.4f);
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        if (tosse >= 0) {
            while (cuspiu < 3 && t >= tosse + CUSPES[cuspiu]) {
                cuspiu++;
                Vector3f d = new Vector3f(), b = boca(d);
                float piso = chao(b.x, b.z, b.y - 1.5f, 3);
                for (int i = gotas() / 3; i > 0; i--) {
                    Vector3f v = cone(r, d, .5).mul(.7f + 2.2f * r.f()).add(0, .5f * r.f(), 0);
                    gotas.uma(t, b, v, t + .06f * r.f(), 2.2f + r.f(), .022f + .03f * r.f(), piso);
                }
            }
        }
    }

    // A way within this angle of d.
    static Vector3f cone(UltGl.Sorte r, Vector3f d, double abre) {
        double a = r.d() * 2 * Math.PI, c = 1 - r.d() * (1 - Math.cos(abre)), s = Math.sqrt(1 - c * c);
        Vector3f z = new Vector3f(d).normalize(), x = new Vector3f(.13f, 1, .21f).cross(z).normalize(), y = new Vector3f(z).cross(x);
        return z.mul((float) c).add(x.mul((float) (s * Math.cos(a)))).add(y.mul((float) (s * Math.sin(a))));
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(gotas.l);
    }

    @Override
    void frente() {
        if (quanto > .01f && !olhos()) {
            Olhos.querCorpo(dono);
            selo.desenha(this, Olhos.rosto(this, dono), abre, brilho, quanto, pal);
        }
    }

    @Override
    void livra() {
        super.livra();
        selo.livra();
        if (palavra != null) {
            palavra.livra();
        }
    }

    static AtoInumaki novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, double agora) {
        boolean mega = b > .5f;
        return switch (golpe) {
            case InumakiNet.PARE -> new AtoPare(dono, pos, dir, mega, agora);
            case InumakiNet.ESMAGUE -> new AtoEsmague(dono, pos, dir, mega, agora);
            case InumakiNet.DURMA -> new AtoDurma(dono, pos, dir, mega, agora);
            case InumakiNet.LONGE -> new AtoLonge(dono, pos, dir, b / 20, agora);
            case InumakiNet.EXPLODA -> new AtoExploda(dono, pos, dir, mega, agora);
            case InumakiNet.MEGA -> new AtoMegafone(dono, pos, dir, agora);
            default -> null;
        };
    }
}
