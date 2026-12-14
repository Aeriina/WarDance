package jackiecrazy.wardance.skill.styles.four;
import jackiecrazy.wardance.skill.Skill;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.wardance.event.SkillResourceEvent;
import jackiecrazy.wardance.skill.SkillData;
import jackiecrazy.wardance.skill.styles.SkillStyle;
import jackiecrazy.wardance.utils.DamageUtils;
import jackiecrazy.wardance.utils.SkillUtils;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import org.jetbrains.annotations.Nullable;

public class BloodTax extends SkillStyle {

    public BloodTax() {
        super(4);
    }

    @Override
    public void onProc(LivingEntity caster, Event procPoint, STATE state, SkillData stats, @Nullable LivingEntity target) {
        if (procPoint instanceof SkillResourceEvent sre && Skill.getPhase(sre) == EventPriority.HIGHEST && sre.getSpirit() > 0) {
            caster.setHealth(caster.getHealth() - sre.getSpirit() * 2);
            sre.setSpirit(0);
        }
        if (procPoint instanceof LivingDamageEvent.Pre e && !DamageUtils.isTrueDamage(e.getSource()) && Skill.getPhase(e) == EventPriority.LOWEST && e.getEntity() == caster && caster != target) {
            //split damage
            double max = (1 - (caster.getHealth() / caster.getMaxHealth())) * SkillUtils.getSkillEffectiveness(caster);
            max = Math.min(max, 1);
            double absorbed = Math.min(e.getNewDamage() * max, CombatData.getCap(caster).getSpirit());
            e.setNewDamage((float) (e.getNewDamage() - absorbed));
            CombatData.getCap(caster).consumeSpirit((int)absorbed);
        }
    }
}
