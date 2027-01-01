// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Lutador;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Sessao;
import net.minecraft.world.level.Level;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// "Freeza sobre a Folha": his ship comes through the crack and stops over the village's square. The fight is up on its hull: all the time he
// is left alone his finger goes down to the village, every blow he takes pulls it back; when it points, Gohan down there hits the ball away
// and the ship shakes under everybody. Beaten, he takes the ship and goes.
public final class FreezaSobreFolha extends Capitulo {
    // the middle of this place is on the hull, so much over the square
    public static final int ALTO = 67, CASCO = -25;
    // kinds of IncursoesFx: a ball falls on the village; the ship goes
    public static final int BOLA = 0, VAI = 1;
    private static final double APONTA = 42 * 20;
    private static final double[][] EM_CIMA = {{-9, 24}, {-11, 26}, {-12, 22}, {-14, 25}};

    public FreezaSobreFolha() {
        super("freeza", 34, Level.OVERWORLD);
    }

    @Override
    protected Palco palco(ServerLevel level, BlockPos perto, double r) {
        BlockPos o = Lugares.Onde.FOLHA.aqui(level, perto);
        return o != null && Math.hypot(perto.getX() - o.getX(), perto.getZ() - o.getZ()) <= r && level.isLoaded(o) ? palco(o.above(ALTO), 0) : null;
    }

    @Override
    protected BlockPos procura(ServerLevel level, BlockPos de) {
        return Lugares.Onde.FOLHA.longe(level, de);
    }

    @Override
    protected boolean aberto(ServerPlayer player) {
        return passo(player, "naruto", 8);
    }

    @Override
    protected double altura() {
        return 110;
    }

    @Override
    protected double[][] lugares() {
        return new double[][] {{.5, 8}, {2.5, 9.2}, {4.3, 8.6}, {3.4, 11}};
    }

    @Override
    protected double[] olha() {
        return new double[] {.5, -20};
    }

    @Override
    protected int arena() {
        return 37;
    }

    private static Vec3 praca(Sessao s, double x, double z) {
        return s.palco.pe(s.level, x, z, s.palco.o.getY() - ALTO, 7);
    }

    @Override
    protected Vec3 fora(Sessao s) {
        return praca(s, .5, 26);
    }

    // His blasts do not open the hull: the fight stays on top of it.
    @Override
    protected boolean firme(Sessao s, BlockPos b) {
        return Nave.blocos().containsKey(b.offset(-s.palco.o.getX(), -s.palco.o.getY() - CASCO, -s.palco.o.getZ()));
    }

    // Thousands of blocks at once stop the picture for a moment: its real hull comes a little each tick, behind the one the cutscene shows.
    public static final double MONTA = 31;

    private static void poe(Sessao s, int de, int ate, boolean tem) {
        List<Map.Entry<BlockPos, BlockState>> l = Nave.lista();
        Incursoes.mexe(() -> {
            for (int i = Math.max(0, de); i < Math.min(ate, l.size()); i++) {
                BlockPos b = l.get(i).getKey();
                s.level.setBlock(s.palco.bloco(b.getX(), s.palco.o.getY() + CASCO + b.getY(), b.getZ()), tem ? l.get(i).getValue() : Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            }
        });
    }

    @Override
    protected void cena(Sessao s, long t, boolean pulou) {
        int de = s.conta.getOrDefault("casco", 0.0).intValue(), n = Nave.lista().size();
        double k = pulou ? 1 : (t - MONTA * 20) / (ticks() - 4 - MONTA * 20);
        int ate = (int) Math.ceil(n * Math.max(0, Math.min(1, k)));
        if (ate > de) {
            poe(s, de, ate, true);
            s.conta.put("casco", (double) ate);
        }
    }

    // It goes: the real one from below up, in half a second, while the one that flies away leaves from the same spot.
    private static void some(Sessao s) {
        int n = Nave.lista().size(), cada = n / 10 + 1;
        for (int i = 0; i * cada < n; i++) {
            int de = i * cada;
            if (i == 0) {
                poe(s, 0, cada, false);
            } else {
                Tasks.later(i, () -> {
                    // once the spot is put back there is nothing of it left to take
                    if (Incursoes.gravando(s.level, s.palco.o)) {
                        poe(s, de, de + cada, false);
                    }
                });
            }
        }
        s.palco.esquece();
    }

    @Override
    protected void luta(Sessao s) {
        cena(s, ticks(), true);
        s.palco.esquece();
        int i = 0;
        for (ServerPlayer p : s.todos()) {
            double[] l = EM_CIMA[i++ % EM_CIMA.length];
            Vec3 at = s.palco.pe(s.level, l[0], l[1]);
            p.connection.teleport(at.x, at.y + .1, at.z, -90, 0);
            p.fallDistance = 0;
        }
        s.figura("gohan", ModEntities.NPC_GOHAN.get(), praca(s, .5, 3), praca(s, .5, 30));
        Lutador k = s.nasce("kakashi", ModEntities.KAKASHI.get(), s.palco.pe(s.level, -7, 27), "kakashi_aliado", s.vida() * 3, 0);
        Lutador f = s.nasce("freeza", ModEntities.FREEZA.get(), s.palco.pe(s.level, 9, 24), "freeza_folha", s.vida() * 8 * s.porGente(.75), 1);
        f.nosJogadores = .7;
        s.comBarra(k, BossEvent.BossBarColor.GREEN);
        s.comBarra(f, BossEvent.BossBarColor.PURPLE);
        s.medidor("dedo", BossEvent.BossBarColor.RED);
        s.conta.put("tinha", (double) f.b.getHealth());
        s.titulo("casco", 0xC79BFF);
    }

    @Override
    protected void tick(Sessao s, long t) {
        long now = s.agora();
        Lutador f = s.l("freeza");
        double vida = f.b.getHealth(), perdeu = Math.max(0, s.conta.get("tinha") - vida) / f.b.getMaxHealth();
        s.conta.put("tinha", vida);
        s.medidor = Math.max(0, s.medidor + (s.parte == 0 ? 1 : 1.35) / APONTA - perdeu * 3.2);
        if (s.parte == 0 && vida < f.b.getMaxHealth() * .5) {
            s.parte(1);
            s.fala(f, "furia");
        }
        if (s.medidor >= 1) {
            s.medidor = 0;
            Vec3 de = f.b.position(), ate = praca(s, .5, 3);
            PacketDistributor.sendToPlayersNear(s.level, null, de.x, de.y, de.z, 240, new ModPayloads.IncursoesFx(BOLA, de.x, de.y, de.z, 0));
            Sons.toca(s.level, de, "freeza_nova_lanca", 3, 1);
            s.fala(f, "tiro" + (1 + s.level.random.nextInt(2)));
            s.conta.put("bate", now + 26.0);
            s.titulo("bola", 0xFF6A5A);
        }
        if (s.conta.getOrDefault("bate", 1e18) <= now) {
            s.conta.remove("bate");
            s.falaDe("gohan", "gohan", 0x9AD6FF);
            Sons.toca(s.level, s.palco.em(.5, s.palco.o.getY(), 20), "incursao_j_explode", 3, .8f);
            for (ServerPlayer p : s.dePe()) {
                p.hurt(s.level.damageSources().magic(), p.getMaxHealth() * .16f);
                p.push((s.level.random.nextDouble() - .5) * .8, .7, (s.level.random.nextDouble() - .5) * .8);
                p.hurtMarked = true;
            }
        }
        // who falls off the ship is brought back by Gohan
        for (ServerPlayer p : s.dePe()) {
            if (p.getY() < s.palco.o.getY() - 20) {
                volta(s, p, -6);
                p.hurt(s.level.damageSources().magic(), p.getMaxHealth() * .08f);
            }
        }
        for (Lutador l : s.lutadores.values()) {
            if (!l.foi && l.b.getY() < s.palco.o.getY() - 20 && !com.starkinhon.battlegroundsmod.combat.Freeze.isFrozen(l.b)) {
                volta(s, l.b, 6);
            }
        }
    }

    private static void volta(Sessao s, net.minecraft.world.entity.LivingEntity e, double x) {
        Vec3 at = s.palco.em(x, 0, 24);
        int y = s.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(at.x), (int) Math.floor(at.z));
        e.teleportTo(at.x, Math.max(y, s.palco.o.getY() - 8) + .1, at.z);
        e.fallDistance = 0;
        Sons.toca(s.level, e.position(), "incursao_j_voa", 1, 1.2f);
    }

    @Override
    protected void caiu(Sessao s, Lutador l) {
        s.fala(l, "fim");
        super.caiu(s, l);
        // the ship leaves from under them: everybody is down in the square again, looking up
        some(s);
        int i = 0;
        for (ServerPlayer p : s.todos()) {
            Vec3 at = praca(s, .5 + 2 * (i++ % 4), 20);
            p.teleportTo(s.level, at.x, at.y + .1, at.z, 180, -50);
            p.fallDistance = 0;
        }
        Lutador k = s.l("kakashi");
        Vec3 at = praca(s, -3, 17);
        k.b.teleportTo(at.x, at.y, at.z);
        Vec3 o = s.palco.em(.5, s.palco.o.getY(), .5);
        PacketDistributor.sendToPlayersNear(s.level, null, o.x, o.y, o.z, 240, new ModPayloads.IncursoesFx(VAI, o.x, o.y, o.z, 0));
        Sons.toca(s.level, o, "incursao_j_nave", 4, 1.1f);
    }

    @Override
    public Vec3 rasgo(Palco p) {
        return p.em(.5, p.o.getY() + 78, -60);
    }

    @Override
    protected int cor() {
        return 0xC79BFF;
    }
}
