package jackiecrazy.wardance.utils;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.footwork.utils.GeneralUtils;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.api.WarAttributes;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.SkillData;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public class SkillUtils {

    public static final EntityDataSerializer<Skill> SKILLSERIALIZER = EntityDataSerializer.forValueType(
            StreamCodec.of(
                    (buf, value) -> buf.writeResourceLocation(value.getRegistryName()),
                    buf -> Skill.getSkill(buf.readResourceLocation())
            )
    );
    public static Entity temp = null;

    public static ResourceLocation uuidToId(UUID id) {
        return ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "skill_" + id.toString().replace('-', '_'));
    }

    public static void modifyAttribute(LivingEntity caster,
                                       Holder<Attribute> a,
                                       UUID id,
                                       double amount,
                                       AttributeModifier.Operation op) {
        modifyAttribute(caster, a, uuidToId(id), amount, op);
    }

    public static void modifyAttribute(LivingEntity caster,
                                       Holder<Attribute> a,
                                       ResourceLocation id,
                                       double amount,
                                       AttributeModifier.Operation op) {
        final AttributeInstance atr = caster.getAttribute(a);
        if (atr == null) return;
        final AttributeModifier modifier = atr.getModifier(id);
        if (modifier != null) {
            if (modifier.amount() == amount && modifier.operation() == op)
                return;//saves operations and prevents race conditions.
        }
        atr.removeModifier(id);
        if (amount != 0) {
            AttributeModifier am = new AttributeModifier(id, amount, op);
            atr.addTransientModifier(am);
        }
    }

    public static void addAttribute(LivingEntity to, Holder<Attribute> a, AttributeModifier am) {
        final AttributeInstance atr = to.getAttribute(a);
        if (atr == null || (atr.hasModifier(am.id()) && atr.getModifier(am.id()).amount() == am.amount())) return;
        atr.removeModifier(am.id());
        atr.addTransientModifier(am);
    }

    public static boolean hasAttribute(LivingEntity to, Holder<Attribute> a, AttributeModifier am) {
        return hasAttribute(to, a, am.id());
    }

    public static boolean hasAttribute(LivingEntity to, Holder<Attribute> a, UUID am) {
        return hasAttribute(to, a, uuidToId(am));
    }

    public static boolean hasAttribute(LivingEntity to, Holder<Attribute> a, ResourceLocation am) {
        final AttributeInstance atr = to.getAttribute(a);
        if (atr == null) return false;
        return atr.getModifier(am) != null;
    }

    public static boolean removeAttribute(LivingEntity to, Holder<Attribute> a, AttributeModifier am) {
        return removeAttribute(to, a, am.id());
    }

    public static boolean removeAttribute(LivingEntity to, Holder<Attribute> a, UUID am) {
        return removeAttribute(to, a, uuidToId(am));
    }

    public static boolean removeAttribute(LivingEntity to, Holder<Attribute> a, ResourceLocation am) {
        final AttributeInstance atr = to.getAttribute(a);
        if (atr == null) return false;
        atr.removeModifier(am);
        return true;
    }

    public static void createCloud(Level world,
                                   Entity entityIn,
                                   double x,
                                   double y,
                                   double z,
                                   float size,
                                   ParticleOptions type) {
        AreaEffectCloud areaeffectcloudentity = new AreaEffectCloud(world, x, y, z);
        if (entityIn instanceof LivingEntity)
            areaeffectcloudentity.setOwner((LivingEntity) entityIn);
        areaeffectcloudentity.setParticle(type);
        areaeffectcloudentity.setRadius(size);
        areaeffectcloudentity.setDuration(1);
        world.addFreshEntity(areaeffectcloudentity);
    }

    public static LivingEntity aimLiving(LivingEntity caster) {
        return aimLiving(caster, caster.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE));
    }

    public static LivingEntity aimLiving(LivingEntity caster, double range) {
        if (temp instanceof LivingEntity le && GeneralUtils.getDistSqCompensated(caster, temp) < range * range)
            return le;
        return GeneralUtils.raytraceLiving(caster.level(), caster, range);
    }

    public static Entity aimEntity(LivingEntity caster, double range) {
        if (temp != null && caster.distanceToSqr(temp) < range * range) return temp;
        return GeneralUtils.raytraceEntity(caster.level(), (Entity) caster, range);
    }

    public static boolean auxAttack(LivingEntity caster,
                                    LivingEntity target,
                                    DamageSource s,
                                    float dmg,
                                    float posdmg,
                                    Runnable onHit,
                                    Runnable onDamage) {
        CombatData.getCap(target).consumePosture(posdmg);
        onHit.run();
        if (dmg > 0) {
            if (target.hurt(s, dmg))
                onDamage.run();
            return true;
        }
        return false;
    }

    public static boolean auxAttack(LivingEntity caster,
                                    LivingEntity target,
                                    DamageSource s,
                                    float dmg,
                                    float posdmg,
                                    Runnable run,
                                    boolean onHit) {
        return auxAttack(caster, target, s, dmg, posdmg, onHit ? run : () -> {
        }, onHit ? () -> {
        } : run);
    }

    public static boolean auxAttack(LivingEntity caster, LivingEntity target, DamageSource s, float dmg, float posdmg) {
        return auxAttack(caster, target, s, dmg, posdmg, () -> {
        }, () -> {
        });
    }

    /**
     * use {@link SkillData#getEffectiveness()} for any skills that invoke
     */
    public static float getSkillEffectiveness(@Nullable LivingEntity caster) {
        if (caster == null) return 1;
        return (float) caster.getAttributeValue(WarAttributes.SKILL_EFFECTIVENESS);
    }

    public static void updateTetheringVelocity(LivingEntity moveTowards, LivingEntity toBeMoved, double maxDist) {
        if (toBeMoved != null && moveTowards != null) {
            double distsq = toBeMoved.distanceToSqr(moveTowards);
            Vec3 point = moveTowards.position();

            if (maxDist * maxDist < distsq) {
                toBeMoved.push((point.x - toBeMoved.getX()) * 0.05, (point.y - toBeMoved.getY()) * 0.05, (point.z - toBeMoved.getZ()) * 0.05);
            }
            toBeMoved.hurtMarked = true;
        }

    }

}
