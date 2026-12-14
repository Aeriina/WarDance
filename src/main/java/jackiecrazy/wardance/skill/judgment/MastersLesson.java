package jackiecrazy.wardance.skill.judgment;
import jackiecrazy.wardance.skill.Skill;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.footwork.event.StunEvent;
import jackiecrazy.wardance.capability.status.Marks;
import jackiecrazy.wardance.skill.ProcPoints;
import jackiecrazy.wardance.skill.SkillData;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;

import java.util.HashSet;

public class MastersLesson extends Judgment {
    private final HashSet<String> tag = makeTag("physical", ProcPoints.on_hurt, ProcPoints.normal_attack, ProcPoints.on_stagger, ProcPoints.on_cast, "melee", "execution");

    @Override
    public void onProc(LivingEntity caster, Event procPoint, STATE state, SkillData stats, LivingEntity target) {
        if (procPoint instanceof StunEvent && ((StunEvent) procPoint).getEntity() == target) {
            ((StunEvent) procPoint).setLength(200);
        } else if (procPoint instanceof LivingIncomingDamageEvent && ((LivingIncomingDamageEvent) procPoint).getEntity() == target) {
            if (CombatData.getCap(target).isStunned())
                if (procPoint instanceof net.neoforged.bus.api.ICancellableEvent ce) ce.setCanceled(true);
            else if (Skill.getPhase(procPoint) == EventPriority.HIGHEST && Marks.getCap(target).isMarked(this)) {
                CombatData.getCap(target).consumePosture(((LivingIncomingDamageEvent) procPoint).getAmount());
                if (procPoint instanceof net.neoforged.bus.api.ICancellableEvent ce) ce.setCanceled(true);
            }
        }
    }
}
