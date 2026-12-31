// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client;

import com.starkinhon.soulsdev.SoulsDev;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

// Câmera de teste: põe a visão onde o roteiro mandar SEM trocar de entidade (o jogador continua mandando posição e mira
// pro servidor normal). Quem posiciona é o mixin CameraDevMixin, no fim do Camera.setup, e ele marca a câmera como
// "solta" pra o próprio jogador aparecer.
//
// Modos (todos menos fixa olham pro peito do jogador e seguem ele):
//   lado/frente/tras <dist> [altura]  - do lado direito / na frente / atrás, girado pelo rumo do jogador NA HORA do comando
//   cima <dist>                       - de cima pra baixo
//   duelo <dist> [altura]             - de lado, no meio entre você e o mob/boss mais perto (cabem os dois)
//   ponto x y z                       - parada nesse ponto, olhando pro jogador
//   fixa x y z yaw pitch              - parada, olhando pra onde mandar
//   congelar                          - fica onde está agora (vira fixa)
//   jogador                           - volta ao normal
public final class CameraDev {
    public record Pose(Vec3 pos, float yaw, float pitch) {
    }

    private enum Modo {
        LADO, FRENTE, TRAS, CIMA, PONTO, FIXA, DUELO, ORBITA
    }

    private static Modo modo;
    private static float rumo;
    private static double dist;
    private static double altura;
    private static Vec3 ponto = Vec3.ZERO;
    private static float fixaYaw;
    private static float fixaPitch;
    private static Pose ultima;

    private CameraDev() {
    }

    public static boolean ativa() {
        return modo != null && Minecraft.getInstance().player != null;
    }

    public static void relativa(String nome, double distancia, double alt) {
        Player player = Minecraft.getInstance().player;
        modo = switch (nome) {
            case "lado" -> Modo.LADO;
            case "frente" -> Modo.FRENTE;
            case "tras" -> Modo.TRAS;
            case "cima" -> Modo.CIMA;
            case "duelo" -> Modo.DUELO;
            default -> throw new IllegalArgumentException("câmera desconhecida: " + nome);
        };
        rumo = player == null ? 0 : player.getYRot();
        dist = distancia;
        altura = alt;
        SoulsDev.log("camera " + nome + " dist=" + distancia + " altura=" + alt + " rumo=" + rumo);
    }

    public static void ponto(Vec3 pos) {
        modo = Modo.PONTO;
        ponto = pos;
        SoulsDev.log("camera ponto " + pos);
    }

    public static void fixa(Vec3 pos, float yaw, float pitch) {
        modo = Modo.FIXA;
        ponto = pos;
        fixaYaw = yaw;
        fixaPitch = pitch;
        SoulsDev.log("camera fixa " + pos + " yaw=" + yaw + " pitch=" + pitch);
    }

    // Gira em volta do jogador (editor de animação): yaw/pitch da câmera em graus, distância em blocos, olhando pro peito.
    public static void orbita(float yaw, float pitch, double distancia) {
        modo = Modo.ORBITA;
        fixaYaw = yaw;
        fixaPitch = pitch;
        dist = distancia;
    }

    public static void congelar() {
        if (ultima != null) {
            fixa(ultima.pos(), ultima.yaw(), ultima.pitch());
        }
    }

    // Parada olhando o que a luta do Gauntlet tem agora: o meteoro, o golpe com hora, quem sonha, quem caiu.
    public static String gauntlet(double dist, double alt) {
        var l = com.starkinhon.battlegroundsmod.client.x1.GauntletClient.luta();
        if (l == null) {
            return "nada";
        }
        Vec3 onde = l.meteoro() != null && l.meteoroFim() == 0 ? l.meteoro() : l.golpe() != 0 ? l.golpeOnde() : null;
        for (int k = 0; k < l.herois().size() && onde == null; k++) {
            var e = com.starkinhon.battlegroundsmod.client.x1.GauntletClient.corpo(k);
            onde = l.herois().get(k).sonho() >= 0 && e != null ? e.position() : l.herois().get(k).onde();
        }
        onde = onde == null ? l.meio() : onde;
        Vec3 lado = l.meio().subtract(onde).multiply(1, 0, 1), de = onde.add((lado.length() < 1 ? new Vec3(1, 0, 0) : lado.normalize()).yRot(.5f).scale(dist)).add(0, alt, 0);
        Vec3 rumo = onde.add(0, alt < 4 ? 14 : 2, 0).subtract(de);
        fixa(de, (float) Math.toDegrees(Math.atan2(-rumo.x, rumo.z)), (float) -Math.toDegrees(Math.atan2(rumo.y, rumo.horizontalDistance())));
        return onde.toString();
    }

    public static void desligar() {
        modo = null;
        ultima = null;
        SoulsDev.log("camera jogador");
    }

    private static Pose olhando(Vec3 de, Vec3 para) {
        Vec3 d = para.subtract(de);
        double h = Math.sqrt(d.x * d.x + d.z * d.z);
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90f;
        float pitch = (float) (-(Mth.atan2(d.y, h) * Mth.RAD_TO_DEG));
        return new Pose(de, yaw, pitch);
    }

    // Chamado pelo mixin a cada quadro. null = câmera normal.
    public static Pose pose(float partialTick) {
        Player player = Minecraft.getInstance().player;
        if (modo == null || player == null) {
            return null;
        }
        Vec3 pe = player.getPosition(partialTick);
        Vec3 peito = pe.add(0, player.getBbHeight() * 0.6, 0);
        float r = rumo * Mth.DEG_TO_RAD;
        Vec3 frente = new Vec3(-Mth.sin(r), 0, Mth.cos(r));
        Vec3 direita = new Vec3(-Mth.cos(r), 0, -Mth.sin(r));
        Pose pose = switch (modo) {
            case LADO -> olhando(peito.add(direita.scale(dist)).add(0, altura, 0), peito);
            case FRENTE -> olhando(peito.add(frente.scale(dist)).add(0, altura, 0), peito);
            case TRAS -> olhando(peito.subtract(frente.scale(dist)).add(0, altura, 0), peito);
            // De cima, com a frente do jogador (no rumo do comando) pra cima na tela.
            case CIMA -> new Pose(peito.add(0, dist, 0), rumo, 90f);
            case PONTO -> olhando(ponto, peito);
            case FIXA -> new Pose(ponto, fixaYaw, fixaPitch);
            case DUELO -> duelo(player, peito, partialTick);
            case ORBITA -> orbita(peito);
        };
        ultima = pose;
        return pose;
    }

    private static Pose orbita(Vec3 centro) {
        float y = fixaYaw * Mth.DEG_TO_RAD, p = fixaPitch * Mth.DEG_TO_RAD;
        // pra onde a câmera olha (mesma conta do Entity.calculateViewVector); ela fica atrás disso
        Vec3 olhar = new Vec3(-Mth.sin(y) * Mth.cos(p), -Mth.sin(p), Mth.cos(y) * Mth.cos(p));
        return new Pose(centro.subtract(olhar.scale(dist)), fixaYaw, fixaPitch);
    }

    // De lado, olhando pro meio entre o jogador e o mob/boss mais perto, longe o bastante pra caber os dois.
    private static Pose duelo(Player player, Vec3 peito, float partialTick) {
        net.minecraft.world.entity.LivingEntity alvo = Mira.maisPerto();
        if (alvo == null) {
            return olhando(peito.add(new Vec3(-Mth.cos(rumo * Mth.DEG_TO_RAD), 0, -Mth.sin(rumo * Mth.DEG_TO_RAD)).scale(dist)), peito);
        }
        Vec3 outro = alvo.getPosition(partialTick).add(0, alvo.getBbHeight() * 0.6, 0);
        Vec3 meio = peito.add(outro).scale(0.5);
        Vec3 linha = outro.subtract(peito);
        Vec3 lado = new Vec3(-linha.z, 0, linha.x);
        lado = lado.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : lado.normalize();
        double longe = Math.max(dist, linha.length() * 0.9 + 3);
        return olhando(meio.add(lado.scale(longe)).add(0, altura, 0), meio);
    }

    // Sem a mão flutuando na frente da câmera de teste.
    @SubscribeEvent
    public static void mao(RenderHandEvent event) {
        if (ativa()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void saiu(ClientPlayerNetworkEvent.LoggingOut event) {
        modo = null;
        ultima = null;
    }
}
