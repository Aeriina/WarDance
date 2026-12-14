package jackiecrazy.wardance.networking.movement;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.aerial.AerialModeData;
import jackiecrazy.wardance.capability.aerial.IAerialMode;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class AerialModePacket implements CustomPacketPayload {
    public static final Type<AerialModePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "aerial_mode_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AerialModePacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    private final boolean toggle;

    public AerialModePacket(boolean on) {
        toggle = on;
    }

    public static class Encoder implements BiConsumer<AerialModePacket, FriendlyByteBuf> {

        @Override
        public void accept(AerialModePacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeBoolean(packet.toggle);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, AerialModePacket> {

        @Override
        public AerialModePacket apply(FriendlyByteBuf packetBuffer) {
            return new AerialModePacket(packetBuffer.readBoolean());
        }
    }

    public static class Handler implements IPayloadHandler<AerialModePacket> {

        @Override
        public void handle(AerialModePacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                IAerialMode cap = AerialModeData.getCap(Objects.requireNonNull((ServerPlayer) contextSupplier.player()));
                cap.setAerialMode(packet.toggle);
            });
        }
    }
}
