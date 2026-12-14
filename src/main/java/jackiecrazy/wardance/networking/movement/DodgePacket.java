package jackiecrazy.wardance.networking.movement;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.utils.MobilityUtils;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class DodgePacket implements CustomPacketPayload {
    public static final Type<DodgePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "dodge_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DodgePacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    int direction;

    public DodgePacket(int dir) {
        direction = dir;
    }

    public static class Encoder implements BiConsumer<DodgePacket, FriendlyByteBuf> {

        @Override
        public void accept(DodgePacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.direction);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, DodgePacket> {

        @Override
        public DodgePacket apply(FriendlyByteBuf packetBuffer) {
            return new DodgePacket(packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<DodgePacket> {

        @Override
        public void handle(DodgePacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                MobilityUtils.attemptDodge(Objects.requireNonNull((ServerPlayer) contextSupplier.player()), packet.direction);
            });
        }
    }
}
