package jackiecrazy.wardance.networking.combat;
import net.minecraft.world.entity.ai.attributes.Attributes;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.footwork.utils.GeneralUtils;
import jackiecrazy.wardance.config.GeneralConfig;
import jackiecrazy.wardance.utils.CombatUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class RequestAttackPacket implements CustomPacketPayload {
    public static final Type<RequestAttackPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "request_attack_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestAttackPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    boolean main;
    int id;

    public RequestAttackPacket(boolean isMainHand, int entityID) {
        main = isMainHand;
        id = entityID;
    }

    public RequestAttackPacket(boolean isMainHand, Entity entity) {
        main = isMainHand;
        if (entity == null) id = -1;
        else id = entity.getId();
    }

    public static class Encoder implements BiConsumer<RequestAttackPacket, FriendlyByteBuf> {

        @Override
        public void accept(RequestAttackPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeBoolean(packet.main);
            packetBuffer.writeInt(packet.id);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, RequestAttackPacket> {

        @Override
        public RequestAttackPacket apply(FriendlyByteBuf packetBuffer) {
            return new RequestAttackPacket(packetBuffer.readBoolean(), packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<RequestAttackPacket> {

        @Override
        public void handle(RequestAttackPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();
                if (sender != null) {
                    Entity e = sender.level().getEntity(packet.id);
                    if (e != null && (GeneralConfig.dual || packet.main)) {
                        final double reach = GeneralUtils.getAttributeValueSafe(sender, Attributes.ENTITY_INTERACTION_RANGE);
                        if (GeneralUtils.getDistSqCompensated(sender, e) < reach * reach) {
                            if (!packet.main) {
                                if (CombatData.getCap(sender).getHandBind(InteractionHand.OFF_HAND) > 0)//no go
                                    return;
                                CombatUtils.swapHeldItems(sender);
                                CombatData.getCap(sender).setOffhandAttack(true);
                            }
                            if (sender.attackStrengthTicker > 0) {
                                int temp = sender.attackStrengthTicker;
                                CombatUtils.updateNormalAttackStatus(sender);
                                sender.attack(e);
                                sender.attackStrengthTicker = temp;
                            }
                            if (!packet.main) {
                                CombatUtils.swapHeldItems(sender);
                                CombatData.getCap(sender).setOffhandAttack(false);
                            }
                        }
                    }
                }
            });
        }
    }
}
