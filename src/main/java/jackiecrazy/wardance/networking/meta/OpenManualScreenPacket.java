package jackiecrazy.wardance.networking.meta;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.capability.permission.PermissionData;
import jackiecrazy.wardance.client.RenderUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class OpenManualScreenPacket implements CustomPacketPayload {
    public static final Type<OpenManualScreenPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "open_manual_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenManualScreenPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> buf.writeBoolean(pkt.off),
            buf -> new OpenManualScreenPacket(buf.readBoolean())
    );

    private final boolean off;

    public OpenManualScreenPacket(boolean offhand) {
        off = offhand;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenManualScreenPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!PermissionData.getCap(context.player()).canEnterCombatMode()) {
                return;
            }
            RenderUtils.openManualScreen(packet.off);
        });
    }
}
