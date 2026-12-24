// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.HashMap;
import java.util.Map;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

// Shift+V, Sha Naqba Imuru, he who saw the deep (preview SCENES.visao). For 6 s he sees a golden silhouette of everyone 0.8 s
// ahead of them (only he sees it), and he takes a step aside before a blow lands: twice at most.
public final class Visao {
    private static final int TIME = 120, STEPS = 2;

    private static final class Eye {
        long until, next;
        int left = STEPS;
    }

    private static final Map<Integer, Eye> ON = new HashMap<>();

    private Visao() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, Visao::onHurt);
    }

    static void resetStatics() {
        ON.clear();
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        SubCommon.busy(caster, 10);
        SubCommon.pose(caster, "gilgamesh.visao");
        Eye e = new Eye();
        e.until = level.getGameTime() + TIME;
        ON.values().removeIf(q -> q.until < level.getGameTime());
        ON.put(caster.getId(), e);
        if (caster instanceof ServerPlayer player) {
            GgNet.one(player, GgNet.VISION, caster.getId(), caster.position(), TIME / 20.0);
        }
        Vec3 eyes = caster.getEyePosition().add(Combat.flatLook(caster).scale(.35));
        GgNet.dust(level, eyes, GgNet.BALL, 14, GgNet.GOLDS, 2.4, .16, .7, 1, 0, .6);
        GgNet.flash(level, eyes, .5, 0xFFD070, .3, .2);
        Gilgamesh.sound(level, eyes, ModSounds.GILGAMESH_SV_VISAO, 1);
        return true;
    }

    private static void onHurt(LivingIncomingDamageEvent event) {
        LivingEntity me = event.getEntity();
        Eye e = ON.get(me.getId());
        if (e == null || !(me.level() instanceof ServerLevel level) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        Entity from = event.getSource().getEntity();
        long now = level.getGameTime();
        if (now > e.until) {
            ON.remove(me.getId());
            return;
        }
        if (from == null || from == me || me.isPassenger() || com.starkinhon.battlegroundsmod.combat.Freeze.isFrozen(me)) {
            return;
        }
        if (now < e.next) {
            // the rest of the same blow
            event.setCanceled(true);
            return;
        }
        if (e.left <= 0) {
            return;
        }
        e.left--;
        e.next = now + 8;
        event.setCanceled(true);
        Vec3 d = new Vec3(me.getX() - from.getX(), 0, me.getZ() - from.getZ());
        d = d.lengthSqr() < .01 ? Combat.flatLook(me).scale(-1) : d.normalize();
        Vec3 side = Gilgamesh.right(d).scale(SubCommon.RANDOM.nextBoolean() ? 1 : -1).add(d.scale(.3));
        if (me instanceof ServerPlayer player) {
            Combat.launchSelf(player, side.scale(.95).add(0, .12, 0));
        } else {
            me.setDeltaMovement(side.x * .95, .12, side.z * .95);
        }
        GgNet.dust(level, Combat.center(me), GgNet.SPRAY, 12, GgNet.GOLDS, 2, .16, .7, 1, .6, .5);
        Gilgamesh.loose(level, me.position(), ModSounds.GILGAMESH_SV_DESVIA, 1, Gilgamesh.about(1));
    }
}
