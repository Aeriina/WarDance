package jackiecrazy.wardance.config.weapon;

import com.google.common.collect.Maps;
import com.google.gson.*;
import jackiecrazy.footwork.utils.ActionJsonAdapters;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.networking.sync.TwoHandItemDataPacket;
import jackiecrazy.wardance.networking.sync.TwoHandTagDataPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Tuple;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;
import java.util.stream.Collectors;

public class TwohandingStats extends SimpleJsonResourceReloadListener {
    public static final ResourceLocation MAIN_ID = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "twohanding_main");
    public static final ResourceLocation OFFHAND_ID = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "twohanding_off");
    public static final UUID uuid = UUID.fromString("a516026a-bee2-4014-bcb6-b6a5776663de");
    public static final UUID offhanduuid = UUID.fromString("a516026a-bee2-5125-bcb6-b6a5776663de");
    public static final Map<Item, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> MAP = new HashMap<>();
    public static final Map<TagKey<Item>, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> ARCHETYPES = new HashMap<>();
    public static Gson GSON = new GsonBuilder().registerTypeAdapter(ResourceLocation.class, new ActionJsonAdapters.ResourceLocationAdapter()).create();

    public TwohandingStats() {
        super(GSON, "war_twohanding");
    }

    public static AttributeModifier.Operation parseOperation(String type) {
        return switch (type.toUpperCase(Locale.ROOT)) {
            case "ADDITION", "ADD_VALUE" -> AttributeModifier.Operation.ADD_VALUE;
            case "MULTIPLY_BASE", "ADD_MULTIPLIED_BASE" -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            case "MULTIPLY_TOTAL", "ADD_MULTIPLIED_TOTAL" -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
            default -> AttributeModifier.Operation.valueOf(type);
        };
    }

    public static void sendItemData(ServerPlayer p) {
        Set<String> paths = MAP.keySet().stream().map(a -> BuiltInRegistries.ITEM.getKey(a).getNamespace()).collect(Collectors.toSet());
        for (String namespace : paths)
            PacketDistributor.sendToPlayer(p, new TwoHandItemDataPacket(Maps.filterEntries(MAP, a -> BuiltInRegistries.ITEM.getKey(a.getKey()).getNamespace().equals(namespace))));
        PacketDistributor.sendToPlayer(p, new TwoHandTagDataPacket(ARCHETYPES));
    }

    public static void clientWeaponOverride(Map<Item, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> server) {
        MAP.putAll(server);
    }

    public static void clientTagOverride(Map<TagKey<Item>, Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>>> server) {
        ARCHETYPES.putAll(server);
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new TwohandingStats());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager rm, ProfilerFiller profiler) {
        MAP.clear();
        ARCHETYPES.clear();
        object.forEach((key, value) -> {
            JsonObject file = value.getAsJsonObject();
            file.entrySet().forEach(entry -> {
                boolean isTag = false;
                String name = entry.getKey();
                Item item = null;
                if (name.startsWith("#")) {//tag
                    isTag = true;
                    name = name.substring(1);
                    if (!name.contains(":"))
                        name = "wardance:" + name;
                }
                ResourceLocation i = ResourceLocation.parse(name);
                item = BuiltInRegistries.ITEM.get(i);
                if (!isTag && (item == null || item == Items.AIR)) {
                    return;
                }
                JsonArray array = entry.getValue().getAsJsonArray();
                for (JsonElement e : array) {
                    try {
                        JsonObject obj = e.getAsJsonObject();
                        final ResourceLocation attribute = ResourceLocation.parse(obj.get("attribute").getAsString());
                        Attribute a = BuiltInRegistries.ATTRIBUTE.get(attribute);
                        if (a == null) {
                            continue;
                        }

                        double modify = obj.get("modify").getAsDouble();
                        String type = obj.get("operation").getAsString();
                        ResourceLocation mainId = MAIN_ID;
                        if (obj.has("uuid")) {
                            mainId = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "twohanding_" + obj.get("uuid").getAsString().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_"));
                        }
                        ResourceLocation offId = OFFHAND_ID;
                        if (obj.has("offuuid")) {
                            offId = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "twohanding_off_" + obj.get("offuuid").getAsString().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_"));
                        }

                        AttributeModifier.Operation op = parseOperation(type);
                        AttributeModifier main = new AttributeModifier(mainId, modify, op);
                        AttributeModifier off = new AttributeModifier(offId, modify, op);
                        if (isTag) {
                            final TagKey<Item> tag = ItemTags.create(i);
                            ARCHETYPES.putIfAbsent(tag, new HashMap<>());
                            final Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>> sub = ARCHETYPES.get(tag);
                            sub.putIfAbsent(a, new Tuple<>(new ArrayList<>(), new ArrayList<>()));
                            sub.get(a).getA().add(main);
                            sub.get(a).getB().add(off);
                            ARCHETYPES.put(tag, sub);
                        } else {
                            MAP.putIfAbsent(item, new HashMap<>());
                            final Map<Attribute, Tuple<List<AttributeModifier>, List<AttributeModifier>>> sub = MAP.get(item);
                            sub.putIfAbsent(a, new Tuple<>(new ArrayList<>(), new ArrayList<>()));
                            sub.get(a).getA().add(main);
                            sub.get(a).getB().add(off);
                            MAP.put(item, sub);
                        }
                    } catch (Exception x) {
                        WarDance.LOGGER.error("incomplete or malformed json under " + name + "!");
                        x.printStackTrace();
                    }
                }
            });
        });
    }
}
