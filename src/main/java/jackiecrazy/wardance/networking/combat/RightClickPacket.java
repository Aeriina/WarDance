package jackiecrazy.wardance.networking.combat;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.footwork.utils.GeneralUtils;
import jackiecrazy.wardance.config.GeneralConfig;
import jackiecrazy.wardance.utils.CombatUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class RightClickPacket implements CustomPacketPayload {
    public static final Type<RightClickPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "right_click_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RightClickPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    boolean main;
    int id;

    public RightClickPacket(boolean isMainHand, int target) {
        main = isMainHand;
        id = target;
    }

    public RightClickPacket(boolean isMainHand, Entity target) {
        main = isMainHand;
        if (target == null) id = -1;
        else id = target.getId();
    }

    public static class Encoder implements BiConsumer<RightClickPacket, FriendlyByteBuf> {

        @Override
        public void accept(RightClickPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeBoolean(packet.main);
            packetBuffer.writeInt(packet.id);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, RightClickPacket> {

        @Override
        public RightClickPacket apply(FriendlyByteBuf packetBuffer) {
            return new RightClickPacket(packetBuffer.readBoolean(), packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<RightClickPacket> {

        @Override
        public void handle(RightClickPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();
                InteractionHand h = packet.main ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                if (sender == null) return;
                float cool = CombatUtils.getCooledAttackStrength(sender, h, 1f);

            });
        }
    }
}
