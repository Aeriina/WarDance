package jackiecrazy.wardance.api;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;

public class WarTags {
    public static final TagKey<DamageType> NO_DARKTIDE_DMG = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("wardance", "no_composure"));
    public static final TagKey<DamageType> NO_SPIRIT_COST = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("wardance", "no_spirit_cost"));

    public static final ResourceLocation COMFORT = ResourceLocation.fromNamespaceAndPath("wardance", "comfort");
    public static final TagKey<MobEffect> C = TagKey.create(Registries.MOB_EFFECT, COMFORT);
}
