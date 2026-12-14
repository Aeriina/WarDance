package jackiecrazy.wardance.items;

import jackiecrazy.wardance.registries.WarItems;
import jackiecrazy.wardance.registries.WarSkills;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.SkillCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import java.awt.*;
import java.util.List;

public class DummyItem extends ScrollItem {
    public static ItemStack makeScroll(boolean random, Skill... s) {
        ItemStack itemstack = new ItemStack(WarItems.DUMMY.get());
        setSkills(itemstack, s);
        setRandom(itemstack, random);
        return itemstack;
    }

    public static ItemStack makeCategory(SkillCategory s) {
        ItemStack itemstack = new ItemStack(WarItems.DUMMY.get());
        CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.putString("style", s.rawName()));
        return itemstack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> component, TooltipFlag flag) {
        component.add(Component.translatable("wardance.scroll.dummy").withStyle(ChatFormatting.AQUA));
    }

    public void fillItemCategory(CreativeModeTab tab, NonNullList<ItemStack> list) {

    }

    public static Skill getSkill(ItemStack stack) {
        final Skill[] skills = ScrollItem.getSkills(stack);
        if (skills.length > 0)
            return skills[0];
        return WarSkills.VITAL_STRIKE.get();
    }

    public static Color getColor(ItemStack stack) {
        return getSkill(stack).getColor();
    }
}
