package jackiecrazy.wardance.config.weapon;

import com.google.gson.*;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.config.weapon.interactions.WeaponInteractions;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class BCBackupProvider extends SimpleJsonResourceReloadListener {
    public BCBackupProvider() {
        super(WeaponInteractions.GSON, "weapon_attributes");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new BCBackupProvider());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager rm, ProfilerFiller profiler) {
        object.forEach((key, value) -> {
            Optional<Holder.Reference<Item>> i = BuiltInRegistries.ITEM.getHolder(key);
            i.ifPresent(b -> {
                try {
                    JsonElement type = value.getAsJsonObject().get("parent");
                    if (type != null && type.isJsonPrimitive()) {
                        String t = type.getAsString();
                        final List<TagKey<Item>> prevTags = new ArrayList<>(b.tags().toList());
                        WarDance.LOGGER.debug("given tag {} to BC-defined item {}", t, key);
                        prevTags.add(ItemTags.create(ResourceLocation.parse(t)));
                        try {
                            java.lang.reflect.Method bindTags = Holder.Reference.class.getDeclaredMethod("bindTags", Collection.class);
                            bindTags.setAccessible(true);
                            bindTags.invoke(b, prevTags);
                        } catch (Exception ignored2) {
                        }
                    }
                } catch (Exception ignored) {
                    WarDance.LOGGER.warn("attempted to adapt invalid tags from " + key.toString());
                }
            });
        });
    }
}