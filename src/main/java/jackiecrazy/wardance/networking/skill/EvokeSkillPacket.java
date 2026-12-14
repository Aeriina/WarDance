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
import jackiecrazy.wardance.capability.skill.ISkillCapability;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.utils.SkillUtils;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class EvokeSkillPacket implements CustomPacketPayload {
    public static final Type<EvokeSkillPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "evoke_skill_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EvokeSkillPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    private int coyote;

    public EvokeSkillPacket(int tempMob) {
        coyote=tempMob;
    }

    public static class Encoder implements BiConsumer<EvokeSkillPacket, FriendlyByteBuf> {

        @Override
        public void accept(EvokeSkillPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.coyote);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, EvokeSkillPacket> {

        @Override
        public EvokeSkillPacket apply(FriendlyByteBuf packetBuffer) {
            return new EvokeSkillPacket(packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<EvokeSkillPacket> {

        @Override
        public void handle(EvokeSkillPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                final ISkillCapability cap = CasterData.getCap((ServerPlayer) contextSupplier.player());
                SkillUtils.temp=(ServerPlayer) contextSupplier.player().level().getEntity(packet.coyote);
                //comment area is redundant due to the same check in skillcapability
                if (cap.getHolsteredSkill() != null)// && cap.getSkillState(cap.getHolsteredSkill()) == Skill.STATE.HOLSTERED)
                    cap.changeSkillState(cap.getHolsteredSkill(), Skill.STATE.ACTIVE);
            });
        }
    }
}
