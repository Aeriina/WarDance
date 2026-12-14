package jackiecrazy.wardance.event;
import net.neoforged.bus.api.ICancellableEvent;

import jackiecrazy.wardance.skill.Skill;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

import javax.annotation.Nullable;

public class SkillResourceEvent extends LivingEvent implements ICancellableEvent {
    private final Skill s;
    private final LivingEntity targ;
    private int spirit;

    public SkillResourceEvent(LivingEntity entity, @Nullable LivingEntity target, Skill skill) {
        super(entity);
        s = skill;
        spirit = skill.spiritCost(entity);
        targ = target;
    }

    public int getSpirit() {
        return spirit;
    }

    public SkillResourceEvent setSpirit(int spirit) {
        this.spirit = spirit;
        return this;
    }

    public Skill getSkill() {
        return s;
    }

    public LivingEntity getTarget() {
        return targ;
    }
}
