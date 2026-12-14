package jackiecrazy.wardance.networking.meta;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.quiver.QuiverData;
import jackiecrazy.wardance.capability.quiver.QuiverMenu;
import jackiecrazy.wardance.client.screen.ponder.StudyTheBlade;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class OpenStudyScreenPacket implements CustomPacketPayload {
    public static final Type<OpenStudyScreenPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "open_study_screen_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenStudyScreenPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public OpenStudyScreenPacket() {
    }

    public static class Encoder implements BiConsumer<OpenStudyScreenPacket, FriendlyByteBuf> {

        @Override
        public void accept(OpenStudyScreenPacket updateSkillPacket, FriendlyByteBuf packetBuffer) {
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, OpenStudyScreenPacket> {

        @Override
        public OpenStudyScreenPacket apply(FriendlyByteBuf packetBuffer) {
            return new OpenStudyScreenPacket();
        }
    }

    public static class Handler implements IPayloadHandler<OpenStudyScreenPacket> {

        @Override
        public void handle(OpenStudyScreenPacket updateSkillPacket, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sp = (ServerPlayer) contextSupplier.player();
                sp.openMenu(new SimpleMenuProvider((id, inv, p) ->
                                                           new StudyTheBlade(id, inv, null),
                                                   Component.empty()));
            });
        }

    }
}
