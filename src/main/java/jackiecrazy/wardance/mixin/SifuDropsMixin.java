package jackiecrazy.wardance.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface SifuDropsMixin {
    @Invoker
    void callDropAllDeathLoot(ServerLevel level, DamageSource p_21192_);
}
