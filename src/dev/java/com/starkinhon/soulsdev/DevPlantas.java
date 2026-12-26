// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Solta cada golpe de cada alma num campo cheio de plantas com um lago raso do lado, e conta o que ficou boiando
// (só teste, servidor dedicado, mundo plano): -Dsoulsdev.plantas=tudo ou pain,bills,... Escreve soulsdev_plantas.csv
// (golpe, blocos quebrados, plantas sem chão, água boiando) e fecha o servidor.
public final class DevPlantas {
    private static final int LOTE = 10, RAIO = 40, FUNDO = 30, ESPERA = 20, REPETE = 80, FIM = 420;

    private static final class Caso {
        Power power;
        int slot;
        BlockPos centro;
        Mob quem, alvo;
        boolean usou, usou2;
        int chao;
    }

    private static final List<Caso> FILA = new ArrayList<>();
    private static List<Caso> lote = List.of();
    private static int proximo, idade;
    private static Path saida;
    private static boolean ativo;

    private DevPlantas() {
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        String quais = System.getProperty("soulsdev.plantas");
        if (quais == null || quais.isBlank()) {
            return;
        }
        List<Power> almas = new ArrayList<>();
        if (quais.equals("tudo")) {
            almas.addAll(Powers.all());
        } else {
            for (String id : quais.split(",")) {
                almas.add(Powers.get(id));
            }
        }
        for (Power p : almas) {
            for (int s : new int[] {0, 1, 2, 3, 7, 8, 9, 10, 11, 12}) {
                if (p.slots().contains(s) || s >= PowerData.SLOT_SHIFT && !p.shiftAbilities().isEmpty()) {
                    Caso c = new Caso();
                    c.power = p;
                    c.slot = s;
                    FILA.add(c);
                }
            }
        }
        MinecraftServer server = event.getServer();
        GameRules rules = server.overworld().getGameRules();
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
        rules.getRule(GameRules.RULE_RANDOMTICKING).set(0, server);
        rules.getRule(GameRules.RULE_DOMOBLOOT).set(false, server);
        saida = server.getServerDirectory().resolve("soulsdev_plantas.csv");
        escrever("alma;slot;usou;quebrados;soltas;aguaBoiando;quais\n", false);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "tick sprint 99999999");
        ativo = true;
        SoulsDev.log("plantas: " + FILA.size() + " golpes");
    }

    private static void escrever(String s, boolean mais) {
        try {
            if (mais) {
                Files.writeString(saida, s, StandardOpenOption.APPEND);
            } else {
                Files.writeString(saida, s);
            }
        } catch (IOException e) {
            SoulsDev.log("plantas: csv " + e);
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ativo) {
            return;
        }
        ServerLevel level = event.getServer().overworld();
        if (lote.isEmpty()) {
            if (proximo >= FILA.size()) {
                ativo = false;
                SoulsDev.log("plantas: FIM");
                event.getServer().halt(false);
                return;
            }
            lote = new ArrayList<>(FILA.subList(proximo, Math.min(FILA.size(), proximo + LOTE)));
            for (Caso c : lote) {
                montar(level, c, proximo++);
            }
            idade = 0;
            return;
        }
        idade++;
        for (Caso c : lote) {
            if (idade == ESPERA || idade == ESPERA + REPETE) {
                boolean[] ok = {false};
                PowerData data = c.quem.getData(ModAttachments.POWER);
                data.cooldowns = new int[PowerData.SLOT_COUNT];
                data.ult = PowerData.MAX_ULT;
                if (idade > ESPERA) {
                    data.busyTicks = 0;
                }
                if (c.alvo.isAlive()) {
                    c.quem.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, c.alvo.position().add(0, 1, 0));
                    c.quem.setYBodyRot(c.quem.getYRot());
                    c.quem.setYHeadRot(c.quem.getYRot());
                }
                try {
                    Tasks.as(c.quem, () -> ok[0] = PowerLogic.cast(c.quem, c.slot));
                } catch (RuntimeException e) {
                    SoulsDev.log("plantas: " + c.power.id() + " " + c.slot + " estourou " + e);
                }
                if (idade == ESPERA) {
                    c.usou = ok[0];
                } else {
                    c.usou2 = ok[0];
                }
            }
        }
        if (idade >= FIM) {
            for (Caso c : lote) {
                medir(level, c);
            }
            lote = List.of();
        }
    }

    private static void montar(ServerLevel level, Caso c, int i) {
        c.centro = new BlockPos(2000 + i % 20 * 400, 0, 2000 + i / 20 * 400);
        chunks(level, c, true);
        level.getChunk(c.centro);
        c.chao = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c.centro.getX(), c.centro.getZ()) - 1;
        BlockState[] plantas = {Blocks.SHORT_GRASS.defaultBlockState(), Blocks.POPPY.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(),
                Blocks.TALL_GRASS.defaultBlockState(), Blocks.OAK_SAPLING.defaultBlockState(), Blocks.TORCH.defaultBlockState()};
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -RAIO; x <= RAIO; x++) {
            for (int z = -RAIO; z <= RAIO; z++) {
                int wx = c.centro.getX() + x, wz = c.centro.getZ() + z;
                if (z > 5 && z < 30 && Math.abs(x) < 30) {
                    // o lago: 3 de fundo, com capim e alga
                    for (int d = 0; d < 3; d++) {
                        level.setBlock(p.set(wx, c.chao - d, wz), Blocks.WATER.defaultBlockState(), 2 | 16);
                    }
                    int k = Math.floorMod(x * 7 + z * 3, 5);
                    if (k == 0) {
                        level.setBlock(p.set(wx, c.chao - 2, wz), Blocks.SEAGRASS.defaultBlockState(), 2 | 16);
                    } else if (k == 1) {
                        level.setBlock(p.set(wx, c.chao - 2, wz), Blocks.KELP_PLANT.defaultBlockState(), 2 | 16);
                        level.setBlock(p.set(wx, c.chao - 1, wz), Blocks.KELP.defaultBlockState(), 2 | 16);
                    }
                    continue;
                }
                if (Math.abs(x) + Math.abs(z) < 2) {
                    continue;
                }
                BlockState s = plantas[Math.floorMod(x * 5 + z * 11, plantas.length)];
                level.setBlock(p.set(wx, c.chao + 1, wz), s, 2 | 16);
                if (s.is(Blocks.TALL_GRASS)) {
                    level.setBlock(p.set(wx, c.chao + 2, wz), s.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), 2 | 16);
                }
            }
        }
        c.quem = mob(level, EntityType.HUSK, c, 0);
        c.alvo = mob(level, EntityType.IRON_GOLEM, c, 7);
        c.quem.getData(ModAttachments.POWER).power = c.power.id();
        var arma = PowerLogic.soulWeapon(c.power.id());
        if (arma != null) {
            c.quem.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(arma));
        }
        c.quem.setTarget(c.alvo);
    }

    private static Mob mob(ServerLevel level, EntityType<? extends Mob> tipo, Caso c, int dx) {
        Mob m = tipo.create(level);
        m.moveTo(c.centro.getX() + dx + 0.5, c.chao + 1, c.centro.getZ() + 0.5, -90, 0);
        m.goalSelector.removeAllGoals(g -> true);
        m.targetSelector.removeAllGoals(g -> true);
        m.setPersistenceRequired();
        m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1024);
        m.setHealth(1024);
        level.addFreshEntity(m);
        return m;
    }

    private static void medir(ServerLevel level, Caso c) {
        int quebrados = 0, soltas = 0, agua = 0;
        Map<String, Integer> quais = new TreeMap<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -RAIO; x <= RAIO; x++) {
            for (int z = -RAIO; z <= RAIO; z++) {
                boolean lago = z > 5 && z < 30 && Math.abs(x) < 30;
                for (int y = c.chao + 12; y >= c.chao - FUNDO; y--) {
                    p.set(c.centro.getX() + x, y, c.centro.getZ() + z);
                    BlockState s = level.getBlockState(p);
                    if (s.isAir()) {
                        quebrados += y <= c.chao - (lago ? 3 : 0) ? 1 : 0;
                        continue;
                    }
                    if (s.getBlock() instanceof LiquidBlock) {
                        agua += level.getBlockState(p.below()).isAir() ? 1 : 0;
                        continue;
                    }
                    boolean meia = s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                            && s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER && !level.getBlockState(p.above()).is(s.getBlock());
                    if (meia || !s.canSurvive(level, p)) {
                        soltas++;
                        quais.merge(BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(), 1, Integer::sum);
                    }
                }
            }
        }
        escrever(c.power.id() + ";" + c.slot + ";" + (c.usou ? 1 : 0) + (c.usou2 ? 1 : 0) + ";" + quebrados + ";" + soltas + ";" + agua + ";" + quais + "\n", true);
        for (Entity e : level.getEntities((Entity) null, new AABB(c.centro).inflate(180, 400, 180), e -> !(e instanceof net.minecraft.world.entity.player.Player))) {
            e.discard();
        }
        chunks(level, c, false);
    }

    private static void chunks(ServerLevel level, Caso c, boolean on) {
        for (int cx = -5; cx <= 5; cx++) {
            for (int cz = -5; cz <= 5; cz++) {
                level.setChunkForced((c.centro.getX() >> 4) + cx, (c.centro.getZ() >> 4) + cz, on);
            }
        }
    }
}
