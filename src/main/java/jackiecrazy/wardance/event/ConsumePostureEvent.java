package jackiecrazy.wardance.event;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

public class ConsumePostureEvent extends LivingEvent {
    private TriState result = TriState.DEFAULT;
    public TriState getResult() { return result; }
    public void setResult(TriState result) { this.result = result; }
    public static enum TYPE{
        NONE,
        BLOCK,
        PARRY
    }
    protected final float originalPostureConsumption;
    protected float postureConsumption;
    protected boolean canBreach;

    public ConsumePostureEvent(LivingEntity entity, float orig, float posture, boolean breach) {
        super(entity);
        originalPostureConsumption = orig;
        postureConsumption = posture;
        canBreach = breach;
    }

    public float getOriginalPostureConsumption() {
        return originalPostureConsumption;
    }

    public float getPostureConsumption() {
        return postureConsumption;
    }

    public void setPostureConsumption(float amount) {
        postureConsumption = amount;
    }

    public boolean canBreach() {
        return canBreach;
    }

    public TYPE getType() { return TYPE.NONE; }

    public boolean success(){
        return false;
    }
}
