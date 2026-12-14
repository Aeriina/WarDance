package jackiecrazy.wardance.event;
import net.neoforged.neoforge.common.util.TriState;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.Event;

public class SuppressOffhandEvent extends LivingEvent {
    private TriState result = TriState.DEFAULT;
    public TriState getResult() { return result; }
    public void setResult(TriState result) { this.result = result; }
    private ItemStack mainStack;

    public SuppressOffhandEvent(LivingEntity e, ItemStack stack) {
        super(e);
        mainStack = stack;
    }

    public ItemStack getMainStack() {
        return mainStack;
    }
}
