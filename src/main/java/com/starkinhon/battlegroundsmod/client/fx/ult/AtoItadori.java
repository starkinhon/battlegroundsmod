// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.fx.BloodFx;
import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Luzes;
import com.starkinhon.battlegroundsmod.client.fx.ult.ItadoriPecas.Quadros;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Saias;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Torroes;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriNet;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Itadori (forja/itadori-remake/site/golpes, approved whole 2026-12-31). As every soul's: the sky is never
// touched, and the server says each moment (ItadoriNet).
abstract class AtoItadori extends AtoGoku {
    // a pixel of a player's model
    private static final float PX = .9375f / 16;
    static final float[] AZUL = {.22f, .52f, 1}, VERMELHO = {1, .10f, .14f}, CARNE = {.9f, .25f, .2f}, PALIDO = {.55f, .72f, 1};
    static final Vector3f NADA = new Vector3f();

    final UltGl.Sorte r;
    final Quadros quadros = new Quadros();
    final Saias saias = new Saias("it_saia");
    final Torroes torroes;
    private final List<Luzes> luzes = new ArrayList<>();
    // through his own eyes
    boolean olhos;
    private float brilha;
    // were its lights drawn in this frame?
    private boolean aceso;

    AtoItadori(int golpe, int dono, Vec3 pos, Vec3 dir, int semente, float sobe, double agora, float... cor) {
        super(golpe, dono, pos, dir, agora);
        r = new UltGl.Sorte(semente);
        bloom = .26f;
        brilhoSo = true;
        cor(cor);
        torroes = new Torroes("it_torrao", sobe);
        lote(torroes.l);
        pisa();
        v.set("uTinge", 0);
    }

    // The dust and the torn ground take after the ground of the place.
    private void pisa() {
        ClientLevel level = Minecraft.getInstance().level;
        float[] c = {.44f, .435f, .43f};
        for (int i = 0; level != null && i < 4; i++) {
            BlockPos b = BlockPos.containing(ancora.x + pe.x, ancora.y + pe.y - .4 - i, ancora.z + pe.z);
            var chao = level.getBlockState(b).getMapColor(level, b);
            // what flies out from under the grass is earth
            int cor = level.getBlockState(b).isAir() ? 0 : chao == MapColor.GRASS || chao == MapColor.PLANT ? MapColor.DIRT.col : chao.col;
            if (cor != 0) {
                for (int k = 0; k < 3; k++) {
                    c[k] = .55f * c[k] + .45f * (cor >> 16 - 8 * k & 255) / 255f;
                }
                break;
            }
        }
        v.set("uTe", c[0] * .68f, c[1] * .68f, c[2] * .70f).set("uTc", Math.min(.95f, c[0] * 1.5f), Math.min(.95f, c[1] * 1.5f), Math.min(.95f, c[2] * 1.5f));
    }

    Luzes luzes(int pal, float fogo) {
        return guardada(new Luzes(pal, fogo, luzes.size() + 1));
    }

    // put in their place again every frame
    Luzes vivas(int pal, float fogo, int seg) {
        return guardada(new Luzes(pal, fogo, luzes.size() + 1, seg, true));
    }

    private Luzes guardada(Luzes l) {
        lote(l.l);
        luzes.add(l);
        return l;
    }

    // The page's x (to the left), y, z (the way he faces).
    Vector3f gira(double x, double y, double z) {
        return GokuPecas.vira(x, y, z, rx, rz);
    }

    Vector3f perto(Vector3f p, double x, double y, double z) {
        return gira(x, y, z).add(p);
    }

    Vector3f noChao(Vector3f p) {
        return new Vector3f(p.x, chao(p.x, p.z, p.y, 2), p.z);
    }

    Entity quem(int id) {
        return Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
    }

    // The feet of somebody, or this when they are gone.
    Vector3f pesDe(int id, Vector3f senao) {
        Entity e = quem(id);
        return e == null ? senao : rel(e.getPosition(UltCena.parcial()));
    }

    // His hand where the model really has it, that many pixels down the arm. null = his body is not drawn
    Vector3f mao(boolean direita, float desce) {
        Matrix4f m = entidade() instanceof LivingEntity e && !olhos ? HandTrack.held(e, direita, UltCena.parcial()) : null;
        return m == null ? null : m.transformPosition(new Vector3f((direita ? -1 : 1) * PX, -desce * PX, 0)).add(pes());
    }

    // A place in front of his own eyes: to the right, up, ahead.
    Vector3f diante(float direita, float sobe, float longe) {
        Camera c = Minecraft.getInstance().gameRenderer.getMainCamera();
        return new Vector3f(v.all("uCam")).add(new Vector3f(c.getLeftVector()).mul(-direita)).add(new Vector3f(c.getUpVector()).mul(sobe)).add(new Vector3f(c.getLookVector()).mul(longe));
    }

    // The way of a blow, flat.
    void rumoDo(Vec3 dir) {
        if (dir.horizontalDistanceSqr() > 1.0e-6) {
            rumo(dir.x, dir.z);
        }
    }

    // The mod's blood out of p: d which way, f blocks a second, tam how big the drops, abre how far apart.
    void sangra(Vector3f p, Vector3f d, int quantas, float f, float tam, float abre, float cor) {
        BloodFx.splash(mundo(p), new Vec3(d.x, d.y, d.z), quantas, f, tam, abre, (int) cor);
    }

    // The page numbers: how strong at p, how far it goes.
    void clareia(Vector3f p, float forca, float alcance) {
        brilha = forca;
        luz(p, .3f, alcance, forca * .55f);
    }

    // q since the blow: the air ripples out of it.
    void dobra(Vector3f c, float raio, float forca, float q, float dura) {
        if (q > 0 && q < dura) {
            Tinta.dobra(mundo(c), raio, forca * (1 - q / dura), 2, eo(q / dura, 2) * .95);
        }
    }

    void treme(Vector3f c, float forca) {
        double d = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(mundo(c));
        float k = forca * (float) Math.max(0, 1 - d / 40);
        if (k > .01f) {
            ScreenShake.start(k, Math.max(3, Math.round(forca / 1.4f * 20)));
        }
    }

    // clods of dust all round, or in a fan of leque radians round the way he faces (tras: behind him)
    void leva(int quantos, Vector3f c, float quando, float raio, float forca, float vy, float dura, float tam, float leque, boolean tras) {
        torroes.leva(r, t, n(quantos), c, quando, .05f, raio, forca, vy, dura, tam, leque, (float) Math.atan2(rx, rz) + (tras ? (float) Math.PI : 0));
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        aceso = false;
        olhos = FxAnchor.firstPersonSelf(dono);
        volLiga = false;
        solidas = true;
    }

    // With hardly any light on the place only its pieces are drawn, which is far cheaper.
    @Override
    boolean quieto() {
        return brilha < .2f;
    }

    // What is on the ground, under every light.
    void piso() {
        saias.desenha(this, t);
    }

    @Override
    void meio() {
        aceso = true;
        for (Luzes l : luzes) {
            l.desenha(this, t);
        }
    }

    @Override
    void frente() {
        if (!aceso) {
            // in the line of the big scene nobody else asks for the lights
            meio();
        }
        piso();
        torroes.l.desenha(this, t);
    }

    @Override
    void livra() {
        super.livra();
        quadros.livra();
        saias.livra();
    }

    static AtoItadori novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case ItadoriNet.PUNHO -> new AtoPunho(dono, pos, dir, agora);
            case ItadoriNet.TEIA -> new AtoTeia(dono, pos, dir, (int) b, c > .5f, agora);
            case ItadoriNet.CORTE -> new AtoTesoura(dono, pos, dir, (int) b, agora);
            case ItadoriNet.CLIVAR -> new AtoClivar(dono, pos, dir, b / 20, agora);
            case ItadoriNet.SANGUE -> new AtoSangue(dono, pos, dir, agora);
            case ItadoriNet.ALMA -> new AtoAlma(dono, pos, dir, agora);
            case ItadoriNet.ESCAMA -> new AtoEscama(dono, pos, dir, b > .5f, c, agora);
            default -> null;
        };
    }
}
