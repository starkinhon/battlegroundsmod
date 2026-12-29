// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.List;

import com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.Chave;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// One Gear 5 move going on, as its page of the approved preview (forja/luffy-g5-kit golpes/*.js): the clock, his puppet, the
// target's, and the pieces. The frame of the scene is his feet when he pressed the key, +z the way he aimed, +x his left.
abstract class G5Golpe {
    final int dono, alvo;
    Vec3 ancora;
    // the turn of the scene in the world (our +z is where he aimed)
    double yaw;
    // where he aimed, in the scene
    final V3 mira;
    final double ini, nasc;
    final G5Pecas P = new G5Pecas();
    final G5Boneco luffy = new G5Boneco(), inim = new G5Boneco();
    // how much of the target is ours this frame: 0 nothing, 1 where it is and how squashed, 2 its arms and legs too
    int inimQuanto;
    // ... 3: not drawn at all
    static final int SUMIU = 3;
    // he is not drawn this frame (inside a cloud); the target is flat on the ground, facing up
    boolean sumido, deitado;
    // only the shape of him shows: nothing white of his is drawn
    boolean sombra;
    // what the big scene already drew this frame (AtoGigante): 0 nothing, 1 the solid pieces, 2 all of them
    int pintado;
    // seconds of the page, this frame and the last
    double t, antes;
    // the page's time he walked away or was cut, or -1
    double saiu = -1, corta = -1;
    // the colour and place of the light the blow throws on the pieces
    final V3 luz = new V3();
    float luzF, luzAlc = 4, luzBr = .6f;
    float[] luzCor = {1, .42f, .16f};
    private Vec3 ondeAlvo;
    private double altura = 1.8;

    G5Golpe(int dono, int alvo, Vec3 pes, Vec3 dir, double ini, double now) {
        this.dono = dono;
        this.alvo = alvo;
        this.ini = ini;
        ancora = pes;
        nasc = now;
        t = ini;
        antes = ini - .01;
        yaw = Math.atan2(dir.x, dir.z);
        mira = V3.of(dir).giraY(-yaw);
        Entity e = entidade(alvo);
        ondeAlvo = e == null ? pes.add(dir.scale(12)) : e.position();
    }

    // ---------- what each one says ----------

    // where the scene is this frame, for a move that carries it along; before anything is measured from it
    void arruma(double t) {
    }

    abstract void quadro(double t);

    // the numbers of the pass its pieces are drawn with, for a scene with a light of its own
    void ajusta(UltGl.Vals u) {
    }

    // his own view, for a move that turns it (every frame, before the camera)
    void vista(net.minecraft.client.player.LocalPlayer eu, double t, float partial) {
    }

    // from how far the pieces still show
    double longe() {
        return 200;
    }

    abstract double fim();

    // from when he can walk again (the page's time)
    abstract double livre();

    // in first person: how near his own eyes the pieces start to thin out (blocks)
    float perto() {
        return 1.6f;
    }

    abstract void camera(Lente c, double t);

    // does his haki still leak: not when the air is going out of him
    boolean haki() {
        return true;
    }

    void marca(int qual, float n, double t, V3 p, V3 dir) {
    }

    void rastro(int i, V3 p, V3 dir) {
    }

    // Whose body is ours this frame besides his, and how much of it (as inimQuanto).
    G5Boneco corpo(int id) {
        return id == alvo ? inim : null;
    }

    int quanto(int id) {
        return id == alvo ? inimQuanto : 0;
    }

    // How much of its own colours it has left (burnt).
    float queimado(int id) {
        return 1;
    }

    // Somebody this move is after.
    boolean persegue(int id) {
        return id == alvo;
    }

    // Where he is on a tick since the key, for a move that carries him: his own client flies him there. null = he stays.
    V3 leva(double tk) {
        return null;
    }

    // The Conqueror's haki bursts only while a move is on him.
    boolean ativo() {
        return corta < 0 && t < livre() + .3;
    }

    // ---------- the clock ----------

    // ticks since the key -> the page's time
    double em(double ticks) {
        return ini + ticks / 20;
    }

    // this is the frame it goes past q
    boolean passou(double q) {
        return antes < q && t >= q;
    }

    static double tk(double t, double ini) {
        return (t - ini) * 20;
    }

    double tk(double t) {
        return (t - ini) * 20;
    }

    // ---------- places ----------

    V3 dentro(Vec3 p) {
        return v(p.x - ancora.x, p.y - ancora.y, p.z - ancora.z).giraY(-yaw);
    }

    V3 vira(Vec3 d) {
        return V3.of(d).giraY(-yaw);
    }

    Vec3 fora(V3 p) {
        V3 q = p.clone().giraY(yaw);
        return ancora.add(q.x, q.y, q.z);
    }

    static Entity entidade(int id) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null || id < 0 ? null : level.getEntity(id);
    }

    // the target's feet
    V3 alvoPes() {
        Entity e = entidade(alvo);
        if (e != null) {
            ondeAlvo = e.getPosition(G5Cena.parcial);
            altura = e.getBbHeight();
        }
        return dentro(ondeAlvo);
    }

    double alvoAlto() {
        return altura;
    }

    boolean temAlvo() {
        return entidade(alvo) != null;
    }

    private final BlockPos.MutableBlockPos onde = new BlockPos.MutableBlockPos();

    boolean duro(double x, double y, double z) {
        ClientLevel level = Minecraft.getInstance().level;
        Vec3 w = fora(v(x, y, z));
        onde.set(w.x, w.y, w.z);
        BlockState s = level.getBlockState(onde);
        return !s.isAir() && !s.getCollisionShape(level, onde).isEmpty();
    }

    // the ground under a point (its own height when there is none near)
    double chao(double x, double y, double z) {
        for (double q = y + 1.5; q > y - 14; q--) {
            if (duro(x, q, z)) {
                return Math.floor(q + ancora.y) + 1 - ancora.y;
            }
        }
        return y;
    }

    // ---------- the puppets ----------

    // a spring that dies: added to a size
    double mola(double a, double f, double w, double d) {
        return t > a ? f * Math.sin((t - a) * w) * Math.exp(-(t - a) * d) : 0;
    }

    static final List<Chave> DOR = G5Boneco.fill(G5Boneco.parado(0),
            new Tomba(1.6).hip(0, 11, 0).lean(32).ra(30, 8).la(-30, 8).hp(26).fr(-2.4, 2, 5).fl(2.4, 3, 4).ease(G5Boneco.OUT),
            G5Boneco.K(9).hip(0, 11.6, 0).fr(-2.4, .8, -2).fl(2.4, 1.6, -.6).lean(14).ra(34, -40).la(-34, -40).hp(6), G5Boneco.parado(24));
    // thrown: folded by the blow, on his back in the air, down flat
    static final List<Chave> VOA = G5Boneco.fill(G5Boneco.parado(0).ra(-24, 30).la(24, 30).hp(-28),
            new Tomba(1.4).hip(0, 11, 0).lean(30).ra(20, 10).la(-20, 10).hp(26).fr(-2.4, 2, 6).fl(2.4, 3, 6).ease(G5Boneco.OUT),
            new Tomba(12).hip(0, 8, 0).lean(-50).ra(50, 60).la(-40, 70).hp(-30).fr(-3, 7, 8).fl(3, 5, 9),
            new Tomba(26).hip(0, 3, 0).lean(-78).ra(76, 20).la(-84, 14).hp(-50).fr(-3, 3, 11).fl(3, 2, 11.4),
            new Tomba(33).hip(0, 2.3, 0).lean(-86).ra(84, 6).la(-84, 6).hp(-66).fr(-3, 2, 11.6).fl(3, 2, 11.6).ease(G5Boneco.IN), new Tomba(999).ease(G5Boneco.LINEAR));

    // a key that keeps every turn of the one before
    static final class Tomba extends Chave {
        Tomba(double t) {
            super(t);
        }
    }

    // The target thrown by the blow q seconds ago, wherever the game is flying it: only its body is ours. "de" = where it
    // was hit from.
    void voa(double q, V3 de, double aperta) {
        V3 a = alvoPes();
        inim.pose(VOA, Math.min(q * 20, 30));
        inim.poe(a.x, a.y, a.z, Math.atan2(de.x - a.x, de.z - a.z));
        inim.amassa(aperta);
        // on its feet again once the game has it on the ground for a while
        inimQuanto = q < 1.6 ? 2 : 0;
    }

    // held where it is, facing "de"
    void preso(V3 p, V3 de, List<Chave> pose, double tq) {
        inim.pose(pose, tq);
        inim.poe(p.x, p.y, p.z, Math.atan2(de.x - p.x, de.z - p.z));
        inimQuanto = 2;
    }

    // only squashed and stretched, the rest is the game's
    void espreme(double s) {
        V3 a = alvoPes();
        inim.amassa(s);
        inim.pos.copy(a);
        inimQuanto = 1;
    }

    // ---------- what every blow has ----------

    // the seed of the bolts of this twentieth of a second
    Sorte sorte(int k) {
        return new Sorte((int) Math.floor(t * 20) * 977 + k);
    }

    // how bright a bolt is inside its twentieth of a second
    double pisca() {
        return 1 - (t * 20 % 1) * .5;
    }

    void treme(double q, V3 p, double forca) {
        if (passou(q)) {
            G5Cena.treme(fora(p), forca);
        }
    }

    static double queda(double t, double de, double k, double sobe) {
        return t > de ? Math.exp(-(t - de) * k) * su((t - de) / sobe) : 0;
    }

    static double entre(double a, double b, double t, double de, double ate) {
        return mx(a, b, cl((t - de) / (ate - de)));
    }

    static double solta(double q, double dur) {
        return eo(q / dur);
    }
}
