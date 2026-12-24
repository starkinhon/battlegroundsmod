// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

// Gilgamesh (Fate), the challenger of Uruk (Stark 2026-12-24): uses the whole kit (power/powers/gilgamesh). Fights in the
// Book of Challenges and the Dungeon; also /summon soulsbattlegrounds:gilgamesh. Its fighting: GilgameshTactics and
// data/souls_bosses/gilgamesh.json.
public class GilgameshEntity extends SoulBoss {
    // He lost his patience (GilgameshTactics.stage): the arms uncross (client/StancePoses).
    private static final EntityDataAccessor<Boolean> CRUEL = SynchedEntityData.defineId(GilgameshEntity.class, EntityDataSerializers.BOOLEAN);

    private GilgameshTactics tactics;

    public GilgameshEntity(EntityType<? extends GilgameshEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CRUEL, false);
    }

    public boolean cruel() {
        return entityData.get(CRUEL);
    }

    void cruel(boolean value) {
        entityData.set(CRUEL, value);
    }

    @Override
    public BossTactics tactics() {
        if (tactics == null) {
            tactics = new GilgameshTactics(this);
        }
        return tactics;
    }

    @Override
    public String bossId() {
        return "gilgamesh";
    }
}
