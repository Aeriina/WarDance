package jackiecrazy.wardance.capability.flyingweapon;

import jackiecrazy.wardance.WarDance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

public class FlyingWeaponData {
    private static final IFlyingWeapon OHNO = new IFlyingWeapon.DummyFlyingWeapon();

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IFlyingWeapon>> ATTACHMENT =
            WarDance.ATTACHMENTS.register("flying_weapon", () ->
                    AttachmentType.<IFlyingWeapon>builder(holder ->
                            holder instanceof Player p ? new FlyingWeaponCapability(p) : new IFlyingWeapon.DummyFlyingWeapon()).build());

    public static IFlyingWeapon getCap(LivingEntity le) {
        if (le == null) return OHNO;
        return le.getData(ATTACHMENT);
    }
}
