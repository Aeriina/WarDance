package jackiecrazy.wardance.networking.sync;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.flyingweapon.FlyingWeaponData;
import jackiecrazy.wardance.client.hud.QuiverDisplay;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UpdateFlyingWeaponPacket implements CustomPacketPayload {
    public static final Type<UpdateFlyingWeaponPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_flying_weapon_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateFlyingWeaponPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    CompoundTag icc;

    public UpdateFlyingWeaponPacket(Player p) {
        icc=FlyingWeaponData.getCap(p).write();
    }

    public UpdateFlyingWeaponPacket(CompoundTag p) {

        icc=p;
    }

    public static class Encoder implements BiConsumer<UpdateFlyingWeaponPacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateFlyingWeaponPacket pkt, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeNbt(pkt.icc);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateFlyingWeaponPacket> {

        @Override
        public UpdateFlyingWeaponPacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateFlyingWeaponPacket(packetBuffer.readNbt());
        }
    }

    public static class Handler implements IPayloadHandler<UpdateFlyingWeaponPacket> {

        @Override
        public void handle(UpdateFlyingWeaponPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                Handle.handleClient(packet.icc).run();
            });
        }
    }

    public static class Handle {
        public static Runnable handleClient(CompoundTag icc) {
            return new Runnable() {
                @Override
                public void run() {
                    Player player = Minecraft.getInstance().player;
                    if (player == null) return;
                    FlyingWeaponData.getCap(player).read(player.level(), icc);
                }
            };
        }
    }
}
