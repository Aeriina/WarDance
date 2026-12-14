package jackiecrazy.wardance.utils;
import net.neoforged.neoforge.common.util.TriState;

import jackiecrazy.footwork.api.CombatDamageSource;
import jackiecrazy.footwork.api.FootworkDamageArchetype;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.bus.api.Event;

public class DamageUtils {
    public static boolean isMeleeAttack(DamageSource s) {
        if (s instanceof CombatDamageSource) {
            return ((CombatDamageSource) s).canProcAutoEffects();
        }
        return s.getEntity() != null && s.getEntity() == s.getDirectEntity() && !s.is(DamageTypeTags.IS_EXPLOSION) && !s.is(DamageTypeTags.IS_PROJECTILE);//!s.isFire() && !s.isMagic() &&
    }

    public static boolean isSkillAttack(DamageSource s) {
        if (s instanceof CombatDamageSource) {
            return ((CombatDamageSource) s).getSkillUsed() != null;
        }
        return false;
    }

    public static boolean isPhysicalAttack(DamageSource s) {
        if (s instanceof CombatDamageSource cds) {
            return cds.getDamageTyping() == FootworkDamageArchetype.PHYSICAL;
        }
        return !s.is(DamageTypeTags.IS_FIRE) && !s.is(DamageTypeTags.WITCH_RESISTANT_TO) && !s.is(DamageTypeTags.BYPASSES_ARMOR);
    }

    public static boolean isTrueDamage(DamageSource s) {
        if (s instanceof CombatDamageSource cds) {
            return cds.getDamageTyping() == FootworkDamageArchetype.TRUE;
        }
        return !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || (!s.is(DamageTypeTags.BYPASSES_EFFECTS) && !s.is(DamageTypeTags.BYPASSES_ARMOR));
    }

    public static boolean isCrit(CriticalHitEvent e) {
        return e.isCriticalHit();
    }
}
