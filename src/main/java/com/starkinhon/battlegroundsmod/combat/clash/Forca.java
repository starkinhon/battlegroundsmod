// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat.clash;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.boss.FreezaTotalEntity;
import com.starkinhon.battlegroundsmod.boss.HashiramaEntity;
import com.starkinhon.battlegroundsmod.boss.TojiEntity;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.Tiers;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Goku;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

// How strong a move is in a clash de poderes: ONE sum from 0 to 100 (Stark 2026-12-31: "refazer o sistema de força dos
// ataques [...] pq isso me fode ate hj, n entendo nada"; forja/clash-v2/site/forca.js, approved the same day). The move +
// the soul + the tier + the buffs that are on. 2 points are worth about one press a second; from ENGOLE on the stronger
// one swallows the other whatever the presses do. Only the clash uses it: no damage changes with it.
public final class Forca {
    // The move, by what it is: let go at once, charged, an ult.
    public static final float RAPIDO = 15;
    public static final float CARREGADO = 30;
    public static final float ULT = 45;

    static final int ALMA_SUB = 5;
    static final int ALMA_DIVINA = 25;
    static final int ALMA_CHEFE = 30;
    // Kaioken, x3, x10, x20 (x20 levels a SubAlma's ult)
    static final int[] KAIOKEN = {3, 6, 10, 15};
    static final int FORCA = 3;
    static final int FORCA_MAX = 9;
    static final int DESPERTAR = 5;
    static final int COPIA = 3;
    static final int BUFF_MAX = 15;
    // what is left of the move's points when it is let go with no charge at all
    static final float SOLTO = 0.6f;

    private Forca() {
    }

    // golpe: RAPIDO, CARREGADO or ULT (what the move says when it takes part).
    static int soma(LivingEntity owner, float golpe) {
        return golpe(owner, golpe) + alma(owner) + (Tiers.HUMANO - Tiers.of(owner)) + buffs(owner);
    }

    // The charge only touches the move's own points. A move that doesn't charge counts as full, and so does a bot.
    private static int golpe(LivingEntity owner, float golpe) {
        float carga = 1;
        if (owner instanceof ServerPlayer) {
            PowerData data = owner.getData(ModAttachments.POWER);
            // charged in the last 5 s: this move's charge
            if (owner.level().getGameTime() - data.chargeReportedAt <= 100) {
                carga = Mth.clamp(data.chargeProgress, 0, 1);
            }
        }
        return Math.round(golpe * (SOLTO + (1 - SOLTO) * carga));
    }

    // A technique a master taught (no soul worn) 0, SubAlma 5, divine soul 25, final boss 30.
    private static int alma(LivingEntity owner) {
        if (owner instanceof FreezaTotalEntity || owner instanceof HashiramaEntity || owner instanceof TojiEntity) {
            return ALMA_CHEFE;
        }
        String power = owner.getData(ModAttachments.POWER).power;
        if (power == null || power.isEmpty() || Powers.isInnate(power)) {
            return 0;
        }
        return Powers.isSub(power) ? ALMA_SUB : ALMA_DIVINA;
    }

    private static int buffs(LivingEntity owner) {
        int b = 0;
        if (SubCommon.hasState(owner, DbCommon.KAIOKEN)) {
            b += KAIOKEN[Mth.clamp(Goku.kaiokenLevel(owner), 0, KAIOKEN.length - 1)];
        }
        // the Strength effect, whoever gives it (the Modo Sábio is Strength II)
        MobEffectInstance forca = owner.getEffect(MobEffects.DAMAGE_BOOST);
        if (forca != null) {
            b += Math.min(FORCA_MAX, FORCA * (forca.getAmplifier() + 1));
        }
        if (owner.getData(ModAttachments.POWER).awakened) {
            b += DESPERTAR;
        }
        if (SubCommon.hasState(owner, NrCommon.COPY)) {
            b += COPIA;
        }
        return Math.min(BUFF_MAX, b);
    }
}
