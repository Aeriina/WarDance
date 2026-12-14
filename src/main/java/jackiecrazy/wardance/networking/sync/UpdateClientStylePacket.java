package jackiecrazy.wardance.networking.sync;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.footwork.capability.stylish.StylishData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UpdateClientStylePacket implements CustomPacketPayload {
    public static final Type<UpdateClientStylePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_client_style_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateClientStylePacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    int e;
    CompoundTag icc;

    public UpdateClientStylePacket(int ent, CompoundTag c) {
        e = ent;
        icc = c;
    }

    public static class Encoder implements BiConsumer<UpdateClientStylePacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateClientStylePacket updateClientResourcePacket, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(updateClientResourcePacket.e);
            packetBuffer.writeNbt(updateClientResourcePacket.icc);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateClientStylePacket> {

        @Override
        public UpdateClientStylePacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateClientStylePacket(packetBuffer.readInt(), packetBuffer.readNbt());
        }
    }

    public static class Handler implements IPayloadHandler<UpdateClientStylePacket> {

        @Override
        public void handle(UpdateClientStylePacket updateClientResourcePacket, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ClientLevel world = Minecraft.getInstance().level;
                if (world != null) {
                    Entity entity = world.getEntity(updateClientResourcePacket.e);
                    if (entity instanceof LivingEntity) StylishData.getCap((LivingEntity) entity).read(updateClientResourcePacket.icc);
                }
            });
        }
    }
}
