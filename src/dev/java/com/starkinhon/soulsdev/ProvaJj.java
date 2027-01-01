// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.animal.jjmob.JjAlvo;
import com.starkinhon.battlegroundsmod.universe.JjTrilha;
import com.starkinhon.battlegroundsmod.universe.JujutsuActivities;
import com.starkinhon.battlegroundsmod.world.Lugar;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// /dev jjprova <nomes>: joga as missões das estruturas de Jujutsu do começo ao fim, a pé. Sai da entrada do lugar e só anda por onde
// uma pessoa passaria (JjTrilha: portas, escadas, um degrau por vez), bate no que aparece e toca no que é pra tocar. No log sai uma
// linha por etapa e, no fim de cada uma, COMPLETA ou TRAVOU (com o que faltava).
final class ProvaJj {
    private static final Map<String, int[]> ENTRADA = Map.of("tumbas", new int[] {0, -2, 151}, "portas", new int[] {0, 1, 75}, "zenin", new int[] {0, 1, 72},
            "yasohachi", new int[] {83, 1, 0}, "detencao", new int[] {0, 1, 58}, "escola", new int[] {0, 1, 68});
    // onde cada missão começa, pra quem ainda não entrou
    private static final Map<String, int[]> COMECO = Map.of("tumbas", new int[] {0, 1, 90}, "portas", new int[] {0, 1, 31}, "zenin", new int[] {37, 2, -36},
            "yasohachi", new int[] {60, 1, 0}, "detencao", new int[] {0, 1, -24}, "escola", new int[] {0, 1, 40});
    private static final Deque<String> FILA = new ArrayDeque<>();
    private static String nome;
    private static int[] meio;
    private static int tempo, parado, caiu;
    private static String etapa = "";
    private static JjTrilha trilha;
    private static BlockPos alvo;
    private static boolean jogou, semCaminho;
    private static Vec3 antes;

    private ProvaJj() {
    }

    static int comeca(ServerPlayer p, String nomes) {
        FILA.clear();
        FILA.addAll(List.of(nomes.trim().split(" +")));
        nome = null;
        return 1;
    }

    // vira pro alvo escondido mais perto e diz no log em que bloco ele está
    static int olha(ServerPlayer p) {
        JjAlvo a = p.serverLevel().getEntitiesOfClass(JjAlvo.class, p.getBoundingBox().inflate(40)).stream().min(java.util.Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        if (a == null) {
            SoulsDev.log("jjalvo: nenhum");
            return 0;
        }
        olha(p, a.position().add(0, .5, 0));
        Vec3 f = Vec3.directionFromRotation(0, a.getYRot());
        StringBuilder b = new StringBuilder();
        for (double d = -1; d <= 2; d += .5) {
            b.append(' ').append(d).append('=').append(p.level().getBlockState(BlockPos.containing(a.position().add(f.scale(d)).add(0, .5, 0))).getBlock().getName().getString());
        }
        SoulsDev.log("jjalvo " + a.kind() + " em " + a.position() + " rumo " + a.getYRot() + b);
        return 1;
    }

    private static void log(String s) {
        SoulsDev.log("jjprova " + nome + ": " + s);
    }

    static void tick(ServerTickEvent.Post event) {
        var l = event.getServer().getPlayerList().getPlayers();
        if (l.isEmpty() || nome == null && FILA.isEmpty()) {
            return;
        }
        ServerPlayer p = l.get(0);
        ServerLevel level = p.serverLevel();
        if (nome == null) {
            nome = FILA.poll();
            meio = Lugar.named(nome).find(level, 0, 0);
            tempo = parado = caiu = 0;
            etapa = "";
            trilha = null;
            alvo = null;
            jogou = semCaminho = false;
            antes = null;
            int[] e = ENTRADA.get(nome);
            log("meio " + meio[0] + " " + meio[1] + " " + meio[2]);
            p.teleportTo(level, meio[0] + e[0] + .5, meio[1] + e[1] + 1, meio[2] + e[2] + .5, 180, 0);
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, -1, 4, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false));
            return;
        }
        tempo++;
        // o lugar inteiro em volta tem que estar carregado antes de andar
        if (tempo < 160) {
            return;
        }
        if (tempo == 160) {
            BlockPos b = JjTrilha.stand(level, p.blockPosition());
            log("entrada " + (b == null ? "sem chão" : "ok") + " em " + p.blockPosition());
            if (b != null) {
                p.teleportTo(b.getX() + .5, b.getY(), b.getZ() + .5);
            }
        }
        JujutsuActivities.View v = JujutsuActivities.view(p);
        if (v != null) {
            jogou = true;
        } else if (jogou) {
            long dia = p.getPersistentData().getLong("souls_jj_" + nome + "_dia");
            log((dia > 0 ? "COMPLETA" : "SAIU") + " em " + (tempo - 160) / 20 + " s; mochila " + p.getInventory().items.stream().filter(s -> !s.isEmpty()).map(s -> s.getCount() + " " + s.getItem()).toList());
            nome = null;
            return;
        }
        String agora = v == null ? "fora" : v.step() + " " + v.count();
        if (!agora.equals(etapa)) {
            etapa = agora;
            parado = 0;
            trilha = null;
            semCaminho = false;
            log("etapa " + agora + " aos " + (tempo - 160) / 20 + " s, em " + p.blockPosition().offset(-meio[0], -meio[1], -meio[2]).toShortString() + (v == null ? "" : ", inimigos " + v.foes().size()));
        }
        if (++parado > 20 * 150) {
            log("TRAVOU na etapa " + agora + ", em " + p.blockPosition().offset(-meio[0], -meio[1], -meio[2]).toShortString() + ", alvo " + alvo + (semCaminho ? " SEM CAMINHO" : "")
                    + (v == null ? "" : ", inimigos " + v.foes().stream().map(e -> e.getType().toShortString() + " " + e.blockPosition().offset(-meio[0], -meio[1], -meio[2]).toShortString()).toList()));
            nome = null;
            return;
        }
        // bater: um alvo escondido precisa de ele estar perto, com a mão livre
        boolean luta = false;
        if (v != null) {
            for (Entity e : v.foes()) {
                double d = e.position().distanceTo(p.position());
                if (e instanceof JjAlvo a) {
                    if (d < 5 && p.hasLineOfSight(e) && tempo % 6 == 0 && a.tickCount > 12) {
                        olha(p, e.position().add(0, .5, 0));
                        p.swing(InteractionHand.MAIN_HAND, true);
                        e.hurt(level.damageSources().playerAttack(p), 5);
                        break;
                    }
                } else if (e instanceof LivingEntity x && d < 6) {
                    luta = true;
                    if (tempo % 12 == 0) {
                        olha(p, e.getEyePosition());
                        p.swing(InteractionHand.MAIN_HAND, true);
                        x.invulnerableTime = 0;
                        e.hurt(level.damageSources().playerAttack(p), x.getMaxHealth() * .12f);
                        break;
                    }
                }
            }
        }
        int[] c = COMECO.get(nome);
        BlockPos aim = v == null ? new BlockPos(meio[0] + c[0], meio[1] + c[1], meio[2] + c[2]) : v.aim();
        // um alvo que apareceu: corre até embaixo dele
        if (v != null) {
            double perto = 30;
            for (Entity e : v.foes()) {
                if (e instanceof JjAlvo && e.distanceTo(p) < perto) {
                    BlockPos b = null;
                    for (int dy = 0; dy < 7 && b == null; dy++) {
                        for (int r = 0; r < 5 && b == null; r++) {
                            BlockPos q = e.blockPosition().offset((int) Math.signum(aim == null ? 0 : aim.getX() - e.getX()) * r, -dy, (int) Math.signum(aim == null ? 0 : aim.getZ() - e.getZ()) * r);
                            b = JjTrilha.stands(level, q) ? q : null;
                        }
                    }
                    if (b != null) {
                        perto = e.distanceTo(p);
                        aim = b;
                    }
                }
            }
        }
        // sem mais nada pra fazer: vai atrás do inimigo mais perto
        if (aim == null && !luta && v != null) {
            Entity e = v.foes().stream().filter(x -> x instanceof LivingEntity).min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(p))).orElse(null);
            aim = e == null ? null : tempo % 60 != 0 && trilha != null && alvo != null && alvo.distSqr(e.blockPosition()) < 36 ? alvo : JjTrilha.stand(level, e.blockPosition());
        }
        if (aim == null || luta && v.aim() == null) {
            return;
        }
        // foi levado pra outro lugar (o corredor que volta): procura o caminho de novo
        if (antes != null && antes.distanceTo(p.position()) > 6) {
            trilha = null;
        }
        if (trilha == null || !aim.equals(alvo) || tempo % (semCaminho ? 60 : 400) == 0) {
            alvo = aim;
            long t = System.nanoTime();
            trilha = JjTrilha.from(level, aim, 210, 600000);
            semCaminho = trilha.left(p.blockPosition()) < 0;
            log("caminho " + trilha.left(p.blockPosition()) + " passos, " + trilha.spots().size() + " lugares, " + (System.nanoTime() - t) / 1000000 + " ms" + (semCaminho ? " SEM CAMINHO" : ""));
        }
        if (!p.onGround() && trilha.left(p.blockPosition()) < 0 && p.fallDistance > 0) {
            antes = p.position();
            return;
        }
        List<BlockPos> way = trilha.way(p.blockPosition(), 3);
        antes = p.position();
        if (way.size() > 1) {
            BlockPos b = way.get(1);
            if (tempo % 2 == 0) {
                olha(p, Vec3.atCenterOf(way.get(way.size() - 1)).add(0, 1, 0));
                p.connection.teleport(b.getX() + .5, b.getY(), b.getZ() + .5, p.getYRot(), 5);
                p.resetFallDistance();
                antes = p.position();
            }
        } else if (nome.equals("zenin") && v != null && v.step().equals("descer") && caiu++ < 3) {
            log("pula no poço");
            p.connection.teleport(meio[0] + .5, meio[1] - 12, meio[2] - 39.5, 180, 30);
        } else if (nome.equals("escola") && v != null && v.step().equals("caixa")) {
            BlockPos b = new BlockPos(meio[0] + 23, meio[1] + 3, meio[2] + 6);
            olha(p, Vec3.atCenterOf(b));
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(p, InteractionHand.MAIN_HAND, b,
                    new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(b), net.minecraft.core.Direction.SOUTH, b, false)));
        }
    }

    private static void olha(ServerPlayer p, Vec3 em) {
        Vec3 d = em.subtract(p.getEyePosition());
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        p.connection.teleport(p.getX(), p.getY(), p.getZ(), yaw, pitch);
    }
}
