package jackiecrazy.wardance.advancement;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.items.DummyItem;
import jackiecrazy.wardance.registries.WarItems;
import jackiecrazy.wardance.registries.WarSkills;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.SkillCategory;
import jackiecrazy.wardance.skill.SkillColors;
import jackiecrazy.wardance.skill.styles.SkillStyle;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@EventBusSubscriber(modid = WarDance.MODID, bus = EventBusSubscriber.Bus.MOD)
public class WarAdvancements {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, WarDance.MODID);
    public static final SkillCastTrigger SKILL_CAST_TRIGGER = new SkillCastTrigger();
    public static final SkillChallengeTrigger CHALLENGE_ONLY = new SkillChallengeTrigger();
    public static final DeferredHolder<CriterionTrigger<?>, SkillCastTrigger> SKILL_CAST_HOLDER = TRIGGERS.register("cast_skill", () -> SKILL_CAST_TRIGGER);
    public static final DeferredHolder<CriterionTrigger<?>, SkillChallengeTrigger> CHALLENGE_ONLY_HOLDER = TRIGGERS.register("skill_challenge", () -> CHALLENGE_ONLY);

    private static final ResourceLocation ROOT = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "root");
    private static final ResourceKey<LootTable> SKILL = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "skillscroll"));
    private static final ResourceKey<LootTable> STYLE = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "stylescroll"));
    private static final ResourceKey<LootTable> MANUALS = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "manuals"));
    private static final HashMap<SkillCategory, AdvancementHolder> last_in_cat = new HashMap<>();
    private static AdvancementHolder style;
    private static AdvancementHolder root;

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        event.getGenerator().addProvider(
                event.includeServer(), new AdvancementProvider(event.getGenerator().getPackOutput(), event.getLookupProvider(), event.getExistingFileHelper(), List.of(
                        (registries, consumer, fileHelper) -> {
                            root = style = buildRoot().save(consumer, ROOT, fileHelper);
                            final Set<SkillCategory> color = WarSkills.SKILLS.getEntries().stream().map(DeferredHolder::get).map(Skill::getCategory).collect(Collectors.toSet());
                            for (SkillCategory s : color)
                                if (s != SkillColors.none)
                                    last_in_cat.put(s, root);
                            final Set<Skill> set = WarSkills.SKILLS.getEntries().stream().map(DeferredHolder::get).filter(Skill::hasChallenge).collect(Collectors.toSet());
                            for (Skill s : set) {
                                final AdvancementHolder next = buildAdvancement(s).save(consumer, s.getRegistryName(), fileHelper);
                                if (s instanceof SkillStyle)
                                    style = next;
                                else last_in_cat.put(s.getCategory(), next);
                            }
                            style = buildStyles().save(consumer, ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "styles"), fileHelper);
                            for (SkillCategory s : color)
                                if (s != SkillColors.none)
                                    last_in_cat.put(s, buildBase(s).save(consumer, s.baseName(), fileHelper));
                        }
                ))
        );
    }

    @Nonnull
    private static Advancement.Builder buildAdvancement(Skill s) {
        ItemStack display = DummyItem.makeScroll(false, s);
        return Advancement.Builder.advancement()
                .display(display,
                        Component.translatable("advancements.wardance." + s.getRegistryName().getPath() + ".title"),
                        Component.translatable("advancements.wardance." + s.getRegistryName().getPath() + ".description"),
                        null, AdvancementType.CHALLENGE, true, false, false)
                .addCriterion("skill", SkillChallengeTrigger.TriggerInstance.skill(s))
                .parent(s instanceof SkillStyle ? style : last_in_cat.get(s.getCategory()))
                .rewards(AdvancementRewards.Builder.loot(s instanceof SkillStyle ? STYLE : SKILL).build());
    }

    @Nonnull
    private static Advancement.Builder buildStyles() {
        return Advancement.Builder.advancement()
                .display(WarItems.MANUAL.get(),
                        Component.translatable("advancements.wardance.styles.title"),
                        Component.translatable("advancements.wardance.styles.description"),
                        null, AdvancementType.TASK, false, false, false)
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                .parent(style);
    }

    @Nonnull
    private static Advancement.Builder buildRoot() {
        return Advancement.Builder.advancement()
                .display(WarItems.MANUAL.get(),
                        Component.translatable("advancements.wardance.root.title"),
                        Component.translatable("advancements.wardance.root.description"),
                        ResourceLocation.parse("minecraft:textures/gui/advancements/backgrounds/stone.png"), AdvancementType.TASK, false, false, false)
                .rewards(AdvancementRewards.Builder.loot(MANUALS))
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick());
    }

    @Nonnull
    private static Advancement.Builder buildBase(SkillCategory s) {
        ItemStack display = DummyItem.makeCategory(s);
        return Advancement.Builder.advancement()
                .display(display,
                        s.name(),
                        s.description(),
                        null, AdvancementType.TASK, false, false, false)
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                .parent(last_in_cat.get(s));
    }
}
