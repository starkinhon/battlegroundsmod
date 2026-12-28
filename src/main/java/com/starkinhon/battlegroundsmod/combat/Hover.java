// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Lifted into the air and kept there while a move lasts (Goku's Genki Dama: about 10 blocks over the ground while he
// gathers it, Stark 2026-11-29, so the crater under the blast never swallows him and the aim is better from up there).
// lift() picks the height (never through a ceiling: it stops under it), tick() raises the body a little each tick (by
// its own speed, so a player's view glides up instead of jumping) and then keeps it hanging, and release() lets go:
// gravity back, a slow glide down, no fall damage until it lands however high it hung (Pain's Vila: 40 blocks over a
// 24 deep crater killed its own user, 2026-12-23), and the flight it lent revoked. A body saved while hanging (the
// world closed, a logout) comes back with its gravity and flight as they were: the saved tag is read when it joins.
public final class Hover {
    private static final String TAG = "soulsbattlegrounds.hover";
    private static final String TAG_FLY = "soulsbattlegrounds.hover_fly";
    // never longer than this rising (a ceiling or a wall stopped it short): from then on it just hangs where it is
    private static final int RISE_MAX = 40;
    // let go and still on the way down: no fall damage from this drop (longest: 20 s, the void ends it before)
    private static final int FALL_MAX = 400;
    private static final Set<LivingEntity> FALLING = Collections.newSetFromMap(new WeakHashMap<>());

    private final LivingEntity entity;
    private final double topY;
    private final double anchorX;
    private final double anchorZ;
    private final boolean hadNoGravity;
    private boolean grantedFly;
    private boolean risen;
    private boolean released;
    private int age;

    private Hover(LivingEntity entity, double topY) {
        this.entity = entity;
        this.topY = topY;
        this.anchorX = entity.getX();
        this.anchorZ = entity.getZ();
        this.hadNoGravity = entity.isNoGravity();
    }

    // Starts hanging height blocks over the ground under the entity (or where it already is, if higher or flying).
    public static Hover lift(LivingEntity entity, ServerLevel level, double height) {
        Vec3 at = entity.position();
        double top = at.y;
        boolean flying = entity instanceof ServerPlayer player && player.getAbilities().flying;
        if (!flying) {
            Vec3 from = at.add(0, 0.5, 0);
            HitResult down = level.clip(new ClipContext(from, from.add(0, -(height + 14), 0), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, entity));
            double ground = down.getType() == HitResult.Type.MISS ? at.y : down.getLocation().y;
            double want = ground + height;
            if (want > at.y) {
                // A ceiling (a cave, a house): it stops with the head a little under it.
                double head = at.y + entity.getBbHeight();
                Vec3 up0 = new Vec3(at.x, head - 0.1, at.z);
                HitResult up = level.clip(new ClipContext(up0, new Vec3(at.x, want + entity.getBbHeight() + 0.3, at.z),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
                double ceiling = up.getType() == HitResult.Type.MISS ? Double.MAX_VALUE
                        : up.getLocation().y - entity.getBbHeight() - 0.3;
                top = Math.max(at.y, Math.min(want, ceiling));
            }
        }
        Hover hover = new Hover(entity, top);
        entity.setNoGravity(true);
        entity.addTag(TAG);
        if (entity instanceof ServerPlayer player && !player.getAbilities().mayfly && !player.isCreative() && !player.isSpectator()) {
            // Hanging in the air for up to a minute: a server without allow-flight would kick them for flying.
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            player.addTag(TAG_FLY);
            hover.grantedFly = true;
        }
        return hover;
    }

    // One tick: rising while it has not got there, hanging after. True once it is up (the move can hold it still then).
    public boolean tick() {
        if (released) {
            return true;
        }
        age++;
        entity.resetFallDistance();
        double gap = topY - entity.getY();
        if (!risen && (gap < 0.08 || age >= RISE_MAX || age > 3 && entity.verticalCollision && !entity.onGround())) {
            risen = true;
        }
        double dy = risen ? Mth.clamp(gap * 0.3, -0.2, 0.2) : Mth.clamp(gap * 0.2, 0.05, 0.9);
        if (risen && Math.abs(gap) < 0.05) {
            dy = 0;
        }
        // Straight up from where it began (no drifting off with the keys while rising).
        entity.setDeltaMovement((anchorX - entity.getX()) * 0.5, dy, (anchorZ - entity.getZ()) * 0.5);
        entity.hurtMarked = true;
        return risen;
    }

    // Lets go (safe to call more than once): gravity back and glideTicks of slow falling (gone again once it lands).
    public void release(int glideTicks) {
        if (released) {
            return;
        }
        released = true;
        entity.removeTag(TAG);
        entity.setNoGravity(hadNoGravity);
        if (grantedFly && entity instanceof ServerPlayer player) {
            revokeFly(player);
        }
        entity.resetFallDistance();
        if (!entity.isAlive() || entity.isRemoved() || hadNoGravity || glideTicks <= 0 || entity.onGround()) {
            return;
        }
        MobEffectInstance glide = new MobEffectInstance(MobEffects.SLOW_FALLING, glideTicks, 0, false, false, false);
        entity.addEffect(glide);
        FALLING.add(entity);
        Tasks.addSystem(t -> {
            if (!entity.isAlive() || entity.isRemoved() || t >= Math.max(glideTicks, FALL_MAX)) {
                FALLING.remove(entity);
                return true;
            }
            entity.resetFallDistance();
            if (t > 2 && (entity.onGround() || entity.isInWater())) {
                // Landed: the glide goes (left on, every jump after would float), only the one this gave.
                MobEffectInstance now = entity.getEffect(MobEffects.SLOW_FALLING);
                if (now != null && now.getDuration() <= glideTicks && !now.isVisible() && !now.isAmbient()) {
                    entity.removeEffect(MobEffects.SLOW_FALLING);
                }
                FALLING.remove(entity);
                return true;
            }
            return false;
        });
    }

    private static void revokeFly(ServerPlayer player) {
        player.removeTag(TAG_FLY);
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        // Survival or adventure: Minecraft keeps mayfly saved with the player, so the lent flight is taken back here
        // (the Voo technique gives its own back on its next tick to whoever knows it).
        player.getAbilities().mayfly = false;
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
    }

    public static void register() {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Hover::onJoin);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Hover::onFall);
    }

    private static void onFall(net.neoforged.neoforge.event.entity.living.LivingFallEvent event) {
        if (!event.getEntity().level().isClientSide() && FALLING.contains(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    // Saved while hanging (nothing ticks it any more): gravity and flight back as they were.
    private static void onJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity entity) || !entity.getTags().contains(TAG)) {
            return;
        }
        entity.removeTag(TAG);
        entity.setNoGravity(false);
        if (entity instanceof ServerPlayer player && player.getTags().contains(TAG_FLY)) {
            revokeFly(player);
        }
    }

    // Nothing of the last round stays with it (combat/FreshStart).
    public static void forget(LivingEntity caster) {
        FALLING.remove(caster);
    }
}
