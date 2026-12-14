package jackiecrazy.wardance.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessors {
    @Invoker
    void callBlockUsingShield(LivingEntity p_21200_);

    @Accessor
    void setUseItemRemaining(int useItemRemaining);

    @Invoker
    void callDropFromLootTable(DamageSource p_21021_, boolean p_21022_);

    @Invoker
    void callDropCustomDeathLoot(ServerLevel level, DamageSource p_21018_, boolean p_21020_);

    @Invoker
    void callDropExperience(Entity entity);

    @Invoker
    void callDropEquipment();

    @Invoker
    void callDropAllDeathLoot(ServerLevel level, DamageSource p_21192_);
}
