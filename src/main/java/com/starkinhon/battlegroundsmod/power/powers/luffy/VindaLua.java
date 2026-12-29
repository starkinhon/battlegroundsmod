// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy;

import java.util.function.Consumer;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.boss.JoyBoyEntity;
import com.starkinhon.battlegroundsmod.combat.BlockRules;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.combat.Intangible;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.luffy.LuffyG5.Golpe;
import com.starkinhon.battlegroundsmod.power.powers.DomainSpace;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

// The Joy Boy boss beaten the first time (Stark 2026-12-29, golpes/lua.js): he lies there smoking, a slow drum, the sky goes
// dark and the moon comes out; whoever beat him has their view taken up to it, he goes by laughing in front of it, comes
// back a Giant, the clouds open and he comes down on them foot first. The rules only: the picture is client/fx/ult/G5Lua.
public final class VindaLua {
    // how much rock he goes through to get to somebody down in a cave
    private static final int GROSSO = 48;
    private static final double POCO = 7, LONGE = 96;

    private VindaLua() {
    }

    // fim is told if he came down as the Giant (true) or just gets up where he was.
    public static void comeca(JoyBoyEntity chefe, ServerLevel level, LivingEntity primeiro, Consumer<Boolean> fim) {
        new Cena(chefe, level, primeiro, fim).roda();
    }

    private static final class Cena {
        final JoyBoyEntity chefe;
        final ServerLevel level;
        final Consumer<Boolean> fim;
        final Golpe g;
        final Vec3 pes, rumo;
        LivingEntity alvo;
        // whoever has their view on the moon, and what holds them meanwhile
        LivingEntity preso;
        Runnable livraCorpo, livraDano;
        // where the scene is seen from; the way he comes down, once he knows on what
        Vec3 olho;
        Subida v;
        Lua.Mergulho desce;
        LivingEntity chato;
        boolean acabou, quebra;

        Cena(JoyBoyEntity chefe, ServerLevel level, LivingEntity primeiro, Consumer<Boolean> fim) {
            this.chefe = chefe;
            this.level = level;
            this.fim = fim;
            alvo = primeiro;
            pes = chefe.position();
            Vec3 d = alvo == null ? Vec3.ZERO : alvo.position().subtract(pes);
            d = new Vec3(d.x, 0, d.z);
            rumo = d.lengthSqr() < .04 ? SubCommon.flat(chefe.getLookAngle()) : d.normalize();
            olho = pes.add(rumo.scale(Lua.LONGE)).add(0, Lua.OLHO, 0);
            quebra = BlockRules.canBreak(level);
            g = new Golpe(chefe, level, LuffyG5.GLUA);
            g.alvo = alvo;
        }

        void roda() {
            Luffy.turnOff(chefe, level);
            g.vai(rumo, 0, Lua.ANDA + 20, 0, this::onde);
            Tasks.add(age -> {
                if (acabou) {
                    return true;
                }
                if (!chefe.isAlive() || chefe.isRemoved() || !g.guard.power().equals(chefe.getData(ModAttachments.POWER).power)) {
                    acaba(false, false);
                    return true;
                }
                return passo(age);
            }, () -> acaba(false, true));
        }

        // where the game has him: lying there; then up beside the view of it; then on the ground
        private Vec3 onde(int age) {
            if (age < Lua.SUMIU) {
                return pes;
            }
            if (v != null && age >= Lua.PISOU) {
                return v.fica();
            }
            return olho.add(rumo.scale(-6)).add(0, 6, 0);
        }

        private boolean vivo(LivingEntity e) {
            return e != null && e.isAlive() && !e.isRemoved() && e.level() == level && !e.isSpectator();
        }

        private boolean passo(int age) {
            PowerData data = chefe.getData(ModAttachments.POWER);
            data.noFallTicks = Math.max(data.noFallTicks, 200);
            chefe.resetFallDistance();
            if (age < Lua.MERG && !vivo(alvo)) {
                solta();
                alvo = outro();
                if (alvo == null) {
                    acaba(false, true);
                    return true;
                }
            }
            if (age <= Lua.SOBE && age % 5 == 0 && DomainSpace.caught(alvo)) {
                // (their own expansion, or one they were taken into meanwhile: the moon is out here)
                DomainSpace.quebra(alvo);
            }
            sons(age);
            if (age == Lua.SOBE && !mostra()) {
                // (the Nether and the like: no moon to look at)
                acaba(false, true);
                return true;
            }
            if (age == Lua.SUMIU) {
                // from here on he is the Gear 5 in white, only nobody sees him yet
                SubNet.send(level, SubNet.LUFFY_G5, chefe.getId(), olho, Vec3.ZERO, 1, 12000, 1);
            }
            if (age == Lua.PASSOU && !alcanca(alvo.position())) {
                // nothing gets through to them: he just gets up (and is the Giant when they are out in the open)
                acaba(false, true);
                return true;
            }
            if (age == Lua.MERG && !mira()) {
                acaba(false, true);
                return true;
            }
            if (v == null) {
                return false;
            }
            if (quebra && age <= Lua.PISOU) {
                fura(age);
            }
            if (age == Lua.PISOU) {
                chato = Gigante.pisa(g, v, quebra);
            }
            if (age == Lua.PISOU + Gigante.CHATO && vivo(chato)) {
                LuffyMoves.launch(level, chefe, chato, v.rumo.scale(1.5).add(0, 1.3, 0));
            }
            if (age < Lua.ANDA) {
                return false;
            }
            acabou = true;
            Gigante.Run run = Gigante.RUNS.get(chefe);
            Freeze.freeOwn(chefe);
            Gigante.assenta(chefe, level, v.fica());
            g.livra();
            if (run != null) {
                run.armored = false;
                run.ate = level.getGameTime() + Gigante.dura(chefe);
                Gigante.limpa(chefe, level, run);
                Gigante.reina(chefe, level, run, g.guard.power());
            }
            fim.accept(true);
            return true;
        }

        // Somebody else of the fight, when whoever it was for is gone.
        private LivingEntity outro() {
            LivingEntity e = chefe.getTarget();
            if (vivo(e)) {
                return e;
            }
            ServerPlayer melhor = null;
            for (ServerPlayer p : level.players()) {
                if (vivo(p) && !p.isCreative() && p.distanceTo(chefe) < LONGE && (melhor == null || p.distanceTo(chefe) < melhor.distanceTo(chefe))) {
                    melhor = p;
                }
            }
            return melhor;
        }

        // Their view goes up to the moon: from where they stand, or from over the ground when they are under it. False =
        // there is no sky over them at all.
        private boolean mostra() {
            if (DomainSpace.caught(alvo) || !level.dimensionType().hasSkyLight() || level.dimensionType().hasCeiling()) {
                return false;
            }
            olho = Lua.mirante(alvo.getEyePosition(), rumo, (x, z) -> level.hasChunk(x >> 4, z >> 4) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) : Integer.MIN_VALUE);
            preso = alvo;
            Vec3 aqui = alvo.position();
            SubNet.send(level, SubNet.LUFFY_G5_MARCA, chefe.getId(), olho, rumo, LuffyG5.LUA, alvo.getId(), Lua.SOBE);
            // facing the moon: when their own view comes back he is right there, on his way down
            Freeze.face(alvo, (float) Math.toDegrees(Math.atan2(-rumo.z, -rumo.x)) - 90, -24);
            livraCorpo = Freeze.hold(alvo, Lua.MERG - Lua.SOBE, a -> aqui);
            livraDano = Intangible.shield(alvo, Lua.MERG - Lua.SOBE);
            return true;
        }

        private void solta() {
            if (livraCorpo != null) {
                livraCorpo.run();
                livraDano.run();
                livraCorpo = livraDano = null;
            }
            preso = null;
        }

        private static boolean teto(ServerLevel level, BlockPos p, BlockState s) {
            return !s.isAir() && !s.is(Blocks.BARRIER) && !(s.getBlock() instanceof LeavesBlock) && !s.getCollisionShape(level, p).isEmpty();
        }

        // Can he get to that place from the sky?
        private boolean alcanca(Vec3 p) {
            BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos();
            int n = 0, alto = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(p.x), Mth.floor(p.z));
            for (int y = Mth.floor(p.y) + 2; y <= alto; y++) {
                b.set(p.x, y, p.z);
                BlockState s = level.getBlockState(b);
                if (!teto(level, b, s)) {
                    continue;
                }
                if (!quebra || s.getDestroySpeed(level, b) < 0 || ++n > GROSSO) {
                    return false;
                }
            }
            return true;
        }

        // The one moment he chooses: from here on they can walk again, and get out from under the foot.
        private boolean mira() {
            Vec3 p = alvo.position();
            BlockPos.MutableBlockPos b = new BlockPos.MutableBlockPos();
            for (int i = 0; i < 40; i++) {
                // (up in the air: the ground under them)
                b.set(p.x, p.y - .1 - i, p.z);
                if (teto(level, b, level.getBlockState(b))) {
                    p = new Vec3(p.x, i == 0 ? p.y : b.getY() + 1, p.z);
                    break;
                }
            }
            solta();
            if (!alcanca(p)) {
                return false;
            }
            v = new Subida(pes, rumo, Subida.ALTO);
            int fundo = quebra ? Gigante.fundo(level, p, (int) Gigante.FUNDO) : 0;
            v.mira(p, rumo, p.y - fundo);
            desce = new Lua.Mergulho(olho, rumo, p, v.solo);
            SubNet.send(level, SubNet.LUFFY_G5_MARCA, chefe.getId(), p, rumo, LuffyG5.LUGAR, fundo > 0 ? 2 + fundo : Gigante.TRAVOU, Lua.MERG);
            chefe.levanta();
            Luffy.nasce(chefe, level, true);
            Gigante.Run run = new Gigante.Run();
            run.armored = true;
            Gigante.RUNS.put(chefe, run);
            Gigante.cresce(chefe, true);
            return true;
        }

        // The way of the foot opens in front of it, when there is ground over them.
        private void fura(int age) {
            double a = Lua.anda(age), z = Lua.anda(age + 1.5);
            Vec3 de = desce.pe(a), ate = desce.pe(z);
            if (level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(ate.x), Mth.floor(ate.z)) < ate.y - POCO) {
                return;
            }
            double l = Math.max(.001, de.distanceTo(ate));
            BlockPos lo = BlockPos.containing(Math.min(de.x, ate.x) - POCO, Math.min(de.y, ate.y) - 2, Math.min(de.z, ate.z) - POCO),
                    hi = BlockPos.containing(Math.max(de.x, ate.x) + POCO, Math.max(de.y, ate.y) + POCO + 4, Math.max(de.z, ate.z) + POCO);
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) {
                BlockState s = level.getBlockState(q);
                if (s.isAir() || BlockRules.keeps(s) || s.getDestroySpeed(level, q) < 0 || q.getY() < v.alvo.y) {
                    continue;
                }
                Vec3 c = Vec3.atCenterOf(q);
                double u = Mth.clamp(c.subtract(de).dot(ate.subtract(de)) / (l * l), 0, 1);
                double r = POCO - 1.2 * ((q.getX() * 31 + q.getY() * 17 + q.getZ() * 13 & 7) / 7.0);
                if (c.distanceToSqr(de.lerp(ate, u)) < r * r) {
                    BlockRules.air(level, q.immutable());
                }
            }
        }

        private void sons(int age) {
            Vec3 aqui = age < Lua.SUMIU ? Luffy.body(chefe) : olho;
            for (int i = 0; i < Lua.TUM.length; i++) {
                if (age == Lua.TUM[i]) {
                    g.som(age < Lua.SUMIU && alvo != null ? alvo.getEyePosition() : aqui, ModSounds.LUFFY_TAMBOR, Math.min(1, .7f + .1f * i));
                }
            }
            switch (age) {
                case 15 -> g.som(aqui, ModSounds.LUFFY_MERGULHO_VOLTA, .7f);
                case 67 -> g.som(aqui, ModSounds.LUFFY_FUMACA, .5f);
                case 232 -> g.som(aqui, ModSounds.LUFFY_RISADA_LUA, 1);
                case 344 -> g.som(aqui, ModSounds.LUFFY_BATE_MOLA, .5f);
                case 364, 375, 386 -> g.som(aqui, ModSounds.LUFFY_FUSEN_ENCHE, age == 364 ? .5f : age == 375 ? .7f : .9f);
                case 388 -> g.som(aqui, ModSounds.LUFFY_RISADA_GIGANTE, 1);
                case 394 -> g.som(aqui, ModSounds.LUFFY_BATE_MOLA, .6f);
                case 414 -> g.som(aqui, ModSounds.LUFFY_PALMA_SOLTA, 1);
                case 423 -> g.som(aqui, ModSounds.LUFFY_BAJRANG_SOLTA, .9f);
                default -> {
                }
            }
        }

        // Cut short, or he never comes down: he is up where he fell.
        private void acaba(boolean gigante, boolean vive) {
            if (acabou) {
                return;
            }
            acabou = true;
            solta();
            Gigante.Run run = Gigante.RUNS.get(chefe);
            if (run != null) {
                Gigante.acaba(chefe, run);
            }
            SubNet.send(level, SubNet.LUFFY_G5_MARCA, chefe.getId(), olho, rumo, LuffyG5.FICOU, 0, 0);
            Freeze.freeOwn(chefe);
            g.livra();
            if (vive) {
                chefe.teleportTo(pes.x, pes.y, pes.z);
                chefe.levanta();
                if (!Luffy.g5(chefe)) {
                    Luffy.gear5(chefe, level);
                }
                fim.accept(false);
            }
        }
    }
}
