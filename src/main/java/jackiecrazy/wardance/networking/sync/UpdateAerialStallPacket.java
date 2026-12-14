package jackiecrazy.wardance.networking.sync;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.aerial.AerialModeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UpdateAerialStallPacket implements CustomPacketPayload {
    public static final Type<UpdateAerialStallPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_aerial_stall_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateAerialStallPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    int e, time;

    public UpdateAerialStallPacket(int ent, int ticks) {
        e = ent;
        time = ticks;
    }

    public static class Encoder implements BiConsumer<UpdateAerialStallPacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateAerialStallPacket updateClientResourcePacket, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(updateClientResourcePacket.e);
            packetBuffer.writeInt(updateClientResourcePacket.time);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateAerialStallPacket> {

        @Override
        public UpdateAerialStallPacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateAerialStallPacket(packetBuffer.readInt(),  packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<UpdateAerialStallPacket> {

        @Override
        public void handle(UpdateAerialStallPacket pkt, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ClientLevel world = Minecraft.getInstance().level;
                if (world != null) {
                    Entity entity = world.getEntity(pkt.e);
                    if (entity != null) {
                        AerialModeData.getCap(entity).setStallFrames(pkt.time);
                    }
                }
            });
        }
    }
}
