package jackiecrazy.wardance.move.conditions;

import jackiecrazy.footwork.move.argument.ArgumentType;
import jackiecrazy.footwork.move.condition.ConditionRegistry;
import jackiecrazy.footwork.move.condition.ConditionType;
import jackiecrazy.wardance.WarDance;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WarConditionsRegistry {
    public static final DeferredRegister<ArgumentType<Boolean>> CONDITIONS = DeferredRegister.create(ConditionRegistry.REGISTRY_KEY, WarDance.MODID);

    public static final DeferredHolder<ArgumentType<Boolean>, ConditionType> HAS_SKILL = CONDITIONS.register("has_skill", () -> new ConditionType(HasSkillCondition.class));

}
