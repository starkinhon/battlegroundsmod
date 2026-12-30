// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.boss.JoyBoyEntity;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.fight.FightRod;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Torneio automático entre almas divinas (só teste, servidor dedicado): -Dsoulsdev.duelos=pain,barbanegra|madara,bills
// (antes da barra: os que estão sendo equilibrados, lutam entre si e contra os de depois), -Dsoulsdev.rodadas=4,
// -Dsoulsdev.maxSeg=240. Liga allbossestier0, roda tudo em /tick sprint, cada luta num lugar novo do mapa, e escreve
// joy_boy@g5 = o Luffy já entra na segunda fase, com o outro de vida cheia. joy_boy inteiro escreve no fim da linha o tempo e o
// dano de cada fase (antes do Gear 5 | Gear 5).
// soulsdev_duelos.csv (vencedor, tempo, vida, dano por técnica, maior golpe). Depois fecha o servidor.
public final class DevDuelo {
    private static final String NS = "soulsbattlegrounds:";

    private record Par(String a, String b) {
    }

    private static final List<Par> FILA = new ArrayList<>();
    private static int indice = -1;
    private static int rodadas = 4;
    private static int maxTicks = 240 * 20;
    private static int idade;
    private static Mob ladoA;
    private static Mob ladoB;
    private static String nomeA;
    private static String nomeB;
    private static BlockPos centro;
    private static final Map<String, Double> DANO_A = new LinkedHashMap<>();
    private static final Map<String, Double> DANO_B = new LinkedHashMap<>();
    private static double maiorA;
    private static double maiorB;
    private static String maiorGolpeA = "";
    private static String maiorGolpeB = "";
    private static Path saida;
    private static boolean ativo;

    private DevDuelo() {
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        String duelos = System.getProperty("soulsdev.duelos");
        if (duelos == null || duelos.isBlank()) {
            return;
        }
        rodadas = Integer.parseInt(System.getProperty("soulsdev.rodadas", "4"));
        maxTicks = Integer.parseInt(System.getProperty("soulsdev.maxSeg", "240")) * 20;
        String[] partes = duelos.split("\\|");
        String[] foco = partes[0].split(",");
        String[] rivais = partes.length > 1 ? partes[1].split(",") : new String[0];
        List<Par> pares = new ArrayList<>();
        for (int i = 0; i < foco.length; i++) {
            for (int j = i + 1; j < foco.length; j++) {
                pares.add(new Par(foco[i].trim(), foco[j].trim()));
            }
            for (String r : rivais) {
                if (!r.isBlank()) {
                    pares.add(new Par(foco[i].trim(), r.trim()));
                }
            }
        }
        for (int r = 0; r < rodadas; r++) {
            for (Par p : pares) {
                // alterna quem nasce de que lado
                FILA.add(r % 2 == 0 ? p : new Par(p.b(), p.a()));
            }
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        GameRules rules = level.getGameRules();
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
        rules.getRule(GameRules.RULE_DOMOBLOOT).set(false, server);
        rules.getRule(com.starkinhon.battlegroundsmod.boss.BossRules.ALL_BOSSES_TIER0).set(true, server);
        saida = server.getServerDirectory().resolve("soulsdev_duelos.csv");
        try {
            Files.writeString(saida, "luta;a;b;vencedor;seg;vidaA%;vidaB%;maiorGolpeA%;golpeA;maiorGolpeB%;golpeB;danoA;danoB;distMedia;humorA;humorB;golpesA;golpesB;presoA;presoB;luffySeg1;luffySeg2;outroVidaNoG5%;danoLuffy1%;danoLuffy2%;levouLuffy1%;levouLuffy2%;golpesLuffy1;golpesLuffy2\n");
        } catch (IOException e) {
            SoulsDev.log("duelo: não escreveu csv " + e);
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "tick sprint 99999999");
        ativo = true;
        SoulsDev.log("duelo: " + FILA.size() + " lutas na fila");
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ativo) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        if (ladoA == null) {
            if (++indice >= FILA.size()) {
                ativo = false;
                SoulsDev.log("duelo: FIM");
                server.halt(false);
                return;
            }
            comecar(level, FILA.get(indice));
            return;
        }
        idade++;
        if (idade == 38) {
            for (int i = 0; i < 2; i++) {
                if ((i == 0 ? nomeA : nomeB).endsWith("@g5") && (i == 0 ? ladoA : ladoB) instanceof JoyBoyEntity j) {
                    j.levanta();
                }
            }
        }
        if (idade > 40) {
            fases();
        }
        if (idade > 40) {
            amostrar();
        }
        if (idade == 40) {
            try {
                Method m = FightRod.class.getDeclaredMethod("startFight", ServerLevel.class, Mob.class, Mob.class);
                m.setAccessible(true);
                m.invoke(null, level, ladoA, ladoB);
            } catch (ReflectiveOperationException e) {
                SoulsDev.log("duelo: startFight falhou " + e);
            }
        }
        boolean vivoA = ladoA.isAlive() && !ladoA.isRemoved();
        boolean vivoB = ladoB.isAlive() && !ladoB.isRemoved();
        if (!vivoA || !vivoB || idade >= maxTicks + 40) {
            terminar(level, vivoA, vivoB);
        }
    }

    // ---- as duas fases do Luffy: ticks lutando, dano que deu e que levou, em cada uma
    private static final int[] LUTOU = new int[2];
    private static final double[] DEU = new double[2];
    private static final double[] LEVOU = new double[2];
    private static final List<Map<String, Double>> COMO = List.of(new LinkedHashMap<>(), new LinkedHashMap<>());
    private static double vidaNoG5;

    private static JoyBoyEntity luffy() {
        return ladoA instanceof JoyBoyEntity a ? a : ladoB instanceof JoyBoyEntity b ? b : null;
    }

    private static void fases() {
        JoyBoyEntity j = luffy();
        if (j == null || j.caido()) {
            return;
        }
        int f = j.segunda() ? 1 : 0;
        if (f == 1 && LUTOU[1] == 0) {
            Mob o = j == ladoA ? ladoB : ladoA;
            vidaNoG5 = o.getHealth() / o.getMaxHealth();
        }
        LUTOU[f]++;
    }

    private static String fasesTexto() {
        return luffy() == null ? ";;;;;;;;" : String.format(java.util.Locale.ROOT, "%.1f;%.1f;%.0f;%.0f;%.0f;%.0f;%.0f;%s;%s", LUTOU[0] / 20.0, LUTOU[1] / 20.0,
                vidaNoG5 * 100, DEU[0] * 100, DEU[1] * 100, LEVOU[0] * 100, LEVOU[1] * 100, mapa(COMO.get(0)), mapa(COMO.get(1)));
    }

    private static void comecar(ServerLevel level, Par par) {
        nomeA = par.a();
        nomeB = par.b();
        centro = new BlockPos(3000 + indice * 700, 0, 3000);
        for (int cx = -14; cx <= 14; cx++) {
            for (int cz = -14; cz <= 14; cz++) {
                level.setChunkForced((centro.getX() >> 4) + cx, (centro.getZ() >> 4) + cz, true);
            }
        }
        ladoA = criar(level, nomeA, centro.offset(-12, 0, 0));
        ladoB = criar(level, nomeB, centro.offset(12, 0, 0));
        DANO_A.clear();
        DANO_B.clear();
        HUMOR_A.clear();
        HUMOR_B.clear();
        GOLPES_A.clear();
        GOLPES_B.clear();
        somaDist = 0;
        java.util.Arrays.fill(LUTOU, 0);
        java.util.Arrays.fill(DEU, 0);
        java.util.Arrays.fill(LEVOU, 0);
        COMO.forEach(Map::clear);
        vidaNoG5 = -1;
        presoA = presoB = 0;
        ultimoA = ultimoB = "";
        maiorA = maiorB = 0;
        maiorGolpeA = maiorGolpeB = "";
        idade = 0;
        if (ladoA == null || ladoB == null) {
            SoulsDev.log("duelo: não criou " + nomeA + " ou " + nomeB);
            if (ladoA != null) ladoA.discard();
            if (ladoB != null) ladoB.discard();
            ladoA = ladoB = null;
        }
    }

    private static Mob criar(ServerLevel level, String nome, BlockPos onde) {
        EntityType<?> type = EntityType.byString(NS + nome.split("@")[0]).orElse(null);
        if (type == null) {
            return null;
        }
        Entity e = type.create(level);
        if (!(e instanceof Mob mob)) {
            return null;
        }
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, onde.getX(), onde.getZ());
        mob.moveTo(onde.getX() + 0.5, y, onde.getZ() + 0.5, nome.equals(nomeA) ? -90 : 90, 0);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(onde), MobSpawnType.COMMAND, null);
        level.addFreshEntity(mob);
        return mob;
    }

    private static void terminar(ServerLevel level, boolean vivoA, boolean vivoB) {
        double vidaA = vivoA ? ladoA.getHealth() / ladoA.getMaxHealth() : 0;
        double vidaB = vivoB ? ladoB.getHealth() / ladoB.getMaxHealth() : 0;
        String vencedor;
        if (vivoA && !vivoB) {
            vencedor = nomeA;
        } else if (vivoB && !vivoA) {
            vencedor = nomeB;
        } else if (!vivoA) {
            vencedor = "empate";
        } else {
            vencedor = "tempo:" + (vidaA >= vidaB ? nomeA : nomeB);
        }
        String linha = String.format(java.util.Locale.ROOT, "%d;%s;%s;%s;%.1f;%.0f;%.0f;%.0f;%s;%.0f;%s;%s;%s;%.1f;%s;%s;%s;%s;%.1f;%.1f;%s\n", indice, nomeA, nomeB,
                vencedor, Math.max(0, idade - 40) / 20.0, vidaA * 100, vidaB * 100, maiorA * 100, maiorGolpeA, maiorB * 100,
                maiorGolpeB, mapa(DANO_A), mapa(DANO_B), somaDist / Math.max(1, idade - 40), segundos(HUMOR_A), segundos(HUMOR_B),
                GOLPES_A, GOLPES_B, presoA / 20.0, presoB / 20.0, fasesTexto());
        try {
            Files.writeString(saida, linha, StandardOpenOption.APPEND);
        } catch (IOException e) {
            SoulsDev.log("duelo: csv " + e);
        }
        SoulsDev.log("duelo: " + linha.trim());
        for (Mob m : new Mob[] { ladoA, ladoB }) {
            if (!m.isRemoved()) {
                m.discard();
            }
        }
        // tudo que sobrou da luta (projéteis, clones, ilusões)
        for (Entity e : level.getEntities((Entity) null, new net.minecraft.world.phys.AABB(centro).inflate(200, 400, 200),
                e -> !(e instanceof net.minecraft.world.entity.player.Player))) {
            e.discard();
        }
        for (int cx = -14; cx <= 14; cx++) {
            for (int cz = -14; cz <= 14; cz++) {
                level.setChunkForced((centro.getX() >> 4) + cx, (centro.getZ() >> 4) + cz, false);
            }
        }
        ladoA = ladoB = null;
    }

    // Como a luta anda: a distância, quantos segundos em cada humor (a 1a palavra de BossTactics.mood) e quantas vezes usou cada golpe.
    private static final Map<String, Integer> HUMOR_A = new java.util.TreeMap<>();
    private static final Map<String, Integer> HUMOR_B = new java.util.TreeMap<>();
    private static final Map<String, Integer> GOLPES_A = new java.util.TreeMap<>();
    private static final Map<String, Integer> GOLPES_B = new java.util.TreeMap<>();
    private static double somaDist;
    // ticks que cada lado passou atordoado de verdade
    private static int presoA;
    private static int presoB;
    private static String ultimoA = "";
    private static String ultimoB = "";

    private static void amostrar() {
        somaDist += ladoA.distanceTo(ladoB);
        presoA += com.starkinhon.battlegroundsmod.combat.Stun.real(ladoA) ? 1 : 0;
        presoB += com.starkinhon.battlegroundsmod.combat.Stun.real(ladoB) ? 1 : 0;
        ultimoA = amostrar(ladoA, HUMOR_A, GOLPES_A, ultimoA);
        ultimoB = amostrar(ladoB, HUMOR_B, GOLPES_B, ultimoB);
    }

    private static String amostrar(Mob mob, Map<String, Integer> humor, Map<String, Integer> golpes, String ultimo) {
        if (!(mob instanceof SoulBoss boss)) {
            return "";
        }
        if (boss.tactics() != null) {
            humor.merge(boss.tactics().mood().split(" ")[0], 1, Integer::sum);
        }
        try {
            golpeAtual(mob);
            Object ai = campoAi.get(boss);
            Field estado = ai.getClass().getDeclaredField("state");
            estado.setAccessible(true);
            String agora = "ACTION".equals(String.valueOf(estado.get(ai))) ? golpeAtual(mob) : "";
            if (!agora.isEmpty() && !agora.equals(ultimo)) {
                golpes.merge(agora, 1, Integer::sum);
            }
            return agora;
        } catch (ReflectiveOperationException e) {
            return "";
        }
    }

    private static String segundos(Map<String, Integer> m) {
        StringBuilder sb = new StringBuilder();
        m.forEach((k, v) -> sb.append(k).append('=').append(v / 20).append("s "));
        return sb.toString().trim();
    }

    private static String mapa(Map<String, Double> m) {
        StringBuilder sb = new StringBuilder();
        m.entrySet().stream().sorted((x, y) -> Double.compare(y.getValue(), x.getValue()))
                .forEach(en -> sb.append(en.getKey()).append('=').append(String.format(java.util.Locale.ROOT, "%.0f", en.getValue() * 100)).append(' '));
        return sb.toString().trim();
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (!ativo || ladoA == null) {
            return;
        }
        LivingEntity vitima = event.getEntity();
        boolean emA = vitima == ladoA;
        boolean emB = vitima == ladoB;
        if (!emA && !emB) {
            return;
        }
        Entity fonte = event.getSource().getEntity();
        Mob atacante = emA ? ladoB : ladoA;
        String golpe;
        if (fonte == atacante) {
            golpe = golpeAtual(atacante);
        } else if (fonte == null) {
            golpe = "amb:" + event.getSource().getMsgId();
        } else {
            golpe = "outro:" + event.getSource().getMsgId();
        }
        double frac = event.getNewDamage() / vitima.getMaxHealth();
        JoyBoyEntity j = luffy();
        if (j != null) {
            int f = j.segunda() || j.caido() ? 1 : 0;
            if (vitima == j) {
                LEVOU[f] += frac;
            } else {
                DEU[f] += frac;
                COMO.get(f).merge(golpe, frac, Double::sum);
            }
        }
        // o dano conta pra quem bateu
        Map<String, Double> m = emB ? DANO_A : DANO_B;
        m.merge(golpe, frac, Double::sum);
        if (emB && frac > maiorA) {
            maiorA = frac;
            maiorGolpeA = golpe;
        } else if (emA && frac > maiorB) {
            maiorB = frac;
            maiorGolpeB = golpe;
        }
    }

    private static Field campoAi;
    private static Field campoMove;

    private static String golpeAtual(Mob mob) {
        if (!(mob instanceof SoulBoss boss)) {
            return "?";
        }
        try {
            if (campoAi == null) {
                campoAi = SoulBoss.class.getDeclaredField("ai");
                campoAi.setAccessible(true);
            }
            Object ai = campoAi.get(boss);
            if (ai == null) {
                return "?";
            }
            if (campoMove == null) {
                campoMove = ai.getClass().getDeclaredField("move");
                campoMove.setAccessible(true);
            }
            Object move = campoMove.get(ai);
            return move == null ? "soco" : move.toString();
        } catch (ReflectiveOperationException e) {
            return "?";
        }
    }
}
