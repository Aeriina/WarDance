package jackiecrazy.wardance.networking.sync;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.footwork.capability.resources.CombatData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UpdateClientResourcePacket implements CustomPacketPayload {
    public static final Type<UpdateClientResourcePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_client_resource_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateClientResourcePacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    int e;
    CompoundTag icc;

    public UpdateClientResourcePacket(int ent, CompoundTag c) {
        e = ent;
        icc = c;
    }

    public static class Encoder implements BiConsumer<UpdateClientResourcePacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateClientResourcePacket updateClientResourcePacket, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(updateClientResourcePacket.e);
            packetBuffer.writeNbt(updateClientResourcePacket.icc);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateClientResourcePacket> {

        @Override
        public UpdateClientResourcePacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateClientResourcePacket(packetBuffer.readInt(), packetBuffer.readNbt());
        }
    }

    public static class Handler implements IPayloadHandler<UpdateClientResourcePacket> {

        @Override
        public void handle(UpdateClientResourcePacket updateClientResourcePacket, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ClientLevel world = Minecraft.getInstance().level;
                if (world != null) {
                    Entity entity = world.getEntity(updateClientResourcePacket.e);
                    if (entity instanceof LivingEntity) CombatData.getCap((LivingEntity) entity).read(updateClientResourcePacket.icc);
                }
            });
        }
    }
}
