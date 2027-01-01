// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

import javax.annotation.Nullable;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.animal.db.DbCreature;
import com.starkinhon.battlegroundsmod.animal.luta.Fichas;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// How the remade creatures (animal/luta) come into the world: as a whole band, with its leader where it has one, now and then
// of the alpha kind. Stark 2026-12-31: the old ones "só servem pra irritar": one more came every 5 seconds, for ever. Now one
// band near by day and two by night, and where a band was beaten nothing comes for some minutes.
public final class Bandos {
    private static final double PERTO = 76;
    // where a band fell: this far around, this long
    private static final double LIMPO = 64;
    private static final int DESCANSO = 20 * 60 * 4;
    private static final float ALFA_DIA = 0.1f, ALFA_NOITE = 0.18f;

    private record Limpa(ResourceKey<Level> onde, double x, double z, long ate) {
    }

    private static final List<Limpa> LIMPAS = new ArrayList<>();
    // how many of each come at once, the preview's
    private static final Map<String, Integer> QUANTOS = new HashMap<>();

    static {
        String s = "raptor 5 tiranossauro 1 saibaman 6 soldado_red_ribbon 5 bandido_deserto 4 dino_chifrudo 2 tigre_sabre 3 ladrao_urso 3 yeti 3 pirata 5 "
                + "pterodactilo 3 androide_gero 2 soldado_freeza 5 namekiano 3 ninja_renegado 4 ninken 4 centopeia 1 ninja_som 3 sanguessuga 6 marionetista 2 "
                + "escorpiao_areia 3 ninja_leque 3 espadachim_nevoa 4 tubarao_agua 3 caranguejo_gigante 2 ninja_chuva 4 garca_papel 5 zetsu_branco 6 "
                + "clone_madeira 3 corvo_uchiha 7 sapo_ninja 3 inseto_gigante 3 jj_mosca 7 jj_transfigurado 3 jj_gafanhoto 3 jj_verme 2 jj_olhos 4 jj_utero 1 "
                + "jj_portador 1 jj_boneco 3 jj_kitsune 2 jj_variola 2 jj_kuchisake 3 jj_espantalho 3 jj_peixe 8 jj_embriao 2 jj_caranguejo 2 jj_broto 6 "
                + "jj_guardiao 2 jj_inseto 9 jj_vulcaozinho 4 jj_golem 2 jj_mechamaru 3 jj_oni 1 jj_lanterna 5 jj_barata 8 jj_abate 4";
        String[] p = s.split(" ");
        for (int i = 0; i < p.length; i += 2) {
            QUANTOS.put(p[i], Integer.parseInt(p[i + 1]));
        }
    }

    private Bandos() {
    }

    // /soul bando <id> [alfa] (dev): a whole band in front of who asks
    public static void register() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> responde(e.getServer()));
        com.starkinhon.battlegroundsmod.command.SoulCommand.addSubcommand(() -> net.minecraft.commands.Commands.literal("bando").requires(s -> s.hasPermission(2))
                .then(net.minecraft.commands.Commands.literal("aqui").executes(c -> aqui(c.getSource().getPlayerOrException())))
                .then(net.minecraft.commands.Commands.argument("id", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(QUANTOS.keySet(), b))
                        .executes(c -> comando(c, false))
                        .then(net.minecraft.commands.Commands.literal("alfa").executes(c -> comando(c, true)))));
    }

    private static int comando(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c, boolean alfa)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        String id = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "id");
        Vec3 v = p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(8));
        Fichas.Ficha f = Fichas.doId(id);
        int alto = f != null && f.voa > 1 ? 2 : 0, y = p.getBlockY();
        return poe(p.serverLevel(), id, Mth.floor(v.x), Mth.floor(v.z), QUANTOS.getOrDefault(id, 1), alfa, (x, z) -> {
            for (int d = 4; d > -6; d--) {
                BlockPos b = new BlockPos(x, y + d, z);
                if (!p.level().getBlockState(b.below()).getCollisionShape(p.level(), b.below()).isEmpty() || !p.level().getFluidState(b.below()).isEmpty()) {
                    return b.above(alto);
                }
            }
            return null;
        }) ? 1 : 0;
    }

    // a test asks for a band now instead of waiting for its chance
    static boolean teste;

    static boolean sorte(ServerLevel level) {
        return teste || level.getRandom().nextInt(level.isDay() ? 3 : 2) == 0;
    }

    // /soul bando aqui (dev): what this place would bring, without the wait for its chance. The land around has to be there
    // first, so the answer comes some ticks later (respostas grows with each).
    private static int aqui(ServerPlayer p) {
        pediu = p.getUUID();
        desde = p.server.getTickCount();
        return 1;
    }

    private static java.util.UUID pediu;
    private static int desde;
    public static volatile int respostas;

    private static void responde(net.minecraft.server.MinecraftServer server) {
        ServerPlayer p = pediu == null ? null : server.getPlayerList().getPlayer(pediu);
        int t = server.getTickCount() - desde;
        if (p == null || t % 10 != 0) {
            return;
        }
        boolean pronto = true;
        for (int i = 0; i < 16; i++) {
            pronto &= com.starkinhon.battlegroundsmod.world.Loaded.at(p.serverLevel(), Mth.floor(p.getX() + Math.cos(i * Math.PI / 8) * 64),
                    Mth.floor(p.getZ() + Math.sin(i * Math.PI / 8) * 64));
        }
        if (!pronto && t < 1200) {
            return;
        }
        pediu = null;
        p.serverLevel().getEntitiesOfClass(DbCreature.class, p.getBoundingBox().inflate(150), DbCreature::novo).forEach(Entity::discard);
        int antes = vindos;
        teste = true;
        try {
            for (int i = 0; i < 40 && vindos == antes; i++) {
                UniverseSpawns.vez(p);
            }
        } finally {
            teste = false;
        }
        String o = (vindos == antes ? "none" : ultimo) + (pronto ? "" : " (land not loaded)");
        p.sendSystemMessage(net.minecraft.network.chat.Component.literal(o));
        BattlegroundsMod.LOGGER.info("Band here ({} {} {} {}{}): {}", p.getBlockX(), p.getBlockY(), p.getBlockZ(),
                p.level().getBiome(p.blockPosition()).unwrapKey().map(k -> k.location().getPath()).orElse("?"), p.level().isDay() ? "" : " night", o);
        respostas++;
    }

    private static int vindos;
    private static String ultimo = "";

    static int quantos(String id, RandomSource random) {
        int n = QUANTOS.getOrDefault(id, 1);
        return n - random.nextInt(n / 3 + 1);
    }

    // A band fell here: the place rests.
    public static void limpou(ServerLevel level, Vec3 onde) {
        LIMPAS.add(new Limpa(level.dimension(), onde.x, onde.z, level.getGameTime() + DESCANSO));
    }

    public static void esquece() {
        LIMPAS.clear();
    }

    private static boolean descansa(ServerLevel level, double x, double z) {
        long t = level.getGameTime();
        boolean sim = false;
        for (Iterator<Limpa> it = LIMPAS.iterator(); it.hasNext();) {
            Limpa l = it.next();
            if (!l.onde.equals(level.dimension())) {
                continue;
            }
            if (t > l.ate) {
                it.remove();
            } else {
                sim |= Mth.square(l.x - x) + Mth.square(l.z - z) < LIMPO * LIMPO;
            }
        }
        return sim;
    }

    // Whether another band may come near this player now.
    static boolean cabe(ServerLevel level, ServerPlayer player) {
        return cabe(level, player, level.isDay());
    }

    static boolean cabe(ServerLevel level, ServerPlayer player, boolean dia) {
        if (teste) {
            return true;
        }
        if (descansa(level, player.getX(), player.getZ())) {
            return false;
        }
        Set<Integer> bandos = new HashSet<>();
        for (DbCreature e : level.getEntitiesOfClass(DbCreature.class, player.getBoundingBox().inflate(PERTO), e -> e.novo() && e.isAlive()
                && !MissionMobs.kept(e) && !(e instanceof com.starkinhon.battlegroundsmod.animal.db.Namekiano)
                && !(e.ficha().voa > 3 && !e.bravo()))) {
            bandos.add(e.grupo() == 0 ? -e.getId() : e.grupo());
        }
        // never two at the same time out of nowhere: while one fights, no other comes
        return bandos.size() < (dia ? 1 : 2) && player.getLastHurtByMobTimestamp() + 100 < player.tickCount;
    }

    @Nullable
    static EntityType<?> tipo(String id) {
        ResourceLocation r = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, id);
        return BuiltInRegistries.ENTITY_TYPE.containsKey(r) ? BuiltInRegistries.ENTITY_TYPE.get(r) : null;
    }

    // The band of this creature around (x, z), each on a spot that lugar finds; true when any came.
    public static boolean poe(ServerLevel level, String id, int x, int z, int n, BiFunction<Integer, Integer, BlockPos> lugar) {
        RandomSource r = level.getRandom();
        return poe(level, id, x, z, n, r.nextFloat() < (level.isDay() ? ALFA_DIA : ALFA_NOITE), lugar);
    }

    public static boolean poe(ServerLevel level, String id, int x, int z, int n, boolean alfa, BiFunction<Integer, Integer, BlockPos> lugar) {
        EntityType<?> type = tipo(id);
        if (type == null) {
            return false;
        }
        RandomSource r = level.getRandom();
        Fichas.Ficha f = Fichas.doId(id);
        int grupo = r.nextInt(Integer.MAX_VALUE - 1) + 1, foi = 0;
        // each body of the kind once before any comes again
        List<Integer> saco = new ArrayList<>();
        double largo = f == null ? 3.5 : 2 + f.raio * f.tam * 2.4 + n * 0.25;
        // all the spots first, farther and farther out: a band comes whole or not at all
        List<BlockPos> lugares = new ArrayList<>();
        for (int i = 0; i < n * 9 && lugares.size() < n; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = lugares.isEmpty() ? 0 : largo * (1 + i / (n * 4.5)) * Math.sqrt(0.2 + 0.8 * r.nextDouble());
            BlockPos pos = lugar.apply(x + (int) Math.round(Math.cos(a) * d), z + (int) Math.round(Math.sin(a) * d));
            if (pos == null || !lugares.isEmpty() && Math.abs(pos.getY() - lugares.get(0).getY()) > 7
                    || !level.noCollision(type.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5))) {
                if (lugares.isEmpty() && i > 3) {
                    return false;
                }
                continue;
            }
            lugares.add(pos);
        }
        if (lugares.size() < (n * 2 + 2) / 3) {
            return false;
        }
        for (BlockPos pos : lugares) {
            Entity e = type.spawn(level, pos, MobSpawnType.EVENT);
            if (e == null) {
                continue;
            }
            e.setYRot(r.nextFloat() * 360);
            if (e instanceof DbCreature c && c.novo()) {
                if (saco.isEmpty()) {
                    for (int k = 0; k < c.ficha().modelos.length; k++) {
                        saco.add(k);
                    }
                }
                c.forma(saco.remove(r.nextInt(saco.size())), foi == 0 && n > 1 && c.ficha().temChefe, alfa);
                c.grupo(grupo);
                c.bravo(!(c instanceof com.starkinhon.battlegroundsmod.animal.db.Namekiano));
            }
            foi++;
        }
        if (foi > 0) {
            vindos++;
            ultimo = foi + " " + id + (alfa ? " alfa" : "") + " " + x + " " + z;
        }
        BattlegroundsMod.LOGGER.debug("Band of {} {}{} at {} {}", foi, id, alfa ? " (alpha)" : "", x, z);
        return foi > 0;
    }
}
