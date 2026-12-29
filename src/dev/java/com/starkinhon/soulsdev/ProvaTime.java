package com.starkinhon.soulsdev;

import java.lang.reflect.Field;
import java.util.Map;

import com.starkinhon.battlegroundsmod.challenge.ArenaParty;
import com.starkinhon.battlegroundsmod.challenge.X1;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Prova da luta de equipe do Modo X1 (2v2 e 3v3): comeca uma sem passar pelas telas, com bots nas outras vagas, e conta no log
// ([x1time]) a cada 2 s a vida, o alvo e o dano de cada um, e qualquer golpe que machuque um aliado.
public final class ProvaTime {
    private static ServerPlayer eu;
    private static int fogo;

    private ProvaTime() {
    }

    static void comeca(ServerPlayer p, String arena, String times) {
        eu = p;
        fogo = 0;
        String[] almas = times.replace(";", ",").split(",");
        X1.act(p, X1.TEAM, "" + almas.length / 2, "", "");
        for (int k = 0; k < almas.length; k++) {
            X1.act(p, X1.CONFIRM, almas[k], "" + k, "");
        }
        X1.act(p, X1.ARENA_GO, arena, "", "");
    }

    static Object le(Object o, Class<?> c, String nome) {
        try {
            Field f = c.getDeclaredField(nome);
            f.setAccessible(true);
            return f.get(o);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    static Object partida() {
        return eu == null ? null : ((Map<?, ?>) le(null, X1.class, "MATCHES")).get(eu.getUUID());
    }

    private static LivingEntity corpo(Object m, int k) {
        LivingEntity b = ((LivingEntity[]) le(m, m.getClass(), "bodies"))[k];
        java.util.UUID id = ((java.util.UUID[]) le(m, m.getClass(), "ids"))[k];
        return b != null ? b : id == null ? null : eu.server.getPlayerList().getPlayer(id);
    }

    private static int vaga(Object m, Object e) {
        for (int k = 0; k < (int) le(m, m.getClass(), "spots"); k++) {
            if (e != null && corpo(m, k) == e) {
                return k;
            }
        }
        return -1;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dano(LivingDamageEvent.Post e) {
        Object m = e.getEntity().level().isClientSide() ? null : partida();
        if (m == null) {
            return;
        }
        int a = vaga(m, ArenaParty.controller(e.getSource().getEntity())), b = vaga(m, e.getEntity()), n = (int) le(m, m.getClass(), "size");
        if (a >= 0 && b >= 0 && a != b && a / n == b / n) {
            fogo++;
            SoulsDev.LOGGER.error("[x1time] FOGO AMIGO {} em {}: {} {}", a, b, e.getSource().getMsgId(), e.getNewDamage());
        }
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e) {
        if (eu == null || e.getServer().getTickCount() % 40 != 0) {
            return;
        }
        Object m = partida();
        if (m == null) {
            return;
        }
        Class<?> c = m.getClass();
        StringBuilder s = new StringBuilder("fase " + le(m, c, "phase") + " round " + le(m, c, "round") + " placar " + java.util.Arrays.toString((int[]) le(m, c, "wins")) + " fogo " + fogo);
        for (int k = 0; k < (int) le(m, c, "spots"); k++) {
            LivingEntity f = corpo(m, k);
            s.append(" | ").append(k).append(' ').append(((String[]) le(m, c, "pick"))[k]).append(((boolean[]) le(m, c, "down"))[k] ? " CAIU" : "");
            if (f != null) {
                s.append(" vida ").append(Math.round(f.getHealth())).append('/').append(Math.round(f.getMaxHealth())).append(" em ").append(f.blockPosition().toShortString());
                if (f instanceof Mob b) {
                    s.append(" alvo ").append(vaga(m, b.getTarget())).append(b.getTarget() != null && vaga(m, b.getTarget()) < 0 ? b.getTarget().getType().toShortString() : "");
                }
                if (f instanceof ServerPlayer p) {
                    s.append(" modo ").append(p.gameMode.getGameModeForPlayer()).append(" camera ").append(vaga(m, p.getCamera()));
                }
            }
            s.append(" ko ").append(((int[]) le(m, c, "kos"))[k]).append(" dano ").append(Math.round(((float[]) le(m, c, "damage"))[k]));
        }
        SoulsDev.LOGGER.info("[x1time] {}", s);
    }
}
