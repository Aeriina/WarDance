package jackiecrazy.wardance.skill.heavyblow;
import jackiecrazy.wardance.skill.Skill;
import net.neoforged.neoforge.common.util.TriState;

import jackiecrazy.footwork.capability.stylish.StylishData;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.capability.skill.CasterData;
import jackiecrazy.wardance.capability.skill.ISkillCapability;
import jackiecrazy.wardance.event.MeleePostureEvent;
import jackiecrazy.wardance.event.PlayInteractionEvent;
import jackiecrazy.wardance.skill.SkillData;
import jackiecrazy.wardance.registries.WarSkills;
import jackiecrazy.wardance.utils.SkillUtils;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = WarDance.MODID)
public class Momentum extends HeavyBlow {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void forceCriT(CriticalHitEvent procPoint) {
        if (!procPoint.getEntity().isEffectiveAi() || !(procPoint.getTarget() instanceof LivingEntity)) return;
        final ISkillCapability cap = CasterData.getCap(procPoint.getEntity());
        if (cap.getEquippedSkillsAndStyle().contains(WarSkills.MOMENTUM.get())) {
            cap.getSkillData(WarSkills.MOMENTUM.get()).ifPresent(stats -> {
                if (stats.getArbitraryFloat() == 0) {
                    procPoint.setCriticalHit(true);
                    procPoint.setDamageMultiplier(procPoint.getDamageMultiplier() + 0.005f * SkillUtils.getSkillEffectiveness(procPoint.getEntity()) * power(StylishData.getCap(procPoint.getEntity()).getCombo(), 2));
                } else procPoint.setCriticalHit(false);
            });
        }
    }

    @Override
    public void onProc(LivingEntity caster, Event procPoint, STATE state, SkillData stats, LivingEntity target) {
        if(procPoint instanceof PlayInteractionEvent.Interaction p){
            stats.setArbitraryFloat(stats.getArbitraryFloat()+1);
            int combo = (int) (stats.getArbitraryFloat() + 1);
            combo %= 7 - (int)StylishData.getCap(caster).getCombo();
            stats.setArbitraryFloat(combo);
        }
        if (procPoint instanceof MeleePostureEvent.Defense && ((MeleePostureEvent.Defense) procPoint).getDefendingHand() != null && Skill.getPhase(procPoint) == EventPriority.HIGHEST && ((MeleePostureEvent.Defense) procPoint).getAttacker() == caster) {
            ((MeleePostureEvent.Defense) procPoint).setPostureConsumption(((MeleePostureEvent.Defense) procPoint).getPostureConsumption() + 0.01f * SkillUtils.getSkillEffectiveness(caster) * power(StylishData.getCap(caster).getCombo(), 2));
        }
    }

    @Override
    public boolean displaysInactive(LivingEntity caster, SkillData stats) {
        return true;
    }

    @Override
    public boolean onStateChange(LivingEntity caster, SkillData prev, STATE from, STATE to) {
        prev.setState(STATE.INACTIVE);
        return false;
    }

    @Override
    protected boolean showArchetypeDescription() {
        return false;
    }

    private static float power(float base, int to) {
        float fin = 1;
        while (to > 0) {
            fin *= base;
            to--;
        }
        return fin;
    }
}
