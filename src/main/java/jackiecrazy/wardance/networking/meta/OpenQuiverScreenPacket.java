package jackiecrazy.wardance.networking.meta;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.permission.PermissionData;
import jackiecrazy.wardance.capability.quiver.QuiverData;
import jackiecrazy.wardance.capability.quiver.QuiverMenu;
import jackiecrazy.wardance.client.RenderUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class OpenQuiverScreenPacket implements CustomPacketPayload {
    public static final Type<OpenQuiverScreenPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "open_quiver_screen_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenQuiverScreenPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public OpenQuiverScreenPacket() {
    }

    public static class Encoder implements BiConsumer<OpenQuiverScreenPacket, FriendlyByteBuf> {

        @Override
        public void accept(OpenQuiverScreenPacket updateSkillPacket, FriendlyByteBuf packetBuffer) {
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, OpenQuiverScreenPacket> {

        @Override
        public OpenQuiverScreenPacket apply(FriendlyByteBuf packetBuffer) {
            return new OpenQuiverScreenPacket();
        }
    }

    public static class Handler implements IPayloadHandler<OpenQuiverScreenPacket> {

        @Override
        public void handle(OpenQuiverScreenPacket updateSkillPacket, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ServerPlayer sp = (ServerPlayer) contextSupplier.player();
                sp.openMenu(new SimpleMenuProvider((id, inv, p) ->
                                                           new QuiverMenu(id, inv, QuiverData.getData(sp)),
                                                   Component.empty()));
            });
        }

    }
}
