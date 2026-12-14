package jackiecrazy.wardance.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import jackiecrazy.wardance.WarDance;
import jackiecrazy.wardance.skill.SkillData;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

import java.util.Optional;

public class SkillCastTrigger extends SimpleCriterionTrigger<SkillCastTrigger.TriggerInstance> {
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(WarDance.MODID, "cast_skill");

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, Entity target, SkillData sd) {
        LootContext targ = EntityPredicate.createContext(player, player);
        if (target != null)
            targ = EntityPredicate.createContext(player, target);
        LootContext caster = EntityPredicate.createContext(player, player);
        LootContext finalTarg = targ;
        this.trigger(player, (pred) -> pred.matches(caster, finalTarg, sd));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> target, SkillPredicate data)
            implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("target").forGetter(TriggerInstance::target),
                SkillPredicate.CODEC.optionalFieldOf("skilldata", SkillPredicate.ANY).forGetter(TriggerInstance::data)
        ).apply(inst, TriggerInstance::new));

        public boolean matches(LootContext caster, LootContext target, SkillData dt) {
            if (!this.data.matches(dt)) {
                return false;
            }
            boolean casterOk = this.player.isEmpty() || this.player.get().matches(caster);
            boolean targetOk = this.target.isEmpty() || this.target.get().matches(target);
            return casterOk && targetOk;
        }
    }
}
