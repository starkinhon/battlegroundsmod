package net.neoforged.neoforge.network;

import com.starkinhon.battlegroundsmod.port.Net;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

// Port 1.20.1: as chamadas do PacketDistributor da NeoForge 1.21, mandadas pelo canal único do port.Net.
public final class PacketDistributor {
    private PacketDistributor() {
    }

    private static Net.Envelope wrap(CustomPacketPayload payload) {
        return new Net.Envelope(payload);
    }

    private static void each(CustomPacketPayload payload, CustomPacketPayload[] more, java.util.function.Consumer<Net.Envelope> send) {
        send.accept(wrap(payload));
        for (CustomPacketPayload p : more) {
            send.accept(wrap(p));
        }
    }

    public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload... more) {
        each(payload, more, Net.CHANNEL::sendToServer);
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload, CustomPacketPayload... more) {
        each(payload, more, e -> Net.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), e));
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload, CustomPacketPayload... more) {
        each(payload, more, e -> Net.CHANNEL.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), e));
    }

    public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload, CustomPacketPayload... more) {
        each(payload, more, e -> Net.CHANNEL.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(() -> entity), e));
    }

    public static void sendToAllPlayers(CustomPacketPayload payload, CustomPacketPayload... more) {
        each(payload, more, e -> Net.CHANNEL.send(net.minecraftforge.network.PacketDistributor.ALL.noArg(), e));
    }

    public static void sendToPlayersInDimension(ServerLevel level, CustomPacketPayload payload, CustomPacketPayload... more) {
        each(payload, more, e -> Net.CHANNEL.send(net.minecraftforge.network.PacketDistributor.DIMENSION.with(level::dimension), e));
    }

    public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos chunk, CustomPacketPayload payload, CustomPacketPayload... more) {
        each(payload, more, e -> Net.CHANNEL.send(net.minecraftforge.network.PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunk(chunk.x, chunk.z)), e));
    }

    public static void sendToPlayersNear(ServerLevel level, ServerPlayer excluded, double x, double y, double z, double radius,
            CustomPacketPayload payload, CustomPacketPayload... more) {
        net.minecraftforge.network.PacketDistributor.TargetPoint point = new net.minecraftforge.network.PacketDistributor.TargetPoint(excluded, x, y, z,
                radius, level.dimension());
        each(payload, more, e -> Net.CHANNEL.send(net.minecraftforge.network.PacketDistributor.NEAR.with(() -> point), e));
    }
}
