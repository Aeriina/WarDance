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
import jackiecrazy.wardance.entity.GrappleAction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UnhookPacket implements CustomPacketPayload {
    public static final Type<UnhookPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "unhook_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UnhookPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    private final GrappleAction act;

    public UnhookPacket(GrappleAction a) {
        act=a;
    }

    public static class Encoder implements BiConsumer<UnhookPacket, FriendlyByteBuf> {

        @Override
        public void accept(UnhookPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.act.ordinal());
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UnhookPacket> {

        @Override
        public UnhookPacket apply(FriendlyByteBuf packetBuffer) {
            return new UnhookPacket(GrappleAction.values()[packetBuffer.readInt()]);
        }
    }

    public static class Handler implements IPayloadHandler<UnhookPacket> {

        @Override
        public void handle(UnhookPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();
                if (sender == null) return;
                final IFlyingWeapon cap = FlyingWeaponData.getCap(sender);
                sender.resetFallDistance();
                if (cap.getGrapple() != null) {
                    cap.getGrapple().retract(packet.act);
                    //AerialModeData.getCap(sender).setState(IAerialMode.WallState.NONE);
                }
            });
        }
    }
}
