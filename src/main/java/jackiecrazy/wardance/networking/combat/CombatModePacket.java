package jackiecrazy.wardance.networking.combat;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.footwork.capability.stylish.IStyleCapability;
import jackiecrazy.footwork.capability.stylish.StylishData;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class CombatModePacket implements CustomPacketPayload {
    public static final Type<CombatModePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "combat_mode_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CombatModePacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    public CombatModePacket() {
    }

    public static class Encoder implements BiConsumer<CombatModePacket, FriendlyByteBuf> {

        @Override
        public void accept(CombatModePacket packet, FriendlyByteBuf packetBuffer) {
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, CombatModePacket> {

        @Override
        public CombatModePacket apply(FriendlyByteBuf packetBuffer) {
            return new CombatModePacket();
        }
    }

    public static class Handler implements IPayloadHandler<CombatModePacket> {

        @Override
        public void handle(CombatModePacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                IStyleCapability cap = StylishData.getCap(Objects.requireNonNull((ServerPlayer) contextSupplier.player()));
                cap.toggleCombatMode(!cap.isCombatMode());
            });
        }
    }
}
