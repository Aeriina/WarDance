package jackiecrazy.wardance.networking.sync;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.capability.charging.ChargingData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class UpdateChargingPacket implements CustomPacketPayload {
    public static final Type<UpdateChargingPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "update_charging"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateChargingPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> {
                buf.writeInt(pkt.id);
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, pkt.i);
                buf.writeDouble(pkt.spd);
            },
            buf -> new UpdateChargingPacket(buf.readInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readDouble())
    );

    int id;
    double spd;
    ItemStack i;

    public UpdateChargingPacket(int id, ItemStack is, double speed) {
        this.id = id;
        i = is;
        spd = speed;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateChargingPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() != null && context.player().level().getEntity(packet.id) instanceof LivingEntity e) {
                ChargingData.getCap(e).alterSpeed(packet.i, packet.spd);
            }
        });
    }
}
