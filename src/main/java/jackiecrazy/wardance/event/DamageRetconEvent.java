package jackiecrazy.wardance.event;
import net.neoforged.bus.api.ICancellableEvent;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

public class DamageRetconEvent extends LivingEvent implements ICancellableEvent {
    private float amount;
    private LivingEntity target;

    public DamageRetconEvent(LivingEntity to, float amount) {
        super(to);
        this.amount = amount;
        this.target = target;
    }

    public float getAmount() {
        return amount;
    }

    public DamageRetconEvent setAmount(float amount) {
        this.amount = amount;
        return this;
    }

    public DamageRetconEvent addAmount(float amount) {
        this.amount += amount;
        return this;
    }

    public LivingEntity getTarget() {
        return target;
    }
}
