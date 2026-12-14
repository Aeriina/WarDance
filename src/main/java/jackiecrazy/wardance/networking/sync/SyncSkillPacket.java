package jackiecrazy.wardance.networking.sync;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.skill.CasterData;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class SyncSkillPacket implements CustomPacketPayload {
    public static final Type<SyncSkillPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "sync_skill_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSkillPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    CompoundTag icc;

    public SyncSkillPacket(CompoundTag c) {
        icc = c;
    }

    public static class Encoder implements BiConsumer<SyncSkillPacket, FriendlyByteBuf> {

        @Override
        public void accept(SyncSkillPacket SyncSkillPacket, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeNbt(SyncSkillPacket.icc);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, SyncSkillPacket> {

        @Override
        public SyncSkillPacket apply(FriendlyByteBuf packetBuffer) {
            return new SyncSkillPacket(packetBuffer.readNbt());
        }
    }

    public static class Handler implements IPayloadHandler<SyncSkillPacket> {

        @Override
        public void handle(SyncSkillPacket SyncSkillPacket, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                Handle.handleClient(SyncSkillPacket.icc).run();

            });
        }
    }

    public static class Handle {
        public static Runnable handleClient(CompoundTag icc) {
            return new Runnable() {
                @Override
                public void run() {
                    Player player = (Player) Minecraft.getInstance().player;
                    if (player == null) return;
                    CasterData.getCap(player).read(icc);
                }
            };
        }
    }
}
