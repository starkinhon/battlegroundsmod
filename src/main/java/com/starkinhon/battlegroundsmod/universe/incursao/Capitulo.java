// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import com.starkinhon.battlegroundsmod.universe.GuidedPath;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// One incursion of the story: where it is, how long its cutscene takes and how its fight goes. Everything they have in common (the group,
// the votes to skip, who falls, the ground put back) is in Incursoes. The cutscene itself is drawn by client/fx/nk/Cena*.
public abstract class Capitulo {
    public final String id;
    // the cutscene
    public final double segundos;
    public final ResourceKey<Level> mundo;

    protected Capitulo(String id, double segundos, ResourceKey<Level> mundo) {
        this.id = id;
        this.segundos = segundos;
        this.mundo = mundo;
    }

    public int ticks() {
        return (int) (segundos * 20);
    }

    // The real place, standing and loaded, within r blocks; null when there is none here.
    protected abstract Palco palco(ServerLevel level, BlockPos perto, double r);

    // Where the nearest one is or will be (the test command goes there and waits for it); null when there is none around.
    protected abstract BlockPos procura(ServerLevel level, BlockPos de);

    // The story of this player is at it. The path's own steps do not change: a chapter opens from a step of its universe on.
    protected abstract boolean aberto(ServerPlayer player);

    protected static boolean passo(ServerPlayer player, String universo, int passo) {
        return GuidedPath.started(player) && GuidedPath.step(player, universo) >= passo;
    }

    // Where each one of the group stands in the scene (x, z of the place); and where everyone looks at.
    protected abstract double[][] lugares();

    protected abstract double[] olha();

    // Half the side of the ground that is put back, and how far from the middle a fighter may go.
    protected int raio() {
        return 72;
    }

    protected int arena() {
        return 46;
    }

    // It has a roof: nobody is put on top of it, and the floor is looked for from right above it.
    public boolean coberto() {
        return false;
    }

    public final Palco palco(BlockPos o, int rot) {
        return new Palco(o, rot, coberto() ? 1 : 7);
    }

    // How near the middle it starts by itself.
    protected double perto() {
        return 26;
    }

    // What changes in the world during the scene (t in ticks); also called once with the scene's end when it is skipped.
    protected void cena(Incursoes.Sessao s, long t, boolean pulou) {
    }

    // The scene is over: the fighters come.
    protected abstract void luta(Incursoes.Sessao s);

    // Every tick of the fight, t since the part began.
    protected abstract void tick(Incursoes.Sessao s, long t);

    // A fighter that is not an ally ran out of life. He is not dead: what happens now is up to the chapter.
    protected void caiu(Incursoes.Sessao s, Incursoes.Lutador l) {
        s.recua(l);
        s.venceu();
    }

    // Where whoever came goes back to.
    public Vec3 rasgo(Palco p) {
        return p.em(.5, p.o.getY() + 120, .5);
    }

    protected int cor() {
        return 0xC7B8E6;
    }

    // Where who lost is put; null: on the ground outside the spot.
    protected Vec3 fora(Incursoes.Sessao s) {
        return coberto() ? s.palco.pe(s.level, .5, .5) : null;
    }

    // How far over or under the spot one may be for it to begin.
    protected double altura() {
        return 30;
    }

    // What the fight stands on and no technique may break (a deck, a hull): only asked for blocks that are there, in the fight.
    // Everywhere else a hole goes only so deep: nobody fights from the bottom of a pit.
    protected boolean firme(Incursoes.Sessao s, BlockPos pos) {
        return pos.getY() < s.palco.o.getY() - 5;
    }

    // Anything of its own left in the world when it ends.
    protected void acaba(Incursoes.Sessao s, boolean venceu) {
    }
}
