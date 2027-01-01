// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.universe.incursao;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

// The pirates' ship of the mod (world/PirateShipFeature) at the size of who leads it: three masts, black sails with the skull, a stern castle
// high enough to look down on a bridge. Block by block, always the same: the cutscene draws it sailing in and the fight finds it standing.
// x along it (bow to -x), y from the water's own block, z across.
public final class Navio {
    public static final int MEIO = 19, CONVES = 6, CASTELO = CONVES + 5, QUILHA = -5;
    private static final double BOCA = 5.4;
    private static Map<BlockPos, BlockState> pronto;

    private final Map<BlockPos, BlockState> m = new LinkedHashMap<>();
    private final Random q = new Random(7);

    private Navio() {
    }

    public static synchronized Map<BlockPos, BlockState> blocos() {
        if (pronto == null) {
            Navio n = new Navio();
            n.faz();
            pronto = n.m;
        }
        return pronto;
    }

    private void p(int x, int y, int z, BlockState s) {
        m.put(new BlockPos(-x, y, z), s);
    }

    private static double largo(int x, int y) {
        double k = (double) x / (MEIO + 1), plano = k > 0 ? 1 - Math.pow(k, 2.1) : 1 - .28 * Math.pow(-k, 3);
        double sobe = (double) (y - QUILHA) / (CONVES - QUILHA);
        return BOCA * Math.max(0, plano) * (.38 + .62 * Math.pow(Math.min(1, sobe), .6));
    }

    private static BlockState viga(Direction.Axis eixo) {
        return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, eixo);
    }

    private static BlockState grade(Direction d) {
        return Blocks.DARK_OAK_FENCE.defaultBlockState().setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), true).setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d.getOpposite()), true);
    }

    private void faz() {
        BlockState casco = Blocks.DARK_OAK_PLANKS.defaultBlockState(), escuro = Blocks.BLACKSTONE.defaultBlockState(), faixa = Blocks.POLISHED_BLACKSTONE.defaultBlockState(), piso = Blocks.SPRUCE_PLANKS.defaultBlockState(),
                ar = Blocks.AIR.defaultBlockState(), luz = Blocks.SHROOMLIGHT.defaultBlockState();
        int popa = -MEIO, castelo = -MEIO + 9;
        for (int x = popa; x <= MEIO; x++) {
            for (int y = QUILHA; y <= CONVES; y++) {
                int w = (int) Math.round(largo(x, y)), b = (int) Math.round(largo(x, y - 1));
                for (int z = -w; z <= w; z++) {
                    boolean fora = Math.abs(z) == w || y == QUILHA || x == popa || Math.abs(z) >= b || Math.abs(z) > (int) Math.round(largo(x + 1, y));
                    p(x, y, z, y == CONVES ? Math.abs(z) == w ? viga(Direction.Axis.X) : piso : !fora ? ar : y == CONVES - 1 ? viga(Direction.Axis.X) : y < 0 ? q.nextInt(5) == 0 ? faixa : escuro : casco);
                }
                // the gun ports along the side
                if (y == 3 && Math.floorMod(x, 4) == 0 && x > popa + 2 && x < MEIO - 6) {
                    for (int l = -1; l <= 1; l += 2) {
                        p(x, y, l * w, Blocks.POLISHED_BLACKSTONE_SLAB.defaultBlockState());
                        p(x, y, l * (w + 1), Blocks.COAL_BLOCK.defaultBlockState());
                    }
                }
            }
            int w = (int) Math.round(largo(x, CONVES));
            if (x > castelo && w > 0) {
                p(x, CONVES + 1, w, grade(Direction.EAST));
                p(x, CONVES + 1, -w, grade(Direction.EAST));
            }
        }
        // the stern castle, two rooms high, all lit from inside
        for (int x = popa; x <= castelo; x++) {
            int w = (int) Math.round(largo(x, CONVES));
            for (int z = -w; z <= w; z++) {
                boolean lado = Math.abs(z) == w || x == popa || x == castelo;
                for (int y = CONVES + 1; y < CASTELO; y++) {
                    boolean janela = (y - CONVES == 2 || y - CONVES == 3) && (Math.abs(z) == w ? Math.floorMod(x, 3) == 0 : x == popa && Math.floorMod(z, 2) == 0), porta = x == castelo && z == 0 && y < CONVES + 3;
                    p(x, y, z, porta ? ar : janela ? Blocks.ORANGE_STAINED_GLASS.defaultBlockState() : lado ? casco : y == CASTELO - 1 && Math.floorMod(x, 3) == 1 && z == 0 ? luz : ar);
                }
                p(x, CASTELO, z, Math.abs(z) == w || x == popa || x == castelo ? viga(Math.abs(z) == w ? Direction.Axis.X : Direction.Axis.Z) : piso);
                if (Math.abs(z) == w) {
                    p(x, CASTELO + 1, z, grade(Direction.EAST));
                } else if (x == popa) {
                    p(x, CASTELO + 1, z, grade(Direction.NORTH));
                }
            }
        }
        for (int l = -1; l <= 1; l += 2) {
            p(popa, CASTELO + 2, l * (int) Math.round(largo(popa, CONVES)), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
        }
        for (int x = MEIO - 3; x <= MEIO + 8; x++) {
            p(x, CONVES + 1 + (x - MEIO + 3) / 3, 0, viga(Direction.Axis.X));
        }
        mastro(9, 19, 6);
        mastro(-1, 24, 8);
        mastro(-13, 21, 5);
    }

    private void mastro(int x, int alto, int larga) {
        int pe = x < -MEIO + 9 ? CASTELO : CONVES;
        for (int y = pe; y <= CONVES + alto; y++) {
            p(x, y, 0, Blocks.DARK_OAK_LOG.defaultBlockState());
        }
        int y0 = pe + 4, y1 = CONVES + alto - 2, meio = (y0 + y1) / 2 + 1;
        vela(x, y0, meio - 2, larga, x == -1);
        vela(x, meio, y1, larga - 2, false);
        for (int i = 1; i <= 4; i++) {
            p(x - i, CONVES + alto, 0, Blocks.BLACK_WOOL.defaultBlockState());
            p(x - i, CONVES + alto - 1, 0, i == 2 ? Blocks.BONE_BLOCK.defaultBlockState() : Blocks.BLACK_WOOL.defaultBlockState());
        }
    }

    // A black sail bellied to the bow; the big one of the middle has the skull.
    private static final String[] CAVEIRA = {"..###..", ".#####.", ".#.#.#.", ".#####.", "..#.#.."};

    private void vela(int x, int y0, int y1, int larga, boolean caveira) {
        for (int z = -larga; z <= larga; z++) {
            p(x, y1 + 1, z, viga(Direction.Axis.Z));
            for (int y = y0; y <= y1; y++) {
                double ao = 1 - Math.pow(z / (larga + .5), 2), desce = Math.sin(Math.PI * (y - y0 + .5) / (y1 - y0 + 1.)), b = 2.2 * ao * desce;
                int i = (y0 + y1) / 2 + 2 - y, j = z + 3;
                boolean osso = caveira && i >= 0 && i < 5 && j >= 0 && j < 7 && CAVEIRA[i].charAt(j) == '#', rasgo = y == y0 && Math.floorMod(z * 7, 5) == 1;
                if (!rasgo) {
                    p(x + 1 + (int) Math.round(b), y, z, (osso ? Blocks.WHITE_WOOL : Blocks.BLACK_WOOL).defaultBlockState());
                }
            }
        }
    }
}
