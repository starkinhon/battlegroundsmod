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
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// "Os dois reis", in the crater: Sukuna and Gilgamesh came by the same crack and each one says the volcano is his. They fight each other as
// much as the players, and the volcano answers both: every so often its lava covers the whole floor, and only who is up on one of the
// giant swords stuck in it does not burn. When one of them has had enough Sukuna leaves laughing, and the King of Heroes is left, angry.
public final class DoisReis extends Capitulo {
    // kinds of IncursoesFx: the lava starts to climb; a sword falls (yaw: its quarter turns)
    public static final int LAVA = 0, ARMA = 1;
    // the lava, in seconds since it began to climb, over where a body stands
    public static final double FUNDO = -12.1, CHEIA = .62, SOBE = 30, COBRE = 31.6, DESCE = 38.6, CICLO = 41.5;
    private static final double AVISA = 23;
    // how long a sword is in the air
    public static final int QUEDA = 16;
    private static final int[][] CRAVA = {{-17, -6, 0}, {6, 17, 3}, {17, 5, 2}, {-5, -17, 1}, {-15, 9, 0}, {14, -10, 2}};

    public DoisReis() {
        super("reis", 34, Level.OVERWORLD);
    }

    public static double altura(double q) {
        if (q < SOBE) {
            return Mth.lerp(Math.pow(Math.max(0, q / SOBE), 1.4), FUNDO, -.9);
        }
        double k = q < DESCE ? Math.min(1, (q - SOBE) / (COBRE - SOBE)) : 1 - Math.min(1, (q - DESCE) / (CICLO - DESCE));
        k = k * k * (3 - 2 * k);
        return Mth.lerp(k, q < DESCE ? -.9 : FUNDO, CHEIA);
    }

    @Override
    protected Palco palco(ServerLevel level, BlockPos perto, double r) {
        BlockPos o = Lugares.Onde.JOGO.aqui(level, perto);
        return o != null && Math.hypot(perto.getX() - o.getX(), perto.getZ() - o.getZ()) <= r && level.isLoaded(o) ? palco(o, 0) : null;
    }

    @Override
    protected BlockPos procura(ServerLevel level, BlockPos de) {
        return Lugares.Onde.JOGO.longe(level, de);
    }

    @Override
    protected boolean aberto(ServerPlayer player) {
        return passo(player, "jujutsu", 6);
    }

    @Override
    protected double[][] lugares() {
        return new double[][] {{.5, 10}, {2.5, 11}, {-1.7, 11.2}, {4.3, 12.4}};
    }

    @Override
    protected double[] olha() {
        return new double[] {.5, -20};
    }

    @Override
    protected int arena() {
        return 30;
    }

    @Override
    protected void luta(Sessao s) {
        Lutador u = s.nasce("sukuna", ModEntities.SUKUNA.get(), s.palco.pe(s.level, -9, -5), "sukuna_rei", s.vida() * 5.5 * s.porGente(.7), 1);
        Lutador g = s.nasce("gilgamesh", ModEntities.GILGAMESH.get(), s.palco.pe(s.level, 10, -5), "gilgamesh_rei", s.vida() * 5.5 * s.porGente(.7), 2);
        u.nosJogadores = g.nosJogadores = .45;
        s.comBarra(u, BossEvent.BossBarColor.RED);
        s.comBarra(g, BossEvent.BossBarColor.YELLOW);
        s.medidor("lava", BossEvent.BossBarColor.WHITE);
        s.titulo("reis", 0xFFB347);
        cai(s, 1);
        cai(s, 3);
        ciclo(s);
    }

    private static void ciclo(Sessao s) {
        s.conta.put("ciclo", (double) s.agora());
        s.conta.remove("avisou");
        fx(s, LAVA, s.palco.em(.5, s.palco.o.getY(), .5), 0);
    }

    private static void fx(Sessao s, int tipo, Vec3 at, float yaw) {
        PacketDistributor.sendToPlayersNear(s.level, null, at.x, at.y, at.z, 200, new ModPayloads.IncursoesFx(tipo, at.x, at.y, at.z, yaw));
    }

    private static void cai(Sessao s, int qual) {
        int[] c = CRAVA[qual];
        BlockPos p = s.palco.bloco(c[0], s.palco.o.getY(), c[1]);
        fx(s, ARMA, Vec3.atLowerCornerOf(p), c[2] + s.palco.rot);
        Sons.toca(s.level, Vec3.atCenterOf(p), "gilgamesh_c_queda", 2, .8f);
        s.conta.put("arma" + qual, s.agora() + (double) QUEDA);
    }

    // The giant swords are the only floor when the lava comes: nothing breaks them.
    @Override
    protected boolean firme(Sessao s, BlockPos b) {
        for (int i = 0; i < CRAVA.length; i++) {
            int[] c = CRAVA[i];
            if (s.conta.containsKey("posta" + i) && Arma.blocos(c[2] + s.palco.rot).containsKey(b.subtract(s.palco.bloco(c[0], s.palco.o.getY(), c[1])))) {
                return true;
            }
        }
        return false;
    }

    private static void crava(Sessao s, int qual) {
        Incursoes.mexe(() -> finca(s, qual));
    }

    private static void finca(Sessao s, int qual) {
        s.conta.put("posta" + qual, 1.0);
        int[] c = CRAVA[qual];
        int giro = c[2] + s.palco.rot;
        BlockPos o = s.palco.bloco(c[0], s.palco.o.getY(), c[1]);
        for (var e : Arma.blocos(giro).entrySet()) {
            s.level.setBlock(o.offset(e.getKey()), e.getValue(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        Conserto.livra(s.level);
        Vec3 at = Vec3.atCenterOf(o);
        Sons.toca(s.level, at, "gilgamesh_crava", 2.5f, .7f);
        s.level.sendParticles(ParticleTypes.LAVA, at.x, at.y + .5, at.z, 20, 1, .3, 1, .1);
        s.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + .5, at.z, 20, 1.5, .2, 1.5, .03);
    }

    @Override
    protected void tick(Sessao s, long t) {
        long now = s.agora();
        for (int i = 0; i < CRAVA.length; i++) {
            if (s.conta.getOrDefault("arma" + i, 1e18) <= now) {
                s.conta.remove("arma" + i);
                crava(s, i);
            }
        }
        double q = (now - s.conta.get("ciclo")) / 20;
        s.medidor = q < SOBE ? q / SOBE : q < DESCE ? 1 : Math.max(0, 1 - (q - DESCE) / (CICLO - DESCE));
        if (q >= AVISA && s.conta.putIfAbsent("avisou", 1.0) == null) {
            // new swords where there is none whole, before it covers all
            int de = s.level.random.nextInt(CRAVA.length);
            for (int i = 0, n = 0; i < CRAVA.length && n < 3; i++) {
                int k = (de + i) % CRAVA.length;
                if (!inteira(s, k)) {
                    cai(s, k);
                    n++;
                }
            }
            s.titulo("sobe", 0xFF7A2A);
            Sons.toca(s.level, s.palco.em(.5, s.palco.o.getY(), .5), "incursao_j_arrasta", 3, .6f);
        }
        if (q >= CICLO) {
            ciclo(s);
        }
        double y = s.palco.o.getY() + altura(q);
        for (ServerPlayer p : s.dePe()) {
            if (p.getY() < y - .05) {
                p.setRemainingFireTicks(40);
                p.setDeltaMovement(p.getDeltaMovement().multiply(.7, 1, .7));
                if (now % 10 == 0) {
                    p.hurt(s.level.damageSources().lava(), p.getMaxHealth() * .055f);
                }
            }
        }
        // who falls off the island comes back up to it, burnt
        for (ServerPlayer p : s.dePe()) {
            if (p.getY() > s.palco.o.getY() - 7.5) {
                s.conta.remove("poco" + p.getId());
            } else if (s.conta.merge("poco" + p.getId(), 1.0, Double::sum) > 24) {
                s.conta.remove("poco" + p.getId());
                Vec3 at = s.palco.pe(s.level, .5, 8.5);
                p.teleportTo(at.x, at.y + .1, at.z);
                p.fallDistance = 0;
                p.clearFire();
                p.hurt(s.level.damageSources().lava(), p.getMaxHealth() * .08f);
            }
        }
        if (s.conta.getOrDefault("solta", 1e18) <= now) {
            s.conta.remove("solta");
            s.volta(s.l("gilgamesh"));
        }
        if (s.parte == 0 && (s.l("sukuna").b.getHealth() < s.l("sukuna").b.getMaxHealth() * .42f || s.l("gilgamesh").b.getHealth() < s.l("gilgamesh").b.getMaxHealth() * .42f)) {
            so(s);
        }
    }

    private static boolean inteira(Sessao s, int qual) {
        int[] c = CRAVA[qual];
        BlockPos o = s.palco.bloco(c[0], s.palco.o.getY(), c[1]);
        int tem = 0, todos = 0;
        for (var e : Arma.blocos(c[2] + s.palco.rot).entrySet()) {
            todos++;
            tem += s.level.getBlockState(o.offset(e.getKey())).getBlock() == e.getValue().getBlock() ? 1 : 0;
        }
        return tem > todos * .8;
    }

    // Sukuna had his fun; the other one is left.
    private static void so(Sessao s) {
        Lutador u = s.l("sukuna"), g = s.l("gilgamesh");
        s.fala(u, "sukuna_sai");
        s.recua(u);
        s.refaz(g, "gilgamesh_furia", s.vida() * 5 * s.porGente(.7), 1);
        s.para(g, 50);
        g.b.introFace = u.b;
        s.conta.put("solta", s.agora() + 50.0);
        s.titulo("so", 0xFFD84A);
        s.parte(1);
    }

    @Override
    protected void caiu(Sessao s, Lutador l) {
        if (s.parte == 0) {
            so(s);
            return;
        }
        s.fala(l, "fim");
        super.caiu(s, l);
    }

    @Override
    public Vec3 rasgo(Palco p) {
        return p.em(.5, p.o.getY() + 95, -58);
    }

    @Override
    protected int cor() {
        return 0xFFB347;
    }
}
