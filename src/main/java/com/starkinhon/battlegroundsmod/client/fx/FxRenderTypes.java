// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;

// Flat colored shapes for the mod's effects, all unlit (like the Forja's shaders), so colors look the same in game.
// Extends RenderType only to reach its state pieces.
public final class FxRenderTypes extends RenderType {
    // Solid, writes depth: bodies like the meteor rock.
    public static final RenderType SOLID = create("soulsbattlegrounds_fx_solid", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536,
            false, false, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));
    // The pixel blood (BloodFx): flat colored squares lit by the world's light, like a Minecraft particle. BLOOD_DECAL is
    // the same pushed toward the camera, for the stains lying on a block's face.
    public static final RenderType BLOOD = create("soulsbattlegrounds_blood", DefaultVertexFormat.POSITION_COLOR_LIGHTMAP, VertexFormat.Mode.QUADS, 65536,
            false, false, CompositeState.builder()
                    .setShaderState(RENDERTYPE_LEASH_SHADER)
                    .setLightmapState(LIGHTMAP)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));
    public static final RenderType BLOOD_DECAL = create("soulsbattlegrounds_blood_decal", DefaultVertexFormat.POSITION_COLOR_LIGHTMAP, VertexFormat.Mode.QUADS,
            65536, false, false, CompositeState.builder()
                    .setShaderState(RENDERTYPE_LEASH_SHADER)
                    .setLightmapState(LIGHTMAP)
                    .setLayeringState(POLYGON_OFFSET_LAYERING)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));
    // Additive light that doesn't hide what is behind it: halos and glows.
    public static final RenderType GLOW = create("soulsbattlegrounds_fx_glow", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536,
            false, true, CompositeState.builder()
                    .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));
    // GLOW drawn in the order written, without sorting every quad each frame (big additive batches, like the Outono de
    // Kyoto's gold glints and light-up: added light doesn't care about order).
    public static final RenderType GLOW_FLAT = create("soulsbattlegrounds_fx_glow_flat", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 262144,
            false, false, CompositeState.builder()
                    .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));
    // See-through color, like the Forja's floor markers.
    public static final RenderType AREA = create("soulsbattlegrounds_fx_area", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536,
            false, true, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    // AREA drawn in the order written, without sorting every quad each frame (for big batches that sort their own pieces,
    // like the Colônia's smoke clouds).
    public static final RenderType AREA_FLAT = create("soulsbattlegrounds_fx_area_flat", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 262144,
            false, false, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    // Seen through everything: the red ghosts of Makima's rats' vision (MakimaFx), the bodies' own shape over the world.
    public static final RenderType GHOST = create("soulsbattlegrounds_fx_ghost", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 262144,
            false, true, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(NO_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    // The souls_vfx shapes (see FxDraw). The additive one is drawn into the glow layer, which gets the bloom.
    private static final ShaderStateShard VFX_SHADER = new ShaderStateShard(() -> FxShaders.vfx);
    private static final TexturingStateShard VFX_INPUTS = new TexturingStateShard("soulsbattlegrounds_vfx_inputs", FxRenderTypes::vfxInputs, () -> {
    });
    public static final RenderType VFX_ADD = create("soulsbattlegrounds_vfx_add", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 262144,
            false, false, CompositeState.builder()
                    .setShaderState(VFX_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .setTexturingState(VFX_INPUTS)
                    .createCompositeState(false));
    public static final RenderType VFX_ALPHA = create("soulsbattlegrounds_vfx_alpha", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 131072,
            false, true, CompositeState.builder()
                    .setShaderState(VFX_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .setTexturingState(VFX_INPUTS)
                    .createCompositeState(false));

    // The Susanoo's armored arm (SusanooArm): a depth-only pass first, so only its front surface gets colored (no
    // stacked glass), then the translucent color, then a copy into the glow layer for the bloom. All three use
    // souls_susanoo; the texturing shard hands it the time, the camera and which of the passes it is.
    private static final ShaderStateShard SUSANOO_SHADER = new ShaderStateShard(() -> FxShaders.susanoo);
    public static final RenderType SUS_DEPTH = create("soulsbattlegrounds_susanoo_depth", DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.TRIANGLES, 524288, false, false, CompositeState.builder()
                    .setShaderState(SUSANOO_SHADER)
                    .setWriteMaskState(DEPTH_WRITE)
                    .setCullState(NO_CULL)
                    .setTexturingState(susanooInputs(false))
                    .createCompositeState(false));
    public static final RenderType SUS_COLOR = create("soulsbattlegrounds_susanoo_color", DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.TRIANGLES, 524288, false, false, CompositeState.builder()
                    .setShaderState(SUSANOO_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .setTexturingState(susanooInputs(false))
                    .createCompositeState(false));
    public static final RenderType SUS_GLOW = create("soulsbattlegrounds_susanoo_glow", DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.TRIANGLES, 524288, false, false, CompositeState.builder()
                    .setShaderState(SUSANOO_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .setTexturingState(susanooInputs(true))
                    .createCompositeState(false));
    // With a shader pack on: plain see-through color.
    public static final RenderType SUS_FLAT = create("soulsbattlegrounds_susanoo_flat", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.TRIANGLES, 262144, false, false, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    private static TexturingStateShard susanooInputs(boolean glow) {
        return new TexturingStateShard("soulsbattlegrounds_susanoo_inputs_" + glow, () -> {
            ShaderInstance shader = FxShaders.susanoo;
            if (shader == null) {
                return;
            }
            net.minecraft.world.phys.Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            shader.safeGetUniform("CamPos").set((float) cam.x, (float) cam.y, (float) cam.z);
            shader.safeGetUniform("Time").set((float) (SusanooArm.time() / 20.0));
            shader.safeGetUniform("GlowOnly").set(glow ? 1f : 0f);
        }, () -> {
        });
    }

    // Fallback with a shader pack on: one soft dot texture with vanilla's shader, so packs that replace shaders still draw it.
    private static final ResourceLocation SOFT = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/fx/soft.png");
    private static final ShaderStateShard FLAT_SHADER = new ShaderStateShard(GameRenderer::getPositionTexColorShader);
    public static final RenderType FLAT_ADD = create("soulsbattlegrounds_flat_add", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 262144,
            false, false, CompositeState.builder()
                    .setShaderState(FLAT_SHADER)
                    .setTextureState(new TextureStateShard(SOFT, true, false))
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));
    public static final RenderType FLAT_ALPHA = create("soulsbattlegrounds_flat_alpha", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 131072,
            false, true, CompositeState.builder()
                    .setShaderState(FLAT_SHADER)
                    .setTextureState(new TextureStateShard(SOFT, true, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    // A picture drawn as is (the Mangekyo eye), see-through where the texture is.
    private static final java.util.Map<ResourceLocation, RenderType> DECALS = new java.util.HashMap<>();

    public static RenderType decal(ResourceLocation texture) {
        return DECALS.computeIfAbsent(texture, t -> create("soulsbattlegrounds_decal_" + t.getPath().replace('/', '_'), DefaultVertexFormat.POSITION_TEX_COLOR,
                VertexFormat.Mode.QUADS, 4096, false, true, CompositeState.builder()
                        .setShaderState(FLAT_SHADER)
                        .setTextureState(new TextureStateShard(t, true, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .createCompositeState(false)));
    }

    // A picture drawn as is with no smoothing between its pixels (Luffy's Gear 5 words and doodles, made in Minecraft's
    // blocky pixels), see-through where the texture is; hidden behind what is in front of it.
    private static final java.util.Map<ResourceLocation, RenderType> DECAL_PIXELS = new java.util.HashMap<>();

    public static RenderType decalPixel(ResourceLocation texture) {
        return DECAL_PIXELS.computeIfAbsent(texture, t -> create("soulsbattlegrounds_decal_pixel_" + t.getPath().replace('/', '_'), DefaultVertexFormat.POSITION_TEX_COLOR,
                VertexFormat.Mode.QUADS, 4096, false, true, CompositeState.builder()
                        .setShaderState(FLAT_SHADER)
                        .setTextureState(new TextureStateShard(t, false, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .createCompositeState(false)));
    }

    // The same picture added as light on top of itself, so its bright parts glow.
    private static final java.util.Map<ResourceLocation, RenderType> DECAL_GLOWS = new java.util.HashMap<>();

    public static RenderType decalGlow(ResourceLocation texture) {
        return DECAL_GLOWS.computeIfAbsent(texture, t -> create("soulsbattlegrounds_decal_glow_" + t.getPath().replace('/', '_'),
                DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 4096, false, false, CompositeState.builder()
                        .setShaderState(FLAT_SHADER)
                        .setTextureState(new TextureStateShard(t, true, false))
                        .setTransparencyState(LIGHTNING_TRANSPARENCY)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .createCompositeState(false)));
    }

    // Ino's lilac outline over a body (InoRim): additive, no depth write, front faces only (the page's ShaderMaterial).
    private static final ShaderStateShard INO_RIM_SHADER = new ShaderStateShard(() -> FxShaders.inoRim);
    public static final RenderType INO_RIM = create("soulsbattlegrounds_ino_rim", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536,
            false, true, CompositeState.builder()
                    .setShaderState(INO_RIM_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    // Itadori's veins under the skin (ItadoriVeins): additive, no depth write (drawn and flushed one body at a time).
    private static final ShaderStateShard IT_VEINS_SHADER = new ShaderStateShard(() -> FxShaders.itVeins);
    public static final RenderType IT_VEINS = create("soulsbattlegrounds_it_veins", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536,
            false, true, CompositeState.builder()
                    .setShaderState(IT_VEINS_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    // Itadori's soul over a body (ItadoriSoul): additive, no depth write, front faces only.
    private static final ShaderStateShard IT_SOUL_SHADER = new ShaderStateShard(() -> FxShaders.itSoul);
    public static final RenderType IT_SOUL = create("soulsbattlegrounds_it_soul", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536,
            false, true, CompositeState.builder()
                    .setShaderState(IT_SOUL_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    // The body Todo swapped away (TodoAfter): see-through, front faces only, no depth write.
    private static final ShaderStateShard TODO_AFTER_SHADER = new ShaderStateShard(() -> FxShaders.todoAfter);
    public static final RenderType TODO_AFTER = create("soulsbattlegrounds_todo_after", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536,
            false, true, CompositeState.builder()
                    .setShaderState(TODO_AFTER_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    // A body burning to ash (AshDeath): the entity's own texture through the souls_ash shader.
    private static final ShaderStateShard ASH_SHADER = new ShaderStateShard(() -> FxShaders.ash);
    private static final java.util.Map<ResourceLocation, RenderType> ASH = new java.util.HashMap<>();

    public static RenderType ash(ResourceLocation texture) {
        return ASH.computeIfAbsent(texture, t -> create("soulsbattlegrounds_ash_" + t.getNamespace() + "_" + t.getPath().replace('/', '_'),
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false, CompositeState.builder()
                        .setShaderState(ASH_SHADER)
                        .setTextureState(new TextureStateShard(t, false, false))
                        .setCullState(NO_CULL)
                        .createCompositeState(false)));
    }

    // Rukia's ice shell over a body (IceShell): see-through, only its outer faces, tested against the body's depth.
    private static final ShaderStateShard ICE_SHADER = new ShaderStateShard(() -> FxShaders.ice);
    private static final java.util.Map<ResourceLocation, RenderType> ICE = new java.util.HashMap<>();

    public static RenderType iceShell(ResourceLocation texture) {
        return ICE.computeIfAbsent(texture, t -> create("soulsbattlegrounds_ice_" + t.getNamespace() + "_" + t.getPath().replace('/', '_'),
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true, CompositeState.builder()
                        .setShaderState(ICE_SHADER)
                        .setTextureState(new TextureStateShard(t, false, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false)));
    }

    // The Clivar's grid over a body (ClivarRenderer): see-through, the outer faces of the grown model, tested against the
    // body's depth.
    private static final ShaderStateShard CLIVAR_SHADER = new ShaderStateShard(() -> FxShaders.clivar);
    private static final java.util.Map<ResourceLocation, RenderType> CLIVAR = new java.util.HashMap<>();

    public static RenderType clivarGrid(ResourceLocation texture) {
        return CLIVAR.computeIfAbsent(texture, t -> create("soulsbattlegrounds_clivar_" + t.getNamespace() + "_" + t.getPath().replace('/', '_'),
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true, CompositeState.builder()
                        .setShaderState(CLIVAR_SHADER)
                        .setTextureState(new TextureStateShard(t, false, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false)));
    }

    // The body in slices at the snap (ClivarRenderer.fatias): opaque, both sides, with its own depth.
    private static final java.util.Map<ResourceLocation, RenderType> CLIVAR_FATIA = new java.util.HashMap<>();

    public static RenderType clivarFatia(ResourceLocation texture) {
        return CLIVAR_FATIA.computeIfAbsent(texture, t -> create("soulsbattlegrounds_clivar_fatia_" + t.getNamespace() + "_" + t.getPath().replace('/', '_'),
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false, CompositeState.builder()
                        .setShaderState(CLIVAR_SHADER)
                        .setTextureState(new TextureStateShard(t, false, false))
                        .setTransparencyState(NO_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .createCompositeState(false)));
    }

    // A body with an aura, drawn flat into the aura mask (see Aura): its own texture only to skip see-through pixels.
    // Pulled a hair toward the camera so it isn't hidden by the same body already in the depth it tests against.
    private static final ShaderStateShard AURA_SHADER = new ShaderStateShard(() -> FxShaders.aura);
    private static final java.util.Map<ResourceLocation, RenderType> AURA = new java.util.HashMap<>();

    public static RenderType auraMask(ResourceLocation texture) {
        return AURA.computeIfAbsent(texture, t -> create("soulsbattlegrounds_aura_" + t.getNamespace() + "_" + t.getPath().replace('/', '_'),
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false, CompositeState.builder()
                        .setShaderState(AURA_SHADER)
                        .setTextureState(new TextureStateShard(t, false, false))
                        .setCullState(NO_CULL)
                        .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                        .createCompositeState(false)));
    }

    // Kokushibo's sword turning into living flesh (client/outfit/FleshSheathe): its own texture through souls_flesh,
    // lit like an entity. The vertex color and the overlay slot carry the flesh's data (see souls_flesh.vsh).
    private static final ShaderStateShard FLESH_SHADER = new ShaderStateShard(() -> FxShaders.flesh);
    private static final java.util.Map<ResourceLocation, RenderType> FLESH = new java.util.HashMap<>();

    // False when the shader is missing or a shader pack is on: then the flesh is only tinted on a vanilla entity type.
    public static boolean fleshReady() {
        return FxShaders.flesh != null && !FxShaders.worldFlat();
    }

    public static RenderType flesh(ResourceLocation texture) {
        return FLESH.computeIfAbsent(texture, t -> create("soulsbattlegrounds_flesh_" + t.getNamespace() + "_" + t.getPath().replace('/', '_'),
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, false, CompositeState.builder()
                        .setShaderState(FLESH_SHADER)
                        .setTextureState(new TextureStateShard(t, false, false))
                        .setLightmapState(LIGHTMAP)
                        .setCullState(NO_CULL)
                        .createCompositeState(true)));
    }

    // The Esferas do Dragão (DragonBallRenderer): souls_dball, solid, lit by the lightmap. The vertex color carries the
    // ball's own normal and the number of stars (see souls_dball.vsh).
    private static final ShaderStateShard DBALL_SHADER = new ShaderStateShard(() -> FxShaders.dball);
    public static final RenderType DBALL = create("soulsbattlegrounds_dball", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 8192,
            true, false, CompositeState.builder()
                    .setShaderState(DBALL_SHADER)
                    .setLightmapState(LIGHTMAP)
                    .setCullState(CULL)
                    .createCompositeState(true));

    // gui: drawn in the inventory or the hotbar, after the world, where a shader pack lets our shaders run.
    public static boolean dballReady(boolean gui) {
        return FxShaders.dball != null && (gui ? FxShaders.ready() : !FxShaders.worldFlat());
    }

    // The texture a vanilla render type draws with, or null when it has none or can't be read.
    private static final java.util.Map<RenderType, java.util.Optional<ResourceLocation>> TEXTURES = new java.util.HashMap<>();

    public static ResourceLocation textureOf(RenderType type) {
        return TEXTURES.computeIfAbsent(type, FxRenderTypes::readTexture).orElse(null);
    }

    // Vanilla keeps it private (CompositeRenderType.state.textureState.cutoutTexture()), so it is read by name.
    private static java.util.Optional<ResourceLocation> readTexture(RenderType type) {
        try {
            Object state = field(type, "state");
            Object texture = state == null ? null : field(state, "textureState");
            java.lang.reflect.Method cutout = texture == null ? null : method(texture.getClass(), "cutoutTexture");
            if (cutout == null) {
                return java.util.Optional.empty();
            }
            return cutout.invoke(texture) instanceof java.util.Optional<?> found && found.orElse(null) instanceof ResourceLocation location
                    ? java.util.Optional.of(location) : java.util.Optional.empty();
        } catch (ReflectiveOperationException | RuntimeException e) {
            return java.util.Optional.empty();
        }
    }

    private static Object field(Object owner, String name) throws IllegalAccessException {
        for (Class<?> c = owner.getClass(); c != null; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(owner);
            } catch (NoSuchFieldException e) {
                // keep looking up the hierarchy
            }
        }
        return null;
    }

    private static java.lang.reflect.Method method(Class<?> owner, String name) {
        for (Class<?> c = owner; c != null; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException e) {
                // keep looking up the hierarchy
            }
        }
        return null;
    }

    // Scene depth for the soft edges, plus the numbers to read it.
    // Shibuya's Telão (client/TelaoRenderer): solid, writes depth, its own light; the time and the camera ride in uniforms.
    private static final ShaderStateShard TELAO_SHADER = new ShaderStateShard(() -> FxShaders.telao);
    private static final TexturingStateShard TELAO_INPUTS = new TexturingStateShard("soulsbattlegrounds_telao_inputs", FxRenderTypes::telaoInputs, () -> {
    });
    public static final RenderType TELAO = create("soulsbattlegrounds_telao", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 65536,
            false, false, CompositeState.builder()
                    .setShaderState(TELAO_SHADER)
                    .setTexturingState(TELAO_INPUTS)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    // The power lines' cables (client/PowerLineRenderer): flat dark color lit by the world's light, like a lead.
    public static final RenderType CABLE = create("soulsbattlegrounds_cable", DefaultVertexFormat.POSITION_COLOR_LIGHTMAP,
            VertexFormat.Mode.QUADS, 4096, false, false, CompositeState.builder()
                    .setShaderState(RENDERTYPE_LEASH_SHADER)
                    .setTextureState(NO_TEXTURE)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .createCompositeState(false));

    private static void telaoInputs() {
        ShaderInstance shader = FxShaders.telao;
        Minecraft mc = Minecraft.getInstance();
        if (shader == null || mc.level == null) {
            return;
        }
        var cam = mc.gameRenderer.getMainCamera().getPosition();
        shader.safeGetUniform("CamPos").set((float) cam.x, (float) cam.y, (float) cam.z);
        // seconds, kept small (the preview's clock starts at 0): the day's ticks plus the frame's part of one
        float ticks = (mc.level.getGameTime() % 72000L) + mc.getTimer().getGameTimeDeltaPartialTick(false);
        shader.safeGetUniform("Time").set(ticks / 20f);
    }

    private static void vfxInputs() {
        ShaderInstance shader = FxShaders.vfx;
        if (shader == null) {
            return;
        }
        var target = Minecraft.getInstance().getMainRenderTarget();
        int depth = FxPost.sceneDepth();
        RenderSystem.setShaderTexture(1, depth);
        shader.safeGetUniform("Screen").set((float) target.width, (float) target.height);
        shader.safeGetUniform("DepthRange").set(0.05f, Minecraft.getInstance().gameRenderer.getDepthFar());
        shader.safeGetUniform("SoftOn").set(depth > 0 ? 1f : 0f);
    }

    private FxRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling,
            boolean sortOnUpload, Runnable setup, Runnable clear) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
    }
}
