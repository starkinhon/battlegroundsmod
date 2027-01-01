// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.shigaraki.Decay;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Lutador;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Sessao;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// "A última estação", on the real platform under Shibuya with the real train stopped there: Shigaraki touches its last car and the whole
// train starts turning to dust, back to front. Gojo holds the dust with the Infinity while the players fight; each third of his life
// Shigaraki touches the ground again and it jumps ahead. With no more train to save, Gojo lets go and fights too.
public final class UltimaEstacao extends Capitulo {
    // x of the dust's front: where it is held when the fight begins, after the first touch, after the second
    public static final double[] FRENTE = {-38, -6, 24};
    // the train: from, to; its track side and its doors' side
    public static final int RABO = -63, LADO = -7;
    public static final double TOQUE = 13.6;
    private static final double CORRE = .22;

    public UltimaEstacao() {
        super("estacao", 34, Level.OVERWORLD);
    }

    @Override
    protected Palco palco(ServerLevel level, BlockPos perto, double r) {
        BlockPos o = Lugares.estacao(level, perto);
        return o != null && Math.hypot(perto.getX() - o.getX(), perto.getZ() - o.getZ()) <= r && level.isLoaded(o) && level.isLoaded(o.offset(80, 0, 0))
                && level.isLoaded(o.offset(-80, 0, 0)) ? palco(o, 0) : null;
    }

    @Override
    protected BlockPos procura(ServerLevel level, BlockPos de) {
        return Lugares.estacao(level, de);
    }

    @Override
    protected boolean aberto(ServerPlayer player) {
        return passo(player, "jujutsu", 6);
    }

    @Override
    public boolean coberto() {
        return true;
    }

    @Override
    protected double[][] lugares() {
        return new double[][] {{-31.5, -4}, {-30, -2.4}, {-29.6, -4.6}, {-28.4, -3.2}};
    }

    @Override
    protected double[] olha() {
        return new double[] {-60, -5};
    }

    @Override
    protected int raio() {
        return 92;
    }

    @Override
    protected int arena() {
        return 78;
    }

    @Override
    protected double perto() {
        return 40;
    }

    private static double x(Sessao s, Vec3 p) {
        return p.x - s.palco.o.getX();
    }

    // The ground behind the front goes, from the touch on, as far as the front will be.
    private static void toca(Sessao s, double de, double ate) {
        BlockPos o = s.palco.o;
        for (double x = de; x < ate - 4; x += 15) {
            double alcance = Math.min(17, ate - x);
            for (double[] l : new double[][] {{LADO + .5, 1.5}, {-12.5, 1.5}, {-9.5, 3.5}}) {
                Decay.seed(s.level, null, new Vec3(o.getX() + x + .5, o.getY() + l[1], o.getZ() + l[0]), 9, (float) alcance, Decay.STRUCTURE, o.getY(), 0);
            }
        }
    }

    @Override
    protected void cena(Sessao s, long t, boolean pulou) {
        if (t == 0) {
            // the lamps of the station alone leave everybody in the dark
            for (int x = -76; x <= 70; x += 6) {
                for (int z : new int[] {-5, 4}) {
                    BlockPos p = s.palco.bloco(x, s.palco.o.getY() + 2, z);
                    if (s.level.getBlockState(p).isAir()) {
                        s.level.setBlock(p, net.minecraft.world.level.block.Blocks.LIGHT.defaultBlockState(), 2);
                    }
                }
            }
        }
        if (t == Math.round(TOQUE * 20) || pulou && s.conta.get("tocou") == null) {
            s.conta.put("tocou", 1.0);
            toca(s, RABO, FRENTE[0]);
            Sons.toca(s.level, s.palco.pe(s.level, RABO, -5), "shigaraki_c_plantar", 2, .9f);
        }
    }

    @Override
    protected void luta(Sessao s) {
        Lutador g = s.nasce("gojo", ModEntities.GOJO.get(), s.palco.pe(s.level, FRENTE[0] + 3, -3.5), "gojo_aliado", s.vida() * 4, 0);
        g.parado = true;
        g.b.introHold = true;
        Lutador v = s.nasce("shigaraki", ModEntities.SHIGARAKI.get(), s.palco.pe(s.level, FRENTE[0] + 9, 3.5), "shigaraki_incursao", s.vida() * 7 * s.porGente(.75), 1);
        v.nosJogadores = .8;
        s.comBarra(v, BossEvent.BossBarColor.RED);
        s.conta.put("frente", FRENTE[0]);
        s.titulo("segura", 0x8FD0FF);
    }

    @Override
    protected void tick(Sessao s, long t) {
        Lutador g = s.l("gojo"), v = s.l("shigaraki");
        double f = s.conta.get("frente"), alvo = FRENTE[s.parte];
        // after a touch the front runs to the next place; then Gojo only loses ground slowly
        f += f < alvo ? .45 : s.parte < 2 ? CORRE / 20 : 0;
        s.conta.put("frente", f);
        s.medidor = f;
        if (s.parte < 2) {
            Vec3 at = s.palco.pe(s.level, f + 3, -3.5), de = s.palco.em(f - 10, at.y, -3.5);
            g.b.setPos(at);
            g.b.setDeltaMovement(Vec3.ZERO);
            float yaw = (float) Math.toDegrees(Math.atan2(de.z - at.z, de.x - at.x)) - 90;
            g.b.setYRot(yaw);
            g.b.yBodyRot = g.b.yHeadRot = yaw;
        }
        float vida = v.b.getHealth() / v.b.getMaxHealth();
        if (!v.parado && s.parte < 2 && vida < .68f - .33f * s.parte) {
            s.para(v, 50);
            s.conta.put("toca", s.agora() + 14.0);
            s.conta.put("solta", s.agora() + 50.0);
            s.fala(v, "toca" + (s.parte + 1));
        }
        if (s.conta.getOrDefault("toca", 1e18) <= s.agora()) {
            s.conta.remove("toca");
            toca(s, alvo - 4, FRENTE[s.parte + 1]);
            Sons.toca(s.level, v.b.position(), "shigaraki_c_plantar", 2.5f, .9f);
            s.parte(s.parte + 1);
            if (s.parte == 2) {
                s.fala(g, "gojo_solta");
            }
        }
        if (s.conta.getOrDefault("solta", 1e18) <= s.agora()) {
            s.conta.remove("solta");
            s.volta(v);
            if (s.parte == 2) {
                s.volta(g);
                s.titulo("junto", 0x8FD0FF);
            }
        }
        // whoever is in the dust dries; Shigaraki does not mind, but he does not stay there either
        if (s.agora() % 10 == 0) {
            for (ServerPlayer p : s.dePe()) {
                if (x(s, p.position()) < f - 1) {
                    p.hurt(s.level.damageSources().wither(), p.getMaxHealth() * .02f);
                    p.push(.55, .12, 0);
                    p.hurtMarked = true;
                }
            }
        }
        for (Lutador l : s.lutadores.values()) {
            if (l != g && !l.parado && !Freeze.isFrozen(l.b) && x(s, l.b.position()) < f - 3) {
                Vec3 at = s.palco.pe(s.level, f + 6, 3.5);
                l.b.teleportTo(at.x, at.y, at.z);
            }
            // nobody goes up through the street
            if (l != g && !l.parado && l.b.getY() > s.palco.o.getY() + 9) {
                Vec3 at = s.palco.pe(s.level, Math.max(f + 6, Math.min(66, x(s, l.b.position()))), 3.5);
                l.b.teleportTo(at.x, at.y, at.z);
            }
        }
    }

    // He goes the way everything he touches goes.
    @Override
    protected void caiu(Sessao s, Lutador l) {
        s.fala(l, "fim");
        Vec3 at = l.b.position();
        PacketDistributor.sendToPlayersNear(s.level, null, at.x, at.y, at.z, 160, new ModPayloads.IncursoesFx(0, at.x, at.y, at.z, l.b.yBodyRot));
        Sons.toca(s.level, at, "shigaraki_decay_entidade", 2, 1);
        s.venceu();
        s.tira(l);
    }

    @Override
    protected Vec3 fora(Sessao s) {
        return s.palco.pe(s.level, 62.5, 3.5);
    }
}
