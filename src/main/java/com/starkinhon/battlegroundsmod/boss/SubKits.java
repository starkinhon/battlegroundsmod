// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.boss;

import com.starkinhon.battlegroundsmod.combat.Combat;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.SharinganMemory;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The other remade SubAlmas' readings (see SubTactics; Todo has his own, TodoTactics). Each one: what makes a move of
// its kit fail (never tried then) and when a move is worth more. Freeza and Miwa need none: their bots already use the
// remade kit the way it is meant (Freeza's held moves let go on their own, Miwa's Batto rolls its timing and her V draws).
final class SubKits {
    private SubKits() {
    }

    // Nanami: the X aimed at the ground ahead from mid range (the crack runs 20 blocks straight at the target); up close
    // it is the bowl at his feet. The V with more than one enemy round him.
    static final class Nanami extends SubTactics {
        Nanami(SoulBoss boss) {
            super(boss);
        }

        @Override
        protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
            return switch (name) {
                case "colapso" -> score * (enemies >= 2 ? 1.3 : 1) * jitter();
                case "hora_extra" -> score * (enemies >= 2 ? 1.6 : 1) * jitter();
                default -> score;
            };
        }

        @Override
        public Vec3 aim(SoulBossAI ai, String name) {
            LivingEntity t = ai.target();
            if (!"colapso".equals(name) || t == null || distance < 5) {
                return null;
            }
            // the ground 4 blocks ahead on the way to the target: his look hits it within the X's 6 blocks
            Vec3 to = t.position().subtract(boss.position());
            Vec3 flat = new Vec3(to.x, 0, to.z);
            if (flat.lengthSqr() < 1.0E-4) {
                return null;
            }
            return boss.position().add(flat.normalize().scale(4)).add(0, -0.3, 0);
        }
    }

    // Itadori: Z again in the Divergent mode does nothing (it used to stand through the warning for it): in the mode he
    // punches, the barrage best (every punch counts towards the ring of the Black Flash).
    static final class Itadori extends SubTactics {
        Itadori(SoulBoss boss) {
            super(boss);
        }

        @Override
        protected boolean can(SoulBossAI ai, String name) {
            return !"divergente".equals(name) || !com.starkinhon.battlegroundsmod.power.powers.sub.jj.Itadori.divergentOn(boss);
        }

        @Override
        protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
            if (!com.starkinhon.battlegroundsmod.power.powers.sub.jj.Itadori.divergentOn(boss)) {
                return score;
            }
            if (combo) {
                return score * 0.5;
            }
            return switch (name) {
                case "barragem" -> score * 2.5;
                case "forte" -> score;
                default -> score * 0.4;
            };
        }
    }

    // Nobara: the X and the V need someone with her nail or blood (they failed again and again before). With a nail in
    // the target and the Resonance ready, the Resonance (not the Hairpin, which pulls the nails out); loose nails and
    // someone marked: the B calls them in.
    static final class Nobara extends SubTactics {
        Nobara(SoulBoss boss) {
            super(boss);
        }

        @Override
        protected boolean can(SoulBossAI ai, String name) {
            return switch (name) {
                case "ressonancia", "compartilhada" -> com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nobara.botLinked(boss);
                default -> true;
            };
        }

        @Override
        protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
            if (combo) {
                return score;
            }
            boolean nailIn = com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nobara.hairpinReady(boss);
            return switch (name) {
                case "ressonancia" -> score * 1.6 * jitter();
                case "compartilhada" -> score * (enemies >= 2 ? 1.6 : 1.2) * jitter();
                case "pregos" -> score * (nailIn && ai.isOff("ressonancia") ? 0.4 : 1);
                case "campo" -> score * (com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nobara.recallReady(boss, Combat.level(boss)) ? 1.8 : 1);
                default -> score;
            };
        }
    }

    // Inumaki: every word strains the throat, and past the limit he coughs and is silent 4 s (the bot used to talk itself
    // silent). A word only when the throat takes it; the V ("voe pra longe") with an empty throat, or to finish; the
    // Shift+V to finish; the megaphone with more than one enemy.
    static final class Inumaki extends SubTactics {
        Inumaki(SoulBoss boss) {
            super(boss);
        }

        private double cost(String name) {
            double mega = SubCommon.hasState(boss, com.starkinhon.battlegroundsmod.power.powers.sub.jj.Inumaki.MEGA) ? 1.5 : 1;
            return switch (name) {
                case "pare", "durma" -> 0.20 * mega;
                case "esmague" -> 0.45 * mega;
                default -> 0;
            };
        }

        @Override
        protected boolean can(SoulBossAI ai, String name) {
            if ("forte".equals(name) || "barragem".equals(name)) {
                return true;
            }
            if (PowerLogic.sealed(boss)) {
                return false;
            }
            if ("megafone".equals(name)) {
                return !SubCommon.hasState(boss, com.starkinhon.battlegroundsmod.power.powers.sub.jj.Inumaki.MEGA);
            }
            return com.starkinhon.battlegroundsmod.power.powers.sub.jj.Inumaki.throatFraction(boss) + cost(name) <= 1;
        }

        @Override
        protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
            if (combo) {
                return score;
            }
            float throat = com.starkinhon.battlegroundsmod.power.powers.sub.jj.Inumaki.throatFraction(boss);
            return switch (name) {
                case "exploda" -> score * (throat < 0.05f ? 1.5 : theirLife < 0.25 ? 1.2 : 0.3);
                case "explodir" -> score * (theirLife < 0.4 ? 2 : 0.4);
                case "megafone" -> score * (enemies >= 2 ? 1.8 : 0.5);
                default -> score;
            };
        }
    }

    // Kakashi: the C copies only what his eye saw (nothing seen = nothing to copy, it used to fail); the rest of the kit
    // (B Ninken, V Susanoo, Shift+V Sennen Goroshi) is in his boss file now.
    static final class Kakashi extends SubTactics {
        Kakashi(SoulBoss boss) {
            super(boss);
        }

        @Override
        protected boolean can(SoulBossAI ai, String name) {
            return !"copia".equals(name) || SharinganMemory.current(boss) != null;
        }

        @Override
        protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
            return switch (name) {
                case "copia" -> score * 1.5;
                case "susanoo" -> score * (enemies >= 2 ? 1.5 : 1);
                case "sennen" -> score * 0.5;
                default -> score;
            };
        }
    }

    // Byakuya: the V is the Bankai, and in the Bankai the Senkei; the Shift+V's Hakuteiken only in the Bankai. The bot's V
    // used to lock for 45 s after the Bankai (so no Senkei ever) and it tried the Bankai while resting from it.
    static final class Byakuya extends SubTactics {
        Byakuya(SoulBoss boss) {
            super(boss);
        }

        @Override
        protected boolean can(SoulBossAI ai, String name) {
            return switch (name) {
                case "bankai" -> com.starkinhon.battlegroundsmod.power.powers.sub.Byakuya.botVReady(boss);
                case "hakuteiken" -> com.starkinhon.battlegroundsmod.power.powers.sub.Byakuya.botHakuteikenReady(boss);
                default -> true;
            };
        }

        @Override
        protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
            boolean in = com.starkinhon.battlegroundsmod.power.powers.sub.Byakuya.inBankai(boss);
            return switch (name) {
                case "bankai" -> score * (in ? 2 : 1);
                case "hakuteiken" -> score * 2.5;
                case "senbonzakura", "gokei" -> score * (in ? 1.3 : 1);
                default -> score;
            };
        }
    }

    // Shikamaru: paper bombs only while the pouch has them; Shift+C with the target among his armed bombs; no Kagemane or
    // Kage Nui again while one already holds (the X again lets go); holding someone, the bombs at them.
    static final class Shikamaru extends SubTactics {
        Shikamaru(SoulBoss boss) {
            super(boss);
        }

        @Override
        protected boolean can(SoulBossAI ai, String name) {
            return switch (name) {
                case "papel_bomba" -> com.starkinhon.battlegroundsmod.power.powers.sub.nr.Shikamaru.botCanThrow(boss);
                case "detonar" -> com.starkinhon.battlegroundsmod.power.powers.sub.nr.Shikamaru.botArmedNear(boss, ai.target().position(), 4.6) > 0;
                case "kagemane", "kage_nui" -> !com.starkinhon.battlegroundsmod.power.powers.sub.nr.Shikamaru.botHolding(boss);
                default -> true;
            };
        }

        @Override
        protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
            if (combo) {
                return score;
            }
            boolean holding = com.starkinhon.battlegroundsmod.power.powers.sub.nr.Shikamaru.botHolding(boss);
            return switch (name) {
                case "detonar" -> score * 3;
                case "papel_bomba" -> score * (holding ? 2 : 1);
                case "sinalizador" -> score * (distance > 12 ? 1.4 : 0.6);
                default -> score;
            };
        }
    }

    // Ino: with her spirit out of the body her other techniques do nothing; the Teatro Mental (V) best on a crowd, the
    // flower bed (B) marks for the Shintenshin.
    static final class Ino extends SubTactics {
        Ino(SoulBoss boss) {
            super(boss);
        }

        @Override
        protected boolean can(SoulBossAI ai, String name) {
            return "forte".equals(name) || "barragem".equals(name) || !com.starkinhon.battlegroundsmod.power.powers.sub.nr.Ino.botSpiritOut(boss);
        }

        @Override
        protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
            return switch (name) {
                case "teatro" -> score * (enemies >= 2 ? 1.6 : 1);
                default -> score;
            };
        }
    }

    // Vegeta: the Explosao Final (Shift+V) is the last card: only low on life (it leaves the bot with 1 heart and stone
    // for 20 s), and never on someone already nearly dead.
    // And rare (Stark 2026-12-03: "vegeta ta usando DEMAIS a explosao final, deixa ela rara"): every Vegeta beaten down
    // to a quarter of his life fired it, so almost every fight with him ended in the dome. Now the first time he gets
    // that low he rolls once whether this fight has the card (CARD_CHANCE), and he plays it at most once in his life
    // (Vegeta.explosaoFinal marks it spent). The roll is kept on the mob (persistent data), so a reload never rerolls it.
    static final class Vegeta extends SubTactics {
        static final double CARD_CHANCE = 0.25;
        // 0 or missing = not rolled yet, 1 = this fight has the card, 2 = no card (or already played)
        private static final String CARD = com.starkinhon.battlegroundsmod.power.powers.sub.db.Vegeta.BOT_CARD;

        Vegeta(SoulBoss boss) {
            super(boss);
        }

        @Override
        protected boolean can(SoulBossAI ai, String name) {
            return !"explosao_final".equals(name) || lastCard(boss, ai.target());
        }

        // The same rule for the air fight (AirCombat casts its kit without SoulBossAI).
        static boolean lastCard(SoulBoss boss, net.minecraft.world.entity.LivingEntity target) {
            if (target == null || life(boss) > 0.25 || life(target) < 0.15) {
                return false;
            }
            net.minecraft.nbt.CompoundTag tag = boss.getPersistentData();
            int card = tag.getInt(CARD);
            if (card == 0) {
                card = boss.getRandom().nextDouble() < CARD_CHANCE ? 1 : 2;
                tag.putInt(CARD, card);
            }
            return card == 1;
        }

        // When the fight has the card, he does play it while it holds.
        @Override
        protected double prefer(SoulBossAI ai, String name, boolean combo, double score) {
            return "explosao_final".equals(name) ? score * 2 : score;
        }
    }
}
