// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.AizenKit;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// What Aizen's attacks share (forja/aizen-remake): the one scene they are drawn in (cena_aizen), and the page's own space. Each
// piece keeps the numbers of the preview as they are, in the preview's blocks; a space says where that is in the world, which
// way it looks and how much bigger, and the camera is what gets turned round. So what shows here is what showed there.
abstract class AtoAizen extends UltAto {
    // The page's space laid on the world: o = its zero from the anchor, (rx, rz) = its z, s = blocks of the world to one of its own.
    final class Espaco {
        final Vector3f o = new Vector3f();
        float rx = AtoAizen.this.rx, rz = AtoAizen.this.rz, s = 1, sobe;
        // the height of the ground under it, in its own blocks
        float piso;
        private Vals vista = new Vals();

        Espaco em(Vector3f p, float rx, float rz, float s) {
            o.set(p);
            this.rx = rx;
            this.rz = rz;
            this.s = s;
            return this;
        }

        Matrix4f matriz() {
            Matrix4f m = new Matrix4f(rz, 0, -rx, 0, 0, 1, 0, 0, rx, 0, rz, 0, o.x, o.y, o.z, 1);
            return (sobe == 0 ? m : m.rotateX(-sobe)).scale(s);
        }

        // from the page to the anchor, and back
        Vector3f fora(float x, float y, float z) {
            return matriz().transformPosition(new Vector3f(x, y, z));
        }

        Vector3f fora(Vector3f p) {
            return fora(p.x, p.y, p.z);
        }

        Vector3f dentro(Vector3f p) {
            return matriz().invert().transformPosition(new Vector3f(p));
        }

        Vector3f dir(Vector3f d) {
            return matriz().transformDirection(new Vector3f(d)).normalize();
        }

        Vector3f dirDentro(Vector3f d) {
            return matriz().invert().transformDirection(new Vector3f(d)).normalize();
        }

        // Is the camera further than this from its zero (blocks)?
        boolean longe(float d) {
            float[] c = vista.all("uCam");
            return c != null && Math.sqrt(c[0] * c[0] + c[1] * c[1] + c[2] * c[2]) * s > d;
        }

        // the camera as this space sees it, worked out once the frame's own is known
        private void olha() {
            Matrix4f m = matriz(), view = new Matrix4f().set(v.all("viewMatrix")).mul(m);
            float[] c = v.all("uCam");
            Vector3f cam = new Matrix4f(m).invert().transformPosition(new Vector3f(c[0], c[1], c[2]));
            vista = new Vals().mat("viewMatrix", view).mat("uIV", new Matrix4f(view).invert()).set("projectionMatrix", v.all("projectionMatrix")).set("uCam", cam.x, cam.y, cam.z)
                    .set("uPiso", piso);
        }
    }

    // One piece of the page: drawn while ve, in the order of the page (renderOrder).
    static final class Peca {
        final String shader;
        final Mesh m;
        int copias, modo;
        final int ordem;
        Espaco e;
        final Vals u = new Vals();
        boolean ve;
        // its mesh stays for the next time (the dragon)
        boolean fica;
        // drawn over the smoke too (the wings their own eyes see through)
        boolean fim;

        private Peca(String shader, Mesh m, int copias, int modo, int ordem, Espaco e) {
            this.shader = shader;
            this.m = m;
            this.copias = copias;
            this.modo = modo;
            this.ordem = ordem;
            this.e = e;
        }
    }

    // where he stood and where he looked; the volume's space
    final Espaco casa = new Espaco();
    private final List<Espaco> espacos = new ArrayList<>(List.of(casa));
    Espaco fumaca = casa;
    final Vals vol = new Vals();
    private final List<Peca> pecas = new ArrayList<>();
    Torra torra;
    private double antes = -1;
    // seconds since the last frame drawn (tempo may run more than once a frame: the camera asks for it too)
    float dt;

    // ini: the second of the page this moment is
    AtoAizen(String nome, int dono, Vec3 onde, double agora, float ini) {
        super(nome, dono, onde, agora);
        cena = "aizen";
        acerta(agora, ini);
        rumoDe(entidade());
        pe = rel(onde);
        casa.em(pe, rx, rz, 1);
        v.set("uTinge", 1).set("uCorL", .56f, .22f, 1).set("uAmb", .15f, .225f, .46f).set("uFogE", .135f, .17f, .36f).set("uDes", .4f).set("uOndaC", .6f, .3f, 1).set("uAlc2", 1).set("uCeuT", 0);
        bloom = .22f;
    }

    Espaco espaco() {
        Espaco e = new Espaco();
        espacos.add(e);
        return e;
    }

    Peca bota(String shader, Mesh m, int copias, int modo, int ordem, Espaco e) {
        Peca p = new Peca(shader, m, copias, modo, ordem, e);
        int i = pecas.size();
        while (i > 0 && pecas.get(i - 1).ordem > ordem) {
            i--;
        }
        pecas.add(i, p);
        return p;
    }

    void tira(Peca p) {
        if (p != null && pecas.remove(p) && !p.fica) {
            p.m.free();
        }
    }

    // The scene's light where a point of the page is, with the page's own reach.
    void luz(Espaco e, Vector3f p, float raio, float alc, float forca) {
        Vector3f q = e.fora(p);
        v.set("uBola", q.x, q.y, q.z).set("uBr", raio * e.s).set("uAlc", alc * e.s).set("uLuz", forca);
    }

    void luz2(Espaco e, Vector3f p, float alc, float forca) {
        Vector3f q = e.fora(p);
        v.set("uBola2", q.x, q.y, q.z).set("uAlc2", alc * e.s).set("uLuz2", forca);
    }

    // The smoke this frame: the ball it lives in, in the page's blocks.
    void fumo(Espaco e, Vector3f c, float r, int passos) {
        volLiga = true;
        fumaca = e;
        this.passos = passos;
        vol.set("uVS", c.x, c.y, c.z, r);
    }

    @Override
    void passa(double agora) {
        dt = antes < 0 ? 0 : (float) Math.max(0, Math.min(.1, agora - antes));
        antes = agora;
        volLiga = false;
        if (voo != null) {
            voo.anda(ancora, t, dt);
        }
    }

    // From far the smoke covers them like anything else; up close it is the flame in his hand they would hide.
    @Override
    void meio() {
        porFim(true);
    }

    @Override
    void frente() {
        porFim(false);
    }

    private void porFim(boolean longe) {
        for (Peca p : pecas) {
            if (p.ve && p.fim && longe == p.e.longe(8)) {
                desenha(p.shader, p.m, p.copias, p.modo, new Vals().junta(p.e.vista).junta(p.u));
            }
        }
    }

    static boolean olhos(Entity e) {
        Minecraft mc = Minecraft.getInstance();
        return e != null && mc.getCameraEntity() == e && mc.options.getCameraType() == CameraType.FIRST_PERSON;
    }

    @Override
    void malhas() {
        for (Espaco e : espacos) {
            e.olha();
        }
        for (Peca p : pecas) {
            if (p.ve && !p.fim) {
                solidas |= p.modo != UltGl.SOMA && p.modo != UltGl.ALFA;
                desenha(p.shader, p.m, p.copias, p.modo, new Vals().junta(p.e.vista).junta(p.u));
            }
        }
    }

    @Override
    Vals doVolume(Vals own) {
        return own.junta(fumaca.vista).junta(vol);
    }

    @Override
    float peso() {
        return cortado() ? 1 - su((th - 1.1f) / .5f) : 1 - su((t - fim() + .5f) / .5f);
    }

    @Override
    boolean bolaCerta() {
        return true;
    }

    // Is the one looking this person, from inside their own eyes?
    boolean primeiraPessoa() {
        Minecraft mc = Minecraft.getInstance();
        return mc.getCameraEntity() != null && mc.getCameraEntity().getId() == dono && mc.options.getCameraType().isFirstPerson();
    }

    Vec3 mundo(Vector3f p) {
        return ancora.add(p.x, p.y, p.z);
    }

    // ---------- what the server says and the world answers ----------

    // Its own hand while it holds something: a block ahead of the eyes, on the right (the page's hand).
    Vector3f mao() {
        Entity e = entidade();
        if (e == null) {
            return casa.fora(-.32f, 1.42f, 1);
        }
        Vec3 olha = e.getViewVector(UltCena.parcial()), lado = olha.cross(new Vec3(0, 1, 0));
        lado = lado.lengthSqr() < 1.0e-6 ? new Vec3(-rz, 0, rx) : lado.normalize();
        return rel(e.getEyePosition(UltCena.parcial()).add(olha).add(lado.scale(.32)).add(0, -.2, 0));
    }

    // The ground under a point (from the anchor), or NaN when there is none within seven blocks.
    float chao(Vector3f p) {
        double y = AizenKit.chao(mundo(p));
        return Double.isNaN(y) ? Float.NaN : (float) (y - ancora.y);
    }

    // The page laid so that its ground point (0, 0, zb) is c, looking along (x, z).
    void poeEm(Espaco e, Vector3f c, double x, double z, float zb, float s) {
        double l = Math.hypot(x, z);
        float fx = l < 1.0e-4 ? rx : (float) (x / l), fz = l < 1.0e-4 ? rz : (float) (z / l);
        e.em(new Vector3f(c.x - fx * zb * s, c.y, c.z - fz * zb * s), fx, fz, s);
    }

    // The ground burned round c, r wide so far.
    void queima(Vector3f c, float r, float viva, float fuligem) {
        if (torra == null) {
            torra = new Torra(ancora, c, c.y);
        }
        if (r > 0) {
            torra.roda(c, r);
        }
        torra.poe(this, c, viva, fuligem, 1);
    }

    // ---------- blocks that fly ----------

    private Voo voo;
    private UltGl.Sorte dado;
    private Espaco vooDe;
    private float vooIni, vooFim, vooChance;
    private int vooMax;

    // From de to ate (its own time) the blocks the world loses are thrown, one in so many, as voa says.
    void voam(int semente, float peso, int max, float chance, Espaco e, float de, float ate) {
        voo = new Voo(semente, peso);
        dado = new UltGl.Sorte(semente + 1);
        vooDe = e;
        vooIni = de;
        vooFim = ate;
        vooChance = chance;
        vooMax = Reiatsu.leve() ? max / 2 : max;
    }

    // How a block that was at p goes, on the page; null = it does not.
    Vector3f voa(Vector3f p, UltGl.Sorte r) {
        return null;
    }

    float pedaco(UltGl.Sorte r) {
        return r.f() < .45f ? 1 : .35f + .45f * r.f();
    }

    // A block of the world went away (UltCena.bloco).
    void bloco(BlockPos p, BlockState era) {
        if (voo == null || cortado() || t < vooIni || t > vooFim || voo.quantas() >= vooMax || !era.canOcclude() || dado.f() > vooChance) {
            return;
        }
        Vector3f q = rel(Vec3.atCenterOf(p)), v = voa(vooDe.dentro(q), dado);
        if (v != null) {
            voo.poe(ancora, era, q, vooDe.matriz().transformDirection(v), t + .03f * dado.f(), pedaco(dado));
        }
    }

    @Override
    boolean blocos(Vec3 cam) {
        if (voo == null || voo.quantas() == 0) {
            return false;
        }
        voo.desenha(ancora, cam, t);
        return true;
    }

    @Override
    void livra() {
        for (Peca p : pecas) {
            if (!p.fica) {
                p.m.free();
            }
        }
        if (torra != null) {
            torra.livra();
        }
    }

    // sums a speed over the way, once, in steps of a sixtieth (the page's P.acumula)
    static final class Soma {
        private final float[] a;

        Soma(java.util.function.DoubleUnaryOperator f, double fim) {
            int n = (int) Math.floor((fim + 1 / 60.0) * 60) + 1;
            a = new float[n];
            double s = 0;
            for (int i = 1; i < n; i++) {
                s += f.applyAsDouble((i - .5) / 60) / 60;
                a[i] = (float) s;
            }
        }

        float em(float t) {
            float x = cl(t * 60, 0, a.length - 1.001f);
            int i = (int) x;
            return a[i] + (a[i + 1] - a[i]) * (x - i);
        }
    }
}
