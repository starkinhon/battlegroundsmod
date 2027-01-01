// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.luta;

import com.starkinhon.battlegroundsmod.ModSounds;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

// What the remade mobs' blows sound like: each effect, when it is born, by its shape and what it is made of.
final class Sons {
    private static final int ACO = 0, FOGO = 1, AGUA = 2, GELO = 3, VENTO = 4, AREIA = 5, KI = 6, MALD = 7, SANGUE = 8, RAIO = 9, SOM = 10, TINTA = 11, LAVA = 12,
            FOLHA = 13, PAPEL = 14, PENA = 15, FUMO = 16, ESPUMA = 17;

    private Sons() {
    }

    static void nasceu(Cena c, ClientLevel level, Cena.Folha f) {
        float s = Math.max(Math.abs(f.agora[3]), Math.abs(f.agora[4]));
        switch (f.forma) {
            case 2 -> {
                if (f.est == ACO) {
                    toca(c, level, f, 1, 3, ModSounds.COMBATE_ESPADA_AR.get(), 0.55f, 1.05f);
                } else {
                    toca(c, level, f, 1, 3, ModSounds.COMBATE_ERRO.get(), 0.6f, s > 2.6f ? 0.72f : 0.95f);
                }
                materia(c, level, f, 0.35f, 6);
            }
            case 3 -> {
                if (!f.segue && f.agora[5] > 1.2f) {
                    toca(c, level, f, 2, 4, ModSounds.COMBATE_AVANCO.get(), 0.4f, 1.15f);
                }
            }
            case 4 -> {
                if (f.segue) {
                    materia(c, level, f, 0.8f, 8);
                }
            }
            case 5 -> {
                if (s > 0.6f) {
                    toca(c, level, f, 3, 4, f.est == FOGO || f.est == LAVA ? SoundEvents.GENERIC_EXPLODE.value() : ModSounds.JOGO_EXPLOSAO.get(),
                            Math.min(0.35f + s * 0.2f, 0.9f), 1.25f - Math.min(s * 0.12f, 0.4f));
                }
            }
            default -> {
                switch (f.mas) {
                    case 1 -> {
                        if (s > 1.5f) {
                            materia(c, level, f, Math.min(0.3f + s * 0.12f, 0.9f), 5);
                        }
                    }
                    case 2 -> {
                        if (s > 0.9f && s < 1.3f && f.vida > 0.24f) {
                            toca(c, level, f, 4, 3, ModSounds.COMBATE_GOLPE.get(), 0.7f, 1);
                        }
                    }
                    case 3 -> toca(c, level, f, 5, 3, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f, 1.35f);
                    case 4 -> toca(c, level, f, 6, 3, SoundEvents.EVOKER_FANGS_ATTACK, 0.6f, 1.5f);
                    case 5 -> toca(c, level, f, 7, 10, SoundEvents.ENCHANTMENT_TABLE_USE, 0.6f, 0.8f);
                    case 7 -> {
                        if (s > 0.8f) {
                            toca(c, level, f, 8, 4, ModSounds.JOGO_BAQUE.get(), Math.min(0.3f + s * 0.16f, 0.95f), 1.2f - Math.min(s * 0.08f, 0.5f));
                        }
                    }
                    case 8 -> materia(c, level, f, 0.3f, 8);
                    default -> {
                    }
                }
            }
        }
    }

    private static void materia(Cena c, ClientLevel level, Cena.Folha f, float volume, int espera) {
        SoundEvent s;
        float tom = 1;
        switch (f.est) {
            case FOGO -> s = SoundEvents.FIRECHARGE_USE;
            case AGUA, ESPUMA -> {
                s = SoundEvents.GENERIC_SPLASH;
                tom = 1.1f;
            }
            case GELO -> {
                s = SoundEvents.GLASS_BREAK;
                tom = 0.75f;
            }
            case VENTO -> s = SoundEvents.BREEZE_SHOOT;
            case AREIA -> {
                s = SoundEvents.SAND_BREAK;
                tom = 0.7f;
            }
            case KI -> {
                s = ModSounds.COMBATE_CARREGADO.get();
                tom = 1.3f;
            }
            case MALD, TINTA -> {
                s = SoundEvents.SOUL_ESCAPE.value();
                tom = 0.7f;
                volume *= 1.4f;
            }
            case SANGUE -> {
                s = SoundEvents.SLIME_BLOCK_BREAK;
                tom = 0.8f;
            }
            case RAIO -> {
                s = SoundEvents.TRIDENT_THUNDER.value();
                tom = 1.7f;
                volume *= 0.35f;
            }
            case SOM -> {
                s = SoundEvents.BELL_BLOCK;
                tom = 1.4f;
            }
            case LAVA -> s = SoundEvents.LAVA_POP;
            case FOLHA, PAPEL -> {
                s = f.est == PAPEL ? SoundEvents.BOOK_PAGE_TURN : SoundEvents.AZALEA_LEAVES_BREAK;
                volume *= 1.3f;
            }
            case PENA -> s = ModSounds.TEMPLO_ASAS.get();
            case FUMO -> {
                s = SoundEvents.FIRE_EXTINGUISH;
                tom = 0.7f;
                volume *= 0.5f;
            }
            default -> {
                return;
            }
        }
        toca(c, level, f, 20 + f.est, espera, s, volume, tom);
    }

    private static void toca(Cena c, ClientLevel level, Cena.Folha f, int chave, int espera, SoundEvent s, float volume, float tom) {
        if (c.podeTocar(chave, espera)) {
            level.playLocalSound(c.ox + f.agora[0], c.oy + f.agora[1], c.oz + f.agora[2], s, SoundSource.HOSTILE, Math.min(volume, 1),
                    tom * (0.93f + level.random.nextFloat() * 0.14f), false);
        }
    }
}
