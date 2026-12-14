package jackiecrazy.wardance.networking.movement;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.aerial.ClientAerialHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class ResetAirJumpPacket implements CustomPacketPayload {
    public static final Type<ResetAirJumpPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "reset_air_jump_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ResetAirJumpPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public ResetAirJumpPacket() {
    }

    public static class Encoder implements BiConsumer<ResetAirJumpPacket, FriendlyByteBuf> {

        @Override
        public void accept(ResetAirJumpPacket packet, FriendlyByteBuf packetBuffer) {
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, ResetAirJumpPacket> {

        @Override
        public ResetAirJumpPacket apply(FriendlyByteBuf packetBuffer) {
            return new ResetAirJumpPacket();
        }
    }

    public static class Handler implements IPayloadHandler<ResetAirJumpPacket> {

        @Override
        public void handle(ResetAirJumpPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                Handle.handleClient().run();
            });
        }
    }

    public static class Handle {
        public static Runnable handleClient() {
            return new Runnable() {
                @Override
                public void run() {
                    LocalPlayer player = Minecraft.getInstance().player;
                    if (player == null) return;
                    ClientAerialHandler.resetMultiJumps(player);
                }
            };
        }
    }
}
