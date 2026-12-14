package jackiecrazy.wardance.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.SkillData;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class SkillChallengeTrigger extends SimpleCriterionTrigger<SkillChallengeTrigger.TriggerInstance> {
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "skill_challenge");

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, SkillData sd) {
        this.trigger(player, (pred) -> pred.matches(sd));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, SkillPredicate data)
            implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                SkillPredicate.CODEC.optionalFieldOf("skilldata", SkillPredicate.ANY).forGetter(TriggerInstance::data)
        ).apply(inst, TriggerInstance::new));

        public boolean matches(SkillData dt) {
            return this.data.matches(dt);
        }

        public static Criterion<TriggerInstance> skill(Skill s) {
            return WarAdvancements.CHALLENGE_ONLY.createCriterion(new TriggerInstance(Optional.empty(), new SkillPredicate(s)));
        }
    }
}
