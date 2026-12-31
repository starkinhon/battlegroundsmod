// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// One ult being shown: the approved preview's page of that attack (forja/ults-camera/site/golpes), with its formulas as they
// are and its times taken from what the server sends instead of a fixed script. Seconds everywhere; the key was pressed at INI.
abstract class UltAto {
    static final float INI = .6f;

    final int dono;
    // Everything is measured from here: the middle of the attack on whole blocks, so numbers stay small far from the origin.
    Vec3 ancora;
    final Vals v = new Vals();
    // Sky and world shader, volume shader, and this frame's volume.
    final String nome;
    // The scene shader when it is not its own (Gojo's Blue and Red share one).
    String cena;
    boolean volLiga;
    int passos = 60;
    // Its volume at one over this of the screen, when that is coarser than what everybody gets.
    int parte;
    // A second volume of this attack, with numbers of its own over v (null = none).
    String vol2;
    boolean vol2Liga;
    int passos2 = 60;
    final Vals v2 = new Vals();
    float bloom = .3f, ganhoVol = 1;
    // only what is brighter than white leaks light; a strong color alone does not (the page's brilhoSo)
    boolean brilhoSo;
    // It writes depth over the game's (a rock, ash): the picture's depth has to go back to the game.
    boolean solidas;
    float foco;
    // its sky already lost to another one: it never paints it again, only its pieces are left
    boolean fora;
    // how dark its sky has got so far: two skies only meet once both are there
    float pico, escuro;

    private double nasceu;
    float t, th = -1, tc, corta = 1, cc = 1;
    private double cortado = -1;
    double cameraSolta = -1;
    float noite;

    UltAto(String nome, int dono, Vec3 onde, double agora) {
        this.nome = nome;
        cena = nome;
        this.dono = dono;
        ancora = new Vec3(Math.floor(onde.x), Math.floor(onde.y + .01), Math.floor(onde.z));
        nasceu = agora - INI;
        v.set("uBola", 0, 18, 0).set("uBr", 1).set("uAlc", 30).set("uOnda", -1).set("uR", 15).set("uBuraco", -1).set("uEsc", .8f).set("uRaso", -999)
                .set("uEixo", 0, 0, 1).set("uFog", 74, 122).set("uFogD", .72f, .84f, .98f).set("uDes", .4f).set("uAlc2", 20).set("uSombD", 0, -1, 0)
                .set("uFrente", -1).set("uSomb", 0, 0, 0, 1).set("uAp", 1);
    }

    // ---------- time ----------

    void tempo(double agora) {
        t = (float) (agora - nasceu);
        th = cortado < 0 ? -1 : (float) (agora - cortado);
        tc = cortado < 0 ? t : Math.min(t, (float) (cortado - nasceu));
        corta = th < 0 ? 1 : 1 - su(th / .45f);
        cc = th < 0 ? 1 : 1 - su(th / 1.3f);
    }

    // Once a frame, right before it is drawn: what adds up its own steps counts them here.
    void passa(double agora) {
    }

    // The server's moment is here: what comes next is counted from it, however late the packet was.
    void acerta(double agora, float quando) {
        nasceu = agora - quando;
    }

    // The server said where it really is (before anything was placed by it).
    void muda(Vec3 onde) {
        ancora = new Vec3(Math.floor(onde.x), Math.floor(onde.y + .01), Math.floor(onde.z));
        UltCena.refaz(this);
    }

    void corta(double agora) {
        if (cortado < 0) {
            cortado = agora;
        }
    }

    boolean cortado() {
        return cortado >= 0;
    }

    // ---------- what each attack says ----------

    // Works out this frame (uniforms, what is on).
    abstract void quadro(double agora);

    // The end, in seconds of this attack's own time.
    abstract float fim();

    boolean acabou() {
        return cortado >= 0 ? th > 1.6f : t > fim();
    }

    // What of its sky goes by numbers of its own, weighed like the rest (UltCena.PESAM).
    void pesa(float w) {
    }

    // It sets its own clock for the shaders (the world that stops under Pain).
    boolean relogioProprio() {
        return false;
    }

    // Its scene is the whole world while it stands: nobody else's sky is shared with it or takes over from it.
    boolean manda() {
        return false;
    }

    // Its scene stands even in an expansion's own space, where the world is not drawn.
    boolean noVazio() {
        return false;
    }

    // After the camera, the light of the place and the heights are in v: the last word on this frame's numbers.
    void depois(Vec3 cam) {
    }

    // Draws into the finished world itself, before it is repainted (the ground that moves). True = it did.
    boolean terra() {
        return false;
    }

    // Blocks of its own in the finished world, before it is repainted. True = it drew.
    boolean blocos(Vec3 cam) {
        return false;
    }

    // The finished picture keeps the world's own brightness (a soul never touches the sky): only what the act adds glows and is
    // held back.
    boolean mundoFica() {
        return false;
    }

    // It leaves an arena's own living sky in place (ArenaSky).
    boolean deixaCeu() {
        return false;
    }

    // Its sky is still a sight after its dark is gone (clouds torn open): it keeps its side to the end.
    boolean ceuFica() {
        return false;
    }

    // Small things that fly all over a fight, no sky of their own: they are drawn whole one after the other, the farthest
    // first, so whatever is nearer to the eye always covers what is behind it, and two of them light the world together.
    boolean camada() {
        return false;
    }

    // It takes its place in the line of the small ones by distance, though it has a sky of its own.
    boolean naFila() {
        return camada();
    }

    // The ball uVS holds all of its volume: only the piece of the screen it shows on is worked out.
    boolean bolaCerta() {
        return naFila();
    }

    // A small one that lasts (Byakuya's storm): it isn't the first to go when there are too many.
    boolean dura() {
        return false;
    }

    // It still goes on but touches nothing of the world now: only its pieces are drawn, straight on the game's picture.
    boolean quieto() {
        return false;
    }

    // Several small volumes of the same shader, each with its own numbers and its own ball uVS (null = just the one).
    java.util.List<Vals> muitos() {
        return null;
    }

    // Both lights of the scene are its own.
    boolean duasLuzes() {
        return false;
    }

    // How much it counts against another attack for the sky (1 = as any).
    float vale() {
        return 1;
    }

    // Its solid and glowing pieces.
    void malhas() {
    }

    // Pieces that go over the volumes.
    void frente() {
    }

    // Between everyone's meshes and everyone's smoke.
    void meio() {
    }

    // The numbers its volume is drawn with, over v (an act drawn in the preview's own space turns the camera here).
    Vals doVolume(Vals own) {
        return own;
    }

    void livra() {
    }

    // Its camera goes round them and they may walk again by now: walking brings it back.
    boolean livre() {
        return false;
    }

    // Is this pose part of the same attack?
    abstract boolean minha(String skill);

    // The pose ended before its time or by itself: each one knows whether it means the attack was cut.
    void poseCortou(double agora) {
    }

    // The skill or stream whose old effects this one takes the place of.
    abstract boolean cobre(String skill);

    // The light camera of the approved previews (nivel 0 to 1), as it would be on the page: distance 4, side .95, height .15,
    // fov 70 are the ones of always.
    abstract void camera(Lente c, float nivel);

    // Its camera is somebody else's business (G5Cena).
    boolean semCamera() {
        return false;
    }

    static final class Lente {
        float d = 4, lado = .95f, alto = .15f, sobe, orb = .25f, fov = 70;
        // how far round its owner the camera has gone (radians, half a turn = facing them); the aim stays where it was
        float gira;
        // goes on top of his Gear's camera (GearCamera) instead of the further of the two winning
        boolean soma;
    }

    // Where it is happening, for who is far away.
    Vec3 centro() {
        return ancora;
    }

    // How much the whole scene shows: rises in half a second, dies at the end. It weighs over the picture, not over each light.
    float peso() {
        return su((t - INI + .1f) / .4f) * (cortado >= 0 ? 1 - su((th - 1.1f) / .5f) : 1 - su((t - fim() + .6f) / .6f));
    }

    // The server's round waves on the ground stay out: this scene has its own.
    boolean semAnel() {
        return false;
    }

    // ---------- the way it goes ----------

    // Forward on the ground (the preview's +z) and where it was used, from the anchor.
    float rx, rz = 1;
    Vector3f pe = new Vector3f();

    void rumo(double x, double z) {
        double l = Math.hypot(x, z);
        if (l > 1.0e-4) {
            rx = (float) (x / l);
            rz = (float) (z / l);
        }
        v.set("uRumo", rx, rz);
    }

    void rumoDe(Entity e) {
        float yaw = e == null ? 0 : (float) Math.toRadians(e.getYRot());
        rumo(-Math.sin(yaw), Math.cos(yaw));
    }

    // A point of the preview (x to the side, y up, z forward) in this place.
    Vector3f la(float x, float y, float z) {
        return new Vector3f(pe.x + x * rz + z * rx, pe.y + y, pe.z - x * rx + z * rz);
    }

    void poe(String nome, Vector3f p) {
        v.set(nome, p.x, p.y, p.z);
    }

    // Did the block really go? (With block damage off nothing opens, and nothing may glow as if it had.)
    boolean solido(Vector3f p) {
        net.minecraft.client.multiplayer.ClientLevel level = Minecraft.getInstance().level;
        net.minecraft.core.BlockPos b = net.minecraft.core.BlockPos.containing(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z);
        return level != null && level.isLoaded(b) && level.getBlockState(b).isSolidRender(level, b);
    }

    // ---------- small tools ----------

    Vector3f rel(Vec3 p) {
        return new Vector3f((float) (p.x - ancora.x), (float) (p.y - ancora.y), (float) (p.z - ancora.z));
    }

    Entity entidade() {
        return Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(dono);
    }

    // The owner's feet now, from the anchor.
    Vector3f pes() {
        Entity e = entidade();
        return e == null ? new Vector3f() : rel(e.getPosition(UltCena.parcial()));
    }

    void desenha(String shader, Mesh m, int copias, int modo, Vals own) {
        UltGl.mesh(shader, m, copias, modo, v, own);
    }

    static Matrix4f lugar(Vector3f p, float escala) {
        return new Matrix4f().translation(p).scale(escala);
    }

    static float cl(float x, float a, float b) {
        return Math.max(a, Math.min(b, x));
    }

    static float su(float x) {
        x = cl(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    // leaves and arrives without a jolt
    static float lento(float x) {
        x = cl(x, 0, 1);
        return x * x * x * (x * (x * 6 - 15) + 10);
    }

    static float eo(float x, float p) {
        return 1 - (float) Math.pow(1 - cl(x, 0, 1), p);
    }

    static float mx(float a, float b, float u) {
        return a + (b - a) * u;
    }

    static float exp(float x) {
        return (float) Math.exp(x);
    }

    // a jolt that starts at q = 0 and dies off
    static float tranco(float q, float morre) {
        return q > 0 ? su(q / .06f) * exp(-q * morre) : 0;
    }
}
