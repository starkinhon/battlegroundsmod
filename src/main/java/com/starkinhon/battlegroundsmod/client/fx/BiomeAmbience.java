// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.world.ModWorldgen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// The sound of every universe biome (Stark 2026-12-27, who heard and approved the preview): real recordings, some playing
// all the time in a loop (the beds: wind, leaves, sea, a street) and some now and then from a random side (the shots: a
// bird, a far thunder, a wall falling), by day, by night or always. The volumes and the pauses are the preview's.
//
// What the player SEES making a sound is not here: the crow, the shishi-odoshi, the temple bell, the eruption, the metro
// train... are played by their own effect, at its moment.
//
// The sounds are "bioma.<name>" in sounds.json, cut by tools/sounds/biomas_sounds.py (sources in biomas_fontes.md).
public final class BiomeAmbience {
    private static final int ALWAYS = 0, DAY = 1, NIGHT = 2;
    // the preview's volumes to the game's
    private static final float MASTER = 1.54f;
    // The game has 8 channels for streamed sounds, the music's included. Near a border the biome the player is in has them
    // first; a neighbour is heard through its first bed alone, at SIDE of its volume.
    private static final int MAX_BEDS = 7;
    private static final float SIDE = 0.4f;
    private static final RandomSource RANDOM = RandomSource.create();

    private static final class Bed {
        final SoundEvent event;
        final float vol;
        final int when;
        // the Vale do Fim's falls: how much of the volume is left far from them (1 = the same everywhere)
        float far = 1;
        // how much of it is heard now: all, or less when its biome is only a neighbour
        float part;
        Loop loop;
        int retry;

        Bed(String name, float vol, int when) {
            this.event = event(name);
            this.vol = vol;
            this.when = when;
        }
    }

    private static final class Shot {
        final SoundEvent event;
        final float vol;
        final int from, to, when;
        One playing;
        double wait;

        Shot(String name, float vol, int from, int to, int when) {
            this.event = event(name);
            this.vol = vol;
            this.from = from;
            this.to = to;
            this.when = when;
        }
    }

    private static final class Scene {
        final String id;
        final ResourceKey<Biome> biome;
        final List<Bed> beds = new ArrayList<>();
        final List<Shot> shots = new ArrayList<>();
        boolean inside;
        // 0 out .. 1 in, eased; main = the same for being the biome the player is in, not a neighbour within its reach;
        // gain = strength after sharing with the neighbours and the roof over the player's head
        float strength, main, gain;

        Scene(String id, ResourceKey<Biome> biome) {
            this.id = id;
            this.biome = biome;
        }
    }

    private static final Scene[] SCENES = {
            scene("terras_do_dragao", ModWorldgen.TERRAS_DO_DRAGAO,
                    bed("brisa", 0.45f, ALWAYS), bed("capim", 0.16f, ALWAYS), bed("grilos", 0.16f, NIGHT), shot("cotovia", 0.2f, 9, 20, DAY),
                    shot("gaviao", 0.22f, 25, 50, DAY), shot("cuco", 0.2f, 18, 40, DAY), shot("coruja", 0.22f, 14, 30, NIGHT),
                    shot("pterossauro", 0.14f, 50, 110, ALWAYS)),
            scene("picos_do_dragao", ModWorldgen.PICOS_DO_DRAGAO,
                    bed("vento_uivo", 0.5f, ALWAYS), bed("brisa", 0.3f, ALWAYS), shot("aguia", 0.28f, 14, 32, DAY),
                    shot("pterossauro", 0.2f, 28, 60, ALWAYS), shot("pterossauro2", 0.2f, 35, 80, ALWAYS), shot("pedras", 0.24f, 18, 45, ALWAYS),
                    shot("lobo", 0.22f, 25, 60, NIGHT)),
            scene("deserto_vermelho", ModWorldgen.DESERTO_VERMELHO,
                    bed("ventania", 0.5f, ALWAYS), shot("rajada", 0.35f, 8, 20, ALWAYS), shot("pedra_rola", 0.2f, 15, 40, ALWAYS),
                    shot("aguia", 0.2f, 25, 60, DAY), shot("lobo", 0.28f, 18, 45, NIGHT)),
            scene("mar_do_sul", ModWorldgen.MAR_DO_SUL,
                    bed("praia", 0.6f, DAY), bed("mar_calmo", 0.65f, NIGHT), bed("brisa", 0.15f, ALWAYS), shot("gaivota", 0.2f, 10, 24, DAY),
                    shot("peixe", 0.25f, 20, 50, ALWAYS), shot("apito_navio", 0.1f, 80, 160, ALWAYS)),
            scene("norte_gelado", ModWorldgen.NORTE_GELADO,
                    bed("nevasca", 0.4f, ALWAYS), bed("brisa", 0.35f, ALWAYS), shot("rajada", 0.28f, 12, 28, ALWAYS),
                    shot("lobo", 0.24f, 25, 60, ALWAYS), shot("avalanche", 0.22f, 90, 180, ALWAYS)),
            scene("montanhas_paozu", ModWorldgen.MONTANHAS_PAOZU,
                    bed("aves_primavera", 0.4f, DAY), bed("riacho", 0.16f, ALWAYS), bed("grilos", 0.16f, NIGHT), bed("brisa", 0.18f, ALWAYS),
                    shot("cuco", 0.28f, 10, 24, DAY), shot("rouxinol", 0.25f, 14, 32, DAY), shot("pombo_mato", 0.2f, 20, 45, DAY),
                    shot("coruja", 0.26f, 10, 24, NIGHT), shot("grilo", 0.1f, 8, 18, NIGHT)),
            scene("terra_sagrada_de_karin", ModWorldgen.TERRA_SAGRADA,
                    bed("aves_manha", 0.44f, DAY), bed("folhas", 0.22f, ALWAYS), bed("mata_noite", 0.6f, NIGHT), shot("aguia", 0.18f, 25, 60, DAY),
                    shot("pombo_mato", 0.24f, 14, 32, DAY), shot("pombos_voo", 0.25f, 30, 70, DAY), shot("mato", 0.16f, 20, 50, ALWAYS)),
            scene("namek", ModWorldgen.NAMEK,
                    bed("alem", 0.42f, ALWAYS), bed("mar_calmo", 0.35f, ALWAYS), bed("brisa", 0.3f, ALWAYS), shot("bolhas", 0.2f, 12, 28, ALWAYS),
                    shot("grasnado", 0.12f, 28, 60, ALWAYS), shot("peixe", 0.2f, 25, 60, ALWAYS)),
            scene("floresta_da_folha", ModWorldgen.FLORESTA_DA_FOLHA,
                    bed("aves_mata", 0.42f, DAY), bed("folhas", 0.22f, ALWAYS), bed("entardecer", 0.12f, NIGHT), bed("grilos", 0.1f, NIGHT),
                    shot("azulao", 0.24f, 9, 20, DAY), shot("papa_moscas", 0.2f, 20, 45, DAY), shot("pombos_voo", 0.22f, 30, 70, DAY),
                    shot("coruja", 0.24f, 12, 28, NIGHT)),
            scene("floresta_da_morte", ModWorldgen.FLORESTA_DA_MORTE,
                    bed("mata_fechada", 0.34f, DAY), bed("mata_noite", 0.5f, NIGHT), bed("almas", 0.16f, ALWAYS), bed("vento_uivo", 0.12f, ALWAYS),
                    shot("mato", 0.35f, 9, 22, ALWAYS), shot("corvo_rouco", 0.28f, 12, 30, ALWAYS), shot("revoada", 0.18f, 45, 100, ALWAYS),
                    shot("arvore_cai", 0.22f, 40, 90, ALWAYS), shot("grasnado", 0.16f, 30, 70, ALWAYS)),
            scene("vale_do_fim", ModWorldgen.VALE_DO_FIM,
                    near(bed("cachoeira", 0.62f, ALWAYS), 0.3f), near(bed("cachoeira_perto", 0.22f, ALWAYS), 0), bed("brisa", 0.12f, ALWAYS),
                    shot("gaviao", 0.25f, 18, 40, DAY), shot("martim", 0.22f, 20, 45, DAY), shot("pedra_rola", 0.2f, 25, 60, ALWAYS)),
            scene("monte_myoboku", ModWorldgen.MONTE_MYOBOKU,
                    bed("sapos", 0.18f, DAY), bed("sapos", 0.42f, NIGHT), bed("lagoa", 0.5f, ALWAYS), bed("cachoeira", 0.1f, ALWAYS),
                    shot("martim", 0.26f, 14, 32, DAY), shot("pingos", 0.2f, 14, 32, ALWAYS), shot("peixe", 0.25f, 18, 40, ALWAYS)),
            scene("mar_da_nevoa", ModWorldgen.MAR_DA_NEVOA,
                    bed("cais", 0.5f, ALWAYS), bed("mar_pedra", 0.12f, ALWAYS), bed("brisa", 0.2f, ALWAYS), shot("apito_navio", 0.2f, 40, 90, ALWAYS),
                    shot("gaivota", 0.13f, 18, 40, DAY), shot("peixe", 0.24f, 20, 45, ALWAYS)),
            scene("vila_da_chuva", ModWorldgen.VILA_DA_CHUVA,
                    bed("chuva", 0.5f, ALWAYS), bed("garoa", 0.28f, ALWAYS), shot("pingos", 0.32f, 8, 18, ALWAYS),
                    shot("trovao_longe", 0.4f, 25, 60, ALWAYS)),
            scene("deserto_do_vento", ModWorldgen.DESERTO_DO_VENTO,
                    bed("tornado", 0.32f, ALWAYS), bed("vento_uivo", 0.35f, ALWAYS), bed("ventania", 0.2f, ALWAYS),
                    shot("rajada", 0.42f, 6, 15, ALWAYS), shot("gaviao", 0.14f, 35, 80, DAY)),
            scene("shibuya", ModWorldgen.SHIBUYA,
                    bed("cidade_dia", 0.95f, DAY), bed("cidade_noite", 0.55f, NIGHT), shot("carro", 0.28f, 6, 15, ALWAYS),
                    shot("trem_passa", 0.12f, 40, 90, ALWAYS)),
            scene("metro", null,
                    bed("metro_tunel", 0.5f, ALWAYS), shot("pingos", 0.08f, 20, 50, ALWAYS)),
            scene("colonia_do_jogo_do_abate", ModWorldgen.COLONIA_DO_JOGO_DO_ABATE,
                    bed("vento_uivo", 0.4f, ALWAYS), bed("fogueira", 0.16f, ALWAYS), bed("ventania", 0.16f, ALWAYS),
                    shot("desaba", 0.34f, 22, 50, ALWAYS), shot("desaba_pouco", 0.26f, 12, 30, ALWAYS), shot("pedras", 0.24f, 10, 25, ALWAYS),
                    shot("corvo_rouco", 0.2f, 20, 45, ALWAYS)),
            scene("outono_de_kyoto", ModWorldgen.OUTONO_DE_KYOTO,
                    bed("riacho", 0.26f, ALWAYS), bed("folhas", 0.24f, ALWAYS), bed("grilos", 0.13f, NIGHT),
                    shot("sino_templo", 0.3f, 35, 70, ALWAYS), shot("sino_vento", 0.08f, 16, 38, ALWAYS), shot("grilo", 0.13f, 6, 14, NIGHT)),
            scene("templos_antigos", ModWorldgen.TEMPLOS_ANTIGOS,
                    bed("brisa", 0.32f, ALWAYS), bed("aves_primavera", 0.2f, DAY), bed("grilos", 0.13f, NIGHT), bed("folhas", 0.12f, ALWAYS),
                    shot("rouxinol", 0.3f, 10, 24, DAY), shot("rouxinol_longe", 0.22f, 20, 45, DAY), shot("guizo", 0.14f, 30, 70, ALWAYS),
                    shot("coruja", 0.28f, 9, 20, NIGHT)),
            scene("floresta_de_hanami", ModWorldgen.FLORESTA_DE_HANAMI,
                    bed("mata_fechada", 0.42f, DAY), bed("folhas", 0.24f, ALWAYS), bed("mata_noite", 0.45f, NIGHT), bed("grilos", 0.09f, NIGHT),
                    shot("papa_moscas", 0.26f, 9, 20, DAY), shot("azulao", 0.18f, 14, 30, DAY)),
            scene("aldeia_amaldicoada", ModWorldgen.ALDEIA_AMALDICOADA,
                    bed("entardecer", 0.2f, DAY), bed("corvos_tarde", 0.24f, DAY), bed("sapos", 0.36f, NIGHT), bed("capim", 0.1f, ALWAYS),
                    shot("higurashi", 0.13f, 12, 26, DAY), shot("fantasma", 0.2f, 35, 80, NIGHT), shot("sino_vento", 0.06f, 25, 55, ALWAYS)),
            scene("floresta_negra", ModWorldgen.FLORESTA_NEGRA,
                    bed("almas", 0.4f, ALWAYS), bed("caverna", 0.6f, ALWAYS), bed("vento_uivo", 0.13f, ALWAYS),
                    shot("arvore_cai", 0.16f, 30, 70, ALWAYS), shot("mato", 0.32f, 10, 26, ALWAYS), shot("fantasma", 0.2f, 30, 70, ALWAYS),
                    shot("coruja", 0.22f, 14, 32, ALWAYS), shot("corvo_rouco", 0.2f, 20, 50, ALWAYS)),
            scene("mar_de_dagon", ModWorldgen.MAR_DE_DAGON,
                    bed("mar_bravo", 0.42f, ALWAYS), bed("fundo_mar", 0.22f, ALWAYS), bed("mar_ondas", 0.2f, ALWAYS),
                    shot("trovao_longe", 0.3f, 35, 80, ALWAYS), shot("peixe", 0.28f, 16, 38, ALWAYS), shot("bolhas", 0.18f, 18, 40, ALWAYS)),
            scene("terras_do_jogo", ModWorldgen.TERRAS_DO_JOGO,
                    bed("magma", 0.62f, ALWAYS), bed("fogueira", 0.18f, ALWAYS), shot("vapor", 0.16f, 8, 20, ALWAYS),
                    shot("pedras", 0.28f, 12, 28, ALWAYS), shot("explosao_longe", 0.4f, 18, 40, ALWAYS))
    };

    private static ClientLevel lastLevel;
    private static Scene current;
    private static int ticks;
    // dry: under a roof the Vila da Chuva's rain is outside
    private static float night, open = 1, dry = 1;

    private BiomeAmbience() {
    }

    private static Scene scene(String id, ResourceKey<Biome> biome, Object... parts) {
        Scene s = new Scene(id, biome);
        for (Object p : parts) {
            if (p instanceof Bed b) {
                s.beds.add(b);
            } else {
                s.shots.add((Shot) p);
            }
        }
        return s;
    }

    // a loop all round the player
    private static Bed bed(String name, float vol, int when) {
        return new Bed(name, vol, when);
    }

    private static Bed near(Bed bed, float far) {
        bed.far = far;
        return bed;
    }

    // a sound now and then, "from" to "to" seconds after the last one ended
    private static Shot shot(String name, float vol, int from, int to, int when) {
        return new Shot(name, vol, from, to, when);
    }

    // (only the client plays these, so they are not in the registry)
    private static SoundEvent event(String name) {
        return SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "bioma." + name));
    }

    // ---------------------------------------------------------------- tick

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.level != lastLevel) {
            lastLevel = mc.level;
            for (Scene s : SCENES) {
                leave(s);
            }
            if (mc.level == null || mc.player == null) {
                return;
            }
        }
        if (mc.isPaused()) {
            return;
        }
        ClientLevel level = mc.level;
        Vec3 eye = mc.player.getEyePosition();
        boolean look = ticks++ % 10 == 0;
        night = Mth.clamp((0.8f - level.getSkyDarken(1f)) / 0.6f, 0, 1);
        open += Mth.clamp(openTo(level, mc, eye) - open, -0.03f, 0.03f);
        float sum = 0;
        for (Scene s : SCENES) {
            if (s.biome == null) {
                s.inside = ShibuyaAirFx.underground && ShibuyaAirFx.strength() > 0;
            } else if (look) {
                s.inside = BiomeAura.in("som_" + s.id, b -> b.is(s.biome));
            }
        }
        if (look) {
            current = pick(level, mc.player.blockPosition());
        }
        for (Scene s : SCENES) {
            s.strength = Mth.clamp(s.strength + (on(s) ? 0.02f : -0.02f), 0, 1);
            if (s.strength <= 0) {
                s.main = s == current ? 1 : 0;
            }
            s.main = Mth.clamp(s.main + (s == current ? 0.02f : -0.02f), 0, 1);
            float w = s.strength * Mth.lerp(s.main, SIDE, 1);
            sum += w * w;
        }
        // two biomes at once: together as loud as one
        float share = 1 / Mth.sqrt(Math.max(1, sum));
        int beds = 0;
        for (Scene s : SCENES) {
            for (Bed b : s.beds) {
                beds += b.loop != null && !b.loop.isStopped() ? 1 : 0;
            }
        }
        if (current != null && current.strength > 0) {
            beds += play(mc, current, share, eye, beds);
        }
        for (Scene s : SCENES) {
            if (s == current) {
                continue;
            }
            if (s.strength > 0) {
                beds += play(mc, s, share, eye, beds);
            } else if (s.gain > 0) {
                leave(s);
            }
        }
    }

    private static boolean on(Scene s) {
        return s.inside && !(s.biome == ModWorldgen.SHIBUYA && ShibuyaAirFx.underground);
    }

    // The scene of the place the player is in: the metro, the biome under his feet or, on the vanilla strip between two of
    // them, the last one while it is still in reach.
    private static Scene pick(Level level, BlockPos at) {
        Scene reach = null;
        for (Scene s : SCENES) {
            if (on(s)) {
                if (s.biome == null || level.getBiome(at).is(s.biome)) {
                    return s;
                }
                reach = reach == null || s == current ? s : reach;
            }
        }
        return reach;
    }

    // Returns how many loops it started.
    private static int play(Minecraft mc, Scene s, float share, Vec3 eye, int beds) {
        int started = 0;
        boolean entering = s.gain <= 0;
        s.gain = Math.max(1e-4f, s.strength * share * (s.biome == null ? 1 : s.biome == ModWorldgen.VILA_DA_CHUVA ? open * dry : open));
        boolean first = true;
        for (Bed b : s.beds) {
            b.part = first ? Mth.lerp(s.main, SIDE, 1) : s.main;
            first &= when(b.when) < 0.5f;
            started += tickBed(mc, s, b, beds + started);
        }
        for (Shot h : s.shots) {
            tickShot(mc, s, h, eye, entering);
        }
        return started;
    }

    // How open the place is, 1 outside: deep under the ground the biome above is only a trace, under water it is muffled.
    private static float openTo(Level level, Minecraft mc, Vec3 eye) {
        if (mc.player.isUnderWater()) {
            return 0.3f;
        }
        BlockPos at = BlockPos.containing(eye);
        if (!level.hasChunk(at.getX() >> 4, at.getZ() >> 4)) {
            return open;
        }
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ());
        dry += Mth.clamp((top - at.getY() > 2 ? 0.55f : 1) - dry, -0.05f, 0.05f);
        return level.getBrightness(LightLayer.SKY, at) == 0 && top - at.getY() > 8 ? 0.08f : 1;
    }

    private static float when(int when) {
        return when == DAY ? 1 - night : when == NIGHT ? night : 1;
    }

    private static float volume(Scene s, Bed b) {
        float near = b.far >= 1 ? 1 : Mth.lerp(EndValleyFx.roar(), b.far, 1);
        return Math.min(1, MASTER * b.vol * near) * when(b.when) * b.part * s.gain;
    }

    // Returns how many loops it started (0 or 1).
    private static int tickBed(Minecraft mc, Scene s, Bed b, int playing) {
        if (when(b.when) * b.part <= 0.01f) {
            // (a loop the game never took, as on a PC with no sound device, has no sound to ask the volume of)
            if (b.loop != null && (b.loop.getSound() == null || b.loop.getVolume() < 0.01f)) {
                b.loop.end();
                b.loop = null;
            }
            return 0;
        }
        if (b.loop != null && !b.loop.isStopped() && (b.retry > 0 || mc.getSoundManager().isActive(b.loop))) {
            b.retry = Math.max(0, b.retry - 1);
            return 0;
        }
        // (with the volume at 0 or no free channel the game drops the sound: try again only now and then)
        if (b.retry > 0) {
            b.retry--;
            return 0;
        }
        boolean fresh = b.loop == null;
        if (!fresh) {
            b.loop.end();
            b.loop = null;
        }
        b.retry = 20;
        if (playing >= MAX_BEDS || !s.inside) {
            return 0;
        }
        b.loop = new Loop(s, b);
        mc.getSoundManager().play(b.loop);
        return 1;
    }

    private static void tickShot(Minecraft mc, Scene s, Shot h, Vec3 eye, boolean entering) {
        if (entering) {
            h.wait = h.from * (0.2 + 0.8 * RANDOM.nextDouble());
        }
        if (h.playing != null) {
            if (mc.getSoundManager().isActive(h.playing)) {
                return;
            }
            h.playing = null;
        }
        if (when(h.when) < 0.5f || s != current) {
            return;
        }
        h.wait -= 0.05;
        if (h.wait > 0) {
            return;
        }
        h.wait = h.from + RANDOM.nextDouble() * (h.to - h.from);
        double a = RANDOM.nextDouble() * Mth.TWO_PI;
        h.playing = new One(s, h, eye.x + Math.cos(a) * 12, eye.y + RANDOM.nextDouble() * 5, eye.z + Math.sin(a) * 12);
        mc.getSoundManager().play(h.playing);
    }

    private static void leave(Scene s) {
        s.strength = s.main = s.gain = 0;
        s.inside = false;
        for (Bed b : s.beds) {
            if (b.loop != null) {
                b.loop.end();
                b.loop = null;
            }
            b.retry = 0;
        }
        for (Shot h : s.shots) {
            if (h.playing != null) {
                h.playing.end();
                h.playing = null;
            }
        }
    }

    // A bed: stereo, all round the player.
    private static final class Loop extends AbstractTickableSoundInstance {
        private final Scene scene;
        private final Bed bed;

        Loop(Scene scene, Bed bed) {
            super(bed.event, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
            this.scene = scene;
            this.bed = bed;
            looping = true;
            delay = 0;
            relative = true;
            attenuation = SoundInstance.Attenuation.NONE;
            volume = 0.001f;
        }

        void end() {
            stop();
        }

        @Override
        public void tick() {
            // (eased: a biome with only a day bed or a jump in the light never cuts)
            volume = Math.max(0.0005f, volume + Mth.clamp(volume(scene, bed) - volume, -0.03f, 0.03f));
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }

    // A shot: from its side, as loud wherever it is (how far it sounds is in the recording and in its volume).
    private static final class One extends AbstractTickableSoundInstance {
        private final Scene scene;
        private final float vol;

        One(Scene scene, Shot shot, double x, double y, double z) {
            super(shot.event, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
            this.scene = scene;
            this.vol = Math.min(1, MASTER * shot.vol * (0.75f + 0.3f * RANDOM.nextFloat()));
            this.x = x;
            this.y = y;
            this.z = z;
            pitch = 0.95f + 0.1f * RANDOM.nextFloat();
            attenuation = SoundInstance.Attenuation.NONE;
            volume = vol * scene.gain;
        }

        void end() {
            stop();
        }

        @Override
        public void tick() {
            volume = vol * scene.gain;
        }
    }
}
