package jackiecrazy.wardance.networking.meta;

import jackiecrazy.wardance.WarDance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

import jackiecrazy.wardance.capability.skill.CasterData;
import jackiecrazy.wardance.items.ManualItem;
import jackiecrazy.wardance.registries.WarItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class ManualizePacket implements CustomPacketPayload {
    public static final Type<ManualizePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "manualize_packet"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ManualizePacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> new Encoder().accept(pkt, buf),
            buf -> new Decoder().apply(buf)
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    public ManualizePacket() {
    }

    public static class Encoder implements BiConsumer<ManualizePacket, FriendlyByteBuf> {

        @Override
        public void accept(ManualizePacket packet, FriendlyByteBuf packetBuffer) {
        }
    }

    public static class Decoder implements Function<FriendlyByteBuf, ManualizePacket> {

        @Override
        public ManualizePacket apply(FriendlyByteBuf packetBuffer) {
            return new ManualizePacket();
        }
    }

    public static class Handler implements IPayloadHandler<ManualizePacket> {

        @Override
        public void handle(ManualizePacket packet, IPayloadContext contextSupplier) {
            contextSupplier.enqueueWork(() -> {
                Player player = (ServerPlayer) contextSupplier.player();
                if (player.getMainHandItem().getItem() != Items.WRITTEN_BOOK)
                    return;
                ItemStack give = new ItemStack(WarItems.MANUAL.get());
                give.applyComponents(player.getMainHandItem().getComponents());
                ManualItem.setSkill(give, CasterData.getCap(player).getEquippedSkillsAndStyle());
                ManualItem.setAutoLearn(give, true);
                if (!player.getAbilities().instabuild)
                    player.getMainHandItem().shrink(1);
                player.addItem(give);
            });
        }
    }
}
