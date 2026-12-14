package jackiecrazy.wardance.skill.styles.three;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.utils.SkillUtils;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.footwork.event.GainSpiritEvent;
import jackiecrazy.wardance.skill.SkillColors;
import jackiecrazy.wardance.skill.SkillData;
import jackiecrazy.wardance.skill.styles.ColorRestrictionStyle;
import jackiecrazy.wardance.utils.DamageUtils;
import jackiecrazy.wardance.utils.ReworkConstants;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class UnyieldingSpirit extends ColorRestrictionStyle {
    private static final AttributeModifier noMight = new AttributeModifier(SkillUtils.uuidToId(UUID.fromString("0683fe69-5348-4a83-95d5-81a2eeb2cca0")), -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    public UnyieldingSpirit() {
        super(3, false, SkillColors.green);
    }

    private void add(SkillData stats, float amnt) {
        if (stats.getDuration() < 2) {
            int before = (int) stats.getArbitraryFloat();
            stats.addArbitraryFloat(amnt);
            if ((int) stats.getArbitraryFloat() != before)
                stats.markDirty();
            stats.setMaxDuration(2);
            if (stats.getArbitraryFloat() >= 4) {
                stats.setDuration(Math.min(2, stats.getDuration() + 1));
                stats.addArbitraryFloat(-4);
            }
        }
    }

    @Override
    public void onEquip(LivingEntity caster) {
        super.onEquip(caster);
    }

    @Override
    public void onUnequip(LivingEntity caster, SkillData stats) {
    }

    @Override
    public void onProc(LivingEntity caster, Event procPoint, STATE state, SkillData stats, @Nullable LivingEntity target) {
        if (caster == target) return;
        if (procPoint instanceof LivingIncomingDamageEvent lae && Skill.getPhase(procPoint) == EventPriority.HIGHEST) {
            //bonk

            if (DamageUtils.isMeleeAttack(lae.getSource()) && lae.getEntity() == target && CombatData.getCap(caster).consumeSpirit(1* ReworkConstants.SPIRIT_QI)) {
                CombatData.getCap(target).consumePosture(caster, 6);
            }

        } else if (procPoint instanceof GainSpiritEvent sce && Skill.getPhase(procPoint) == EventPriority.LOWEST && sce.getEntity() == caster) {
            add(stats, sce.getQuantity());
        } 
    }

    @Override
    public boolean displaysInactive(LivingEntity caster, SkillData stats) {
        return true;
    }
}
