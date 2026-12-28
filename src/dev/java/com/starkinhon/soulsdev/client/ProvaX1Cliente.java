package com.starkinhon.soulsdev.client;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Map;

import com.starkinhon.soulsdev.SoulsDev;

import net.minecraft.client.Minecraft;

// O lado do cliente da ProvaX1: quantos efeitos ainda estão desenhados, e o print.
public final class ProvaX1Cliente {
    private static final String[] ONDE = {"FxWorld", "SubFx", "DbFx", "AuraFx", "OpmFx", "BleachFx", "epic.EpicFx", "hs.HsFx", "hs.HsWood", "DestructionFx", "AizenFx", "SwordFx", "MajinFx", "DespertarFx", "PainSoul",
            "FugaRenderer", "KatonBallRenderer", "MeteorRenderer", "AzulRenderer", "VermelhoRenderer", "RoxoRenderer", "EsferaRenderer", "SphereRenderer", "EnergyRenderer", "HakaiRenderer", "DomainScene",
            "SukunaDomainScene", "ItadoriDomainScene", "LuffyFx", "ScreenFx", "Realismo", "KakashiTitle", "KakashiEye"};

    public static void sobras(String par, String quando) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            StringBuilder b = new StringBuilder();
            for (String c : ONDE) {
                try {
                    Class<?> k = Class.forName("com.starkinhon.battlegroundsmod.client.fx." + c);
                    for (Field f : k.getDeclaredFields()) {
                        if (Modifier.isStatic(f.getModifiers()) && !f.getType().isPrimitive()) {
                            f.setAccessible(true);
                            Object o = f.get(null);
                            int n = o instanceof Collection<?> l ? l.size() : o instanceof Map<?, ?> q ? q.size() : 0;
                            if (n > 0) {
                                b.append(c).append('.').append(f.getName()).append('=').append(n).append(' ');
                            }
                        }
                    }
                } catch (Throwable e) {
                    b.append(c).append("? ");
                }
            }
            SoulsDev.LOGGER.info("[provax1] {} | {} | cliente {}", par, quando, b);
            Gravador.print("provax1/" + par + "-" + quando.replace(' ', '_') + ".png");
        });
    }
}
