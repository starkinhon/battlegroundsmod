// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

// The mod's own sounds (files in assets/soulsbattlegrounds/sounds, listed in sounds.json).
// Sounds played at a spot in the world must be mono, or Minecraft won't fade them with distance.
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, BattlegroundsMod.MODID);

    // Madara's fire stream, played at the mouth when the fire comes out.
    public static final Supplier<SoundEvent> KATON = register("katon");
    // Played for everyone in the Mangekyo cutscene when the camera zooms on the face.
    public static final Supplier<SoundEvent> SHARINGAN = register("sharingan");
    // Bills: his voice saying "Hakai." with the subtitle, and the body starting to fall apart under the Hakai.
    public static final Supplier<SoundEvent> HAKAI_VOZ = register("hakai_voz");
    public static final Supplier<SoundEvent> HAKAI_PULVERIZAR = register("hakai_pulverizar");
    // The hakai ball charging over his hand until it is thrown.
    public static final Supplier<SoundEvent> HAKAI_BOLA = register("hakai_bola");
    // The hakaizinho flicked off his finger, and whatever it pulverizes (an attack, or someone it erases).
    public static final Supplier<SoundEvent> HAKAIZINHO = register("hakaizinho");
    public static final Supplier<SoundEvent> HAKAIZINHO_PULVERIZAR = register("hakaizinho_pulverizar");

    // The Colônia do Jogo do Abate's air (client/fx/ColoniaAirFx), built from noise by tools/sounds/colonia_sounds.py: the
    // wind through the ruins and a burning building's roar (both looped), a far collapse and the far cursed-energy blast.
    public static final Supplier<SoundEvent> COLONIA_VENTO = register("colonia_vento");
    public static final Supplier<SoundEvent> COLONIA_FOGO = register("colonia_fogo");
    public static final Supplier<SoundEvent> COLONIA_DESABAMENTO = register("colonia_desabamento");
    public static final Supplier<SoundEvent> COLONIA_ESTRONDO = register("colonia_estrondo");
    // The Outono de Kyoto's air (client/fx/KyotoAirFx), built from noise and tones by tools/sounds/kyoto_sounds.py: the
    // leaves in the wind (looped), a far temple bell, crows, the bell cricket at night, bamboo knocking and the shishi-odoshi.
    public static final Supplier<SoundEvent> KYOTO_FOLHAS = register("kyoto_folhas");
    public static final Supplier<SoundEvent> KYOTO_SINO = register("kyoto_sino");
    public static final Supplier<SoundEvent> KYOTO_CORVO = register("kyoto_corvo");
    public static final Supplier<SoundEvent> KYOTO_SUZUMUSHI = register("kyoto_suzumushi");
    public static final Supplier<SoundEvent> KYOTO_BAMBU = register("kyoto_bambu");
    public static final Supplier<SoundEvent> KYOTO_SHISHI = register("kyoto_shishi");
    // The Templos Antigos' air (client/fx/TemploAirFx), built by tools/sounds/templo_sounds.py: the wind in the cedars
    // (looped), the big bell, the doves taking off, the black kite, the bush warbler by day and the owl at night.
    public static final Supplier<SoundEvent> TEMPLO_VENTO = register("templo_vento");
    public static final Supplier<SoundEvent> TEMPLO_SINO = register("templo_sino");
    public static final Supplier<SoundEvent> TEMPLO_ASAS = register("templo_asas");
    public static final Supplier<SoundEvent> TEMPLO_TOBI = register("templo_tobi");
    public static final Supplier<SoundEvent> TEMPLO_UGUISU = register("templo_uguisu");
    public static final Supplier<SoundEvent> TEMPLO_CORUJA = register("templo_coruja");
    public static final Supplier<SoundEvent> HANAMI_FOLHAS = register("hanami_folhas");
    public static final Supplier<SoundEvent> HANAMI_PASSARO = register("hanami_passaro");
    public static final Supplier<SoundEvent> HANAMI_GRILO = register("hanami_grilo");
    public static final Supplier<SoundEvent> HANAMI_CORACAO = register("hanami_coracao");
    public static final Supplier<SoundEvent> ALDEIA_ARROZ = register("aldeia_arroz");
    public static final Supplier<SoundEvent> ALDEIA_SAPO = register("aldeia_sapo");
    public static final Supplier<SoundEvent> ALDEIA_HIGURASHI = register("aldeia_higurashi");
    public static final Supplier<SoundEvent> ALDEIA_BOLHA = register("aldeia_bolha");
    public static final Supplier<SoundEvent> DAGON_VENTO = register("dagon_vento");
    public static final Supplier<SoundEvent> DAGON_ABISMO = register("dagon_abismo");
    public static final Supplier<SoundEvent> DAGON_ONDA = register("dagon_onda");
    public static final Supplier<SoundEvent> JOGO_RONCO = register("jogo_ronco");
    public static final Supplier<SoundEvent> JOGO_CHIADO = register("jogo_chiado");
    public static final Supplier<SoundEvent> JOGO_BORBULHA = register("jogo_borbulha");
    public static final Supplier<SoundEvent> JOGO_PLOP = register("jogo_plop");
    public static final Supplier<SoundEvent> JOGO_BAQUE = register("jogo_baque");
    public static final Supplier<SoundEvent> JOGO_EXPLOSAO = register("jogo_explosao");
    public static final Supplier<SoundEvent> JOGO_TROVAO = register("jogo_trovao");
    public static final Supplier<SoundEvent> FLORESTA_DRONE = register("floresta_drone");
    public static final Supplier<SoundEvent> FLORESTA_RANGIDO = register("floresta_rangido");
    public static final Supplier<SoundEvent> FLORESTA_GOTA = register("floresta_gota");
    public static final Supplier<SoundEvent> FLORESTA_SOPRO = register("floresta_sopro");
    // Shibuya's air and metro (client/fx/ShibuyaAirFx, ShibuyaMetro), built from noise by tools/sounds/shibuya_sounds.py.
    public static final Supplier<SoundEvent> SHIBUYA_CIDADE = register("shibuya_cidade");
    public static final Supplier<SoundEvent> SHIBUYA_NEON = register("shibuya_neon");
    public static final Supplier<SoundEvent> SHIBUYA_ESTALO = register("shibuya_estalo");
    public static final Supplier<SoundEvent> SHIBUYA_VAPOR = register("shibuya_vapor");
    public static final Supplier<SoundEvent> SHIBUYA_CARRO = register("shibuya_carro");
    public static final Supplier<SoundEvent> SHIBUYA_SIRENE = register("shibuya_sirene");
    public static final Supplier<SoundEvent> SHIBUYA_SIRENE_LONGE = register("shibuya_sirene_longe");
    public static final Supplier<SoundEvent> METRO_RONCO = register("metro_ronco");
    public static final Supplier<SoundEvent> METRO_MOTOR = register("metro_motor");
    public static final Supplier<SoundEvent> METRO_FREIO = register("metro_freio");
    public static final Supplier<SoundEvent> METRO_TRILHO = register("metro_trilho");
    public static final Supplier<SoundEvent> METRO_PORTA = register("metro_porta");
    public static final Supplier<SoundEvent> METRO_AVISO = register("metro_aviso");
    public static final Supplier<SoundEvent> METRO_CHEGADA = register("metro_chegada");
    public static final Supplier<SoundEvent> METRO_PINPON = register("metro_pinpon");
    public static final Supplier<SoundEvent> METRO_MELODIA = register("metro_melodia");
    // Base combat, made by Stark in the SFX studio (sounds/combate, CC0 or free-to-use banks). Several files in one event =
    // variations, Minecraft picks one each time. Played from souls_skills/padrao.*.json and from Melee, SwordArts, FlightClient
    // and ReverseCurse.
    public static final Supplier<SoundEvent> COMBATE_ERRO = register("combate_erro");
    public static final Supplier<SoundEvent> COMBATE_GOLPE = register("combate_golpe");
    public static final Supplier<SoundEvent> COMBATE_FINAL = register("combate_final");
    public static final Supplier<SoundEvent> COMBATE_CARREGADO = register("combate_carregado");
    public static final Supplier<SoundEvent> COMBATE_AVANCO = register("combate_avanco");
    public static final Supplier<SoundEvent> COMBATE_DASH_ATAQUE = register("combate_dash_ataque");
    public static final Supplier<SoundEvent> COMBATE_ESPADA_AR = register("combate_espada_ar");
    public static final Supplier<SoundEvent> COMBATE_ESPADA_HIT = register("combate_espada_hit");
    public static final Supplier<SoundEvent> COMBATE_PARRY = register("combate_parry");
    public static final Supplier<SoundEvent> COMBATE_QUEBRA = register("combate_quebra");
    public static final Supplier<SoundEvent> COMBATE_ESQUIVA = register("combate_esquiva");
    public static final Supplier<SoundEvent> COMBATE_DESVIO = register("combate_desvio");
    public static final Supplier<SoundEvent> VOO_BOOM = register("voo_boom");
    public static final Supplier<SoundEvent> VOO_ESQUIVA = register("voo_esquiva");
    public static final Supplier<SoundEvent> REVERSAO = register("reversao");
    // The Playful Cloud's combo hits (Stark's Japanese punch sounds): a medium punch for hits 1-4, a big one for the 5th.
    public static final Supplier<SoundEvent> NUVEM_GOLPE = register("nuvem_golpe");
    public static final Supplier<SoundEvent> NUVEM_FINAL = register("nuvem_final");
    // Shigaraki custom SFX (Stark's Skills Definitivas), layered on top of the existing skill sounds.
    public static final Supplier<SoundEvent> SHIGARAKI_Z_PEGA = register("shigaraki_z_pega");
    public static final Supplier<SoundEvent> SHIGARAKI_Z_ERRA = register("shigaraki_z_erra");
    public static final Supplier<SoundEvent> SHIGARAKI_DECAY_BLOCO = register("shigaraki_decay_bloco");
    public static final Supplier<SoundEvent> SHIGARAKI_X_ONDA = register("shigaraki_x_onda");
    public static final Supplier<SoundEvent> SHIGARAKI_C_PLANTAR = register("shigaraki_c_plantar");
    public static final Supplier<SoundEvent> SHIGARAKI_C_PEGAR = register("shigaraki_c_pegar");
    public static final Supplier<SoundEvent> SHIGARAKI_B_ALVO = register("shigaraki_b_alvo");
    public static final Supplier<SoundEvent> SHIGARAKI_B_SUGAR = register("shigaraki_b_sugar");
    public static final Supplier<SoundEvent> SHIGARAKI_B_ROUBADO = register("shigaraki_b_roubado");
    public static final Supplier<SoundEvent> SHIGARAKI_V_TENTACULOS = register("shigaraki_v_tentaculos");
    public static final Supplier<SoundEvent> SHIGARAKI_V_ACERTO = register("shigaraki_v_acerto");
    public static final Supplier<SoundEvent> SHIGARAKI_DECAY_ENTIDADE = register("shigaraki_decay_entidade");
    public static final Supplier<SoundEvent> SHIGARAKI_SHIFTZ_REGEN = register("shigaraki_shiftz_regen");
    public static final Supplier<SoundEvent> SHIGARAKI_SHIFTV_FIM = register("shigaraki_shiftv_fim");
    // Gojo, the moves without a mix of Stark's (tools/sounds/gojo_sounds.py; the Expansão is his).
    public static final Supplier<SoundEvent> GOJO_AZUL_JUNTA = register("gojo_azul_junta", 64);
    public static final Supplier<SoundEvent> GOJO_AZUL_LANCA = register("gojo_azul_lanca", 80);
    public static final Supplier<SoundEvent> GOJO_AZUL_SUGA = register("gojo_azul_suga", 96);
    public static final Supplier<SoundEvent> GOJO_AZUL_SOME = register("gojo_azul_some", 80);
    public static final Supplier<SoundEvent> GOJO_AZUL_CARGA = register("gojo_azul_carga", 96);
    public static final Supplier<SoundEvent> GOJO_AZUL_SOLTA = register("gojo_azul_solta", 128);
    public static final Supplier<SoundEvent> GOJO_AZUL_GIRA = register("gojo_azul_gira", 128);
    public static final Supplier<SoundEvent> GOJO_AZUL_ESMAGA = register("gojo_azul_esmaga", 96);
    public static final Supplier<SoundEvent> GOJO_AZUL_ENGOLE = register("gojo_azul_engole", 96);
    public static final Supplier<SoundEvent> GOJO_AZUL_IMPLODE = register("gojo_azul_implode", 256);
    public static final Supplier<SoundEvent> GOJO_AZUL_PARA = register("gojo_azul_para", 96);
    public static final Supplier<SoundEvent> GOJO_AZUL_SEGUE = register("gojo_azul_segue", 96);
    public static final Supplier<SoundEvent> GOJO_AZUL_MOVE = register("gojo_azul_move", 64);
    public static final Supplier<SoundEvent> GOJO_AZUL_ATIRA = register("gojo_azul_atira", 160);
    public static final Supplier<SoundEvent> GOJO_AZUL_EXPLODE = register("gojo_azul_explode", 256);
    public static final Supplier<SoundEvent> GOJO_AZUL_ORBITA = register("gojo_azul_orbita", 128);
    public static final Supplier<SoundEvent> GOJO_FLASH_PUXA = register("gojo_flash_puxa", 96);
    public static final Supplier<SoundEvent> GOJO_FLASH_LENTO = register("gojo_flash_lento", 96);
    public static final Supplier<SoundEvent> GOJO_FLASH_SOCO = register("gojo_flash_soco", 256);
    public static final Supplier<SoundEvent> GOJO_FLASH_ONDA = register("gojo_flash_onda", 128);
    public static final Supplier<SoundEvent> GOJO_FLASH_ONDA_FINAL = register("gojo_flash_onda_final", 160);
    public static final Supplier<SoundEvent> GOJO_FLASH_ARREMESSA = register("gojo_flash_arremessa", 256);
    public static final Supplier<SoundEvent> GOJO_FLASH_IMPACTO = register("gojo_flash_impacto", 160);
    public static final Supplier<SoundEvent> GOJO_VERMELHO_ACENDE = register("gojo_vermelho_acende", 64);
    public static final Supplier<SoundEvent> GOJO_VERMELHO_CARGA = register("gojo_vermelho_carga", 96);
    public static final Supplier<SoundEvent> GOJO_VERMELHO_SEGURA = register("gojo_vermelho_segura", 96);
    public static final Supplier<SoundEvent> GOJO_VERMELHO_RABOS = register("gojo_vermelho_rabos", 96);
    public static final Supplier<SoundEvent> GOJO_VERMELHO_DISPARA = register("gojo_vermelho_dispara", 192);
    public static final Supplier<SoundEvent> GOJO_VERMELHO_DISPARA_FORTE = register("gojo_vermelho_dispara_forte", 320);
    public static final Supplier<SoundEvent> GOJO_VERMELHO_QUEIMA_ROUPA = register("gojo_vermelho_queima_roupa", 256);
    public static final Supplier<SoundEvent> GOJO_VERMELHO_PREPARA = register("gojo_vermelho_prepara", 64);
    public static final Supplier<SoundEvent> GOJO_VERMELHO_ACERTA = register("gojo_vermelho_acerta", 128);
    public static final Supplier<SoundEvent> GOJO_VERMELHO_IMPACTO = register("gojo_vermelho_impacto", 256);
    public static final Supplier<SoundEvent> GOJO_ROXO_FORMA = register("gojo_roxo_forma", 128);
    public static final Supplier<SoundEvent> GOJO_ROXO_TOCA = register("gojo_roxo_toca", 128);
    public static final Supplier<SoundEvent> GOJO_ROXO_NASCE = register("gojo_roxo_nasce", 160);
    public static final Supplier<SoundEvent> GOJO_ROXO_CRESCE = register("gojo_roxo_cresce", 160);
    public static final Supplier<SoundEvent> GOJO_ROXO_SEGURA = register("gojo_roxo_segura", 160);
    public static final Supplier<SoundEvent> GOJO_ROXO_LANCA = register("gojo_roxo_lanca", 384);
    public static final Supplier<SoundEvent> GOJO_ROXO_VOA = register("gojo_roxo_voa", 192);
    public static final Supplier<SoundEvent> GOJO_ROXO_APAGA = register("gojo_roxo_apaga", 160);
    public static final Supplier<SoundEvent> GOJO_ROXO_SOME = register("gojo_roxo_some", 192);
    public static final Supplier<SoundEvent> GOJO_ROXO_COLIDE = register("gojo_roxo_colide", 384);
    public static final Supplier<SoundEvent> GOJO_ROXO_NASCE_GIGANTE = register("gojo_roxo_nasce_gigante", 448);
    public static final Supplier<SoundEvent> GOJO_ROXO_EXPLODE = register("gojo_roxo_explode", 512);
    public static final Supplier<SoundEvent> GOJO_VAZIO_SINAL = register("gojo_vazio_sinal", 64);
    public static final Supplier<SoundEvent> GOJO_VAZIO_ESTALA = register("gojo_vazio_estala", 192);
    public static final Supplier<SoundEvent> GOJO_VAZIO_FECHA = register("gojo_vazio_fecha", 192);
    // Madara, the moves without a mix of Stark's (tools/sounds/madara_sounds.py; fixed reach, as with Pain's below).
    public static final Supplier<SoundEvent> MADARA_SUSANOO_ERGUE = register("madara_susanoo_ergue", 64);
    public static final Supplier<SoundEvent> MADARA_SUSANOO_BLOQUEIA = register("madara_susanoo_bloqueia", 96);
    public static final Supplier<SoundEvent> MADARA_SUSANOO_AGARRA = register("madara_susanoo_agarra", 80);
    public static final Supplier<SoundEvent> MADARA_SUSANOO_ESMAGA = register("madara_susanoo_esmaga", 80);
    public static final Supplier<SoundEvent> MADARA_SUSANOO_ARREMESSA = register("madara_susanoo_arremessa", 128);
    public static final Supplier<SoundEvent> MADARA_METEORO_CHAMA = register("madara_meteoro_chama", 192);
    public static final Supplier<SoundEvent> MADARA_METEORO_SEGUNDO = register("madara_meteoro_segundo", 320);
    public static final Supplier<SoundEvent> MADARA_METEORO_CAI = register("madara_meteoro_cai", 320);
    public static final Supplier<SoundEvent> MADARA_METEORO_CAI_LONGO = register("madara_meteoro_cai_longo", 320);
    public static final Supplier<SoundEvent> MADARA_METEORO_IMPACTO = register("madara_meteoro_impacto", 448);
    public static final Supplier<SoundEvent> MADARA_METEORO_DUPLO_IMPACTO = register("madara_meteoro_duplo_impacto", 448);
    public static final Supplier<SoundEvent> MADARA_METEORO_SEGUNDO_IMPACTO = register("madara_meteoro_segundo_impacto", 448);
    public static final Supplier<SoundEvent> MADARA_KATON_PULA = register("madara_katon_pula", 64);
    public static final Supplier<SoundEvent> MADARA_KATON_CARGA = register("madara_katon_carga", 128);
    public static final Supplier<SoundEvent> MADARA_KATON_LANCA = register("madara_katon_lanca", 160);
    public static final Supplier<SoundEvent> MADARA_KATON_VOA = register("madara_katon_voa", 96);
    public static final Supplier<SoundEvent> MADARA_KATON_EXPLODE = register("madara_katon_explode", 320);
    public static final Supplier<SoundEvent> MADARA_KATON_EXPLODE_MENOR = register("madara_katon_explode_menor", 160);
    public static final Supplier<SoundEvent> MADARA_AGARRAO_PREPARA = register("madara_agarrao_prepara", 48);
    public static final Supplier<SoundEvent> MADARA_AGARRAO_SOME = register("madara_agarrao_some", 80);
    public static final Supplier<SoundEvent> MADARA_AGARRAO_ERRA = register("madara_agarrao_erra", 48);
    public static final Supplier<SoundEvent> MADARA_AGARRAO_PEGA = register("madara_agarrao_pega", 80);
    public static final Supplier<SoundEvent> MADARA_AGARRAO_ESMAGA = register("madara_agarrao_esmaga", 160);
    public static final Supplier<SoundEvent> MADARA_IZANAMI_ABRE = register("madara_izanami_abre", 192);
    public static final Supplier<SoundEvent> MADARA_IZANAMI_PARA = register("madara_izanami_para", 192);
    public static final Supplier<SoundEvent> MADARA_IZANAMI_OLHOS = register("madara_izanami_olhos", 192);
    public static final Supplier<SoundEvent> MADARA_IZANAMI_VOLTA = register("madara_izanami_volta", 192);
    public static final Supplier<SoundEvent> MADARA_IZANAMI_FIM = register("madara_izanami_fim", 192);
    public static final Supplier<SoundEvent> MADARA_IZANAMI_MORRE = register("madara_izanami_morre", 192);
    public static final Supplier<SoundEvent> MADARA_CORTE_SACA = register("madara_corte_saca", 80);
    public static final Supplier<SoundEvent> MADARA_CORTE_SOLTA = register("madara_corte_solta", 320);
    public static final Supplier<SoundEvent> MADARA_CORTE_PASSA = register("madara_corte_passa", 128);
    public static final Supplier<SoundEvent> MADARA_CORTE_ACERTA = register("madara_corte_acerta", 96);
    // Sung Jinwoo and his shadows, all their moves (tools/sounds/jinwoo_sounds.py; fixed reach, as with Pain's below).
    public static final Supplier<SoundEvent> JINWOO_ADAGA_AR = register("jinwoo_adaga_ar", 48);
    public static final Supplier<SoundEvent> JINWOO_CORTE = register("jinwoo_corte", 64);
    public static final Supplier<SoundEvent> JINWOO_CORTE_FUNDO = register("jinwoo_corte_fundo", 80);
    public static final Supplier<SoundEvent> JINWOO_ADAGA_RASGA = register("jinwoo_adaga_rasga", 80);
    public static final Supplier<SoundEvent> JINWOO_ADAGA_DASH = register("jinwoo_adaga_dash", 64);
    public static final Supplier<SoundEvent> JINWOO_ADAGA_ONDA = register("jinwoo_adaga_onda", 96);
    public static final Supplier<SoundEvent> JINWOO_ADAGA_ONDA_BATE = register("jinwoo_adaga_onda_bate", 80);
    public static final Supplier<SoundEvent> JINWOO_DANCA_SACA = register("jinwoo_danca_saca", 64);
    public static final Supplier<SoundEvent> JINWOO_DANCA_SOBE = register("jinwoo_danca_sobe", 80);
    public static final Supplier<SoundEvent> JINWOO_SOME = register("jinwoo_some", 48);
    public static final Supplier<SoundEvent> JINWOO_DANCA_DESCE = register("jinwoo_danca_desce", 64);
    public static final Supplier<SoundEvent> JINWOO_DANCA_ESTOURA = register("jinwoo_danca_estoura", 96);
    public static final Supplier<SoundEvent> JINWOO_DANCA_X = register("jinwoo_danca_x", 192);
    public static final Supplier<SoundEvent> JINWOO_RUSH_CARGA = register("jinwoo_rush_carga", 64);
    public static final Supplier<SoundEvent> JINWOO_RUSH_VAI = register("jinwoo_rush_vai", 128);
    public static final Supplier<SoundEvent> JINWOO_RUSH_CORRE = register("jinwoo_rush_corre", 96);
    public static final Supplier<SoundEvent> JINWOO_RUSH_DERRAPA = register("jinwoo_rush_derrapa", 64);
    public static final Supplier<SoundEvent> JINWOO_RUSH_ESTOURA = register("jinwoo_rush_estoura", 192);
    public static final Supplier<SoundEvent> JINWOO_RUSH_FIM = register("jinwoo_rush_fim", 224);
    public static final Supplier<SoundEvent> JINWOO_MAO_INVOCA = register("jinwoo_mao_invoca", 64);
    public static final Supplier<SoundEvent> JINWOO_MAO_SAI = register("jinwoo_mao_sai", 128);
    public static final Supplier<SoundEvent> JINWOO_MAO_PEGA = register("jinwoo_mao_pega", 96);
    public static final Supplier<SoundEvent> JINWOO_MAO_APERTA = register("jinwoo_mao_aperta", 96);
    public static final Supplier<SoundEvent> JINWOO_MAO_DESCE = register("jinwoo_mao_desce", 96);
    public static final Supplier<SoundEvent> JINWOO_MAO_ESMAGA = register("jinwoo_mao_esmaga", 256);
    public static final Supplier<SoundEvent> JINWOO_MAO_ARRASTA = register("jinwoo_mao_arrasta", 128);
    public static final Supplier<SoundEvent> JINWOO_MAO_FECHA = register("jinwoo_mao_fecha", 96);
    public static final Supplier<SoundEvent> JINWOO_MAO_PUNHO = register("jinwoo_mao_punho", 256);
    public static final Supplier<SoundEvent> JINWOO_MAO_PAREDE = register("jinwoo_mao_parede", 128);
    public static final Supplier<SoundEvent> JINWOO_MAO_ARMA = register("jinwoo_mao_arma", 96);
    public static final Supplier<SoundEvent> JINWOO_MAO_LANCA = register("jinwoo_mao_lanca", 160);
    public static final Supplier<SoundEvent> JINWOO_MAO_CHAO = register("jinwoo_mao_chao", 160);
    public static final Supplier<SoundEvent> JINWOO_MAOS_CHAMA = register("jinwoo_maos_chama", 64);
    public static final Supplier<SoundEvent> JINWOO_MAOS_SAEM = register("jinwoo_maos_saem", 96);
    public static final Supplier<SoundEvent> JINWOO_MAOS_PRENDE = register("jinwoo_maos_prende", 96);
    public static final Supplier<SoundEvent> JINWOO_QUEIMA_SOME = register("jinwoo_queima_some", 48);
    public static final Supplier<SoundEvent> JINWOO_QUEIMA_SAI = register("jinwoo_queima_sai", 80);
    public static final Supplier<SoundEvent> JINWOO_QUEIMA_CARA = register("jinwoo_queima_cara", 48);
    public static final Supplier<SoundEvent> JINWOO_QUEIMA_CONE = register("jinwoo_queima_cone", 224);
    public static final Supplier<SoundEvent> JINWOO_DOMINIO_ACORDA = register("jinwoo_dominio_acorda", 128);
    public static final Supplier<SoundEvent> JINWOO_DOMINIO_ABRE = register("jinwoo_dominio_abre", 320);
    public static final Supplier<SoundEvent> JINWOO_DOMINIO_OLHOS = register("jinwoo_dominio_olhos", 256);
    public static final Supplier<SoundEvent> JINWOO_DOMINIO_LEVANTA = register("jinwoo_dominio_levanta", 320);
    public static final Supplier<SoundEvent> JINWOO_DOMINIO_FIM = register("jinwoo_dominio_fim", 160);
    public static final Supplier<SoundEvent> JINWOO_LEGIAO_CORTE = register("jinwoo_legiao_corte", 64);
    public static final Supplier<SoundEvent> JINWOO_ROXO_ORDEM = register("jinwoo_roxo_ordem", 128);
    public static final Supplier<SoundEvent> JINWOO_ROXO_ONDA = register("jinwoo_roxo_onda", 320);
    public static final Supplier<SoundEvent> JINWOO_EXTRAI_ORDEM = register("jinwoo_extrai_ordem", 80);
    public static final Supplier<SoundEvent> JINWOO_ERGASE = register("jinwoo_ergase", 256);
    public static final Supplier<SoundEvent> JINWOO_EXTRAI_LEVANTA = register("jinwoo_extrai_levanta", 96);
    public static final Supplier<SoundEvent> JINWOO_EXTRAI_RESISTE = register("jinwoo_extrai_resiste", 80);
    public static final Supplier<SoundEvent> JINWOO_EXTRAI_PERDE = register("jinwoo_extrai_perde", 80);
    public static final Supplier<SoundEvent> JINWOO_CAPA = register("jinwoo_capa", 256);
    public static final Supplier<SoundEvent> JINWOO_SURGE = register("jinwoo_surge", 64);
    public static final Supplier<SoundEvent> JINWOO_IGRIS_SURGE = register("jinwoo_igris_surge", 128);
    public static final Supplier<SoundEvent> JINWOO_BERU_SURGE = register("jinwoo_beru_surge", 128);
    public static final Supplier<SoundEvent> JINWOO_TANK_SURGE = register("jinwoo_tank_surge", 128);
    public static final Supplier<SoundEvent> JINWOO_IRON_SURGE = register("jinwoo_iron_surge", 128);
    public static final Supplier<SoundEvent> JINWOO_TUSK_SURGE = register("jinwoo_tusk_surge", 128);
    public static final Supplier<SoundEvent> JINWOO_KAISEL_SURGE = register("jinwoo_kaisel_surge", 128);
    public static final Supplier<SoundEvent> JINWOO_GREED_SURGE = register("jinwoo_greed_surge", 128);
    public static final Supplier<SoundEvent> JINWOO_BELLION_SURGE = register("jinwoo_bellion_surge", 128);
    public static final Supplier<SoundEvent> JINWOO_GUARDA = register("jinwoo_guarda", 64);
    public static final Supplier<SoundEvent> JINWOO_SOMBRA_CAI = register("jinwoo_sombra_cai", 80);
    public static final Supplier<SoundEvent> JINWOO_SOMBRA_DOR = register("jinwoo_sombra_dor", 32);
    public static final Supplier<SoundEvent> JINWOO_TROPA_CORTE = register("jinwoo_tropa_corte", 40);
    public static final Supplier<SoundEvent> JINWOO_MAGO_CARREGA = register("jinwoo_mago_carrega", 40);
    public static final Supplier<SoundEvent> JINWOO_MAGO_ESTOURA = register("jinwoo_mago_estoura", 64);
    public static final Supplier<SoundEvent> JINWOO_TROCA = register("jinwoo_troca", 80);
    public static final Supplier<SoundEvent> JINWOO_SOLTAS_VAI = register("jinwoo_soltas_vai", 64);
    public static final Supplier<SoundEvent> JINWOO_SOLTAS_VOLTA = register("jinwoo_soltas_volta", 48);
    public static final Supplier<SoundEvent> JINWOO_IGRIS_A1 = register("jinwoo_igris_a1", 160);
    public static final Supplier<SoundEvent> JINWOO_IGRIS_A2 = register("jinwoo_igris_a2", 160);
    public static final Supplier<SoundEvent> JINWOO_IGRIS_BATE = register("jinwoo_igris_bate", 64);
    public static final Supplier<SoundEvent> JINWOO_BERU_A1 = register("jinwoo_beru_a1", 160);
    public static final Supplier<SoundEvent> JINWOO_BERU_A2 = register("jinwoo_beru_a2", 160);
    public static final Supplier<SoundEvent> JINWOO_BERU_BATE = register("jinwoo_beru_bate", 64);
    public static final Supplier<SoundEvent> JINWOO_TANK_A1 = register("jinwoo_tank_a1", 160);
    public static final Supplier<SoundEvent> JINWOO_TANK_A2 = register("jinwoo_tank_a2", 160);
    public static final Supplier<SoundEvent> JINWOO_TANK_BATE = register("jinwoo_tank_bate", 64);
    public static final Supplier<SoundEvent> JINWOO_IRON_A1 = register("jinwoo_iron_a1", 160);
    public static final Supplier<SoundEvent> JINWOO_IRON_A2 = register("jinwoo_iron_a2", 160);
    public static final Supplier<SoundEvent> JINWOO_IRON_BATE = register("jinwoo_iron_bate", 64);
    public static final Supplier<SoundEvent> JINWOO_TUSK_A1 = register("jinwoo_tusk_a1", 160);
    public static final Supplier<SoundEvent> JINWOO_TUSK_A2 = register("jinwoo_tusk_a2", 160);
    public static final Supplier<SoundEvent> JINWOO_TUSK_BATE = register("jinwoo_tusk_bate", 64);
    public static final Supplier<SoundEvent> JINWOO_KAISEL_A1 = register("jinwoo_kaisel_a1", 160);
    public static final Supplier<SoundEvent> JINWOO_KAISEL_A2 = register("jinwoo_kaisel_a2", 160);
    public static final Supplier<SoundEvent> JINWOO_KAISEL_BATE = register("jinwoo_kaisel_bate", 64);
    public static final Supplier<SoundEvent> JINWOO_GREED_A1 = register("jinwoo_greed_a1", 160);
    public static final Supplier<SoundEvent> JINWOO_GREED_A2 = register("jinwoo_greed_a2", 160);
    public static final Supplier<SoundEvent> JINWOO_GREED_BATE = register("jinwoo_greed_bate", 64);
    public static final Supplier<SoundEvent> JINWOO_BELLION_A1 = register("jinwoo_bellion_a1", 160);
    public static final Supplier<SoundEvent> JINWOO_BELLION_A2 = register("jinwoo_bellion_a2", 160);
    public static final Supplier<SoundEvent> JINWOO_BELLION_BATE = register("jinwoo_bellion_bate", 64);
    // Pain and Barba Negra, all their moves (tools/sounds/pain_barbanegra_sounds.py; reach as with Gilgamesh's below).
    public static final Supplier<SoundEvent> PAIN_SHINRA_CARGA = register("pain_shinra_carga", 80);
    public static final Supplier<SoundEvent> PAIN_SHINRA_SOLTA = register("pain_shinra_solta", 192);
    public static final Supplier<SoundEvent> PAIN_SHINRA_MAO = register("pain_shinra_mao", 160);
    public static final Supplier<SoundEvent> PAIN_BANSHO_PUXA = register("pain_bansho_puxa", 96);
    public static final Supplier<SoundEvent> PAIN_BANSHO_PEGA = register("pain_bansho_pega", 80);
    public static final Supplier<SoundEvent> PAIN_BANSHO_REPELE = register("pain_bansho_repele", 96);
    public static final Supplier<SoundEvent> PAIN_HASTE_TIRA = register("pain_haste_tira", 48);
    public static final Supplier<SoundEvent> PAIN_HASTE_LANCA = register("pain_haste_lanca", 80);
    public static final Supplier<SoundEvent> PAIN_HASTE_CORPO = register("pain_haste_corpo", 80);
    public static final Supplier<SoundEvent> PAIN_HASTE_CHAO = register("pain_haste_chao", 80);
    public static final Supplier<SoundEvent> PAIN_DEFENDE = register("pain_defende", 64);
    public static final Supplier<SoundEvent> PAIN_VILA_SOBE = register("pain_vila_sobe", 160);
    public static final Supplier<SoundEvent> PAIN_VILA_SILENCIO = register("pain_vila_silencio", 256);
    public static final Supplier<SoundEvent> PAIN_VILA_SOLTA = register("pain_vila_solta", 448);
    public static final Supplier<SoundEvent> PAIN_LUA_FORMA = register("pain_lua_forma", 96);
    public static final Supplier<SoundEvent> PAIN_LUA_NASCE = register("pain_lua_nasce", 256);
    public static final Supplier<SoundEvent> PAIN_LUA_PUXA = register("pain_lua_puxa", 160);
    public static final Supplier<SoundEvent> PAIN_LUA_CAI = register("pain_lua_cai", 320);
    public static final Supplier<SoundEvent> PAIN_LUA_IMPACTO = register("pain_lua_impacto", 448);
    public static final Supplier<SoundEvent> PAIN_REDOMA_FORMA = register("pain_redoma_forma", 64);
    public static final Supplier<SoundEvent> PAIN_REDOMA_LANCA = register("pain_redoma_lanca", 96);
    public static final Supplier<SoundEvent> PAIN_REDOMA_BATE = register("pain_redoma_bate", 96);
    public static final Supplier<SoundEvent> PAIN_REDOMA_ARRASTA = register("pain_redoma_arrasta", 128);
    public static final Supplier<SoundEvent> PAIN_REDOMA_FECHA = register("pain_redoma_fecha", 96);
    public static final Supplier<SoundEvent> PAIN_REDOMA_EXPLODE = register("pain_redoma_explode", 224);
    public static final Supplier<SoundEvent> PAIN_REDOMA_VAZIA = register("pain_redoma_vazia", 96);
    public static final Supplier<SoundEvent> PAIN_PRETA_ABRE = register("pain_preta_abre", 64);
    public static final Supplier<SoundEvent> PAIN_PRETA_BEBE = register("pain_preta_bebe", 80);
    public static final Supplier<SoundEvent> PAIN_PRETA_SUGA = register("pain_preta_suga", 64);
    public static final Supplier<SoundEvent> PAIN_PRETA_FECHA = register("pain_preta_fecha", 64);
    public static final Supplier<SoundEvent> PAIN_PRETA_ESTOURA = register("pain_preta_estoura", 128);
    public static final Supplier<SoundEvent> PAIN_HUMANO_AVISO = register("pain_humano_aviso", 80);
    public static final Supplier<SoundEvent> PAIN_HUMANO_ARRANCA = register("pain_humano_arranca", 80);
    public static final Supplier<SoundEvent> PAIN_HUMANO_ALMA = register("pain_humano_alma", 96);
    public static final Supplier<SoundEvent> PAIN_HUMANO_VOLTA = register("pain_humano_volta", 64);
    public static final Supplier<SoundEvent> PAIN_ASURA_BRACOS = register("pain_asura_bracos", 80);
    public static final Supplier<SoundEvent> PAIN_ASURA_MISSIL = register("pain_asura_missil", 96);
    public static final Supplier<SoundEvent> PAIN_ASURA_EXPLODE = register("pain_asura_explode", 160);
    public static final Supplier<SoundEvent> PAIN_ASURA_FECHA = register("pain_asura_fecha", 64);
    public static final Supplier<SoundEvent> PAIN_TEMPESTADE_GIRA = register("pain_tempestade_gira", 128);
    public static final Supplier<SoundEvent> PAIN_TEMPESTADE_SOLTA = register("pain_tempestade_solta", 224);
    public static final Supplier<SoundEvent> BARBANEGRA_ENGOLE = register("barbanegra_engole", 80);
    public static final Supplier<SoundEvent> BARBANEGRA_KUROUZU_BRACO = register("barbanegra_kurouzu_braco", 64);
    public static final Supplier<SoundEvent> BARBANEGRA_KUROUZU_RALO = register("barbanegra_kurouzu_ralo", 96);
    public static final Supplier<SoundEvent> BARBANEGRA_COME = register("barbanegra_come", 64);
    public static final Supplier<SoundEvent> BARBANEGRA_KUROUZU_PUXA = register("barbanegra_kurouzu_puxa", 96);
    public static final Supplier<SoundEvent> BARBANEGRA_KUROUZU_SEGURA = register("barbanegra_kurouzu_segura", 80);
    public static final Supplier<SoundEvent> BARBANEGRA_KUROUZU_SOLTA = register("barbanegra_kurouzu_solta", 64);
    public static final Supplier<SoundEvent> BARBANEGRA_KUROUZU_SOCO = register("barbanegra_kurouzu_soco", 192);
    public static final Supplier<SoundEvent> BARBANEGRA_KAISHIN_FECHA = register("barbanegra_kaishin_fecha", 64);
    public static final Supplier<SoundEvent> BARBANEGRA_KAISHIN_PULSO1 = register("barbanegra_kaishin_pulso1", 64);
    public static final Supplier<SoundEvent> BARBANEGRA_KAISHIN_PULSO2 = register("barbanegra_kaishin_pulso2", 80);
    public static final Supplier<SoundEvent> BARBANEGRA_KAISHIN_PULSO3 = register("barbanegra_kaishin_pulso3", 96);
    public static final Supplier<SoundEvent> BARBANEGRA_KAISHIN_SOCO1 = register("barbanegra_kaishin_soco1", 192);
    public static final Supplier<SoundEvent> BARBANEGRA_KAISHIN_SOCO2 = register("barbanegra_kaishin_soco2", 256);
    public static final Supplier<SoundEvent> BARBANEGRA_KAISHIN_SOCO3 = register("barbanegra_kaishin_soco3", 320);
    public static final Supplier<SoundEvent> BARBANEGRA_CHAO_PULA = register("barbanegra_chao_pula", 64);
    public static final Supplier<SoundEvent> BARBANEGRA_CHAO_SOCO = register("barbanegra_chao_soco", 256);
    public static final Supplier<SoundEvent> BARBANEGRA_REPLICA = register("barbanegra_replica", 192);
    public static final Supplier<SoundEvent> BARBANEGRA_BURACO_TOCA = register("barbanegra_buraco_toca", 80);
    public static final Supplier<SoundEvent> BARBANEGRA_BURACO_ABRE = register("barbanegra_buraco_abre", 160);
    public static final Supplier<SoundEvent> BARBANEGRA_AFUNDA = register("barbanegra_afunda", 64);
    public static final Supplier<SoundEvent> BARBANEGRA_BURACO_ENGOLE = register("barbanegra_buraco_engole", 160);
    public static final Supplier<SoundEvent> BARBANEGRA_KAIKYO_AGARRA = register("barbanegra_kaikyo_agarra", 128);
    public static final Supplier<SoundEvent> BARBANEGRA_KAIKYO_VIRA = register("barbanegra_kaikyo_vira", 320);
    public static final Supplier<SoundEvent> BARBANEGRA_KAIKYO_VOLTA = register("barbanegra_kaikyo_volta", 256);
    public static final Supplier<SoundEvent> BARBANEGRA_LIBERACAO_INCHA = register("barbanegra_liberacao_incha", 80);
    public static final Supplier<SoundEvent> BARBANEGRA_LIBERACAO_COSPE = register("barbanegra_liberacao_cospe", 192);
    public static final Supplier<SoundEvent> BARBANEGRA_LIBERACAO_BATE = register("barbanegra_liberacao_bate", 128);
    public static final Supplier<SoundEvent> BARBANEGRA_TERREMOTO_BURACO = register("barbanegra_terremoto_buraco", 160);
    public static final Supplier<SoundEvent> BARBANEGRA_TERREMOTO_TREVAS = register("barbanegra_terremoto_trevas", 224);
    public static final Supplier<SoundEvent> BARBANEGRA_TERREMOTO_LUZ = register("barbanegra_terremoto_luz", 224);
    public static final Supplier<SoundEvent> BARBANEGRA_TERREMOTO_ESTOURA = register("barbanegra_terremoto_estoura", 448);
    public static final Supplier<SoundEvent> BARBANEGRA_TERREMOTO_ONDA = register("barbanegra_terremoto_onda", 448);
    // Gilgamesh, all his moves (CC0 recordings + synthesis, built by tools/sounds/gilgamesh_sounds.py). The reach is fixed and
    // the same as attenuation_distance in sounds.json, so the volume they are played at is only loudness (0 to 1).
    public static final Supplier<SoundEvent> GILGAMESH_PORTAL = register("gilgamesh_portal", 64);
    public static final Supplier<SoundEvent> GILGAMESH_PORTAL_FECHA = register("gilgamesh_portal_fecha", 64);
    public static final Supplier<SoundEvent> GILGAMESH_TIRO = register("gilgamesh_tiro", 80);
    public static final Supplier<SoundEvent> GILGAMESH_CRAVA = register("gilgamesh_crava", 80);
    public static final Supplier<SoundEvent> GILGAMESH_ACERTA = register("gilgamesh_acerta", 64);
    public static final Supplier<SoundEvent> GILGAMESH_Z_TOQUE = register("gilgamesh_z_toque", 64);
    public static final Supplier<SoundEvent> GILGAMESH_Z_MURALHA = register("gilgamesh_z_muralha", 96);
    public static final Supplier<SoundEvent> GILGAMESH_Z_RAJADA = register("gilgamesh_z_rajada", 128);
    public static final Supplier<SoundEvent> GILGAMESH_X_CORRENTES = register("gilgamesh_x_correntes", 80);
    public static final Supplier<SoundEvent> GILGAMESH_X_ESTICA = register("gilgamesh_x_estica", 96);
    public static final Supplier<SoundEvent> GILGAMESH_X_CHAO = register("gilgamesh_x_chao", 128);
    public static final Supplier<SoundEvent> GILGAMESH_X_VOLTA = register("gilgamesh_x_volta", 64);
    public static final Supplier<SoundEvent> GILGAMESH_C_CEU = register("gilgamesh_c_ceu", 192);
    public static final Supplier<SoundEvent> GILGAMESH_C_CHUVA = register("gilgamesh_c_chuva", 192);
    public static final Supplier<SoundEvent> GILGAMESH_C_ESPADA = register("gilgamesh_c_espada", 192);
    public static final Supplier<SoundEvent> GILGAMESH_C_QUEDA = register("gilgamesh_c_queda", 256);
    public static final Supplier<SoundEvent> GILGAMESH_V_CHAMADA = register("gilgamesh_v_chamada", 128);
    public static final Supplier<SoundEvent> GILGAMESH_V_REDEMOINHO = register("gilgamesh_v_redemoinho", 224);
    public static final Supplier<SoundEvent> GILGAMESH_V_CORTE = register("gilgamesh_v_corte", 320);
    public static final Supplier<SoundEvent> GILGAMESH_V_CHEGADA = register("gilgamesh_v_chegada", 384);
    public static final Supplier<SoundEvent> GILGAMESH_V_FENDA = register("gilgamesh_v_fenda", 320);
    public static final Supplier<SoundEvent> GILGAMESH_V_FECHA = register("gilgamesh_v_fecha", 384);
    public static final Supplier<SoundEvent> GILGAMESH_B_CHAMADA = register("gilgamesh_b_chamada", 128);
    public static final Supplier<SoundEvent> GILGAMESH_B_MOTOR = register("gilgamesh_b_motor", 80);
    public static final Supplier<SoundEvent> GILGAMESH_B_BATIDA = register("gilgamesh_b_batida", 128);
    public static final Supplier<SoundEvent> GILGAMESH_B_RASPA = register("gilgamesh_b_raspa", 64);
    public static final Supplier<SoundEvent> GILGAMESH_B_DESABA = register("gilgamesh_b_desaba", 128);
    public static final Supplier<SoundEvent> GILGAMESH_B_ATROPELA = register("gilgamesh_b_atropela", 80);
    public static final Supplier<SoundEvent> GILGAMESH_B_ARREMESSA = register("gilgamesh_b_arremessa", 128);
    public static final Supplier<SoundEvent> GILGAMESH_B_CAI = register("gilgamesh_b_cai", 128);
    public static final Supplier<SoundEvent> GILGAMESH_B_EXPLODE = register("gilgamesh_b_explode", 256);
    public static final Supplier<SoundEvent> GILGAMESH_POUSO = register("gilgamesh_pouso", 48);
    public static final Supplier<SoundEvent> GILGAMESH_SZ_ESPELHO = register("gilgamesh_sz_espelho", 64);
    public static final Supplier<SoundEvent> GILGAMESH_SZ_REFLETE = register("gilgamesh_sz_reflete", 96);
    public static final Supplier<SoundEvent> GILGAMESH_SZ_VOLTA = register("gilgamesh_sz_volta", 128);
    public static final Supplier<SoundEvent> GILGAMESH_SX_PORTAO = register("gilgamesh_sx_portao", 80);
    public static final Supplier<SoundEvent> GILGAMESH_SX_LANCA = register("gilgamesh_sx_lanca", 96);
    public static final Supplier<SoundEvent> GILGAMESH_SX_QUATRO = register("gilgamesh_sx_quatro", 96);
    public static final Supplier<SoundEvent> GILGAMESH_SX_QUEDA = register("gilgamesh_sx_queda", 96);
    public static final Supplier<SoundEvent> GILGAMESH_SC_ONDA = register("gilgamesh_sc_onda", 128);
    public static final Supplier<SoundEvent> GILGAMESH_PORTA_SOBE = register("gilgamesh_porta_sobe", 128);
    public static final Supplier<SoundEvent> GILGAMESH_PORTA_SELO = register("gilgamesh_porta_selo", 320);
    public static final Supplier<SoundEvent> GILGAMESH_PORTA_PORTAIS = register("gilgamesh_porta_portais", 224);
    public static final Supplier<SoundEvent> GILGAMESH_PORTA_CHUVA = register("gilgamesh_porta_chuva", 320);
    public static final Supplier<SoundEvent> GILGAMESH_PORTA_SUGA = register("gilgamesh_porta_suga", 320);
    public static final Supplier<SoundEvent> GILGAMESH_PORTA_ABRE = register("gilgamesh_porta_abre", 320);
    public static final Supplier<SoundEvent> GILGAMESH_PORTA_ESPADA = register("gilgamesh_porta_espada", 384);
    public static final Supplier<SoundEvent> GILGAMESH_PORTA_COROA = register("gilgamesh_porta_coroa", 384);
    public static final Supplier<SoundEvent> GILGAMESH_PORTA_POUSA = register("gilgamesh_porta_pousa", 96);
    public static final Supplier<SoundEvent> GILGAMESH_PORTA_PO = register("gilgamesh_porta_po", 160);
    public static final Supplier<SoundEvent> GILGAMESH_SV_VISAO = register("gilgamesh_sv_visao", 64);
    public static final Supplier<SoundEvent> GILGAMESH_SV_DESVIA = register("gilgamesh_sv_desvia", 48);
    // Kokushibo (Moon Breathing) custom SFX: base forms 1, 2, 3, 5, 6 and sword stretch (H), mono 44.1 kHz.
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA1 = register("kokushibo_forma1");
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA2 = register("kokushibo_forma2");
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA3 = register("kokushibo_forma3");
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA5 = register("kokushibo_forma5");
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA6 = register("kokushibo_forma6");
    public static final Supplier<SoundEvent> KOKUSHIBO_ALONGAR = register("kokushibo_alongar");
    // Kokushibo awakened forms (7, 8, 9, 10, 14, 16) + 16th form lightning strike, mono 44.1 kHz.
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA7 = register("kokushibo_forma7");
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA8 = register("kokushibo_forma8");
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA9 = register("kokushibo_forma9");
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA10 = register("kokushibo_forma10");
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA14 = register("kokushibo_forma14");
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA16 = register("kokushibo_forma16");
    public static final Supplier<SoundEvent> KOKUSHIBO_FORMA16_RAIO = register("kokushibo_forma16_raio");
    // Bills Shift + C (Esfera da Destruição Planetária) custom cutscene SFX, mono 44.1 kHz.
    public static final Supplier<SoundEvent> BILLS_SHIFTC = register("bills_shiftc");
    // Saitama (One Punch) custom SFX, mono 44.1 kHz.
    public static final Supplier<SoundEvent> SAITAMA_Z_SOCOS = register("saitama_z_socos");
    public static final Supplier<SoundEvent> SAITAMA_X_GANCHO = register("saitama_x_gancho");
    public static final Supplier<SoundEvent> SAITAMA_C_CHUTE = register("saitama_c_chute");
    public static final Supplier<SoundEvent> SAITAMA_B_COUNTER = register("saitama_b_counter");
    public static final Supplier<SoundEvent> SAITAMA_MODO_SERIO = register("saitama_modo_serio");
    public static final Supplier<SoundEvent> SAITAMA_Z_SERIO = register("saitama_z_serio");
    public static final Supplier<SoundEvent> SAITAMA_C_SERIO = register("saitama_c_serio");
    public static final Supplier<SoundEvent> SAITAMA_X_SERIO = register("saitama_x_serio");
    public static final Supplier<SoundEvent> SAITAMA_V_SERIO = register("saitama_v_serio");

    private ModSounds() {
    }

    private static Supplier<SoundEvent> register(String name, float reach) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createFixedRangeEvent(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, name), reach));
    }

    private static Supplier<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, name)));
    }
}
