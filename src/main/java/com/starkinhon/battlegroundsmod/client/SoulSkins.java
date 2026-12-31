// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

// Aparência da Alma (Stark 2026-11-29): a player wears the skin of their soul, the same one the soul's boss uses (Bills,
// Madara...). Off by default, toggled in the Livro das Almas under the outfit. Who wears it comes from the server
// (SoulSkinState), so everyone in the world sees it. The swap is done in AbstractClientPlayer.getSkin
// (mixin/AbstractClientPlayerMixin): the game then picks the slim or wide renderer, the first person hand and every
// effect that reads the skin (Boundman, the Luffy tone...) on its own. The 3D outfit (Madara, Bills) is a layer drawn
// over it, so it stays on top. It also takes the place of a Customizable Player Models model while it is on
// (mixin/CpmPlayerMixin, Stark 2026-12-25).
public final class SoulSkins {
    // power id -> the skin's texture name (textures/entity/<name>.png) and whether it has slim (3 px) arms, the same as
    // the boss renderers (BattlegroundsModClient.onRegisterRenderers)
    private record Look(String texture, boolean slim) {
    }

    private static final Map<String, Look> LOOKS = new HashMap<>();
    static {
        // divine souls
        look("uchiha_ghost", "madara", true);
        look("destruction_god", "bills", true);
        look("strongest", "gojo", true);
        look("moon_demon", "kokushibo", false);
        look("sukuna", "sukuna", true);
        look("rubber_boy", "joy_boy", true);
        look("one_punch", "saitama", true);
        look("shigaraki", "shigaraki", false);
        look("makima", "makima", true);
        look("manipulator", "aizen", false);
        look("pain", "pain", true);
        look("barbanegra", "barbanegra", false);
        look("gilgamesh", "gilgamesh", true);
        look("jinwoo", "jinwoo", true);
        // sub-souls
        look("byakuya", "byakuya", false);
        look("rukia", "rukia", true);
        look("goku", "goku", false);
        look("vegeta", "vegeta", false);
        look("freeza", "freeza", false);
        look("piccolo", "piccolo", false);
        look("kame", "kame", false);
        look("kuririn", "kuririn", true);
        look("naruto", "naruto", true);
        look("sasuke", "sasuke", true);
        look("kakashi", "kakashi", true);
        look("gaara", "gaara", false);
        look("shikamaru", "shikamaru", true);
        look("ino", "ino", true);
        look("itadori", "itadori", true);
        look("choso", "choso", true);
        look("nanami", "nanami", true);
        look("nobara", "nobara", true);
        look("todo", "todo", false);
        look("inumaki", "inumaki", true);
        look("miwa", "miwa", true);
        // the end game bosses' souls, for whoever gets to hold one
        look("hashirama", "hashirama", true);
        look("freeza_total", "freeza_total", true);
        look("toji", "toji", false);
    }
    // the Saitama in Serious Mode, like his boss (SaitamaRenderer): wide arms
    private static final Look SAITAMA_SERIO = new Look("saitama_serio", false);
    // the Joy Boy in Gear 5 (Nika), like his boss (JoyBoyRenderer): the white G5 skin, slim like joy_boy
    private static final Look JOY_BOY_G5 = new Look("joy_boy_g5", true);

    // Inumaki with his collar down off his mouth, while he speaks
    private static final Look INUMAKI_BOCA = new Look("inumaki_boca", true);

    // entity id -> the power whose skin they wear
    private static final Map<Integer, String> WORN = new HashMap<>();
    // the swapped skin last made for each player, kept while the real skin and the look stay the same
    private static final Map<Integer, Object[]> CACHE = new HashMap<>();

    private SoulSkins() {
    }

    private static void look(String power, String texture, boolean slim) {
        LOOKS.put(power, new Look(texture, slim));
    }

    // Does this soul have a skin to wear?
    public static boolean exists(String power) {
        return power != null && LOOKS.containsKey(power);
    }

    // The skin of this soul and whether its arms are slim, for the figure in the Livro das Almas.
    public static ResourceLocation texture(String power) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/" + LOOKS.get(power).texture() + ".png");
    }

    public static boolean slim(String power) {
        return LOOKS.get(power).slim();
    }

    public static void set(int entityId, String power) {
        if (power == null || power.isEmpty()) {
            WORN.remove(entityId);
        } else {
            WORN.put(entityId, power);
        }
        CACHE.remove(entityId);
    }

    // Is the local player wearing their soul's skin?
    public static boolean selfOn() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && WORN.containsKey(minecraft.player.getId());
    }

    // Is this player drawn with their soul's skin right now? (For mixin/CpmPlayerMixin. CPM also asks from its loading threads,
    // where the answer is no.)
    public static boolean wearing(UUID uuid) {
        if (WORN.isEmpty() || uuid == null || !RenderSystem.isOnRenderThread()) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.level == null ? null : minecraft.level.getPlayerByUUID(uuid);
        return player != null && exists(WORN.get(player.getId()));
    }

    // Asks the server to put the soul's skin on or take it off. Shown at once here; the server confirms to everyone.
    public static void toggleSelf(String power) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        boolean on = !selfOn();
        set(minecraft.player.getId(), on ? power : "");
        PacketDistributor.sendToServer(new ModPayloads.ToggleSoulSkin(on));
    }

    public static void clear() {
        WORN.clear();
        CACHE.clear();
    }

    // The skin to draw for this player: the soul's while they wear it, else their own (the one passed in).
    public static PlayerSkin swap(AbstractClientPlayer player, PlayerSkin own) {
        if (WORN.isEmpty() || own == null) {
            return own;
        }
        String power = WORN.get(player.getId());
        Look look = power == null ? null : LOOKS.get(power);
        if (look == null) {
            return own;
        }
        if (look.texture().equals("saitama") && com.starkinhon.battlegroundsmod.client.fx.OpmFx.isSerious(player)) {
            look = SAITAMA_SERIO;
        } else if (look.texture().equals("joy_boy") && com.starkinhon.battlegroundsmod.client.fx.LuffyFx.isGear5(player)) {
            look = JOY_BOY_G5;
        } else if (look.texture().equals("inumaki") && com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.gola(player.getId())) {
            look = INUMAKI_BOCA;
        }
        Object[] cached = CACHE.get(player.getId());
        if (cached != null && cached[0] == own && cached[1] == look) {
            return (PlayerSkin) cached[2];
        }
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/" + look.texture() + ".png");
        PlayerSkin skin = new PlayerSkin(texture, null, own.capeTexture(), own.elytraTexture(),
                look.slim() ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE, own.secure());
        CACHE.put(player.getId(), new Object[] {own, look, skin});
        return skin;
    }
}
