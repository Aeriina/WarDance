package jackiecrazy.wardance.networking.skill;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.skill.CasterData;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class SelectSkillPacket implements CustomPacketPayload {
    public static final Type<SelectSkillPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "select_skill_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SelectSkillPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    private final int sk;

    public SelectSkillPacket(int index) {
        sk = index;
    }

    public static class Encoder implements BiConsumer<SelectSkillPacket, FriendlyByteBuf> {

        @Override
        public void accept(SelectSkillPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.sk);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, SelectSkillPacket> {

        @Override
        public SelectSkillPacket apply(FriendlyByteBuf packetBuffer) {
            return new SelectSkillPacket(packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<SelectSkillPacket> {

        @Override
        public void handle(SelectSkillPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                CasterData.getCap((ServerPlayer) contextSupplier.player()).holsterSkill(packet.sk);
            });
        }
    }
}
