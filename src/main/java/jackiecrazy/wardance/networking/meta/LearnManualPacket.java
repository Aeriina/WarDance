package jackiecrazy.wardance.networking.meta;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.permission.PermissionData;
import jackiecrazy.wardance.items.ManualItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class LearnManualPacket implements CustomPacketPayload {
    public static final Type<LearnManualPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "learn_manual_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LearnManualPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    private final boolean offhand;

    public LearnManualPacket(boolean offhand) {
        this.offhand = offhand;
    }

    public static class Encoder implements BiConsumer<LearnManualPacket, FriendlyByteBuf> {

        @Override
        public void accept(LearnManualPacket updateSkillPacket, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeBoolean(updateSkillPacket.offhand);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, LearnManualPacket> {

        @Override
        public LearnManualPacket apply(FriendlyByteBuf packetBuffer) {
            return new LearnManualPacket(packetBuffer.readBoolean());
        }
    }

    public static class Handler implements IPayloadHandler<LearnManualPacket> {

        @Override
        public void handle(LearnManualPacket updateSkillPacket, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();
                //hard no go
                if (!PermissionData.getCap(sender).canEnterCombatMode()) {
                    return;
                }
                if (sender != null) {
                    ManualItem.learn(sender, sender.getItemInHand(updateSkillPacket.offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND));
                }
            });
        }
    }
}
