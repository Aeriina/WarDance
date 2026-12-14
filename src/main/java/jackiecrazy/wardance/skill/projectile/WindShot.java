package jackiecrazy.wardance.skill.projectile;

import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.SkillData;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;

@EventBusSubscriber(modid = WarDance.MODID)
public class WindShot extends Skill {
    //shooting an arrow will consume evasion to give it 3 levels of piercing and pull all enemies in a 4 block radius towards point of impact
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void wind(ProjectileImpactEvent e) {
//        if (e.getProjectile().getOwner() instanceof LivingEntity shooter && CasterData.getCap(shooter).getSkillState(WarSkills.WIND_SHOT.get()) == STATE.HOLSTERED) {
//            if (e.getProjectile() instanceof Arrow arrow) arrow.setPierceLevel((byte) (arrow.getPierceLevel() + 3));
//            ParticleUtils.playSweepParticle(FootworkParticles.CIRCLE.get(), shooter, e.getProjectile().position(), 0, 4, Color.CYAN, 0.1);
//            int radius = 4;
//
//            List<LivingEntity> list = shooter.level().getEntitiesOfClass(LivingEntity.class, AABB.unitCubeFromLowerCorner(e.getProjectile().position()).inflate(radius));
//
//            for (LivingEntity entity : list) {
//                entity.setDeltaMovement(entity.getDeltaMovement().add(entity.position().vectorTo(e.getProjectile().position()).scale(0.18)));
//            }
//        }
    }

    @Override
    public HashSet<String> getTags() {
        return passive;
    }

    @Override
    public boolean onStateChange(LivingEntity caster, SkillData prev, STATE from, STATE to) {
        if (to == STATE.COOLING) {
            prev.setState(STATE.INACTIVE);
            return true;
        }
        return boundCast(prev, from, to);
    }

    @Override
    public void onProc(LivingEntity caster, Event procPoint, STATE state, SkillData stats, @Nullable LivingEntity target) {
        super.onProc(caster, procPoint, state, stats, target);
    }
}
