package jackiecrazy.wardance.networking.sync;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.capability.quiver.QuiverData;
import jackiecrazy.wardance.client.hud.QuiverDisplay;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class SyncQuiverPacket implements CustomPacketPayload {
    public static final Type<SyncQuiverPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "sync_quiver"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncQuiverPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> buf.writeNbt(pkt.icc),
            buf -> new SyncQuiverPacket(buf.readNbt())
    );

    CompoundTag icc;

    public SyncQuiverPacket(Player p) {
        icc = QuiverData.getData(p).serializeNBT(p.registryAccess());
    }

    public SyncQuiverPacket(CompoundTag p) {
        icc = p;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncQuiverPacket pkt, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player == null) return;
            QuiverData.getData(player).deserializeNBT(player.registryAccess(), pkt.icc);
            QuiverDisplay.refreshInventory(player);
        });
    }
}
