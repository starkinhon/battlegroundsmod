package com.starkinhon.battlegroundsmod.port;

import java.util.UUID;

import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

// Port 1.20.1: o PlayerSkin da 1.21 (textura + modelo). No 1.20.1 a skin é só a textura e o nome do modelo.
public record PlayerSkin(ResourceLocation texture, String textureUrl, ResourceLocation capeTexture, ResourceLocation elytraTexture,
        Model model, boolean secure) {

    public enum Model {
        SLIM("slim"),
        WIDE("default");

        private final String id;

        Model(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }

        public static Model byName(String name) {
            return "slim".equals(name) ? SLIM : WIDE;
        }
    }

    public static PlayerSkin of(AbstractClientPlayer player) {
        return new PlayerSkin(player.getSkinTextureLocation(), null, player.getCloakTextureLocation(),
                player.getElytraTextureLocation(), Model.byName(player.getModelName()), true);
    }

    public static PlayerSkin of(PlayerInfo info) {
        return new PlayerSkin(info.getSkinLocation(), null, info.getCapeLocation(), info.getElytraLocation(),
                Model.byName(info.getModelName()), true);
    }

    public static PlayerSkin byDefault(UUID id) {
        return new PlayerSkin(DefaultPlayerSkin.getDefaultSkin(id), null, null, null,
                Model.byName(DefaultPlayerSkin.getSkinModelName(id)), true);
    }
}
