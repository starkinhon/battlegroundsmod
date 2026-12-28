// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

// Per-player power state. Stored as a data attachment on the player and mirrored to the client for the HUD.
// There is no energy for now: moves only have cooldowns (an exhaustion system will come later).
// Bosses carry one too, so they use the same moves, cooldowns and busy time.
public class PowerData {
    public static final float MAX_ULT = 100f;

    // Slots 0-3 are the power's abilities (Z, X, C, V), 4-6 are the shared base attacks (strong attack, barrage, dash
    // attack), picked in the base attack selector above the hotbar, and 7 is a fifth ability (B) for powers that have one.
    // 8-11 are the Shift variants of Z, X, C and V (11 is a second ult), for powers that have them, and 12 the Shift
    // variant of the fifth ability.
    public static final int SLOT_COUNT = 13;
    public static final int SLOT_ULT = 3;
    public static final int SLOT_STRONG = 4;
    public static final int SLOT_BARRAGE = 5;
    public static final int SLOT_DASH_ATTACK = 6;
    public static final int SLOT_EXTRA = 7;
    public static final int SLOT_SHIFT = 8;
    public static final int SLOT_SHIFT_ULT = 11;
    public static final int SLOT_SHIFT_EXTRA = 12;
    // A cooldown this long means the move is spent until death or a power swap (the Izanami). The HUD shows it as used.
    public static final int SPENT = 1_000_000_000;

    public static final Codec<PowerData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("power", "").forGetter(d -> d.power),
            Codec.FLOAT.optionalFieldOf("ult", 0f).forGetter(d -> d.ult),
            Codec.BOOL.optionalFieldOf("received_book", false).forGetter(d -> d.receivedBook),
            Codec.INT.optionalFieldOf("tier", Tiers.HUMANO).forGetter(d -> d.tier),
            // new key, off by default (Stark 2026-11-22: the Madara and Bills outfits off unless the player turns them on);
            // the old "outfit" key was saved as true by every soul pick, so old worlds would keep the armor on: ignored
            Codec.BOOL.optionalFieldOf("roupa", false).forGetter(d -> d.outfit),
            Codec.FLOAT.optionalFieldOf("poder", 0f).forGetter(d -> d.poder),
            // Aparência da Alma (Stark 2026-11-29): off by default, an easter egg whoever wants turns on
            Codec.BOOL.optionalFieldOf("aparencia", false).forGetter(d -> d.soulSkin)
    ).apply(instance, PowerData::new));

    public String power = "";
    public float ult = 0f;
    public boolean receivedBook = false;
    // Power tier, 0 (god) to 10 (human): health, strength, armor and speed (see Tiers).
    public int tier = Tiers.HUMANO;
    // The player wants the soul's 3D outfit drawn (Madara, Bills). Off by default; toggled in the Livro das Almas and
    // kept across soul swaps, so it is the player's choice, never put on by itself.
    public boolean outfit = false;
    // Aparência da Alma: the player wears the soul's skin (Bills, Madara...). Off by default; toggled in the Livro das
    // Almas under the outfit and kept across soul swaps, like the outfit (the 3D outfit is drawn over this skin).
    public boolean soulSkin = false;
    // Poder in the current tier's bar (see Progression): full bar = one tier up.
    public float poder = 0f;

    // Not saved: these only matter while the player is online.
    public int[] cooldowns = new int[SLOT_COUNT];
    public int noFallTicks = 0;
    public int comboStep = 0;
    public int comboResetTicks = 0;
    public int punchDelay = 0;
    // A click that came in just before the next punch was allowed; it is thrown as soon as it can be.
    public boolean punchQueued = false;
    public int busyTicks = 0;
    // Preparing an ult (combat/UltPrep: nobody teleports to them), while busy or until this game time. Not saved.
    public boolean ultPrep = false;
    public long ultPrepUntil = 0;
    // Set by /soul semcooldown: no cooldowns and no ult cost, for testing and recording.
    public boolean noCooldown = false;
    // Awakened mode: skills use the "despertado" values of their spec. Toggled by /soul despertar for now.
    public boolean awakened = false;
    // Last move used and when (game time), so bosses can read what their target just did. -1 = nothing yet.
    public int lastCastSlot = -1;
    public long lastCastTime = -1;
    // Combat mode lasts until this game time (see CombatMode). On the client, combat is the synced flag instead.
    public long combatUntil = 0;
    // Turned on with the combat mode key: combat mode stays on, with no 30 s limit, until the key turns it off.
    public boolean combatLocked = false;
    // When this fighter last attacked (game time), near or far. The combat mode key doesn't clear it (CombatMode.fighting).
    public long attackedAt = -1;
    // Who this fighter last hit or was hit by, and when (game time): the teleport goes to them.
    public int foughtId = -1;
    public long foughtAt = -1;
    public boolean combat = false;
    // No skills until this game time (the Mangekyo seals them; see PowerLogic.seal).
    public long sealedUntil = 0;
    // Game time the Unlimited Purple (Gojo's Red into his parked Blue) can be made again (Roxo.irrestritoAllowed), for
    // players, bots and bosses. Not saved: a relog or a reload during the wait frees it early, which is harmless.
    public long irrestritoUntil = 0;
    // Goes up each time the fighter's moves are cut off (PowerLogic.interrupt): a move running over several ticks
    // keeps the value it started with and stops when it changes.
    public int interrupts = 0;
    // Players: the key that uses the picked base attack is held down (a held Forte charges, a held Barragem lasts longer).
    public boolean attackHeld = false;
    // Players: a skill key is held down (a charged skill like the giant Katon is thrown when it comes up).
    public boolean abilityHeld = false;
    // Players: the Reversão key is held down (universe/ReverseCurse heals while it is). Only the client changes it.
    public boolean reverseHeld = false;
    // Players: the meditation key (M) is held down (the Fonte dos Sábios in Myoboku, universe/NarutoActivities.sage). Only
    // the client changes it. Not saved.
    public boolean meditateHeld = false;
    // Players: the Reversão heal is paused until this game time (taking a hit breaks the focus, universe/ReverseCurse).
    // Not saved.
    public long reversePausedUntil = 0;
    // Players: attack stamina (combat/Stamina). -1 = not set yet (starts full). Not saved: a relog starts full.
    public float stamina = -1;
    // Players: exhausted (stamina ran out) until this game time: no skills, open to stun-only skills.
    public long exhaustedUntil = 0;
    // Anyone: a real stun (Stun.INTERRUPT_TICKS or longer: the Bop, a parry, the Mangekyo...) lasts until this game time.
    // The short stun every punch leaves doesn't set it, so it doesn't open the stun-only skills (Stamina.stunnable).
    public long realStunUntil = 0;
    // Punch priority (Melee.struckFirst): when the current combo swing started, and when the last punch that hit them
    // landed and when that punch had started. Not saved.
    public long swingStart = 0;
    public long hitBySwing = -1;
    // the last dodge of the combat flight (combat/AirFight), not saved
    public long airDodgeAt = -100;
    // the combat flight's page: when the player's last blow landed on the server (AirFight.simHit's limit)
    public long airSimHitAt = -100;
    public long hitAt = -1;
    // Players: what a held charged skill may still drain on top of its use cost.
    public float chargeLeft = 0;
    // Client: the synced max stamina and exhaustion ticks left, for the bar.
    public float staminaMax = 100;
    public int exhaustedTicks = 0;
    // Players: the held attack's charge (combat/Charge), 0..1, the game time it was last reported and the value the
    // client was last told (-1 = not charging). On the client, chargeSent is the synced value.
    public float chargeProgress = 0;
    public long chargeReportedAt = -10;
    public float chargeSent = -1;
    // Players: the aura state the watchers were last told (the power while in combat, "" when off; null = never sent).
    public String auraSent = null;
    // Players: the outfit the watchers were last told (the power, "" when off; null = never sent).
    public String outfitSent = null;
    // Players: the soul skin the watchers were last told (the power, "" when off; null = never sent).
    public String soulSkinSent = null;
    // Players: what the watchers were last told about Kokushibo's sword (PowerLogic.sheathCode: 0 none, 1 carried in the
    // sheath, 3 carried and drawn; -1 = never sent).
    public int sheathSent = -1;
    // Kokushibo (OniBody): his regeneration is cut until this game time (a sword or Bills' destruction hit him), and the
    // phase (night, full moon, day, normal) he was last told about.
    public long oniRegenCutUntil = 0;
    public int oniPhaseSent = -1;

    // Forgets what the watchers were last told (aura, outfit, sheath, Kokushibo's phase), so the next tick tells
    // them again. For a PowerData put back on a player after another one was on them (Dungeon.putBack).
    public void resendState() {
        auraSent = null;
        outfitSent = null;
        soulSkinSent = null;
        sheathSent = -1;
        oniPhaseSent = -1;
    }
    // Kokushibo: the sword is stretched (the awakened forms on his keys, MoonDemon) and when it last changed (game time).
    // Synced to the client for the skill names.
    public boolean moonSword = false;
    public long moonSwordAt = -100;

    public PowerData() {
    }

    private PowerData(String power, float ult, boolean receivedBook, int tier, boolean outfit, float poder, boolean soulSkin) {
        this.soulSkin = soulSkin;
        this.poder = poder;
        this.outfit = outfit;
        this.power = power;
        this.ult = ult;
        this.receivedBook = receivedBook;
        this.tier = tier;
    }

    public static boolean isUlt(int slot) {
        return slot == SLOT_ULT || slot == SLOT_SHIFT_ULT;
    }

    // The normal skill a Shift variant belongs to (8 -> 0, 12 -> 7), or the slot itself.
    public static int baseSlot(int slot) {
        return slot == SLOT_SHIFT_EXTRA ? SLOT_EXTRA : slot >= SLOT_SHIFT ? slot - SLOT_SHIFT : slot;
    }

    public boolean hasPower() {
        return Powers.get(power) != null;
    }

    public void endUltPrep() {
        ultPrep = false;
        ultPrepUntil = 0;
    }

    public void resetCombat() {
        endUltPrep();
        cooldowns = new int[SLOT_COUNT];
        noFallTicks = 0;
        comboStep = 0;
        comboResetTicks = 0;
        punchDelay = 0;
        punchQueued = false;
        busyTicks = 0;
        lastCastSlot = -1;
        lastCastTime = -1;
        combatUntil = 0;
        combatLocked = false;
        attackedAt = -1;
        foughtId = -1;
        foughtAt = -1;
        combat = false;
        sealedUntil = 0;
        interrupts++;
        attackHeld = false;
        abilityHeld = false;
        stamina = -1;
        exhaustedUntil = 0;
        realStunUntil = 0;
        swingStart = 0;
        hitBySwing = -1;
        airDodgeAt = -100;
        airSimHitAt = -100;
        hitAt = -1;
        chargeLeft = 0;
        exhaustedTicks = 0;
        chargeProgress = 0;
        chargeReportedAt = -10;
        chargeSent = -1;
        oniRegenCutUntil = 0;
        moonSword = false;
        moonSwordAt = -100;
    }
}
