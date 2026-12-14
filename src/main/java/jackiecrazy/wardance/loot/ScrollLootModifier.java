package jackiecrazy.wardance.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.config.LootConfig;
import jackiecrazy.wardance.items.ScrollItem;
import jackiecrazy.wardance.skill.Skill;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * credits to Shadows-of-Fire
 */
public class ScrollLootModifier extends LootModifier {

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, WarDance.MODID);

    public static final MapCodec<ScrollLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, ScrollLootModifier::new));

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<ScrollLootModifier>> SCROLLS =
            LOOT_MODIFIERS.register("scrolls", () -> CODEC);

    protected ScrollLootModifier(LootItemCondition[] conditionsIn) {
        super(conditionsIn);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (LootConfig.scrollChances.stream().anyMatch(a -> a.matches(context.getQueriedLootTableId()) && context.getRandom().nextFloat() <= a.chance())) {
            ItemStack scroll = ScrollItem.makeScroll(false, (Skill) null);
            ScrollItem.setRandom(scroll, false);
            ScrollItem.setRandomSize(scroll, 4);
            ScrollItem.setStyle(scroll, false);
            generatedLoot.add(scroll);
        }
        if (LootConfig.styleChances.stream().anyMatch(a -> a.matches(context.getQueriedLootTableId()) && context.getRandom().nextFloat() <= a.chance())) {
            ItemStack scroll = ScrollItem.makeScroll(false, (Skill) null);
            ScrollItem.setRandom(scroll, false);
            ScrollItem.setRandomSize(scroll, 3);
            ScrollItem.setStyle(scroll, true);
            generatedLoot.add(scroll);
        }
        if (LootConfig.scrollChances.stream().anyMatch(a -> a.matches(context.getQueriedLootTableId()) && context.getRandom().nextFloat() <= a.chance())) {
            ItemStack scroll = ScrollItem.makeScroll(false, (Skill) null);
            ScrollItem.setRandom(scroll, false);
            ScrollItem.setRandomSize(scroll, 4);
            ScrollItem.setStyle(scroll, false);
            generatedLoot.add(scroll);
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
