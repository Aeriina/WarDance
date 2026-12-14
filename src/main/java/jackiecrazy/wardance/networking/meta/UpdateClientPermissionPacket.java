package jackiecrazy.wardance.networking.meta;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.permission.PermissionData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UpdateClientPermissionPacket implements CustomPacketPayload {
    public static final Type<UpdateClientPermissionPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_client_permission_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateClientPermissionPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    int e;
    CompoundTag icc;

    public UpdateClientPermissionPacket(int ent, CompoundTag c) {
        e = ent;
        icc = c;
    }

    public static class Encoder implements BiConsumer<UpdateClientPermissionPacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateClientPermissionPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.e);
            packetBuffer.writeNbt(packet.icc);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateClientPermissionPacket> {

        @Override
        public UpdateClientPermissionPacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateClientPermissionPacket(packetBuffer.readInt(), packetBuffer.readNbt());
        }
    }

    public static class Handler implements IPayloadHandler<UpdateClientPermissionPacket> {

        @Override
        public void handle(UpdateClientPermissionPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ClientLevel world = Minecraft.getInstance().level;
                if (world != null) {
                    Entity entity = world.getEntity(packet.e);
                    if (entity instanceof Player p) PermissionData.getCap(p).read(packet.icc);
                }
            });
        }
    }
}
