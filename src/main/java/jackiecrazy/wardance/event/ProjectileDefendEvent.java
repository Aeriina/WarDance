package jackiecrazy.wardance.event;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.bus.api.ICancellableEvent;

import jackiecrazy.footwork.capability.resources.CombatData;
import jackiecrazy.wardance.utils.CombatUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.Event;

public class ProjectileDefendEvent extends ConsumePostureEvent implements ICancellableEvent {
    private final Projectile projectile;
    private final InteractionHand defendingHand;
    private final ItemStack defendingStack;
    private final float originalPostureConsumption;
    private final Vec3 originalReturnVec;
    private float rallyPerc;
    private boolean trigger;
    /**
     * null to delete.
     */
    private Vec3 returnVec;

    public ProjectileDefendEvent(LivingEntity entity, Projectile seme, InteractionHand dhand, ItemStack d, float mult) {
        super(entity, 0,0, false);
        projectile = seme;
        defendingHand = dhand;
        defendingStack = d;
        CombatUtils.initializePPE(this);
        rallyPerc=mult;
        originalPostureConsumption = postureConsumption;
        originalReturnVec = returnVec;
    }

    public boolean doesTrigger() {
        return trigger;
    }

    public void setTrigger(boolean trigger) {
        this.trigger = trigger;
    }

    public Projectile getProjectile() {
        return projectile;
    }

    public InteractionHand getDefendingHand() {
        return defendingHand;
    }

    public ItemStack getDefendingStack() {
        return defendingStack;
    }

    public float getOriginalPostureConsumption() {
        return originalPostureConsumption;
    }

    public Vec3 getOriginalReturnVec() {return originalReturnVec;}

    public Vec3 getReturnVec() {return returnVec;}

    public void setReturnVec(Vec3 vec) {returnVec = vec;}

    public float getRallyPercentage() {
        return rallyPerc;
    }

    public void setRallyPercentage(float rallyPerc) {
        this.rallyPerc = rallyPerc;
    }

    public boolean success() { return false; }

            public static class Block extends ProjectileDefendEvent {

        public Block(LivingEntity entity, Projectile seme, InteractionHand dhand, ItemStack d, float mult) {
            super(entity, seme, dhand, d, mult);
        }

        @Override
        public boolean success() {
            return getResult() == TriState.TRUE || (getDefendingStack() != null && getResult() == TriState.DEFAULT && CombatData.getCap(getEntity()).isBlocking());
        }
        @Override
        public TYPE getType() {
            return TYPE.BLOCK;
        }
    }

            public static class Parry extends ProjectileDefendEvent {

        public Parry(LivingEntity entity, Projectile seme, InteractionHand dhand, ItemStack d, float mult) {
            super(entity, seme, dhand, d, mult);
            setPostureConsumption(0);
            setReturnVec(entity.getLookAngle().scale(seme.getDeltaMovement().length()));
            setTrigger(false);
        }

        @Override
        public boolean success() {
            return getResult() == TriState.TRUE || (CombatData.getCap(getEntity()).isParrying() && getResult() == TriState.DEFAULT);
        }
        @Override
        public TYPE getType() {
            return TYPE.PARRY;
        }
    }
}
