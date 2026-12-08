package com.starkinhon.battlegroundsmod.port;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

// Port 1.20.1: um SimpleChannel do Forge leva todos os pacotes: um índice (ordem de registro, igual nos dois lados) e
// o codec do próprio pacote.
public final class Net {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(BattlegroundsMod.MODID, "main"), () -> VERSION,
            VERSION::equals, VERSION::equals);

    private record Entry<T extends CustomPacketPayload>(int index, CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec,
            IPayloadHandler<T> handler, boolean toServer, boolean toClient) {
    }

    private static final List<Entry<?>> ENTRIES = new ArrayList<>();
    private static final Map<ResourceLocation, Entry<?>> BY_ID = new HashMap<>();
    // No cliente (ClientNet): o jogador local, pra o código comum não tocar em classe de cliente.
    public static Supplier<Player> clientPlayer = () -> null;

    private Net() {
    }

    public record Envelope(CustomPacketPayload payload) {
    }

    public static void init(IEventBus modBus) {
        CHANNEL.registerMessage(0, Envelope.class, Net::encode, Net::decode, Net::handle);
        // A NeoForge registra os pacotes num evento do barramento do mod; aqui ele é disparado logo no setup comum.
        modBus.addListener((FMLCommonSetupEvent e) -> modBus.post(new RegisterPayloadHandlersEvent()));
    }

    public static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec,
            IPayloadHandler<T> handler, boolean toServer, boolean toClient) {
        Entry<T> entry = new Entry<>(ENTRIES.size(), type, codec, handler, toServer, toClient);
        ENTRIES.add(entry);
        BY_ID.put(type.id(), entry);
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> void encode(Envelope envelope, FriendlyByteBuf buf) {
        Entry<T> entry = (Entry<T>) BY_ID.get(envelope.payload().type().id());
        if (entry == null) {
            throw new IllegalStateException("Souls port: pacote nao registrado " + envelope.payload().type().id());
        }
        buf.writeVarInt(entry.index());
        entry.codec().encode(buf, (T) envelope.payload());
    }

    private static Envelope decode(FriendlyByteBuf buf) {
        int index = buf.readVarInt();
        Entry<?> entry = ENTRIES.get(index);
        return new Envelope((CustomPacketPayload) entry.codec().decode(buf));
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> void handle(Envelope envelope, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        Entry<T> entry = (Entry<T>) BY_ID.get(envelope.payload().type().id());
        boolean server = ctx.getDirection().getReceptionSide().isServer();
        if (entry != null && (server ? entry.toServer() : entry.toClient())) {
            IPayloadContext context = new IPayloadContext() {
                @Override
                public Player player() {
                    return server ? ctx.getSender() : clientPlayer.get();
                }

                @Override
                public CompletableFuture<Void> enqueueWork(Runnable work) {
                    return ctx.enqueueWork(work);
                }
            };
            // A NeoForge chama o handler na thread principal do jogo; o Forge chama na de rede.
            ctx.enqueueWork(() -> entry.handler().handle((T) envelope.payload(), context));
        }
        ctx.setPacketHandled(true);
    }
}
