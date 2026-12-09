package com.starkinhon.battlegroundsmod.port;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;

// Port 1.20.1: nossos personagens contra os mobs de OUTROS mods de anime (JujutsuCraft, Mine Piece, mods do Orca...).
// O objetivo do port é o vídeo deles lutando (Stark, 2026-12-09).
//
// Por que o dano não passava: o JujutsuCraft cancela todo golpe que não é dele (LivingAttackEvent) e aplica de novo
// como "jujutsucraft:damage_combat", que passa pela armadura; e os NPCs dele têm armadura 30 e Resistência IV
// (Sukuna: 800 de vida, armadura 30, Resistência IV, Força 25). Um soco nosso chegava a ~4%, uma técnica a ~15%:
// na prática nada. Mods do Orca vão pelo mesmo caminho com armadura e força gigantes.
//
// A regra: o golpe de um personagem nosso num mob de outro mod
// - não passa pelo LivingAttackEvent (outro mod não cancela nem troca o golpe; o mixin pula só esse evento);
// - ignora a armadura, a dureza, a Resistência e a Proteção do alvo (eles são a "defesa de mangá" do outro mod; a nossa
//   escala já conta com a defesa do NOSSO sistema, Escudo/Resistência/Armadura por tier);
// - vezes /gamerule soulsDanoEmOutrosMods (em %, padrão 100).
// O golpe do mob de outro mod num personagem nosso passa pela nossa defesa normal (Escudo do tier, Resistência), vezes
// /gamerule soulsDanoDeOutrosMods (em %, padrão 100). Conta de 2026-12-09 com o Sukuna do JujutsuCraft x o nosso:
// cada um mata o outro mais ou menos no mesmo número de golpes que mataria um igual do próprio mod.
//
// E /gamerule soulsLutarOutrosMods (padrão true): nossos personagens partem pra cima dos mobs fortes de outros mods
// sozinhos (inimigos, NPCs de luta do JujutsuCraft, ou vida >= 60), como já fazem entre eles.
public final class ForeignFight {
    public static final GameRules.Key<GameRules.BooleanValue> HUNT =
            GameRules.register("soulsLutarOutrosMods", GameRules.Category.MOBS, GameRules.BooleanValue.create(true));
    public static final GameRules.Key<GameRules.IntegerValue> DEALT =
            GameRules.register("soulsDanoEmOutrosMods", GameRules.Category.MOBS, GameRules.IntegerValue.create(100));
    public static final GameRules.Key<GameRules.IntegerValue> TAKEN =
            GameRules.register("soulsDanoDeOutrosMods", GameRules.Category.MOBS, GameRules.IntegerValue.create(100));

    // Vida a partir da qual um mob qualquer de outro mod já é "forte" pra caçar.
    private static final float STRONG_HEALTH = 60;

    // Quem está levando de novo o golpe já escalado (o mixin não escala duas vezes o mesmo golpe).
    public static LivingEntity rescaling;

    private ForeignFight() {
    }

    // Só pra carregar a classe (registra as gamerules) no construtor do mod.
    public static void init() {
    }

    private static String namespace(Entity entity) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id == null ? "minecraft" : id.getNamespace();
    }

    // Mob de outro mod: nem vanilla, nem nosso, nem jogador.
    public static boolean foreign(Entity entity) {
        if (!(entity instanceof LivingEntity) || entity instanceof Player || entity instanceof ArmorStand) {
            return false;
        }
        String ns = namespace(entity);
        return !"minecraft".equals(ns) && !BattlegroundsMod.MODID.equals(ns);
    }

    // Personagem nosso: entidade do mod, ou jogador com alma do Souls.
    public static boolean ours(Entity entity) {
        if (entity == null) {
            return false;
        }
        if (entity instanceof Player player) {
            if (!Att.has(player, ModAttachments.POWER)) {
                return false;
            }
            String power = Att.get(player, ModAttachments.POWER).power;
            return power != null && !power.isEmpty();
        }
        return BattlegroundsMod.MODID.equals(namespace(entity));
    }

    // Golpe nosso num mob de outro mod. /kill, vazio e afins ficam de fora.
    public static boolean oursOnForeign(LivingEntity target, DamageSource source) {
        return source != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && foreign(target) && ours(source.getEntity());
    }

    // Golpe nosso que não passa pelo LivingAttackEvent (o mixin pula o evento). Além do mob de outro mod, vale pra mob
    // vanilla, mob nosso (boneco de treino, chefes) e jogador com alma: o JujutsuCraft cancela e troca TODO golpe que não
    // é dele, então com ele instalado o golpe nosso "falhava" (som de erro, finalizador do combo sem arremesso, Stark
    // 2026-12-09 no modpack dele). Nosso próprio código não usa esse evento (o dano entra pelo LivingHurtEvent). Jogador
    // sem alma (de outro mod) continua com o evento: as defesas do mod dele (Infinito do JJC) valem pra ele.
    public static boolean skipAttackEvent(LivingEntity target, DamageSource source) {
        if (source == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !ours(source.getEntity())) {
            return false;
        }
        return !(target instanceof Player) || ours(target);
    }

    // Golpe de mob de outro mod num personagem nosso.
    public static boolean foreignOnOurs(LivingEntity target, DamageSource source) {
        return source != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && ours(target) && foreign(source.getEntity());
    }

    private static int percent(LivingEntity entity, GameRules.Key<GameRules.IntegerValue> key) {
        return Math.max(0, entity.level().getGameRules().getInt(key));
    }

    // O dano depois das gamerules de % (o mixin chama no começo do LivingEntity.hurt).
    public static float scale(LivingEntity target, DamageSource source, float amount) {
        if (amount <= 0 || target.level().isClientSide()) {
            return amount;
        }
        if (oursOnForeign(target, source)) {
            int p = percent(target, DEALT);
            return p == 100 ? amount : amount * p / 100f;
        }
        if (foreignOnOurs(target, source)) {
            int p = percent(target, TAKEN);
            return p == 100 ? amount : amount * p / 100f;
        }
        return amount;
    }

    // A meta de alvo dos nossos personagens (SoulBoss.registerGoals, via PORT_EDITS): caça os fortes de outros mods.
    public static NearestAttackableTargetGoal<LivingEntity> huntGoal(SoulBoss boss, java.util.function.BooleanSupplier calm) {
        return new NearestAttackableTargetGoal<>(boss, LivingEntity.class, 10, true, false,
                prey -> !calm.getAsBoolean() && prey(boss, prey));
    }

    public static boolean prey(Mob hunter, LivingEntity prey) {
        if (!hunter.level().getGameRules().getBoolean(HUNT) || !prey.isAlive() || !foreign(prey)) {
            return false;
        }
        // shikigami/pet de um jogador fica de fora (quem decide a briga é a varinha)
        if (prey instanceof OwnableEntity owned && owned.getOwnerUUID() != null) {
            return false;
        }
        CompoundTag data = prey.getPersistentData();
        if (data.contains("OWNER_UUID") && !data.getString("OWNER_UUID").isEmpty()) {
            return false;
        }
        return prey instanceof Enemy || prey.getMaxHealth() >= STRONG_HEALTH || jujutsuFighter(data);
    }

    // NPC de luta do JujutsuCraft (feiticeiro, maldição, usuário de maldição): marcado no NBT persistente.
    private static boolean jujutsuFighter(CompoundTag data) {
        return data.getBoolean("jjkChara") || data.getBoolean("CursedSpirit") || data.getBoolean("JujutsuSorcerer")
                || data.getBoolean("CurseUser");
    }
}
