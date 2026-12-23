// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gilgamesh;

import java.util.HashMap;
import java.util.Map;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.combat.RuinNet;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

// Shift+Z, Espelho do Rei (preview SCENES.espelho). A portal spits a mirror with a gold frame in front of him; for 1 s a
// technique (or an arrow) that reaches him from the front does nothing and goes back to whoever sent it, faster than it came.
// A punch goes through: it only gives energy back.
public final class Espelho {
    private static final int UP = 3, WINDOW = 24;
    private static final Map<Integer, Mirror> ON = new HashMap<>();

    private static final class Mirror {
        Vec3 at, fw;
        long from, until;
        boolean used;
    }

    private Espelho() {
    }

    static void register() {
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, Espelho::onHurt);
    }

    static void resetStatics() {
        ON.clear();
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        SubCommon.busy(caster, WINDOW);
        SubCommon.pose(caster, "gilgamesh.espelho");
        Mirror m = new Mirror();
        m.fw = Combat.flatLook(caster);
        m.at = Gilgamesh.w(caster.position(), m.fw, 2.1, 0, 1.35);
        m.from = level.getGameTime() + UP;
        m.until = level.getGameTime() + WINDOW;
        ON.put(caster.getId(), m);
        GgNet.send(level, GgNet.MIRROR, caster.getId(), m.at, m.fw.x, m.fw.z, WINDOW / 20.0);
        Gilgamesh.portalSound(level, m.at, 2f);
        SubCommon.sound(level, m.at, SoundEvents.GLASS_PLACE, 1.4f, .7f);
        Tasks.later(WINDOW + 1, () -> ON.remove(caster.getId(), m));
        return true;
    }

    private static void onHurt(LivingIncomingDamageEvent event) {
        LivingEntity me = event.getEntity();
        Mirror m = ON.get(me.getId());
        if (m == null || !(me.level() instanceof ServerLevel level) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        long now = level.getGameTime();
        Entity from = event.getSource().getEntity();
        if (now < m.from || now > m.until || from == me || !(Combat.technique() || event.getSource().is(DamageTypeTags.IS_PROJECTILE))) {
            return;
        }
        Vec3 src = event.getSource().getSourcePosition() != null ? event.getSource().getSourcePosition() : from != null ? from.position() : null;
        if (src != null && src.distanceToSqr(me.position()) > 1 && new Vec3(src.x - me.getX(), 0, src.z - me.getZ()).normalize().dot(m.fw) < -.1) {
            return;
        }
        float amount = event.getAmount();
        event.setCanceled(true);
        if (m.used) {
            return;
        }
        m.used = true;
        Vec3 at = m.at.add(m.fw.scale(1.3));
        GgNet.send(level, GgNet.MIRROR_HIT, me.getId(), at);
        GgNet.flash(level, at, 2.4, 0x8AC4FF, .22, 1.1);
        Gilgamesh.hitstop(me, 2);
        SubCommon.sound(level, at, SoundEvents.AMETHYST_CLUSTER_BREAK, 2.5f, .6f);
        SubCommon.sound(level, at, SoundEvents.TRIDENT_HIT, 2f, 1.4f);
        if (from instanceof LivingEntity foe && foe.isAlive()) {
            back(me, level, at, foe, Math.min(Gilgamesh.frac(.24), Math.max(Gilgamesh.frac(.08), amount * 1.2f)));
        }
    }

    // It goes back to whoever sent it: a blue light that runs after them, and the seal bursts where it hits.
    private static void back(LivingEntity me, ServerLevel level, Vec3 at, LivingEntity foe, float damage) {
        Vec3[] p = {at};
        Tasks.add(age -> {
            if (foe.isRemoved() || foe.level() != level || age > 40) {
                return true;
            }
            Vec3 to = Combat.center(foe).subtract(p[0]);
            double far = to.length(), step = 3.4;
            for (int i = 0; i < 3; i++) {
                GgNet.dust(level, p[0].add(to.normalize().scale(Math.min(far, step) * i / 3)), GgNet.BALL, 3, GgNet.BLUE, 1.2, .8, .45, .8, 0, 0);
            }
            GgNet.flash(level, p[0], .9, 0x6CB4FF, .14, 0);
            if (far > step) {
                p[0] = p[0].add(to.scale(step / far));
                return false;
            }
            Vec3 c = Combat.center(foe), g = SubCommon.ground(level, foe.position());
            boolean low = c.y - g.y < 4;
            Gilgamesh.hitstop(foe, 3);
            Combat.hurt(me, foe, damage);
            Combat.push(foe, to, 1.6, .7);
            GgNet.flash(level, c, 2.4, 0x8AC4FF, .22, 1.4);
            GgNet.blast(level, low ? g : c, 7.5, GgNet.SELO, GgNet.AZUL, !low, 1.7);
            RuinNet.ring(level, low ? g : c, 22, 2, !low, 26, 0x8AC4FF);
            if (low) {
                Arsenal.crater(level, g.x, g.z, g.y, 6, 3, 3, 20, .4, 16, 0);
            }
            for (LivingEntity t : Combat.inRadius(level, c, 6.5, me)) {
                if (t != foe) {
                    Combat.hurt(me, t, damage * .5f);
                    Combat.pushFrom(t, c, 1.2, .6);
                }
            }
            SubCommon.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), 3f, .9f);
            return true;
        });
    }
}
