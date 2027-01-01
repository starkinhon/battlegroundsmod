// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.animal.db;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;

import com.starkinhon.battlegroundsmod.combat.Stun;
import net.minecraft.world.level.Level;

// The Dragon Ball biomes' own creatures (Stark 2026-11-11, prévia mobs-db aprovada): Namekiano, Peixe gigante,
// Androide 8, Ladrão Urso and Bora. Models and skins come from tools/mobs/blocky (the same boxes and painting as the
// preview), animated in client/blocky/DbAnims. What they share lives here: a variant (the Namekians' seed), and the
// attack animations, started on the server and sent to the clients as an entity event so the swing lines up with the
// hit. Each attack is a timer here: the hit lands on its own tick, never before the wind-up shows.
public abstract class DbCreature extends Monster {
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(DbCreature.class, EntityDataSerializers.INT);
    private static final byte EVENT_BASE = 110;
    private static final byte EVENT_CANCEL = 119;

    // client: when the attack animation of each kind started (tickCount), -1000 = never
    public int attackStart = -1000;
    public int attackKind;
    // server: ticks into the current attack, 0 = none
    protected int attackTimer;
    protected int attackLength;
    protected int attackImpact;
    protected int attackCurrentKind;

    // ---------- the remade ones (animal/luta) ----------
    // the fight it is in (server), and what the client draws it from (client/luta)
    public com.starkinhon.battlegroundsmod.animal.luta.Lutador luta;
    public Object desenho;
    // not initialized here: registerGoals asks for it from the superclass's constructor
    private com.starkinhon.battlegroundsmod.animal.luta.Fichas.Ficha ficha;
    private boolean fichaLida;
    // the band it was born with, 0 = none yet
    private int grupo;

    private static final net.minecraft.resources.ResourceLocation VIDA_MAIOR =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("soulsbattlegrounds", "bando");

    public com.starkinhon.battlegroundsmod.animal.luta.Fichas.Ficha ficha() {
        if (!fichaLida) {
            ficha = com.starkinhon.battlegroundsmod.animal.luta.Fichas.doId(
                    net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath());
            fichaLida = true;
        }
        return ficha;
    }

    // Fights and looks as the remade preview has it.
    public boolean novo() {
        return ficha() != null;
    }

    public int modelo() {
        return variant() & 255;
    }

    public boolean chefe() {
        return (variant() & 256) != 0;
    }

    public boolean alfa() {
        return (variant() & 512) != 0;
    }

    public int grupo() {
        return grupo;
    }

    public void grupo(int g) {
        grupo = g;
    }

    // came into the world as a band out to fight (Bandos), even of a kind that minds its own business
    private boolean bravo;

    public boolean bravo() {
        return bravo;
    }

    public void bravo(boolean b) {
        bravo = b;
    }

    public float escalaLuta() {
        return ficha().escala(modelo(), chefe(), alfa());
    }

    // Which body, and whether it leads the band or is of the alpha kind: bigger and with more life.
    public void forma(int modelo, boolean chefe, boolean alfa) {
        setVariant(modelo | (chefe ? 256 : 0) | (alfa ? 512 : 0));
        var vida = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        double k = (chefe ? 2.1 : 1) * (alfa ? 1.5 : 1) - 1;
        if (vida != null) {
            vida.removeModifier(VIDA_MAIOR);
            if (k > 0) {
                vida.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(VIDA_MAIOR, k,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
            setHealth(getMaxHealth());
        }
        refreshDimensions();
    }

    // Between fights it only stands about; a fight (Lutas) starts when it takes a target or a blow.
    protected void metasNovas(boolean hostil, double guarda) {
        goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
        goalSelector.addGoal(5, new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(6, new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this, net.minecraft.world.entity.player.Player.class, 12f));
        goalSelector.addGoal(7, new net.minecraft.world.entity.ai.goal.RandomLookAroundGoal(this));
        targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this,
                net.minecraft.world.entity.player.Player.class, 10, true, false,
                p -> (hostil || bravo) && p.distanceToSqr(this) < (bravo ? ficha().voa > 3 ? 32 * 32 : 20 * 20 : guarda * guarda) && podeMirar(p)));
    }

    public boolean podeMirar(LivingEntity p) {
        return p.isAlive() && !p.isSpectator() && !com.starkinhon.battlegroundsmod.universe.NarutoActivities.isAllyOf(this, p) && !(p instanceof net.minecraft.world.entity.player.Player j && j.isCreative())
                && !com.starkinhon.battlegroundsmod.item.SoulCandyItem.outOfBody(p)
                && !com.starkinhon.battlegroundsmod.combat.Intangible.is(p)
                && !com.starkinhon.battlegroundsmod.power.powers.gojo.InfiniteVoid.apart(this, p)
                && !com.starkinhon.battlegroundsmod.power.powers.sukuna.ShrineDomain.apart(this, p)
                && !com.starkinhon.battlegroundsmod.power.powers.sub.jj.ItadoriDomain.apart(this, p);
    }

    protected EntityDimensions tamanhoNovo() {
        float k = escalaLuta();
        return EntityDimensions.scalable(net.minecraft.util.Mth.clamp(ficha().raio * 2 * k, 0.5f, 2.6f), net.minecraft.util.Mth.clamp(ficha().alto * k, 0.5f, 5f));
    }

    @Override
    public EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        return novo() ? tamanhoNovo() : super.getDefaultDimensions(pose);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || luta != null;
    }

    @Override
    public void travel(Vec3 input) {
        if (luta == null) {
            super.travel(input);
        }
    }

    @Override
    public boolean isPushable() {
        return luta == null && super.isPushable();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        // a band goes all together, out of sight
        return luta == null && (grupo == 0 || distance > 84 * 84) && super.removeWhenFarAway(distance);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (!novo() || level().isClientSide || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (isDeadOrDying()) {
            return false;
        }
        if (luta == null && source.getEntity() instanceof LivingEntity de && de != this && !(de instanceof DbCreature o && o.grupo == grupo && grupo != 0)
                && !(de instanceof net.minecraft.world.entity.player.Player p && p.isCreative())) {
            com.starkinhon.battlegroundsmod.animal.luta.Lutas.comeca(this, de);
        }
        if (luta == null) {
            return super.hurt(source, amount);
        }
        if (source.getEntity() == null && (source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL) || source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)
                || source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING))) {
            return false;
        }
        if (invulnerableTime > 10 && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_COOLDOWN) && amount <= lastHurt) {
            return false;
        }
        float dano = com.starkinhon.battlegroundsmod.animal.luta.Lutas.apanha(this, source, amount);
        if (dano <= 0) {
            return false;
        }
        // the fight already threw it back
        Vec3 v = getDeltaMovement();
        boolean foi = super.hurt(source, dano);
        setDeltaMovement(v);
        if (dano == Float.MAX_VALUE && isAlive()) {
            setHealth(0);
            die(source);
        }
        return foi;
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        super.die(source);
        if (!level().isClientSide) {
            com.starkinhon.battlegroundsmod.animal.luta.Lutas.morreu(this);
        }
    }

    // ticks since it died: its own fall and fade play instead of vanilla's
    public int queda;

    @Override
    protected void tickDeath() {
        if (!novo()) {
            super.tickDeath();
            return;
        }
        hurtTime = 0;
        if (++queda >= 60 && luta == null && !level().isClientSide && !isRemoved()) {
            remove(RemovalReason.KILLED);
        }
    }

    protected DbCreature(EntityType<? extends DbCreature> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, 0);
    }

    public int variant() {
        return entityData.get(VARIANT);
    }

    public void setVariant(int v) {
        entityData.set(VARIANT, v);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (VARIANT.equals(key)) {
            refreshDimensions();
            variantChanged();
        }
    }

    // A Namekian's hitbox and health follow its variant.
    protected void variantChanged() {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DbVariant", variant());
        if (grupo != 0) {
            tag.putInt("DbGrupo", grupo);
        }
        if (bravo) {
            tag.putBoolean("DbBravo", true);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setVariant(tag.getInt("DbVariant"));
        grupo = tag.getInt("DbGrupo");
        bravo = tag.getBoolean("DbBravo");
    }

    public boolean attacking() {
        return attackTimer > 0;
    }

    // Starts an attack of this kind: length in ticks, the hit on tick impact.
    protected boolean startAttack(int kind, int length, int impact) {
        if (attackTimer > 0) {
            return false;
        }
        attackCurrentKind = kind;
        attackLength = length;
        attackImpact = impact;
        attackTimer = 1;
        level().broadcastEntityEvent(this, (byte) (EVENT_BASE + kind));
        return true;
    }

    // Called on the impact tick of the current attack.
    protected abstract void impact(int kind);

    // Every tick while an attack plays (for leaps, holds...).
    protected void attackTick(int kind, int tick) {
    }

    // Is the target still where the blow lands: within reach of the body and in front of it (a step back or aside
    // during the wind-up dodges it).
    protected boolean inReach(LivingEntity target, double reach) {
        if (target == null || !target.isAlive()) {
            return false;
        }
        Vec3 to = target.position().subtract(position());
        Vec3 flat = new Vec3(to.x, 0, to.z);
        double gap = Math.sqrt(getBoundingBox().distanceToSqr(target.getBoundingBox().getCenter())) - target.getBbWidth() * 0.5;
        if (gap > reach || Math.abs(to.y) > reach + 1.5) {
            return false;
        }
        if (flat.lengthSqr() < 1.0E-3) {
            return true;
        }
        float yaw = getYRot() * net.minecraft.util.Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-net.minecraft.util.Mth.sin(yaw), 0, net.minecraft.util.Mth.cos(yaw));
        return flat.normalize().dot(fwd) > 0.2 || gap < 0.6;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (novo()) {
            if (getTarget() != null && luta == null && getTarget().distanceToSqr(this) < 26 * 26) {
                com.starkinhon.battlegroundsmod.animal.luta.Lutas.comeca(this, getTarget());
            }
            return;
        }
        // a stun during the wind-up cancels the blow (it never lands from a stunned body)
        if (attackTimer > 0 && attackTimer < attackImpact && Stun.real(this)) {
            attackTimer = 0;
            level().broadcastEntityEvent(this, EVENT_CANCEL);
            return;
        }
        if (attackTimer > 0) {
            getNavigation().stop();
            if (getTarget() != null && attackTimer < attackImpact) {
                getLookControl().setLookAt(getTarget(), 30f, 30f);
            }
            attackTick(attackCurrentKind, attackTimer);
            if (attackTimer == attackImpact) {
                impact(attackCurrentKind);
            }
            attackTimer = attackTimer >= attackLength ? 0 : attackTimer + 1;
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_CANCEL) {
            attackStart = -1000;
            return;
        }
        if (id >= EVENT_BASE && id < EVENT_BASE + 8) {
            attackStart = tickCount;
            attackKind = id - EVENT_BASE;
            return;
        }
        super.handleEntityEvent(id);
    }

    // 0..1 through the attack animation of this length (seconds), or -1 when none is playing.
    public float attackProgress(float age, float seconds) {
        float p = (age - attackStart) / (seconds * 20f);
        return p >= 0 && p < 1 ? p : -1;
    }
}
