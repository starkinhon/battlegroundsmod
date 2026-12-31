// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;

// Mouse de mentira pros roteiros: põe o cursor num ponto da tela (pixels de GUI) e clica na tela aberta.
// "alvo" acha as áreas clicáveis do Livro das Almas e do Livro dos Desafios (campo hits da tela, por reflexão) pelo que elas são.
final class TelaMouse {
    private static double gx = -1, gy = -1;

    private TelaMouse() {
    }

    static void mover(double x, double y) {
        Minecraft mc = Minecraft.getInstance();
        double scale = mc.getWindow().getGuiScale();
        gx = x;
        gy = y;
        double px = x * scale, py = y * scale;
        GLFW.glfwSetCursorPos(mc.getWindow().getWindow(), px, py);
        try {
            for (String nome : new String[]{"xpos", "ypos"}) {
                Field f = MouseHandler.class.getDeclaredField(nome);
                f.setAccessible(true);
                f.setDouble(mc.mouseHandler, nome.equals("xpos") ? px : py);
            }
        } catch (ReflectiveOperationException ignored) {
        }
        if (mc.screen != null) {
            mc.screen.mouseMoved(x, y);
        }
    }

    static String direito() {
        Screen tela = Minecraft.getInstance().screen;
        if (tela == null) {
            return "nenhuma tela aberta";
        }
        tela.mouseClicked(gx, gy, 1);
        tela.mouseReleased(gx, gy, 1);
        return "botão direito em " + gx + " " + gy;
    }

    static String clicar(boolean apertar, boolean soltar) {
        Screen tela = Minecraft.getInstance().screen;
        if (tela == null) {
            return "nenhuma tela aberta";
        }
        if (apertar) {
            // como o clique de verdade: os avisos por cima da tela (convite do X1) ouvem o evento antes
            if (!net.neoforged.neoforge.client.ClientHooks.onScreenMouseClickedPre(tela, gx, gy, 0)) {
                boolean pegou = tela.mouseClicked(gx, gy, 0);
                net.neoforged.neoforge.client.ClientHooks.onScreenMouseClickedPost(tela, gx, gy, 0, pegou);
            }
        }
        if (soltar) {
            tela.mouseReleased(gx, gy, 0);
        }
        return (apertar && soltar ? "clique" : apertar ? "segurando" : "soltou") + " em " + gx + " " + gy;
    }

    static String alvo(String tipo, String valor) {
        Screen tela = Minecraft.getInstance().screen;
        if (tela == null) {
            return "ERRO nenhuma tela aberta";
        }
        if (tipo.equals("convite")) {
            // os botões do convite do X1, por cima de qualquer tela: 0 aceita, 1 recusa
            float[] b = convite(valor.isEmpty() ? 0 : Integer.parseInt(valor));
            if (b == null) {
                return "ERRO sem convite na tela";
            }
            mover(b[0], b[1]);
            return "mouse no convite " + b[0] + " " + b[1];
        }
        try {
            Field f = hits(tela.getClass());
            f.setAccessible(true);
            for (Object h : (List<?>) f.get(tela)) {
                if (casa(h, tipo, valor)) {
                    int x = (int) get(h, "x"), y = (int) get(h, "y"), w = (int) get(h, "w"), hh = (int) get(h, "h");
                    mover(x + w / 2.0, y + hh / 2.0);
                    return "mouse em " + tipo + " " + valor + " (" + (x + w / 2) + ", " + (y + hh / 2) + ")";
                }
            }
            return "ERRO alvo não está na tela: " + tipo + " " + valor;
        } catch (NoSuchFieldException e) {
            // tela comum: o botão pelo fim da chave de tradução (alvo botao x1)
            for (var l : tela.children()) {
                if (l instanceof net.minecraft.client.gui.components.AbstractWidget w && w.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t
                        && t.getKey().endsWith(valor)) {
                    mover(w.getX() + w.getWidth() / 2.0, w.getY() + w.getHeight() / 2.0);
                    return "mouse em " + t.getKey();
                }
            }
            return "ERRO botão não está na tela: " + valor;
        } catch (ReflectiveOperationException e) {
            return "ERRO esta tela não é o Livro das Almas (" + e + ")";
        }
    }

    private static float[] convite(int qual) {
        try {
            Class<?> menu = Class.forName("com.starkinhon.battlegroundsmod.client.x1.X1Menu");
            Field f = menu.getDeclaredField("BOTOES"), fa = menu.getDeclaredField("arte");
            f.setAccessible(true);
            fa.setAccessible(true);
            Object arte = fa.get(null);
            for (Object o : (List<?>) f.get(null)) {
                float[] b = (float[]) o;
                if (b[4] == qual) {
                    Field p = arte.getClass().getDeclaredField("p"), ox = arte.getClass().getDeclaredField("OX"), oy = arte.getClass().getDeclaredField("OY");
                    for (Field q : new Field[] {p, ox, oy}) {
                        q.setAccessible(true);
                    }
                    float k = (float) (((com.starkinhon.battlegroundsmod.client.livro.Pincel) p.get(arte)).S / Minecraft.getInstance().getWindow().getGuiScale());
                    return new float[] {(b[0] + b[2] / 2 + ox.getFloat(arte)) * k, (b[1] + b[3] / 2 + oy.getFloat(arte)) * k};
                }
            }
        } catch (ReflectiveOperationException e) {
            return null;
        }
        return null;
    }

    static int faseX1() {
        try {
            Field f = Class.forName("com.starkinhon.battlegroundsmod.client.x1.X1Client").getDeclaredField("fase");
            f.setAccessible(true);
            return f.getInt(null);
        } catch (ReflectiveOperationException e) {
            return -1;
        }
    }

    static boolean tem(String id) {
        try {
            if (id.equals("chamada")) {
                Field f = Class.forName("com.starkinhon.battlegroundsmod.client.x1.X1Client").getDeclaredField("convite");
                f.setAccessible(true);
                return !((String) f.get(null)).isEmpty();
            }
            Screen tela = Minecraft.getInstance().screen;
            if (tela == null) {
                return false;
            }
            Field f = hits(tela.getClass());
            f.setAccessible(true);
            for (Object h : (List<?>) f.get(tela)) {
                if (get(h, "id").equals(id)) {
                    return true;
                }
            }
        } catch (ReflectiveOperationException e) {
            return false;
        }
        return false;
    }

    private static Object get(Object rec, String nome) throws ReflectiveOperationException {
        Method m = rec.getClass().getDeclaredMethod(nome);
        m.setAccessible(true);
        return m.invoke(rec);
    }

    // ids: alma:<id>, cap:<n>, skill:<n>, clipe:<i>, botao, sorte, minha, pele, roupa, previa, video, boneco, baixaAlma,
    // baixaTudo, swap. No Livro dos Desafios (ChallengeScreen): u:<universo>, i:<desafio>, s:<golpe>, r:<recompensa>, m:<medalha>,
    // d:<0 normal, 1 difícil>, g:<jogador>, grupo, sai, aceita, recusa, boneco, botao, preso
    private static boolean casa(Object h, String tipo, String valor) throws ReflectiveOperationException {
        Object id = get(h, "id");
        return id.equals(valor.isEmpty() ? tipo : tipo + ":" + valor) || valor.isEmpty() && id.equals(tipo + ":");
    }

    // a lista de áreas da tela, dela mesma ou da classe de onde ela vem (x1/Folha)
    private static Field hits(Class<?> c) throws NoSuchFieldException {
        for (; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField("hits");
            } catch (NoSuchFieldException e) {
                // na de cima
            }
        }
        throw new NoSuchFieldException("hits");
    }
}
