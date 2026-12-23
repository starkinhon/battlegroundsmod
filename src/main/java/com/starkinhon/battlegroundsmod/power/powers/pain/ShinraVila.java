// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.pain;

import com.starkinhon.battlegroundsmod.combat.Hover;
import com.starkinhon.battlegroundsmod.combat.Ruin;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// V, Shinra Tensei over the whole village (preview SCENES.vila), the ult. He rises 40 blocks in 1.9 s, the world stops
// and greys for a second, and at 2.9 s a shell to radius 92 (eased out, power 2.2, in 2.7 s) wipes everything: 60% of a
// life right under him down to 15% at 84 blocks, a crater of 84 that follows where the shell meets the ground. He hangs
// there 3 s more (the window to punish him) and glides down. Not blockable.
public final class ShinraVila {
    static final double H = 40, RMAX = 92, CRATER = 84, DEPTH = 24;
    static final int RISE = 38, RELEASE = 58, SHELL = 54, HANG = 64;

    private ShinraVila() {
    }

    public static boolean use(LivingEntity caster, ServerLevel level) {
        if (Pain.gravityLocked(caster)) {
            return Pain.gravityNo(caster);
        }
        PowerData data = caster.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER);
        int interrupts = data.interrupts;
        SubCommon.busy(caster, RELEASE + HANG);
        SubCommon.pose(caster, "pain.vila");
        Pain.eyes(level, caster, 0.8f, RELEASE + 20);
        Hover hover = Hover.lift(caster, level, H);
        Vec3 feet0 = caster.position();
        int g0 = Ruin.ground(level, Mth.floor(feet0.x), Mth.floor(feet0.z));
        SubCommon.sound(level, feet0, SoundEvents.BEACON_POWER_SELECT, 2f, 0.4f);
        Pain.lockGravity(caster, RELEASE + HANG);
        Tasks.add(age -> {
            hover.tick();
            if (age < RELEASE && (!caster.isAlive() || data.interrupts != interrupts)) {
                hover.release(20);
                return true;
            }
            if (age == 40) {
                // the world stops
                Pain.grey(level, caster.position(), 0.85f, RELEASE - 40 + 2);
                SubNet.send(level, PnNet.RING, caster.getId(), new Vec3(feet0.x, g0 + 1.05, feet0.z), Vec3.ZERO, 30, RELEASE - 40, 1);
                SubCommon.sound(level, caster.position(), SoundEvents.WARDEN_SONIC_CHARGE, 4f, 0.5f);
                Pain.eyes(level, caster, 1.4f, 30);
            }
            if (age == RELEASE) {
                Vec3 o = caster.position().add(0, 0.6, 0);
                Pain.hit(level, o, true);
                SubCommon.sound(level, o, SoundEvents.GENERIC_EXPLODE.value(), 8f, 0.3f);
                SubCommon.sound(level, o, SoundEvents.WARDEN_SONIC_BOOM, 8f, 0.4f);
                SubCommon.sound(level, o, SoundEvents.LIGHTNING_BOLT_THUNDER, 6f, 0.5f);
                Pain.Shell opt = new Pain.Shell();
                opt.damageIn = Pain.frac(0.60);
                opt.damageOut = Pain.frac(0.15);
                opt.flatR = CRATER;
                opt.ease = 2.2;
                opt.foePow = 3.2;
                opt.foeUp = 1.0;
                opt.stun = 30;
                opt.style = 1;
                opt.blocks = false;
                Pain.shinra(caster, level, o, RMAX, SHELL, opt);
                // the crater follows the shell where it meets the ground (it gets there at about a fifth of its time)
                double h = o.y - g0;
                int delay = (int) Math.round(SHELL * (1 - Math.pow(1 - Math.min(1, h / RMAX), 1 / 2.2)));
                PnCarve.bowl(level, feet0.x, feet0.z, CRATER, DEPTH, SHELL - delay, delay, 0, 2.2, g0,
                        (pos, s, u) -> Chibaku.fling(level, pos, s, new Vec3(feet0.x, g0, feet0.z), 2.0 * (1 - u * 0.6), 0.04f));
            }
            if (age >= RELEASE + HANG) {
                hover.release(30);
                return true;
            }
            return false;
        });
        return true;
    }
}
