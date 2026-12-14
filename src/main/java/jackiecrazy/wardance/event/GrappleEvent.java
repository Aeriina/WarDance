package jackiecrazy.wardance.event;
import net.neoforged.bus.api.ICancellableEvent;

import jackiecrazy.wardance.entity.GrappleEntity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

public class GrappleEvent extends LivingEvent implements ICancellableEvent {
    private GrappleEntity grapple;

    public GrappleEvent(LivingEntity player, GrappleEntity g) {
        super(player);
        grapple = g;
    }

    public GrappleEntity getGrapple() {
        return grapple;
    }
}
