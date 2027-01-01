// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod;

import com.starkinhon.battlegroundsmod.world.PecaBlock;
import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// The real things of the remade places (Stark 2026-12-31): antennas, railings, lamp posts, tables, stools, stone lanterns...
// so no fence, bars or slab has to play one. The list between the marks, the models, names, tags and loot come from
// tools/mundo/blocos/faz_blocos.py; run it again after a change there.
public final class CenaBlocks {
    private CenaBlocks() {
    }

    static void init() {
        // >>> faz_blocos.py
        eixo("mastro_de_metal", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(6.5, 0, 6.5, 9.5, 16, 9.5));
        eixo("haste_de_metal", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(7.25, 0, 7.25, 8.75, 16, 8.75));
        lado("antena_de_tv", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(0.4, 0, 0, 15.6, 16, 16));
        lado("parabolica", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(1.5, 0, 0.4, 14.5, 15, 13));
        lado("ar_condicionado", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(1, 0, 5, 15.6, 14, 13));
        junta("guarda_corpo_de_metal", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(7, 0, 7, 9, 16, 9), Block.box(7, 3, 0, 9, 15.2, 7));
        junta("guarda_corpo_branco", MapColor.STONE, SoundType.STONE, 1.5f, 0, true, Block.box(6, 0, 6, 10, 16, 10), Block.box(6.5, 3, 0, 9.5, 15.2, 6.5));
        junta("guarda_corpo_de_madeira", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(6, 0, 6, 10, 16, 10), Block.box(6.5, 3, 0, 9.5, 15.2, 6.5));
        junta("guarda_corpo_escuro", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(6, 0, 6, 10, 16, 10), Block.box(6.5, 3, 0, 9.5, 15.2, 6.5));
        junta("guarda_corpo_vermelho", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(6, 0, 6, 10, 16, 10), Block.box(6.5, 3, 0, 9.5, 15.2, 6.5));
        junta("alambrado", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(7.2, 0, 7.2, 8.8, 16, 8.8), Block.box(7.6, 0, 0, 8.4, 16, 7.2));
        lado("toldo_de_loja_azul", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, false, Block.box(0, 4.6, 0, 16, 15.8, 16));
        lado("toldo_de_loja_laranja", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, false, Block.box(0, 4.6, 0, 16, 15.8, 16));
        lado("toldo_de_loja_verde", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, false, Block.box(0, 4.6, 0, 16, 15.8, 16));
        lado("toldo_de_loja_vermelho", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, false, Block.box(0, 4.6, 0, 16, 15.8, 16));
        livre("lona_azul", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(0, 0, 0, 16, 1, 16));
        livre("lona_laranja", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(0, 0, 0, 16, 1, 16));
        livre("lona_verde", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(0, 0, 0, 16, 1, 16));
        livre("lona_vermelho", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(0, 0, 0, 16, 1, 16));
        eixo("poste_de_madeira", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(6, 0, 6, 10, 16, 10));
        eixo("poste_de_madeira_escura", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(6, 0, 6, 10, 16, 10));
        eixo("poste_vermelho", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(6, 0, 6, 10, 16, 10));
        lado("poste_com_braco", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(5.6, 0, 0, 10.4, 16, 10.4));
        lado("travessa_de_poste", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(0, 0, 6, 16, 16, 10));
        lado("transformador", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(3, 0, 0, 13, 16, 10));
        lado("luminaria_de_poste", MapColor.METAL, SoundType.METAL, 1.5f, 15, true, Block.box(5.4, 0, 0, 10.6, 13, 10));
        livre("globo_de_rua", MapColor.METAL, SoundType.METAL, 1.5f, 15, true, Block.box(4, 0, 4, 12, 15.6, 12));
        livre("luz_de_teto", MapColor.METAL, SoundType.METAL, 1.5f, 15, true, Block.box(3, 13.3, 3, 13, 16, 13));
        livre("pendente", MapColor.METAL, SoundType.METAL, 1.5f, 14, true, Block.box(4.4, 4, 4.4, 11.6, 16, 11.6));
        livre("mesa_de_bar", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0.6, 0, 0.6, 15.4, 16, 15.4));
        livre("mesa_redonda", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0, 0, 0, 16, 16, 16));
        livre("banqueta", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(3, 0, 3, 13, 11, 13));
        livre("banqueta_de_madeira", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(3, 0, 3, 13, 11, 13));
        lado("banco_de_praca", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Shapes.or(Block.box(0, 0, 2, 16, 8.2, 13), Block.box(0, 8.2, 11.5, 16, 16, 13)));
        lado("sofa_vermelho", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Shapes.or(Block.box(0, 0, 1.5, 16, 8.4, 16), Block.box(0, 8.4, 12, 16, 16, 16)));
        lado("sofa_verde", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Shapes.or(Block.box(0, 0, 1.5, 16, 8.4, 16), Block.box(0, 8.4, 12, 16, 16, 16)));
        lado("sofa_azul", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Shapes.or(Block.box(0, 0, 1.5, 16, 8.4, 16), Block.box(0, 8.4, 12, 16, 16, 16)));
        lado("sofa_cinza", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Shapes.or(Block.box(0, 0, 1.5, 16, 8.4, 16), Block.box(0, 8.4, 12, 16, 16, 16)));
        lado("mesa_de_escritorio", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(0, 0, 0, 16, 15.6, 16));
        lado("computador", MapColor.METAL, SoundType.METAL, 1.5f, 5, true, Block.box(2, 0, 2.5, 14, 12, 12));
        lado("cadeira_de_escritorio", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Shapes.or(Block.box(3, 0, 3, 13, 9, 13), Block.box(3.8, 9, 12, 12.2, 16, 13.4)));
        lado("cabideiro", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(0.5, 0, 3, 15.5, 16, 13));
        lado("varal", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, false, Block.box(0, 4, 7.6, 16, 15.2, 8.4));
        lado("prateleira_de_loja", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(0, 0, 3.2, 16, 16, 10.4));
        lado("prateleira_de_loja_2", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(0, 0, 3.2, 16, 16, 10.4));
        lado("fliperama", MapColor.METAL, SoundType.METAL, 1.5f, 10, true, Block.box(0.4, 0, 0, 15.6, 16, 15));
        lado("pia_de_cozinha", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(0, 0, 1, 16, 16, 16));
        lado("alca_de_trem", MapColor.METAL, SoundType.METAL, 1.5f, 0, false, Block.box(0, 4.4, 7.5, 16, 14, 8.5));
        alto("armario_de_carvalho", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0, 0, 0.7, 16, 16, 16), Block.box(0, 0, 0.7, 16, 16, 16));
        alto("armario_de_abeto", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0, 0, 0.7, 16, 16, 16), Block.box(0, 0, 0.7, 16, 16, 16));
        alto("armario_de_betula", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0, 0, 0.7, 16, 16, 16), Block.box(0, 0, 0.7, 16, 16, 16));
        alto("armario_de_carvalho_escuro", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0, 0, 0.7, 16, 16, 16), Block.box(0, 0, 0.7, 16, 16, 16));
        alto("armario_de_cerejeira", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0, 0, 0.7, 16, 16, 16), Block.box(0, 0, 0.7, 16, 16, 16));
        alto("geladeira", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(0.6, 0, 0.4, 15.4, 16, 16), Block.box(0.6, 0, 0.4, 15.4, 15.6, 16));
        livre("chabudai", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0.5, 0, 0.5, 15.5, 9, 15.5));
        livre("zabuton_vermelho", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(2, 0, 2, 14, 2.6, 14));
        livre("zabuton_azul", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(2, 0, 2, 14, 2.6, 14));
        livre("zabuton_verde", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(2, 0, 2, 14, 2.6, 14));
        lado("futon", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(0.3, 0, 0, 15.7, 4.4, 16));
        lado("noren_azul", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, false, Block.box(0, 4, 7.4, 16, 15.6, 8.6));
        lado("noren_vermelho", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, false, Block.box(0, 4, 7.4, 16, 15.6, 8.6));
        livre("toro_de_pedra", MapColor.STONE, SoundType.STONE, 1.5f, 13, true, Block.box(1.6, 0, 1.6, 14.4, 16, 14.4));
        livre("braseiro", MapColor.METAL, SoundType.METAL, 1.5f, 15, true, Block.box(1, 0, 1, 15, 16, 15));
        livre("tocheiro", MapColor.WOOD, SoundType.WOOD, 1.5f, 14, true, Block.box(3, 0, 6.4, 13, 16, 9.6));
        livre("caixa_de_laranjas", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(1, 0, 1, 15, 10.6, 15));
        livre("caixa_de_macas", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(1, 0, 1, 15, 10.6, 15));
        livre("caixa_de_verduras", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(1, 0, 1, 15, 10.6, 15));
        livre("caixa_de_peixes", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(1, 0, 1, 15, 10.6, 15));
        livre("caixote", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0, 0, 0, 16, 16, 16));
        livre("sacos_de_arroz", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(1, 0, 0.8, 15.4, 11.5, 15.2));
        livre("lixeira", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(2.4, 0, 2.4, 13.6, 14.8, 13.6));
        lado("caixa_de_correio", MapColor.METAL, SoundType.METAL, 1.5f, 0, true, Block.box(2.6, 0, 3.6, 13.4, 16, 12.4));
        eixo("poste_de_treino", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(1.6, 0, 1.6, 14.4, 16, 14.4));
        eixo("poste_de_treino_com_corda", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0.9, 0, 0.9, 15.1, 16, 15.1));
        eixo("tronco_fino", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(3.6, 0, 3.6, 12.4, 16, 12.4));
        lado("cruz_de_tronco", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0, 0, 2.4, 16, 16, 13.6));
        lado("marionete_pendurada", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, false, Block.box(0.4, 0, 4.2, 15.6, 16, 11.8));
        lado("marionete_pendurada_clara", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, false, Block.box(0.4, 0, 4.2, 15.6, 16, 11.8));
        lado("marionete_pendurada_escura", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, false, Block.box(0.4, 0, 4.2, 15.6, 16, 11.8));
        lado("pecas_de_marionete", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, false, Block.box(1, 0, 1.4, 15, 6.6, 15.4));
        lado("estante_de_pergaminhos", MapColor.WOOD, SoundType.WOOD, 1.5f, 0, true, Block.box(0, 0, 4, 16, 16, 16));
        lado("pergaminho_aberto", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, false, Block.box(1.6, 0, 1, 14.4, 2, 15));
        livre("ovos_de_cobra", MapColor.STONE, SoundType.STONE, 1.5f, 0, true, Block.box(0.9, 0, 1.25, 14.75, 10.12, 15.02));
        livre("ovo_de_cobra_grande", MapColor.STONE, SoundType.STONE, 1.5f, 0, true, Block.box(1, 0, 1, 15, 16, 15));
        livre("flor_de_papel", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, false, Block.box(1.4, 0, 1.4, 14.6, 11, 14.6));
        livre("folhas_de_papel", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, false, Block.box(1, 0.1, 1, 14.4, 1, 14));
        livre("incenso", MapColor.METAL, SoundType.METAL, 1.5f, 3, true, Block.box(4, 0, 4, 12, 12.1, 12));
        livre("garrafa_de_saque", MapColor.STONE, SoundType.STONE, 1.5f, 0, true, Block.box(3, 0, 2.8, 13.2, 9.4, 10.8));
        lado("kunai_fincada", MapColor.METAL, SoundType.METAL, 1.5f, 0, false, Block.box(6.6, 0, 7.4, 9.4, 10.8, 8.6));
        livre("papel_dobrado_cheio", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(0, 0, 0, 16, 16, 16));
        livre("pele_de_cobra", MapColor.WOOL, SoundType.WOOL, 0.6f, 0, true, Block.box(0, 0, 0, 16, 16, 16));
        // <<< faz_blocos.py
    }

    // one way only
    private static void livre(String name, MapColor color, SoundType sound, float strength, int light, boolean solid, VoxelShape shape) {
        add(name, color, sound, strength, light, solid, p -> new PecaBlock.Livre(p, shape));
    }

    // turned to one of the four sides
    private static void lado(String name, MapColor color, SoundType sound, float strength, int light, boolean solid, VoxelShape shape) {
        add(name, color, sound, strength, light, solid, p -> new PecaBlock.Lado(p, shape));
    }

    // standing or lying along x or z
    private static void eixo(String name, MapColor color, SoundType sound, float strength, int light, boolean solid, VoxelShape shape) {
        add(name, color, sound, strength, light, solid, p -> new PecaBlock.Eixo(p, shape));
    }

    // joined to the neighbours, as a fence is
    private static void junta(String name, MapColor color, SoundType sound, float strength, int light, boolean solid, VoxelShape post, VoxelShape arm) {
        add(name, color, sound, strength, light, solid, p -> new PecaBlock.Junta(p, post, arm));
    }

    // two blocks tall, turned to one of the four sides
    private static void alto(String name, MapColor color, SoundType sound, float strength, int light, boolean solid, VoxelShape lower, VoxelShape upper) {
        add(name, color, sound, strength, light, solid, p -> new PecaBlock.Alto(p, lower, upper));
    }

    private static void add(String name, MapColor color, SoundType sound, float strength, int light, boolean solid,
            Function<BlockBehaviour.Properties, Block> maker) {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.of().mapColor(color).strength(strength).sound(sound).noOcclusion()
                .lightLevel(state -> light);
        ModBlocks.BLOCK_ITEMS.registerSimpleBlockItem(ModBlocks.BLOCKS.registerBlock(name, maker, solid ? p : p.noCollission()));
    }
}
