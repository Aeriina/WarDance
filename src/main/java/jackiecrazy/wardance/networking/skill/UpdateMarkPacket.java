package jackiecrazy.wardance.networking.skill;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.status.Marks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UpdateMarkPacket implements CustomPacketPayload {
    public static final Type<UpdateMarkPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_mark_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateMarkPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    int e;
    CompoundTag icc;

    public UpdateMarkPacket(int ent, CompoundTag c) {
        e = ent;
        icc = c;
    }

    public static class Encoder implements BiConsumer<UpdateMarkPacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateMarkPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.e);
            packetBuffer.writeNbt(packet.icc);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateMarkPacket> {

        @Override
        public UpdateMarkPacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateMarkPacket(packetBuffer.readInt(), packetBuffer.readNbt());
        }
    }

    public static class Handler implements IPayloadHandler<UpdateMarkPacket> {

        @Override
        public void handle(UpdateMarkPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ClientLevel world = Minecraft.getInstance().level;
                if (world != null) {
                    Entity entity = world.getEntity(packet.e);
                    if (entity instanceof LivingEntity){
                        Marks.getCap((LivingEntity) entity).read(packet.icc);
                    }
                }
            });
        }
    }
}
