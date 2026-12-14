package jackiecrazy.wardance.networking.sync;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.network.codec.StreamDecoder;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.config.weapon.WeaponStats;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;

public class SyncTagDataPacket implements CustomPacketPayload {
    public static final Type<SyncTagDataPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "sync_tag_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncTagDataPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> pkt.write(buf),
            SyncTagDataPacket::read
    );

    private static final StreamEncoder<FriendlyByteBuf, TagKey<Item>> item = (f, item) -> f.writeResourceLocation(item.location());
    private static final StreamEncoder<FriendlyByteBuf, WeaponStats.WeaponInfo> info = (f, info) -> info.write(f);

    private static final StreamDecoder<FriendlyByteBuf, TagKey<Item>> ritem = f -> ItemTags.create(f.readResourceLocation());
    private static final StreamDecoder<FriendlyByteBuf, WeaponStats.WeaponInfo> rinfo = WeaponStats.WeaponInfo::read;
    private final Map<TagKey<Item>, WeaponStats.WeaponInfo> map;

    public SyncTagDataPacket(Map<TagKey<Item>, WeaponStats.WeaponInfo> map) {
        this.map = map;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void write(FriendlyByteBuf packetBuffer) {
        packetBuffer.writeMap(map, item, info);
    }

    public static SyncTagDataPacket read(FriendlyByteBuf packetBuffer) {
        return new SyncTagDataPacket(packetBuffer.readMap(ritem, rinfo));
    }

    public static void handle(SyncTagDataPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> WeaponStats.clientTagOverride(packet.map));
    }
}
