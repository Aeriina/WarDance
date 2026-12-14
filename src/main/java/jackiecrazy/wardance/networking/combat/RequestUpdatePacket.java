package jackiecrazy.wardance.networking.combat;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.wardance.capability.status.Marks;
import jackiecrazy.wardance.handlers.EntityHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class RequestUpdatePacket implements CustomPacketPayload {
    public static final Type<RequestUpdatePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "request_update_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestUpdatePacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    int e;

    public RequestUpdatePacket(int ent) {
        e = ent;
    }

    public static class Encoder implements BiConsumer<RequestUpdatePacket, FriendlyByteBuf> {

        @Override
        public void accept(RequestUpdatePacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.e);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, RequestUpdatePacket> {

        @Override
        public RequestUpdatePacket apply(FriendlyByteBuf packetBuffer) {
            return new RequestUpdatePacket(packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<RequestUpdatePacket> {

        @Override
        public void handle(RequestUpdatePacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();
                if (sender != null && sender.level().getEntity(packet.e) instanceof LivingEntity entity) {
                    EntityHandler.mustUpdate.put(sender, entity);
                    CombatData.getCap(entity).serverTick();
                    Marks.getCap(entity).sync();
                } else EntityHandler.mustUpdate.put(sender, null);
            });
        }
    }
}
