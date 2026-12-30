// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import com.starkinhon.battlegroundsmod.combat.Capture;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.power.powers.DomainSpace;
import com.starkinhon.battlegroundsmod.power.powers.luffy.Luffy;
import com.starkinhon.battlegroundsmod.power.powers.luffy.VindaLua;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Lua;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// Joy Boy, the Luffy boss (Stark, 2026-11-12, thread "Adicionar os 4 bosses novos"): tier 2, the Garoto Borracha soul.
// Two fights in one (Stark 2026-12-29). First only the Gears 2 to 4. Beaten, he doesn't die: he lies there, and then comes
// the Gear 5, for good and with his life full, landing on them as the Giant. The second time he dies like anyone.
// (JoyBoyTactics; tuning in souls_bosses/joy_boy.json).
public class JoyBoyEntity extends SoulBoss {
    // the longest he waits for the move that beat him to let go of him
    private static final int ESPERA = 100;
    // how far he looks for solid ground to lie on
    private static final int PERTO = 24;
    // how far from him the mobs go while he lies there
    private static final double LONGE_DELE = 8;
    // Before the Gear 5 he is a very strong SubAlma, not a divine soul (Stark 2026-12-29: a second life made the whole fight too
    // much; "menos vida, pra ser mais rapido de matar, e um pouco menos d dano"). His share of a divine boss's life and damage.
    // (Stark 2026-12-30, after 264 fights against the divine bosses: beaten down here, giving it back in the Gear 5.)
    private static final double VIDA_ANTES = .35;
    private static final float DANO_ANTES = .5f;
    private JoyBoyTactics tactics;
    private boolean segunda;
    // beaten, until the second fight starts: waiting for what beat him to let go of him, and then the scene itself
    private boolean caido, emCena;
    private int espera, caidoHa;
    private LivingEntity quem;
    // there was no sky for the Giant: he owes it
    private boolean deve;

    public JoyBoyEntity(EntityType<? extends JoyBoyEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public BossTactics tactics() {
        if (tactics == null) {
            tactics = new JoyBoyTactics(this);
        }
        return tactics;
    }

    @Override
    public String bossId() {
        return "joy_boy";
    }

    // He is in the second fight: the Gear 5 doesn't end.
    public boolean segunda() {
        return segunda;
    }

    // Not in the Modo X1 (a round is one life) nor raised by Makima: there he has the drums at a quarter of his life.
    public boolean temSegunda() {
        return !x1() && puppetOwner() == null && !introPlain && introFace == null;
    }

    private boolean antes() {
        return !segunda && temSegunda();
    }

    @Override
    protected double partVida() {
        return antes() ? VIDA_ANTES : 1;
    }

    @Override
    public float partDano() {
        return antes() ? DANO_ANTES : 1;
    }

    @Override
    public boolean staged() {
        return super.staged() || caido;
    }

    // The first time is not a death: nothing that counts deaths hears of it. (What kills anything, the void and the Hakai,
    // still does.)
    @Override
    public void die(DamageSource source) {
        if (level() instanceof ServerLevel && !segunda && temSegunda() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            setHealth(1);
            if (!caido) {
                caido = true;
                emCena = false;
                espera = 0;
                caidoHa = 0;
                quem = source.getEntity() instanceof LivingEntity e && e != this ? e : getTarget();
                // beaten inside an expansion: it breaks, and all of them are back in the world for what comes
                DomainSpace.quebra(this);
                if (quem != null) {
                    // (or he was thrown out of it, or never got in, and whoever beat him is still up there)
                    DomainSpace.quebra(quem);
                }
            }
            return;
        }
        super.die(source);
    }

    // Beaten the first time, nothing else touches him until he is back (only what kills anything does).
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return caido && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    // Beaten and lying there: nobody has a fight with him until he is back (Stark 2026-12-29: the mob that beat him stood on
    // top of him before the scene).
    public boolean caido() {
        return caido;
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return !caido && super.canBeSeenAsEnemy();
    }

    // The mobs that were at him let him go, and whoever stands over him walks off (a hop, if walking doesn't get it out).
    private void larguem(ServerLevel level) {
        for (Mob m : level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(64), m -> m != this && m.isAlive())) {
            if (m.getTarget() == this) {
                m.setTarget(null);
                m.getNavigation().stop();
            }
            Vec3 d = new Vec3(m.getX() - getX(), 0, m.getZ() - getZ());
            double l = d.length();
            if (l > LONGE_DELE - 1 || Math.abs(m.getY() - getY()) > 5 || m.isNoAi() || Freeze.isFrozen(m) || !m.onGround() || ocupado(m)) {
                continue;
            }
            d = l < .3 ? getLookAngle().multiply(-1, 0, -1).add(.01, 0, 0).normalize() : d.scale(1 / l);
            if (l < 3.5 && caidoHa % 30 == 0) {
                m.setDeltaMovement(d.x * .55, .42, d.z * .55);
                m.hasImpulse = true;
            } else if (m.getNavigation().isDone()) {
                Vec3 p = position().add(d.scale(LONGE_DELE));
                m.getNavigation().moveTo(p.x, m.getY(), p.z, 1);
            }
        }
    }

    private static boolean ocupado(Mob m) {
        return m instanceof SoulBoss b && b.powerData().busyTicks > 0;
    }

    // A round over (Modo X1): the next one starts from the first fight.
    public void esquece() {
        segunda = false;
        caido = false;
        emCena = false;
        deve = false;
    }

    public boolean deveGigante() {
        return deve;
    }

    public void pagouGigante() {
        deve = false;
    }

    // The second fight: life full, nothing of the first one left on him.
    public void levanta() {
        segunda = true;
        refazVida();
        setHealth(getMaxHealth());
        limpa();
        java.util.Arrays.fill(powerData().cooldowns, 0);
        powerData().busyTicks = 0;
    }

    private void limpa() {
        for (MobEffectInstance e : java.util.List.copyOf(getActiveEffects())) {
            if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                removeEffect(e.getEffect());
            }
        }
        powerData().realStunUntil = 0;
        clearFire();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level) || !isAlive()) {
            return;
        }

        if (caido) {
            // (once their view is on the moon the scene has whoever it is for)
            if (++caidoHa % 5 == 0 && (!emCena || caidoHa < Lua.SOBE)) {
                larguem(level);
            }
            if (!emCena) {
                cai(level);
            }
        } else if (segunda && tickCount % 20 == 0 && !Luffy.g5(this)) {
            // (back from a save, or something took it off him)
            Luffy.gear5(this, level);
        }
    }

    // He falls to the ground, once nothing holds him (or it took too long, and then nothing does any more).
    private void cai(ServerLevel level) {
        espera++;
        getNavigation().stop();
        boolean tarde = espera >= ESPERA;
        if (!tarde && (DomainSpace.caught(this) || quem != null && quem.isAlive() && DomainSpace.caught(quem) || !sceneFree())) {
            return;
        }
        if (tarde) {
            if (DomainSpace.caught(this)) {
                DomainSpace.release(this, true);
            }
            Capture.take(this);
            Freeze.freeAll(this);
        }
        boolean fora = isInWater() || isInLava() || !onGround() && !firme(level, BlockPos.containing(position()), 40);
        if (!onGround() && !fora && !tarde) {
            return;
        }
        if (fora || !onGround()) {
            Vec3 p = chao(level, position());
            if (p == null && quem != null && quem.level() == level) {
                p = chao(level, quem.position());
            }
            if (p != null) {
                teleportTo(p.x, p.y, p.z);
            }
        }
        limpa();
        setDeltaMovement(Vec3.ZERO);
        emCena = true;
        if (quem == null || !quem.isAlive() || quem.level() != level) {
            quem = getTarget();
        }
        VindaLua.comeca(this, level, quem, gigante -> {
            caido = false;
            emCena = false;
            deve = !gigante;
            if (quem instanceof Mob m && m.isAlive() && m.getTarget() == null) {
                m.setTarget(this);
            }
            quem = null;
        });
    }

    private static boolean firme(ServerLevel level, BlockPos p, int fundo) {
        for (int i = 0; i <= fundo; i++) {
            BlockPos q = p.below(i);
            if (!level.getFluidState(q).isEmpty()) {
                return false;
            }
            if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    // The nearest place with solid ground and room for him.
    private static Vec3 chao(ServerLevel level, Vec3 de) {
        BlockPos c = BlockPos.containing(de);
        for (int r = 0; r <= PERTO; r++) {
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z += Math.abs(x) == r ? 1 : Math.max(1, 2 * r)) {
                    for (int y = 0; y < 60; y++) {
                        // his own height first, then below it, a little above it
                        BlockPos q = c.offset(x, y < 48 ? -y : y - 47, z);
                        if (!level.isLoaded(q)) {
                            break;
                        }
                        if (!level.getBlockState(q.below()).getCollisionShape(level, q.below()).isEmpty() && livre(level, q) && livre(level, q.above())) {
                            return Vec3.atBottomCenterOf(q);
                        }
                    }
                }
            }
        }
        return null;
    }

    private static boolean livre(ServerLevel level, BlockPos q) {
        return level.getFluidState(q).isEmpty() && level.getBlockState(q).getCollisionShape(level, q).isEmpty();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("SegundaFase", segunda);
        tag.putBoolean("SegundaFaseVindo", caido);
        tag.putBoolean("SegundaFaseDeve", deve);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        segunda = tag.getBoolean("SegundaFase");
        deve = tag.getBoolean("SegundaFaseDeve");
        if (tag.getBoolean("SegundaFaseVindo")) {
            // a scene cut off by a save ends as if it had played
            segunda = true;
            deve = true;
            setHealth(getMaxHealth());
        }
    }
}
