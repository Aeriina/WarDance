package jackiecrazy.wardance.items;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.capability.skill.CasterData;
import jackiecrazy.wardance.networking.meta.OpenScrollScreenPacket;
import jackiecrazy.wardance.registries.WarItems;
import jackiecrazy.wardance.registries.WarSkills;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.styles.SkillStyle;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ScrollItem extends Item {
    protected static final Item.Properties prop = new Properties().rarity(Rarity.UNCOMMON).stacksTo(1);

    public ScrollItem() {
        super(prop);
    }

    private static CompoundTag getCustomTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static boolean hasCustomTag(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    @Nonnull
    public static Skill[] getSkills(ItemStack stack) {
        CompoundTag tag = getCustomTag(stack);
        if (tag.getBoolean("skills")) {
            return WarSkills.REGISTRY.stream().toArray(Skill[]::new);
        }
        final List<Skill> skills = tag.getCompound("skills").getAllKeys().stream().map(Skill::getSkill).toList();
        return skills.toArray(new Skill[0]);
    }

    /**
     * not setting this will allow either
     */
    public static void setStyle(ItemStack stack, boolean style) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean("style", style));
    }

    public static boolean isStyle(ItemStack stack) {
        if (!hasCustomTag(stack)) return true;
        CompoundTag tag = getCustomTag(stack);
        return !tag.contains("style") || tag.getBoolean("style");
    }

    public static boolean isSkill(ItemStack stack) {
        if (!hasCustomTag(stack)) return true;
        CompoundTag tag = getCustomTag(stack);
        return !tag.contains("style") || !tag.getBoolean("style");
    }

    public static void setRandom(ItemStack stack, boolean random) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean("randomPick", random));
    }

    public static boolean isRandom(ItemStack stack) {
        if (!hasCustomTag(stack)) return false;
        CompoundTag tag = getCustomTag(stack);
        return tag.contains("randomPick") && tag.getBoolean("randomPick");
    }

    public static void setRandomSize(ItemStack stack, int random) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("randomSelection", random));
    }

    public static int getRandomSize(ItemStack stack) {
        if (!hasCustomTag(stack)) return getSkills(stack).length;
        CompoundTag tag = getCustomTag(stack);
        return tag.contains("randomSelection") ? tag.getInt("randomSelection") : getSkills(stack).length;
    }

    public static void setSkills(ItemStack stack, Skill... list) {
        if (list[0] == null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean("skills", true));
            return;
        }
        CompoundTag skillsTag = new CompoundTag();
        for (Skill s : list)
            if (s != null)
                skillsTag.putBoolean(s.getRegistryName().toString(), true);
            else skillsTag.putBoolean("null", true);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put("skills", skillsTag));
    }

    public static ItemStack makeScroll(boolean random, Skill... s) {
        ItemStack itemstack = new ItemStack(WarItems.SCROLL.get());
        setSkills(itemstack, s);
        setRandom(itemstack, random);
        return itemstack;
    }

    protected static boolean noSkills(ItemStack stack) {
        Skill[] skills = getSkills(stack);
        for (Skill s : skills)
            if (s != null) return false;
        return true;
    }

    @Nonnull
    public static InteractionResultHolder<ItemStack> learnSkill(Player p, ItemStack stack, Skill skill) {
        if (CasterData.getCap(p).isSkillSelectable(skill)) {
            p.displayClientMessage(Component.translatable("wardance.scroll.learned").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        CasterData.getCap(p).setSkillSelectable(skill, true);
        p.displayClientMessage(Component.translatable("wardance.scroll.learn", skill.getDisplayName(p)), true);
        if (!p.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level leve, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        Skill[] skills = getSkills(stack);
        boolean trueRandom = noSkills(stack);
        if (trueRandom) {
            List<Skill> set = WarSkills.REGISTRY.stream().filter(a -> a != null && !CasterData.getCap(p).isSkillSelectable(a)).toList();
            if (!set.isEmpty()) {
                Skill put = set.get(WarDance.rand.nextInt(set.size()));
                skills = new Skill[]{put};
            }
        }
        Skill skill = null;
        if (skills.length == 1) {//only one thing to learn
            skill = skills[0];
        } else if (isRandom(stack)) {//randomly gives you a skill
            skill = skills[WarDance.rand.nextInt(skills.length)];
        }
        if (skill != null)
            return learnSkill(p, stack, skill);
        else if (p instanceof ServerPlayer sp) {
            //figure out how many skills go in the end
            int select = getRandomSize(stack);
            List<Skill> list = Stream.of(skills).filter(a -> a != null && !CasterData.getCap(p).isSkillSelectable(a) && ((a instanceof SkillStyle && isStyle(stack)) || (!(a instanceof SkillStyle) && isSkill(stack)))).collect(Collectors.toList());
            while (select < list.size()) {
                list.remove(WarDance.rand.nextInt(list.size()));
            }
            if (list.isEmpty()) {
                p.displayClientMessage(Component.translatable("wardance.scroll.learned.all").withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(stack);
            }
            skills = new Skill[list.size()];
            skills = list.toArray(skills);
            setSkills(stack, skills);
            if (skills.length == 1) {//only one thing to learn
                return learnSkill(p, stack, skills[0]);
            }
            PacketDistributor.sendToPlayer(sp, new OpenScrollScreenPacket(hand == InteractionHand.OFF_HAND, skills));
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> component, TooltipFlag flag) {
        if (noSkills(stack))
            component.add(Component.translatable("wardance.scroll.random").withStyle(ChatFormatting.AQUA));
        else {
            final Skill[] skills = getSkills(stack);
            if (skills.length > getRandomSize(stack)) {
                if (isStyle(stack) && isSkill(stack))
                    component.add(Component.translatable("wardance.scroll.random").withStyle(ChatFormatting.WHITE));
                else {
                    if (isStyle(stack))
                        component.add(Component.translatable("wardance.scroll.style" + (isRandom(stack) ? ".random" : ".fixed")).withStyle(ChatFormatting.BLUE));
                    if (isSkill(stack))
                        component.add(Component.translatable("wardance.scroll.skill" + (isRandom(stack) ? ".random" : ".fixed")).withStyle(ChatFormatting.AQUA));
                }
            } else for (Skill s : skills) {
                if (s == null)
                    component.add(Component.translatable("wardance.scroll.skill.random").withStyle(ChatFormatting.WHITE));
                else
                    component.add(Component.translatable("wardance.scroll.skill", s.getDisplayName(null)).withStyle(ChatFormatting.GOLD));
            }
        }
    }

    public static List<ItemStack> fillItemCategory(CreativeModeTab tab) {
        ArrayList<ItemStack> list = new ArrayList<>();
        if (tab == WarDance.WARTAB.get()) {
            ItemStack everything = makeScroll(false, (Skill) null);
            setRandomSize(everything, 4);
            list.add(everything);

            ItemStack random = everything.copy();
            setRandom(random, true);
            list.add(random);

            ItemStack styles = everything.copy();
            setStyle(styles, true);
            list.add(styles);

            ItemStack skill = everything.copy();
            setStyle(skill, false);
            list.add(skill);

            list.add(new ItemStack(WarItems.SCROLL.get()));
            WarSkills.REGISTRY.forEach((a) -> {
                list.add(makeScroll(false, a));
            });
        }
        return list;
    }
}
