package com.starkinhon.battlegroundsmod.port;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.power.Progression;
import com.starkinhon.battlegroundsmod.power.Tiers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.util.Set;

// Port 1.20.1: a progressão no jogo dos outros mods (Stark, 2026-12-09: "qualquer mob que você mate que não seja
// pacífico já te dê power e soul sync").
//
// No port todo mundo é "mundo livre" (WorldOrigin), que desligava a progressão inteira. Agora ela fica LIGADA (escolha do
// Stark): matar dá Poder e Sincronia, o tier sobe, as skills despertam com a Sincronia, SubAlmas e almas divinas andam
// pelo mundo. /gamerule soulsProgressao false libera tudo de novo (pra gravar).
// O que depende dos lugares do mundo Souls (universos, caminho guiado, mestres, estruturas, Shenlong, intro) continua
// desligado: esses lugares não existem no port. Esse lado usa world() em vez de Progression.on() (PORT_EDITS).
// O livro das almas continua livre: sem intro, ninguém teria como ganhar a primeira alma.
//
// Mob de outro mod conta pelo tamanho dele: vida até 250 pela tabela de sempre (mobsVanilla), acima disso pela vida
// dos nossos tiers (o Sukuna do JujutsuCraft, 800 de vida, vale um Tier 3). Bicho pacífico (vaca, coelho, aldeão,
// golem, peixe, morcego) e pet com dono não valem nada.
//
// /gamerule soulsMobsComuns (padrão false): os nossos inimigos comuns de bioma (maldições menores, feiticeiro renegado)
// não nascem sozinhos no mundo; no jogo de Jujutsu é mais legal enfrentar os mobs dele (Stark, 2026-12-09).
// SubAlmas e almas divinas continuam aparecendo.
public final class PortProgress {
    public static final GameRules.Key<GameRules.BooleanValue> COMMON_MOBS =
            GameRules.register("soulsMobsComuns", GameRules.Category.SPAWNING, GameRules.BooleanValue.create(false));

    private static final Set<String> COMMON = Set.of("maldicao_menor", "maldicao_grau2", "feiticeiro_renegado");
    private static final float TABLE_TOP = 250;

    private PortProgress() {
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, false, MobSpawnEvent.FinalizeSpawn.class, PortProgress::onFinalizeSpawn);
    }

    // A progressão que depende dos lugares do mundo Souls: desligada enquanto o port for só dos mobs.
    public static boolean world(MinecraftServer server) {
        return !PortFlags.MOBS_ONLY && Progression.on(server);
    }

    public static boolean world(ServerPlayer player) {
        return world(player.server);
    }

    // O tier que um mob de OUTRO mod vale ao morrer, ou null quando não vale nada.
    public static Integer foreignTier(LivingEntity victim) {
        if (!hostile(victim)) {
            return null;
        }
        float health = victim.getMaxHealth();
        if (health > TABLE_TOP) {
            for (int tier = Tiers.DEUS; tier <= Tiers.HUMANO; tier++) {
                if (health >= Tiers.health(tier)) {
                    return Math.max(tier, Tiers.DEUS);
                }
            }
        }
        return null; // abaixo disso a tabela de sempre (Progression.tierOf) decide
    }

    // Mob de outro mod que não é pacífico.
    public static boolean hostile(LivingEntity victim) {
        if (victim instanceof Animal || victim instanceof AbstractVillager || victim instanceof AbstractGolem
                || victim instanceof AmbientCreature || (victim instanceof WaterAnimal && !(victim instanceof Enemy))) {
            return false;
        }
        if (victim instanceof OwnableEntity owned && owned.getOwnerUUID() != null) {
            return false;
        }
        var data = victim.getPersistentData();
        if (data.contains("OWNER_UUID") && !data.getString("OWNER_UUID").isEmpty()) {
            return false;
        }
        if (victim instanceof Enemy || victim.getType().getCategory() == MobCategory.MONSTER
                || ForeignFight.jujutsuFighter(data)) {
            return true;
        }
        // NPC de luta de mod que não se diz inimigo: tem ataque
        return victim.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)
                && victim.getAttributeValue(Attributes.ATTACK_DAMAGE) > 0;
    }

    // Progression.tierOf no port: mob de outro mod (hostil) entra mesmo sem ser Enemy.
    public static boolean countsAsEnemy(LivingEntity victim) {
        return victim instanceof Enemy || (ForeignFight.foreign(victim) && hostile(victim));
    }

    private static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType());
        if (id == null || !BattlegroundsMod.MODID.equals(id.getNamespace()) || !COMMON.contains(id.getPath())) {
            return;
        }
        if (!event.getLevel().getLevel().getGameRules().getBoolean(COMMON_MOBS)) {
            event.setSpawnCancelled(true);
        }
    }
}
