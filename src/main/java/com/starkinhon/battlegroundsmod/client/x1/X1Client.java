// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.BopCutscene;
import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.DespertarHud;
import com.starkinhon.battlegroundsmod.client.EsferaCutscene;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;
import com.starkinhon.battlegroundsmod.client.FalaRender;
import com.starkinhon.battlegroundsmod.client.FormKanji;
import com.starkinhon.battlegroundsmod.client.GrabCutscene;
import com.starkinhon.battlegroundsmod.client.HakaiCutscene;
import com.starkinhon.battlegroundsmod.client.JwTela;
import com.starkinhon.battlegroundsmod.client.MakimaSheet;
import com.starkinhon.battlegroundsmod.client.MakimaWheel;
import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.ShoulderCutscene;
import com.starkinhon.battlegroundsmod.client.SkillAnimations;
import com.starkinhon.battlegroundsmod.client.cutscene.CutscenePlayer;
import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.client.fx.DespertarFx;
import com.starkinhon.battlegroundsmod.client.fx.DomainScene;
import com.starkinhon.battlegroundsmod.client.fx.DuelScene;
import com.starkinhon.battlegroundsmod.client.fx.InoRim;
import com.starkinhon.battlegroundsmod.client.fx.InumakiBody;
import com.starkinhon.battlegroundsmod.client.fx.ItadoriDomainScene;
import com.starkinhon.battlegroundsmod.client.fx.ItadoriSoul;
import com.starkinhon.battlegroundsmod.client.fx.ItadoriVeins;
import com.starkinhon.battlegroundsmod.client.fx.MajinFx;
import com.starkinhon.battlegroundsmod.client.fx.NichirinBurn;
import com.starkinhon.battlegroundsmod.client.fx.PainLauncher;
import com.starkinhon.battlegroundsmod.client.fx.PainSoul;
import com.starkinhon.battlegroundsmod.client.fx.PnFx;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.SukunaDomainScene;
import com.starkinhon.battlegroundsmod.client.fx.TeleRim;
import com.starkinhon.battlegroundsmod.client.fx.gg.GgFx;
import com.starkinhon.battlegroundsmod.client.fx.hs.HsWood;
import com.starkinhon.battlegroundsmod.client.fx.jw.JwFx;
import com.starkinhon.battlegroundsmod.client.fx.shig.ShigFx;
import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

// The Modo X1 as this client knows it (challenge/X1.send): the step, who fights with what, the bars and the clock. It opens
// the screens at each step, and starts a world of its own when the X1 is asked for from the title menu.
public final class X1Client {
    static int fase, eu, round, vencedor = -1, lutou;
    static boolean bot, sorteio, emprestado, pronta;
    // the moves break the arena: what P1 chose (against the bot, X1Screen.quebra)
    static boolean quebra = true;
    // fighters in each team (1, 2 or 3) and, by spot, who they are: 0..tam-1 the blue team's, the rest the red one's
    static int tam = 1;
    // a fight of the Gauntlet: tam heroes and, on the last spot, the villain. Its screens and its bars are GauntletScreen's and
    // GauntletHud's, not the X1's. gente: spots in use.
    static boolean gauntlet, cenaFinal, cenaComecou;
    private static int cenaTicks;
    private static long cenaAt;
    static int gente = 2;
    static final int VAGAS = 7;
    static String[] nome = {"", "", "", "", "", "", ""}, alma = {"gojo", "sukuna", "gojo", "gojo", "gojo", "gojo", "gojo"}, chamado = {"", "", "", "", "", "", ""};
    static boolean[] ok = new boolean[VAGAS], voto = new boolean[VAGAS], robo = new boolean[VAGAS], caiu = new boolean[VAGAS];
    static int[] ko = new int[VAGAS], dano = new int[VAGAS], id = new int[VAGAS];
    // rounds to win the fight; what comes after it is somebody else's (the tournament): no rematch screen
    static int meta = X1.WINS;
    static boolean outro;
    // the size of the fight a friend is calling to
    static int conviteTam = 1;
    // the camera of the player before they began to watch their mates
    private static net.minecraft.client.CameraType camera;
    // when each one fell in this round
    static final long[] CAIU_AT = new long[VAGAS];
    static int[] vence = new int[2], placar = new int[2];
    static String arena = "madara", como = "";
    // when this step began (Util.getMillis)
    static long faseAt;

    static final float[] VIDA = {1, 1, 1, 1, 1, 1, 1}, FANTASMA = {1, 1, 1, 1, 1, 1, 1};
    static final int[] COMBO = new int[VAGAS];
    static final long[] COMBO_AT = new long[VAGAS];
    static int relogio = X1.SECONDS * 20;

    // who is calling, and until when; what became of the call this player made
    static String convite = "", aviso = "", quem = "";
    static long conviteAt, conviteAte, avisoAt;

    // the fight asked for from the title menu, waiting for its world; and whether this world is that one
    private static String[] pendente;
    // the screen in use, to put back if something else closes it
    static X1Screen ultima;
    private static boolean arcade;
    private static int esperou;
    private static boolean mandou;

    static final String MUNDO = X1.WORLD;

    private X1Client() {
    }

    // Seconds left of the scene, by the server.
    static float cenaResta() {
        return cenaTicks / 20f - (cenaComecou ? (Util.getMillis() - cenaAt) / 1000f : 0);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(X1Client::tick);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> clear());
        // while the X1's own screen covers everything, the trip to the arena and back shows no "Carregando terreno"
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (ScreenEvent.Opening e) -> {
            if ((e.getNewScreen() instanceof ReceivingLevelScreen || e.getNewScreen() instanceof ProgressScreen)
                    && (e.getCurrentScreen() instanceof X1Screen x && x.cobre() || e.getCurrentScreen() instanceof GauntletScreen g && g.cobre())) {
                e.setCanceled(true);
            }
        });
        X1Menu.register();
        X1Time.register();
        TorneioClient.register();
        GauntletClient.register();
    }

    static void manda(int act, String a, String b, String c) {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new ModPayloads.X1Act(act, a, b, c));
        }
    }

    static void manda(int act) {
        manda(act, "", "", "");
    }

    static void manda(int act, String a) {
        manda(act, a, "", "");
    }

    // The arena is being made, everything behind the VS screen.
    public static boolean carregando() {
        return fase == X1.LOAD;
    }

    // In the fight itself: the bars are on the screen.
    static boolean lutando() {
        return fase == X1.ROUND || fase == X1.FIGHT || fase == X1.KO || fase == X1.CHANGE && round > 0;
    }

    // Out of this round, with mates still fighting: only watching.
    public static boolean assistindo() {
        Minecraft mc = Minecraft.getInstance();
        return tam > 1 && lutando() && caiu[eu] && mc.player != null && mc.player.isSpectator();
    }

    // The game's own boss bar and effects step aside for the X1's bars.
    public static boolean barras() {
        return fase >= X1.LOAD;
    }

    // Between rounds, once the server dropped what was still going (X1.swept, with the Izanami's own ModPayloads.Rewind): besides
    // what that takes off, every cutscene, expansion, body scene and screen effect goes too, so the next one opens clean.
    public static void limpa() {
        if (fase != X1.CHANGE && fase != X1.END && fase != X1.LEAVING) {
            return;         // (an Izanami in the middle of a round)
        }
        Minecraft mc = Minecraft.getInstance();
        // a menu of a soul left open (the Shadow Arsenal), and the smoke still in the air
        if (mc.screen instanceof JwTela || mc.screen instanceof MakimaSheet || mc.screen instanceof MakimaWheel) {
            mc.setScreen(null);
        }
        if (mc.level != null) {
            mc.particleEngine.setLevel(mc.level);
        }
        mc.gui.setOverlayMessage(Component.empty(), false);
        CutscenePlayer.stop();
        HakaiCutscene.stop(mc);
        BopCutscene.stop(mc);
        EsferaCutscene.stop(mc);
        FaceCutscene.stop(mc);
        GrabCutscene.stop(mc);
        ShoulderCutscene.stop(mc);
        DomainScene.clear();
        SukunaDomainScene.clear();
        com.starkinhon.battlegroundsmod.client.fx.ShrineOpenScene.clear();
        ItadoriDomainScene.clear();
        DuelScene.clear();
        CutsceneCamera.reset();
        SkillAnimations.clear();
        MajinFx.clear();
        DespertarFx.clear();
        DespertarHud.clear();
        TeleRim.clear();
        InoRim.clear();
        ItadoriVeins.clear();
        ItadoriSoul.clear();
        InumakiBody.clear();
        PainSoul.clear();
        PainLauncher.clear();
        NichirinBurn.clear();
        HsWood.clear();
        PnFx.clear();
        BnFx.clear();
        GgFx.clear();
        JwFx.clear();
        ShigFx.clear();
        FalaRender.clear();
        FormKanji.clear();
        ScreenFx.clear();
        ScreenShake.clear();
    }

    static float desde(long at) {
        return Util.getMillis() - at;
    }

    public static void clear() {
        fase = 0;
        round = 0;
        vencedor = -1;
        emprestado = pronta = false;
        convite = aviso = "";
        placar = new int[2];
        X1.clientFoe = "";
        X1.clientMates = X1.clientFoes = java.util.Set.of();
        tam = 1;
        gauntlet = false;
        if (camera != null) {
            Minecraft.getInstance().options.setCameraType(camera);
            camera = null;
        }
        arcade = false;
        ultima = null;
    }

    public static void sync(CompoundTag tag) {
        if (tag.contains("convite")) {
            invite(tag);
            return;
        }
        int antes = fase, r = round;
        fase = tag.getInt("fase");
        if (fase == 0) {
            round = 0;
            vencedor = -1;
            emprestado = pronta = false;
            placar = new int[2];
            gauntlet = false;
        } else {
            eu = tag.getInt("eu");
            bot = tag.getBoolean("bot");
            gauntlet = tag.getBoolean("gauntlet");
            cenaFinal = tag.getBoolean("final");
            cenaTicks = tag.getInt("cena");
            cenaComecou = tag.getBoolean("rodando");
            cenaAt = Util.getMillis();
            tam = Math.clamp(tag.getInt("tam"), 1, gauntlet ? VAGAS - 1 : 3);
            gente = gauntlet ? Math.min(VAGAS, tag.getInt("vagas")) : tam * 2;
            for (int i = 0; i < gente; i++) {
                nome[i] = tag.getString("nome" + i);
                alma[i] = tag.getString("alma" + i);
                ok[i] = tag.getBoolean("ok" + i);
                voto[i] = tag.getBoolean("voto" + i);
                robo[i] = tag.getBoolean("robo" + i);
                chamado[i] = tag.getString("chamado" + i);
                boolean c = tag.getBoolean("caiu" + i);
                if (c && !caiu[i]) {
                    CAIU_AT[i] = Util.getMillis();
                }
                caiu[i] = c;
                ko[i] = tag.getInt("ko" + i);
                dano[i] = tag.getInt("dano" + i);
                id[i] = tag.getInt("id" + i);
                if (ok[i]) {
                    // chosen: what its attacks need is read while the arena is made
                    com.starkinhon.battlegroundsmod.client.fx.Warm.character(alma[i]);
                }
            }
            for (int i = 0; i < 2; i++) {
                vence[i] = tag.getInt("vence" + i);
                placar[i] = tag.getInt("placar" + i);
            }
            meta = Math.max(1, tag.getInt("meta"));
            outro = tag.getBoolean("outro");
            arena = tag.getString("arena");
            sorteio = tag.getBoolean("sorteio");
            quebra = tag.getBoolean("quebra");
            round = tag.getInt("round");
            vencedor = tag.getInt("vencedor");
            como = tag.getString("como");
            lutou = tag.getInt("lutou");
            emprestado = tag.getBoolean("emprestado");
            pronta = tag.getBoolean("pronta");
        }
        if (fase != antes || round != r) {
            faseAt = Util.getMillis();
            esperou = 0;
            mandou = false;
            if (fase == X1.ROUND) {
                java.util.Arrays.fill(VIDA, 1);
                java.util.Arrays.fill(FANTASMA, 1);
                java.util.Arrays.fill(COMBO, 0);
                relogio = X1.SECONDS * 20;
            }
        }
        X1.clientFoe = fase >= X1.LOAD && !bot && tam == 1 ? nome[1 - eu] : "";
        java.util.Set<Integer> meus = new java.util.HashSet<>(), deles = new java.util.HashSet<>();
        if (fase >= X1.LOAD && tam > 1) {
            for (int i = 0; i < gente; i++) {
                if (i != eu && id[i] != 0) {
                    (i / tam == eu / tam ? meus : deles).add(id[i]);
                }
            }
        }
        X1.clientMates = meus;
        X1.clientFoes = deles;
        Minecraft mc = Minecraft.getInstance();
        if (gauntlet) {
            GauntletClient.x1(antes);
            return;
        }
        X1Screen tela = mc.screen instanceof X1Screen x ? x : null;
        if (tela == null && (fase == X1.SOULS || fase == X1.ARENA || fase == X1.LOAD || fase == X1.END || fase == X1.LEAVING && emprestado)) {
            tela = new X1Screen(null);
            mc.setScreen(tela);
        }
        if (tela != null) {
            tela.sync(antes);
        }
        if (fase == 0 && antes != 0 && arcade && tela == null) {
            sairArcade();
        }
    }

    private static void invite(CompoundTag tag) {
        String de = tag.getString("convite");
        if (!de.isEmpty() && !de.equals(convite)) {
            conviteAt = Util.getMillis();
            conviteTam = Math.max(1, tag.getInt("conviteTam"));
            conviteAte = conviteAt + tag.getInt("conviteTicks") * 50L;
        }
        convite = de;
        String a = tag.getString("aviso");
        if (!a.isEmpty()) {
            aviso = a;
            quem = tag.getString("quem");
            avisoAt = Util.getMillis();
            if (Minecraft.getInstance().screen instanceof X1Screen x) {
                x.aviso(a, quem);
            }
        }
    }

    // The same call, for a tournament or a Gauntlet ("" = it is over): conviteTam TORNEIO and GAUNTLET.
    static final int TORNEIO = 0, GAUNTLET = -1;

    static void conviteTorneio(String de, int ticks, int qual) {
        if (!de.isEmpty()) {
            conviteAt = Util.getMillis();
            conviteTam = qual;
            conviteAte = conviteAt + ticks * 50L;
        } else if (conviteTam != qual) {
            return;
        }
        convite = de;
    }

    public static void bars(ModPayloads.X1Bars b) {
        relogio = b.ticks();
        for (int i = 0; i < Math.min(VAGAS, Math.min(b.lives().size(), b.combos().size())); i++) {
            VIDA[i] = b.lives().get(i);
            int c = b.combos().get(i);
            if (c > COMBO[i]) {
                COMBO_AT[i] = Util.getMillis();
            }
            COMBO[i] = c;
        }
    }

    // The ground under the player is on the screen (what ReceivingLevelScreen waits for), or it took too long.
    static boolean chegou(int espera) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || espera < 5) {
            return false;
        }
        net.minecraft.core.BlockPos at = mc.player.blockPosition();
        return espera > 160 || mc.level.isOutsideBuildHeight(at.getY()) || mc.level.getChunkSource().hasChunk(at.getX() >> 4, at.getZ() >> 4) && mc.levelRenderer.isSectionCompiled(at)
                && (espera > 120 || emVolta(mc, at.getX() >> 4, at.getZ() >> 4));
    }

    // The fight's ground is here too, not only the player's own chunk: on a slow connection the rest of the map used to come with
    // the round already going, and everything of the fight waited in line behind it (Stark 2026-12-30, LAN).
    private static boolean emVolta(Minecraft mc, int cx, int cz) {
        int r = Math.min(5, mc.options.getEffectiveRenderDistance());
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (!mc.level.getChunkSource().hasChunk(cx + x, cz + z)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!convite.isEmpty() && Util.getMillis() > conviteAte) {
            convite = "";
        }
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (pendente != null && mc.getConnection() != null && !(mc.screen instanceof ReceivingLevelScreen)) {
            String[] q = pendente;
            pendente = null;
            arcade = true;
            if (q.length == 0) {
                TorneioClient.mundo();
                GauntletClient.mundo();
                return;
            }
            X1Screen s = new X1Screen(null);
            if (q.length == 1) {
                s.esperaTime();
                mc.setScreen(s);
                manda(X1.TEAM, q[0]);
                return;
            }
            s.espera(q[0], q[1]);
            mc.setScreen(s);
            manda(X1.BOT, q[0], q[1], q[2]);
            return;
        }
        // out of the round: the mates are watched from behind, whatever the camera was
        if (assistindo() != (camera != null)) {
            if (camera == null) {
                camera = mc.options.getCameraType();
                mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            } else {
                mc.options.setCameraType(camera);
                camera = null;
            }
        }
        // something else closed it
        if (!gauntlet && (fase == X1.LOAD || fase == X1.END) && (mc.screen == null || mc.screen instanceof ReceivingLevelScreen)) {
            X1Screen s = ultima == null ? new X1Screen(null) : ultima;
            boolean nova = s != ultima;
            mc.setScreen(s);
            if (nova) {
                s.sync(fase);
            }
        }
        if ((fase == X1.LOAD && pronta && chegou(esperou++) && (!gauntlet || CenaTela.pronto()) || fase == X1.SCENE && CenaTela.pronto()) && !mandou) {
            mandou = true;
            manda(X1.READY);
        }
    }

    // ---------------------------------------------------------------- from the title menu

    // The title menu has no world: the X1 keeps a small flat one of its own, made the first time and opened again after.
    static void arcade(String p1, String p2, String onde) {
        arcade(new String[] {p1, p2, onde});
    }

    // {the two souls and the arena}, or {"2"} or {"3"} for the picking of the teams.
    static void arcade(String[] pedido) {
        Minecraft mc = Minecraft.getInstance();
        pendente = pedido;
        Runnable volta = () -> {
            pendente = null;
            TorneioClient.naoAbriu();
            GauntletClient.naoAbriu();
            mc.setScreen(new TitleScreen());
        };
        if (mc.getLevelSource().levelExists(MUNDO)) {
            mc.createWorldOpenFlows().openWorld(MUNDO, volta);
            return;
        }
        GameRules regras = new GameRules();
        regras.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
        regras.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
        regras.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
        LevelSettings s = new LevelSettings(X1Arte.tr("mundo"), GameType.SURVIVAL, false, Difficulty.NORMAL, true, regras, WorldDataConfiguration.DEFAULT);
        try {
            mc.createWorldOpenFlows().createFreshLevel(MUNDO, s, new WorldOptions(1L, false, false),
                    r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("[x1] mundo {}", MUNDO, e);
            volta.run();
        }
    }

    static boolean emArcade() {
        return arcade;
    }

    // Back to the title, as "Save and quit" does.
    static void sairArcade() {
        arcade = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            mc.level.disconnect();
        }
        mc.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
        mc.setScreen(new TitleScreen());
    }
}
