// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import com.starkinhon.battlegroundsmod.power.powers.barbanegra.BarbaNegra;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Enkidu;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo;
import com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy;
import com.starkinhon.battlegroundsmod.power.powers.makima.MakimaEvents;
import com.starkinhon.battlegroundsmod.power.powers.opm.Opm;
import com.starkinhon.battlegroundsmod.power.powers.shigaraki.Esfarelar;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.DbCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Goku;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Vegeta;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Choso;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Inumaki;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Itadori;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Miwa;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nanami;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nobara;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Todo;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Gaara;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Kakashi;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Naruto;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Shikamaru;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.Desmantelar;

import net.minecraft.world.entity.LivingEntity;

// Someone who goes on alive but starts from zero (Modo X1, each round, Stark 2026-12-28: "faz resetar arena, cooldown, ataques,
// td"): what the powers keep about them outside PowerData goes. A Kakashi came into the next round with the Susanoo still up, an
// Inumaki with the throat of the last one, a Shikamaru with an empty pouch. Only once their tasks are over (X1.swept), which take
// their own effects off by reading these.
public final class FreshStart {
    private FreshStart() {
    }

    public static void of(LivingEntity e) {
        com.starkinhon.battlegroundsmod.combat.clash.Clash.curaKi(e);
        Capture.forget(e);
        Defense.forget(e);
        Grab.forget(e);
        Hurl.own(e);
        BeamBore.forget(e);
        Hover.forget(e);
        Esfarelar.forget(e);
        Desmantelar.forget(e);
        BarbaNegra.forget(e);
        Enkidu.forget(e);
        MakimaEvents.forget(e);
        Luffy.forget(e);
        Opm.forget(e);
        Jinwoo.forget(e);
        DbCommon.forget(e);
        Goku.forget(e);
        Vegeta.forget(e);
        Shikamaru.forget(e);
        Kakashi.forget(e);
        Gaara.forget(e);
        Naruto.forget(e);
        Miwa.forget(e);
        Nanami.forget(e);
        Inumaki.forget(e);
        Itadori.forget(e);
        Choso.forget(e);
        Todo.forget(e);
        Nobara.forget(e);
        // the last: the ones above may still read a timed state
        SubCommon.forget(e);
    }
}
