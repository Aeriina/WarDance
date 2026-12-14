package jackiecrazy.wardance.skill.mementomori;
import jackiecrazy.wardance.skill.Skill;

import jackiecrazy.footwork.capability.goal.GoalCapabilityProvider;
import jackiecrazy.footwork.utils.GeneralUtils;
import jackiecrazy.footwork.utils.TargetingUtils;
import jackiecrazy.wardance.skill.SkillData;
import jackiecrazy.wardance.utils.SkillUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;

public class ShadowDive extends MementoMori {

    @Override
    public void onProc(LivingEntity caster, Event procPoint, STATE state, SkillData stats, LivingEntity target) {
        if (procPoint instanceof LivingDamageEvent.Pre lde && state == STATE.INACTIVE && lde.getEntity() == caster && Skill.getPhase(procPoint) == EventPriority.LOWEST) {
            final float threshold = caster.getHealth() / SkillUtils.getSkillEffectiveness(caster) * 0.25f;
            if (lde.getNewDamage() > threshold) {
                final int duration = (int) (160 * SkillUtils.getSkillEffectiveness(caster));
                activate(caster, duration / 20f);
                lde.setNewDamage(threshold);
                caster.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, duration));
                caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration));
                SkillUtils.createCloud(caster.level(), caster, caster.getX(), caster.getY(), caster.getZ(), 7, ParticleTypes.LARGE_SMOKE);
            }
        }
        if (procPoint instanceof LivingIncomingDamageEvent lde && state == STATE.ACTIVE && lde.getEntity() == target && Skill.getPhase(procPoint) == EventPriority.HIGHEST && !stats.isCondition()) {
            stats.flagCondition(true);
            SkillUtils.createCloud(caster.level(), caster, caster.getX(), caster.getY(), caster.getZ(), 7, ParticleTypes.ANGRY_VILLAGER);
            for (LivingEntity e : caster.level().getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(40), (a) -> TargetingUtils.isHostile(a, caster))) {
                e.setLastHurtByMob(target);
                if (e instanceof Mob mob) {
                    mob.setTarget(target);
                    GoalCapabilityProvider.getCap(e).ifPresent(a -> a.setForcedTarget(target));
                }

            }
        }
    }

    @Override
    public boolean equippedTick(LivingEntity caster, SkillData d) {
        if (d.getState() == STATE.ACTIVE) {
            Entity tar = GeneralUtils.collidingEntity(caster);
            //collide entity, transfer aggression
            if (tar instanceof LivingEntity && !d.isCondition()) {
                d.flagCondition(true);
                SkillUtils.createCloud(caster.level(), caster, caster.getX(), caster.getY(), caster.getZ(), 7, ParticleTypes.ANGRY_VILLAGER);
                for (LivingEntity e : caster.level().getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(40), (a) -> TargetingUtils.isHostile(a, caster))) {
                    e.setLastHurtByMob((LivingEntity) tar);
                    if (e instanceof Mob) {
                        ((Mob) e).setTarget((LivingEntity) tar);
                        GoalCapabilityProvider.getCap(e).ifPresent(a -> a.setForcedTarget((LivingEntity) tar));
                    }

                }
            }
            return activeTick(d);
        }
        if (d.getState() == STATE.COOLING && caster.getHealth() == caster.getMaxHealth()) {
            d.setDuration(-10);
        }
        return cooldownTick(d);
    }

    @Override
    public boolean onStateChange(LivingEntity caster, SkillData prev, STATE from, STATE to) {
        if (to == STATE.COOLING) {
            setCooldown(caster, prev, 10);
            return true;
        }
        if (from != STATE.ACTIVE && to == STATE.ACTIVE) {
            prev.setDuration(100);
            prev.setState(STATE.ACTIVE);
        }
        return passive(prev, from, to);
    }
}
