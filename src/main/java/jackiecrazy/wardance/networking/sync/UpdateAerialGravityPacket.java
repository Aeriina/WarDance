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

public class UpdateAerialGravityPacket implements CustomPacketPayload {
    public static final Type<UpdateAerialGravityPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_aerial_gravity_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateAerialGravityPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    int e, time;
    double spd;

    public UpdateAerialGravityPacket(int ent, double c, int ticks) {
        e = ent;
        spd = c;
        time = ticks;
    }

    public static class Encoder implements BiConsumer<UpdateAerialGravityPacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateAerialGravityPacket updateClientResourcePacket, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(updateClientResourcePacket.e);
            packetBuffer.writeDouble(updateClientResourcePacket.spd);
            packetBuffer.writeInt(updateClientResourcePacket.time);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateAerialGravityPacket> {

        @Override
        public UpdateAerialGravityPacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateAerialGravityPacket(packetBuffer.readInt(), packetBuffer.readDouble(), packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<UpdateAerialGravityPacket> {

        @Override
        public void handle(UpdateAerialGravityPacket pkt, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ClientLevel world = Minecraft.getInstance().level;
                if (world != null) {
                    Entity entity = world.getEntity(pkt.e);
                    if (entity != null) {
                        AerialModeData.getCap(entity).alterGravity(pkt.time, pkt.spd);
                        //AerialModeData.getCap(entity).setAerialMode(pkt.time);
                    }
                }
            });
        }
    }
}
