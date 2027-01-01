// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import java.util.List;

import com.starkinhon.battlegroundsmod.ModEntities;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Lutador;
import com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.Sessao;
import com.starkinhon.battlegroundsmod.world.MapPlaces;
import com.starkinhon.battlegroundsmod.world.NamekGenerator;
import com.starkinhon.battlegroundsmod.world.NamekWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

// "O medo tem nome", in Namekusei's village: several Freezas and only one of them is somebody, Aizen. Hitting the others only breaks glass.
// Piccolo feels which one it is (he goes after him, and a violet reiatsu leaks at his feet: client/fx/nk/CenaMedo). Three right answers
// and the illusion is over: then it is Aizen himself.
public final class MedoTemNome extends Capitulo {
    private static final BlockPos PRACA = new BlockPos(85, 0, -50);
    private static final int MOSTRA = 3, FREEZAS = 6;
    private static final double RODA = 10;
    // kinds of IncursoesFx
    public static final int VIDRO = 0, REVELA = 1;

    public MedoTemNome() {
        super("medo", 34, NamekWorld.LEVEL);
    }

    private static BlockPos centro() {
        return PRACA.atY(NamekGenerator.standing(PRACA.getX(), PRACA.getZ()));
    }

    @Override
    protected Palco palco(ServerLevel level, BlockPos perto, double r) {
        BlockPos o = centro();
        return Math.hypot(perto.getX() - o.getX(), perto.getZ() - o.getZ()) <= r && level.isLoaded(o) && MapPlaces.standing(level, "vila") ? new Palco(o, 0) : null;
    }

    @Override
    protected BlockPos procura(ServerLevel level, BlockPos de) {
        return centro();
    }

    @Override
    protected boolean aberto(ServerPlayer player) {
        return passo(player, "dragonball", 8);
    }

    @Override
    protected double[][] lugares() {
        return new double[][] {{-.6, -3.6}, {1, -3}, {-2.3, -2.7}, {.3, -5}};
    }

    @Override
    protected double[] olha() {
        return new double[] {-6, -12};
    }

    @Override
    protected double perto() {
        return 18;
    }

    @Override
    protected void luta(Sessao s) {
        Lutador p = s.nasce("piccolo", ModEntities.PICCOLO.get(), s.palco.pe(s.level, -2.3, -4.8), "piccolo_aliado", s.vida() * 3, 0);
        s.comBarra(p, BossEvent.BossBarColor.GREEN);
        roda(s);
        s.medidor("ilusao", BossEvent.BossBarColor.PURPLE);
        s.titulo("acha", 0xB78BFF);
    }

    // All of them again, in a ring, with the true one somewhere in it. He is always the first after Piccolo: the clients draw the tell on him.
    private void roda(Sessao s) {
        RandomSource q = s.level.random;
        int certo = q.nextInt(FREEZAS);
        double giro = q.nextDouble() * 6.28;
        for (int i = 0; i < FREEZAS; i++) {
            poe(s, i == 0 ? "certo" : "f" + i, giro + (i == 0 ? certo : i == certo ? 0 : i) * Math.PI * 2 / FREEZAS, true);
        }
        s.parte(0);
        s.conta.put("volta", -1.0);
    }

    private void poe(Sessao s, String nome, double a, boolean junto) {
        double r = junto ? RODA : RODA * .75;
        Vec3 at = s.palco.pe(s.level, .5 + Math.cos(a) * r, .5 + Math.sin(a) * r);
        Lutador l = s.nasce(nome, ModEntities.FREEZA.get(), at, "freeza_ilusao", s.vida() * .5 * s.porGente(.5), 1);
        l.nosJogadores = .5;
        estilhaca(s, at, 0, VIDRO);
    }

    private static void estilhaca(Sessao s, Vec3 at, float yaw, int tipo) {
        PacketDistributor.sendToPlayersNear(s.level, null, at.x, at.y, at.z, 160, new ModPayloads.IncursoesFx(tipo, at.x, at.y, at.z, yaw));
        Sons.toca(s.level, at, tipo == REVELA ? "aizen_kyoka_quebra" : "aizen_kyoka_racha", tipo == REVELA ? 2.5f : 1, 1);
    }

    private static void quebra(Sessao s, Lutador l, int tipo) {
        estilhaca(s, l.b.position(), l.b.yBodyRot, tipo);
        s.tira(l);
    }

    @Override
    protected void caiu(Sessao s, Lutador l) {
        if (l.nome.equals("aizen")) {
            s.fala(l, "aizen_fim");
            super.caiu(s, l);
            return;
        }
        if (!l.nome.equals("certo")) {
            quebra(s, l, VIDRO);
            s.conta.put(l.nome, s.agora() + 90.0);
            return;
        }
        s.medidor += 1.0 / MOSTRA;
        Vec3 at = l.b.position();
        for (Lutador o : List.copyOf(s.lutadores.values())) {
            if (o.lado == 1) {
                quebra(s, o, o == l && s.medidor > .99 ? REVELA : VIDRO);
            }
        }
        s.conta.clear();
        if (s.medidor < .99) {
            s.fala(s.l("piccolo"), "piccolo_" + (s.medidor < .5 ? 1 : 2));
            s.conta.put("volta", s.agora() + 44.0);
            s.parte(1);
            return;
        }
        s.medidor(null, null);
        Lutador a = s.nasce("aizen", ModEntities.AIZEN.get(), at, "aizen_incursao", s.vida() * 5 * s.porGente(.7), 1);
        a.nosJogadores = .7;
        s.comBarra(a, BossEvent.BossBarColor.PURPLE);
        s.para(a, 40);
        a.b.introFace = s.maisPerto(a.b);
        s.conta.put("solta", s.agora() + 40.0);
        s.fala(a, "aizen_mostra");
        s.titulo("aizen", 0xB78BFF);
        s.parte(2);
    }

    @Override
    protected void tick(Sessao s, long t) {
        double agora = s.agora();
        if (s.parte == 2) {
            if (s.conta.getOrDefault("solta", 1e18) <= agora) {
                s.conta.remove("solta");
                s.volta(s.l("aizen"));
            }
            return;
        }
        if (s.parte == 1) {
            if (agora >= s.conta.getOrDefault("volta", 0.0)) {
                roda(s);
            }
            return;
        }
        // the broken ones come back while the true one stands
        for (int i = 1; i < FREEZAS; i++) {
            Double quando = s.conta.get("f" + i);
            if (quando != null && agora >= quando) {
                s.conta.remove("f" + i);
                poe(s, "f" + i, s.level.random.nextDouble() * 6.28, false);
            }
        }
        // Piccolo knows
        if (agora % 30 == 0 && s.l("certo") != null && s.l("piccolo").b.getRandom().nextFloat() < .7f) {
            Lutador p = s.l("piccolo");
            p.b.missionTarget(s.l("certo").b);
            p.troca = s.agora() + 120;
        }
    }

    @Override
    public Vec3 rasgo(Palco p) {
        return p.em(-48, p.o.getY() + 96, -72);
    }

    @Override
    protected int cor() {
        return 0xB78BFF;
    }
}
