package jackiecrazy.wardance.skill.heavyblow;
import jackiecrazy.wardance.skill.Skill;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.wardance.event.MeleePostureEvent;
import jackiecrazy.wardance.skill.ProcPoints;
import jackiecrazy.wardance.skill.SkillData;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;

import java.util.HashSet;

public class Poise extends HeavyBlow {
    private final HashSet<String> tag = makeTag("physical", "disableShield", ProcPoints.melee, ProcPoints.on_hurt, "boundCast", ProcPoints.normal_attack, ProcPoints.countdown, ProcPoints.modify_crit, ProcPoints.recharge_normal, ProcPoints.on_being_parried, ProcPoints.on_parry);
    private final HashSet<String> no = makeTag("normalAttack", "noCrit");

    @Override
    protected void onCrit(CriticalHitEvent proc, SkillData stats, LivingEntity caster, LivingEntity target) {

    }

    @Override
    public void onProc(LivingEntity caster, Event procPoint, STATE state, SkillData stats, LivingEntity target) {
        if (stats.isCondition() && procPoint instanceof MeleePostureEvent.Block && Skill.getPhase(procPoint) == EventPriority.LOWEST) {
            //CombatData.getCap(caster).rally(((MeleePostureEvent.Block) procPoint).getPostureConsumption());
        }else if (procPoint instanceof CriticalHitEvent) {
            if (isCrit((CriticalHitEvent) procPoint) && state != STATE.COOLING && Skill.getPhase(procPoint) == EventPriority.LOWEST) {
                onCrit((CriticalHitEvent) procPoint, stats, caster, target);
            } else if (state == STATE.COOLING && Skill.getPhase(procPoint) == EventPriority.HIGHEST) {
                stats.decrementDuration();
            }
        }
    }
}
