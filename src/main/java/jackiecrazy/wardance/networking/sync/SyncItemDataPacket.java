package jackiecrazy.wardance.networking.sync;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.network.codec.StreamDecoder;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.config.weapon.WeaponStats;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.Objects;

public class SyncItemDataPacket implements CustomPacketPayload {
    public static final Type<SyncItemDataPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "sync_item_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncItemDataPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> pkt.write(buf),
            SyncItemDataPacket::read
    );

    private static final StreamEncoder<FriendlyByteBuf, Item> item = (f, item) -> f.writeResourceLocation(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)));
    private static final StreamEncoder<FriendlyByteBuf, WeaponStats.WeaponInfo> info = (f, info) -> info.write(f);

    private static final StreamDecoder<FriendlyByteBuf, Item> ritem = friendlyByteBuf -> BuiltInRegistries.ITEM.get(friendlyByteBuf.readResourceLocation());
    private static final StreamDecoder<FriendlyByteBuf, WeaponStats.WeaponInfo> rinfo = WeaponStats.WeaponInfo::read;
    private final Map<Item, WeaponStats.WeaponInfo> map;

    public SyncItemDataPacket(Map<Item, WeaponStats.WeaponInfo> map) {
        this.map = map;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void write(FriendlyByteBuf packetBuffer) {
        packetBuffer.writeMap(map, item, info);
    }

    public static SyncItemDataPacket read(FriendlyByteBuf packetBuffer) {
        return new SyncItemDataPacket(packetBuffer.readMap(ritem, rinfo));
    }

    public static void handle(SyncItemDataPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> WeaponStats.clientWeaponOverride(packet.map));
    }
}
