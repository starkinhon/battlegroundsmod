// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

// /dev dano comeca|fim <nome>: how hard a fight hits a player who stands still, in shares of the whole life. The life comes back after
// each blow, so nobody dies and a minute of it can be measured.
final class DevDano {
    private static final List<double[]> GOLPES = new ArrayList<>();
    private static final Map<String, Double> DE = new TreeMap<>();
    private static boolean ligado, ouvindo;
    private static long desde;

    private DevDano() {
    }

    static void comeca(ServerPlayer p) {
        if (!ouvindo) {
            ouvindo = true;
            NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Pre e) -> {
                if (!ligado || !(e.getEntity() instanceof ServerPlayer q)) {
                    return;
                }
                float v = e.getNewDamage();
                GOLPES.add(new double[] {q.level().getGameTime(), v / q.getMaxHealth()});
                var quem = e.getSource().getEntity();
                DE.merge(quem == null ? e.getSource().getMsgId() : quem.getType().toShortString(), (double) v / q.getMaxHealth(), Double::sum);
                q.setHealth(q.getMaxHealth());
                e.setNewDamage(Math.min(v, q.getMaxHealth() * .5f));
            });
        }
        GOLPES.clear();
        DE.clear();
        desde = p.level().getGameTime();
        ligado = true;
    }

    private static double janela(int ticks) {
        double pior = 0;
        for (double[] a : GOLPES) {
            double s = 0;
            for (double[] b : GOLPES) {
                s += b[0] >= a[0] && b[0] < a[0] + ticks ? b[1] : 0;
            }
            pior = Math.max(pior, s);
        }
        return pior;
    }

    static void fim(ServerPlayer p, String nome) {
        ligado = false;
        double tudo = GOLPES.stream().mapToDouble(g -> g[1]).sum(), seg = Math.max(1, p.level().getGameTime() - desde) / 20.0;
        SoulsDev.log(String.format(java.util.Locale.ROOT, "dano %s: vida %.0f, %.0f s, %.1f%% por segundo (cai em %.0f s parado), maior golpe %.0f%%, pior 2 s %.0f%%, pior 5 s %.0f%%, de %s",
                nome, p.getMaxHealth(), seg, tudo / seg * 100, seg / Math.max(1e-6, tudo), janela(1) * 100, janela(40) * 100, janela(100) * 100, DE));
    }
}
