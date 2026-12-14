package jackiecrazy.wardance.networking.movement;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.flyingweapon.FlyingWeaponData;
import jackiecrazy.wardance.capability.flyingweapon.IFlyingWeapon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class GrapplePacket implements CustomPacketPayload {
    public static final Type<GrapplePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "grapple_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GrapplePacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    Vec3 destination;
    int entID;

    public GrapplePacket(Vec3 pos, int id) {
        destination = pos;
        entID = id;
    }

    public static class Encoder implements BiConsumer<GrapplePacket, FriendlyByteBuf> {

        @Override
        public void accept(GrapplePacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeVector3f(packet.destination.toVector3f());
            packetBuffer.writeInt(packet.entID);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, GrapplePacket> {

        @Override
        public GrapplePacket apply(FriendlyByteBuf packetBuffer) {
            return new GrapplePacket(new Vec3(packetBuffer.readVector3f()), packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<GrapplePacket> {

        @Override
        public void handle(GrapplePacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();
                if (sender == null) return;
                final IFlyingWeapon cap = FlyingWeaponData.getCap(sender);
                sender.resetFallDistance();
                cap.launchGrapple(packet.destination);
                final Entity found = sender.level().getEntity(packet.entID);
                if (cap.getGrapple() != null) {
                    cap.getGrapple().setMotionTarget(found);
                }
            });
        }
    }
}
