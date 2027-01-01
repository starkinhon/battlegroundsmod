// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.UUID;

import com.starkinhon.battlegroundsmod.client.cutscene.CutscenePlayer;
import com.starkinhon.battlegroundsmod.client.fx.MeteorRenderer;
import com.starkinhon.battlegroundsmod.client.fx.AshDeath;
import com.starkinhon.battlegroundsmod.client.fx.Aura;
import com.starkinhon.battlegroundsmod.client.fx.SkillEffects;
import com.starkinhon.battlegroundsmod.skill.ComboSpec;
import com.starkinhon.battlegroundsmod.skill.CutsceneSpec;
import com.starkinhon.battlegroundsmod.skill.SkillSpecs;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

// Client-only entry points called from common code. Only call these behind a level.isClientSide check.
public final class ClientHooks {

    private ClientHooks() {
    }

    public static void playSkillAnimation(int entityId, String skill, boolean awakened) {
        SkillAnimations.play(entityId, skill, awakened);
    }

    // The local player also swings the hand seen in first person (the body pose only shows from outside).
    public static void comboAnimation(int entityId, int step) {
        // The punches have their own keyframe animations (soco.combo1..5); the Forja pose is the fallback.
        String keyframes = SkillAnimations.FIST_PREFIX + "combo" + (Math.floorMod(step, ComboSpec.get().golpes().size()) + 1);
        var who = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(entityId);
        if (who instanceof net.minecraft.world.entity.LivingEntity living && FlightClient.flying(living) && AirFightClient.combat(living)) {
            // the combat flight has its own punches (voo.soco1..4: jab, cross, knee, the kick that throws)
            String air = "voo.soco" + (Math.floorMod(step, 4) + 1);
            if (KeyframeAnimation.of(air).isPresent()) {
                keyframes = air;
            }
        } else if (who instanceof net.minecraft.world.entity.LivingEntity living
                && com.starkinhon.battlegroundsmod.item.PlayfulCloudItem.held(living)) {
            String nuvem = SkillAnimations.NUVEM_PREFIX + "combo" + (Math.floorMod(step, ComboSpec.get().golpes().size()) + 1);
            if (KeyframeAnimation.of(nuvem).isPresent()) {
                keyframes = nuvem;
            }
        }
        if (KeyframeAnimation.of(keyframes).isPresent()) {
            SkillAnimations.play(entityId, keyframes, false);
        } else {
            SkillAnimations.play(entityId, ComboSpec.get().golpe(step).animation());
        }
        var player = Minecraft.getInstance().player;
        if (player != null && player.getId() == entityId && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            player.swing(InteractionHand.MAIN_HAND, false);
        }
    }

    public static void path(String active, java.util.List<Integer> steps, String npc, boolean hidden) {
        PathClient.set(active, steps, npc, hidden);
    }

    // The Souls game rules for the Experiência do jogador menu's "Mundo" tab (world/SoulsRules).
    public static void soulsRules(int bits, boolean canEdit) {
        SoulsSettingsScreen.rules(bits, canEdit);
    }

    // Whether the world throws real blocks off the destruction (combat/BlocosVoando).
    public static void blocosVoando(boolean on) {
        com.starkinhon.battlegroundsmod.client.fx.OpmBlocks.realBlocks = on;
    }

    public static void blood(com.starkinhon.battlegroundsmod.network.ModPayloads.BloodHit hit) {
        com.starkinhon.battlegroundsmod.client.fx.BloodFx.hit(hit);
    }

    public static void soulSwapHint() {
        PowerSelectScreen.showSwapHint();
    }

    public static void quest(String id, int count, int goal, int x, int z, int flags) {
        QuestHud.set(id, count, goal, x, z, (flags & 1) != 0);
    }

    public static void flightState(int entityId, int state) {
        FlightClient.state(entityId, state);
    }

    public static void majin(int entityId, boolean on) {
        com.starkinhon.battlegroundsmod.client.fx.MajinMarkLayer.set(entityId, on);
    }

    public static void soulMoment(com.starkinhon.battlegroundsmod.network.ModPayloads.SoulMoment m) {
        com.starkinhon.battlegroundsmod.client.fx.DespertarFx.start(m);
    }

    public static void majinScene(int entityId, int scene, float dx, float dz) {
        com.starkinhon.battlegroundsmod.client.fx.MajinFx.scene(entityId, scene, dx, dz);
    }

    public static void nichirinBurn(int entityId, int wounds, int ticks, int neckTicks, int flags) {
        com.starkinhon.battlegroundsmod.client.fx.NichirinBurn.set(entityId, wounds, ticks, neckTicks, flags);
    }

    public static void flightKnock(net.minecraft.world.phys.Vec3 velocity, int ticks, boolean slam, float drag) {
        FlightClient.knock(velocity, ticks, slam, drag);
    }

    public static void airBlow(int entity, int target, int move, int ticks, int flags) {
        AirDuelClient.blow(entity, target, move, ticks, flags);
    }

    public static void airTrail(int entity, int face, java.util.List<net.minecraft.world.phys.Vec3> points) {
        AirDuelClient.trail(entity, face, points);
    }

    public static void airHold(int holder, int held, float start, boolean on) {
        AirDuelClient.hold(holder, held, start, on);
    }

    public static void airMove(int kind, int target, int ticks) {
        AirFightClient.move(kind, target, ticks);
    }

    public static void guardPose(int entityId, boolean on) {
        SkillAnimations.guard(entityId, on);
    }

    public static void guardHit(int entityId, int kind) {
        GuardAnim.hit(entityId, kind);
    }

    public static void guardMeter(float value) {
        GuardBar.set(value);
    }

    public static void gunbaiMeter(float value) {
        GuardBar.setGunbai(value);
    }

    public static void hitstop(int entityId, int ticks) {
        SkillAnimations.hold(entityId, ticks);
    }

    // Each skill's cutscene first looks for one made in the Editor de Cutscenes (client/cutscene); with none, the
    // hand-made one plays.
    public static void startFaceCutscene(int entityId, String skill, boolean awakened) {
        // Inside Gojo's domain only Gojo's moves show.
        if (!skill.startsWith("gojo.") && com.starkinhon.battlegroundsmod.client.fx.DomainScene.blocksCutscenes()) {
            return;
        }
        var player = Minecraft.getInstance().player;
        int watcher = player != null && player.getId() != entityId ? player.getId() : -1;
        if (CutscenePlayer.start(skill, entityId, watcher, false)) {
            return;
        }
        FaceCutscene.start(entityId, SkillSpecs.get(skill, CutsceneSpec.Holder.class, awakened).cutscene());
    }

    public static void screenShake(float strength, int ticks) {
        ScreenShake.sure(strength, ticks);
    }

    public static void meteorFall(String skill, boolean awakened, Vec3 start, Vec3 end, int delay, int fallTicks) {
        MeteorRenderer.start(skill, awakened, start, end, delay, fallTicks);
    }

    public static void ownedSound(int owner, net.minecraft.resources.ResourceLocation sound, Vec3 pos, float volume, float pitch, boolean screen,
            long seed) {
        com.starkinhon.battlegroundsmod.client.fx.SkillAudio.play(owner, sound, pos, volume, pitch, screen, seed);
    }

    // owner's move was cut off: its sounds stop and its effects fade out now.
    public static void stopOwnerFx(int owner) {
        com.starkinhon.battlegroundsmod.client.fx.SkillAudio.stop(owner);
        SkillEffects.stopOwner(owner);
    }

    public static void playEffects(String skill, boolean awakened, String momento, Vec3 pos, Vec3 dir, int entityId, int ticks, int owner) {
        SkillEffects.play(skill, awakened, momento, pos, dir, entityId, ticks, owner);
        if ("olhos".equals(momento)) {
            Aura.skillUsed(skill, entityId);
        } else if ("olhosLigar".equals(momento) || "olhosDesligar".equals(momento)) {
            Aura.skillEyes(skill, entityId, "olhosLigar".equals(momento), ticks);
        }
    }

    public static void susanooArm(int casterId, int targetId, int phase, int a, int b) {
        com.starkinhon.battlegroundsmod.client.fx.SusanooArm.update(casterId, targetId, phase, a, b);
    }

    public static void sukunaCut(net.minecraft.world.phys.Vec3 origin, net.minecraft.world.phys.Vec3 velocity, net.minecraft.world.phys.Vec3 span, float reach, int seed) {
        if (com.starkinhon.battlegroundsmod.client.fx.ult.Tinta.on()) {
            com.starkinhon.battlegroundsmod.client.fx.ult.TintaGolpes.tapa(origin, velocity, span, reach, seed);
            return;
        }
        com.starkinhon.battlegroundsmod.client.fx.DismantleRenderer.add(origin, velocity, span, reach, seed);
    }

    public static void sukunaSlash(com.starkinhon.battlegroundsmod.network.ModPayloads.SukunaSlash p) {
        if (com.starkinhon.battlegroundsmod.client.fx.ult.Tinta.on()) {
            com.starkinhon.battlegroundsmod.client.fx.ult.TintaGolpes.corte(p.origin(), p.dir(), p.across(), p.unit(), p.speed(), p.reach(), p.seed(), p.flags());
            return;
        }
        com.starkinhon.battlegroundsmod.client.fx.SukunaCutsRenderer.slash(p.origin(), p.dir(), p.across(), p.unit(), p.speed(), p.reach(), p.seed(),
                p.flags(), p.ground());
    }

    public static void sukunaBar(com.starkinhon.battlegroundsmod.network.ModPayloads.SukunaBar p) {
        if (com.starkinhon.battlegroundsmod.client.fx.ult.Tinta.on()) {
            com.starkinhon.battlegroundsmod.client.fx.ult.TintaGolpes.alvo(p.center(), p.dir(), p.len(), p.thick(), p.seed());
            return;
        }
        com.starkinhon.battlegroundsmod.client.fx.SukunaCutsRenderer.bar(p.center(), p.dir(), p.len(), p.thick(), p.shift(), p.skew(), p.rough(),
                p.s0(), p.s1(), p.seed(), p.star());
    }

    public static void sukunaWaffle(com.starkinhon.battlegroundsmod.network.ModPayloads.SukunaWaffle p) {
        if (com.starkinhon.battlegroundsmod.client.fx.ult.Tinta.on()) {
            com.starkinhon.battlegroundsmod.client.fx.ult.TintaGolpes.grade(p.origin(), p.dir(), p.up(), p.size(), p.above(), p.speed(), p.reach(), p.seed());
            return;
        }
        com.starkinhon.battlegroundsmod.client.fx.SukunaCutsRenderer.waffle(p.origin(), p.dir(), p.up(), p.size(), p.above(), p.speed(), p.reach(),
                p.seed());
    }

    public static void sukunaStar(com.starkinhon.battlegroundsmod.network.ModPayloads.SukunaStar p) {
        if (com.starkinhon.battlegroundsmod.client.fx.ult.Tinta.on()) {
            com.starkinhon.battlegroundsmod.client.fx.ult.TintaGolpes.acerto(p.pos(), p.golpe());
            return;
        }
        com.starkinhon.battlegroundsmod.client.fx.SukunaCutsRenderer.star(p.pos(), p.size(), p.seed());
    }

    // His own chant, only on his own screen. Without the ink (low quality, shader packs), the star each word had.
    public static void sukunaCanto(int etapa) {
        if (com.starkinhon.battlegroundsmod.client.fx.ult.Tinta.on()) {
            com.starkinhon.battlegroundsmod.client.fx.ult.Tinta.canto(etapa);
            return;
        }
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null && (etapa <= 2 || etapa == 4)) {
            var frente = net.minecraft.world.phys.Vec3.directionFromRotation(0, player.getYRot());
            var mao = player.position().add(frente.scale(0.45)).add(-frente.z * 0.25, 1.55, frente.x * 0.25);
            com.starkinhon.battlegroundsmod.client.fx.SukunaCutsRenderer.star(mao, etapa == 4 ? 2.6f : 0.8f + 0.35f * etapa, etapa * 31 + 7);
        }
    }

    public static void sukunaCravada(com.starkinhon.battlegroundsmod.network.ModPayloads.SukunaCravada p) {
        com.starkinhon.battlegroundsmod.client.fx.CravadaRenderer.event(p.entity(), p.kind(), p.ticks(), p.a(), p.b(), p.seed());
    }

    public static void sukunaClivar(com.starkinhon.battlegroundsmod.network.ModPayloads.SukunaClivar p) {
        com.starkinhon.battlegroundsmod.client.fx.ClivarRenderer.event(p.entity(), p.kind(), p.ticks(), p.a(), p.b(), p.seed());
    }

    public static void sukunaModel(float value) {
        com.starkinhon.battlegroundsmod.client.ModelBarHud.set(value);
    }

    public static void fuga(int casterId, int phase, net.minecraft.world.phys.Vec3 pos, net.minecraft.world.phys.Vec3 dir, float amount) {
        com.starkinhon.battlegroundsmod.client.fx.FugaRenderer.receive(casterId, phase, pos, dir, amount);
    }

    public static void shoulderCutscene(int casterId, int targetId, int ticks) {
        if (com.starkinhon.battlegroundsmod.client.fx.DomainScene.blocksCutscenes()) {
            return;
        }
        if (CutscenePlayer.start("madara.susanoo", casterId, targetId, false)) {
            return;
        }
        ShoulderCutscene.start(casterId, targetId, ticks);
    }

    public static void bopCutscene(com.starkinhon.battlegroundsmod.network.ModPayloads.BopCutscene move) {
        if (com.starkinhon.battlegroundsmod.client.fx.DomainScene.blocksCutscenes()) {
            return;
        }
        BopCutscene.lockLook(move);
        // The editor's shots point at fixed spots, made for the whole 12-block flight and the fall 9 blocks back on flat
        // ground: under a ceiling, against a wall or in the air they looked at nothing. There the hand-made one plays,
        // which follows the real spots.
        var tempos = com.starkinhon.battlegroundsmod.skill.DestructionBopSpec.get(move.awakened());
        net.minecraft.world.phys.Vec3 fall = move.origin().subtract(move.forward().scale(tempos.tapa().frente()));
        if (Math.abs(move.high().y - move.origin().y - tempos.peteleco().altura()) < 1.5 && fall.distanceTo(move.ground()) < 2
                && CutscenePlayer.start("bills.destruction_bop", move.casterId(), move.targetId(), false, move.origin(), move.forward())) {
            return;
        }
        BopCutscene.start(move);
    }

    public static void grabCutscene(int casterId, int targetId, boolean awakened, int impactTick,
            net.minecraft.world.phys.Vec3 origin, net.minecraft.world.phys.Vec3 forward) {
        if (com.starkinhon.battlegroundsmod.client.fx.DomainScene.blocksCutscenes()) {
            return;
        }
        if (CutscenePlayer.start("madara.agarrao", casterId, targetId, false)) {
            return;
        }
        GrabCutscene.start(casterId, targetId, awakened, impactTick, origin, forward);
    }

    public static void katonBall(int id, int casterId, int mode, Vec3 pos, Vec3 velocity, float radius, float maxRadius, int ticks) {
        com.starkinhon.battlegroundsmod.client.fx.KatonBallRenderer.update(id, casterId, mode, pos, velocity, radius, maxRadius, ticks);
    }

    // The Izanami turned time back: whatever skill effects were still showing never happened.
    public static void rewind() {
        // (the Izanami itself is what turns everything back: its scene goes on)
        var izanami = com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.guarda();
        com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.clear();
        SkillEffects.clear();
        MeteorRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.KatonBallRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.FugaRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.DismantleRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.SukunaCutsRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.ult.Tinta.clear();
        com.starkinhon.battlegroundsmod.client.fx.ClivarRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.CravadaRenderer.clear();
        com.starkinhon.battlegroundsmod.client.ModelBarHud.set(0);
        com.starkinhon.battlegroundsmod.client.fx.HakaiRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.EnergyRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.SphereRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.EsferaRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.BlackBoxRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.AzulRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.VermelhoRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.BlackFlashRenderer.clear();
        LimpBody.clear();
        com.starkinhon.battlegroundsmod.client.fx.SurraFx.clear();
        com.starkinhon.battlegroundsmod.client.fx.VoidFlashScene.clear();
        com.starkinhon.battlegroundsmod.client.fx.RoxoRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.AizenFx.clear();
        com.starkinhon.battlegroundsmod.client.fx.SwordFx.clear();
        com.starkinhon.battlegroundsmod.client.fx.PunchFxRenderer.clear();
        com.starkinhon.battlegroundsmod.client.fx.SubFx.clear();
        com.starkinhon.battlegroundsmod.client.x1.X1Client.limpa();
        com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.devolve(izanami);
    }

    public static void hideEntity(int entityId, int ticks) {
        Vanish.hide(entityId, ticks);
    }

    public static void ashDeath(int entityId) {
        AshDeath.start(entityId);
    }

    public static void hakaiCutscene(int casterId, int targetId, boolean awakened) {
        if (com.starkinhon.battlegroundsmod.client.fx.DomainScene.blocksCutscenes()) {
            return;
        }
        if (CutscenePlayer.start("bills.hakai", casterId, targetId, false)) {
            return;
        }
        HakaiCutscene.start(casterId, targetId, awakened);
    }

    public static void sukunaDomain(int casterId, net.minecraft.world.phys.Vec3 center, int mode, int a, int b, boolean part) {
        com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene.event(casterId, center, mode, a, b, part);
    }

    public static void sukunaOpen(com.starkinhon.battlegroundsmod.network.ModPayloads.SukunaOpen p) {
        com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.event(p);
    }

    public static void sukunaSlice(com.starkinhon.battlegroundsmod.network.ModPayloads.SukunaSlice p) {
        com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.slice(p);
    }

    public static void expansionDuel(int gojoId, int sukunaId, int mode, int a, int b, int c) {
        com.starkinhon.battlegroundsmod.client.fx.DuelScene.event(gojoId, sukunaId, mode, a, b, c);
    }

    public static void gojoDomain(int casterId, net.minecraft.world.phys.Vec3 center, boolean awakened, int mode, int other) {
        com.starkinhon.battlegroundsmod.client.fx.DomainScene.event(casterId, center, awakened, mode, other);
    }

    // The Colônia's barriers near the player (ColoniaDomeSync).
    public static void coloniaDomes(int[] flat) {
        com.starkinhon.battlegroundsmod.client.fx.ColoniaAirFx.setDomes(flat);
    }

    public static void soulCeremony(int entityId, int killerId, String power, int color, boolean full) {
        com.starkinhon.battlegroundsmod.client.fx.SoulCeremonyFx.start(entityId, killerId, power, color, full);
    }

    public static void soulCeremonyAnchor(int entityId, double x, double y, double z) {
        com.starkinhon.battlegroundsmod.client.fx.SoulCeremonyFx.anchor(entityId, x, y, z);
    }

    public static void soulCeremonyDrop(int entityId, int itemId) {
        com.starkinhon.battlegroundsmod.client.fx.SoulCeremonyFx.drop(entityId, itemId);
    }

    public static void hakaiDeath(int entityId, boolean awakened) {
        AshDeath.startHakai(entityId, awakened);
    }

    public static void esferaCutscene(int casterId, int targetId, boolean awakened) {
        if (com.starkinhon.battlegroundsmod.client.fx.DomainScene.blocksCutscenes()) {
            return;
        }
        // The cutscene approved with Stark on 2026-11-26 has its own camera (no Editor de Cutscenes on top of it).
        EsferaCutscene.start(casterId, targetId, awakened);
        com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.espaco(casterId, targetId);
    }

    public static void esferaFall(int targetId, Vec3 start, Vec3 lastHead, boolean awakened, int ticks) {
        // The Esfera da Destruição Planetária: the sun comes down from the sky on top of the target, until the server
        // says it landed (ticks 0); ticks is only the longest it can last, in case that word never comes.
        if (ticks <= 0) {
            com.starkinhon.battlegroundsmod.client.fx.EsferaRenderer.landed(targetId);
            return;
        }
        var spec = com.starkinhon.battlegroundsmod.skill.EsferaSpec.get(awakened);
        com.starkinhon.battlegroundsmod.client.fx.EsferaRenderer.ride(targetId, lastHead, ticks, (float) spec.esfera().fallRadius());
    }

    public static void eraseAttack(String skill, Vec3 pos, float radius) {
        com.starkinhon.battlegroundsmod.client.fx.HakaiRenderer.erase(skill, pos, radius);
    }

    public static void hakaiBall(int id, int mode, Vec3 pos, int targetId, float radius, boolean awakened) {
        com.starkinhon.battlegroundsmod.client.fx.HakaiRenderer.ball(id, mode, pos, targetId, radius, awakened);
    }

    public static void hakaiShot(Vec3 start, Vec3 velocity, int ticks, boolean awakened) {
        com.starkinhon.battlegroundsmod.client.fx.HakaiRenderer.shot(start, velocity, ticks, awakened);
    }

    public static void blackBox(int id, int mode, Vec3 base, Vec3 size, boolean awakened) {
        com.starkinhon.battlegroundsmod.client.fx.BlackBoxRenderer.box(id, mode, base, size, awakened);
    }

    public static void azulControl(boolean on) {
        com.starkinhon.battlegroundsmod.client.fx.AzulRenderer.control(on);
    }

    public static void azul(int id, int mode, Vec3 pos, float radius, float charge, int style) {
        com.starkinhon.battlegroundsmod.client.fx.AzulRenderer.orb(id, mode, pos, radius, charge, style);
    }

    public static void vermelho(int id, int owner, int mode, float charge, boolean flip) {
        com.starkinhon.battlegroundsmod.client.fx.VermelhoRenderer.orb(id, owner, mode, charge, flip);
    }

    public static void vermelhoBlast(Vec3 from, Vec3 dir, float range, float radius, float speed, float charge) {
        com.starkinhon.battlegroundsmod.client.fx.VermelhoRenderer.blast(from, dir, range, radius, speed, charge);
    }

    public static void voidFlash(int caster, Vec3 center) {
        com.starkinhon.battlegroundsmod.client.fx.VoidFlashScene.start(caster, center);
    }

    public static void blackFlash(int kind, int entity, Vec3 pos, Vec3 dir, float charge, int ticks) {
        if (kind / 10 == 2 && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.freeza()) {
            // Todo's: the new look (AtoTodo) draws it whole
            return;
        }
        com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.flash(kind, entity, pos, dir, charge);
        com.starkinhon.battlegroundsmod.client.fx.BlackFlashRenderer.event(kind, entity, pos, dir, charge, ticks);
    }

    public static void surra(com.starkinhon.battlegroundsmod.network.ModPayloads.Surra payload) {
        com.starkinhon.battlegroundsmod.client.fx.SurraFx.receive(payload);
    }

    public static void limp(int entity, int phase, int ticks, float strength) {
        LimpBody.event(entity, phase, ticks, strength);
    }

    public static void roxo(int id, int owner, int mode, int tick, float charge) {
        com.starkinhon.battlegroundsmod.client.fx.RoxoRenderer.orb(id, owner, mode, tick, charge);
    }

    public static void roxoShot(int id, int owner, Vec3 from, Vec3 dir, Vec3 motion, Vec3 size) {
        com.starkinhon.battlegroundsmod.client.fx.RoxoRenderer.shot(id, owner, from, dir, motion, size);
    }

    public static void roxoIrrestrito(Vec3 center, Vec3 size, Vec3 timing, int blast) {
        com.starkinhon.battlegroundsmod.client.fx.RoxoRenderer.irrestrito(center, size, timing, blast);
    }

    public static void ggMsg(int kind, int id, Vec3 pos, float[] f) {
        com.starkinhon.battlegroundsmod.client.fx.gg.GgFx.receive(kind, id, pos, f);
    }

    public static void jwMsg(int kind, int id, Vec3 pos, float[] f) {
        com.starkinhon.battlegroundsmod.client.fx.jw.JwFx.receive(kind, id, pos, f);
    }

    public static void jwArsenal(net.minecraft.nbt.CompoundTag data, boolean open) {
        com.starkinhon.battlegroundsmod.client.x1.Arsenal.receive(data, open);
    }

    public static void subFx(int tipo, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        int kind = tipo >= com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.ANTIGO ? tipo - com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.ANTIGO : tipo;
        if (kind != tipo && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.freeza()) {
            return;
        }
        if (id == com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet.SELO || id == com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet.SELO
                || id == com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet.SELO) {
            // an old effect of Freeza Poder Total's, of Hashirama's or of a Dragon Ball soul's: the new look has its own, only the shake of the ground stays
            id = 0;
            if (com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.freeza()) {
                if (kind == com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.SCREEN) {
                    com.starkinhon.battlegroundsmod.client.fx.ScreenFx.shakeOnly(() ->
                            com.starkinhon.battlegroundsmod.client.fx.SubFx.receive(kind, 0, pos, dir, a, 0, 0));
                    return;
                }
                if (kind != com.starkinhon.battlegroundsmod.combat.RuinNet.QUAKE) {
                    return;
                }
                b = 0;
            }
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.jj.NanamiNet.daCena(kind) && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.freeza()) {
            // Nanami's new look takes the place of all of his
            return;
        }
        if ((kind == com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.GUARD || kind == com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.DASH_TRAIL)
                && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.guarda(kind, id)) {
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.db.VegetaNet.daCena(kind) && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.guarda(kind, id)) {
            // Vegeta's new look draws these itself
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiNet.daCena(kind, a) && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.guarda(kind, id)) {
            // and Kakashi's these
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.nr.SasukeNet.daCena(kind) && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.sasuke(kind, id, pos, b, c)) {
            // and Sasuke's these
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.jj.InumakiNet.daCena(kind) && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.inumaki(kind, id, a)) {
            // and Inumaki's these
            return;
        }
        if (kind == com.starkinhon.battlegroundsmod.power.powers.sub.jj.Jj2Net.TODO_GRAY && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.freeza()
                || kind == com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.DASH_TRAIL && a > 0 && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.guarda(kind, id)) {
            // Todo's new look: his Black Flash takes the color out of the ground by itself, his dash has a wind of its own
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.jj.NobaraNet.daCena(kind) && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.nobara(kind, id, pos, dir, a, b, c)) {
            // and Nobara's nails, her doll and her thread
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.jj.MiwaNet.antigo(kind) && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.freeza()) {
            // Miwa's old ones: her new look has its own
            return;
        }
        if (com.starkinhon.battlegroundsmod.power.powers.sub.jj.ChosoNet.daCena(kind, c) && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.choso(kind, id, pos, dir, a, b, c)) {
            // and Choso's blood
            return;
        }
        com.starkinhon.battlegroundsmod.client.fx.SubFx.receive(kind, id, pos, dir, a, b, c);
    }

    public static void punchFx(int kind, int entityId, Vec3 pos, Vec3 dir, float a, float b) {
        com.starkinhon.battlegroundsmod.client.fx.PunchFxRenderer.receive(kind, entityId, pos, dir, a, b);
    }

    public static void swordFx(int kind, int entityId, Vec3 pos, Vec3 dir, float a, float b) {
        com.starkinhon.battlegroundsmod.client.fx.SwordFx.receive(kind, entityId, pos, dir, a, b);
    }

    public static void aizenFx(int kind, int entityId, Vec3 pos, Vec3 dir, float a, float b) {
        com.starkinhon.battlegroundsmod.client.fx.AizenFx.receive(kind, entityId, pos, dir, a, b);
    }

    public static void energyBall(int id, int mode, Vec3 pos, float radius, float grow, boolean small) {
        com.starkinhon.battlegroundsmod.client.fx.EnergyRenderer.ball(id, mode, pos, radius, grow, small);
    }

    public static void planetSphere(int id, int mode, Vec3 pos, float radius, boolean giant) {
        com.starkinhon.battlegroundsmod.client.fx.SphereRenderer.sphere(id, mode, pos, radius, giant);
    }

    public static void planetBlast(Vec3 pos, boolean awakened) {
        com.starkinhon.battlegroundsmod.client.fx.SphereRenderer.blast(pos, awakened);
    }

    public static void fala(int entityId, String text, int color1, int color2) {
        FalaRender.add(entityId, text, color1, color2);
    }

    public static void auraState(int entityId, String power) {
        Aura.state(entityId, power);
        com.starkinhon.battlegroundsmod.client.fx.Warm.soul(power);
    }

    public static void outfitState(int entityId, String power) {
        com.starkinhon.battlegroundsmod.client.outfit.Outfits.set(entityId, power);
    }

    public static void soulSkinState(int entityId, String power) {
        com.starkinhon.battlegroundsmod.client.SoulSkins.set(entityId, power);
    }

    public static void sheathState(int entityId, boolean carrying, boolean drawn, boolean stretched, boolean gourd) {
        com.starkinhon.battlegroundsmod.client.outfit.Sheaths.set(entityId, carrying, drawn, stretched);
        com.starkinhon.battlegroundsmod.client.outfit.GourdLayer.set(entityId, gourd);
    }

    public static void openChallenges(String universe) {
        Minecraft.getInstance().setScreen(new ChallengeScreen(universe));
    }

    public static void openPowerSelect() {
        Minecraft.getInstance().setScreen(new PowerSelectScreen());
    }

    // The one-use Livro das Almas (item/SoulBookOnceItem): the same book with every soul open.
    public static void openPowerSelectOnce() {
        PowerSelectScreen.openOnce();
    }

    // Makima: the wheel of the mobs she keeps (C held) or the Ritual's sheet (B).
    public static void makimaOpen(int kind, int count, java.util.List<String> entries) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        if (kind == 0) {
            mc.setScreen(new com.starkinhon.battlegroundsmod.client.x1.MakimaWheel(count, entries));
        } else {
            mc.setScreen(new com.starkinhon.battlegroundsmod.client.x1.MakimaSheet(count, entries));
        }
    }
}
