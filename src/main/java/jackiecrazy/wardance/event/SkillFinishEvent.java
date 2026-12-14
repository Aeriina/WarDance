package jackiecrazy.wardance.event;

import jackiecrazy.wardance.skill.Skill;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

public class SkillFinishEvent extends LivingEvent {
    private final Skill s;
    private final boolean yes;

    public SkillFinishEvent(LivingEntity entity, Skill skill, boolean success) {
        super(entity);
        s = skill;
        yes = success;
    }

    public Skill getSkill() {
        return s;
    }

    public boolean isSuccessful() {return yes;}
}
