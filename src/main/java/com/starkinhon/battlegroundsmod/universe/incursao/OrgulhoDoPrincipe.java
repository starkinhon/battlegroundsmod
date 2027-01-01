// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Lutador;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Sessao;
import net.minecraft.world.level.Level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.phys.Vec3;

// "O orgulho do príncipe", in front of Babidi's ship: Dabura tries to mark Makima and she takes him, and then Vegeta off the wall where he
// was chained. She stands back while the two fight for her; every quarter of Vegeta's life breaks one of her four chains on him. Free, he
// goes for her with the players; at half her life she pulls him once more, and it does not last.
public final class OrgulhoDoPrincipe extends Capitulo {
    public static final int CORRENTES = 4;
    // where she stands while the others fight for her
    private static final double[] TRONO = {7, -9};

    public OrgulhoDoPrincipe() {
        super("principe", 36, Level.OVERWORLD);
    }

    @Override
    protected Palco palco(ServerLevel level, BlockPos perto, double r) {
        BlockPos o = Lugares.Onde.DESERTO.aqui(level, perto);
        return o != null && Math.hypot(perto.getX() - o.getX(), perto.getZ() - o.getZ()) <= r && level.isLoaded(o) ? palco(o, 0) : null;
    }

    @Override
    protected BlockPos procura(ServerLevel level, BlockPos de) {
        return Lugares.Onde.DESERTO.longe(level, de);
    }

    @Override
    protected boolean aberto(ServerPlayer player) {
        return passo(player, "dragonball", 6);
    }

    @Override
    protected double[][] lugares() {
        return new double[][] {{.5, 9}, {2.6, 10.2}, {-1.8, 10.4}, {4.4, 11.6}};
    }

    @Override
    protected double[] olha() {
        return new double[] {0, -20};
    }

    @Override
    protected void luta(Sessao s) {
        Lutador m = s.nasce("makima", ModEntities.MAKIMA.get(), s.palco.pe(s.level, TRONO[0], TRONO[1]), "makima_incursao", s.vida() * 5 * s.porGente(.7), 1);
        m.parado = true;
        m.b.introHold = true;
        m.nosJogadores = .6;
        Lutador v = s.nasce("vegeta", ModEntities.VEGETA.get(), s.palco.pe(s.level, -6, -4), "vegeta_preso", s.vida() * 3 * s.porGente(.7), 1);
        s.comBarra(v, BossEvent.BossBarColor.BLUE);
        s.nasce("dabura", ModEntities.DABURA.get(), s.palco.pe(s.level, 1, -8), "dabura_preso", s.vida() * 1.2 * s.porGente(.5), 1);
        s.medidor("correntes", BossEvent.BossBarColor.RED);
        s.medidor = 1;
        s.titulo("solta", 0xE8836F);
    }

    private static void quebra(Sessao s, Lutador v) {
        Vec3 at = v.b.position();
        Sons.toca(s.level, at, "makima_corrente_rebate", 2, 1);
        s.level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 1.1, at.z, 30, .4, .5, .4, .5);
    }

    @Override
    protected void tick(Sessao s, long t) {
        Lutador m = s.l("makima"), v = s.l("vegeta");
        if (s.parte == 0) {
            // one chain for each quarter of his life; the last one lets him go
            double tem = Math.ceil((v.b.getHealth() / v.b.getMaxHealth() - .04) * CORRENTES / .96) / CORRENTES;
            if (tem < s.medidor - .01 && tem > 0) {
                s.medidor = tem;
                quebra(s, v);
                s.fala(v, "quebra" + (int) Math.round((1 - tem) * CORRENTES));
            }
            m.b.introFace = s.maisPerto(m.b);
            return;
        }
        if (s.conta.getOrDefault("solta", 1e18) <= s.agora()) {
            s.conta.remove("solta");
            s.volta(m);
            s.volta(v);
        }
        if (s.parte == 1 && m.b.getHealth() < m.b.getMaxHealth() * .5f) {
            s.parte(2);
            s.fala(m, "puxa");
            Sons.toca(s.level, v.b.position(), "makima_corrente_prende", 2, 1);
            v.lado = 1;
            v.troca = 0;
            v.nosJogadores = 1;
            s.conta.put("resiste", s.agora() + 170.0);
        }
        if (s.parte == 2 && s.conta.getOrDefault("resiste", 1e18) <= s.agora()) {
            livra(s, v, "duas_vezes", 3);
        }
    }

    private static void livra(Sessao s, Lutador v, String fala, int parte) {
        quebra(s, v);
        s.fala(v, fala);
        s.refaz(v, "vegeta_aliado", s.vida() * 4, 0);
        s.parte(parte);
    }

    @Override
    protected void caiu(Sessao s, Lutador l) {
        switch (l.nome) {
            case "dabura" -> {
                Vec3 at = l.b.position();
                s.level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + .9, at.z, 40, .4, .7, .4, .03);
                s.tira(l);
            }
            case "vegeta" -> {
                if (s.parte == 2) {
                    livra(s, l, "duas_vezes", 3);
                    return;
                }
                livra(s, l, "livre_fala", 1);
                s.medidor(null, null);
                s.para(l, 36);
                Lutador m = s.l("makima");
                l.b.introFace = m.b;
                s.comBarra(m, BossEvent.BossBarColor.RED);
                s.conta.put("solta", s.agora() + 36.0);
                s.titulo("livre", 0x7FB2FF);
            }
            default -> {
                s.fala(l, "fim");
                super.caiu(s, l);
            }
        }
    }

    @Override
    public Vec3 rasgo(Palco p) {
        return p.em(12, p.o.getY() + 100, -96);
    }

    @Override
    protected int cor() {
        return 0xE8836F;
    }
}
