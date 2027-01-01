// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Lutador;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Sessao;
import net.minecraft.world.level.Level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// "A ponte na névoa": a black ship comes out of a crack over the sea and stops beside the bridge. His men climb first and nobody sees them,
// only hears them on the planks; then the fog opens and Barba Negra jumps down himself. Twice he makes the sea shake, and the bridge falls
// span by span from its ends in: there is less and less floor to fight on.
public final class PonteNaNevoa extends Capitulo {
    // kinds of IncursoesFx: a slice of the bridge going down; he lands
    public static final int QUEDA = 0, POUSO = 1;
    // the ship: its middle and the water's block, from the place's middle
    public static final int NAVIO_X = -10, NAVIO_Y = -11, NAVIO_Z = 21;
    // where it still stands at each part: half of its length
    private static final int[] SOBRA = {78, 39, 13};
    private static final int[] PILARES = {-65, -39, -13, 13, 39, 65};
    private static final int ONDA = 60 * 20;

    public PonteNaNevoa() {
        super("nevoa", 34, Level.OVERWORLD);
    }

    @Override
    protected Palco palco(ServerLevel level, BlockPos perto, double r) {
        BlockPos o = Lugares.Onde.NEVOA.aqui(level, perto);
        return o != null && Math.hypot(perto.getX() - o.getX(), perto.getZ() - o.getZ()) <= r && level.isLoaded(o) ? palco(o, 0) : null;
    }

    @Override
    protected BlockPos procura(ServerLevel level, BlockPos de) {
        return Lugares.Onde.NEVOA.longe(level, de);
    }

    @Override
    protected boolean aberto(ServerPlayer player) {
        return passo(player, "naruto", 4);
    }

    @Override
    protected double[][] lugares() {
        return new double[][] {{.5, .5}, {-1.6, -1.4}, {-1.8, 2}, {-3.6, .2}};
    }

    @Override
    protected double[] olha() {
        return new double[] {20, .5};
    }

    @Override
    protected int raio() {
        return 82;
    }

    @Override
    protected int arena() {
        return 60;
    }

    @Override
    protected void luta(Sessao s) {
        for (var e : Navio.blocos().entrySet()) {
            BlockPos p = e.getKey();
            s.level.setBlock(s.palco.bloco(p.getX() + NAVIO_X, s.palco.o.getY() + NAVIO_Y + p.getY(), p.getZ() + NAVIO_Z), e.getValue(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        Vec3 trono = s.palco.em(NAVIO_X + 15.5, s.palco.o.getY() + NAVIO_Y + Navio.CASTELO + 1, NAVIO_Z - 2.5);
        s.figura("barba", ModEntities.BARBA_NEGRA.get(), trono, s.palco.em(.5, trono.y, .5));
        Lutador k = s.nasce("kakashi", ModEntities.KAKASHI.get(), s.palco.pe(s.level, 1.8, 2.4), "kakashi_aliado", s.vida() * 3, 0);
        s.comBarra(k, BossEvent.BossBarColor.GREEN);
        s.medidor("piratas", BossEvent.BossBarColor.WHITE);
        s.conta.put("sobra", (double) SOBRA[0]);
        onda(s, 1);
        s.titulo("ouve", 0xC9D6DE);
    }

    private static void onda(Sessao s, int qual) {
        int n = (int) Math.round((qual == 1 ? 5 : 7) * s.porGente(.6));
        for (int i = 0; i < n; i++) {
            double x = (i % 2 == 0 ? 1 : -1) * (15 + s.level.random.nextDouble() * 9), z = -4 + s.level.random.nextDouble() * 8;
            Mob m = s.capanga(ModEntities.PIRATA.get(), s.palco.pe(s.level, x, z), s.vida() * .45);
            m.setTarget(s.maisPerto(m));
        }
        s.conta.put("onda", (double) qual);
        s.conta.put("quantos", (double) n);
        s.conta.put("limite", s.agora() + (double) ONDA);
    }

    @Override
    protected void tick(Sessao s, long t) {
        if (s.parte == 0) {
            piratas(s);
        } else {
            Lutador b = s.l("barba");
            double v = b == null || b.foi ? 1 : b.b.getHealth() / b.b.getMaxHealth();
            if (s.parte == 1 && v < .62 || s.parte == 2 && v < .32) {
                s.parte(s.parte + 1);
                s.fala(b, "treme" + (s.parte - 1));
                Sons.toca(s.level, b.b.position(), "barbanegra_terremoto_estoura", 3, .8f);
                s.conta.put("ate", (double) SOBRA[s.parte - 1]);
                s.titulo("cai", 0xE6EDF2);
            }
            derruba(s);
        }
        agua(s);
    }

    private static void piratas(Sessao s) {
        long now = s.agora();
        for (Mob m : s.bando) {
            if (!(m.getTarget() instanceof ServerPlayer) && now % 20 == 0) {
                m.setTarget(s.maisPerto(m));
            }
            // heard before they are seen
            if ((now + m.getId() * 7L) % 14 == 0 && m.getDeltaMovement().horizontalDistanceSqr() > .0005) {
                s.level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.WOOD_STEP, SoundSource.HOSTILE, 1.6f, .7f + (m.getId() % 5) * .06f);
            }
        }
        boolean primeira = s.conta.get("onda") == 1;
        s.medidor = (primeira ? 0 : .5) + .5 * (1 - s.bando.size() / s.conta.get("quantos"));
        if (!s.bando.isEmpty() && now < s.conta.get("limite")) {
            return;
        }
        s.bando.forEach(Mob::discard);
        s.bando.clear();
        if (primeira) {
            onda(s, 2);
            s.fala(s.l("kakashi"), "mais");
            return;
        }
        // the fog opens, and he comes himself
        s.medidor(null, null);
        var f = s.figurantes.remove("barba");
        if (f != null) {
            f.discard();
        }
        Vec3 at = s.palco.pe(s.level, 7.5, .5);
        Lutador b = s.nasce("barba", ModEntities.BARBA_NEGRA.get(), at, "barbanegra_incursao", s.vida() * 8 * s.porGente(.75), 1);
        b.nosJogadores = .7;
        b.b.introFace = s.maisPerto(b.b);
        s.comBarra(b, BossEvent.BossBarColor.PURPLE);
        s.para(b, 40);
        s.conta.put("solta", now + 40.0);
        s.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + .2, at.z, 50, 1.2, .1, 1.2, .12);
        PacketDistributor.sendToPlayersNear(s.level, null, at.x, at.y, at.z, 160, new ModPayloads.IncursoesFx(POUSO, at.x, at.y, at.z, 0));
        Sons.toca(s.level, at, "barbanegra_chao_soco", 2.5f, .9f);
        s.fala(b, "chega");
        s.titulo("barba", 0xB48CFF);
        s.parte(1);
    }

    // Two slices a tick, from both ends in, down to where it holds; the pillars stay in the water.
    private static void derruba(Sessao s) {
        if (s.conta.getOrDefault("solta", 1e18) <= s.agora()) {
            s.conta.remove("solta");
            s.volta(s.l("barba"));
        }
        double sobra = s.conta.get("sobra"), ate = s.conta.getOrDefault("ate", sobra);
        if (sobra <= ate) {
            return;
        }
        int x = (int) sobra;
        s.conta.put("sobra", sobra - 1);
        for (int l = -1; l <= 1; l += 2) {
            fatia(s, x * l);
        }
    }

    // What is left of the bridge holds: only he brings it down.
    @Override
    protected boolean firme(Sessao s, BlockPos b) {
        int y = b.getY() - s.palco.o.getY();
        return y < -12 || y <= 0 && y >= -9 && Math.abs(b.getZ() - s.palco.o.getZ()) <= 8 && Math.abs(b.getX() - s.palco.o.getX()) <= 80
                && s.level.getBlockState(b).getFluidState().isEmpty();
    }

    private static void fatia(Sessao s, int x) {
        Incursoes.mexe(() -> corta(s, x));
    }

    private static void corta(Sessao s, int x) {
        boolean pilar = false;
        for (int q : PILARES) {
            pilar |= Math.abs(x - q) <= 3;
        }
        List<BlockPos> sai = new ArrayList<>();
        int o = s.palco.o.getY();
        for (int z = -10; z <= 10; z++) {
            for (int y = pilar ? -2 : -9; y <= 14; y++) {
                BlockPos p = s.palco.bloco(x, o + y, z);
                BlockState b = s.level.getBlockState(p);
                if (!b.isAir() && b.getFluidState().isEmpty()) {
                    sai.add(p);
                }
            }
        }
        for (BlockPos p : sai) {
            s.level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        }
        if (!sai.isEmpty()) {
            Vec3 at = s.palco.em(x + .5, o, .5);
            PacketDistributor.sendToPlayersNear(s.level, null, at.x, at.y, at.z, 200, new ModPayloads.IncursoesFx(QUEDA, at.x, at.y, at.z, 0));
            if (x % 6 == 0) {
                Sons.toca(s.level, at, "incursao_j_racha", 2, .8f + s.level.random.nextFloat() * .3f);
            }
        }
    }

    // The water does not let go: who falls in it is pulled out, hurt, to where there is still a bridge.
    private static void agua(Sessao s) {
        int o = s.palco.o.getY();
        for (ServerPlayer p : s.dePe()) {
            if (p.getY() > o - 7.5) {
                s.conta.remove("agua" + p.getId());
                continue;
            }
            if (s.conta.merge("agua" + p.getId(), 1.0, Double::sum) > 24) {
                s.conta.remove("agua" + p.getId());
                Vec3 at = s.palco.pe(s.level, .5, .5);
                p.teleportTo(at.x, at.y + .1, at.z);
                p.fallDistance = 0;
                p.hurt(s.level.damageSources().drown(), p.getMaxHealth() * .08f);
                Sons.toca(s.level, at, "kakashi_puf", 1.5f, 1);
                s.level.sendParticles(ParticleTypes.POOF, at.x, at.y + 1, at.z, 24, .4, .8, .4, .04);
            }
        }
        for (Lutador l : s.lutadores.values()) {
            if (!l.foi && !l.parado && l.b.getY() < o - 6 && !com.starkinhon.battlegroundsmod.combat.Freeze.isFrozen(l.b)) {
                Vec3 at = s.palco.pe(s.level, l.nome.equals("barba") ? 6.5 : -5.5, .5);
                l.b.teleportTo(at.x, at.y + .1, at.z);
                s.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + .5, at.z, 40, .5, .6, .5, .2);
            }
        }
        for (Mob m : s.bando) {
            if (m.getY() < o - 6) {
                Vec3 at = s.palco.pe(s.level, m.getX() - s.palco.o.getX() > 0 ? 14.5 : -14.5, .5);
                m.teleportTo(at.x, at.y + .1, at.z);
            }
        }
    }

    @Override
    protected void caiu(Sessao s, Lutador l) {
        s.fala(l, "fim");
        for (ServerPlayer p : s.dePe()) {
            if (p.getY() < s.palco.o.getY() - 6) {
                Vec3 at = s.palco.pe(s.level, .5, .5);
                p.teleportTo(at.x, at.y + .1, at.z);
                p.fallDistance = 0;
            }
        }
        super.caiu(s, l);
    }

    @Override
    public Vec3 rasgo(Palco p) {
        return p.em(96, p.o.getY() + 20, 62);
    }

    @Override
    protected int cor() {
        return 0xB48CFF;
    }
}
