// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import java.util.List;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Lutador;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Sessao;
import net.minecraft.world.level.Level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// "Madara no Jogo do Abate": in this game every death is worth points, and with a hundred one changes a rule. Madara plays too, from the edge
// of the crater: every curse that is left alive for too long he burns himself, and takes the points. At a hundred the players write their
// rule, he has to come down and fight; Maki throws him a spear every now and then, and Jiraiya gets up once who is about to fall.
public final class CemPontos extends Capitulo {
    // kinds of IncursoesFx: he burns a curse; Maki's spear; the sage's oil
    public static final int FOGO = 0, LANCA = 1, OLEO = 2;
    private static final int DEMORA = 9 * 20, LANCA_TICKS = 21 * 20;
    public static final double[] BEIRA = {.5, -43.5};

    public CemPontos() {
        super("jogo", 34, Level.OVERWORLD);
    }

    @Override
    protected Palco palco(ServerLevel level, BlockPos perto, double r) {
        BlockPos o = Lugares.Onde.COLONIA.aqui(level, perto);
        return o != null && Math.hypot(perto.getX() - o.getX(), perto.getZ() - o.getZ()) <= r && level.isLoaded(o) ? palco(o, 0) : null;
    }

    @Override
    protected BlockPos procura(ServerLevel level, BlockPos de) {
        return Lugares.Onde.COLONIA.longe(level, de);
    }

    @Override
    protected boolean aberto(ServerPlayer player) {
        return passo(player, "jujutsu", 8);
    }

    @Override
    protected double[][] lugares() {
        return new double[][] {{.5, 9}, {2.3, 10.4}, {.6, 11.6}, {-1.4, 11.2}};
    }

    @Override
    protected double[] olha() {
        return new double[] {.5, -30};
    }

    @Override
    protected int arena() {
        return 48;
    }

    private static Vec3 beira(Sessao s) {
        return s.palco.pe(s.level, BEIRA[0], BEIRA[1], s.palco.o.getY() + 6, 4);
    }

    @Override
    protected void luta(Sessao s) {
        Vec3 meio = s.palco.em(.5, s.palco.o.getY(), .5);
        s.figura("maki", ModEntities.NPC_MAKI.get(), s.palco.pe(s.level, 9.5, 19.5), meio);
        s.figura("jiraiya", ModEntities.NPC_JIRAIYA.get(), s.palco.pe(s.level, -9.5, 19.5), meio);
        s.figura("madara", ModEntities.MADARA.get(), beira(s), meio);
        s.medidor("pontos", BossEvent.BossBarColor.YELLOW);
        s.titulo("corre", 0xFFD84A);
    }

    private static void fx(Sessao s, int tipo, Vec3 at, float yaw) {
        PacketDistributor.sendToPlayersNear(s.level, null, at.x, at.y, at.z, 200, new ModPayloads.IncursoesFx(tipo, at.x, at.y, at.z, yaw));
    }

    private static boolean grande(Entity e) {
        return e.getType() == ModEntities.MALDICAO_GRAU2.get();
    }

    @Override
    protected void tick(Sessao s, long t) {
        if (s.parte == 0) {
            corrida(s, t);
            return;
        }
        long now = s.agora();
        Lutador m = s.l("madara_luta");
        if (s.conta.getOrDefault("solta", 1e18) <= now) {
            s.conta.remove("solta");
            s.volta(m);
        }
        if (s.parte == 1 && m.b.getHealth() < m.b.getMaxHealth() * .5f) {
            s.parte(2);
            s.fala(m, "serio");
        }
        s.medidor = Math.min(1, 1 - (s.conta.get("lanca") - now) / LANCA_TICKS);
        if (s.conta.get("lanca") <= now && !m.parado) {
            s.conta.put("lanca", now + (double) LANCA_TICKS);
            Vec3 at = m.b.position();
            fx(s, LANCA, at, 0);
            s.falaDe("maki", "maki" + (1 + s.level.random.nextInt(2)), 0x9ADBB0);
            PowerLogic.interrupt(m.b);
            m.b.setHealth(Math.max(m.b.getMaxHealth() * .03f, m.b.getHealth() - m.b.getMaxHealth() * .035f));
            s.level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 1.2, at.z, 30, .3, .5, .3, .5);
            Sons.toca(s.level, at, "gilgamesh_crava", 1.6f, 1.3f);
        }
        for (ServerPlayer p : s.dePe()) {
            if (p.getHealth() < p.getMaxHealth() * .25f && s.conta.putIfAbsent("oleo" + p.getUUID(), 1.0) == null) {
                p.heal(p.getMaxHealth() * .45f);
                fx(s, OLEO, p.position(), 0);
                s.falaDe("jiraiya", "oleo", 0xFFC36B);
                s.level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1, p.getZ(), 30, .5, .8, .5, .1);
                Sons.toca(s.level, p.position(), "kakashi_puf", 1.4f, .7f);
            }
        }
    }

    private void corrida(Sessao s, long t) {
        long now = s.agora();
        // who is gone was killed by the players: the ones he burns leave the list before
        int antes = s.conta.getOrDefault("vivos", 0.0).intValue();
        for (String k : List.copyOf(s.conta.keySet())) {
            if (!k.startsWith("m")) {
                continue;
            }
            int id = Integer.parseInt(k.substring(1));
            Mob vivo = null;
            for (Mob b : s.bando) {
                vivo = b.getId() == id ? b : vivo;
            }
            double quando = Math.abs(s.conta.get(k));
            if (vivo == null) {
                s.medidor += (s.conta.get(k) < 0 ? .11 : .06) / Math.sqrt(s.porGente(.6));
                s.conta.remove(k);
                Sons.toca(s.level, s.palco.em(.5, s.palco.o.getY(), .5), "incursao_i_olho", .7f, 1.5f);
            } else if (now - quando > DEMORA) {
                s.conta.remove(k);
                s.bando.remove(vivo);
                Vec3 at = vivo.position();
                fx(s, FOGO, at, 0);
                Sons.toca(s.level, at, "madara_katon_explode_menor", 2, 1.1f);
                s.level.sendParticles(ParticleTypes.FLAME, at.x, at.y + .8, at.z, 50, .6, .8, .6, .08);
                vivo.discard();
                s.medidor = Math.max(0, s.medidor - .05);
                if (s.level.random.nextInt(3) == 0) {
                    s.falaDe("madara", "toma" + (1 + s.level.random.nextInt(2)), 0xFF8A7A);
                }
            }
        }
        if (s.medidor >= 1) {
            desce(s);
            return;
        }
        int cabem = (int) Math.round(5 * s.porGente(.5));
        if (s.bando.size() < cabem && now % 16 == 0) {
            double a = s.level.random.nextDouble() * 6.283, r = 10 + s.level.random.nextDouble() * 13;
            boolean g = s.level.random.nextInt(4) == 0;
            Mob m = s.capanga(g ? ModEntities.MALDICAO_GRAU2.get() : ModEntities.MALDICAO_MENOR.get(), s.palco.pe(s.level, .5 + Math.cos(a) * r, .5 + Math.sin(a) * r), s.vida() * (g ? .45 : .22));
            m.setTarget(s.maisPerto(m));
            // what it is worth goes in the sign
            s.conta.put("m" + m.getId(), (double) (g ? -now : now));
            s.level.sendParticles(ParticleTypes.LARGE_SMOKE, m.getX(), m.getY() + .5, m.getZ(), 20, .4, .5, .4, .02);
        }
    }

    // The new rule: nobody watches from outside.
    private static void desce(Sessao s) {
        s.bando.forEach(Mob::discard);
        s.bando.clear();
        s.medidor("lanca", BossEvent.BossBarColor.GREEN);
        s.conta.clear();
        s.conta.put("lanca", s.agora() + (double) LANCA_TICKS);
        Entity f = s.figurantes.remove("madara");
        if (f != null) {
            f.discard();
        }
        Vec3 at = s.palco.pe(s.level, .5, -8);
        Lutador m = s.nasce("madara_luta", ModEntities.MADARA.get(), at, "madara_jogo", s.vida() * 9 * s.porGente(.75), 1);
        s.comBarra(m, BossEvent.BossBarColor.RED);
        s.para(m, 50);
        m.b.introFace = s.maisPerto(m.b);
        s.conta.put("solta", s.agora() + 50.0);
        s.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + .2, at.z, 40, 1.2, .1, 1.2, .05);
        Sons.toca(s.level, at, "incursao_j_pousa", 2.5f, .8f);
        s.fala(m, "desce");
        s.titulo("regra", 0xFF6A4A);
        s.parte(1);
    }

    @Override
    protected void caiu(Sessao s, Lutador l) {
        s.fala(l, "fim");
        super.caiu(s, l);
    }

    @Override
    public Vec3 rasgo(Palco p) {
        return p.em(.5, p.o.getY() + 92, -70);
    }

    @Override
    protected int cor() {
        return 0xFF6A4A;
    }
}
