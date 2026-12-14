package jackiecrazy.wardance.networking.movement;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.aerial.AerialModeData;
import jackiecrazy.wardance.capability.aerial.IAerialMode;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UpdateWallPacket implements CustomPacketPayload {
    public static final Type<UpdateWallPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_wall_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateWallPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    IAerialMode.WallState st;

    public UpdateWallPacket(IAerialMode.WallState state) {
        st=state;
    }

    public static class Encoder implements BiConsumer<UpdateWallPacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateWallPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.st.ordinal());
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateWallPacket> {

        @Override
        public UpdateWallPacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateWallPacket(IAerialMode.WallState.values()[packetBuffer.readInt()]);
        }
    }

    public static class Handler implements IPayloadHandler<UpdateWallPacket> {

        @Override
        public void handle(UpdateWallPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();
                if (sender == null) return;
                sender.resetFallDistance();
                //AerialModeData.getCap(sender).alterGravity(40, 0.3);
                //AerialModeData.getCap(sender).setState(packet.st);
                sender.setDeltaMovement(Vec3.ZERO);
                AerialModeData.getCap(sender).noOffFor(5);
                //CombatData.getCap(sender).consumeSpirit(packet.amount);
            });
        }
    }
}
