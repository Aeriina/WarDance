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
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class TwoHandTagDataPacket implements CustomPacketPayload {
    public static final Type<TwoHandTagDataPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "twohand_tag_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TwoHandTagDataPacket> STREAM_CODEC = StreamCodec.of(
            (buf, pkt) -> pkt.write(buf),
            TwoHandTagDataPacket::read
    );

    private static final StreamEncoder<FriendlyByteBuf, TagKey<Item>> item = (f, item) -> f.writeResourceLocation(item.location());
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

    private static final StreamDecoder<FriendlyByteBuf, TagKey<Item>> ritem = f -> ItemTags.create(f.readResourceLocation());
    private static final StreamDecoder<FriendlyByteBuf, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> rinfo = (f) -> f.readMap(
            (ff) -> BuiltInRegistries.ATTRIBUTE.get(ff.readResourceLocation()),
            (ff) -> new Tuple<>(
                    ff.readList((buf) -> new AttributeModifier(buf.readResourceLocation(), buf.readDouble(), AttributeModifier.Operation.BY_ID.apply(buf.readByte()))),
                    ff.readList((buf) -> new AttributeModifier(buf.readResourceLocation(), buf.readDouble(), AttributeModifier.Operation.BY_ID.apply(buf.readByte())))
            )
    );
    private final Map<TagKey<Item>, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> map;

    public TwoHandTagDataPacket(Map<TagKey<Item>, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> map) {
        this.map = map;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void write(FriendlyByteBuf packetBuffer) {
        packetBuffer.writeMap(map, item, info);
    }

    public static TwoHandTagDataPacket read(FriendlyByteBuf packetBuffer) {
        return new TwoHandTagDataPacket(packetBuffer.readMap(ritem, rinfo));
    }

    public static void handle(TwoHandTagDataPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> TwohandingStats.clientTagOverride(packet.map));
    }
}
