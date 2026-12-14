package jackiecrazy.wardance.networking.meta;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.permission.PermissionData;
import jackiecrazy.wardance.items.ScrollItem;
import jackiecrazy.wardance.skill.Skill;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class LearnScrollPacket implements CustomPacketPayload {
    public static final Type<LearnScrollPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "learn_scroll_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LearnScrollPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    private static final ResourceLocation DUMMY = ResourceLocation.parse("wardance:thisisadummy");
    private Skill l;
    private boolean offhand;

    public LearnScrollPacket(Skill s, boolean offhand) {
        this.offhand = offhand;
        l = s;
    }

    public static class Encoder implements BiConsumer<LearnScrollPacket, FriendlyByteBuf> {

        @Override
        public void accept(LearnScrollPacket updateSkillPacket, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeResourceLocation(updateSkillPacket.l.getRegistryName());
            packetBuffer.writeBoolean(updateSkillPacket.offhand);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, LearnScrollPacket> {

        @Override
        public LearnScrollPacket apply(FriendlyByteBuf packetBuffer) {
            return new LearnScrollPacket(Skill.getSkill(packetBuffer.readResourceLocation()), packetBuffer.readBoolean());
        }
    }

    public static class Handler implements IPayloadHandler<LearnScrollPacket> {

        @Override
        public void handle(LearnScrollPacket updateSkillPacket, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) contextSupplier.player();
                //hard no go
                if (!PermissionData.getCap(sender).canEnterCombatMode()) {
                    return;
                }
                if (sender != null) {
                    ScrollItem.learnSkill(sender, sender.getItemInHand(updateSkillPacket.offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND), updateSkillPacket.l);
                }
            });
        }
    }
}
