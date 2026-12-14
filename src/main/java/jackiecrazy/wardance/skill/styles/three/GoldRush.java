package jackiecrazy.wardance.skill.styles.three;
import jackiecrazy.wardance.skill.Skill;

import jackiecrazy.footwork.event.GainAdrenalineEvent;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.event.MeleePostureEvent;
import jackiecrazy.wardance.skill.SkillColors;
import jackiecrazy.wardance.skill.SkillData;
import jackiecrazy.wardance.skill.styles.ColorRestrictionStyle;
import jackiecrazy.wardance.utils.SkillUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@EventBusSubscriber(modid = WarDance.MODID)

public class GoldRush extends ColorRestrictionStyle {
    private static final AttributeModifier luck = new AttributeModifier(SkillUtils.uuidToId(UUID.fromString("77723885-afb9-4937-9c02-612ee5b6135a")), 2, AttributeModifier.Operation.ADD_VALUE);

    public GoldRush() {
        super(3, false, SkillColors.gold);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void spread(MeleePostureEvent.Defense e) {
        //spread mark
//        Marks.getCap(e.getEntity()).getActiveMark(WarSkills.GOLD_RUSH.get()).ifPresent(a -> {
//            //more pain
//            e.setPostureConsumption(e.getPostureConsumption() * (1 + a.getArbitraryFloat() * 0.1f));
//            //expire
//            a.setDuration(-10);
//            //infect
//            ((GoldRush) WarSkills.GOLD_RUSH.get()).mark(a.getCaster(e.getAttacker().level()), e.getAttacker(), 60, a.getArbitraryFloat());
//        });
    }

    @SubscribeEvent()
    public static void loot(EnchantedEntityLootEvent e) {
        //phat loot
//        if (e.getDamageSource() != null && e.getDamageSource().getEntity() instanceof LivingEntity attacker)
//            Marks.getCap(attacker).getActiveMark(WarSkills.GOLD_RUSH.get()).ifPresent(a -> {
//                int lvl = 0;
//                if (a.getArbitraryFloat() >= 10)
//                    lvl++;
//                if (a.getArbitraryFloat() >= 6)
//                    lvl++;
//                if (a.getArbitraryFloat() >= 3)
//                    lvl++;
//                if (a.getArbitraryFloat() >= 1)
//                    lvl++;
//                e.setEnchantmentLevel(e.getEnchantmentLevel() + lvl);
//            });
    }

    @Override
    public boolean onStateChange(LivingEntity caster, SkillData prev, STATE from, STATE to) {
        return passive(prev, from, to);
    }

    @Override
    public boolean equippedTick(LivingEntity caster, SkillData stats) {
        cooldownTick(stats);
        return super.equippedTick(caster, stats);
    }

    @Override
    public boolean markTick(LivingEntity caster, LivingEntity target, SkillData sd) {
        return markTickDown(sd);
    }

    @Override
    public void onProc(LivingEntity caster, Event procPoint, STATE state, SkillData pd, LivingEntity target) {
        if (Skill.getPhase(procPoint) != EventPriority.LOWEST) return;
        if (procPoint instanceof final GainAdrenalineEvent gme) {
            pd.addArbitraryFloat(gme.getQuantity() * SkillUtils.getSkillEffectiveness(caster));
            if (pd.getArbitraryFloat() > 1) {
                mark(caster, caster, 60, 1);
                pd.addArbitraryFloat(-1);
            }
        }
        if(procPoint instanceof LivingDeathEvent lde && lde.getSource().getEntity() ==caster){
            mark(caster, caster, 60, 1);
            pd.addArbitraryFloat(-1);
        }
    }

    @Nullable
    @Override
    public SkillData onMarked(LivingEntity caster, LivingEntity target, SkillData sd, @Nullable SkillData existing) {
        if (existing != null) {
            sd.addArbitraryFloat(existing.getArbitraryFloat());
            sd.setArbitraryFloat(Math.min(10, sd.getArbitraryFloat()));
            sd.setDuration(60);
        }
        return sd;
    }
}
