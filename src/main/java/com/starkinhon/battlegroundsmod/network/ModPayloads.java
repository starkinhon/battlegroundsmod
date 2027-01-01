// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.network;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.client.ClientHooks;
import com.starkinhon.battlegroundsmod.combat.CombatMode;
import com.starkinhon.battlegroundsmod.combat.Defense;
import com.starkinhon.battlegroundsmod.combat.Melee;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.movement.Movement;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModPayloads {

    private ModPayloads() {
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String name) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, name));
    }

    // Client -> server: the player pressed an ability key.
    public record UseAbility(int slot) implements CustomPacketPayload {
        public static final Type<UseAbility> TYPE = payloadType("use_ability");
        public static final StreamCodec<ByteBuf, UseAbility> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, UseAbility::slot, UseAbility::new);

        @Override
        public Type<UseAbility> type() {
            return TYPE;
        }
    }

    // Client -> server: the mouse's use button as the Z's shortcut (client/Keybinds.zShortcut). The Z, except that it only
    // ever starts the Z (Nanami: only the mark, never the second Z's critical, Stark 2026-11-29).
    public record ZShortcut() implements CustomPacketPayload {
        public static final Type<ZShortcut> TYPE = payloadType("z_shortcut");
        public static final StreamCodec<ByteBuf, ZShortcut> STREAM_CODEC = StreamCodec.unit(new ZShortcut());

        @Override
        public Type<ZShortcut> type() {
            return TYPE;
        }
    }

    // Client -> server: the player started a standard move (Movement.Kind index) with this move input.
    public record UseMovement(int kind, float forward, float strafe) implements CustomPacketPayload {
        public static final Type<UseMovement> TYPE = payloadType("use_movement");
        public static final StreamCodec<ByteBuf, UseMovement> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, UseMovement::kind,
                ByteBufCodecs.FLOAT, UseMovement::forward,
                ByteBufCodecs.FLOAT, UseMovement::strafe,
                UseMovement::new);

        @Override
        public Type<UseMovement> type() {
            return TYPE;
        }
    }

    // Client -> server: the charged super jump (movement/SuperJump). on: the charge started (true) or was dropped
    // without a jump (false).
    public record SuperJumpCharge(boolean on) implements CustomPacketPayload {
        public static final Type<SuperJumpCharge> TYPE = payloadType("super_jump_charge");
        public static final StreamCodec<ByteBuf, SuperJumpCharge> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, SuperJumpCharge::on, SuperJumpCharge::new);

        @Override
        public Type<SuperJumpCharge> type() {
            return TYPE;
        }
    }

    // Client -> server: the super jump went after this many ticks of charge (the client already launched itself).
    public record SuperJumpLaunch(int ticks) implements CustomPacketPayload {
        public static final Type<SuperJumpLaunch> TYPE = payloadType("super_jump_launch");
        public static final StreamCodec<ByteBuf, SuperJumpLaunch> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SuperJumpLaunch::ticks, SuperJumpLaunch::new);

        @Override
        public Type<SuperJumpLaunch> type() {
            return TYPE;
        }
    }

    // Client -> server: the next punch of the combo, even into the air. key: the "Ataque rápido" of the base attack
    // selector (works with anything in hand and starts combat mode); otherwise a left click with an empty hand in combat.
    public record Punch(boolean key) implements CustomPacketPayload {
        public static final Type<Punch> TYPE = payloadType("punch");
        public static final StreamCodec<ByteBuf, Punch> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Punch::key, Punch::new);

        @Override
        public Type<Punch> type() {
            return TYPE;
        }
    }

    // Client -> server: a creator rod's click (client/CreatorRodInput): button 0 left, 1 right, 2 middle; the mob aimed at or -1.
    public record CreatorRodClick(int button, int entityId) implements CustomPacketPayload {
        public static final Type<CreatorRodClick> TYPE = payloadType("creator_rod_click");
        public static final StreamCodec<ByteBuf, CreatorRodClick> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, CreatorRodClick::button, ByteBufCodecs.VAR_INT, CreatorRodClick::entityId, CreatorRodClick::new);

        @Override
        public Type<CreatorRodClick> type() {
            return TYPE;
        }
    }

    // Client -> server: the defense key went down or up.
    public record Guard(boolean down) implements CustomPacketPayload {
        public static final Type<Guard> TYPE = payloadType("guard");
        public static final StreamCodec<ByteBuf, Guard> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Guard::down, Guard::new);

        @Override
        public Type<Guard> type() {
            return TYPE;
        }
    }

    // Client -> server: the key that uses the picked base attack went down or up (a held Forte charges, a held
    // Barragem lasts longer).
    public record AttackHold(boolean down) implements CustomPacketPayload {
        public static final Type<AttackHold> TYPE = payloadType("attack_hold");
        public static final StreamCodec<ByteBuf, AttackHold> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, AttackHold::down, AttackHold::new);

        @Override
        public Type<AttackHold> type() {
            return TYPE;
        }
    }

    // Client -> server: a skill key went down or up (the giant Katon is thrown when it comes up).
    public record AbilityHold(boolean down) implements CustomPacketPayload {
        public static final Type<AbilityHold> TYPE = payloadType("ability_hold");
        public static final StreamCodec<ByteBuf, AbilityHold> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, AbilityHold::down, AbilityHold::new);

        @Override
        public Type<AbilityHold> type() {
            return TYPE;
        }
    }

    // Client -> server: the Reversão key went down or up (universe/ReverseCurse heals while it is held).
    public record ReverseHold(boolean down) implements CustomPacketPayload {
        public static final Type<ReverseHold> TYPE = payloadType("reverse_hold");
        public static final StreamCodec<ByteBuf, ReverseHold> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, ReverseHold::down, ReverseHold::new);

        @Override
        public Type<ReverseHold> type() {
            return TYPE;
        }
    }

    // Client -> server: the meditation key went down or up (the Fonte dos Sábios, universe/NarutoActivities.sage).
    public record MeditateHold(boolean down) implements CustomPacketPayload {
        public static final Type<MeditateHold> TYPE = payloadType("meditate_hold");
        public static final StreamCodec<ByteBuf, MeditateHold> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, MeditateHold::down, MeditateHold::new);

        @Override
        public Type<MeditateHold> type() {
            return TYPE;
        }
    }

    // Server -> client: the giant fireball. mode 0: growing over the caster's head, from radius to maxRadius over
    // ticks; 1: flying from pos at velocity per tick for ticks; 2: gone (it blew up).
    public record KatonBall(int id, int casterId, int mode, Vec3 pos, Vec3 velocity, float radius, float maxRadius, int ticks)
            implements CustomPacketPayload {
        public static final Type<KatonBall> TYPE = payloadType("katon_ball");
        public static final StreamCodec<ByteBuf, KatonBall> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public KatonBall decode(ByteBuf buf) {
                return new KatonBall(ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                        VEC3.decode(buf), VEC3.decode(buf), ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf),
                        ByteBufCodecs.VAR_INT.decode(buf));
            }

            @Override
            public void encode(ByteBuf buf, KatonBall b) {
                ByteBufCodecs.VAR_INT.encode(buf, b.id());
                ByteBufCodecs.VAR_INT.encode(buf, b.casterId());
                ByteBufCodecs.VAR_INT.encode(buf, b.mode());
                VEC3.encode(buf, b.pos());
                VEC3.encode(buf, b.velocity());
                ByteBufCodecs.FLOAT.encode(buf, b.radius());
                ByteBufCodecs.FLOAT.encode(buf, b.maxRadius());
                ByteBufCodecs.VAR_INT.encode(buf, b.ticks());
            }
        };

        @Override
        public Type<KatonBall> type() {
            return TYPE;
        }
    }

    // Server -> client: the Izanami turned time back. Every effect still on screen is wiped (it never happened).
    public record Rewind() implements CustomPacketPayload {
        public static final Type<Rewind> TYPE = payloadType("rewind");
        public static final StreamCodec<ByteBuf, Rewind> STREAM_CODEC = StreamCodec.unit(new Rewind());

        @Override
        public Type<Rewind> type() {
            return TYPE;
        }
    }

    // Client -> server: double tap of the sprint key (Ctrl): appear in front of whoever the player fights or aims at.
    public record Teleport() implements CustomPacketPayload {
        public static final Type<Teleport> TYPE = payloadType("teleport");
        public static final StreamCodec<ByteBuf, Teleport> STREAM_CODEC = StreamCodec.unit(new Teleport());

        @Override
        public Type<Teleport> type() {
            return TYPE;
        }
    }

    // Server -> client: entityId is guarding (arms up) or stopped.
    public record GuardPose(int entityId, boolean on) implements CustomPacketPayload {
        public static final Type<GuardPose> TYPE = payloadType("guard_pose");
        public static final StreamCodec<ByteBuf, GuardPose> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, GuardPose::entityId,
                ByteBufCodecs.BOOL, GuardPose::on,
                GuardPose::new);

        @Override
        public Type<GuardPose> type() {
            return TYPE;
        }
    }

    // Server -> client: entityId's guard blocked (0), parried (1) or broke (2), for the guard's reaction pose.
    public record GuardHit(int entityId, int kind) implements CustomPacketPayload {
        public static final Type<GuardHit> TYPE = payloadType("guard_hit");
        public static final StreamCodec<ByteBuf, GuardHit> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, GuardHit::entityId,
                ByteBufCodecs.VAR_INT, GuardHit::kind,
                GuardHit::new);

        @Override
        public Type<GuardHit> type() {
            return TYPE;
        }
    }

    // Server -> client: the player's own guard meter (combat/Defense), 0..1, or -1 while the guard is broken
    // (client/GuardBar).
    public record GuardMeter(float value) implements CustomPacketPayload {
        public static final Type<GuardMeter> TYPE = payloadType("guard_meter");
        public static final StreamCodec<ByteBuf, GuardMeter> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, GuardMeter::value,
                GuardMeter::new);

        @Override
        public Type<GuardMeter> type() {
            return TYPE;
        }
    }

    // Server -> client: the player's Gunbai meter (combat/Defense, the second guard): -2 not holding it, -1 resting,
    // else 0..1 (client/GuardBar).
    public record GunbaiMeter(float value) implements CustomPacketPayload {
        public static final Type<GunbaiMeter> TYPE = payloadType("gunbai_meter");
        public static final StreamCodec<ByteBuf, GunbaiMeter> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, GunbaiMeter::value,
                GunbaiMeter::new);

        @Override
        public Type<GunbaiMeter> type() {
            return TYPE;
        }
    }

    // Client -> server: the player picked a power in the book.
    public record SelectPower(String power) implements CustomPacketPayload {
        public static final Type<SelectPower> TYPE = payloadType("select_power");
        public static final StreamCodec<ByteBuf, SelectPower> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, SelectPower::power, SelectPower::new);

        @Override
        public Type<SelectPower> type() {
            return TYPE;
        }
    }

    // Server -> client: power state for the HUD.
    public record SyncPower(String power, float ult, List<Integer> cooldowns, boolean combat, int tier, boolean moonSword) implements CustomPacketPayload {
        public static final Type<SyncPower> TYPE = payloadType("sync_power");
        public static final StreamCodec<ByteBuf, SyncPower> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, SyncPower::power,
                ByteBufCodecs.FLOAT, SyncPower::ult,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), SyncPower::cooldowns,
                ByteBufCodecs.BOOL, SyncPower::combat,
                ByteBufCodecs.VAR_INT, SyncPower::tier,
                ByteBufCodecs.BOOL, SyncPower::moonSword,
                SyncPower::new);

        public static SyncPower of(PowerData data) {
            List<Integer> cooldowns = new ArrayList<>();
            for (int cooldown : data.cooldowns) {
                cooldowns.add(cooldown);
            }
            return new SyncPower(data.power, data.ult, cooldowns, data.combat, data.tier, data.moonSword);
        }

        void applyTo(Player player) {
            PowerData data = player.getData(ModAttachments.POWER);
            data.power = power;
            data.ult = ult;
            data.combat = combat;
            data.tier = tier;
            data.moonSword = moonSword;
            for (int i = 0; i < data.cooldowns.length && i < cooldowns.size(); i++) {
                data.cooldowns[i] = cooldowns.get(i);
            }
        }

        @Override
        public Type<SyncPower> type() {
            return TYPE;
        }
    }

    // Client -> server: go to this character's challenge arena (Livro dos Desafios).
    // Server -> client: the arena asked for in the book is ready and the player is in it (ok), or it was refused.
    public record ChallengeStatus(boolean ok) implements CustomPacketPayload {
        public static final Type<ChallengeStatus> TYPE = payloadType("challenge_status");
        public static final StreamCodec<ByteBuf, ChallengeStatus> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, ChallengeStatus::ok, ChallengeStatus::new);

        @Override
        public Type<ChallengeStatus> type() {
            return TYPE;
        }
    }

    public record ChallengeStart(String id) implements CustomPacketPayload {
        public static final Type<ChallengeStart> TYPE = payloadType("challenge_start");
        public static final StreamCodec<ByteBuf, ChallengeStart> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, ChallengeStart::id, ChallengeStart::new);

        @Override
        public Type<ChallengeStart> type() {
            return TYPE;
        }
    }

    // Client -> server: leave the challenge arena (the book's back button).
    public record ChallengeLeave() implements CustomPacketPayload {
        public static final Type<ChallengeLeave> TYPE = payloadType("challenge_leave");
        public static final StreamCodec<ByteBuf, ChallengeLeave> STREAM_CODEC = StreamCodec.unit(new ChallengeLeave());

        @Override
        public Type<ChallengeLeave> type() {
            return TYPE;
        }
    }

    // The Dungeon (challenge/Dungeon, /souls dungeon). Client -> server: start a run, abandon it, pick card index of the offer.
    public record DungeonStart() implements CustomPacketPayload {
        public static final Type<DungeonStart> TYPE = payloadType("dungeon_start");
        public static final StreamCodec<ByteBuf, DungeonStart> STREAM_CODEC = StreamCodec.unit(new DungeonStart());

        @Override
        public Type<DungeonStart> type() {
            return TYPE;
        }
    }

    public record DungeonQuit() implements CustomPacketPayload {
        public static final Type<DungeonQuit> TYPE = payloadType("dungeon_quit");
        public static final StreamCodec<ByteBuf, DungeonQuit> STREAM_CODEC = StreamCodec.unit(new DungeonQuit());

        @Override
        public Type<DungeonQuit> type() {
            return TYPE;
        }
    }

    // Client -> server: the answer about the boss's soul on offer: true absorbs it, false refuses it.
    public record DungeonSoul(boolean take) implements CustomPacketPayload {
        public static final Type<DungeonSoul> TYPE = payloadType("dungeon_soul");
        public static final StreamCodec<ByteBuf, DungeonSoul> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, DungeonSoul::take, DungeonSoul::new);

        @Override
        public Type<DungeonSoul> type() {
            return TYPE;
        }
    }

    // index: the card picked of the offer; arg: its second choice (the key stolen, the soul chosen), -1 when it has none.
    public record DungeonPick(int index, int arg) implements CustomPacketPayload {
        public static final Type<DungeonPick> TYPE = payloadType("dungeon_pick");
        public static final StreamCodec<ByteBuf, DungeonPick> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, DungeonPick::index, ByteBufCodecs.VAR_INT, DungeonPick::arg, DungeonPick::new);

        @Override
        public Type<DungeonPick> type() {
            return TYPE;
        }
    }

    // Client -> server: the mode of the run for this player (Normal or Caos), answered once on arriving in the first arena.
    public record DungeonMode(boolean chaos) implements CustomPacketPayload {
        public static final Type<DungeonMode> TYPE = payloadType("dungeon_mode");
        public static final StreamCodec<ByteBuf, DungeonMode> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, DungeonMode::chaos, DungeonMode::new);

        @Override
        public Type<DungeonMode> type() {
            return TYPE;
        }
    }

    // Server -> client: pick the mode (opens the screen on the arena): the run's lives, fights and players.
    public record DungeonModeAsk(int lives, int total, int group) implements CustomPacketPayload {
        public static final Type<DungeonModeAsk> TYPE = payloadType("dungeon_mode_ask");
        public static final StreamCodec<ByteBuf, DungeonModeAsk> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, DungeonModeAsk::lives, ByteBufCodecs.VAR_INT, DungeonModeAsk::total, ByteBufCodecs.VAR_INT,
                DungeonModeAsk::group, DungeonModeAsk::new);

        @Override
        public Type<DungeonModeAsk> type() {
            return TYPE;
        }
    }

    // Server -> client: after a win, what this player chooses now. offer = the soul (power id) to absorb or refuse first ("" none:
    // then ids are the cards, from Dungeon.NORMAL / Dungeon.CHAOS). soul = the soul the player carries (power id, "" none),
    // boss = the soul of the character just beaten (the Caos card that steals a skill takes from it), beaten = the souls the
    // "Alma Escolhida" card offers, bonus = an extra card won with "Dobro ou Nada".
    public record DungeonChoices(boolean chaos, List<String> ids, int lives, int won, int total, String soul, String offer, String boss,
            List<String> beaten, boolean bonus, boolean roulette) implements CustomPacketPayload {
        public static final Type<DungeonChoices> TYPE = payloadType("dungeon_choices");
        public static final StreamCodec<ByteBuf, DungeonChoices> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            ByteBufCodecs.BOOL.encode(buf, p.chaos());
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).encode(buf, p.ids());
            ByteBufCodecs.VAR_INT.encode(buf, p.lives());
            ByteBufCodecs.VAR_INT.encode(buf, p.won());
            ByteBufCodecs.VAR_INT.encode(buf, p.total());
            ByteBufCodecs.STRING_UTF8.encode(buf, p.soul());
            ByteBufCodecs.STRING_UTF8.encode(buf, p.offer());
            ByteBufCodecs.STRING_UTF8.encode(buf, p.boss());
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).encode(buf, p.beaten());
            ByteBufCodecs.BOOL.encode(buf, p.bonus());
            ByteBufCodecs.BOOL.encode(buf, p.roulette());
        }, buf -> new DungeonChoices(ByteBufCodecs.BOOL.decode(buf), ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).decode(buf),
                ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf),
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).decode(buf), ByteBufCodecs.BOOL.decode(buf),
                ByteBufCodecs.BOOL.decode(buf)));

        @Override
        public Type<DungeonChoices> type() {
            return TYPE;
        }
    }

    // Server -> client: the keys of this player that run another soul's skill (power/SkillSwap), "slot:power:slot".
    public record SyncSkillSwaps(List<String> entries) implements CustomPacketPayload {
        public static final Type<SyncSkillSwaps> TYPE = payloadType("sync_skill_swaps");
        public static final StreamCodec<ByteBuf, SyncSkillSwaps> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SyncSkillSwaps::entries, SyncSkillSwaps::new);

        @Override
        public Type<SyncSkillSwaps> type() {
            return TYPE;
        }
    }

    // Server -> client: what this player's Sharingan memorized (Kakashi's C, power/powers/sub/nr/SharinganMemory): the skill's soul
    // and slot and how long it keeps it; slot -1 = the eye is empty.
    public record SharinganSeen(String power, int slot, int ticks) implements CustomPacketPayload {
        public static final Type<SharinganSeen> TYPE = payloadType("sharingan_seen");
        public static final StreamCodec<ByteBuf, SharinganSeen> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, SharinganSeen::power, ByteBufCodecs.INT, SharinganSeen::slot, ByteBufCodecs.VAR_INT,
                SharinganSeen::ticks, SharinganSeen::new);

        @Override
        public Type<SharinganSeen> type() {
            return TYPE;
        }
    }

    // Server -> client: a SubAlma's fight hints (power/powers/sub/SubHud): the key lit as ready (-1 none), the meter by the
    // crosshair (0 none, 1 Inumaki's throat, 2 Shikamaru's shadow) and how full it is (0 to 1).
    public record SubHudState(int ready, int kind, float value) implements CustomPacketPayload {
        public static final Type<SubHudState> TYPE = payloadType("sub_hud_state");
        public static final StreamCodec<ByteBuf, SubHudState> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, SubHudState::ready, ByteBufCodecs.VAR_INT, SubHudState::kind, ByteBufCodecs.FLOAT,
                SubHudState::value, SubHudState::new);

        @Override
        public Type<SubHudState> type() {
            return TYPE;
        }
    }

    // Server -> client: the keys whose skill takes a second press right now, one bit per slot (power/PressAgain).
    public record PressAgainState(int mask) implements CustomPacketPayload {
        public static final Type<PressAgainState> TYPE = payloadType("press_again_state");
        public static final StreamCodec<ByteBuf, PressAgainState> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, PressAgainState::mask, PressAgainState::new);

        @Override
        public Type<PressAgainState> type() {
            return TYPE;
        }
    }

    // Client -> server: the book's group buttons (challenge/ArenaParty): 0 invite name, 1 accept name's invite, 2 decline
    // it, 3 leave the group.
    public record ArenaPartyAction(int action, String name) implements CustomPacketPayload {
        public static final Type<ArenaPartyAction> TYPE = payloadType("arena_party_action");
        public static final StreamCodec<ByteBuf, ArenaPartyAction> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, ArenaPartyAction::action, ByteBufCodecs.STRING_UTF8, ArenaPartyAction::name, ArenaPartyAction::new);

        @Override
        public Type<ArenaPartyAction> type() {
            return TYPE;
        }
    }

    // ---------------------------------------------------------------- the mission journal, the corner HUD and the talk scene

    // Server -> client: the Diário de Missões (universe/MissionJournal): one "id|state|steps|found|x|z|dimension" per
    // mission, and the tracked one.
    public record SyncJournal(List<String> entries, String tracked) implements CustomPacketPayload {
        public static final Type<SyncJournal> TYPE = payloadType("sync_journal");
        public static final StreamCodec<ByteBuf, SyncJournal> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SyncJournal::entries, ByteBufCodecs.STRING_UTF8, SyncJournal::tracked,
                SyncJournal::new);

        @Override
        public Type<SyncJournal> type() {
            return TYPE;
        }
    }

    // Server -> client: the others in this player's arena group, and who invited it ("" = nobody).
    public record SyncArenaParty(List<String> party, String invite) implements CustomPacketPayload {
        public static final Type<SyncArenaParty> TYPE = payloadType("sync_arena_party");
        public static final StreamCodec<ByteBuf, SyncArenaParty> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SyncArenaParty::party, ByteBufCodecs.STRING_UTF8, SyncArenaParty::invite,
                SyncArenaParty::new);

        void applyTo() {
            com.starkinhon.battlegroundsmod.challenge.ArenaParty.clientParty = List.copyOf(party);
            com.starkinhon.battlegroundsmod.challenge.ArenaParty.clientInvite = invite;
        }

        @Override
        public Type<SyncArenaParty> type() {
            return TYPE;
        }
    }

    // Client -> server: a step in the Modo X1 (challenge/X1.act): which one, and what it carries (a player's name, a soul, an arena).
    public record X1Act(int act, String a, String b, String c) implements CustomPacketPayload {
        public static final Type<X1Act> TYPE = payloadType("x1_act");
        public static final StreamCodec<ByteBuf, X1Act> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, X1Act::act, ByteBufCodecs.STRING_UTF8, X1Act::a, ByteBufCodecs.STRING_UTF8, X1Act::b,
                ByteBufCodecs.STRING_UTF8, X1Act::c, X1Act::new);

        @Override
        public Type<X1Act> type() {
            return TYPE;
        }
    }

    // Client -> server: a step in the tournament (challenge/Torneio.act): which one, and what a new bracket is made of.
    public record TorneioAct(int act, String alma, int tamanho, int filtro, boolean quebra, int rounds) implements CustomPacketPayload {
        public static final Type<TorneioAct> TYPE = payloadType("torneio_act");
        public static final StreamCodec<ByteBuf, TorneioAct> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, TorneioAct::act, ByteBufCodecs.STRING_UTF8, TorneioAct::alma, ByteBufCodecs.VAR_INT, TorneioAct::tamanho,
                ByteBufCodecs.VAR_INT, TorneioAct::filtro, ByteBufCodecs.BOOL, TorneioAct::quebra, ByteBufCodecs.VAR_INT, TorneioAct::rounds, TorneioAct::new);

        @Override
        public Type<TorneioAct> type() {
            return TYPE;
        }
    }

    // Server -> client: the bracket as far as it goes (challenge/Torneio.manda).
    public record TorneioSync(net.minecraft.nbt.CompoundTag data) implements CustomPacketPayload {
        public static final Type<TorneioSync> TYPE = payloadType("torneio_sync");
        public static final StreamCodec<ByteBuf, TorneioSync> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.TRUSTED_COMPOUND_TAG, TorneioSync::data, TorneioSync::new);

        @Override
        public Type<TorneioSync> type() {
            return TYPE;
        }
    }

    // Server -> client: how the player's Modo X1 stands now (challenge/X1.send): the step, who fights, what each picked, the rounds.
    // Empty = in none.
    public record X1Sync(net.minecraft.nbt.CompoundTag data) implements CustomPacketPayload {
        public static final Type<X1Sync> TYPE = payloadType("x1_sync");
        public static final StreamCodec<ByteBuf, X1Sync> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.TRUSTED_COMPOUND_TAG, X1Sync::data, X1Sync::new);

        @Override
        public Type<X1Sync> type() {
            return TYPE;
        }
    }

    // Server -> client: the life bars of the X1 (0 to 1, one for each fighter), the ticks left on the clock and each one's combo.
    public record X1Bars(java.util.List<Float> lives, int ticks, java.util.List<Integer> combos) implements CustomPacketPayload {
        public static final Type<X1Bars> TYPE = payloadType("x1_bars");
        public static final StreamCodec<ByteBuf, X1Bars> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list(8)), X1Bars::lives, ByteBufCodecs.VAR_INT, X1Bars::ticks,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(8)), X1Bars::combos, X1Bars::new);

        @Override
        public Type<X1Bars> type() {
            return TYPE;
        }
    }

    // Client -> server: track a mission in the corner ("" = none), or just ask for the journal (ask = true).
    public record TrackMission(String id, boolean ask) implements CustomPacketPayload {
        public static final Type<TrackMission> TYPE = payloadType("track_mission");
        public static final StreamCodec<ByteBuf, TrackMission> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, TrackMission::id, ByteBufCodecs.BOOL, TrackMission::ask, TrackMission::new);

        @Override
        public Type<TrackMission> type() {
            return TYPE;
        }
    }

    // Server -> client: the player walked into a structure (its name comes down on screen with its mission), or a
    // mission there was done (MISSÃO CONCLUÍDA with what it gave: "__poder", "item_id count").
    // Server -> client: the playable introduction's screen (intro/IntroUi, client/IntroHud). kind: card (id = which
    // teaching card; the game pauses on it), goal (id = the mission, a/b = count/needed, b = 0 hides it), title, say
    // (a = ticks on screen), flash (a = 1 white in with the id's text, 0 out), black (a = 1 in, 0 out), logo, clear.
    public record IntroUi(String kind, String id, int a, int b) implements CustomPacketPayload {
        public static final Type<IntroUi> TYPE = payloadType("intro_ui");
        public static final StreamCodec<ByteBuf, IntroUi> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, IntroUi::kind, ByteBufCodecs.STRING_UTF8, IntroUi::id, ByteBufCodecs.VAR_INT, IntroUi::a,
                ByteBufCodecs.VAR_INT, IntroUi::b, IntroUi::new);

        @Override
        public Type<IntroUi> type() {
            return TYPE;
        }
    }

    // Client -> server: the soul picked in the one-use Livro das Almas (item/SoulBookOnceItem).
    public record SoulBookPick(String power) implements CustomPacketPayload {
        public static final Type<SoulBookPick> TYPE = payloadType("soul_book_pick");
        public static final StreamCodec<ByteBuf, SoulBookPick> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, SoulBookPick::power, SoulBookPick::new);

        @Override
        public Type<SoulBookPick> type() {
            return TYPE;
        }
    }

    // Client -> server: the introduction's teaching card was closed.
    public record IntroAck(String kind) implements CustomPacketPayload {
        public static final Type<IntroAck> TYPE = payloadType("intro_ack");
        public static final StreamCodec<ByteBuf, IntroAck> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, IntroAck::kind, IntroAck::new);

        @Override
        public Type<IntroAck> type() {
            return TYPE;
        }
    }

    public record MissionEvent(String mission, String quest, int color, boolean done, List<String> rewards) implements CustomPacketPayload {
        public static final Type<MissionEvent> TYPE = payloadType("mission_event");
        public static final StreamCodec<ByteBuf, MissionEvent> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, MissionEvent::mission, ByteBufCodecs.STRING_UTF8, MissionEvent::quest, ByteBufCodecs.INT, MissionEvent::color,
                ByteBufCodecs.BOOL, MissionEvent::done, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), MissionEvent::rewards, MissionEvent::new);

        @Override
        public Type<MissionEvent> type() {
            return TYPE;
        }
    }

    // Server -> client: open the talk scene with an NPC (npc/Talks): who, the mission it gives (or ""), its line, the
    // line of "Me conta mais", the answer button (accept, deliver, sweet, learn, or "" = only goodbye) and what it asks
    // for ("item_id count" each; choice = pick one of them). Lines are JSON text components.
    public record OpenTalk(int npc, String skin, String name, String mission, String line, String more, String accept, List<String> delivery,
                           boolean choice) implements CustomPacketPayload {
        public static final Type<OpenTalk> TYPE = payloadType("open_talk");
        public static final StreamCodec<ByteBuf, OpenTalk> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public OpenTalk decode(ByteBuf buf) {
                return new OpenTalk(ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf),
                        ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf),
                        ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).decode(buf),
                        ByteBufCodecs.BOOL.decode(buf));
            }

            @Override
            public void encode(ByteBuf buf, OpenTalk t) {
                ByteBufCodecs.VAR_INT.encode(buf, t.npc());
                ByteBufCodecs.STRING_UTF8.encode(buf, t.skin());
                ByteBufCodecs.STRING_UTF8.encode(buf, t.name());
                ByteBufCodecs.STRING_UTF8.encode(buf, t.mission());
                ByteBufCodecs.STRING_UTF8.encode(buf, t.line());
                ByteBufCodecs.STRING_UTF8.encode(buf, t.more());
                ByteBufCodecs.STRING_UTF8.encode(buf, t.accept());
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).encode(buf, t.delivery());
                ByteBufCodecs.BOOL.encode(buf, t.choice());
            }
        };

        @Override
        public Type<OpenTalk> type() {
            return TYPE;
        }
    }

    // Client -> server: the answer in the talk scene (0 accept/deliver, 2 goodbye), pick = the item chosen (Buu's sweet).
    public record TalkChoice(int npc, int choice, String pick) implements CustomPacketPayload {
        public static final Type<TalkChoice> TYPE = payloadType("talk_choice");
        public static final StreamCodec<ByteBuf, TalkChoice> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, TalkChoice::npc, ByteBufCodecs.VAR_INT, TalkChoice::choice, ByteBufCodecs.STRING_UTF8, TalkChoice::pick,
                TalkChoice::new);

        @Override
        public Type<TalkChoice> type() {
            return TYPE;
        }
    }

    // Server -> client: what the NPC said after the answer (JSON text components), shown in the scene.
    public record TalkReply(List<String> lines, boolean accepted) implements CustomPacketPayload {
        public static final Type<TalkReply> TYPE = payloadType("talk_reply");
        public static final StreamCodec<ByteBuf, TalkReply> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), TalkReply::lines, ByteBufCodecs.BOOL, TalkReply::accepted, TalkReply::new);

        @Override
        public Type<TalkReply> type() {
            return TYPE;
        }
    }

    // Server -> client: the characters this player beat in their arenas (stamps in the Livros dos Desafios).
    // Server -> client: the universe techniques the player learned (universe/EnergyControl moves the player by them).
    public record SyncTechniques(List<String> known) implements CustomPacketPayload {
        public static final Type<SyncTechniques> TYPE = payloadType("sync_techniques");
        public static final StreamCodec<ByteBuf, SyncTechniques> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SyncTechniques::known, SyncTechniques::new);

        @Override
        public Type<SyncTechniques> type() {
            return TYPE;
        }
    }

    // Both ways: the Controle de Energia's run up a wall or a tree (client/WallRun). Client -> server: the local player
    // started (dir = the wall's Direction 2D value) or stopped (-1); server -> the players around: that player's state.
    public record WallRun(int entity, int dir) implements CustomPacketPayload {
        public static final Type<WallRun> TYPE = payloadType("wall_run");
        public static final StreamCodec<ByteBuf, WallRun> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, WallRun::entity, ByteBufCodecs.VAR_INT, WallRun::dir, WallRun::new);

        @Override
        public Type<WallRun> type() {
            return TYPE;
        }
    }

    public record SyncArenaWins(List<String> wins) implements CustomPacketPayload {
        public static final Type<SyncArenaWins> TYPE = payloadType("sync_arena_wins");
        public static final StreamCodec<ByteBuf, SyncArenaWins> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SyncArenaWins::wins, SyncArenaWins::new);

        void applyTo(Player player) {
            player.setData(ModAttachments.ARENA_WINS, List.copyOf(wins));
            // Kept apart from the player too: the client makes a new player on every respawn and change of world
            // (the arenas are a world of their own), and that one starts with no wins (Stark 2026-11-10: the book
            // forgot every win after an arena or a change of power).
            com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.clientWins = List.copyOf(wins);
        }

        @Override
        public Type<SyncArenaWins> type() {
            return TYPE;
        }
    }

    // Both ways: the Livro dos Desafios' Modo Difícil (Stark 2026-11-14: every challenger comes at the player's own tier).
    // Client -> server: the toggle; server -> client: what is saved.
    public record ArenaHard(boolean hard) implements CustomPacketPayload {
        public static final Type<ArenaHard> TYPE = payloadType("arena_hard");
        public static final StreamCodec<ByteBuf, ArenaHard> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, ArenaHard::hard, ArenaHard::new);

        @Override
        public Type<ArenaHard> type() {
            return TYPE;
        }
    }

    // The place made from zero nearest to the player (the new Shibuya, world/ShibuyaCity, or another, world/Lugar): its name, its middle and the
    // height of its own y 0; near false, none near.
    public record CityAt(boolean near, net.minecraft.core.BlockPos pos, String name) implements CustomPacketPayload {
        public static final Type<CityAt> TYPE = payloadType("city_at");
        public static final StreamCodec<ByteBuf, CityAt> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, CityAt::near,
                net.minecraft.core.BlockPos.STREAM_CODEC, CityAt::pos, ByteBufCodecs.STRING_UTF8, CityAt::name, CityAt::new);

        @Override
        public Type<CityAt> type() {
            return TYPE;
        }
    }

    // A fight heard in that city: those of the crowd that only the screens draw run from it too.
    public record CityFright(net.minecraft.core.BlockPos pos) implements CustomPacketPayload {
        public static final Type<CityFright> TYPE = payloadType("city_fright");
        public static final StreamCodec<ByteBuf, CityFright> STREAM_CODEC = net.minecraft.core.BlockPos.STREAM_CODEC.map(CityFright::new, CityFright::pos);

        @Override
        public Type<CityFright> type() {
            return TYPE;
        }
    }

    // Server -> client: the bosses just opened whose scene the Livro dos Desafios has not played yet.
    public record SyncOpenedBosses(List<String> ids) implements CustomPacketPayload {
        public static final Type<SyncOpenedBosses> TYPE = payloadType("sync_opened_bosses");
        public static final StreamCodec<ByteBuf, SyncOpenedBosses> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SyncOpenedBosses::ids, SyncOpenedBosses::new);

        @Override
        public Type<SyncOpenedBosses> type() {
            return TYPE;
        }
    }

    // Client -> server: the book played this boss's scene.
    public record OpenedBossSeen(String id) implements CustomPacketPayload {
        public static final Type<OpenedBossSeen> TYPE = payloadType("opened_boss_seen");
        public static final StreamCodec<ByteBuf, OpenedBossSeen> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(OpenedBossSeen::new, OpenedBossSeen::id);

        @Override
        public Type<OpenedBossSeen> type() {
            return TYPE;
        }
    }

    // Server -> client: the player's arena records ("id:wins:best on Normal:best on Difícil"), for the book's times and medals.
    public record SyncArenaRecords(List<String> records) implements CustomPacketPayload {
        public static final Type<SyncArenaRecords> TYPE = payloadType("sync_arena_records");
        public static final StreamCodec<ByteBuf, SyncArenaRecords> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SyncArenaRecords::records, SyncArenaRecords::new);

        void apply() {
            java.util.Map<String, int[]> map = new java.util.HashMap<>();
            for (String entry : records) {
                String[] p = entry.split(":");
                try {
                    map.put(p[0], new int[] {Integer.parseInt(p[1]), Integer.parseInt(p[2]), p.length > 3 ? Integer.parseInt(p[3]) : 0});
                } catch (RuntimeException ignored) {
                }
            }
            com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.clientRecords = map;
        }

        @Override
        public Type<SyncArenaRecords> type() {
            return TYPE;
        }
    }

    // Server -> client, once a second while the Radar is in hand (universe/DragonBallWorld.radarTick): what it picks up,
    // flat x, z, stars + 8 * kind (0 waiting or on the ground, 1 carried by another player).
    public record RadarSignals(List<Integer> signals) implements CustomPacketPayload {
        public static final Type<RadarSignals> TYPE = payloadType("radar_signals");
        public static final StreamCodec<ByteBuf, RadarSignals> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), RadarSignals::signals, RadarSignals::new);

        void apply() {
            int[] flat = new int[signals.size() - signals.size() % 3];
            for (int i = 0; i < flat.length; i++) {
                flat[i] = signals.get(i);
            }
            com.starkinhon.battlegroundsmod.item.DragonRadarItem.clientSignals = flat;
            com.starkinhon.battlegroundsmod.item.DragonRadarItem.clientSignalsAt = System.currentTimeMillis();
        }

        @Override
        public Type<RadarSignals> type() {
            return TYPE;
        }
    }

    // Server -> client, every 5 ticks while the Scouter is worn (item/ScouterItem.onServerTick): the wearer's own power
    // level and each fighter's around (entity ids and levels, same order).
    public record ScouterReadings(long me, List<Integer> ids, List<Long> levels) implements CustomPacketPayload {
        public static final Type<ScouterReadings> TYPE = payloadType("scouter_readings");
        public static final StreamCodec<ByteBuf, ScouterReadings> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, ScouterReadings::me,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), ScouterReadings::ids,
                ByteBufCodecs.VAR_LONG.apply(ByteBufCodecs.list()), ScouterReadings::levels,
                ScouterReadings::new);

        void apply() {
            java.util.Map<Integer, Long> map = new java.util.HashMap<>();
            for (int i = 0; i < ids.size() && i < levels.size(); i++) {
                map.put(ids.get(i), levels.get(i));
            }
            com.starkinhon.battlegroundsmod.item.ScouterItem.clientMe = me;
            com.starkinhon.battlegroundsmod.item.ScouterItem.clientLevels = map;
            com.starkinhon.battlegroundsmod.item.ScouterItem.clientAt = System.currentTimeMillis();
        }

        @Override
        public Type<ScouterReadings> type() {
            return TYPE;
        }
    }

    // Server -> client: a Shenlong cutscene (universe/shenlong/ShenlongServer): who called him, where (the scene's
    // origin and the way he faced), the game time it started, the wish once picked ("" before) and the game time it
    // was picked (0 before). Sent at the start and again when the wish is picked; summoner -1 ends it.
    public record ShenlongState(int summoner, double x, double y, double z, float yaw, long start, String wish, long picked)
            implements CustomPacketPayload {
        public static final Type<ShenlongState> TYPE = payloadType("shenlong_state");
        public static final StreamCodec<io.netty.buffer.ByteBuf, ShenlongState> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeInt(p.summoner);
                    buf.writeDouble(p.x);
                    buf.writeDouble(p.y);
                    buf.writeDouble(p.z);
                    buf.writeFloat(p.yaw);
                    buf.writeLong(p.start);
                    ByteBufCodecs.STRING_UTF8.encode(buf, p.wish);
                    buf.writeLong(p.picked);
                },
                buf -> new ShenlongState(buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readLong(),
                        ByteBufCodecs.STRING_UTF8.decode(buf), buf.readLong()));

        @Override
        public Type<ShenlongState> type() {
            return TYPE;
        }
    }

    // Server -> client: the incursion in Namek (universe/namek/Incursao): its phase (0 none), the game time the cutscene and the phase
    // began, who is in it, Pain's and Freeza's entities, how much the crack has closed, how many want to skip and whether the tower stays.
    public record IncursaoState(int fase, long cena, long desde, List<java.util.UUID> gente, int pain, int freeza, float racha, int votos, boolean torre)
            implements CustomPacketPayload {
        public static final Type<IncursaoState> TYPE = payloadType("incursao_state");
        public static final StreamCodec<ByteBuf, IncursaoState> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeByte(p.fase);
                    buf.writeLong(p.cena);
                    buf.writeLong(p.desde);
                    buf.writeByte(p.gente.size());
                    for (java.util.UUID id : p.gente) {
                        buf.writeLong(id.getMostSignificantBits());
                        buf.writeLong(id.getLeastSignificantBits());
                    }
                    buf.writeInt(p.pain);
                    buf.writeInt(p.freeza);
                    buf.writeFloat(p.racha);
                    buf.writeByte(p.votos);
                    buf.writeBoolean(p.torre);
                },
                buf -> {
                    int fase = buf.readByte();
                    long cena = buf.readLong(), desde = buf.readLong();
                    List<java.util.UUID> gente = new java.util.ArrayList<>();
                    for (int i = buf.readByte(); i > 0; i--) {
                        gente.add(new java.util.UUID(buf.readLong(), buf.readLong()));
                    }
                    return new IncursaoState(fase, cena, desde, gente, buf.readInt(), buf.readInt(), buf.readFloat(), buf.readByte(), buf.readBoolean());
                });

        @Override
        public Type<IncursaoState> type() {
            return TYPE;
        }
    }

    // Server -> client: one of the story's incursions (universe/incursao/Incursoes): which (-1 none), its place and turns, the phase and the
    // part of the fight, when the cutscene and this part began, who is in it, the fighters' entities, the chapter's gauge and the votes.
    public record IncursoesState(int cap, net.minecraft.core.BlockPos onde, int giro, int fase, int parte, long cena, long desde, List<java.util.UUID> gente, List<Integer> lutadores,
            float medidor, int votos) implements CustomPacketPayload {
        public static final Type<IncursoesState> TYPE = payloadType("incursoes_state");
        public static final StreamCodec<ByteBuf, IncursoesState> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeByte(p.cap);
                    buf.writeLong(p.onde.asLong());
                    buf.writeByte(p.giro);
                    buf.writeByte(p.fase);
                    buf.writeByte(p.parte);
                    buf.writeLong(p.cena);
                    buf.writeLong(p.desde);
                    buf.writeByte(p.gente.size());
                    for (java.util.UUID id : p.gente) {
                        buf.writeLong(id.getMostSignificantBits());
                        buf.writeLong(id.getLeastSignificantBits());
                    }
                    buf.writeByte(p.lutadores.size());
                    p.lutadores.forEach(buf::writeInt);
                    buf.writeFloat(p.medidor);
                    buf.writeByte(p.votos);
                },
                buf -> {
                    int cap = buf.readByte();
                    net.minecraft.core.BlockPos onde = net.minecraft.core.BlockPos.of(buf.readLong());
                    int giro = buf.readByte(), fase = buf.readByte(), parte = buf.readByte();
                    long cena = buf.readLong(), desde = buf.readLong();
                    List<java.util.UUID> gente = new java.util.ArrayList<>();
                    for (int i = buf.readByte(); i > 0; i--) {
                        gente.add(new java.util.UUID(buf.readLong(), buf.readLong()));
                    }
                    List<Integer> lutadores = new java.util.ArrayList<>();
                    for (int i = buf.readByte(); i > 0; i--) {
                        lutadores.add(buf.readInt());
                    }
                    return new IncursoesState(cap, onde, giro, fase, parte, cena, desde, gente, lutadores, buf.readFloat(), buf.readByte());
                });

        @Override
        public Type<IncursoesState> type() {
            return TYPE;
        }
    }

    // Server -> client: something of the fight breaks apart there (client/fx/nk/Cena*): each chapter has its own kinds.
    public record IncursoesFx(int tipo, double x, double y, double z, float yaw) implements CustomPacketPayload {
        public static final Type<IncursoesFx> TYPE = payloadType("incursoes_fx");
        public static final StreamCodec<ByteBuf, IncursoesFx> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, IncursoesFx::tipo,
                ByteBufCodecs.DOUBLE, IncursoesFx::x, ByteBufCodecs.DOUBLE, IncursoesFx::y, ByteBufCodecs.DOUBLE, IncursoesFx::z, ByteBufCodecs.FLOAT, IncursoesFx::yaw,
                IncursoesFx::new);

        @Override
        public Type<IncursoesFx> type() {
            return TYPE;
        }
    }

    // Client -> server: this player wants to skip the incursion's cutscene.
    public record IncursaoPula() implements CustomPacketPayload {
        public static final Type<IncursaoPula> TYPE = payloadType("incursao_pula");
        public static final StreamCodec<ByteBuf, IncursaoPula> STREAM_CODEC = StreamCodec.unit(new IncursaoPula());

        @Override
        public Type<IncursaoPula> type() {
            return TYPE;
        }
    }

    // Client -> server: the wish picked on Shenlong's menu.
    public record ShenlongWish(String wish) implements CustomPacketPayload {
        public static final Type<ShenlongWish> TYPE = payloadType("shenlong_wish");
        public static final StreamCodec<ByteBuf, ShenlongWish> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, ShenlongWish::wish, ShenlongWish::new);

        @Override
        public Type<ShenlongWish> type() {
            return TYPE;
        }
    }

    // Server -> client: the Poder in the player's tier bar (power/Progression), whether progression runs in this world
    // (off in arena mode and flat worlds: no bar, everything free) and the universe the player lives in.
    public record SyncProgress(float poder, boolean on, String universe) implements CustomPacketPayload {
        public static final Type<SyncProgress> TYPE = payloadType("sync_progress");
        public static final StreamCodec<ByteBuf, SyncProgress> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, SyncProgress::poder,
                ByteBufCodecs.BOOL, SyncProgress::on,
                ByteBufCodecs.STRING_UTF8, SyncProgress::universe,
                SyncProgress::new);

        void applyTo(Player player) {
            player.getData(ModAttachments.POWER).poder = poder;
            player.setData(ModAttachments.UNIVERSE, universe);
            com.starkinhon.battlegroundsmod.power.Progression.clientOn = on;
        }

        @Override
        public Type<SyncProgress> type() {
            return TYPE;
        }
    }

    // Server -> client: every soul's Sincronia (power/SoulSync), whether skills are gated, and the player's tier.
    public record SyncSoulSync(net.minecraft.nbt.CompoundTag map, boolean on, int tier, java.util.List<String> unseen) implements CustomPacketPayload {
        public static final Type<SyncSoulSync> TYPE = payloadType("sync_soul_sync");
        public static final StreamCodec<ByteBuf, SyncSoulSync> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.COMPOUND_TAG, SyncSoulSync::map,
                ByteBufCodecs.BOOL, SyncSoulSync::on,
                ByteBufCodecs.VAR_INT, SyncSoulSync::tier,
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SyncSoulSync::unseen,
                SyncSoulSync::new);

        void applyTo(Player player) {
            com.starkinhon.battlegroundsmod.power.SoulSync.apply(player, map, on, unseen);
        }

        @Override
        public Type<SyncSoulSync> type() {
            return TYPE;
        }
    }

    // Client -> server: this soul's page was discovered in the Livro das Almas.
    public record SoulSeen(String power) implements CustomPacketPayload {
        public static final Type<SoulSeen> TYPE = payloadType("soul_seen");
        public static final StreamCodec<ByteBuf, SoulSeen> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(SoulSeen::new, SoulSeen::power);

        @Override
        public Type<SoulSeen> type() {
            return TYPE;
        }
    }

    // Client -> server: spend a Sincronia point to awaken a skill (Livro das Almas).
    public record AwakenSkill(String power, int slot) implements CustomPacketPayload {
        public static final Type<AwakenSkill> TYPE = payloadType("awaken_skill");
        public static final StreamCodec<ByteBuf, AwakenSkill> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, AwakenSkill::power,
                ByteBufCodecs.VAR_INT, AwakenSkill::slot,
                AwakenSkill::new);

        @Override
        public Type<AwakenSkill> type() {
            return TYPE;
        }
    }

    // Client -> server: the boost of the Dragon Ball flight on (Ctrl while flying) or off (universe/Flight).
    public record FlightBoost(boolean on) implements CustomPacketPayload {
        public static final Type<FlightBoost> TYPE = payloadType("flight_boost");
        public static final StreamCodec<ByteBuf, FlightBoost> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, FlightBoost::on, FlightBoost::new);

        @Override
        public Type<FlightBoost> type() {
            return TYPE;
        }
    }

    // Server -> client: how a player flies (universe/Flight bits FLYING, BOOST, TIRED; 0 = not flying).
    public record FlightState(int entityId, int state) implements CustomPacketPayload {
        public static final Type<FlightState> TYPE = payloadType("flight_state");
        public static final StreamCodec<ByteBuf, FlightState> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, FlightState::entityId,
                ByteBufCodecs.VAR_INT, FlightState::state,
                FlightState::new);

        @Override
        public Type<FlightState> type() {
            return TYPE;
        }
    }

    // Server -> client: whether a player wears Babidi's mark (universe/MajinMark), for the M on the forehead.
    public record MajinState(int entityId, boolean on) implements CustomPacketPayload {
        public static final Type<MajinState> TYPE = payloadType("majin_state");
        public static final StreamCodec<ByteBuf, MajinState> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, MajinState::entityId,
                ByteBufCodecs.BOOL, MajinState::on,
                MajinState::new);

        @Override
        public Type<MajinState> type() {
            return TYPE;
        }
    }

    // Server -> client: a moment of Babidi's mark on a player (universe/MajinMark, drawn by client/fx/MajinFx): 1 it burns
    // in (the guardians fell), 2 it leaves at death and flies back to the ship (dx, dz: which way the ship is).
    public record MajinScene(int entityId, int scene, float dx, float dz) implements CustomPacketPayload {
        public static final Type<MajinScene> TYPE = payloadType("majin_scene");
        public static final StreamCodec<ByteBuf, MajinScene> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, MajinScene::entityId,
                ByteBufCodecs.VAR_INT, MajinScene::scene,
                ByteBufCodecs.FLOAT, MajinScene::dx,
                ByteBufCodecs.FLOAT, MajinScene::dz,
                MajinScene::new);

        @Override
        public Type<MajinScene> type() {
            return TYPE;
        }
    }

    // Server -> client: a moment of the Sincronia on a player (power/SoulSync.MOMENT_*, drawn by client/fx/DespertarFx and
    // client/DespertarHud): kind, the soul, its level, the skill's slot, the points gained, and where the fallen enemy's
    // energy comes from (hasFrom, x, y, z) for a level.
    public record SoulMoment(int entityId, int kind, String power, int level, int slot, int points, boolean hasFrom, float x, float y,
            float z) implements CustomPacketPayload {
        public static final Type<SoulMoment> TYPE = payloadType("soul_moment");
        public static final StreamCodec<ByteBuf, SoulMoment> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            ByteBufCodecs.VAR_INT.encode(buf, p.entityId());
            ByteBufCodecs.VAR_INT.encode(buf, p.kind());
            ByteBufCodecs.STRING_UTF8.encode(buf, p.power());
            ByteBufCodecs.VAR_INT.encode(buf, p.level());
            ByteBufCodecs.VAR_INT.encode(buf, p.slot());
            ByteBufCodecs.VAR_INT.encode(buf, p.points());
            ByteBufCodecs.BOOL.encode(buf, p.hasFrom());
            ByteBufCodecs.FLOAT.encode(buf, p.x());
            ByteBufCodecs.FLOAT.encode(buf, p.y());
            ByteBufCodecs.FLOAT.encode(buf, p.z());
        }, buf -> new SoulMoment(ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf),
                ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.BOOL.decode(buf), ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf)));

        @Override
        public Type<SoulMoment> type() {
            return TYPE;
        }
    }

    // Server -> client: the Nichirin's Feridas do Sol on a demon (universe/NichirinWounds), for the burns drawn on its
    // body (client/fx/NichirinBurn). wounds: open now; ticks: until they close; neckTicks: the neck cut's burn
    // (-1 for the rest of the fight, 0 none); flags: 1 a new cut just landed, 2 the neck was just cut.
    public record NichirinBurn(int entityId, int wounds, int ticks, int neckTicks, int flags) implements CustomPacketPayload {
        public static final Type<NichirinBurn> TYPE = payloadType("nichirin_burn");
        public static final StreamCodec<ByteBuf, NichirinBurn> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, NichirinBurn::entityId,
                ByteBufCodecs.VAR_INT, NichirinBurn::wounds,
                ByteBufCodecs.VAR_INT, NichirinBurn::ticks,
                ByteBufCodecs.INT, NichirinBurn::neckTicks,
                ByteBufCodecs.VAR_INT, NichirinBurn::flags,
                NichirinBurn::new);

        @Override
        public Type<NichirinBurn> type() {
            return TYPE;
        }
    }

    // Server -> client: a flying soul's blow throws the local player, who is flying (boss/AirCombat): their own flight
    // (FlightClient) flies off at `velocity` (blocks per second) without control for `ticks`; slam = straight into the
    // ground, landing there.
    public record FlightKnock(Vec3 velocity, int ticks, boolean slam) implements CustomPacketPayload {
        public static final Type<FlightKnock> TYPE = payloadType("flight_knock");
        public static final StreamCodec<ByteBuf, FlightKnock> STREAM_CODEC = StreamCodec.composite(
                VEC3, FlightKnock::velocity,
                ByteBufCodecs.VAR_INT, FlightKnock::ticks,
                ByteBufCodecs.BOOL, FlightKnock::slam,
                FlightKnock::new);

        @Override
        public Type<FlightKnock> type() {
            return TYPE;
        }
    }

    // Client -> server: who the combat flight locks on (combat/AirFight), -1 for nobody.
    public record AirLock(int entityId) implements CustomPacketPayload {
        public static final Type<AirLock> TYPE = payloadType("air_lock");
        public static final StreamCodec<ByteBuf, AirLock> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, AirLock::entityId, AirLock::new);

        @Override
        public Type<AirLock> type() {
            return TYPE;
        }
    }

    // Client -> server (no longer sent: the client page, client/PreviewFight, is gone; kept registered for protocol
    // compatibility): the combat flight ran the approved page on the client; where it has the soul it fights now (feet, yaw) and flags: 1 flying, 2 on the boost, 4 gone (a Zanzoken).
    public record AirSim(int entityId, double x, double y, double z, float yaw, int flags) implements CustomPacketPayload {
        public static final Type<AirSim> TYPE = payloadType("air_sim");
        public static final StreamCodec<ByteBuf, AirSim> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, AirSim::entityId, ByteBufCodecs.DOUBLE, AirSim::x, ByteBufCodecs.DOUBLE, AirSim::y,
                ByteBufCodecs.DOUBLE, AirSim::z, ByteBufCodecs.FLOAT, AirSim::yaw, ByteBufCodecs.INT, AirSim::flags, AirSim::new);

        @Override
        public Type<AirSim> type() {
            return TYPE;
        }
    }

    // Client -> server: a blow landed in the page's fight (combat/AirFight.simHit says which kinds).
    public record AirSimHit(int kind, int entityId) implements CustomPacketPayload {
        public static final Type<AirSimHit> TYPE = payloadType("air_sim_hit");
        public static final StreamCodec<ByteBuf, AirSimHit> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, AirSimHit::kind, ByteBufCodecs.INT, AirSimHit::entityId, AirSimHit::new);

        @Override
        public Type<AirSimHit> type() {
            return TYPE;
        }
    }

    // Client -> server: the combat flight's dodge (Ctrl), the client already moved the player.
    public record AirDodge(boolean on) implements CustomPacketPayload {
        public static final Type<AirDodge> TYPE = payloadType("air_dodge");
        public static final StreamCodec<ByteBuf, AirDodge> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, AirDodge::on, AirDodge::new);

        @Override
        public Type<AirDodge> type() {
            return TYPE;
        }
    }

    // Server -> client: a move of the combat flight the client flies (AirFight.MOVE_*): the ki dash at target for ticks.
    public record AirMove(int kind, int target, int ticks) implements CustomPacketPayload {
        public static final Type<AirMove> TYPE = payloadType("air_move");
        public static final StreamCodec<ByteBuf, AirMove> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, AirMove::kind,
                ByteBufCodecs.INT, AirMove::target,
                ByteBufCodecs.VAR_INT, AirMove::ticks,
                AirMove::new);

        @Override
        public Type<AirMove> type() {
            return TYPE;
        }
    }

    // Server -> client: the Caminho (universe/GuidedPath): the path the corner shows ("" = none yet), each path's step
    // (Dragon Ball, Naruto, Jujutsu, then the last one: 0 closed, 1 open, 2 done), who the corner sends you to and
    // whether the player took the path off the screen.
    public record PathSync(String active, List<Integer> steps, String npc, boolean hidden) implements CustomPacketPayload {
        public static final Type<PathSync> TYPE = payloadType("path_sync");
        public static final StreamCodec<ByteBuf, PathSync> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, PathSync::active,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), PathSync::steps,
                ByteBufCodecs.STRING_UTF8, PathSync::npc,
                ByteBufCodecs.BOOL, PathSync::hidden,
                PathSync::new);

        @Override
        public Type<PathSync> type() {
            return TYPE;
        }
    }

    // Client -> server: the path the corner shows, picked in the Diário (aba Caminho).
    public record PathPick(String uni) implements CustomPacketPayload {
        public static final Type<PathPick> TYPE = payloadType("path_pick");
        public static final StreamCodec<ByteBuf, PathPick> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, PathPick::uni, PathPick::new);

        @Override
        public Type<PathPick> type() {
            return TYPE;
        }
    }

    // Client -> server: show (true) or hide (false) the path on the screen, from the Diário (aba Caminho).
    public record PathTrack(boolean show) implements CustomPacketPayload {
        public static final Type<PathTrack> TYPE = payloadType("path_track");
        public static final StreamCodec<ByteBuf, PathTrack> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, PathTrack::show, PathTrack::new);

        @Override
        public Type<PathTrack> type() {
            return TYPE;
        }
    }

    // Server -> client: the Dragon Ball mission on the HUD (universe/DbQuests): its id, progress, the place it points to.
    public record QuestSync(String id, int count, int goal, int x, int z, int flags) implements CustomPacketPayload {
        public static final Type<QuestSync> TYPE = payloadType("quest_sync");
        public static final StreamCodec<ByteBuf, QuestSync> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, QuestSync::id,
                ByteBufCodecs.VAR_INT, QuestSync::count,
                ByteBufCodecs.VAR_INT, QuestSync::goal,
                ByteBufCodecs.VAR_INT, QuestSync::x,
                ByteBufCodecs.VAR_INT, QuestSync::z,
                ByteBufCodecs.VAR_INT, QuestSync::flags,
                QuestSync::new);

        @Override
        public Type<QuestSync> type() {
            return TYPE;
        }
    }

    // Server -> client: the player's attack stamina, its max and the exhaustion ticks left (combat/Stamina).
    public record SyncStamina(float stamina, float max, int exhaustedTicks) implements CustomPacketPayload {
        public static final Type<SyncStamina> TYPE = payloadType("sync_stamina");
        public static final StreamCodec<ByteBuf, SyncStamina> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, SyncStamina::stamina,
                ByteBufCodecs.FLOAT, SyncStamina::max,
                ByteBufCodecs.VAR_INT, SyncStamina::exhaustedTicks,
                SyncStamina::new);

        void applyTo(Player player) {
            PowerData data = player.getData(ModAttachments.POWER);
            data.stamina = stamina;
            data.staminaMax = max;
            data.exhaustedTicks = exhaustedTicks;
        }

        @Override
        public Type<SyncStamina> type() {
            return TYPE;
        }
    }

    // Server -> client: how far the attack the player holds has charged, 0..1, or -1 when nothing charges (combat/Charge).
    public record SyncCharge(float progress) implements CustomPacketPayload {
        public static final Type<SyncCharge> TYPE = payloadType("sync_charge");
        public static final StreamCodec<ByteBuf, SyncCharge> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, SyncCharge::progress, SyncCharge::new);

        void applyTo(Player player) {
            player.getData(ModAttachments.POWER).chargeSent = progress;
        }

        @Override
        public Type<SyncCharge> type() {
            return TYPE;
        }
    }

    // Server -> client: a player started a skill with a body animation (timing comes from the skill's spec).
    public record PlaySkillAnimation(int entityId, String skill, boolean awakened) implements CustomPacketPayload {
        public static final Type<PlaySkillAnimation> TYPE = payloadType("play_skill_animation");
        // Sent as the skill when a held skill is let go: an animation waiting at its "soltar" mark plays the rest (the
        // throw); anything else just stops, like "".
        public static final String RELEASE = ">";
        // Before the name of an animation (">goku.kame", "<goku.kame"), only that one hears it, so a move that ends late
        // never lets go of the pose of whatever came after it. STOP: cut off, it blends out from where it is; it takes
        // every animation whose name starts like that.
        public static final String STOP = "<";
        public static final StreamCodec<ByteBuf, PlaySkillAnimation> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, PlaySkillAnimation::entityId,
                ByteBufCodecs.STRING_UTF8, PlaySkillAnimation::skill,
                ByteBufCodecs.BOOL, PlaySkillAnimation::awakened,
                PlaySkillAnimation::new);

        @Override
        public Type<PlaySkillAnimation> type() {
            return TYPE;
        }
    }

    // Server -> client: entityId threw hit number step of the punch combo (its pose is in padrao.combo.json).
    public record ComboAnimation(int entityId, int step) implements CustomPacketPayload {
        public static final Type<ComboAnimation> TYPE = payloadType("combo_animation");
        public static final StreamCodec<ByteBuf, ComboAnimation> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, ComboAnimation::entityId,
                ByteBufCodecs.VAR_INT, ComboAnimation::step,
                ComboAnimation::new);

        @Override
        public Type<ComboAnimation> type() {
            return TYPE;
        }
    }

    // Server -> client: entityId's punch connected; its animation stands still for ticks (hitstop).
    public record Hitstop(int entityId, int ticks) implements CustomPacketPayload {
        public static final Type<Hitstop> TYPE = payloadType("hitstop");
        public static final StreamCodec<ByteBuf, Hitstop> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Hitstop::entityId,
                ByteBufCodecs.VAR_INT, Hitstop::ticks,
                Hitstop::new);

        @Override
        public Type<Hitstop> type() {
            return TYPE;
        }
    }

    // Server -> client: point this player's camera at someone's face for a moment. The timing is the "cutscene"
    // block of the skill's spec, which the client reads itself.
    public record FaceCutscene(int entityId, String skill, boolean awakened) implements CustomPacketPayload {
        public static final Type<FaceCutscene> TYPE = payloadType("face_cutscene");
        public static final StreamCodec<ByteBuf, FaceCutscene> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, FaceCutscene::entityId,
                ByteBufCodecs.STRING_UTF8, FaceCutscene::skill,
                ByteBufCodecs.BOOL, FaceCutscene::awakened,
                FaceCutscene::new);

        @Override
        public Type<FaceCutscene> type() {
            return TYPE;
        }
    }

    // Server -> client: shake this player's camera (big impacts).
    public record ScreenShake(float strength, int ticks) implements CustomPacketPayload {
        public static final Type<ScreenShake> TYPE = payloadType("screen_shake");
        public static final StreamCodec<ByteBuf, ScreenShake> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, ScreenShake::strength,
                ByteBufCodecs.VAR_INT, ScreenShake::ticks,
                ScreenShake::new);

        @Override
        public Type<ScreenShake> type() {
            return TYPE;
        }
    }

    private static final StreamCodec<ByteBuf, Vec3> VEC3 = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Vec3::x,
            ByteBufCodecs.DOUBLE, Vec3::y,
            ByteBufCodecs.DOUBLE, Vec3::z,
            Vec3::new);

    // Server -> client: a meteor's body falls from start to end over fallTicks, starting after delay ticks. Its size,
    // speed curve and colors are read from the skill's spec on the client.
    public record MeteorFall(String skill, boolean awakened, Vec3 start, Vec3 end, int delay, int fallTicks) implements CustomPacketPayload {
        public static final Type<MeteorFall> TYPE = payloadType("meteor_fall");
        public static final StreamCodec<ByteBuf, MeteorFall> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, MeteorFall::skill,
                ByteBufCodecs.BOOL, MeteorFall::awakened,
                VEC3, MeteorFall::start,
                VEC3, MeteorFall::end,
                ByteBufCodecs.VAR_INT, MeteorFall::delay,
                ByteBufCodecs.VAR_INT, MeteorFall::fallTicks,
                MeteorFall::new);

        @Override
        public Type<MeteorFall> type() {
            return TYPE;
        }
    }

    // Server -> client: moment momento of a skill happened at pos facing dir; the client plays the matching entries
    // of the skill's "vfx" list (client/fx/SkillEffects). entityId (-1 for none) is who the effects can follow, and
    // ticks how long this moment lasts (0 when it has no length).
    // owner (-1 for none) is whose move it belongs to: when that move is cut off (SkillStop) the client takes its effects away.
    public record PlayEffects(String skill, boolean awakened, String momento, Vec3 pos, Vec3 dir, int entityId, int ticks, int owner)
            implements CustomPacketPayload {
        public static final Type<PlayEffects> TYPE = payloadType("play_effects");
        public static final StreamCodec<ByteBuf, PlayEffects> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            ByteBufCodecs.STRING_UTF8.encode(buf, p.skill());
            ByteBufCodecs.BOOL.encode(buf, p.awakened());
            ByteBufCodecs.STRING_UTF8.encode(buf, p.momento());
            VEC3.encode(buf, p.pos());
            VEC3.encode(buf, p.dir());
            ByteBufCodecs.VAR_INT.encode(buf, p.entityId());
            ByteBufCodecs.VAR_INT.encode(buf, p.ticks());
            ByteBufCodecs.VAR_INT.encode(buf, p.owner());
        }, buf -> new PlayEffects(ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.BOOL.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf),
                VEC3.decode(buf), VEC3.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.VAR_INT.decode(buf)));

        @Override
        public Type<PlayEffects> type() {
            return TYPE;
        }
    }

    // Server -> client: a sound of owner's move (combat/SkillStop). Played by the client itself so it can be cut off the
    // moment the move is (StopOwnerFx). screen: only for this player's ears, at their own position (no distance).
    public record OwnedSound(int owner, ResourceLocation sound, Vec3 pos, float volume, float pitch, boolean screen, long seed)
            implements CustomPacketPayload {
        public static final Type<OwnedSound> TYPE = payloadType("owned_sound");
        public static final StreamCodec<ByteBuf, OwnedSound> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            ByteBufCodecs.VAR_INT.encode(buf, p.owner());
            ResourceLocation.STREAM_CODEC.encode(buf, p.sound());
            VEC3.encode(buf, p.pos());
            ByteBufCodecs.FLOAT.encode(buf, p.volume());
            ByteBufCodecs.FLOAT.encode(buf, p.pitch());
            ByteBufCodecs.BOOL.encode(buf, p.screen());
            ByteBufCodecs.VAR_LONG.encode(buf, p.seed());
        }, buf -> new OwnedSound(ByteBufCodecs.VAR_INT.decode(buf), ResourceLocation.STREAM_CODEC.decode(buf), VEC3.decode(buf),
                ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.BOOL.decode(buf), ByteBufCodecs.VAR_LONG.decode(buf)));

        @Override
        public Type<OwnedSound> type() {
            return TYPE;
        }
    }

    // Server -> client: owner's move was cut off (stunned, sealed, died, the Domain shattered): its sounds stop now and its
    // effects (the skill file's vfx, held orbs) fade out at once.
    public record StopOwnerFx(int owner) implements CustomPacketPayload {
        public static final Type<StopOwnerFx> TYPE = payloadType("stop_owner_fx");
        public static final StreamCodec<ByteBuf, StopOwnerFx> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, StopOwnerFx::owner,
                StopOwnerFx::new);

        @Override
        public Type<StopOwnerFx> type() {
            return TYPE;
        }
    }

    // Server -> client: a short over-the-shoulder shot of casterId looking at targetId (the Susanoo counter).
    public record ShoulderCutscene(int casterId, int targetId, int ticks) implements CustomPacketPayload {
        public static final Type<ShoulderCutscene> TYPE = payloadType("shoulder_cutscene");
        public static final StreamCodec<ByteBuf, ShoulderCutscene> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, ShoulderCutscene::casterId,
                ByteBufCodecs.VAR_INT, ShoulderCutscene::targetId,
                ByteBufCodecs.VAR_INT, ShoulderCutscene::ticks,
                ShoulderCutscene::new);

        @Override
        public Type<ShoulderCutscene> type() {
            return TYPE;
        }
    }

    // Server -> client: the Susanoo counter's arm (client/fx/SusanooArm). phase: 0 guard with the shield up, 1 grab
    // (target, a = ticks to reach, b = ticks of crushing), 2 a squeeze, 3 the throw, 4 gone (window closed, cut off).
    public record SusanooArm(int casterId, int targetId, int phase, int a, int b) implements CustomPacketPayload {
        public static final Type<SusanooArm> TYPE = payloadType("susanoo_arm");
        public static final StreamCodec<ByteBuf, SusanooArm> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SusanooArm::casterId,
                ByteBufCodecs.VAR_INT, SusanooArm::targetId,
                ByteBufCodecs.VAR_INT, SusanooArm::phase,
                ByteBufCodecs.VAR_INT, SusanooArm::a,
                ByteBufCodecs.VAR_INT, SusanooArm::b,
                SusanooArm::new);

        @Override
        public Type<SusanooArm> type() {
            return TYPE;
        }
    }

    // Server -> client: Sukuna's Fuga (power/powers/sukuna/Fuga, drawn by client/fx/FugaRenderer). phase START: it begins
    // forming on casterId now; SHOT: the arrow leaves from pos along dir; HIT: it burst at pos (dir: the way it flew);
    // STOP: cut off before the shot; TURN: the arrow bends at pos, amount blocks into its flight, and goes on along dir.
    public record FugaFx(int casterId, int phase, Vec3 pos, Vec3 dir, float amount) implements CustomPacketPayload {
        public static final Type<FugaFx> TYPE = payloadType("fuga_fx");
        public static final StreamCodec<ByteBuf, FugaFx> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, FugaFx::casterId,
                ByteBufCodecs.VAR_INT, FugaFx::phase,
                VEC3, FugaFx::pos,
                VEC3, FugaFx::dir,
                ByteBufCodecs.FLOAT, FugaFx::amount,
                FugaFx::new);

        @Override
        public Type<FugaFx> type() {
            return TYPE;
        }
    }

    // Server -> client: one of Sukuna's thrown Dismantles (power/powers/sukuna/SukunaMelee, drawn by client/fx/DismantleRenderer).
    // It leaves origin with velocity (blocks a tick), spans span (its length is the cut's size: 1 for a combo cut), flies
    // reach blocks at full speed and then dissolves.
    public record SukunaCut(Vec3 origin, Vec3 velocity, Vec3 span, float reach, int seed) implements CustomPacketPayload {
        public static final Type<SukunaCut> TYPE = payloadType("sukuna_cut");
        public static final StreamCodec<ByteBuf, SukunaCut> STREAM_CODEC = StreamCodec.composite(
                VEC3, SukunaCut::origin,
                VEC3, SukunaCut::velocity,
                VEC3, SukunaCut::span,
                ByteBufCodecs.FLOAT, SukunaCut::reach,
                ByteBufCodecs.VAR_INT, SukunaCut::seed,
                SukunaCut::new);

        @Override
        public Type<SukunaCut> type() {
            return TYPE;
        }
    }

    // Server -> client: one of Sukuna's technique crescents (power/powers/sukuna/SukunaCuts, drawn by
    // client/fx/SukunaCutsRenderer): the Z, the chant's, the World Cutting Slash. It leaves origin flying along dir, its span
    // along across, unit blocks per crescent unit, speed blocks a tick, its front going reach blocks before it breaks.
    // flags: SukunaCutsRenderer.GROOVE (a groove on the ground at height ground), WORLD (the World Cutting Slash's look).
    public record SukunaSlash(Vec3 origin, Vec3 dir, Vec3 across, float unit, float speed, float reach, int seed, int flags, float ground)
            implements CustomPacketPayload {
        public static final Type<SukunaSlash> TYPE = payloadType("sukuna_slash");
        public static final StreamCodec<ByteBuf, SukunaSlash> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            VEC3.encode(buf, p.origin());
            VEC3.encode(buf, p.dir());
            VEC3.encode(buf, p.across());
            ByteBufCodecs.FLOAT.encode(buf, p.unit());
            ByteBufCodecs.FLOAT.encode(buf, p.speed());
            ByteBufCodecs.FLOAT.encode(buf, p.reach());
            ByteBufCodecs.VAR_INT.encode(buf, p.seed());
            ByteBufCodecs.VAR_INT.encode(buf, p.flags());
            ByteBufCodecs.FLOAT.encode(buf, p.ground());
        }, buf -> new SukunaSlash(VEC3.decode(buf), VEC3.decode(buf), VEC3.decode(buf), ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf),
                ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.FLOAT.decode(buf)));

        @Override
        public Type<SukunaSlash> type() {
            return TYPE;
        }
    }

    // Server -> client: one line of Sukuna's Shift+Z, born on the opponent (center, along dir, len long, thick wide; shift:
    // how far its center was moved along it from where it struck; skew, rough: its shape; s0..s1: the part of a bent
    // stroke it is; star: a star where it finishes drawing).
    public record SukunaBar(Vec3 center, Vec3 dir, float len, float thick, float shift, float skew, float rough, float s0, float s1, int seed,
            boolean star) implements CustomPacketPayload {
        public static final Type<SukunaBar> TYPE = payloadType("sukuna_bar");
        public static final StreamCodec<ByteBuf, SukunaBar> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            VEC3.encode(buf, p.center());
            VEC3.encode(buf, p.dir());
            ByteBufCodecs.FLOAT.encode(buf, p.len());
            ByteBufCodecs.FLOAT.encode(buf, p.thick());
            ByteBufCodecs.FLOAT.encode(buf, p.shift());
            ByteBufCodecs.FLOAT.encode(buf, p.skew());
            ByteBufCodecs.FLOAT.encode(buf, p.rough());
            ByteBufCodecs.FLOAT.encode(buf, p.s0());
            ByteBufCodecs.FLOAT.encode(buf, p.s1());
            ByteBufCodecs.VAR_INT.encode(buf, p.seed());
            ByteBufCodecs.BOOL.encode(buf, p.star());
        }, buf -> new SukunaBar(VEC3.decode(buf), VEC3.decode(buf), ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf),
                ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf),
                ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.BOOL.decode(buf)));

        @Override
        public Type<SukunaBar> type() {
            return TYPE;
        }
    }

    // Server -> client: the crouched World Cutting Slash, a grid of lines size blocks a side flying from origin (above
    // blocks over the ground) along dir, its up along up, speed blocks a tick, reach blocks.
    public record SukunaWaffle(Vec3 origin, Vec3 dir, Vec3 up, float size, float above, float speed, float reach, int seed)
            implements CustomPacketPayload {
        public static final Type<SukunaWaffle> TYPE = payloadType("sukuna_waffle");
        public static final StreamCodec<ByteBuf, SukunaWaffle> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            VEC3.encode(buf, p.origin());
            VEC3.encode(buf, p.dir());
            VEC3.encode(buf, p.up());
            ByteBufCodecs.FLOAT.encode(buf, p.size());
            ByteBufCodecs.FLOAT.encode(buf, p.above());
            ByteBufCodecs.FLOAT.encode(buf, p.speed());
            ByteBufCodecs.FLOAT.encode(buf, p.reach());
            ByteBufCodecs.VAR_INT.encode(buf, p.seed());
        }, buf -> new SukunaWaffle(VEC3.decode(buf), VEC3.decode(buf), VEC3.decode(buf), ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf),
                ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.FLOAT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf)));

        @Override
        public Type<SukunaWaffle> type() {
            return TYPE;
        }
    }

    // Server -> client: one of Sukuna's cuts went into someone at pos (a four-point star size blocks wide in the simple look).
    // golpe: 0 one of a burst, 1 a cut, 2 a big one, 3 the World Cutting Slash.
    public record SukunaStar(Vec3 pos, float size, int seed, int golpe) implements CustomPacketPayload {
        public static final Type<SukunaStar> TYPE = payloadType("sukuna_star");
        public static final StreamCodec<ByteBuf, SukunaStar> STREAM_CODEC = StreamCodec.composite(
                VEC3, SukunaStar::pos,
                ByteBufCodecs.FLOAT, SukunaStar::size,
                ByteBufCodecs.VAR_INT, SukunaStar::seed,
                ByteBufCodecs.VAR_INT, SukunaStar::golpe,
                SukunaStar::new);

        @Override
        public Type<SukunaStar> type() {
            return TYPE;
        }
    }

    // Server -> client, to Sukuna's own player only: how far his chant is (Desmantelar.sente; the blade in his hand is
    // client/fx/ult/Tinta.canto). 0 to 2 a word, 3 the gesture, 4 ready, 5 let go standing, 6 crouched, 7 broken.
    public record SukunaCanto(int etapa) implements CustomPacketPayload {
        public static final Type<SukunaCanto> TYPE = payloadType("sukuna_canto");
        public static final StreamCodec<ByteBuf, SukunaCanto> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SukunaCanto::etapa,
                SukunaCanto::new);

        @Override
        public Type<SukunaCanto> type() {
            return TYPE;
        }
    }

    // Server -> client: Sukuna's Clivar (power/powers/sukuna/Clivar, drawn by client/fx/ClivarRenderer). entity: the
    // target (the caster for TRAIL). a and b by kind: MEASURE a = the wall's face centre, b = its normal (zero: no wall),
    // ticks = how long the lines measure; SNAP/SNAP_LETHAL b = the way he throws; PIN a = where the body hits the wall,
    // b = its normal; WALL_BREAK a, b = the wall as in MEASURE; TRAIL ticks = the sprint's length; CANCEL ends it.
    public record SukunaClivar(int entity, int kind, int ticks, Vec3 a, Vec3 b, int seed) implements CustomPacketPayload {
        public static final int MEASURE = 0, SNAP = 1, SNAP_LETHAL = 2, WALL_BREAK = 3, TRAIL = 4, PIN = 5, CANCEL = 6;
        public static final Type<SukunaClivar> TYPE = payloadType("sukuna_clivar");
        public static final StreamCodec<ByteBuf, SukunaClivar> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SukunaClivar::entity,
                ByteBufCodecs.VAR_INT, SukunaClivar::kind,
                ByteBufCodecs.VAR_INT, SukunaClivar::ticks,
                VEC3, SukunaClivar::a,
                VEC3, SukunaClivar::b,
                ByteBufCodecs.VAR_INT, SukunaClivar::seed,
                SukunaClivar::new);

        @Override
        public Type<SukunaClivar> type() {
            return TYPE;
        }
    }

    // Server -> client: Sukuna's B, the cravada (power/powers/sukuna/Cravada, drawn by client/fx/CravadaRenderer). entity:
    // the caster. b = his forward (flat). a by kind: RUN = where the sprint starts (ticks = its length); HIT = the target's
    // chest at the uppercut (ticks = the target's entity id: the speed lines follow it; the timings are BTrack's);
    // RELEASE = the chest when he throws it down (ticks = the fall); IMPACT = where the body hits the ground; LAND = the
    // body under his feet (the web grows from here); BURST = the ground that blows up (ticks = 1 when the blocks really
    // break, gamerule soulsBlockDestruction); TRACK = where BTrack's frame sits (the flight starts; ticks = the target's
    // entity id); CANCEL ends it.
    public record SukunaCravada(int entity, int kind, int ticks, Vec3 a, Vec3 b, int seed) implements CustomPacketPayload {
        public static final int RUN = 0, HIT = 1, RELEASE = 2, IMPACT = 3, LAND = 4, BURST = 5, CANCEL = 6, TRACK = 7;
        public static final Type<SukunaCravada> TYPE = payloadType("sukuna_cravada");
        public static final StreamCodec<ByteBuf, SukunaCravada> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SukunaCravada::entity,
                ByteBufCodecs.VAR_INT, SukunaCravada::kind,
                ByteBufCodecs.VAR_INT, SukunaCravada::ticks,
                VEC3, SukunaCravada::a,
                VEC3, SukunaCravada::b,
                ByteBufCodecs.VAR_INT, SukunaCravada::seed,
                SukunaCravada::new);

        @Override
        public Type<SukunaCravada> type() {
            return TYPE;
        }
    }

    // Server -> client: Sukuna's Modelo bar (power/powers/sukuna/ModelBar, drawn by client/ModelBarHud), 0..1.
    public record SukunaModel(float value) implements CustomPacketPayload {
        public static final Type<SukunaModel> TYPE = payloadType("sukuna_model");
        public static final StreamCodec<ByteBuf, SukunaModel> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, SukunaModel::value,
                SukunaModel::new);

        @Override
        public Type<SukunaModel> type() {
            return TYPE;
        }
    }

    // Server -> client: the neck grab's cutscene for the two fighters. The camera cuts in now; the slam lands at impactTick.
    public record GrabCutscene(int casterId, int targetId, boolean awakened, int impactTick, Vec3 origin, Vec3 forward) implements CustomPacketPayload {
        public static final Type<GrabCutscene> TYPE = payloadType("grab_cutscene");
        public static final StreamCodec<ByteBuf, GrabCutscene> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, GrabCutscene::casterId,
                ByteBufCodecs.VAR_INT, GrabCutscene::targetId,
                ByteBufCodecs.BOOL, GrabCutscene::awakened,
                ByteBufCodecs.VAR_INT, GrabCutscene::impactTick,
                VEC3, GrabCutscene::origin,
                VEC3, GrabCutscene::forward,
                GrabCutscene::new);

        @Override
        public Type<GrabCutscene> type() {
            return TYPE;
        }
    }

    // Server -> client: the Destruction Bop's cutscene for the two fighters; endTick is when the camera starts going back.
    // The spots of the move go along (where the target stood, from Bills to it, the top of the flight, where it lands): on
    // the client the two are still gliding to where the server put them, and measured there the shots came out turned.
    public record BopCutscene(int casterId, int targetId, boolean awakened, int endTick, Vec3 origin, Vec3 forward, Vec3 high,
            Vec3 ground) implements CustomPacketPayload {
        public static final Type<BopCutscene> TYPE = payloadType("bop_cutscene");
        public static final StreamCodec<ByteBuf, BopCutscene> STREAM_CODEC = StreamCodec.of(
                (buf, b) -> {
                    ByteBufCodecs.VAR_INT.encode(buf, b.casterId());
                    ByteBufCodecs.VAR_INT.encode(buf, b.targetId());
                    ByteBufCodecs.BOOL.encode(buf, b.awakened());
                    ByteBufCodecs.VAR_INT.encode(buf, b.endTick());
                    VEC3.encode(buf, b.origin());
                    VEC3.encode(buf, b.forward());
                    VEC3.encode(buf, b.high());
                    VEC3.encode(buf, b.ground());
                },
                buf -> new BopCutscene(ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf),
                        ByteBufCodecs.BOOL.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), VEC3.decode(buf), VEC3.decode(buf),
                        VEC3.decode(buf), VEC3.decode(buf)));

        @Override
        public Type<BopCutscene> type() {
            return TYPE;
        }
    }

    // Server -> client: don't draw this entity for ticks (an invisible dash); 0 shows it again.
    public record HideEntity(int entityId, int ticks) implements CustomPacketPayload {
        public static final Type<HideEntity> TYPE = payloadType("hide_entity");
        public static final StreamCodec<ByteBuf, HideEntity> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, HideEntity::entityId,
                ByteBufCodecs.VAR_INT, HideEntity::ticks,
                HideEntity::new);

        @Override
        public Type<HideEntity> type() {
            return TYPE;
        }
    }

    // Server -> client: this entity was killed by fire (Katon, Meteoro): it turns to ash instead of the normal death.
    public record AshDeath(int entityId) implements CustomPacketPayload {
        public static final Type<AshDeath> TYPE = payloadType("ash_death");
        public static final StreamCodec<ByteBuf, AshDeath> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, AshDeath::entityId, AshDeath::new);

        @Override
        public Type<AshDeath> type() {
            return TYPE;
        }
    }

    // Server -> client: a boss killed by a player gives up its soul (boss/SoulCeremony): it leaves the body slowly, takes
    // the shape of the soul item's icon and falls to the ground as the item. full: the whole ceremony (first time this
    // killer steals that soul) or the short one. killerId: whose HUD hides while it plays.
    // Server -> client: the Colônia's barriers near the player, {cx, cz, cityY, half} each (ColoniaDomeSync).
    public record ColoniaDomes(int[] flat) implements CustomPacketPayload {
        public static final Type<ColoniaDomes> TYPE = payloadType("colonia_domes");
        public static final StreamCodec<ByteBuf, ColoniaDomes> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    ByteBufCodecs.VAR_INT.encode(buf, p.flat().length);
                    for (int v : p.flat()) {
                        ByteBufCodecs.VAR_INT.encode(buf, v);
                    }
                },
                buf -> {
                    int n = Math.min(ByteBufCodecs.VAR_INT.decode(buf), 4 * 64);
                    int[] f = new int[n];
                    for (int i = 0; i < n; i++) {
                        f[i] = ByteBufCodecs.VAR_INT.decode(buf);
                    }
                    return new ColoniaDomes(f);
                });

        @Override
        public Type<ColoniaDomes> type() {
            return TYPE;
        }
    }

    public record SoulCeremony(int entityId, int killerId, String power, int color, boolean full) implements CustomPacketPayload {
        public static final Type<SoulCeremony> TYPE = payloadType("soul_ceremony");
        public static final StreamCodec<ByteBuf, SoulCeremony> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SoulCeremony::entityId,
                ByteBufCodecs.VAR_INT, SoulCeremony::killerId,
                ByteBufCodecs.STRING_UTF8, SoulCeremony::power,
                ByteBufCodecs.INT, SoulCeremony::color,
                ByteBufCodecs.BOOL, SoulCeremony::full,
                SoulCeremony::new);

        @Override
        public Type<SoulCeremony> type() {
            return TYPE;
        }
    }

    // Server -> client: where that ceremony's soul takes shape and is born (the body's feet once it lies still, made safe
    // by the server). Until then the light follows the body wherever the blow threw it.
    public record SoulCeremonyAnchor(int entityId, double x, double y, double z) implements CustomPacketPayload {
        public static final Type<SoulCeremonyAnchor> TYPE = payloadType("soul_ceremony_anchor");
        public static final StreamCodec<ByteBuf, SoulCeremonyAnchor> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SoulCeremonyAnchor::entityId,
                ByteBufCodecs.DOUBLE, SoulCeremonyAnchor::x,
                ByteBufCodecs.DOUBLE, SoulCeremonyAnchor::y,
                ByteBufCodecs.DOUBLE, SoulCeremonyAnchor::z,
                SoulCeremonyAnchor::new);

        @Override
        public Type<SoulCeremonyAnchor> type() {
            return TYPE;
        }
    }

    // Server -> client: the soul of that ceremony became this item on the ground: it keeps a glow and a beam of light
    // until someone picks it up.
    public record SoulCeremonyDrop(int entityId, int itemId) implements CustomPacketPayload {
        public static final Type<SoulCeremonyDrop> TYPE = payloadType("soul_ceremony_drop");
        public static final StreamCodec<ByteBuf, SoulCeremonyDrop> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SoulCeremonyDrop::entityId,
                ByteBufCodecs.VAR_INT, SoulCeremonyDrop::itemId,
                SoulCeremonyDrop::new);

        @Override
        public Type<SoulCeremonyDrop> type() {
            return TYPE;
        }
    }

    // Server -> client: Bills' Hakai cutscene for him and his target (the shots and timing come from bills.hakai.json).
    public record HakaiCutscene(int casterId, int targetId, boolean awakened) implements CustomPacketPayload {
        public static final Type<HakaiCutscene> TYPE = payloadType("hakai_cutscene");
        public static final StreamCodec<ByteBuf, HakaiCutscene> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, HakaiCutscene::casterId,
                ByteBufCodecs.VAR_INT, HakaiCutscene::targetId,
                ByteBufCodecs.BOOL, HakaiCutscene::awakened,
                HakaiCutscene::new);

        @Override
        public Type<HakaiCutscene> type() {
            return TYPE;
        }
    }

    // Server -> client: this entity is being erased by the Hakai: it lights up and falls apart into purple sparks.
    public record HakaiDeath(int entityId, boolean awakened) implements CustomPacketPayload {
        public static final Type<HakaiDeath> TYPE = payloadType("hakai_death");
        public static final StreamCodec<ByteBuf, HakaiDeath> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, HakaiDeath::entityId,
                ByteBufCodecs.BOOL, HakaiDeath::awakened,
                HakaiDeath::new);

        @Override
        public Type<HakaiDeath> type() {
            return TYPE;
        }
    }

    // Server -> client: Bills' trip to outer space with his target (Esfera da Destruição Planetária, Shift + C), for the
    // two of them; timing from bills.esfera.json.
    public record EsferaCutscene(int casterId, int targetId, boolean awakened) implements CustomPacketPayload {
        public static final Type<EsferaCutscene> TYPE = payloadType("esfera_cutscene");
        public static final StreamCodec<ByteBuf, EsferaCutscene> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, EsferaCutscene::casterId,
                ByteBufCodecs.VAR_INT, EsferaCutscene::targetId,
                ByteBufCodecs.BOOL, EsferaCutscene::awakened,
                EsferaCutscene::new);

        @Override
        public Type<EsferaCutscene> type() {
            return TYPE;
        }
    }

    // Server -> client: the sphere of destruction comes down from the sky on top of the target (Esfera da Destruição
    // Planetária, client/fx/EsferaRenderer.ride).
    // ticks: the longest the fall can last (the server's own limit); 0 = it landed (or the target is gone): the sun goes
    // away right now. Stark 2026-12-04: the client used to time it from queda.altura alone, so a shorter fall (in a
    // challenge arena, under its ceiling) left the sun riding the target for seconds after the blast.
    public record EsferaFall(int targetId, Vec3 start, Vec3 lastHead, boolean awakened, int ticks) implements CustomPacketPayload {
        public static final Type<EsferaFall> TYPE = payloadType("esfera_fall");
        public static final StreamCodec<ByteBuf, EsferaFall> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, EsferaFall::targetId,
                VEC3, EsferaFall::start,
                VEC3, EsferaFall::lastHead,
                ByteBufCodecs.BOOL, EsferaFall::awakened,
                ByteBufCodecs.VAR_INT, EsferaFall::ticks,
                EsferaFall::new);

        @Override
        public Type<EsferaFall> type() {
            return TYPE;
        }
    }

    // Server -> client: Gojo's domain (Vazio Infinito). mode 0: it started around center; 1: it is cracking open early
    // because he fell; 2: other (an entity id) was killed inside it, the screen goes to red and white ink.
    // See client/fx/DomainScene.
    public record GojoDomain(int casterId, Vec3 center, boolean awakened, int mode, int other) implements CustomPacketPayload {
        public static final Type<GojoDomain> TYPE = payloadType("gojo_domain");
        public static final StreamCodec<ByteBuf, GojoDomain> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, GojoDomain::casterId,
                VEC3, GojoDomain::center,
                ByteBufCodecs.BOOL, GojoDomain::awakened,
                ByteBufCodecs.VAR_INT, GojoDomain::mode,
                ByteBufCodecs.VAR_INT, GojoDomain::other,
                GojoDomain::new);

        @Override
        public Type<GojoDomain> type() {
            return TYPE;
        }
    }

    // Server -> client: Sukuna's Santuário Malevolente (power/powers/sukuna/ShrineDomain, modes M_*). a: where he faces x10
    // (or 0), b: the target's id (or -1), part: this player is in it (sees the cutscene). See client/fx/SukunaDomainScene.
    public record SukunaDomain(int casterId, Vec3 center, int mode, int a, int b, boolean part) implements CustomPacketPayload {
        public static final Type<SukunaDomain> TYPE = payloadType("sukuna_domain");
        public static final StreamCodec<ByteBuf, SukunaDomain> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SukunaDomain::casterId,
                VEC3, SukunaDomain::center,
                ByteBufCodecs.VAR_INT, SukunaDomain::mode,
                ByteBufCodecs.VAR_INT, SukunaDomain::a,
                ByteBufCodecs.VAR_INT, SukunaDomain::b,
                ByteBufCodecs.BOOL, SukunaDomain::part,
                SukunaDomain::new);

        @Override
        public Type<SukunaDomain> type() {
            return TYPE;
        }
    }

    // Server -> client: Sukuna's open Domain (power/powers/sukuna/ShrineOpen, modes M_*), opened at center facing yaw10 / 10,
    // age ticks ago (M_CLOSE: closing for age ticks). See client/fx/ult/AtoAberta.
    public record SukunaOpen(int casterId, Vec3 center, int mode, int yaw10, int age) implements CustomPacketPayload {
        public static final Type<SukunaOpen> TYPE = payloadType("sukuna_open");
        public static final StreamCodec<ByteBuf, SukunaOpen> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SukunaOpen::casterId,
                VEC3, SukunaOpen::center,
                ByteBufCodecs.VAR_INT, SukunaOpen::mode,
                ByteBufCodecs.VAR_INT, SukunaOpen::yaw10,
                ByteBufCodecs.VAR_INT, SukunaOpen::age,
                SukunaOpen::new);

        @Override
        public Type<SukunaOpen> type() {
            return TYPE;
        }
    }

    // Server -> client: one piece of what the first cut of the open Domain slices off (ShrineSlices): its blocks (bits of
    // the box at min) and how it slides (move). parent: the piece that carries it, or -1.
    public record SukunaSlice(int casterId, int index, int parent, net.minecraft.core.BlockPos min, int sx, int sy, int sz, byte[] bits, float[] move)
            implements CustomPacketPayload {
        public static final Type<SukunaSlice> TYPE = payloadType("sukuna_slice");
        public static final StreamCodec<net.minecraft.network.FriendlyByteBuf, SukunaSlice> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.casterId);
            buf.writeVarInt(p.index);
            buf.writeVarInt(p.parent + 1);
            buf.writeBlockPos(p.min);
            buf.writeVarInt(p.sx);
            buf.writeVarInt(p.sy);
            buf.writeVarInt(p.sz);
            buf.writeByteArray(p.bits);
            buf.writeVarInt(p.move.length);
            for (float v : p.move) {
                buf.writeFloat(v);
            }
        }, buf -> {
            int caster = buf.readVarInt(), index = buf.readVarInt(), parent = buf.readVarInt() - 1;
            net.minecraft.core.BlockPos min = buf.readBlockPos();
            int sx = buf.readVarInt(), sy = buf.readVarInt(), sz = buf.readVarInt();
            byte[] bits = buf.readByteArray();
            float[] move = new float[Math.min(32, buf.readVarInt())];
            for (int i = 0; i < move.length; i++) {
                move[i] = buf.readFloat();
            }
            return new SukunaSlice(caster, index, parent, min, sx, sy, sz, bits, move);
        });

        @Override
        public Type<SukunaSlice> type() {
            return TYPE;
        }
    }

    // Server -> client: the Duelo de Expansões between a Gojo and a Sukuna (power/powers/duel/DomainDuel, modes M_*; a, b
    // and c depend on the mode). See client/fx/DuelScene.
    public record ExpansionDuel(int gojoId, int sukunaId, int mode, int a, int b, int c) implements CustomPacketPayload {
        public static final Type<ExpansionDuel> TYPE = payloadType("expansion_duel");
        public static final StreamCodec<ByteBuf, ExpansionDuel> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, ExpansionDuel::gojoId,
                ByteBufCodecs.VAR_INT, ExpansionDuel::sukunaId,
                ByteBufCodecs.VAR_INT, ExpansionDuel::mode,
                ByteBufCodecs.VAR_INT, ExpansionDuel::a,
                ByteBufCodecs.VAR_INT, ExpansionDuel::b,
                ByteBufCodecs.VAR_INT, ExpansionDuel::c,
                ExpansionDuel::new);

        @Override
        public Type<ExpansionDuel> type() {
            return TYPE;
        }
    }

    // Client -> server: one move of the player's in the Duelo de Expansões minigame, measured on their client: index (the
    // key, beat or round) and value (its points).
    // Client -> server: what the player driving a body with the Ino's Shintenshin presses this tick.
    public record InoPilotInput(float forward, float strafe, boolean jump, float yaw, float pitch, int attacks) implements CustomPacketPayload {
        public static final Type<InoPilotInput> TYPE = payloadType("ino_pilot_input");
        public static final StreamCodec<ByteBuf, InoPilotInput> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, InoPilotInput::forward,
                ByteBufCodecs.FLOAT, InoPilotInput::strafe,
                ByteBufCodecs.BOOL, InoPilotInput::jump,
                ByteBufCodecs.FLOAT, InoPilotInput::yaw,
                ByteBufCodecs.FLOAT, InoPilotInput::pitch,
                ByteBufCodecs.VAR_INT, InoPilotInput::attacks,
                InoPilotInput::new);

        @Override
        public Type<InoPilotInput> type() {
            return TYPE;
        }
    }

    public record ExpansionDuelInput(int index, int value) implements CustomPacketPayload {
        public static final Type<ExpansionDuelInput> TYPE = payloadType("expansion_duel_input");
        public static final StreamCodec<ByteBuf, ExpansionDuelInput> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, ExpansionDuelInput::index,
                ByteBufCodecs.VAR_INT, ExpansionDuelInput::value,
                ExpansionDuelInput::new);

        @Override
        public Type<ExpansionDuelInput> type() {
            return TYPE;
        }
    }

    // Server -> client: an attack in flight was erased (Bills' hakaizinho): stop drawing what skill had around pos.
    public record EraseAttack(String skill, Vec3 pos, float radius) implements CustomPacketPayload {
        public static final Type<EraseAttack> TYPE = payloadType("erase_attack");
        public static final StreamCodec<ByteBuf, EraseAttack> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, EraseAttack::skill,
                VEC3, EraseAttack::pos,
                ByteBufCodecs.FLOAT, EraseAttack::radius,
                EraseAttack::new);

        @Override
        public Type<EraseAttack> type() {
            return TYPE;
        }
    }

    // Server -> client: Bills' hakai ball, every tick while it lives. mode 0 chasing, 1 with targetId trapped inside, 2
    // gone (it blew up, or the chase ran out).
    public record HakaiBall(int id, int mode, Vec3 pos, int targetId, float radius, boolean awakened) implements CustomPacketPayload {
        public static final Type<HakaiBall> TYPE = payloadType("hakai_ball");
        public static final StreamCodec<ByteBuf, HakaiBall> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, HakaiBall::id,
                ByteBufCodecs.VAR_INT, HakaiBall::mode,
                VEC3, HakaiBall::pos,
                ByteBufCodecs.VAR_INT, HakaiBall::targetId,
                ByteBufCodecs.FLOAT, HakaiBall::radius,
                ByteBufCodecs.BOOL, HakaiBall::awakened,
                HakaiBall::new);

        @Override
        public Type<HakaiBall> type() {
            return TYPE;
        }
    }

    // Server -> client: a ball of Bills' Destruction Energy (power/powers/bills/DestructionEnergy), sent every tick it
    // exists. mode 0 = there at pos, 2 = gone. grow: 0 to 1 while it forms (the rings open one after another); small: one
    // of the many balls of the Shift + Z, drawn lighter.
    // Server -> client: the look of a hand-to-hand move (combat/PunchFx; kinds there, sent as kind | rgb << 4), drawn by
    // client/fx/PunchFxRenderer. entityId: who it follows (-1: stays at pos).
    public record PunchFx(int kind, int entityId, Vec3 pos, Vec3 dir, float a, float b) implements CustomPacketPayload {
        public static final Type<PunchFx> TYPE = payloadType("punch_fx");
        public static final StreamCodec<ByteBuf, PunchFx> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, PunchFx::kind,
                ByteBufCodecs.VAR_INT, PunchFx::entityId,
                VEC3, PunchFx::pos,
                VEC3, PunchFx::dir,
                ByteBufCodecs.FLOAT, PunchFx::a,
                ByteBufCodecs.FLOAT, PunchFx::b,
                PunchFx::new);

        @Override
        public Type<PunchFx> type() {
            return TYPE;
        }
    }

    // Server -> client: one of the sword moves' effects (client/fx/SwordFx; kinds there, sent as kind | rgb << 4).
    public record SwordFx(int kind, int entityId, Vec3 pos, Vec3 dir, float a, float b) implements CustomPacketPayload {
        public static final Type<SwordFx> TYPE = payloadType("sword_fx");
        public static final StreamCodec<ByteBuf, SwordFx> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SwordFx::kind,
                ByteBufCodecs.VAR_INT, SwordFx::entityId,
                VEC3, SwordFx::pos,
                VEC3, SwordFx::dir,
                ByteBufCodecs.FLOAT, SwordFx::a,
                ByteBufCodecs.FLOAT, SwordFx::b,
                SwordFx::new);

        @Override
        public Type<SwordFx> type() {
            return TYPE;
        }
    }

    // Server -> client: one of Aizen's other effects (client/fx/AizenFx; kinds there): the Reiatsu around entityId, the
    // Hogyoku evolution on entityId, a cut in space at pos along dir, or Kyoka Suigetsu's clone cracking and breaking.
    public record AizenFx(int kind, int entityId, Vec3 pos, Vec3 dir, float a, float b) implements CustomPacketPayload {
        public static final Type<AizenFx> TYPE = payloadType("aizen_fx");
        public static final StreamCodec<ByteBuf, AizenFx> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, AizenFx::kind,
                ByteBufCodecs.VAR_INT, AizenFx::entityId,
                VEC3, AizenFx::pos,
                VEC3, AizenFx::dir,
                ByteBufCodecs.FLOAT, AizenFx::a,
                ByteBufCodecs.FLOAT, AizenFx::b,
                AizenFx::new);

        @Override
        public Type<AizenFx> type() {
            return TYPE;
        }
    }

    // Server -> client: one message of Gilgamesh's kit (power/powers/gilgamesh/GgNet has the kinds, client/fx/gg/GgFx draws
    // them). A list of numbers because one message carries many things at once: the 90 weapons of the Rain in one packet.
    public record GgMsg(int kind, int id, Vec3 pos, float[] f) implements CustomPacketPayload {
        public static final Type<GgMsg> TYPE = payloadType("gg_msg");
        private static final int MOST = 4096;
        public static final StreamCodec<ByteBuf, GgMsg> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            ByteBufCodecs.VAR_INT.encode(buf, p.kind());
            ByteBufCodecs.VAR_INT.encode(buf, p.id());
            VEC3.encode(buf, p.pos());
            ByteBufCodecs.VAR_INT.encode(buf, p.f().length);
            for (float v : p.f()) {
                buf.writeFloat(v);
            }
        }, buf -> {
            int kind = ByteBufCodecs.VAR_INT.decode(buf);
            int id = ByteBufCodecs.VAR_INT.decode(buf);
            Vec3 pos = VEC3.decode(buf);
            int n = ByteBufCodecs.VAR_INT.decode(buf);
            if (n < 0 || n > MOST) {
                throw new io.netty.handler.codec.DecoderException("GgMsg of " + n + " numbers");
            }
            float[] f = new float[n];
            for (int i = 0; i < n; i++) {
                f[i] = buf.readFloat();
            }
            return new GgMsg(kind, id, pos, f);
        });

        @Override
        public Type<GgMsg> type() {
            return TYPE;
        }
    }

    // Server -> client: one message of Jinwoo's kit (power/powers/jinwoo/JwNet has the kinds, client/fx/jw/JwFx draws them).
    public record JwMsg(int kind, int id, Vec3 pos, float[] f) implements CustomPacketPayload {
        public static final Type<JwMsg> TYPE = payloadType("jw_msg");
        private static final int MOST = 4096;
        public static final StreamCodec<ByteBuf, JwMsg> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            ByteBufCodecs.VAR_INT.encode(buf, p.kind());
            ByteBufCodecs.VAR_INT.encode(buf, p.id());
            VEC3.encode(buf, p.pos());
            ByteBufCodecs.VAR_INT.encode(buf, p.f().length);
            for (float v : p.f()) {
                buf.writeFloat(v);
            }
        }, buf -> {
            int kind = ByteBufCodecs.VAR_INT.decode(buf);
            int id = ByteBufCodecs.VAR_INT.decode(buf);
            Vec3 pos = VEC3.decode(buf);
            int n = ByteBufCodecs.VAR_INT.decode(buf);
            if (n < 0 || n > MOST) {
                throw new io.netty.handler.codec.DecoderException("JwMsg of " + n + " numbers");
            }
            float[] f = new float[n];
            for (int i = 0; i < n; i++) {
                f[i] = buf.readFloat();
            }
            return new JwMsg(kind, id, pos, f);
        });

        @Override
        public Type<JwMsg> type() {
            return TYPE;
        }
    }

    // Server -> client: what is in his Arsenal (power/powers/jinwoo/Arsenal); open: the B was pressed.
    public record JwArsenal(net.minecraft.nbt.CompoundTag data, boolean open) implements CustomPacketPayload {
        public static final Type<JwArsenal> TYPE = payloadType("jw_arsenal");
        public static final StreamCodec<ByteBuf, JwArsenal> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.TRUSTED_COMPOUND_TAG, JwArsenal::data, ByteBufCodecs.BOOL, JwArsenal::open,
                JwArsenal::new);

        @Override
        public Type<JwArsenal> type() {
            return TYPE;
        }
    }

    // Client -> server: Jinwoo's hand scrolled, his Arsenal's orders (power/powers/jinwoo/JwNet has the kinds).
    public record JwAsk(int kind, float[] f, String text) implements CustomPacketPayload {
        public static final Type<JwAsk> TYPE = payloadType("jw_ask");
        public static final StreamCodec<ByteBuf, JwAsk> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            ByteBufCodecs.VAR_INT.encode(buf, p.kind());
            ByteBufCodecs.VAR_INT.encode(buf, p.f().length);
            for (float v : p.f()) {
                buf.writeFloat(v);
            }
            ByteBufCodecs.stringUtf8(64).encode(buf, p.text());
        }, buf -> {
            int kind = ByteBufCodecs.VAR_INT.decode(buf), n = ByteBufCodecs.VAR_INT.decode(buf);
            if (n < 0 || n > 256) {
                throw new io.netty.handler.codec.DecoderException("JwAsk of " + n + " numbers");
            }
            float[] f = new float[n];
            for (int i = 0; i < n; i++) {
                f[i] = buf.readFloat();
            }
            return new JwAsk(kind, f, ByteBufCodecs.stringUtf8(64).decode(buf));
        });

        @Override
        public Type<JwAsk> type() {
            return TYPE;
        }
    }

    // Server -> client: one effect of the SubAlmas (power/powers/sub/SubNet has the kinds; client/fx/SubFx draws them).
    // id: the caster, the target or a projectile, depending on the kind; a, b, c: the kind's own numbers.
    public record SubFx(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) implements CustomPacketPayload {
        public static final Type<SubFx> TYPE = payloadType("sub_fx");
        // Seven fields: one more than StreamCodec.composite takes, so written out by hand.
        public static final StreamCodec<ByteBuf, SubFx> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            ByteBufCodecs.VAR_INT.encode(buf, p.kind());
            ByteBufCodecs.VAR_INT.encode(buf, p.id());
            VEC3.encode(buf, p.pos());
            VEC3.encode(buf, p.dir());
            buf.writeFloat(p.a());
            buf.writeFloat(p.b());
            buf.writeFloat(p.c());
        }, buf -> new SubFx(ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), VEC3.decode(buf), VEC3.decode(buf),
                buf.readFloat(), buf.readFloat(), buf.readFloat()));

        @Override
        public Type<SubFx> type() {
            return TYPE;
        }
    }

    // Server -> client: Makima opens one of her screens (power/powers/makima). kind 0 the puppet wheel (entries = the
    // stored mobs' "name|type", then the puppets out as "@id|kind|order|type|name"), 1 the Ritual's sheet (count = her puppets out, entries = "name|origin" of everyone she has
    // seen).
    public record MkOpen(int kind, int count, List<String> entries) implements CustomPacketPayload {
        public static final Type<MkOpen> TYPE = payloadType("mk_open");
        public static final StreamCodec<ByteBuf, MkOpen> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, MkOpen::kind, ByteBufCodecs.VAR_INT, MkOpen::count,
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), MkOpen::entries, MkOpen::new);

        @Override
        public Type<MkOpen> type() {
            return TYPE;
        }
    }

    // Client -> server: the puppet picked on Makima's wheel (-1 none).
    public record MkPick(int index) implements CustomPacketPayload {
        public static final Type<MkPick> TYPE = payloadType("mk_pick");
        public static final StreamCodec<ByteBuf, MkPick> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, MkPick::index, MkPick::new);

        @Override
        public Type<MkPick> type() {
            return TYPE;
        }
    }

    // Client -> server: an order given on Makima's wheel to a puppet that is out (entity id), or to all of them
    // (Puppets.order: 0 back, 1 attack her target, 2 follow, 3 stay, 4 free, 5 let go, 6 all back, 7 all attack).
    public record MkOrder(int action, int entity) implements CustomPacketPayload {
        public static final Type<MkOrder> TYPE = payloadType("mk_order");
        public static final StreamCodec<ByteBuf, MkOrder> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, MkOrder::action, ByteBufCodecs.VAR_INT, MkOrder::entity, MkOrder::new);

        @Override
        public Type<MkOrder> type() {
            return TYPE;
        }
    }

    // Client -> server: the names Makima wrote on the Ritual's sheet, one per line (empty: the sheet was closed).
    public record MkNames(List<String> names) implements CustomPacketPayload {
        public static final Type<MkNames> TYPE = payloadType("mk_names");
        public static final StreamCodec<ByteBuf, MkNames> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), MkNames::names, MkNames::new);

        @Override
        public Type<MkNames> type() {
            return TYPE;
        }
    }

    // Server -> client: Aizen's Black Box (power/powers/aizen/BlackBox). mode 0 held (every tick), 1 shut (once), 2 gone.
    // base: the bottom middle of the box; size: x = half its width, y = its height, z = the charge (0 to 1).
    public record BlackBox(int id, int mode, Vec3 base, Vec3 size, boolean awakened) implements CustomPacketPayload {
        public static final Type<BlackBox> TYPE = payloadType("black_box");
        public static final StreamCodec<ByteBuf, BlackBox> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, BlackBox::id,
                ByteBufCodecs.VAR_INT, BlackBox::mode,
                VEC3, BlackBox::base,
                VEC3, BlackBox::size,
                ByteBufCodecs.BOOL, BlackBox::awakened,
                BlackBox::new);

        @Override
        public Type<BlackBox> type() {
            return TYPE;
        }
    }

    // Server -> client: Gojo's Blue (power/powers/gojo/Azul), every tick while it lives. mode 0 alive, 1 imploded (the
    // held one's end), 2 gone (the tap's end, or cut short). charge 0 to 1 (0 the tap); style: the shader's look (2 realism, 3 mix).
    public record Azul(int id, int mode, Vec3 pos, float radius, float charge, int style) implements CustomPacketPayload {
        public static final Type<Azul> TYPE = payloadType("azul");
        public static final StreamCodec<ByteBuf, Azul> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Azul::id,
                ByteBufCodecs.VAR_INT, Azul::mode,
                VEC3, Azul::pos,
                ByteBufCodecs.FLOAT, Azul::radius,
                ByteBufCodecs.FLOAT, Azul::charge,
                ByteBufCodecs.VAR_INT, Azul::style,
                Azul::new);

        @Override
        public Type<Azul> type() {
            return TYPE;
        }
    }

    // Server -> client: Gojo's Red (power/powers/gojo/Vermelho), every tick while it sits at owner's fingertip.
    // mode 0 alive, 1 fired (it bursts into the blast), 2 gone (cut short, it fades). charge 0 to 1. The client places it
    // on the owner's hand itself, so it never lags behind him.
    // flip: he hangs upside down (Shift + X).
    public record Vermelho(int id, int owner, int mode, float charge, boolean flip) implements CustomPacketPayload {
        public static final Type<Vermelho> TYPE = payloadType("vermelho");
        public static final StreamCodec<ByteBuf, Vermelho> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Vermelho::id,
                ByteBufCodecs.VAR_INT, Vermelho::owner,
                ByteBufCodecs.VAR_INT, Vermelho::mode,
                ByteBufCodecs.FLOAT, Vermelho::charge,
                ByteBufCodecs.BOOL, Vermelho::flip,
                Vermelho::new);

        @Override
        public Type<Vermelho> type() {
            return TYPE;
        }
    }

    // Server -> client: the Red fired, a wall of repulsion from `from` along dir for range blocks, radius wide, its front
    // moving speed blocks per tick. charge 0 to 1.
    public record VermelhoBlast(Vec3 from, Vec3 dir, float range, float radius, float speed, float charge) implements CustomPacketPayload {
        public static final Type<VermelhoBlast> TYPE = payloadType("vermelho_blast");
        public static final StreamCodec<ByteBuf, VermelhoBlast> STREAM_CODEC = StreamCodec.composite(
                VEC3, VermelhoBlast::from,
                VEC3, VermelhoBlast::dir,
                ByteBufCodecs.FLOAT, VermelhoBlast::range,
                ByteBufCodecs.FLOAT, VermelhoBlast::radius,
                ByteBufCodecs.FLOAT, VermelhoBlast::speed,
                ByteBufCodecs.FLOAT, VermelhoBlast::charge,
                VermelhoBlast::new);

        @Override
        public Type<VermelhoBlast> type() {
            return TYPE;
        }
    }

    // Server -> client: Gojo's Black Flash (power/powers/gojo/AzulFlash) at pos, the fist going along dir, charge 0 to 1.
    // kind 0 the slow motion (entity = Gojo, ticks = how long), 1 the punch (ticks = how
    // long the target stays on the fist), 2 the throw.
    public record BlackFlash(int kind, int entity, Vec3 pos, Vec3 dir, float charge, int ticks) implements CustomPacketPayload {
        public static final Type<BlackFlash> TYPE = payloadType("black_flash");
        public static final StreamCodec<ByteBuf, BlackFlash> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, BlackFlash::kind,
                ByteBufCodecs.VAR_INT, BlackFlash::entity,
                VEC3, BlackFlash::pos,
                VEC3, BlackFlash::dir,
                ByteBufCodecs.FLOAT, BlackFlash::charge,
                ByteBufCodecs.VAR_INT, BlackFlash::ticks,
                BlackFlash::new);

        @Override
        public Type<BlackFlash> type() {
            return TYPE;
        }
    }

    // Server -> client: Gojo's B (power/powers/gojo/Surra). kind: 0 the Blue in his palm, 1 it pulls the target, 2 the first
    // punch lands (nums = how far back it can be pushed, how much of the leap fits), 3 the kick (nums = z and y of the
    // flight every half tick), 4 cut, 5 the target got away. zero and frente: where the preview's stage stands.
    public record Surra(int kind, int caster, int target, Vec3 zero, Vec3 frente, List<Float> nums) implements CustomPacketPayload {
        public static final Type<Surra> TYPE = payloadType("surra");
        public static final StreamCodec<ByteBuf, Surra> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Surra::kind,
                ByteBufCodecs.VAR_INT, Surra::caster,
                ByteBufCodecs.VAR_INT, Surra::target,
                VEC3, Surra::zero,
                VEC3, Surra::frente,
                ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list(128)), Surra::nums,
                Surra::new);

        @Override
        public Type<Surra> type() {
            return TYPE;
        }
    }

    // Server -> client: a body out of its own control (client/LimpBody), for whoever sees it. phase: 0 pulled, 1 slow
    // motion, 2 stuck on the fist, 3 thrown (ticks = how long it lies stunned when it lands), 5 let go, 6 a jolt
    // (strength 0 to 1).
    public record Limp(int entity, int phase, int ticks, float strength) implements CustomPacketPayload {
        public static final int PULL = 0, SLOW = 1, FIT = 2, THROW = 3, OFF = 5, JOLT = 6;
        public static final Type<Limp> TYPE = payloadType("limp");
        public static final StreamCodec<ByteBuf, Limp> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Limp::entity,
                ByteBufCodecs.VAR_INT, Limp::phase,
                ByteBufCodecs.VAR_INT, Limp::ticks,
                ByteBufCodecs.FLOAT, Limp::strength,
                Limp::new);

        @Override
        public Type<Limp> type() {
            return TYPE;
        }
    }

    // Server -> client: Gojo's Expansão de 0,2 s (power/powers/gojo/VazioRelampago) opening at center: the void snaps
    // open on the screen and closes in an X (client/fx/VoidFlashScene).
    public record VoidFlash(int caster, Vec3 center) implements CustomPacketPayload {
        public static final Type<VoidFlash> TYPE = payloadType("void_flash");
        public static final StreamCodec<ByteBuf, VoidFlash> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, VoidFlash::caster,
                VEC3, VoidFlash::center,
                VoidFlash::new);

        @Override
        public Type<VoidFlash> type() {
            return TYPE;
        }
    }

    // Server -> client: Gojo's Purple (power/powers/gojo/Roxo), every tick while it forms and grows in front of owner's
    // chest. mode 0 alive, 2 gone (cut short, it fades). tick: ticks since he pressed C (the client runs the whole forming
    // timeline from it, placing the two spheres on his body itself so they never lag); charge 0 to 1: how much it grew
    // after forming.
    public record Roxo(int id, int owner, int mode, int tick, float charge) implements CustomPacketPayload {
        public static final Type<Roxo> TYPE = payloadType("roxo");
        public static final StreamCodec<ByteBuf, Roxo> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Roxo::id,
                ByteBufCodecs.VAR_INT, Roxo::owner,
                ByteBufCodecs.VAR_INT, Roxo::mode,
                ByteBufCodecs.VAR_INT, Roxo::tick,
                ByteBufCodecs.FLOAT, Roxo::charge,
                Roxo::new);

        @Override
        public Type<Roxo> type() {
            return TYPE;
        }
    }

    // Server -> client: the Purple launched (it replaces the held one with the same id). It flies from `from` along dir;
    // motion = (start speed, added each tick, top speed) in blocks per tick; size = (radius, range, charge).
    public record RoxoShot(int id, int owner, Vec3 from, Vec3 dir, Vec3 motion, Vec3 size) implements CustomPacketPayload {
        public static final Type<RoxoShot> TYPE = payloadType("roxo_shot");
        public static final StreamCodec<ByteBuf, RoxoShot> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, RoxoShot::id,
                ByteBufCodecs.VAR_INT, RoxoShot::owner,
                VEC3, RoxoShot::from,
                VEC3, RoxoShot::dir,
                VEC3, RoxoShot::motion,
                VEC3, RoxoShot::size,
                RoxoShot::new);

        @Override
        public Type<RoxoShot> type() {
            return TYPE;
        }
    }

    // Server -> client: the Unlimited Purple at center (a full Red into a parked full Blue). size = (the Purple's radius,
    // the blast's radius, the Blue's radius); timing = (implode, grow, wait) ticks; blast = its ticks.
    public record RoxoIrrestrito(Vec3 center, Vec3 size, Vec3 timing, int blast) implements CustomPacketPayload {
        public static final Type<RoxoIrrestrito> TYPE = payloadType("roxo_irrestrito");
        public static final StreamCodec<ByteBuf, RoxoIrrestrito> STREAM_CODEC = StreamCodec.composite(
                VEC3, RoxoIrrestrito::center,
                VEC3, RoxoIrrestrito::size,
                VEC3, RoxoIrrestrito::timing,
                ByteBufCodecs.VAR_INT, RoxoIrrestrito::blast,
                RoxoIrrestrito::new);

        @Override
        public Type<RoxoIrrestrito> type() {
            return TYPE;
        }
    }

    // Server -> client (the owner only), every tick while his held Blue is under his control: the mouse wheel steers it
    // (and the hotbar doesn't scroll). false when it no longer is.
    public record AzulControl(boolean on) implements CustomPacketPayload {
        public static final Type<AzulControl> TYPE = payloadType("azul_control");
        public static final StreamCodec<ByteBuf, AzulControl> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, AzulControl::on, AzulControl::new);

        @Override
        public Type<AzulControl> type() {
            return TYPE;
        }
    }

    // Client -> server: the mouse wheel turned while the Blue is under control (+ away, - closer).
    public record AzulScroll(int steps) implements CustomPacketPayload {
        public static final Type<AzulScroll> TYPE = payloadType("azul_scroll");
        public static final StreamCodec<ByteBuf, AzulScroll> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, AzulScroll::steps, AzulScroll::new);

        @Override
        public Type<AzulScroll> type() {
            return TYPE;
        }
    }

    public record EnergyBall(int id, int mode, Vec3 pos, float radius, float grow, boolean small) implements CustomPacketPayload {
        public static final Type<EnergyBall> TYPE = payloadType("energy_ball");
        public static final StreamCodec<ByteBuf, EnergyBall> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, EnergyBall::id,
                ByteBufCodecs.VAR_INT, EnergyBall::mode,
                VEC3, EnergyBall::pos,
                ByteBufCodecs.FLOAT, EnergyBall::radius,
                ByteBufCodecs.FLOAT, EnergyBall::grow,
                ByteBufCodecs.BOOL, EnergyBall::small,
                EnergyBall::new);

        @Override
        public Type<EnergyBall> type() {
            return TYPE;
        }
    }

    // Server -> client: the sphere of Bills' Esfera da Destruição on C (power/powers/bills/DestructionSphere), sent every
    // tick it exists. mode 0 = there at pos with radius, 2 = gone. giant: past the implosion (the screen shakes near it).
    public record PlanetSphere(int id, int mode, Vec3 pos, float radius, boolean giant) implements CustomPacketPayload {
        public static final Type<PlanetSphere> TYPE = payloadType("planet_sphere");
        public static final StreamCodec<ByteBuf, PlanetSphere> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, PlanetSphere::id,
                ByteBufCodecs.VAR_INT, PlanetSphere::mode,
                VEC3, PlanetSphere::pos,
                ByteBufCodecs.FLOAT, PlanetSphere::radius,
                ByteBufCodecs.BOOL, PlanetSphere::giant,
                PlanetSphere::new);

        @Override
        public Type<PlanetSphere> type() {
            return TYPE;
        }
    }

    // Server -> client: the Esfera da Destruição (C) hit the ground at pos. The whole explosion (the blast, the smoke
    // rising, the rewind and the second blast) plays from here on the timing in bills.destruction_sphere.json.
    public record PlanetBlast(Vec3 pos, boolean awakened) implements CustomPacketPayload {
        public static final Type<PlanetBlast> TYPE = payloadType("planet_blast");
        public static final StreamCodec<ByteBuf, PlanetBlast> STREAM_CODEC = StreamCodec.composite(
                VEC3, PlanetBlast::pos,
                ByteBufCodecs.BOOL, PlanetBlast::awakened,
                PlanetBlast::new);

        @Override
        public Type<PlanetBlast> type() {
            return TYPE;
        }
    }

    // Server -> client: the hakaizinho, flying straight from start at velocity per tick for ticks.
    public record HakaiShot(Vec3 start, Vec3 velocity, int ticks, boolean awakened) implements CustomPacketPayload {
        public static final Type<HakaiShot> TYPE = payloadType("hakai_shot");
        public static final StreamCodec<ByteBuf, HakaiShot> STREAM_CODEC = StreamCodec.composite(
                VEC3, HakaiShot::start,
                VEC3, HakaiShot::velocity,
                ByteBufCodecs.VAR_INT, HakaiShot::ticks,
                ByteBufCodecs.BOOL, HakaiShot::awakened,
                HakaiShot::new);

        @Override
        public Type<HakaiShot> type() {
            return TYPE;
        }
    }

    // Server -> client: a boss says a line over its head (boss/BossFalas). text is a lang key or plain text.
    public record Fala(int entityId, String text, int color1, int color2) implements CustomPacketPayload {
        public static final Type<Fala> TYPE = payloadType("fala");
        public static final StreamCodec<ByteBuf, Fala> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Fala::entityId,
                ByteBufCodecs.STRING_UTF8, Fala::text,
                ByteBufCodecs.INT, Fala::color1,
                ByteBufCodecs.INT, Fala::color2,
                Fala::new);

        @Override
        public Type<Fala> type() {
            return TYPE;
        }
    }

    // Server -> client: this fighter's aura is on with this power's look, or off (empty power). Players send it when
    // combat mode starts or ends, and to anyone who starts seeing them.
    // Server -> clients: the 3D outfit a player is wearing (the power's id, "" when off).
    public record OutfitState(int entityId, String power) implements CustomPacketPayload {
        public static final Type<OutfitState> TYPE = payloadType("outfit_state");
        public static final StreamCodec<ByteBuf, OutfitState> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, OutfitState::entityId,
                ByteBufCodecs.STRING_UTF8, OutfitState::power,
                OutfitState::new);

        @Override
        public Type<OutfitState> type() {
            return TYPE;
        }
    }

    // Server -> client: whether this player carries Kokushibo's sword in the inventory (sheath on the hip), and whether
    // it is drawn (held in combat mode) or resting in the sheath (power/PowerLogic.sheathCode).
    // Also whether they carry the Cabaça de Areia (Itens de Naruto 2026-11-12: it rides on the back, client GourdLayer).
    public record SheathState(int entityId, boolean carrying, boolean drawn, boolean stretched, boolean gourd) implements CustomPacketPayload {
        public static final Type<SheathState> TYPE = payloadType("sheath_state");
        public static final StreamCodec<ByteBuf, SheathState> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SheathState::entityId,
                ByteBufCodecs.BOOL, SheathState::carrying,
                ByteBufCodecs.BOOL, SheathState::drawn,
                ByteBufCodecs.BOOL, SheathState::stretched,
                ByteBufCodecs.BOOL, SheathState::gourd,
                SheathState::new);

        @Override
        public Type<SheathState> type() {
            return TYPE;
        }
    }

    // Client -> server: put the power's outfit on or take it off (abilities menu).
    public record ToggleOutfit(boolean on) implements CustomPacketPayload {
        public static final Type<ToggleOutfit> TYPE = payloadType("toggle_outfit");
        public static final StreamCodec<ByteBuf, ToggleOutfit> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, ToggleOutfit::on,
                ToggleOutfit::new);

        @Override
        public Type<ToggleOutfit> type() {
            return TYPE;
        }
    }

    // Server -> clients: the soul skin a player is wearing (Aparência da Alma: the power's id, "" when off).
    public record SoulSkinState(int entityId, String power) implements CustomPacketPayload {
        public static final Type<SoulSkinState> TYPE = payloadType("soul_skin_state");
        public static final StreamCodec<ByteBuf, SoulSkinState> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SoulSkinState::entityId,
                ByteBufCodecs.STRING_UTF8, SoulSkinState::power,
                SoulSkinState::new);

        @Override
        public Type<SoulSkinState> type() {
            return TYPE;
        }
    }

    // Client -> server: wear the soul's skin or go back to the player's own (Livro das Almas).
    public record ToggleSoulSkin(boolean on) implements CustomPacketPayload {
        public static final Type<ToggleSoulSkin> TYPE = payloadType("toggle_soul_skin");
        public static final StreamCodec<ByteBuf, ToggleSoulSkin> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, ToggleSoulSkin::on,
                ToggleSoulSkin::new);

        @Override
        public Type<ToggleSoulSkin> type() {
            return TYPE;
        }
    }

    // Client -> server: the player's choices in the Experiência do jogador menu the server needs (world/SoulsRules):
    // the missions' auto tracking. Sent on login and on every change.
    public record SoulsPrefs(boolean autoTrack, boolean flight, boolean teleport, boolean reverse) implements CustomPacketPayload {
        public static final Type<SoulsPrefs> TYPE = payloadType("souls_prefs");
        public static final StreamCodec<ByteBuf, SoulsPrefs> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, SoulsPrefs::autoTrack, ByteBufCodecs.BOOL, SoulsPrefs::flight,
                ByteBufCodecs.BOOL, SoulsPrefs::teleport, ByteBufCodecs.BOOL, SoulsPrefs::reverse,
                SoulsPrefs::new);

        @Override
        public Type<SoulsPrefs> type() {
            return TYPE;
        }
    }

    // Client -> server: a Souls game rule changed in the menu's "Mundo" tab (index in SoulsRules.rules(); -1 only asks
    // for the values). The server checks the player may change them.
    public record SoulsRule(int index, boolean value) implements CustomPacketPayload {
        public static final Type<SoulsRule> TYPE = payloadType("souls_rule");
        public static final StreamCodec<ByteBuf, SoulsRule> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SoulsRule::index, ByteBufCodecs.BOOL, SoulsRule::value,
                SoulsRule::new);

        @Override
        public Type<SoulsRule> type() {
            return TYPE;
        }
    }

    // Server -> client: the Souls game rules (bit i = SoulsRules.rules().get(i) on) and whether this player can change them.
    // The pixel blood (combat/Blood): who bled, how, how hard and in what color. dirX/dirZ = the blow's way, cut = a
    // slash's line (zero for none). client/fx/BloodFx draws it, if the player turned the blood on.
    public record BloodHit(int entityId, byte kind, byte flags, float power, int color, float dirX, float dirZ, float cutX,
            float cutY, float cutZ) implements CustomPacketPayload {
        public static final Type<BloodHit> TYPE = payloadType("blood_hit");
        public static final StreamCodec<ByteBuf, BloodHit> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            ByteBufCodecs.VAR_INT.encode(buf, p.entityId);
            buf.writeByte(p.kind);
            buf.writeByte(p.flags);
            buf.writeFloat(p.power);
            buf.writeInt(p.color);
            buf.writeFloat(p.dirX);
            buf.writeFloat(p.dirZ);
            buf.writeFloat(p.cutX);
            buf.writeFloat(p.cutY);
            buf.writeFloat(p.cutZ);
        }, buf -> new BloodHit(ByteBufCodecs.VAR_INT.decode(buf), buf.readByte(), buf.readByte(), buf.readFloat(), buf.readInt(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat()));

        @Override
        public Type<BloodHit> type() {
            return TYPE;
        }
    }

    public record SoulsRulesSync(int bits, boolean canEdit) implements CustomPacketPayload {
        public static final Type<SoulsRulesSync> TYPE = payloadType("souls_rules_sync");
        public static final StreamCodec<ByteBuf, SoulsRulesSync> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SoulsRulesSync::bits, ByteBufCodecs.BOOL, SoulsRulesSync::canEdit,
                SoulsRulesSync::new);

        @Override
        public Type<SoulsRulesSync> type() {
            return TYPE;
        }
    }

    // Server -> client: whether this world throws real blocks off the destruction now (combat/BlocosVoando); while it
    // does, the clients leave out their own copies of those flying blocks (client/fx/OpmBlocks, Saitama's and Luffy's).
    public record BlocosVoandoSync(boolean on) implements CustomPacketPayload {
        public static final Type<BlocosVoandoSync> TYPE = payloadType("blocos_voando_sync");
        public static final StreamCodec<ByteBuf, BlocosVoandoSync> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, BlocosVoandoSync::on,
                BlocosVoandoSync::new);

        @Override
        public Type<BlocosVoandoSync> type() {
            return TYPE;
        }
    }

    // The soul's own key (H): the Kokushibo stretches the sword (the awakened forms) or brings it back; the Luffy climbs a
    // Gear, or goes one down with down (Shift held, crouched).
    public record StretchSword(boolean down) implements CustomPacketPayload {
        public static final Type<StretchSword> TYPE = payloadType("stretch_sword");
        public static final StreamCodec<ByteBuf, StretchSword> STREAM_CODEC = ByteBufCodecs.BOOL.map(StretchSword::new, StretchSword::down);

        @Override
        public Type<StretchSword> type() {
            return TYPE;
        }
    }

    // The combat mode key: turns combat mode on (until pressed again) or off.
    // Both ways: the client says the Livro das Almas opened; the server answers (once per player) with the same payload
    // when the "you can swap souls" card should show on it (power/SoulSwapHint).
    public record SoulSwapHint() implements CustomPacketPayload {
        public static final Type<SoulSwapHint> TYPE = payloadType("soul_swap_hint");
        public static final StreamCodec<ByteBuf, SoulSwapHint> STREAM_CODEC = StreamCodec.unit(new SoulSwapHint());

        @Override
        public Type<SoulSwapHint> type() {
            return TYPE;
        }
    }

    public record ToggleCombat() implements CustomPacketPayload {
        public static final Type<ToggleCombat> TYPE = payloadType("toggle_combat");
        public static final StreamCodec<ByteBuf, ToggleCombat> STREAM_CODEC = StreamCodec.unit(new ToggleCombat());

        @Override
        public Type<ToggleCombat> type() {
            return TYPE;
        }
    }

    public record AuraState(int entityId, String power) implements CustomPacketPayload {
        public static final Type<AuraState> TYPE = payloadType("aura_state");
        public static final StreamCodec<ByteBuf, AuraState> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, AuraState::entityId,
                ByteBufCodecs.STRING_UTF8, AuraState::power,
                AuraState::new);

        @Override
        public Type<AuraState> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(CreatorRodClick.TYPE, CreatorRodClick.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.fight.CreatorRods.click(player, Math.floorMod(payload.button(), 3), payload.entityId());
            }
        }));
        registrar.playToServer(ZShortcut.TYPE, ZShortcut.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                if (com.starkinhon.battlegroundsmod.combat.clash.Clash.mash(player)
                        || com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nanami.shortcutIdle(player)) {
                    return;
                }
                Tasks.as(player, () -> PowerLogic.tryUse(player, 0));
            }
        }));
        registrar.playToServer(UseAbility.TYPE, UseAbility.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                // Inside a clash de poderes every ability key is a press, nothing else.
                if (com.starkinhon.battlegroundsmod.combat.clash.Clash.mash(player)) {
                    return;
                }
                Tasks.as(player, () -> PowerLogic.tryUse(player, payload.slot()));
            }
        }));
        registrar.playToServer(UseMovement.TYPE, UseMovement.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Tasks.as(player, () -> Movement.onPlayerMove(player, payload.kind(), payload.forward(), payload.strafe()));
            }
        }));
        registrar.playToServer(SuperJumpCharge.TYPE, SuperJumpCharge.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.movement.SuperJump.onCharge(player, payload.on());
            }
        }));
        registrar.playToServer(SuperJumpLaunch.TYPE, SuperJumpLaunch.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.movement.SuperJump.onLaunch(player, payload.ticks());
            }
        }));
        registrar.playToServer(Punch.TYPE, Punch.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            // Riding a tamed dragon: the click breathes its fire (animal/dbmob/DbMob)
            if (context.player() instanceof ServerPlayer rider && !payload.key()
                    && rider.getVehicle() instanceof com.starkinhon.battlegroundsmod.animal.dbmob.DbMob dragon && dragon.rideFire(rider)) {
                CombatMode.attack(rider);
                return;
            }
            // Riding one of Jinwoo's shadows: the click is Kaisel's flame
            if (context.player() instanceof ServerPlayer rider && rider.getVehicle() instanceof com.starkinhon.battlegroundsmod.power.powers.jinwoo.SombraEntity shadow
                    && shadow.trigger(rider)) {
                CombatMode.attack(rider);
                return;
            }
            // Flying the Vimana: the click shoots
            if (context.player() instanceof ServerPlayer pilot && pilot.getVehicle() instanceof com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana ship) {
                if (ship.trigger(pilot)) {
                    CombatMode.attack(pilot);
                }
                return;
            }
            if (!(context.player() instanceof ServerPlayer player) || !CombatMode.fighter(player) || player.isSpectator()) {
                return;
            }
            // Driving a body with the Ino's Shintenshin: that body hits instead.
            if (com.starkinhon.battlegroundsmod.power.powers.sub.nr.Ino.pilotPunch(player)) {
                return;
            }
            if (payload.key()) {
                CombatMode.enter(player);
                Tasks.as(player, () -> Melee.punch(player, null));
            } else if (CombatMode.freeHand(player) && CombatMode.in(player)) {
                Tasks.as(player, () -> Melee.punch(player, null));
            }
        }));
        registrar.playToServer(InoPilotInput.TYPE, InoPilotInput.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.power.powers.sub.nr.Ino.input(player, payload.forward(), payload.strafe(), payload.jump(), payload.yaw(),
                        payload.pitch(), payload.attacks());
            }
        }));
        registrar.playToServer(ExpansionDuelInput.TYPE, ExpansionDuelInput.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.power.powers.duel.DomainDuel.input(player, payload.index(), payload.value());
            }
        }));
        registrar.playToServer(Guard.TYPE, Guard.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Tasks.as(player, () -> Defense.setGuard(player, payload.down()));
            }
        }));
        registrar.playToServer(AttackHold.TYPE, AttackHold.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                player.getData(ModAttachments.POWER).attackHeld = payload.down();
            }
        }));
        registrar.playToServer(AzulScroll.TYPE, AzulScroll.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.power.powers.gojo.Azul.scroll(player, payload.steps());
            }
        }));
        registrar.playToServer(AbilityHold.TYPE, AbilityHold.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                player.getData(ModAttachments.POWER).abilityHeld = payload.down();
            }
        }));
        registrar.playToServer(ReverseHold.TYPE, ReverseHold.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                player.getData(ModAttachments.POWER).reverseHeld = payload.down();
            }
        }));
        registrar.playToServer(MeditateHold.TYPE, MeditateHold.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                player.getData(ModAttachments.POWER).meditateHeld = payload.down();
            }
        }));
        registrar.playToServer(Teleport.TYPE, Teleport.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Tasks.as(player, () -> Movement.teleport(player));
            }
        }));
        registrar.playToServer(SelectPower.TYPE, SelectPower.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && !com.starkinhon.battlegroundsmod.challenge.X1.lent(player)) {
                if (payload.power().isEmpty()) {
                    // "Soltar a alma" in the Livro das Almas: no soul, only the base moves (dash, barrage...)
                    PowerLogic.clear(player);
                    player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.soulsbattlegrounds.soul_released"), false);
                } else {
                    PowerLogic.selectFromBook(player, payload.power());
                }
            }
        }));
        registrar.playToServer(SoulBookPick.TYPE, SoulBookPick.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.item.SoulBookOnceItem.pick(player, payload.power());
            }
        }));
        registrar.playToClient(SyncPower.TYPE, SyncPower.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> payload.applyTo(context.player())));
        registrar.playToClient(SyncTechniques.TYPE, SyncTechniques.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.universe.EnergyControl.clientKnown = List.copyOf(payload.known())));
        registrar.playBidirectional(WallRun.TYPE, WallRun.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                boolean on = payload.dir() >= 0 && com.starkinhon.battlegroundsmod.universe.EnergyControl.knows(player);
                int dir = on ? Math.floorMod(payload.dir(), 4) : -1;
                com.starkinhon.battlegroundsmod.universe.EnergyControl.setRunning(player, dir);
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(player,
                        new WallRun(player.getId(), dir));
            } else {
                com.starkinhon.battlegroundsmod.client.WallRun.remote(payload.entity(), payload.dir());
            }
        }));
        registrar.playToClient(CityAt.TYPE, CityAt.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.fx.cidade.CityClient.at(payload.near() ? payload.pos() : null, payload.name())));
        registrar.playToClient(CityFright.TYPE, CityFright.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.fx.cidade.CityClient.fright(payload.pos())));
        registrar.playToClient(SyncArenaWins.TYPE, SyncArenaWins.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> payload.applyTo(context.player())));
        registrar.playToClient(SyncArenaRecords.TYPE, SyncArenaRecords.STREAM_CODEC, (payload, context) -> context.enqueueWork(payload::apply));
        registrar.playToClient(SyncOpenedBosses.TYPE, SyncOpenedBosses.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.clientOpened = List.copyOf(payload.ids())));
        registrar.playToServer(OpenedBossSeen.TYPE, OpenedBossSeen.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.openedSeen(player, payload.id());
            }
        }));
        registrar.playToClient(RadarSignals.TYPE, RadarSignals.STREAM_CODEC, (payload, context) -> context.enqueueWork(payload::apply));
        registrar.playToClient(ScouterReadings.TYPE, ScouterReadings.STREAM_CODEC, (payload, context) -> context.enqueueWork(payload::apply));
        registrar.playBidirectional(ArenaHard.TYPE, ArenaHard.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.setHard(player, payload.hard());
            } else {
                com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.clientHard = payload.hard();
            }
        }));
        registrar.playToClient(SyncJournal.TYPE, SyncJournal.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.ui.Journal.apply(payload.entries(), payload.tracked())));
        registrar.playToServer(TrackMission.TYPE, TrackMission.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                if (payload.ask()) {
                    com.starkinhon.battlegroundsmod.universe.MissionJournal.send(player);
                } else {
                    com.starkinhon.battlegroundsmod.universe.MissionJournal.track(player, payload.id());
                }
            }
        }));
        registrar.playToClient(IntroUi.TYPE, IntroUi.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.IntroHud.receive(payload.kind(), payload.id(), payload.a(), payload.b())));
        registrar.playToServer(IntroAck.TYPE, IntroAck.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.intro.Intro.ack(player, payload.kind());
            }
        }));
        registrar.playToClient(MissionEvent.TYPE, MissionEvent.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.QuestHud.event(payload.mission(), payload.quest(), payload.color(), payload.done(), payload.rewards())));
        registrar.playToClient(OpenTalk.TYPE, OpenTalk.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.TalkScreen.open(payload)));
        registrar.playToServer(TalkChoice.TYPE, TalkChoice.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.npc.Talks.choice(player, payload.npc(), payload.choice(), payload.pick());
            }
        }));
        registrar.playToClient(TalkReply.TYPE, TalkReply.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.TalkScreen.reply(payload.lines(), payload.accepted())));
        registrar.playToClient(ChallengeStatus.TYPE, ChallengeStatus.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.ChallengeScreen.status(payload.ok())));
        registrar.playToServer(ChallengeStart.TYPE, ChallengeStart.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.start(player, payload.id());
            }
        }));
        registrar.playToServer(ArenaPartyAction.TYPE, ArenaPartyAction.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.ArenaParty.action(player, payload.action(), payload.name());
            }
        }));
        registrar.playToServer(X1Act.TYPE, X1Act.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && !(payload.act() == com.starkinhon.battlegroundsmod.challenge.X1.QUIT
                    && com.starkinhon.battlegroundsmod.challenge.Torneio.desiste(player))) {
                com.starkinhon.battlegroundsmod.challenge.X1.act(player, payload.act(), payload.a(), payload.b(), payload.c());
            }
        }));
        registrar.playToServer(TorneioAct.TYPE, TorneioAct.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.Torneio.act(player, payload.act(), payload.alma(), payload.tamanho(), payload.filtro(), payload.quebra(), payload.rounds());
            }
        }));
        registrar.playToClient(TorneioSync.TYPE, TorneioSync.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.x1.TorneioClient.sync(payload.data())));
        registrar.playToClient(X1Sync.TYPE, X1Sync.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.x1.X1Client.sync(payload.data())));
        registrar.playToClient(X1Bars.TYPE, X1Bars.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.x1.X1Client.bars(payload)));
        registrar.playToClient(SyncArenaParty.TYPE, SyncArenaParty.STREAM_CODEC, (payload, context) -> context.enqueueWork(payload::applyTo));
        registrar.playToServer(ChallengeLeave.TYPE, ChallengeLeave.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.leave(player);
            }
        }));
        registrar.playToServer(DungeonStart.TYPE, DungeonStart.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.Dungeon.start(player);
            }
        }));
        registrar.playToServer(DungeonQuit.TYPE, DungeonQuit.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.Dungeon.quit(player);
            }
        }));
        registrar.playToServer(DungeonPick.TYPE, DungeonPick.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.Dungeon.pick(player, payload.index(), payload.arg());
            }
        }));
        registrar.playToServer(DungeonSoul.TYPE, DungeonSoul.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.Dungeon.soul(player, payload.take());
            }
        }));
        registrar.playToClient(DungeonChoices.TYPE, DungeonChoices.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.x1.DungeonChoiceScreen.choices(payload)));
        registrar.playToClient(DungeonModeAsk.TYPE, DungeonModeAsk.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.x1.DungeonChoiceScreen.mode(payload)));
        registrar.playToServer(DungeonMode.TYPE, DungeonMode.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.challenge.Dungeon.mode(player, payload.chaos());
            }
        }));
        registrar.playToClient(SyncSkillSwaps.TYPE, SyncSkillSwaps.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.power.SkillSwap.receive(payload.entries())));
        registrar.playToClient(SubHudState.TYPE, SubHudState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.power.powers.sub.SubHud.receive(payload.ready(), payload.kind(), payload.value())));
        registrar.playToClient(PressAgainState.TYPE, PressAgainState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.power.PressAgain.receive(payload.mask())));
        registrar.playToClient(SharinganSeen.TYPE, SharinganSeen.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.power.powers.sub.nr.SharinganMemory.receive(payload.power(), payload.slot(), payload.ticks())));
        registrar.playToClient(ShenlongState.TYPE, ShenlongState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.fx.ShenlongScene.state(payload)));
        registrar.playToClient(IncursaoState.TYPE, IncursaoState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.fx.nk.IncursaoScene.state(payload)));
        registrar.playToClient(IncursoesState.TYPE, IncursoesState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.fx.nk.IncursoesCena.state(payload)));
        registrar.playToClient(IncursoesFx.TYPE, IncursoesFx.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.client.fx.nk.IncursoesCena.fx(payload)));
        registrar.playToServer(IncursaoPula.TYPE, IncursaoPula.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.universe.namek.Incursao.pula(player);
                com.starkinhon.battlegroundsmod.universe.incursao.Incursoes.pula(player);
            }
        }));
        registrar.playToServer(ShenlongWish.TYPE, ShenlongWish.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.universe.shenlong.ShenlongServer.pick(player, payload.wish());
            }
        }));
        registrar.playToClient(SyncSoulSync.TYPE, SyncSoulSync.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> payload.applyTo(context.player())));
        registrar.playToServer(SoulSeen.TYPE, SoulSeen.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> com.starkinhon.battlegroundsmod.power.SoulSync.seen(context.player(), payload.power())));
        registrar.playToServer(AwakenSkill.TYPE, AwakenSkill.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.power.SoulSync.awaken(player, payload.power(), payload.slot());
            }
        }));
        registrar.playToClient(SyncProgress.TYPE, SyncProgress.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> payload.applyTo(context.player())));
        registrar.playToServer(FlightBoost.TYPE, FlightBoost.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer sp) {
                com.starkinhon.battlegroundsmod.universe.Flight.boost(sp, payload.on());
            }
        }));
        registrar.playToClient(PathSync.TYPE, PathSync.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.path(payload.active(), payload.steps(), payload.npc(), payload.hidden())));
        registrar.playToServer(PathPick.TYPE, PathPick.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.universe.GuidedPath.pick(player, payload.uni());
            }
        }));
        registrar.playToServer(PathTrack.TYPE, PathTrack.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.universe.GuidedPath.track(player, payload.show());
            }
        }));
        registrar.playToClient(QuestSync.TYPE, QuestSync.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.quest(payload.id(), payload.count(), payload.goal(), payload.x(), payload.z(), payload.flags())));
        registrar.playToClient(FlightState.TYPE, FlightState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.flightState(payload.entityId(), payload.state())));
        registrar.playToClient(MajinState.TYPE, MajinState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.majin(payload.entityId(), payload.on())));
        registrar.playToClient(MajinScene.TYPE, MajinScene.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.majinScene(payload.entityId(), payload.scene(), payload.dx(), payload.dz())));
        registrar.playToClient(SoulMoment.TYPE, SoulMoment.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.soulMoment(payload)));
        registrar.playToClient(NichirinBurn.TYPE, NichirinBurn.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.nichirinBurn(payload.entityId(), payload.wounds(), payload.ticks(), payload.neckTicks(), payload.flags())));
        registrar.playToServer(AirLock.TYPE, AirLock.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer sp) {
                com.starkinhon.battlegroundsmod.combat.AirFight.lock(sp, payload.entityId());
            }
        }));
        registrar.playToServer(AirSim.TYPE, AirSim.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer sp) {
                com.starkinhon.battlegroundsmod.combat.AirFight.sim(sp, payload.entityId(), new net.minecraft.world.phys.Vec3(payload.x(), payload.y(), payload.z()),
                        payload.yaw(), payload.flags());
            }
        }));
        registrar.playToServer(AirSimHit.TYPE, AirSimHit.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer sp) {
                com.starkinhon.battlegroundsmod.combat.AirFight.simHit(sp, payload.kind(), payload.entityId());
            }
        }));
        registrar.playToServer(AirDodge.TYPE, AirDodge.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer sp) {
                com.starkinhon.battlegroundsmod.combat.AirFight.dodge(sp);
            }
        }));
        registrar.playToClient(AirMove.TYPE, AirMove.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.airMove(payload.kind(), payload.target(), payload.ticks())));
        registrar.playToClient(FlightKnock.TYPE, FlightKnock.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.flightKnock(payload.velocity(), payload.ticks(), payload.slam())));
        registrar.playToClient(SyncStamina.TYPE, SyncStamina.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> payload.applyTo(context.player())));
        registrar.playToClient(SyncCharge.TYPE, SyncCharge.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> payload.applyTo(context.player())));
        registrar.playToClient(PlaySkillAnimation.TYPE, PlaySkillAnimation.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.playSkillAnimation(payload.entityId(), payload.skill(), payload.awakened())));
        registrar.playToClient(ComboAnimation.TYPE, ComboAnimation.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.comboAnimation(payload.entityId(), payload.step())));
        registrar.playToClient(GuardPose.TYPE, GuardPose.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.guardPose(payload.entityId(), payload.on())));
        registrar.playToClient(GuardHit.TYPE, GuardHit.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.guardHit(payload.entityId(), payload.kind())));
        registrar.playToClient(GuardMeter.TYPE, GuardMeter.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.guardMeter(payload.value())));
        registrar.playToClient(GunbaiMeter.TYPE, GunbaiMeter.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.gunbaiMeter(payload.value())));
        registrar.playToClient(Hitstop.TYPE, Hitstop.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.hitstop(payload.entityId(), payload.ticks())));
        registrar.playToClient(FaceCutscene.TYPE, FaceCutscene.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.startFaceCutscene(payload.entityId(), payload.skill(), payload.awakened())));
        registrar.playToClient(ScreenShake.TYPE, ScreenShake.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.screenShake(payload.strength(), payload.ticks())));
        registrar.playToClient(MeteorFall.TYPE, MeteorFall.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.meteorFall(payload.skill(), payload.awakened(), payload.start(), payload.end(), payload.delay(), payload.fallTicks())));
        registrar.playToClient(PlayEffects.TYPE, PlayEffects.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.playEffects(payload.skill(), payload.awakened(), payload.momento(), payload.pos(), payload.dir(),
                        payload.entityId(), payload.ticks(), payload.owner())));
        registrar.playToClient(OwnedSound.TYPE, OwnedSound.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.ownedSound(payload.owner(), payload.sound(), payload.pos(), payload.volume(), payload.pitch(), payload.screen(),
                        payload.seed())));
        registrar.playToClient(StopOwnerFx.TYPE, StopOwnerFx.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.stopOwnerFx(payload.owner())));
        registrar.playToClient(SusanooArm.TYPE, SusanooArm.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.susanooArm(payload.casterId(), payload.targetId(), payload.phase(), payload.a(), payload.b())));
        registrar.playToClient(SukunaCut.TYPE, SukunaCut.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sukunaCut(payload.origin(), payload.velocity(), payload.span(), payload.reach(), payload.seed())));
        registrar.playToClient(SukunaSlash.TYPE, SukunaSlash.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sukunaSlash(payload)));
        registrar.playToClient(SukunaBar.TYPE, SukunaBar.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sukunaBar(payload)));
        registrar.playToClient(SukunaWaffle.TYPE, SukunaWaffle.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sukunaWaffle(payload)));
        registrar.playToClient(SukunaStar.TYPE, SukunaStar.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sukunaStar(payload)));
        registrar.playToClient(SukunaCanto.TYPE, SukunaCanto.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sukunaCanto(payload.etapa())));
        registrar.playToClient(SukunaClivar.TYPE, SukunaClivar.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sukunaClivar(payload)));
        registrar.playToClient(SukunaCravada.TYPE, SukunaCravada.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sukunaCravada(payload)));
        registrar.playToClient(SukunaModel.TYPE, SukunaModel.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sukunaModel(payload.value())));
        registrar.playToClient(FugaFx.TYPE, FugaFx.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.fuga(payload.casterId(), payload.phase(), payload.pos(), payload.dir(), payload.amount())));
        registrar.playToClient(ShoulderCutscene.TYPE, ShoulderCutscene.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.shoulderCutscene(payload.casterId(), payload.targetId(), payload.ticks())));
        registrar.playToClient(GrabCutscene.TYPE, GrabCutscene.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.grabCutscene(payload.casterId(), payload.targetId(), payload.awakened(), payload.impactTick(),
                        payload.origin(), payload.forward())));
        registrar.playToClient(BopCutscene.TYPE, BopCutscene.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.bopCutscene(payload)));
        registrar.playToClient(HideEntity.TYPE, HideEntity.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.hideEntity(payload.entityId(), payload.ticks())));
        registrar.playToClient(AshDeath.TYPE, AshDeath.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.ashDeath(payload.entityId())));
        registrar.playToClient(ColoniaDomes.TYPE, ColoniaDomes.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.coloniaDomes(payload.flat())));
        registrar.playToClient(SoulCeremony.TYPE, SoulCeremony.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.soulCeremony(payload.entityId(), payload.killerId(), payload.power(), payload.color(), payload.full())));
        registrar.playToClient(SoulCeremonyAnchor.TYPE, SoulCeremonyAnchor.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.soulCeremonyAnchor(payload.entityId(), payload.x(), payload.y(), payload.z())));
        registrar.playToClient(SoulCeremonyDrop.TYPE, SoulCeremonyDrop.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.soulCeremonyDrop(payload.entityId(), payload.itemId())));
        registrar.playToClient(HakaiCutscene.TYPE, HakaiCutscene.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.hakaiCutscene(payload.casterId(), payload.targetId(), payload.awakened())));
        registrar.playToClient(HakaiDeath.TYPE, HakaiDeath.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.hakaiDeath(payload.entityId(), payload.awakened())));
        registrar.playToClient(EsferaCutscene.TYPE, EsferaCutscene.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.esferaCutscene(payload.casterId(), payload.targetId(), payload.awakened())));
        registrar.playToClient(EsferaFall.TYPE, EsferaFall.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.esferaFall(payload.targetId(), payload.start(), payload.lastHead(), payload.awakened(), payload.ticks())));
        registrar.playToClient(GojoDomain.TYPE, GojoDomain.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.gojoDomain(payload.casterId(), payload.center(), payload.awakened(), payload.mode(), payload.other())));
        registrar.playToClient(SukunaDomain.TYPE, SukunaDomain.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sukunaDomain(payload.casterId(), payload.center(), payload.mode(), payload.a(), payload.b(), payload.part())));
        registrar.playToClient(SukunaOpen.TYPE, SukunaOpen.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> ClientHooks.sukunaOpen(payload)));
        registrar.playToClient(SukunaSlice.TYPE, SukunaSlice.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> ClientHooks.sukunaSlice(payload)));
        registrar.playToClient(ExpansionDuel.TYPE, ExpansionDuel.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.expansionDuel(payload.gojoId(), payload.sukunaId(), payload.mode(), payload.a(), payload.b(), payload.c())));
        registrar.playToClient(EraseAttack.TYPE, EraseAttack.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.eraseAttack(payload.skill(), payload.pos(), payload.radius())));
        registrar.playToClient(HakaiBall.TYPE, HakaiBall.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.hakaiBall(payload.id(), payload.mode(), payload.pos(), payload.targetId(), payload.radius(), payload.awakened())));
        registrar.playToClient(HakaiShot.TYPE, HakaiShot.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.hakaiShot(payload.start(), payload.velocity(), payload.ticks(), payload.awakened())));
        registrar.playToClient(BlackBox.TYPE, BlackBox.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.blackBox(payload.id(), payload.mode(), payload.base(), payload.size(), payload.awakened())));
        registrar.playToClient(AzulControl.TYPE, AzulControl.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.azulControl(payload.on())));
        registrar.playToClient(Azul.TYPE, Azul.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.azul(payload.id(), payload.mode(), payload.pos(), payload.radius(), payload.charge(), payload.style())));
        registrar.playToClient(Vermelho.TYPE, Vermelho.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.vermelho(payload.id(), payload.owner(), payload.mode(), payload.charge(), payload.flip())));
        registrar.playToClient(Roxo.TYPE, Roxo.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.roxo(payload.id(), payload.owner(), payload.mode(), payload.tick(), payload.charge())));
        registrar.playToClient(RoxoShot.TYPE, RoxoShot.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.roxoShot(payload.id(), payload.owner(), payload.from(), payload.dir(), payload.motion(), payload.size())));
        registrar.playToClient(RoxoIrrestrito.TYPE, RoxoIrrestrito.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.roxoIrrestrito(payload.center(), payload.size(), payload.timing(), payload.blast())));
        registrar.playToClient(VermelhoBlast.TYPE, VermelhoBlast.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.vermelhoBlast(payload.from(), payload.dir(), payload.range(), payload.radius(), payload.speed(), payload.charge())));
        registrar.playToClient(BlackFlash.TYPE, BlackFlash.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.blackFlash(payload.kind(), payload.entity(), payload.pos(), payload.dir(), payload.charge(), payload.ticks())));
        registrar.playToClient(Surra.TYPE, Surra.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> ClientHooks.surra(payload)));
        registrar.playToClient(Limp.TYPE, Limp.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.limp(payload.entity(), payload.phase(), payload.ticks(), payload.strength())));
        registrar.playToClient(VoidFlash.TYPE, VoidFlash.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.voidFlash(payload.caster(), payload.center())));
        registrar.playToClient(MkOpen.TYPE, MkOpen.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.makimaOpen(payload.kind(), payload.count(), payload.entries())));
        registrar.playToServer(MkPick.TYPE, MkPick.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Tasks.as(player, () -> com.starkinhon.battlegroundsmod.power.powers.makima.Fantoche.pick(player, payload.index()));
            }
        }));
        registrar.playToServer(MkOrder.TYPE, MkOrder.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Tasks.as(player, () -> com.starkinhon.battlegroundsmod.power.powers.makima.Puppets.order(player, payload.action(), payload.entity()));
            }
        }));
        registrar.playToServer(MkNames.TYPE, MkNames.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Tasks.as(player, () -> com.starkinhon.battlegroundsmod.power.powers.makima.Ritual.written(player, payload.names()));
            }
        }));
        registrar.playToServer(JwAsk.TYPE, JwAsk.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Tasks.as(player, () -> com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.asked(player, payload.kind(), payload.f(), payload.text()));
            }
        }));
        registrar.playToClient(JwMsg.TYPE, JwMsg.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.jwMsg(payload.kind(), payload.id(), payload.pos(), payload.f())));
        registrar.playToClient(JwArsenal.TYPE, JwArsenal.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.jwArsenal(payload.data(), payload.open())));
        registrar.playToClient(GgMsg.TYPE, GgMsg.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.ggMsg(payload.kind(), payload.id(), payload.pos(), payload.f())));
        registrar.playToClient(SubFx.TYPE, SubFx.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.subFx(payload.kind(), payload.id(), payload.pos(), payload.dir(), payload.a(), payload.b(), payload.c())));
        registrar.playToClient(PunchFx.TYPE, PunchFx.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.punchFx(payload.kind(), payload.entityId(), payload.pos(), payload.dir(), payload.a(), payload.b())));
        registrar.playToClient(SwordFx.TYPE, SwordFx.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.swordFx(payload.kind(), payload.entityId(), payload.pos(), payload.dir(), payload.a(), payload.b())));
        registrar.playToClient(AizenFx.TYPE, AizenFx.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.aizenFx(payload.kind(), payload.entityId(), payload.pos(), payload.dir(), payload.a(), payload.b())));
        registrar.playToClient(EnergyBall.TYPE, EnergyBall.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.energyBall(payload.id(), payload.mode(), payload.pos(), payload.radius(), payload.grow(), payload.small())));
        registrar.playToClient(PlanetSphere.TYPE, PlanetSphere.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.planetSphere(payload.id(), payload.mode(), payload.pos(), payload.radius(), payload.giant())));
        registrar.playToClient(PlanetBlast.TYPE, PlanetBlast.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.planetBlast(payload.pos(), payload.awakened())));
        registrar.playToClient(Fala.TYPE, Fala.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.fala(payload.entityId(), payload.text(), payload.color1(), payload.color2())));
        registrar.playToClient(KatonBall.TYPE, KatonBall.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.katonBall(payload.id(), payload.casterId(), payload.mode(), payload.pos(), payload.velocity(), payload.radius(),
                        payload.maxRadius(), payload.ticks())));
        registrar.playToClient(Rewind.TYPE, Rewind.STREAM_CODEC, (payload, context) -> context.enqueueWork(ClientHooks::rewind));
        registrar.playToClient(AuraState.TYPE, AuraState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.auraState(payload.entityId(), payload.power())));
        registrar.playToClient(OutfitState.TYPE, OutfitState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.outfitState(payload.entityId(), payload.power())));
        registrar.playToClient(SheathState.TYPE, SheathState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.sheathState(payload.entityId(), payload.carrying(), payload.drawn(), payload.stretched(), payload.gourd())));
        registrar.playToServer(ToggleOutfit.TYPE, ToggleOutfit.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                player.getData(ModAttachments.POWER).outfit = payload.on();
            }
        }));
        registrar.playToClient(SoulSkinState.TYPE, SoulSkinState.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.soulSkinState(payload.entityId(), payload.power())));
        registrar.playToServer(ToggleSoulSkin.TYPE, ToggleSoulSkin.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                player.getData(ModAttachments.POWER).soulSkin = payload.on();
            }
        }));
        registrar.playToServer(SoulsPrefs.TYPE, SoulsPrefs.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.world.SoulsRules.setPrefs(player, payload.autoTrack(), payload.flight(), payload.teleport(),
                        payload.reverse());
            }
        }));
        registrar.playToServer(SoulsRule.TYPE, SoulsRule.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.world.SoulsRules.set(player, payload.index(), payload.value());
            }
        }));
        registrar.playToClient(BloodHit.TYPE, BloodHit.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.blood(payload)));
        registrar.playToClient(BlocosVoandoSync.TYPE, BlocosVoandoSync.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.blocosVoando(payload.on())));
        registrar.playToClient(SoulsRulesSync.TYPE, SoulsRulesSync.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ClientHooks.soulsRules(payload.bits(), payload.canEdit())));
        registrar.playToServer(StretchSword.TYPE, StretchSword.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Tasks.as(player, () -> {
                    if (com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy.is(player)) {
                        com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy.gearKey(player, player.serverLevel(), payload.down());
                    } else {
                        com.starkinhon.battlegroundsmod.power.powers.MoonDemon.stretch(player);
                    }
                });
            }
        }));
        registrar.playBidirectional(SoulSwapHint.TYPE, SoulSwapHint.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.starkinhon.battlegroundsmod.power.SoulSwapHint.bookOpened(player);
            } else {
                ClientHooks.soulSwapHint();
            }
        }));
        registrar.playToServer(ToggleCombat.TYPE, ToggleCombat.STREAM_CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Tasks.as(player, () -> CombatMode.toggle(player));
            }
        }));
    }
}
