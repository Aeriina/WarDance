package jackiecrazy.wardance.skill.ironguard;
import jackiecrazy.wardance.skill.Skill;
import net.neoforged.neoforge.common.util.TriState;

import jackiecrazy.wardance.event.ConsumePostureEvent;
import jackiecrazy.wardance.skill.SkillData;
import jackiecrazy.wardance.utils.SkillUtils;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;

import javax.annotation.Nullable;

public class Mikiri extends IronGuard {

    @Override
    public void onProc(LivingEntity caster,
                       Event procPoint,
                       STATE state,
                       SkillData stats,
                       @Nullable LivingEntity target) {
        super.onProc(caster, procPoint, state, stats, target);
        if (procPoint instanceof LivingIncomingDamageEvent && caster.getLastHurtMobTimestamp() != caster.tickCount && ((LivingIncomingDamageEvent) procPoint).getEntity() == target && Skill.getPhase(procPoint) == EventPriority.HIGHEST && state == STATE.COOLING) {
            stats.decrementDuration();
        }
    }

    @Override
    protected void parry(LivingEntity caster,
                         ConsumePostureEvent procPoint,
                         SkillData stats,
                         LivingEntity target,
                         STATE state) {
        if (procPoint.getType() == ConsumePostureEvent.TYPE.NONE) return;
        if (state == STATE.COOLING) {
            if (procPoint.success())
                stats.decrementDuration();
        } else if (procPoint.getType() == ConsumePostureEvent.TYPE.BLOCK) {
            procPoint.setPostureConsumption(0);
            procPoint.setResult(TriState.TRUE);
            markUsed(caster);
        }
    }

    @Override
    public boolean onStateChange(LivingEntity caster, SkillData prev, STATE from, STATE to) {
        if (to == STATE.COOLING)
            setCooldown(caster, prev, 7 / SkillUtils.getSkillEffectiveness(caster));
        return passive(prev, from, to);
    }
}
