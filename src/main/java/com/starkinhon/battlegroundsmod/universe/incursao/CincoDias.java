// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Lutador;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Sessao;
import net.minecraft.world.level.Level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// "Cinco dias na floresta": Byakuya finds the Forest of Death too loud, and his petals close on the clearing in waves. Gaara's sand holds
// each of them: whoever is under his dome when the wall of petals goes by is not touched. Between one and the next is when to strike. From
// half his life on it is the bankai: each wave comes in and goes out again.
public final class CincoDias extends Capitulo {
    // kinds of IncursoesFx: a wave is called (yaw 1: it comes back); the sand that waits for it
    public static final int ONDA = 0, CUPULA = 1;
    public static final double RAIO = 4.6, LONGE = 31, AVISO = 3.6, FECHA = 4.6, VOLTA = 3.4;
    private static final int CALMA = 19 * 20;

    public CincoDias() {
        super("floresta", 34, Level.OVERWORLD);
    }

    // Where the wall is, so many seconds after it was called; under 0: gone.
    public static double muro(double q, boolean dupla) {
        double k = (q - AVISO) / FECHA;
        if (k < 0) {
            return LONGE;
        }
        if (k <= 1) {
            return LONGE * (1 - k);
        }
        k = (q - AVISO - FECHA) / VOLTA;
        return dupla && k <= 1 ? LONGE * k : -1;
    }

    public static double dura(boolean dupla) {
        return AVISO + FECHA + (dupla ? VOLTA : 0) + .4;
    }

    @Override
    protected Palco palco(ServerLevel level, BlockPos perto, double r) {
        BlockPos o = Lugares.Onde.MORTE.aqui(level, perto);
        return o != null && Math.hypot(perto.getX() - o.getX(), perto.getZ() - o.getZ()) <= r && level.isLoaded(o) ? palco(o, 0) : null;
    }

    @Override
    protected BlockPos procura(ServerLevel level, BlockPos de) {
        return Lugares.Onde.MORTE.longe(level, de);
    }

    @Override
    protected boolean aberto(ServerPlayer player) {
        return passo(player, "naruto", 3);
    }

    @Override
    protected double[][] lugares() {
        return new double[][] {{.5, 8}, {2.5, 9.2}, {4.3, 8.4}, {3.6, 10.8}};
    }

    @Override
    protected double[] olha() {
        return new double[] {.5, -20};
    }

    @Override
    protected int arena() {
        return 36;
    }

    @Override
    protected void luta(Sessao s) {
        Lutador g = s.nasce("gaara", ModEntities.GAARA.get(), s.palco.pe(s.level, -2.2, 6.4), "gaara_aliado", s.vida() * 3, 0);
        Lutador b = s.nasce("byakuya", ModEntities.BYAKUYA.get(), s.palco.pe(s.level, .5, -9), "byakuya_incursao", s.vida() * 8 * s.porGente(.75), 1);
        b.nosJogadores = .7;
        s.comBarra(g, BossEvent.BossBarColor.GREEN);
        s.comBarra(b, BossEvent.BossBarColor.PINK);
        s.medidor("petalas", BossEvent.BossBarColor.WHITE);
        s.conta.put("chama", s.agora() + 12.0 * 20);
        s.titulo("capitao", 0xF7A8C4);
    }

    @Override
    protected void tick(Sessao s, long t) {
        long now = s.agora();
        Lutador g = s.l("gaara"), b = s.l("byakuya");
        Double onda = s.conta.get("onda");
        if (onda == null) {
            double falta = s.conta.get("chama") - now;
            s.medidor = Math.max(0, Math.min(1, 1 - falta / CALMA));
            if (s.parte == 0 && b.b.getHealth() < b.b.getMaxHealth() * .5f) {
                s.parte(1);
                s.fala(b, "bankai_fala");
                Sons.toca(s.level, b.b.position(), "byakuya_bankai_ergue", 2, 1);
                s.titulo("bankai", 0xF7A8C4);
                s.conta.put("chama", now + 50.0);
            }
            // never in the middle of somebody else's blow
            if (falta <= 0 && (!Freeze.isFrozen(b.b) && !Freeze.isFrozen(g.b) || falta < -60)) {
                chama(s, g, b);
            }
            return;
        }
        boolean dupla = s.parte > 0;
        double q = (now - onda) / 20, raio = muro(q, dupla);
        s.medidor = 1;
        Vec3 o = s.palco.em(.5, s.palco.o.getY(), .5), areia = g.b.position();
        if (q >= AVISO && raio >= 0) {
            for (ServerPlayer p : s.dePe()) {
                double d = Math.hypot(p.getX() - o.x, p.getZ() - o.z);
                boolean volta = q > AVISO + FECHA;
                String k = (volta ? "v" : "i") + p.getId();
                boolean passou = volta ? d < raio : d > raio;
                if (passou && s.conta.putIfAbsent(k, 1.0) == null && !(Math.hypot(p.getX() - areia.x, p.getZ() - areia.z) < RAIO && Math.abs(p.getY() - areia.y) < 5)) {
                    p.hurt(s.level.damageSources().magic(), p.getMaxHealth() * .24f);
                    p.push((o.x - p.getX()) * .03, .35, (o.z - p.getZ()) * .03);
                    p.hurtMarked = true;
                    Sons.toca(s.level, p.position(), "byakuya_senbon_corta", 1.5f, 1);
                    s.level.sendParticles(ParticleTypes.CHERRY_LEAVES, p.getX(), p.getY() + 1.2, p.getZ(), 30, .5, .8, .5, .1);
                }
            }
        }
        if (q >= dura(dupla)) {
            s.conta.keySet().removeIf(k -> k.matches("[vi]-?\\d+"));
            s.conta.remove("onda");
            s.conta.put("chama", now + (double) CALMA);
            s.volta(g);
            s.volta(b);
            Sons.toca(s.level, areia, "gaara_solta", 1.5f, 1);
            s.conta.merge("quantas", 1.0, Double::sum);
        }
    }

    private static void chama(Sessao s, Lutador g, Lutador b) {
        boolean dupla = s.parte > 0;
        int dura = (int) (dura(dupla) * 20) + 5;
        // the sand has to be inside the clearing
        if (s.palco.longe(g.b.getX(), g.b.getZ()) > 20) {
            Vec3 at = s.palco.pe(s.level, 5.5, 6.5);
            g.b.teleportTo(at.x, at.y, at.z);
        }
        Vec3 chao = new Vec3(g.b.getX(), s.palco.chao(s.level, g.b.getX(), g.b.getZ()), g.b.getZ());
        s.para(g, dura);
        s.para(b, dura);
        b.b.introFace = g.b;
        s.conta.put("onda", (double) s.agora());
        PacketDistributor.sendToPlayersNear(s.level, null, chao.x, chao.y, chao.z, 160, new ModPayloads.IncursoesFx(ONDA, chao.x, chao.y, chao.z, dupla ? 1 : 0));
        PacketDistributor.sendToPlayersNear(s.level, null, chao.x, chao.y, chao.z, 160, new ModPayloads.IncursoesFx(CUPULA, g.b.getX(), g.b.getY(), g.b.getZ(), dupla ? 1 : 0));
        Sons.toca(s.level, b.b.position(), "byakuya_senbon_solta", 2.5f, 1);
        Sons.toca(s.level, chao, "gaara_escudo", 2, 1);
        s.fala(b, "chire");
        if (s.conta.getOrDefault("quantas", 0.0) < 2) {
            s.titulo("abrigo", 0xE2C48A);
        }
        s.fala(g, "aqui");
    }

    @Override
    protected void caiu(Sessao s, Lutador l) {
        s.fala(l, "fim");
        super.caiu(s, l);
    }

    @Override
    public Vec3 rasgo(Palco p) {
        return p.em(-30, p.o.getY() + 88, -62);
    }

    @Override
    protected int cor() {
        return 0xF7A8C4;
    }
}
