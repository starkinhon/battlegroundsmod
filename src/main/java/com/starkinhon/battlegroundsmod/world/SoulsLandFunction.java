// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.DensityFunction;

// SoulsLand for the game's own generator (worldgen/noise_settings/souls.json): the land comes from here block by block, so its cliffs
// stand as drawn, and the caves, the underground lakes and the ores stay the game's. The noise given is only read once, for a number of
// the world's own: that is where a density function meets the world's seed.
final class SoulsLandFunction implements DensityFunction {
    enum Value implements StringRepresentable {
        // solid (over 0) up to the ground's top block
        LAND("land", -4, 4),
        // how deep under the ground, as the caves ask it (vanilla's sloped_cheese: 1.5625 about 10 blocks down)
        DEEP("deep", -60, 60),
        // what shuts the caves' holes in the first 10 blocks of the ground, but at their mouths
        CLOSE("close", 0, 8),
        // vanilla's depth: 0 at the ground, 1 at 128 blocks under it
        DEPTH("depth", -4, 4),
        // over 0.39 from 8 blocks under the lowest ground of the chunks round a corner (the game's rough surface, read at the chunks' corners: never
        // over the ground, so no foot of a cliff is left without its grass)
        ROUGH("rough", -60, 60),
        // the biome's number (SoulsLand.BIOMES), in the place of the temperature
        BIOME("biome", 0, SoulsLand.COUNT);

        final String name;
        final double min, max;

        Value(String name, double min, double max) {
            this.name = name;
            this.min = min;
            this.max = max;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private static final Codec<Value> VALUE = StringRepresentable.fromEnum(Value::values);
    static final MapCodec<SoulsLandFunction> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            NoiseHolder.CODEC.fieldOf("noise").forGetter(f -> f.noise), VALUE.fieldOf("value").forGetter(f -> f.value)).apply(i, SoulsLandFunction::new));
    private static final KeyDispatchDataCodec<SoulsLandFunction> KEY = KeyDispatchDataCodec.of(CODEC);

    private final NoiseHolder noise;
    private final Value value;
    private final SoulsLand land;
    // the last chunk asked for (a tile never changes, so a thread that sees an older one just looks again)
    private SoulsLand.Tile last;

    private SoulsLandFunction(NoiseHolder noise, Value value) {
        this(noise, value, noise.noise() == null ? null : SoulsLand.of(number(noise)));
    }

    private SoulsLandFunction(NoiseHolder noise, Value value, SoulsLand land) {
        this.noise = noise;
        this.value = value;
        this.land = land;
    }

    private static int number(NoiseHolder noise) {
        long a = Double.doubleToLongBits(noise.getValue(1234.5, 0, -7654.3)) * 31 + Double.doubleToLongBits(noise.getValue(-3456.7, 0, 2345.6));
        a = (a ^ a >>> 33) * 0xff51afd7ed558ccdL;
        return 10 + (int) ((a ^ a >>> 33) & 0xFFFFF);
    }

    SoulsLand land() {
        return land;
    }

    private SoulsLand.Tile tile(int cx, int cz) {
        SoulsLand.Tile t = last;
        if (t == null || t.cx != cx || t.cz != cz) {
            last = t = land.tile(cx, cz);
        }
        return t;
    }

    @Override
    public double compute(FunctionContext context) {
        if (land == null) {
            return 0;
        }
        int x = context.blockX(), y = context.blockY(), z = context.blockZ();
        if (value == Value.BIOME) {
            return land.biome(x, z);
        }
        if (value == Value.ROUGH) {
            return Math.max(-60, Math.min(60, (land.low(x, z) - 8 - y) * .125 + .4));
        }
        SoulsLand.Tile t = tile(x >> 4, z >> 4);
        int i = (x & 15) << 4 | z & 15;
        return switch (value) {
            case LAND -> y > t.top[i] ? -4 : Math.min(4, (t.top[i] + 1 - y) * .25);
            case DEEP -> Math.max(-60, Math.min(60, (SoulsLand.SEA + t.height[i] - y) * .15));
            case CLOSE -> t.shut[i] * Math.max(0, Math.min(8, 8 - (SoulsLand.SEA + t.height[i] - y) * .8));
            default -> Math.max(-4, Math.min(4, (SoulsLand.SEA + t.height[i] - y) / 128));
        };
    }

    @Override
    public void fillArray(double[] array, ContextProvider provider) {
        provider.fillAllDirectly(array, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        NoiseHolder n = visitor.visitNoise(noise);
        return visitor.apply(n == noise || n.noise() == noise.noise() ? new SoulsLandFunction(n, value, land) : new SoulsLandFunction(n, value));
    }

    @Override
    public double minValue() {
        return value.min;
    }

    @Override
    public double maxValue() {
        return value.max;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return KEY;
    }
}
