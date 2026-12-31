// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.VegetaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.InumakiNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.TodoNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.NanamiNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ChosoNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.MiwaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.InoNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.SasukeNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.ShikaNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Goku (forja/goku-remake/site/golpes, approved whole 2026-12-30). A soul never touches the sky: these only
// light the place they happen in. The server says each moment (GokuNet.CENA), the page's formulas do the rest.
abstract class AtoGoku extends UltAto {
    static final Vector3f CIMA = new Vector3f(0, 1, 0);
    private static final float[] AZUL = {.10f, .52f, 1}, VERMELHO = {1, .22f, .12f};

    final int golpe;
    private final List<Lote> lotes = new ArrayList<>();
    private float antes = Float.NaN;
    float dt;
    // the last time the server spoke
    float falou;
    private boolean dupla;

    AtoGoku(int golpe, int dono, Vec3 onde, Vec3 dir, double agora) {
        this("anel", golpe, dono, onde, dir, agora);
    }

    AtoGoku(String volume, int golpe, int dono, Vec3 onde, Vec3 dir, double agora) {
        super(volume, dono, onde, agora);
        this.golpe = golpe;
        cena = "goku";
        t = falou = INI;
        if (dir != null && dir.horizontalDistanceSqr() > 1.0e-6) {
            rumo(dir.x, dir.z);
        } else {
            rumoDe(entidade());
        }
        pe = rel(onde);
        v.set("uDes", 0).set("uTinge", 1).set("uImp", pe.x, pe.y, pe.z).set("uDark", 0);
        cor(AZUL);
    }

    void vermelho() {
        cor(VERMELHO);
    }

    void cor(float... c) {
        v.set("uCorL", c).set("uOndaC", c);
    }

    // One of the server's moments.
    abstract void fase(int fase, Vec3 pos, Vec3 dir, float b, float c);

    void ouve(double agora) {
        tempo(agora);
        falou = t;
    }

    // Is this stream's old look out while this act shows?
    boolean guarda(int kind, int id) {
        return false;
    }

    // Draws this body another way while the act lasts (the pose is at its feet). True = it changed the pose.
    boolean molda(LivingEntity e, com.mojang.blaze3d.vertex.PoseStack pose, float partial) {
        return false;
    }

    // ---------- tools ----------

    <T extends Lote> T lote(T l) {
        lotes.add(l);
        return l;
    }

    // Everything solid or everything soft of this act, whichever is asked for.
    void soltos(Lote... quais) {
        for (Lote l : quais) {
            l.desenha(this, t);
        }
    }

    static int n(int cheio) {
        return FxConfig.effectQuality() < 2 ? (cheio + 1) / 2 : cheio;
    }

    static float sin(double x) {
        return (float) Math.sin(x);
    }

    Vec3 mundo(Vector3f p) {
        return ancora.add(p.x, p.y, p.z);
    }

    // The ground under a point, or this height when there is none near.
    float chao(float x, float z, float y, float folga) {
        float h = UltCena.chao(ancora, x, z, y);
        return Math.abs(h - y) > folga ? y : h;
    }

    // The ground round a blow and not the bottom of the hole it is digging: the height most of what is at that distance has.
    float borda(Vector3f p, float raio) {
        float[] h = new float[9];
        for (int i = 0; i < 9; i++) {
            h[i] = UltCena.chao(ancora, p.x + raio * Math.cos(i * .6981), p.z + raio * Math.sin(i * .6981), -9000);
        }
        java.util.Arrays.sort(h);
        return h[4];
    }

    // Can it be the ground, this far down?
    boolean temChao(Vector3f p, float folga) {
        return Math.abs(UltCena.chao(ancora, p.x, p.z, -9000) - p.y) <= folga;
    }

    void luz(Vector3f p, float raio, float alcance, float quanto) {
        v.set("uBola", p.x, p.y, p.z).set("uBr", raio).set("uAlc", Math.max(.5f, alcance)).set("uLuz", Math.max(0, quanto) * cc).set("uLuz2", 0);
        dupla = false;
    }

    void luz2(Vector3f p, float alcance, float quanto) {
        v.set("uBola2", p.x, p.y, p.z).set("uCorL2", v.all("uCorL")).set("uAlc2", alcance).set("uLuz2", quanto * cc);
        dupla = quanto > .01f;
    }

    void anel(Vector3f c, float q, float dura, float abre, float e, int passos) {
        volLiga = q > 0 && q <= dura;
        if (!volLiga) {
            return;
        }
        this.passos = passos;
        float r = .3f + abre * (1 - exp(-q * 5 / (float) Math.sqrt(dura)));
        v.set("uPoN", 1 - v.get("uDia")).set("uPo", c.x, c.z, r, q).set("uPq", e, abre, dura, c.y).set("uVS", c.x, c.y + .6f, c.z, r + 3 * e).set("uPiso", c.y - 2);
    }

    // The space ripples where a blow lands: q since it did.
    void onda(Vector3f c, float raio, float q, float dura) {
        if (q > 0 && q < dura) {
            Tinta.dobra(mundo(c), raio, .7f * (1 - q / dura), 2, eo(q / dura, 2));
        }
    }

    // The flash and the blur of the page, for who is near.
    void estala(Vector3f c, int cor, float alfa, int ticks, float borra, int borraTicks) {
        Vec3 p = mundo(c);
        if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p) < 48 * 48) {
            ScreenFx.flash(cor, alfa, ticks);
            if (borra > 0) {
                ScreenFx.radialBlur(p, borra, borraTicks);
            }
        }
    }

    // He is there now, not sliding across: the game takes three ticks to move somebody who teleports.
    static void salta(Entity e, Vec3 para, float yaw) {
        if (e == null || e == Minecraft.getInstance().player) {
            return;
        }
        e.setPos(para);
        e.xo = e.xOld = para.x;
        e.yo = e.yOld = para.y;
        e.zo = e.zOld = para.z;
        e.setYRot(yaw);
        e.yRotO = yaw;
        if (e instanceof LivingEntity l) {
            l.yBodyRot = l.yBodyRotO = l.yHeadRot = l.yHeadRotO = yaw;
        }
    }

    static float yaw(double x, double z) {
        return (float) Math.toDegrees(Math.atan2(-x, z));
    }

    @Override
    void passa(double agora) {
        dt = Float.isNaN(antes) ? 0 : cl(t - antes, 0, .1f);
        antes = t;
    }

    // How many of something that comes at so many a second this frame.
    int agora(UltGl.Sorte r, float porSegundo) {
        float q = porSegundo * dt * (FxConfig.effectQuality() < 2 ? .5f : 1);
        return (int) q + (r.f() < q - (int) q ? 1 : 0);
    }

    // ---------- what the engine asks ----------

    @Override
    float peso() {
        return su((t - INI + .04f) / .08f) * (cortado() ? 1 - su((th - 1.1f) / .5f) : 1 - su((t - fim() + .5f) / .5f));
    }

    @Override
    boolean camada() {
        return true;
    }

    @Override
    boolean mundoFica() {
        return true;
    }

    @Override
    boolean deixaCeu() {
        return true;
    }

    @Override
    boolean duasLuzes() {
        return dupla;
    }

    @Override
    boolean semCamera() {
        return true;
    }

    @Override
    void camera(Lente c, float nivel) {
    }

    @Override
    boolean minha(String skill) {
        return true;
    }

    @Override
    boolean cobre(String skill) {
        return false;
    }

    @Override
    void livra() {
        lotes.forEach(Lote::livra);
    }

    static AtoGoku novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case GokuNet.KAME, GokuNet.KAME_KAIO -> new AtoKame(golpe == GokuNet.KAME_KAIO, dono, pos, dir, (int) b, (int) c, agora);
            case GokuNet.TELE -> new AtoTele(dono, pos, dir, b, (int) c, agora);
            case GokuNet.RUSH -> new AtoRush(dono, pos, dir, agora);
            case GokuNet.KAIO -> new AtoKaio(dono, pos, (int) b, agora);
            case GokuNet.MINI -> new AtoMini(dono, pos, dir, (int) b, agora);
            case GokuNet.MASENKO -> new AtoMasenko(dono, pos, dir, (int) b, (int) c, agora);
            case GokuNet.BRACO -> new AtoBraco(dono, pos, dir, agora);
            case GokuNet.HELLZONE -> new AtoHellzone(dono, pos, dir, agora);
            case GokuNet.MAKANKO -> new AtoMakanko(dono, pos, dir, (int) c, agora);
            case GokuNet.KIENZAN, GokuNet.GUIADO -> new AtoDisco(golpe == GokuNet.GUIADO, dono, pos, dir, (int) b, (int) c, agora);
            case GokuNet.TAIYOKEN -> new AtoTaiyoken(dono, pos, dir, agora);
            case GokuNet.KAKUSAN -> new AtoKakusan(dono, pos, dir, agora);
            case GokuNet.SUIKEN -> new AtoSuiken(dono, pos, dir, b > .5f, agora);
            case GokuNet.PALMA -> new AtoPalma(dono, pos, dir, b, (int) c, agora);
            case GokuNet.FORCA -> new AtoForca(dono, pos, agora);
            case GokuNet.KAME_MAX -> new AtoKameMax(dono, pos, dir, (int) b, (int) c, agora);
            case GokuNet.CHOQUE -> new AtoChoque(dono, pos, dir, (int) b, agora);
            case GokuNet.MAFUBA -> new AtoMafuba(dono, pos, dir, (int) b, (int) c, agora);
            // Vegeta's and Freeza's go the same way
            case VegetaNet.LUCORA, VegetaNet.BIG_BANG, VegetaNet.GALICK, VegetaNet.IMPACTO, VegetaNet.FINAL_FLASH, VegetaNet.EXPLOSAO ->
                AtoVegeta.novo(golpe, dono, pos, dir, b, c, agora);
            case NanamiNet.PONTO, NanamiNet.LAMINAS, NanamiNet.CONTRA, NanamiNet.CHAO, NanamiNet.RODA, NanamiNet.HORA -> AtoNanami.novo(golpe, dono, pos, dir, b, c, agora);
            case KakashiNet.RAIKIRI, KakashiNet.RAIJU, KakashiNet.KAMUI, KakashiNet.COPIA, KakashiNet.CAES, KakashiNet.SUSANOO, KakashiNet.SENNEN ->
                AtoKakashi.novo(golpe, dono, pos, dir, b, c, agora);
            case NarutoNet.RASENGAN, NarutoNet.CLONES, NarutoNet.FUMO, NarutoNet.TROCA, NarutoNet.RENDAN, NarutoNet.SABIO, NarutoNet.EMBOSCA, NarutoNet.RASENSHURIKEN, NarutoNet.FUUMA ->
                AtoNaruto.novo(golpe, dono, pos, dir, b, c, agora);
            case ItadoriNet.PUNHO, ItadoriNet.TEIA, ItadoriNet.CORTE, ItadoriNet.CLIVAR, ItadoriNet.SANGUE, ItadoriNet.ALMA, ItadoriNet.ESCAMA -> AtoItadori.novo(golpe, dono, pos, dir, b, c, agora);
            case ShikaNet.KAGEMANE, ShikaNet.NUI, ShikaNet.PAPEIS, ShikaNet.ESTOURO, ShikaNet.XEQUE, ShikaNet.SINAL -> AtoShika.novo(golpe, dono, pos, dir, b, c, agora);
            case SasukeNet.KATON, SasukeNet.CHIDORI, SasukeNet.SENBON, SasukeNet.SHARINGAN, SasukeNet.KIRIN -> AtoSasuke.novo(golpe, dono, pos, dir, b, agora);
            case InumakiNet.PARE, InumakiNet.ESMAGUE, InumakiNet.DURMA, InumakiNet.LONGE, InumakiNet.EXPLODA, InumakiNet.MEGA -> AtoInumaki.novo(golpe, dono, pos, dir, b, agora);
            case TodoNet.Z, TodoNet.Z_HELD, TodoNet.X, TodoNet.C, TodoNet.B, TodoNet.SHIFT_Z, TodoNet.SHIFT_X, TodoNet.V, TodoNet.SHIFT_V, TodoNet.STONE ->
                AtoTodo.novo(golpe, dono, pos, dir, b, c, agora);
            case MiwaNet.BATTO, MiwaNet.DOMINIO, MiwaNet.LINHA, MiwaNet.CONTRA, MiwaNet.LUA -> AtoMiwa.novo(golpe, dono, pos, dir, b, c, agora);
            case InoNet.SHINTEN, InoNet.SHINRAN, InoNet.ELO, InoNet.FLORES, InoNet.TEATRO, InoNet.MENTES -> AtoIno.novo(golpe, dono, pos, dir, b, c, agora);
            case ChosoNet.PERFURANTE -> new AtoPerfurante(dono, pos, dir, (int) b, agora);
            case ChosoNet.SUPERNOVA -> new AtoSupernova(dono, pos, dir, agora);
            case ChosoNet.AMARRA -> new AtoAmarra(dono, pos, dir, (int) b, (int) c, agora);
            case ChosoNet.MAXIMO -> new AtoMaximo(dono, pos, dir, (int) b, agora);
            case ChosoNet.METEORITO -> new AtoMeteorito(dono, pos, dir, (int) b, agora);
            default -> AtoFreezaSub.novo(golpe, dono, pos, dir, b, c, agora);
        };
    }
}
