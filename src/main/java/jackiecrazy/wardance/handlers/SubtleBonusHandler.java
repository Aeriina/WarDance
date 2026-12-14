package jackiecrazy.wardance.handlers;

import jackiecrazy.footwork.capability.stylish.StylishData;
import jackiecrazy.footwork.utils.GeneralUtils;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.config.CombatConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.UUID;

@EventBusSubscriber(modid = WarDance.MODID)
public class SubtleBonusHandler {

    @SubscribeEvent
    public static void thief(EnchantedEntityLootEvent e) {
        if (e.getDamageSource() == null) return;
        if (CombatConfig.adrenaline < 0) return;
        if (e.getDamageSource().getEntity() instanceof Player elb)
            e.setEnchantmentLevel(e.getEnchantmentLevel() + (int) Math.round(Math.max(0, StylishData.getCap(elb).getCombo())));
    }
    @SubscribeEvent
    public static void exp(LivingExperienceDropEvent e) {
        if (e.getAttackingPlayer() == null) return;
        if (CombatConfig.adrenaline < 0) return;
        e.setDroppedExperience((int) (e.getDroppedExperience() * Math.max(1, (StylishData.getCap(e.getAttackingPlayer()).getCombo()))));
    }

//    @SubscribeEvent
//    public static void tank(LivingHealEvent e) {
//        if (CombatConfig.adrenaline < 0) return;
//        e.setAmount(e.getAmount() * (1 + (CombatData.getCap(e.getEntity()).getComboRank() * 0.03f * (CombatData.getCap(e.getEntity()).halvedAdrenaline() ? 0f : 1))));
//    }

//    @SubscribeEvent
//    public static void tank(TickEvent.PlayerTickEvent e) {
//        if (CombatConfig.adrenaline < 0) return;
//        if (e.player.tickCount % 60 == 0 || update) {
//            final boolean adrenaline = CombatData.getCap(e.player).halvedAdrenaline();
//            SkillUtils.modifyAttribute(e.player, Attributes.MOVEMENT_SPEED, u, 0.03 * CombatData.getCap(e.player).getComboRank() * (adrenaline ? 0 : 1), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
//            SkillUtils.modifyAttribute(e.player, Attributes.ATTACK_SPEED, u, 0.03 * CombatData.getCap(e.player).getComboRank() * (adrenaline ? 0 : 1), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
//            update = false;
//        }
//    }


}
