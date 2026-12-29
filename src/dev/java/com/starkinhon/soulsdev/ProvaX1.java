package com.starkinhon.soulsdev;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Prova da troca de round do Modo X1: em cada par de almas os dois soltam TUDO, um cai no meio, e no round seguinte procura o que
// sobrou (tarefas, entidades, recargas, efeitos no cliente, blocos fora do lugar). /dev provax1 <arena | "arena;inteira"> <a,b;c,d;...>
// Sai no log com [provax1]; um print por par em soulsdev_shots/provax1.
public final class ProvaX1 {
    private static final int SOLTANDO = 150;
    private static ServerPlayer eu;
    private static String arena;
    private static final ArrayDeque<String[]> FILA = new ArrayDeque<>();
    private static String[] par;
    private static int t, passo, vez, voltas = 3;
    private static Map<BlockPos, BlockState> foto;
    private static int soltou;
    private static int[] ordem;
    private static final java.util.Random DADO = new java.util.Random(7);

    private ProvaX1() {
    }

    static void comeca(ServerPlayer p, String onde, String pares) {
        eu = p;
        arena = onde;
        FILA.clear();
        voltas = 3;
        for (String s : pares.split(";")) {
            if (s.length() == 1) {
                voltas = Integer.parseInt(s);           // "2;a,b;c,d": so ate o round 2 de cada
                continue;
            }
            FILA.add(s.split(","));
        }
        par = null;
        passo = 0;
    }

    private static Object le(Object o, Class<?> c, String nome) {
        try {
            Field f = c.getDeclaredField(nome);
            f.setAccessible(true);
            return f.get(o);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Object partida() {
        return ((Map<?, ?>) le(null, X1.class, "MATCHES")).get(eu.getUUID());
    }

    private static void diz(String s) {
        SoulsDev.LOGGER.info("[provax1] {}", s);
    }

    private static void passo(int n) {
        passo = n;
        t = 0;
    }

    private static void enche(LivingEntity e) {
        PowerData d = e.getData(ModAttachments.POWER);
        Arrays.fill(d.cooldowns, 0);
        d.ult = PowerData.MAX_ULT;
        d.stamina = d.staminaMax;
        e.setHealth(e.getMaxHealth());
    }

    private static void solta(LivingEntity e, int slot, Entity alvo) {
        PowerData d = e.getData(ModAttachments.POWER);
        Power p = Powers.get(d.power);
        if (p == null) {
            return;
        }
        e.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, alvo.position().add(0, 1, 0));
        try {
            Tasks.as(e, () -> soltou += PowerLogic.cast(e, slot) ? 1 : 0);
        } catch (RuntimeException x) {
            diz("ERRO soltando " + d.power + " " + slot + ": " + x);
        }
    }

    private static Map<BlockPos, BlockState> fotografa(ServerLevel l, BlockPos c) {
        Map<BlockPos, BlockState> m = new HashMap<>();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-45, -12, -45), c.offset(45, 40, 45))) {
            if (l.isLoaded(p)) {
                m.put(p.immutable(), l.getBlockState(p));
            }
        }
        return m;
    }

    // tudo que o mod guarda do jogador fora dele (mapas estaticos por entidade, uuid ou id), mais atributos, marcas e o PowerData
    private static java.util.TreeMap<String, String> estado() {
        java.util.TreeMap<String, String> r = new java.util.TreeMap<>();
        List<Object> chaves = List.of(eu, eu.getUUID(), eu.getId());
        for (var c : net.neoforged.fml.ModList.get().getModFileById("soulsbattlegrounds").getFile().getScanResult().getClasses()) {
            String n = c.clazz().getClassName();
            if (!n.startsWith("com.starkinhon.battlegroundsmod.") || n.contains(".client.") || n.contains(".mixin.") || n.contains("Client") || n.contains("ModPayloads")) {
                continue;
            }
            try {
                Class<?> k = Class.forName(n, false, ProvaX1.class.getClassLoader());
                for (Field q : k.getDeclaredFields()) {
                    if (!java.lang.reflect.Modifier.isStatic(q.getModifiers()) || !Map.class.isAssignableFrom(q.getType()) && !Collection.class.isAssignableFrom(q.getType())) {
                        continue;
                    }
                    q.setAccessible(true);
                    Object o = q.get(null);
                    for (Object ch : chaves) {
                        if (o instanceof Map<?, ?> mapa && mapa.containsKey(ch)) {
                            r.put(k.getSimpleName() + "." + q.getName(), valor(mapa.get(ch)));
                        } else if (o instanceof java.util.Set<?> set && set.contains(ch)) {
                            r.put(k.getSimpleName() + "." + q.getName(), "sim");
                        }
                    }
                }
            } catch (Throwable x) {
                // classe que nao abre fora do lugar dela
            }
        }
        for (var a : eu.getAttributes().getSyncableAttributes()) {
            if (!a.getModifiers().isEmpty()) {
                r.put("atributo " + a.getAttribute().getRegisteredName(), a.getModifiers().toString());
            }
        }
        r.put("corpo", "grav " + eu.isNoGravity() + " inv " + eu.isInvisible() + " fisica " + eu.noPhysics + " voo " + eu.getAbilities().mayfly + eu.getAbilities().flying + " marcas " + eu.getTags()
                + " dados " + eu.getPersistentData() + " modo " + eu.gameMode.getGameModeForPlayer());
        PowerData d = eu.getData(ModAttachments.POWER);
        for (Field q : PowerData.class.getDeclaredFields()) {
            if (!java.lang.reflect.Modifier.isStatic(q.getModifiers())) {
                try {
                    q.setAccessible(true);
                    r.put("alma." + q.getName(), valor(q.get(d)));
                } catch (Throwable x) {
                    // idem
                }
            }
        }
        return r;
    }

    private static String valor(Object o) {
        String t = o == null ? "null" : o instanceof int[] i ? Arrays.toString(i) : o instanceof long[] l ? Arrays.toString(l) : o instanceof float[] g ? Arrays.toString(g) : o.toString();
        return t.replaceAll("@[0-9a-f]+", "").substring(0, Math.min(90, t.replaceAll("@[0-9a-f]+", "").length()));
    }

    private static java.util.TreeMap<String, String> limpo;

    private static void compara(String quando) {
        var agora = estado();
        StringBuilder b = new StringBuilder();
        agora.forEach((k, v) -> {
            if (!v.equals(limpo.get(k))) {
                b.append(k).append(": ").append(limpo.get(k)).append(" -> ").append(v).append(" ; ");
            }
        });
        limpo.keySet().stream().filter(k -> !agora.containsKey(k)).forEach(k -> b.append(k).append(" sumiu ; "));
        diz(par[0] + " x " + par[1] + " | " + quando + " | ESTADO " + b);
    }

    private static void sobras(Object m, String quando) {
        List<String> tarefas = new ArrayList<>();
        for (String lista : List.of("ACTIVE", "PENDING")) {
            for (Object e : (Collection<?>) le(null, Tasks.class, lista)) {
                Entity dono = (Entity) le(e, e.getClass(), "owner");
                if ((boolean) le(e, e.getClass(), "cancelled")) {
                    continue;
                }
                String classe = le(e, e.getClass(), "task").getClass().getName();
                tarefas.add(classe.substring(classe.lastIndexOf('.') + 1).replaceAll("\\$\\$Lambda.*", "") + "(" + (dono == null ? "ninguem" : dono.getType().toShortString() + "#" + dono.getId()) + ((boolean) le(e, e.getClass(), "system") ? " sistema" : "")
                        + " idade " + le(e, e.getClass(), "age") + ")");
            }
        }
        LivingEntity bot = ((LivingEntity[]) le(m, m.getClass(), "bodies"))[1];
        List<String> ents = new ArrayList<>();
        for (Entity e : eu.serverLevel().getEntities((Entity) null, eu.getBoundingBox().inflate(200), e -> !(e instanceof Player) && e != bot)) {
            ents.add(e.getType().toShortString() + "@" + e.blockPosition().toShortString());
        }
        diz(par[0] + " x " + par[1] + " | " + quando + " | tarefas " + tarefas + " | entidades " + ents.size() + " " + ents.subList(0, Math.min(6, ents.size())) + " | recargas "
                + Arrays.toString(eu.getData(ModAttachments.POWER).cooldowns) + " ult " + eu.getData(ModAttachments.POWER).ult + " ocupado " + eu.getData(ModAttachments.POWER).busyTicks
                + (bot == null ? "" : " bot " + Arrays.toString(bot.getData(ModAttachments.POWER).cooldowns)) + " | efeitos " + eu.getActiveEffects() + (bot == null ? "" : bot.getActiveEffects())
                + " | vida " + eu.getHealth() + "/" + eu.getMaxHealth());
        if (foto != null) {
            int n = 0;
            StringBuilder b = new StringBuilder();
            for (var q : foto.entrySet()) {
                BlockState agora = eu.serverLevel().getBlockState(q.getKey());
                if (agora != q.getValue() && n++ < 4) {
                    b.append(q.getKey().toShortString()).append(' ').append(q.getValue()).append(" -> ").append(agora).append("; ");
                }
            }
            diz(par[0] + " x " + par[1] + " | " + quando + " | blocos diferentes " + n + " " + b);
        }
        com.starkinhon.soulsdev.client.ProvaX1Cliente.sobras(par[0] + "-" + par[1], quando);
        if (!quando.contains("+") && limpo != null) {
            compara(quando);
        }
    }

    @SubscribeEvent
    static void tick(ServerTickEvent.Post ev) {
        if (eu == null) {
            return;
        }
        t++;
        Object m = partida();
        int fase = m == null ? 0 : (int) le(m, m.getClass(), "phase");
        LivingEntity bot = m == null ? null : ((LivingEntity[]) le(m, m.getClass(), "bodies"))[1];
        switch (passo) {
            case 0 -> {
                if (m == null && t > 20) {
                    par = FILA.poll();
                    if (par == null) {
                        diz("FIM");
                        eu = null;
                        return;
                    }
                    foto = null;
                    limpo = null;
                    soltou = vez = 0;
                    X1.act(eu, X1.BOT, par[0], par[1], arena);
                    passo(1);
                }
            }
            case 1 -> {
                if (fase == X1.ROUND && (int) le(m, m.getClass(), "t") == 3 && limpo == null) {
                    limpo = estado();
                }
                if (fase == X1.FIGHT && bot != null) {
                    List<Integer> l = new ArrayList<>(List.of(0, 1, 2, 4, 5, 6, 7, 8, 9, 10, 12));
                    java.util.Collections.shuffle(l, DADO);
                    l.add(l.size() - DADO.nextInt(3), 3);
                    l.add(l.size() - DADO.nextInt(3), 11);
                    ordem = l.stream().mapToInt(i -> i).toArray();
                    if (foto == null) {
                        foto = fotografa(eu.serverLevel(), eu.blockPosition());
                    }
                    passo(2);
                } else if (t > 1200) {
                    diz("TRAVOU " + par[0] + " x " + par[1] + " fase " + fase);
                    X1.act(eu, X1.QUIT, "", "", "");
                    passo(0);
                }
            }
            case 2 -> {
                if (fase != X1.FIGHT || bot == null) {
                    passo(3);
                    return;
                }
                enche(eu);
                enche(bot);
                if (t % 6 == 0) {
                    // (as ults por ultimo em cada volta, senao a cena delas prende os outros golpes)
                    solta(eu, ordem[vez % 13], bot);
                    solta(bot, ordem[(vez + 6) % 13], eu);
                    vez++;
                }
                if (t >= SOLTANDO) {
                    int blocos = 0;
                    for (var q : foto.entrySet()) {
                        blocos += eu.serverLevel().getBlockState(q.getKey()) != q.getValue() ? 1 : 0;
                    }
                    diz(par[0] + " x " + par[1] + " | soltou " + soltou + " | quebrou " + blocos
                            + " | passiva do Kokushibo " + com.starkinhon.battlegroundsmod.power.powers.kokushibo.OniBody.passive(eu)
                            + com.starkinhon.battlegroundsmod.power.powers.kokushibo.OniBody.phase(eu) + " no mundo " + eu.level().getGameRules().getBoolean(com.starkinhon.battlegroundsmod.power.powers.kokushibo.OniBody.PASSIVE)
                            + " visao " + eu.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION) + " hora " + eu.level().getDayTime() + " vida max " + eu.getMaxHealth() + " " + bot.getMaxHealth());
                    com.starkinhon.soulsdev.client.ProvaX1Cliente.sobras(par[0] + "-" + par[1], "luta");
                    // quem cai: um de cada vez
                    LivingEntity cai = (int) le(m, m.getClass(), "round") % 2 == 1 ? bot : eu;
                    cai.setHealth(0.5f);
                    cai.invulnerableTime = 0;
                    cai.hurt(cai.damageSources().genericKill(), 1e6f);
                    passo(3);
                }
            }
            case 3 -> {
                if (fase == X1.ROUND && (int) le(m, m.getClass(), "t") == 3 || fase == X1.FIGHT && t > 60) {
                    if (bot instanceof Mob mob) {
                        mob.setNoAi(true);
                    }
                    sobras(m, "round " + le(m, m.getClass(), "round"));
                    passo(4);
                } else if (t > 600) {
                    diz("TRAVOU " + par[0] + " x " + par[1] + " fase " + fase);
                    X1.act(eu, X1.QUIT, "", "", "");
                    passo(0);
                }
            }
            case 4 -> {
                if (fase == X1.FIGHT && t == 60) {
                    sobras(m, "round " + le(m, m.getClass(), "round") + " +60");
                    if ((int) le(m, m.getClass(), "round") < voltas) {
                        if (bot instanceof Mob mob) {
                            mob.setNoAi(false);
                        }
                        passo(1);
                    } else {
                        X1.act(eu, X1.QUIT, "", "", "");
                        passo(0);
                    }
                } else if (t > 400 || m == null) {
                    diz("TRAVOU " + par[0] + " x " + par[1] + " fase " + fase);
                    X1.act(eu, X1.QUIT, "", "", "");
                    passo(0);
                }
            }
            default -> {
            }
        }
    }
}
