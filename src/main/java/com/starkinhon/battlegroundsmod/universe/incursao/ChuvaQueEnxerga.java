// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Lutador;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Sessao;
import net.minecraft.world.level.Level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// "A chuva que enxerga": this time the invader is the player. In the village of rain, under it, Pain knows where everyone is: the longer
// somebody stays in the open the surer he is, and when he is sure he is on top of them. Under the Sábio dos Sapos' umbrella the rain
// forgets; the umbrella does not stay long in one place. And here Pain has nowhere to go back to: he falls.
public final class ChuvaQueEnxerga extends Capitulo {
    // where the umbrella goes, one after the other
    private static final double[][] LUGARES = {{.5, 8}, {15, -4}, {-4, -17}, {-17, 3}, {8, 17}};
    public static final double RAIO = 5;
    private static final int FICA = 300;
    // kinds of IncursoesFx: the umbrella shuts or opens; he found you
    public static final int ABRE = 0, ACHOU = 1;

    public ChuvaQueEnxerga() {
        super("chuva", 36, Level.OVERWORLD);
    }

    @Override
    protected Palco palco(ServerLevel level, BlockPos perto, double r) {
        BlockPos o = Lugares.Onde.CHUVA.aqui(level, perto);
        return o != null && Math.hypot(perto.getX() - o.getX(), perto.getZ() - o.getZ()) <= r && level.isLoaded(o) ? palco(o, 0) : null;
    }

    @Override
    protected BlockPos procura(ServerLevel level, BlockPos de) {
        return Lugares.Onde.CHUVA.longe(level, de);
    }

    @Override
    protected boolean aberto(ServerPlayer player) {
        return passo(player, "naruto", 6);
    }

    @Override
    protected double[][] lugares() {
        return new double[][] {{.5, 9}, {2.4, 10.2}, {-3.4, 10}, {4.2, 11.4}};
    }

    @Override
    protected double[] olha() {
        return new double[] {.5, -40};
    }

    // The square is a thin floor over the canals: it holds, or the fight would go on under water.
    @Override
    protected boolean firme(Sessao s, BlockPos b) {
        return b.getY() < s.palco.o.getY() && s.palco.longe(b.getX() + .5, b.getZ() + .5) < 42;
    }

    @Override
    protected int arena() {
        return 40;
    }

    @Override
    protected void luta(Sessao s) {
        Lutador p = s.nasce("pain", ModEntities.PAIN.get(), s.palco.pe(s.level, .5, -8), "pain_chuva", s.vida() * 8 * s.porGente(.75), 1);
        s.comBarra(p, BossEvent.BossBarColor.PURPLE);
        s.medidor("ve", BossEvent.BossBarColor.BLUE);
        s.conta.put("lugar", 0.0);
        poe(s);
        s.titulo("abrigo", 0x9CC7E8);
    }

    private static Vec3 abrigo(Sessao s) {
        double[] l = LUGARES[s.conta.get("lugar").intValue() % LUGARES.length];
        return s.palco.pe(s.level, l[0], l[1]);
    }

    private static void poe(Sessao s) {
        Vec3 at = abrigo(s);
        Entity j = s.figurantes.get("jiraiya");
        if (j == null) {
            s.figura("jiraiya", ModEntities.NPC_JIRAIYA.get(), at, s.palco.em(.5, at.y, -8));
        } else {
            s.level.sendParticles(ParticleTypes.POOF, j.getX(), j.getY() + 1, j.getZ(), 30, .5, .8, .5, .04);
            j.teleportTo(at.x, at.y, at.z);
        }
        s.level.sendParticles(ParticleTypes.POOF, at.x, at.y + 1, at.z, 30, .5, .8, .5, .04);
        Sons.toca(s.level, at, "kakashi_puf", 1.5f, .8f);
        PacketDistributor.sendToPlayersNear(s.level, null, at.x, at.y, at.z, 160, new ModPayloads.IncursoesFx(ABRE, at.x, at.y, at.z, 0));
        s.conta.put("muda", s.agora() + (double) FICA);
    }

    private static boolean seco(Sessao s, Entity p) {
        Vec3 a = abrigo(s);
        return Math.hypot(p.getX() - a.x, p.getZ() - a.z) < RAIO && Math.abs(p.getY() - a.y) < 6;
    }

    @Override
    protected void tick(Sessao s, long t) {
        Lutador p = s.l("pain");
        // the one who is most in the open decides
        boolean fora = false;
        // the square is an island: who is thrown into the canals around it is brought back up
        for (ServerPlayer g : s.dePe()) {
            String k = "canal" + g.getId();
            if (g.getY() > s.palco.o.getY() - 1.5) {
                s.conta.remove(k);
            } else if (s.conta.merge(k, 1.0, Double::sum) > 50) {
                s.conta.remove(k);
                Vec3 at = s.palco.pe(s.level, .5, 7.5);
                g.teleportTo(at.x, at.y + .1, at.z);
                g.fallDistance = 0;
            }
        }
        for (ServerPlayer g : s.dePe()) {
            fora |= !seco(s, g);
        }
        boolean furia = p.b.getHealth() < p.b.getMaxHealth() * .5f;
        s.medidor = Math.max(0, s.medidor + (fora ? furia ? 1 / 190.0 : 1 / 260.0 : -1 / 50.0));
        if (furia && s.parte == 0) {
            s.parte(1);
            s.fala(p, "furia");
        }
        if (s.agora() >= s.conta.get("muda")) {
            s.conta.merge("lugar", 1.0, Double::sum);
            poe(s);
            if (s.level.random.nextInt(3) == 0) {
                s.falaDe("jiraiya", "muda", 0xFFC36B);
            }
        }
        if (s.medidor >= 1) {
            s.medidor = 0;
            ServerPlayer alvo = null;
            for (ServerPlayer g : s.dePe()) {
                if (!seco(s, g)) {
                    acha(s, p, g, alvo == null);
                    alvo = alvo == null ? g : alvo;
                }
            }
        }
    }

    // The rain told him: he is there, and everybody in the open is thrown back.
    private static void acha(Sessao s, Lutador p, ServerPlayer g, boolean vai) {
        Vec3 at = g.position();
        if (vai && !com.starkinhon.battlegroundsmod.combat.Freeze.isFrozen(p.b)) {
            Vec3 de = p.b.position().subtract(at).multiply(1, 0, 1);
            Vec3 q = at.add((de.lengthSqr() < .01 ? new Vec3(1, 0, 0) : de.normalize()).scale(2.6));
            s.level.sendParticles(ParticleTypes.SPLASH, p.b.getX(), p.b.getY() + 1, p.b.getZ(), 40, .4, .9, .4, .1);
            p.b.teleportTo(q.x, s.palco.chao(s.level, q.x, q.z), q.z);
            p.b.missionTarget(g);
            p.troca = s.agora() + 140;
            s.fala(p, "achou" + (1 + s.level.random.nextInt(3)));
        }
        PacketDistributor.sendToPlayersNear(s.level, null, at.x, at.y, at.z, 160, new ModPayloads.IncursoesFx(ACHOU, at.x, at.y, at.z, 0));
        Sons.toca(s.level, at, "pain_shinra_solta", 1.4f, 1.1f);
        g.hurt(s.level.damageSources().magic(), g.getMaxHealth() * .09f);
        Vec3 f = at.subtract(p.b.position()).multiply(1, 0, 1).normalize();
        g.push(f.x * 1.1, .5, f.z * 1.1);
        g.hurtMarked = true;
    }

    // No way back for him this time: he goes down where he is, and the rain stops.
    @Override
    protected void caiu(Sessao s, Lutador l) {
        s.fala(l, "fim");
        s.parte(2);
        s.venceu();
        l.foi = true;
        l.some = s.agora() + 130;
        if (l.barra != null) {
            l.barra.removeAllPlayers();
            l.barra = null;
        }
        s.falaDe("jiraiya", "jiraiya_fim", 0xFFC36B);
    }

    @Override
    public Vec3 rasgo(Palco p) {
        return p.em(6, p.o.getY() + 92, 78);
    }

    @Override
    protected int cor() {
        return 0x9CC7E8;
    }
}
