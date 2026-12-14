package jackiecrazy.wardance.mixin;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.wardance.config.GeneralConfig;
import jackiecrazy.wardance.config.weapon.WeaponStats;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class MixinSweepDurabilitySuppressor {
    @Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V", at = @At("HEAD"), cancellable = true)
    private void halt(int amount, LivingEntity entityIn, EquipmentSlot slot, CallbackInfo ci) {
        if (WeaponStats.isWeapon(entityIn, (ItemStack) (Object) this) && !GeneralConfig.sweepDurability && CombatData.getCap(entityIn).alreadyProc("durabilityConsumed"))
            ci.cancel();
        CombatData.getCap(entityIn).tickProc("durabilityConsumed");
    }
}
