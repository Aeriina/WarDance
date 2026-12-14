package jackiecrazy.wardance.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import jackiecrazy.wardance.skill.Skill;
import jackiecrazy.wardance.skill.SkillData;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public class SkillPredicate {
    public static final SkillPredicate ANY = new SkillPredicate(null);

    public static final Codec<SkillPredicate> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("duration", MinMaxBounds.Doubles.ANY).forGetter(p -> p.duration),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("max_duration", MinMaxBounds.Doubles.ANY).forGetter(p -> p.maxDuration),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("effectiveness", MinMaxBounds.Doubles.ANY).forGetter(p -> p.effectiveness),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("stack", MinMaxBounds.Doubles.ANY).forGetter(p -> p.stack),
            ResourceLocation.CODEC.optionalFieldOf("skill").forGetter(p -> Optional.ofNullable(p.skill).map(Skill::getRegistryName))
    ).apply(inst, (dur, mdur, eff, sta, skillId) -> new SkillPredicate(dur, mdur, eff, sta, skillId.map(Skill::getSkill).orElse(null))));

    private final MinMaxBounds.Doubles duration;
    private final MinMaxBounds.Doubles maxDuration;
    private final MinMaxBounds.Doubles effectiveness;
    private final MinMaxBounds.Doubles stack;
    private final Skill skill;

    public SkillPredicate(Skill s) {
        this.duration = MinMaxBounds.Doubles.ANY;
        this.maxDuration = MinMaxBounds.Doubles.ANY;
        this.effectiveness = MinMaxBounds.Doubles.ANY;
        this.stack = MinMaxBounds.Doubles.ANY;
        skill = s;
    }

    public SkillPredicate(MinMaxBounds.Doubles duration, MinMaxBounds.Doubles maxDuration, MinMaxBounds.Doubles effectiveness, MinMaxBounds.Doubles stack, Skill skill) {
        this.duration = duration;
        this.maxDuration = maxDuration;
        this.effectiveness = effectiveness;
        this.stack = stack;
        this.skill = skill;
    }

    public boolean matches(Skill s, double dur, double maxDur, double eff, double stack) {
        if (this == ANY) {
            return false;
        } else if (!this.duration.matches(dur)) {
            return false;
        } else if (skill != s) {
            return false;
        } else if (!this.maxDuration.matches(maxDur)) {
            return false;
        } else if (!this.effectiveness.matches(eff)) {
            return false;
        } else if (!this.stack.matches(stack)) {
            return false;
        } else {
            return true;
        }
    }

    public boolean matches(SkillData sd) {
        return matches(sd.getSkill(), sd.getDuration(), sd.getMaxDuration(), sd.getEffectiveness(), sd.getArbitraryFloat());
    }
}
