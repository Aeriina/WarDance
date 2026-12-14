package jackiecrazy.wardance.networking.sync;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.network.codec.StreamDecoder;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.config.weapon.TwohandingStats;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class TwoHandItemDataPacket implements CustomPacketPayload {
    public static final Type<TwoHandItemDataPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "twohand_item_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TwoHandItemDataPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> pkt.write(buf),
            TwoHandItemDataPacket::read
    );

    private static final StreamEncoder<FriendlyByteBuf, Item> item = (f, item) -> f.writeResourceLocation(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)));
    private static final StreamEncoder<FriendlyByteBuf, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> info = (f, info) -> f.writeMap(info, (ff, attribute) -> ff.writeResourceLocation(Objects.requireNonNull(BuiltInRegistries.ATTRIBUTE.getKey(attribute))), (ff, tuple) -> {
        ff.writeCollection(tuple.getA(), (fbb, am) -> {
            fbb.writeResourceLocation(am.id());
            fbb.writeDouble(am.amount());
            fbb.writeByte(am.operation().id());
        });
        ff.writeCollection(tuple.getB(), (fbb, am) -> {
            fbb.writeResourceLocation(am.id());
            fbb.writeDouble(am.amount());
            fbb.writeByte(am.operation().id());
        });
    });

    private static final StreamDecoder<FriendlyByteBuf, Item> ritem = friendlyByteBuf -> BuiltInRegistries.ITEM.get(friendlyByteBuf.readResourceLocation());
    private static final StreamDecoder<FriendlyByteBuf, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> rinfo = (f) -> f.readMap(
            (ff) -> BuiltInRegistries.ATTRIBUTE.get(ff.readResourceLocation()),
            (ff) -> new Tuple<>(
                    ff.readList((buf) -> new AttributeModifier(buf.readResourceLocation(), buf.readDouble(), AttributeModifier.Operation.BY_ID.apply(buf.readByte()))),
                    ff.readList((buf) -> new AttributeModifier(buf.readResourceLocation(), buf.readDouble(), AttributeModifier.Operation.BY_ID.apply(buf.readByte())))
            )
    );
    private final Map<Item, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> map;

    public TwoHandItemDataPacket(Map<Item, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> map) {
        this.map = map;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void write(FriendlyByteBuf packetBuffer) {
        packetBuffer.writeMap(map, item, info);
    }

    public static TwoHandItemDataPacket read(FriendlyByteBuf packetBuffer) {
        return new TwoHandItemDataPacket(packetBuffer.readMap(ritem, rinfo));
    }

    public static void handle(TwoHandItemDataPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> TwohandingStats.clientWeaponOverride(packet.map));
    }
}
