package jackiecrazy.wardance.networking.sync;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class UpdateTargetPacket implements CustomPacketPayload {
    public static final Type<UpdateTargetPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_target_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateTargetPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    int m, t;

    public UpdateTargetPacket(int mob, int target) {
        m = mob;
        t = target;
    }

    public static class Encoder implements BiConsumer<UpdateTargetPacket, FriendlyByteBuf> {

        @Override
        public void accept(UpdateTargetPacket packet, FriendlyByteBuf packetBuffer) {
            packetBuffer.writeInt(packet.m);
            packetBuffer.writeInt(packet.t);
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, UpdateTargetPacket> {

        @Override
        public UpdateTargetPacket apply(FriendlyByteBuf packetBuffer) {
            return new UpdateTargetPacket(packetBuffer.readInt(), packetBuffer.readInt());
        }
    }

    public static class Handler implements IPayloadHandler<UpdateTargetPacket> {

        @Override
        public void handle(UpdateTargetPacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                ClientLevel world = Minecraft.getInstance().level;
                if (world != null) {
                    Entity mob = world.getEntity(packet.m);
                    Entity target = world.getEntity(packet.t);
                    if (mob instanceof Mob) {
                        if (target instanceof LivingEntity)
                            ((Mob) mob).setTarget((LivingEntity) target);
                        else if(packet.t==-1)
                            ((Mob) mob).setTarget(null);
                    }
                }
            });
        }
    }
}
