package jackiecrazy.wardance.skill.mementomori;
import jackiecrazy.wardance.skill.Skill;

import jackiecrazy.footwork.api.FootworkDamageArchetype;
import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.footwork.event.GainSpiritEvent;
import jackiecrazy.footwork.utils.GeneralUtils;
import jackiecrazy.footwork.api.CombatDamageSource;
import jackiecrazy.wardance.event.MeleePostureEvent;
import jackiecrazy.wardance.event.PlayInteractionEvent;
import jackiecrazy.wardance.skill.ProcPoints;
import jackiecrazy.wardance.skill.SkillData;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;

import java.util.HashSet;

public class PoundOfFlesh extends MementoMori {
    private final HashSet<String> tag = makeTag(ProcPoints.melee, ProcPoints.on_hurt, ProcPoints.state, ProcPoints.on_being_parried);

    @Override
    public HashSet<String> getTags() {
        return special;
    }

    @Override
    public boolean equippedTick(LivingEntity caster, SkillData d) {
        if (d.getState() == STATE.ACTIVE) {
            if (CombatData.getCap(caster).consumeSpirit(0.25f))
                markUsed(caster);
            return activeTick(d);
        }
        return super.equippedTick(caster, d);
    }

    @Override
    public boolean onStateChange(LivingEntity caster, SkillData prev, STATE from, STATE to) {
        if (to == STATE.COOLING) {
            prev.setState(STATE.INACTIVE);
            prev.setDuration(0);
            return true;
        }
        if (to == STATE.HOLSTERED && cast(caster, CombatData.getCap(caster).getSpirit() /4)) {
            return true;
        }
        return instantCast(prev, from, to);
    }

    @Override
    public void onProc(LivingEntity caster, Event procPoint, STATE state, SkillData stats, LivingEntity target) {
        if (state == STATE.ACTIVE) {
            final float amount = caster.getMaxHealth() * 0.1f/stats.getEffectiveness();
            if(procPoint instanceof GainSpiritEvent gse)
                gse.setQuantity(0);
            if(procPoint instanceof PlayInteractionEvent.Pre pe && Skill.getPhase(pe)==EventPriority.HIGHEST)
                CombatData.getCap(caster).recordDamage(amount);
            if (procPoint instanceof MeleePostureEvent.Pre pe && pe.getAttacker()==caster && Skill.getPhase(procPoint) == EventPriority.HIGHEST) {
                pe.setPostureConsumption(pe.getPostureConsumption() + CombatData.getCap(target).getMaxPosture() * 0.07f * stats.getEffectiveness());
            }
            if (procPoint instanceof LivingDamageEvent.Pre lhe && Skill.getPhase(procPoint) == EventPriority.HIGHEST && lhe.getEntity() != caster && (!(lhe.getSource() instanceof CombatDamageSource cds) || cds.getSkillUsed() != this)) {
                lhe.setNewDamage(lhe.getNewDamage() + GeneralUtils.getActualHealth(target) * 0.07f * stats.getEffectiveness());
            }
        }
    }
}
