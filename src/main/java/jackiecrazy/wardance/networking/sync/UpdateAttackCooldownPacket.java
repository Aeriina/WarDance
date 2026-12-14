package jackiecrazy.wardance.networking.sync;

import jackiecrazy.wardance.WarDance;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import java.util.function.BiConsumer;
import java.util.function.Function;

public class UpdateAttackCooldownPacket implements CustomPacketPayload {
    public static final Type<UpdateAttackCooldownPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_attack_cooldown_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateAttackCooldownPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    int e;
    int icc;

    public UpdateAttackCooldownPacket(int ent, int c) {
        e = ent;
        icc = c;
    }

    public static class Encoder implements BiConsumer<UpdateAttackCooldownPacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateAttackCooldownPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.e);
            packetBuffer.writeInt(packet.icc);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateAttackCooldownPacket> {

        @Override
        public UpdateAttackCooldownPacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateAttackCooldownPacket(packetBuffer.readInt(), packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<UpdateAttackCooldownPacket> {

        @Override
        public void handle(UpdateAttackCooldownPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(packet.e) instanceof LivingEntity e)
                    e.attackStrengthTicker = packet.icc;
            });
        }
    }
}
