package jackiecrazy.wardance.capability.charging;

import jackiecrazy.wardance.WarDance;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ChargingData {
    private static final IChargingSpeed OHNO = new ChargingCapability();

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IChargingSpeed>> ATTACHMENT =
            WarDance.ATTACHMENTS.register("charging_speed", () ->
                    AttachmentType.<IChargingSpeed>builder(ChargingCapability::new).build());

    public static IChargingSpeed getCap(Entity le) {
        if (le == null) return OHNO;
        return le.getData(ATTACHMENT);
    }
}
