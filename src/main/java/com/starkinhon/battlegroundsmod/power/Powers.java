// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.power.powers.DestructionGod;
import com.starkinhon.battlegroundsmod.power.powers.Fighter;
import com.starkinhon.battlegroundsmod.power.powers.Manipulator;
import com.starkinhon.battlegroundsmod.power.powers.MoonDemon;
import com.starkinhon.battlegroundsmod.power.powers.OnePunch;
import com.starkinhon.battlegroundsmod.power.powers.RubberBoy;
import com.starkinhon.battlegroundsmod.power.powers.Strongest;
import com.starkinhon.battlegroundsmod.power.powers.Sukuna;
import com.starkinhon.battlegroundsmod.power.powers.shigaraki.Shigaraki;
import com.starkinhon.battlegroundsmod.power.powers.UchihaGhost;
import com.starkinhon.battlegroundsmod.power.powers.sub.Byakuya;
import com.starkinhon.battlegroundsmod.power.powers.sub.Rukia;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Freeza;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Goku;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Kame;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Kuririn;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Gaara;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Ino;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Kakashi;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Naruto;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Sasuke;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.Shikamaru;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Piccolo;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Vegeta;

// Every selectable power, in the order shown in the power book. The Divine Souls (the bosses' powers) are on the book's
// first tab, the SubAlmas (Low Souls: characters from each boss's anime) on the second.
public final class Powers {
    private static final Map<String, Power> BY_ID = new LinkedHashMap<>();
    private static final List<Power> DIVINE = new ArrayList<>();
    private static final List<Power> SUB = new ArrayList<>();
    // Techniques a master teaches at a structure (Stark 2026-11-12: "o Mestre Kame te ensina um Kamehameha"): a power with
    // only its own key(s) and the normal punches. Not a soul (no crystal, no boss, not in the universes' lists); the Livro
    // das Almas shows it on the Divine tab once learned, so the player can go back to it after wearing a soul.
    private static final Map<String, Power> INNATE = new LinkedHashMap<>();
    // Powers only mobs use (the Fighters' base combat): found by get, but not selectable and without a soul crystal.
    private static final Map<String, Power> HIDDEN = new LinkedHashMap<>();

    public static final Power UCHIHA_GHOST = register(UchihaGhost.create());
    public static final Power MANIPULATOR = register(Manipulator.create());
    public static final Power RUBBER_BOY = register(RubberBoy.create());
    public static final Power DESTRUCTION_GOD = register(DestructionGod.create());
    public static final Power ONE_PUNCH = register(OnePunch.create());
    public static final Power STRONGEST = register(Strongest.create());
    public static final Power MOON_DEMON = register(MoonDemon.create());
    public static final Power SUKUNA = register(Sukuna.create());
    public static final Power MAKIMA = register(com.starkinhon.battlegroundsmod.power.powers.makima.Makima.create());
    public static final Power SHIGARAKI = register(Shigaraki.create());
    // Pain (Naruto) and Barba Negra (One Piece): made for the villains' tournament (2026-12-05) as entities only, playable
    // divine souls since Stark 2026-12-23 ("adapta totalmente pra player").
    public static final Power PAIN = register(com.starkinhon.battlegroundsmod.power.powers.pain.Pain.create());
    public static final Power BARBA_NEGRA = register(com.starkinhon.battlegroundsmod.power.powers.barbanegra.BarbaNegra.create());
    public static final Power GILGAMESH = register(com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Gilgamesh.create());
    public static final Power JINWOO = register(com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.create());

    // SubAlmas (Bleach). The provisional Sukuna, Ichigo and Urahara were taken out for now (2026-11-07).
    public static final Power BYAKUYA = registerSub(Byakuya.create());
    public static final Power RUKIA = registerSub(Rukia.create());

    // SubAlmas (Dragon Ball), tiers 6 to 8: nobody above the bosses.
    public static final Power GOKU = registerSub(Goku.create());
    public static final Power VEGETA = registerSub(Vegeta.create());
    public static final Power FREEZA = registerSub(Freeza.create());
    public static final Power PICCOLO = registerSub(Piccolo.create());
    public static final Power KAME = registerSub(Kame.create());
    public static final Power KURIRIN = registerSub(Kuririn.create());

    // SubAlmas (Naruto), tiers 6 to 8.
    public static final Power NARUTO = registerSub(Naruto.create());
    public static final Power SASUKE = registerSub(Sasuke.create());
    public static final Power KAKASHI = registerSub(Kakashi.create());
    public static final Power GAARA = registerSub(Gaara.create());
    public static final Power SHIKAMARU = registerSub(Shikamaru.create());
    public static final Power INO = registerSub(Ino.create());

    // SubAlmas (Jujutsu), tiers 6 to 8.
    public static final Power ITADORI = registerSub(com.starkinhon.battlegroundsmod.power.powers.sub.jj.Itadori.create());
    public static final Power CHOSO = registerSub(com.starkinhon.battlegroundsmod.power.powers.sub.jj.Choso.create());
    public static final Power NANAMI = registerSub(com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nanami.create());
    public static final Power NOBARA = registerSub(com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nobara.create());
    public static final Power TODO = registerSub(com.starkinhon.battlegroundsmod.power.powers.sub.jj.Todo.create());
    public static final Power INUMAKI = registerSub(com.starkinhon.battlegroundsmod.power.powers.sub.jj.Inumaki.create());
    public static final Power MIWA = registerSub(com.starkinhon.battlegroundsmod.power.powers.sub.jj.Miwa.create());

    // The techniques the masters teach (Stark 2026-11-19: one per universe). They all live together in ONE kit, the
    // player's own (Powers.INATA): each one learned opens its key there, and putting on a soul and coming back keeps them.
    // KAMEHAMEHA and RASENGAN are only the "learned" marks now (SoulSync.known), and the id an old save may still wear.
    // Mestre Kame at the Kame House (DbActivities.roshi): Goku's Kamehameha, a bit slower to come back.
    public static final Power KAMEHAMEHA = registerHidden(new Power("kamehameha", 0x5AB8FF, 1.0f, List.of(
            new Ability(220, 0, com.starkinhon.battlegroundsmod.power.powers.sub.db.Goku::kamehameha))));
    // Jiraiya at the Sages' Spring (universe/MasterTraining): Naruto's Rasengan, a bit slower to come back.
    public static final Power RASENGAN = registerHidden(new Power("rasengan", 0x6FC3FF, 1.0f, List.of(
            new Ability(220, 0, com.starkinhon.battlegroundsmod.power.powers.sub.nr.Naruto::rasengan))));
    // The taught techniques by key: Z Kamehameha (Dragon Ball), X Rasengan (Naruto). Jujutsu's (Maki's Nuvem
    // Brincalhona) goes on C when it is made.
    public static final List<Power> TAUGHT_TECHNIQUES = List.of(KAMEHAMEHA, RASENGAN);
    public static final Power INATA = registerInnate(new Power("inata", 0xE8E2F4, 1.0f,
            TAUGHT_TECHNIQUES.stream().map(p -> p.abilities().get(0)).toList()));

    // Mob only.
    public static final Power FIGHTER = registerHidden(Fighter.create());
    // Hashirama Senju, end-game boss only: never a soul (bosses-fim-de-jogo).
    public static final Power HASHIRAMA = registerHidden(com.starkinhon.battlegroundsmod.power.powers.hashirama.Hashirama.create());
    // Freeza Poder Total, end-game boss only: never a soul.
    public static final Power FREEZA_TOTAL = registerHidden(com.starkinhon.battlegroundsmod.power.powers.freezaboss.FreezaTotal.create());
    // Freeza, entity of a divine soul (the villains' tournament, Stark 2026-12-05): only boss/FreezaDivinoEntity uses it
    // for now, not a soul a player wears; the playable one comes in a later update.
    public static final Power FREEZA_DIVINO = registerHidden(com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzDivino.create());
    // Toji Fushiguro, end-game boss only (Jujutsu, 2026-11-22): never a soul.
    public static final Power TOJI = registerHidden(com.starkinhon.battlegroundsmod.power.powers.toji.Toji.create());
    // Toji, entity of a divine soul (the villains' tournament, Stark 2026-12-06): only boss/TojiDivinoEntity uses it.
    public static final Power TOJI_DIVINO = registerHidden(com.starkinhon.battlegroundsmod.power.powers.toji.TjDivino.create());
    // The Dragon World's enemies, two moves each (DbMobs).
    public static final Power DB_SAIBAMAN = registerHidden(com.starkinhon.battlegroundsmod.power.powers.sub.db.DbMobs.saibaman());
    public static final Power DB_BANDIT = registerHidden(com.starkinhon.battlegroundsmod.power.powers.sub.db.DbMobs.bandit());
    public static final Power DB_PIRATE = registerHidden(com.starkinhon.battlegroundsmod.power.powers.sub.db.DbMobs.pirate());
    public static final Power DB_RED_RIBBON = registerHidden(com.starkinhon.battlegroundsmod.power.powers.sub.db.DbMobs.redRibbon());
    public static final Power DB_YETI = registerHidden(com.starkinhon.battlegroundsmod.power.powers.sub.db.DbMobs.yeti());
    public static final Power DB_RADITZ = registerHidden(com.starkinhon.battlegroundsmod.power.powers.sub.db.DbMobs.raditz());
    public static final Power DB_FREEZA_SOLDIER = registerHidden(com.starkinhon.battlegroundsmod.power.powers.sub.db.DbMobs.freezaSoldier());

    private Powers() {
    }

    private static Power register(Power power) {
        BY_ID.put(power.id(), power);
        DIVINE.add(power);
        return power;
    }

    private static Power registerSub(Power power) {
        BY_ID.put(power.id(), power);
        SUB.add(power);
        return power;
    }

    private static Power registerInnate(Power power) {
        INNATE.put(power.id(), power);
        return power;
    }

    private static Power registerHidden(Power power) {
        HIDDEN.put(power.id(), power);
        return power;
    }

    public static Power get(String id) {
        Power power = BY_ID.get(id);
        if (power != null || id == null) {
            return power;
        }
        power = INNATE.get(id);
        return power != null ? power : HIDDEN.get(id);
    }

    public static Collection<Power> all() {
        return BY_ID.values();
    }

    public static List<Power> divine() {
        return DIVINE;
    }

    public static List<Power> sub() {
        return SUB;
    }

    public static Collection<Power> innate() {
        return INNATE.values();
    }

    public static boolean isInnate(String id) {
        return INNATE.containsKey(id);
    }

    public static boolean isSub(String id) {
        Power power = BY_ID.get(id);
        return power != null && SUB.contains(power);
    }
}
