package jackiecrazy.wardance.event;
import net.neoforged.neoforge.common.util.TriState;

import jackiecrazy.wardance.skill.Skill;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.Event;

public class SkillCooldownEvent extends LivingEvent {
    private TriState result = TriState.DEFAULT;
    public TriState getResult() { return result; }
    public void setResult(TriState result) { this.result = result; }
    private final float originalCooldown;
    private final Skill casting;
    private float cooldown;

    public SkillCooldownEvent(LivingEntity entity, Skill skill, float cooldown) {
        super(entity);
        originalCooldown = this.cooldown = cooldown;
        casting = skill;
    }

    public float getOriginalCooldown() {
        return originalCooldown;
    }

    public float getCooldown() {
        return cooldown;
    }

    public void setCooldown(float amount) {
        cooldown = amount;
    }

    public Skill getSkill() {return casting;}
}
