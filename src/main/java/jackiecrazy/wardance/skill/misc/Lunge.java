package jackiecrazy.wardance.skill.misc;

import jackiecrazy.wardance.event.BasicSweepEvent;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.SkillData;
import jackiecrazy.wardance.utils.SkillUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.UUID;

public class Lunge extends Skill {
    /*
    +posture damage on standing
+crit damage on falling
+knockback on sneaking
+range on sprinting
+sweep on riding
     */
    private static final AttributeModifier sprint = new AttributeModifier(SkillUtils.uuidToId(UUID.fromString("abe24c38-73e3-4551-9df4-e06e117699c1")), 1, AttributeModifier.Operation.ADD_VALUE);
    private static final AttributeModifier sneak = new AttributeModifier(SkillUtils.uuidToId(UUID.fromString("abe24c38-73e3-4551-9df4-e06e117699c1")), 0.3, AttributeModifier.Operation.ADD_VALUE);

    @Override
    public HashSet<String> getTags() {
        return passive;
    }

    @Override
    public boolean equippedTick(LivingEntity caster, SkillData stats) {
        if (caster.isSprinting()) {
            SkillUtils.addAttribute(caster, Attributes.ENTITY_INTERACTION_RANGE, sprint);
        } else SkillUtils.removeAttribute(caster, Attributes.ENTITY_INTERACTION_RANGE, sprint);
        if (caster.isCrouching()) {
            SkillUtils.addAttribute(caster, Attributes.ATTACK_KNOCKBACK, sneak);
        } else SkillUtils.removeAttribute(caster, Attributes.ATTACK_KNOCKBACK, sneak);
        return super.equippedTick(caster, stats);
    }

    @Override
    public void onUnequip(LivingEntity caster, SkillData stats) {
        SkillUtils.removeAttribute(caster, Attributes.ENTITY_INTERACTION_RANGE, sprint);
        SkillUtils.removeAttribute(caster, Attributes.ATTACK_KNOCKBACK, sneak);
        super.onUnequip(caster, stats);
    }

    @Override
    public void onProc(LivingEntity caster, Event procPoint, STATE state, SkillData stats, @Nullable LivingEntity target) {
        if (procPoint instanceof CriticalHitEvent e && isCrit(e) && Skill.getPhase(e) == EventPriority.HIGHEST) {
            e.setDamageMultiplier(e.getDamageMultiplier() + 0.2f);
        }
        if (procPoint instanceof BasicSweepEvent e && Skill.getPhase(e) == EventPriority.HIGHEST) {
            e.setSweepLevel(e.getSweepLevel() + 2);
        }
        super.onProc(caster, procPoint, state, stats, target);
    }

    @Override
    public boolean onStateChange(LivingEntity caster, SkillData prev, STATE from, STATE to) {
        prev.setState(STATE.INACTIVE);
        return false;
    }

}
