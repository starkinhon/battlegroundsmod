package net.neoforged.neoforge.client.gui;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

// Port 1.20.1: nomes das camadas vanilla = ids dos VanillaGuiOverlay do Forge.
public final class VanillaGuiLayers {
    public static final ResourceLocation CAMERA_OVERLAYS = VanillaGuiOverlay.VIGNETTE.id();
    public static final ResourceLocation CROSSHAIR = VanillaGuiOverlay.CROSSHAIR.id();
    public static final ResourceLocation HOTBAR = VanillaGuiOverlay.HOTBAR.id();
    public static final ResourceLocation JUMP_METER = VanillaGuiOverlay.JUMP_BAR.id();
    public static final ResourceLocation EXPERIENCE_BAR = VanillaGuiOverlay.EXPERIENCE_BAR.id();
    public static final ResourceLocation PLAYER_HEALTH = VanillaGuiOverlay.PLAYER_HEALTH.id();
    public static final ResourceLocation ARMOR_LEVEL = VanillaGuiOverlay.ARMOR_LEVEL.id();
    public static final ResourceLocation FOOD_LEVEL = VanillaGuiOverlay.FOOD_LEVEL.id();
    public static final ResourceLocation VEHICLE_HEALTH = VanillaGuiOverlay.MOUNT_HEALTH.id();
    public static final ResourceLocation AIR_LEVEL = VanillaGuiOverlay.AIR_LEVEL.id();
    public static final ResourceLocation SELECTED_ITEM_NAME = VanillaGuiOverlay.ITEM_NAME.id();
    public static final ResourceLocation SPECTATOR_TOOLTIP = VanillaGuiOverlay.SPECTATOR_TOOLTIP.id();
    public static final ResourceLocation EXPERIENCE_LEVEL = VanillaGuiOverlay.EXPERIENCE_BAR.id();
    public static final ResourceLocation EFFECTS = VanillaGuiOverlay.POTION_ICONS.id();
    public static final ResourceLocation BOSS_OVERLAY = VanillaGuiOverlay.BOSS_EVENT_PROGRESS.id();
    public static final ResourceLocation SLEEP_OVERLAY = VanillaGuiOverlay.SLEEP_FADE.id();
    public static final ResourceLocation DEMO_OVERLAY = VanillaGuiOverlay.DEMO_OVERLAY.id();
    public static final ResourceLocation DEBUG_OVERLAY = VanillaGuiOverlay.DEBUG_TEXT.id();
    public static final ResourceLocation SCOREBOARD_SIDEBAR = VanillaGuiOverlay.SCOREBOARD.id();
    public static final ResourceLocation OVERLAY_MESSAGE = VanillaGuiOverlay.RECORD_OVERLAY.id();
    public static final ResourceLocation TITLE = VanillaGuiOverlay.TITLE_TEXT.id();
    public static final ResourceLocation CHAT = VanillaGuiOverlay.CHAT_PANEL.id();
    public static final ResourceLocation TAB_LIST = VanillaGuiOverlay.PLAYER_LIST.id();
    public static final ResourceLocation SUBTITLE_OVERLAY = VanillaGuiOverlay.SUBTITLES.id();

    private VanillaGuiLayers() {
    }
}
