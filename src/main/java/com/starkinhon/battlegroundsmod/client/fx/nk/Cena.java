// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.nk;

import static com.starkinhon.battlegroundsmod.client.fx.nk.NkArte.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Fase;
import com.starkinhon.battlegroundsmod.universe.incursao.Palco;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// The cutscene of one incursion and what stays in its sky while the fight lasts, in the coordinates of its place (Palco). What every scene
// shares (clock, sound, lines, bars, votes) is in IncursoesCena. t is always in seconds of the scene.
abstract class Cena implements AutoCloseable {
    final Palco p;
    final ClientLevel level;
    final double fim;
    final String id;
    ModPayloads.IncursoesState st;
    // what is drawn now
    Vec3 cam;
    float partial;
    private MultiBufferSource buffers;
    private final Map<String, LivingEntity> bonecos = new HashMap<>();

    Cena(String id, Palco p, ClientLevel level, double fim) {
        this.id = id;
        this.p = p;
        this.level = level;
        this.fim = fim;
    }

    // ---- what each one writes

    abstract Plano plano(double t);

    // the bodies (boneco, turma) and whatever is solid
    abstract void corpos(double t);

    // name, second, volume, second it is cut (0: to its end)
    abstract Object[][] sons();

    // from, to; the last one is the title
    abstract double[][] falas();

    int corFala(int i) {
        return 0xFFFFFF;
    }

    double tremor(double t) {
        return .003;
    }

    // light and dust of the scene, over everything solid
    void efeitos(double t) {
    }

    // the same while they fight: f seconds since this part of it began
    void naLuta(double f) {
    }

    // solid things while they fight, and who is drawn some other way then
    void corposNaLuta(double f) {
    }

    boolean esconde(Entity e) {
        return false;
    }

    // how far one sees: where the haze begins and where it is whole; null for the place's own
    double[] neblina() {
        return null;
    }

    // the whole picture going white for an instant
    double clarao(double t) {
        return 0;
    }

    // ---- the crack in the sky

    // when it tears, in the scene; past its end: no crack at all
    double racha() {
        return 1e9;
    }

    Vec3 furo() {
        return p.em(.5, p.o.getY() + 120, .5);
    }

    double escala() {
        return .6;
    }

    float[] tom() {
        return SEM_TOM;
    }

    double aberto(double t) {
        return switch (fase()) {
            case CENA -> lento((t - racha() - .7) / 2.6);
            case LUTA -> 1;
            case FIM -> 1 - lento((naFase() - 4.2) / 1.4);
            default -> 0;
        };
    }

    // how much of the day it takes
    double escuro(double t) {
        return switch (fase()) {
            case CENA -> .8 * su((t - racha() - .6) / 3);
            case LUTA -> .8;
            case FIM -> .8 * (1 - su((naFase() - 4) / 3));
            default -> 0;
        };
    }

    // ---- tools

    Fase fase() {
        return Fase.values()[st.fase()];
    }

    double naFase() {
        return Math.max(0, (level.getGameTime() + partial - st.desde()) / 20.0);
    }

    // Local to world: on the ground there, or so much over the ground of the middle.
    Vec3 pe(double x, double z) {
        return p.pe(level, x, z);
    }

    Vec3 em(double x, double alto, double z) {
        return p.em(x, p.o.getY() + alto, z);
    }

    static double rumo(Vec3 de, Vec3 para) {
        return Math.atan2(para.x - de.x, para.z - de.z);
    }

    // A body standing at a spot, turned to corpo, with the head on what it looks at.
    static Corpo olhando(com.starkinhon.battlegroundsmod.client.fx.nk.NkPose pose, Vec3 at, Vec3 alvo, double corpo) {
        double yaw = rumo(at, alvo), d = Math.hypot(alvo.x - at.x, alvo.z - at.z);
        return NkArte.corpo(pose, at.x, at.y, at.z, corpo, 0, net.minecraft.util.Mth.clamp(NkArte.dg(yaw, corpo), -1.1, 1.1),
                net.minecraft.util.Mth.clamp(-Math.atan2(alvo.y - at.y, d) * .7, -.6, .45));
    }

    // Where a body at a spot is turned when what it looks at changes at each of those seconds: it turns in half a second, never at once.
    static double vira(Vec3 at, double t, java.util.function.DoubleFunction<Vec3> foco, double... trocas) {
        double q = -9;
        for (double v : trocas) {
            q = t >= v ? v : q;
        }
        double b = rumo(at, foco.apply(t));
        if (q < 0 || t > q + .6) {
            return b;
        }
        double a = rumo(at, foco.apply(q - .01));
        return a + NkArte.dg(b, a) * NkArte.lento((t - q) / .55);
    }

    // one of the mod's own characters, only for the scene
    LivingEntity boneco(String nome, Supplier<? extends EntityType<? extends LivingEntity>> tipo) {
        return bonecos.computeIfAbsent(nome, n -> {
            LivingEntity e = tipo.get().create(level);
            e.setId(-7_320_001 - bonecos.size());
            return e;
        });
    }

    void desenha(LivingEntity e, Corpo c) {
        NkArte.desenha(e, c, cam, partial, buffers);
    }

    interface Posa {
        Corpo em(int i);
    }

    // Everyone of the group, the one watching always in the first place.
    void turma(Posa posa) {
        UUID eu = Minecraft.getInstance().player.getUUID();
        boolean dentro = st.gente().contains(eu);
        int i = 1;
        for (UUID id : st.gente()) {
            Player q = level.getPlayerByUUID(id);
            if (q != null && !q.isInvisible()) {
                desenha(q, posa.em(id.equals(eu) || !dentro && i == 1 ? 0 : i++));
            }
        }
    }

    // A fighter of the fight going on, by the order the chapter brought them in.
    Entity lutador(int i) {
        return i < st.lutadores().size() ? level.getEntity(st.lutadores().get(i)) : null;
    }

    final void pinta(double t, Vec3 cam, float partial, MultiBufferSource buffers) {
        this.cam = cam;
        this.partial = partial;
        this.buffers = buffers;
        corpos(t);
    }

    final void pintaLuta(double f, Vec3 cam, float partial, MultiBufferSource buffers) {
        this.cam = cam;
        this.partial = partial;
        this.buffers = buffers;
        corposNaLuta(f);
    }

    // ---- things flying apart (from the server too: IncursoesFx)

    record Estilhaco(int tipo, Vec3 onde, double yaw, long quando) {
    }

    final List<Estilhaco> estilhacos = new ArrayList<>();

    @Override
    public void close() {
        bonecos.clear();
    }
}
